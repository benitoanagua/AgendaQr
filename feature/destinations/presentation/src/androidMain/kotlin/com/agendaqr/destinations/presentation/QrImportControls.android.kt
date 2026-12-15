package com.agendaqr.destinations.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.agendaqr.destinations.domain.QrAsset
import io.github.composefluent.FluentTheme
import io.github.composefluent.component.Button
import io.github.composefluent.component.Icon
import io.github.composefluent.component.Text
import io.github.composefluent.icons.regular.SearchSquare

@Composable
actual fun QrImportControls(
    onResult: (QrImportResult) -> Unit,
) {
    LaunchedEffect(Unit) {
        AgendaQrAndroidImportLauncher.results.collect(onResult)
    }
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Button(
            onClick = AgendaQrAndroidImportLauncher::gallery,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(text = AppStrings.ElegirDeLaGaleria)
        }
        CameraCaptureHost(onQr = { asset -> onResult(QrImportResult(listOf(asset))) })
    }
}

@Composable
actual fun QrGalleryControls(
    onResult: (QrImportResult) -> Unit,
) {
    LaunchedEffect(Unit) {
        AgendaQrAndroidImportLauncher.results.collect(onResult)
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = SearchSquare,
            contentDescription = null,
        )
        Button(
            onClick = AgendaQrAndroidImportLauncher::gallery,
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
    CameraCaptureHost(
        onQr = { asset -> onResult(QrImportResult(listOf(asset))) },
        cellPresentation = true,
        showDivider = showDivider,
    )
}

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
            Icon(
                imageVector = SearchSquare,
                contentDescription = null,
            )
        }
        Button(
            onClick = AgendaQrAndroidImportLauncher::pdf,
            modifier = Modifier.weight(1f),
        ) {
            Text(text = AppStrings.ElegirArchivoPdf)
        }
    }
}

actual fun sharedImportsSupported(): Boolean = true

@Composable
internal fun CameraCaptureHost(
    onQr: (QrAsset) -> Unit,
    cellPresentation: Boolean = false,
    showDivider: Boolean = false,
) {
    var cameraOpen by remember { mutableStateOf(false) }
    CameraQrEntry(
        onOpen = { cameraOpen = true },
        cellPresentation = cellPresentation,
        showDivider = showDivider,
    )
    if (cameraOpen) {
        CameraQrCaptureOverlay(
            onQr = { asset ->
                cameraOpen = false
                onQr(asset)
            },
            onDismiss = { cameraOpen = false },
        )
    }
}
