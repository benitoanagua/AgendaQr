package com.agendaqr.destinations.presentation
import io.github.composefluent.icons.Icons

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.agendaqr.destinations.domain.QrAsset
import io.github.composefluent.FluentTheme
import io.github.composefluent.component.Button
import io.github.composefluent.component.Icon
import io.github.composefluent.component.Text
import io.github.composefluent.icons.regular.QrCode
import io.github.composefluent.icons.regular.Search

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
        BackButton(AppStrings.Volver, onBack)
        Text(text = AppStrings.RevisarImportacion, style = FluentTheme.typography.title)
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
            Column(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Icon(imageVector = Icons.Regular.Search, contentDescription = null)
                Text(text = AppStrings.SinElementosParaRevisar)
            }
        } else {
            Text(text = AppStrings.ElementosARevisar + " (" + assets.size + ")")
            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                assets.forEachIndexed { index, asset ->
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)
                            .background(FluentTheme.colors.background.solid.base),
                        contentAlignment = Alignment.Center,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(imageVector = Icons.Regular.QrCode, contentDescription = null)
                            Text(
                                text = asset.content?.takeIf { it.isNotBlank() } ?: AppStrings.QrSinNombre,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
        }
        if (error == null && assets.isNotEmpty()) {
            Button(
                onClick = onSaveAll,
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            ) {
                Text(text = AppStrings.Guardar)
            }
        }
    }
}
