package com.agendaqr.destinations.presentation
import io.github.composefluent.icons.Icons

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.agendaqr.destinations.domain.Destination
import io.github.composefluent.FluentTheme
import io.github.composefluent.component.Button
import io.github.composefluent.component.CheckBox
import io.github.composefluent.component.FluentDialog
import io.github.composefluent.component.Icon
import io.github.composefluent.component.InfoBar
import io.github.composefluent.component.ProgressRing
import io.github.composefluent.component.SegmentedControl
import io.github.composefluent.component.SegmentedButton
import io.github.composefluent.component.Text
import io.github.composefluent.icons.regular.QrCode
import io.github.composefluent.icons.regular.Search
import io.github.composefluent.icons.regular.Star

@Composable
fun DestinationsScreen(
    state: DestinationsUiState,
    onAction: (DestinationAction) -> Unit,
    appHosts: AppHosts? = null,
    onOpenSearch: () -> Unit = {},
    onOpenContexts: () -> Unit = {},
    onLock: () -> Unit = {},
    onScanQr: () -> Unit = { onAction(DestinationAction.Edit(null)) },
    onRegisterOperation: () -> Unit = {},
    onCreateCtx: (name: String, note: String?, iconKey: String?) -> Unit = { _, _, _ -> },
) {
    var showCreateContext by remember { mutableStateOf(false) }
    var destinationToDelete by remember { mutableStateOf<Destination?>(null) }
    val navDestinations = emptyList<String>()
    val navSelectedId: String? = null
    var selectedIds by rememberSaveable { mutableStateOf(setOf<String>()) }
    var confirmarEliminarLote by remember { mutableStateOf(false) }
    val selectionMode = selectedIds.isNotEmpty()
    var visibleCount by remember(state.visibleDestinations.size) { mutableStateOf(50) }
    val paged = state.visibleDestinations.take(visibleCount)
    val favorites = state.favorites

    Column(modifier = Modifier.fillMaxSize()) {
        // Header
        Text(text = AppStrings.Inicio, style = FluentTheme.typography.title, modifier = Modifier.semantics { heading() })
        if (selectionMode) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(text = "${selectedIds.size} ${AppStrings.Seleccionados}")
                Button(onClick = { selectedIds = emptySet() }) {
                    Text(text = AppStrings.CerrarSeleccion)
                }
            }
        }

        // Error banner
        state.error?.let { error ->
            val (bannerAction, bannerDismiss) = error.bannerActions(
                onRetry = { onAction(DestinationAction.RetryFailed) },
                onClear = { onAction(DestinationAction.ClearError) },
            )
            io.github.composefluent.component.InfoBar(
                title = { Text(text = error.display()) },
                message = { Text(text = "") },
                action = {
                    bannerAction?.let { act ->
                        Button(onClick = act.onClick) { Text(text = act.label) }
                    }
                },
                closeAction = {
                    val dismiss = bannerDismiss
                    if (dismiss != null) {
                        Button(onClick = dismiss.onClick) { Text(text = dismiss.label) }
                    }
                },
            )
        }

        LazyColumn(modifier = Modifier.weight(1f).fillMaxWidth()) {
            // Icons.Regular.Search button
            itemsIndexed(listOf(Unit)) { _, _ ->
                Button(
                    onClick = onOpenSearch,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).primaryButtonSemantics(),
                ) {
                    Text(text = AppStrings.BuscarEnAgendaQr)
                }
            }

            // Quick actions
            itemsIndexed(listOf(Unit)) { _, _ ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Button(onClick = onScanQr, modifier = Modifier.weight(1f).heightIn(min = 48.dp).primaryButtonSemantics()) {
                        Text(text = AppStrings.TraerQr)
                    }
                    Button(onClick = onRegisterOperation, modifier = Modifier.weight(1f).heightIn(min = 48.dp).primaryButtonSemantics()) {
                        Text(text = AppStrings.RegistrarOperacion)
                    }
                    Button(onClick = { showCreateContext = true }, modifier = Modifier.weight(1f).heightIn(min = 48.dp).primaryButtonSemantics()) {
                        Text(text = AppStrings.CrearContexto)
                    }
                }
            }

            // Segmented filter
            itemsIndexed(listOf(Unit)) { _, _ ->
                SegmentedControl(
                    modifier = Modifier.fillMaxWidth(),
                    content = {
                        SelectedSegmentButton(
                            checked = !state.favoriteOnly,
                            onCheckedChanged = { onAction(DestinationAction.SetFavoritesOnly(false)) },
                            text = { Text(text = AppStrings.Todos) },
                        )
                        SelectedSegmentButton(
                            checked = state.favoriteOnly,
                            onCheckedChanged = { onAction(DestinationAction.SetFavoritesOnly(true)) },
                            icon = { Icon(imageVector = Icons.Regular.Star, contentDescription = null) },
                            text = { Text(text = AppStrings.Favoritos) },
                        )
                    },
                )
            }

            // Favorites carousel
            if (state.showsFavoritesCarousel) {
                itemsIndexed(favorites) { _, destination ->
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
                            Text(text = destination.name.ifBlank { AppStrings.SinNombre }, modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            // Destination list
            val showsLowerSection = state.isLoading || state.destinations.isEmpty() || state.favoriteOnly || state.hasOtherDestinations || state.query.isNotBlank()
            if (showsLowerSection) {
                if (state.isLoading) {
                    itemsIndexed(listOf(Unit)) { _, _ ->
                        ProgressRing(modifier = Modifier.size(24.dp))
                    }
                } else if (state.destinations.isEmpty() && state.query.isBlank() && !state.favoriteOnly) {
                    itemsIndexed(listOf(Unit)) { _, _ ->
                        Column(
                            modifier = Modifier.weight(1f).fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Icon(imageVector = Icons.Regular.QrCode, contentDescription = null)
                            Text(text = AppStrings.AunNoHayDestinos)
                            Button(onClick = onScanQr) {
                                Text(text = AppStrings.TraerQr)
                            }
                        }
                    }
                } else if (state.visibleDestinations.isEmpty()) {
                    itemsIndexed(listOf(Unit)) { _, _ ->
                        Column(
                            modifier = Modifier.weight(1f).fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Icon(imageVector = Icons.Regular.QrCode, contentDescription = null)
                            if (state.favoriteOnly && state.query.isBlank()) {
                                Text(text = AppStrings.AunNoHayFavoritos)
                                Text(text = AppStrings.MarcaUnDestinoConEstrella)
                                Button(onClick = { onAction(DestinationAction.SetFavoritesOnly(false)) }) {
                                    Text(text = AppStrings.VerTodos)
                                }
                            } else {
                                Text(text = AppStrings.NoSeEncontraronDestinos)
                                Text(text = AppStrings.PruebaConOtraBusquedaOLimpia)
                                Button(onClick = { onAction(DestinationAction.Search("")) }) {
                                    Text(text = AppStrings.LimpiarBusqueda)
                                }
                            }
                        }
                    }
                } else {
                    item {
                        Text(
                            text = if (state.showsFavoritesCarousel) AppStrings.OtrosDestinos else AppStrings.TodosLosDestinos,
                            style = FluentTheme.typography.title,
                            modifier = Modifier.semantics { heading() },
                        )
                    }
                    itemsIndexed(paged) { index, destination ->
                        DestinationRow(
                            destination = destination,
                            onAction = onAction,
                            showDivider = index < paged.lastIndex,
                            onRequestDelete = { destinationToDelete = it },
                            selected = selectedIds.contains(destination.id),
                            onToggle = if (selectionMode) { { selectedIds = if (selectedIds.contains(destination.id)) selectedIds - destination.id else selectedIds + destination.id } } else null,
                            onLongClick = if (selectionMode) null else { { selectedIds = selectedIds + destination.id } },
                            onLongClickLabel = AppStrings.SeleccionarDestino,
                            swipeEnabled = !selectionMode,
                        )
                    }
                    if (paged.size < state.visibleDestinations.size) {
                        itemsIndexed(listOf(Unit)) { _, _ ->
                            Button(
                                onClick = { visibleCount = (visibleCount + 50).coerceAtMost(state.visibleDestinations.size) },
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(text = AppStrings.CargarMas)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateContext) {
        ContextCreationDialog(
            onConfirmCreate = { name, note, iconKey ->
                showCreateContext = false
                onCreateCtx(name, note, iconKey)
            },
            onDismiss = { showCreateContext = false },
        )
    }

    destinationToDelete?.let { dest ->
        FluentDialog(
            visible = true,
            content = {
                Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(text = dest.name.ifBlank { AppStrings.SinNombre })
                    Text(text = AppStrings.irreversibleActionWarning)
                    Button(onClick = { onAction(DestinationAction.Delete(dest.id)); destinationToDelete = null }) {
                        Text(text = AppStrings.Eliminar)
                    }
                    Button(onClick = { destinationToDelete = null }) {
                        Text(text = AppStrings.Cancelar)
                    }
                }
            },
        )
    }

    if (confirmarEliminarLote) {
        val plural = if (selectedIds.size == 1) AppStrings.DestinoSingular else AppStrings.DestinosPlural
        FluentDialog(
            visible = true,
            content = {
                Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(text = AppStrings.irreversibleActionWarning)
                    selectedIds.map { id -> state.visibleDestinations.firstOrNull { it.id == id }?.name.orEmpty().ifBlank { AppStrings.SinNombre } }.forEach {
                        Text(text = "• $it")
                    }
                    Button(onClick = {
                        selectedIds.toList().forEach { id -> onAction(DestinationAction.Delete(id)) }
                        selectedIds = emptySet()
                        confirmarEliminarLote = false
                    }) {
                        Text(text = AppStrings.Eliminar)
                    }
                    Button(onClick = { confirmarEliminarLote = false }) {
                        Text(text = AppStrings.Cancelar)
                    }
                }
            },
        )
    }
}
