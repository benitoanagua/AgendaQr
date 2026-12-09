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
| Dominio (operaciones, comprobantes, contextos), datos locales local-first y cola de sincronización | pruebas de dominio y de datos |
| Identidad local sin cuenta (perfil local, namespace por perfil), migración de instalaciones previas y de bytes de comprobantes heredados | pruebas de dominio/datos + `AgendaQrLocalStartupTest` + `LegacyComprobanteBytesMigrationTest` |
| Acceso local con PIN (configurar/confirmar, desbloquear, gracia de 120 s para flujos externos) y biometría como atajo (`BiometricPrompt`, `LAContext`) con invariante fail-closed | `LocalAccessGateTest` + `LocalAccessBiometricTest` + `BiometricPromptErrorMappingTest` + Robolectric del arranque real |
| Modo de demostración aislado (perfil `demo-profile-v1`, sin sincronización) | `DemoDataTest` + `DemoSeederTest` |
| Nube opcional («Cuenta y respaldo») | compilación Android/iOS + gate + verificación de layout |
| Chrome e insets, edge-to-edge, predictive back, navegación con back stack restaurable | Robolectric + pruebas comunes + gate + compilación de los tres targets |
| Búsqueda global (S04/S05) con conteos reales por tipo; registro de actividad (S07) y detalles | Robolectric |
| Importación QR (Photo Picker/PHPicker, cámara, share Android, PDF) y permisos de cámara (política de ajustes) | pruebas unitarias + `ImportFlowRegressionTest` + compilación de instrumentados |
| Jerarquía de acciones de 4 niveles y confirmaciones de descarte; descartado funcional de alertas de error (búsqueda, PIN, cuenta remota) | `ActionHierarchyTest` + `ContextPickerDialogTest` + `GlobalSearchErrorRecoveryTest` + `LocalAccessGateTest` + gate |
| Accesibilidad: contraste, foco visible, háptica, anuncios, objetivos ≥ 48 dp, movimiento reducido en swipe y pull | pruebas de `core:ui` + Robolectric |
| Contraste AA de pares texto/fondo y control/fondo en ambos temas; divisores decorativos y `textTertiary == textSecondary` (ADR-0060) | `AqContrastPairsTest` |
| Design System spec-first (ADR-0063): tokens semánticos claro/oscuro, Inter 4.0 empaquetado, geometría y movimiento; sombras (ADR-0062); iconografía Phosphor v2.0.8 con `AqIcons` (ADR-0052); sin wrappers `AqMoon*`, sin Material en feature/apps/shared, sin símbolos legacy | `verifyAgendaQrArchitecture` + `:core:ui:testDebugUnitTest` + `:androidApp:assembleDebug` con `-PallowDebugSigningForRc=true` |
| Conformidad contra `spec/componentes.json`: fixtures generados, tolerancia 0 dp, cobertura de catálogo y excepciones | `generateSpecFixtures` + `SpecConformanceTest` + `SpecRenderedTest` + `verifySpecConformance` + `verifySpecConformanceCoverage` |
| Configuración única de componentes: Lab, galería y producción usan los mismos `Aq*` y `AqTheme` (ADR-0053); `AqSwitch` unificado, sin interruptores nativos (ADR-0051, ADR-0054, ADR-0055) | `verifyComponentRegistry` + `verifySharedComponentConfiguration` + `AqSwitchRenderTest` + `verifyDesignSystemCompliance` |
| Pantallas migradas a componentes `Aq*` reales y sin legacy en `feature/`, `shared/` y las apps; pantallas de plataforma (cámara, importación) sin Material | `:feature:destinations:presentation:testDebugUnitTest` + `verifyDesignSystemCompliance` + compilación de los módulos de plataforma |
| Contrato de interacción por pantalla (19 superficies) y galería estricta de capturas (360 dp, claro/oscuro; ADR-0007) | `verifyScreenContract` + `verifyScreenContractFixtures` + `captureGallery` |
| Component Lab web wasmJs (`:core:ui-lab`) con tema, escala de fuente, viewport, estados, log de eventos y enlace `#Componente[/estado]` (ADR-0049) | `verifyComponentRegistry` + `:core:ui:compileKotlinWasmJs` en `android-validation.yml` |
| Inicio (S01): tap abre, pulsación larga selecciona, borrado por lote en el dock, «seleccionar todo» sobre visibles, divisor único, `LazyColumn` con claves estables, pull-to-refresh con feedback (ADR-0056, ADR-0058) | `verifyScreenContract` + `DestinationsScreenA11yTest` + `DestinationSelectionRegressionTest` + `LayoutReferenceTest` |
| Editor de destino: orden QR → nombre → categoría → contexto → nota → favorito, foco al primer error, error junto al campo (ADR-0057); modales de borrado que nombran el destino y avisan de irreversibilidad | `DestinationEditorContractTest` + `LayoutReferenceTest` + `:feature:destinations:presentation:testDebugUnitTest` |
| Listas y formularios: selección múltiple por lote (ADR-0034), Actividades virtualizadas con encabezados sticky y balance neto mensual por moneda, estado `loading` con esqueleto, límites de campo con contador y errores visibles con foco (ADR-0033), insignia de navegación (ADR-0035), filtros S12, «Crear contexto» en S08, destino QR vinculado en el detalle de actividad | pruebas de presentación + `OperationGroupingTest` + `AqFormFocusTest` + gate |
| Reglas de etiqueta de campo (flotante solo en xl), `AqTextArea` a 132 dp, `AqSwitch(labelFirst)` y variantes de campo; `AqToast` a 3 000 ms; `AqModal` sobre `Dialog` (focus trap, predictive back, `paneTitle`, scrim clicable); `AqCircularProgress` | `ComponentsV1Test` + `SpecRenderedTest` + `AqToastTest` + `:core:ui:testDebugUnitTest` |
| Documentación: enlaces vivos, alcanzabilidad desde el índice, ausencia de marcadores transitorios | `verifyDocs` |

## 2. Implementado pero NO VERIFICADO

No se declaran PASS. Requieren Xcode, dispositivo físico, red o backend reales.

| Capacidad | Cómo se verifica |
|---|---|
| CI de la migración a Phosphor (ADR-0052) y de la configuración única (ADR-0053) en Android, iOS y wasmJs | ejecución de CI pendiente de confirmación; `AqIconMappingTest` + `verifyProductIconCatalog` |
| Runtime iOS (arranque, render, claro/oscuro, fuente al 150 %, Inter y avisos de licencia en el bundle) | [OPERATIONS.md](OPERATIONS.md) (checklist iOS) |
| Pruebas instrumentadas Android (`instrumented-tests`) | job no bloqueante y no verde: persisten fallos en recorrido de permisos/cámara, acceso a destinos demo, restauración del formulario, capturas del emulador y clicables de S01 sin nombre accesible. No se afirma validación en dispositivo físico |
| Sombra exacta en iOS y wasmJs (ADR-0062 §5): sigue el fallback `Modifier.shadow` y las excepciones E-21/E-22 | `:core:ui:compileKotlinIosSimulatorArm64` (sin Xcode) y `:core:ui:compileKotlinWasmJs` (compila, pero con el fallback) |
| Pruebas instrumentadas de sombras | `:core:ui:connectedDebugAndroidTest`: no existe carpeta `androidTest` en `core:ui` ni emulador en este entorno |
| Insets horizontales en dispositivo (notch, rotación) | verificación en dispositivo |
| TalkBack/VoiceOver interactivo; cámara, foco nativo y movimiento en dispositivo; predictive back en Android 14+ | [QUALITY.md](QUALITY.md) §5 |
| Photo Picker y selector PDF en dispositivo (Android/iOS) | elegir un archivo en S02 → llega al diálogo «Comprobante recibido» |
| Prompt biométrico sobre hardware | abrir la app con PIN configurado en un dispositivo con biometría: el éxito desbloquea; el fallo o la cancelación mantienen el bloqueo |
| Flujos de importación con fallos parciales en dispositivo | revisión manual |
| `NavigationRail` en tablet/plegable | render en hardware real |
| Revisión estética de la galería en dispositivo | abrir `feature/destinations/presentation/build/captures/gallery/index.html` |
| Distribución del lab web (`:core:ui-lab:wasmJsBrowserDistribution`) | requiere `yarn` y red para `kotlinWasmYarnSetup` |
| Supabase acceptance (JDBC) y sincronización real (subida/bajada) | `:supabase:acceptance:test` con `DATABASE_URL` y un proyecto Supabase con cuenta real |

## 3. Límites conocidos (decisiones, no defectos)

- Gracia de bloqueo de 120 s (`ExternalFlowGraceMillis`): si el sistema destruye el proceso fuera de la gracia, el borrador en memoria se pierde.
- `FLAG_SECURE` no implementado (ADR-0009, propuesto): las pantallas sensibles admiten capturas; implementarlo bloquea también las capturas del QR.
- Paginación local de 50 en 50, sin cambios.
- Divisor decorativo y borde de superficie son tokens de la capa de color, válidos como separadores; los límites funcionales siguen ≥ 3:1 (contrato §4.4).
- Cuerpo a 14 sp (contrato §5; mínimo absoluto 11 sp): a 360 dp y 150 % de fuente los desbordamientos se resuelven con layout, nunca bajando la escala. Al 200 % la capacidad se conserva pero queda fuera de la verificación automática (ADR-0007) y requiere revisión manual.
- Glifos «Editar», «Compartir» y «Mostrar QR» sin icono asignado: esas acciones de barra superior van como acción de texto con su descripción accesible.
- El contraste NO textual de algunos acentos de contexto contra el fondo del tema es < 3:1 (contrato §4.2): se aceptan como identidad de dato, siempre con texto legible.
- Autofill de credenciales: `KeyboardOptions.contentType` no existe en Compose 1.8.2; el autofill funciona por `keyboardType` Email/Password.
- Licencia: Moon se distribuye bajo MIT (Yolo Group); el aviso va en `androidApp/third-party-notices/`. La familia Inter se mantiene porque Averta Std (fuente de Moon) es comercial.

## 4. Pendientes conocidos

- **Área táctil de 48 dp en `AqChip`:** diferida. Ampliarla con `defaultMinSize(minHeight = ControlMinSize)` rompe `verifySpecConformance` (chip md = 40 dp exacto, tolerancia 0 dp en `SpecRenderedTest`) y `AqAccessibilityContractTest`; requiere un ADR y modificar el fixture del chip en la spec.
- **Insets horizontales en `AqScreen`:** `windowInsetsPadding` con `WindowInsets.systemBars`/`displayCutout` no está disponible en `commonMain` de KMP; no implementado.
- **Share Extension de iOS:** no implementada; el bloque «Desde otra app» de S02 no se muestra en iOS hasta que exista (`supportsShareExtension = false`, ADR-0037). Bloqueo: el proyecto Xcode no está versionado (política en `iosApp/README.md`) y crear el target exige Xcode y firma.

## 5. No implementado (alcance declarado, no defecto)

- **Cifrado de datos en reposo.** El PIN es una puerta de acceso local (verificador PBKDF2 con sal), no una clave derivada de los datos. Almacenamiento: colecciones en `SharedPreferences` (JSON, `allowBackup=false`) y bytes de comprobantes en `filesDir`/`Application Support`, sin cifrar. Un cifrado seguro requiere clave envuelta por Keystore/Keychain (no derivada del PIN), re-cifrado al cambiar la protección y doble lectura durante la migración de datos en claro.
- **Vínculo explícito perfil local ↔ cuenta remota.** «Cuenta y respaldo» permite entrar y salir sin borrar datos locales, pero no existe el enlace perfil↔cuenta con semántica de respaldo por dispositivo.
- **Canal de recuperación del PIN.** Olvidar el PIN no tiene recuperación en la app; restablecer la protección solo es posible con la app desbloqueada.

## 6. Bloqueos externos

- **Producción Android:** la firma de release requiere keystore y variables `ANDROID_KEYSTORE_*`; sin ellas el build de release falla en configuración (ver [OPERATIONS.md](OPERATIONS.md)). El ensamblado de release del gate es un candidato con firma de debug (`-PallowDebugSigningForRc=true`), no una firma de producción.
- **Google Play:** la publicación requiere icono, capturas, descripciones, política de privacidad y formulario Data Safety (ver [OPERATIONS.md](OPERATIONS.md)).

## 7. Convenciones vigentes del spec

- `AqButton(fullWidth = true)` llena el ancho disponible del padre; el alto visual sigue el tamaño del spec y el target táctil se mantiene separado.
- `AqTextInput` md conserva 40 dp de caja visual; el wrapper de toque alcanza 48 dp sin expandir el borde visible.
- `AqDropdown` es un menú anclado; el campo select cerrado es `AqSelect` (Figma v1), con `AqCombobox` para selección con búsqueda. `AqPagination`, `AqSidebar` y `AqLeaderboard` cubren el resto del catálogo Figma v1.
- Etiqueta de campo: flotante dentro de la caja solo en `AqTextInputSize.Xl`; en sm/md/lg la etiqueta es texto separado encima del campo (`Input Label`, gap 8 — 4 en sm). La etiqueta es visual; el nombre accesible lo porta el `contentDescription` del campo.
- `AqSwitch(labelFirst = true)` pone la etiqueta a la izquierda y el control a la derecha (fila de ajuste); el defecto mantiene pista + etiqueta.
- No se crean wrappers `AqMoon*` ni se reintroducen símbolos visuales legacy.
- `AqToast` dura 3 000 ms (`displayDuration` por defecto, ADR-0063); el spec aporta el comportamiento de animación y separación.
- Las composiciones del spec usan nombres propios de Agenda QR y componentes de `core/ui`.
- La fuente normativa actual es `docs/05-design-system/README.md`; el historial de decisiones anteriores se conserva en Git.
