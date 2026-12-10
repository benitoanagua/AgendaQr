package com.agendaqr.destinations.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import com.agendaqr.core.ui.components.AqAccordion
import com.agendaqr.core.ui.components.AqAppBarAction
import com.agendaqr.core.ui.components.AqButton
import com.agendaqr.core.ui.components.AqButtonVariant
import com.agendaqr.core.ui.components.AqEditorialHeader
import com.agendaqr.core.ui.components.AqFavoriteToggle
import com.agendaqr.core.ui.components.AqIcons
import com.agendaqr.core.ui.components.AqMenuItem
import com.agendaqr.core.ui.components.AqModal
import com.agendaqr.core.ui.components.AqQrPreview
import com.agendaqr.core.ui.components.AqScreen
import com.agendaqr.core.ui.components.AqSectionTitle
import com.agendaqr.core.ui.components.AqText
import com.agendaqr.core.ui.components.AqToastHost
import com.agendaqr.core.ui.components.AqToastHostState
import com.agendaqr.core.ui.components.rememberAqClipboard
import com.agendaqr.core.ui.theme.AqColor
import com.agendaqr.core.ui.theme.AqMetrics
import com.agendaqr.core.ui.theme.AqSize
import com.agendaqr.core.ui.theme.AqSpacing
import com.agendaqr.core.ui.theme.AqType
import com.agendaqr.core.ui.theme.AqWeight
import com.agendaqr.core.ui.theme.LocalAqMonoFontFamily
import com.agendaqr.destinations.domain.Destination
import com.agendaqr.destinations.domain.Operation
import com.agendaqr.destinations.domain.OperationType
import com.agendaqr.destinations.presentation.operationAmountText
import com.agendaqr.destinations.presentation.operationTitle
import com.agendaqr.destinations.presentation.operationTypeIcon
import com.agendaqr.destinations.presentation.operationTypeTone

private const val RECENT_ACTIVITIES_LIMIT = 3

/**
 * S05 — Detalle de un destino.
 *
 * La tarea central es MOSTRAR el QR (primaria); Compartir es secundaria.
 * Registrar actividad, Editar y Eliminar viven en el overflow "Más"; la
 * eliminación mantiene su diálogo destructivo con Confirmar/Cancelar y el
 * anuncio "Eliminado" vía el [AqToastHostState] compartido de la app.
 * El valor codificado del QR nunca se muestra como texto: la fila de
 * acceso al QR lleva la vista previa como miniatura y metadatos humanos
 * (categoría/nota), no datos técnicos.
 *
 * Muestra las últimas actividades del destino (hasta [RECENT_ACTIVITIES_LIMIT])
 * con enlace "Ver todas" cuando hay más, y permite alternar el favorito.
 */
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
    /** Dock/overflow: registrar una actividad (S07, sin preasociación). */
    onRegisterOperation: () -> Unit = {},
    appHosts: AppHosts? = null,
) {
    var showDeleteConfirm by remember { mutableStateOf(false) }
    val haptics = LocalHapticFeedback.current
    val humanMeta = listOfNotNull(
        destination.category?.takeIf { it.isNotBlank() },
        destination.note?.takeIf { it.isNotBlank() },
    ).joinToString(" · ").takeIf { it.isNotBlank() }
    val recentActivities = operations.take(RECENT_ACTIVITIES_LIMIT)
    val hasMoreActivities = operations.size > RECENT_ACTIVITIES_LIMIT
    AqScreen(
        title = destination.name.ifBlank { AppStrings.SinNombre },
        onBack = onBack,
        backLabel = AppStrings.Volver,
        actions = if (onToggleFavorite != null) {
            listOf(
                AqAppBarAction(
                    label = if (isFavorite) AppStrings.QuitarFavorito else AppStrings.MarcarFavorito,
                    icon = AqIcons.Favorite,
                    onClick = { onToggleFavorite(!isFavorite) },
                ),
            )
        } else {
            emptyList()
        },
        overflowActions = listOf(
            AqAppBarAction(AppStrings.RegistrarOperacion, AqIcons.Register, onRegisterOperation),
            AqAppBarAction(AppStrings.Editar, AqIcons.Edit, onEdit),
            AqAppBarAction(AppStrings.Eliminar, AqIcons.Trash, { showDeleteConfirm = true }),
        ),
        overflowLabel = AppStrings.Mas,
        statusContent = appHosts?.status,
        toastHost = appHosts?.toastHost?.let { host -> { AqToastHost(host) } },
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(AqSize.Sm),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            AqMenuItem(
                title = AppStrings.MuestraEsteCodigo,
                subtitle = humanMeta,
                onClick = onShowQr,
                leading = {
                    AqQrPreview(
                        encodedQr = destination.qr.encoded,
                        size = AqSize.Md,
                    )
                },
                trailing = {
                    if (onToggleFavorite != null) {
                        AqFavoriteToggle(
                            favorite = isFavorite,
                            onCheckedChange = { onToggleFavorite(it) },
                            contentDescription = if (isFavorite) AppStrings.QuitarFavorito else AppStrings.MarcarFavorito,
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            )
            AqButton(
                label = AppStrings.MostrarQr,
                onClick = onShowQr,
                variant = AqButtonVariant.Primary,
                modifier = Modifier.fillMaxWidth(),
            )
            // Contenido decodificado del QR: bloque expandible, seleccionable y copiable.
            destination.qr.content?.takeIf { it.isNotBlank() }?.let { qrContent ->
                val copyToClipboard = rememberAqClipboard()
                var accordionExpanded by remember { mutableStateOf(false) }
                AqAccordion(
                    title = AppStrings.ContenidoQR,
                    expanded = accordionExpanded,
                    onToggle = { accordionExpanded = !accordionExpanded },
                    content = {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(AqSpacing.Xs),
                        ) {
                            AqText(
                                text = qrContent,
                                size = AqType.Body,
                            )
                            AqButton(
                                label = AppStrings.Copiar,
                                onClick = { copyToClipboard(qrContent) },
                                variant = AqButtonVariant.Text,
                            )
                        }
                    },
                )
            }
            AqButton(
                label = AppStrings.Compartir,
                onClick = onShare,
                variant = AqButtonVariant.Text,
                modifier = Modifier.fillMaxWidth(),
            )
            // Últimas actividades del destino.
            if (recentActivities.isNotEmpty()) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(AqSpacing.Xs),
                ) {
                    AqSectionTitle(text = AppStrings.UltimasActividades)
                    recentActivities.forEachIndexed { index, activity ->
                        val amountText = operationAmountText(activity)
                        val amountColor = if (activity.type == OperationType.COBRO) {
                            AqColor.Success
                        } else {
                            AqColor.Danger
                        }
                        val isLast = index == recentActivities.lastIndex
                        AqMenuItem(
                            title = operationTitle(activity),
                            subtitle = activity.concept?.takeIf { it.isNotBlank() },
                            onClick = { },
                            leading = {
                                com.agendaqr.core.ui.components.AqIcon(
                                    imageVector = operationTypeIcon(activity.type),
                                    contentDescription = null,
                                    size = com.agendaqr.core.ui.theme.AqMetrics.IconSizeCompact,
                                    tint = amountColor,
                                )
                            },
                            trailing = {
                                amountText?.let {
                                    AqText(
                                        it,
                                        size = AqType.MonoAmount,
                                        fontWeight = AqWeight.SemiBold,
                                        color = amountColor,
                                        fontFamily = LocalAqMonoFontFamily.current,
                                    )
                                }
                            },
                            meta = {
                                androidx.compose.foundation.layout.Row(
                                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(com.agendaqr.core.ui.theme.AqSpacing.Xs),
                                ) {
                                    com.agendaqr.core.ui.components.AqIcon(
                                        imageVector = com.agendaqr.core.ui.components.AqIcons.Calendar,
                                        contentDescription = null,
                                        size = com.agendaqr.core.ui.theme.AqMetrics.IconSizeCompact,
                                        tint = com.agendaqr.core.ui.theme.AqColor.TextTertiary,
                                    )
                                    AqText(
                                        text = com.agendaqr.destinations.presentation.formatDate(activity.occurredAt),
                                        color = com.agendaqr.core.ui.theme.AqColor.TextTertiary,
                                        size = com.agendaqr.core.ui.theme.AqType.Caption,
                                    )
                                }
                            },
                            selected = false,
                            showDivider = !isLast,
                        )
                    }
                    if (hasMoreActivities) {
                        com.agendaqr.core.ui.components.AqText(
                            text = AppStrings.VerMas,
                            size = com.agendaqr.core.ui.theme.AqType.BodySm,
                            color = com.agendaqr.core.ui.theme.AqColor.Link,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = AqSpacing.Xs),
                        )
                    }
                }
            }
        }
    }

    if (showDeleteConfirm) {
        AqModal(
            title = AppStrings.EliminarDestino,
            dismissLabel = AppStrings.Cancelar,
            confirmLabel = AppStrings.Eliminar,
            destructive = true,
            onConfirm = {
                showDeleteConfirm = false
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                appHosts?.toastHost?.show(AppStrings.Eliminado)
                onDelete()
            },
            onDismissRequest = { showDeleteConfirm = false },
            content = {
                // Aviso destructivo: la fila del modal queda en el copy del
                // título/confirmación; el cuerpo repite la consecuencia.
            },
        )
    }
}
