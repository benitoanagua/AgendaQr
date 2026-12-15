package com.agendaqr.destinations.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.agendaqr.core.ui.components.AqIcon
import com.agendaqr.core.ui.components.AqIcons
import com.agendaqr.core.ui.components.AqMenuItem
import com.agendaqr.core.ui.components.AqModal
import com.agendaqr.core.ui.components.AqSectionTitle
import com.agendaqr.core.ui.components.AqText
import com.agendaqr.core.ui.components.AqTextInput
import com.agendaqr.core.ui.theme.AqColor
import com.agendaqr.core.ui.theme.AqMetrics
import com.agendaqr.core.ui.theme.AqSpacing
import com.agendaqr.destinations.domain.resolveContextIconKey

private val CONTEXT_ICON_KEYS = listOf("basket", "store", "wrench", "coffee", "folder")

/** Icono asociado a cada clave de contexto. */
internal fun contextIconVector(iconKey: String): androidx.compose.ui.graphics.vector.ImageVector = when (iconKey) {
    "basket" -> AqIcons.Basket
    "store" -> AqIcons.Store
    "wrench" -> AqIcons.Edit
    "coffee" -> AqIcons.Context
    else -> AqIcons.Context
}

/** Etiqueta visible de cada clave de icono. */
private fun contextIconLabel(iconKey: String): String = when (iconKey) {
    "basket" -> "Cesta"
    "store" -> "Tienda"
    "wrench" -> "Herramienta"
    "coffee" -> "Café"
    else -> "Carpeta"
}

/**
 * Diálogo de creación de contexto (S06/S08). Solicita nombre, nota opcional
 * e ícono de contexto, y confirma mediante [onConfirmCreate].
 */
@Composable
internal fun ContextCreationDialog(
    onConfirmCreate: (name: String, note: String?, iconKey: String?) -> Unit,
    onDismiss: () -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var selectedIconKey by remember { mutableStateOf("folder") }
    AqModal(
        title = AppStrings.CrearContexto,
        dismissLabel = AppStrings.Cancelar,
        confirmLabel = AppStrings.Crear,
        onDismissRequest = onDismiss,
        onConfirm = { onConfirmCreate(name, note.takeIf { it.isNotBlank() }, selectedIconKey.takeIf { it.isNotBlank() }) },
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(AqSpacing.Sm),
        ) {
            AqTextInput(
                label = AppStrings.Nombre,
                value = name,
                onValueChange = { name = it },
            )
            AqTextInput(
                label = AppStrings.Nota,
                value = note,
                onValueChange = { note = it },
            )
            AqSectionTitle(text = AppStrings.Icono)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(AqSpacing.Xs),
            ) {
                CONTEXT_ICON_KEYS.forEach { key ->
                    val selected = selectedIconKey == key
                    AqMenuItem(
                        title = contextIconLabel(key),
                        leading = {
                            AqIcon(
                                imageVector = contextIconVector(key),
                                contentDescription = null,
                                size = AqMetrics.IconSizeCompact,
                                tint = if (selected) AqColor.BrandFill else AqColor.TextSecondary,
                            )
                        },
                        onClick = { selectedIconKey = key },
                        showDivider = false,
                        selected = selected,
                    )
                }
            }
        }
    }
}
