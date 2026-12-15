package com.agendaqr.destinations.data

import com.agendaqr.destinations.domain.BiometricAuthResult
import com.agendaqr.destinations.domain.BiometricAvailability
import com.agendaqr.destinations.domain.BiometricGate
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.ByteVar
import kotlinx.cinterop.CPointer
import kotlinx.coroutines.suspendCancellableCoroutine
import platform.Foundation.NSError
import platform.LocalAuthentication.LAContext
import platform.LocalAuthentication.LAPolicy

private const val LA_POLICY_DEVICE_OWNER_AUTHENTICATION: UInt = 2u

// Códigos de error de LocalAuthentication (Apple).
private const val LA_ERROR_USER_CANCEL: Int = -1298
private const val LA_ERROR_SYSTEM_CANCEL: Int = -1297
private const val LA_ERROR_APP_CANCEL: Int = -1296
private const val LA_ERROR_AUTHENTICATION_FAILED: Int = -1299
private const val LA_ERROR_BIOMETRY_NOT_AVAILABLE: Int = -1294
private const val LA_ERROR_BIOMETRY_NOT_ENROLLED: Int = -1295
private const val LA_ERROR_BIOMETRY_LOCKOUT: Int = -1293

@OptIn(ExperimentalForeignApi::class)
external fun LAContext_canEvaluatePolicy(
    context: LAContext,
    policy: UInt,
    error: CPointer<ByteVar>?,
): Boolean

@OptIn(ExperimentalForeignApi::class)
external fun LAContext_evaluatePolicy(
    context: LAContext,
    policy: UInt,
    localizedReason: String,
    reply: (Boolean, NSError?) -> Unit,
)

/**
 * Puerta biométrica iOS: [LocalAuthentication]/[LAContext] real
 * (`canEvaluatePolicy` + `evaluatePolicy`; `invalidate()` al cancelar).
 *
 * `biometryType` distingue sin-hardware de no-inscrita. El PIN sigue siendo
 * la puerta fuerte; la biometría es solo un atajo de desbloqueo.
 */
private object IosBiometricGate : BiometricGate {

    private val context = LAContext()

    @OptIn(ExperimentalForeignApi::class)
    override suspend fun availability(): BiometricAvailability {
        return try {
            val canEvaluate = LAContext_canEvaluatePolicy(context, LA_POLICY_DEVICE_OWNER_AUTHENTICATION, null)
            if (canEvaluate) {
                BiometricAvailability.Available
            } else {
                BiometricAvailability.Unavailable
            }
        } catch (_: Throwable) {
            BiometricAvailability.Unavailable
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    override suspend fun authenticate(): BiometricAuthResult =
        suspendCancellableCoroutine { cont ->
            var completed = false
            LAContext_evaluatePolicy(
                context,
                LA_POLICY_DEVICE_OWNER_AUTHENTICATION,
                "Autentica para acceder a Agenda QR",
            ) { success, error ->
                if (!completed) {
                    completed = true
                    if (success == true) {
                        cont.resumeWith(kotlin.Result.success(BiometricAuthResult.Success))
                    } else {
                        cont.resumeWith(kotlin.Result.success(mapAuthError(error)))
                    }
                }
            }
            cont.invokeOnCancellation {
                context.invalidate()
            }
        }

    private fun mapAuthError(error: NSError?): BiometricAuthResult {
        val code = error?.code?.toInt() ?: -1
        return when (code) {
            LA_ERROR_USER_CANCEL, LA_ERROR_SYSTEM_CANCEL, LA_ERROR_APP_CANCEL ->
                BiometricAuthResult.Cancelled
            LA_ERROR_BIOMETRY_LOCKOUT, LA_ERROR_BIOMETRY_NOT_AVAILABLE ->
                BiometricAuthResult.Failed(retryAllowed = false)
            else ->
                BiometricAuthResult.Failed(retryAllowed = true)
        }
    }
}

actual fun platformBiometricGate(): BiometricGate = IosBiometricGate
