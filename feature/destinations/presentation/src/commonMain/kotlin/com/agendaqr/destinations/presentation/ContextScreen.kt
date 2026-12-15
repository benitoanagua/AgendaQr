package com.agendaqr.destinations.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.agendaqr.destinations.domain.OperationType
import com.agendaqr.destinations.domain.resolveContextIconKey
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
import io.github.composefluent.icons.regular.QrCode
import io.github.composefluent.icons.regular.SearchSquare
import io.github.composefluent.icons.regular.Star

@Composable
@Composable
fun ContextsScreen(
    state: ContextsUiState,
    onAction: (ContextAction) -> Unit,
    onBack: () -> Unit,
    appHosts: AppHosts? = null,
    onOpenDestination: (String) -> Unit = {},
    onOpenOperation: (String) -> Unit = {},
    onOpenComprobante: (String) -> Unit = {},
    onOpenOperations: () -> Unit = {},
) {
    var showCreateDialog by remember { mutableStateOf(false) }
    when (state.route) {
        ContextRoute.List -> ContextList(
            state = state,
            onAction = onAction,
            onBack = onBack,
            onCreateContext = { showCreateDialog = true },
        )
        is ContextRoute.Detail -> ContextDetail(
            state = state,
            appHosts = appHosts,
            onAction = onAction,
            onOpenDestination = onOpenDestination,
            onOpenOperation = onOpenOperation,
            onOpenComprobante = onOpenComprobante,
            onOpenOperations = onOpenOperations,
        )
    }
    if (showCreateDialog) {
        ContextCreationDialog(
            onConfirmCreate = { name, note, iconKey ->
                onAction(ContextAction.Create(name, note, iconKey))
                showCreateDialog = false
            },
            onDismiss = { showCreateDialog = false },
        )
    }
}

private const val RECENT_ACTIVITIES_SHOWN = 5

@Composable
private fun ContextList(
    state: ContextsUiState,
    onAction: (ContextAction) -> Unit,
    onBack: () -> Unit,
    onCreateContext: () -> Unit = {},
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        state.error?.let { err ->
            InfoBar(
                title = { Text(text = err.dataStatus) },
                message = { Text(text = "") },
                closeAction = { onAction(ContextAction.ClearError) },
            )
        }
        when {
            state.isLoading -> ProgressRing(modifier = Modifier.size(24.dp))
            state.contexts.isEmpty() -> {
                Column(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Icon(imageVector = SearchSquare, contentDescription = null)
                    Text(text = AppStrings.SinContextos)
                    Button(onClick = onCreateContext) {
                        Text(text = AppStrings.CrearContexto)
                    }
                }
            }
            else -> {
                Column(modifier = Modifier.fillMaxWidth()) {
                    state.contexts.forEachIndexed { index, context ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(imageVector = SearchSquare, contentDescription = null)
                            Text(
                                text = context.name,
                                modifier = Modifier.weight(1f),
                            )
                            context.note?.takeIf { it.isNotBlank() }?.let {
                                Text(text = it)
                            }
                        }
                    }
                }
            }
        }
        Button(onClick = onCreateContext) {
            Text(text = AppStrings.CrearContexto)
        }
    }
}

@Composable
private fun ContextDetail(
    state: ContextsUiState,
    appHosts: AppHosts? = null,
    onAction: (ContextAction) -> Unit,
    onOpenDestination: (String) -> Unit,
    onOpenOperation: (String) -> Unit,
    onOpenComprobante: (String) -> Unit,
    onOpenOperations: () -> Unit,
) {
    val contents = state.contents
    Column(modifier = Modifier.fillMaxWidth()) {
        state.error?.let { err ->
            InfoBar(
                title = { Text(text = err.dataStatus) },
                message = { Text(text = "") },
                closeAction = { onAction(ContextAction.ClearError) },
            )
        }
        contents?.let { data ->
            val contextAccent = FluentTheme.colors.fillAccent.default
            data.context.note?.takeIf { it.isNotBlank() }?.let {
                Text(text = it)
            }
            var pivotSection by remember { mutableStateOf(0) }
            SegmentedControl(
                modifier = Modifier.fillMaxWidth(),
                content = {
                    SegmentedButton(
                        checked = pivotSection == 0,
                        onCheckedChanged = { pivotSection = 0 },
                        text = { Text(text = AppStrings.Qr) },
                    )
                    SegmentedButton(
                        checked = pivotSection == 1,
                        onCheckedChanged = { pivotSection = 1 },
                        text = { Text(text = AppStrings.Operaciones) },
                    )
                    SegmentedButton(
                        checked = pivotSection == 2,
                        onCheckedChanged = { pivotSection = 2 },
                        text = { Text(text = AppStrings.Comprobantes) },
                    )
                },
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                when (pivotSection) {
                    0 -> {
                        if (data.destinations.isEmpty()) {
                            Column(
                                modifier = Modifier.weight(1f).fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                            ) {
                                Icon(imageVector = QrCode, contentDescription = null)
                                Text(text = AppStrings.AunNoHayDestinos)
                            }
                        } else {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                data.destinations.forEachIndexed { index, destination ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = destination.name.ifBlank { AppStrings.QrSinNombre },
                                            modifier = Modifier.weight(1f),
                                        )
                                    }
                                }
                            }
                        }
                    }
                    1 -> {
                        if (data.operations.isEmpty()) {
                            Column(
                                modifier = Modifier.weight(1f).fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                            ) {
                                Icon(imageVector = SearchSquare, contentDescription = null)
                                Text(text = AppStrings.AunNoHayOperaciones)
                            }
                        } else {
                            val shownOperations = data.operations.take(RECENT_ACTIVITIES_SHOWN)
                            Column(modifier = Modifier.fillMaxWidth()) {
                                shownOperations.forEachIndexed { index, operation ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = listOfNotNull(
                                                when (operation.type) {
                                                    OperationType.PAGO -> AppStrings.Pago
                                                    OperationType.COBRO -> AppStrings.Cobro
                                                },
                                                operation.amount,
                                                operation.currency,
                                                operation.personOrEntity,
                                            ).joinToString(" · "),
                                            modifier = Modifier.weight(1f),
                                        )
                                        Text(text = formatDate(operation.occurredAt))
                                    }
                                }
                            }
                            if (data.operations.size > RECENT_ACTIVITIES_SHOWN) {
                                Button(onClick = onOpenOperations) {
                                    Text(text = AppStrings.VerMas)
                                }
                            }
                        }
                    }
                    else -> {
                        if (data.comprobantes.isEmpty()) {
                            Column(
                                modifier = Modifier.weight(1f).fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                            ) {
                                Icon(imageVector = SearchSquare, contentDescription = null)
                                Text(text = AppStrings.AunNoHayComprobantes)
                            }
                        } else {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                data.comprobantes.forEachIndexed { index, receipt ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = AppStrings.Comprobante2 + receiptProvenanceLabel(receipt.provenance),
                                            modifier = Modifier.weight(1f),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } ?: ProgressRing(modifier = Modifier.size(24.dp))
    }
}

@Composable
private fun AqMetaLine(label: String, value: String, leadingIcon: (() -> Unit)? = null) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        leadingIcon?.invoke()
        Text(text = label)
        Text(text = value, modifier = Modifier.weight(1f, fill = false))
    }
}
