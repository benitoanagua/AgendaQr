package com.agendaqr.destinations.presentation

/**
 * Hosts transversales de la app. En modo local-only el único host es el de
 * toasts; no existe estado de sincronización ni de conexión global.
 */
class AppHosts(
    val toastHost: Any? = null,
)
