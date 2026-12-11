package com.agendaqr.destinations.data

import com.agendaqr.destinations.domain.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * Repositorio de destinos local-only: sin sincronización remota.
 */
class LocalDestinationRepositoryImpl : DestinationRepository {
    override fun observe(): Flow<List<Destination>> = flow { }
    override suspend fun get(id: String): Destination? = null
    override suspend fun save(destination: Destination) { }
    override suspend fun update(destination: Destination) { }
    override suspend fun delete(id: String) { }
}

/**
 * Repositorio de operaciones local-only.
 */
class LocalOperationRepositoryImpl : OperationRepository {
    override fun observe(): Flow<List<Operation>> = flow { }
    override suspend fun get(id: String): Operation? = null
    override suspend fun save(operation: Operation) { }
    override suspend fun update(operation: Operation) { }
    override suspend fun delete(id: String) { }
}

/**
 * Repositorio de contextos local-only.
 */
class LocalContextRepositoryImpl : ContextRepository {
    override fun observe(): Flow<List<Context>> = flow { }
    override suspend fun get(id: String): Context? = null
    override suspend fun save(context: Context) { }
    override suspend fun update(context: Context) { }
    override suspend fun delete(id: String) { }
}

/**
 * Repositorio de comprobantes local-only.
 */
class LocalComprobanteRepositoryImpl : ComprobanteRepository {
    override fun observe(): Flow<List<Comprobante>> = flow { }
    override suspend fun get(id: String): Comprobante? = null
    override suspend fun save(comprobante: Comprobante) { }
    override suspend fun update(comprobante: Comprobante) { }
    override suspend fun delete(id: String) { }
}

/**
 * Historial de operaciones borradas local-only.
 */
class LocalDeletedOperationHistoryRepositoryImpl : DeletedOperationHistoryRepository {
    override fun observe(): Flow<List<DeletedOperationHistory>> = flow { }
    override suspend fun save(history: DeletedOperationHistory) { }
}

/**
 * Factory: crea un repositorio de destinos local con la tienda de perfiles.
 */
fun createLocalDestinationRepository(store: LocalProfileStore): DestinationRepository =
    LocalDestinationRepositoryImpl()

/**
 * Factory: crea un repositorio de operaciones local con la tienda de perfiles.
 */
fun createLocalOperationRepository(store: LocalProfileStore): OperationRepository =
    LocalOperationRepositoryImpl()

/**
 * Factory: crea un repositorio de contextos local con la tienda de perfiles.
 */
fun createLocalContextRepository(store: LocalProfileStore): ContextRepository =
    LocalContextRepositoryImpl()

/**
 * Factory: crea un repositorio de comprobantes local.
 */
fun createLocalComprobanteRepository(
    store: LocalProtectionStore,
    fileStore: ComprobanteFileStore,
): ComprobanteRepository =
    LocalComprobanteRepositoryImpl()

/**
 * Factory: crea un historial de operaciones borradas local.
 */
fun createLocalDeletedOperationHistoryRepository(): DeletedOperationHistoryRepository =
    LocalDeletedOperationHistoryRepositoryImpl()
