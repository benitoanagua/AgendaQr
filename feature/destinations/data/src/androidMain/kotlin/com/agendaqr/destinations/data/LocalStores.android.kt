package com.agendaqr.destinations.data

import com.agendaqr.destinations.domain.LocalProfileStore
import com.agendaqr.destinations.domain.LocalProtectionStore
import java.io.File

private const val PROFILE_FILE_NAME = "local_profile.json"
private const val PROTECTION_FILE_NAME = "local_protection.json"

private fun profileDir(): File {
    val dir = File(AgendaQrAndroidStorage.requireFilesDir().filesDir, "local")
    dir.mkdirs()
    return dir
}

private fun File.readOrNull(): String? = runCatching { readText() }.getOrNull()

actual fun platformLocalProfileStore(): LocalProfileStore = object : LocalProfileStore {
    private val file = File(profileDir(), PROFILE_FILE_NAME)
    override fun read(): String? = file.readOrNull()
    override fun write(value: String) = file.writeText(value)
}

actual fun platformLocalProtectionStore(): LocalProtectionStore = object : LocalProtectionStore {
    private val file = File(profileDir(), PROTECTION_FILE_NAME)
    override fun readCredential(): String? = file.readOrNull()
    override fun writeCredential(value: String) = file.writeText(value)
    override fun clearCredential() { file.delete() }
}
