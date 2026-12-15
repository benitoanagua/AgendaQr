# ADR-0069 — Purga de Supabase, sincronización y cuenta; modo offline

**Estado:** Aprobado  
**Fecha:** 2026-12-10

## Decisión

Se elimina por completo la capa de sincronización remota, la cuenta de Supabase y todas las dependencias asociadas (supabase-kt, Ktor, Firebase, Google Services). La aplicación pasa a ser exclusivamente local-first: todos los datos viven en el almacenamiento local del dispositivo y no existe capa de red.

## Motivo

La arquitectura ya era local-first con Supabase como capa opcional superior. Tras la auditoría del proyecto de referencia (ZIP), que es una aplicación Android nativa de un solo módulo sin sincronización en la capa de datos, se confirmó que la funcionalidad core del producto (destinos, operaciones, contextos, QR, comprobantes) no requiere sincronización remota. Mantener la capa Supabase añade complejidad innecesaria, dependencias de red y puntos de fallo sin aportar valor al MVP actual.

## Consecuencias

### Eliminado
- Directorio `supabase/` completo (migraciones, pruebas de aceptación, build)
- Módulo `:supabase:acceptance` de `settings.gradle.kts`
- Dependencias `supabase-kt` 3.2.4 y `ktor` 3.3.0 de `gradle/libs.versions.toml`
- Todos los repositorios remotos (`Remote*Repository`), sincronización (`Sync*`), encolado de mutaciones (`SyncMutation*`), recuperación (`SyncRecoveryCoordinator`), y autenticación (`Auth*`, `UnconfiguredAuthRepository`)
- `AuthScreen`, `AuthViewModel`, `Auth.kt` (dominio), `ElementSync`, pantallas y pruebas de cuenta/auth
- Redes: `NetworkMonitor`, `platformNetworkMonitor`, permisos `INTERNET`/`ACCESS_NETWORK_STATE`, cleartext traffic en debug manifest
- BiometricGate, LocalCrypto, plataformas de sync de iOS/Android
- Cuenta y respaldo (`AppRoute.Account`, menú de Inicio)
- Indicadores de sincronización (`AqSyncIndicator`, `AqSyncState`, `AqSyncLabels`, `ElementSyncBadge`, `ElementSyncLookup`)
- Excepción E-29 de `spec/excepciones.json` (AqSyncIndicator y relacionados)
- ADR-0004 (dead-letter), ADR-0016 (parte de cuenta), y referencias a Supabase en ADR-0003, D-xx

### Conservado
- Biometría local (`Biometrics.kt`, `BiometricGate`, `BiometricPrompt`) como desbloqueo opcional del PIN local
- PIN local (`LocalProtectionRepository`, `LocalProfileRepository`) como mecanismo de acceso
- Modo demostración (`DemoData`, `DemoSeeder` eliminado pero `DemoQr` conservado)
- Importación por lote (`ImportBatch`), sugerencias de asociación (`SuggestReceiptAssociationUseCase`)
- Todas las pantallas y funcionalidad de producto (destinos, operaciones, contextos, QR, comprobantes)

### Archivos nuevos
- `core/ui`: `AqSyncIndicator`, `AqSyncState`, `AqSyncLabels` se mantienen en el Design System pero sin uso de sync (disponibles para uso futuro)
- `feature/destinations/data`: `LocalProfile.kt`, `LocalRepositories.kt`, `LocalRepositoriesImpl.kt`, `LocalStores.android.kt`, `AndroidStorage.kt`, `LocalProfile.ios.kt` — capas de almacenamiento local puro

### Verificación
- `verifyAgendaQrArchitecture`: PASS
- `:core:ui:testDebugUnitTest`: PASS
- `:feature:destinations:presentation:testDebugUnitTest`: PASS
- `:feature:destinations:domain:allTests`: PASS
- `:feature:destinations:data:allTests`: PASS
- `captureGallery -Pagendaqr.capture=true`: PASS (66 capturas)
- `:androidApp:assembleDebug -PallowDebugSigningForRc=true`: PASS

## Enmienda (2026-12-15)

Los componentes `AqSyncIndicator`, `AqSyncState`, `AqSyncLabels` y
`AqEvidenceTag` se retiraron de `core/ui` por ADR-0031: no tenían consumidor de
producción y mantenerlos era una superficie especulativa. La purga de sync queda
así completa también en el Design System.
