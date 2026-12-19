package com.agendaqr.destinations.data

import java.io.File
import kotlin.io.path.createTempDirectory

private const val JSON_DIR_NAME = "local/json"

private fun File.readTextOrNull(): String? = runCatching { readText() }.getOrNull()

actual fun platformLocalJsonStore(): LocalJsonStore = object : LocalJsonStore {
    private val dir by lazy {
        val filesDir = try {
            AgendaQrAndroidStorage.requireFilesDir().filesDir
        } catch (_: IllegalStateException) {
            File(createTempDirectory().toFile(), "agendaqr-json-fallback")
        }
        File(filesDir, JSON_DIR_NAME).apply { mkdirs() }
    }

    override fun read(key: String): String? = File(dir, key).readTextOrNull()

    override fun write(key: String, value: String) {
        File(dir, key).writeText(value)
    }

    override fun remove(key: String) {
        File(dir, key).delete()
    }
}
