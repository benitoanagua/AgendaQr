package com.agendaqr.destinations.presentation
import io.github.composefluent.icons.Icons

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import platform.Foundation.NSURL
import platform.UIKit.UIApplication
import platform.UIKit.UIApplicationOpenSettingsURLString
import io.github.composefluent.FluentTheme
import io.github.composefluent.component.Button
import io.github.composefluent.component.Icon
import io.github.composefluent.component.InfoBar
import io.github.composefluent.component.Text
import io.github.composefluent.icons.regular.Camera
import io.github.composefluent.icons.regular.ChevronRight
import io.github.composefluent.icons.regular.Image
import io.github.composefluent.icons.regular.Search

@Composable
actual fun QrImportControls(
    onResult: (QrImportResult) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Button(
            onClick = { IosQrImportController.openMultiple(onResult = onResult) },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(text = AppStrings.ElegirDeLaGaleria)
        }
        QrCameraEntryControl(onResult = onResult, showDivider = false)
    }
}

@Composable
actual fun QrGalleryControls(
    onResult: (QrImportResult) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(imageVector = Icons.Regular.Image, contentDescription = null)
        Button(
            onClick = { IosQrImportController.openMultiple(onResult = onResult) },
            modifier = Modifier.weight(1f),
        ) {
            Text(text = AppStrings.ElegirDeLaGaleria)
        }
    }
}

@Composable
actual fun QrCameraEntryControl(
    onResult: (QrImportResult) -> Unit,
    showDivider: Boolean,
) {
    var permissionError by rememberSaveable { mutableStateOf<UserFacingError?>(null) }
    var detectionToken by remember { mutableStateOf<Any?>(null) }

    LaunchedEffect(detectionToken) {
        if (detectionToken != null) {
            delay(3000)
            detectionToken = null
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        permissionError?.let { error ->
            InfoBar(
                title = { Text(text = error.dataStatus) },
                message = { Text(text = "") },
                closeAction = { permissionError = null },
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(imageVector = Icons.Regular.Camera, contentDescription = null)
            Column {
                Text(text = AppStrings.Camara)
                Text(text = AppStrings.PermisoCamaraContexto, style = FluentTheme.typography.caption)
            }
            Icon(imageVector = Icons.Regular.ChevronRight, contentDescription = null)
        }
    }
}

actual fun sharedImportsSupported(): Boolean = false

@Composable
actual fun QrPdfPickerControl(showDivider: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier.size(20.dp),
            contentAlignment = Alignment.Center,
        ) {
            Icon(imageVector = Icons.Regular.Search, contentDescription = null)
        }
        Button(
            onClick = { IosPdfPicker.present() },
            modifier = Modifier.weight(1f),
        ) {
            Text(text = AppStrings.ElegirArchivoPdf)
        }
    }
}
