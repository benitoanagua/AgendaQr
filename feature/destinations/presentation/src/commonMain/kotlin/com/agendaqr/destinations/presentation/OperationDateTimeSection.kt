package com.agendaqr.destinations.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.agendaqr.core.ui.components.AqButton
import com.agendaqr.core.ui.components.AqButtonSize
import com.agendaqr.core.ui.components.AqButtonVariant
import com.agendaqr.core.ui.components.AqSectionTitle
import com.agendaqr.core.ui.components.AqText
import com.agendaqr.core.ui.theme.AqColor
import com.agendaqr.core.ui.theme.AqSpacing
import com.agendaqr.core.ui.theme.AqType
import com.agendaqr.core.ui.theme.AqWeight
import com.agendaqr.destinations.domain.*
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

/**
 * Selector de fecha y hora sin texto libre.
 *
 * Ofrece atajos Hoy/Ayer y ajuste incremental de un día / una hora para que
 * el usuario nunca escriba texto libre. Por defecto propone "ahora".
 * Usa únicamente APIs portables para compilar en todas las plataformas.
 */
@Composable
internal fun OperationDateTimeSection(
    occurredAtMillis: Long,
    onChange: (Long) -> Unit,
) {
    val timeZone = TimeZone.currentSystemDefault()
    var selectedMillis by remember {
        mutableStateOf(occurredAtMillis)
    }

    val now = nowMillis()

    val oneDayMillis = 86_400_000L
    val oneHourMillis = 3_600_000L

    AqSectionTitle(text = AppStrings.FechaYHora)
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(AqSpacing.Xs),
    ) {
        // Fecha: atajos + ajuste incremental (sin texto libre).
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(AqSpacing.Xs),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AqButton(
                label = AppStrings.Ayer,
                onClick = {
                    selectedMillis = selectedMillis - oneDayMillis
                    onChange(selectedMillis)
                },
                variant = AqButtonVariant.Text,
                size = AqButtonSize.Small,
            )
            AqButton(
                label = AppStrings.Hoy,
                onClick = {
                    selectedMillis = now
                    onChange(selectedMillis)
                },
                variant = if (isSameDay(selectedMillis, now, timeZone)) AqButtonVariant.Primary else AqButtonVariant.Text,
                size = AqButtonSize.Small,
                enabled = !isSameDay(selectedMillis, now, timeZone),
            )
            AqButton(
                label = AppStrings.Manana,
                onClick = {
                    selectedMillis = selectedMillis + oneDayMillis
                    onChange(selectedMillis)
                },
                variant = AqButtonVariant.Text,
                size = AqButtonSize.Small,
            )
        }
        AqText(
            text = formatDate(selectedMillis, timeZone),
            size = AqType.Body,
            color = AqColor.TextPrimary,
            fontWeight = AqWeight.SemiBold,
        )

        // Hora: atajos + ajuste incremental (sin texto libre).
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(AqSpacing.Xs),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AqButton(
                label = AppStrings.MenosUnaHora,
                onClick = {
                    selectedMillis = selectedMillis - oneHourMillis
                    onChange(selectedMillis)
                },
                variant = AqButtonVariant.Text,
                size = AqButtonSize.Small,
            )
            AqButton(
                label = AppStrings.Ahora,
                onClick = {
                    selectedMillis = now
                    onChange(selectedMillis)
                },
                variant = if (isSameTime(selectedMillis, now, timeZone)) AqButtonVariant.Primary else AqButtonVariant.Text,
                size = AqButtonSize.Small,
                enabled = !isSameTime(selectedMillis, now, timeZone),
            )
            AqButton(
                label = AppStrings.MasUnaHora,
                onClick = {
                    selectedMillis = selectedMillis + oneHourMillis
                    onChange(selectedMillis)
                },
                variant = AqButtonVariant.Text,
                size = AqButtonSize.Small,
            )
        }
        AqText(
            text = formatTime(selectedMillis, timeZone),
            size = AqType.Body,
            color = AqColor.TextPrimary,
            fontWeight = AqWeight.SemiBold,
        )
    }
}

/** Indica si dos instantes caen en el mismo día civil según la zona horaria. */
private fun isSameDay(a: Long, b: Long, timeZone: TimeZone): Boolean =
    formatDate(a, timeZone) == formatDate(b, timeZone)

/** Indica si dos instantes tienen la misma hora:minuto según la zona horaria. */
private fun isSameTime(a: Long, b: Long, timeZone: TimeZone): Boolean =
    formatTime(a, timeZone) == formatTime(b, timeZone)
