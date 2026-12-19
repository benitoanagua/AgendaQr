package com.agendaqr.destinations.presentation
import io.github.composefluent.icons.Icons

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.agendaqr.destinations.domain.*
import io.github.composefluent.FluentTheme
import io.github.composefluent.component.Button
import io.github.composefluent.component.CheckBox
import io.github.composefluent.component.Icon
import io.github.composefluent.component.Text
import io.github.composefluent.component.TextField
import io.github.composefluent.icons.regular.QrCode
import io.github.composefluent.icons.regular.Wallet

@Composable
internal fun OperationCurrencySelector(
    currency: String,
    customOpen: Boolean,
    onCurrencyChange: (String) -> Unit,
    onCustomOpenChange: (Boolean) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionHeading(text = AppStrings.LabelMoneda)
        val currencyItems = listOf(AppStrings.MonedaBob, AppStrings.MonedaUsd, AppStrings.MonedaOtra)
        val currencyIndex = when (currency) {
            AppStrings.MonedaBob -> 0
            AppStrings.MonedaUsd -> 1
            AppStrings.MonedaOtra -> 2
            else -> null
        }
        io.github.composefluent.component.ComboBox(
            header = AppStrings.LabelMoneda,
            placeholder = if (currencyIndex == null) currency else null,
            items = currencyItems,
            selected = currencyIndex,
            onSelectionChange = { index, _ ->
                when (index) {
                    0 -> { onCurrencyChange(AppStrings.MonedaBob); onCustomOpenChange(false) }
                    1 -> { onCurrencyChange(AppStrings.MonedaUsd); onCustomOpenChange(false) }
                    2 -> onCustomOpenChange(true)
                }
            },
        )
        if (customOpen || currencyIndex == null) {
            TextField(
                header = { Text(text = AppStrings.CodigoMoneda) },
                value = currency,
                onValueChange = onCurrencyChange,
                singleLine = true,
                keyboardOptions = codeKeyboard(),
                keyboardActions = fieldKeyboardActions(),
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
    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionHeading(text = AppStrings.DetallesDeLaActividad)
        io.github.composefluent.component.TextField(
            header = { Text(text = AppStrings.LabelPersonaOEntidad) },
            value = person,
            onValueChange = onPersonChange,
            singleLine = true,
            keyboardOptions = nameKeyboard(),
            keyboardActions = fieldKeyboardActions(),
            modifier = Modifier.fillMaxWidth(),
        )
        val counterparts = remember(operations) { recentCounterparts(operations) }
        if (counterparts.isNotEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                counterparts.forEach { c ->
                    Button(
                        onClick = { onPersonChange(c) },
                        modifier = Modifier.buttonSemantics(c, onClick = { onPersonChange(c) }),
                    ) {
                        Text(text = c)
                    }
                }
            }
        }
        val contextLabel = contextSelection.contextId?.let { id ->
            AppStrings.ParaContextoElegido + (contexts.firstOrNull { it.id == id }?.name ?: AppStrings.ContextoGenerico)
        } ?: AppStrings.ParaElegirContexto
        Row(
            modifier = Modifier
                .padding(vertical = 4.dp).fillMaxWidth()
                .clickable(onClick = onOpenContextPicker)
                .accessibleClickable(label = contextLabel, onClick = onOpenContextPicker, role = Role.Button),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(imageVector = Icons.Regular.QrCode, contentDescription = null, modifier = Modifier.size(16.dp))
            Text(
                text = contextLabel,
                modifier = Modifier.weight(1f).padding(start = 8.dp),
            )
        }
    }
}
