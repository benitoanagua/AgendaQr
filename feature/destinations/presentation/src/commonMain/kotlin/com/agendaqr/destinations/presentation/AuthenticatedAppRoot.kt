package com.agendaqr.destinations.presentation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.backhandler.PredictiveBackHandler
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.agendaqr.destinations.domain.AgendaSearchResultType
import io.github.composefluent.FluentTheme
import io.github.composefluent.component.Button
import io.github.composefluent.component.Text
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

@OptIn(ExperimentalComposeUiApi::class)
@Composable
internal fun AuthenticatedAppRoot(
    graph: AuthenticatedSessionGraph,
    appHosts: AppHosts?,
    onLock: () -> Unit,
    nav: AppBackStack,
) {
    val state by graph.destinationsViewModel.state.collectAsStateWithLifecycle()
    val contextState by graph.contextsViewModel.state.collectAsStateWithLifecycle()
    val operationState by graph.operationsViewModel.state.collectAsStateWithLifecycle()
    val globalSearchState by graph.globalSearchViewModel.state.collectAsStateWithLifecycle()
    val importBatchHolder = remember(graph) { ImportBatchStateHolder(graph) }
    val importBatchState by importBatchHolder.state.collectAsStateWithLifecycle()
    val existingPreview by importBatchHolder.existingPreview.collectAsStateWithLifecycle()
    val stack by nav.stack.collectAsStateWithLifecycle()
    val top = stack.lastOrNull() ?: AppRoute.Home
    val scope = rememberCoroutineScope()

    var searchReturnDestinationId by remember { mutableStateOf<String?>(null) }
    var searchAutoFocus by remember { mutableStateOf(true) }

    val navDestinations = listOf(
        NavDestinationItem(AppRoute.Home, AppStrings.Inicio),
        NavDestinationItem(AppRoute.Search, AppStrings.Buscar),
        NavDestinationItem(AppRoute.Operations, AppStrings.Operaciones),
        NavDestinationItem(AppRoute.Contexts, AppStrings.Contextos),
    )

    val needsInnerBack: (AppRoute) -> Boolean = { route ->
        when (route) {
            AppRoute.Home -> state.route != DestinationRoute.List
            AppRoute.Operations -> operationState.route != OperationRoute.List
            AppRoute.Contexts -> contextState.route != ContextRoute.List
            AppRoute.ImportBatch -> importBatchState is ImportBatchUiState.Review
            AppRoute.Search -> false
        }
    }

    fun backFromDestinationDetail() {
        val detailId = when (val route = state.route) {
            is DestinationRoute.Detail -> route.id
            is DestinationRoute.FullscreenQr -> route.id
            else -> null
        }
        graph.destinationsViewModel.onAction(DestinationAction.Back)
        val pending = searchReturnDestinationId
        searchReturnDestinationId = null
        if (pending != null && pending == detailId) nav.push(AppRoute.Search)
    }

    var backProgress by remember { mutableFloatStateOf(0f) }
    PredictiveBackHandler(
        enabled = needsInnerBack(top) || nav.canPop(),
    ) { progress ->
        try {
            progress.collect { event -> backProgress = event.progress }
            backProgress = 0f
            when (val action = systemBackAction(top, needsInnerBack, nav.canPop())) {
                is SystemBackAction.InnerFlow -> when (action.route) {
                    AppRoute.Home -> backFromDestinationDetail()
                    AppRoute.Operations -> graph.operationsViewModel.onAction(OperationAction.Back)
                    AppRoute.Contexts -> graph.contextsViewModel.onAction(ContextAction.Back)
                    AppRoute.ImportBatch -> importBatchHolder.onAction(ImportBatchAction.Back)
                    AppRoute.Search -> Unit
                }
                SystemBackAction.PopSurface -> nav.pop()
                SystemBackAction.SystemExit -> Unit
            }
        } catch (e: CancellationException) {
            backProgress = 0f
        }
    }

    Box(Modifier.fillMaxSize()) {
        AnimatedContent(
            targetState = top,
            transitionSpec = {
                androidx.compose.animation.fadeIn(animationSpec = androidx.compose.animation.core.tween(150))
                    .togetherWith(androidx.compose.animation.fadeOut(animationSpec = androidx.compose.animation.core.tween(150)))
            },
            label = AppStrings.SurfaceRouteTransition,
        ) { route ->
            val predictiveScale = 1f - (backProgress * 0.08f)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        alpha = 1f - (backProgress * 0.5f)
                        scaleX = predictiveScale
                        scaleY = predictiveScale
                    },
            ) {
                when (route) {
                    AppRoute.ImportBatch -> ImportBatchScreen(
                        state = importBatchState,
                        existing = existingPreview,
                        appHosts = appHosts,
                        onAction = importBatchHolder::onAction,
                    )
                    AppRoute.Search -> GlobalSearchScreen(
                        state = globalSearchState,
                        appHosts = appHosts,
                        onAction = graph.globalSearchViewModel::onAction,
                        autoFocus = searchAutoFocus,
                        onSelect = { result ->
                            when (result.type) {
                                AgendaSearchResultType.CONTEXT -> {
                                    result.contextId?.let {
                                        graph.contextsViewModel.onAction(ContextAction.Open(it))
                                    }
                                    nav.push(AppRoute.Contexts)
                                }
                                AgendaSearchResultType.QR -> {
                                    result.destinationId?.let {
                                        graph.destinationsViewModel.onAction(DestinationAction.Open(it))
                                    }
                                    nav.pop()
                                    searchReturnDestinationId = result.destinationId
                                }
                                AgendaSearchResultType.ACTIVITY -> {
                                    result.operationId?.let {
                                        graph.operationsViewModel.onAction(OperationAction.Open(it))
                                        nav.push(AppRoute.Operations)
                                    }
                                }
                                AgendaSearchResultType.COMPROBANTE -> {
                                    graph.operationsViewModel.onAction(OperationAction.OpenComprobante(result.id))
                                    nav.push(AppRoute.Operations)
                                }
                            }
                        },
                    )
                    AppRoute.Contexts -> ContextsScreen(
                        state = contextState,
                        appHosts = appHosts,
                        onAction = graph.contextsViewModel::onAction,
                        onBack = { nav.pop() },
                        onOpenDestination = { id ->
                            graph.destinationsViewModel.onAction(DestinationAction.Open(id))
                            nav.popToRoot()
                        },
                        onOpenOperation = { id ->
                            graph.operationsViewModel.onAction(OperationAction.Open(id))
                            nav.pop()
                            nav.push(AppRoute.Operations)
                        },
                        onOpenComprobante = { id ->
                            graph.operationsViewModel.onAction(OperationAction.OpenComprobante(id))
                            nav.pop()
                            nav.push(AppRoute.Operations)
                        },
                        onOpenOperations = { nav.push(AppRoute.Operations) },
                    )
                    AppRoute.Operations -> OperationsSurface(
                        state = operationState,
                        viewModel = graph.operationsViewModel,
                        appHosts = appHosts,
                        destinationsViewModel = graph.destinationsViewModel,
                        contextState = contextState,
                        onCreateCtx = { name: String, note: String?, iconKey: String? ->
                            graph.contextsViewModel.onAction(ContextAction.Create(name, note, iconKey))
                        },
                    )
                    AppRoute.Home -> HomeSurface(
                        state = state,
                        contextState = contextState,
                        graph = graph,
                        onLock = onLock,
                        nav = nav,
                        appHosts = appHosts,
                        operations = operationState.operations,
                        onDetailBack = ::backFromDestinationDetail,
                    )
                }
                BottomNav(
                    destinations = navDestinations,
                    selectedId = appRouteNameOf(top),
                    onSelect = { name ->
                        val destination = appRouteForName(name) ?: return@BottomNav
                        searchAutoFocus = false
                        nav.popToRoot()
                        if (destination != AppRoute.Home) nav.push(destination)
                    },
                )
            }
        }
    }
}

private data class NavDestinationItem(val route: AppRoute, val label: String)

@Composable
private fun BottomNav(
    destinations: List<NavDestinationItem>,
    selectedId: String,
    onSelect: (String) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        destinations.forEach { item ->
            val selected = appRouteNameOf(item.route) == selectedId
            Button(
                onClick = { onSelect(appRouteNameOf(item.route)) },
                modifier = Modifier.weight(1f),
                contentArrangement = androidx.compose.foundation.layout.Arrangement.Center,
            ) {
                Text(
                    text = item.label,
                    color = if (selected) FluentTheme.colors.text.onAccent.primary else FluentTheme.colors.text.text.secondary,
                )
            }
        }
    }
}

@Composable
private fun OperationsSurface(
    state: OperationsUiState,
    viewModel: OperationsViewModel,
    appHosts: AppHosts?,
    destinationsViewModel: DestinationsViewModel,
    contextState: ContextsUiState,
    onCreateCtx: (name: String, note: String?, iconKey: String?) -> Unit,
) {
    when (val route = state.route) {
        OperationRoute.List -> OperationListScreen(
            state = state,
            viewModel = viewModel,
            appHosts = appHosts,
        )
        OperationRoute.New -> OperationEditorScreen(
            state = state,
            viewModel = viewModel,
            existing = null,
            appHosts = appHosts,
            onCreateCtx = onCreateCtx,
            justCreatedContextId = contextState.justCreatedContextId,
        )
        is OperationRoute.Edit -> OperationEditorScreen(
            state = state,
            viewModel = viewModel,
            existing = state.operations.firstOrNull { it.id == route.id },
            appHosts = appHosts,
            onCreateCtx = onCreateCtx,
            justCreatedContextId = contextState.justCreatedContextId,
        )
        is OperationRoute.Detail -> OperationDetailScreen(
            state = state,
            viewModel = viewModel,
            appHosts = appHosts,
            destinationsViewModel = destinationsViewModel,
        )
        OperationRoute.Unassociated -> UnassociatedScreen(
            state = state,
            viewModel = viewModel,
            appHosts = appHosts,
        )
        OperationRoute.ReceiptReview -> ReceiptReviewScreen(
            state = state,
            viewModel = viewModel,
            appHosts = appHosts,
            onBack = { viewModel.onAction(OperationAction.ClearIncoming) },
        )
        OperationRoute.ReceiptAmbiguity -> ReceiptAmbiguityScreen(
            state = state,
            viewModel = viewModel,
            appHosts = appHosts,
            onBack = { viewModel.onAction(OperationAction.ClearIncoming) },
            candidateOperationIds = state.pendingAmbiguityOperationIds,
        )
    }
}
