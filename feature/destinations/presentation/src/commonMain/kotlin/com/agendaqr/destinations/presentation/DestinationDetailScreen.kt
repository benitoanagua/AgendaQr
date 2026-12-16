package com.agendaqr.destinations.presentation
import io.github.composefluent.icons.Icons

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.agendaqr.destinations.domain.Destination
import com.agendaqr.destinations.domain.Operation
import com.agendaqr.destinations.domain.OperationType
import com.agendaqr.destinations.presentation.operationAmountText
import com.agendaqr.destinations.presentation.operationTitle
import com.agendaqr.destinations.presentation.operationTypeIcon
import io.github.composefluent.FluentTheme
import io.github.composefluent.component.Button
import io.github.composefluent.component.FluentDialog
import io.github.composefluent.component.Icon
import io.github.composefluent.component.Text
import io.github.composefluent.icons.regular.QrCode

private const val RECENT_ACTIVITIES_LIMIT = 3

@Composable
fun DestinationDetailScreen(
    destination: Destination,
    operations: List<Operation> = emptyList(),
    isFavorite: Boolean = false,
    onToggleFavorite: ((Boolean) -> Unit)? = null,
    onShowQr: () -> Unit = {},
    onEdit: () -> Unit = {},
    onDelete: () -> Unit = {},
    onShare: () -> Unit = {},
    onBack: () -> Unit,
    onRegisterOperation: () -> Unit = {},
    appHosts: AppHosts? = null,
) {
    var showDeleteConfirm by remember { mutableStateOf(false) }
    val humanMeta = listOfNotNull(
        destination.category?.takeIf { it.isNotBlank() },
        destination.note?.takeIf { it.isNotBlank() },
    ).joinToString(" · ")
    val recentActivities = operations.take(RECENT_ACTIVITIES_LIMIT)
    val hasMoreActivities = operations.size > RECENT_ACTIVITIES_LIMIT

    Column(modifier = Modifier.fillMaxSize()) {
        BackButton(AppStrings.Volver, onBack)
        Box(
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                .background(FluentTheme.colors.background.solid.base)
                .semantics(mergeDescendants = true) {}
                .clickable(onClick = onShowQr),
            contentAlignment = Alignment.TopStart,
        ) {
            Column {
                Text(text = AppStrings.MuestraEsteCodigo, style = FluentTheme.typography.title)
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Regular.QrCode,
                    contentDescription = null,
                )
                Column {
                    Text(text = destination.name.ifBlank { AppStrings.SinNombre })
                    humanMeta?.let { Text(text = it) }
                }
                if (onToggleFavorite != null) {
                    Button(
                        onClick = { onToggleFavorite(!isFavorite) },
                        modifier = Modifier,
                    ) {
                        Text(
                            text = if (isFavorite) AppStrings.QuitarFavorito else AppStrings.MarcarFavorito,
                        )
                    }
                }
            }
            }
        }

        Button(
            onClick = onShowQr,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(text = AppStrings.MostrarQr)
        }

        destination.qr.content?.takeIf { it.isNotBlank() }?.let { qrContent ->
            Box(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                    .background(FluentTheme.colors.background.solid.base),
                contentAlignment = Alignment.TopStart,
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(text = qrContent)
                    Button(
                        onClick = { /* copy to clipboard */ },
                        modifier = Modifier,
                    ) {
                        Text(text = AppStrings.Copiar)
                    }
                }
            }
        }

        Button(
            onClick = onShare,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(text = AppStrings.Compartir)
        }

        if (recentActivities.isNotEmpty()) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(text = AppStrings.UltimasActividades)
                recentActivities.forEachIndexed { index, activity ->
                    val amountText = operationAmountText(activity)
                    val amountColor = if (activity.type == OperationType.COBRO) {
                        FluentTheme.colors.system.success
                    } else {
                        FluentTheme.colors.system.critical
                    }
                    val isLast = index == recentActivities.lastIndex
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = operationTypeIcon(activity.type),
                            contentDescription = null,
                        )
                        Text(text = operationTitle(activity), modifier = Modifier.weight(1f))
                        Text(text = amountText ?: "", color = amountColor)
                    }
                }
                if (hasMoreActivities) {
                    Button(
                        onClick = {},
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(text = AppStrings.VerMas)
                    }
                }
            }
        }
    }

    if (showDeleteConfirm) {
        FluentDialog(
            visible = true,
            content = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(text = AppStrings.EliminarDestino)
                    Button(
                        onClick = {
                            showDeleteConfirm = false
                            onDelete()
                        },
                    ) {
                        Text(text = AppStrings.Eliminar)
                    }
                    Button(
                        onClick = { showDeleteConfirm = false },
                    ) {
                        Text(text = AppStrings.Cancelar)
                    }
                }
            },
        )
    }
}
