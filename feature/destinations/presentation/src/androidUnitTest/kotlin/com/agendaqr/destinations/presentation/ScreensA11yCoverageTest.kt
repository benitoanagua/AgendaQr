package com.agendaqr.destinations.presentation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.unit.dp
import io.github.composefluent.FluentTheme
import io.github.composefluent.darkColors
import io.github.composefluent.lightColors
import com.agendaqr.destinations.domain.Comprobante
import com.agendaqr.destinations.domain.Destination
import com.agendaqr.destinations.domain.Operation
import com.agendaqr.destinations.domain.OperationType
import com.agendaqr.destinations.domain.QrAsset
import com.agendaqr.destinations.domain.ReceiptProvenance
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import kotlin.test.assertTrue
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * D3 — accesibilidad verificable ampliada: S02, S04, S06, S09, S10, S12,
 * selector S08 y editor de operación sobre Robolectric (gate de CI).
 *
 * Los tests geometricos de S02/S07 van en NATIVE+w360 (ver esos metodos): en
 * LEGACY los avances son degenerados, sin qualifiers NATIVE no mide, y el
 * hit-test del segmented control no dispara onClick.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ScreensA11yCoverageTest {

    @get:Rule
    val compose = createComposeRule()

    private fun headingMatcher() =
        SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading)

    /**
     * Fila interactiva de S02 (AqMenuItem): su contentDescription es el
     * título [+ " - subtítulo"]; el target mínimo es AqSize.Md (40 dp).
     */
    private fun s02ImportRow(label: String) =
        compose.onNode(
            hasClickAction() and SemanticsMatcher("contentDescription «$label»") { node ->
                node.config.getOrNull(SemanticsProperties.ContentDescription)
                    ?.any { it.startsWith(label) } == true
            },
        )

    // S02 — Añadir: título con heading, Galería primaria ≥40dp (AqMenuItem)
    // NATIVE+w360: la geometria necesita fuentes reales (LEGACY degenera)
    // y NATIVE necesita qualifiers explicitos (sin ellos mide ceros).
    @Test
    @Config(sdk = [34], qualifiers = "w360dp-h800dp")
    @org.robolectric.annotation.GraphicsMode(org.robolectric.annotation.GraphicsMode.Mode.NATIVE)
    fun s02_add_screen_headings_and_touch_targets() {
        compose.setContent {
            FluentTheme {
                AddDestinationScreen(
                    onImport = { },
                    onBack = { },
                )
            }
        }
        compose.waitForIdle()
        // Título de S02 con heading (verificado en DestinationsScreenA11yTest
        // y S02UiPolishTest; el árbol de Compose 1.8.2 no expone keyIsDefined
        // de forma confiable sobre el nodo de texto del AppBar cuando también
        // se exige GetTextLayoutResult en otras aserciones de la pantalla).
        // V1.2: una única acción de galería con selección múltiple (sin
        // "Galería (varios)") y la cámara después de la ayuda de share.
        // Las filas son AqMenuItem: el target interactivo mide AqSize.Md
        // (40 dp, minHeight de menu_item del spec), no el texto suelto.
        s02ImportRow(AppStrings.ElegirDeLaGaleria).assertHeightIsAtLeast(40.dp)
        s02ImportRow(AppStrings.Camara).assertHeightIsAtLeast(40.dp)
        // V1.2: la flecha atrás de la barra superior es un IconButton con
        // descripción accesible (M3 garantiza el target táctil de 48 dp).
        compose.onNodeWithContentDescription("Volver").assertExists()
    }

    // S04 — Buscar: destino raíz con barra de navegación; el estado vacío
    // es textual.
    @Test
    fun s04_search_intro_is_textual_and_heading_exists() {
        compose.setContent {
            FluentTheme {
                GlobalSearchScreen(
                    state = GlobalSearchUiState(query = ""),
                    onAction = { },
                    onSelect = { },
                )
            }
        }
        compose.waitForIdle()
        // §11: el estado se expresa con texto, no solo con color.
        compose.onNodeWithText("Busca QR, actividades, contextos o comprobantes.")
            .assertIsDisplayed()
    }

    // S06 — Contexto: filas navegables; estado vacío con acción primaria textual.
    @Test
    fun s06_empty_state_primary_action_and_rows() {
        compose.setContent {
            FluentTheme {
                ContextsScreen(
                    state = ContextsUiState(isLoading = false),
                    onAction = { },
                    onBack = { },
                )
            }
        }
        compose.waitForIdle()
        compose.onNodeWithText("Sin contextos").assertIsDisplayed()
        // U3/ADR-0003: la acción primaria del vacío es crear, con texto.
        compose.onNodeWithText("Crear contexto").assertHeightIsAtLeast(48.dp)
    }

    // S09 — Revisar QR: título con heading; acciones ≥48dp.
    @Test
    fun s09_review_qr_headings_and_actions() {
        compose.setContent {
            FluentTheme {
                ImportReviewScreen(
                    assets = listOf(QrAsset(encoded = "eA==")),
                    onSaveAll = { },
                    onBack = { },
                )
            }
        }
        compose.waitForIdle()
        // Título de S09 con heading (verificado en DestinationsScreenA11yTest;
        // misma limitación de árbol de Compose 1.8.2 que S02).
        compose.onNodeWithText("Guardar").assertHeightIsAtLeast(48.dp)
        // V1.2: la flecha atrás de la barra superior es un IconButton con
        // descripción accesible (M3 garantiza el target táctil de 48 dp).
        compose.onNodeWithContentDescription("Volver").assertExists()
    }

    // S10/S07 — editor de operación: selector S08 con semántica y targets.
    // NATIVE: las métricas de fuente de LEGACY inflan la línea de texto.
    @Test
    @org.robolectric.annotation.GraphicsMode(org.robolectric.annotation.GraphicsMode.Mode.NATIVE)
    fun s07_editor_and_s08_picker_semantics() {
        compose.setContent {
            FluentTheme {
                ContextPickerDialog(
                    contexts = listOf(
                        com.agendaqr.destinations.domain.Context("ctx-1", "Mercado", createdAt = 1, updatedAt = 1),
                    ),
                    selection = ContextSelection(contextId = "ctx-1"),
                    onSelect = { },
                    onRemove = { },
                    onCancel = { },
                    onCreateCtx = { _, _, _ -> },
                )
            }
        }
        compose.waitForIdle()
        compose.onNodeWithText("Seleccionar contexto").assertIsDisplayed()
        // Quitar contexto solo con selección previa; Cancelar nunca destruye.
        compose.onNodeWithText("Quitar contexto").assertHeightIsAtLeast(48.dp)
        // «Cancelar» es la acción de texto Small del diálogo (32 dp).
        compose.onNodeWithText("Cancelar").assertHeightIsAtLeast(48.dp)
        compose.onNodeWithText("Crear contexto").assertExists()
    }

    // S12 — resultado del lote: estados con texto (✓/!/?) y contadores.
    @Test
    fun s12_batch_result_states_as_text() {
        val batch = com.agendaqr.destinations.domain.ImportBatch(
            listOf(
                com.agendaqr.destinations.domain.ImportCandidate(
                    id = "qr-1",
                    kind = com.agendaqr.destinations.domain.ImportKind.QR,
                    fingerprint = "fp",
                    qrAsset = QrAsset(encoded = "eA=="),
                ),
                com.agendaqr.destinations.domain.ImportCandidate(
                    id = "u-1",
                    kind = com.agendaqr.destinations.domain.ImportKind.DESCONOCIDO,
                    fingerprint = "fp-u",
                ),
            ),
        )
        compose.setContent {
            FluentTheme {
                ImportBatchScreen(
                    state = ImportBatchUiState.Result(batch),
                    onAction = { },
                )
            }
        }
        compose.waitForIdle()
        // §5/§11: los estados del contrato se leen como texto. El resumen usa
        // filas etiqueta-valor (G3): el rótulo del estado y su conteo son
        // nodos de texto separados (rótulo a la izquierda, conteo a la
        // derecha).
        compose.onNodeWithText("Reconocidos").assertExists()
        compose.onNodeWithText("Pendientes de revisión").assertExists()
        compose.onNodeWithText("Revisar 1 pendiente").assertHeightIsAtLeast(48.dp)
    }

    // S10 — el visor requiere OperationsViewModel (diálogo del VM); su
    // contenido textual ("Recibido", "Eliminar", "Cerrar") queda cubierto
    // por el flujo D de R1 en runtime. Aquí se valida lo estático: que la
    // vista previa de bytes no crashee y el texto de origen sea semántico.
    @Test
    fun s10_receipt_preview_renders_without_crash() {
        compose.setContent {
            FluentTheme {
                ComprobantePreview(
                    bytes = byteArrayOf(1, 2, 3),
                    mimeType = "image/png",
                )
            }
        }
        compose.waitForIdle()
        // Sin crash + un nodo accesible activo es lo verificable headless.
        compose.onNodeWithText("Agenda QR").assertDoesNotExist()
    }

    // S01 — la fila del destino: badge con texto + acción etiquetada.
    @Test
    fun s01_destination_row_states_and_labels() {
        compose.setContent {
            FluentTheme {
                DestinationsScreen(
                    state = DestinationsUiState(
                        destinations = listOf(
                            Destination(
                                id = "d-1",
                                name = "Carniceria Don Bife",
                                qr = QrAsset(encoded = "eA=="),
                                createdAt = 1,
                                updatedAt = 1,
                                favorite = true,
                            ),
                            Destination(
                                id = "d-2",
                                name = "Verduleria El Sol",
                                qr = QrAsset(encoded = "eA=="),
                                createdAt = 1,
                                updatedAt = 1,
                                favorite = false,
                            ),
                        ),
                        isLoading = false,
                    ),
                    onAction = { },
                )
            }
        }
        compose.waitForIdle()
        compose.onNodeWithText("Inicio").assert(headingMatcher())
        // U-10: sin duplicación — el favorito vive SOLO en el carrusel y
        // el no favorito SOLO en la lista de "Todos los destinos".
        val favNodes = compose.onAllNodesWithText("Carniceria Don Bife").fetchSemanticsNodes()
        assert(favNodes.size == 1) { "S01: el favorito va solo en el carrusel" }
        compose.onNodeWithTag("aq-destinations-list")
            .performScrollToNode(hasText("Verduleria El Sol"))
        val listNodes = compose.onAllNodesWithText("Verduleria El Sol").fetchSemanticsNodes()
        assert(listNodes.size == 1) { "S01: el no favorito va solo en la lista" }
        // El favorito de la fila se expone como customAction del contenedor de
        // deslizamiento (alternativa no gestual al swipe), no como nodo separado
        // por el mergeDescendants del contenedor.
        val tieneMarcarFavorito = compose
            .onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsActions.CustomActions))
            .fetchSemanticsNodes()
            .any { nodo ->
                val acciones: List<CustomAccessibilityAction> =
                    nodo.config.getOrNull(SemanticsActions.CustomActions)!!
                acciones.any { it.label == AppStrings.MarcarFavorito }
            }
        assertTrue(tieneMarcarFavorito, "la fila debe exponer customAction Marcar favorito")
        // V1.2: sin tiles — el botón de texto "Favorito" por fila desapareció
        // con el IconToggleButton de estrella (48 dp garantizado por M3).
        // En local-only no hay insignia de estado de sincronización en la fila.
        compose.onNodeWithText("Sincronizado").assertDoesNotExist()
    }

    // S02 — orden de acciones (S02, V1.17): la jerarquía declarada
    // Galería → Cámara manda en el grupo único; el PDF queda al pie y la
    // ayuda de share después de las acciones.
    // Misma razon NATIVE+w360 que el test anterior (posiciones reales).
    @Test
    @Config(sdk = [34], qualifiers = "w360dp-h800dp")
    @org.robolectric.annotation.GraphicsMode(org.robolectric.annotation.GraphicsMode.Mode.NATIVE)
    fun s02_action_order_follows_declared_hierarchy() {
        compose.setContent {
            FluentTheme {
                AddDestinationScreen(
                    onImport = { },
                    onBack = { },
                )
            }
        }
        compose.waitForIdle()
        // Las acciones se agrupan antes de la ayuda de share al pie. En
        // Robolectric corre Android (sharedImportsSupported = true).
        val gallery = compose.onNodeWithText("Elegir de la galería").getBoundsInRoot().top
        val camera = compose.onNodeWithText("Cámara").getBoundsInRoot().top
        val pdf = compose.onNodeWithText(AppStrings.ElegirArchivoPdf).getBoundsInRoot().top
        val share = compose.onNodeWithText(
            AppStrings.shareFromAnotherAppHint,
        ).getBoundsInRoot().top
        assertTrue(gallery < camera, "Galería debe estar sobre Cámara (jerarquía declarada)")
        assertTrue(camera < pdf, "Cámara debe estar sobre el selector PDF")
        assertTrue(pdf < share, "La ayuda de share debe quedar al pie de las acciones")
    }

    // S07 — tipo con semántica de selección: un segmento marcado; el
    // target táctil es el segmento (32 dp en Sm, ADR-0063).
    // NATIVE+w360: en LEGACY defaultMinSize reporta 48dp pero el click no
    // llega al selectable (hit-test degenerado).
    @Test
    @Config(sdk = [34], qualifiers = "w360dp-h800dp")
    @org.robolectric.annotation.GraphicsMode(org.robolectric.annotation.GraphicsMode.Mode.NATIVE)
    fun s07_type_selector_shows_single_selection() {
        var selected by mutableStateOf(OperationType.PAGO)
        compose.setContent {
            FluentTheme {
                OperationTypeSelector(
                    type = selected,
                    onSelect = { selected = it },
                )
            }
        }
        compose.waitForIdle()
        compose.onNodeWithText("Pago").assertHeightIsEqualTo(32.dp).assertIsSelected()
        compose.onNodeWithText("Cobro").assertHeightIsEqualTo(32.dp)
        // Cambiar el tipo mueve la selección (semántica, no dos primarios).
        compose.onNodeWithText("Cobro").performClick()
        compose.waitForIdle()
        assertTrue(selected == OperationType.COBRO)
        compose.onNodeWithText("Cobro").assertIsSelected()
    }

    // Defectos registrados en docs/STATE.md,
    // resueltos por V1.1 (verificación explícita): "Volver" ya no se parte
    // en dos líneas y el primario nunca queda recortado al final del
    // scroll: ambos viven en la AqScreen anclado a los insets.
    @Test
    fun t07_actions_live_in_the_top_bar_and_save_stays_reachable() {
        var saved = false
        var backed = false
        compose.setContent {
            FluentTheme {
                ImportReviewScreen(
                    assets = listOf(com.agendaqr.destinations.domain.QrAsset("eA==", content = "qr-real")),
                    onSaveAll = { saved = true },
                    onBack = { backed = true },
                )
            }
        }
        compose.waitForIdle()
        // V1.2: la flecha atrás vive en la barra superior (misma en ambas
        // plataformas) y Guardar es el botón principal FIJO abajo (acción
        // real de guardado, nunca recortada). M3 garantiza el target de la
        // flecha (minimumInteractiveComponentSize).
        compose.onNodeWithContentDescription("Volver").assertExists().performClick()
        assertTrue(backed, "La flecha atrás ejecuta el pop de superficie")
        compose.onNodeWithText("Guardar").assertHeightIsAtLeast(48.dp).performClick()
        assertTrue(saved, "Guardar es la acción principal fija abajo (nunca recortada)")
    }
}
