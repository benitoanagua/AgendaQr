package com.agendaqr.destinations.presentation

import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.onLongClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.text
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.text.AnnotatedString

/**
 * Semántica accesible para un objetivo interactivo.
 *
 * Compose Fluent aplica el `modifier` del llamador a una capa exterior,
 * mientras el `clickable` real vive en un hijo interno. Si solo se añade
 * `contentDescription` a la capa exterior, Android expone el hijo clicable
 * sin nombre. [accessibleClickable] usa `clearAndSetSemantics` para exponer
 * un único nodo accesible con nombre (texto y descripción), rol, estado y
 * acción de clic, y limpia la semántica de los descendientes (evitando nodos
 * de texto duplicados del `Text` hijo).
 *
 * Para componentes con `clickable`/`combinedClickable` propio, colocarla
 * DESPUÉS del modificador de clic:
 *     .clickable(onClick = ...)   // toca (producción)
 *     .accessibleClickable(...)   // semántica accesible (limpia descendientes)
 * Así `clearAndSetSemantics` queda en la capa exterior, expone `onClick` y
 * limpia el nodo clicable interno y el `Text` hijo, resultando en un único
 * nodo que satisface a la vez `hasClickAction()` y `contentDescription`.
 */
internal fun Modifier.accessibleClickable(
    label: String,
    onClick: (() -> Unit)? = null,
    description: String? = label,
    role: Role = Role.Button,
    selected: Boolean? = null,
    toggleableState: ToggleableState? = null,
    enabled: Boolean = true,
    onClickLabel: String? = null,
    onLongClick: (() -> Unit)? = null,
    onLongClickLabel: String? = null,
    customActions: List<CustomAccessibilityAction>? = null,
): Modifier = clearAndSetSemantics {
    text = AnnotatedString(label)
    contentDescription = description ?: label
    this.role = role
    selected?.let { this.selected = it }
    toggleableState?.let { this.toggleableState = it }
    if (!enabled) disabled()
    if (enabled && onClick != null) {
        this.onClick(label = onClickLabel) {
            onClick()
            true
        }
    }
    if (enabled && onLongClick != null) {
        this.onLongClick(label = onLongClickLabel) {
            onLongClick()
            true
        }
    }
    if (!customActions.isNullOrEmpty()) {
        this.customActions = customActions
    }
}

/** Semántica de botón de Fluent: nombre accesible + acción de clic. */
internal fun Modifier.buttonSemantics(
    label: String,
    onClick: (() -> Unit)? = null,
    description: String? = label,
    role: Role = Role.Button,
    selected: Boolean? = null,
    enabled: Boolean = true,
): Modifier = accessibleClickable(
    label = label,
    onClick = onClick,
    description = description,
    role = role,
    selected = selected,
    enabled = enabled,
)
