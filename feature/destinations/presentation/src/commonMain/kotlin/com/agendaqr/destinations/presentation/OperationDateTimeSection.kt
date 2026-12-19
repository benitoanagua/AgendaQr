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
import io.github.composefluent.FluentTheme
import io.github.composefluent.component.Button
import io.github.composefluent.component.Text
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

@Composable
internal fun OperationDateTimeSection(
    occurredAtMillis: Long,
    onChange: (Long) -> Unit,
) {
    var selected by remember { mutableStateOf(Instant.fromEpochMilliseconds(occurredAtMillis)) }
    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionHeading(text = AppStrings.FechaYHora)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = formatDateTime(selected.toEpochMilliseconds()),
                style = FluentTheme.typography.body,
            )
            Button(
                onClick = {
                    val now = nowMillis()
                    selected = Instant.fromEpochMilliseconds(now)
                    onChange(now)
                },
                modifier = Modifier.heightIn(min = 48.dp).buttonSemantics(AppStrings.Ahora, onClick = {
                    val now = nowMillis()
                    selected = Instant.fromEpochMilliseconds(now)
                    onChange(now)
                }),
            ) {
                Text(text = AppStrings.Ahora)
            }
        }
    }
}
