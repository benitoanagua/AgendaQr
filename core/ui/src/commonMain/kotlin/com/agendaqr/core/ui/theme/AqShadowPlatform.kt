package com.agendaqr.core.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlin.math.abs


/**
 * Pintado de plataforma de las capas de [AqShadow]. En Android se dibuja con
 * `BlurMaskFilter` sobre el canvas nativo para reproducir los `BoxShadow` de
 * Moon (blur/offset/spread reales); en el resto de plataformas se conserva la
 * aproximación por elevación de `Modifier.shadow`.
 */
@Composable
internal expect fun Modifier.aqShadowPlatform(
    layers: List<AqShadowLayer>,
    shape: Shape,
): Modifier

/**
 * Convierte un `blur` en dp a sigma en px usando la misma fórmula que
 * `Shadow.convertRadiusToSigma` de Flutter / el engine de Skia:
 * `sigma = 0.57735 * blurRadius + 0.5`.
 *
 * Se comparte entre las tres plataformas para que el desenfreno sea idéntico
 * en Android (`BlurMaskFilter`), iOS y wasmJs (Skia).
 */
internal fun aqShadowSigmaPx(blurPx: Float): Float = 0.57735f * blurPx + 0.5f

/**
 * Margen mínimo (en dp) para que la sombra de [level] quepa dentro del popup:
 * `máximo(blur + |offsetY|)` entre todas las capas, en claro y oscuro.
 * Se usa para aplicar `padding(bleed)` a la tarjeta dentro de un [Popup]
 * y evitar que el recorte de la ventana elimine la sombra.
 */
internal fun aqShadowBleed(level: AqShadow, density: Density): Dp {
    val light = level.light.map { layer ->
        Dp(with(density) { layer.blur.toPx() + abs(layer.offsetY.toPx()) })
    }.maxOrNull() ?: AqLayout.Zero
    val dark = level.dark.map { layer ->
        Dp(with(density) { layer.blur.toPx() + abs(layer.offsetY.toPx()) })
    }.maxOrNull() ?: AqLayout.Zero
    return if (light > dark) light else dark
}

/**
 * Devuelve el path de la sombra para esta capa, ya desplazado por [offsetY] y
 * contraído/expandido por [spread], listo para pintarse con blur.
 *
 * - [Outline.Rectangle]: se ajusta el rect (spread negativo lo contrae).
 * - [Outline.Rounded]: se ajustan el rect y cada radio de esquina
 *   (`spread` negativo reduce el radio, piso en 0, como `BoxShadow` de
 *   Flutter).
 * - [Outline.Generic] (squircles): se vuelve a pedir
 *   `shape.createOutline` con `size - 2*spread` por eje y se traslada el path
 *   `spread` en x e y. Nunca se "contrae" un `Path` directamente.
 *
 * El desplazamiento vertical [offsetY] se incorpora al path resultante.
 */
internal fun AqShadowLayer.outlinePath(
    shape: Shape,
    size: Size,
    layoutDirection: LayoutDirection,
    density: Density,
): Path {
    val spreadPx = with(density) { spread.toPx() }
    val offsetYpx = with(density) { offsetY.toPx() }
    val path = Path()

    when (val outline = shape.createOutline(size, layoutDirection, density)) {
        is Outline.Rectangle -> {
            val r = outline.rect
            path.addRect(
                rect = Rect(
                    left = r.left - spreadPx,
                    top = r.top - spreadPx + offsetYpx,
                    right = r.right + spreadPx,
                    bottom = r.bottom + spreadPx + offsetYpx,
                ),
                direction = Path.Direction.Clockwise,
            )
        }
        is Outline.Rounded -> {
            val rr = outline.roundRect
            path.addRoundRect(
                roundRect = RoundRect(
                    left = rr.left - spreadPx,
                    top = rr.top - spreadPx + offsetYpx,
                    right = rr.right + spreadPx,
                    bottom = rr.bottom + spreadPx + offsetYpx,
                    topLeftCornerRadius = CornerRadius(
                        x = (rr.topLeftCornerRadius.x + spreadPx).coerceAtLeast(0f),
                        y = (rr.topLeftCornerRadius.y + spreadPx).coerceAtLeast(0f),
                    ),
                    topRightCornerRadius = CornerRadius(
                        x = (rr.topRightCornerRadius.x + spreadPx).coerceAtLeast(0f),
                        y = (rr.topRightCornerRadius.y + spreadPx).coerceAtLeast(0f),
                    ),
                    bottomRightCornerRadius = CornerRadius(
                        x = (rr.bottomRightCornerRadius.x + spreadPx).coerceAtLeast(0f),
                        y = (rr.bottomRightCornerRadius.y + spreadPx).coerceAtLeast(0f),
                    ),
                    bottomLeftCornerRadius = CornerRadius(
                        x = (rr.bottomLeftCornerRadius.x + spreadPx).coerceAtLeast(0f),
                        y = (rr.bottomLeftCornerRadius.y + spreadPx).coerceAtLeast(0f),
                    ),
                ),
                direction = Path.Direction.Clockwise,
            )
        }
        is Outline.Generic -> {
            val reduced = Size(
                width = (size.width - 2 * spreadPx).coerceAtLeast(0f),
                height = (size.height - 2 * spreadPx).coerceAtLeast(0f),
            )
            val reducedOutline = shape.createOutline(reduced, layoutDirection, density)
            val reducedPath = if (reducedOutline is Outline.Generic) {
                reducedOutline.path
            } else {
                Path()
            }
            path.addPath(reducedPath, Offset(spreadPx, spreadPx + offsetYpx))
        }
    }

    return path
}
