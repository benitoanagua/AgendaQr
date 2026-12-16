package com.agendaqr.destinations.presentation
import io.github.composefluent.icons.Icons

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.agendaqr.destinations.domain.QrAsset
import com.agendaqr.destinations.presentation.UserFacingError
import io.github.composefluent.FluentTheme
import io.github.composefluent.component.Button
import io.github.composefluent.component.Icon
import io.github.composefluent.component.Text
import io.github.composefluent.icons.regular.QrCode

@Composable
fun ImportReviewScreen(
    assets: List<QrAsset>,
    onSaveAll: () -> Unit = {},
    onBack: () -> Unit = {},
    error: UserFacingError? = null,
    onClearError: () -> Unit = {},
    onRetryError: () -> Unit = {},
) {
    Column(modifier = Modifier.fillMaxSize()) {
        // —— Encabezado ——
        androidx.compose.foundation.layout.Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BackButton(AppStrings.Volver, onBack)
            Text(
                text = AppStrings.RevisarImportacion,
                style = FluentTheme.typography.title,
                modifier = Modifier.semantics { heading() },
            )
        }

        if (error != null) {
            io.github.composefluent.component.InfoBar(
                title = { Text(text = error.display()) },
                message = { Text(text = "") },
                action = {
                    Button(onClick = onSaveAll) { Text(text = AppStrings.ErrorReintentar) }
                },
                closeAction = {
                    Button(onClick = onClearError) { Text(text = AppStrings.Cerrar) }
                },
            )
        } else if (assets.isEmpty()) {
            EmptyState(
                imageVector = Icons.Regular.QrCode,
                title = AppStrings.SinElementosParaRevisar,
            )
        } else {
            // —— Contador ——
            Text(
                text = "${AppStrings.ElementosARevisar} (${assets.size})",
                style = FluentTheme.typography.bodyStrong,
                modifier = Modifier.padding(top = 8.dp, bottom = 4.dp),
            )

            // —— Lista de elementos ——
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            ) {
                itemsIndexed(assets) { index, asset ->
                    ImportReviewItem(
                        asset = asset,
                        showDivider = index < assets.lastIndex,
                    )
                }
            }
        }

        if (error == null && assets.isNotEmpty()) {
            Button(
                onClick = onSaveAll,
                modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 12.dp).heightIn(min = 48.dp).primaryButtonSemantics(),
            ) {
                Text(text = if (assets.size == 1) AppStrings.UnQrListoParaGuardar else "${assets.size} ${AppStrings.QrListosParaGuardarSufijo}")
            }
        }
    }
}

/** Fila de un elemento de importación a revisar: QR real + contenido. */
@Composable
private fun ImportReviewItem(
    asset: QrAsset,
    showDivider: Boolean,
) {
    SurfaceContainer(
        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            QrAssetPreview(qr = asset, size = 56.dp)
            Column(modifier = Modifier.weight(1f).padding(start = 12.dp)) {
                Text(
                    text = asset.content?.takeIf { it.isNotBlank() } ?: AppStrings.QrSinNombre,
                    style = FluentTheme.typography.title,
                )
                Text(
                    text = AppStrings.Qr,
                    style = FluentTheme.typography.caption,
                    color = FluentTheme.colors.text.text.secondary,
                )
            }
        }
    }
    if (showDivider) {
        androidx.compose.foundation.layout.Spacer(
            modifier = Modifier.fillMaxWidth().height(1.dp).padding(horizontal = 16.dp),
        )
    }
}
