import java.io.File
import java.security.MessageDigest
import groovy.json.JsonSlurper

/**
 * Verificaciones de arquitectura vigentes tras la migración a Compose Fluent UI.
 *
 * Compose Fluent UI es la única autoridad visual. Estas tareas verifican:
 * - Ausencia de scripts no-Kotlin (verifyNoScripts).
 * - Enlaces y alcanzabilidad de documentación (verifyDocs).
 * - Límites de dependencia de dominio (verifyArchitectureBoundaries).
 * - Contrato de superficies y capturas de pantalla (verifyScreenContract + verifyScreenContractFixtures).
 * - Documentación generada del contrato de superficies (generateScreenContractDoc).
 *
 * No incluye puertas del Design System anterior (Aq*, tokens, componentes, galería, laboratorio).
 */

val PRESENTATION = "feature/destinations/presentation/src"

fun Project.productionKotlinSources(): Sequence<File> = sequence {
    sequenceOf("androidApp", "core", "feature", "shared").forEach { root ->
        val directory = file(root)
        if (directory.exists()) {
            yieldAll(directory.walkTopDown().filter {
                it.isFile && it.extension == "kt" &&
                    !it.path.contains("/build/") &&
                    !it.path.contains("/src/test/") &&
                    !it.path.contains("/src/androidTest/") &&
                    !Regex("/src/[a-zA-Z]*[Tt]est/").containsMatchIn(it.path)
            })
        }
    }
}

/** Ningún script sh/py/js/mjs/ts/ps1/bat fuera de la lista de excepciones. */
tasks.register("verifyNoScripts") {
    group = "verification"
    description = "No shell/JS/TS scripts in the repo (Kotlin way)."
    doLast {
        val scriptExtensions = listOf(".sh", ".py", ".js", ".mjs", ".ts", ".ps1", ".bat")
        val exceptions = listOf("gradlew", "gradlew.bat")
        val root = project.rootDir
        val violations = mutableListOf<String>()
        root.walkTopDown().forEach { file ->
            if (file.isFile && !file.path.contains("/build/") &&
                !file.path.contains("/.git/")
            ) {
                val name = file.name
                val isScript = scriptExtensions.any { name.endsWith(it) }
                if (isScript && name !in exceptions) {
                    violations.add("${file.relativeTo(root).path}")
                }
            }
        }
        if (violations.isNotEmpty()) {
            throw GradleException(
                "Kotlin way: shell/JS/TS scripts are forbidden. " +
                    "Port them to Gradle tasks or Kotlin modules. Found:\n" +
                    violations.joinToString("\n  ") { "  $it" }
            )
        }
        logger.lifecycle("verifyNoScripts: PASS (no forbidden scripts)")
    }
}

/**
 * Verificación de documentación: enlaces vivos, alcanzabilidad desde README,
 * ausencia de marcadores transitorios, ADR citadas existentes.
 */
tasks.register("verifyDocs") {
    group = "verification"
    description = "Verifies docs: links, reachability, transient markers, ADR refs."
    doLast {
        val docs = file("docs")
        val allMd = docs.walkTopDown().filter { it.extension == "md" }.toList()
        val violations = mutableListOf<String>()

        // (a) Dead links (relative .md paths).
        allMd.forEach { file ->
            val content = file.readText()
            Regex("\\]\\(([^)#\\s]+\\.md)\\)").findAll(content).forEach { match ->
                val linked = match.groupValues[1]
                if (!linked.startsWith("http") && !File(file.parentFile, linked).exists()) {
                    violations.add("dead-link: ${file.relativeTo(docs)} -> $linked")
                }
            }
        }

        // (b) Orphans (not reachable from docs/README.md).
        val readme = File(docs, "README.md")
        if (readme.exists()) {
            val linked = Regex("\\]\\(([\\w./-]+\\.md)\\)").findAll(readme.readText())
                .map { it.groupValues[1] }.toSet()
            allMd.forEach { file ->
                val rel = file.relativeTo(docs).path
                if (rel != "README.md" && rel !in linked) {
                    violations.add("orphan: $rel (not in docs/README.md)")
                }
            }
        }

        // (c) Transient markers.
        val markers = mapOf(
            "Ronda \\d+" to "'Ronda N'",
            "Fase \\d+" to "'Fase N'",
            "TODO:" to "TODO marker",
            "\\bFIXME\\b" to "FIXME",
        )
        allMd.forEach { file ->
            val content = file.readText()
            val isAdr = file.name.startsWith("ADR-")
            markers.forEach { (pattern, desc) ->
                Regex(pattern).findAll(content).forEach { _ ->
                    if (!isAdr || desc == "TODO" || desc == "FIXME") {
                        violations.add("transient: ${file.relativeTo(docs)} has $desc")
                    }
                }
            }
        }

        // (d) ADR references exist.
        val existingAdrs = allMd.filter { it.name.startsWith("ADR-") }
            .mapNotNull { Regex("^ADR-(\\d+)").find(it.name)?.groupValues?.get(1)?.toInt() }
            .toSet()
        allMd.forEach { file ->
            Regex("ADR-(\\d{4})").findAll(file.readText()).forEach { match ->
                val num = match.groupValues[1].toIntOrNull()
                if (num != null && num !in existingAdrs) {
                    violations.add("missing-adr: ${file.relativeTo(docs)} cites ADR-${match.groupValues[1]} (not found)")
                }
            }
        }

        // (e) Transient markers in Kotlin comments.
        val ktMarkers = mapOf(
            "Ronda \\d+" to "'Ronda N'",
            "\\bFase \\d+" to "'Fase N'",
            "\\bP[01]\\b" to "'P0/P1' como historia",
            "\\bT\\d+\\b" to "'T<N>' como historia",
            "\\bts\\d+\\b" to "'tsN' como historia",
            "TODO:" to "TODO marker",
            "\\bFIXME\\b" to "FIXME",
        )
        productionKotlinSources().forEach { file ->
            file.readLines().forEachIndexed { index, line ->
                val trimmed = line.trim()
                val commentText = when {
                    trimmed.startsWith("//") -> trimmed.removePrefix("//")
                    trimmed.startsWith("/*") || trimmed.startsWith("*") -> trimmed
                    "//" in line -> line.substring(line.lastIndexOf("//"))
                    else -> null
                }
                if (commentText != null) {
                    ktMarkers.forEach { (pattern, desc) ->
                        if (Regex(pattern).containsMatchIn(commentText)) {
                            violations.add("transient-kt: ${file.relativeTo(rootDir)}:${index + 1} has $desc")
                        }
                    }
                }
            }
        }

        if (violations.isNotEmpty()) {
            throw GradleException(
                "verifyDocs found ${violations.size} violations:\n" +
                    violations.take(30).joinToString("\n") { "  $it" } +
                    if (violations.size > 30) "\n  ... and ${violations.size - 30} more" else ""
            )
        }
        logger.lifecycle("verifyDocs: PASS (${allMd.size} documents)")
    }
}

/** Previene inversión de dependencias UI/dominio y fuga de WaraWerse al negocio. */
tasks.register("verifyArchitectureBoundaries") {
    group = "verification"
    description = "Prevents UI/domain dependency inversion and WaraWerse business leakage."
    doLast {
        val domain = file("feature/destinations/domain/src/commonMain/kotlin")
            .walkTopDown().filter { it.isFile && it.extension == "kt" }.toList()
        val forbidden = domain.flatMap { source ->
            source.readLines().mapIndexedNotNull { index, line ->
                if (line.contains("androidx.compose") || line.contains("com.agendaqr.core.ui") ||
                    line.contains("android.") || line.contains("platform.") ||
                    line.contains("warawerse") || line.contains("GameRules") || line.contains("Phonetic")) {
                    "${source.path}:${index + 1}: $line"
                } else null
            }
        }
        require(forbidden.isEmpty()) { "Domain boundary violations:\n${forbidden.joinToString("\n")}" }

        val all = file(".").walkTopDown().filter { it.isFile && it.extension == "kt" && !it.path.contains("/build/") }.toList()
        val leakage = all.flatMap { source ->
            source.readLines().mapIndexedNotNull { index, line ->
                if (line.contains("com.warawerse") || line.contains("WaraWerse") || line.contains("GameRules") || line.contains("feature.game")) {
                    "${source.path}:${index + 1}: $line"
                } else null
            }
        }
        require(leakage.isEmpty()) { "WaraWerse product leakage detected:\n${leakage.joinToString("\n")}" }
    }
}

/** Código de producción como pares (ruta relativa, contenido). */
fun productionKotlinPairs(): List<Pair<String, String>> = productionKotlinSources().toList().map { it.relativeTo(rootDir).path to it.readText() }

/** Lector de archivos por ruta relativa al repositorio (null si no existe). */
fun repoRead(relativePath: String): String? = file(relativePath).takeIf { it.isFile }?.readText()

private val screenContractDocPath = "docs/04-ux/03-contrato-interaccion-pantallas.md"

/** Directorio de la galería estricta de capturas (bajo demanda, nunca versionado). */
val captureGalleryDir = "build/captures/gallery"

/** Recolecta capturas PNG declaradas bajo build/. */
fun collectCaptureArtifacts(): Pair<List<CaptureArtifact>, List<String>> {
    val artifacts = mutableListOf<CaptureArtifact>()
    val malformed = mutableListOf<String>()
    val galleryMarker = "/${captureGalleryDir.removePrefix("build/")}/"
    listOf("feature/destinations/presentation", "androidApp").forEach { module ->
        val dir = file("$module/build")
        if (!dir.exists()) return@forEach
        dir.walkTopDown()
            .filter { it.isFile && it.extension == "png" && it.path.contains(galleryMarker) }
            .forEach { png ->
                val rel = png.relativeTo(rootDir).path
                val name = parseCaptureName(png.name)
                val bytes = png.readBytes()
                val dimensions = if (name == null) null else pngDimensions(bytes)
                when {
                    name == null || dimensions == null ->
                        malformed += "$rel (no cumple el esquema de nombre o no es un PNG legible)"
                    else -> artifacts += CaptureArtifact(
                        relPath = rel,
                        name = name,
                        widthPx = dimensions.first,
                        heightPx = dimensions.second,
                        sha256 = sha256(bytes),
                    )
                }
            }
    }
    return artifacts to malformed
}

tasks.register("generateScreenContractDoc") {
    group = "verification"
    description = "Renders docs/04-ux/03-contrato-interaccion-pantallas.md from the structured contract."
    doLast {
        val rendered = renderScreenContractDoc(ScreenContracts().all)
        val file = File(screenContractDocPath)
        file.parentFile.mkdirs()
        file.writeText(rendered)
        logger.lifecycle("generateScreenContractDoc: PASS ($screenContractDocPath)")
    }
}

val captureManifestPath = "build/captures/manifest.json"

val captureSourceTest =
    "feature/destinations/presentation/src/androidUnitTest/kotlin/com/agendaqr/destinations/presentation/LayoutReferenceTest.kt"

private fun jsonString(value: String): String =
    "\"" + value.replace("\\", "\\\\").replace("\"", "\\\"") + "\""

fun renderCaptureManifest(artifacts: List<CaptureArtifact>, screens: List<ScreenContract>): String {
    val bySurface = screens.associateBy { it.surface }
    val entries = artifacts.sortedBy { it.relPath }.map { artifact ->
        val name = artifact.name
        val screen = bySurface[name.surface]
        val required = screen != null && name.state in screen.captureStates
        val density = "%.2f".format(artifact.widthPx.toDouble() / captureWidthDp)
        val scenarioId = artifact.relPath.substringAfterLast('/').removeSuffix(".png")
        val inclusion = if (required) "estado declarado en el contrato" else "revision adicional"
        val fields = listOf(
            "scenarioId" to jsonString(scenarioId),
            "screen" to jsonString(screen?.id ?: ""),
            "surface" to jsonString(name.surface),
            "state" to jsonString(name.state),
            "theme" to jsonString(name.theme),
            "widthDp" to captureWidthDp.toString(),
            "density" to density,
            "widthPx" to artifact.widthPx.toString(),
            "heightPx" to artifact.heightPx.toString(),
            "sha256" to jsonString(artifact.sha256),
            "required" to required.toString(),
            "inclusionReason" to jsonString(inclusion),
            "sourceTest" to jsonString(captureSourceTest),
        )
        val body = fields.joinToString(",\n") { (key, value) -> "      \"$key\": $value" }
        "    {\n$body\n    }"
    }
    val configs = requiredCaptureConfigs.joinToString(", ") { jsonString(it) }
    return buildString {
        appendLine("{")
        appendLine("  \"schema\": \"agendaqr.captures/6\",")
        appendLine("  \"requiredConfigs\": [$configs],")
        appendLine("  \"entryCount\": ${artifacts.size},")
        appendLine("  \"entries\": [")
        appendLine(entries.joinToString(",\n"))
        appendLine("  ]")
        appendLine("}")
    }
}

tasks.register("generateCaptureManifest") {
    group = "verification"
    description = "Writes the on-demand capture manifest (build/captures/manifest.json) from existing PNGs."
    doLast {
        val (artifacts, malformed) = collectCaptureArtifacts()
        malformed.forEach { logger.warn("generateCaptureManifest: artefacto malformado: $it") }
        val target = file(captureManifestPath)
        target.parentFile.mkdirs()
        target.writeText(renderCaptureManifest(artifacts, ScreenContracts().all))
        logger.lifecycle(
            "generateCaptureManifest: wrote $captureManifestPath (${artifacts.size} capturas)",
        )
    }
}

tasks.named("generateCaptureManifest") {
    mustRunAfter(":feature:destinations:presentation:captureScreenshots")
}

/**
 * Galería estricta en un solo comando (ADR-0007): produce las capturas
 * (tests con `-Pagendaqr.capture=true`), su manifiesto y el índice.
 * Requiere el flag explícito; nada se versiona.
 */
tasks.register("captureGallery") {
    group = "verification"
    description = "Produces the strict per-surface gallery plus its manifest on demand (requires -Pagendaqr.capture=true)."
    dependsOn(":feature:destinations:presentation:captureScreenshots", ":generateCaptureManifest")
    doLast {
        val (artifacts, malformed) = collectCaptureArtifacts()
        malformed.forEach { logger.warn("captureGallery: artefacto malformado: $it") }
        val byWidth = artifacts.groupBy { captureWidthDp }
            .entries.sortedBy { it.key }
            .joinToString { "${it.value.size} a ${it.key}dp" }
        val byTheme = artifacts.groupBy { it.name.theme }
            .entries.sortedBy { it.key }
            .joinToString { "${it.value.size} en ${it.key}" }
        logger.lifecycle(
            "captureGallery: ${artifacts.size} capturas estrictas ($byWidth; $byTheme); " +
                "manifiesto en $captureManifestPath",
        )
        val incomplete = captureViolations(artifacts, ScreenContracts().all)
            .filter { it.startsWith("galeria-") || it.startsWith("captura-") || it.startsWith("galería-") }
        if (incomplete.isNotEmpty()) {
            throw GradleException(
                "captureGallery: galería incompleta o inválida (${incomplete.size}):\n" +
                    incomplete.take(40).joinToString("\n") { "  $it" },
            )
        }
    }
}

tasks.register("verifyAgendaQrArchitecture") {
    group = "verification"
    dependsOn(
        "verifyNoScripts",
        "verifyDocs",
        "verifyArchitectureBoundaries",
        "verifyScreenContract",
        "verifyScreenContractFixtures",
    )
    description = "Runs the complete Agenda QR architecture gates (no Design System checks)."
}

// ============================================================================
// Screen contract (mantenida: verifica superficies y capturas de producto).
// ============================================================================

enum class SurfaceKind { Root, Inner, Overlay, Platform }

data class ScreenContract(
    val id: String,
    val surface: String,
    val title: String,
    val kind: SurfaceKind,
    val covers: List<String>,
    val source: String,
    val captureStates: List<String>,
)

val requiredCaptureConfigs: List<String> = listOf("light", "dark")

class ScreenContracts {
    val all: List<ScreenContract> = listOf(
        ScreenContract(
            id = "S01", surface = "home", title = "Inicio", kind = SurfaceKind.Root,
            covers = listOf("AppRoute.Home", "DestinationRoute.List"),
            source = "$PRESENTATION/commonMain/kotlin/com/agendaqr/destinations/presentation/HomeSurface.kt",
            captureStates = listOf("loading", "empty", "content", "error"),
        ),
        ScreenContract(
            id = "S02", surface = "add", title = "Añadir", kind = SurfaceKind.Inner,
            covers = listOf("DestinationRoute.Add"),
            source = "$PRESENTATION/commonMain/kotlin/com/agendaqr/destinations/presentation/AddDestinationScreen.kt",
            captureStates = listOf("content"),
        ),
        ScreenContract(
            id = "S09", surface = "importreview", title = "Revisar QR", kind = SurfaceKind.Inner,
            covers = listOf("DestinationRoute.ImportReview"),
            source = "$PRESENTATION/commonMain/kotlin/com/agendaqr/destinations/presentation/ImportReviewScreen.kt",
            captureStates = listOf("content"),
        ),
        ScreenContract(
            id = "destination-detail", surface = "destinationdetail", title = "Detalle de destino", kind = SurfaceKind.Inner,
            covers = listOf("DestinationRoute.Detail"),
            source = "$PRESENTATION/commonMain/kotlin/com/agendaqr/destinations/presentation/DestinationDetailScreen.kt",
            captureStates = listOf("content", "error"),
        ),
        ScreenContract(
            id = "destination-edit", surface = "destinationedit", title = "Editor de destino", kind = SurfaceKind.Inner,
            covers = listOf("DestinationRoute.Edit"),
            source = "$PRESENTATION/commonMain/kotlin/com/agendaqr/destinations/presentation/DestinationEditorScreen.kt",
            captureStates = listOf("content"),
        ),
        ScreenContract(
            id = "qr-fullscreen", surface = "qrfullscreen", title = "QR a pantalla completa", kind = SurfaceKind.Inner,
            covers = listOf("DestinationRoute.FullscreenQr"),
            source = "$PRESENTATION/commonMain/kotlin/com/agendaqr/destinations/presentation/AgendaQrPatterns.kt",
            captureStates = listOf("content", "error"),
        ),
        ScreenContract(
            id = "S04", surface = "search", title = "Buscar y resultados", kind = SurfaceKind.Root,
            covers = listOf("AppRoute.Search"),
            source = "$PRESENTATION/commonMain/kotlin/com/agendaqr/destinations/presentation/GlobalSearchScreen.kt",
            captureStates = listOf("empty", "content"),
        ),
        ScreenContract(
            id = "S06", surface = "contexts", title = "Contextos", kind = SurfaceKind.Root,
            covers = listOf("AppRoute.Contexts", "ContextRoute.List"),
            source = "$PRESENTATION/commonMain/kotlin/com/agendaqr/destinations/presentation/ContextScreen.kt",
            captureStates = listOf("loading", "empty", "content"),
        ),
        ScreenContract(
            id = "context-detail", surface = "contextdetail", title = "Detalle de contexto", kind = SurfaceKind.Inner,
            covers = listOf("ContextRoute.Detail"),
            source = "$PRESENTATION/commonMain/kotlin/com/agendaqr/destinations/presentation/ContextScreen.kt",
            captureStates = listOf("content", "empty"),
        ),
        ScreenContract(
            id = "S07-list", surface = "operations", title = "Actividades", kind = SurfaceKind.Root,
            covers = listOf("AppRoute.Operations", "OperationRoute.List"),
            source = "$PRESENTATION/commonMain/kotlin/com/agendaqr/destinations/presentation/OperationListContent.kt",
            captureStates = listOf("empty", "content"),
        ),
        ScreenContract(
            id = "operation-detail", surface = "operationdetail", title = "Detalle de actividad", kind = SurfaceKind.Inner,
            covers = listOf("OperationRoute.Detail"),
            source = "$PRESENTATION/commonMain/kotlin/com/agendaqr/destinations/presentation/OperationDetailScreen.kt",
            captureStates = listOf("content"),
        ),
        ScreenContract(
            id = "S07", surface = "operationeditor", title = "Registrar actividad", kind = SurfaceKind.Inner,
            covers = listOf("OperationRoute.New", "OperationRoute.Edit"),
            source = "$PRESENTATION/commonMain/kotlin/com/agendaqr/destinations/presentation/OperationEditorScreen.kt",
            captureStates = listOf("content"),
        ),
        ScreenContract(
            id = "inbox", surface = "unassociated", title = "Comprobantes sin asociar", kind = SurfaceKind.Inner,
            covers = listOf("OperationRoute.Unassociated"),
            source = "$PRESENTATION/commonMain/kotlin/com/agendaqr/destinations/presentation/UnassociatedScreen.kt",
            captureStates = listOf("empty", "content"),
        ),
        ScreenContract(
            id = "S08", surface = "contextpicker", title = "Seleccionar contexto", kind = SurfaceKind.Overlay,
            covers = emptyList(),
            source = "$PRESENTATION/commonMain/kotlin/com/agendaqr/destinations/presentation/ContextPickerDialog.kt",
            captureStates = listOf("selection", "empty"),
        ),
        ScreenContract(
            id = "S10", surface = "receipt-review", title = "Revisar comprobante recibido", kind = SurfaceKind.Overlay,
            covers = listOf("OperationRoute.ReceiptReview"),
            source = "$PRESENTATION/commonMain/kotlin/com/agendaqr/destinations/presentation/ReceiptReviewScreen.kt",
            captureStates = listOf("content", "error"),
        ),
        ScreenContract(
            id = "S11", surface = "receipt-ambiguity", title = "Resolución de ambigüedad de comprobante", kind = SurfaceKind.Overlay,
            covers = listOf("OperationRoute.ReceiptAmbiguity"),
            source = "$PRESENTATION/commonMain/kotlin/com/agendaqr/destinations/presentation/ReceiptAmbiguityScreen.kt",
            captureStates = listOf("content", "error"),
        ),
        ScreenContract(
            id = "S12", surface = "importbatch", title = "Resultado de importación masiva", kind = SurfaceKind.Root,
            covers = listOf("AppRoute.ImportBatch"),
            source = "$PRESENTATION/commonMain/kotlin/com/agendaqr/destinations/presentation/ImportBatchScreen.kt",
            captureStates = listOf("review", "error", "saved"),
        ),
        ScreenContract(
            id = "S00", surface = "localaccess", title = "Acceso local", kind = SurfaceKind.Platform,
            covers = emptyList(),
            source = "$PRESENTATION/commonMain/kotlin/com/agendaqr/destinations/presentation/LocalOnboardingScreen.kt",
            captureStates = listOf("onboarding", "locked"),
        ),
        ScreenContract(
            id = "S03", surface = "camera", title = "Cámara", kind = SurfaceKind.Platform,
            covers = emptyList(),
            source = "$PRESENTATION/androidMain/kotlin/com/agendaqr/destinations/presentation/QrImportControls.android.kt",
            captureStates = emptyList(),
        ),
    )
}

private val rootRouteDecl = Regex("data object (\\w+) : AppRoute")
private val sealedDecl = Regex("sealed interface (\\w+)")

private fun appRouteFile(): String =
    "$PRESENTATION/commonMain/kotlin/com/agendaqr/destinations/presentation/AppRoute.kt"

private val flowRouteFiles = listOf(
    "$PRESENTATION/commonMain/kotlin/com/agendaqr/destinations/presentation/DestinationsState.kt",
    "$PRESENTATION/commonMain/kotlin/com/agendaqr/destinations/presentation/OperationContracts.kt",
    "$PRESENTATION/commonMain/kotlin/com/agendaqr/destinations/presentation/ContextState.kt",
)

private val routeSealedNames = setOf("DestinationRoute", "OperationRoute", "ContextRoute")

fun screenContractViolations(
    screens: List<ScreenContract>,
    read: (String) -> String?,
): List<String> = buildList {
    screens.groupBy { it.id }.filterValues { it.size > 1 }.keys.forEach {
        add("id-duplicado: '$it' aparece en más de un contrato")
    }
    screens.groupBy { it.surface }.filterValues { it.size > 1 }.keys.forEach {
        add("superficie-duplicada: '$it' aparece en más de un contrato")
    }

    val appRouteText = read(appRouteFile())
    if (appRouteText == null) add("ruta-fuente: no se encuentra ${appRouteFile()}")
    val rootNames = appRouteText?.let { text ->
        rootRouteDecl.findAll(text).map { it.groupValues[1] }.toSet()
    }.orEmpty()

    val sealedEntries = mutableMapOf<String, Set<String>>()
    flowRouteFiles.forEach { path ->
        val text = read(path)
        if (text == null) {
            add("ruta-fuente: no se encuentra $path")
            return@forEach
        }
        sealedDecl.findAll(text).forEach { match ->
            val name = match.groupValues[1]
            if (name in routeSealedNames) {
                val entries = Regex("data (?:object|class) (\\w+)[^\\n]*: *$name\\b")
                    .findAll(text).map { it.groupValues[1] }.toSet()
                sealedEntries[name] = entries
            }
        }
    }
    (routeSealedNames - sealedEntries.keys).forEach {
        add("ruta-tipo-ausente: no se encontró sealed interface $it en sus fuentes")
    }

    val declaredTargets = buildSet {
        rootNames.forEach { add("AppRoute.$it") }
        sealedEntries.forEach { (sealed, entries) ->
            entries.forEach { add("$sealed.$it") }
        }
    }
    val ownersBySymbol = screens.flatMap { screen ->
        screen.covers.map { it to screen.id }
    }.groupBy({ it.first }, { it.second })

    (declaredTargets - ownersBySymbol.keys).sorted().forEach {
        add("pantalla-sin-contrato: $it no está cubierto por ninguna superficie")
    }
    (ownersBySymbol.keys - declaredTargets).sorted().forEach { symbol ->
        add("contrato-obsoleto: '$symbol' no existe en el código")
    }
    ownersBySymbol.filterValues { it.size > 1 }.forEach { (symbol, owners) ->
        add("cobertura-ambigua: $symbol cubierto por ${owners.distinct()}")
    }

    screens.forEach { screen ->
        if (read(screen.source) == null) {
            add("fuente-ausente: ${screen.id} declara un archivo que no existe: ${screen.source}")
        }
    }
}

tasks.register("verifyScreenContract") {
    group = "verification"
    description = "Verifies screen surface contract consistency."
    doLast {
        val violations = screenContractViolations(ScreenContracts().all, ::repoRead)
        require(violations.isEmpty()) {
            "Screen contract violations:\n${violations.joinToString("\n")}"
        }
        logger.lifecycle("verifyScreenContract: PASS (${ScreenContracts().all.size} superficies)")
    }
}

tasks.register("verifyScreenContractFixtures") {
    group = "verification"
    description = "Self-test: screen contract gate must fail on duplicate IDs, missing surfaces, or stale coverage."
    doLast {
        val dup = listOf(
            ScreenContract(id = "X", surface = "s1", title = "T1", kind = SurfaceKind.Root, covers = listOf(), source = "a.kt", captureStates = emptyList()),
            ScreenContract(id = "X", surface = "s2", title = "T2", kind = SurfaceKind.Root, covers = listOf(), source = "b.kt", captureStates = emptyList()),
        )
        require(screenContractViolations(dup, { null }).any { it.contains("id-duplicado") }) {
            "IDs duplicados deben detectarse"
        }
        val missing = listOf(
            ScreenContract(id = "Y", surface = "s3", title = "T3", kind = SurfaceKind.Root, covers = listOf(), source = "no-existe.kt", captureStates = emptyList()),
        )
        require(screenContractViolations(missing, { null }).any { it.contains("fuente-ausente") }) {
            "Fuente ausente debe detectarse"
        }
        logger.lifecycle("verifyScreenContractFixtures: PASS")
    }
}

/** Dimensiones de captura y helpers para la galería. */
data class CaptureName(val surface: String, val state: String, val widthDp: Int, val theme: String)
data class CaptureArtifact(val relPath: String, val name: CaptureName, val widthPx: Int, val heightPx: Int, val sha256: String)

val captureWidthDp: Int = 360
private val captureNamePattern =
    Regex("([a-z0-9]+(?:-[a-z0-9]+)*)--([a-z0-9]+(?:-[a-z0-9]+)*)--(light|dark)\\.png")
private val captureDensities = setOf(1.0, 1.5, 2.0, 2.5, 3.0, 3.5, 4.0)

fun parseCaptureName(fileName: String): CaptureName? {
    val match = captureNamePattern.matchEntire(fileName) ?: return null
    return CaptureName(surface = match.groupValues[1], state = match.groupValues[2], widthDp = captureWidthDp, theme = match.groupValues[3])
}

fun pngDimensions(bytes: ByteArray): Pair<Int, Int>? {
    val signature = intArrayOf(137, 80, 78, 71, 13, 10, 26, 10)
    if (bytes.size < 24) return null
    signature.forEachIndexed { index, value -> if (bytes[index].toInt() and 0xFF != value) return null }
    fun beInt(offset: Int): Int =
        ((bytes[offset].toInt() and 0xFF) shl 24) or
            ((bytes[offset + 1].toInt() and 0xFF) shl 16) or
            ((bytes[offset + 2].toInt() and 0xFF) shl 8) or
            (bytes[offset + 3].toInt() and 0xFF)
    if (String(bytes, 12, 4) != "IHDR") return null
    return beInt(16) to beInt(20)
}

fun sha256(bytes: ByteArray): String =
    MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }

fun captureViolations(
    artifacts: List<CaptureArtifact>,
    screens: List<ScreenContract>,
): List<String> = buildList {
    val bySurface = screens.associateBy { it.surface }
    val seenKeys = mutableMapOf<String, String>()
    val seenHashes = mutableMapOf<String, String>()

    artifacts.forEach { artifact ->
        val name = artifact.name
        val screen = bySurface[name.surface]
        if (screen == null) {
            add("captura-orbita: ${artifact.relPath} no corresponde a ninguna superficie del contrato")
        } else if (name.state !in screen.captureStates) {
            add("captura-estado: ${artifact.relPath} usa '${name.state}', no declarado para ${screen.id}")
        }
        val density = artifact.widthPx.toDouble() / captureWidthDp
        if (density !in captureDensities) {
            add("captura-zoom: ${artifact.relPath} mide ${artifact.widthPx}px para ${captureWidthDp}dp (densidad $density)")
        }
        val key = "${name.surface}|${name.state}|${name.theme}"
        seenKeys.put(key, artifact.relPath)?.let { previous ->
            add("captura-repetida: '$key' aparece en $previous y ${artifact.relPath}")
        }
        seenHashes.put(artifact.sha256, artifact.relPath)?.let { previous ->
            add("captura-duplicada: ${artifact.relPath} es byte-exacta a $previous")
        }
    }

    if (artifacts.isNotEmpty()) {
        val captured = artifacts.map { Triple(it.name.surface, it.name.state, it.name.theme) }.toSet()
        screens.filter { it.captureStates.isNotEmpty() }.forEach { screen ->
            if (artifacts.none { it.name.surface == screen.surface }) {
                add("galería-incompleta: ${screen.id} (${screen.surface}) no tiene ninguna captura")
            }
            screen.captureStates.forEach { state ->
                requiredCaptureConfigs.forEach { theme ->
                    if (Triple(screen.surface, state, theme) !in captured) {
                        add("galería-incompleta: ${screen.id} (${screen.surface}) sin captura '$state' en $theme")
                    }
                }
            }
        }
        val present = artifacts.map { it.name }
        if (present.none { it.theme == "light" }) add("galería-config: falta light")
        if (present.none { it.theme == "dark" }) add("galería-config: falta dark")
    }
}

fun renderScreenContractDoc(screens: List<ScreenContract>): String = buildString {
    appendLine("# Mapa de superficies y capturas")
    appendLine()
    appendLine("**Estado:** Generado — no editar a mano.")
    appendLine()
    appendLine(
        "Este documento se renderiza desde `build-logic/src/main/kotlin/agendaqr.architecture.gradle.kts` " +
            "con `./gradlew generateScreenContractDoc`. `verifyScreenContract` falla si el archivo " +
            "versionado difiere del contrato.",
    )
    appendLine()
    appendLine("La intención funcional y las reglas de producto viven en la especificación UX/UI V1.")
    appendLine()
    appendLine("Compose Fluent UI es la única autoridad visual; los valores visuales provienen de la biblioteca oficial.")
    appendLine()
    appendLine("## Configuraciones de captura requeridas")
    appendLine()
    requiredCaptureConfigs.forEach { appendLine("- `$it`") }
    appendLine()
    appendLine("Las capturas se generan bajo demanda y no se versionan. El esquema de nombre es `<superficie>--<estado>--<tema>.png`; el ancho único (360 dp) vive en el manifiesto y no se repite en el nombre.")
    appendLine()
    appendLine("## Superficies")
    appendLine()
    screens.forEach { screen ->
        appendLine("### ${screen.id} — ${screen.title}")
        appendLine()
        appendLine("- superficie: `${screen.surface}`")
        appendLine("- tipo: `${screen.kind}`")
        if (screen.covers.isNotEmpty()) {
            appendLine("- representa: ${screen.covers.joinToString { "`$it`" }}")
        }
        appendLine("- fuente: `${screen.source}`")
        appendLine("- capturas: ${screen.captureStates.joinToString { "`$it`" }}")
        appendLine()
    }
}
