package com.agendaqr.destinations.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.composefluent.FluentTheme
import io.github.composefluent.component.Text
import com.agendaqr.destinations.presentation.QrDisplayScreenEffectsHost

@Composable
fun QrFullscreenPattern(
    encodedQr: String,
    destinationName: String,
    onBack: () -> Unit,
) {
    QrDisplayScreenEffectsHost()
    Column(
        modifier = Modifier.fillMaxSize().background(FluentTheme.colors.background.solid.base).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        BackButton(AppStrings.Volver, onBack)
        Text(text = AppStrings.PantallaCompleta, style = FluentTheme.typography.title)
        QrPreview(
            encodedQr = encodedQr,
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            size = 320.dp,
            unavailableMessage = AppStrings.QrNoSePudoMostrar,
        )
        Text(text = destinationName.ifBlank { AppStrings.SinNombre })
        Text(text = AppStrings.Qr)
    }
}
