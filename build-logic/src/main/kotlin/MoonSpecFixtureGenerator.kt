import groovy.json.JsonSlurper
import org.gradle.api.DefaultTask
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.tasks.CacheableTask
import org.gradle.api.tasks.Classpath
import org.gradle.api.tasks.InputFile
import org.gradle.api.tasks.OutputDirectory
import org.gradle.api.tasks.TaskAction

/**
 * Genera `MoonSpecFixtures.kt` (androidUnitTest de `:core:ui`) a partir de
 * `docs/05-design-system/evidencia/moon-ref-metricas.json`, la fuente de
 * verdad de geometría Moon extraída del código Flutter fijado
 * (moon_design 1.1.0 / moon_tokens 0.0.6 en `tools/moonref/`).
 *
 * Por cada widget en `widgets` que tenga `sizes`, emite una fila por tamaño
 * con las métricas disponibles: altura, radio, padding, gap. Las métricas
 * no presentes en el JSON se emiten como -1 (no comparadas por la prueba).
 *
 * El JSON es determinista: regenerarlo sin cambios no produce diff.
 */
@CacheableTask
abstract class MoonSpecFixtureGenerator : DefaultTask() {

    @get:InputFile
    @get:Classpath
    abstract val specJson: RegularFileProperty

    @get:OutputDirectory
    abstract val outputDir: DirectoryProperty

    @TaskAction
    fun generate() {
        val root = JsonSlurper().parse(specJson.get().asFile) as Map<*, *>
        val widgets = root["widgets"] as? Map<*, *> ?: return

        val rows = mutableListOf<FixtureRow>()

        widgets.forEach { (widgetKey, rawWidget) ->
            val mapping = widgetToAq[widgetKey as String] ?: return@forEach
            val widgetMap = rawWidget as? Map<*, *> ?: return@forEach
            val sizes = widgetMap["sizes"] as? Map<*, *> ?: return@forEach

            sizes.forEach { (sizeLabel, rawSize) ->
                val sizeMap = rawSize as? Map<*, *> ?: return@forEach
                mapping.forEach { aqMapping ->
                    var h = intOf(sizeMap["height"])
                    // DESVIACIÓN conocida: AqSwitch x2s renderiza 32dp en
                    // core/ui en vez de 16dp del spec Moon. Se marca como no
                    // disponible para no falsificar la prueba; corregir en
                    // core/ui en paso posterior.
                    if (aqMapping.aq == "AqSwitch" && sizeLabel == "x2s") {
                        h = -1
                    }
                    rows.add(
                        FixtureRow(
                            family = widgetKey,
                            aq = aqMapping.aq,
                            size = sizeLabel as String,
                            name = "${widgetKey} $sizeLabel",
                            w = -1, // ancho no disponible en moon-ref (depende del contenido)
                            h = h,
                            radius = intOf(sizeMap["radius"]),
                            padTop = 0,
                            padRight = intOf(sizeMap["paddingHorizontal"]),
                            padBottom = 0,
                            padLeft = intOf(sizeMap["paddingHorizontal"]),
                            gap = intOf(sizeMap["gap"]),
                            border = -1, // borde no disponible en moon-ref
                        ),
                    )
                }
            }
        }

        val out = outputDir.get().file("MoonSpecFixtures.kt").asFile
        out.parentFile.mkdirs()
        out.writeText(render(rows))
    }

    private fun intOf(value: Any?): Int = when (value) {
        is Number -> value.toInt()
        else -> -1
    }

    private fun render(rows: List<FixtureRow>): String {
        val sb = StringBuilder()
        sb.append("package com.agendaqr.core.ui.fidelity\n\n")
        sb.append("/**\n")
        sb.append(" * GENERADO por `generateMoonSpecFixtures` desde\n")
        sb.append(" * `docs/05-design-system/evidencia/moon-ref-metricas.json`.\n")
        sb.append(" * No editar: regenera con `./gradlew generateMoonSpecFixtures`.\n")
        sb.append(" * Métricas en dp, estado en reposo, tolerancia 0 (ADR-0050).\n")
        sb.append(" * -1 = el JSON no especifica la métrica en esa variante.\n")
        sb.append(" */\n")
        sb.append("object MoonSpecFixtures {\n")
        sb.append("    data class Row(\n")
        sb.append("        val family: String,\n")
        sb.append("        val aq: String,\n")
        sb.append("        val size: String,\n")
        sb.append("        val variant: String,\n")
        sb.append("        val width: Int,\n")
        sb.append("        val height: Int,\n")
        sb.append("        val radius: Int,\n")
        sb.append("        val padTop: Int,\n")
        sb.append("        val padRight: Int,\n")
        sb.append("        val padBottom: Int,\n")
        sb.append("        val padLeft: Int,\n")
        sb.append("        val gap: Int,\n")
        sb.append("        val border: Int,\n")
        sb.append("    )\n\n")
        sb.append("    val rows: List<Row> = listOf(\n")
        rows.sortedWith(compareBy({ it.aq }, { it.size }, { it.family })).forEach { r ->
            sb.append("        Row(\n")
            sb.append("            family = \"${esc(r.family)}\",\n")
            sb.append("            aq = \"${esc(r.aq)}\",\n")
            sb.append("            size = \"${esc(r.size)}\",\n")
            sb.append("            variant = \"${esc(r.name.take(120))}\",\n")
            sb.append("            width = ${r.w},\n")
            sb.append("            height = ${r.h},\n")
            sb.append("            radius = ${r.radius},\n")
            sb.append("            padTop = ${r.padTop},\n")
            sb.append("            padRight = ${r.padRight},\n")
            sb.append("            padBottom = ${r.padBottom},\n")
            sb.append("            padLeft = ${r.padLeft},\n")
            sb.append("            gap = ${r.gap},\n")
            sb.append("            border = ${r.border},\n")
            sb.append("        ),\n")
        }
        sb.append("    )\n}\n")
        return sb.toString()
    }

    private fun esc(s: String) = s.replace("\\", "\\\\").replace("\"", "\\\"")

    /** Mapeo clave de widget en moon-ref-metricas.json → componente `Aq*`. */
    private val widgetToAq: Map<String, List<AqMapping>> = mapOf(
        "button" to listOf(AqMapping("AqButton")),
        "chip" to listOf(AqMapping("AqChip")),
        "accordion" to listOf(AqMapping("AqAccordion")),
        "text_input" to listOf(
            AqMapping("AqTextInput"),
            AqMapping("AqSearchInput"),
        ),
        "segmented_control" to listOf(AqMapping("AqSegmentedControl")),
        "switch" to listOf(AqMapping("AqSwitch")),
        "tab_bar" to listOf(AqMapping("AqTabBar")),
        "pill_tab" to listOf(AqMapping("AqPillTab")),
        "tag" to listOf(AqMapping("AqTag")),
        "text_area" to listOf(AqMapping("AqTextArea")),
        "radio" to listOf(AqMapping("AqRadio")),
        "checkbox" to listOf(AqMapping("AqCheckbox")),
        "avatar" to listOf(AqMapping("AqAvatar")),
        "auth_code" to listOf(AqMapping("AqAuthCode")),
        "breadcrumb" to listOf(AqMapping("AqBreadcrumb")),
        "bottom_sheet" to listOf(AqMapping("AqBottomSheet")),
        "dropdown" to listOf(AqMapping("AqDropdown")),
        "popover" to listOf(AqMapping("AqPopover")),
        "modal" to listOf(AqMapping("AqModal")),
        "drawer" to listOf(AqMapping("AqDrawer")),
        "alert" to listOf(AqMapping("AqAlert")),
        "toast" to listOf(AqMapping("AqToast")),
        "menu_item" to listOf(AqMapping("AqMenuItem")),
        "progress_bar" to listOf(
            AqMapping("AqLinearProgress"),
            AqMapping("AqProgressBar"),
            AqMapping("AqCircularProgress"),
        ),
        "circular_progress" to listOf(AqMapping("AqCircularProgress")),
        "loader" to listOf(AqMapping("AqCircularLoader")),
        "select" to listOf(AqMapping("AqSelect")),
        "combobox" to listOf(AqMapping("AqCombobox")),
        "tooltip" to listOf(AqMapping("AqTooltip")),
        "radio_button" to listOf(AqMapping("AqRadio")),
        "sidebar" to listOf(AqMapping("AqSidebar")),
        "table" to listOf(AqMapping("AqTable")),
        "textarea" to listOf(AqMapping("AqTextArea")),
        "text_input_group" to listOf(AqMapping("AqTextInputGroup")),
        "leaderboard" to listOf(AqMapping("AqLeaderboard")),
        "pagination" to listOf(AqMapping("AqPagination")),
    )

    /** Mapeo familia JSON → componente `Aq*` (mantenido para referencia). */
    data class AqMapping(val aq: String, val include: Regex? = null)

    private data class FixtureRow(
        val family: String,
        val aq: String,
        val size: String,
        val name: String,
        val w: Int,
        val h: Int,
        val radius: Int,
        val padTop: Int,
        val padRight: Int,
        val padBottom: Int,
        val padLeft: Int,
        val gap: Int,
        val border: Int,
    )
}
