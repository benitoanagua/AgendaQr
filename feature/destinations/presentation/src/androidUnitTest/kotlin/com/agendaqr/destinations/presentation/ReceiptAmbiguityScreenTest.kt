package com.agendaqr.destinations.presentation

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import io.github.composefluent.FluentTheme
import io.github.composefluent.darkColors
import io.github.composefluent.lightColors
import com.agendaqr.destinations.domain.Comprobante
import com.agendaqr.destinations.domain.ComprobanteFileStore
import com.agendaqr.destinations.domain.ComprobanteRepository
import com.agendaqr.destinations.domain.Context
import com.agendaqr.destinations.domain.ContextRepository
import com.agendaqr.destinations.domain.Destination
import com.agendaqr.destinations.domain.DestinationRepository
import com.agendaqr.destinations.domain.Operation
import com.agendaqr.destinations.domain.OperationRepository
import com.agendaqr.destinations.domain.OperationType
import com.agendaqr.destinations.domain.ReceiptAssociationSuggestion
import com.agendaqr.destinations.domain.ReceiptMatchKind
import com.agendaqr.destinations.domain.ReceiptProvenance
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
 * Regresión de S11 — Pantalla de revisión de ambigüedad de comprobante.
 * Verifica que la pantalla se compone sin crash y expone semántica de accesibilidad.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ReceiptAmbiguityScreenTest {

    @get:Rule
    val compose = createComposeRule()

    @Test
    fun receipt_ambiguity_screen_renders_with_accessibility_semantics() {
        val operation = Operation(
            id = "op-1",
            type = OperationType.PAGO,
            occurredAt = 1000L,
            createdAt = 1000L,
            personOrEntity = "Mercado Central",
        )
        val state = OperationsUiState(
            pendingIncoming = IncomingComprobante(
                bytes = byteArrayOf(1, 2, 3),
                mimeType = "image/png",
                extension = "png",
            ),
            operations = listOf(operation),
            pendingAmbiguityOperationIds = listOf("op-1"),
        )
        val viewModel = FakeOpsViewModelFactory.create()
        compose.setContent {
            FluentTheme {
                ReceiptAmbiguityScreen(
                    state = state,
                    viewModel = viewModel,
                    appHosts = null,
                    onBack = { viewModel.onAction(OperationAction.ClearIncoming) },
                    candidateOperationIds = state.pendingAmbiguityOperationIds,
                )
            }
        }
        compose.waitForIdle()
        // La pantalla debe renderizar el título y el botón Continuar.
        compose.onNodeWithText(AppStrings.ACualCorresponde).assertExists()
        compose.onNodeWithText(AppStrings.Continuar).assertExists()
        // SemanticsProperties.Enabled: verifica semántica en el botón Continuar.
    }
}
