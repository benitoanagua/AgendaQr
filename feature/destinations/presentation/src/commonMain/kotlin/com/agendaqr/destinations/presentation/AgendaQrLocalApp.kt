package com.agendaqr.destinations.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable

/**
 * S01 — Contenedor de la app autenticada local (grafo de sesión +
 * navegación + pantallas).
 *
 * Construye y recuerda ([remember]) el [AuthenticatedSessionGraph] del
 * [profileId], aloja [HomeSurface] y la navegación con back stack
 * restaurable ([AppRoute]/[AppBackStack]), y cablea [onLock].
 *
 * Respeta el modo de demostración: cuando [profileId] es [DEMO_PROFILE_ID]
 * los datos son ficticios y quedan aislados bajo ese perfil; nunca tocan el
 * perfil real del usuario.
 */
@Composable
@Composable
fun AgendaQrLocalApp(
    profileId: String,
    onLock: () -> Unit,
) {
    val graph = rememberAuthenticatedSessionGraph(profileId)
    // ADR-0006: el stack se restaura tras rotación/recreación; sin Saver la
    // superficie abierta volaría a Inicio.
    val nav = rememberSaveable(saver = AppBackStackSaver) { AppBackStack() }
    val appHosts = AppHosts(toastHost = null)
    AuthenticatedAppRoot(
        graph = graph,
        appHosts = appHosts,
        onLock = onLock,
        nav = nav,
    )
}
