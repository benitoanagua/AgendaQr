package com.agendaqr.destinations.presentation

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.composefluent.FluentTheme
import io.github.composefluent.component.Icon
import io.github.composefluent.icons.Icons
import io.github.composefluent.icons.regular.AttachText
import io.github.composefluent.icons.regular.ImageMultiple

/** Decodifica una miniatura desde un archivo (file://), null si no es posible. */
expect suspend fun decodeThumbnailBitmap(file: String): ImageBitmap?

@Composable
fun ComprobanteThumbnail(
    file: String,
    mimeType: String?,
    contentDescription: String? = null,
    modifier: Modifier = Modifier,
) {
    var bitmap by remember(file) { mutableStateOf<ImageBitmap?>(null) }
    var loaded by remember(file) { mutableStateOf(false) }
    LaunchedEffect(file) {
        bitmap = runCatching { decodeThumbnailBitmap(file) }.getOrNull()
        loaded = true
    }
    Box(
        modifier = modifier.size(56.dp)
            .background(FluentTheme.colors.background.solid.base)
            .semantics { contentDescription?.let { this.contentDescription = it } },
        contentAlignment = Alignment.Center,
    ) {
        val bmp = bitmap
        if (bmp != null) {
            Image(bitmap = bmp, contentDescription = contentDescription, modifier = Modifier.size(56.dp), contentScale = ContentScale.Crop)
        } else if (loaded) {
            val isPdf = mimeType?.contains("pdf", ignoreCase = true) == true
            Icon(
                imageVector = if (isPdf) Icons.Regular.AttachText else Icons.Regular.ImageMultiple,
                contentDescription = contentDescription,
            )
        }
    }
}
