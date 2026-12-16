package com.agendaqr.destinations.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.layout.PaddingValues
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
import io.github.composefluent.component.Text
import io.github.composefluent.icons.Icons
import io.github.composefluent.icons.regular.QrCode
import io.github.composefluent.icons.regular.Search
import io.github.composefluent.icons.regular.StarEdit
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
        // —— Encabezado editorial: identidad y jerarquía ——
        ScreenHeader(
            title = AppStrings.Inicio,
            leadIn = AppStrings.AlmacenamientoLocal,
            onBack = null,
        )

        // —— Banner de error integrado en la composición ——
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

        // —— Modo selección: barra de acciones superior ——
        if (selectionMode) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "${selectedIds.size} ${AppStrings.Seleccionados}",
                    style = FluentTheme.typography.bodyStrong,
                )
                Button(onClick = { selectedIds = emptySet() }) {
                    Text(text = AppStrings.CerrarSeleccion)
                }
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        ) {
            // —— Entrada de búsqueda prominente (abre la búsqueda global) ——
            item {
                Button(
                    onClick = onOpenSearch,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).primaryButtonSemantics(),
                ) {
                    Row(
                        modifier = Modifier,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(imageVector = Icons.Regular.Search, contentDescription = null)
                        Text(text = AppStrings.BuscarEnAgendaQr, style = FluentTheme.typography.body)
                    }
                }
            }

            // —— Acciones rápidas organizadas y compactas ——
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    QuickAction(
                        label = AppStrings.TraerQr,
                        onClick = onScanQr,
                        fraction = 1f / 3f,
                    )
                    QuickAction(
                        label = AppStrings.RegistrarOperacion,
                        onClick = onRegisterOperation,
                        fraction = 1f / 3f,
                    )
                    QuickAction(
                        label = AppStrings.CrearContexto,
                        onClick = { showCreateContext = true },
                        fraction = 1f / 3f,
                    )
                }
            }

            // —— Filtro Todos / Favoritos integrado visualmente ——
            item {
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
                            icon = { Icon(imageVector = Icons.Regular.StarEdit, contentDescription = null) },
                            text = { Text(text = AppStrings.Favoritos) },
                        )
                    },
                )
            }

            // —— Favoritos como contenido destacado ——
            if (state.showsFavoritesCarousel && favorites.isNotEmpty()) {
                item {
                    SectionHeading(text = AppStrings.Favoritos)
                }
                itemsIndexed(favorites) { _, destination ->
                    DestinationFavoriteCard(
                        destination = destination,
                        onClick = { onAction(DestinationAction.Open(destination.id)) },
                        onToggleFavorite = { onAction(DestinationAction.ToggleFavorite(destination)) },
                        isFavorite = destination.favorite,
                    )
                }
            }

            // —— Lista de destinos ——
            val showsLowerSection = state.isLoading || state.destinations.isEmpty() || state.favoriteOnly || state.hasOtherDestinations || state.query.isNotBlank()
            if (showsLowerSection) {
                if (state.isLoading) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            ProgressRing(modifier = Modifier.size(20.dp))
                            Text(text = AppStrings.Cargando, style = FluentTheme.typography.body)
                        }
                    }
                } else if (state.destinations.isEmpty() && state.query.isBlank() && !state.favoriteOnly) {
                    item {
                        EmptyState(
                            imageVector = Icons.Regular.QrCode,
                            title = AppStrings.AunNoHayDestinos,
                            description = AppStrings.emptyDestinationsHint,
                            primaryAction = onScanQr,
                            primaryLabel = AppStrings.TraerQr,
                        )
                    }
                } else if (state.visibleDestinations.isEmpty()) {
                    item {
                        EmptyState(
                            imageVector = Icons.Regular.Search,
                            title = if (state.favoriteOnly && state.query.isBlank()) AppStrings.AunNoHayFavoritos else AppStrings.NoSeEncontraronDestinos,
                            description = if (state.favoriteOnly && state.query.isBlank()) {
                                AppStrings.MarcaUnDestinoConEstrella
                            } else {
                                AppStrings.PruebaConOtraBusquedaOLimpia
                            },
                            primaryAction = if (state.favoriteOnly && state.query.isBlank()) {
                                { onAction(DestinationAction.SetFavoritesOnly(false)) }
                            } else {
                                { onAction(DestinationAction.Search("")) }
                            },
                            primaryLabel = if (state.favoriteOnly && state.query.isBlank()) {
                                AppStrings.VerTodos
                            } else {
                                AppStrings.LimpiarBusqueda
                            },
                        )
                    }
                } else {
                    item {
                        SectionHeading(
                            text = if (state.showsFavoritesCarousel) AppStrings.OtrosDestinos else AppStrings.TodosLosDestinos,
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
                            isFavorite = destination.favorite,
                        )
                    }
                    if (paged.size < state.visibleDestinations.size) {
                        item {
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
                Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text = AppStrings.EliminarDestino)
                    Text(text = dest.name.ifBlank { AppStrings.SinNombre }, style = FluentTheme.typography.bodyStrong)
                    Text(text = AppStrings.irreversibleActionWarning, style = FluentTheme.typography.caption, color = FluentTheme.colors.text.text.secondary)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                    ) {
                        Button(onClick = { destinationToDelete = null }) {
                            Text(text = AppStrings.Cancelar)
                        }
                        Button(
                            onClick = { onAction(DestinationAction.Delete(dest.id)); destinationToDelete = null },
                        ) {
                            Text(text = AppStrings.Eliminar)
                        }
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
                Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text = AppStrings.EliminarDestino)
                    Text(text = "${selectedIds.size} $plural", style = FluentTheme.typography.bodyStrong)
                    Text(text = AppStrings.irreversibleActionWarning, style = FluentTheme.typography.caption, color = FluentTheme.colors.text.text.secondary)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                    ) {
                        Button(onClick = { confirmarEliminarLote = false }) {
                            Text(text = AppStrings.Cancelar)
                        }
                        Button(
                            onClick = {
                                selectedIds.toList().forEach { id -> onAction(DestinationAction.Delete(id)) }
                                selectedIds = emptySet()
                                confirmarEliminarLote = false
                            },
                        ) {
                            Text(text = AppStrings.Eliminar)
                        }
                    }
                }
            },
        )
    }
}

/** Acción rápida compacta: botón de texto directo (clic por etiqueta) distribuido por fracción. */
@Composable
private fun QuickAction(
    label: String,
    onClick: () -> Unit,
    fraction: Float,
) {
    Box(
        modifier = Modifier.fillMaxWidth(fraction),
        contentAlignment = Alignment.Center,
    ) {
        Button(
            onClick = onClick,
            modifier = Modifier.fillMaxWidth().heightIn(min = 44.dp).primaryButtonSemantics(),
        ) {
            Text(text = label, style = FluentTheme.typography.body)
        }
    }
}

/** Tarjeta de favorito destacada en el carrusel de inicio. */
@Composable
private fun DestinationFavoriteCard(
    destination: Destination,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    isFavorite: Boolean,
) {
    SurfaceContainer(
        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = destination.name.ifBlank { AppStrings.SinNombre },
                    style = FluentTheme.typography.title,
                )
                destinationSubtitle(destination)?.let {
                    Text(text = it, style = FluentTheme.typography.body, color = FluentTheme.colors.text.text.secondary)
                }
            }
            FavoriteBadge(isFavorite = isFavorite, onClick = onToggleFavorite)
        }
    }
}
