package com.agendaqr.destinations.presentation

import androidx.compose.runtime.Composable
import kotlinx.coroutines.flow.Flow
import com.agendaqr.destinations.domain.QrAsset

/** expect: controles de importación de QR (galería, cámara, PDF). */
@Composable
expect fun QrGalleryControls(onResult: (QrImportResult) -> Unit)

@Composable
expect fun QrCameraEntryControl(onResult: (QrImportResult) -> Unit, showDivider: Boolean)

@Composable
expect fun QrPdfPickerControl(showDivider: Boolean)

@Composable
expect fun QrImportControls(onResult: (QrImportResult) -> Unit)

data class QrImportResult(val assets: List<QrAsset>)

expect fun sharedImportsSupported(): Boolean

/** expect: observar importos compartidos desde otras apps. */
expect fun observeSharedQrImports(): Flow<QrImportResult>

/** expect: observar errores de importación compartida. */
expect fun observeImportErrors(): Flow<String>
