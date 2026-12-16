package com.agendaqr.destinations.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.agendaqr.destinations.domain.QrAsset
import io.github.composefluent.FluentTheme
import io.github.composefluent.component.Button
import io.github.composefluent.component.Icon
import io.github.composefluent.component.Text
import io.github.composefluent.icons.Icons
import io.github.composefluent.icons.regular.ArrowLeft
import io.github.composefluent.icons.regular.StarEdit
import io.github.composefluent.shape.FluentRoundedCornerShape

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
    Button(onClick = onBack, modifier = Modifier) {
        Icon(imageVector = Icons.Regular.ArrowLeft, contentDescription = label)
        Text(text = label)
    }
}

/** Título de pantalla con semántica de encabezado. */
@Composable
internal fun ScreenTitle(text: String) {
    Text(
        text = text,
        style = FluentTheme.typography.title,
        modifier = Modifier.semantics { heading() },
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
    icon: (@Composable () -> Unit)? = null,
    text: (@Composable () -> Unit)? = null,
) {
    io.github.composefluent.component.SegmentedButton(
        checked = checked,
        onCheckedChanged = onCheckedChanged,
        icon = icon,
        text = text,
        modifier = Modifier.semantics(mergeDescendants = true) { selected = checked; role = androidx.compose.ui.semantics.Role.RadioButton },
    )
}

/** Encabezado editorial de pantalla: título, subtítulo opcional y regreso. */
@Composable
internal fun ScreenHeader(
    title: String,
    leadIn: String? = null,
    onBack: (() -> Unit)? = null,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        onBack?.let { BackButton(AppStrings.Volver, it) }
        Text(
            text = title,
            style = FluentTheme.typography.title,
            modifier = Modifier.semantics { heading() },
        )
        leadIn?.let {
            Text(
                text = it,
                style = FluentTheme.typography.body,
                color = FluentTheme.colors.text.text.secondary,
            )
        }
    }
}

/** Título de sección dentro de una pantalla. */
@Composable
internal fun SectionHeading(text: String) {
    Text(
        text = text,
        style = FluentTheme.typography.subtitle,
        modifier = Modifier.semantics { heading() },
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
                shape = FluentRoundedCornerShape(FluentTheme.cornerRadius.control),
            ),
        content = content,
    )
}

/** Estado vacío centrado: explica la ausencia y ofrece una acción principal. */
@Composable
internal fun EmptyState(
    imageVector: ImageVector,
    title: String,
    description: String? = null,
    primaryAction: (() -> Unit)? = null,
    primaryLabel: String? = null,
    secondaryAction: (() -> Unit)? = null,
    secondaryLabel: String? = null,
) {
    Column(
        modifier = Modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(imageVector = imageVector, contentDescription = null, modifier = Modifier.size(48.dp))
        Text(text = title, style = FluentTheme.typography.title)
        description?.let {
            Text(
                text = it,
                style = FluentTheme.typography.body,
                color = FluentTheme.colors.text.text.secondary,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
        if (primaryAction != null && primaryLabel != null) {
            Button(
                onClick = primaryAction,
                modifier = Modifier.padding(top = 16.dp).heightIn(min = 48.dp),
            ) {
                Text(text = primaryLabel)
            }
        }
        if (secondaryAction != null && secondaryLabel != null) {
            Button(
                onClick = secondaryAction,
                modifier = Modifier.padding(top = 8.dp),
            ) {
                Text(text = secondaryLabel)
            }
        }
    }
}

/** Tarjeta compacta de favorito: ícono estrella. */
@Composable
internal fun FavoriteBadge(
    isFavorite: Boolean,
    onClick: (() -> Unit)? = null,
) {
    Icon(
        imageVector = Icons.Regular.StarEdit,
        contentDescription = if (isFavorite) AppStrings.QuitarFavorito else AppStrings.MarcarFavorito,
        modifier = Modifier.size(20.dp).padding(horizontal = 4.dp),
    )
}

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
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            maxLines = 2,
        )
    }
}
