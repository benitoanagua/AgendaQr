# Mapa de superficies y capturas

**Estado:** Generado — no editar a mano.

Este documento se renderiza desde `build-logic/src/main/kotlin/ScreenContractGate.kt` con `./gradlew generateScreenContractDoc`. `verifyScreenContract` falla si el archivo versionado difiere del contrato, de modo que la fuente estructurada y su lectura humana no pueden divergir.

La intención funcional y las reglas de producto viven en [`02-especificacion-ux-ui-v1.md`](02-especificacion-ux-ui-v1.md); los valores visuales, en [`COMPONENTS.md`](../05-design-system/COMPONENTS.md).

## Configuraciones de captura requeridas

- `light`
- `dark`

Las capturas se generan bajo demanda y no se versionan (ADR-0007). El esquema de nombre es `<superficie>--<estado>--<tema>.png`; el ancho único (360 dp) vive en el manifiesto y no se repite en el nombre. No se admite zoom, recorte ni viewport falso.

## Superficies

### S01 — Inicio

- superficie: `home`
- tipo: `Root`
- representa: `AppRoute.Home`, `DestinationRoute.List`
- fuente: `feature/destinations/presentation/src/commonMain/kotlin/com/agendaqr/destinations/presentation/HomeSurface.kt`
- capturas: `loading`, `empty`, `content`, `error`

### S02 — Añadir

- superficie: `add`
- tipo: `Inner`
- representa: `DestinationRoute.Add`
- fuente: `feature/destinations/presentation/src/commonMain/kotlin/com/agendaqr/destinations/presentation/AddDestinationScreen.kt`
- capturas: `content`

### S09 — Revisar QR

- superficie: `importreview`
- tipo: `Inner`
- representa: `DestinationRoute.ImportReview`
- fuente: `feature/destinations/presentation/src/commonMain/kotlin/com/agendaqr/destinations/presentation/ImportReviewScreen.kt`
- capturas: `content`

### destination-detail — Detalle de destino

- superficie: `destinationdetail`
- tipo: `Inner`
- representa: `DestinationRoute.Detail`
- fuente: `feature/destinations/presentation/src/commonMain/kotlin/com/agendaqr/destinations/presentation/DestinationDetailScreen.kt`
- capturas: `content`, `error`

### destination-edit — Editor de destino

- superficie: `destinationedit`
- tipo: `Inner`
- representa: `DestinationRoute.Edit`
- fuente: `feature/destinations/presentation/src/commonMain/kotlin/com/agendaqr/destinations/presentation/DestinationEditorScreen.kt`
- capturas: `content`

### qr-fullscreen — QR a pantalla completa

- superficie: `qrfullscreen`
- tipo: `Inner`
- representa: `DestinationRoute.FullscreenQr`
- fuente: `feature/destinations/presentation/src/commonMain/kotlin/com/agendaqr/destinations/presentation/AgendaQrPatterns.kt`
- capturas: `content`, `error`

### S04 — Buscar y resultados

- superficie: `search`
- tipo: `Root`
- representa: `AppRoute.Search`
- fuente: `feature/destinations/presentation/src/commonMain/kotlin/com/agendaqr/destinations/presentation/GlobalSearchScreen.kt`
- capturas: `empty`, `content`

### S06 — Contextos

- superficie: `contexts`
- tipo: `Root`
- representa: `AppRoute.Contexts`, `ContextRoute.List`
- fuente: `feature/destinations/presentation/src/commonMain/kotlin/com/agendaqr/destinations/presentation/ContextScreen.kt`
- capturas: `loading`, `empty`, `content`

### context-detail — Detalle de contexto

- superficie: `contextdetail`
- tipo: `Inner`
- representa: `ContextRoute.Detail`
- fuente: `feature/destinations/presentation/src/commonMain/kotlin/com/agendaqr/destinations/presentation/ContextScreen.kt`
- capturas: `content`, `empty`

### S07-list — Actividades

- superficie: `operations`
- tipo: `Root`
- representa: `AppRoute.Operations`, `OperationRoute.List`
- fuente: `feature/destinations/presentation/src/commonMain/kotlin/com/agendaqr/destinations/presentation/OperationListContent.kt`
- capturas: `empty`, `content`

### operation-detail — Detalle de actividad

- superficie: `operationdetail`
- tipo: `Inner`
- representa: `OperationRoute.Detail`
- fuente: `feature/destinations/presentation/src/commonMain/kotlin/com/agendaqr/destinations/presentation/OperationDetailScreen.kt`
- capturas: `content`

### S07 — Registrar actividad

- superficie: `operationeditor`
- tipo: `Inner`
- representa: `OperationRoute.New`, `OperationRoute.Edit`
- fuente: `feature/destinations/presentation/src/commonMain/kotlin/com/agendaqr/destinations/presentation/OperationEditorScreen.kt`
- capturas: `content`

### inbox — Comprobantes sin asociar

- superficie: `unassociated`
- tipo: `Inner`
- representa: `OperationRoute.Unassociated`
- fuente: `feature/destinations/presentation/src/commonMain/kotlin/com/agendaqr/destinations/presentation/UnassociatedScreen.kt`
- capturas: `empty`, `content`

### S08 — Seleccionar contexto

- superficie: `contextpicker`
- tipo: `Overlay`
- fuente: `feature/destinations/presentation/src/commonMain/kotlin/com/agendaqr/destinations/presentation/ContextPickerDialog.kt`
- capturas: `selection`, `empty`

### S10 — Revisar comprobante recibido

- superficie: `receipt-review`
- tipo: `Overlay`
- representa: `OperationRoute.ReceiptReview`
- fuente: `feature/destinations/presentation/src/commonMain/kotlin/com/agendaqr/destinations/presentation/ReceiptReviewScreen.kt`
- capturas: `content`, `error`

### S11 — Resolución de ambigüedad de comprobante

- superficie: `receipt-ambiguity`
- tipo: `Overlay`
- representa: `OperationRoute.ReceiptAmbiguity`
- fuente: `feature/destinations/presentation/src/commonMain/kotlin/com/agendaqr/destinations/presentation/ReceiptAmbiguityScreen.kt`
- capturas: `content`, `error`

### S12 — Resultado de importación masiva

- superficie: `importbatch`
- tipo: `Root`
- representa: `AppRoute.ImportBatch`
- fuente: `feature/destinations/presentation/src/commonMain/kotlin/com/agendaqr/destinations/presentation/ImportBatchScreen.kt`
- capturas: `review`, `error`, `saved`

### S00 — Acceso local

- superficie: `localaccess`
- tipo: `Platform`
- fuente: `feature/destinations/presentation/src/commonMain/kotlin/com/agendaqr/destinations/presentation/LocalOnboardingScreen.kt`
- capturas: 

### S03 — Cámara

- superficie: `camera`
- tipo: `Platform`
- fuente: `feature/destinations/presentation/src/androidMain/kotlin/com/agendaqr/destinations/presentation/QrImportControls.android.kt`
- capturas: 

