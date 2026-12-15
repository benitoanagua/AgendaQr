package com.agendaqr.destinations.data

import kotlinx.serialization.Serializable

/**
 * Tienda clave-valor de strings JSON por plataforma.
 *
 * Cada repositorio local serializa sus entidades a JSON y las guarda bajo
 * una clave [`profileScopedKey`] (aislamiento por perfil). No conoce el
 * dominio: solo lee/escribe strings.
 */
interface LocalJsonStore {
    fun read(key: String): String?
    fun write(key: String, value: String)
    fun remove(key: String)
}

/** Tienda JSON de plataforma (archivos en Android, archivos en iOS). */
expect fun platformLocalJsonStore(): LocalJsonStore
