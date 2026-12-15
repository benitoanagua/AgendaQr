package com.agendaqr.destinations.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.agendaqr.core.ui.components.AqButton
import com.agendaqr.core.ui.components.AqButtonSize
import com.agendaqr.core.ui.components.AqButtonVariant
import com.agendaqr.core.ui.components.AqDockAction
import com.agendaqr.core.ui.components.AqMenuItem
import com.agendaqr.core.ui.components.AqScreen
import com.agendaqr.core.ui.components.AqSectionTitle
import com.agendaqr.core.ui.components.AqText
import com.agendaqr.core.ui.components.AqToastHost
import com.agendaqr.core.ui.theme.AqColor
import com.agendaqr.core.ui.theme.AqSize
import com.agendaqr.core.ui.theme.AqSpacing
import com.agendaqr.core.ui.theme.AqType
import com.agendaqr.core.ui.theme.AqWeight
import com.agendaqr.destinations.domain.Operation

/**
 * S11 — Resolución de ambigüedad.
 *
 * Muestra los candidatos de operación sugeridos para un comprobante entrante.
 * El usuario debe seleccionar uno antes de continuar; la selección no modifica
 * los datos hasta que se confirma con "Continuar".
 *
 * Nunca asocia automáticamente candidatos ambiguos.
 */
@Composable
internal fun ReceiptAmbiguityScreen(
    state: OperationsUiState,
    viewModel: OperationsViewModel,
    appHosts: AppHosts? = null,
    onBack: () -> Unit,
    candidateOperationIds: List<String>,
) {
    val incoming = state.pendingIncoming ?: return
    var selectedOperationId by remember { mutableStateOf<String?>(null) }

    val candidates = candidateOperationIds
        .mapNotNull { id -> state.operations.firstOrNull { it.id == id } }
        .sortedByDescending { it.occurredAt }

    val canContinue = selectedOperationId != null

    val toastHost = appHosts?.toastHost

    AqScreen(
        title = AppStrings.ACualCorresponde,
        onBack = onBack,
        backLabel = AppStrings.Volver,
        statusContent = appHosts?.status,
        bottomAction = {
            AqDockAction(
                label = AppStrings.Continuar,
                onClick = {
                    selectedOperationId?.let { id ->
                        viewModel.onAction(OperationAction.AssociateIncoming(id))
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = canContinue && !state.isSavingOperation,
                isLoading = state.isSavingOperation,
            )
        },
        toastHost = toastHost?.let { host -> { AqToastHost(host) } },
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(AqSpacing.Md),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Vista previa del comprobante entrante.
            ComprobantePreviewHost(
                bytes = incoming.bytes,
                mimeType = incoming.mimeType,
                modifier = Modifier.fillMaxWidth(),
            )

            // Nombre del archivo.
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(AqSize.Xs),
            ) {
                AqText(
                    text = incoming.mimeType?.takeIf { it.isNotBlank() } ?: AppStrings.TipoComprobante,
                    size = AqType.Body,
                    color = AqColor.TextPrimary,
                    fontWeight = AqWeight.SemiBold,
                )
            }

            // Candidatos para seleccionar.
            AqSectionTitle(text = AppStrings.SeleccionarOperacion)
            if (candidates.isEmpty()) {
                AqText(
                    text = AppStrings.noOperationsAvailable,
                    size = AqType.BodySm,
                    color = AqColor.TextSecondary,
                )
            } else {
                candidates.forEach { op ->
                    AqMenuItem(
                        title = op.personOrEntity
                            ?: op.concept
                            ?: AppStrings.TipoActividad,
                        subtitle = formatDate(op.occurredAt),
                        selected = selectedOperationId == op.id,
                        onClick = { selectedOperationId = op.id },
                    )
                }
            }

            // Guardar sin asociar (resultado legítimo).
            AqButton(
                label = AppStrings.GuardarSinAsociar,
                onClick = {
                    viewModel.onAction(OperationAction.SaveIncoming(openInbox = false, allowDuplicate = false))
                },
                variant = AqButtonVariant.Text,
                size = AqButtonSize.Medium,
                modifier = Modifier.fillMaxWidth(),
                enabled = !state.isSavingOperation,
                isLoading = state.isSavingOperation,
            )

            // Cancelar: abandona la intención sin guardar.
            AqButton(
                label = AppStrings.Cancelar,
                onClick = {
                    viewModel.onAction(OperationAction.ClearIncoming)
                },
                variant = AqButtonVariant.Text,
                size = AqButtonSize.Medium,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
