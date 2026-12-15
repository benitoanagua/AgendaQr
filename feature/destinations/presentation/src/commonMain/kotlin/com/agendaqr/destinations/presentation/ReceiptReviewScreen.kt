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
import com.agendaqr.core.ui.components.AqEditorialHeader
import com.agendaqr.core.ui.components.AqSectionTitle
import com.agendaqr.core.ui.components.AqScreen
import com.agendaqr.core.ui.components.AqText

import com.agendaqr.core.ui.components.AqToastHost
import com.agendaqr.core.ui.theme.AqColor
import com.agendaqr.core.ui.theme.AqSize
import com.agendaqr.core.ui.theme.AqSpacing
import com.agendaqr.core.ui.theme.AqType
import com.agendaqr.core.ui.theme.AqWeight

/**
 * S10 — Revisión de comprobante recibido.
 *
 * Muestra una vista previa del comprobante entrante, identifica posibles
 * duplicados y ofrece dos resultados legítimos: asociar a una actividad
 * existente o guardar sin asociar. Cancelar abandona la intención sin
 * guardar nada.
 *
 * Nunca asocia automáticamente candidatos ambiguos.
 */
@Composable
internal fun ReceiptReviewScreen(
    state: OperationsUiState,
    viewModel: OperationsViewModel,
    appHosts: AppHosts? = null,
    onBack: () -> Unit,
) {
    val incoming = state.pendingIncoming ?: return
    val duplicates = state.pendingDuplicates

    val toastHost = appHosts?.toastHost

    AqScreen(
        title = "",
        onBack = onBack,
        backLabel = AppStrings.Volver,
        statusContent = appHosts?.status,
        bottomAction = {
            AqDockAction(
                label = AppStrings.GuardarSinAsociar,
                onClick = {
                    viewModel.onAction(OperationAction.SaveIncoming(openInbox = false, allowDuplicate = false))
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !state.isSavingReceipt,
                isLoading = state.isSavingReceipt,
            )
        },
        toastHost = toastHost?.let { host -> { AqToastHost(host) } },
    ) {
        // §S10: header editorial con título y acciones del comprobante.
        AqEditorialHeader(
            title = AppStrings.receiptReceivedTitle,
            overflowActions = emptyList(),
            overflowLabel = "",
        )
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(AqSpacing.Md),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Vista previa del archivo recibido.
            ComprobantePreviewHost(
                bytes = incoming.bytes,
                mimeType = incoming.mimeType,
                modifier = Modifier.fillMaxWidth(),
            )

            // Nombre y tipo de archivo.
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

            // Duplicados detectados.
            if (duplicates.isNotEmpty()) {
                AqSectionTitle(text = AppStrings.PosiblesDuplicados)
                duplicates.forEach { duplicate ->
                    AqText(
                        text = duplicate.file.substringAfterLast('/'),
                        size = AqType.BodySm,
                        color = AqColor.TextSecondary,
                    )
                }
                AqButton(
                    label = AppStrings.GuardarDeTodosModos,
                    onClick = {
                        viewModel.onAction(OperationAction.SaveIncoming(openInbox = false, allowDuplicate = true))
                    },
                    variant = AqButtonVariant.Outline,
                    size = AqButtonSize.Medium,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !state.isSavingReceipt,
                    isLoading = state.isSavingReceipt,
                )
            }

            // Asociación a actividad existente.
            AqSectionTitle(text = AppStrings.associateToExistingOperation)

            AqButton(
                label = AppStrings.createOperationFromThis,
                onClick = {
                    viewModel.onAction(OperationAction.CreateOperationFromIncoming)
                },
                variant = AqButtonVariant.Outline,
                size = AqButtonSize.Medium,
                modifier = Modifier.fillMaxWidth(),
                enabled = !state.isSavingReceipt,
                isLoading = state.isSavingReceipt,
            )

            // Guardar sin asociar (resultado legítimo, secundario).
            AqButton(
                label = AppStrings.Guardar,
                onClick = {
                    viewModel.onAction(OperationAction.SaveIncoming(openInbox = false, allowDuplicate = false))
                },
                variant = AqButtonVariant.Text,
                size = AqButtonSize.Medium,
                modifier = Modifier.fillMaxWidth(),
                enabled = !state.isSavingReceipt && duplicates.isEmpty(),
                isLoading = state.isSavingReceipt,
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
