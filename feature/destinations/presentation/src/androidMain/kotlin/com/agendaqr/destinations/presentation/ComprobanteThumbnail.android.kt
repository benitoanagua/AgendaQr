package com.agendaqr.destinations.presentation

import android.graphics.BitmapFactory
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.net.URI

actual suspend fun decodeThumbnailBitmap(file: String): ImageBitmap? =
    withContext(Dispatchers.Default) {
        try {
            val path = File(URI(file)).absolutePath
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(path, bounds) ?: return@withContext null
            val options = BitmapFactory.Options().apply { inJustDecodeBounds = false }
            BitmapFactory.decodeFile(path, options)?.asImageBitmap()
        } catch (_: Exception) {
            null
        }
    }
