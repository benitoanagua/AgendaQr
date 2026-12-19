package com.agendaqr.destinations.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.combinedClickable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import com.agendaqr.destinations.domain.Destination
import io.github.composefluent.FluentTheme
import io.github.composefluent.component.AccentButton
import io.github.composefluent.component.Button
import io.github.composefluent.component.CheckBox
import io.github.composefluent.component.CommandBar
import io.github.composefluent.component.FluentDialog
import io.github.composefluent.component.Icon
import io.github.composefluent.component.InfoBar
import io.github.composefluent.component.LiteFilter
import io.github.composefluent.component.MenuFlyoutItem
import io.github.composefluent.component.PillButton
import io.github.composefluent.component.ProgressRing
import io.github.composefluent.component.SubtleButton
import io.github.composefluent.component.Text
import io.github.composefluent.icons.Icons
import io.github.composefluent.icons.regular.LockClosed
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
    var selectedIds by rememberSaveable { mutableStateOf(setOf<String>()) }
    var confirmarEliminarLote by remember { mutableStateOf(false) }
    val selectionMode = selectedIds.isNotEmpty()
    val favorites = state.favorites
    val totalCount = state.destinations.size
    val favoriteCount = state.destinations.count { it.favorite }
    val hapticFeedback = LocalHapticFeedback.current

    // Háptica al entrar en modo selección.
    LaunchedEffect(selectionMode) {
        if (selectionMode) {
            hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // —— Cabecera de raíz: título a la izquierda + menú ⋯ (MenuFlyout) ——
        ScreenHeader(
            title = AppStrings.Inicio,
            leadIn = AppStrings.emptyDestinationsHint,
            onBack = null,
            trailing = {
                OverflowMenu(label = "Más opciones") {
                    MenuFlyoutItem(
                        onClick = { isFlyoutVisible = false; onLock() },
                        text = { Text(text = AppStrings.Bloquear) },
                        icon = { Icon(imageVector = Icons.Regular.LockClosed, contentDescription = null) },
                    )
                }
            },
        )

        // —— Banner de error integrado en la composición ——
        state.error?.let { error ->
            val (bannerAction, bannerDismiss) = error.bannerActions(
                onRetry = { onAction(DestinationAction.RetryFailed) },
                onClear = { onAction(DestinationAction.ClearError) },
            )
            io.github.composefluent.component.InfoBar(
                title = { Text(text = error.what) },
                message = { Text(text = error.dataStatus) },
                severity = io.github.composefluent.component.InfoBarSeverity.Critical,
                modifier = Modifier.padding(horizontal = 16.dp),
                action = {
                    bannerAction?.let { act ->
                        Button(
                            onClick = act.onClick,
                            modifier = Modifier.buttonSemantics(act.label, onClick = act.onClick),
                        ) { Text(text = act.label) }
                    }
                },
                closeAction = {
                    val dismiss = bannerDismiss
                    if (dismiss != null) {
                        Button(
                            onClick = dismiss.onClick,
                            modifier = Modifier.buttonSemantics(dismiss.label, onClick = dismiss.onClick),
                        ) { Text(text = dismiss.label) }
                    }
                },
            )
        }

        // —— Retroceso de borrado confirmado (mensaje visible en pantalla) ——
        state.deletedFeedback?.let { feedback ->
            Text(
                text = feedback,
                style = FluentTheme.typography.body,
                color = FluentTheme.colors.text.text.secondary,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            )
        }

        // —— Modo selección: barra de acciones (CommandBar) ——
        if (selectionMode) {
            CommandBar(
                expanded = false,
                onExpandedChanged = {},
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            ) {
                items(3) { index ->
                    when (index) {
                        0 -> {
                            Text(
                                text = "${selectedIds.size} ${AppStrings.Seleccionados}",
                                style = FluentTheme.typography.bodyStrong,
                            )
                        }
                        1 -> {
                            SubtleButton(
                                onClick = { selectedIds = emptySet() },
                                modifier = Modifier.heightIn(min = 48.dp).buttonSemantics(
                                    AppStrings.CerrarSeleccion,
                                    onClick = { selectedIds = emptySet() },
                                ),
                            ) {
                                Text(text = AppStrings.CerrarSeleccion)
                            }
                        }
                        else -> {
                            SubtleButton(
                                onClick = { confirmarEliminarLote = true },
                                modifier = Modifier.heightIn(min = 48.dp).buttonSemantics(
                                    AppStrings.Eliminar,
                                    onClick = { confirmarEliminarLote = true },
                                    enabled = selectedIds.isNotEmpty(),
                                ),
                                disabled = selectedIds.isEmpty(),
                            ) {
                                Text(text = AppStrings.Eliminar)
                            }
                        }
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth().testTag("aq-destinations-list"),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        ) {
            // —— Disparador de búsqueda (S04): icono + texto orientativo ——
            item {
                SubtleButton(
                    onClick = onOpenSearch,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp)
                        .heightIn(min = 48.dp)
                        .buttonSemantics(AppStrings.BuscarEnAgendaQr, onClick = onOpenSearch),
                ) {
                    Row(
                        modifier = Modifier,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(imageVector = Icons.Regular.Search, contentDescription = null)
                        Text(
                            text = AppStrings.BuscarEnAgendaQr,
                            style = FluentTheme.typography.body,
                        )
                    }
                }
            }

            // —— Rejilla de tres acciones equilibradas (sin FAB) ——
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    QuickAction(
                        label = AppStrings.TraerQr,
                        onClick = onScanQr,
                        modifier = Modifier.weight(1f),
                    )
                    QuickAction(
                        label = AppStrings.RegistrarOperacion,
                        onClick = onRegisterOperation,
                        modifier = Modifier.weight(1f),
                    )
                    QuickAction(
                        label = AppStrings.CrearContexto,
                        onClick = { showCreateContext = true },
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            // —— Filtro Todos / Favoritos con LiteFilter ——
            // Las etiquetas se conservan exactas ("Todos" / "Favoritos") por
            // contrato de prueba; el conteo va dentro de la misma píldora.
            item {
                LiteFilter {
                    PillButton(
                        selected = !state.favoriteOnly,
                        onSelectedChanged = { onAction(DestinationAction.SetFavoritesOnly(false)) },
                        modifier = Modifier.buttonSemantics(
                            label = AppStrings.Todos,
                            role = Role.RadioButton,
                            selected = !state.favoriteOnly,
                            onClick = { onAction(DestinationAction.SetFavoritesOnly(false)) },
                        ),
                    ) {
                        Column(modifier = Modifier, horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = AppStrings.Todos,
                                style = FluentTheme.typography.body,
                                maxLines = 1,
                            )
                            Text(
                                text = totalCount.toString(),
                                style = FluentTheme.typography.caption,
                                color = FluentTheme.colors.text.text.secondary,
                                maxLines = 1,
                            )
                        }
                    }
                    PillButton(
                        selected = state.favoriteOnly,
                        onSelectedChanged = { onAction(DestinationAction.SetFavoritesOnly(true)) },
                        modifier = Modifier.buttonSemantics(
                            label = AppStrings.Favoritos,
                            role = Role.RadioButton,
                            selected = state.favoriteOnly,
                            onClick = { onAction(DestinationAction.SetFavoritesOnly(true)) },
                        ),
                    ) {
                        Column(modifier = Modifier, horizontalAlignment = Alignment.CenterHorizontally) {
                            Row(
                                modifier = Modifier,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = AppStrings.Favoritos,
                                    style = FluentTheme.typography.body,
                                    maxLines = 1,
                                )
                                Icon(
                                    imageVector = Icons.Regular.StarEdit,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                            Text(
                                text = favoriteCount.toString(),
                                style = FluentTheme.typography.caption,
                                color = FluentTheme.colors.text.text.secondary,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }

            // —— Favoritos: carrusel horizontal ——
            if (state.showsFavoritesCarousel && favorites.isNotEmpty()) {
                item {
                    SectionHeading(text = AppStrings.Favoritos)
                }
                item {
                    LazyRow(
                        modifier = Modifier.fillMaxWidth().heightIn(min = 120.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        itemsIndexed(favorites) { _, destination ->
                            DestinationFavoriteCard(
                                destination = destination,
                                onClick = { onAction(DestinationAction.Open(destination.id)) },
                                onToggleFavorite = { onAction(DestinationAction.ToggleFavorite(destination)) },
                                isFavorite = destination.favorite,
                                modifier = Modifier.size(220.dp, 120.dp),
                            )
                        }
                    }
                }
            }

            // —— Lista de destinos o estado vacío ——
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
                        // Estado vacío informativo sin repetir la acción principal de importar.
                        EmptyState(
                            imageVector = Icons.Regular.QrCode,
                            title = AppStrings.AunNoHayDestinos,
                            description = AppStrings.emptyDestinationsHint,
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
                    itemsIndexed(state.visibleDestinations.take(50)) { index, destination ->
                        DestinationRow(
                            destination = destination,
                            onAction = onAction,
                            showDivider = index < 49,
                            onRequestDelete = { destinationToDelete = it },
                            selected = selectedIds.contains(destination.id),
                            onToggle = if (selectionMode) { { selectedIds = if (selectedIds.contains(destination.id)) selectedIds - destination.id else selectedIds + destination.id } } else null,
                            onLongClick = if (selectionMode) null else { { selectedIds = selectedIds + destination.id } },
                            onLongClickLabel = AppStrings.SeleccionarDestino,
                            isFavorite = destination.favorite,
                        )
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
                            SubtleButton(
                                onClick = { destinationToDelete = null },
                                modifier = Modifier.buttonSemantics(AppStrings.Cancelar, onClick = { destinationToDelete = null }),
                            ) {
                                Text(text = AppStrings.Cancelar)
                            }
                            Button(
                                onClick = { onAction(DestinationAction.Delete(dest.id)); destinationToDelete = null },
                                modifier = Modifier.buttonSemantics(
                                    AppStrings.Eliminar,
                                    onClick = { onAction(DestinationAction.Delete(dest.id)); destinationToDelete = null },
                                ),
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
                            SubtleButton(
                                onClick = { confirmarEliminarLote = false },
                                modifier = Modifier.buttonSemantics(AppStrings.Cancelar, onClick = { confirmarEliminarLote = false }),
                            ) {
                                Text(text = AppStrings.Cancelar)
                            }
                            Button(
                                onClick = {
                                    selectedIds.toList().forEach { id -> onAction(DestinationAction.Delete(id)) }
                                    /* selectedIds cleared externally */
                                    confirmarEliminarLote = false
                                },
                                modifier = Modifier.buttonSemantics(
                                    AppStrings.Eliminar,
                                    onClick = {
                                        selectedIds.toList().forEach { id -> onAction(DestinationAction.Delete(id)) }
                                        confirmarEliminarLote = false
                                    },
                                ),
                            ) {
                                Text(text = AppStrings.Eliminar)
                            }
                        }
                    }
                },
            )
        }
    }
}

/** Acción rápida: celda de la rejilla de tres; `accent` marca la acción principal. */
@Composable
private fun QuickAction(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accent: Boolean = false,
) {
    val base = modifier.heightIn(min = 56.dp).buttonSemantics(label, onClick = onClick)
    if (accent) {
        AccentButton(onClick = onClick, modifier = base) {
            Text(text = label, style = FluentTheme.typography.body, textAlign = TextAlign.Center, maxLines = 2)
        }
    } else {
        SubtleButton(onClick = onClick, modifier = base) {
            Text(
                text = label,
                style = FluentTheme.typography.body,
                textAlign = TextAlign.Center,
                maxLines = 2,
            )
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
    modifier: Modifier = Modifier,
) {
    SurfaceContainer(
        modifier = modifier
            .combinedClickable(
                onClick = onClick,
                role = androidx.compose.ui.semantics.Role.Button,
            )
            .accessibleClickable(
                label = destination.name.ifBlank { AppStrings.SinNombre },
                onClick = onClick,
                role = androidx.compose.ui.semantics.Role.Button,
                customActions = listOf(
                    androidx.compose.ui.semantics.CustomAccessibilityAction(
                        if (isFavorite) AppStrings.QuitarFavorito else AppStrings.MarcarFavorito,
                    ) { onToggleFavorite(); true },
                ),
            ),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Regular.QrCode,
                contentDescription = null,
                modifier = Modifier.size(28.dp),
            )
            Column(modifier = Modifier.weight(1f).padding(start = 10.dp)) {
                Text(
                    text = destination.name.ifBlank { AppStrings.SinNombre },
                    style = FluentTheme.typography.subtitle,
                    maxLines = 2,
                )
                destinationSubtitle(destination)?.let {
                    Text(text = it, style = FluentTheme.typography.body, color = FluentTheme.colors.text.text.secondary, maxLines = 1)
                }
            }
            FavoriteBadge(isFavorite = isFavorite, onClick = onToggleFavorite)
        }
    }
}