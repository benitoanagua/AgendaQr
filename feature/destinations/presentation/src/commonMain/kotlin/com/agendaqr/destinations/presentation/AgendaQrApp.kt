package com.agendaqr.destinations.presentation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.agendaqr.destinations.data.DemoSeeder
import com.agendaqr.destinations.data.LocalProfileScope
import com.agendaqr.destinations.data.createLocalProfileRepository
import com.agendaqr.destinations.data.createLocalProtectionRepository
import com.agendaqr.destinations.data.platformBiometricGate
import com.agendaqr.destinations.domain.BiometricAvailability
import com.agendaqr.destinations.domain.BiometricAuthResult
import com.agendaqr.destinations.domain.DEMO_PROFILE_ID
import io.github.composefluent.FluentTheme
import io.github.composefluent.component.Text
import kotlinx.coroutines.launch

/**
 * Raíz de la aplicación autenticada (local-only).
 *
 * Gestiona el perfil local, la protección (PIN), el onboarding, el bloqueo
 * y el modo demostración. Sin dependencias de red ni backend (ADR-0069).
 *
 * FluentTheme es la única autoridad visual; no existe AqTheme ni MaterialTheme.
 */
@Composable
fun AgendaQrApp() {
    AgendaQrFluentRoot {
        val profile = remember {
            val repository = createLocalProfileRepository()
            val created = repository.getOrCreate()
            LocalProfileScope.activate(created.id)
            created
        }
        val protection = remember { createLocalProtectionRepository() }
        val accessViewModel = remember(profile, protection) {
            LocalAccessViewModel(profile, protection)
        }
        val accessState by accessViewModel.state.collectAsStateWithLifecycle()

        val externalFlows = remember { ExternalFlowTracker() }
        SideEffect { ExternalFlowGates.tracker = externalFlows }
        val externalFlowPolicy = remember(externalFlows) { ExternalFlowLockPolicy(externalFlows) }
        val biometricGate = remember { platformBiometricGate() }
        LaunchedEffect(biometricGate) {
            val availability = biometricGate.availability()
            accessViewModel.setBiometricAvailability(availability)
        }
        val biometricScope = rememberCoroutineScope()
        fun requestBiometric() {
            biometricScope.launch {
                val result = biometricGate.authenticate()
                accessViewModel.onBiometricResult(result)
            }
        }
        var demoActive by remember { mutableStateOf(false) }
        var demoReady by remember { mutableStateOf(false) }
        LaunchedEffect(demoActive) {
            if (demoActive) {
                LocalProfileScope.activate(DEMO_PROFILE_ID)
                runCatching { DemoSeeder().seedIfEmpty() }
                LocalProfileScope.activate(DEMO_PROFILE_ID)
                demoReady = true
            } else {
                demoReady = false
            }
        }
        val effectiveProfileId = remember(profile.id, demoActive, demoReady) {
            val id = if (demoActive && demoReady) DEMO_PROFILE_ID else profile.id
            LocalProfileScope.activate(id)
            id
        }
        val demoShowing = demoActive && demoReady && effectiveProfileId == DEMO_PROFILE_ID
        fun exitDemo() {
            demoActive = false
            accessViewModel.lock()
        }
        LifecycleEventEffect(Lifecycle.Event.ON_STOP) {
            externalFlowPolicy.onStop(demoShowing) { accessViewModel.lock() }
        }
        LifecycleEventEffect(Lifecycle.Event.ON_START) {
            externalFlowPolicy.onStart(demoShowing) { accessViewModel.lock() }
        }
        LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
            externalFlowPolicy.onResume()
        }

        when {
            demoActive && !demoReady -> {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally,
                    verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
                ) {
                    ProgressRing(modifier = Modifier.size(24.dp))
                    Text(
                        text = AppStrings.Cargando,
                        color = io.github.composefluent.FluentTheme.colors.text.text.secondary,
                    )
                }
            }
            demoShowing -> {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                horizontal = 16.dp,
                                vertical = 4.dp,
                            ),
                    ) {
                        InfoBar(
                            title = { Text(text = AppStrings.ModoDemostracion) },
                            message = { Text(text = AppStrings.DemostracionAislada) },
                            closeAction = { exitDemo() },
                            closeLabel = AppStrings.SalirDeDemostracion,
                        )
                    }
                    AgendaQrLocalApp(
                        profileId = DEMO_PROFILE_ID,
                        onLock = ::exitDemo,
                    )
                }
            }
            accessState.mode == LocalAccessMode.Onboarding -> LocalOnboardingScreen(
                state = accessState,
                viewModel = accessViewModel,
                appHosts = null,
                onPinChanged = accessViewModel::onPinChanged,
                onConfirmationChanged = accessViewModel::onConfirmationChanged,
                onSubmit = { accessViewModel.submitOnboarding() },
                onExploreDemo = { demoActive = true },
            )
            accessState.mode == LocalAccessMode.Locked -> LocalLockScreen(
                state = accessState,
                viewModel = accessViewModel,
                appHosts = null,
                onPinChanged = accessViewModel::onPinChanged,
                onSubmit = { accessViewModel.submitUnlock() },
                onCancel = { accessViewModel.lock() },
                onBiometric = ::requestBiometric,
                onExploreDemo = { demoActive = true },
            )
            else -> AgendaQrLocalApp(
                profileId = profile.id,
                onLock = { accessViewModel.lock() },
            )
        }
    }
}

/** Indicador de carga circular (ProgressRing de Fluent). */
@Composable
private fun ProgressRing(modifier: Modifier = Modifier) {
    io.github.composefluent.component.ProgressRing(
        modifier = modifier,
        size = 24.dp,
        color = io.github.composefluent.FluentTheme.colors.fillAccent.default,
    )
}

/** Banner informativo de Fluent (InfoBar) usado como sustituto de AqAlert. */
@Composable
internal fun InfoBar(
    title: @Composable () -> Unit,
    message: @Composable () -> Unit,
    closeAction: () -> Unit,
    closeLabel: String = "Cerrar",
) {
    io.github.composefluent.component.InfoBar(
        title = title,
        message = message,
        closeAction = {
            io.github.composefluent.component.Button(
                onClick = closeAction,
                modifier = Modifier.accessibleClickable(
                    label = closeLabel,
                    onClick = closeAction,
                ),
            ) {
                Text(
                    text = closeLabel,
                    modifier = Modifier.semantics { text = AnnotatedString("") },
                )
            }
        },
    )
}
