package com.agendaqr.core.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Pruebas de geometría de sombra sobre [aqShadowLayerBounds] y
 * [aqShadowLayerGenericBounds].
 *
 * Verifica que cada capa de [AqShadow] produce los bounds esperados sobre una
 * forma de 100x40 dp: contracción/expansión por `spread`, desplazamiento por
 * `offsetY` aplicado UNA sola vez, y coherencia entre Rectangle, Rounded y
 * Generic (squircles).
 *
 * Corrobora el bug corregido en ADR-0062:
 *   - Sm.light[1] (blur 6, offsetY 6, spread -6) sobre 100x40 dp produce un
 *     path de 88x28 dp desplazado (6, 12) dp respecto a la forma original:
 *     borde inferior coincide con el de la forma (40 dp) y los laterales
 *     quedan 6 dp hacia dentro. Con el bug anterior (offset duplicado y
 *     spread invertido) el borde inferior era 52 dp y la sombra se extendía
 *     24 dp.
 *
 * Density = 1f, así que 1 dp = 1 px y los valores dp coinciden numéricamente
 * con los bounds en px.
 *
 * Nota de entorno: Robolectric no rasteriza [android.graphics.Path], por lo
 * que Rectangle y Rounded se verifican mediante [aqShadowLayerBounds] (que no
 * construye un Path Android) y Generic mediante [aqShadowLayerGenericBounds]
 * (análogamente). El path real de squircle se rasteriza solo en dispositivo.
 */
class AqShadowGeometryTest {

    private val size = Size(100f, 40f)
    private val density = Density(1f)
    private val layoutDirection = LayoutDirection.Ltr

    /** Shape sintética que devuelve [Outline.Generic] con un Path vacío, sin
     *  construir un Path Android (que Robolectric no simula). */
    private val genericShape = object : Shape {
        override fun createOutline(
            size: Size,
            layoutDirection: LayoutDirection,
            density: Density,
        ): Outline = Outline.Generic(Path())
    }

    private fun boundsFor(layer: AqShadowLayer, shape: Shape): Rect {
        return aqShadowLayerBounds(listOf(layer), shape, size, layoutDirection, density)[0]
    }

    private fun assertRect(
        label: String,
        actual: Rect,
        expectedLeft: Float,
        expectedTop: Float,
        expectedRight: Float,
        expectedBottom: Float,
    ) {
        assertEquals(expectedLeft, actual.left, 0.5f, "$label left")
        assertEquals(expectedTop, actual.top, 0.5f, "$label top")
        assertEquals(expectedRight, actual.right, 0.5f, "$label right")
        assertEquals(expectedBottom, actual.bottom, 0.5f, "$label bottom")
    }

    /** Sm.light[1]: blur 6, offsetY 6, spread -6. Sobre 100x40 dp el path
     *  mide 88x28 dp y queda desplazado (6, 12) dp respecto a la forma
     *  original: borde inferior coincide con el de la forma (40 dp) y los
     *  laterales quedan 6 dp hacia dentro. */
    @Test
    fun smLightLayer1_rectangle_bounds() {
        val r = boundsFor(AqShadow.Sm.light[1], RectangleShape)
        assertRect(
            "Sm.light[1] Rectangle",
            r,
            6f, 12f, 94f, 40f,
        )
    }

    @Test
    fun smLightLayer1_rounded_bounds() {
        val r = boundsFor(AqShadow.Sm.light[1], RoundedCornerShape(8.dp))
        assertRect(
            "Sm.light[1] Rounded",
            r,
            6f, 12f, 94f, 40f,
        )
    }

    @Test
    fun smLightLayer1_generic_squircle_bounds() {
        val r = boundsFor(AqShadow.Sm.light[1], genericShape)
        assertRect(
            "Sm.light[1] Generic squircle",
            r,
            6f, 12f, 94f, 40f,
        )
    }

    @Test
    fun genericBounds_formula_coincide_con_rect_reducido() {
        // Generic con spread -6 sobre 100x40: reduzco 12 dp cada eje → 88x28,
        // translado (6, 12).
        val r = aqShadowLayerGenericBounds(size, -6f, 6f)
        assertRect("generic squircle", r, 6f, 12f, 94f, 40f)
        // Generic con spread 0: sin contraer, solo offsetY.
        val r0 = aqShadowLayerGenericBounds(size, 0f, 6f)
        assertRect("generic squircle spread 0", r0, 0f, 6f, 100f, 46f)
    }

    @Test
    fun rectangle_all_layers_light() {
        // layer[0] de cada nivel: spread 0, offsetY 0 → bounds = forma.
        AqShadow.entries.forEach { level ->
            val l0 = boundsFor(level.light[0], RectangleShape)
            assertRect(
                "${level.name} layer[0] Rectangle",
                l0,
                0f, 0f, 100f, 40f,
            )
        }
        // Md.light[1]: offsetY 12.
        val md1 = boundsFor(AqShadow.Md.light[1], RectangleShape)
        assertRect("Md.light[1] Rectangle", md1, 0f, 12f, 100f, 52f)
        // Lg.light[1]: offsetY 8.
        val lg1 = boundsFor(AqShadow.Lg.light[1], RectangleShape)
        assertRect("Lg.light[1] Rectangle", lg1, 0f, 8f, 100f, 48f)
        // Xl.light[2]: offsetY 32.
        val xl2 = boundsFor(AqShadow.Xl.light[2], RectangleShape)
        assertRect("Xl.light[2] Rectangle", xl2, 0f, 32f, 100f, 72f)
    }

    @Test
    fun dark_layers_offset_es_mayor_o_igual_que_light() {
        // En tema oscuro las sombras se desplazan más hacia abajo que en claro.
        AqShadow.entries.forEach { level ->
            level.light.forEachIndexed { i, l ->
                val dark = level.dark.getOrNull(i) ?: return@forEachIndexed
                val lightBounds = boundsFor(l, RectangleShape)
                val darkBounds = boundsFor(dark, RectangleShape)
                assertEquals(lightBounds.left, darkBounds.left, 0.5f, "${level.name}[$i] dark left")
                assertTrue(
                    darkBounds.top >= lightBounds.top - 0.5f,
                    "${level.name}[$i] dark top (${darkBounds.top}) >= light top (${lightBounds.top})",
                )
                assertEquals(lightBounds.right, darkBounds.right, 0.5f, "${level.name}[$i] dark right")
                assertTrue(
                    darkBounds.bottom >= lightBounds.bottom - 0.5f,
                    "${level.name}[$i] dark bottom (${darkBounds.bottom}) >= light bottom (${lightBounds.bottom})",
                )
            }
        }
    }
}
