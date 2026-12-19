package com.agendaqr.destinations.presentation
import io.github.composefluent.icons.Icons
import io.github.composefluent.icons.regular.Info
import io.github.composefluent.icons.regular.CheckmarkCircle
import io.github.composefluent.icons.regular.AlertUrgent

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.agendaqr.destinations.domain.ImportBatch
import com.agendaqr.destinations.domain.ImportCandidate
import com.agendaqr.destinations.domain.ImportKind
import io.github.composefluent.FluentTheme
import io.github.composefluent.component.Badge
import io.github.composefluent.component.BadgeStatus
import io.github.composefluent.component.Button
import io.github.composefluent.component.FluentDialog
import io.github.composefluent.component.Icon
import io.github.composefluent.component.ProgressBar
import io.github.composefluent.component.SubtleButton
import io.github.composefluent.component.Text
import io.github.composefluent.icons.regular.CheckmarkCircle
import io.github.composefluent.icons.regular.Info
import io.github.composefluent.icons.regular.AlertUrgent

@Composable
internal fun BatchResultContent(
    batch: ImportBatch,
    onAction: (ImportBatchAction) -> Unit,
    isSaving: Boolean,
) {
    if (isSaving) {
        val total = (batch.uniqueRecognized.size + batch.duplicates.size + batch.unknown.size).coerceAtLeast(1)
        val recognized = batch.uniqueRecognized.size
        val fraction = (recognized.toFloat() / total.toFloat()).coerceIn(0f, 1f)
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(text = AppStrings.Guardando, style = FluentTheme.typography.body)
            ProgressBar(progress = fraction)
        }
        return
    }

    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (batch.uniqueRecognized.isNotEmpty()) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(text = AppStrings.Reconocidos, style = FluentTheme.typography.bodyStrong)
                Text(text = batch.uniqueRecognized.size.toString(), style = FluentTheme.typography.body)
            }
        }
        if (batch.duplicates.isNotEmpty()) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Badge(status = BadgeStatus.Attention)
                Text(text = AppStrings.PosiblesDuplicados, style = FluentTheme.typography.body)
                Text(text = batch.duplicates.size.toString(), style = FluentTheme.typography.body)
            }
        }
        if (batch.unknown.isNotEmpty()) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Badge(status = BadgeStatus.Caution)
                Text(text = AppStrings.PendientesDeRevision, style = FluentTheme.typography.body)
                Text(text = batch.unknown.size.toString(), style = FluentTheme.typography.body)
            }
        }
        if (batch.pendingItems().isNotEmpty()) {
            val pendingLabel = reviewPendingLabel(batch)
            Button(
                onClick = { onAction(ImportBatchAction.ReviewPending) },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .buttonSemantics(pendingLabel, onClick = { onAction(ImportBatchAction.ReviewPending) }),
            ) {
                Text(text = pendingLabel)
            }
        }
    }
}

@Composable
internal fun BatchReviewContent(
    batch: ImportBatch,
    onAction: (ImportBatchAction) -> Unit,
    isSaving: Boolean,
) {
    val pending = batch.pendingItems()
    val hasDuplicates = batch.duplicates.isNotEmpty()
    val hasUnknown = batch.unknown.isNotEmpty()
    val showFilter = hasDuplicates || hasUnknown
    var filterIndex by remember(batch) { mutableStateOf(0) }
    val filtered = when {
        !showFilter || filterIndex == 0 -> pending
        filterIndex == 1 -> batch.duplicates
        else -> batch.unknown
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        if (showFilter) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(androidx.compose.foundation.rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                SelectedSegmentButton(
                    checked = filterIndex == 0,
                    onCheckedChanged = { filterIndex = 0 },
                    label = AppStrings.Todos,
                    text = { Text(text = AppStrings.Todos) },
                )
                SelectedSegmentButton(
                    checked = filterIndex == 1,
                    onCheckedChanged = { filterIndex = 1 },
                    label = AppStrings.PosiblesDuplicados,
                    text = { Text(text = AppStrings.PosiblesDuplicados) },
                )
                SelectedSegmentButton(
                    checked = filterIndex == 2,
                    onCheckedChanged = { filterIndex = 2 },
                    label = AppStrings.PendientesDeRevision,
                    text = { Text(text = AppStrings.PendientesDeRevision) },
                )
            }
        }
        Text(
            text = AppStrings.ElementosQueNecesitanRevision + " (" + filtered.size + ")",
            style = FluentTheme.typography.bodyStrong,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 4.dp),
        )
        Column(modifier = Modifier.fillMaxWidth().testTag("list-body")) {
            filtered.forEachIndexed { index, candidate ->
                PendingItemCell(candidate, batch, onAction, isSaving, index, index < filtered.lastIndex)
            }
        }
    }
}

@Composable
internal fun PendingItemCell(
    candidate: ImportCandidate,
    batch: ImportBatch,
    onAction: (ImportBatchAction) -> Unit,
    isSaving: Boolean,
    index: Int = 0,
    showDivider: Boolean = false,
) {
    val isDuplicate = batch.duplicates.any { it.id == candidate.id }
    var showDiscardConfirm by remember(candidate.id) { mutableStateOf(false) }
    Column(modifier = Modifier.fillMaxWidth()) {
        SurfaceContainer(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .semantics {
                    if (isDuplicate) contentDescription = AppStrings.PosibleDuplicado
                },
        ) {
            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(text = pendingItemName(candidate, index), style = FluentTheme.typography.bodyStrong)
                Row(
                    modifier = Modifier,
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Badge(
                        status = if (isDuplicate) BadgeStatus.Attention else BadgeStatus.Caution
                    )
                    Text(
                        text = if (isDuplicate) AppStrings.PosibleDuplicado else AppStrings.PendienteDeRevision,
                        style = FluentTheme.typography.body,
                    )
                }
                Text(
                    text = if (candidate.displayName?.isNotBlank() == true) {
                        (candidate.extension?.let { AppStrings.ArchivoPrefijo + it + " · " } ?: "") + when (candidate.kind) {
                            ImportKind.QR -> "QR"
                            ImportKind.COMPROBANTE -> AppStrings.Comprobante
                            ImportKind.DESCONOCIDO -> AppStrings.elementoSinClasificar
                        }
                    } else {
                        when {
                            isDuplicate -> AppStrings.elementoYaGuardado
                            candidate.kind == ImportKind.DESCONOCIDO -> AppStrings.elementoSinClasificar
                            else -> AppStrings.elementoPendienteRevision
                        }
                    },
                    style = FluentTheme.typography.caption,
                    color = FluentTheme.colors.text.text.secondary,
                )
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    // Acción principal de la celda (ver existente / reintentar).
                    if (isDuplicate) {
                        Button(
                            onClick = { onAction(ImportBatchAction.ViewExisting(candidate.id)) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .buttonSemantics(AppStrings.VerExistente, onClick = { onAction(ImportBatchAction.ViewExisting(candidate.id)) }),
                        ) {
                            Text(text = AppStrings.VerExistente)
                        }
                    } else {
                        Button(
                            onClick = { onAction(ImportBatchAction.RetryCandidate(candidate.id)) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .buttonSemantics(AppStrings.ReintentarClasificacion, onClick = { onAction(ImportBatchAction.RetryCandidate(candidate.id)) }),
                        ) {
                            Text(text = AppStrings.ReintentarClasificacion)
                        }
                    }
                    // «Guardar de todos modos» solo para duplicados (sin clasificar no lo expone).
                    if (isDuplicate) {
                        SubtleButton(
                            onClick = { onAction(ImportBatchAction.SaveDuplicateAnyway(candidate.id)) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .buttonSemantics(AppStrings.GuardarDeTodosModos, onClick = { onAction(ImportBatchAction.SaveDuplicateAnyway(candidate.id)) }),
                        ) {
                            Text(text = AppStrings.GuardarDeTodosModos)
                        }
                    }
                    // Acción de descarte: siempre secundaria, texto.
                    SubtleButton(
                        onClick = { showDiscardConfirm = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .buttonSemantics(AppStrings.Descartar, onClick = { showDiscardConfirm = true }),
                    ) {
                        Text(text = AppStrings.Descartar)
                    }
                }
            }
        }
        if (showDivider) {
            Divider(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp))
        }
    }

    if (showDiscardConfirm) {
        FluentDialog(
            visible = true,
            content = {
                Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text = AppStrings.descartarElementoWarning)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        Button(
                            onClick = { showDiscardConfirm = false },
                            modifier = Modifier.buttonSemantics(AppStrings.Cancelar, onClick = { showDiscardConfirm = false }),
                        ) {
                            Text(text = AppStrings.Cancelar)
                        }
                        Button(
                            onClick = {
                                showDiscardConfirm = false
                                onAction(ImportBatchAction.DiscardCandidate(candidate.id))
                            },
                            modifier = Modifier.buttonSemantics(
                                AppStrings.descartarElementoConfirmar,
                                onClick = {
                                    showDiscardConfirm = false
                                    onAction(ImportBatchAction.DiscardCandidate(candidate.id))
                                },
                            ),
                        ) {
                            Text(text = AppStrings.descartarElementoConfirmar)
                        }
                    }
                }
            },
        )
    }
}
