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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.agendaqr.destinations.domain.QrAsset
import com.agendaqr.destinations.presentation.UserFacingError
import io.github.composefluent.FluentTheme
import io.github.composefluent.component.AccentButton
import io.github.composefluent.component.Button
import io.github.composefluent.component.Icon
import io.github.composefluent.component.SubtleButton
import io.github.composefluent.component.Text
import io.github.composefluent.icons.regular.QrCode

@Composable
fun ImportReviewScreen(
    assets: List<QrAsset>,
    onSaveAll: () -> Unit = {},
    onBack: () -> Unit = {},
    error: UserFacingError? = null,
    onClearError: () -> Unit = {},
    onRetryError: () -> Unit = onSaveAll,
    onInspectContent: (() -> Unit)? = null,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        // —— Encabezado ——
        ScreenHeader(title = AppStrings.RevisarImportacion, onBack = onBack)

        if (error != null) {
            io.github.composefluent.component.InfoBar(
                title = { Text(text = error.what) },
                message = { Text(text = error.dataStatus) },
                severity = io.github.composefluent.component.InfoBarSeverity.Critical,
                modifier = Modifier.padding(horizontal = 16.dp),
                action = {
                    Button(
                        onClick = onRetryError,
                        modifier = Modifier.buttonSemantics(AppStrings.ErrorReintentar, onClick = onRetryError),
                    ) {
                        Text(text = AppStrings.ErrorReintentar)
                    }
                },
                closeAction = {
                    Button(
                        onClick = onClearError,
                        modifier = Modifier.buttonSemantics(AppStrings.Cerrar, onClick = onClearError),
                    ) {
                        Text(text = AppStrings.Cerrar)
                    }
                },
            )
        } else if (assets.isEmpty()) {
            EmptyState(
                imageVector = Icons.Regular.QrCode,
                title = AppStrings.SinElementosParaRevisar,
                modifier = Modifier.weight(1f),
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
                        onInspectContent = onInspectContent,
                    )
                }
            }
        }

        if (error == null && assets.isNotEmpty()) {
            AccentButton(
                onClick = onSaveAll,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 12.dp)
                    .heightIn(min = 48.dp)
                    .buttonSemantics(AppStrings.Guardar, onClick = onSaveAll),
            ) {
                Text(text = AppStrings.Guardar)
            }
        }
    }
}

/** Identificador legible de un activo importado (no el payload técnico). */
private fun importItemLabel(asset: QrAsset): String {
    val content = asset.content?.trim()?.takeIf { it.isNotBlank() }
        ?: return AppStrings.QrSinNombre
    if (content.startsWith("https://", ignoreCase = true) ||
        content.startsWith("http://", ignoreCase = true)
    ) {
        return content.substringAfter("://")
            .substringBefore('/')
            .substringBefore('?')
            .substringBefore('#')
            .take(48)
            .ifBlank { AppStrings.Qr }
    }
    return AppStrings.Qr
}

/** Fila de un elemento de importación a revisar: QR real + resumen legible.
 * El payload técnico nunca se expone como título: se muestra un nombre
 * legible, una etiqueta de tipo y una acción secundaria para inspeccionar.
 */
@Composable
private fun ImportReviewItem(
    asset: QrAsset,
    showDivider: Boolean,
    onInspectContent: (() -> Unit)? = null,
) {
    SurfaceContainer(
        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            QrPreview(
                encodedQr = asset.encoded,
                modifier = Modifier.size(56.dp),
                size = 56.dp,
                unavailableMessage = AppStrings.QrNoSePudoMostrar,
            )
            Column(modifier = Modifier.weight(1f).padding(start = 12.dp)) {
                Text(
                    text = importItemLabel(asset),
                    style = FluentTheme.typography.subtitle,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = AppStrings.Qr,
                        style = FluentTheme.typography.caption,
                        color = FluentTheme.colors.text.text.secondary,
                    )
                    if (asset.content?.isNotBlank() == true && onInspectContent != null) {
                        SubtleButton(
                            onClick = onInspectContent,
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .buttonSemantics(AppStrings.VerContenido, onClick = onInspectContent),
                        ) {
                            Text(
                                text = AppStrings.VerContenido,
                                style = FluentTheme.typography.caption,
                                color = FluentTheme.colors.text.text.secondary,
                            )
                        }
                    }
                }
            }
        }
    }
    if (showDivider) {
        Divider(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp))
    }
}
