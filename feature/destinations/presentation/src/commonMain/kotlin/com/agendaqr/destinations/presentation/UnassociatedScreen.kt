package com.agendaqr.destinations.presentation
import io.github.composefluent.icons.Icons

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.agendaqr.destinations.domain.Comprobante
import com.agendaqr.destinations.domain.ReceiptMatchKind
import com.agendaqr.destinations.presentation.OperationAction
import com.agendaqr.destinations.presentation.OperationsUiState
import com.agendaqr.destinations.presentation.OperationsViewModel
import io.github.composefluent.FluentTheme
import io.github.composefluent.component.Button
import io.github.composefluent.component.CheckBox
import io.github.composefluent.component.CommandBar
import io.github.composefluent.component.FluentDialog
import io.github.composefluent.component.SubtleButton
import io.github.composefluent.component.Icon
import io.github.composefluent.component.Text
import io.github.composefluent.icons.regular.AttachText
import io.github.composefluent.icons.regular.ChevronRight
import io.github.composefluent.icons.regular.QrCode

@Composable
internal fun UnassociatedScreen(
    state: OperationsUiState,
    viewModel: OperationsViewModel,
    appHosts: AppHosts? = null,
) {
    var selectedReceipt by remember { mutableStateOf<Comprobante?>(null) }
    var selectedReceiptIds by rememberSaveable { mutableStateOf(setOf<String>()) }
    var confirmarEliminarRecibo by remember { mutableStateOf(false) }
    val selectionMode = selectedReceiptIds.isNotEmpty()

    Column(modifier = Modifier.fillMaxSize()) {
        // —— Encabezado ——
        ScreenHeader(
            title = AppStrings.ComprobantesSinAsociar,
            onBack = null,
        )

        if (selectionMode) {
            CommandBar(
                expanded = false,
                onExpandedChanged = {},
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            ) {
                items(3) { index ->
                    when (index) {
                        0 -> {
                            Text(
                                text = "${selectedReceiptIds.size} ${AppStrings.Seleccionados}",
                                style = FluentTheme.typography.bodyStrong,
                            )
                        }
                        1 -> {
                            Button(
                                onClick = {
                                    selectedReceiptIds = if (selectedReceiptIds.size == state.unassociated.size) emptySet() else state.unassociated.map { it.id }.toSet()
                                },
                                modifier = Modifier.heightIn(min = 48.dp),
                            ) {
                                Text(text = if (selectedReceiptIds.size == state.unassociated.size) AppStrings.SeleccionarNinguno else AppStrings.SeleccionarTodo)
                            }
                        }
                        else -> {
                            Button(
                                onClick = { selectedReceiptIds = emptySet() },
                                modifier = Modifier.heightIn(min = 48.dp),
                            ) {
                                Text(text = AppStrings.CerrarSeleccion)
                            }
                        }
                    }
                }
            }
        }

        // —— Lista ——
        if (state.unassociated.isEmpty()) {
            EmptyState(
                imageVector = Icons.Regular.QrCode,
                title = AppStrings.noUnassociatedReceipts,
                description = AppStrings.shareFromAnotherAppHint,
                modifier = Modifier.weight(1f),
            )
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth().testTag("list-body"),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            ) {
                itemsIndexed(state.unassociated) { index, receipt ->
                    UnassociatedItem(
                        receipt = receipt,
                        index = index,
                        total = state.unassociated.size,
                        selectionMode = selectionMode,
                        selected = selectedReceiptIds.contains(receipt.id),
                        onToggle = { selectedReceiptIds = if (selectedReceiptIds.contains(receipt.id)) selectedReceiptIds - receipt.id else selectedReceiptIds + receipt.id },
                        onClick = { selectedReceipt = receipt },
                        onLongClick = { selectedReceiptIds = setOf(receipt.id) },
                    )
                }
            }
        }

        if (selectionMode) {
            Button(
                onClick = { confirmarEliminarRecibo = true },
                disabled = selectedReceiptIds.isEmpty(),
                modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 8.dp).heightIn(min = 48.dp),
            ) {
                Text(text = AppStrings.EliminarComprobante + " (" + selectedReceiptIds.size + ")")
            }
        }
    }

    // —— Diálogo: asociar recibo seleccionado ——
    selectedReceipt?.let { receipt ->
        val suggestion = viewModel.receiptSuggestion(receipt.id)
        val candidateOperations = suggestion?.operationIds.orEmpty()
            .mapNotNull { id -> state.operations.firstOrNull { it.id == id } }
            .ifEmpty { state.operations }

        FluentDialog(
            visible = true,
            content = {
                Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    when {
                        suggestion == null -> Text(text = AppStrings.analyzingReceipt)
                        suggestion.kind == ReceiptMatchKind.NONE -> {
                            Text(text = AppStrings.noAutomaticMatch)
                            if (candidateOperations.isEmpty()) {
                                Text(text = AppStrings.noOperationsAvailable)
                            } else {
                                SectionHeading(text = AppStrings.SeleccionarOperacion)
                                candidateOperations.forEach { operation ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = operationTypeLabel(operation.type) + " · " + formatDate(operation.occurredAt),
                                            modifier = Modifier.weight(1f),
                                        )
                                        Button(modifier = Modifier.heightIn(min = 48.dp), onClick = {
                                            selectedReceipt = null
                                            viewModel.onAction(OperationAction.Associate(receipt.id, operation.id))
                                        }) {
                                            Text(text = AppStrings.Continuar)
                                        }
                                    }
                                }
                            }
                        }
                        candidateOperations.isEmpty() -> Text(text = AppStrings.LasOperacionesCandidatasYaNo)
                        else -> {
                            SectionHeading(text = AppStrings.SeleccionarOperacion)
                            candidateOperations.forEach { operation ->
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = operationTypeLabel(operation.type) + " · " + formatDate(operation.occurredAt),
                                        modifier = Modifier.weight(1f),
                                    )
                                    Button(modifier = Modifier.heightIn(min = 48.dp), onClick = {
                                        selectedReceipt = null
                                        viewModel.onAction(OperationAction.Associate(receipt.id, operation.id))
                                    }) {
                                        Text(text = AppStrings.Continuar)
                                    }
                                }
                            }
                        }
                    }
                }
            },
        )
    }

    if (confirmarEliminarRecibo) {
        val plural = if (selectedReceiptIds.size == 1) AppStrings.ComprobanteSingular else AppStrings.ComprobantesPlural
        FluentDialog(
            visible = true,
            content = {
                Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text = AppStrings.irreversibleActionWarning + "\n" + selectedReceiptIds.size + " " + plural)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                    ) {
                        SubtleButton(onClick = { confirmarEliminarRecibo = false }) {
                            Text(text = AppStrings.Cancelar)
                        }
                        Button(onClick = {
                            selectedReceiptIds.toList().forEach { id ->
                                viewModel.onAction(OperationAction.DeleteComprobante(id))
                            }
                            selectedReceiptIds = emptySet()
                            confirmarEliminarRecibo = false
                        }) {
                            Text(text = AppStrings.Eliminar)
                        }
                    }
                }
            },
        )
    }
}

/** Fila de comprobante sin asociar: clic abre la asociación, largo toque entra en selección. */
@Composable
private fun UnassociatedItem(
    receipt: Comprobante,
    index: Int,
    total: Int,
    selectionMode: Boolean,
    selected: Boolean,
    onToggle: (() -> Unit)? = null,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
) {
    val isPdf = receipt.mimeType?.contains("pdf", ignoreCase = true) == true
    @OptIn(ExperimentalFoundationApi::class)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp)
            .combinedClickable(
                onClick = { if (!selectionMode) onClick() },
                onLongClick = if (selectionMode) null else onLongClick,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (selectionMode) {
            CheckBox(
                checked = selected,
                label = "",
                onCheckStateChange = { onToggle?.invoke() },
            )
        } else {
            val contentDesc = if (isPdf) AppStrings.PdfAdjuntoSinVistaPrevia else AppStrings.VistaPreviaNoDisponible
            Icon(
                imageVector = if (isPdf) Icons.Regular.AttachText else Icons.Regular.QrCode,
                contentDescription = contentDesc,
                modifier = Modifier.size(24.dp),
            )
        }
        Column(modifier = Modifier.weight(1f).padding(start = 12.dp)) {
            Text(text = receipt.file.takeIf { it.isNotBlank() } ?: AppStrings.ElementoImportado, style = FluentTheme.typography.bodyStrong)
            Text(
                text = if (isPdf) AppStrings.PdfAdjuntoSinVistaPrevia else AppStrings.VistaPreviaNoDisponible,
                style = FluentTheme.typography.caption,
                color = FluentTheme.colors.text.text.secondary,
            )
        }
    }
    if (index < total - 1) {
        Divider(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp))
    }
    // —— Acción primaria de la fila (fuera de selección) ——
    if (!selectionMode) {
        Button(
            onClick = onClick,
            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 4.dp).heightIn(min = 48.dp),
        ) {
            Text(text = AppStrings.createOperationFromThis)
        }
    }
}
