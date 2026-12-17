package com.agendaqr.destinations.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.agendaqr.destinations.domain.Operation
import com.agendaqr.destinations.presentation.OperationAction
import com.agendaqr.destinations.presentation.OperationsViewModel
import io.github.composefluent.FluentTheme
import io.github.composefluent.component.AccentButton
import io.github.composefluent.component.Button
import io.github.composefluent.component.SubtleButton
import io.github.composefluent.component.Text

@Composable
internal fun ReceiptReviewScreen(
    state: OperationsUiState,
    viewModel: OperationsViewModel,
    appHosts: AppHosts? = null,
    onBack: () -> Unit,
) {
    val incoming = state.pendingIncoming ?: return
    val duplicates = state.pendingDuplicates

    Column(modifier = Modifier.fillMaxSize()) {
        // —— Encabezado ——
        ScreenHeader(title = AppStrings.receiptReceivedTitle, onBack = onBack)

        // —— Vista previa del comprobante ——
        SurfaceContainer(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                ComprobantePreviewHost(bytes = incoming.bytes, mimeType = incoming.mimeType, modifier = Modifier.fillMaxWidth())
                Text(
                    text = incoming.mimeType?.takeIf { it.isNotBlank() } ?: AppStrings.TipoComprobante,
                    style = FluentTheme.typography.body,
                    color = FluentTheme.colors.text.text.secondary,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
        }

        // —— Acciones: una primaria + una secundaria por pantalla (S10) ——
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (duplicates.isNotEmpty()) {
                SectionHeading(text = AppStrings.PosiblesDuplicados)
                duplicates.forEach { duplicate ->
                    Text(
                        text = duplicate.file.substringAfterLast('/'),
                        style = FluentTheme.typography.body,
                    )
                }
                AccentButton(
                    onClick = { viewModel.onAction(OperationAction.SaveIncoming(openInbox = false, allowDuplicate = true)) },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).primaryButtonSemantics(),
                ) {
                    Text(text = AppStrings.GuardarDeTodosModos)
                }
            }

            SectionHeading(text = AppStrings.associateToExistingOperation)
            Button(
                onClick = { viewModel.onAction(OperationAction.CreateOperationFromIncoming) },
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            ) {
                Text(text = AppStrings.createOperationFromThis)
            }

            // Primaria de la pantalla: guardar el comprobante.
            AccentButton(
                onClick = { viewModel.onAction(OperationAction.SaveIncoming(openInbox = false, allowDuplicate = false)) },
                disabled = duplicates.isNotEmpty(),
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).primaryButtonSemantics(),
            ) {
                Text(text = AppStrings.Guardar)
            }

            // Secundaria: guardar sin asociar.
            SubtleButton(
                onClick = { viewModel.onAction(OperationAction.SaveIncoming(openInbox = false, allowDuplicate = false)) },
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            ) {
                Text(text = AppStrings.GuardarSinAsociar)
            }

            Button(
                onClick = { viewModel.onAction(OperationAction.ClearIncoming) },
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            ) {
                Text(text = AppStrings.Cancelar)
            }
        }
    }
}