package com.agendaqr.core.ui.theme

import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape

/**
 * Pintado de plataforma de las capas de [AqShadow]. En Android se dibuja con
 * `BlurMaskFilter` sobre el canvas nativo para reproducir los `BoxShadow` de
 * Moon (blur/offset/spread reales); en el resto de plataformas se conserva la
 * aproximación por elevación de `Modifier.shadow`.
 */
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
