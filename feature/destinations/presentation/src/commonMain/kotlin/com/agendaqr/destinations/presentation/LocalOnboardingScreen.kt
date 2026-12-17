package com.agendaqr.destinations.presentation
import io.github.composefluent.icons.Icons

import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.style.TextAlign
import com.agendaqr.destinations.domain.BiometricAvailability
import com.agendaqr.destinations.domain.PinPolicy
import com.agendaqr.destinations.presentation.LocalAccessUiState
import com.agendaqr.destinations.presentation.LocalAccessViewModel
import com.agendaqr.destinations.presentation.LocalAccessError
import io.github.composefluent.FluentTheme
import io.github.composefluent.component.AccentButton
import io.github.composefluent.component.Button
import io.github.composefluent.component.SubtleButton
import io.github.composefluent.component.FluentDialog
import io.github.composefluent.component.Icon
import io.github.composefluent.component.InfoBar
import io.github.composefluent.component.InfoBarSeverity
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

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = if (creating.value) AppStrings.ConfiguraTuPin else AppStrings.ConfirmaElPin,
                style = FluentTheme.typography.title,
                textAlign = TextAlign.Center,
            )
            Text(
                text = if (creating.value) AppStrings.ConfiguraTuPinDescripcion else AppStrings.LabelConfirmarPin,
                style = FluentTheme.typography.body,
                color = FluentTheme.colors.text.text.secondary,
                textAlign = TextAlign.Center,
            )
        }

        state.error?.let { err ->
            InfoBar(
                title = { Text(text = err.toMessage()) },
                message = { Text(text = "") },
                severity = InfoBarSeverity.Critical,
                modifier = Modifier.padding(horizontal = 16.dp),
                closeAction = { viewModel?.clearError() },
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.Center,
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                repeat(maxOf(PinPolicy.MIN_LENGTH, activeValue.length)) { i ->
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .background(
                                color = if (i < activeValue.length) FluentTheme.colors.text.text.primary
                                else FluentTheme.colors.subtleFill.secondary,
                                shape = CircleShape,
                            ),
                    )
                }
            }
        }

        PinKeypad(onDigit = onDigit, onBackspace = onBackspace, backspaceDescription = AppStrings.BorrarDigito)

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

    val updatePinLock: (String) -> Unit = { value ->
        if (viewModel != null) viewModel.onPinChanged(value) else onPinChanged(value)
    }
    val onDigitLock = { digit: Char -> updatePinLock(pin + digit) }
    val onBackspaceLock = { updatePinLock(pin.dropLast(1)) }

    LaunchedEffect(state.lockSequence, state.biometricAvailability) {
        if (showBiometric) onBiometric()
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(text = AppStrings.DesbloqueaAgendaQr, style = FluentTheme.typography.title)

        state.error?.let { err ->
            InfoBar(
                title = { Text(text = err.toMessage()) },
                message = { Text(text = "") },
                severity = InfoBarSeverity.Critical,
                modifier = Modifier.padding(horizontal = 16.dp),
                closeAction = { viewModel?.clearError() },
            )
        }

        Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(modifier = Modifier, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                repeat(maxOf(PinPolicy.MIN_LENGTH, pin.length)) { i ->
                    Box(
                        modifier = Modifier.size(8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (i < pin.length) {
                            Icon(
                                imageVector = Icons.Regular.CheckmarkCircle,
                                contentDescription = null,
                            )
                        }
                    }
                }
            }
        }

        PinKeypad(onDigit = onDigitLock, onBackspace = onBackspaceLock, backspaceDescription = AppStrings.BorrarDigito)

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

@Composable
private fun PinKeypad(onDigit: (Char) -> Unit, onBackspace: () -> Unit, backspaceDescription: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            DigitKey('1', onDigit, Modifier.weight(1f))
            DigitKey('2', onDigit, Modifier.weight(1f))
            DigitKey('3', onDigit, Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            DigitKey('4', onDigit, Modifier.weight(1f))
            DigitKey('5', onDigit, Modifier.weight(1f))
            DigitKey('6', onDigit, Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            DigitKey('7', onDigit, Modifier.weight(1f))
            DigitKey('8', onDigit, Modifier.weight(1f))
            DigitKey('9', onDigit, Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Box(modifier = Modifier.weight(1f))
            DigitKey('0', onDigit, Modifier.weight(1f))
            Button(
                onClick = onBackspace,
                modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    .semantics(mergeDescendants = true) { contentDescription = backspaceDescription },
            ) {
                Text(text = backspaceDescription)
            }
        }
    }
}

@Composable
private fun DigitKey(digit: Char, onDigit: (Char) -> Unit, modifier: Modifier = Modifier) {
    Button(onClick = { onDigit(digit) }, modifier = modifier.heightIn(min = 48.dp)) {
        Text(text = digit.toString())
    }
}
