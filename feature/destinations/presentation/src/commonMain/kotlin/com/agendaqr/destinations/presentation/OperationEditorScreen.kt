package com.agendaqr.destinations.presentation
import io.github.composefluent.icons.Icons

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.agendaqr.destinations.domain.*
import io.github.composefluent.FluentTheme
import io.github.composefluent.component.AccentButton
import io.github.composefluent.component.Button
import io.github.composefluent.component.FluentDialog
import io.github.composefluent.component.Icon
import io.github.composefluent.component.InfoBar
import io.github.composefluent.component.InfoBarSeverity
import io.github.composefluent.component.SelectorBar
import io.github.composefluent.component.SelectorBarItem
import io.github.composefluent.component.SubtleButton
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
    SelectorBar(
        modifier = modifier,
    ) {
        SelectorBarItem(
            selected = type == OperationType.PAGO,
            onSelectedChange = { onSelect(OperationType.PAGO) },
            modifier = Modifier
                .heightIn(min = 48.dp)
                .semantics { selected = type == OperationType.PAGO },
            text = { Text(text = AppStrings.Pago) },
            icon = { Icon(imageVector = Icons.Regular.ArrowTrendingDown, contentDescription = null) },
        )
        SelectorBarItem(
            selected = type == OperationType.COBRO,
            onSelectedChange = { onSelect(OperationType.COBRO) },
            modifier = Modifier
                .heightIn(min = 48.dp)
                .semantics { selected = type == OperationType.COBRO },
            text = { Text(text = AppStrings.Cobro) },
            icon = { Icon(imageVector = Icons.Regular.ArrowUpload, contentDescription = null) },
        )
    }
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
    var showDetails by rememberSaveable(editorKey) {
        mutableStateOf(existing?.concept?.isNotBlank() == true || existing?.note?.isNotBlank() == true)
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

    Column(modifier = Modifier.fillMaxSize()) {
        ScreenHeader(
            title = if (existing == null) AppStrings.RegistrarOperacion else AppStrings.EditarOperacion,
            leadIn = null,
            onBack = { viewModel.onAction(OperationAction.Back) },
        )
        Column(
            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            state.error?.let { err ->
            InfoBar(
                title = { Text(text = err.what) },
                message = { Text(text = err.dataStatus) },
                severity = InfoBarSeverity.Critical,
                modifier = Modifier.padding(horizontal = 16.dp),
                closeAction = {
                    Button(
                        onClick = { viewModel.onAction(OperationAction.ClearError) },
                        modifier = Modifier.buttonSemantics(AppStrings.Cerrar, onClick = { viewModel.onAction(OperationAction.ClearError) }),
                    ) {
                        Text(text = AppStrings.Cerrar)
                    }
                },
            )
        }

        // —— Grupo principal: monto + tipo ——
        SurfaceContainer(
            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                io.github.composefluent.component.TextField(
                    placeholder = { Text(text = AppStrings.LabelMonto) },
                    value = amount,
                    onValueChange = { amount = it; amountEdited = true },
                    singleLine = true,
                    keyboardOptions = amountKeyboard(),
                    keyboardActions = fieldKeyboardActions(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("aq-amount-input-visual")
                        .clickable(onClick = {})
                        .semantics { contentDescription = AppStrings.LabelMonto },
                    trailing = {
                        Text(
                            text = currency.takeIf { it.isNotBlank() } ?: AppStrings.MonedaBob,
                            style = FluentTheme.typography.bodyStrong,
                        )
                    },
                )
                if (amountInvalid) {
                    Text(
                        text = AppStrings.ImporteInvalido,
                        style = FluentTheme.typography.caption,
                        color = FluentTheme.colors.system.critical,
                    )
                }
                OperationTypeSelector(type = type, onSelect = { type = it })
            }
        }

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

        // —— Notas (divulgación progresiva) ——
        Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                SectionHeading(text = AppStrings.Notas)
                if (existing != null || concept.isNotBlank() || note.isNotBlank()) {
                    val detailsLabel = if (showDetails) AppStrings.VerMenos else AppStrings.MasDetalles
                    SubtleButton(
                        onClick = { showDetails = !showDetails },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .buttonSemantics(detailsLabel, onClick = { showDetails = !showDetails }),
                    ) {
                        Text(text = detailsLabel)
                    }
                }
            }
            if (showDetails) {
                SurfaceContainer(
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        io.github.composefluent.component.TextField(
                            header = { Text(text = AppStrings.LabelConcepto) },
                            value = concept,
                            onValueChange = { concept = it },
                            singleLine = true,
                            keyboardOptions = textKeyboard(),
                            keyboardActions = fieldKeyboardActions(),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        io.github.composefluent.component.TextField(
                            header = { Text(text = AppStrings.LabelNota) },
                            value = note,
                            onValueChange = { note = it },
                            modifier = Modifier.fillMaxWidth().heightIn(min = 80.dp),
                        )
                    }
                }
            }
        }

        if (existing != null) {
            SubtleButton(
                onClick = { showDeleteConfirm = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .buttonSemantics(AppStrings.EliminarOperacion, onClick = { showDeleteConfirm = true }),
            ) {
                Text(text = AppStrings.EliminarOperacion)
            }
        }

    }

        // —— Guardado: acción primaria (fija al pie, fuera del scroll) ——
        val saveButtonLabel = if (saving) AppStrings.Guardando else if (existing == null) AppStrings.Guardar else AppStrings.GuardarCambios
        AccentButton(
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
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .heightIn(min = 48.dp)
                .buttonSemantics(saveButtonLabel, onClick = {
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
                }, enabled = !saving),
        ) {
            Text(text = saveButtonLabel)
        }
    }

    if (state.discardPrompt) {
        FluentDialog(
            visible = true,
            content = {
                Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text = AppStrings.DescartarCambios)
                    Text(text = AppStrings.DescartarCambiosMensaje, style = FluentTheme.typography.body, color = FluentTheme.colors.text.text.secondary)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        SubtleButton(
                            onClick = { viewModel.onAction(OperationAction.DismissDiscardPrompt) },
                            modifier = Modifier.buttonSemantics(AppStrings.SeguirEditando, onClick = { viewModel.onAction(OperationAction.DismissDiscardPrompt) }),
                        ) {
                            Text(text = AppStrings.SeguirEditando)
                        }
                        Button(
                            onClick = { viewModel.onAction(OperationAction.DiscardEditor) },
                            modifier = Modifier.buttonSemantics(AppStrings.Descartar, onClick = { viewModel.onAction(OperationAction.DiscardEditor) }),
                        ) {
                            Text(text = AppStrings.Descartar)
                        }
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
                Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text = AppStrings.EliminarOperacion)
                    Text(text = AppStrings.irreversibleActionWarning, style = FluentTheme.typography.caption, color = FluentTheme.colors.text.text.secondary)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        SubtleButton(
                            onClick = { showDeleteConfirm = false },
                            modifier = Modifier.buttonSemantics(AppStrings.Cancelar, onClick = { showDeleteConfirm = false }),
                        ) { Text(text = AppStrings.Cancelar) }
                        Button(
                            onClick = {
                                showDeleteConfirm = false
                                viewModel.onAction(OperationAction.Delete(existing.id))
                            },
                            modifier = Modifier.buttonSemantics(
                                AppStrings.Eliminar,
                                onClick = {
                                    showDeleteConfirm = false
                                    viewModel.onAction(OperationAction.Delete(existing.id))
                                },
                            ),
                        ) {
                            Text(text = AppStrings.Eliminar)
                        }
                    }
                }
            },
        )
    }

    if (showSensitiveConfirm) {
        FluentDialog(
            visible = true,
            content = {
                Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text = AppStrings.changeOperationWithReceipts)
                    Text(text = AppStrings.sensitiveChangeWarning, style = FluentTheme.typography.body, color = FluentTheme.colors.text.text.secondary)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        SubtleButton(
                            onClick = { showSensitiveConfirm = false },
                            modifier = Modifier.buttonSemantics(AppStrings.Cancelar, onClick = { showSensitiveConfirm = false }),
                        ) { Text(text = AppStrings.Cancelar) }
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
                            modifier = Modifier.buttonSemantics(
                                AppStrings.GuardarCambio,
                                onClick = {
                                    showSensitiveConfirm = false
                                    viewModel.onAction(
                                        OperationAction.Update(
                                            buildCandidate(occurredAtMillis),
                                            confirmedSensitiveChange = true,
                                        ),
                                    )
                                },
                            ),
                        ) {
                            Text(text = AppStrings.GuardarCambio)
                        }
                    }
                }
            },
        )
    }
}

private const val FieldAmount = "amount"
