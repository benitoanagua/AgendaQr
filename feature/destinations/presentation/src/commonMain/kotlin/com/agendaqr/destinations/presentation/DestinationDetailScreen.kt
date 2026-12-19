package com.agendaqr.destinations.presentation

import io.github.composefluent.icons.Icons
import io.github.composefluent.icons.regular.Delete
import io.github.composefluent.icons.regular.Edit
import io.github.composefluent.icons.regular.ReceiptAdd

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import com.agendaqr.destinations.domain.Destination
import com.agendaqr.destinations.domain.Operation
import com.agendaqr.destinations.domain.OperationType
import io.github.composefluent.FluentTheme
import io.github.composefluent.component.AccentButton
import io.github.composefluent.component.Button
import io.github.composefluent.component.FluentDialog
import io.github.composefluent.component.Icon
import io.github.composefluent.component.MenuFlyoutItem
import io.github.composefluent.component.MenuFlyoutSeparator
import io.github.composefluent.component.SubtleButton
import io.github.composefluent.component.Text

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
    var showDecodedContent by remember(destination.id) { mutableStateOf(false) }
    val hapticFeedback = LocalHapticFeedback.current
    val humanMeta = listOfNotNull(
        destination.category?.takeIf { it.isNotBlank() },
        destination.note?.takeIf { it.isNotBlank() },
    ).joinToString(" · ")
    val recentActivities = operations.take(RECENT_ACTIVITIES_LIMIT)
    val decodedContent = destination.qr.content?.takeIf { it.isNotBlank() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        ScreenHeader(
            title = destination.name.ifBlank { AppStrings.SinNombre },
            leadIn = humanMeta.takeIf { it.isNotBlank() },
            onBack = onBack,
            // La columna ya aplica el margen horizontal: sin padding propio (antes se duplicaba).
            padded = false,
            trailing = {
                OverflowMenu(label = AppStrings.Mas) {
                    MenuFlyoutItem(
                        onClick = { isFlyoutVisible = false; onEdit() },
                        text = { Text(text = AppStrings.EditarMetadatosReemplazarQr) },
                        icon = { Icon(imageVector = Icons.Regular.Edit, contentDescription = null) },
                    )
                    MenuFlyoutItem(
                        onClick = { isFlyoutVisible = false; onRegisterOperation() },
                        text = { Text(text = AppStrings.RegistrarOperacion) },
                        icon = { Icon(imageVector = Icons.Regular.ReceiptAdd, contentDescription = null) },
                    )
                    MenuFlyoutSeparator()
                    MenuFlyoutItem(
                        onClick = { isFlyoutVisible = false; showDeleteConfirm = true },
                        text = { Text(text = AppStrings.EliminarDestino) },
                        icon = { Icon(imageVector = Icons.Regular.Delete, contentDescription = null) },
                    )
                }
            },
        )

        @OptIn(ExperimentalFoundationApi::class)
        SurfaceContainer(
            modifier = Modifier
                .fillMaxWidth()
                .combinedClickable(onClick = onShowQr, onLongClick = null),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = AppStrings.MuestraEsteCodigo,
                    style = FluentTheme.typography.body,
                    color = FluentTheme.colors.text.text.secondary,
                )
                QrPreview(
                    encodedQr = destination.qr.encoded,
                    modifier = Modifier.size(220.dp),
                    size = 220.dp,
                    unavailableMessage = AppStrings.QrNoSePudoMostrar,
                )
                FavoriteBadge(
                    isFavorite = isFavorite,
                    onClick = { onToggleFavorite?.invoke(!isFavorite) },
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            AccentButton(
                onClick = onShowQr,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .buttonSemantics(AppStrings.MostrarQr, onClick = onShowQr),
            ) {
                Text(text = AppStrings.MostrarQr)
            }
            SubtleButton(
                onClick = onShare,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .buttonSemantics(AppStrings.Compartir, onClick = onShare),
            ) {
                Text(text = AppStrings.Compartir)
            }
        }

        if (decodedContent != null) {
            SubtleButton(
                onClick = { showDecodedContent = !showDecodedContent },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .buttonSemantics(
                        if (showDecodedContent) AppStrings.Ocultar else AppStrings.VerContenido,
                        onClick = { showDecodedContent = !showDecodedContent },
                    ),
            ) {
                Text(text = if (showDecodedContent) AppStrings.Ocultar else AppStrings.VerContenido)
            }
            if (showDecodedContent) {
                SurfaceContainer(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                        Text(text = "Contenido QR", style = FluentTheme.typography.bodyStrong)
                        SelectionContainer {
                            Text(
                                text = decodedContent,
                                style = FluentTheme.typography.body,
                                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                            )
                        }
                    }
                }
            }
        }

        if (recentActivities.isNotEmpty()) {
            SectionHeading(text = AppStrings.UltimasActividades)
            Column(modifier = Modifier.fillMaxWidth()) {
                recentActivities.forEachIndexed { index, activity ->
                    val amountText = operationAmountText(activity)
                    val amountColor = if (activity.type == OperationType.COBRO) {
                        FluentTheme.colors.system.success
                    } else {
                        FluentTheme.colors.system.critical
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = operationTypeIcon(activity.type),
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                        Column(modifier = Modifier.weight(1f).padding(start = 12.dp)) {
                            Text(text = operationTitle(activity), style = FluentTheme.typography.bodyStrong)
                            Text(
                                text = formatDate(activity.occurredAt),
                                style = FluentTheme.typography.caption,
                                color = FluentTheme.colors.text.text.secondary,
                            )
                        }
                        Text(
                            text = amountText ?: AppStrings.SinMontoCorto,
                            color = amountColor,
                            style = FluentTheme.typography.bodyStrong,
                        )
                    }
                    if (index < recentActivities.lastIndex) {
                        Divider(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp))
                    }
                }
            }
        }
    }

    if (showDeleteConfirm) {
        FluentDialog(
            visible = true,
            content = {
                Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text = AppStrings.EliminarDestino)
                    Text(text = destination.name.ifBlank { AppStrings.SinNombre }, style = FluentTheme.typography.bodyStrong)
                    Text(text = AppStrings.irreversibleActionWarning, style = FluentTheme.typography.caption, color = FluentTheme.colors.text.text.secondary)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                    ) {
                        SubtleButton(
                            onClick = { showDeleteConfirm = false },
                            modifier = Modifier.buttonSemantics(AppStrings.Cancelar, onClick = { showDeleteConfirm = false }),
                        ) {
                            Text(text = AppStrings.Cancelar)
                        }
                        Button(
                            onClick = {
                                showDeleteConfirm = false
                                hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
                                onDelete()
                            },
                            modifier = Modifier.buttonSemantics(
                                AppStrings.Eliminar,
                                onClick = {
                                    showDeleteConfirm = false
                                    hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onDelete()
                                },
                            ),
                        ) {
                            Text(text = AppStrings.Eliminar)
                        }
                    }
                }
            },
        )
    }
}
