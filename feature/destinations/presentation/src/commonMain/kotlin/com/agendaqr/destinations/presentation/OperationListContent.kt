package com.agendaqr.destinations.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.padding
import com.agendaqr.core.ui.components.AqHairline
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
import com.agendaqr.core.ui.components.AqAlert
import com.agendaqr.core.ui.components.AqAppBarAction
import com.agendaqr.core.ui.components.AqButton
import com.agendaqr.core.ui.components.AqButtonSize
import com.agendaqr.core.ui.components.AqButtonVariant
import com.agendaqr.core.ui.components.AqCheckbox
import com.agendaqr.core.ui.components.AqEditorialHeader
import com.agendaqr.core.ui.components.AqEmptyPlaceholder
import com.agendaqr.core.ui.components.AqIcon
import com.agendaqr.core.ui.components.AqIcons
import com.agendaqr.core.ui.components.AqMenuItem
import com.agendaqr.core.ui.components.AqModal
import com.agendaqr.core.ui.components.AqNavChromeState
import com.agendaqr.core.ui.components.AqNavDestination
import com.agendaqr.core.ui.components.AqScreen
import com.agendaqr.core.ui.components.AqSelectionToolbar
import com.agendaqr.core.ui.components.AqSegmentedControl
import com.agendaqr.core.ui.components.AqSectionTitle
import com.agendaqr.core.ui.components.AqSegmentedOption
import com.agendaqr.core.ui.components.AqSkeletonBlock
import com.agendaqr.core.ui.components.AqSearchInput
import com.agendaqr.core.ui.components.AqText
import com.agendaqr.core.ui.components.AqToastHost
import com.agendaqr.core.ui.components.AqTone
import com.agendaqr.core.ui.components.content
import com.agendaqr.core.ui.theme.AqColor
import com.agendaqr.core.ui.theme.AqMetrics
import com.agendaqr.core.ui.theme.AqSpacing
import com.agendaqr.core.ui.theme.AqSquircles
import com.agendaqr.core.ui.theme.AqType
import com.agendaqr.core.ui.theme.AqWeight
import com.agendaqr.core.ui.theme.LocalAqMonoFontFamily
import com.agendaqr.destinations.data.SyncResource
import com.agendaqr.destinations.domain.*

/**
 * S07 — Lista de operaciones (`OperationRoute.List`).
 * Construido exclusivamente con componentes Moon.
 */
@Composable
internal fun OperationListScreen(
    state: OperationsUiState,
    viewModel: OperationsViewModel,
    navChrome: AqNavChromeState? = null,
    appHosts: AppHosts? = null,
    syncLookup: ElementSyncLookup = ElementSyncLookup.Empty,
) {
    val operations = viewModel.visibleOperations()
    var visibleCount by remember(operations.size) { mutableStateOf(50) }
    var operationToDelete by remember { mutableStateOf<Operation?>(null) }
    var isRefreshing by remember { mutableStateOf(false) }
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
    val toastHost = appHosts?.toastHost

    AqScreen(
        title = "",
        topBar = if (selectionMode) {
            {
                AqSelectionToolbar(
                    closeLabel = AppStrings.CerrarSeleccion,
                    selectAllLabel = if (selectAll) AppStrings.SeleccionarNinguno else AppStrings.SeleccionarTodo,
                    selectedCountLabel = "${selectedIds.size} ${AppStrings.Seleccionados}",
                    selectedCount = selectedIds.size,
                    totalCount = operations.size,
                    selectAllChecked = selectAll,
                    onSelectAll = {
                        selectedIds = if (selectAll) emptySet() else operations.map { it.id }.toSet()
                    },
                    onClose = { selectedIds = emptySet() },
                )
            }
        } else {
            null
        },
        navDestinations = navChrome?.destinations.orEmpty(),
        navSelectedId = navChrome?.selectedId,
        onNavSelect = { name -> navChrome?.onSelect?.invoke(name); Unit },
        statusContent = appHosts?.status,
        bottomAction = if (selectionMode) {
            {
                AqButton(
                    label = AppStrings.EliminarOperacion + " (${selectedIds.size})",
                    onClick = { confirmarEliminarLote = true },
                    enabled = selectedIds.isNotEmpty(),
                    variant = AqButtonVariant.Danger,
                )
            }
        } else {
            null
        },
        toastHost = toastHost?.let { host -> { AqToastHost(host) } },
    ) {
        // §S07: header editorial con título, badge del mes más reciente y
        // overflow de comprobantes sin asociar.
        val monthlyGroups = groupOperationsByMonthAndDay(paged)
        val latestMonth = monthlyGroups.firstOrNull()
        val latestMonthLabel = latestMonth?.monthLabel?.let { monthAbbreviatedLabel(latestMonth.monthKey) }
        val overflowActions = mutableListOf<AqAppBarAction>()
        if (state.unassociated.isNotEmpty()) {
            overflowActions += AqAppBarAction(
                AppStrings.ComprobantesSinAsociar + " (" + state.unassociated.size + ")",
                icon = AqIcons.Inbox,
                onClick = { viewModel.onAction(OperationAction.OpenUnassociated) },
            )
        }
        AqEditorialHeader(
            title = AppStrings.Operaciones,
            badge = latestMonthLabel,
            overflowActions = overflowActions,
            overflowLabel = AppStrings.Mas,
        )
        AqSearchInput(
            label = AppStrings.Buscar,
            value = state.query,
            onValueChange = { viewModel.onAction(OperationAction.Search(it)) },
            placeholder = AppStrings.BuscarOperaciones,
            clearLabel = AppStrings.Limpiar,
            onClear = { viewModel.onAction(OperationAction.Search("")) },
        )
        AqSegmentedControl(
            options = listOf(
                com.agendaqr.core.ui.components.AqSegmentedOption(
                    label = AppStrings.Todas, count = operations.size),
                com.agendaqr.core.ui.components.AqSegmentedOption(
                    label = AppStrings.Pago, icon = AqIcons.Expense, count = pagosCount),
                com.agendaqr.core.ui.components.AqSegmentedOption(
                    label = AppStrings.Cobro, icon = AqIcons.Income,
                    activeTone = AqTone.Success, count = cobrosCount),
            ),
            selectedIndex = typeFilter,
            onSelect = { typeFilter = it },
            modifier = Modifier.fillMaxWidth(),
        )
        if (state.isLoadingOperations) {
            AqSkeletonBlock(lines = 4)
        } else if (filtered.isEmpty()) {
            AqEmptyPlaceholder(
                icon = AqIcons.Register,
                title = AppStrings.AunNoHayOperaciones,
                subtitle = AppStrings.registerFirstPaymentHint,
                actionLabel = AppStrings.RegistrarOperacion,
                onAction = { viewModel.onAction(OperationAction.New) },
                modifier = Modifier.weight(1f),
                fillViewport = true,
            )
        } else {
            // Tarjeta resumen del mes más reciente (sin filtros): balance neto por moneda.
            groupOperationsByMonthAndDay(operations).firstOrNull()?.balanceByCurrency?.let { balances ->
                if (balances.isNotEmpty()) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(AqSpacing.Xs),
                    ) {
                        AqSectionTitle(text = AppStrings.ResumenDelMes)
                        val entries = balances.entries.sortedBy { it.key }.toList()
                        entries.forEachIndexed { index, (currency, balance) ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column {
                                    AqText(
                                        text = currency,
                                        size = AqType.Caption,
                                        color = AqColor.TextSecondary,
                                    )
                                    AqText(
                                        text = when {
                                            currency == "ARS" -> AppStrings.Pago
                                            currency == "USD" -> AppStrings.Cobro
                                            else -> AppStrings.Pago
                                        },
                                        size = AqType.BodySm,
                                        color = AqColor.TextPrimary,
                                    )
                                }
                                AqText(
                                    text = formatBalance(balance),
                                    size = AqType.MonoAmount,
                                    fontWeight = AqWeight.SemiBold,
                                    color = if (balance.startsWith("−")) AqColor.Danger else AqColor.Success,
                                    fontFamily = LocalAqMonoFontFamily.current,
                                )
                            }
                            if (index < entries.lastIndex) {
                                AqHairline()
                            }
                        }
                    }
                }
            }
            // Lista agrupada por mes y día.
            monthlyGroups.forEach { monthlyGroup ->
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(AqSpacing.Sm),
                ) {
                    // Encabezado de mes (solo si hay más de un mes).
                    if (monthlyGroups.size > 1) {
                        AqText(
                            text = monthlyGroup.monthLabel,
                            size = AqType.Label,
                            fontWeight = AqWeight.SemiBold,
                            color = AqColor.TextSecondary,
                            modifier = Modifier.padding(top = AqSpacing.Xs),
                        )
                    }
                    monthlyGroup.days.forEach { dailyGroup ->
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(AqSpacing.Xs),
                        ) {
                            // Encabezado de día: mono, día + mes abreviado.
                            AqText(
                                text = (dailyGroup.dayLabel + " " + monthAbbreviatedLabel(dailyGroup.dayKey)).uppercase(),
                                size = AqType.Mono,
                                fontWeight = AqWeight.Medium,
                                color = AqColor.TextTertiary,
                                fontFamily = LocalAqMonoFontFamily.current,
                                modifier = Modifier.padding(top = AqSpacing.Xs),
                            )
                            dailyGroup.operations.forEachIndexed { index, operation ->
                                val amountText = operationAmountText(operation)
                                val amountColor = if (operation.type == OperationType.COBRO) {
                                    AqColor.Success
                                } else {
                                    AqColor.Danger
                                }
                                val isLast = index == dailyGroup.operations.lastIndex
                                AqMenuItem(
                                    title = operationTitle(operation),
                                    subtitle = operation.concept?.takeIf { it.isNotBlank() },
                                    onClick = {
                                        if (selectionMode) {
                                            selectedIds = if (selectedIds.contains(operation.id)) {
                                                selectedIds - operation.id
                                            } else {
                                                selectedIds + operation.id
                                            }
                                        } else {
                                            viewModel.onAction(OperationAction.Open(operation.id))
                                        }
                                    },
                                    onLongClick = if (selectionMode) null else {
                                        { selectedIds = setOf(operation.id) }
                                    },
                                    onLongClickLabel = AppStrings.SeleccionarOperacion,
                                    leading = {
                                        if (selectionMode) {
                                            AqCheckbox(
                                                label = "",
                                                checked = selectedIds.contains(operation.id),
                                                onCheckedChange = { checked ->
                                                    selectedIds = if (checked) {
                                                        selectedIds + operation.id
                                                    } else {
                                                        selectedIds - operation.id
                                                    }
                                                },
                                            )
                                        } else {
                                            AqIcon(
                                                imageVector = operationTypeIcon(operation.type),
                                                contentDescription = null,
                                                size = AqMetrics.IconSizeCompact,
                                                tint = operationTypeTone(operation.type).content(),
                                            )
                                        }
                                    },
                                    trailing = {
                                        amountText?.let {
                                            AqText(
                                                it,
                                                size = AqType.MonoAmount,
                                                fontWeight = AqWeight.SemiBold,
                                                color = amountColor,
                                                fontFamily = LocalAqMonoFontFamily.current,
                                            )
                                        }
                                    },
                                    meta = {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(AqSpacing.Xs),
                                        ) {
                                            AqIcon(
                                                imageVector = AqIcons.Calendar,
                                                contentDescription = null,
                                                size = AqMetrics.IconSizeCompact,
                                                tint = AqColor.TextTertiary,
                                            )
                                            AqText(
                                                formatDate(operation.occurredAt),
                                                color = AqColor.TextTertiary,
                                                size = AqType.Caption,
                                            )
                                        }
                                    },
                                    selected = selectedIds.contains(operation.id),
                                    showDivider = !isLast,
                                )
                            }
                        }
                    }
                }
            }
            if (paged.size < filtered.size) {
                com.agendaqr.core.ui.components.AqLoadMore(
                    onLoadMore = { visibleCount = (visibleCount + 50).coerceAtMost(filtered.size) },
                    loadMoreLabel = AppStrings.CargarMas,
                    loadingLabel = AppStrings.Cargando,
                    endLabel = AppStrings.NoHayMasElementos,
                )
            }
        }
    }

    operationToDelete?.let { op ->
        AqModal(
            title = AppStrings.EliminarOperacion,
            dismissLabel = AppStrings.Cancelar,
            confirmLabel = AppStrings.Eliminar,
            destructive = true,
            onConfirm = {
                operationToDelete = null
                viewModel.onAction(OperationAction.Delete(op.id))
            },
            onDismissRequest = { operationToDelete = null },
            content = { },
        )
    }

    if (confirmarEliminarLote) {
        val plural = if (selectedIds.size == 1) AppStrings.OperacionSingular else AppStrings.OperacionesPlural
        AqModal(
            title = AppStrings.EliminarOperacion,
            dismissLabel = AppStrings.Cancelar,
            confirmLabel = AppStrings.Eliminar,
            destructive = true,
            onConfirm = {
                selectedIds.toList().forEach { id ->
                    viewModel.onAction(OperationAction.Delete(id))
                }
                selectedIds = emptySet()
                confirmarEliminarLote = false
            },
            onDismissRequest = { confirmarEliminarLote = false },
            content = {
                AqText(
                    text = AppStrings.irreversibleActionWarning + "\n" + selectedIds.size + " " + plural,
                    color = AqColor.TextSecondary,
                )
            },
        )
    }
}
