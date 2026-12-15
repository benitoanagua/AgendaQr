package com.agendaqr.destinations.data

import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import com.agendaqr.destinations.domain.BiometricAuthResult
import com.agendaqr.destinations.domain.BiometricAvailability
import com.agendaqr.destinations.domain.BiometricGate
import kotlinx.coroutines.CancellableContinuation
import kotlinx.coroutines.suspendCancellableCoroutine

/**
 * Puerta biométrica Android: [BiometricPrompt] real vinculado a la
 * [FragmentActivity] en primer plano ([BiometricPromptHost]).
 *
 * El atajo acepta biometría de clase 2+ (BIOMETRIC_WEAK): incluye huella y
 * rostro de clase 2, sin excluir dispositivos que solo tienen esa clase. El
 * PIN sigue siendo la puerta fuerte; la biometría es solo un atajo.
 */
private object AndroidBiometricGate : BiometricGate {

    @Suppress("DEPRECATION")
    override suspend fun availability(): BiometricAvailability {
        val context = BiometricContextHolder.context ?: return BiometricAvailability.Unavailable
        return try {
            val manager = BiometricManager.from(context)
            when (manager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_WEAK)) {
                BiometricManager.BIOMETRIC_SUCCESS -> BiometricAvailability.Available
                BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE -> BiometricAvailability.NoHardware
                3 -> BiometricAvailability.NotEnrolled // BIOMETRIC_ERROR_NOT_ENROLLED
                else -> BiometricAvailability.Unavailable
            }
        } catch (_: Throwable) {
            BiometricAvailability.Unavailable
        }
    }

    override suspend fun authenticate(): BiometricAuthResult {
        val activity = BiometricPromptHost.activity ?: return BiometricAuthResult.Unavailable
        return suspendCancellableCoroutine { cont ->
            val callback = object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(
                    result: BiometricPrompt.AuthenticationResult,
                ) {
                    cont.resumeWith(kotlin.Result.success(BiometricAuthResult.Success))
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    cont.resumeWith(kotlin.Result.success(mapError(errorCode)))
                }

                override fun onAuthenticationFailed() {
                    cont.resumeWith(kotlin.Result.success(BiometricAuthResult.Failed(retryAllowed = true)))
                }
            }

            val promptInfo = BiometricPrompt.PromptInfo.Builder()
                .setTitle("Agenda QR")
                .setSubtitle("Autentica con tu biometría")
                .setNegativeButtonText("Usar PIN")
                .setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_WEAK)
                .build()

            BiometricPrompt(activity, callback).authenticate(promptInfo)
        }
    }

    private fun mapError(errorCode: Int): BiometricAuthResult {
        // Códigos de BiometricPrompt.AuthenticationCallback.onAuthenticationError.
        return when (errorCode) {
            8 -> BiometricAuthResult.Cancelled // BIOMETRIC_ERROR_NEGATIVE_BUTTON ("Usar PIN")
            6 -> BiometricAuthResult.Cancelled // BIOMETRIC_ERROR_CANCELED
            10, 11 -> BiometricAuthResult.Failed(retryAllowed = false) // LOCKOUT / LOCKOUT_PERMANENT
            else -> BiometricAuthResult.Failed(retryAllowed = true) // fallo transitorio, timeout, etc.
        }
    }
}

actual fun platformBiometricGate(): BiometricGate = AndroidBiometricGate
