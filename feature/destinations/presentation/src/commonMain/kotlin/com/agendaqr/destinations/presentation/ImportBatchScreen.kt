package com.agendaqr.destinations.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.agendaqr.destinations.domain.ImportBatch
import com.agendaqr.destinations.domain.ImportBatchAction
import com.agendaqr.destinations.domain.ImportBatchUiState
import io.github.composefluent.FluentTheme
import io.github.composefluent.component.Button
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

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(text = AppStrings.ResultadoDeImportacion, style = FluentTheme.typography.title)
        when (state) {
            ImportBatchUiState.Idle -> {
                Text(text = AppStrings.TraeVariosElementosAAgenda)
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
                    Text(text = AppStrings.GuardadoOk)
                    Button(onClick = {}) {
                        Text(text = AppStrings.Cerrar)
                    }
                }
            }
            is ImportBatchUiState.Error -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(text = state.error.what, style = FluentTheme.typography.titleLarge)
                    if (state.error.dataStatus.isNotBlank()) {
                        Text(text = state.error.dataStatus)
                    }
                }
                state.batch?.let { BatchResultContent(it, onAction, isSaving = false) }
            }
        }

        if (currentBatch?.canSaveRecognized() == true) {
            Button(
                onClick = { onAction(ImportBatchAction.SaveRecognized) },
                disabled = state is ImportBatchUiState.Saving,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(text = AppStrings.GuardarReconocidos)
            }
        }
    }

    existing?.let { preview ->
        FluentDialog(
            visible = true,
            content = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    when {
                        preview.qrAsset != null -> {
                            Icon(imageVector = io.github.composefluent.icons.regular.QrCode, contentDescription = null)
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

@Composable
private fun ImportBatchPickerButton(label: String) {
    Button(onClick = {}) {
        Text(text = label)
    }
}
