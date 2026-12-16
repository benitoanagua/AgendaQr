package com.agendaqr.destinations.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.agendaqr.destinations.domain.QrAsset
import io.github.composefluent.FluentTheme
import io.github.composefluent.component.Button
import io.github.composefluent.component.Text

@Composable
fun AddDestinationScreen(
    onImport: (List<QrAsset>) -> Unit,
    onBack: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        BackButton(AppStrings.Volver, onBack)
        Text(text = AppStrings.AnadirDestino, style = FluentTheme.typography.title)
        Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            QrGalleryControls(
                onResult = { result -> if (result.assets.isNotEmpty()) onImport(result.assets) },
            )
            QrCameraEntryControl(
                onResult = { result -> if (result.assets.isNotEmpty()) onImport(result.assets) },
                showDivider = true,
            )
            QrPdfPickerControl(showDivider = false)
            Box(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                    .background(FluentTheme.colors.background.solid.base),
                contentAlignment = androidx.compose.ui.Alignment.Center,
            ) {
                Text(text = AppStrings.shareFromAnotherAppHint, style = FluentTheme.typography.caption, color = FluentTheme.colors.text.text.secondary)
            }
        }
    }
}
