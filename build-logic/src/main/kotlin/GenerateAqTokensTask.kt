package com.agendaqr.buildlogic

import groovy.json.JsonSlurper
import org.gradle.api.DefaultTask
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.tasks.CacheableTask
import org.gradle.api.tasks.InputFile
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.Classpath
import org.gradle.api.tasks.TaskAction

/**
 * Genera las constantes de color y dimensión de [AqPalette] a partir de
 * `docs/05-design-system/spec/tokens.json` (capa `ref`).
 *
 * Solo genera las constantes primitivas y los valores numéricos; la lógica
 * derivada (esquemas claro/oscuro, [AqColorScheme], [AqMotion] curvas,
 * [AqShadow] capas, [AqAccents]) se mantiene escrita a mano en
 * `AqTokens.kt` porque no es datos planos: combina tokens, aplica opacidades
 * y declara comportamiento de plataforma.
 *
 * El gate [verifyTokensInSync] compara este archivo generado contra
 * `AqTokens.kt`: editar a mano lo generado rompe el build.
 */
@CacheableTask
abstract class GenerateAqTokensTask : DefaultTask() {

    @get:InputFile
    @get:Classpath
    abstract val specJson: RegularFileProperty

    @get:OutputFile
    abstract val outputFile: RegularFileProperty

    @TaskAction
    fun generate() {
        val root = JsonSlurper().parse(specJson.get().asFile) as Map<String, Any>
        val ref = root["ref"] as? Map<String, Any> ?: emptyMap()

        val sb = StringBuilder()
        sb.append("package com.agendaqr.core.ui.theme\n\n")
        sb.append("/**\n")
        sb.append(" * GENERADO por `generateAqTokens` desde\n")
        sb.append(" * `docs/05-design-system/spec/tokens.json` (capa `ref`).\n")
        sb.append(" * No editar a mano: regenera con `./gradlew generateAqTokens`.\n")
        sb.append(" * El gate `verifyTokensInSync` verifica que este archivo coincida con la spec.\n")
        sb.append(" * Solo se generan las constantes de color y dimensión primitivas;\n")
        sb.append(" * la lógica derivada (esquemas, sombras, curvas, acentos) vive a mano\n")
        sb.append(" * en `AqTokens.kt`.\n")
        sb.append(" */\n")
        sb.append("@file:Suppress(\"MagicNumber\")\n\n")
        sb.append("internal object AqGeneratedTokens {\n")

        // Colores primitivos y derivados (capa ref -> claves que empiezan por "colores")
        val colorEntries = mutableListOf<Pair<String, String>>()
        ref.keys.filter { it.startsWith("colores") }.sorted().forEach { key ->
            val map = ref[key] as? Map<String, Any> ?: return@forEach
            map.forEach { (name, raw) ->
                val m = raw as? Map<String, Any> ?: return@forEach
                val value = m["\$value"] as? String ?: return@forEach
                colorEntries += name to value
            }
        }

        sb.append("    // Colores (valores ARGB #AARRGGBB, idénticos a spec/tokens.json)\n")
        colorEntries.sortedBy { it.first }.forEach { (name, value) ->
            sb.append("    val $name = Color($value)\n")
        }

        // Tamaños
        sb.append("\n    // Tamano (dp)\n")
        emitDimensionBlock(sb, ref["tamanos"] as? Map<String, Any>)

        // Radios
        sb.append("\n    // Radios (dp)\n")
        emitDimensionBlock(sb, ref["radios"] as? Map<String, Any>)

        // Grosores de borde
        sb.append("\n    // Grosores de borde (dp)\n")
        emitDimensionBlock(sb, ref["grosoresBorde"] as? Map<String, Any>)

        // Opacidades
        sb.append("\n    // Opacidades\n")
        emitNumberBlock(sb, ref["opacidades"] as? Map<String, Any>)

        // Movimiento (duraciones en ms; excluye easing que son strings)
        sb.append("\n    // Movimiento (ms)\n")
        val motion = ref["movimiento"] as? Map<String, Any> ?: emptyMap()
        motion.keys.filter { it !in listOf("easingInOutCubic", "easingFastOutSlowIn") }
            .sorted().forEach { name ->
                val m = motion[name] as? Map<String, Any> ?: return@forEach
                val value = m["\$value"] as? Number ?: return@forEach
                sb.append("    const val $name = ${value.toLong()}L\n")
            }

        // Interaccion
        sb.append("\n    // Interaccion\n")
        emitMixedBlock(sb, ref["interaccion"] as? Map<String, Any>)

        sb.append("}\n")
        outputFile.get().asFile.parentFile.mkdirs()
        outputFile.get().asFile.writeText(sb.toString())
    }

    private fun emitDimensionBlock(sb: StringBuilder, map: Map<String, Any>?) {
        map?.keys?.sorted()?.forEach { name ->
            val m = map[name] as? Map<String, Any> ?: return@forEach
            val value = m["\$value"] as? String ?: return@forEach
            sb.append("    val $name = ${value.removeSuffix("dp")}.dp\n")
        }
    }

    private fun emitNumberBlock(sb: StringBuilder, map: Map<String, Any>?) {
        map?.keys?.sorted()?.forEach { name ->
            val m = map[name] as? Map<String, Any> ?: return@forEach
            val value = m["\$value"] as? Number ?: return@forEach
            sb.append("    const val $name = ${value.toFloat()}f\n")
        }
    }

    private fun emitMixedBlock(sb: StringBuilder, map: Map<String, Any>?) {
        map?.keys?.sorted()?.forEach { name ->
            val m = map[name] as? Map<String, Any> ?: return@forEach
            val value = m["\$value"] as? String ?: return@forEach
            if (value.endsWith("dp")) {
                sb.append("    val $name = ${value.removeSuffix("dp")}.dp\n")
            } else {
                sb.append("    const val $name = ${value.toFloat()}f\n")
            }
        }
    }
}
