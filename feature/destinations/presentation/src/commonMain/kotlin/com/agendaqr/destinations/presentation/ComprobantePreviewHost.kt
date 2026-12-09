package com.agendaqr.destinations.presentation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * S10 — Vista previa de comprobante recibida.
 *
 * [expect] resuelta por plataforma: Android usa [ComprobantePreview.android],
 * iOS usa [ComprobantePreview.ios].
 */
@Composable
expect fun ComprobantePreviewHost(
    bytes: ByteArray,
    mimeType: String?,
    modifier: Modifier = Modifier,
)
