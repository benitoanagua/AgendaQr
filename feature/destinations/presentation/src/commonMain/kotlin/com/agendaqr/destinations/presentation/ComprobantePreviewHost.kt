package com.agendaqr.destinations.presentation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
expect fun ComprobantePreviewHost(bytes: ByteArray, mimeType: String?, modifier: Modifier)
