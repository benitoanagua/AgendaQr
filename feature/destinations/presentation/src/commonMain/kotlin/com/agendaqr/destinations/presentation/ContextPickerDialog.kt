package com.agendaqr.destinations.presentation
import io.github.composefluent.icons.Icons

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import io.github.composefluent.component.AccentButton
import io.github.composefluent.component.Button
import io.github.composefluent.component.DialogSize
import io.github.composefluent.component.FluentDialog
import io.github.composefluent.component.SubtleButton
import io.github.composefluent.component.CheckBox
import io.github.composefluent.component.Icon
import io.github.composefluent.component.Text
import io.github.composefluent.component.TextField
import com.agendaqr.destinations.domain.Context
import io.github.composefluent.icons.regular.Search
import androidx.compose.ui.unit.dp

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
            Text(text = AppStrings.SeleccionarContexto)
            if (contexts.isNotEmpty()) {
                Text(text = AppStrings.ContextosExistentes)
                contexts.forEach { ctx ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(imageVector = Icons.Regular.Search, contentDescription = null)
                        Text(text = ctx.name, modifier = Modifier.weight(1f))
                        if (selection.contextId == ctx.id) {
                            io.github.composefluent.component.CheckBox(checked = true, label = "", onCheckStateChange = {})
                        }
                    }
                }
            }
            if (selection.canRemove) {
                Button(onClick = { onRemove() }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                    Text(text = AppStrings.QuitarContexto)
                }
            }
            Text(text = AppStrings.CrearContexto)
            TextField(
                header = { Text(text = AppStrings.LabelNombre) },
                value = name,
                onValueChange = { name = it },
                modifier = Modifier.fillMaxWidth(),
            )
            TextField(
                header = { Text(text = AppStrings.LabelNota) },
                value = note,
                onValueChange = { note = it },
                modifier = Modifier.fillMaxWidth(),
            )
            AccentButton(
                onClick = { onCreateCtx(name, note, null) },
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            ) {
                Text(text = AppStrings.Crear)
            }
            SubtleButton(onClick = onCancel, modifier = Modifier.fillMaxWidth()) {
                Text(text = AppStrings.Cancelar)
            }
        }
    }
}
