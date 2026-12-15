package com.agendaqr.destinations.data

import com.agendaqr.destinations.domain.*
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

private class MapLocalJsonStore : LocalJsonStore {
    private val values = mutableMapOf<String, String>()
    override fun read(key: String): String? = values[key]
    override fun write(key: String, value: String) { values[key] = value }
    override fun remove(key: String) { values.remove(key) }
}

private fun destination(id: String = "dest-1") = Destination(
    id = id,
    name = "Destino $id",
    qr = QrAsset(encoded = "qr-$id"),
    createdAt = 100L,
    updatedAt = 100L,
)

private fun operation(id: String = "op-1") = Operation(
    id = id,
    type = OperationType.PAGO,
    occurredAt = 100L,
    createdAt = 100L,
)

private fun context(id: String = "ctx-1") = Context(
    id = id,
    name = "Contexto $id",
    createdAt = 100L,
    updatedAt = 100L,
)

private fun comprobante(id: String = "rc-1") = Comprobante(
    id = id,
    file = "$id.png",
    createdAt = 100L,
    updatedAt = 100L,
)

private fun history() = DeletedOperationHistory(
    date = 100L,
    type = OperationType.PAGO,
    amount = "500",
    personOrEntity = "Tienda",
)

class LocalRepositoriesTest {

    @Test
    fun destination_save_and_get() = runTest {
        LocalProfileScope.activate("profile-1")
        val store = MapLocalJsonStore()
        val repository = LocalDestinationRepositoryImpl(store)

        repository.save(destination("dest-1"))
        val found = repository.get("dest-1")

        assertNotNull(found)
        assertEquals("dest-1", found!!.id)
        assertEquals("Destino dest-1", found.name)
    }

    @Test
    fun destination_update_existing() = runTest {
        LocalProfileScope.activate("profile-1")
        val store = MapLocalJsonStore()
        val repository = LocalDestinationRepositoryImpl(store)

        repository.save(destination("dest-1"))
        repository.save(destination("dest-1").copy(name = "Renombrado", updatedAt = 200L))

        val found = repository.get("dest-1")
        assertEquals("Renombrado", found!!.name)
        assertEquals(200L, found.updatedAt)
        // No duplicó: un solo elemento
        assertEquals(1, repository.observe().first().size)
    }

    @Test
    fun destination_delete() = runTest {
        LocalProfileScope.activate("profile-1")
        val store = MapLocalJsonStore()
        val repository = LocalDestinationRepositoryImpl(store)

        repository.save(destination("dest-1"))
        repository.save(destination("dest-2"))
        repository.delete("dest-1")

        assertNull(repository.get("dest-1"))
        assertNotNull(repository.get("dest-2"))
        assertEquals(1, repository.observe().first().size)
    }

    @Test
    fun destination_delete_nonexistent_is_noop() = runTest {
        LocalProfileScope.activate("profile-1")
        val store = MapLocalJsonStore()
        val repository = LocalDestinationRepositoryImpl(store)

        repository.delete("no-existe") // no debe lanzar
        assertEquals(0, repository.observe().first().size)
    }

    @Test
    fun destination_update_nonexistent_throws() = runTest {
        LocalProfileScope.activate("profile-1")
        val store = MapLocalJsonStore()
        val repository = LocalDestinationRepositoryImpl(store)

        assertFailsWith<IllegalStateException> {
            repository.update(destination("no-existe").copy(name = "x"))
        }
    }

    @Test
    fun observe_emits_changes() = runTest {
        LocalProfileScope.activate("profile-1")
        val store = MapLocalJsonStore()
        val repository = LocalDestinationRepositoryImpl(store)

        assertEquals(0, repository.observe().first().size)

        repository.save(destination("dest-1"))
        assertEquals(1, repository.observe().first().size)

        repository.save(destination("dest-2"))
        assertEquals(2, repository.observe().first().size)
    }

    @Test
    fun survives_repository_recreation() = runTest {
        LocalProfileScope.activate("profile-1")
        val store = MapLocalJsonStore()
        LocalDestinationRepositoryImpl(store).save(destination("dest-1"))

        // Nuevo repositorio sobre el mismo almacén: debe recuperar lo persistido.
        val repository = LocalDestinationRepositoryImpl(store)
        val found = repository.get("dest-1")
        assertNotNull(found)
        assertEquals("Destino dest-1", found!!.name)
    }

    @Test
    fun isolation_between_profiles() = runTest {
        LocalProfileScope.activate("profile-a")
        val storeA = MapLocalJsonStore()
        val repositoryA = LocalDestinationRepositoryImpl(storeA)
        repositoryA.save(destination("dest-a"))

        LocalProfileScope.activate("profile-b")
        val storeB = MapLocalJsonStore()
        val repositoryB = LocalDestinationRepositoryImpl(storeB)

        // El repositorio de profile-b no ve lo de profile-a.
        assertNull(repositoryB.get("dest-a"))
        assertEquals(0, repositoryB.observe().first().size)

        // Cada perfil guarda lo suyo.
        repositoryB.save(destination("dest-b"))
        assertEquals(1, repositoryB.observe().first().size)
        assertEquals("dest-b", repositoryB.get("dest-b")!!.id)
    }

    @Test
    fun operation_save_get_delete() = runTest {
        LocalProfileScope.activate("profile-1")
        val store = MapLocalJsonStore()
        val repository = LocalOperationRepositoryImpl(store)

        repository.save(operation("op-1"))
        assertEquals(OperationType.PAGO, repository.get("op-1")!!.type)
        repository.delete("op-1")
        assertNull(repository.get("op-1"))
    }

    @Test
    fun context_save_get_delete() = runTest {
        LocalProfileScope.activate("profile-1")
        val store = MapLocalJsonStore()
        val repository = LocalContextRepositoryImpl(store)

        repository.save(context("ctx-1"))
        assertEquals("Contexto ctx-1", repository.get("ctx-1")!!.name)
        repository.delete("ctx-1")
        assertNull(repository.get("ctx-1"))
    }

    @Test
    fun comprobante_save_get_delete() = runTest {
        LocalProfileScope.activate("profile-1")
        val store = MapLocalJsonStore()
        val repository = LocalComprobanteRepositoryImpl(store)

        repository.save(comprobante("rc-1"))
        assertEquals("rc-1.png", repository.get("rc-1")!!.file)
        repository.delete("rc-1")
        assertNull(repository.get("rc-1"))
    }

    @Test
    fun deleted_operation_history_save_and_observe() = runTest {
        LocalProfileScope.activate("profile-1")
        val store = MapLocalJsonStore()
        var clock = 1000L
        val repository = LocalDeletedOperationHistoryRepositoryImpl(
            store = store,
            baseKey = profileScopedKey("deleted_operations"),
            now = { clock },
        )

        repository.save(history())
        repository.save(history().copy(date = 2000L, amount = "700"))

        val all = repository.observe().first()
        assertEquals(2, all.size)
        assertTrue(all.any { it.amount == "500" })
        assertTrue(all.any { it.amount == "700" })
    }
}
