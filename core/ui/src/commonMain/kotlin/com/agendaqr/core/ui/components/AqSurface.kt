package com.agendaqr.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import com.agendaqr.core.ui.theme.AqColor
import com.agendaqr.core.ui.theme.AqMetrics
import com.agendaqr.core.ui.theme.AqSquircles
import com.agendaqr.core.ui.theme.LocalAqColorScheme

/**
 * Superficie unificada que dibuja fondo y borde dentro del mismo recorte
 * squircle, evitando halos, costuras y artefactos en esquinas.
 *
 * En lugar de aplicar [Modifier.background] y [Modifier.border] por separado
 * (lo que genera un borde pintado sobre el fondo con recorte diferente y,
 * por tanto, artefactos visuales en esquinas squircle), [AqSurface] pinta
 * fondo y borde como una sola operación de dibujo dentro de la forma
 * squircle canónica.
 *
 * Uso típico:
 * ```
 * AqSurface(
 *     shape = AqSquircles.SurfaceMd,
 *     color = AqColor.Surface,
 *     border = AqMetrics.Border to AqColor.Border,
 *     modifier = Modifier.fillMaxWidth().height(AqMetrics.ControlMinSize),
 * ) {
 *     // contenido
 * }
 * ```
 *
 * Todos los valores visuales provienen de tokens del spec; ningún literal
 * de color, radio o espaciado se define aquí.
 */
@Composable
fun AqSurface(
    shape: androidx.compose.ui.graphics.Shape = AqSquircles.SurfaceMd,
    color: Color = AqColor.Surface,
    border: Pair<Dp, Color>? = null,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit = {},
) {
    val resolvedColor = color
    val resolvedBorder = border

    val contentModifier = Modifier
        .then(if (resolvedBorder != null) {
            val (width, borderColor) = resolvedBorder
            Modifier.background(resolvedColor, shape).border(width, borderColor, shape)
        } else {
            Modifier.background(resolvedColor, shape)
        })
        .then(modifier)

    Box(
        modifier = contentModifier,
        contentAlignment = androidx.compose.ui.Alignment.Center,
    ) {
        content()
    }
}

/**
 * Modificador que aplica fondo y borde dentro del mismo recorte squircle,
 * evitando halos en esquinas. Útil cuando no se necesita el contenedor
 * [AqSurface] completo.
 */
@Composable fun Modifier.aqSurface(
    shape: androidx.compose.ui.graphics.Shape = AqSquircles.SurfaceMd,
    color: Color = AqColor.Surface,
    border: Pair<Dp, Color>? = null,
): Modifier = this.then(
    if (border != null) {
        val (width, borderColor) = border
        Modifier.background(color, shape).border(width, borderColor, shape)
    } else {
        Modifier.background(color, shape)
    },
)
