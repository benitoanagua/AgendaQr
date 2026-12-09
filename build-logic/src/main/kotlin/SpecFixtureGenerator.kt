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
 * Genera `SpecFixtures.kt` (androidUnitTest de `:core:ui`) a partir de
 * `docs/05-design-system/spec/componentes.json`, la fuente de verdad de
 * geometría del Aq Design System.
 *
 * Por cada componente en `componentes` que tenga `tamaños`, emite una fila
 * por tamaño con las métricas disponibles: alto, radio, relleno horizontal,
 * hueco, ancho y pulgar. Las métricas no presentes se emiten como -1 (no
 * comparadas por la prueba).
 *
 * El JSON es determinista: regenerarlo sin cambios no produce diff.
 */
@CacheableTask
abstract class SpecFixtureGenerator : DefaultTask() {

    @get:InputFile
    @get:Classpath
    abstract val specJson: RegularFileProperty

    @get:OutputDirectory
    abstract val outputDir: DirectoryProperty

    @TaskAction
    fun generate() {
        val root = JsonSlurper().parse(specJson.get().asFile) as Map<*, *>
        val componentes = root["componentes"] as? Map<*, *> ?: return

        val rows = mutableListOf<FixtureRow>()

        componentes.forEach { (componentKey, rawComponent) ->
            val componentMap = rawComponent as? Map<*, *> ?: return@forEach
            val sizes = componentMap["tamaños"] as? Map<*, *> ?: return@forEach

            sizes.forEach { (sizeLabel, rawSize) ->
                val sizeMap = rawSize as? Map<*, *> ?: return@forEach
                rows.add(
                    FixtureRow(
                        component = componentKey as String,
                        size = sizeLabel as String,
                        name = "${componentKey} $sizeLabel",
                        w = intOf(sizeMap["ancho"]),
                        h = intOf(sizeMap["alto"]),
                        radius = intOf(sizeMap["radio"]),
                        padTop = intOf(sizeMap["rellenoVertical"]),
                        padRight = intOf(sizeMap["rellenoHorizontal"]),
                        padBottom = intOf(sizeMap["rellenoVertical"]),
                        padLeft = intOf(sizeMap["rellenoHorizontal"]),
                        gap = intOf(sizeMap["hueco"]),
                        border = -1,
                        thumb = intOf(sizeMap["pulgar"]),
                    ),
                )
            }
        }

        val out = outputDir.get().file("SpecFixtures.kt").asFile
        out.parentFile.mkdirs()
        out.writeText(render(rows))
    }

    private fun intOf(value: Any?): Int = when (value) {
        is Number -> value.toInt()
        else -> -1
    }

    private fun render(rows: List<FixtureRow>): String {
        val sb = StringBuilder()
        sb.append("package com.agendaqr.core.ui.spec\n\n")
        sb.append("/**\n")
        sb.append(" * GENERADO por `generateSpecFixtures` desde\n")
        sb.append(" * `docs/05-design-system/spec/componentes.json`.\n")
        sb.append(" * No editar: regenera con `./gradlew generateSpecFixtures`.\n")
        sb.append(" * Métricas en dp, estado en reposo, tolerancia 0.\n")
        sb.append(" * -1 = la spec no especifica la métrica en esa variante.\n")
        sb.append(" */\n")
        sb.append("object SpecFixtures {\n")
        sb.append("    data class Row(\n")
        sb.append("        val component: String,\n")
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
        sb.append("        val thumb: Int,\n")
        sb.append("    )\n\n")
        sb.append("    val rows: List<Row> = listOf(\n")
        rows.sortedWith(compareBy({ it.component }, { it.size }, { it.component })).forEach { r ->
            sb.append("        Row(\n")
            sb.append("            component = \"${esc(r.component)}\",\n")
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
            sb.append("            thumb = ${r.thumb},\n")
            sb.append("        ),\n")
        }
        sb.append("    )\n}\n")
        return sb.toString()
    }

    private fun esc(s: String) = s.replace("\\", "\\\\").replace("\"", "\\\"")

    private data class FixtureRow(
        val component: String,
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
        val thumb: Int,
    )
}
