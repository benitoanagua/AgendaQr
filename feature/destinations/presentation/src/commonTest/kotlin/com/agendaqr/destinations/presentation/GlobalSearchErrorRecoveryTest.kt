package com.agendaqr.destinations.presentation

import com.agendaqr.destinations.domain.AgendaSearchQuery
import com.agendaqr.destinations.domain.AgendaSearchResultType
import com.agendaqr.destinations.domain.Comprobante
import com.agendaqr.destinations.domain.ComprobanteRepository
import com.agendaqr.destinations.domain.Context
import com.agendaqr.destinations.domain.ContextRepository
import com.agendaqr.destinations.domain.Destination
import com.agendaqr.destinations.domain.DestinationRepository
import com.agendaqr.destinations.domain.Operation
import com.agendaqr.destinations.domain.OperationRepository
import com.agendaqr.destinations.domain.SearchAgendaQrUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Regresión P0-04: el cierre de la alerta de error de búsqueda global debe
 * limpiar el error (espec. §10: todo error ofrece una acción y se recupera).
 * Antes de la corrección, `onDismiss = { }` dejaba el error permanente en
 * pantalla sin forma de recuperarse sin cerrar la superficie.
 */
class GlobalSearchErrorRecoveryTest {

    private suspend fun waitUntil(condition: suspend () -> Boolean) {
        repeat(200) {
            if (condition()) return
            delay(25)
        }
    }

    @Test
    fun error_desaparece_al_cerrar_la_alerta() = runBlocking {
        val vm = GlobalSearchViewModel(
            search = SearchAgendaQrUseCase(
                FailingContexts,
                DestinationsVacios,
                OperacionesVacias,
                ComprobantesVacios,
            ),
            scope = CoroutineScope(SupervisorJob() + Dispatchers.Default),
        )

        vm.onAction(GlobalSearchAction.QueryChanged("cualquier cosa"))
        waitUntil { vm.state.value.error != null }
        assertNotNull(vm.state.value.error, "una búsqueda fallida debe mostrar el error")
        assertTrue(!vm.state.value.isSearching, "ante error la búsqueda se detiene")

        vm.onAction(GlobalSearchAction.ClearError)
        assertNull(vm.state.value.error, "cerrar la alerta debe limpiar el error")
        assertTrue(!vm.state.value.isSearching, "la búsqueda ya no está en curso")
    }

    @Test
    fun consulta_se_conserva_despues_del_error_y_del_cierre() = runBlocking {
        val vm = GlobalSearchViewModel(
            search = SearchAgendaQrUseCase(
                FailingContexts,
                DestinationsVacios,
                OperacionesVacias,
                ComprobantesVacios,
            ),
            scope = CoroutineScope(SupervisorJob() + Dispatchers.Default),
        )

        vm.onAction(GlobalSearchAction.QueryChanged("consulta guardada"))
        waitUntil { vm.state.value.error != null }
        assertEquals("consulta guardada", vm.state.value.query)

        vm.onAction(GlobalSearchAction.ClearError)
        // El cierre del error no debe borrar la consulta: el usuario puede
        // reintentar sin volver a escribir.
        assertEquals("consulta guardada", vm.state.value.query)
        assertNull(vm.state.value.error)
    }

    // ------------------------------------------------------------------
    // Dobles mínimos
    // ------------------------------------------------------------------

    private object FailingContexts : ContextRepository {
        override fun observe(): Flow<List<Context>> = flow { throw RuntimeException("índice no disponible") }
        override suspend fun get(id: String) = throw UnsupportedOperationException()
        override suspend fun save(context: Context) = throw UnsupportedOperationException()
        override suspend fun update(context: Context) = throw UnsupportedOperationException()
        override suspend fun delete(id: String) = throw UnsupportedOperationException()
    }

    private object DestinationsVacios : DestinationRepository {
        private val state = MutableStateFlow<List<Destination>>(emptyList())
        override fun observe(): Flow<List<Destination>> = state
        override suspend fun get(id: String) = state.value.firstOrNull { it.id == id }
        override suspend fun save(destination: Destination) = Unit
        override suspend fun update(destination: Destination) = Unit
        override suspend fun delete(id: String) = Unit
    }

    private object OperacionesVacias : OperationRepository {
        private val state = MutableStateFlow<List<Operation>>(emptyList())
        override fun observe(): Flow<List<Operation>> = state
        override suspend fun get(id: String) = state.value.firstOrNull { it.id == id }
        override suspend fun save(operation: Operation) = Unit
        override suspend fun update(operation: Operation) = Unit
        override suspend fun delete(id: String) = Unit
    }

    private object ComprobantesVacios : ComprobanteRepository {
        private val state = MutableStateFlow<List<Comprobante>>(emptyList())
        override fun observe(): Flow<List<Comprobante>> = state
        override suspend fun get(id: String) = state.value.firstOrNull { it.id == id }
        override suspend fun save(comprobante: Comprobante) = Unit
        override suspend fun update(comprobante: Comprobante) = Unit
        override suspend fun delete(id: String) = Unit
    }

}
