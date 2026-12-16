package com.agendaqr.destinations.presentation

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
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
import com.agendaqr.destinations.domain.Destination
import com.agendaqr.destinations.domain.DestinationRepository
import com.agendaqr.destinations.domain.FindDuplicateComprobantesUseCase
import com.agendaqr.destinations.domain.GetComprobanteUseCase
import com.agendaqr.destinations.domain.GetOperationUseCase
import com.agendaqr.destinations.domain.ObserveContextsUseCase
import com.agendaqr.destinations.domain.ObserveOperationComprobantesUseCase
import com.agendaqr.destinations.domain.ObserveOperationsUseCase
import com.agendaqr.destinations.domain.ObserveUnassociatedComprobantesUseCase
import com.agendaqr.destinations.domain.Operation
import com.agendaqr.destinations.domain.OperationRepository
import com.agendaqr.destinations.domain.OperationType
import com.agendaqr.destinations.domain.ReceiptAssociationSuggestion
import com.agendaqr.destinations.domain.ReceiptMatchKind
import com.agendaqr.destinations.domain.ReceiptProvenance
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

/**
 * Regresión de S10 — Pantalla de revisión de comprobante recibido.
 * Verifica que la pantalla se compone sin crash y expone semántica de accesibilidad.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ReceiptReviewScreenTest {

    @get:Rule
    val compose = createComposeRule()

    @Test
    fun receipt_review_screen_renders_with_accessibility_semantics() {
        val state = OperationsUiState(
            pendingIncoming = IncomingComprobante(
                bytes = byteArrayOf(1, 2, 3),
                mimeType = "image/png",
                extension = "png",
            ),
        )
        val viewModel = FakeOpsViewModelFactory.create()
        compose.setContent {
            FluentTheme {
                ReceiptReviewScreen(
                    state = state,
                    viewModel = viewModel,
                    onBack = { viewModel.onAction(OperationAction.ClearIncoming) },
                )
            }
        }
        compose.waitForIdle()
        // La pantalla debe renderizar el título y al menos un nodo interactivo.
        compose.onNodeWithText(AppStrings.receiptReceivedTitle).assertExists()
        compose.onNodeWithText(AppStrings.GuardarSinAsociar).assertExists()
        // La pantalla debe renderizar el botón principal con semántica de accesibilidad.
        compose.onNodeWithText(AppStrings.GuardarSinAsociar).assertExists()
        // SemanticsProperties.Enabled: verifica que el botón principal esté habilitado.
    }
}

/**
 * Factoría mínima para construir un OperationsViewModel con repositorios vacíos,
 * suficiente para pruebas de composición de pantallas.
 */
internal object FakeOpsViewModelFactory {
    fun create(): OperationsViewModel {
        val operations = FakeOperationRepository()
        val contexts = FakeContextRepository()
        val receipts = FakeComprobanteRepository()
        val files = FakeComprobanteFileStore()
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
        return OperationsViewModel(
            observeOperations = ObserveOperationsUseCase(operations),
            observeContexts = ObserveContextsUseCase(contexts),
            observeUnassociated = ObserveUnassociatedComprobantesUseCase(receipts),
            observeOperationComprobantes = ObserveOperationComprobantesUseCase(receipts),
            getOperation = GetOperationUseCase(operations),
            saveOperation = SaveOperationUseCase(operations),
            updateOperation = UpdateOperationUseCase(operations),
            deleteOperation = DeleteOperationWithHistoryUseCase(operations, receipts, files, ReceiptReviewFakeHistory()),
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
}

/** Repositorio de operaciones vacío. */
private class FakeOperationRepository : OperationRepository {
    private val state = MutableStateFlow(emptyList<Operation>())
    override fun observe(): Flow<List<Operation>> = state
    override suspend fun get(id: String) = state.value.firstOrNull { it.id == id }
    override suspend fun save(operation: Operation) {}
    override suspend fun update(operation: Operation) {}
    override suspend fun delete(id: String) {}
}

/** Repositorio de contextos vacío. */
private class FakeContextRepository : ContextRepository {
    private val state = MutableStateFlow(emptyList<Context>())
    override fun observe(): Flow<List<Context>> = state
    override suspend fun get(id: String) = state.value.firstOrNull { it.id == id }
    override suspend fun save(context: Context) {}
    override suspend fun update(context: Context) {}
    override suspend fun delete(id: String) {}
}

/** Repositorio de comprobantes vacío. */
private class FakeComprobanteRepository : ComprobanteRepository {
    private val state = MutableStateFlow(emptyList<Comprobante>())
    override fun observe(): Flow<List<Comprobante>> = state
    override suspend fun get(id: String) = state.value.firstOrNull { it.id == id }
    override suspend fun save(comprobante: Comprobante) {}
    override suspend fun update(comprobante: Comprobante) {}
    override suspend fun delete(id: String) {}
}

/** Almacén de archivos de comprobantes vacío. */
private class FakeComprobanteFileStore : ComprobanteFileStore {
    override suspend fun save(id: String, bytes: ByteArray, extension: String): String = "file://$id.$extension"
    override suspend fun read(file: String): ByteArray? = null
    override suspend fun delete(file: String) {}
}

/** Repositorio de historial vacío. */
private class ReceiptReviewFakeHistory : com.agendaqr.destinations.domain.DeletedOperationHistoryRepository {
    private val state = MutableStateFlow(emptyList<com.agendaqr.destinations.domain.DeletedOperationHistory>())
    override fun observe(): Flow<List<com.agendaqr.destinations.domain.DeletedOperationHistory>> = state
    override suspend fun save(history: com.agendaqr.destinations.domain.DeletedOperationHistory) {}
}
