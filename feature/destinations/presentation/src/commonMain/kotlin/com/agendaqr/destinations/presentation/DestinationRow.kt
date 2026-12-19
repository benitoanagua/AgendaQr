package com.agendaqr.destinations.presentation

import io.github.composefluent.icons.Icons

import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.agendaqr.destinations.domain.Destination
import io.github.composefluent.FluentTheme
import io.github.composefluent.component.Icon
import io.github.composefluent.component.ListItem
import io.github.composefluent.component.ListItemSelectionType
import io.github.composefluent.component.Text
import io.github.composefluent.icons.regular.QrCode

@Composable
internal fun DestinationRow(
    destination: Destination,
    onAction: (DestinationAction) -> Unit,
    showDivider: Boolean = false,
    onRequestDelete: ((Destination) -> Unit)? = null,
    selected: Boolean = false,
    onToggle: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    onLongClickLabel: String? = null,
    isFavorite: Boolean = false,
) {
    val label = destination.name.ifBlank { AppStrings.SinNombre }
    val subtitle = destinationSubtitle(destination)
    val click = { if (onToggle != null) onToggle() else onAction(DestinationAction.Open(destination.id)) }
    val favoriteAction = { onAction(DestinationAction.ToggleFavorite(destination)) }

    val rowContent = @Composable {
        Column {
            Text(text = label, style = FluentTheme.typography.bodyStrong)
            subtitle?.let {
                Text(text = it, style = FluentTheme.typography.body, color = FluentTheme.colors.text.text.secondary)
            }
        }
    }

    val rowModifier = Modifier
        .fillMaxWidth()
        .padding(vertical = 6.dp)
        .combinedClickable(
            onClick = click,
            onLongClick = onLongClick,
            onLongClickLabel = onLongClickLabel,
        )
        .accessibleClickable(
            label = label,
            onClick = click,
            role = Role.Button,
            selected = if (selected) true else null,
            onLongClick = onLongClick,
            onLongClickLabel = onLongClickLabel,
            customActions = listOf(
                CustomAccessibilityAction(if (destination.favorite) AppStrings.QuitarFavorito else AppStrings.MarcarFavorito) {
                    favoriteAction(); true
                },
            ),
        )

    if (onToggle != null) {
        // Modo selección: ítem verificable con marca de selección (check).
        ListItem(
            selected = selected,
            onSelectedChanged = { onToggle() },
            selectionType = ListItemSelectionType.Check,
            text = rowContent,
            icon = {
                Icon(
                    imageVector = Icons.Regular.QrCode,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
            },
            trailing = {
                FavoriteBadge(
                    isFavorite = isFavorite,
                    onClick = favoriteAction,
                )
            },
            modifier = rowModifier,
        )
    } else {
        ListItem(
            onClick = click,
            text = rowContent,
            icon = {
                Icon(
                    imageVector = Icons.Regular.QrCode,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
            },
            trailing = {
                FavoriteBadge(
                    isFavorite = isFavorite,
                    onClick = favoriteAction,
                )
            },
            modifier = rowModifier,
        )
    }

    if (showDivider) {
        Divider(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp))
    }
}

internal fun destinationSubtitle(destination: Destination): String? {
    val generic = destination.name.isBlank() ||
        destination.name.startsWith(AppStrings.QrImportado)
    return when {
        generic && destination.name.isBlank() ->
            AppStrings.AnadidoEl + formatDate(destination.createdAt)
        generic -> AppStrings.ImportadoEl + formatDate(destination.createdAt)
        else -> destination.note ?: destination.category
    }
}
