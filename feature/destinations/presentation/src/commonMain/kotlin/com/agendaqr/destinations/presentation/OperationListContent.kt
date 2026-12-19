package com.agendaqr.destinations.presentation

import io.github.composefluent.icons.Icons

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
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
import io.github.composefluent.component.CheckBox
import io.github.composefluent.component.FluentDialog
import io.github.composefluent.component.Icon
import io.github.composefluent.component.InfoBar
import io.github.composefluent.component.ListItem
import io.github.composefluent.component.ListItemSelectionType
import io.github.composefluent.component.LiteFilter
import io.github.composefluent.component.PillButton
import io.github.composefluent.component.ProgressRing
import io.github.composefluent.component.Text
import io.github.composefluent.icons.regular.Search
import io.github.composefluent.icons.regular.Search
import io.github.composefluent.icons.regular.ArrowTrendingDown
import io.github.composefluent.icons.regular.ArrowUpload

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
    var typeFilter by rememberSaveable { mutableStateOf(AppStrings.Todas) }
    val filtered = when (typeFilter) {
        AppStrings.Pago -> operations.filter { it.type == OperationType.PAGO }
        AppStrings.Cobro -> operations.filter { it.type == OperationType.COBRO }
        else -> operations
    }
    val paged = filtered.take(visibleCount)

    Column(modifier = Modifier.fillMaxSize()) {
        // —— Encabezado + búsqueda ——
        ScreenHeader(
            title = AppStrings.Operaciones,
            leadIn = AppStrings.registerFirstPaymentHint,
            onBack = null,
        )

        state.error?.let { err ->
            InfoBar(
                title = { Text(text = err.dataStatus) },
                message = { Text(text = "") },
                closeAction = { viewModel.onAction(OperationAction.ClearError) },
            )
        }

        io.github.composefluent.component.TextField(
            placeholder = { Text(text = AppStrings.BuscarOperaciones) },
            value = state.query,
            onValueChange = { viewModel.onAction(OperationAction.Search(it)) },
            singleLine = true,
            keyboardOptions = searchKeyboard(),
            keyboardActions = fieldKeyboardActions(),
            leadingIcon = { Icon(imageVector = Icons.Regular.Search, contentDescription = "", modifier = Modifier) },
            modifier = Modifier.fillMaxWidth().heightIn(min = 44.dp),
        )

        // —— Filtro por tipo ——
        LiteFilter(
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
        ) {
            PillButton(
                selected = typeFilter == AppStrings.Todas,
                onSelectedChanged = { selected -> if (selected) typeFilter = AppStrings.Todas },
            ) {
                Text(text = AppStrings.Todas, style = FluentTheme.typography.body)
            }
            PillButton(
                selected = typeFilter == AppStrings.Pago,
                onSelectedChanged = { selected -> if (selected) typeFilter = AppStrings.Pago },
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Regular.ArrowTrendingDown,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(text = AppStrings.Pago, style = FluentTheme.typography.body)
                }
            }
            PillButton(
                selected = typeFilter == AppStrings.Cobro,
                onSelectedChanged = { selected -> if (selected) typeFilter = AppStrings.Cobro },
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Regular.ArrowUpload,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(text = AppStrings.Cobro, style = FluentTheme.typography.body)
                }
            }
        }

        // —— Contenido ——
        if (state.isLoadingOperations) {
            Row(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ProgressRing(modifier = Modifier.size(20.dp))
                Text(text = AppStrings.Cargando, style = FluentTheme.typography.body)
            }
        } else if (filtered.isEmpty()) {
            EmptyState(
                imageVector = Icons.Regular.Search,
                title = AppStrings.AunNoHayOperaciones,
                description = AppStrings.tryAnotherSearchHint,
                primaryAction = { viewModel.onAction(OperationAction.New) },
                primaryLabel = AppStrings.RegistrarOperacion,
                primaryAccent = true,
                modifier = Modifier.weight(1f),
            )
        } else {
            val lazyListState = rememberSaveable(saver = LazyListState.Saver) { LazyListState() }
            var loadMoreRequested by remember { mutableStateOf(false) }

            // Carga progresiva automática al acercarse al final.
            // Mantiene el botón "Cargar más" como alternativa accesible.
            LaunchedEffect(lazyListState) {
                snapshotFlow {
                    lazyListState.layoutInfo.visibleItemsInfo.any { it.index >= filtered.size - 5 }
                }
                .collect { reachingEnd ->
                    if (reachingEnd && !loadMoreRequested && paged.size < filtered.size) {
                        loadMoreRequested = true
                        visibleCount = (visibleCount + 50).coerceAtMost(filtered.size)
                    }
                }
            }
            // Rearma la bandera cuando visibleCount cambie (incluye el botón manual).
            LaunchedEffect(visibleCount) {
                loadMoreRequested = false
            }

            LazyColumn(
                state = lazyListState,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            ) {
                var previousDay: String? = null
                filtered.forEachIndexed { index, operation ->
                    val day = formatDate(operation.occurredAt)
                    if (day != previousDay) {
                        stickyHeader {
                            androidx.compose.foundation.layout.Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(FluentTheme.colors.background.solid.base),
                            ) {
                                SectionHeading(text = day)
                            }
                        }
                        previousDay = day
                    }
                    item {
                        OperationRow(
                            operation = operation,
                            selected = selectedIds.contains(operation.id),
                            onToggle = if (selectionMode) {
                                { selectedIds = if (selectedIds.contains(operation.id)) selectedIds - operation.id else selectedIds + operation.id }
                            } else null,
                            onClick = {
                                if (selectionMode) null else { viewModel.onAction(OperationAction.Open(operation.id)) }
                            },
                        )
                    }
                }
                if (paged.size < filtered.size) {
                    item {
                        Button(
                            onClick = { visibleCount = (visibleCount + 50).coerceAtMost(filtered.size) },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(text = AppStrings.CargarMas)
                        }
                    }
                }
            }
        }
    }

    // —— Diálogos (selección/eliminación) ——
    operationToDelete?.let { op ->
        FluentDialog(
            visible = true,
            content = {
                Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text = AppStrings.EliminarOperacion)
                    Text(text = operationTitle(op), style = FluentTheme.typography.bodyStrong)
                    Text(text = AppStrings.irreversibleActionWarning, style = FluentTheme.typography.caption, color = FluentTheme.colors.text.text.secondary)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        Button(onClick = { operationToDelete = null }) { Text(text = AppStrings.Cancelar) }
                        Button(onClick = { operationToDelete = null; viewModel.onAction(OperationAction.Delete(op.id)) }) {
                            Text(text = AppStrings.Eliminar)
                        }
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
                Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text = AppStrings.EliminarOperacion)
                    Text(text = "${selectedIds.size} $plural", style = FluentTheme.typography.bodyStrong)
                    Text(text = AppStrings.irreversibleActionWarning, style = FluentTheme.typography.caption, color = FluentTheme.colors.text.text.secondary)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        Button(onClick = { confirmarEliminarLote = false }) { Text(text = AppStrings.Cancelar) }
                        Button(onClick = {
                            selectedIds.toList().forEach { id -> viewModel.onAction(OperationAction.Delete(id)) }
                            selectedIds = emptySet()
                            confirmarEliminarLote = false
                        }) { Text(text = AppStrings.Eliminar) }
                    }
                }
            },
        )
    }
}

/** Fila compacta de operación: tipo, importe (prioridad), moneda, fecha, persona/destino. */
@Composable
private fun OperationRow(
    operation: Operation,
    selected: Boolean,
    onToggle: (() -> Unit)? = null,
    onClick: (() -> Unit)? = null,
) {
    val amountText = operationAmountText(operation)
    val amountColor = if (operation.type == OperationType.COBRO) {
        FluentTheme.colors.system.success
    } else {
        FluentTheme.colors.system.critical
    }
    val subtitle = listOfNotNull(operation.currency, formatDate(operation.occurredAt)).joinToString(" · ")
        .let { s -> operation.personOrEntity?.takeIf { it.isNotBlank() }?.let { "$s · $it" } ?: s }

    val content = @Composable {
        Column {
            Text(text = operationTitle(operation), style = FluentTheme.typography.bodyStrong)
            Text(
                text = subtitle,
                style = FluentTheme.typography.caption,
                color = FluentTheme.colors.text.text.secondary,
            )
        }
    }

    val toggle = onToggle

    if (toggle != null) {
        // Modo selección: ítem verificable con marca de selección (check).
        ListItem(
            selected = selected,
            onSelectedChanged = { _ -> toggle!!() },
            selectionType = ListItemSelectionType.Check,
            text = content,
            icon = {
                Icon(
                    imageVector = operationTypeIcon(operation.type),
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
            },
            trailing = {
                Text(
                    text = amountText ?: AppStrings.SinMontoCorto,
                    color = amountColor,
                    style = FluentTheme.typography.bodyStrong,
                    textAlign = TextAlign.End,
                )
            },
            modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        )
    } else {
        val open = onClick!!
        ListItem(
            onClick = open,
            text = content,
            icon = {
                Icon(
                    imageVector = operationTypeIcon(operation.type),
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
            },
            trailing = {
                Text(
                    text = amountText ?: AppStrings.SinMontoCorto,
                    color = amountColor,
                    style = FluentTheme.typography.bodyStrong,
                    textAlign = TextAlign.End,
                )
            },
            modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        )
    }
}
