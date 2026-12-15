# Agenda QR — Calidad

Fuente única de comandos de verificación, criterios de calidad y validación por
plataforma. Los escenarios funcionales viven en la especificación UX/UI y en
las pruebas ejecutables, no en un catálogo paralelo.

Cada comando de este documento corresponde a una tarea Gradle real. Distingue
entre ejecución local, CI, aceptación contra backend y validación manual.

## 1. Estrategia de pruebas

Las pruebas se organizan por responsabilidad, no por una segunda máquina de
estados documentada:

- **Dominio y datos:** reglas de negocio, persistencia local y sincronización en
  los source sets de test correspondientes.
- **Presentación:** estado observable, acciones, navegación y recuperación de
  flujos en las pruebas de la feature.
- **Design System:** tokens, geometría, renderizado, contraste y accesibilidad
  en `:core:ui:testDebugUnitTest`.
- **Plataforma:** instrumentación Android y verificación de compilación/runtime
  iOS según las capacidades disponibles.
- **Backend:** pruebas de aceptación separadas de las suites deterministas; solo
  se consideran activas cuando existe un harness ejecutable y su entorno está
  configurado.

Una funcionalidad se considera cubierta cuando existe una prueba ejecutable que
verifica su comportamiento y esa prueba pasa. Una lista conceptual de estados,
transiciones o invariantes no equivale a cobertura.

## 2. Fuente de escenarios

Los flujos y reglas UX se mantienen en la
[especificación UX/UI V1](04-ux/02-especificacion-ux-ui-v1.md). Las reglas de
negocio pertenecen al dominio y sus pruebas; los detalles visuales y de
accesibilidad pertenecen al Design System y sus pruebas.

No mantener aquí un segundo catálogo de estados, eventos o transiciones: cuando
un escenario requiera una garantía, expresarlo en una prueba del comportamiento
real. Este documento mantiene los comandos de verificación, no duplica los
contratos de producto.

## 3. Puertas de calidad

Ejecutar con `-PallowDebugSigningForRc=true` (el guard de firma de release se
evalúa en configuración).

| Puerta | Comando | Qué verifica |
|---|---|---|
| Arquitectura + design system + no-scripts | `./gradlew verifyAgendaQrArchitecture` | `verifyDocs`, `verifyNoScripts`, `verifyDesignSystemCompliance`, `verifyDesignSystemFixtures`, `:core:ui:testDebugUnitTest`, `verifyArchitectureBoundaries`, `verifyScreenContract`, `verifyScreenContractFixtures`, `verifyNoLegacyAnywhere`, `verifyNoPreviousDesignSystem`, `verifySpecConformanceCoverage`, `verifySpecConformanceCoverageFixtures`, `verifyComponentRegistry`, `verifyComponentRegistryFixtures`, `verifySharedComponentConfiguration`, `verifySharedComponentConfigurationFixtures`, `verifyProductIconCatalog`, `verifyCatalogCoversExports` |
| Área táctil mínima | `:core:ui:testDebugUnitTest` | `AqTokenScaleTest` y `AqButtonStyleTest` fijan `AqMetrics.ControlMinSize == 48.dp` |
| Geometría de layout | `:core:ui:testDebugUnitTest` + `verifyDesignSystemCompliance` | `AqLayoutGeometryTest` y `AqControlGeometryTest`; el gate estático detecta ancho fijo y `weight` indebido en `horizontalScroll` |
| Contrato de diseño | `verifyDesignSystemCompliance` + `verifyDesignSystemFixtures` | literales visuales fuera de tokens, imports prohibidos, copy, bordes, interacción cruda, tabla de excepciones |
| Iconografía de producto | `AqIconMappingTest` + `verifyProductIconCatalog` | 39 conceptos semánticos `AqIcons` → 37 glifos Phosphor v2.0.8; ausencia de vectores de la familia retirada |
| Showroom de componentes | `verifyComponentRegistry` | El registro y los ejemplos del Lab/galería son coherentes; no son dependencias de runtime ni contratos de producción |
| Conformidad contra el spec | `verifySpecConformanceCoverage` + `verifySpecConformanceCoverageFixtures` + `:core:ui:testDebugUnitTest` | cada componente del registro tiene fixture o excepción; `SpecConformanceTest` y `SpecRenderedTest` validan tokens y bounds renderizados |
| Píxeles de componentes (bajo demanda) | `:core:ui:testDebugUnitTest --tests "AqSwitchRenderTest"` | el switch no pinta fuera de `aq-switch-track` en light/dark × on/off, pista y pulgar coinciden con los tokens del tema y la pista inactiva cumple ≥ 3:1 (ADR-0051); usa `captureRoboImage` con `roborazzi.test.record` porque `captureToImage` no produce frame bajo Robolectric |
| Mapa de superficies y capturas | `verifyScreenContract` + `verifyScreenContractFixtures` | ruta real sin superficie, ruta obsoleta, cobertura ambigua, fuente ausente, excepción registrada sin uso, capturas inválidas/duplicadas/incompletas y documentación generada desactualizada |
| Documentación | `verifyDocs` | enlaces vivos, todo `.md` alcanzable desde `docs/README.md`, sin marcadores transitorios, ADR citadas existentes |
| Contraste y esquema | `AqSchemeTest`, `AqContrastPairsTest`, `AqAccentTest` | umbrales y pares fijados (incl. el contenido informativo `accentText` sobre wathet) |
| Galería de capturas (bajo demanda, ADR-0007) | `./gradlew captureGallery -Pagendaqr.capture=true` | produce una única galería estricta por superficie (360 dp, claro/oscuro, fuente 100 %) con nombres `<superficie>--<estado>--<tema>.png`, manifiesto `agendaqr.captures/6` e índice navegable; `verifyScreenContract` la valida cuando existe (esquema, dimensiones reales, duplicados, cobertura) |
| Tipografía y layout | `AqTypographyTest`, `AqTabsLayoutTest`, `AqUiPolishContractTest` | roles, interlineado, escalado de fuente al 100 %/150 % |
| Accesibilidad de componentes | `AqAccessibilityContractTest`, `ScreensA11yCoverageTest` | semántica, roles, targets |
| Correcciones UX (ADR-0018) | `UxFilterReproductionTest`, `UxDateReproductionTest`, `UxEditorDiscardTest`, `UxAmountValidationTest`, `UxHomeHubTest`, `UxHomeFavoritesTest`, `DestinationsSectionStateTest`, `UxUnassociatedTest`, `UxLockSearchTest`, `QrFullscreenTest`, `ExternalFlowTrackerTest`, `ExternalFlowLockPolicyTest`, `AqDateTimePickerTest`, `AppStringsCopyContractTest` | filtros idempotentes, fecha con hora, descarte confirmado, importe válido, hub y favoritos de Inicio (lista sin duplicar el carrusel, sin mensaje falso), bandeja sin primarios, biometría/foco, brillo restaurado, gracia de bloqueo (STOP/START/RESUME con limpieza en primer plano) y presupuesto de copy ≤ 60 caracteres, bajo Robolectric/JVM |
| Layout | `LayoutReferenceTest` (presentación) | escenarios claro/oscuro a 360 dp y textos largos, verificados por aserciones de layout (ADR-0007); ya no se verifican raíces a anchos alternativos, en tablet ni con fuente al 200 % |
| Arranque local-first y PIN | `:feature:destinations:presentation:testDebugUnitTest --tests "*AgendaQrLocalStartupTest"` | arranque real sin cuenta, perfil local, desbloqueo |
| Máquina de estados del acceso local | `--tests "*LocalAccessGateTest"` | configurar → desbloquear → bloquear, saneado, intentos, bloqueo temporal |
| Biometría (atajo fail-closed) + demo | `--tests "*LocalAccessBiometricTest" --tests "*DemoDataTest" --tests "*DemoSeederTest"` | éxito biométrico desbloquea, fallo conserva bloqueo + fallback PIN; dataset demo determinista, siembra idempotente y aislada |
| Mapeo biométrico de plataforma + fail-closed | `--tests "*BiometricPromptErrorMappingTest"` (androidUnitTest de `:feature:destinations:data`) | códigos `BiometricPrompt` → contrato compartido; ningún código de error desbloquea; sin Activity host → `Unavailable` |
| Migración de bytes heredados | `--tests "*LegacyComprobanteBytesMigrationTest"` | idempotencia, no-borrado del origen, fallo parcial sin aborto, reintento recupera, aislamiento por propietario |
| Namespace por perfil + migración | `--tests "*LocalIdentityTest"` | claves por perfil, detección heredada por claves sin cliente remoto, migración idempotente |
| Contrato de QR | `--tests "*QrPreviewContractTest"` | fixture es QR real; bytes del dominio → imagen; payload no-imagen → error |
| Contrato de no solapamiento | `:core:ui:testDebugUnitTest --tests "*AqScaffoldOverlapContractTest"` | el contenido termina por encima del dock/FAB |
| Ensamblado Android | `:androidApp:assembleDebug` / `assembleRelease` | compilación del host |
| Compilación iOS | `:core:ui:compileKotlinIosSimulatorArm64 :feature:destinations:presentation:compileKotlinIosSimulatorArm64` | compila (runtime requiere Xcode) |
| Lint Android | `:androidApp:lint` | sin problemas nuevos |
| Supabase acceptance | `DATABASE_URL=jdbc:postgresql://... ./gradlew :supabase:acceptance:test` | RLS, aislamiento entre usuarios, migraciones |

### Detalle: regresión de importación con fallos parciales

**Causa raíz del bug.** `SaveImportBatchUseCase` capturaba todas las excepciones
internamente sin propagarlas. Cuando todos los candidatos fallaban, el caso de uso
devolvía un estado `Saved` en lugar de `Error`, lo que impedía al usuario
detectar que la importación había fallado por completo.

**Corrección.** El caso de uso ahora propaga los fallos mediante
`ImportBatchSaveResult.failed`, permitiendo que la capa de presentación distinga
entre guardado parcial (algunos elementos guardados, otros pendientes) y fallo
total (ningún elemento guardado → estado `Error` con opción de reintento).

**Semántica de fallos parciales:**

- `ImportBatchSaveResult.saved` — todos los elementos se guardaron correctamente.
- `ImportBatchSaveResult.partial` — algunos elementos se guardaron; otros
  quedan pendientes de revisión.
- `ImportBatchSaveResult.failed` — ningún elemento se guardado; se muestra el
  estado `Error` con opción de reintento.

**Escenarios de regresión cubiertos por `ImportFlowRegressionTest`:**

- **error all-failed:** todos los candidatos fallan → estado `Error` (no `Saved`).
- **partial save:** guardado parcial con elementos pendientes.
- **retry after error:** reintento tras un fallo total.
- **after successful retry:** estado correcto tras un reintento exitoso.
- **multiple issues:** múltiples problemas simultáneos en el lote.
- **small viewport:** importación en viewport reducido (layout adaptado).
- **login error:** error de autenticación durante la importación.

### Detalle: verificación de layout

Cada escenario se compone en Robolectric y se comprueba por aserciones
(ADR-0007); no se versionan capturas y, con el flag, se genera una única
galería validada por el gate:

1. **Composición:** `LayoutReferenceTest` compone las pantallas reales en
   claro y oscuro a 360 dp, único ancho de la galería. Según ADR-0007 ya no
   se componen raíces a anchos alternativos, escenarios de tablet ni de
   fuente al 200 %: la capacidad adaptativa (`NavigationRail`, tipografía
   grande) se conserva en producción pero su revisión es manual.
2. **Aserciones:** la raíz se muestra con tamaño, el árbol semántico no está
   vacío, hay texto visible y ningún nodo sobresale lateralmente del root
   (sin recortes laterales), salvo lo que vive dentro de un contenedor con
   scroll horizontal.
3. **Sin entorno:** la verificación es determinista y no depende del JDK ni
   del sistema operativo.

### Detalle: jerarquía de acciones (4 niveles)

El sistema de diseño define una jerarquía semántica de acciones documentada en
la javadoc de `AqButtons.kt` y verificable por composición:

| Nivel | Componente | Tratamiento | Uso |
|---|---|---|---|
| 1 — Primaria | `AqPrimaryButton` / `AqBottomAction` | Relleno de acento (`AqColor.Accent`) | El objetivo principal del usuario por sección; como máximo una por contexto |
| 2 — Secundaria | `AqSecondaryButton` | Tonal (`SurfaceContainerLow` + hairline `Divider`); variante `solid` para la acción insignia de una tarjeta | Alternativas importantes que no compiten con la primaria |
| 3 — Terciaria | `AqTextAction` | Texto con área táctil de 48 dp | Acciones contextuales y navegación auxiliar |
| 4 — Destructiva | `AqDangerButton` / `AqDialog(destructive = true)` | Tono peligro + texto específico; confirmación cuando hay pérdida irreversible | Descartar/eliminar; nunca compite visualmente con la primaria |

**Reglas aplicadas en los flujos:**

- En pantalla de lectura/búsqueda no se fuerza acción primaria (S04, S06).
- Importación S12 — tarjeta de duplicado: primaria contextual «Ver existente»
  (acento), secundaria «Guardar de todos modos» (tono secundario), terciaria
  «Descartar» (tono terciario). Tarjeta sin clasificar: primaria «Reintentar
  clasificación»; «Descartar» pide confirmación porque pierde el contenido
  retenido (no recuperable en el flujo); sobre duplicados el descarte es
  directo (el original existe).
- El botón global «Guardar reconocidos» vive fijo abajo y se separa de las
  acciones por elemento; en estado de error su etiqueta pasa a «Reintentar
  guardado».
- Inicio S01: rejilla de acciones con las 3 acciones rápidas existentes
  (Traer QR, Registrar operación, Crear contexto); sin FAB ni hub duplicado.
- Selector de contexto S08: «Quitar contexto» sale del slot de salida del
  diálogo y vive en el contenido como acción destructiva (peligro + glifo);
  «Cancelar» es la única salida.
- Cobertura: `ActionHierarchyTest` (jerarquía por tipo de incidencia,
  confirmación de descarte, cancelación conservadora, sin acciones
  incompatibles con el estado) + `ScreensA11yCoverageTest` (estados legibles
  como texto) + gates del design system.

Pruebas de módulos:

```bash
./gradlew :core:ui:testDebugUnitTest \
  :feature:destinations:presentation:testDebugUnitTest \
  :feature:destinations:domain:test \
  :feature:destinations:data:testDebugUnitTest -PallowDebugSigningForRc=true
```

## 4. Validación por plataforma

### Android (runtime verificable en este entorno)

Pruebas unitarias JVM (Robolectric), gates estáticos, lint, ensamblado
debug y release. El arranque real se comprueba componiendo `AgendaQrApp()` en
Robolectric (`AgendaQrLocalStartupTest`).

### iOS

Se compila para `iosSimulatorArm64` (y `iosArm64` en presentación). **El runtime
iOS requiere Xcode y no se verifica en este entorno**: se registra como
`NO VERIFICADO`. La compilación iOS NO sustituye una prueba de runtime.

### Instrumentadas (androidTest)

Compilan y, con emulador/dispositivo, ejecutan los flujos de accesibilidad,
permisos de cámara, anuncios, háptica, movimiento reducido, rotación, fuentes y
compartir. Requieren dispositivo/emulador; sin ellos se registran como
`NO VERIFICADO`.

### Aceptación contra Supabase

`:supabase:acceptance:test` requiere una base de datos real (`DATABASE_URL`). Sin
backend se registra como `NO VERIFICADO`. La sincronización real (subida/bajada)
tampoco se ejercita en pruebas unitarias.

### CI

El workflow de Android (`android-validation.yml`) ejecuta las puertas y el
ensamblado. Si algún paso usa `continue-on-error`, esa limitación debe
considerarse al interpretar el resultado global. La ejecución de CI está fuera
del entorno local y se registra como `NO VERIFICADO` localmente.

## 5. Verificaciones manuales (requieren dispositivo)

No hay pantalla global de error; cada verificación lista pasos y criterio de
éxito.

### TalkBack (Android, dispositivo físico)

1. Orden de lectura en Inicio: título → barra de búsqueda (un solo nodo «Buscar
   en Agenda QR», rol botón) → filas (rol botón + etiqueta) → fila con su
   badge/acción. **Éxito:** cero nodos duplicados.
2. Permiso de cámara denegado con «No volver a preguntar»: el banner anuncia el
   error y «Abrir ajustes» abre los ajustes de la app, alcanzable sin ver la
   pantalla.
3. Escanear un QR real: se oye «Código QR detectado» (liveRegion) y hay háptica
   ligera; un solo anuncio por lectura.
4. Guardar un lote: al llegar a Saved se oye «Guardado» una única vez; al
   vaciarse la cola, «Sincronización completada».
5. Eliminar un destino: el foco inicial cae en «Cancelar» (destructivo);
   confirmar anuncia «Eliminado».
6. Error de campo en formularios: el mensaje se anuncia (liveRegion).

### VoiceOver (iOS, requiere Xcode + dispositivo)

1. Mismos flujos que TalkBack (1–6). **Éxito:** paridad de anuncios (los anuncios
   viven en semántica común; iOS runtime sin validar hasta aquí).
2. Permisos de cámara iOS: pedir por primera vez (NotDetermined), denegar y
   reintentar: el banner ofrece «Abrir ajustes».
3. Dynamic Type al máximo: Inicio y registro sin recortes.

### Predictive back (Android 14+, API 34+)

1. Con el gesto desde el borde: la vista previa de vuelta es progresiva y ninguna
   transición propia interfiere.
2. Durante un flujo con draft: la vista previa no consume el draft hasta soltar.
3. Raíz: el gesto cierra la app sin animación rota.
4. Reduced motion activado: la transición es instantánea.

### Fuente grande (Android, revisión manual)

`adb shell settings put system font_scale 1.5`: recorrer las pantallas en claro y
oscuro. **Éxito:** nada cortado ni solapado. No hay prueba instrumentada de
fuente; la cobertura JVM cubre 100 % y 150 %, y el escalado al 200 % sigue
disponible en producción pero quedó fuera de la verificación automática
(ADR-0007) y requiere revisión manual explícita.

### Rotación

1. Una superficie abierta se conserva (Saver) y el foco es utilizable.
2. Un formulario lleno conserva el draft y los errores visibles.
3. La cámara se re-liga y sigue detectando.

## 6. Limitaciones del entorno de ejecución

- No hay Xcode: runtime iOS `NO VERIFICADO` (checklist en
  [OPERATIONS.md](OPERATIONS.md)).
- No hay dispositivo físico: TalkBack/VoiceOver interactivo, insets/notch,
  cámara, foco nativo, motion y predictive back reales `NO VERIFICADO` (ver §5).
- No hay backend Supabase en este entorno: aceptación JDBC y sincronización real
  `NO VERIFICADO`.
- La verificación de layout es determinista (ADR-0007); la revisión estética
  en dispositivo real queda fuera del gate y se declara como no verificada.
- El estado de implementación por plataforma se mantiene en
  [STATE.md](STATE.md).
