package com.agendaqr.destinations.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.heightIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.agendaqr.destinations.domain.Operation
import com.agendaqr.destinations.domain.OperationType
import com.agendaqr.destinations.presentation.operationAmountText
import com.agendaqr.destinations.presentation.operationTitle
import com.agendaqr.destinations.presentation.operationTypeIcon
import io.github.composefluent.FluentTheme
import io.github.composefluent.component.Button
import io.github.composefluent.component.FluentDialog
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
    val amountColor = if (operation.type == OperationType.COBRO) {
        FluentTheme.colors.system.success
    } else {
        FluentTheme.colors.system.critical
    }
    val destinationName = operation.destinationId?.let { id ->
        destinationsViewModel?.destination(id)?.name
    }?.ifBlank { null }

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 12.dp)) {
        // —— Encabezado: tipo de actividad ——
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column {
                Text(
                    text = operationTitle(operation),
                    style = FluentTheme.typography.title,
                    modifier = Modifier.semantics { heading() },
                )
                Text(
                    text = if (operation.type == OperationType.COBRO) AppStrings.Cobro else AppStrings.Pago,
                    style = FluentTheme.typography.body,
                    color = FluentTheme.colors.text.text.secondary,
                )
            }
            Button(
                onClick = { viewModel.onAction(OperationAction.Back) },
            ) {
                Text(text = AppStrings.Volver)
            }
        }

        // —— Importe (prioridad visual) ——
        Text(
            text = amountText ?: AppStrings.SinMonto,
            style = FluentTheme.typography.display,
            color = amountColor,
            modifier = Modifier.padding(top = 8.dp),
            textAlign = TextAlign.Center,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = operation.currency?.takeIf { it.isNotBlank() } ?: AppStrings.MonedaBob,
                style = FluentTheme.typography.bodyStrong,
            )
            Text(
                text = formatDate(operation.occurredAt),
                style = FluentTheme.typography.body,
                color = FluentTheme.colors.text.text.secondary,
                modifier = Modifier.padding(start = 8.dp),
            )
        }

        SurfaceContainer(
            modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
        ) {
            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(imageVector = Icons.Regular.Wallet, contentDescription = null, modifier = Modifier.size(16.dp))
                    Text(
                        text = AppStrings.PersonaOEntidad,
                        style = FluentTheme.typography.caption,
                        color = FluentTheme.colors.text.text.secondary,
                    )
                    Text(
                        text = operation.personOrEntity?.takeIf { it.isNotBlank() } ?: AppStrings.SinNombre,
                        style = FluentTheme.typography.body,
                        modifier = Modifier.weight(1f).padding(start = 8.dp),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(imageVector = Icons.Regular.StarEdit, contentDescription = null, modifier = Modifier.size(16.dp))
                    Text(
                        text = AppStrings.Contexto,
                        style = FluentTheme.typography.caption,
                        color = FluentTheme.colors.text.text.secondary,
                    )
                    Text(
                        text = destinationName ?: AppStrings.SinContexto,
                        style = FluentTheme.typography.body,
                        modifier = Modifier.weight(1f).padding(start = 8.dp),
                    )
                }
                operation.concept?.takeIf { it.isNotBlank() }?.let {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = AppStrings.Concepto,
                            style = FluentTheme.typography.caption,
                            color = FluentTheme.colors.text.text.secondary,
                        )
                        Text(
                            text = it,
                            style = FluentTheme.typography.body,
                            modifier = Modifier.weight(1f).padding(start = 8.dp),
                        )
                    }
                }
                operation.note?.takeIf { it.isNotBlank() }?.let {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = AppStrings.Nota,
                            style = FluentTheme.typography.caption,
                            color = FluentTheme.colors.text.text.secondary,
                        )
                        Text(
                            text = it,
                            style = FluentTheme.typography.body,
                            modifier = Modifier.weight(1f).padding(start = 8.dp),
                        )
                    }
                }
            }
        }

        // —— Acciones ——
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Button(
                onClick = { viewModel.onAction(OperationAction.Back) },
                modifier = Modifier.weight(1f).heightIn(min = 44.dp),
            ) {
                Text(text = AppStrings.Volver)
            }
        }
    }
}
