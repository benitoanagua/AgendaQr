package com.agendaqr.destinations.presentation
import io.github.composefluent.icons.Icons

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.agendaqr.destinations.domain.Context
import com.agendaqr.destinations.domain.OperationType
import io.github.composefluent.FluentTheme
import io.github.composefluent.component.AccentButton
import io.github.composefluent.component.Button
import io.github.composefluent.component.FluentDialog
import io.github.composefluent.component.Icon
import io.github.composefluent.component.InfoBar
import io.github.composefluent.component.InfoBarSeverity
import io.github.composefluent.component.ListItem
import io.github.composefluent.component.ProgressRing
import io.github.composefluent.component.SelectorBar
import io.github.composefluent.component.SelectorBarItem
import io.github.composefluent.component.SegmentedControl
import io.github.composefluent.component.SubtleButton
import io.github.composefluent.component.Text
import io.github.composefluent.icons.regular.AttachText
import io.github.composefluent.icons.regular.ChevronRight
import io.github.composefluent.icons.regular.QrCode
import io.github.composefluent.icons.regular.SearchSquare
import io.github.composefluent.icons.regular.StarEdit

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
            onOpenDestination = onOpenDestination,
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

@Composable
private fun ContextList(
    state: ContextsUiState,
    onAction: (ContextAction) -> Unit,
    onBack: () -> Unit,
    onCreateContext: () -> Unit = {},
    onOpenDestination: (String) -> Unit = {},
) {
    Column(modifier = Modifier.fillMaxSize()) {
        ScreenHeader(
            title = AppStrings.Contextos,
            leadIn = AppStrings.LosContextosAgrupanTusQr,
            onBack = onBack,
        )

        state.error?.let { err ->
            InfoBar(
                title = { Text(text = err.what) },
                message = { Text(text = err.dataStatus) },
                severity = InfoBarSeverity.Critical,
                modifier = Modifier.padding(horizontal = 16.dp),
                closeAction = {
                    Button(
                        onClick = { onAction(ContextAction.ClearError) },
                        modifier = Modifier.buttonSemantics(AppStrings.Cerrar, onClick = { onAction(ContextAction.ClearError) }),
                    ) {
                        Text(text = AppStrings.Cerrar)
                    }
                },
            )
        }

        when {
            state.isLoading -> {
                Row(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ProgressRing(modifier = Modifier.size(20.dp))
                    Text(text = AppStrings.CargandoContextos, style = FluentTheme.typography.body)
                }
            }
            state.contexts.isEmpty() -> {
                EmptyState(
                    imageVector = Icons.Regular.SearchSquare,
                    title = AppStrings.SinContextos,
                    primaryAction = onCreateContext,
                    primaryLabel = AppStrings.CrearContexto,
                    modifier = Modifier.weight(1f),
                )
            }
            else -> {
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                ) {
                    itemsIndexed(state.contexts) { index, context ->
                        ContextRow(
                            context = context,
                            showDivider = index < state.contexts.lastIndex,
                            onClick = { onOpenDestination(context.id) },
                        )
                    }
                }
            }
        }
        if (state.contexts.isNotEmpty()) {
            AccentButton(
                onClick = onCreateContext,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 8.dp)
                    .heightIn(min = 48.dp)
                    .buttonSemantics(AppStrings.CrearContexto, onClick = onCreateContext),
            ) {
                Text(text = AppStrings.CrearContexto)
            }
        }
    }
}

/** Fila de contexto: identidad, nombre y descripción. */
@Composable
private fun ContextRow(
    context: Context,
    showDivider: Boolean,
    onClick: () -> Unit,
) {
    ListItem(
        onClick = onClick,
        text = {
            Column {
                Text(text = context.name, style = FluentTheme.typography.bodyStrong)
                context.note?.takeIf { it.isNotBlank() }?.let {
                    Text(text = it, style = FluentTheme.typography.body, color = FluentTheme.colors.text.text.secondary)
                }
            }
        },
        icon = {
            Icon(
                imageVector = Icons.Regular.SearchSquare,
                contentDescription = null,
                modifier = Modifier.size(24.dp),
            )
        },
        trailing = {
            Icon(
                imageVector = Icons.Regular.ChevronRight,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
            )
        },
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .padding(horizontal = 8.dp, vertical = 10.dp)
            .accessibleClickable(label = context.name, onClick = onClick, role = Role.Button),
    )

    if (showDivider) {
        Divider(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp))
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
    var pivotSection by remember(contents?.context?.id) { mutableStateOf(0) }
    Column(modifier = Modifier.fillMaxSize()) {
        ScreenHeader(
            title = contents?.context?.name ?: AppStrings.Contexto,
            leadIn = null,
            onBack = { onAction(ContextAction.Back) },
        )
        state.error?.let { err ->
            InfoBar(
                title = { Text(text = err.what) },
                message = { Text(text = err.dataStatus) },
                severity = InfoBarSeverity.Critical,
                modifier = Modifier.padding(horizontal = 16.dp),
                closeAction = {
                    Button(
                        onClick = { onAction(ContextAction.ClearError) },
                        modifier = Modifier.buttonSemantics(AppStrings.Cerrar, onClick = { onAction(ContextAction.ClearError) }),
                    ) {
                        Text(text = AppStrings.Cerrar)
                    }
                },
            )
        }
        contents?.let { data ->
            data.context.note?.takeIf { it.isNotBlank() }?.let {
                Text(
                    text = it,
                    style = FluentTheme.typography.body,
                    color = FluentTheme.colors.text.text.secondary,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 12.dp),
                )
            }
            SelectorBar(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            ) {
                SelectorBarItem(
                    selected = pivotSection == 0,
                    onSelectedChange = { pivotSection = 0 },
                    text = { Text(text = AppStrings.Qr) },
                    icon = { Icon(imageVector = Icons.Regular.QrCode, contentDescription = null) },
                )
                SelectorBarItem(
                    selected = pivotSection == 1,
                    onSelectedChange = { pivotSection = 1 },
                    text = { Text(text = AppStrings.Operaciones) },
                    icon = { Icon(imageVector = Icons.Regular.SearchSquare, contentDescription = null) },
                )
                SelectorBarItem(
                    selected = pivotSection == 2,
                    onSelectedChange = { pivotSection = 2 },
                    text = { Text(text = AppStrings.Comprobantes) },
                    icon = { Icon(imageVector = Icons.Regular.AttachText, contentDescription = null) },
                )
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            ) {
                when (pivotSection) {
                    0 -> {
                        if (data.destinations.isEmpty()) {
                            EmptyState(imageVector = Icons.Regular.QrCode, title = AppStrings.AunNoHayDestinos)
                        } else {
                            SectionHeading(text = AppStrings.Qr)
                            data.destinations.forEachIndexed { index, destination ->
                                val destLabel = destination.name.ifBlank { AppStrings.SinNombre }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 56.dp)
                                        .clickable(onClick = { onOpenDestination(destination.id) })
                                        .accessibleClickable(
                                            label = destLabel,
                                            onClick = { onOpenDestination(destination.id) },
                                            role = Role.Button,
                                        )
                                        .padding(vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = Icons.Regular.QrCode,
                                        contentDescription = null,
                                        modifier = Modifier.size(24.dp),
                                    )
                                    Column(modifier = Modifier.weight(1f).padding(start = 12.dp)) {
                                        Text(
                                            text = destLabel,
                                            style = FluentTheme.typography.bodyStrong,
                                        )
                                    }
                                }
                                if (index < data.destinations.lastIndex) {
                                    Divider(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp))
                                }
                            }
                        }
                    }
                    1 -> {
                        if (data.operations.isEmpty()) {
                            EmptyState(imageVector = Icons.Regular.SearchSquare, title = AppStrings.AunNoHayOperaciones)
                        } else {
                            SectionHeading(text = AppStrings.Operaciones)
                            data.operations.take(5).forEachIndexed { index, operation ->
                                val opLabel = operationTitle(operation)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 56.dp)
                                        .clickable(onClick = { onOpenOperation(operation.id) })
                                        .accessibleClickable(
                                            label = opLabel,
                                            onClick = { onOpenOperation(operation.id) },
                                            role = Role.Button,
                                        )
                                        .padding(vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = operationTypeIcon(operation.type),
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Column(modifier = Modifier.weight(1f).padding(start = 8.dp)) {
                                        Text(text = operationTitle(operation), style = FluentTheme.typography.body)
                                        Text(
                                            text = formatDate(operation.occurredAt),
                                            style = FluentTheme.typography.caption,
                                            color = FluentTheme.colors.text.text.secondary,
                                        )
                                    }
                                    Text(
                                        text = operationAmountText(operation) ?: AppStrings.SinMontoCorto,
                                        style = FluentTheme.typography.bodyStrong,
                                    )
                                }
                                if (index < 4) {
                                    Divider(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp))
                                }
                            }
                            if (data.operations.size > 5) {
                                Button(
                                    onClick = onOpenOperations,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 8.dp)
                                        .buttonSemantics(AppStrings.VerMas, onClick = onOpenOperations),
                                ) {
                                    Text(text = AppStrings.VerMas)
                                }
                            }
                        }
                    }
                    else -> {
                        if (data.comprobantes.isEmpty()) {
                            EmptyState(imageVector = Icons.Regular.SearchSquare, title = AppStrings.AunNoHayComprobantes)
                        } else {
                            SectionHeading(text = AppStrings.Comprobantes)
                            data.comprobantes.forEachIndexed { index, receipt ->
                                val recLabel = AppStrings.Comprobante2 + receiptProvenanceLabel(receipt.provenance)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 56.dp)
                                        .clickable(onClick = { onOpenComprobante(receipt.id) })
                                        .accessibleClickable(
                                            label = recLabel,
                                            onClick = { onOpenComprobante(receipt.id) },
                                            role = Role.Button,
                                        )
                                        .padding(vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = recLabel,
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                                if (index < data.comprobantes.lastIndex) {
                                    Divider(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp))
                                }
                            }
                        }
                    }
                }
            }
        } ?: Row(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ProgressRing(modifier = Modifier.size(24.dp))
        }
    }
}
