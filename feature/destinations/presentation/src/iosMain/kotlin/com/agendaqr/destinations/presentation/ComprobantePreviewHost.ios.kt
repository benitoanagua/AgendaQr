package com.agendaqr.destinations.presentation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
actual fun ComprobantePreviewHost(
    bytes: ByteArray,
    mimeType: String?,
    modifier: Modifier,
) = ComprobantePreview(bytes = bytes, mimeType = mimeType, modifier = modifier)
