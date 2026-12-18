package com.agendaqr.android

import android.content.Context
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.StaleObjectException
import androidx.test.uiautomator.UiDevice
import kotlin.test.fail

/** Utilidades compartidas de las pruebas instrumentadas. */
object Qa {

    val instrumentation get() = InstrumentationRegistry.getInstrumentation()
    val device: UiDevice get() = UiDevice.getInstance(instrumentation)
    val context: Context get() = instrumentation.targetContext

    fun launchApp() {
        device.executeShellCommand(
            "am start -n com.agendaqr.app/com.agendaqr.android.MainActivity",
        )
        device.waitForIdle(5_000)

        // Intentar entrar al modo demostración haciendo clic en "Explorar demostración".
        // Se escanean nodos clicables directamente (evita problemas con By.text/By.desc
        // en nodos de Compose durante el arranque).
        val demoButton = waitForClickableText("Explorar demostración", 30_000)
        if (demoButton != null) {
            demoButton.click()
            waitFor(15_000) { hasText("Traer un QR") }
            return
        }

        // Si no hay modo demostración, esperar a la pantalla de Inicio o PIN.
        waitFor(30_000) {
            hasText("Traer un QR") ||
                hasText("Configura tu PIN") ||
                hasText("Desbloquea Agenda QR") ||
                hasText("Ingresa tu PIN")
        }

        // Si hay modo demostración (pantalla de inicio con datos demo).
        if (hasText("Traer un QR")) return

        // Si la pantalla pide configurar el PIN (dispositivo limpio), continuar sin completar.
        if (hasText("Configura tu PIN") || hasText("Desbloquea Agenda QR")) {
            // No hay PIN conocido; continuar sin desbloquear.
        }

        // Navegar a la pantalla principal (Inicio) si no estamos ya.
        repeat(5) {
            if (hasText("Traer un QR")) return
            if (hasText("Inicio")) {
                device.waitForIdle(1_000)
            } else {
                device.pressBack()
            }
            device.waitForIdle(1_000)
        }
        waitFor(15_000) { hasText("Traer un QR") }
    }

    /** Espera hasta encontrar un nodo clicable cuyo texto o descripción coincida exactamente. */
    private fun waitForClickableText(
        text: String,
        timeoutMs: Long,
    ): androidx.test.uiautomator.UiObject2? {
        val start = System.currentTimeMillis()
        while (System.currentTimeMillis() - start < timeoutMs) {
            for (c in device.findObjects(By.clickable(true))) {
                if ((c.text ?: "") == text || (c.contentDescription ?: "") == text) {
                    return c
                }
            }
            Thread.sleep(250)
        }
        return null
    }

    /** Espera por condición con tope (nada de sleeps fijos; regla 7). */
    fun waitFor(timeoutMs: Long, intervalMs: Long = 250, condition: () -> Boolean) {
        val start = System.currentTimeMillis()
        while (System.currentTimeMillis() - start < timeoutMs) {
            if (condition()) return
            Thread.sleep(intervalMs)
        }
        fail("condición no cumplida en ${timeoutMs}ms")
    }

    fun textVisible(text: String): Boolean =
        device.findObjects(By.text(text)).isNotEmpty()

    fun descVisible(text: String): Boolean =
        device.findObjects(By.desc(text)).isNotEmpty()

    fun waitText(text: String, timeoutMs: Long = 8_000) {
        waitFor(timeoutMs) { textVisible(text) || descVisible(text) }
    }

    /** Toca el primer elemento con el texto dado que sea clicable.
     *
     * AqQuickAction expone el Column contenedor como nodo accesible clicable
     * con el texto del label, pero By.text() también puede devolver el
     * TextView hijo (no clicable). Buscamos entre todos los candidatos con
     * ese texto uno que sea clicable antes de fallar. Si ninguno lo es,
     * escaneamos todos los nodos clicables de la pantalla buscando uno cuyo
     * texto o descripción coincida con el buscado (cubre el caso de
     * componentes cuyos hijos no son clicables individualmente).
     */
    fun tapText(text: String, timeoutMs: Long = 8_000) {
        repeat(3) { attempt ->
            waitText(text, timeoutMs)
            var node: androidx.test.uiautomator.UiObject2? = null
            // Primero: nodo con el texto que ya sea clicable.
            for (c in device.findObjects(By.text(text))) {
                if (c.isClickable) { node = c; break }
            }
            // Segundo: nodo con contentDescription igual al texto que sea clicable.
            if (node == null) {
                for (c in device.findObjects(By.desc(text))) {
                    if (c.isClickable) { node = c; break }
                }
            }
            // Tercero: entre todos los nodos clicables, buscar uno cuyo
            // texto o descripción coincida con el buscado.
            if (node == null) {
                for (c in device.findObjects(By.clickable(true))) {
                    val cText = c.text ?: ""
                    val cDesc = c.contentDescription ?: ""
                    if (cText == text || cDesc == text) { node = c; break }
                }
            }
            if (node == null) return@repeat
            try {
                node.click()
                return
            } catch (stale: StaleObjectException) {
                if (attempt == 2) throw stale
            }
        }
        fail("nodo no clickable: $text")
    }

    fun hasText(text: String): Boolean {
    if (textVisible(text) || descVisible(text)) return true
    // Fallback: escanear todos los nodos clicables por texto o descripción.
    return device.findObjects(By.clickable(true)).any { c ->
        (c.text ?: "") == text || (c.contentDescription ?: "") == text
    }
}

    /** Captura en almacenamiento compartido del emulador, fuera del repositorio. */
    fun screenshot(name: String) {
        require(name.matches(Regex("[A-Za-z0-9_.-]+"))) { "nombre de captura inválido: $name" }
        val path = "/sdcard/agendaqr-ronda2/$name.png"
        val result = shell(
            "mkdir -p /sdcard/agendaqr-ronda2 && screencap -p '$path' && test -s '$path' && echo captured",
        ).trim()
        check(result == "captured") { "screenshot fallido: $name" }
    }

    fun shell(cmd: String): String = device.executeShellCommand(cmd)

    fun scrollToText(text: String, maxSwipes: Int = 8): Boolean {
        repeat(maxSwipes) {
            if (hasText(text)) return true
            device.swipe(
                device.displayWidth / 2,
                device.displayHeight * 4 / 5,
                device.displayWidth / 2,
                device.displayHeight / 3,
                20,
            )
            device.waitForIdle(500)
        }
        return hasText(text)
    }

    /** dp = px / (densityDpi / 160). */
    fun pxToDp(px: Int): Float {
        val densityDpi = context.resources.displayMetrics.densityDpi
        return px / (densityDpi / 160f)
    }

}
