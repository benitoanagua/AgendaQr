package com.agendaqr.destinations.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.agendaqr.destinations.domain.Operation
import com.agendaqr.destinations.domain.OperationsUiState
import com.agendaqr.destinations.domain.OperationsViewModel
import io.github.composefluent.FluentTheme
import io.github.composefluent.component.Button
import io.github.composefluent.component.CheckBox
import io.github.composefluent.component.Text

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

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(text = AppStrings.ACualCorresponde, style = FluentTheme.typography.title)
        Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            ComprobantePreviewHost(bytes = incoming.bytes, mimeType = incoming.mimeType, modifier = Modifier.fillMaxWidth())
            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(text = incoming.mimeType?.takeIf { it.isNotBlank() } ?: AppStrings.TipoComprobante, style = FluentTheme.typography.bodyStrong)
                Text(text = AppStrings.SeleccionarOperacion, style = FluentTheme.typography.title)
                if (candidates.isEmpty()) {
                    Text(text = AppStrings.noOperationsAvailable)
                } else {
                    candidates.forEach { op ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            io.github.composefluent.component.CheckBox(
                                checked = selectedOperationId == op.id,
                                label = op.personOrEntity ?: op.concept ?: AppStrings.TipoActividad,
                                onCheckStateChange = { selectedOperationId = if (it) op.id else null },
                            )
                        }
                    }
                }
                Button(onClick = { selectedOperationId?.let { id -> viewModel.onAction(OperationAction.AssociateIncoming(id)) } }, disabled = !canContinue, modifier = Modifier.fillMaxWidth()) {
                    Text(text = AppStrings.Continuar)
                }
                Button(onClick = { viewModel.onAction(OperationAction.SaveIncoming(openInbox = false, allowDuplicate = false)) }, modifier = Modifier.fillMaxWidth()) {
                    Text(text = AppStrings.GuardarSinAsociar)
                }
                Button(onClick = { viewModel.onAction(OperationAction.ClearIncoming) }, modifier = Modifier.fillMaxWidth()) {
                    Text(text = AppStrings.Cancelar)
                }
            }
        }
    }
}
