package com.agendaqr.destinations.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.agendaqr.destinations.domain.*
import io.github.composefluent.FluentTheme
import io.github.composefluent.component.Button
import io.github.composefluent.component.CheckBox
import io.github.composefluent.component.Chip
import io.github.composefluent.component.Icon
import io.github.composefluent.component.Text
import io.github.composefluent.component.TextField
import io.github.composefluent.icons.regular.Store
import io.github.composefluent.icons.regular.Wallet

@Composable
internal fun OperationCurrencySelector(
    currency: String,
    customOpen: Boolean,
    onCurrencyChange: (String) -> Unit,
    onCustomOpenChange: (Boolean) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(text = AppStrings.LabelMoneda, style = FluentTheme.typography.labelLarge)
        io.github.composefluent.component.SegmentedControl(
            modifier = Modifier.fillMaxWidth(),
            content = {
                io.github.composefluent.component.SegmentedButton(
                    checked = currency == AppStrings.MonedaBob,
                    onCheckedChanged = {
                        onCurrencyChange(AppStrings.MonedaBob)
                        onCustomOpenChange(false)
                    },
                    text = { Text(text = AppStrings.MonedaBob) },
                )
                io.github.composefluent.component.SegmentedButton(
                    checked = currency == AppStrings.MonedaUsd,
                    onCheckedChanged = {
                        onCurrencyChange(AppStrings.MonedaUsd)
                        onCustomOpenChange(false)
                    },
                    text = { Text(text = AppStrings.MonedaUsd) },
                )
                io.github.composefluent.component.SegmentedButton(
                    checked = customOpen,
                    onCheckedChanged = {
                        onCustomOpenChange(true)
                    },
                    text = { Text(text = if (customOpen && currency.isNotBlank()) currency.trim().uppercase() else AppStrings.MonedaOtra) },
                )
            },
        )
        if (customOpen) {
            TextField(
                label = AppStrings.CodigoMoneda,
                value = currency,
                onValueChange = onCurrencyChange,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
internal fun OperationDetailsSection(
    person: String,
    onPersonChange: (String) -> Unit,
    operations: List<com.agendaqr.destinations.domain.Operation>,
    contexts: List<com.agendaqr.destinations.domain.Context>,
    contextSelection: ContextSelection,
    onOpenContextPicker: () -> Unit,
) {
    Text(text = AppStrings.DetallesDeLaActividad, style = FluentTheme.typography.title)
    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        io.github.composefluent.component.TextField(
            label = AppStrings.LabelPersonaOEntidad,
            value = person,
            onValueChange = onPersonChange,
            modifier = Modifier.fillMaxWidth(),
        )
        val counterparts = remember(operations) { recentCounterparts(operations) }
        if (counterparts.isNotEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                counterparts.forEach { c ->
                    io.github.composefluent.component.Chip(
                        label = c,
                        selected = person.trim() == c,
                        onClick = { onPersonChange(c) },
                    )
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(imageVector = io.github.composefluent.icons.regular.QrCode, contentDescription = null)
            Text(
                text = contextSelection.contextId?.let { id ->
                    AppStrings.ParaContextoElegido + (contexts.firstOrNull { it.id == id }?.name ?: AppStrings.ContextoGenerico)
                } ?: AppStrings.ParaElegirContexto,
            )
        }
    }
}
