package com.agendaqr.destinations.presentation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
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
import com.agendaqr.destinations.domain.Operation
import com.agendaqr.destinations.domain.ToggleFavoriteUseCase
import io.github.composefluent.FluentTheme
import io.github.composefluent.component.Button
import io.github.composefluent.component.ProgressRing
import io.github.composefluent.component.SegmentedControl
import io.github.composefluent.component.SegmentedButton
import io.github.composefluent.component.Text

/**
 * S01 — Inicio y el flujo de destinos completo (S02/S09). Las rutas internas
 * de destinos siguen viviendo en [DestinationsUiState.route] con la
 * transición estándar corta, que respeta el movimiento reducido del sistema.
 */
@Composable
internal fun HomeSurface(
    state: DestinationsUiState,
    contextState: ContextsUiState,
    graph: AuthenticatedSessionGraph,
    onLock: () -> Unit,
    nav: AppBackStack,
    appHosts: AppHosts? = null,
    operations: List<Operation> = emptyList(),
    onCreateCtx: (name: String, note: String?, iconKey: String?) -> Unit = { _, _, _ -> },
    /** Back desde el detalle del QR (S05: puede restaurar la Búsqueda). */
    onDetailBack: () -> Unit = { graph.destinationsViewModel.onAction(DestinationAction.Back) },
) {
    AnimatedContent(
        targetState = state.route,
        transitionSpec = {
            val reverse = destinationNavigationIsBack(initialState, targetState)
            if (reverse) {
                fadeIn(animationSpec = tween(150)) togetherWith fadeOut(animationSpec = tween(150))
            } else {
                fadeIn(animationSpec = tween(150)) togetherWith fadeOut(animationSpec = tween(150))
            }
        },
        label = AppStrings.DestinationRouteTransition,
    ) { route ->
        when (route) {
            DestinationRoute.List -> DestinationsScreen(
                state,
                graph.destinationsViewModel::onAction,
                appHosts = appHosts,
                onOpenSearch = { graph.destinationsViewModel.onAction(DestinationAction.Search(state.query)) },
                onOpenContexts = { nav.push(AppRoute.Contexts) },
                onLock = onLock,
                // Acción rápida / FAB: traer un QR → S02,
                // con cámara y galería dentro del flujo real.
                onScanQr = { graph.destinationsViewModel.onAction(DestinationAction.Edit(null)) },
                // Hub: registrar actividad (S07, sin
                // preasociación) y crear contexto (diálogo existente).
                onRegisterOperation = {
                    graph.operationsViewModel.onAction(OperationAction.New)
                    nav.push(AppRoute.Operations)
                },
                onCreateCtx = onCreateCtx,
            )
            DestinationRoute.Add -> AddDestinationScreen(
                onImport = { assets ->
                    graph.destinationsViewModel.onAction(DestinationAction.ImportAssets(assets))
                },
                onBack = { graph.destinationsViewModel.onAction(DestinationAction.Back) },
            )
            is DestinationRoute.Edit -> {
                val target = route.id?.let(graph.destinationsViewModel::destination)
                if (target == null) {
                    DestinationNotFound(onBack = { graph.destinationsViewModel.onAction(DestinationAction.Back) })
                } else {
                    DestinationEditorScreen(
                        existing = target,
                        contexts = contextState.contexts,
                        appHosts = appHosts,
                        onSave = { updated ->
                            graph.destinationsViewModel.onAction(DestinationAction.Save(updated))
                        },
                        onBack = { graph.destinationsViewModel.onAction(DestinationAction.Back) },
                    )
                }
            }
            is DestinationRoute.Detail -> {
                val destination = graph.destinationsViewModel.destination(route.id)
                if (destination == null) {
                    DestinationNotFound(onBack = { graph.destinationsViewModel.onAction(DestinationAction.Back) })
                } else {
                    val destinationOperations =
                        operations.filter { it.destinationId == destination.id }
                    DestinationDetailScreen(
                        destination = destination,
                        operations = destinationOperations,
                        isFavorite = destination.favorite,
                        onToggleFavorite = null,
                        appHosts = appHosts,
                        onShowQr = { graph.destinationsViewModel.onAction(DestinationAction.ShowQr(destination.id)) },
                        onEdit = { graph.destinationsViewModel.onAction(DestinationAction.Edit(destination.id)) },
                        onDelete = { graph.destinationsViewModel.onAction(DestinationAction.Delete(destination.id)) },
                        onShare = { shareQr(destination.qr) },
                        onBack = onDetailBack,
                        onRegisterOperation = {
                            graph.operationsViewModel.onAction(OperationAction.New)
                            nav.push(AppRoute.Operations)
                        },
                    )
                }
            }
            is DestinationRoute.FullscreenQr -> {
                val destination = graph.destinationsViewModel.destination(route.id)
                if (destination == null || destination.qr.encoded.isBlank()) {
                    DestinationNotFound(onBack = { graph.destinationsViewModel.onAction(DestinationAction.Back) })
                } else {
                    QrFullscreenPattern(
                        destination.qr.encoded,
                        destinationName = destination.name.ifBlank { AppStrings.SinNombre },
                        onBack = {
                            graph.destinationsViewModel.onAction(DestinationAction.Back)
                        },
                    )
                }
            }
            DestinationRoute.ImportReview -> {
                // S09: los assets importados viven en el ViewModel de
                // destinos (DestinationAction.ImportAssets); S12 (lote
                // masivo) es la superficie AppRoute.ImportBatch del host.
                ImportReviewScreen(
                    assets = graph.destinationsViewModel.importedAssets(),
                    onSaveAll = { graph.destinationsViewModel.saveImportedAssets() },
                    onBack = { graph.destinationsViewModel.onAction(DestinationAction.Back) },
                )
            }
        }
    }
}

/** Rutas de destinos: ¿este cambio de ruta es un regreso (transición inversa)? */
internal fun destinationNavigationIsBack(
    from: DestinationRoute,
    to: DestinationRoute,
): Boolean = when {
    from is DestinationRoute.Edit && to is DestinationRoute.List -> true
    from is DestinationRoute.Add && to is DestinationRoute.List -> true
    from is DestinationRoute.ImportReview && to is DestinationRoute.Add -> true
    from is DestinationRoute.Detail && to is DestinationRoute.List -> true
    from is DestinationRoute.FullscreenQr && to is DestinationRoute.Detail -> true
    from is DestinationRoute.ImportReview && to is DestinationRoute.Edit -> true
    else -> false
}
