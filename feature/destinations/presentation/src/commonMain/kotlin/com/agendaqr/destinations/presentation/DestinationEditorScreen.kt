package com.agendaqr.destinations.presentation
import io.github.composefluent.icons.Icons

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.agendaqr.destinations.domain.Context
import com.agendaqr.destinations.domain.Destination
import com.agendaqr.destinations.domain.FieldLimits
import com.agendaqr.destinations.domain.QrAsset
import com.agendaqr.destinations.domain.newEntityId
import com.agendaqr.destinations.domain.nowMillis
import com.agendaqr.destinations.presentation.UserFacingError
import io.github.composefluent.FluentTheme
import io.github.composefluent.component.AccentButton
import io.github.composefluent.component.Button
import io.github.composefluent.component.CheckBox
import io.github.composefluent.component.FluentDialog
import io.github.composefluent.component.Icon
import io.github.composefluent.component.Text
import io.github.composefluent.component.TextField
import io.github.composefluent.icons.regular.AppFolder
import io.github.composefluent.icons.regular.QrCode
import io.github.composefluent.icons.regular.StarEdit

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

    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // —— Encabezado ——
            ScreenHeader(
                title = if (isNew) AppStrings.CrearDestino else AppStrings.EditarDestino,
                leadIn = if (isNew) AppStrings.EditaElDestinoParaImportar else AppStrings.IntegridadHistorica,
                onBack = onBack,
                padded = false,
            )

            error?.let { err ->
                io.github.composefluent.component.InfoBar(
                    title = { Text(text = err.what) },
                    message = { Text(text = err.dataStatus) },
                    severity = io.github.composefluent.component.InfoBarSeverity.Critical,
                    modifier = Modifier.padding(horizontal = 16.dp),
                    closeAction = {
                        Button(
                            onClick = onClearError,
                            modifier = Modifier.buttonSemantics(AppStrings.Cerrar, onClick = onClearError),
                        ) {
                            Text(text = AppStrings.Cerrar)
                        }
                    },
                )
            }

            // —— Incorporación del QR con previsualización real ——
            QrImportControls(onResult = { result ->
                when {
                    result.assets.size > 1 -> onImportMany(result.assets)
                    result.assets.size == 1 -> qr = result.assets.first()
                }
            })
            if (qr.encoded.isNotBlank()) {
                SurfaceContainer(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        QrAssetPreview(qr = qr, size = 160.dp)
                        Text(
                            text = qr.content?.takeIf { it.isNotBlank() } ?: AppStrings.Qr,
                            style = FluentTheme.typography.caption,
                            color = FluentTheme.colors.text.text.secondary,
                            maxLines = 2,
                        )
                    }
                }
            }

            // —— Nombre ——
            TextField(
                header = { Text(text = AppStrings.LabelNombre) },
                value = name,
                onValueChange = { name = it },
                singleLine = true,
                keyboardOptions = nameKeyboard(),
                keyboardActions = fieldKeyboardActions(),
                modifier = Modifier.fillMaxWidth(),
            )
            if (nameError) {
                Text(
                    text = AppStrings.ElNombreEsObligatorio,
                    style = FluentTheme.typography.caption,
                    color = FluentTheme.colors.system.critical,
                )
            }

            // —— Categoría ——
            TextField(
                header = { Text(text = AppStrings.Categoria) },
                value = category,
                onValueChange = { category = it },
                singleLine = true,
                keyboardOptions = nameKeyboard(),
                keyboardActions = fieldKeyboardActions(),
                modifier = Modifier.fillMaxWidth(),
            )

            // —— Contexto (valor seleccionado reconocible) ——
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(imageVector = Icons.Regular.AppFolder, contentDescription = null, modifier = Modifier.size(16.dp))
                Text(
                    text = selection.contextId?.let { id ->
                        AppStrings.ParaContextoElegido +
                            (contexts.firstOrNull { it.id == id }?.name ?: AppStrings.ContextoGenerico)
                    } ?: AppStrings.ParaElegirContexto,
                    modifier = Modifier.weight(1f).padding(start = 8.dp),
                )
            }

            // —— Nota ——
            TextField(
                header = { Text(text = AppStrings.LabelNota) },
                value = note,
                onValueChange = { note = it },
                modifier = Modifier.fillMaxWidth().heightIn(min = 100.dp),
            )

            // —— Favorito ——
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CheckBox(
                    checked = favorite,
                    label = AppStrings.MarcarComoFavorito,
                    enabled = true,
                    onCheckStateChange = { newValue -> favorite = newValue },
                )
            }

            if (qrError) {
                Text(
                    text = AppStrings.FaltaElCodigoQrUsa,
                    style = FluentTheme.typography.caption,
                    color = FluentTheme.colors.system.critical,
                )
            }
            if (overLimits && !nameError && !qrError) {
                Text(
                    text = AppStrings.Limpiar,
                    style = FluentTheme.typography.caption,
                    color = FluentTheme.colors.system.critical,
                )
            }
        }

        // —— Guardado (acción primaria, anclada abajo) ——
        val saveEditorLabel = if (isSaving) AppStrings.Guardando else if (isNew) AppStrings.Guardar else AppStrings.GuardarCambios
        AccentButton(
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
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .heightIn(min = 48.dp)
                .buttonSemantics(saveEditorLabel, onClick = {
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
                }, enabled = !isSaving),
        ) {
            Text(text = saveEditorLabel)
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
