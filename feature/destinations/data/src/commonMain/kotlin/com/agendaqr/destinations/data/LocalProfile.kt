package com.agendaqr.destinations.data

import com.agendaqr.destinations.domain.PinHasher

/**
 * Ámbito del perfil activo. Cada perfil tiene su propio espacio de claves
 * de almacenamiento local (sin user_id de Supabase: todo es local).
 */
object LocalProfileScope {
    private var profileId: String? = null

    fun requireId(): String = profileId ?: throw IllegalStateException("Perfil no activo")

    fun activate(profileId: String) {
        this.profileId = profileId
    }
}

/** Clave de almacenamiento con alcance de perfil. */
expect fun profileScopedKey(key: String): String

/** Bytes aleatorios seguros (implementación por plataforma). */
expect fun secureRandomBytes(size: Int): ByteArray

/** Hasher de PIN (implementación por plataforma). */
expect fun platformPinHasher(): PinHasher

/** Tienda de perfil local (implementación por plataforma). */
expect fun platformLocalProfileStore(): com.agendaqr.destinations.domain.LocalProfileStore

/** Tienda de protección local (implementación por plataforma). */
expect fun platformLocalProtectionStore(): com.agendaqr.destinations.domain.LocalProtectionStore

/** Puerta biométrica de plataforma (implementación por plataforma). */
expect fun platformBiometricGate(): com.agendaqr.destinations.domain.BiometricGate
