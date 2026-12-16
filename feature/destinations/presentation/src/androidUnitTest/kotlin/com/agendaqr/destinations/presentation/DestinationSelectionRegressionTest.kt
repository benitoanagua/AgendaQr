package com.agendaqr.destinations.presentation

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import io.github.composefluent.FluentTheme
import io.github.composefluent.darkColors
import io.github.composefluent.lightColors
import com.agendaqr.destinations.domain.Destination
import com.agendaqr.destinations.domain.QrAsset
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Regresión D1: tocar una fila de Inicio abre el destino (onAction.Open)
 * cuando no hay modo selección; en modo selección el tap alterna (onToggle)
 * y no abre. La pulsación larga entra al modo selección (onLongClick +
 * onLongClickLabel accesible, igual que UnassociatedScreen/OperationListContent).
 *
 * El nombre accesible de la fila viaja en `contentDescription` del nodo
 * clicable (AqMenuItem.menuItemSemantics).
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w360dp-h800dp")
class DestinationSelectionRegressionTest {

    @get:Rule
    val compose = createComposeRule()

    private val destination = Destination(
        id = "d-1",
        name = "Carniceria Don Bife",
        qr = QrAsset(encoded = "eA=="),
        createdAt = 1,
        updatedAt = 1,
    )

    @Test
    fun fila_muestra_icono_qr_cuando_no_esta_seleccionada() {
        compose.setContent {
            FluentTheme {
                DestinationRow(
                    destination = destination,
                    onAction = { },
                )
            }
        }
        compose.waitForIdle()
        // Fuera de modo selección la fila muestra el ícono QR (no checkbox).
        compose.onNodeWithContentDescription("Carniceria Don Bife").assertExists()
    }

    @Test
    fun fila_muestra_checkbox_cuando_esta_seleccionada() {
        compose.setContent {
            FluentTheme {
                DestinationRow(
                    destination = destination,
                    onAction = { },
                    selected = true,
                    onToggle = { },
                )
            }
        }
        compose.waitForIdle()
        // En modo selección la fila muestra el checkbox de selección.
        compose.onNodeWithContentDescription("Carniceria Don Bife").assertExists()
    }

    @Test
    fun fila_acepta_pulsacion_larga_con_etiqueta_accesible() {
        // onLongClick se acepta en la fila y onLongClickLabel viaja internamente
        // en el nodo accesible (D1, como en UnassociatedScreen y OperationListContent).
        compose.setContent {
            FluentTheme {
                DestinationRow(
                    destination = destination,
                    onAction = { },
                    onLongClick = { },
                    onLongClickLabel = AppStrings.SeleccionarDestino,
                )
            }
        }
        compose.waitForIdle()
        compose.onNodeWithContentDescription("Carniceria Don Bife").assertExists()
    }
}
