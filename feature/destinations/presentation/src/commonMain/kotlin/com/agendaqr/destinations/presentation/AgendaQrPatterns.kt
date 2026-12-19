package com.agendaqr.destinations.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import com.agendaqr.destinations.domain.QrAsset
import io.github.composefluent.ExperimentalFluentApi
import io.github.composefluent.FluentTheme
import io.github.composefluent.component.AccentButton
import io.github.composefluent.component.Button
import io.github.composefluent.component.DialogSize
import io.github.composefluent.component.FluentDialog
import io.github.composefluent.component.Icon
import io.github.composefluent.component.MenuFlyoutContainer
import io.github.composefluent.component.MenuFlyoutContainerScope
import io.github.composefluent.component.SubtleButton
import io.github.composefluent.component.Text
import io.github.composefluent.component.ToggleButton
import io.github.composefluent.icons.Icons
import io.github.composefluent.icons.filled.StarEmphasis
import io.github.composefluent.icons.regular.ArrowLeft
import io.github.composefluent.icons.regular.MoreHorizontal
import io.github.composefluent.icons.regular.StarEmphasis

/**
 * Patrones de presentación compartidos de Agenda QR.
 *
 * No es un Design System: no introduce tokens ni duplica la autoridad
 * visual (sigue siendo [FluentTheme] con los colores y tipografía de
 * Compose Fluent UI). Cada patrón es un envoltorio delgado sobre
 * componentes reales de Fluent o primitivas de Compose.
 */

/** Botón de regreso de pantalla (ícono + etiquada, estilo secundario). */
@Composable
internal fun BackButton(label: String, onBack: () -> Unit) {
    SubtleButton(
        onClick = onBack,
        modifier = Modifier
            .heightIn(min = 48.dp)
            .accessibleClickable(label = label, onClick = onBack),
    ) {
        Icon(imageVector = Icons.Regular.ArrowLeft, contentDescription = null)
        Text(text = label)
    }
}

/** Título de pantalla con semántica de encabezado. */
@Composable
internal fun ScreenTitle(text: String) {
    Text(
        text = text,
        style = FluentTheme.typography.title,
        modifier = Modifier.padding(top = 12.dp, bottom = 8.dp).semantics { heading() },
    )
}

/** Marca un botón como acción primaria (semántica de rol). */
internal fun Modifier.primaryButtonSemantics(): Modifier =
    semantics(mergeDescendants = true) { role = androidx.compose.ui.semantics.Role.Button }

/** Botón segmentado con estado seleccionado (radio). */
@Composable
internal fun SelectedSegmentButton(
    checked: Boolean,
    onCheckedChanged: (Boolean) -> Unit,
    label: String,
    icon: (@Composable () -> Unit)? = null,
    text: (@Composable () -> Unit)? = null,
) {
    io.github.composefluent.component.SegmentedButton(
        checked = checked,
        onCheckedChanged = onCheckedChanged,
        icon = icon,
        text = text,
        modifier = Modifier.heightIn(min = 48.dp).buttonSemantics(
            label = label,
            onClick = { onCheckedChanged(!checked) },
            role = Role.RadioButton,
            selected = checked,
        ),
    )
}

/** Encabezado editorial de pantalla: título, subtítulo opcional y regreso. */
@Composable
internal fun ScreenHeader(
    title: String,
    leadIn: String? = null,
    onBack: (() -> Unit)? = null,
    /** `false` cuando la pantalla ya aplica su margen horizontal al contenedor. */
    padded: Boolean = true,
    /** Acciones al final de la cabecera (p. ej. [OverflowMenu]); alineadas con la fila del botón Volver. */
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (padded) Modifier.padding(horizontal = 16.dp, vertical = 8.dp) else Modifier),
        verticalAlignment = Alignment.Top,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            onBack?.let { BackButton(AppStrings.Volver, it) }
            Text(
                text = title,
                style = FluentTheme.typography.title,
                modifier = Modifier.padding(top = 4.dp).semantics { heading() },
            )
            leadIn?.let {
                Text(
                    text = it,
                    style = FluentTheme.typography.body,
                    color = FluentTheme.colors.text.text.secondary,
                )
            }
        }
        trailing?.invoke()
    }
}

/**
 * Menú de desbordamiento (⋯) con el `MenuFlyout` de Fluent, anclado al botón.
 * Sustituye al diálogo modal con botones apilados: las acciones secundarias
 * se eligen en contexto, sin tapar la pantalla. Las opciones se declaran con
 * `MenuFlyoutItem` y cierran el menú con `isFlyoutVisible = false`.
 */
@Composable
internal fun OverflowMenu(
    label: String,
    flyout: @Composable MenuFlyoutContainerScope.() -> Unit,
) {
    MenuFlyoutContainer(
        flyout = flyout,
        content = {
            SubtleButton(
                onClick = { isFlyoutVisible = !isFlyoutVisible },
                modifier = Modifier
                    .size(48.dp)
                    .buttonSemantics(label, onClick = { isFlyoutVisible = !isFlyoutVisible }),
            ) {
                Icon(imageVector = Icons.Regular.MoreHorizontal, contentDescription = null)
            }
        },
    )
}

/** Título de sección dentro de una pantalla. */
@Composable
internal fun SectionHeading(text: String) {
    Text(
        text = text,
        style = FluentTheme.typography.subtitle,
        modifier = Modifier.padding(top = 12.dp, bottom = 4.dp).semantics { heading() },
    )
}

/** Contenedor de superficie (card) que agrupa información relacionada. */
@Composable
internal fun SurfaceContainer(
    modifier: Modifier = Modifier,
    content: @Composable androidx.compose.foundation.layout.BoxScope.() -> Unit,
) {
    Box(
        modifier = modifier
            .background(
                color = FluentTheme.colors.subtleFill.secondary,
                shape = FluentTheme.shapes.control,
            ),
        content = content,
    )
}

/** Estado vacío centrado: explica la ausencia y ofrece una acción principal (opcionalmente de acento). */
@Composable
internal fun EmptyState(
    imageVector: ImageVector,
    title: String,
    description: String? = null,
    primaryAction: (() -> Unit)? = null,
    primaryLabel: String? = null,
    /** Cuando la acción principal es la acción principal de la pantalla, se renderiza con variante de acento. */
    primaryAccent: Boolean = false,
    secondaryAction: (() -> Unit)? = null,
    secondaryLabel: String? = null,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
    ) {
        Icon(imageVector = imageVector, contentDescription = null, modifier = Modifier.size(40.dp))
        Text(
            text = title,
            style = FluentTheme.typography.subtitle,
            modifier = Modifier.semantics { heading() },
            textAlign = TextAlign.Center,
        )
        description?.let {
            Text(
                text = it,
                style = FluentTheme.typography.body,
                color = FluentTheme.colors.text.text.secondary,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                textAlign = TextAlign.Center,
            )
        }
        if (primaryAction != null && primaryLabel != null) {
            if (primaryAccent) {
                AccentButton(
                    onClick = primaryAction,
                    modifier = Modifier
                        .padding(top = 16.dp)
                        .heightIn(min = 48.dp)
                        .buttonSemantics(primaryLabel, onClick = primaryAction),
                ) {
                    Text(text = primaryLabel)
                }
            } else {
                SubtleButton(
                    onClick = primaryAction,
                    modifier = Modifier
                        .padding(top = 16.dp)
                        .heightIn(min = 48.dp)
                        .buttonSemantics(primaryLabel, onClick = primaryAction),
                ) {
                    Text(text = primaryLabel)
                }
            }
        }
        if (secondaryAction != null && secondaryLabel != null) {
            SubtleButton(
                onClick = secondaryAction,
                modifier = Modifier
                    .padding(top = 8.dp)
                    .heightIn(min = 48.dp)
                    .buttonSemantics(secondaryLabel, onClick = secondaryAction),
            ) {
                Text(text = secondaryLabel)
            }
        }
    }
}

/** Marca de favorito: estrella de Fluent como ToggleButton (check), objetivo táctil ≥ 48 dp. */
@Composable
internal fun FavoriteBadge(
    isFavorite: Boolean,
    onClick: (() -> Unit)? = null,
) {
    val enabled = onClick != null
    val label = if (isFavorite) AppStrings.QuitarFavorito else AppStrings.MarcarFavorito
    val hapticFeedback = LocalHapticFeedback.current
    ToggleButton(
        checked = isFavorite,
        onCheckedChanged = {
            hapticFeedback.performHapticFeedback(HapticFeedbackType.VirtualKey)
            onClick?.invoke()
        },
        disabled = !enabled,
        iconOnly = true,
        modifier = Modifier
            .size(48.dp)
            .buttonSemantics(
                label = label,
                onClick = { onClick?.invoke() },
                enabled = enabled,
                selected = isFavorite,
            ),
    ) {
        Icon(
            imageVector = if (isFavorite) Icons.Filled.StarEmphasis else Icons.Regular.StarEmphasis,
            contentDescription = null,
            modifier = Modifier.size(24.dp),
        )
    }
}

/** Línea divisoria decorativa con el trazo de Fluent (visible en ambos temas). */
@Composable
internal fun Divider(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .height(1.dp)
            .background(FluentTheme.colors.stroke.divider.default),
    )
}

/** Barra de navegación inferior para las superficies raíz. Un solo indicador de selección
 * (fondo de acento en la pestaña activa), semántica de pestaña y objetivo táctil ≥ 48 dp. */
@OptIn(ExperimentalFluentApi::class)
@Composable
internal fun BottomNav(
    destinations: List<NavDestinationItem>,
    selectedId: String,
    onSelect: (String) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        destinations.forEach { item ->
            val isSelected = appRouteNameOf(item.route) == selectedId
            val label = item.label
            val onClick = { onSelect(appRouteNameOf(item.route)) }
            val tabSemantics = Modifier.buttonSemantics(
                label = label,
                onClick = onClick,
                role = Role.Tab,
                selected = isSelected,
            )
            if (isSelected) {
                AccentButton(
                    onClick = onClick,
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).then(tabSemantics),
                    contentArrangement = androidx.compose.foundation.layout.Arrangement.Center,
                ) {
                    Text(
                        text = label,
                        style = FluentTheme.typography.bodyStrong,
                        color = FluentTheme.colors.text.onAccent.primary,
                        maxLines = 1,
                    )
                }
            } else {
                SubtleButton(
                    onClick = onClick,
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).then(tabSemantics),
                    contentArrangement = androidx.compose.foundation.layout.Arrangement.Center,
                ) {
                    Text(
                        text = label,
                        style = FluentTheme.typography.body,
                        color = FluentTheme.colors.text.text.secondary,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

/** Elemento de destino de la barra inferior. */
internal data class NavDestinationItem(val route: AppRoute, val label: String)

/** Lugar donde mostrar el QR real decodificado (se reutiliza en varios flujos). */
@Composable
internal fun QrAssetPreview(
    qr: QrAsset,
    size: Dp = 200.dp,
    contentDescription: String = "QR",
) {
    QrPreview(
        encodedQr = qr.encoded,
        modifier = Modifier.size(size),
        size = size,
        unavailableMessage = AppStrings.QrNoSePudoMostrar,
    )
    qr.content?.takeIf { it.isNotBlank() }?.let {
        Text(
            text = it,
            style = FluentTheme.typography.caption,
            color = FluentTheme.colors.text.text.secondary,
            modifier = Modifier.padding(top = 8.dp).fillMaxWidth(),
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
