package com.agendaqr.destinations.presentation
import io.github.composefluent.icons.Icons

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.composefluent.FluentTheme
import io.github.composefluent.component.Button
import io.github.composefluent.component.Icon
import io.github.composefluent.component.Text
import io.github.composefluent.icons.regular.QrCode
import com.agendaqr.destinations.presentation.QrDisplayScreenEffectsHost

@Composable
fun QrFullscreenPattern(
    encodedQr: String,
    destinationName: String,
    onBack: () -> Unit,
) {
    QrDisplayScreenEffectsHost()
    Column(modifier = Modifier.fillMaxSize()) {
        Text(text = AppStrings.PantallaCompleta, style = FluentTheme.typography.title)
        Box(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                .background(FluentTheme.colors.background.solid.base),
            contentAlignment = Alignment.Center,
        ) {
            Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Regular.QrCode,
                    contentDescription = null,
                )
                Text(text = destinationName.ifBlank { AppStrings.SinNombre })
                Text(text = AppStrings.Qr)
            }
        }
        BackButton(AppStrings.Volver, onBack)
    }
}
