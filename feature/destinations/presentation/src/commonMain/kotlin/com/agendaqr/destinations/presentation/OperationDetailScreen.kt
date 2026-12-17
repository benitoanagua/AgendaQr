package com.agendaqr.destinations.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.agendaqr.destinations.domain.OperationType
import io.github.composefluent.FluentTheme
import io.github.composefluent.component.Icon
import io.github.composefluent.component.Text
import io.github.composefluent.icons.Icons
import io.github.composefluent.icons.regular.StarEdit
import io.github.composefluent.icons.regular.Wallet

@Composable
internal fun OperationDetailScreen(
    state: OperationsUiState,
    viewModel: OperationsViewModel,
    appHosts: AppHosts? = null,
    destinationsViewModel: DestinationsViewModel? = null,
) {
    val operation = viewModel.selectedOperation() ?: return
    val amountText = operationAmountText(operation)
    val isIncome = operation.type == OperationType.COBRO
    val amountColor = if (isIncome) {
        FluentTheme.colors.system.success
    } else {
        FluentTheme.colors.system.critical
    }
    val destinationName = operation.destinationId?.let { id ->
        destinationsViewModel?.destination(id)?.name
    }?.ifBlank { null }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        BackButton(
            label = AppStrings.Volver,
            onBack = { viewModel.onAction(OperationAction.Back) },
        )

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = operationTitle(operation),
                style = FluentTheme.typography.title,
                modifier = Modifier.semantics { heading() },
            )
            Text(
                text = if (isIncome) AppStrings.Cobro else AppStrings.Pago,
                style = FluentTheme.typography.body,
                color = FluentTheme.colors.text.text.secondary,
            )
        }

        SurfaceContainer(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = if (isIncome) AppStrings.Cobro else AppStrings.Pago,
                    style = FluentTheme.typography.caption,
                    color = FluentTheme.colors.text.text.secondary,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Text(
                        text = amountText ?: AppStrings.SinMonto,
                        style = FluentTheme.typography.title,
                        color = amountColor,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = operation.currency?.takeIf { it.isNotBlank() } ?: AppStrings.MonedaBob,
                        style = FluentTheme.typography.bodyStrong,
                        modifier = Modifier.padding(start = 8.dp),
                    )
                }
                Text(
                    text = formatDate(operation.occurredAt),
                    style = FluentTheme.typography.caption,
                    color = FluentTheme.colors.text.text.secondary,
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            SectionHeading(text = AppStrings.DetallesDeLaActividad)
            DetailField(
                icon = {
                    Icon(imageVector = Icons.Regular.Wallet, contentDescription = null, modifier = Modifier.size(18.dp))
                },
                label = AppStrings.PersonaOEntidad,
                value = operation.personOrEntity?.takeIf { it.isNotBlank() } ?: AppStrings.SinNombre,
            )
            DetailField(
                icon = {
                    Icon(imageVector = Icons.Regular.StarEdit, contentDescription = null, modifier = Modifier.size(18.dp))
                },
                label = AppStrings.Contexto,
                value = destinationName ?: AppStrings.SinContexto,
            )
            operation.concept?.takeIf { it.isNotBlank() }?.let {
                DetailField(label = AppStrings.Concepto, value = it)
            }
            operation.note?.takeIf { it.isNotBlank() }?.let {
                DetailField(label = AppStrings.Nota, value = it)
            }
        }
    }
}

@Composable
private fun DetailField(
    label: String,
    value: String,
    icon: (@Composable () -> Unit)? = null,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            icon?.invoke()
            Text(
                text = label,
                style = FluentTheme.typography.caption,
                color = FluentTheme.colors.text.text.secondary,
                modifier = Modifier.padding(start = if (icon == null) 0.dp else 8.dp),
            )
        }
        Text(
            text = value,
            style = FluentTheme.typography.body,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
