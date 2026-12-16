package com.agendaqr.destinations.presentation

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import io.github.composefluent.FluentTheme
import io.github.composefluent.darkColors
import io.github.composefluent.lightColors
import com.agendaqr.destinations.domain.AssociateComprobanteToOperationUseCase
import com.agendaqr.destinations.domain.Comprobante
import com.agendaqr.destinations.domain.ComprobanteFileStore
import com.agendaqr.destinations.domain.ComprobanteRepository
import com.agendaqr.destinations.domain.Context
import com.agendaqr.destinations.domain.ContextRepository
import com.agendaqr.destinations.domain.DeleteComprobanteUseCase
import com.agendaqr.destinations.domain.DeleteOperationWithHistoryUseCase
import com.agendaqr.destinations.domain.DeletedOperationHistory
import com.agendaqr.destinations.domain.DeletedOperationHistoryRepository
import com.agendaqr.destinations.domain.FindDuplicateComprobantesUseCase
import com.agendaqr.destinations.domain.GetComprobanteUseCase
import com.agendaqr.destinations.domain.GetOperationUseCase
import com.agendaqr.destinations.domain.ObserveContextsUseCase
import com.agendaqr.destinations.domain.ObserveOperationComprobantesUseCase
import com.agendaqr.destinations.domain.ObserveOperationsUseCase
import com.agendaqr.destinations.domain.ObserveUnassociatedComprobantesUseCase
import com.agendaqr.destinations.domain.Operation
import com.agendaqr.destinations.domain.OperationRepository
import com.agendaqr.destinations.domain.SaveComprobanteUseCase
import com.agendaqr.destinations.domain.SaveOperationUseCase
import com.agendaqr.destinations.domain.SuggestReceiptAssociationUseCase
import com.agendaqr.destinations.domain.UnassociateComprobanteUseCase
import com.agendaqr.destinations.domain.UpdateOperationUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.assertTrue

/**
 * Reproducción U-08: salir del editor con cambios escritos no pide
 * confirmación; el borrador se pierde en silencio. Este test falla con
 * el comportamiento actual (no existe "¿Descartar cambios?") y pasa
 * cuando el Back con `dirty` muestra el diálogo de descarte.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class UxDiscardReproductionTest {

    @get:Rule
    val compose = createComposeRule()

    @Test
    fun back_with_unsaved_changes_asks_for_discard_confirmation() {
        val operations = FakeOperations()
        val vm = viewModel(operations)
        vm.onAction(OperationAction.New)
        compose.setContent {
            FluentTheme {
                val state by vm.state.collectAsState()
                OperationEditorScreen(
                    state = state,
                    viewModel = vm,
                    existing = null,
                )
            }
        }
        compose.waitForIdle()
        // Escribir un importe: el editor queda "sucio".
        compose.onNodeWithText(AppStrings.LabelMonto)
            .performTextInput("120")
        compose.waitForIdle()
        // Volver atrás con cambios sin guardar.
        vm.onAction(OperationAction.Back)
        compose.waitForIdle()
        // U-08: debe pedir confirmación en vez de navegar en silencio.
        compose.onNodeWithText("¿Descartar cambios?").assertExists()
        // Confirmar descarta y navega a la lista.
        compose.onNodeWithText(AppStrings.Descartar).performClick()
        compose.waitForIdle()
        assertTrue(vm.state.value.route is OperationRoute.List)
        compose.onNodeWithText("¿Descartar cambios?").assertDoesNotExist()
    }

    @Test
    fun back_without_changes_navigates_immediately() {
        val operations = FakeOperations()
        val vm = viewModel(operations)
        vm.onAction(OperationAction.New)
        compose.setContent {
            FluentTheme {
                val state by vm.state.collectAsState()
                OperationEditorScreen(
                    state = state,
                    viewModel = vm,
                    existing = null,
                )
            }
        }
        compose.waitForIdle()
        // Sin cambios: Back inmediato, sin confirmación.
        vm.onAction(OperationAction.Back)
        compose.waitForIdle()
        assertTrue(vm.state.value.route is OperationRoute.List)
        compose.onNodeWithText("¿Descartar cambios?").assertDoesNotExist()
    }

    @Test
    fun dismissing_the_prompt_keeps_editing() {
        val operations = FakeOperations()
        val vm = viewModel(operations)
        vm.onAction(OperationAction.New)
        compose.setContent {
            FluentTheme {
                val state by vm.state.collectAsState()
                OperationEditorScreen(
                    state = state,
                    viewModel = vm,
                    existing = null,
                )
            }
        }
        compose.waitForIdle()
        compose.onNodeWithText(AppStrings.LabelMonto)
            .performTextInput("120")
        compose.waitForIdle()
        vm.onAction(OperationAction.Back)
        compose.waitForIdle()
        compose.onNodeWithText(AppStrings.SeguirEditando).performClick()
        compose.waitForIdle()
        // Sigue en el editor, con el borrador intacto.
        assertTrue(vm.state.value.route is OperationRoute.New)
        compose.onNodeWithText("¿Descartar cambios?").assertDoesNotExist()
    }

    private fun viewModel(operations: FakeOperations): OperationsViewModel {
        val receipts = FakeReceipts()
        val contexts = FakeContexts()
        val files = NoopFiles()
        val history = FakeHistory()
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
        return OperationsViewModel(
            observeOperations = ObserveOperationsUseCase(operations),
            observeContexts = ObserveContextsUseCase(contexts),
            observeUnassociated = ObserveUnassociatedComprobantesUseCase(receipts),
            observeOperationComprobantes = ObserveOperationComprobantesUseCase(receipts),
            getOperation = GetOperationUseCase(operations),
            saveOperation = SaveOperationUseCase(operations),
            updateOperation = UpdateOperationUseCase(operations),
            deleteOperation = DeleteOperationWithHistoryUseCase(operations, receipts, files, history),
            associate = AssociateComprobanteToOperationUseCase(operations, receipts),
            unassociate = UnassociateComprobanteUseCase(receipts),
            saveComprobante = SaveComprobanteUseCase(receipts, files),
            findDuplicates = FindDuplicateComprobantesUseCase(receipts, files),
            getComprobante = GetComprobanteUseCase(receipts),
            suggestReceiptAssociation = SuggestReceiptAssociationUseCase(receipts, operations),
            deleteComprobante = DeleteComprobanteUseCase(receipts, files),
            comprobanteFiles = files,
            scope = scope,
        )
    }

    private class FakeOperations : OperationRepository {
        private val state = MutableStateFlow<List<Operation>>(emptyList())
        override fun observe(): Flow<List<Operation>> = state
        override suspend fun get(id: String) = state.value.firstOrNull { it.id == id }
        override suspend fun save(operation: Operation) {
            state.value = state.value + operation
        }
        override suspend fun update(operation: Operation) {
            state.value = state.value.map { if (it.id == operation.id) operation else it }
        }
        override suspend fun delete(id: String) {
            state.value = state.value.filterNot { it.id == id }
        }
    }

    private class FakeReceipts : ComprobanteRepository {
        private val state = MutableStateFlow<List<Comprobante>>(emptyList())
        override fun observe(): Flow<List<Comprobante>> = state
        override suspend fun get(id: String) = state.value.firstOrNull { it.id == id }
        override suspend fun save(comprobante: Comprobante) {
            state.value = state.value + comprobante
        }
        override suspend fun update(comprobante: Comprobante) {
            state.value = state.value.map { if (it.id == comprobante.id) comprobante else it }
        }
        override suspend fun delete(id: String) {
            state.value = state.value.filterNot { it.id == id }
        }
    }

    private class FakeContexts : ContextRepository {
        private val state = MutableStateFlow<List<Context>>(emptyList())
        override fun observe(): Flow<List<Context>> = state
        override suspend fun get(id: String) = state.value.firstOrNull { it.id == id }
        override suspend fun save(context: Context) {
            state.value = state.value + context
        }
        override suspend fun update(context: Context) {
            state.value = state.value.map { if (it.id == context.id) context else it }
        }
        override suspend fun delete(id: String) {
            state.value = state.value.filterNot { it.id == id }
        }
    }

    private class NoopFiles : ComprobanteFileStore {
        override suspend fun save(id: String, bytes: ByteArray, extension: String) = "file://$id.$extension"
        override suspend fun read(file: String): ByteArray? = null
        override suspend fun delete(file: String) = Unit
    }

    private class FakeHistory : DeletedOperationHistoryRepository {
        private val state = MutableStateFlow<List<DeletedOperationHistory>>(emptyList())
        override fun observe(): Flow<List<DeletedOperationHistory>> = state
        override suspend fun save(history: DeletedOperationHistory) {
            state.value = state.value + history
        }
    }
}
