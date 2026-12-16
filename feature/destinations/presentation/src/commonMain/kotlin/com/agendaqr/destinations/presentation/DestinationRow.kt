package com.agendaqr.destinations.presentation
import io.github.composefluent.icons.Icons

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import com.agendaqr.destinations.domain.Destination
import io.github.composefluent.FluentTheme
import io.github.composefluent.component.CheckBox
import io.github.composefluent.component.Icon
import io.github.composefluent.component.Text
import io.github.composefluent.icons.regular.QrCode
import io.github.composefluent.icons.regular.StarEdit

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
    swipeEnabled: Boolean = true,
    isFavorite: Boolean = false,
) {
    val rowContent = @Composable {
        @OptIn(ExperimentalFoundationApi::class)
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)
                .combinedClickable(
                    onClick = { if (onToggle != null) onToggle() else onAction(DestinationAction.Open(destination.id)) },
                    onLongClick = onLongClick,
                    onLongClickLabel = onLongClickLabel,
                )
                .semantics(mergeDescendants = true) {
                    contentDescription = destination.name.ifBlank { AppStrings.SinNombre }
                    customActions = listOf(
                        CustomAccessibilityAction(if (destination.favorite) AppStrings.QuitarFavorito else AppStrings.MarcarFavorito) {
                            onAction(DestinationAction.ToggleFavorite(destination)); true
                        },
                    )
                },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (selected) {
                CheckBox(
                    checked = selected,
                    label = "",
                    enabled = onToggle != null,
                    onCheckStateChange = { onToggle?.invoke() },
                )
            } else {
                Icon(
                    imageVector = Icons.Regular.QrCode,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = destination.name.ifBlank { AppStrings.SinNombre },
                    style = FluentTheme.typography.title,
                )
                destinationSubtitle(destination)?.let {
                    Text(text = it, style = FluentTheme.typography.body, color = FluentTheme.colors.text.text.secondary)
                }
            }
            Row(
                modifier = Modifier,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                FavoriteBadge(
                    isFavorite = isFavorite,
                    onClick = { onAction(DestinationAction.ToggleFavorite(destination)) },
                )
            }
        }
    }

    rowContent()

    if (showDivider) {
        androidx.compose.foundation.layout.Spacer(
            modifier = Modifier.fillMaxWidth().height(1.dp).padding(horizontal = 16.dp),
        )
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
