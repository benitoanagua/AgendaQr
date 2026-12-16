package com.agendaqr.destinations.presentation
import io.github.composefluent.icons.Icons

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.ui.semantics.semantics
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.agendaqr.destinations.domain.Comprobante
import com.agendaqr.destinations.domain.PinPolicy
import com.agendaqr.destinations.domain.ReceiptMatchKind
import com.agendaqr.destinations.presentation.OperationAction
import com.agendaqr.destinations.presentation.OperationsUiState
import com.agendaqr.destinations.presentation.OperationsViewModel
import io.github.composefluent.FluentTheme
import io.github.composefluent.component.Button
import io.github.composefluent.component.CheckBox
import io.github.composefluent.component.FluentDialog
import io.github.composefluent.component.Icon
import io.github.composefluent.component.Text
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

    Column(modifier = Modifier.fillMaxSize().background(FluentTheme.colors.background.solid.base)) {
        Text(text = AppStrings.ComprobantesSinAsociar, style = FluentTheme.typography.title)
        if (selectionMode) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(text = "${selectedReceiptIds.size} ${AppStrings.Seleccionados}", modifier = Modifier.weight(1f))
                Button(onClick = {
                    selectedReceiptIds = if (selectedReceiptIds.size == state.unassociated.size) emptySet() else state.unassociated.map { it.id }.toSet()
                }) {
                    Text(text = if (selectedReceiptIds.size == state.unassociated.size) AppStrings.SeleccionarNinguno else AppStrings.SeleccionarTodo)
                }
                Button(onClick = { selectedReceiptIds = emptySet() }) {
                    Text(text = AppStrings.CerrarSeleccion)
                }
            }
        }
        Column(modifier = Modifier.fillMaxWidth()) {
            if (state.unassociated.isEmpty()) {
                Column(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Icon(imageVector = Icons.Regular.QrCode, contentDescription = null)
                    Text(text = AppStrings.noUnassociatedReceipts)
                    Text(text = AppStrings.shareFromAnotherAppHint)
                }
            } else {
                Column(modifier = Modifier.fillMaxWidth().testTag("list-body")) {
                    state.unassociated.forEachIndexed { index, receipt ->
                        val isLast = index == state.unassociated.lastIndex
                        Column(modifier = Modifier.fillMaxWidth()) {
                            @OptIn(ExperimentalFoundationApi::class)
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                                    .semantics(mergeDescendants = true) {}
                                    .combinedClickable(
                                        onClick = {
                                            if (selectionMode) {
                                                selectedReceiptIds = if (selectedReceiptIds.contains(receipt.id)) selectedReceiptIds - receipt.id else selectedReceiptIds + receipt.id
                                            } else {
                                                selectedReceipt = receipt
                                            }
                                        },
                                        onLongClick = if (selectionMode) null else ({ selectedReceiptIds = setOf(receipt.id) } as (() -> Unit)),
                                        onLongClickLabel = AppStrings.SeleccionarComprobante,
                                    ),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                if (selectionMode) {
                                    CheckBox(
                                        checked = selectedReceiptIds.contains(receipt.id),
                                        label = "",
                                        onCheckStateChange = { checked ->
                                            selectedReceiptIds = if (checked) selectedReceiptIds + receipt.id else selectedReceiptIds - receipt.id
                                        },
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Regular.QrCode,
                                        contentDescription = if (receipt.mimeType?.contains("pdf", ignoreCase = true) == true) {
                                            AppStrings.PdfAdjuntoSinVistaPrevia
                                        } else {
                                            AppStrings.VistaPreviaNoDisponible
                                        },
                                    )
                                }
                                Text(text = receipt.file.takeIf { it.isNotBlank() } ?: AppStrings.ElementoImportado, modifier = Modifier.weight(1f))
                                if (!selectionMode) {
                                    Icon(imageVector = Icons.Regular.ChevronRight, contentDescription = null)
                                }
                            }
                            if (!selectionMode) {
                                Button(
                                    onClick = { viewModel.onAction(OperationAction.CreateOperationFromReceipt(receipt.id)) },
                                    modifier = Modifier.padding(start = 16.dp, bottom = 4.dp),
                                ) {
                                    Text(text = AppStrings.createOperationFromThis)
                                }
                            }
                        }
                    }
                }
            }
        }

        if (selectionMode) {
            Button(
                onClick = { confirmarEliminarRecibo = true },
                disabled = selectedReceiptIds.isEmpty(),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(text = AppStrings.EliminarComprobante + " (" + selectedReceiptIds.size + ")")
            }
        }
    }

    selectedReceipt?.let { receipt ->
        val suggestion = viewModel.receiptSuggestion(receipt.id)
        val suggestedOperations = suggestion?.operationIds.orEmpty()
            .mapNotNull { id -> state.operations.firstOrNull { it.id == id } }
        val candidateOperations = suggestedOperations.ifEmpty { state.operations }

        FluentDialog(
            visible = true,
            content = {
                Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    when {
                        suggestion == null -> Text(text = AppStrings.analyzingReceipt)
                        suggestion.kind == ReceiptMatchKind.NONE -> {
                            Text(text = AppStrings.noAutomaticMatch)
                            if (candidateOperations.isEmpty()) {
                                Text(text = AppStrings.noOperationsAvailable)
                            } else {
                                CandidateOperationRows(candidateOperations) { operationId ->
                                    viewModel.onAction(OperationAction.Associate(receipt.id, operationId))
                                }
                            }
                        }
                        candidateOperations.isEmpty() -> Text(text = AppStrings.LasOperacionesCandidatasYaNo)
                        else -> CandidateOperationRows(candidateOperations) { operationId ->
                            viewModel.onAction(OperationAction.Associate(receipt.id, operationId))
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
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(text = AppStrings.irreversibleActionWarning + "\n" + selectedReceiptIds.size + " " + plural)
                    Button(onClick = {
                        selectedReceiptIds.toList().forEach { id ->
                            viewModel.onAction(OperationAction.DeleteComprobante(id))
                        }
                        selectedReceiptIds = emptySet()
                        confirmarEliminarRecibo = false
                    }) {
                        Text(text = AppStrings.Eliminar)
                    }
                    Button(onClick = { confirmarEliminarRecibo = false }) {
                        Text(text = AppStrings.Cancelar)
                    }
                }
            },
        )
    }
}

@Composable
private fun CandidateOperationRows(
    operations: List<com.agendaqr.destinations.domain.Operation>,
    onPick: (String) -> Unit,
) {
    operations.forEachIndexed { index, operation ->
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(text = operationTypeLabel(operation.type) + " · " + formatDate(operation.occurredAt), modifier = Modifier.weight(1f))
            Button(onClick = { onPick(operation.id) }) {
                Text(text = AppStrings.Continuar)
            }
        }
    }
}
