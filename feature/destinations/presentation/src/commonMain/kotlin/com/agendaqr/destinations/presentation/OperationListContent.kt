package com.agendaqr.destinations.presentation
import io.github.composefluent.icons.Icons

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.agendaqr.destinations.domain.*
import io.github.composefluent.FluentTheme
import io.github.composefluent.component.Button
import io.github.composefluent.component.CheckBox
import io.github.composefluent.component.FluentDialog
import io.github.composefluent.component.Icon
import io.github.composefluent.component.InfoBar
import io.github.composefluent.component.ProgressRing
import io.github.composefluent.component.SegmentedControl
import io.github.composefluent.component.SegmentedButton
import io.github.composefluent.component.Text
import io.github.composefluent.icons.regular.CheckmarkCircle
import io.github.composefluent.icons.regular.Search
import io.github.composefluent.icons.regular.Star

@Composable
internal fun OperationListScreen(
    state: OperationsUiState,
    viewModel: OperationsViewModel,
    appHosts: AppHosts? = null,
) {
    val operations = viewModel.visibleOperations()
    var visibleCount by remember(operations.size) { mutableStateOf(50) }
    var operationToDelete by remember { mutableStateOf<Operation?>(null) }
    var selectedIds by rememberSaveable { mutableStateOf(setOf<String>()) }
    var confirmarEliminarLote by remember { mutableStateOf(false) }
    val selectionMode = selectedIds.isNotEmpty()
    val selectAll = operations.isNotEmpty() && selectedIds.size == operations.size
    var typeFilter by rememberSaveable { mutableStateOf(0) }
    val pagosCount = operations.count { it.type == OperationType.PAGO }
    val cobrosCount = operations.count { it.type == OperationType.COBRO }
    val filtered = when (typeFilter) {
        1 -> operations.filter { it.type == OperationType.PAGO }
        2 -> operations.filter { it.type == OperationType.COBRO }
        else -> operations
    }
    val paged = filtered.take(visibleCount)

    Column(modifier = Modifier.fillMaxSize()) {
        state.error?.let { err ->
            InfoBar(
                title = { Text(text = err.dataStatus) },
                message = { Text(text = "") },
                closeAction = { viewModel.onAction(OperationAction.ClearError) },
            )
        }

        Column(modifier = Modifier.fillMaxWidth()) {
            Text(text = AppStrings.Operaciones)
            io.github.composefluent.component.TextField(
                value = state.query,
                onValueChange = { viewModel.onAction(OperationAction.Search(it)) },
                modifier = Modifier.fillMaxWidth(),
            )
            SegmentedControl(
                modifier = Modifier.fillMaxWidth(),
                content = {
                    SelectedSegmentButton(
                        checked = typeFilter == 0,
                        onCheckedChanged = { typeFilter = 0 },
                        text = { Text(text = AppStrings.Todas) },
                    )
                    SelectedSegmentButton(
                        checked = typeFilter == 1,
                        onCheckedChanged = { typeFilter = 1 },
                        icon = { Icon(imageVector = Icons.Regular.CheckmarkCircle, contentDescription = null) },
                        text = { Text(text = AppStrings.Pago) },
                    )
                    SelectedSegmentButton(
                        checked = typeFilter == 2,
                        onCheckedChanged = { typeFilter = 2 },
                        icon = { Icon(imageVector = Icons.Regular.Star, contentDescription = null) },
                        text = { Text(text = AppStrings.Cobro) },
                    )
                },
            )
        }

        if (state.isLoadingOperations) {
            ProgressRing(modifier = Modifier.size(24.dp))
        } else if (filtered.isEmpty()) {
            Column(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Icon(imageVector = Icons.Regular.Search, contentDescription = null)
                Text(text = AppStrings.AunNoHayOperaciones)
                Button(onClick = { viewModel.onAction(OperationAction.New) }) {
                    Text(text = AppStrings.RegistrarOperacion)
                }
            }
        } else {
            groupOperationsByMonthAndDay(operations).firstOrNull()?.balanceByCurrency?.let { balances ->
                if (balances.isNotEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                            .background(FluentTheme.colors.background.solid.base),
                        contentAlignment = Alignment.TopStart,
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Text(text = AppStrings.ResumenDelMes)
                            val entries = balances.entries.sortedBy { it.key }.toList()
                            entries.forEachIndexed { index, (currency, balance) ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column {
                                        Text(text = currency)
                                        Text(text = if (currency == "ARS") AppStrings.Pago else if (currency == "USD") AppStrings.Cobro else AppStrings.Pago)
                                    }
                                    Text(
                                        text = formatBalance(balance),
                                        style = FluentTheme.typography.body,
                                    )
                                }
                                if (index < entries.lastIndex) {
                                }
                            }
                        }
                    }
                }
            }
            groupOperationsByMonthAndDay(filtered).forEach { monthlyGroup ->
                Column(modifier = Modifier.fillMaxWidth()) {
                    monthlyGroup.days.forEach { dailyGroup ->
                        Column(modifier = Modifier.fillMaxWidth()) {
                            dailyGroup.operations.forEachIndexed { index, operation ->
                                val amountText = operationAmountText(operation)
                                val amountColor = if (operation.type == OperationType.COBRO) {
                                    FluentTheme.colors.system.success
                                } else {
                                    FluentTheme.colors.system.critical
                                }
                                val isLast = index == dailyGroup.operations.lastIndex
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = operationTypeIcon(operation.type),
                                        contentDescription = null,
                                    )
                                    Text(
                                        text = operationTitle(operation),
                                        modifier = Modifier.weight(1f),
                                    )
                                    Text(text = amountText ?: "", color = amountColor)
                                }
                            }
                        }
                    }
                }
            }
            if (paged.size < filtered.size) {
                Button(
                    onClick = { visibleCount = (visibleCount + 50).coerceAtMost(filtered.size) },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(text = AppStrings.CargarMas)
                }
            }
        }
    }

    operationToDelete?.let { op ->
        FluentDialog(
            visible = true,
            content = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(text = AppStrings.EliminarOperacion)
                    Button(
                        onClick = {
                            operationToDelete = null
                            viewModel.onAction(OperationAction.Delete(op.id))
                        },
                    ) {
                        Text(text = AppStrings.Eliminar)
                    }
                    Button(
                        onClick = { operationToDelete = null },
                    ) {
                        Text(text = AppStrings.Cancelar)
                    }
                }
            },
        )
    }

    if (confirmarEliminarLote) {
        val plural = if (selectedIds.size == 1) AppStrings.OperacionSingular else AppStrings.OperacionesPlural
        FluentDialog(
            visible = true,
            content = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(text = AppStrings.EliminarOperacion + " (" + selectedIds.size + " " + plural + ")")
                    Text(text = AppStrings.irreversibleActionWarning)
                    Button(
                        onClick = {
                            selectedIds.toList().forEach { id ->
                                viewModel.onAction(OperationAction.Delete(id))
                            }
                            selectedIds = emptySet()
                            confirmarEliminarLote = false
                        },
                    ) {
                        Text(text = AppStrings.Eliminar)
                    }
                    Button(
                        onClick = { confirmarEliminarLote = false },
                    ) {
                        Text(text = AppStrings.Cancelar)
                    }
                }
            },
        )
    }
}
