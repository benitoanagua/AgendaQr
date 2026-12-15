package com.agendaqr.destinations.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import com.agendaqr.destinations.domain.ComprobanteFileStore
import com.agendaqr.destinations.domain.LocalProfileStore
import com.agendaqr.destinations.domain.LocalProtectionStore
import com.agendaqr.destinations.data.LocalJsonStore
import com.agendaqr.destinations.data.createComprobanteFileStore
import com.agendaqr.destinations.data.createImportPayloadStore
import com.agendaqr.destinations.data.createLocalComprobanteRepository
import com.agendaqr.destinations.data.createLocalContextRepository
import com.agendaqr.destinations.data.createLocalDeletedOperationHistoryRepository
import com.agendaqr.destinations.data.createLocalDestinationRepository
import com.agendaqr.destinations.data.createLocalOperationRepository
import com.agendaqr.destinations.data.platformLocalJsonStore
import com.agendaqr.destinations.data.platformLocalProfileStore
import com.agendaqr.destinations.data.platformLocalProtectionStore
import kotlinx.coroutines.cancel
import com.agendaqr.destinations.domain.AssociateComprobanteToOperationUseCase
import com.agendaqr.destinations.domain.ComprobanteRepository
import com.agendaqr.destinations.domain.DeleteComprobanteUseCase
import com.agendaqr.destinations.domain.DeleteDestinationUseCase
import com.agendaqr.destinations.domain.DeleteOperationWithHistoryUseCase
import com.agendaqr.destinations.domain.DestinationRepository
import com.agendaqr.destinations.domain.FindDuplicateComprobantesUseCase
import com.agendaqr.destinations.domain.GetComprobanteUseCase
import com.agendaqr.destinations.domain.GetContextUseCase
import com.agendaqr.destinations.domain.GetDestinationUseCase
import com.agendaqr.destinations.domain.GetOperationUseCase
import com.agendaqr.destinations.domain.ImportPayloadStore
import com.agendaqr.destinations.domain.ObserveContextContentsUseCase
import com.agendaqr.destinations.domain.ObserveContextsUseCase
import com.agendaqr.destinations.domain.ObserveDestinationsUseCase
import com.agendaqr.destinations.domain.ObserveOperationComprobantesUseCase
import com.agendaqr.destinations.domain.ObserveOperationsUseCase
import com.agendaqr.destinations.domain.ObserveUnassociatedComprobantesUseCase
import com.agendaqr.destinations.domain.OperationRepository
import com.agendaqr.destinations.domain.SaveComprobanteUseCase
import com.agendaqr.destinations.domain.SaveDestinationUseCase
import com.agendaqr.destinations.domain.SaveImportBatchUseCase
import com.agendaqr.destinations.domain.SaveOperationUseCase
import com.agendaqr.destinations.domain.SearchAgendaQrUseCase
import com.agendaqr.destinations.domain.SuggestReceiptAssociationUseCase
import com.agendaqr.destinations.domain.ToggleFavoriteUseCase
import com.agendaqr.destinations.domain.UnassociateComprobanteUseCase
import com.agendaqr.destinations.domain.UpdateDestinationUseCase
import com.agendaqr.destinations.domain.UpdateOperationUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

/**
 * Grafo de dependencias de una sesión (modo offline).
 *
 * Construye y retiene TODO lo que depende del usuario: repositorios
 * locales, ViewModels de los cuatro flujos. Sin sincronización, sin
 * Supabase, sin cuenta remota.
 *
 * Reglas:
 * - aislamiento por perfil: cada clave de almacenamiento es profile-scoped
 *   y el grafo se reconstruye al cambiar `profileId`;
 * - modelo local-first: la UI escribe directamente en los repositorios
 *   locales;
 * - el scope se cancela al salir de composición de esta sesión.
 */
@Suppress("LongParameterList", "TooManyFunctions")
class AuthenticatedSessionGraph(
    val sessionScope: CoroutineScope,
    val destinationRepository: DestinationRepository,
    val operationRepository: OperationRepository,
    val contextRepository: com.agendaqr.destinations.domain.ContextRepository,
    val comprobanteRepository: ComprobanteRepository,
    val comprobanteFiles: ComprobanteFileStore,
    val importPayloadStore: ImportPayloadStore,
    val saveImportBatch: SaveImportBatchUseCase,
    val destinationsViewModel: DestinationsViewModel,
    val operationsViewModel: OperationsViewModel,
    val contextsViewModel: ContextsViewModel,
    val globalSearchViewModel: GlobalSearchViewModel,
)

/**
 * Construye el grafo ligado a [profileId] con el mismo ciclo de vida que la
 * sesión: sobrevive a recomposiciones, se reconstruye al cambiar usuario
 * y libera sus recursos al salir de composición.
 */
@Composable
fun rememberAuthenticatedSessionGraph(profileId: String): AuthenticatedSessionGraph {
    val sessionScope = remember(profileId) { CoroutineScope(SupervisorJob() + Dispatchers.Default) }
    DisposableEffect(sessionScope) {
        onDispose { sessionScope.coroutineContext.cancel() }
    }

    val profileStore: LocalProfileStore = platformLocalProfileStore()
    val protectionStore: LocalProtectionStore = platformLocalProtectionStore()
    val jsonStore: LocalJsonStore = remember(profileId) { platformLocalJsonStore() }
    val fileStore: ComprobanteFileStore = remember(profileId) { createComprobanteFileStore() }
    val importPayloadStore = remember(profileId) { com.agendaqr.destinations.data.createImportPayloadStore() }

    val destinationRepository = remember(profileId, jsonStore) {
        createLocalDestinationRepository(jsonStore)
    }
    val operationRepository = remember(profileId, jsonStore) {
        createLocalOperationRepository(jsonStore)
    }
    val contextRepository = remember(profileId, jsonStore) {
        createLocalContextRepository(jsonStore)
    }
    val comprobanteRepository = remember(profileId, protectionStore, jsonStore, fileStore) {
        createLocalComprobanteRepository(jsonStore, fileStore)
    }

    val saveImportBatch = remember(destinationRepository, comprobanteRepository, fileStore, importPayloadStore) {
        SaveImportBatchUseCase(destinationRepository, comprobanteRepository, fileStore, importPayloadStore)
    }

    val historyRepository = remember(profileId, jsonStore) {
        com.agendaqr.destinations.data.createLocalDeletedOperationHistoryRepository(jsonStore)
    }

    val destinationsViewModel = remember(destinationRepository, sessionScope) {
        DestinationsViewModel(
            observe = ObserveDestinationsUseCase(destinationRepository),
            get = GetDestinationUseCase(destinationRepository),
            save = SaveDestinationUseCase(destinationRepository),
            update = UpdateDestinationUseCase(destinationRepository),
            delete = DeleteDestinationUseCase(destinationRepository),
            toggleFavorite = ToggleFavoriteUseCase(destinationRepository),
            scope = sessionScope,
        )
    }

    val operationsViewModel = remember(operationRepository, comprobanteRepository, fileStore, historyRepository, sessionScope) {
        OperationsViewModel(
            observeOperations = ObserveOperationsUseCase(operationRepository),
            observeContexts = ObserveContextsUseCase(contextRepository),
            observeUnassociated = ObserveUnassociatedComprobantesUseCase(comprobanteRepository),
            observeOperationComprobantes = ObserveOperationComprobantesUseCase(comprobanteRepository),
            getOperation = GetOperationUseCase(operationRepository),
            saveOperation = SaveOperationUseCase(operationRepository),
            updateOperation = UpdateOperationUseCase(operationRepository),
            deleteOperation = DeleteOperationWithHistoryUseCase(operationRepository, comprobanteRepository, fileStore, historyRepository),
            associate = AssociateComprobanteToOperationUseCase(operationRepository, comprobanteRepository),
            unassociate = UnassociateComprobanteUseCase(comprobanteRepository),
            saveComprobante = SaveComprobanteUseCase(comprobanteRepository, fileStore),
            findDuplicates = FindDuplicateComprobantesUseCase(comprobanteRepository, fileStore),
            getComprobante = GetComprobanteUseCase(comprobanteRepository),
            suggestReceiptAssociation = SuggestReceiptAssociationUseCase(comprobanteRepository, operationRepository),
            deleteComprobante = DeleteComprobanteUseCase(comprobanteRepository, fileStore),
            comprobanteFiles = fileStore,
            scope = sessionScope,
        )
    }

    val contextsViewModel = remember(contextRepository, destinationRepository, operationRepository, comprobanteRepository, sessionScope) {
        ContextsViewModel(
            observe = ObserveContextsUseCase(contextRepository),
            observeContents = ObserveContextContentsUseCase(
                contextRepository,
                destinationRepository,
                operationRepository,
                comprobanteRepository,
            ),
            get = GetContextUseCase(contextRepository),
            save = com.agendaqr.destinations.domain.SaveContextUseCase(contextRepository),
            scope = sessionScope,
        )
    }

    val globalSearchViewModel = remember(contextRepository, destinationRepository, operationRepository, comprobanteRepository, sessionScope) {
        GlobalSearchViewModel(
            search = SearchAgendaQrUseCase(
                contextRepository,
                destinationRepository,
                operationRepository,
                comprobanteRepository,
            ),
            scope = sessionScope,
        )
    }

    return remember(
        sessionScope,
        destinationRepository,
        operationRepository,
        contextRepository,
        comprobanteRepository,
        fileStore,
        importPayloadStore,
        saveImportBatch,
        destinationsViewModel,
        operationsViewModel,
        contextsViewModel,
        globalSearchViewModel,
    ) {
        AuthenticatedSessionGraph(
            sessionScope = sessionScope,
            destinationRepository = destinationRepository,
            operationRepository = operationRepository,
            contextRepository = contextRepository,
            comprobanteRepository = comprobanteRepository,
            comprobanteFiles = fileStore,
            importPayloadStore = importPayloadStore,
            saveImportBatch = saveImportBatch,
            destinationsViewModel = destinationsViewModel,
            operationsViewModel = operationsViewModel,
            contextsViewModel = contextsViewModel,
            globalSearchViewModel = globalSearchViewModel,
        )
    }
}
