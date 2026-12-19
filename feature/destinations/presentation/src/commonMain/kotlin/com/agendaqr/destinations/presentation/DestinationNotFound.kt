package com.agendaqr.destinations.presentation
import io.github.composefluent.icons.Icons

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Box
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

@Composable
internal fun DestinationNotFound(
    onBack: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        ScreenHeader(title = AppStrings.DestinoNoEncontrado, onBack = onBack, padded = false)
        Box(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                .background(FluentTheme.colors.background.solid.base),
            contentAlignment = Alignment.Center,
        ) {
            Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Regular.QrCode,
                    contentDescription = null,
                )
                Text(text = AppStrings.QrNoSePudoMostrar)
                Text(text = AppStrings.PudoHaberSidoEliminadoEn)
            }
        }
        Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
            Text(text = AppStrings.Volver)
        }
    }
}
