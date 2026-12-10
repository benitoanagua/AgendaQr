package com.agendaqr.destinations.presentation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import com.agendaqr.core.ui.components.AqNavChromeState
import com.agendaqr.core.ui.components.aqReducedSurfaceEnter
import com.agendaqr.destinations.domain.Operation
import com.agendaqr.destinations.domain.ToggleFavoriteUseCase
import com.agendaqr.core.ui.components.aqReducedSurfaceExit
import com.agendaqr.core.ui.components.aqSurfaceEnter
import com.agendaqr.core.ui.components.aqSurfaceExit
import com.agendaqr.core.ui.motion.LocalReducedMotion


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
    navChrome: AqNavChromeState? = null,
    appHosts: AppHosts? = null,
    syncLookup: ElementSyncLookup,
    onRetrySync: () -> Unit,
    operations: List<Operation> = emptyList(),
    onCreateCtx: (name: String, note: String?, iconKey: String?) -> Unit = { _, _, _ -> },
    onSearchOpened: () -> Unit = {},
    /** Back desde el detalle del QR (S05: puede restaurar la Búsqueda). */
    onDetailBack: () -> Unit = { graph.destinationsViewModel.onAction(DestinationAction.Back) },
) {
    val reducedMotion = LocalReducedMotion.current
    AnimatedContent(
        targetState = state.route,
        transitionSpec = {
            val reverse = destinationNavigationIsBack(initialState, targetState)
            if (reducedMotion) {
                // ReducedMotion (§11): sin desplazamiento; la pantalla cambia
                // en el sitio y la comprensión no depende de la animación.
                aqReducedSurfaceEnter() togetherWith aqReducedSurfaceExit()
            } else {
                aqSurfaceEnter(reverse = reverse) togetherWith aqSurfaceExit(reverse = reverse)
            }
        },
        label = AppStrings.DestinationRouteTransition,
    ) { route ->
        when (route) {
            DestinationRoute.List -> DestinationsScreen(
                state,
                graph.destinationsViewModel::onAction,
                navChrome = navChrome,
                appHosts = appHosts,
                onOpenSearch = { onSearchOpened(); nav.push(AppRoute.Search) },
                onOpenContexts = { nav.push(AppRoute.Contexts) },
                onLock = onLock,
                // Cuenta y respaldo (ADR-0016): superficie remota
                // opcional, alcanzada por push sobre el stack raíz.
                onOpenAccount = { nav.push(AppRoute.Account) },
                syncLookup = syncLookup,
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
