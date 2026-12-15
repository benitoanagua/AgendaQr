package com.agendaqr.destinations.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.agendaqr.destinations.domain.Destination
import io.github.composefluent.FluentTheme
import io.github.composefluent.component.Button
import io.github.composefluent.component.CheckBox
import io.github.composefluent.component.Icon
import io.github.composefluent.component.Text
import io.github.composefluent.icons.regular.QrCode
import io.github.composefluent.icons.regular.Star
import io.github.composefluent.icons.regular.Trash

@Composable
internal fun FavoriteDestinationCard(
    destination: Destination,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp)
            .background(FluentTheme.colors.background.solid.base),
        contentAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = QrCode,
                contentDescription = null,
            )
            Text(
                text = destination.name.ifBlank { AppStrings.SinNombre },
                modifier = Modifier.weight(1f),
            )
            destination.category?.let {
                Button(
                    onClick = {},
                    modifier = Modifier,
                ) {
                    Text(text = it)
                }
            }
        }
    }
}

@Composable
fun DestinationRow(
    destination: Destination,
    onAction: (DestinationAction) -> Unit,
    showDivider: Boolean = false,
    onRequestDelete: ((Destination) -> Unit)? = null,
    selected: Boolean = false,
    onToggle: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    onLongClickLabel: String? = null,
    swipeEnabled: Boolean = true,
) {
    val rowContent = @Composable {
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (selected) {
                CheckBox(
                    checked = selected,
                    label = "",
                    disabled = onToggle == null,
                    onCheckStateChange = { onToggle?.invoke() },
                )
            } else {
                Icon(
                    imageVector = QrCode,
                    contentDescription = null,
                )
            }
            Text(
                text = destination.name.ifBlank { AppStrings.SinNombre },
                modifier = Modifier.weight(1f),
            )
            Row(
                modifier = Modifier,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Button(
                    onClick = { onAction(DestinationAction.ToggleFavorite(destination)) },
                    modifier = Modifier,
                ) {
                    Text(
                        text = if (destination.favorite) AppStrings.QuitarFavorito else AppStrings.MarcarFavorito,
                    )
                }
            }
        }
    }

    rowContent()
}
