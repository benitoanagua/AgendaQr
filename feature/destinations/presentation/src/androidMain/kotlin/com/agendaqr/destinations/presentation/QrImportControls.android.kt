package com.agendaqr.destinations.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.agendaqr.core.ui.components.AqIcons
import com.agendaqr.core.ui.components.AqIcon
import com.agendaqr.core.ui.components.AqMenuItem
import com.agendaqr.core.ui.components.AqButton
import com.agendaqr.core.ui.components.AqTone
import com.agendaqr.destinations.domain.QrAsset

/**
 * S03: la Cámara ya no es la cámara del sistema
 * (`TakePicturePreview`): es captura propia con CameraX + análisis
 * continuo ([CameraQrCaptureOverlay]) con detección automática. Galería
 * sigue siendo la entrada principal (contrato S02).
 */
@Composable
actual fun QrImportControls(
    onResult: (QrImportResult) -> Unit,
) {
    LaunchedEffect(Unit) {
        AgendaQrAndroidImportLauncher.results.collect(onResult)
    }
    Column(verticalArrangement = Arrangement.spacedBy(com.agendaqr.core.ui.theme.AqSpacing.Sm)) {
        // En el editor la acción primaria ES Guardar (botón fijo abajo):
        // las fuentes de imagen son alternativas y no compiten por el
        // peso visual (jerarquía de botones, §7).
        AqButton(
            label = AppStrings.ElegirDeLaGaleria,
            onClick = AgendaQrAndroidImportLauncher::gallery,
            variant = com.agendaqr.core.ui.components.AqButtonVariant.Outline,
            icon = com.agendaqr.core.ui.components.AqIcons.Gallery,
        )
        CameraCaptureHost(onQr = { asset -> onResult(QrImportResult(listOf(asset))) })
    }
}

/**
 * "Elegir de la galería" (§4 S02 V1.2): UNA acción de selección múltiple.
 * El enrutado por cantidad vive en el canal: 1 elemento → flujo de
 * selección única (S09); 2 o más → lote (S12).
 */
@Composable
actual fun QrGalleryControls(
    onResult: (QrImportResult) -> Unit,
) {
    LaunchedEffect(Unit) {
        AgendaQrAndroidImportLauncher.results.collect(onResult)
    }
    AqMenuItem(
        title = AppStrings.ElegirDeLaGaleria,
        titleMaxLines = Int.MAX_VALUE,
        dense = true,
        onClick = AgendaQrAndroidImportLauncher::gallery,
        leading = { AqIcon(imageVector = AqIcons.Gallery, contentDescription = null) },
        showDivider = true,
    )
}

/**
 * "Elegir de la cámara" (S03): entrada de cámara.
 */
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

/** Android: PDF vía OpenDocument por el canal de comprobantes entrantes. */
@Composable
actual fun QrPdfPickerControl(showDivider: Boolean) {
    AqMenuItem(
        title = AppStrings.ElegirArchivoPdf,
        titleMaxLines = Int.MAX_VALUE,
        dense = true,
        onClick = AgendaQrAndroidImportLauncher::pdf,
        leading = { AqIcon(imageVector = AqIcons.Attachment, contentDescription = null) },
        showDivider = showDivider,
    )
}

/** Android recibe SEND/SEND_MULTIPLE de otras apps: el bloque S02 se muestra. */
actual fun sharedImportsSupported(): Boolean = true

/**
 * Entrada de cámara con su overlay (estado propio): compartida entre el
 * editor (todo junto) y S02 (cámara separada de la galería por el orden
 * congelado).
 */
@Composable
internal fun CameraCaptureHost(
    onQr: (QrAsset) -> Unit,
    cellPresentation: Boolean = false,
    showDivider: Boolean = false,
) {
    var cameraOpen by androidx.compose.runtime.remember {
        androidx.compose.runtime.mutableStateOf(false)
    }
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
