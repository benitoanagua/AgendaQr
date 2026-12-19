# Agenda QR — Estado de implementación

> Este documento describe el estado ACTUAL: capacidades, límites conocidos y
> bloqueos. La historia de cambios vive en `git log`. Solo se declara
> «verificado» lo que una puerta ejecutada respalda; lo que no puede
> ejecutarse se registra como **NO VERIFICADO**, nunca como PASS.

Las puertas, sus comandos y la validación por plataforma están en
[QUALITY.md](QUALITY.md).

## 1. Implementado y verificado

| Área | Verificación |
|---|---|
| Persistencia de repositorios locales (destinos, operaciones, contextos, comprobantes, historial borrado) en archivos JSON privados por perfil, con observación reactiva mediante Flow | `LocalRepositoriesTest` + `RealImplementationsIntegrationTest` + `:feature:destinations:data:testDebugUnitTest` |
| Identidad local sin cuenta (perfil local, namespace por perfil). No existe fuente heredada identificable; `legacyLocalProfileIdOrNull()` devuelve `null` y no se ejecuta migración. | documentación en `LocalRepositories.kt` + `STATE.md` |
| Acceso local con PIN (configurar/confirmar, desbloqueo, gracia de 120 s para flujos externos) y biometría nativa integrada en el flujo productivo (BiometricPrompt Android, LocalAuthentication iOS) como atajo fail-closed | `LocalAccessBiometricTest` + `RealImplementationsIntegrationTest` + `AgendaQrApp` (producción) |
| Modo de demostración aislado (perfil `demo-profile-v1`, separado del perfil real) | `DemoDataTest` + `DemoSeederTest` |
| Chrome e insets, edge-to-edge, predictive back, navegación con back stack restaurable | Robolectric + pruebas comunes + gate + compilación de los tres targets |
| Búsqueda global (S04/S05) con conteos reales por tipo; registro de actividad (S07) y detalles | Robolectric |
| Importación QR (Photo Picker/PHPicker, cámara, share Android, PDF) y permisos de cámara (política de ajustes) | pruebas unitarias + `ImportFlowRegressionTest` + compilación de instrumentados |
| Jerarquía de acciones de 4 niveles y confirmaciones de descarte; descartado funcional de alertas de error (búsqueda y PIN) | `ActionHierarchyTest` + `ContextPickerDialogTest` + `GlobalSearchErrorRecoveryTest` + `LocalAccessGateTest` + gate |
| Accesibilidad: contraste, foco visible, háptica, anuncios, objetivos ≥ 48 dp, movimiento reducido en swipe y pull | pruebas de `core:ui` + Robolectric |
| Contraste AA de pares texto/fondo y control/fondo en ambos temas; divisores decorativos | `verifyAgendaQrArchitecture` + `:androidApp:assembleDebug` con `-PallowDebugSigningForRc=true` |
| Pantallas migradas a componentes de Compose Fluent UI y sin legacy en `feature/`, `shared/` y las apps; pantallas de plataforma (cámara, importación) sin Material | `:feature:destinations:presentation:testDebugUnitTest` + `verifyAgendaQrArchitecture` + compilación de los módulos de plataforma |
| Mapa de superficies y capturas (19 superficies) y galería estricta de capturas (360 dp, claro/oscuro; ADR-0007) | `verifyScreenContract` + `verifyScreenContractFixtures` + `captureScreenshots` |
| Inicio (S01): tap abre, pulsación larga selecciona, borrado por lote en el dock, «seleccionar todo» sobre visibles, divisor único, `LazyColumn` con claves estables, pull-to-refresh con feedback (ADR-0056, ADR-0058) | `verifyScreenContract` + `DestinationsScreenA11yTest` + `DestinationSelectionRegressionTest` + `LayoutReferenceTest` |
| Editor de destino: orden QR → nombre → categoría → contexto → nota → favorito, foco al primer error, error junto al campo (ADR-0057); modales de borrado que nombran el destino y avisan de irreversibilidad | `DestinationEditorContractTest` + `LayoutReferenceTest` + `:feature:destinations:presentation:testDebugUnitTest` |
| Listas y formularios: selección múltiple por lote (ADR-0034), Actividades virtualizadas con encabezados sticky y balance neto mensual por moneda, estado `loading` con esqueleto, límites de campo con contador y errores visibles con foco (ADR-0033), insignia de navegación (ADR-0035), filtros S12, «Crear contexto» en S08, destino QR vinculado en el detalle de actividad | pruebas de presentación + `OperationGroupingTest` + `AqFormFocusTest` + gate |
| Reglas de etiqueta de campo, área de texto, switch y variantes de campo; toast; diálogo; progreso circular | `ComponentsV1Test` + `:feature:destinations:presentation:testDebugUnitTest` |
| Documentación: enlaces vivos, alcanzabilidad desde el índice, ausencia de marcadores transitorios | `verifyDocs` |

## 2. Implementado pero NO VERIFICADO

No se declaran PASS. Requieren Xcode o dispositivo físico.

| Capacidad | Cómo se verifica |
|---|---|
| Persistencia y biometría en runtime iOS | Implementadas con UserDefaults, `/dev/urandom`, CommonCrypto y LocalAuthentication; solo compilación verificada en este entorno (`compileKotlinIosSimulatorArm64`). Requiere Xcode/dispositivo para validar runtime |
| Migración de datos de instalaciones anteriores | No implementada: no hay fuente heredada identificable; `legacyLocalProfileIdOrNull()` devuelve `null` de forma documentada y no se ejecuta migración |
| Protección y archivos iOS | Implementados (PBKDF2 vía CommonCrypto, bytes aleatorios desde `/dev/urandom`, stores sobre UserDefaults); pendiente validación en dispositivo físico |
| CI de Compose Fluent UI en Android, iOS | ejecución de CI pendiente de confirmación |
| Runtime iOS (arranque, render, claro/oscuro, fuente al 150 % y avisos de licencia en el bundle) | [OPERATIONS.md](OPERATIONS.md) (checklist iOS) |
| Pruebas instrumentadas Android (`instrumented-tests`) | job no bloqueante y no verde: persisten fallos en recorrido de permisos/cámara, acceso a destinos demo, restauración del formulario, capturas del emulador y clicables de S01 sin nombre accesible. No se afirma validación en dispositivo físico |
| Insets horizontales en dispositivo (notch, rotación) | verificación en dispositivo |
| TalkBack/VoiceOver interactivo; cámara, foco nativo y movimiento en dispositivo; predictive back en Android 14+ | [QUALITY.md](QUALITY.md) §5 |
| Photo Picker y selector PDF en dispositivo (Android/iOS) | elegir un archivo en S02 → llega al diálogo «Comprobante recibido» |
| Biometría nativa Android/iOS en dispositivo | `BiometricPrompt` y `LocalAuthentication` integrados en producción y compilados; falta validar el diálogo nativo en dispositivo físico |
| Flujos de importación con fallos parciales en dispositivo | revisión manual |
| Revisión estética de la galería en dispositivo | abrir `feature/destinations/presentation/build/captures/gallery/index.html` |

## 3. Límites conocidos (decisiones, no defectos)

- Gracia de bloqueo de 120 s (`ExternalFlowGraceMillis`): si el sistema destruye el proceso fuera de la gracia, el borrador en memoria se pierde.
- `FLAG_SECURE` no implementado (ADR-0009, propuesto): las pantallas sensibles admiten capturas; implementarlo bloquea también las capturas del QR.
- Paginación local de 50 en 50, sin cambios.
- Cuerpo a 14 sp (mínimo absoluto 11 sp): a 360 dp y 150 % de fuente los desbordamientos se resuelven con layout, nunca bajando la escala. Al 200 % la capacidad se conserva pero queda fuera de la verificación automática y requiere revisión manual.
- Glifos «Editar», «Compartir» y «Mostrar QR» sin icono asignado: esas acciones de barra superior van como acción de texto con su descripción accesible.
- Autofill de credenciales: `KeyboardOptions.contentType` no existe en Compose 1.8.2; el autofill funciona por `keyboardType` Email/Password.

## 4. Pendientes conocidos

- **Insets horizontales en pantalla:** `windowInsetsPadding` con `WindowInsets.systemBars`/`displayCutout` no está disponible en `commonMain` de KMP; no implementado.
- **Share Extension de iOS:** no implementada; el bloque «Desde otra app» de S02 no se muestra en iOS hasta que exista (`supportsShareExtension = false`, ADR-0037). Bloqueo: el proyecto Xcode no está versionado (política en `iosApp/README.md`) y crear el target exige Xcode y firma.

## 5. No implementado (alcance declarado, no defecto)

- **Cifrado de datos en reposo.** El PIN es una puerta de acceso local (verificador PBKDF2 con sal), no una clave derivada de los datos. Almacenamiento: colecciones en archivos JSON privados del perfil (Android) o UserDefaults (iOS) y bytes de comprobantes en `filesDir`/`Application Support`, sin cifrar. Un cifrado seguro requiere clave envuelta por Keystore/Keychain (no derivada del PIN), re-cifrado al cambiar la protección y doble lectura durante la migración de datos en claro.
- **Cuenta remota.** Eliminada por ADR-0069: no hay inicio de sesión, respaldo
  en la nube ni sincronización. Los datos viven solo en el dispositivo.
- **Canal de recuperación del PIN.** Olvidar el PIN no tiene recuperación en la app; restablecer la protección solo es posible con la app desbloqueada.
- **Migración heredada.** No hay datos heredados identificables en este incremento (los repositorios previos eran stubs vacíos); si en el futuro existen instalaciones con claves previas, diseñar y probar la migración antes de cambiar el formato.

## 6. Bloqueos externos

- **Producción Android:** la firma de release requiere keystore y variables `ANDROID_KEYSTORE_*`; sin ellas el build de release falla en configuración (ver [OPERATIONS.md](OPERATIONS.md)). El ensamblado de release del gate es un candidato con firma de debug (`-PallowDebugSigningForRc=true`), no una firma de producción.
- **Google Play:** la publicación requiere icono, capturas, descripciones, política de privacidad y formulario Data Safety (ver [OPERATIONS.md](OPERATIONS.md)).

## 7. Convenciones vigentes

- Los componentes de Compose Fluent UI se usan directamente; no se crean wrappers `AqMoon*` ni se reintroducen símbolos visuales legacy.
- No existe `core:ui-lab`, no existe Component Lab ni galería propia de componentes.
- La fuente de autoridad visual es Compose Fluent UI (`dev.nucleusframework.composefluent:fluent:1.1.2`); el historial de decisiones anteriores se conserva en Git.
