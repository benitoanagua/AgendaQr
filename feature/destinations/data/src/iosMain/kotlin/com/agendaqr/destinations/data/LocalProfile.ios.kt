package com.agendaqr.destinations.data

import com.agendaqr.destinations.domain.ComprobanteFileStore
import com.agendaqr.destinations.domain.ImportPayloadStore
import com.agendaqr.destinations.domain.LocalProfileStore
import com.agendaqr.destinations.domain.LocalProtectionStore
import com.agendaqr.destinations.domain.PinHasher
import platform.Foundation.NSUserDefaults

private const val PROFILE_KEY = "agendaqr.local.profile"
private const val PROTECTION_KEY = "agendaqr.local.protection"

actual fun profileScopedKey(key: String): String {
    val profileId = LocalProfileScope.requireId()
    return "agendaqr.local.v1.$profileId.$key"
}

actual fun platformLocalProfileStore(): LocalProfileStore = object : LocalProfileStore {
    private val defaults = NSUserDefaults.standardUserDefaults
    override fun read(): String? = defaults.stringForKey(PROFILE_KEY)
    override fun write(value: String) = defaults.setObject(value, forKey = PROFILE_KEY)
}

actual fun platformLocalProtectionStore(): LocalProtectionStore = object : LocalProtectionStore {
    private val defaults = NSUserDefaults.standardUserDefaults
    override fun readCredential(): String? = defaults.stringForKey(PROTECTION_KEY)
    override fun writeCredential(value: String) = defaults.setObject(value, forKey = PROTECTION_KEY)
    override fun clearCredential() = defaults.removeObjectForKey(PROTECTION_KEY)
}

actual fun platformImportPayloadStore(): ImportPayloadStore = object : ImportPayloadStore {
    override suspend fun put(reference: String, bytes: ByteArray) { }
    override suspend fun read(reference: String): ByteArray? = null
    override suspend fun delete(reference: String) { }
}

actual fun secureRandomBytes(size: Int): ByteArray = ByteArray(size)

actual fun platformPinHasher(): PinHasher = object : PinHasher {
    override fun derive(pin: CharArray, salt: ByteArray, iterations: Int, keyLengthBytes: Int): ByteArray {
        return ByteArray(keyLengthBytes)
    }
}

actual fun platformComprobanteFileStore(): ComprobanteFileStore = object : ComprobanteFileStore {
    override suspend fun save(id: String, bytes: ByteArray, extension: String): String {
        return id
    }
    override suspend fun read(file: String): ByteArray? = null
    override suspend fun delete(file: String) { }
}
