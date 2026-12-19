package com.agendaqr.destinations.data

import com.agendaqr.destinations.domain.ComprobanteFileStore
import java.io.File
import kotlin.io.path.createTempDirectory

private const val COMPROBANTES_DIR_NAME = "comprobantes"

private object AndroidComprobanteFileStore : ComprobanteFileStore {
    private val directory by lazy {
        val filesDir = try {
            AgendaQrAndroidStorage.requireFilesDir().filesDir
        } catch (_: IllegalStateException) {
            File(createTempDirectory().toFile(), "agendaqr-comprobantes-fallback")
        }
        File(filesDir, COMPROBANTES_DIR_NAME).apply { mkdirs() }
    }

    override suspend fun save(id: String, bytes: ByteArray, extension: String): String {
        require(bytes.isNotEmpty()) { "Receipt file cannot be empty." }
        val file = File(directory, "$id.$extension")
        // Escritura atómica: archivo temporal + rename para no dejar parciales.
        val temp = File(directory, "$id.$extension.tmp")
        temp.writeBytes(bytes)
        temp.renameTo(file)
        return file.toURI().toString()
    }

    override suspend fun read(file: String): ByteArray? =
        runCatching { File(java.net.URI(file)).takeIf { it.exists() }?.readBytes() }.getOrNull()

    override suspend fun delete(file: String) {
        runCatching { File(java.net.URI(file)).delete() }
    }
}

actual fun platformComprobanteFileStore(): ComprobanteFileStore =
    AndroidComprobanteFileStore
