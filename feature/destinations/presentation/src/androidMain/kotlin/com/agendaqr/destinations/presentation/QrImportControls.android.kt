package com.agendaqr.destinations.presentation
import io.github.composefluent.icons.Icons

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.foundation.layout.heightIn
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
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clickable(onClick = AgendaQrAndroidImportLauncher::gallery)
            .semantics {
                contentDescription = AppStrings.ElegirDeLaGaleria
                text = AnnotatedString(AppStrings.ElegirDeLaGaleria)
                role = Role.Button
                onClick(label = AppStrings.ElegirDeLaGaleria) {
                    AgendaQrAndroidImportLauncher.gallery()
                    true
                }
            },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Regular.SearchSquare,
            contentDescription = null,
        )
        Text(text = AppStrings.ElegirDeLaGaleria, modifier = Modifier.weight(1f))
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
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clickable(onClick = AgendaQrAndroidImportLauncher::pdf)
            .semantics {
                contentDescription = AppStrings.ElegirArchivoPdf
                text = AnnotatedString(AppStrings.ElegirArchivoPdf)
                role = Role.Button
                onClick(label = AppStrings.ElegirArchivoPdf) {
                    AgendaQrAndroidImportLauncher.pdf()
                    true
                }
            },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier.size(20.dp),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Regular.SearchSquare,
                contentDescription = null,
            )
        }
        Text(text = AppStrings.ElegirArchivoPdf, modifier = Modifier.weight(1f))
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
