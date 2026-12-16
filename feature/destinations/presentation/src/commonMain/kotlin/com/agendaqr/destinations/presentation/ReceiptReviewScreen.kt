package com.agendaqr.destinations.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.agendaqr.destinations.domain.Operation
import io.github.composefluent.FluentTheme
import io.github.composefluent.component.Button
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
        BackButton(AppStrings.Volver, onBack)
        Text(text = AppStrings.receiptReceivedTitle, style = FluentTheme.typography.title)
        Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            ComprobantePreviewHost(bytes = incoming.bytes, mimeType = incoming.mimeType, modifier = Modifier.fillMaxWidth())
            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(text = incoming.mimeType?.takeIf { it.isNotBlank() } ?: AppStrings.TipoComprobante, style = FluentTheme.typography.bodyStrong)
                if (duplicates.isNotEmpty()) {
                    Text(text = AppStrings.PosiblesDuplicados, style = FluentTheme.typography.title)
                    duplicates.forEach { duplicate ->
                        Text(text = duplicate.file.substringAfterLast('/'))
                    }
                    Button(onClick = { viewModel.onAction(OperationAction.SaveIncoming(openInbox = false, allowDuplicate = true)) }, modifier = Modifier.fillMaxWidth()) {
                        Text(text = AppStrings.GuardarDeTodosModos)
                    }
                }
                Text(text = AppStrings.associateToExistingOperation, style = FluentTheme.typography.title)
                Button(onClick = { viewModel.onAction(OperationAction.CreateOperationFromIncoming) }, modifier = Modifier.fillMaxWidth()) {
                    Text(text = AppStrings.createOperationFromThis)
                }
                Button(onClick = { viewModel.onAction(OperationAction.SaveIncoming(openInbox = false, allowDuplicate = false)) }, modifier = Modifier.fillMaxWidth(), disabled = !duplicates.isEmpty()) {
                    Text(text = AppStrings.Guardar)
                }
                Button(onClick = { viewModel.onAction(OperationAction.SaveIncoming(openInbox = false, allowDuplicate = false)) }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                    Text(text = AppStrings.GuardarSinAsociar)
                }
                Button(onClick = { viewModel.onAction(OperationAction.ClearIncoming) }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                    Text(text = AppStrings.Cancelar)
                }
            }
        }
    }
}
