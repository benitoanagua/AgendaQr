package com.agendaqr.destinations.presentation

import com.agendaqr.destinations.domain.nowMillis
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.agendaqr.destinations.domain.Operation
import io.github.composefluent.ExperimentalFluentApi
import io.github.composefluent.FluentTheme
import io.github.composefluent.component.Button
import io.github.composefluent.component.DatePicker
import io.github.composefluent.component.Text
import io.github.composefluent.component.TimePicker
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime

@OptIn(ExperimentalFluentApi::class)
@Composable
internal fun OperationDateTimeSection(
    occurredAtMillis: Long,
    onChange: (Long) -> Unit,
) {
    val initialDateTime = Instant.fromEpochMilliseconds(occurredAtMillis).toLocalDateTime(TimeZone.currentSystemDefault())
    var date by remember(occurredAtMillis) { mutableStateOf(initialDateTime.date) }
    var time by remember(occurredAtMillis) { mutableStateOf(initialDateTime.time) }

    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionHeading(text = AppStrings.FechaYHora)

        DatePicker(
            value = date,
            onValueChange = { newDate ->
                val effectiveDate = newDate ?: date
                val millis = dateTimeToMillis(effectiveDate, time)
                date = effectiveDate
                onChange(millis)
            },
        )

        TimePicker(
            value = time,
            onValueChange = { newTime ->
                val effectiveTime = newTime ?: time
                val millis = dateTimeToMillis(date, effectiveTime)
                time = effectiveTime
                onChange(millis)
            },
        )

        Button(
            onClick = {
                val now = nowMillis()
                val nowDateTime = Instant.fromEpochMilliseconds(now).toLocalDateTime(TimeZone.currentSystemDefault())
                date = nowDateTime.date
                time = nowDateTime.time
                onChange(now)
            },
            modifier = Modifier.heightIn(min = 48.dp).buttonSemantics(AppStrings.Ahora, onClick = {
                val now = nowMillis()
                val nowDateTime = Instant.fromEpochMilliseconds(now).toLocalDateTime(TimeZone.currentSystemDefault())
                date = nowDateTime.date
                time = nowDateTime.time
                onChange(now)
            }),
        ) {
            Text(text = AppStrings.Ahora)
        }
    }
}

private fun dateTimeToMillis(date: LocalDate, time: LocalTime): Long {
    val month = date.month.ordinal + 1
    var days = (date.year - 1970) * 365
    days += (date.year - 1969) / 4 - (date.year - 1901) / 100 + (date.year - 1601) / 400
    val monthDays = intArrayOf(0, 31, 59, 90, 120, 151, 181, 212, 243, 273, 304, 334)
    days += monthDays[month - 1]
    if (month > 2 && isLeapYear(date.year)) days += 1
    days += date.dayOfMonth - 1
    val millis = days.toLong() * 86_400_000 + time.hour * 3_600_000 + time.minute * 60_000 + time.second * 1_000
    return Instant.fromEpochMilliseconds(millis)
        .toLocalDateTime(TimeZone.currentSystemDefault())
        .toInstant(TimeZone.currentSystemDefault())
        .toEpochMilliseconds()
}

private fun isLeapYear(year: Int): Boolean =
    year % 4 == 0 && (year % 100 != 0 || year % 400 == 0)
