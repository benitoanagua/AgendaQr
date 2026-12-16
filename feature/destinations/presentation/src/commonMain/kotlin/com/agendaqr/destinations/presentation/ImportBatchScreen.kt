package com.agendaqr.destinations.presentation
import io.github.composefluent.icons.Icons

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.agendaqr.destinations.domain.ImportBatch
import com.agendaqr.destinations.presentation.ImportBatchUiState
import io.github.composefluent.FluentTheme
import io.github.composefluent.component.Button
import io.github.composefluent.component.FluentDialog
import io.github.composefluent.component.Icon
import io.github.composefluent.component.ProgressBar
import io.github.composefluent.component.Text
import io.github.composefluent.icons.regular.QrCode

data class ExistingImportPreview(
    val qrAsset: com.agendaqr.destinations.domain.QrAsset? = null,
    val comprobanteBytes: ByteArray? = null,
    val comprobanteMimeType: String? = null,
)

@Composable
fun ImportBatchScreen(
    state: ImportBatchUiState,
    onAction: (ImportBatchAction) -> Unit,
    existing: ExistingImportPreview? = null,
    appHosts: AppHosts? = null,
) {
    var savedEvent by remember { mutableStateOf<Any?>(null) }
    var wasSaving by remember { mutableStateOf(false) }
    LaunchedEffect(state) {
        val savingNow = state is ImportBatchUiState.Saving
        if (wasSaving && state is ImportBatchUiState.Saved) {
            savedEvent = Any()
        }
        wasSaving = state is ImportBatchUiState.Saving || state is ImportBatchUiState.Saved
    }
    val currentBatch = when (state) {
        is ImportBatchUiState.Result -> state.batch
        is ImportBatchUiState.Review -> state.batch
        is ImportBatchUiState.Saving -> state.batch
        is ImportBatchUiState.Saved -> state.batch
        is ImportBatchUiState.Error -> state.batch
        else -> null
    }
    val onBack: (() -> Unit)? = if (state is ImportBatchUiState.Saving) {
        null
    } else {
        { onAction(ImportBatchAction.Back) }
    }

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        // —— Encabezado ——
        androidx.compose.foundation.layout.Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            onBack?.let { BackButton(AppStrings.Volver, it) }
            Text(
                text = AppStrings.ResultadoDeImportacion,
                style = FluentTheme.typography.title,
                modifier = Modifier.semantics { heading() },
            )
        }

        when (state) {
            ImportBatchUiState.Idle -> {
                Text(text = AppStrings.TraeVariosElementosAAgenda, style = FluentTheme.typography.body, modifier = Modifier.padding(top = 8.dp))
                ImportBatchPickerButton(label = AppStrings.ElegirImagenes)
            }
            is ImportBatchUiState.Result -> BatchResultContent(state.batch, onAction, isSaving = false)
            is ImportBatchUiState.Review -> BatchReviewContent(state.batch, onAction, isSaving = false)
            is ImportBatchUiState.Saving -> BatchResultContent(state.batch, onAction, isSaving = true)
            is ImportBatchUiState.Saved -> {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite },
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(text = AppStrings.GuardadoOk, style = FluentTheme.typography.title)
                        Text(text = AppStrings.batchSavedKeepReviewNotice, style = FluentTheme.typography.body, color = FluentTheme.colors.text.text.secondary)
                    }
                    if (state.batch.pendingItems().isNotEmpty()) {
                        Button(
                            onClick = { onAction(ImportBatchAction.ReviewPending) },
                            modifier = Modifier.fillMaxWidth().heightIn(min = 44.dp),
                        ) {
                            Text(text = reviewPendingLabel(state.batch))
                        }
                    }
                    Button(onClick = {}) {
                        Text(text = AppStrings.Cerrar)
                    }
                }
            }
            is ImportBatchUiState.Error -> {
                Row(
                    modifier = Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(imageVector = Icons.Regular.QrCode, contentDescription = "", modifier = Modifier.size(40.dp))
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(text = state.error.what, style = FluentTheme.typography.subtitle, modifier = Modifier.semantics { heading() })
                        if (state.error.dataStatus.isNotBlank()) {
                            Text(text = state.error.dataStatus, style = FluentTheme.typography.body)
                        }
                    }
                }
                state.batch?.let { BatchResultContent(it, onAction, isSaving = false) }
            }
        }

        if (currentBatch?.canSaveRecognized() == true) {
            Button(
                onClick = { onAction(ImportBatchAction.SaveRecognized) },
                disabled = state is ImportBatchUiState.Saving,
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp).heightIn(min = 48.dp).primaryButtonSemantics(),
            ) {
                Text(text = if (state is ImportBatchUiState.Error) AppStrings.reintentarGuardado else AppStrings.GuardarReconocidos)
            }
        }
    }

    existing?.let { preview ->
        FluentDialog(
            visible = true,
            content = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    when {
                        preview.qrAsset != null -> {
                            QrAssetPreview(qr = preview.qrAsset ?: com.agendaqr.destinations.domain.QrAsset(encoded = ""), size = 140.dp)
                        }
                        preview.comprobanteBytes != null -> {
                            ComprobantePreview(preview.comprobanteBytes, preview.comprobanteMimeType)
                        }
                        else -> Text(text = AppStrings.NoPudimosMostrarElElemento)
                    }
                }
            },
        )
    }
}
