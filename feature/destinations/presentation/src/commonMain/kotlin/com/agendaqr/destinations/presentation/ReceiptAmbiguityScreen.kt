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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.agendaqr.destinations.domain.Operation
import com.agendaqr.destinations.presentation.OperationAction
import com.agendaqr.destinations.presentation.OperationsViewModel
import io.github.composefluent.FluentTheme
import io.github.composefluent.component.Button
import io.github.composefluent.component.CheckBox
import io.github.composefluent.component.Text
import io.github.composefluent.component.TextField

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

    Column(modifier = Modifier.fillMaxSize()) {
        // —— Encabezado ——
        androidx.compose.foundation.layout.Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BackButton(AppStrings.Volver, onBack)
            Text(
                text = AppStrings.ACualCorresponde,
                style = FluentTheme.typography.title,
                modifier = Modifier.semantics { heading() },
            )
        }

        // —— Vista previa del comprobante ——
        SurfaceContainer(
            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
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

        // —— Selección de la actividad ——
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            SectionHeading(text = AppStrings.SeleccionarOperacion)
            if (candidates.isEmpty()) {
                Text(text = AppStrings.noOperationsAvailable, style = FluentTheme.typography.body, color = FluentTheme.colors.text.text.secondary)
            } else {
                candidates.forEach { op ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        CheckBox(
                            checked = selectedOperationId == op.id,
                            label = op.personOrEntity ?: op.concept ?: AppStrings.TipoActividad,
                            onCheckStateChange = { selectedOperationId = if (it) op.id else null },
                        )
                    }
                }
            }

            Button(
                onClick = { selectedOperationId?.let { id -> viewModel.onAction(OperationAction.AssociateIncoming(id)) } },
                disabled = !canContinue,
                modifier = Modifier.fillMaxWidth().heightIn(min = 44.dp).primaryButtonSemantics(),
            ) {
                Text(text = AppStrings.Continuar)
            }

            Button(
                onClick = { viewModel.onAction(OperationAction.SaveIncoming(openInbox = false, allowDuplicate = false)) },
                modifier = Modifier.fillMaxWidth().heightIn(min = 44.dp),
            ) {
                Text(text = AppStrings.GuardarSinAsociar)
            }

            Button(
                onClick = { viewModel.onAction(OperationAction.ClearIncoming) },
                modifier = Modifier.fillMaxWidth().heightIn(min = 44.dp),
            ) {
                Text(text = AppStrings.Cancelar)
            }
        }
    }
}
