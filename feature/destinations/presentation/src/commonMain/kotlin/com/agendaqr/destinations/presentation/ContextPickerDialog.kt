package com.agendaqr.destinations.presentation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.agendaqr.destinations.domain.Context
import io.github.composefluent.component.AccentButton
import io.github.composefluent.component.Button
import io.github.composefluent.component.DialogSize
import io.github.composefluent.component.FluentDialog
import io.github.composefluent.component.Icon
import io.github.composefluent.component.SubtleButton
import io.github.composefluent.component.Text
import io.github.composefluent.component.TextField
import io.github.composefluent.icons.Icons
import io.github.composefluent.icons.regular.CheckmarkCircle

internal data class ContextSelection(
    val contextId: String? = null,
    val pickerOpen: Boolean = false,
) {
    fun openPicker(): ContextSelection = copy(pickerOpen = true)
    fun cancelPicker(): ContextSelection = copy(pickerOpen = false)
    fun select(id: String): ContextSelection = copy(pickerOpen = false, contextId = id)
    fun removeContext(): ContextSelection = copy(pickerOpen = false, contextId = null)
    val canRemove: Boolean get() = contextId != null
}

internal val ContextSelectionSaver: Saver<ContextSelection, Any> = listSaver(
    save = { selection -> listOf<Any>(selection.contextId.orEmpty(), selection.pickerOpen) },
    restore = { values ->
        ContextSelection(
            contextId = (values.getOrNull(0) as? String)?.takeIf { it.isNotEmpty() },
            pickerOpen = values.getOrNull(1) as? Boolean == true,
        )
    },
)

internal fun saveContextSelection(selection: ContextSelection): List<Any> =
    listOf(selection.contextId.orEmpty(), selection.pickerOpen)

internal fun restoreContextSelection(values: List<Any>): ContextSelection =
    ContextSelection(
        contextId = (values.getOrNull(0) as? String)?.takeIf { it.isNotEmpty() },
        pickerOpen = values.getOrNull(1) as? Boolean == true,
    )

@Composable
internal fun ContextPickerDialog(
    contexts: List<Context>,
    selection: ContextSelection,
    onSelect: (String) -> Unit,
    onRemove: () -> Unit,
    onCancel: () -> Unit,
    onCreateCtx: (name: String, note: String?, iconKey: String?) -> Unit,
    justCreatedContextId: String? = null,
) {
    var name by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var showCreateFields by remember { mutableStateOf(false) }

    FluentDialog(
        visible = true,
        size = DialogSize.Standard,
    ) {
        Column(
            modifier = Modifier
                .testTag("aq-modal-pane")
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(text = AppStrings.SeleccionarContexto, style = io.github.composefluent.FluentTheme.typography.subtitle)

            if (contexts.isEmpty()) {
                Text(
                    text = AppStrings.SinContextosDisponibles,
                    style = io.github.composefluent.FluentTheme.typography.body,
                    color = io.github.composefluent.FluentTheme.colors.text.text.secondary,
                )
            } else {
                Text(text = AppStrings.ContextosExistentes, style = io.github.composefluent.FluentTheme.typography.bodyStrong)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 240.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    contexts.forEach { context ->
                        val isSelected = selection.contextId == context.id
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 56.dp)
                                .clickable(onClick = { onSelect(context.id) })
                                .accessibleClickable(
                                    label = context.name,
                                    onClick = { onSelect(context.id) },
                                    role = Role.RadioButton,
                                    selected = isSelected || justCreatedContextId == context.id,
                                )
                                .padding(horizontal = 8.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = context.name,
                                style = io.github.composefluent.FluentTheme.typography.bodyStrong,
                                modifier = Modifier.weight(1f),
                            )
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Regular.CheckmarkCircle,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }
                }
            }

            if (selection.canRemove) {
                SubtleButton(
                    onClick = onRemove,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .buttonSemantics(AppStrings.QuitarContexto, onClick = onRemove),
                ) {
                    Text(text = AppStrings.QuitarContexto)
                }
            }

            SubtleButton(
                onClick = { showCreateFields = !showCreateFields },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .buttonSemantics(
                        if (showCreateFields) AppStrings.Ocultar else AppStrings.CrearContexto,
                        onClick = { showCreateFields = !showCreateFields },
                    ),
            ) {
                Text(text = if (showCreateFields) AppStrings.Ocultar else AppStrings.CrearContexto)
            }

            if (showCreateFields) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextField(
                        header = { Text(text = AppStrings.LabelNombre) },
                        value = name,
                        onValueChange = { name = it },
                        singleLine = true,
                        keyboardOptions = nameKeyboard(),
                        keyboardActions = fieldKeyboardActions(),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    TextField(
                        header = { Text(text = AppStrings.LabelNota) },
                        value = note,
                        onValueChange = { note = it },
                        singleLine = true,
                        keyboardOptions = textKeyboard(last = true),
                        keyboardActions = fieldKeyboardActions(),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    AccentButton(
                        onClick = { onCreateCtx(name.trim(), note.trim().takeIf { it.isNotBlank() }, null) },
                        disabled = name.isBlank(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .buttonSemantics(AppStrings.Crear, onClick = { onCreateCtx(name.trim(), note.trim().takeIf { it.isNotBlank() }, null) }, enabled = !name.isBlank()),
                    ) {
                        Text(text = AppStrings.Crear)
                    }
                }
            }

            SubtleButton(
                onClick = onCancel,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .buttonSemantics(AppStrings.Cancelar, onClick = onCancel),
            ) {
                Text(text = AppStrings.Cancelar)
            }
        }
    }
}
