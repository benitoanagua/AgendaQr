package com.agendaqr.destinations.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.agendaqr.destinations.domain.BiometricAvailability
import com.agendaqr.destinations.domain.LocalAccessUiState
import com.agendaqr.destinations.domain.LocalAccessViewModel
import com.agendaqr.destinations.domain.PinPolicy
import io.github.composefluent.FluentTheme
import io.github.composefluent.component.Button
import io.github.composefluent.component.FluentDialog
import io.github.composefluent.component.Icon
import io.github.composefluent.component.InfoBar
import io.github.composefluent.component.ProgressRing
import io.github.composefluent.component.Text
import io.github.composefluent.icons.regular.CheckmarkCircle

@Composable
internal fun LocalOnboardingScreen(
    state: LocalAccessUiState,
    viewModel: LocalAccessViewModel? = null,
    appHosts: AppHosts? = null,
    onPinChanged: (String) -> Unit = {},
    onConfirmationChanged: (String) -> Unit = {},
    onSubmit: (String) -> Unit = {},
    onExploreDemo: () -> Unit = {},
) {
    val creating = remember { mutableStateOf(true) }
    val pin = state.pin
    val confirmation = state.confirmation
    val readyToContinue = pin.length >= PinPolicy.MIN_LENGTH
    val readyToSave = confirmation.isNotEmpty() && confirmation == pin
    val activeValue = if (creating.value) pin else confirmation

    val updatePin: (String) -> Unit = { value ->
        if (viewModel != null) viewModel.onPinChanged(value) else onPinChanged(value)
    }
    val updateConfirmation: (String) -> Unit = { value ->
        if (viewModel != null) viewModel.onConfirmationChanged(value) else onConfirmationChanged(value)
    }
    val onDigit = { digit: Char ->
        if (creating.value) updatePin(pin + digit) else updateConfirmation(confirmation + digit)
    }
    val onBackspace = {
        if (creating.value) updatePin(pin.dropLast(1)) else updateConfirmation(confirmation.dropLast(1))
    }
    val onFinishCreating = { creating.value = false }

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(text = if (creating.value) AppStrings.ConfiguraTuPin else AppStrings.ConfirmaElPin, style = FluentTheme.typography.title)

        state.error?.let { err ->
            InfoBar(
                title = { Text(text = err.toMessage()) },
                message = { Text(text = "") },
                closeAction = { viewModel?.clearError() },
            )
        }

        if (!creating.value) {
            Text(text = AppStrings.ConfirmaElPin, style = FluentTheme.typography.body)
        }

        Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            ProgressRing(modifier = Modifier.size(24.dp))
            Row(modifier = Modifier, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                repeat(maxOf(PinPolicy.MIN_LENGTH, activeValue.length)) { i ->
                    androidx.compose.foundation.layout.Box(
                        modifier = androidx.compose.foundation.layout.size(8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (i < activeValue.length) {
                            Icon(
                                imageVector = CheckmarkCircle,
                                contentDescription = null,
                            )
                        }
                    }
                }
            }
        }

        Text(text = "Teclado numérico (simplificado)")

        if (creating.value) {
            Button(
                onClick = onFinishCreating,
                disabled = !readyToContinue,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(text = AppStrings.Continuar)
            }
        } else {
            Button(
                onClick = {
                    if (viewModel != null) viewModel.submitOnboarding() else onSubmit(pin)
                },
                disabled = !readyToSave,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(text = AppStrings.GuardarPin)
            }
        }

        Button(
            onClick = onExploreDemo,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(text = AppStrings.ExplorarDemostracion)
        }
    }

    LaunchedEffect(state.lockSequence, state.biometricAvailability) {
    }
}

private fun LocalAccessError.toMessage(): String = when (this) {
    LocalAccessError.TooShort -> AppStrings.PinErrorCorto
    LocalAccessError.TooLong -> AppStrings.PinErrorLargo
    LocalAccessError.NonDigits -> AppStrings.PinErrorSoloDigitos
    LocalAccessError.Mismatch -> AppStrings.PinErrorNoCoinciden
    LocalAccessError.Incorrect -> AppStrings.PinErrorIncorrecto
    LocalAccessError.LockedOut -> AppStrings.PinErrorBloqueado
    LocalAccessError.NotConfigured -> AppStrings.PinErrorIncorrecto
}

@Composable
internal fun LocalLockScreen(
    state: LocalAccessUiState,
    viewModel: LocalAccessViewModel? = null,
    appHosts: AppHosts? = null,
    onPinChanged: (String) -> Unit = {},
    onSubmit: (String) -> Unit = {},
    onCancel: () -> Unit = {},
    onBiometric: () -> Unit = {},
    onExploreDemo: () -> Unit = {},
) {
    val pin = state.pin
    val readyToUnlock = pin.isNotEmpty()
    val showBiometric = state.biometricAvailability == BiometricAvailability.Available

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(text = AppStrings.DesbloqueaAgendaQr, style = FluentTheme.typography.title)

        state.error?.let { err ->
            InfoBar(
                title = { Text(text = err.toMessage()) },
                message = { Text(text = "") },
                closeAction = { viewModel?.clearError() },
            )
        }

        Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(modifier = Modifier, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                repeat(maxOf(PinPolicy.MIN_LENGTH, pin.length)) { i ->
                    androidx.compose.foundation.layout.Box(
                        modifier = androidx.compose.foundation.layout.size(8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (i < pin.length) {
                            Icon(
                                imageVector = CheckmarkCircle,
                                contentDescription = null,
                            )
                        }
                    }
                }
            }
        }

        Text(text = "Teclado numérico (simplificado)")

        if (showBiometric) {
            Button(onClick = onBiometric, modifier = Modifier.fillMaxWidth()) {
                Text(text = AppStrings.UsarBiometria)
            }
        }
        if (!showBiometric) {
            Button(onClick = onExploreDemo, modifier = Modifier.fillMaxWidth()) {
                Text(text = AppStrings.ExplorarDemostracion)
            }
        }

        Button(
            onClick = {
                if (viewModel != null) viewModel.submitUnlock() else onSubmit(pin)
            },
            disabled = !readyToUnlock,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(text = AppStrings.Desbloquear)
        }

        Button(onClick = { if (viewModel != null) viewModel.lock() else onCancel() }, modifier = Modifier.fillMaxWidth()) {
            Text(text = AppStrings.Cancelar)
        }
    }
}
