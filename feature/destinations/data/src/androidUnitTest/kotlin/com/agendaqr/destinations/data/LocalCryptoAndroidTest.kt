package com.agendaqr.destinations.data

import com.agendaqr.destinations.domain.PinHasher
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class LocalCryptoAndroidTest {

    @Test
    fun secureRandomBytes_is_not_constant() {
        val a = secureRandomBytes(32)
        val b = secureRandomBytes(32)

        assertNotNull(a)
        assertNotNull(b)
        assertEquals(32, a.size)
        assertEquals(32, b.size)
        // Dos llamadas distintas no deben producir el mismo contenido (probabilidad despreciable).
        assertFalse(a.contentEquals(b))
    }

    @Test
    fun secureRandomBytes_is_not_all_zeros() {
        val bytes = secureRandomBytes(16)
        assertTrue(bytes.any { it != 0.toByte() })
    }

    @Test
    fun secureRandomBytes_zero_size_returns_empty() {
        assertEquals(0, secureRandomBytes(0).size)
    }

    @Test
    fun platformPinHasher_different_pin_different_hash() {
        val hasher: PinHasher = platformPinHasher()
        val salt = secureRandomBytes(16)

        val hash1 = hasher.derive("1234".toCharArray(), salt, 120_000, 32)
        val hash2 = hasher.derive("0000".toCharArray(), salt, 120_000, 32)

        assertNotEquals(hash1.contentToString(), hash2.contentToString())
    }

    @Test
    fun platformPinHasher_same_pin_same_salt_same_hash() {
        val hasher: PinHasher = platformPinHasher()
        val salt = secureRandomBytes(16)

        val hash1 = hasher.derive("1234".toCharArray(), salt, 120_000, 32)
        val hash2 = hasher.derive("1234".toCharArray(), salt, 120_000, 32)

        assertEquals(hash1.contentToString(), hash2.contentToString())
    }

    @Test
    fun platformPinHasher_different_salt_different_hash() {
        val hasher: PinHasher = platformPinHasher()
        val pin = "1234".toCharArray()

        val hash1 = hasher.derive(pin, secureRandomBytes(16), 120_000, 32)
        val hash2 = hasher.derive(pin, secureRandomBytes(16), 120_000, 32)

        assertNotEquals(hash1.contentToString(), hash2.contentToString())
    }

    @Test
    fun platformPinHasher_output_length_matches_key_length() {
        val hasher: PinHasher = platformPinHasher()
        val salt = secureRandomBytes(16)

        for (keyLength in listOf(16, 32, 64)) {
            val hash = hasher.derive("1234".toCharArray(), salt, 120_000, keyLength)
            assertEquals(keyLength, hash.size)
        }
    }
}
