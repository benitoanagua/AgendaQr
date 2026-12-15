import java.io.File
import java.security.MessageDigest

/**
 * Contrato de interacción por pantalla: fuente estructurada y tipada que un
 * gate ejecutable cruza contra el código real, las pruebas y la documentación
 * generada. La prosa funcional vive en la especificación UX/UI; aquí viven los
 * hechos verificables (cobertura de rutas, archivo de cada superficie y
 * estados de captura requeridos).
 *
 * Nada de este archivo se evalúa con reglas de estilo: vive en `build-logic`,
 * fuera de `productionKotlinSources()`.
 */
enum class SurfaceKind { Root, Inner, Overlay, Platform }

/**
 * @param covers símbolos de ruta que esta superficie representa (raíz y/o
 *   entradas internas del flujo). La cobertura es exacta: todo destino real
 *   tiene contrato y todo símbolo declarado existe en el código.
 */
data class ScreenContract(
    val id: String,
    val surface: String,
    val title: String,
    val kind: SurfaceKind,
    val covers: List<String>,
    val source: String,
    val captureStates: List<String>,
)

/** Configuraciones que la galería de capturas debe cubrir cuando se genera. */
val requiredCaptureConfigs: List<String> = listOf("light", "dark")

private const val PRESENTATION = "feature/destinations/presentation/src"

object ScreenContracts {
    val all: List<ScreenContract> = listOf(
        ScreenContract(
            id = "S01",
            surface = "home",
            title = "Inicio",
            kind = SurfaceKind.Root,
                        covers = listOf("AppRoute.Home", "DestinationRoute.List"),
            source = "$PRESENTATION/commonMain/kotlin/com/agendaqr/destinations/presentation/HomeSurface.kt",
                                                            captureStates = listOf("loading", "empty", "content", "error"),
                                            ),
        ScreenContract(
            id = "S02",
            surface = "add",
            title = "Añadir",
            kind = SurfaceKind.Inner,
                        covers = listOf("DestinationRoute.Add"),
            source = "$PRESENTATION/commonMain/kotlin/com/agendaqr/destinations/presentation/AddDestinationScreen.kt",
                                                            captureStates = listOf("content"),
                                            ),
        ScreenContract(
            id = "S09",
            surface = "importreview",
            title = "Revisar QR",
            kind = SurfaceKind.Inner,
                        covers = listOf("DestinationRoute.ImportReview"),
            source = "$PRESENTATION/commonMain/kotlin/com/agendaqr/destinations/presentation/ImportReviewScreen.kt",
                                                            captureStates = listOf("content"),
                                            ),
        ScreenContract(
            id = "destination-detail",
            surface = "destinationdetail",
            title = "Detalle de destino",
            kind = SurfaceKind.Inner,
                        covers = listOf("DestinationRoute.Detail"),
            source = "$PRESENTATION/commonMain/kotlin/com/agendaqr/destinations/presentation/DestinationDetailScreen.kt",
                                                            captureStates = listOf("content", "error"),
                                            ),
        ScreenContract(
            id = "destination-edit",
            surface = "destinationedit",
            title = "Editor de destino",
            kind = SurfaceKind.Inner,
                        covers = listOf("DestinationRoute.Edit"),
            source = "$PRESENTATION/commonMain/kotlin/com/agendaqr/destinations/presentation/DestinationEditorScreen.kt",
                                                            captureStates = listOf("content"),
                                            ),
        ScreenContract(
            id = "qr-fullscreen",
            surface = "qrfullscreen",
            title = "QR a pantalla completa",
            kind = SurfaceKind.Inner,
                        covers = listOf("DestinationRoute.FullscreenQr"),
            source = "$PRESENTATION/commonMain/kotlin/com/agendaqr/destinations/presentation/AgendaQrPatterns.kt",
                                                            captureStates = listOf("content", "error"),
                                            ),
        ScreenContract(
            id = "S04",
            surface = "search",
            title = "Buscar y resultados",
            kind = SurfaceKind.Root,
                        covers = listOf("AppRoute.Search"),
            source = "$PRESENTATION/commonMain/kotlin/com/agendaqr/destinations/presentation/GlobalSearchScreen.kt",
                                                            captureStates = listOf("empty", "content"),
                                            ),
        ScreenContract(
            id = "S06",
            surface = "contexts",
            title = "Contextos",
            kind = SurfaceKind.Root,
                        covers = listOf("AppRoute.Contexts", "ContextRoute.List"),
            source = "$PRESENTATION/commonMain/kotlin/com/agendaqr/destinations/presentation/ContextScreen.kt",
                                                            captureStates = listOf("loading", "empty", "content"),
                                            ),
        ScreenContract(
            id = "context-detail",
            surface = "contextdetail",
            title = "Detalle de contexto",
            kind = SurfaceKind.Inner,
                        covers = listOf("ContextRoute.Detail"),
            source = "$PRESENTATION/commonMain/kotlin/com/agendaqr/destinations/presentation/ContextScreen.kt",
                                                            captureStates = listOf("content", "empty"),
                                            ),
        ScreenContract(
            id = "S07-list",
            surface = "operations",
            title = "Actividades",
            kind = SurfaceKind.Root,
                        covers = listOf("AppRoute.Operations", "OperationRoute.List"),
            source = "$PRESENTATION/commonMain/kotlin/com/agendaqr/destinations/presentation/OperationListContent.kt",
                                                            captureStates = listOf("empty", "content"),
                                            ),
        ScreenContract(
            id = "operation-detail",
            surface = "operationdetail",
            title = "Detalle de actividad",
            kind = SurfaceKind.Inner,
                        covers = listOf("OperationRoute.Detail"),
            source = "$PRESENTATION/commonMain/kotlin/com/agendaqr/destinations/presentation/OperationDetailScreen.kt",
                                                            captureStates = listOf("content"),
                                            ),
        ScreenContract(
            id = "S07",
            surface = "operationeditor",
            title = "Registrar actividad",
            kind = SurfaceKind.Inner,
                        covers = listOf("OperationRoute.New", "OperationRoute.Edit"),
            source = "$PRESENTATION/commonMain/kotlin/com/agendaqr/destinations/presentation/OperationEditorScreen.kt",
                                                            captureStates = listOf("content"),
                                            ),
        ScreenContract(
            id = "inbox",
            surface = "unassociated",
            title = "Comprobantes sin asociar",
            kind = SurfaceKind.Inner,
                        covers = listOf("OperationRoute.Unassociated"),
            source = "$PRESENTATION/commonMain/kotlin/com/agendaqr/destinations/presentation/UnassociatedScreen.kt",
                                                            captureStates = listOf("empty", "content"),
                                            ),
        ScreenContract(
            id = "S08",
            surface = "contextpicker",
            title = "Seleccionar contexto",
            kind = SurfaceKind.Overlay,
                        covers = emptyList(),
            source = "$PRESENTATION/commonMain/kotlin/com/agendaqr/destinations/presentation/ContextPickerDialog.kt",
                                                            captureStates = listOf("selection", "empty"),
                                            ),
        ScreenContract(
            id = "S10",
            surface = "receipt-review",
            title = "Revisar comprobante recibido",
            kind = SurfaceKind.Overlay,
                        covers = listOf("OperationRoute.ReceiptReview"),
            source = "$PRESENTATION/commonMain/kotlin/com/agendaqr/destinations/presentation/ReceiptReviewScreen.kt",
                                                            captureStates = listOf("content", "error"),
                                            ),
        ScreenContract(
            id = "S11",
            surface = "receipt-ambiguity",
            title = "Resolución de ambigüedad de comprobante",
            kind = SurfaceKind.Overlay,
                        covers = listOf("OperationRoute.ReceiptAmbiguity"),
            source = "$PRESENTATION/commonMain/kotlin/com/agendaqr/destinations/presentation/ReceiptAmbiguityScreen.kt",
                                                            captureStates = listOf("content", "error"),
                                            ),
        ScreenContract(
            id = "S12",
            surface = "importbatch",
            title = "Resultado de importación masiva",
            kind = SurfaceKind.Root,
                        covers = listOf("AppRoute.ImportBatch"),
            source = "$PRESENTATION/commonMain/kotlin/com/agendaqr/destinations/presentation/ImportBatchScreen.kt",
                                                            captureStates = listOf("review", "error", "saved"),
                                            ),
        ScreenContract(
            id = "S00",
            surface = "localaccess",
            title = "Acceso local",
            kind = SurfaceKind.Platform,
                        covers = emptyList(),
            source = "$PRESENTATION/commonMain/kotlin/com/agendaqr/destinations/presentation/LocalOnboardingScreen.kt",
                                                            captureStates = emptyList(),
                                            ),
        ScreenContract(
            id = "S03",
            surface = "camera",
            title = "Cámara",
            kind = SurfaceKind.Platform,
                        covers = emptyList(),
            source = "$PRESENTATION/androidMain/kotlin/com/agendaqr/destinations/presentation/QrImportControls.android.kt",
                                                            captureStates = emptyList(),
                                            ),
    )
}

/** Símbolos de ruta raíz declarados en `AppRoute.kt`. */
private val rootRouteDecl = Regex("data object (\\w+) : AppRoute")
private val sealedDecl = Regex("sealed interface (\\w+)")

private fun appRouteFile(): String =
    "$PRESENTATION/commonMain/kotlin/com/agendaqr/destinations/presentation/AppRoute.kt"

private val flowRouteFiles = listOf(
    "$PRESENTATION/commonMain/kotlin/com/agendaqr/destinations/presentation/DestinationsState.kt",
    "$PRESENTATION/commonMain/kotlin/com/agendaqr/destinations/presentation/OperationContracts.kt",
    "$PRESENTATION/commonMain/kotlin/com/agendaqr/destinations/presentation/ContextState.kt",
)

/** Interfaces de ruta de flujo cuya cobertura exige el contrato. */
private val routeSealedNames = setOf("DestinationRoute", "OperationRoute", "ContextRoute")

/**
 * Cruza el contrato contra el código y la documentación. Función pura: recibe
 * el contenido real (o sintético en las pruebas del propio validador) y
 * devuelve la lista de violaciones; vacía significa consistente.
 */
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

/** Excepciones documentadas que ya no se usan en el código (registro zombie). */
fun exceptionUsageViolations(
    registry: Map<String, List<String>>,
    productionKotlin: List<Pair<String, String>>,
): List<String> = buildList {
    registry.forEach { (id, rules) ->
        rules.forEach ruleLoop@{ rule ->
            val (kind, file) = rule.split(":", limit = 2).let { it[0] to it.getOrElse(1) { "" } }
            val source = productionKotlin.firstOrNull { it.first.endsWith("/$file") }?.second
            if (source == null) {
                add("excepción-$id: el archivo registrado no existe: $file")
                return@ruleLoop
            }
            val used = when (kind) {
                "border" -> source.contains(".border(") || Regex("\\bBorderStroke\\s*\\(").containsMatchIn(source)
                "shadow" -> source.contains("shadow(") || source.contains(".shadow(") ||
                    source.contains("aqShadow(")
                else -> true
            }
            if (!used) {
                add("excepción-$id: documentada como '$rule' pero '$file' ya no la usa (registro obsoleto)")
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Capturas: verificación de escenario (sin zoom/crop/upscale) y redundancia.
// ---------------------------------------------------------------------------

data class CaptureName(
    val surface: String,
    val state: String,
    val widthDp: Int,
    val theme: String,
)

data class CaptureArtifact(
    val relPath: String,
    val name: CaptureName,
    val widthPx: Int,
    val heightPx: Int,
    val sha256: String,
)

/** Único viewport de la galería: no forma parte del nombre del archivo. */
const val captureWidthDp: Int = 360

// Los segmentos no contienen `--`, para que un ancho heredado no se cuele
// dentro de `surface` o `state` y sea interpretado como parte del nombre.
private val captureNamePattern =
    Regex("([a-z0-9]+(?:-[a-z0-9]+)*)--([a-z0-9]+(?:-[a-z0-9]+)*)--(light|dark)\\.png")
private val captureDensities = setOf(1.0, 1.5, 2.0, 2.5, 3.0, 3.5, 4.0)

fun parseCaptureName(fileName: String): CaptureName? {
    val match = captureNamePattern.matchEntire(fileName) ?: return null
    return CaptureName(
        surface = match.groupValues[1],
        state = match.groupValues[2],
        widthDp = captureWidthDp,
        theme = match.groupValues[3],
    )
}

/** Dimensiones reales del bitmap leyendo la cabecera PNG (IHDR). Null si no es PNG válido. */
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
    MessageDigest.getInstance("SHA-256").digest(bytes)
        .joinToString("") { "%02x".format(it) }

/**
 * Reglas de la galería: escenario fiel (sin viewport falso), sin duplicados
 * y sin artefactos huérfanos. Solo se ejecuta cuando existen artefactos.
 */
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
            add(
                "captura-zoom: ${artifact.relPath} mide ${artifact.widthPx}px para ${captureWidthDp}dp " +
                    "(densidad $density); posible zoom/upscale/crop",
            )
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
        // Cobertura estricta: cada estado declarado de cada superficie debe
        // existir en TODAS las configuraciones requeridas. Antes bastaba una
        // sola captura por superficie, y una pantalla crítica podía perder
        // estados (error, vacío, carga) sin que el gate lo notara.
        val captured = artifacts.map { Triple(it.name.surface, it.name.state, it.name.theme) }.toSet()
        screens.filter { it.captureStates.isNotEmpty() }.forEach { screen ->
            if (artifacts.none { it.name.surface == screen.surface }) {
                add("galeria-incompleta: ${screen.id} (${screen.surface}) no tiene ninguna captura")
            }
            screen.captureStates.forEach { state ->
                requiredCaptureConfigs.forEach { theme ->
                    if (Triple(screen.surface, state, theme) !in captured) {
                        add("galeria-incompleta: ${screen.id} (${screen.surface}) sin captura '$state' en $theme")
                    }
                }
            }
        }
        val present = artifacts.map { it.name }
        if (present.none { it.theme == "light" }) add("galeria-config: falta light")
        if (present.none { it.theme == "dark" }) add("galeria-config: falta dark")
    }
}

/** Ubicación del manifiesto de capturas (nunca versionado; vive en `build/`). */
const val captureManifestPath = "build/captures/manifest.json"

private fun jsonString(value: String): String =
    "\"" + value.replace("\\", "\\\\").replace("\"", "\\\"") + "\""

/**
 * Manifiesto determinista de la galería: metadatos por artefacto (pantalla,
 * estado, tema, ancho, densidad, tamaño real del bitmap, hash, si es
 * obligatorio y por qué se incluye).
 */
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

/** Único test que produce la galería estricta por superficie (ADR-0007). */
const val captureSourceTest =
    "feature/destinations/presentation/src/androidUnitTest/kotlin/com/agendaqr/destinations/presentation/LayoutReferenceTest.kt"

/**
 * Reglas del manifiesto: cuando hay capturas, deben tener metadatos completos
 * y sincronizados con la fuente determinista.
 */
fun captureManifestViolations(
    artifacts: List<CaptureArtifact>,
    screens: List<ScreenContract>,
    committed: String?,
): List<String> = buildList {
    if (artifacts.isEmpty()) return@buildList
    if (committed == null) {
        add(
            "manifiesto-ausente: hay ${artifacts.size} capturas sin manifiesto; " +
                "ejecuta ./gradlew generateCaptureManifest",
        )
        return@buildList
    }
    if (committed.replace("\r\n", "\n") != renderCaptureManifest(artifacts, screens)) {
        add(
            "manifiesto-desactualizado: $captureManifestPath no corresponde a las capturas " +
                "presentes; ejecuta ./gradlew generateCaptureManifest",
        )
    }
}

// ---------------------------------------------------------------------------
// Documentación generada: la prosa por pantalla se renderiza desde el contrato.
// ---------------------------------------------------------------------------

fun renderScreenContractDoc(screens: List<ScreenContract>): String = buildString {
    appendLine("# Mapa de superficies y capturas")
    appendLine()
    appendLine("**Estado:** Generado — no editar a mano.")
    appendLine()
    appendLine(
        "Este documento se renderiza desde `build-logic/src/main/kotlin/ScreenContractGate.kt` " +
            "con `./gradlew generateScreenContractDoc`. `verifyScreenContract` falla si el archivo " +
            "versionado difiere del contrato, de modo que la fuente estructurada y su lectura humana " +
            "no pueden divergir.",
    )
    appendLine()
    appendLine("La intención funcional y las reglas de producto viven en " +
        "[`02-especificacion-ux-ui-v1.md`](02-especificacion-ux-ui-v1.md); " +
        "los valores visuales, en " +
        "[`COMPONENTS.md`](../05-design-system/COMPONENTS.md).")
    appendLine()
    appendLine("## Configuraciones de captura requeridas")
    appendLine()
    requiredCaptureConfigs.forEach { appendLine("- `$it`") }
    appendLine()
    appendLine(
        "Las capturas se generan bajo demanda y no se versionan (ADR-0007). El esquema de nombre es " +
            "`<superficie>--<estado>--<tema>.png`; el ancho único (360 dp) vive en el manifiesto " +
            "y no se repite en el nombre. No se admite zoom, recorte ni viewport falso.",
    )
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

fun screenContractDocIsStale(committed: String?, rendered: String): Boolean =
    committed?.replace("\r\n", "\n") != rendered

