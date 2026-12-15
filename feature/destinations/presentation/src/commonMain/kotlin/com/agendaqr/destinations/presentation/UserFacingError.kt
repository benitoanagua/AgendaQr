package com.agendaqr.destinations.presentation

import com.agendaqr.core.ui.components.AqBannerAction

/**
 * Error listo para mostrar  — spec congelada §10:
 * "Todo error debe responder: qué ocurrió, qué pasó con los datos y qué
 * puede hacer el usuario."
 *
 * - [what]: qué ocurrió, en español, sin texto técnico.
 * - [dataStatus]: qué pasó con los datos del usuario.
 * - [action]: qué puede hacer (reintentar o cerrar).
 *
 * No existe un ErrorScreen global como destino de navegación (§10): el
 * error vive en la superficie donde ocurrió.
 */
data class UserFacingError(
    val what: String,
    val dataStatus: String,
    val action: ErrorAction,
) {
    /** Texto visible: qué ocurrió y qué pasó con los datos. */
    fun display(): String =
        if (dataStatus.isBlank()) what else what + "\n" + dataStatus
}

/**
 * Acciones de banner derivadas del error, para usar con [AqAlert].
 *
 * - [ErrorAction.Retry]: dos acciones: reintentar ([onRetry]) y descartar
 *   ([onClear]) con [AppStrings.Descartar].
 * - Cualquier otra acción: una sola acción (la etiqueta de [ErrorAction],
 *   [onClear]) y sin descarte, para no duplicar comportamiento.
 */
fun UserFacingError.bannerActions(
    onRetry: () -> Unit,
    onClear: () -> Unit,
): Pair<AqBannerAction?, AqBannerAction?> = when (action) {
    ErrorAction.Retry -> AqBannerAction(action.label, onRetry) to
        AqBannerAction(AppStrings.Descartar, onClear)
    else -> AqBannerAction(action.label, onClear) to null
}

/** Acciones que un error recuperable puede ofrecer. */
enum class ErrorAction(val label: String) {
    /** Reintentar la operación fallida (o despejar el camino para hacerlo). */
    Retry(AppStrings.ErrorReintentar),

    /**
     * Cerrar: para errores donde reintentar no tiene sentido (el elemento
     * ya no existe). El banner se descarta; el usuario sigue en su flujo.
     */
    Close(AppStrings.ErrorCerrar),
}

/** Flujos que producen errores recuperables en la app. */
enum class ErrorFlow {
    SaveQr,
    DeleteQr,
    SaveOperation,
    DeleteOperation,
    SaveReceipt,
    DeleteReceipt,
    ComprobanteOpen,
    Search,
    ImportBatchSave,
    ContextOpen,
    ContextSave,
    CameraPermission,
}

/**
 * Mapeo centralizado excepción → error mostrable, por flujo.
 *
 * Reglas:
 * - nunca se muestra `error.message` (puede ser inglés/técnico: proviene de
 *   excepciones del SO o de serialización/almacenamiento);
 * - cada error declara qué pasó con los datos (draft en pantalla, guardado
 *   local, nada guardado) según el modelo local-first;
 * - cada error ofrece una acción.
 */
fun userFacingError(error: Throwable, flow: ErrorFlow): UserFacingError = when (flow) {
    ErrorFlow.SaveQr -> UserFacingError(
        what = AppStrings.ErrorSaveQrWhat,
        dataStatus = AppStrings.ErrorSaveQrData,
        action = ErrorAction.Retry,
    )
    ErrorFlow.DeleteQr -> UserFacingError(
        what = AppStrings.ErrorDeleteQrWhat,
        dataStatus = AppStrings.ErrorDeleteQrData,
        action = ErrorAction.Retry,
    )
    ErrorFlow.SaveOperation -> UserFacingError(
        what = AppStrings.ErrorSaveOperationWhat,
        dataStatus = AppStrings.ErrorSaveQrData,
        action = ErrorAction.Retry,
    )
    ErrorFlow.DeleteOperation -> UserFacingError(
        what = AppStrings.ErrorDeleteOperationWhat,
        dataStatus = AppStrings.ErrorDeleteOperationData,
        action = ErrorAction.Retry,
    )
    ErrorFlow.SaveReceipt -> UserFacingError(
        what = AppStrings.ErrorSaveReceiptWhat,
        dataStatus = AppStrings.ErrorSaveReceiptData,
        action = ErrorAction.Retry,
    )
    ErrorFlow.DeleteReceipt -> UserFacingError(
        what = AppStrings.ErrorDeleteReceiptWhat,
        dataStatus = AppStrings.ErrorDeleteReceiptData,
        action = ErrorAction.Retry,
    )
    ErrorFlow.ComprobanteOpen -> UserFacingError(
        what = AppStrings.ErrorComprobanteOpenWhat,
        dataStatus = AppStrings.ErrorDeleteReceiptData,
        action = ErrorAction.Retry,
    )
    ErrorFlow.Search -> UserFacingError(
        what = AppStrings.ErrorSearchWhat,
        dataStatus = AppStrings.ErrorSearchData,
        action = ErrorAction.Retry,
    )
    ErrorFlow.ImportBatchSave -> UserFacingError(
        what = AppStrings.ErrorImportBatchSaveWhat,
        dataStatus = AppStrings.ErrorImportBatchSaveData,
        action = ErrorAction.Retry,
    )
    ErrorFlow.ContextSave -> UserFacingError(
        what = AppStrings.ErrorContextSaveWhat,
        dataStatus = AppStrings.ErrorContextSaveData,
        action = ErrorAction.Retry,
    )
    // Reintentar no tiene sentido: el contexto no existe. Cerrar.
    ErrorFlow.ContextOpen -> UserFacingError(
        what = AppStrings.ErrorContextOpenWhat,
        dataStatus = AppStrings.ErrorContextOpenData,
        action = ErrorAction.Close,
    )
    ErrorFlow.CameraPermission -> UserFacingError(
        what = AppStrings.ErrorCameraPermissionWhat,
        dataStatus = AppStrings.ErrorCameraPermissionData,
        action = ErrorAction.Retry,
    )
}

/** Error contextual cuando un comprobante ya existe y se evita duplicar. */
internal fun duplicateReceiptGuardError(): UserFacingError = UserFacingError(
    what = AppStrings.ErrorDuplicateReceiptWhat,
    dataStatus = AppStrings.ErrorDuplicateReceiptData,
    action = ErrorAction.Close,
)

/** Error contextual cuando el comprobante pedido no existe. */
internal fun comprobanteNotFound(): UserFacingError = UserFacingError(
    what = AppStrings.ErrorComprobanteNotFoundWhat,
    dataStatus = AppStrings.ErrorComprobanteNotFoundData,
    action = ErrorAction.Close,
)

/** Error contextual cuando la operación pedida no existe. */
internal fun operationNotFound(): UserFacingError = UserFacingError(
    what = AppStrings.ErrorOperationNotFoundWhat,
    dataStatus = AppStrings.ErrorOperationNotFoundData,
    action = ErrorAction.Close,
)
