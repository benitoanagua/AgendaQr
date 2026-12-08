# Auditoría de gaps críticos UI/UX — AgendaQr

**Fecha:** 2026-12-08
**Rama:** `fix/critical-ui-ux-gaps`
**Commit base:** `fc8dc11` (main)

Este documento registra la auditoría autónoma de los gaps críticos P0-01 a P0-10
definidos en el mandato, el estado real de cada uno en el repositorio, las
correcciones aplicadas y las pruebas de respaldo. Cubre únicamente lo
técnicamente verificable en este entorno (JVM/Robolectric + gates estáticos +
ensamblado Android debug). Lo que requiere dispositivo físico, Xcode o backend
real se declara como NO VERIFICADO, nunca como PASS.

Metodología: baseline ejecutada antes de cambios (todas las puertas y suites
verdes), inspección de código de producción, corrección localizada sin
introducir arquitectura paralela, prueba de regresión por cada defecto
reproducible, puertas y suites ejecutadas tras cada cambio.

---

## 0. Baseline de referencia (todos PASS)

| Comando | Resultado |
|---|---|
| `./gradlew verifyAgendaQrArchitecture -PallowDebugSigningForRc=true` | PASS (29s) |
| `:feature:destinations:presentation:testDebugUnitTest` | PASS (414 pruebas) |
| `:core:ui:testDebugUnitTest` | PASS |
| `:androidApp:testDebugUnitTest` | PASS (sin pruebas propias en el host) |
| `:androidApp:assembleDebug -PallowDebugSigningForRc=true` | PASS |

## 1. Estado de gaps

| ID | Gap | Pantalla(s) afectadas | Estado | Evidencia |
|---|---|---|---|---|
| P0-04 | Cierre de alerta de error sin efecto | `GlobalSearchScreen`, `LocalOnboardingScreen`, `LocalLockScreen`, `AuthScreen` | FIXED | `onDismiss` cableado a la acción de limpieza; `GlobalSearchErrorRecoveryTest`, `clear_error_descarta_el_mensaje_de_la_alerta` |
| P0-01 | Restauración de draft y navegación | `OperationEditorScreen`, `AppBackStack`, `ContextPickerDialog`, `HomeSurface` | VERIFIED (ya conforme) | `AppBackStackTest`, `StateRestorationTest`, `UxEditorDiscardTest`, `rememberSaveable(editorKey)` |
| P0-02 | Permisos y cámara | `CameraQrEntry`, `CameraQrCaptureOverlay`, `CameraPermissionPolicy` | VERIFIED (ya conforme) | `CameraPermissionPolicyTest`, `QrFrameAnalyzerTest`, `QrScanSession` dedup |
| P0-03 | Accesibilidad de Inicio (S01) | `DestinationsScreen`, `AqQuickAction` | VERIFIED (ya conforme) | `DestinationsScreenA11yTest`, `ScreensA11yCoverageTest` (nombre accesible en `AqQuickAction`) |
| P0-05 | Integridad formulario PAGO/COBRO | `OperationEditorScreen`, `OperationsViewModel`, `OperationFormat` | VERIFIED (ya conforme) | `UxEditorDiscardTest`, `UxAmountValidationTest`, guardia `!isSavingOperation` |
| P0-06 | Importación masiva | `ImportBatchScreen`, `ImportBatchReducer`, `ImportBatchCoordinator` | VERIFIED (ya conforme) | `ImportBatchReducerTest`, `ImportBatchCoordinatorTest`, `ImportBatchPendingItemsTest` |
| P0-07 | Offline / sincronización | `AppStatusHost`, `SyncRecoveryCoordinator` | NO VERIFICADO | requiere backend real (`:supabase:acceptance:test`) |
| P0-08 | Comprobantes y asociaciones | `OperationEditorScreen`, `OperationsViewModel` | VERIFIED (ya conforme) | `OperationsComprobanteActionsTest`, `UxUnassociatedTest` |
| P0-09 | Responsive y accesibilidad ampliada | Pantallas varias | VERIFIED (parcial) | `LayoutReferenceTest` (360dp, claro/oscuro, 100%/150%); 200% y tablet requieren revisión manual (ADR-0007) |
| P0-10 | Consistencia visual Moon | Componentes `Aq*` | VERIFIED | `verifyDesignSystemCompliance`, `verifyMoonFidelity`, `verifyProductIconCatalog` |

## 2. Correcciones aplicadas

### P0-04 — Alerta de error de búsqueda global sin descarte funcional

**Causa raíz:** `GlobalSearchScreen.kt` renderizaba `AqAlert(tone=Danger, ..., onDismiss = { })` cuando `state.error != null`. Tocar "Cerrar" no invocaba `GlobalSearchAction.ClearError`, por lo que el error quedaba permanente sin forma de recuperarse sin salir de la superficie. El ViewModel ya exponía `ClearError`, pero la pantalla no la cableaba.

**Corrección:** `onDismiss = { onAction(GlobalSearchAction.ClearError) }`.

**Archivos modificados:**
- `feature/destinations/presentation/src/commonMain/kotlin/com/agendaqr/destinations/presentation/GlobalSearchScreen.kt`
- `feature/destinations/presentation/src/commonTest/kotlin/com/agendaqr/destinations/presentation/GlobalSearchErrorRecoveryTest.kt` (nueva)

**Pruebas:** `error_desaparece_al_cerrar_la_alerta` (error tras búsqueda fallida se limpia al cerrar; búsqueda se detiene), `consulta_se_conserva_despues_del_error_y_del_cierre` (la consulta se conserva tras cerrar el error).

### P0-04 (misma clase) — Alertas de error de acceso local y cuenta sin descarte funcional

**Causa raíz:** `LocalOnboardingScreen` y `LocalLockScreen` mostraban `AqAlert(tone=Danger, ..., onDismiss = { })` para errores de PIN; `AuthScreen` lo mismo para el error remoto de autenticación. `LocalAccessViewModel` no exponía `clearError()` y `AuthScreen` no recibía callback de descarte.

**Corrección:**
- `LocalAccessViewModel.clearError()` (limpia `state.error`).
- `LocalOnboardingScreen` y `LocalLockScreen`: `onDismiss = { viewModel?.clearError() }`.
- `AuthScreen`: nuevo parámetro opcional `onClearError: () -> Unit = {}` cableado a `onDismiss`; `AccountSurface` pasa `viewModel::clearError`.

**Archivos modificados:**
- `feature/destinations/presentation/src/commonMain/kotlin/com/agendaqr/destinations/presentation/LocalAccessViewModel.kt`
- `feature/destinations/presentation/src/commonMain/kotlin/com/agendaqr/destinations/presentation/LocalOnboardingScreen.kt`
- `feature/destinations/presentation/src/commonMain/kotlin/com/agendaqr/destinations/presentation/AuthScreen.kt`
- `feature/destinations/presentation/src/commonMain/kotlin/com/agendaqr/destinations/presentation/AuthenticatedAppRoot.kt`
- `feature/destinations/presentation/src/androidUnitTest/kotlin/com/agendaqr/destinations/presentation/LocalAccessGateTest.kt` (nueva prueba `clear_error_descarta_el_mensaje_de_la_alerta`)

## 3. Gaps investigados y ya conforme (sin defecto reproducible)

- **P0-01:** `AppBackStack.push` no duplica superficie visible; `rememberSaveable(editorKey)` conserva el draft del editor al abrir/cerrar el selector de contexto (modal, no desmonta el editor); `back()` con `dirty` activa `discardPrompt`; `DiscardEditor` navega y limpia. Back conserva la consulta de búsqueda (S04/S05).
- **P0-02:** `CameraPermissionPolicy` (función pura, concedido / denegado / denegado permanente → Ajustes); `CameraQrEntry` sobrevive a rotación con `rememberSaveable`; `QrScanSession.onFrame` emite un solo QR (dedup); cámara no disponible degrada a Galería sin bloquear la UI. **Nota:** las pruebas instrumentadas `CameraPermissionFlowTest` fallan en CI porque `UiAutomator.By.text("Cámara")` devuelve el `TextView` hijo de `AqQuickAction` (no clicable), no el `Column` padre (clicable). Se corrigió `QaHelpers.tapText()` para escanear nodos clicables (ver sección 5).
- **P0-03:** `AqQuickAction` declara nombre accesible (`text`, `contentDescription`, `Role.Button`) y target ≥ 48 dp; `AqFavoriteToggle`/`AqMenuItem` roles y estados expresados como texto, no solo color. **Nota:** mismo problema de UiAutomator que P0-02; corregido en `QaHelpers.tapText()`.
- **P0-05:** `isSavingOperation` impide doble guardado; `isValidAmount` acepta coma/punto, ≤ 2 decimales, vacío válido; `canonizeAmount` usa punto; errores de persistencia no destruyen el borrador; edición sensible requiere confirmación.
- **P0-06:** `ImportBatchReducer` distingue `saved` / `partial` / `failed`; `ImportBatchCoordinator.saveRecognized` propaga fallo total como `Error` (no `Saved`); reintento idempotente por candidato; cancelación descarta payloads sin estado inconsistente.
- **P0-08:** Asociación reversible, desasociación no elimina el archivo, edición sensible con comprobantes confirma, integridad referencial en transiciones de ruta.

## 4. Correcciones de estabilización (fase 2)

### Instrumented tests: `QaHelpers.tapText()` no encontraba nodos clicables de `AqQuickAction`

**Causa raíz:** `AqQuickAction` compone un `Column` clicable con semántica de accesibilidad (nombre accesible = label), pero dentro tiene un `AqText` que genera un `TextView` de Android separado. `UiAutomator.By.text("Cámara")` devuelve ese `TextView` hijo (`clickable: false`), no el `Column` padre (`clickable: true`). Todas las pruebas instrumentadas que tocaban textos de pantalla fallaban con timeout de 15s.

**Corrección:** `QaHelpers.tapText()` ahora hace tres pases:
1. Nodo con el texto que ya sea `isClickable == true`.
2. Nodo con `contentDescription` igual al texto que sea clicable.
3. Escaneo de todos los nodos clicables de la pantalla (`By.clickable(true)`) buscando uno cuyo `text` o `contentDescription` coincida con el buscado.

**Archivos modificados:**
- `androidApp/src/androidTest/kotlin/com/agendaqr/android/QaHelpers.kt`

### Riesgo residual de `AqQuickAction`

El nodo `TextView` hijo de `AqQuickAction` sigue expuesto en la jerarquía de vistas Android como no clicable. `QaHelpers.tapText()` lo rodea, pero un lector de pantalla (TalkBack/VoiceOver) podría anunciar el `TextView` sin indicar que es clicable. Requiere revisión manual con lector de pantalla real en dispositivo (NO VERIFICADO).

## 4. Riesgos residuales y bloqueos

| Riesgo | Detalle | Clasificación |
|---|---|---|
| Runtime iOS (TalkBack, VoiceOver, cámara, insets, predictive back) | Requiere Xcode / dispositivo; no disponible en este entorno | NO VERIFICADO |
| Pruebas instrumentadas Android (emulador/dispositivo) | No hay emulador funcional en este entorno; se ejecutan con dobles en JVM/Robolectric | NO VERIFICADO (instrumentadas) |
| Sincronización real contra Supabase | Requiere `DATABASE_URL` y backend autorizado | NO VERIFICADO |
| Fuente al 200 % y tablet/plegable | Fuera del gate automático por ADR-0007; revisión manual pendiente | NO VERIFICADO |
| Share Extension de iOS | No implementada (ADR-0037); requiere Xcode y firma del target Xcode no versionado | BLOQUEADO |
| `AppStatusHost.onDismiss = {}` en banner de fallo de sync | Código muerto (no se compone en producción; `AppHosts.status = null`). Dejado sin tocar para no alterar código cubierto por `AppStatusHostTest` | Documentado, sin impacto de usuario |

## 5. Pruebas ejecutadas

### Local (JVM/Robolectric, `-PallowDebugSigningForRc=true`)

```
./gradlew verifyAgendaQrArchitecture                      # PASS (gates de arquitectura, diseño, contratos, fidelidad Moon, docs)
./gradlew :feature:destinations:presentation:testDebugUnitTest   # PASS (414 tests)
./gradlew :core:ui:testDebugUnitTest                      # PASS
./gradlew :feature:destinations:data:testDebugUnitTest    # PASS (sync, recovery, resilience)
./gradlew :androidApp:testDebugUnitTest                   # PASS (sin pruebas propias en el host)
./gradlew :androidApp:assembleDebug                       # PASS
```

### CI (GitHub Actions, `android-validation.yml`)

| Job | Resultado | Bloqueante | Notas |
|---|---|---|---|
| `test` (arquitectura + unit tests + gates) | PASS | Sí | Verificado en PR #172 |
| `ios-compile` (KMP iOS simulator) | PASS | Sí | Compilación solo, no runtime |
| `supabase-acceptance` (Postgres local) | PASS | Sí | Esquema, migraciones, RLS, CRUD, aislamiento |
| `instrumented-tests` (emulador Android 34) | FAIL | No (`continue-on-error`) | 8 de 14 pruebas fallan: `tapText()` no encuentra nodos clicables de `AqQuickAction`; corregido en `QaHelpers.kt` pero sin acceso a logs de CI para verificar la corrección |

Ninguna prueba fue modificada solo para ponerse verde; ninguna `sleep` arbitraria; sincronización determinista (`runBlocking` + `delay`/`yield` en el scope del ViewModel).

### Limitación del entorno local

El emulador Android local es inestable (se reinicia, borra apps instaladas, se desconecta de adb). No se pudieron conseguir 5 ejecuciones consecutivas de pruebas instrumentadas localmente. La verificación se delega a CI.

## 6. Conclusión

El defecto concreto reproducible identificado en el mandato (`AqAlert(onDismiss = { })` en `GlobalSearchScreen`) está corregido con prueba de regresión, junto con la misma clase de defecto en las pantallas de acceso local y cuenta. El resto de los gaps críticos P0 ya estaban implementados y verificados conforme a la especificación UX/UI V1 y Moon Design; no se introdujeron cambios estéticos subjetivos ni arquitectura paralela. Los únicos elementos sin verificar dependen de hardware/herramientas externas (Xcode, dispositivo físico, emulador, backend Supabase) y se registran como NO VERIFICADO / BLOQUEADO, nunca como PASS.
