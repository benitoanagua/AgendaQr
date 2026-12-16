package com.agendaqr.destinations.presentation
import io.github.composefluent.icons.Icons

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.agendaqr.destinations.domain.ImportBatch
import com.agendaqr.destinations.domain.ImportCandidate
import com.agendaqr.destinations.domain.ImportKind
import io.github.composefluent.FluentTheme
import io.github.composefluent.component.Button
import io.github.composefluent.component.CheckBox
import io.github.composefluent.component.FluentDialog
import io.github.composefluent.component.Icon
import io.github.composefluent.component.InfoBar
import io.github.composefluent.component.ProgressBar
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
            Text(text = AppStrings.Guardando)
            ProgressBar(progress = fraction)
        }
    }
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        if (batch.uniqueRecognized.isNotEmpty()) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Icon(imageVector = Icons.Regular.CheckmarkCircle, contentDescription = null)
                Text(text = AppStrings.Reconocidos)
                Text(text = batch.uniqueRecognized.size.toString())
            }
        }
        if (batch.duplicates.isNotEmpty()) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Icon(imageVector = Icons.Regular.AlertUrgent, contentDescription = null)
                Text(text = AppStrings.PosiblesDuplicados)
                Text(text = batch.duplicates.size.toString())
            }
        }
        if (batch.unknown.isNotEmpty()) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Icon(imageVector = Icons.Regular.Info, contentDescription = null)
                Text(text = AppStrings.PendientesDeRevision)
                Text(text = batch.unknown.size.toString())
            }
        }
        if (batch.pendingItems().isNotEmpty()) {
            Button(
                onClick = { onAction(ImportBatchAction.ReviewPending) },
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            ) {
                Text(text = reviewPendingLabel(batch))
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
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Button(onClick = { filterIndex = 0 }) { Text(text = AppStrings.Todos) }
                Button(onClick = { filterIndex = 1 }) { Text(text = AppStrings.PosiblesDuplicados) }
                Button(onClick = { filterIndex = 2 }) { Text(text = AppStrings.PendientesDeRevision) }
            }
        }
        Text(text = AppStrings.ElementosQueNecesitanRevision + " (" + filtered.size + ")")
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
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(text = pendingItemName(candidate, index))
            Text(
                text = if (isDuplicate) AppStrings.PosibleDuplicado else AppStrings.PendienteDeRevision,
                modifier = Modifier.semantics { contentDescription = if (isDuplicate) AppStrings.PosibleDuplicado else AppStrings.PendienteDeRevision },
            )
            Text(
                text = if (candidate.displayName?.isNotBlank() == true) {
                    (candidate.extension?.let { AppStrings.ArchivoPrefijo + it + " · " } ?: "") + when (candidate.kind) {
                        ImportKind.QR -> "QR"
                        ImportKind.COMPROBANTE -> "comprobante"
                        ImportKind.DESCONOCIDO -> "sin clasificar"
                    }
                } else {
                    when {
                        isDuplicate -> AppStrings.elementoYaGuardado
                        candidate.kind == ImportKind.DESCONOCIDO -> AppStrings.elementoSinClasificar
                        else -> AppStrings.elementoPendienteRevision
                    }
                },
            )
            if (isDuplicate) {
                Button(
                    onClick = { onAction(ImportBatchAction.ViewExisting(candidate.id)) },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                ) {
                    Text(text = AppStrings.VerExistente)
                }
            } else {
                Button(
                    onClick = { onAction(ImportBatchAction.RetryCandidate(candidate.id)) },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                ) {
                    Text(text = AppStrings.ReintentarClasificacion)
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                if (isDuplicate) {
                    Button(
                        onClick = { onAction(ImportBatchAction.SaveDuplicateAnyway(candidate.id)) },
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Text(text = AppStrings.GuardarDeTodosModos)
                    }
                }
                Button(
                    onClick = {
                        if (isDuplicate) {
                            onAction(ImportBatchAction.DiscardCandidate(candidate.id))
                        } else {
                            showDiscardConfirm = true
                        }
                    },
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(text = AppStrings.Descartar)
                }
            }
        }
    }
    if (showDiscardConfirm) {
        FluentDialog(
            visible = true,
            content = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(text = AppStrings.descartarElementoWarning)
                    Button(onClick = {
                        showDiscardConfirm = false
                        onAction(ImportBatchAction.DiscardCandidate(candidate.id))
                    }) {
                        Text(text = AppStrings.descartarElementoConfirmar)
                    }
                    Button(onClick = { showDiscardConfirm = false }) {
                        Text(text = AppStrings.Cancelar)
                    }
                }
            },
        )
    }
}
