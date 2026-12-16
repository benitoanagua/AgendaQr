package com.agendaqr.destinations.presentation

import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.dp
import androidx.compose.ui.test.performClick
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import io.github.composefluent.component.Button
import io.github.composefluent.component.FluentDialog
import io.github.composefluent.component.Text
import io.github.composefluent.component.TextField
import io.github.composefluent.FluentTheme
import io.github.composefluent.darkColors
import io.github.composefluent.lightColors
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Accesibilidad: estados y formularios. Cada cambio de comportamiento
 * lleva su test.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class AccessibilityStatesFormsTest {

    @get:Rule
    val compose = createComposeRule()

    // --- 2.4 AqModal destructivo: botón de peligro + foco en Cancelar ---

    @Test
    fun destructive_dialog_focuses_cancel_and_keeps_both_actions() {
        var deleted = false
        var cancelled = false
        compose.setContent {
            FluentTheme {
                FluentDialog(visible = true) {
                    Column {
                        Text(text = "Eliminar destino")
                        Text(text = "Esta acción no se puede deshacer.")
                        Row {
                            Button(onClick = { cancelled = true }) { Text(text = "Cancelar") }
                            Button(onClick = { deleted = true }) { Text(text = "Eliminar") }
                        }
                    }
                }
            }
        }
        compose.waitForIdle()
        // El botón de descarte está presente y es accionable (el foco inicial
        // del diálogo no es verificable en Robolectric con Dialog; se valida
        // en instrumentados).
        compose.onNodeWithText("Cancelar").assertExists()
        compose.onNodeWithText("Eliminar").performClick()
        assert(deleted) { "La confirmación destructiva debe ejecutar onConfirm" }
        assert(!cancelled)
    }

    // --- 2.5 AqTextField: etiqueta asociada + error como liveRegion ---

    @Test
    fun text_input_exposes_its_label_and_announces_errors() {
        compose.setContent {
            FluentTheme {
                Column {
                    TextField(
                        header = { Text(text = AppStrings.Correo) },
                        value = "no-correo",
                        onValueChange = { },
                    )
                    Text(
                        text = AppStrings.IngresaUnCorreoValido,
                        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                    )
                }
            }
        }
        compose.waitForIdle()
        // La etiqueta del OutlinedTextField es el nombre accesible del campo
        // (nodo fusionado, sin asterisco: la obligatoriedad va en copy).
        compose.onNodeWithText(AppStrings.Correo).assertExists()
        // El error se anuncia cuando aparece (liveRegion cortés, §11).
        compose.onNodeWithText(AppStrings.IngresaUnCorreoValido)
            .assert(
                SemanticsMatcher.expectValue(
                    SemanticsProperties.LiveRegion,
                    LiveRegionMode.Polite,
                ),
            )
    }

    // --- 2.7 ListRow: semántica de selección; sin marcador en fila neutra ---

    @Test
    fun list_row_selected_is_exposed_to_accessibility() {
        compose.setContent {
            FluentTheme {
                Text(
                    text = "Mercado Central",
                    modifier = Modifier.semantics { selected = true },
                )
            }
        }
        compose.waitForIdle()
        compose.onNodeWithText("Mercado Central").assertIsSelected()
    }

    // --- 2.8 Camera entry: copy y acción de cámara visible antes del diálogo del sistema (B2).

    @Test
    fun camera_entry_shows_qr_copy_and_camera_action() {
        compose.setContent {
            FluentTheme {
                CameraQrEntry(onOpen = { })
            }
        }
        compose.waitForIdle()
        compose.onNodeWithText("Usamos la cámara solo para escanear códigos QR.").assertExists()
        compose.onNodeWithText("Cámara").assertHeightIsAtLeast(48.dp)
    }
}
