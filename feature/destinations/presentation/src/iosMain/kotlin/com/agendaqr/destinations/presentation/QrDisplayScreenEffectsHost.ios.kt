package com.agendaqr.destinations.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalContext
import platform.UIKit.UIApplication
import platform.UIKit.UIScreen

@Composable
actual fun QrDisplayScreenEffectsHost() {
    val context = LocalContext.current
    val application = UIApplication.shared.application
    val screen = UIScreen.mainScreen.application
    DisposableEffect(application, screen) {
        val previousBrightness = UIScreen.mainScreen.brightness
        val wasIdleTimerDisabled = UIApplication.shared.isIdleTimerDisabled
        UIScreen.mainScreen.brightness = 1.0f
        UIApplication.shared.isIdleTimerDisabled = true
        onDispose {
            UIScreen.mainScreen.brightness = previousBrightness
            UIApplication.shared.isIdleTimerDisabled = wasIdleTimerDisabled
        }
    }
}
