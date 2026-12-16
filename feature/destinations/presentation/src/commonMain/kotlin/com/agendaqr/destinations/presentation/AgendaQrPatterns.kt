package com.agendaqr.destinations.presentation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import io.github.composefluent.FluentTheme
import io.github.composefluent.component.Button
import io.github.composefluent.component.Icon
import io.github.composefluent.component.Text
import androidx.compose.foundation.layout.Box
import io.github.composefluent.component.SegmentedButton
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import io.github.composefluent.icons.Icons
import io.github.composefluent.icons.regular.ArrowLeft

@Composable
internal fun BackButton(label: String, onBack: () -> Unit) {
    Button(onClick = onBack, modifier = Modifier) {
        Icon(imageVector = Icons.Regular.ArrowLeft, contentDescription = label)
        Text(text = label)
    }
}

internal fun Modifier.primaryButtonSemantics(): Modifier =
    semantics(mergeDescendants = true) { role = Role.Button }

@Composable
internal fun ScreenTitle(text: String) {
    Text(
        text = text,
        style = FluentTheme.typography.title,
        modifier = Modifier.semantics { heading() },
    )
}

/** Placeholder: patrones de pantalla reutilizados. */
@Composable
internal fun AgendaQrPatterns() {
    // Sin contenido visual
}

@Composable
internal fun SelectedSegmentButton(
    checked: Boolean,
    onCheckedChanged: (Boolean) -> Unit,
    icon: (@Composable () -> Unit)? = null,
    text: (@Composable () -> Unit)? = null,
) {
    SegmentedButton(
        checked = checked,
        onCheckedChanged = onCheckedChanged,
        icon = icon,
        text = text,
        modifier = Modifier.semantics(mergeDescendants = true) { selected = checked; role = Role.RadioButton },
    )
}
