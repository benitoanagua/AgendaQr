package com.agendaqr.destinations.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import com.agendaqr.core.ui.theme.AqColor
import com.agendaqr.core.ui.theme.AqMetrics
import com.agendaqr.core.ui.theme.AqSpacing
import com.agendaqr.core.ui.theme.AqSquircles

/**
 * Modifier que aplica una tarjeta plana sobre cualquier contenedor:
 * fondo `AqColor.Surface` con borde de 1 dp `AqColor.Border` y la squircle
 * indicada.
 *
 * Sustituye al uso de `aqShadow` sobre tarjetas estáticas (que no flotan),
 * conservando la separación visual en claro y oscuro sin depender del
 * desenfoque, que en tema oscuro apenas se percibe y en superficies
 * estáticas rompe el estilo casi flat.
 */
@Composable
fun Modifier.aqFlatCard(
    shape: Shape = AqSquircles.ExtraLarge,
    padding: PaddingValues = PaddingValues(AqSpacing.Lg),
): Modifier = this
    .background(AqColor.Surface, shape)
    .border(AqMetrics.Border, AqColor.Border, shape)
    .padding(padding)

/**
 * Patrones de pantalla reutilizados por varias superficies (extraídos de
 * `ImportBatchScreen`, `OperationDetailScreen`, etc.).
 *
 * Actualmente expone [Modifier.aqFlatCard]; el nombre `AgendaQrPatterns`
 * se conserva por compatibilidad con el gate de contratos de pantalla.
 */
@Composable
internal fun AgendaQrPatterns() {
    // Placeholder sin contenido visual; el patrón vivo es Modifier.aqFlatCard.
}
