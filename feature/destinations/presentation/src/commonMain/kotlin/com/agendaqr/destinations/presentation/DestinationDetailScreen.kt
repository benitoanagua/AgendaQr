package com.agendaqr.destinations.presentation
import io.github.composefluent.icons.Icons

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.agendaqr.destinations.domain.Destination
import com.agendaqr.destinations.domain.Operation
import com.agendaqr.destinations.domain.OperationType
import com.agendaqr.destinations.presentation.operationAmountText
import com.agendaqr.destinations.presentation.operationTitle
import com.agendaqr.destinations.presentation.operationTypeIcon
import io.github.composefluent.FluentTheme
import io.github.composefluent.component.AccentButton
import io.github.composefluent.component.Button
import io.github.composefluent.component.FluentDialog
import io.github.composefluent.component.Icon
import io.github.composefluent.component.SubtleButton
import io.github.composefluent.component.Text
import io.github.composefluent.icons.regular.QrCode
import io.github.composefluent.icons.regular.ArrowUpload
import io.github.composefluent.icons.regular.StarEdit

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
    var showOverflow by remember { mutableStateOf(false) }
    val humanMeta = listOfNotNull(
        destination.category?.takeIf { it.isNotBlank() },
        destination.note?.takeIf { it.isNotBlank() },
    ).joinToString(" · ")
    val recentActivities = operations.take(RECENT_ACTIVITIES_LIMIT)
    val hasMoreActivities = operations.size > RECENT_ACTIVITIES_LIMIT

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 8.dp)) {
        // —— Encabezado: identidad del destino + regreso ——
        ScreenHeader(
            title = destination.name.ifBlank { AppStrings.SinNombre },
            leadIn = humanMeta.takeIf { it.isNotBlank() },
            onBack = onBack,
            padded = false,
        )

        if (showOverflow) {
            FluentDialog(
                visible = true,
                content = {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp),
                    ) {
                        SubtleButton(
                            onClick = { onEdit(); showOverflow = false },
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                        ) {
                            Row(
                                modifier = Modifier,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(imageVector = Icons.Regular.StarEdit, contentDescription = null, modifier = Modifier.size(20.dp))
                                Text(text = AppStrings.EditarMetadatosReemplazarQr)
                            }
                        }
                        SubtleButton(
                            onClick = { onRegisterOperation(); showOverflow = false },
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                        ) {
                            Row(
                                modifier = Modifier,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(imageVector = Icons.Regular.ArrowUpload, contentDescription = null, modifier = Modifier.size(20.dp))
                                Text(text = AppStrings.RegistrarOperacion)
                            }
                        }
                        Button(
                            onClick = { showDeleteConfirm = true; showOverflow = false },
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                        ) {
                            Text(text = AppStrings.EliminarDestino)
                        }
                    }
                },
            )
        }

        // —— QR con protagonismo (representación real, no solo ícono) ——
        // La tarjeta del QR es tocable: abre la pantalla completa (misma acción que "Mostrar QR").
        @OptIn(ExperimentalFoundationApi::class)
        SurfaceContainer(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
                .combinedClickable(
                    onClick = onShowQr,
                    onLongClick = null,
                ),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = AppStrings.MuestraEsteCodigo,
                    style = FluentTheme.typography.body,
                    color = FluentTheme.colors.text.text.secondary,
                )
                QrAssetPreview(
                    qr = destination.qr,
                    size = 220.dp,
                )
                Row(
                    modifier = Modifier,
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    FavoriteBadge(
                        isFavorite = isFavorite,
                        onClick = { onToggleFavorite?.invoke(!isFavorite) },
                    )
                }
            }
        }

        // —— Acciones principales: Mostrar QR (primaria) y Compartir (secundaria) ——
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            AccentButton(
                onClick = onShowQr,
                modifier = Modifier.weight(1f).heightIn(min = 48.dp).primaryButtonSemantics(),
            ) {
                Text(text = AppStrings.MostrarQr)
            }
            SubtleButton(
                onClick = onShare,
                modifier = Modifier.weight(1f).heightIn(min = 48.dp),
            ) {
                Row(
                    modifier = Modifier,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(imageVector = Icons.Regular.QrCode, contentDescription = null)
                    Text(text = AppStrings.Compartir)
                }
            }
        }

        // —— Overflow "…": Editar, Registrar actividad, Eliminar ——
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            horizontalArrangement = Arrangement.End,
        ) {
            SubtleButton(
                onClick = { showOverflow = true },
            ) {
                Text(text = "…")
            }
        }

        if (humanMeta.isNotBlank()) {
            SurfaceContainer(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(imageVector = Icons.Regular.QrCode, contentDescription = null, modifier = Modifier.size(16.dp))
                    Text(
                        text = humanMeta,
                        style = FluentTheme.typography.body,
                        modifier = Modifier.weight(1f).padding(start = 8.dp),
                    )
                }
            }
        }

        // —— Actividad reciente ——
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
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = operationTypeIcon(activity.type),
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = operationTitle(activity), style = FluentTheme.typography.body)
                            Text(
                                text = formatDate(activity.occurredAt),
                                style = FluentTheme.typography.caption,
                                color = FluentTheme.colors.text.text.secondary,
                            )
                        }
                        Text(text = amountText ?: "", color = amountColor, style = FluentTheme.typography.bodyStrong)
                    }
                    if (index < recentActivities.lastIndex) {
                        Divider(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp))
                    }
                }
                if (hasMoreActivities) {
                    Button(
                        onClick = {},
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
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
                Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text = AppStrings.EliminarDestino)
                    Text(text = destination.name.ifBlank { AppStrings.SinNombre }, style = FluentTheme.typography.bodyStrong)
                    Text(text = AppStrings.irreversibleActionWarning, style = FluentTheme.typography.caption, color = FluentTheme.colors.text.text.secondary)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                    ) {
                        SubtleButton(onClick = { showDeleteConfirm = false }) {
                            Text(text = AppStrings.Cancelar)
                        }
                        Button(
                            onClick = { showDeleteConfirm = false; onDelete() },
                        ) {
                            Text(text = AppStrings.Eliminar)
                        }
                    }
                }
            },
        )
    }
}