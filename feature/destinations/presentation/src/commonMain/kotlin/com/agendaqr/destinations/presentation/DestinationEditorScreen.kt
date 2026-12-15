package com.agendaqr.destinations.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.agendaqr.destinations.domain.Context
import com.agendaqr.destinations.domain.Destination
import com.agendaqr.destinations.domain.FieldLimits
import com.agendaqr.destinations.domain.QrAsset
import com.agendaqr.destinations.domain.newEntityId
import com.agendaqr.destinations.domain.nowMillis
import com.agendaqr.destinations.presentation.UserFacingError
import io.github.composefluent.FluentTheme
import io.github.composefluent.component.Button
import io.github.composefluent.component.CheckBox
import io.github.composefluent.component.FluentDialog
import io.github.composefluent.component.Icon
import io.github.composefluent.component.Text
import io.github.composefluent.component.TextField
import io.github.composefluent.icons.regular.AppFolder
import io.github.composefluent.icons.regular.QrCode

@Composable
@Composable
fun DestinationEditorScreen(
    existing: Destination?,
    contexts: List<Context> = emptyList(),
    appHosts: AppHosts? = null,
    onSave: (Destination) -> Unit,
    onImportMany: (List<QrAsset>) -> Unit = {},
    onBack: () -> Unit = {},
    isSaving: Boolean = false,
    error: UserFacingError? = null,
    onClearError: () -> Unit = {},
    onRetryError: () -> Unit = {},
    onCreateCtx: (name: String, note: String?, iconKey: String?) -> Unit = { _, _, _ -> },
    justCreatedContextId: String? = null,
) {
    val isNew = existing == null
    var name by rememberSaveable(existing?.name) { mutableStateOf(existing?.name.orEmpty()) }
    var category by rememberSaveable(existing?.category) { mutableStateOf(existing?.category.orEmpty()) }
    var note by rememberSaveable(existing?.note) { mutableStateOf(existing?.note.orEmpty()) }
    var favorite by rememberSaveable(existing?.favorite) { mutableStateOf(existing?.favorite ?: false) }
    var qr by remember(existing?.qr) { mutableStateOf(existing?.qr ?: QrAsset(encoded = "")) }
    var selection by rememberSaveable(existing?.contextId, stateSaver = ContextSelectionSaver) {
        mutableStateOf(ContextSelection(contextId = existing?.contextId))
    }
    var submitted by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(justCreatedContextId) {
        justCreatedContextId?.let { id -> selection = selection.select(id) }
    }

    val nameError = submitted && name.isBlank()
    val qrError = submitted && qr.encoded.isBlank()
    val overLimits = name.length > FieldLimits.Nombre ||
        category.length > FieldLimits.Categoria ||
        note.length > FieldLimits.Nota

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = if (isNew) AppStrings.CrearDestino else AppStrings.EditarDestino,
            style = FluentTheme.typography.title,
        )

        error?.let { err ->
            io.github.composefluent.component.InfoBar(
                title = { Text(text = err.display()) },
                message = { Text(text = "") },
                closeAction = { onClearError() },
            )
        }

        QrImportControls(onResult = { result ->
            when {
                result.assets.size > 1 -> onImportMany(result.assets)
                result.assets.size == 1 -> qr = result.assets.first()
            }
        })
        if (qr.encoded.isNotBlank()) {
            Box(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                    .background(FluentTheme.colors.background.solid.base),
                contentAlignment = Alignment.Center,
            ) {
                Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(imageVector = QrCode, contentDescription = null)
                }
            }
        } else if (qrError) {
            Text(text = AppStrings.FaltaElCodigoQrUsa, style = FluentTheme.typography.caption)
        }

        TextField(
            label = AppStrings.LabelNombre,
            value = name,
            onValueChange = { name = it },
            modifier = Modifier.fillMaxWidth(),
        )
        TextField(
            label = AppStrings.Categoria,
            value = category,
            onValueChange = { category = it },
            modifier = Modifier.fillMaxWidth(),
        )
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
        ) {
            Icon(imageVector = AppFolder, contentDescription = null)
            Text(
                text = selection.contextId?.let { id ->
                    AppStrings.ParaContextoElegido +
                        (contexts.firstOrNull { it.id == id }?.name ?: AppStrings.ContextoGenerico)
                } ?: AppStrings.ParaElegirContexto,
            )
        }
        TextField(
            label = AppStrings.LabelNota,
            value = note,
            onValueChange = { note = it },
            modifier = Modifier.fillMaxWidth().heightIn(min = 100.dp),
        )
        CheckBox(
            checked = favorite,
            label = AppStrings.MarcarComoFavorito,
            onCheckStateChange = { favorite = it },
        )

        Button(
            onClick = {
                submitted = true
                val errors = mutableSetOf<String>()
                if (name.isBlank()) errors += "nombre"
                if (qr.encoded.isBlank()) errors += "qr"
                if (name.length > FieldLimits.Nombre) errors += "nombre"
                if (category.length > FieldLimits.Categoria) errors += "categoria"
                if (note.length > FieldLimits.Nota) errors += "nota"
                if (errors.isEmpty()) {
                    val now = nowMillis()
                    val base = existing
                    val updated = if (base != null) {
                        base.copy(
                            name = name.trim(),
                            category = category.trim().ifBlank { null },
                            note = note.trim().ifBlank { null },
                            favorite = favorite,
                            qr = qr,
                            contextId = selection.contextId,
                            updatedAt = now,
                        )
                    } else {
                        Destination(
                            id = newEntityId("destination"),
                            name = name.trim(),
                            qr = qr,
                            category = category.trim().ifBlank { null },
                            note = note.trim().ifBlank { null },
                            favorite = favorite,
                            contextId = selection.contextId,
                            createdAt = now,
                            updatedAt = now,
                        )
                    }
                    onSave(updated)
                }
            },
            disabled = isSaving,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(text = if (isSaving) AppStrings.Guardando else if (isNew) AppStrings.Guardar else AppStrings.GuardarCambios)
        }
    }

    if (selection.pickerOpen) {
        ContextPickerDialog(
            contexts = contexts,
            selection = selection,
            onSelect = { id -> selection = selection.select(id) },
            onRemove = { selection = selection.removeContext() },
            onCancel = { selection = selection.cancelPicker() },
            onCreateCtx = onCreateCtx,
            justCreatedContextId = justCreatedContextId,
        )
    }
}
