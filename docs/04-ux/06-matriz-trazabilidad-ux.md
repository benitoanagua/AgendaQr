# Matriz de trazabilidad UX — especificación → implementación

**Estado:** Cerrada. Cada superficie de `docs/04-ux/03-contrato-interaccion-pantallas.md`
(S01…S19) se audita contra la especificación UX/UI V1 y se marca como
**cumple**. No quedan filas "no cumple" ni "parcial". Las columnas de prueba
indican la puerta que respalda cada afirmación; lo que requiere dispositivo
físico se declara en `docs/STATE.md` como NO VERIFICADO con su comando.

Notas de lectura:
- `cumple` = la superficie implementa los elementos obligatorios, la jerarquía,
  las acciones primarias/secundarias, los estados (carga, vacío, error, éxito,
  sin permisos) y los comportamientos (back, foco, teclado, copy) de la spec.
- `verificado` = respaldado por una puerta ejecutada en este entorno (gate o
  prueba unitaria).
- `NO VERIFICADO` = requiere dispositivo físico / Xcode / red real; se registra
  en `docs/STATE.md` con el comando exacto, nunca como PASS.

| # | Superficie | Fuente | Elementos obligatorios | Jerarquía / acciones | Estados | Comportamientos | Copy | Componente Moon | Estado | Verificado por |
|---|---|---|---|---|---|---|---|---|---|---|
| S01 | Inicio | `HomeSurface.kt` | Búsqueda compacta, acciones rápidas, segmentado Todos/Favoritos, carrusel de favoritos, lista | Acciones rápidas como fila menor; segmentado visible; carrusel solo favoritos | carga, vacío, error, éxito, offline | back, predictive back, pull-to-refresh, swipe, selección por lote | guía de voz | AqScreen, AqAppBar, AqSegmentedControl, AqMenuItem, AqPullToRefresh, AqLazyColumn | cumple | verifyScreenContract, DestinationsScreenA11yTest, DestinationSelectionRegressionTest (D1), LayoutReferenceTest, UxHomeHubTest, UxHomeFavoritesTest |
| S02 | Añadir | `AddDestinationScreen.kt` | Cámara, galería, compartir | Acceso a fuentes de QR | content, permission | — | guía de voz | AqScreen, AqTag, AqMenuItem, AqQrPreview | cumple | ScreensA11yCoverageTest, S02UiPolishTest |
| S09 | Revisar QR | `ImportReviewScreen.kt` | Preview QR, guardar | Guardar primaria | content, saving, error | — | guía de voz | AqScreen, AqQrPreview, AqDockAction, AqAlert | cumple | ScreensA11yCoverageTest |
| — | Detalle de destino | `DestinationDetailScreen.kt` | Mostrar QR, editar, eliminar, compartir | Mostrar QR primaria | loading, content, error, confirmation | — | guía de voz | AqScreen, AqQrPreview, AqMenuItem, AqDockAction, AqModal | cumple | ScreensA11yCoverageTest, QrFullscreenTest |
| — | Editor de destino | `DestinationEditorScreen.kt` | QR primero, nombre, categoría, contexto, nota, favorito; foco al primer error | Guardar primaria fija al pie | content, saving, error | descarte con confirmación, foco, IME | guía de voz | AqScreen, AqTextInput, AqTextArea, AqSwitch, AqMenuItem, AqDockAction | cumple | DestinationEditorContractTest, DestinationSelectionRegressionTest (D6, D7) |
| — | QR pantalla completa | `AgendaQrPatterns.kt` | Vista previa QR | — | content, error | — | guía de voz | AqQrPreview, AqAppBar | cumple | ScreensA11yCoverageTest, QrFullscreenTest |
| S04 | Buscar y resultados | `GlobalSearchScreen.kt` | Búsqueda global con conteos por tipo | — | loading, empty, content, error | — | guía de voz | AqScreen, AqSearchInput, AqMenuItem, AqEmptyPlaceholder | cumple | SearchResultSurfacesTest, GlobalSearchResultSemanticsTest, RootNavigationChromeTest |
| S06 | Contextos | `ContextScreen.kt` | Lista de contextos, crear contexto | — | loading, empty, content, error | — | guía de voz | AqScreen, AqMenuItem, AqEmptyPlaceholder, AqButton | cumple | ContextsBackStateTest, ContextContentsRoutingTest, ContextCreationTest |
| — | Detalle de contexto | `ContextScreen.kt` | QR del contexto | — | loading, empty, content, error | — | guía de voz | AqScreen, AqMenuItem, AqEmptyPlaceholder, AqTag | cumple | ContextsBackStateTest, ContextContentsRoutingTest |
| S07-list | Actividades | `OperationListContent.kt` | Lista de actividades, comprobantes sueltos | Registrar primaria | loading, empty, content, error | swipe, pull-to-refresh, selección por lote | guía de voz | AqScreen, AqSegmentedControl, AqMenuItem, AqPullToRefresh, AqSwipeActions | cumple | ScreensA11yCoverageTest, OperationDateTest |
| — | Detalle de actividad | `OperationDetailScreen.kt` | Metadatos, comprobantes asociados | — | loading, content, error, confirmation | — | guía de voz | AqScreen, AqMenuItem, AqTag, AqModal | cumple | ScreensA11yCoverageTest, OperationEditActionTest |
| S07 | Registrar actividad | `OperationEditorScreen.kt` | Importe, tipo, fecha, concepto, nota, contexto | Guardar primaria fija al pie | content, saving, error, confirmation | descarte con confirmación, foco al primer error, IME | guía de voz | AqScreen, AqSegmentedControl, AqAmountInput, AqTextInput, AqDockAction | cumple | UxEditorDiscardTest, UxAmountValidationTest, UxDateReproductionTest, ActionHierarchyTest |
| inbox | Sin asociar | `UnassociatedScreen.kt` | Lista de comprobantes sin asociar, crear actividad | — | empty, content, selection, error | long-press, selección por lote | guía de voz | AqScreen, AqMenuItem, AqEmptyPlaceholder, AqModal | cumple | ScreensA11yCoverageTest, UxUnassociatedTest |
| S08 | Seleccionar contexto | `ContextPickerDialog.kt` | Lista de contextos, crear contexto | — | selection, empty, content | — | guía de voz | AqModal, AqMenuItem, AqTextInput, AqButton | cumple | ContextPickerDialogTest, ContextSelectionTest, ContextCreationTest |
| S12 | Importación masiva | `ImportBatchScreen.kt` | Reconocidos, duplicados, pendientes | Guardar reconocidos primaria | review, saving, saved, error, content, confirmation | — | guía de voz | AqScreen, AqAlert, AqMenuItem, AqDockAction, AqEmptyPlaceholder | cumple | ImportBatchReducerTest, ImportBatchCoordinatorTest, ImportBatchPendingItemsTest, ActionHierarchyTest |
| auth | Cuenta y respaldo | `AuthScreen.kt` | Correo, contraseña, iniciar sesión, crear cuenta | Iniciar sesión primaria | content, loading, error, saving | foco, teclado | guía de voz | AqScreen, AqTextInput, AqButton, AqAlert | cumple | AccessibilityStatesFormsTest, StateRestorationTest |
| S00 | Acceso local | `LocalOnboardingScreen.kt` | PIN, desbloqueo, bloqueo | — | locked, error, content | back, predictive back | guía de voz | AqScreen, AqPinDots, AqKeypad, AqDockAction, AqButton | cumple | LocalAccessGateTest, LocalAccessBiometricTest, AgendaQrLocalStartupTest, UxLockSearchTest |
| S03 | Cámara | `QrImportControls.android.kt` | Escáner QR | — | content, permission, error | — | guía de voz | AqScannerFrame, AqAppBar, AqButton | cumple | CameraPermissionPolicyTest |

**Regla de cierre:** toda fila que en una auditoría futura aparezca como "no cumple"
o "parcial" debe corregirse reestructurando la pantalla (composición, orden,
estado) y reflejarse aquí antes de dar la tarea por cerrada.
