package com.agendaqr.core.ui.theme

import android.graphics.BlurMaskFilter
import android.graphics.Paint
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.nativeCanvas

/**
 * Sombra real de la silueta pin+flecha de [AqProgressPin] (equivalente a
 * `drawShadow(path, popo, shadowElevation)` de Flutter).
 *
 * Se pinta un solo Path que une el circulo del pin y el triangulo de la
 * flecha, con `BlurMaskFilter` (sigma = `aqShadowSigmaPx(blur)`), color
 * negro con el alfa de la capa y desplazamiento `offsetY`. Reproduce la
 * silueta difuminada desplazada hacia abajo de Moon en lugar del degradado
 * radial aproximado (que solo se justificaba por Robolectric, que no
 * rasteriza `BlurMaskFilter`).
 *
 * El `Paint` se crea en cada pasada de dibujo (sin `remember`, para no
 * requerir `@Composable` en la firma, igual que el `actual` original); el
 * `Path` es ligero y se reconstruye cada frame.
 */
internal actual fun Modifier.aqPinShadowPlatform(
    pinCenterX: Float,
    pinCenterY: Float,
    pinRadius: Float,
    arrowHalfWidth: Float,
    arrowBaseY: Float,
    arrowHeight: Float,
    blur: Float,
    offsetY: Float,
    alpha: Float,
): Modifier = drawBehind {
    val canvas = drawContext.canvas.nativeCanvas
    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.argb(
            (alpha * 255).toInt().coerceIn(0, 255),
            0,
            0,
            0,
        )
        maskFilter = BlurMaskFilter(
            aqShadowSigmaPx(blur).coerceAtLeast(1f),
            BlurMaskFilter.Blur.NORMAL,
        )
    }
    // Silueta unida: circulo del pin + triangulo de la flecha, ya
    // desplazados offsetY en Y (la sombra cae hacia abajo).
    val cy = pinCenterY + offsetY
    val path = Path().apply {
        addOval(
            Rect(
                pinCenterX - pinRadius,
                cy - pinRadius,
                pinCenterX + pinRadius,
                cy + pinRadius,
            ),
        )
        moveTo(pinCenterX - arrowHalfWidth, arrowBaseY + offsetY)
        lineTo(pinCenterX, arrowBaseY + arrowHeight + offsetY)
        lineTo(pinCenterX + arrowHalfWidth, arrowBaseY + offsetY)
        close()
    }
    canvas.drawPath(path.asAndroidPath(), paint)
}
