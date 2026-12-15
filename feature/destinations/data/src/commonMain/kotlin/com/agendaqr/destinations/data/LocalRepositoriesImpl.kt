package com.agendaqr.destinations.data

import com.agendaqr.destinations.domain.*
import kotlin.random.Random
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.KSerializer
import kotlinx.serialization.json.Json

/**
 * Almacén JSON de entidades: un archivo/entrada por entidad bajo [`profileScopedKey`]
 * (aislamiento por perfil), más un índice de ids.
 *
 * Cada entidad se guarda en su propia entrada `baseKey.<id>` serializada con
 * [elementSerializer]. El índice `baseKey.__index` guarda los ids separados por
 * coma para poder reconstruir la lista sin necesidad de enumerar todas las
 * claves del almacén (soportado por UserDefaults en iOS y archivos en Android).
 *
 * El estado en memoria ([_state]) se carga en construcción y se mantiene
 * sincronizado en cada mutación, de modo que [observe] emite reactivamente.
 * Lecturas corruptas se descartan; escrituras fallidas propagan la excepción.
 */
abstract class LocalEntityRepository<T : Any>(
    private val store: LocalJsonStore,
    private val baseKey: String,
    private val elementSerializer: KSerializer<T>,
    private val idOf: (T) -> String,
) {
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
    private val _state = MutableStateFlow(emptyList<T>())

    private val entityKeyPrefix = "$baseKey."
    private val indexKey = "$baseKey.__index"

    private fun entityKey(id: String) = "$entityKeyPrefix$id"

    init {
        load()
    }

    private fun load() {
        val index = readIndex()
        val list = mutableListOf<T>()
        for (id in index) {
            store.read(entityKey(id))?.let { raw ->
                runCatching { json.decodeFromString(elementSerializer, raw) }
                    .getOrNull()?.let { list.add(it) }
            }
        }
        _state.value = list
    }

    private fun readIndex(): List<String> {
        store.read(indexKey)?.let { raw ->
            if (raw.isNotBlank()) return raw.split(",").filter { it.isNotBlank() }
        }
        return emptyList()
    }

    private fun writeIndex(ids: List<String>) {
        store.write(indexKey, ids.joinToString(","))
    }

    /** Observación reactiva de la lista actual. Se emite en cada mutación. */
    fun observe(): Flow<List<T>> = _state.asStateFlow()

    /** Recupera una entidad por id, o null si no existe. */
    suspend fun get(id: String): T? = _state.value.firstOrNull { idOf(it) == id }

    /** Guarda (inserta si es nuevo, reemplaza si existe el id). */
    suspend fun save(item: T) {
        val id = idOf(item)
        store.write(entityKey(id), json.encodeToString(elementSerializer, item))
        val list = _state.value.toMutableList()
        val index = list.indexOfFirst { idOf(it) == id }
        if (index >= 0) {
            list[index] = item
        } else {
            list.add(item)
            writeIndex(list.map { idOf(it) })
        }
        _state.value = list
    }

    /** Reemplaza una entidad existente. Lanza si no existe. */
    suspend fun update(item: T) {
        val id = idOf(item)
        if (_state.value.none { idOf(it) == id }) {
            throw IllegalStateException("Entity not found for update: $id (key=$baseKey)")
        }
        store.write(entityKey(id), json.encodeToString(elementSerializer, item))
        val list = _state.value.toMutableList()
        val index = list.indexOfFirst { idOf(it) == id }
        list[index] = item
        _state.value = list
    }

    /** Elimina una entidad por id. No-op si no existe. */
    suspend fun delete(id: String) {
        val list = _state.value.toMutableList()
        val previousSize = list.size
        list.removeAll { idOf(it) == id }
        if (list.size != previousSize) {
            store.remove(entityKey(id))
            writeIndex(list.map { idOf(it) })
            _state.value = list
        }
    }
}

/**
 * Historial de operaciones borradas: solo append (sin id, sin update/delete).
 * Cada entrada se guarda en su propia entrada `baseKey.<uuid>` y el índice se
 * actualiza de igual modo.
 */
class LocalDeletedOperationHistoryRepositoryImpl(
    private val store: LocalJsonStore,
    private val baseKey: String,
    private val now: () -> Long = ::nowMillis,
) : DeletedOperationHistoryRepository {
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
    private val elementSerializer = DeletedOperationHistory.serializer()
    private val _state = MutableStateFlow(emptyList<DeletedOperationHistory>())

    private val entityKeyPrefix = "$baseKey."
    private val indexKey = "$baseKey.__index"

    private fun entityKey(id: String) = "$entityKeyPrefix$id"

    init {
        load()
    }

    private fun load() {
        val index = readIndex()
        val list = mutableListOf<DeletedOperationHistory>()
        for (id in index) {
            store.read(entityKey(id))?.let { raw ->
                runCatching { json.decodeFromString(elementSerializer, raw) }
                    .getOrNull()?.let { list.add(it) }
            }
        }
        _state.value = list
    }

    private fun readIndex(): List<String> {
        store.read(indexKey)?.let { raw ->
            if (raw.isNotBlank()) return raw.split(",").filter { it.isNotBlank() }
        }
        return emptyList()
    }

    private fun writeIndex(ids: List<String>) {
        store.write(indexKey, ids.joinToString(","))
    }

    override fun observe(): Flow<List<DeletedOperationHistory>> = _state.asStateFlow()

    override suspend fun save(history: DeletedOperationHistory) {
        val id = "${now()}-${Random.nextLong()}"
        store.write(entityKey(id), json.encodeToString(elementSerializer, history))
        val list = _state.value.toMutableList()
        list.add(history)
        val index = readIndex() + id
        writeIndex(index)
        _state.value = list
    }
}

// =====================================================================
// Destinos
// =====================================================================

class LocalDestinationRepositoryImpl(store: LocalJsonStore) :
    LocalEntityRepository<Destination>(
        store,
        profileScopedKey("destinations"),
        Destination.serializer(),
        { it.id },
    ), DestinationRepository

class LocalOperationRepositoryImpl(store: LocalJsonStore) :
    LocalEntityRepository<Operation>(
        store,
        profileScopedKey("operations"),
        Operation.serializer(),
        { it.id },
    ), OperationRepository

class LocalContextRepositoryImpl(store: LocalJsonStore) :
    LocalEntityRepository<Context>(
        store,
        profileScopedKey("contexts"),
        Context.serializer(),
        { it.id },
    ), ContextRepository

class LocalComprobanteRepositoryImpl(store: LocalJsonStore) :
    LocalEntityRepository<Comprobante>(
        store,
        profileScopedKey("comprobantes"),
        Comprobante.serializer(),
        { it.id },
    ), ComprobanteRepository

// =====================================================================
// Factories
// =====================================================================

fun createLocalDestinationRepository(store: LocalJsonStore): DestinationRepository =
    LocalDestinationRepositoryImpl(store)

fun createLocalOperationRepository(store: LocalJsonStore): OperationRepository =
    LocalOperationRepositoryImpl(store)

fun createLocalContextRepository(store: LocalJsonStore): ContextRepository =
    LocalContextRepositoryImpl(store)

fun createLocalComprobanteRepository(
    store: LocalJsonStore,
    fileStore: ComprobanteFileStore,
): ComprobanteRepository =
    LocalComprobanteRepositoryImpl(store)

fun createLocalDeletedOperationHistoryRepository(
    store: LocalJsonStore,
): DeletedOperationHistoryRepository =
    LocalDeletedOperationHistoryRepositoryImpl(store, profileScopedKey("deleted_operations"))
