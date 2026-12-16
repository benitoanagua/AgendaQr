package com.agendaqr.destinations.presentation
import io.github.composefluent.icons.Icons

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.agendaqr.destinations.domain.*
import io.github.composefluent.FluentTheme
import io.github.composefluent.component.Button
import io.github.composefluent.component.FluentDialog
import io.github.composefluent.component.Icon
import io.github.composefluent.component.InfoBar
import io.github.composefluent.component.Text
import io.github.composefluent.component.TextField
import io.github.composefluent.icons.regular.ArrowTrendingDown
import io.github.composefluent.icons.regular.ArrowUpload
import io.github.composefluent.icons.regular.Wallet

@Composable
internal fun OperationTypeSelector(
    type: OperationType,
    onSelect: (OperationType) -> Unit,
    modifier: Modifier = Modifier,
) {
    io.github.composefluent.component.SegmentedControl(
        modifier = modifier,
        content = {
            SelectedSegmentButton(
                checked = type == OperationType.PAGO,
                onCheckedChanged = { onSelect(OperationType.PAGO) },
                icon = { Icon(imageVector = Icons.Regular.ArrowTrendingDown, contentDescription = null) },
                text = { Text(text = AppStrings.Pago) },
            )
            SelectedSegmentButton(
                checked = type == OperationType.COBRO,
                onCheckedChanged = { onSelect(OperationType.COBRO) },
                icon = { Icon(imageVector = Icons.Regular.ArrowUpload, contentDescription = null) },
                text = { Text(text = AppStrings.Cobro) },
            )
        },
    )
}

@Composable
internal fun OperationEditorScreen(
    state: OperationsUiState,
    viewModel: OperationsViewModel,
    existing: Operation?,
    appHosts: AppHosts? = null,
    onCreateCtx: (name: String, note: String?, iconKey: String?) -> Unit = { _, _, _ -> },
    justCreatedContextId: String? = null,
) {
    val editorKey = existing?.id ?: "new"
    var type by rememberSaveable(editorKey) { mutableStateOf(existing?.type ?: OperationType.PAGO) }
    var amount by rememberSaveable(editorKey) { mutableStateOf(existing?.amount.orEmpty()) }
    var amountEdited by rememberSaveable(editorKey) { mutableStateOf(false) }
    val initialCurrency = existing?.currency.orEmpty()
        .ifBlank { mostRecentCurrency(state.operations) }
    var currency by rememberSaveable(editorKey) { mutableStateOf(initialCurrency) }
    var currencyCustomOpen by rememberSaveable(editorKey) {
        mutableStateOf(initialCurrency.isNotBlank() && initialCurrency != AppStrings.MonedaBob && initialCurrency != AppStrings.MonedaUsd)
    }
    var person by rememberSaveable(editorKey) { mutableStateOf(existing?.personOrEntity.orEmpty()) }
    var concept by rememberSaveable(editorKey) { mutableStateOf(existing?.concept.orEmpty()) }
    var note by rememberSaveable(editorKey) { mutableStateOf(existing?.note.orEmpty()) }
    var showDetails by rememberSaveable(editorKey) {
        mutableStateOf(existing?.concept?.isNotBlank() == true || existing?.note?.isNotBlank() == true)
    }
    val initialOccurredAtMillis = rememberSaveable(editorKey) { existing?.occurredAt ?: com.agendaqr.destinations.domain.nowMillis() }
    var occurredAtMillis by rememberSaveable(editorKey, initialOccurredAtMillis) {
        mutableStateOf(initialOccurredAtMillis)
    }
    var contextSelection by rememberSaveable(editorKey, stateSaver = ContextSelectionSaver) {
        mutableStateOf(ContextSelection(contextId = existing?.contextId))
    }
    LaunchedEffect(justCreatedContextId) {
        justCreatedContextId?.let { id -> contextSelection = contextSelection.select(id) }
    }
    var showSensitiveConfirm by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    val saving = state.isSavingOperation
    val amountInvalid = amountEdited && !isValidAmount(amount)

    val dirty = type != (existing?.type ?: OperationType.PAGO) ||
        amount != existing?.amount.orEmpty() ||
        currency != initialCurrency ||
        person != existing?.personOrEntity.orEmpty() ||
        concept != existing?.concept.orEmpty() ||
        note != existing?.note.orEmpty() ||
        occurredAtMillis != initialOccurredAtMillis ||
        contextSelection.contextId != existing?.contextId
    LaunchedEffect(dirty) {
        viewModel.onAction(OperationAction.EditorDirtyChanged(dirty))
    }

    fun buildCandidate(at: Long): Operation = Operation(
        id = existing?.id ?: com.agendaqr.destinations.domain.newEntityId("operation"),
        type = type,
        occurredAt = at,
        createdAt = existing?.createdAt ?: com.agendaqr.destinations.domain.nowMillis(),
        updatedAt = existing?.updatedAt ?: com.agendaqr.destinations.domain.nowMillis(),
        amount = canonizeAmount(amount).trim().takeIf(String::isNotBlank),
        currency = currency.trim().takeIf(String::isNotBlank),
        personOrEntity = person.trim().takeIf(String::isNotBlank),
        destinationId = existing?.destinationId,
        concept = concept.trim().takeIf(String::isNotBlank),
        note = note.trim().takeIf(String::isNotBlank),
        contextId = contextSelection.contextId,
    )

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        BackButton(AppStrings.Volver) { viewModel.onAction(OperationAction.Back) }
        Text(
            text = if (existing == null) AppStrings.RegistrarOperacion else AppStrings.EditarOperacion,
            style = FluentTheme.typography.title,
        )

        state.error?.let { err ->
            InfoBar(
                title = { Text(text = err.display()) },
                message = { Text(text = "") },
                closeAction = { viewModel.onAction(OperationAction.ClearError) },
            )
        }

        io.github.composefluent.component.TextField(
            placeholder = { Text(text = AppStrings.LabelMonto) },
            value = amount,
            onValueChange = { amount = it; amountEdited = true },
            modifier = Modifier.fillMaxWidth().height(40.dp).testTag("aq-amount-input-visual"),
        )

        OperationTypeSelector(type = type, onSelect = { type = it })

        OperationCurrencySelector(
            currency = currency,
            customOpen = currencyCustomOpen,
            onCurrencyChange = { currency = it },
            onCustomOpenChange = { currencyCustomOpen = it },
        )

        OperationDateTimeSection(
            occurredAtMillis = occurredAtMillis,
            onChange = { occurredAtMillis = it },
        )

        OperationDetailsSection(
            person = person,
            onPersonChange = { person = it },
            operations = state.operations,
            contexts = state.contexts,
            contextSelection = contextSelection,
            onOpenContextPicker = { contextSelection = contextSelection.openPicker() },
        )

        Box(
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                .background(FluentTheme.colors.background.solid.base),
            contentAlignment = Alignment.TopStart,
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                io.github.composefluent.component.TextField(
                    value = concept,
                    onValueChange = { concept = it },
                    modifier = Modifier.fillMaxWidth(),
                )
                io.github.composefluent.component.TextField(
                    value = note,
                    onValueChange = { note = it },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 100.dp),
                )
            }
        }

        if (existing != null) {
            Button(
                onClick = { showDeleteConfirm = true },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(text = AppStrings.EliminarOperacion)
            }
        }

        Button(
            onClick = {
                if (isValidAmount(amount) && amount.length <= FieldLimits.Importe
                    && person.length <= FieldLimits.PersonaOEntidad
                    && concept.length <= FieldLimits.Concepto
                    && note.length <= FieldLimits.Nota) {
                    amountEdited = false
                    val at = occurredAtMillis
                    val candidate = buildCandidate(at)
                    if (existing == null) {
                        viewModel.onAction(
                            OperationAction.SaveNew(
                                type, at, canonizeAmount(amount), currency, person, null, concept, note, contextSelection.contextId, candidate.id,
                            ),
                        )
                    } else if (candidate.hasSensitiveChangesComparedTo(existing) && state.operationComprobantes.isNotEmpty()) {
                        showSensitiveConfirm = true
                    } else {
                        viewModel.onAction(OperationAction.Update(candidate))
                    }
                } else {
                    amountEdited = true
                }
            },
            disabled = saving,
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).primaryButtonSemantics(),
        ) {
            Text(text = if (saving) AppStrings.Guardando else if (existing == null) AppStrings.Guardar else AppStrings.GuardarCambios)
        }
    }

    if (state.discardPrompt) {
        FluentDialog(
            visible = true,
            content = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(text = AppStrings.DescartarCambios)
                    Button(
                        onClick = { viewModel.onAction(OperationAction.DiscardEditor) },
                    ) {
                        Text(text = AppStrings.Descartar)
                    }
                    Button(
                        onClick = { viewModel.onAction(OperationAction.DismissDiscardPrompt) },
                    ) {
                        Text(text = AppStrings.SeguirEditando)
                    }
                }
            },
        )
    }

    if (contextSelection.pickerOpen) {
        ContextPickerDialog(
            contexts = state.contexts,
            selection = contextSelection,
            onSelect = { id -> contextSelection = contextSelection.select(id) },
            onRemove = { contextSelection = contextSelection.removeContext() },
            onCancel = { contextSelection = contextSelection.cancelPicker() },
            onCreateCtx = onCreateCtx,
            justCreatedContextId = justCreatedContextId,
        )
    }

    if (showDeleteConfirm && existing != null) {
        FluentDialog(
            visible = true,
            content = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(text = AppStrings.EliminarOperacion)
                    Button(
                        onClick = {
                            showDeleteConfirm = false
                            viewModel.onAction(OperationAction.Delete(existing.id))
                        },
                    ) {
                        Text(text = AppStrings.Eliminar)
                    }
                    Button(
                        onClick = { showDeleteConfirm = false },
                    ) {
                        Text(text = AppStrings.Cancelar)
                    }
                }
            },
        )
    }

    if (showSensitiveConfirm) {
        FluentDialog(
            visible = true,
            content = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(text = AppStrings.changeOperationWithReceipts)
                    Button(
                        onClick = {
                            showSensitiveConfirm = false
                            viewModel.onAction(
                                OperationAction.Update(
                                    buildCandidate(occurredAtMillis),
                                    confirmedSensitiveChange = true,
                                ),
                            )
                        },
                    ) {
                        Text(text = AppStrings.GuardarCambio)
                    }
                    Button(
                        onClick = { showSensitiveConfirm = false },
                    ) {
                        Text(text = AppStrings.Cancelar)
                    }
                }
            },
        )
    }
}

private const val FieldAmount = "amount"
