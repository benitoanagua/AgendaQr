package com.agendaqr.destinations.data

import com.agendaqr.destinations.domain.LocalProtectionRepository
import com.agendaqr.destinations.domain.LocalProfileRepository
import com.agendaqr.destinations.domain.LocalProfileStore
import com.agendaqr.destinations.domain.LocalProtectionStore
import com.agendaqr.destinations.domain.PinHasher

/** Crea el repositorio de perfil local con almacenamiento en archivos privados de la app (Android) o UserDefaults (iOS). */
fun createLocalProfileRepository(): LocalProfileRepository {
    // La implementación de plataforma se resuelve por expect/actual.
    val store: LocalProfileStore = platformLocalProfileStore()
    return LocalProfileRepository(store)
}

/** Crea el repositorio de protección local (PIN). */
fun createLocalProtectionRepository(): LocalProtectionRepository {
    val store: LocalProtectionStore = platformLocalProtectionStore()
    val hasher: PinHasher = platformPinHasher()
    return LocalProtectionRepository(
        store = store,
        hasher = hasher,
        randomBytes = ::secureRandomBytes,
    )
}

/**
 * ID de perfil legacy. No existe una fuente heredada identificable en este
 * incremento (los repositorios locales previos eran stubs vacíos sin datos
 * persistidos), por tanto esta función devuelve siempre `null` y no se
 * ejecuta migración alguna. No es un placeholder olvidado: documenta de forma
 * expresa que no hay datos migrables identificados.
 */
fun legacyLocalProfileIdOrNull(): String? = null
