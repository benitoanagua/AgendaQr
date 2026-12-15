package com.agendaqr.destinations.presentation

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.agendaqr.destinations.data.AgendaQrAndroidStorage
import com.agendaqr.destinations.data.LocalProfileScope
import com.agendaqr.destinations.data.platformBiometricGate
import com.agendaqr.destinations.data.platformComprobanteFileStore
import com.agendaqr.destinations.data.platformImportPayloadStore
import com.agendaqr.destinations.data.platformLocalJsonStore
import com.agendaqr.destinations.domain.ComprobanteFileStore
import com.agendaqr.destinations.domain.ImportPayloadStore
import com.agendaqr.destinations.domain.StubBiometricGate
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Pruebas de integración que verifican que el grafo productivo usa
 * implementaciones REALES (no stubs vacíos) para biometría, archivos y
 * payloads de importación.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class RealImplementationsIntegrationTest {

    private val context: Context get() = ApplicationProvider.getApplicationContext()

    @Before
    fun setUp() {
        AgendaQrAndroidStorage.initialize(context)
        LocalProfileScope.activate("profile-integration-test")
        context.getSharedPreferences("agendaqr", Context.MODE_PRIVATE).edit().clear().commit()
    }

    @Test
    fun biometric_gate_is_real_not_stub() {
        val gate = platformBiometricGate()
        assertNotNull(gate)
        assertFalse("La puerta biométrica no debe ser un StubBiometricGate", gate is StubBiometricGate)
    }

    @Test
    fun comprobante_file_store_write_and_read() = runBlocking {
        val store: ComprobanteFileStore = platformComprobanteFileStore()
        val bytes = "contenido-de-prueba".toByteArray()

        val fileRef = store.save("test-rc-01", bytes, "png")
        assertNotNull(fileRef)

        val readBack = store.read(fileRef)
        assertNotNull(readBack)
        assertTrue(readBack.contentEquals(bytes))

        store.delete(fileRef)
        assertNull(store.read(fileRef))
    }

    @Test
    fun import_payload_store_write_and_read() = runBlocking {
        val store: ImportPayloadStore = platformImportPayloadStore()
        val bytes = "payload-de-prueba".toByteArray()

        store.put("test-import-01", bytes)
        val readBack = store.read("test-import-01")
        assertNotNull(readBack)
        assertTrue(readBack.contentEquals(bytes))

        store.delete("test-import-01")
        assertNull(store.read("test-import-01"))
    }

    @Test
    fun json_store_write_and_read() = runBlocking {
        val store = platformLocalJsonStore()
        store.write("test-key", "{\"test\": true}")

        val readBack = store.read("test-key")
        assertEquals("{\"test\": true}", readBack)

        store.remove("test-key")
        assertNull(store.read("test-key"))
    }
}
