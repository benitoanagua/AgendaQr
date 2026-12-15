package com.agendaqr.destinations.data

import com.agendaqr.destinations.domain.ComprobanteFileStore
import com.agendaqr.destinations.domain.ImportPayloadStore
import com.agendaqr.destinations.domain.LocalProfileStore
import com.agendaqr.destinations.domain.LocalProtectionStore
import com.agendaqr.destinations.domain.PinHasher
import kotlin.io.encoding.Base64
import kotlinx.cinterop.ByteVar
import kotlinx.cinterop.CPointer
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.reinterpret
import kotlinx.cinterop.usePinned
import platform.Foundation.NSUserDefaults
import platform.posix.O_RDONLY
import platform.posix.close
import platform.posix.open
import platform.posix.read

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
    override suspend fun put(reference: String, bytes: ByteArray) {
        require(bytes.isNotEmpty()) { "Import payload cannot be empty." }
        val key = profileBaseKey("import.$reference")
        NSUserDefaults.standardUserDefaults.setObject(Base64.encode(bytes).toString(), forKey = key)
    }

    override suspend fun read(reference: String): ByteArray? {
        val key = profileBaseKey("import.$reference")
        return NSUserDefaults.standardUserDefaults.stringForKey(key)?.let { encoded ->
            runCatching { Base64.decode(encoded) }.getOrNull()
        }
    }

    override suspend fun delete(reference: String) {
        val key = profileBaseKey("import.$reference")
        NSUserDefaults.standardUserDefaults.removeObjectForKey(key)
    }
}

private fun profileBaseKey(segment: String): String {
    val profileId = LocalProfileScope.requireId()
    return "agendaqr.local.v1.$profileId.$segment"
}

/** Bytes aleatorios criptográficamente seguros desde /dev/urandom. */
@OptIn(ExperimentalForeignApi::class)
actual fun secureRandomBytes(size: Int): ByteArray {
    require(size >= 0) { "size must not be negative" }
    val fd = platform.posix.open("/dev/urandom", platform.posix.O_RDONLY)
    if (fd < 0) throw IllegalStateException("No se pudo abrir /dev/urandom para generar bytes aleatorios")
    return try {
        val buf = ByteArray(size)
        var bytesRead = 0
        while (bytesRead < size) {
            val chunk = ByteArray(size - bytesRead)
            val n = chunk.usePinned { pinned ->
                platform.posix.read(fd, pinned.addressOf(0), chunk.size.toULong())
            }
            if (n < 0L) throw IllegalStateException("Error leyendo bytes aleatorios de /dev/urandom")
            if (n == 0L) break
            chunk.copyInto(buf, bytesRead, 0, n.toInt())
            bytesRead += n.toInt()
        }
        if (bytesRead < size) throw IllegalStateException("/dev/urandom no proporcionó suficientes bytes")
        buf
    } finally {
        platform.posix.close(fd)
    }
}

/**
 * Declaraciones del binding C de CommonCrypto (Apple). CCKeyDerivationPBKDF es una
 * API estable del sistema; se vincula contra libcommonCrypto del SDK de Apple.
 * Las constantes coinciden con CommonCrypto/CommonCrypto.h de Apple.
 */
@OptIn(ExperimentalForeignApi::class)
external fun CCKeyDerivationPBKDF(
    algorithm: UInt,
    password: CPointer<ByteVar>,
    passwordLength: ULong,
    salt: CPointer<ByteVar>,
    saltLength: ULong,
    prf: UInt,
    rounds: UInt,
    derivedKey: CPointer<ByteVar>,
    derivedKeyLength: ULong,
): Int

private const val kCCPBKDF2: UInt = 3u
private const val kCCPRFHmacAlgSHA256: UInt = 2u
private const val kCCSuccess: Int = 0

/**
 * Hasher de PIN iOS: PBKDF2-HMAC-SHA256 vía CommonCrypto, idéntico a Android
 * (mismo algoritmo, iteraciones y longitud de clave), de modo que los
 * verificadores sean portátiles entre plataformas.
 */
actual fun platformPinHasher(): PinHasher = object : PinHasher {
    @OptIn(ExperimentalForeignApi::class)
    override fun derive(pin: CharArray, salt: ByteArray, iterations: Int, keyLengthBytes: Int): ByteArray {
        // El PIN solo contiene dígitos (ver LocalProtectionRepository.validate):
        // cada char se mapea a su byte ASCII para pasarlo como C string a C.
        val pinBytes = pin.map { it.code.toByte() }.toByteArray()
        val out = ByteArray(keyLengthBytes)
        val result = pinBytes.usePinned { pinPtr ->
            salt.usePinned { saltPtr ->
                out.usePinned { outPtr ->
                    CCKeyDerivationPBKDF(
                        algorithm = kCCPBKDF2,
                        password = pinPtr.addressOf(0),
                        passwordLength = pinBytes.size.toULong(),
                        salt = saltPtr.addressOf(0),
                        saltLength = salt.size.toULong(),
                        prf = kCCPRFHmacAlgSHA256,
                        rounds = iterations.toUInt(),
                        derivedKey = outPtr.addressOf(0),
                        derivedKeyLength = out.size.toULong(),
                    )
                }
            }
        }
        if (result != kCCSuccess) {
            throw IllegalStateException("PBKDF2 falló con código $result")
        }
        return out
    }
}

/**
 * Almacén de comprobantes iOS sobre UserDefaults privado de la app.
 *
 * Los bytes se persisten como Base64 bajo una clave con alcance de perfil.
 * Evita path traversal (no hay rutas de filesystem) y nunca deja archivos
 * parciales (UserDefaults escribe atómicamente su plist).
 */
actual fun platformComprobanteFileStore(): ComprobanteFileStore = object : ComprobanteFileStore {
    override suspend fun save(id: String, bytes: ByteArray, extension: String): String {
        require(bytes.isNotEmpty()) { "Comprobante file cannot be empty." }
        val profileId = LocalProfileScope.requireId()
        val key = "agendaqr.local.v1.$profileId.comprobantes.$id.$extension"
        NSUserDefaults.standardUserDefaults.setObject(Base64.encode(bytes).toString(), forKey = key)
        return key
    }

    override suspend fun read(file: String): ByteArray? =
        NSUserDefaults.standardUserDefaults.stringForKey(file)?.let { encoded ->
            runCatching { Base64.decode(encoded) }.getOrNull()
        }

    override suspend fun delete(file: String) {
        NSUserDefaults.standardUserDefaults.removeObjectForKey(file)
    }
}
