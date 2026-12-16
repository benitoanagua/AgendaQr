package com.agendaqr.destinations.presentation
import io.github.composefluent.icons.Icons

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.unit.dp
import com.agendaqr.destinations.domain.AgendaSearchResult
import com.agendaqr.destinations.domain.AgendaSearchResultType
import io.github.composefluent.FluentTheme
import io.github.composefluent.component.Button
import io.github.composefluent.component.Icon
import io.github.composefluent.component.InfoBar
import io.github.composefluent.component.Text
import io.github.composefluent.icons.regular.Search

@Composable
fun GlobalSearchScreen(
    state: GlobalSearchUiState,
    appHosts: AppHosts? = null,
    onAction: (GlobalSearchAction) -> Unit,
    onSelect: (AgendaSearchResult) -> Unit,
    autoFocus: Boolean = true,
) {
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(autoFocus) {
        if (autoFocus) {
            focusRequester.requestFocus()
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Header
        Text(text = AppStrings.Buscar, style = FluentTheme.typography.title)
        if (state.query.isNotBlank()) {
            Text(text = "${state.results.size} ${AppStrings.Resultados}")
        }

        // Icons.Regular.Search input
        io.github.composefluent.component.TextField(
            placeholder = { Text(text = AppStrings.BuscarEnAgendaQr) },
            value = state.query,
            onValueChange = { onAction(GlobalSearchAction.QueryChanged(it)) },
            modifier = Modifier.fillMaxWidth().focusRequester(focusRequester),
        )

        if (state.query.isBlank()) {
            Text(text = AppStrings.searchIntroHint)
        } else if (state.results.isEmpty()) {
            Column(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Icon(imageVector = Icons.Regular.Search, contentDescription = null)
                Text(text = AppStrings.NoSeEncontraronResultados)
                Button(onClick = { onAction(GlobalSearchAction.QueryChanged("")) }) {
                    Text(text = AppStrings.LimpiarBusqueda)
                }
            }
        } else {
            val types = state.results.map { it.type }.distinct()
            var selectedFilter by remember { mutableStateOf<AgendaSearchResultType?>(null) }
            val activeFilter = selectedFilter?.takeIf { it in types }
            val visibleResults = if (activeFilter == null) state.results else state.results.filter { it.type == activeFilter }

            if (types.size > 1) {
                val filterTypes: List<AgendaSearchResultType?> = listOf(null) + types
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    filterTypes.forEachIndexed { index, type ->
                        Button(
                            onClick = { selectedFilter = type },
                            modifier = Modifier,
                        ) {
                            Text(text = if (type == null) AppStrings.Todos else typeDisplayName(type))
                        }
                    }
                }
            }

            val groupedResults = visibleResults.groupBy { it.type }
            val orderedTypes = visibleResults.map { it.type }.distinct().sortedBy { it.ordinal }

            Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                orderedTypes.forEach { type ->
                    val typeResults = groupedResults[type] ?: emptyList()
                    Text(text = typeDisplayName(type) + " (${typeResults.size})")
                    typeResults.forEachIndexed { index, result ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                        ) {
                            Icon(imageVector = Icons.Regular.Search, contentDescription = null)
                            Text(text = result.title, modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        state.error?.let { err ->
            InfoBar(
                title = { Text(text = err.dataStatus) },
                message = { Text(text = "") },
                closeAction = { onAction(GlobalSearchAction.ClearError) },
            )
        }
    }
}

private fun typeDisplayName(type: AgendaSearchResultType): String = when (type) {
    AgendaSearchResultType.QR -> AppStrings.TipoQr
    AgendaSearchResultType.ACTIVITY -> AppStrings.TipoActividad
    AgendaSearchResultType.COMPROBANTE -> AppStrings.TipoComprobante
    AgendaSearchResultType.CONTEXT -> AppStrings.TipoContexto
}
