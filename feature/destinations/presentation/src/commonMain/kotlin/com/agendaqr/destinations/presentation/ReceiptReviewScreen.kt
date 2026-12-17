package com.agendaqr.destinations.presentation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.composefluent.FluentTheme
import io.github.composefluent.icons.regular.SearchSquare
import io.github.composefluent.component.AccentButton
import io.github.composefluent.component.InfoBar
import io.github.composefluent.component.InfoBarSeverity
import io.github.composefluent.component.ProgressRing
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
    var selectedOperationId by remember(incoming.bytes) { mutableStateOf<String?>(null) }
    val saving = state.isSavingReceipt || state.isSavingOperation
    val selectedOperation = state.operations.firstOrNull { it.id == selectedOperationId }

    Column(modifier = Modifier.fillMaxSize()) {
        ScreenHeader(title = AppStrings.receiptReceivedTitle, onBack = onBack)

        state.error?.let { error ->
            InfoBar(
                title = { Text(text = error.what) },
                message = { Text(text = error.dataStatus) },
                severity = InfoBarSeverity.Critical,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        }

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                SurfaceContainer(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        ComprobantePreviewHost(
                            bytes = incoming.bytes,
                            mimeType = incoming.mimeType,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Text(
                            text = incoming.mimeType?.takeIf { it.isNotBlank() } ?: AppStrings.TipoComprobante,
                            style = FluentTheme.typography.caption,
                            color = FluentTheme.colors.text.text.secondary,
                            modifier = Modifier.padding(top = 8.dp),
                        )
                    }
                }
            }

            if (duplicates.isNotEmpty()) {
                item {
                    InfoBar(
                        title = { Text(text = AppStrings.PosiblesDuplicados) },
                        message = {
                            Text(text = duplicates.joinToString(separator = "\n") { it.file.substringAfterLast('/') })
                        },
                        severity = InfoBarSeverity.Warning,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    SectionHeading(text = AppStrings.associateToExistingOperation)
                    Text(
                        text = "Selecciona la actividad a la que pertenece este comprobante.",
                        style = FluentTheme.typography.body,
                        color = FluentTheme.colors.text.text.secondary,
                    )
                }
            }

            if (state.operations.isEmpty()) {
                item {
                    EmptyState(
                        imageVector = io.github.composefluent.icons.Icons.Regular.SearchSquare,
                        title = AppStrings.AunNoHayOperaciones,
                    )
                }
            } else {
                items(state.operations, key = { it.id }) { operation ->
                    val selected = operation.id == selectedOperationId
                    SurfaceContainer(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = !saving) { selectedOperationId = operation.id },
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = operationTitle(operation),
                                    style = FluentTheme.typography.bodyStrong,
                                )
                                Text(
                                    text = listOfNotNull(
                                        operationAmountText(operation),
                                        operation.currency,
                                        formatDate(operation.occurredAt),
                                    ).joinToString(" · "),
                                    style = FluentTheme.typography.caption,
                                    color = FluentTheme.colors.text.text.secondary,
                                )
                            }
                            if (selected) {
                                Text(
                                    text = "Seleccionada",
                                    style = FluentTheme.typography.caption,
                                    color = FluentTheme.colors.text.text.primary,
                                )
                            } else {
                                SubtleButton(
                                    onClick = { selectedOperationId = operation.id },
                                    disabled = saving,
                                ) {
                                    Text(text = "Seleccionar")
                                }
                            }
                        }
                    }
                }
            }

            item {
                SubtleButton(
                    onClick = { viewModel.onAction(OperationAction.CreateOperationFromIncoming) },
                    disabled = saving || duplicates.isNotEmpty(),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                ) {
                    Text(text = AppStrings.createOperationFromThis)
                }
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            AccentButton(
                onClick = {
                    selectedOperation?.let { viewModel.onAction(OperationAction.AssociateIncoming(it.id)) }
                },
                disabled = selectedOperation == null || saving || duplicates.isNotEmpty(),
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).primaryButtonSemantics(),
            ) {
                if (saving) {
                    ProgressRing(modifier = Modifier.padding(end = 8.dp))
                }
                Text(text = "Asociar comprobante")
            }
            SubtleButton(
                onClick = {
                    viewModel.onAction(
                        OperationAction.SaveIncoming(
                            openInbox = false,
                            allowDuplicate = duplicates.isNotEmpty(),
                        ),
                    )
                },
                disabled = saving,
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            ) {
                Text(
                    text = if (duplicates.isNotEmpty()) AppStrings.GuardarDeTodosModos
                    else AppStrings.GuardarSinAsociar,
                )
            }
            SubtleButton(
                onClick = { viewModel.onAction(OperationAction.ClearIncoming) },
                disabled = saving,
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            ) {
                Text(text = AppStrings.Cancelar)
            }
        }
    }
}
