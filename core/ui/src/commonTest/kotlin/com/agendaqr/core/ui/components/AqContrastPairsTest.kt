package com.agendaqr.core.ui.components

import com.agendaqr.core.ui.theme.AqAccents
import com.agendaqr.core.ui.theme.DarkAqColorScheme
import com.agendaqr.core.ui.theme.LightAqColorScheme
import com.agendaqr.core.ui.theme.contrastRatio
import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * Pares de estado y acento del Design System, más la paleta de identidad
 * de contextos validada en X-06.
 */
class AqContrastPairsTest {

    @Test
    fun context_accent_content_meets_aa_against_every_identity_block() {
        (AqAccents.Admitted + AqAccents.System).forEach { accent ->
            val ratio = contrastRatio(accent.onAccent, accent.background)
            assertTrue(ratio >= 4.5, "${accent.id}: onAccent/background = $ratio < 4.5:1")
        }
    }

    @Test
    fun primary_and_state_fills_have_accessible_content_in_both_themes() {
        listOf(
            "light" to LightAqColorScheme,
            "dark" to DarkAqColorScheme,
        ).forEach { (name, scheme) ->
            assertTrue(contrastRatio(scheme.onBrandFill, scheme.brandFill) >= 4.5, "$name primary")
            assertTrue(contrastRatio(scheme.onDanger, scheme.dangerFill) >= 4.5, "$name danger")
            assertTrue(contrastRatio(scheme.onSuccessFill, scheme.successFill) >= 4.5, "$name success")
            assertTrue(contrastRatio(scheme.onWarningFill, scheme.warningFill) >= 4.5, "$name warning")
        }
    }

    @Test
    fun focus_and_functional_field_border_meet_non_text_contrast() {
        listOf(LightAqColorScheme, DarkAqColorScheme).forEach { scheme ->
            listOf(scheme.background, scheme.surface, scheme.surfaceSecondary).forEach { surface ->
                assertTrue(contrastRatio(scheme.focus, surface) >= 3.0, "focus/surface")
            }
            assertTrue(contrastRatio(scheme.functionalBorder, scheme.surface) >= 3.0)
            assertTrue(
                contrastRatio(scheme.functionalBorder, scheme.inputSurface) >= 3.0,
                "functionalBorder/inputSurface",
            )
        }
    }

    @Test
    fun field_text_meets_aa_on_the_input_surface() {
        listOf(LightAqColorScheme, DarkAqColorScheme).forEach { scheme ->
            assertTrue(
                contrastRatio(scheme.textPrimary, scheme.inputSurface) >= 4.5,
                "textPrimary/inputSurface",
            )
            assertTrue(
                contrastRatio(scheme.textPlaceholder, scheme.inputSurface) >= 4.5,
                "textPlaceholder/inputSurface",
            )
        }
    }

    /**
     * Etiqueta, ayuda y error de un campo: el texto debe conservar AA sobre
     * la superficie de la página y sobre la superficie del propio campo en
     * ambos temas (la ayuda y la etiqueta usan `textSecondary`; el error,
     * `danger`).
     */
    @Test
    fun form_label_help_and_error_meet_aa_on_surface_and_input_surface() {
        listOf(LightAqColorScheme, DarkAqColorScheme).forEach { scheme ->
            listOf(scheme.surface, scheme.inputSurface).forEach { surface ->
                assertTrue(
                    contrastRatio(scheme.textSecondary, surface) >= 4.5,
                    "textSecondary/surface",
                )
                assertTrue(
                    contrastRatio(scheme.danger, surface) >= 4.5,
                    "danger/surface",
                )
            }
        }
    }

    /** D-02: los contenedores tonales derivados conservan AA. */
    @Test
    fun tone_content_meets_aa_on_derived_containers_in_both_themes() {
        listOf(
            "light" to LightAqColorScheme,
            "dark" to DarkAqColorScheme,
        ).forEach { (name, scheme) ->
            val pairs = listOf(
                "danger" to (scheme.danger to scheme.dangerContainer),
                "success" to (scheme.success to scheme.successContainer),
                "warning" to (scheme.warning to scheme.warningContainer),
                "info" to (scheme.info to scheme.infoContainer),
            )
            pairs.forEach { (tone, colors) ->
                val ratio = contrastRatio(colors.first, colors.second)
                assertTrue(ratio >= 4.5, "$name $tone content/container = $ratio < 4.5:1")
            }
        }
    }

    /** D10: todo par texto/fondo semántico cumple AA (>= 4.5:1) en ambos temas.
     *  `textTertiary` comparte el valor de `textSecondary` (no existe un tercer
     *  nivel de texto distinto en Moon; el mapeo es explícito y deliberado). */
    @Test
    fun text_on_background_meets_aa_in_both_themes() {
        listOf(
            "light" to LightAqColorScheme,
            "dark" to DarkAqColorScheme,
        ).forEach { (name, scheme) ->
            listOf(
                "textPrimary/background" to (scheme.textPrimary to scheme.background),
                "textPrimary/surface" to (scheme.textPrimary to scheme.surface),
                "textSecondary/background" to (scheme.textSecondary to scheme.background),
                "textSecondary/surface" to (scheme.textSecondary to scheme.surface),
                "textTertiary/background" to (scheme.textTertiary to scheme.background),
                "textTertiary/surface" to (scheme.textTertiary to scheme.surface),
            ).forEach { (label, colors) ->
                assertTrue(
                    contrastRatio(colors.first, colors.second) >= 4.5,
                    "$name $label = ${contrastRatio(colors.first, colors.second)} < 4.5:1",
                )
            }
        }
    }

    /** D10: todo par control/fondo semántico cumple AA (>= 4.5:1 para texto de
     *  control, >= 3:1 para bordes no textuales) en ambos temas. */
    @Test
    fun controls_meet_contrast_against_background_in_both_themes() {
        listOf(
            "light" to LightAqColorScheme,
            "dark" to DarkAqColorScheme,
        ).forEach { (name, scheme) ->
            listOf(
                "brandFill/onBrandFill" to (scheme.onBrandFill to scheme.brandFill),
                "dangerFill/onDanger" to (scheme.onDanger to scheme.dangerFill),
                "successFill/onSuccessFill" to (scheme.onSuccessFill to scheme.successFill),
                "emphasisText/emphasisSurface" to (scheme.emphasisText to scheme.emphasisSurface),
                // 2.1: chip seleccionado, texto e icono en Emphasis sobre la
                // superficie donde se pinta el chip (fondo tonal Jiren sobre
                // surface).
                "chip EmphasisText/surface" to (scheme.emphasisText to scheme.surface),
                "chip EmphasisIcon/surface" to (scheme.emphasisIcon to scheme.surface),
                "link/surface" to (scheme.link to scheme.surface),
                // T1: bordes funcionales de reposo de controles de entrada y
                // acción sobre sus superficies (PV-03: ≥ 3:1, no textuales).
                "AqTextInput border/inputSurface" to (scheme.functionalBorder to scheme.inputSurface),
                "AqTextArea border/inputSurface" to (scheme.functionalBorder to scheme.inputSurface),
                "AqSelect border/inputSurface" to (scheme.functionalBorder to scheme.inputSurface),
                "AqAuthCode border/background" to (scheme.functionalBorder to scheme.background),
                "AqCheckbox border/surface" to (scheme.functionalBorder to scheme.surface),
                "AqButton.Default border/surface" to (scheme.functionalBorder to scheme.surface),
            ).forEach { (label, colors) ->
                assertTrue(
                    contrastRatio(colors.first, colors.second) >= 4.5,
                    "$name $label = ${contrastRatio(colors.first, colors.second)} < 4.5:1",
                )
            }
            // Bordes funcionales de reposo son elementos no textuales: exigen
            // >= 3:1 (WCAG 1.4.11), no 4.5:1.
            listOf(
                "AqPinEntry key border/background" to (scheme.functionalBorder to scheme.surfaceContainerHighest),
            ).forEach { (label, colors) ->
                assertTrue(
                    contrastRatio(colors.first, colors.second) >= 3.0,
                    "$name $label = ${contrastRatio(colors.first, colors.second)} < 3:1",
                )
            }
            // `border` y `divider` son decorativos (beerus, < 3:1 a propósito por
            // fidelidad a Moon, ver STATE.md §3 y ADR-0060); solo los bordes
            // funcionales (functionalBorder) exigen >= 3:1, ya cubierto arriba.
        }
    }

}
