package com.agendaqr.destinations.presentation
import io.github.composefluent.icons.Icons

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.agendaqr.destinations.domain.resolveContextIconKey
import io.github.composefluent.FluentTheme
import io.github.composefluent.component.AccentButton
import io.github.composefluent.component.Button
import io.github.composefluent.component.DialogSize
import io.github.composefluent.component.FluentDialog
import io.github.composefluent.component.Icon
import io.github.composefluent.component.SubtleButton
import io.github.composefluent.component.Text
import io.github.composefluent.component.TextField
import io.github.composefluent.icons.regular.SearchSquare
import androidx.compose.ui.graphics.vector.ImageVector

private val CONTEXT_ICON_KEYS = listOf("basket", "store", "wrench", "coffee", "folder")

internal fun contextIconVector(iconKey: String): ImageVector = Icons.Regular.SearchSquare

private fun contextIconLabel(iconKey: String): String = when (iconKey) {
    "basket" -> "Cesta"
    "store" -> "Tienda"
    "wrench" -> "Herramienta"
    "coffee" -> "Café"
    else -> "Carpeta"
}

@Composable
internal fun ContextCreationDialog(
    onConfirmCreate: (name: String, note: String?, iconKey: String?) -> Unit,
    onDismiss: () -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var selectedIconKey by remember { mutableStateOf("folder") }

    FluentDialog(
        visible = true,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(0.9f).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            TextField(
                header = { Text(text = AppStrings.Nombre) },
                value = name,
                onValueChange = { name = it },
                singleLine = true,
                keyboardOptions = nameKeyboard(),
                keyboardActions = fieldKeyboardActions(),
                modifier = Modifier.fillMaxWidth(),
            )
            TextField(
                header = { Text(text = AppStrings.Nota) },
                value = note,
                onValueChange = { note = it },
                singleLine = true,
                keyboardOptions = textKeyboard(last = true),
                keyboardActions = fieldKeyboardActions(),
                modifier = Modifier.fillMaxWidth(),
            )
            Text(text = AppStrings.Icono)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                CONTEXT_ICON_KEYS.forEach { key ->
                    val selected = selectedIconKey == key
                    Button(
                        onClick = { selectedIconKey = key },
                        modifier = Modifier
                            .buttonSemantics(contextIconLabel(key), onClick = { selectedIconKey = key }),
                    ) {
                        Icon(
                            imageVector = contextIconVector(key),
                            contentDescription = null,
                        )
                        Text(text = contextIconLabel(key))
                    }
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                SubtleButton(
                    onClick = onDismiss,
                    modifier = Modifier.buttonSemantics(AppStrings.Cancelar, onClick = onDismiss),
                ) {
                    Text(text = AppStrings.Cancelar)
                }
                AccentButton(
                    onClick = { onConfirmCreate(name, note.takeIf { it.isNotBlank() }, selectedIconKey.takeIf { it.isNotBlank() }) },
                    modifier = Modifier.buttonSemantics(AppStrings.Crear, onClick = { onConfirmCreate(name, note.takeIf { it.isNotBlank() }, selectedIconKey.takeIf { it.isNotBlank() }) }),
                ) {
                    Text(text = AppStrings.Crear)
                }
            }
        }
    }
}
