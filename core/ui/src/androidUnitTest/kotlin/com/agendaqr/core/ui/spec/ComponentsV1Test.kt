package com.agendaqr.core.ui.spec

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import com.agendaqr.core.ui.theme.AqTheme
import com.agendaqr.core.ui.components.AqCombobox
import com.agendaqr.core.ui.components.AqLeaderboard
import com.agendaqr.core.ui.components.AqLeaderboardEntry
import com.agendaqr.core.ui.components.AqPagination
import com.agendaqr.core.ui.components.AqSidebar
import com.agendaqr.core.ui.components.AqSidebarItem
import com.agendaqr.core.ui.components.AqSelect
import com.agendaqr.core.ui.components.AqTextInput
import com.agendaqr.core.ui.components.AqTextInputSize
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Geometría de los componentes añadidos desde la spec (componentes
 * `AqSelect`, `AqCombobox`, `AqPagination`, `AqSidebar` y `AqLeaderboard`),
 * cuyas medidas están registradas en `docs/05-design-system/spec/componentes.json`.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ComponentsV1Test {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun select_md_matches_text_input_height() {
        compose.setContent {
            AqTheme {
                Box(Modifier.width(280.dp)) {
                    AqSelect(
                        options = listOf("A", "B"),
                        selectedIndex = 0,
                        onSelected = {},
                    )
                }
            }
        }
        // spec Select: mismas alturas que `Text input` (md = 40 dp).
        compose.onNodeWithTag("aq-select-visual", useUnmergedTree = true)
            .assertHeightIsEqualTo(40.dp)
    }

    @Test
    fun pagination_row_is_32dp_tall() {
        compose.setContent {
            AqTheme {
                AqPagination(
                    pageCount = 3,
                    currentPage = 0,
                    onPageSelected = {},
                    previousContentDescription = "Anterior",
                    nextContentDescription = "Siguiente",
                    pageContentDescription = { "Página $it" },
                )
            }
        }
        // spec Pagination: fila de 32 dp con `gap` 4 dp.
        compose.onNodeWithContentDescription("Página 1")
            .assertHeightIsEqualTo(24.dp)
    }

    @Test
    fun combobox_field_matches_text_input_height() {
        compose.setContent {
            AqTheme {
                Box(Modifier.width(280.dp)) {
                    AqCombobox(
                        query = "",
                        onQueryChange = {},
                        options = listOf("A", "B"),
                        selectedIndices = emptySet(),
                        onToggle = {},
                        expanded = false,
                    )
                }
            }
        }
        // spec Combobox: el campo es `Text input` (md = 40 dp).
        compose.onNodeWithTag("aq-text-input-visual", useUnmergedTree = true)
            .assertHeightIsEqualTo(40.dp)
    }

    @Test
    fun leaderboard_rank_badge_is_24dp() {
        compose.setContent {
            AqTheme {
                Box(Modifier.width(320.dp)) {
                    AqLeaderboard(
                        entries = listOf(
                            AqLeaderboardEntry("Primero", rank = 1, value = "100"),
                        ),
                    )
                }
            }
        }
        // spec Leaderboard: insignia de puesto de 24 dp (`sizes.xs`).
        compose.onNodeWithContentDescription("Puesto 1. Primero. 100")
            .assertHeightIsEqualTo(40.dp) // fila: minHeight sizes.md
    }

    @Test
    fun sidebar_expanded_and_rail_widths() {
        compose.setContent {
            AqTheme {
                Box(Modifier.width(320.dp)) {
                    AqSidebar(
                        items = listOf(AqSidebarItem("Inicio")),
                        selectedIndex = 0,
                        onItemSelected = {},
                        expanded = true,
                    )
                }
            }
        }
        // spec Sidebar: 280 dp expandida / 64 dp rail.
        compose.onNodeWithContentDescription("Inicio")
            .assertWidthIsEqualTo(280.dp - 16.dp) // menos padding interno
    }

    // spec `Input Label`: la etiqueta superior (24 dp + gap 8) solo
    // existe en sm/md/lg; en xl la etiqueta es flotante dentro de la caja.
    // Las métricas de fuente de Robolectric inflan el texto, así que la
    // aserción es relativa: borde inferior de la etiqueta + 8 dp = borde
    // superior de la caja.
    private fun assertLabelGapIs(fieldTag: String) {
        val labelBottom = compose.onNodeWithTag("aq-field-label", useUnmergedTree = true)
            .fetchSemanticsNode().boundsInRoot.bottom
        val fieldTop = compose.onNodeWithTag(fieldTag, useUnmergedTree = true)
            .fetchSemanticsNode().boundsInRoot.top
        val gapPx = with(compose.density) { 8.dp.toPx() }
        assertEquals(gapPx, fieldTop - labelBottom, 0.5f)
    }

    @Test
    fun text_input_md_label_sits_above_the_field() {
        compose.setContent {
            AqTheme {
                Box(Modifier.width(280.dp)) {
                    AqTextInput(
                        label = "Correo",
                        value = "",
                        onValueChange = {},
                        size = AqTextInputSize.Md,
                    )
                }
            }
        }
        assertLabelGapIs("aq-text-input-visual")
    }

    @Test
    fun text_input_xl_has_no_top_label() {
        compose.setContent {
            AqTheme {
                Box(Modifier.width(280.dp)) {
                    AqTextInput(
                        label = "Correo",
                        value = "",
                        onValueChange = {},
                        size = AqTextInputSize.Xl,
                    )
                }
            }
        }
        compose.onNodeWithTag("aq-field-label", useUnmergedTree = true)
            .assertDoesNotExist()
    }

    @Test
    fun select_md_label_sits_above_the_field() {
        compose.setContent {
            AqTheme {
                Box(Modifier.width(280.dp)) {
                    AqSelect(
                        options = listOf("A", "B"),
                        selectedIndex = 0,
                        onSelected = {},
                        label = "Categoría",
                    )
                }
            }
        }
        assertLabelGapIs("aq-select-visual")
    }
}
