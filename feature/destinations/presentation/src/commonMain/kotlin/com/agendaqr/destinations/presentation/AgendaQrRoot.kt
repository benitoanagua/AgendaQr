package com.agendaqr.destinations.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import io.github.composefluent.ExperimentalFluentApi
import io.github.composefluent.FluentTheme
import io.github.composefluent.LocalContentColor
import io.github.composefluent.darkColors
import io.github.composefluent.lightColors

/**
 * Raíz visual única de Agenda QR sobre Compose Fluent UI.
 *
 * Resuelve tres cosas que `FluentTheme` por sí solo no hace:
 * 1. Elige claro/oscuro según el sistema (o el parámetro, en pruebas).
 * 2. Pinta el fondo del tema (`FluentTheme` solo provee colores).
 * 3. Aplica los insets seguros (barras del sistema, notch y teclado).
 *
 * `compactMode = false` usa la densidad táctil de Fluent en lugar de la
 * de escritorio. Producción y la galería de capturas comparten esta raíz.
 */
@OptIn(ExperimentalFluentApi::class)
@Composable
internal fun AgendaQrFluentRoot(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    FluentTheme(
        colors = if (darkTheme) darkColors() else lightColors(),
        compactMode = false,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(FluentTheme.colors.background.solid.base)
                .screenInsetsPadding(),
        ) {
            CompositionLocalProvider(
                LocalContentColor provides FluentTheme.colors.text.text.primary,
                content = content,
            )
        }
    }
}

/** Padding por insets seguros (barras, recorte y teclado). Actual por plataforma. */
@Composable
internal expect fun Modifier.screenInsetsPadding(): Modifier
