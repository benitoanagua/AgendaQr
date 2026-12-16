package com.agendaqr.destinations.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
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
import com.agendaqr.destinations.domain.Destination
import com.agendaqr.destinations.domain.Operation
import com.agendaqr.destinations.domain.OperationType
import com.agendaqr.destinations.presentation.operationAmountText
import com.agendaqr.destinations.presentation.operationTitle
import com.agendaqr.destinations.presentation.operationTypeIcon
import io.github.composefluent.FluentTheme
import io.github.composefluent.component.Button
import io.github.composefluent.component.FluentDialog
import io.github.composefluent.component.Icon
import io.github.composefluent.component.Text

private const val RECENT_ACTIVITIES_LIMIT = 3

@Composable
internal fun OperationDetailScreen(
    state: OperationsUiState,
    viewModel: OperationsViewModel,
    appHosts: AppHosts? = null,
    destinationsViewModel: DestinationsViewModel? = null,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Text(text = AppStrings.Operaciones, style = FluentTheme.typography.title)
        Text(text = AppStrings.TipoActividad)
        Button(onClick = { viewModel.onAction(OperationAction.Back) }, modifier = Modifier.fillMaxWidth()) {
            Text(text = AppStrings.Volver)
        }
    }
}
