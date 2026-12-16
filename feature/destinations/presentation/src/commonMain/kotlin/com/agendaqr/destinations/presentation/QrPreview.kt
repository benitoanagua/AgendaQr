package com.agendaqr.destinations.presentation

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.composefluent.FluentTheme
import io.github.composefluent.component.Icon
import io.github.composefluent.component.Text
import io.github.composefluent.icons.Icons
import io.github.composefluent.icons.regular.QrCode
import kotlin.io.encoding.Base64

/** Decodifica bytes de imagen a un mapa de bits (por plataforma). */
expect fun decodeImageBitmap(bytes: ByteArray): ImageBitmap?

/**
 * Decodifica la representación Base64 del QR almacenado en el dominio.
 * Devuelve null si falta, no es Base64 válido o no es una imagen.
 */
fun decodeQrImageBitmap(encoded: String): ImageBitmap? {
    if (encoded.isBlank()) return null
    val bytes = runCatching { Base64.decode(encoded) }.getOrNull() ?: return null
    if (bytes.isEmpty()) return null
    return runCatching { decodeImageBitmap(bytes) }.getOrNull()
}

/**
 * Vista previa del QR desde los bytes Base64 del dominio.
 * El QR conserva proporción 1:1 sobre fondo blanco (contraste de escaneo).
 * Si no se puede decodificar, muestra estado explícito de error.
 */
@Composable
fun QrPreview(
    encodedQr: String,
    modifier: Modifier = Modifier,
    size: Dp = 240.dp,
    unavailableMessage: String? = null,
) {
    val bitmap = remember(encodedQr) { decodeQrImageBitmap(encodedQr) }
    Box(modifier = modifier.size(size).background(Color.White)) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = "QR",
                modifier = Modifier.fillMaxSize().padding(8.dp),
            )
        } else {
            Column(
                modifier = Modifier.padding(16.dp).fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(imageVector = Icons.Regular.QrCode, contentDescription = null)
                unavailableMessage?.let { message ->
                    Text(text = message, color = FluentTheme.colors.text.text.secondary)
                }
            }
        }
    }
}
