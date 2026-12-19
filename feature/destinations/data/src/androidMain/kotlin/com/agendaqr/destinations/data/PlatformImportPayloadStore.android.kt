package com.agendaqr.destinations.data

import com.agendaqr.destinations.domain.ImportPayloadStore
import java.io.File
import kotlin.io.path.createTempDirectory

private const val IMPORTS_DIR_NAME = "local/imports"

private object AndroidImportPayloadStore : ImportPayloadStore {
    private val dir by lazy {
        val filesDir = try {
            AgendaQrAndroidStorage.requireFilesDir().filesDir
        } catch (_: IllegalStateException) {
            File(createTempDirectory().toFile(), "agendaqr-imports-fallback")
        }
        File(filesDir, IMPORTS_DIR_NAME).apply { mkdirs() }
    }

    private fun File.readBytesOrNull(): ByteArray? = runCatching { readBytes() }.getOrNull()

    override suspend fun put(reference: String, bytes: ByteArray) {
        require(bytes.isNotEmpty()) { "Import payload cannot be empty." }
        File(dir, reference).writeBytes(bytes.copyOf())
    }

    override suspend fun read(reference: String): ByteArray? =
        File(dir, reference).readBytesOrNull()?.copyOf()

    override suspend fun delete(reference: String) {
        File(dir, reference).delete()
    }
}

actual fun platformImportPayloadStore(): ImportPayloadStore = AndroidImportPayloadStore
