package com.agendaqr.core.ui.theme

import android.graphics.BlurMaskFilter
import android.graphics.Paint
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

/**
 * Sombras reales estilo `BoxShadow` de Flutter: cada capa se dibuja sobre el
 * canvas nativo con `BlurMaskFilter` (difuminado gaussiano), desplazamiento
 * vertical y dispersión negativa contraída, igual que hace el engine de
 * Flutter para `BoxShadow(color, blurRadius, offset, spreadRadius)`.
 *
 * El constructor de `BlurMaskFilter(radius, ...)` ya convierte el radio en
 * sigma internamente (`sigma = 0.57735 * radius + 0.5`, la de
 * `Shadow.convertRadiusToSigma` de Flutter), así que se le pasa
 * `layer.blur.toPx()` directamente como radio; no se pre-aplica la
 * conversión dos veces (antes el blur quedaba al ~58 % del definido en Moon).
 *
 * El `Paint` y el `BlurMaskFilter` se crean una vez por combinación de capas
 * y densidad (`remember(layers, density)`) y se reutilizan por frame. El
 * `Path` de cada capa se calcula en cada pasada de dibujo usando
 * [AqShadowLayer.outlinePath]; son objetos ligeros y no alteran el resultado
 * visual.
 */
@Composable
internal actual fun Modifier.aqShadowPlatform(
    layers: List<AqShadowLayer>,
    shape: Shape,
): Modifier {
    val density = LocalDensity.current

    // Paint + MaskFilter por capa: se crean una vez por conjunto de capas y
    // densidad; el blur ya lleva su sigma aplicada por BlurMaskFilter.
    val paints = remember(layers, density) {
        layers.map { layer ->
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.argb(
                    (layer.alpha * 255).toInt().coerceIn(0, 255),
                    0,
                    0,
                    0,
                )
                maskFilter = BlurMaskFilter(
                    with(density) { layer.blur.toPx() }.coerceAtLeast(1f),
                    BlurMaskFilter.Blur.NORMAL,
                )
            }
        }
    }

    return drawBehind {
        val layoutDirection = drawContext.layoutDirection
        val size = drawContext.size
        val canvas = drawContext.canvas.nativeCanvas
        // Paths por capa: se recalculan cuando cambia el tamaño. Cada path
        // ya incorpora offsetY y spread (ver [aqShadowLayerPaths]); no se
        // vuelve a traducir el canvas por offsetY aquí.
        val paths = aqShadowLayerPaths(layers, shape, size, layoutDirection, density)
        for (i in layers.indices) {
            canvas.save()
            canvas.drawPath(paths[i].asAndroidPath(), paints[i])
            canvas.restore()
        }
    }
}
