package com.agendaqr.destinations.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.composefluent.FluentTheme
import io.github.composefluent.component.Button
import io.github.composefluent.component.FluentDialog
import io.github.composefluent.component.ProgressRing
import io.github.composefluent.component.Text
import com.agendaqr.destinations.domain.*

@Composable
@Composable
internal fun ComprobanteViewerDialog(
    state: OperationsUiState,
    receipt: Comprobante,
    viewModel: OperationsViewModel,
    appHosts: AppHosts? = null,
) {
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var deleteDoneEvent by remember { mutableStateOf<Any?>(null) }

    if (showDeleteConfirm) {
        FluentDialog(
            visible = true,
            content = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(text = AppStrings.EliminarComprobante)
                    Button(
                        onClick = {
                            showDeleteConfirm = false
                            deleteDoneEvent = Any()
                            viewModel.onAction(OperationAction.DeleteComprobante(receipt.id))
                        },
                    ) {
                        Text(text = AppStrings.Eliminar)
                    }
                    Button(onClick = { showDeleteConfirm = false }) {
                        Text(text = AppStrings.Cancelar)
                    }
                }
            },
        )
        return
    }
    val bytes = state.openedComprobanteBytes

    FluentDialog(
        visible = true,
        content = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(text = formatDate(receipt.createdAt), style = FluentTheme.typography.caption)
                Text(text = AppStrings.Origen + receiptProvenanceLabel(receipt.provenance), style = FluentTheme.typography.caption)
                when {
                    state.isLoadingComprobante -> {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            ProgressRing(modifier = Modifier.size(24.dp))
                        }
                    }
                    bytes != null -> {
                        ComprobantePreview(bytes, receipt.mimeType)
                        Button(
                            onClick = { shareComprobante(bytes, receipt.extension.orEmpty(), receipt.mimeType) },
                            modifier = Modifier,
                        ) {
                            Text(text = AppStrings.Compartir)
                        }
                    }
                }
            }
        },
    )
}
