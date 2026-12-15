package com.agendaqr.core.ui.theme

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Shape
import androidx.compose.runtime.Composable

/**
 * Sombra wasmJs: aproximación por elevación de `Modifier.shadow` por capa.
 * La geometría exacta de `BoxShadow` (blur/offset/spread/alfa) no se pudo
 * verificar en este entorno (sin toolchain wasm para validar), por lo que se
 * conserva el fallback documentado (excepción E-22 mantenida).
 */
@Composable
internal actual fun Modifier.aqShadowPlatform(
    layers: List<AqShadowLayer>,
    shape: Shape,
): Modifier {
    var result = this
    layers.forEach { layer ->
        val color = AqPalette.black.copy(alpha = layer.alpha)
        result = result.shadow(
            elevation = layer.blur,
            shape = shape,
            clip = false,
            ambientColor = color,
            spotColor = color,
        )
    }
    return result
}
