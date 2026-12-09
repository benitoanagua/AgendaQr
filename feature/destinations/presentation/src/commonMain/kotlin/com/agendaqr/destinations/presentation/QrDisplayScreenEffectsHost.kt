package com.agendaqr.destinations.presentation

import androidx.compose.runtime.Composable

/**
 * S05 — Efectos de exhibición del QR a pantalla completa (brillo al máximo y
 * pantalla encendida).
 *
 * [expect] resuelta por plataforma: Android usa `QrDisplayScreenEffects`
 * de `core/ui`, iOS usa su propia implementación.
 */
@Composable
expect fun QrDisplayScreenEffectsHost()
