package com.agendaqr.destinations.data

import com.agendaqr.destinations.domain.DEMO_PROFILE_ID
import com.agendaqr.destinations.domain.DemoDataset
import com.agendaqr.destinations.domain.buildDemoDataset
import kotlinx.coroutines.flow.first

/**
 * Carga idempotente de los datos ficticios del modo demostración bajo el
 * namespace aislado del perfil [DEMO_PROFILE_ID].
 *
 * El llamador debe activar [LocalProfileScope] con [DEMO_PROFILE_ID] antes
 * de invocar [seedIfEmpty]: las claves de almacenamiento se construyen con
 * `profileScopedKey`, de modo que los datos demo nunca pisan el perfil real.
 * Si ya existen destinos demo no se escribe nada (reentrar no duplica).
 */
class DemoSeeder(
    private val store: LocalJsonStore = platformLocalJsonStore(),
) {
    suspend fun seedIfEmpty(
        qrImage: (String) -> String = ::demoQrPngBase64,
    ): DemoDataset {
        val destinations = LocalDestinationRepositoryImpl(store)
        val existing = destinations.observe().first()
        val existingIds = existing.map { it.id }.toSet()
        val dataset = buildDemoDataset(qrImage)
        // Re-pone las entradas de semilla que faltan (p. ej. tras un borrado
        // en una prueba previa) sin duplicar las que ya existen.
        dataset.destinations
            .filter { it.id !in existingIds }
            .forEach { destinations.save(it) }
        if (existing.isEmpty()) {
            val contexts = LocalContextRepositoryImpl(store)
            val operations = LocalOperationRepositoryImpl(store)
            val comprobantes = LocalComprobanteRepositoryImpl(store)
            dataset.contexts.forEach { contexts.save(it) }
            dataset.operations.forEach { operations.save(it) }
            dataset.comprobantes.forEach { comprobantes.save(it) }
        }
        return dataset
    }

    suspend fun isSeeded(): Boolean =
        LocalDestinationRepositoryImpl(store).observe().first().isNotEmpty()
}
