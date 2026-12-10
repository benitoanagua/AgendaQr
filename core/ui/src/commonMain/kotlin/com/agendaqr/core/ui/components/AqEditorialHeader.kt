package com.agendaqr.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.agendaqr.core.ui.theme.AqColor
import com.agendaqr.core.ui.theme.AqCorner
import com.agendaqr.core.ui.theme.AqLayout
import com.agendaqr.core.ui.theme.AqMetrics
import com.agendaqr.core.ui.theme.AqSpacing
import com.agendaqr.core.ui.theme.AqSquircles
import com.agendaqr.core.ui.theme.AqTextStyles
import com.agendaqr.core.ui.theme.AqType
import com.agendaqr.core.ui.theme.AqWeight
import com.agendaqr.core.ui.theme.LocalAqColorScheme
import com.agendaqr.core.ui.theme.LocalAqFontFamily
import com.agendaqr.core.ui.theme.LocalAqMonoFontFamily

/**
 * Header editorial de pantalla (patrón de composición del sistema de diseño).
 *
 * Estructura:
 * - Título en rol display (texto grande, peso semibold, familia de interfaz)
 * - Badge mono opcional a la derecha del título (texto pequeño, mono, opaco)
 * - Botón "Más opciones" a la derecha que abre un [DropdownMenu] con [overflowActions]
 * - Divisor de 1 dp debajo del header
 *
 * No incluye navegación atrás: está pensado para pantallas de lista raíz
 * (Inicio, Contextos, Actividades) donde la navegación principal vive en la
 * barra inferior. Para pantallas con flecha atrás, usar [AqScreen] con
 * [onBack] y [AqAppBar].
 *
 * Todos los valores visuales provienen de tokens del spec; ningún literal
 * de color, radio o espaciado se define aquí.
 */
@Composable
fun AqEditorialHeader(
    title: String,
    badge: String? = null,
    overflowActions: List<AqAppBarAction> = emptyList(),
    /** copy accesible del botón "Más opciones" (requerido con overflowActions). */
    overflowLabel: String,
    onOverflowAction: ((AqAppBarAction) -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val scheme = LocalAqColorScheme.current
    val family = LocalAqFontFamily.current
    var menuExpanded by remember { mutableStateOf(false) }
    val layoutDirection = LocalLayoutDirection.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(scheme.surface)
            .statusBarsPadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = AqSpacing.Md),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(AqSpacing.Xs),
                modifier = Modifier.weight(1f),
            ) {
                Text(
                    text = title,
                    style = com.agendaqr.core.ui.theme.AqTextStyles.Heading2Xl.copy(
                        fontFamily = family,
                        color = scheme.textPrimary,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.semantics {
                        this[SemanticsProperties.Heading] = Unit
                    },
                )
                badge?.let { badgeText ->
                    Text(
                        text = badgeText,
                        style = com.agendaqr.core.ui.theme.AqTextStyles.Caption.copy(
                            fontFamily = LocalAqMonoFontFamily.current,
                            color = scheme.textSecondary,
                        ),
                        modifier = Modifier.padding(bottom = AqSpacing.Sm),
                    )
                }
            }

            if (overflowActions.isNotEmpty()) {
                Box {
                    Surface(
                        onClick = { menuExpanded = true },
                        shape = com.agendaqr.core.ui.theme.AqSquircles.InteractiveSm,
                        color = scheme.surface,
                        modifier = Modifier
                            .size(com.agendaqr.core.ui.theme.AqMetrics.ContextBadgeSize)
                            .testTag("editorial_header_more_button"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = AqIcons.More,
                                contentDescription = overflowLabel,
                                tint = scheme.textSecondary,
                                modifier = Modifier.size(com.agendaqr.core.ui.theme.AqMetrics.IconSizeCompact),
                            )
                        }
                    }
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false },
                    ) {
                        overflowActions.forEach { action ->
                            DropdownMenuItem(
                                text = { Text(action.label) },
                                leadingIcon = {
                                    action.icon?.let {
                                        Icon(
                                            imageVector = it,
                                            contentDescription = null,
                                            tint = scheme.textSecondary,
                                            modifier = Modifier.size(com.agendaqr.core.ui.theme.AqMetrics.IconSizeCompact),
                                        )
                                    }
                                },
                                onClick = {
                                    menuExpanded = false
                                    onOverflowAction?.invoke(action)
                                    action.onClick()
                                },
                            )
                        }
                    }
                }
            }
        }
        HorizontalDivider(
            thickness = com.agendaqr.core.ui.theme.AqMetrics.DividerHeight,
            color = scheme.divider,
        )
    }
}
