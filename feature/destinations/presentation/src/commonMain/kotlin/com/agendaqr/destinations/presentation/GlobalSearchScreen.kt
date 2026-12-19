package com.agendaqr.destinations.presentation
import io.github.composefluent.icons.Icons

import androidx.compose.foundation.clickable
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.agendaqr.destinations.domain.AgendaSearchResult
import com.agendaqr.destinations.domain.AgendaSearchResultType
import io.github.composefluent.FluentTheme
import io.github.composefluent.component.Button
import io.github.composefluent.component.Icon
import io.github.composefluent.component.InfoBar
import io.github.composefluent.component.InfoBarSeverity
import io.github.composefluent.component.SegmentedControl
import io.github.composefluent.component.Text
import io.github.composefluent.component.TextField
import io.github.composefluent.icons.regular.QrCode
import io.github.composefluent.icons.regular.Search
import io.github.composefluent.icons.regular.SearchSquare
import io.github.composefluent.icons.regular.StarEdit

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

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // —— Encabezado ——
        ScreenHeader(
            title = AppStrings.Buscar,
            onBack = null,
            padded = false,
        )

        // —— Campo de búsqueda prominente ——
        io.github.composefluent.component.TextField(
            placeholder = { Text(text = AppStrings.BuscarEnAgendaQr) },
            value = state.query,
            onValueChange = { onAction(GlobalSearchAction.QueryChanged(it)) },
            singleLine = true,
            keyboardOptions = searchKeyboard(),
            keyboardActions = fieldKeyboardActions(),
            leadingIcon = { Icon(imageVector = Icons.Regular.Search, contentDescription = "") },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .focusRequester(focusRequester)
                .semantics { contentDescription = AppStrings.BuscarEnAgendaQr },
        )

        if (state.query.isBlank()) {
            Text(
                text = AppStrings.searchIntroHint,
                style = FluentTheme.typography.body,
                color = FluentTheme.colors.text.text.secondary,
                modifier = Modifier.padding(top = 8.dp),
            )
        } else if (state.results.isEmpty()) {
            EmptyState(
                imageVector = Icons.Regular.Search,
                title = AppStrings.NoSeEncontraronResultados,
                description = AppStrings.PruebaConOtraPalabraO,
                primaryAction = { onAction(GlobalSearchAction.QueryChanged("")) },
                primaryLabel = AppStrings.LimpiarBusqueda,
                modifier = Modifier.weight(1f),
            )
        } else {
            val types = state.results.map { it.type }.distinct()
            var selectedFilter by remember { mutableStateOf<AgendaSearchResultType?>(null) }
            val activeFilter = selectedFilter?.takeIf { it in types }
            val visibleResults = if (activeFilter == null) state.results else state.results.filter { it.type == activeFilter }

            Text(
                text = "${visibleResults.size} ${AppStrings.Resultados}",
                style = FluentTheme.typography.bodyStrong,
                modifier = Modifier.padding(top = 8.dp, bottom = 4.dp),
            )

            // —— Filtros por tipo ——
            if (types.size > 1) {
                val filterTypes: List<AgendaSearchResultType?> = listOf(null) + types
                SegmentedControl(
                    modifier = Modifier.fillMaxWidth(),
                    content = {
                        filterTypes.forEach { type ->
                            SelectedSegmentButton(
                                checked = selectedFilter == type,
                                onCheckedChanged = { selectedFilter = type },
                                label = if (type == null) AppStrings.Todos else typeDisplayName(type),
                                text = { Text(text = if (type == null) AppStrings.Todos else typeDisplayName(type)) },
                            )
                        }
                    },
                )
            }

            // —— Resultados agrupados por tipo ——
            val groupedResults = visibleResults.groupBy { it.type }
            val orderedTypes = visibleResults.map { it.type }.distinct().sortedBy { it.ordinal }
            Column(
                modifier = Modifier.weight(1f).fillMaxWidth().padding(vertical = 4.dp),
            ) {
                orderedTypes.forEach { type ->
                    val typeResults = groupedResults[type] ?: emptyList()
                    SectionHeading(text = "${typeDisplayName(type)} (${typeResults.size})")
                    typeResults.forEachIndexed { index, result ->
                        SearchResultRow(
                            result = result,
                            showDivider = index < typeResults.lastIndex,
                            onClick = { onSelect(result) },
                        )
                    }
                }
            }
        }

        state.error?.let { err ->
            InfoBar(
                title = { Text(text = err.what) },
                message = { Text(text = err.dataStatus) },
                severity = InfoBarSeverity.Critical,
                modifier = Modifier.padding(horizontal = 16.dp),
                closeAction = {
                    Button(
                        onClick = { onAction(GlobalSearchAction.ClearError) },
                        modifier = Modifier.buttonSemantics(AppStrings.Cerrar, onClick = { onAction(GlobalSearchAction.ClearError) }),
                    ) {
                        Text(text = AppStrings.Cerrar)
                    }
                },
            )
        }
    }
}

@Composable
private fun SearchResultRow(
    result: AgendaSearchResult,
    showDivider: Boolean,
    onClick: () -> Unit,
) {
    val icon = when (result.type) {
        AgendaSearchResultType.QR -> Icons.Regular.QrCode
        AgendaSearchResultType.ACTIVITY -> Icons.Regular.SearchSquare
        AgendaSearchResultType.COMPROBANTE -> Icons.Regular.SearchSquare
        AgendaSearchResultType.CONTEXT -> Icons.Regular.SearchSquare
    }
    val label = result.title.ifBlank { AppStrings.SinNombre }
    val description = result.subtitle?.takeIf { it.isNotBlank() }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp)
            .heightIn(min = 48.dp)
            // Un único nodo accesible clicable por resultado (nombre + subtítulo
            // como descripción), con el clic real en un `clickable` interno.
            .clickable(onClick = onClick)
            .accessibleClickable(
                label = label,
                onClick = onClick,
                description = description,
                role = androidx.compose.ui.semantics.Role.Button,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(24.dp))
        Column(modifier = Modifier.weight(1f).padding(start = 12.dp)) {
            Text(text = result.title, style = FluentTheme.typography.bodyStrong)
            result.subtitle?.let {
                Text(text = it, style = FluentTheme.typography.body, color = FluentTheme.colors.text.text.secondary)
            }
        }
    }
    if (showDivider) {
        Divider(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp))
    }
}

private fun typeDisplayName(type: AgendaSearchResultType): String = when (type) {
    AgendaSearchResultType.QR -> AppStrings.TipoQr
    AgendaSearchResultType.ACTIVITY -> AppStrings.TipoActividad
    AgendaSearchResultType.COMPROBANTE -> AppStrings.TipoComprobante
    AgendaSearchResultType.CONTEXT -> AppStrings.TipoContexto
}
