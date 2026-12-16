package com.agendaqr.destinations.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.viewinterop.UIKitView
import io.github.composefluent.FluentTheme
import androidx.compose.foundation.background
import androidx.compose.ui.unit.dp
import io.github.composefluent.component.Text
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import platform.Foundation.NSData
import platform.Foundation.create
import platform.PDFKit.kPDFDisplayDirectionVertical
import platform.PDFKit.kPDFDisplaySinglePageContinuous
import platform.PDFKit.PDFDocument
import platform.PDFKit.PDFView
import platform.UIKit.UIImage
import platform.UIKit.UIImageView
import platform.UIKit.UIViewContentMode

@OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
@Composable
actual fun ComprobantePreview(bytes: ByteArray, mimeType: String?, modifier: Modifier) {
    val isPdf = mimeType?.contains("pdf", ignoreCase = true) == true
    val media = remember(bytes.contentHashCode(), isPdf) {
        if (bytes.isEmpty()) null
        else runCatching {
            val data = bytes.usePinned { pinned ->
                NSData.create(pinned.addressOf(0), bytes.size.toULong())
            }
            if (isPdf) {
                PDFDocument(data)?.takeIf { it.pageCount > 0u }
            } else {
                UIImage(data)
            }
        }.getOrNull()
    }
    Box(
        modifier = modifier.fillMaxWidth().heightIn(min = 240.dp, max = 320.dp)
            .background(FluentTheme.colors.background.solid.base),
        contentAlignment = androidx.compose.ui.Alignment.Center,
    ) {
            when {
                isPdf && media is PDFDocument -> UIKitView(
                    factory = {
                        PDFView().apply {
                            autoScales = true
                            displayMode = kPDFDisplaySinglePageContinuous
                            displayDirection = kPDFDisplayDirectionVertical
                            this.document = media
                        }
                    },
                    modifier = Modifier.fillMaxSize().semantics {
                        contentDescription = AppStrings.Comprobante
                    },
                    update = { view -> if (view.document !== media) view.document = media },
                )
                !isPdf && media is UIImage -> UIKitView(
                    factory = {
                        UIImageView().apply {
                            image = media
                            contentMode = UIViewContentMode.UIViewContentModeScaleAspectFit
                        }
                    },
                    modifier = Modifier.fillMaxSize().semantics {
                        contentDescription = AppStrings.Comprobante
                    },
                    update = { view -> if (view.image !== media) view.image = media },
                )
                isPdf -> {
                    Text(text = AppStrings.PdfAdjuntoSinVistaPrevia, style = FluentTheme.typography.caption)
                }
                else -> {
                    Box(Modifier.fillMaxSize()) {
                        Text(text = AppStrings.VistaPreviaNoDisponible, style = FluentTheme.typography.caption)
                    }
                }
            }
    }
}
