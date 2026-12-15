package com.agendaqr.destinations.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import com.agendaqr.destinations.domain.ImportBatch
import io.github.composefluent.component.Button
import io.github.composefluent.component.Text

@Composable
actual fun ImportBatchPickerButton(label: String) {
    Button(onClick = { IosQrImportController.openForBatch() }) {
        Text(text = label)
    }
}

@Composable
actual fun ImportBatchControls(onBatch: (ImportBatch) -> Unit) {
    LaunchedEffect(Unit) {
        IosQrImportController.collectBatches { candidates ->
            onBatch(ImportBatch(candidates))
        }
    }
}
