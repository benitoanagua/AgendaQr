package com.agendaqr.destinations.presentation

import android.content.Context
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.agendaqr.core.ui.theme.AqSpacing
import com.agendaqr.destinations.data.AgendaQrAndroidStorage
import com.agendaqr.destinations.data.createLocalProtectionRepository
import kotlin.math.abs
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Arranque local-first sobre el componente REAL ([AgendaQrApp]).
 *
 * Evidencia de aceptación: una instalación limpia abre la app SIN cuenta, SIN
 * red y SIN Supabase configurado, y lleva a la configuración del PIN local (no
 * a un login remoto).
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class AgendaQrLocalStartupTest {

    @get:Rule
    val compose = createComposeRule()

    private val context: Context get() = ApplicationProvider.getApplicationContext()

    @Before
    fun reset() {
        AgendaQrAndroidStorage.initialize(context)
        // "Instalación limpia": sin perfil local, sin PIN, sin cola.
        context.getSharedPreferences("agendaqr", Context.MODE_PRIVATE)
            .edit().clear().commit()
    }

    @Test
    fun clean_install_opens_local_onboarding_not_a_remote_login() {
        compose.setContent { AgendaQrApp() }
        compose.waitForIdle()

        // Pantalla de acceso LOCAL (PIN), no credenciales remotas.
        compose.onNodeWithText(AppStrings.ConfiguraTuPin, useUnmergedTree = true).assertExists()
        compose.onNodeWithText(AppStrings.Continuar, useUnmergedTree = true).assertExists()
        compose.onNodeWithText(AppStrings.IniciarSesion, useUnmergedTree = true).assertDoesNotExist()
        compose.onNodeWithText(AppStrings.Correo, useUnmergedTree = true).assertDoesNotExist()
        compose.onNodeWithText(AppStrings.Contrasena, useUnmergedTree = true).assertDoesNotExist()
    }

    @Test
    fun onboarding_creates_local_profile_without_any_account() {
        compose.setContent { AgendaQrApp() }
        compose.waitForIdle()

        // Pantalla de acceso LOCAL (PIN), no credenciales remotas.
        compose.onNodeWithText(AppStrings.ConfiguraTuPin, useUnmergedTree = true).assertExists()
        compose.onNodeWithText(AppStrings.IniciarSesion, useUnmergedTree = true).assertDoesNotExist()

        // El perfil local se crea en el almacenamiento propio de la app
        // (archivo local/local_profile.json, no shared preferences remotos).
        val profileDir = context.getFilesDir()
        val localProfileFile = java.io.File(profileDir, "local/local_profile.json")
        assertTrue("El perfil local debe crearse en almacenamiento propio", localProfileFile.exists())
    }

    @Test
    fun restart_with_configured_pin_shows_local_unlock() {
        // Simula un reinicio: PIN ya configurado en el almacenamiento.
        createLocalProtectionRepository().configure("9876".toCharArray(), "9876".toCharArray())

        compose.setContent { AgendaQrApp() }
        compose.waitForIdle()

        compose.onNodeWithText(AppStrings.DesbloqueaAgendaQr, useUnmergedTree = true).assertExists()
        compose.onNodeWithText(AppStrings.Desbloquear, useUnmergedTree = true).assertExists()
        compose.onNodeWithText(AppStrings.IniciarSesion, useUnmergedTree = true).assertDoesNotExist()
    }

    @Test
    @Config(sdk = [34], qualifiers = "w360dp-h740dp")
    fun demo_mode_banner_shows_and_can_be_dismissed() {
        compose.setContent { AgendaQrApp() }
        compose.waitForIdle()
        compose.onNodeWithText(AppStrings.ExplorarDemostracion, useUnmergedTree = true).performClick()
        compose.waitUntil(timeoutMillis = 15_000) {
            compose.onAllNodesWithText(AppStrings.ModoDemostracion, useUnmergedTree = true)
                .fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText(AppStrings.ModoDemostracion, useUnmergedTree = true).assertExists()
        compose.onNodeWithText(AppStrings.SalirDeDemostracion, useUnmergedTree = true).performClick()
        compose.waitForIdle()
        compose.onNodeWithText(AppStrings.ModoDemostracion, useUnmergedTree = true).assertDoesNotExist()
    }
}
