package com.agendaqr.destinations.presentation

import androidx.compose.runtime.Composable
import com.agendaqr.core.ui.components.AqEditorialHeader
import com.agendaqr.core.ui.components.AqIcons
import com.agendaqr.core.ui.components.AqQrPreview
import com.agendaqr.core.ui.components.AqScreen
import com.agendaqr.core.ui.components.AqText
import com.agendaqr.core.ui.theme.AqMetrics
import com.agendaqr.destinations.presentation.QrDisplayScreenEffectsHost

/**
 * S05 — Pantalla completa del código QR de un destino. Muestra el nombre del
 * destino, el glifo QR y una acción de regreso.
 *
 * Activa brillo al máximo y mantiene la pantalla encendida mientras se muestra
 * el QR; restaura ambos valores al salir (Back, rotación, bloqueo).
 */
@Composable
fun QrFullscreenPattern(
    encodedQr: String,
    destinationName: String,
    onBack: () -> Unit,
) {
    QrDisplayScreenEffectsHost()
    AqScreen(
        title = "",
        onBack = onBack,
        backLabel = AppStrings.Volver,
    ) {
        // §S05: header editorial con título del destino y acciones del QR.
        AqEditorialHeader(
            title = AppStrings.PantallaCompleta,
            overflowActions = emptyList(),
            overflowLabel = "",
        )
        com.agendaqr.core.ui.components.AqQrPreview(
            encodedQr = encodedQr,
            size = AqMetrics.QrReviewSize,
        )
        com.agendaqr.core.ui.components.AqText(
            text = destinationName.ifBlank { AppStrings.SinNombre },
        )
        com.agendaqr.core.ui.components.AqText(
            text = AppStrings.Qr,
        )
    }
}
