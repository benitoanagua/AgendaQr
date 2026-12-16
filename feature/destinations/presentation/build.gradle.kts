import java.io.File

plugins {
    id("agendaqr.compose-library")
}

android {
    namespace = "com.agendaqr.destinations.presentation"
    testOptions {
        unitTests.isIncludeAndroidResources = true
    }
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation(project(":feature:destinations:domain"))
            implementation(project(":feature:destinations:data"))
            // Compose Fluent UI — única autoridad visual (v0.1.0, Maven Central).
            implementation(libs.fluent)
            implementation(libs.fluentIconsExtended)
            implementation(compose.animation)
            implementation(libs.lifecycle.runtime.compose)
            implementation("org.jetbrains.compose.ui:ui-backhandler:${libs.versions.compose.get()}")
            implementation(libs.kotlinx.datetime)
        }
        androidMain.dependencies {
            implementation(libs.activity.compose)
            implementation(libs.core.ktx)
            implementation(libs.zxing.core)
            implementation(libs.camera.core)
            implementation(libs.camera.camera2)
            implementation(libs.camera.lifecycle)
            implementation(libs.camera.view)
        }
        commonTest.dependencies {
            implementation(libs.coroutines.test)
        }
        androidUnitTest.dependencies {
            implementation(kotlin("test"))
            implementation("androidx.compose.ui:ui-test-junit4:${libs.versions.androidx.compose.get()}")
            implementation("androidx.compose.ui:ui-test-manifest:${libs.versions.androidx.compose.get()}")
            implementation("org.robolectric:robolectric:${libs.versions.robolectric.get()}")
            implementation(libs.roborazzi)
            implementation(libs.roborazzi.compose)
        }
    }
}

// Las capturas se generan sobre el mismo harness Robolectric
// (testDebugUnitTest), sin emulador:
//
//   ./gradlew :feature:destinations:presentation:testDebugUnitTest \
//       -Pagendaqr.capture=true
//
// Salida única: feature/destinations/presentation/build/captures/gallery/*.png
// (gitignored: ADR-0007 prohíbe versionar imágenes/hashes). Sin el flag,
// los tests siguen verificando el layout sin escribir nada.
tasks.withType<org.gradle.api.tasks.testing.Test>().configureEach {
    val capture = providers.gradleProperty("agendaqr.capture").orNull == "true"
    systemProperty("agendaqr.capture", capture.toString())
    if (capture) {
        // Solo LayoutReferenceTest produce la galería estricta (ADR-0007):
        // acotar la ejecución evita arrastrar el resto de la suite.
        filter { includeTestsMatching("com.agendaqr.destinations.presentation.LayoutReferenceTest") }
        systemProperty("roborazzi.test.record", "true")
        // Regeneración explícita: con el flag la suite corre siempre fresca
        // (los PNG son efectos laterales que Gradle no rastrea) y tras
        // limpiar la galería, para no dejar restos de escenarios renombrados
        // o retirados (nada se versiona; ADR-0007).
        outputs.upToDateWhen { false }
        dependsOn("cleanCaptureGalleries")
    }
}

// Atajo: regenera la galería estricta y deja un índice navegable para
// revisarla en el navegador. Requiere el flag explícito para no generar
// imágenes por accidente (ADR-0007, nada versionado).
// Limpieza previa: la galería se regenera completa, así que se retiran los
// restos de escenarios renombrados o retirados ANTES de que corran los
// tests (nada se versiona; ADR-0007). Con el flag, los tests la declaran
// como dependencia (ver tasks.withType<Test>).
tasks.register("cleanCaptureGalleries") {
    doFirst {
        if (providers.gradleProperty("agendaqr.capture").orNull != "true") {
            throw GradleException(
                "Ejecuta: ./gradlew :feature:destinations:presentation:captureScreenshots -Pagendaqr.capture=true",
            )
        }
        layout.projectDirectory.dir("build/captures/gallery").asFile
            .listFiles()?.forEach { if (it.isFile) it.delete() }
    }
}

// Solo LayoutReferenceTest produce la galería estricta (ADR-0007): acotar
// la ejecución evita arrastrar el resto de la suite al generar capturas.
tasks.register<org.gradle.api.tasks.testing.Test>("captureLayoutReferenceTest") {
    val testSourceSet = sourceSets.getByName("androidUnitTest")
    testClassesDirs = testSourceSet.output.classesDirs
    classpath = testSourceSet.runtimeClasspath
    filter { includeTestsMatching("com.agendaqr.destinations.presentation.LayoutReferenceTest") }
}

tasks.register("captureScreenshots") {
    group = "verification"
    description = "Regenera la galería estricta y escribe build/captures/gallery/index.html (requiere -Pagendaqr.capture=true)."
    dependsOn("testDebugUnitTest")
    doLast {
        if (providers.gradleProperty("agendaqr.capture").orNull != "true") {
            throw GradleException(
                "Ejecuta: ./gradlew :feature:destinations:presentation:captureScreenshots -Pagendaqr.capture=true",
            )
        }
        val gallery = layout.projectDirectory.dir("build/captures/gallery").asFile
        val images = gallery.listFiles { f -> f.extension == "png" }?.sortedBy { it.name }.orEmpty()
        val cards = images.joinToString("\n") { img ->
            val name = img.name
            """  <figure><img loading="lazy" src="$name" alt="$name"><figcaption>$name</figcaption></figure>"""
        }
        File(gallery, "index.html").writeText(
            """
            <!doctype html>
            <meta charset="utf-8">
            <title>Galería estricta AgendaQr (${images.size})</title>
            <style>
              body{font-family:system-ui,sans-serif;margin:16px;background:#fafafa}
              .grid{display:grid;grid-template-columns:repeat(auto-fill,minmax(220px,1fr));gap:12px}
              figure{margin:0;background:#fff;border:1px solid #ddd;border-radius:8px;padding:8px;text-align:center}
              img{max-width:100%;height:auto;image-rendering:auto}
              figcaption{font-size:11px;color:#555;margin-top:6px;word-break:break-all}
            </style>
            <h1>Galería estricta por superficie (${images.size})</h1>
            <p>Esquema <superficie>--<estado>--<tema>. El ancho único (360 dp) está en el manifiesto. Validada por <code>verifyScreenContract</code>; manifiesto en <code>build/captures/manifest.json</code>.</p>
            <div class="grid">
            $cards
            </div>
            """.trimIndent(),
        )
        logger.lifecycle(
            "captureScreenshots: ${images.size} capturas; abre ${gallery.resolve("index.html")}",
        )
    }
}
