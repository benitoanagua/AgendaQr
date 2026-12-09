# ADR-0062 — Corrección de sombras y estilo plano del UI kit (core/ui)

**Estado:** ACEPTADO — 2026-12-09  
**Relacionado:** ADR-0063, ADR-0060, ADR-0061 (enmendado por esta ADR).  
**Modifica:** `core/ui/src/commonMain/.../theme/AqShadowPlatform*.kt`,  
`core/ui/src/androidMain/.../theme/AqShadowPlatform.android.kt`,  
`core/ui/src/commonMain/.../components/AqDropdown.kt`, `AqPopover.kt`, `AqSelect.kt`,  
`core/ui/src/commonMain/.../components/AqOverlay.kt`, `AqProgressPin.kt`,  
`core/ui/src/commonMain/.../components/AqChip.kt`, `AqScreen.kt`, `AqButtons.kt`,  
`feature/destinations/presentation/.../AqChip.kt`, `AqOverlay.kt` (feature),  
`feature/destinations/presentation/.../AgendaQrPatterns.kt` (nuevo).

## 1. Contexto

ADR-0061 introdujo la sombra exacta del spec en `core/ui`, pero dos defectos de
implementación quedaron en el código:

1. **Doble conversión radio→sigma en Android:** `AqShadowPlatform.android.kt`
   pasaba `blur*0.57735f + 0.5f` a `BlurMaskFilter(radius, ...)`, cuyo
   constructor ya convierte radio→sigma internamente (`0.57735*radius + 0.5`),
   por lo que el desenfoque quedaba al ~58 % del definido en el spec/Flutter.
2. **Doble aplicación del offset (offsetY):** `aqShadowLayer.outlinePath`
   ya incorpora `offsetY` al path, pero el actual de Android volvía a hacer
   `canvas.translate(0f, offsetY)`, aplicando el desplazamiento dos veces.
3. **Signo invertido de spread en squircles (Outline.Generic):** se usaba
   `size - 2*spread` y se translucía `spread`, de modo que un `spread` negativo
   agrandaba la silueta en lugar de encogerla.
4. **Sombras en tarjetas estáticas:** tarjetas de contenido en pantallas
   (p. ej. `ImportBatchSections.kt`, `AqOverlay.kt` Drawer) usaban `aqShadow`
   sobre superficies estáticas, rompiendo el estilo casi flat.

Además, ADR-0061 §4 dejaba una decisión pendiente sobre la elevación en
tema oscuro.

## 2. Decisión

### 2.1 Corrección de la geometría de sombra

- **Android:** `aqShadowPlatform.android.kt` pasa ahora `layer.blur.toPx()`
  directamente como radio de `BlurMaskFilter` (el constructor ya aplica la
  conversión `sigma = 0.57735 * radius + 0.5`). Se elimina la pre-conversión
  duplicada.
- **Geometría común:** `AqShadowLayer.outlinePath` (en `AqShadowPlatform.kt`)
  incorpora `offsetY` una sola vez en el path. El actual de Android ya no
  traduce el canvas por `offsetY`.
- **Spread de squircles:** `outlinePath` usa `size + 2*spread` (spread negativo
  encoge) y traslada `-spread` en x e `-spread + offsetY` en y, de modo que
  el path quede centrado sobre la silueta reducida/expandida. Se extrae a
  `aqShadowLayerPaths` y `aqShadowLayerGenericBounds` como funciones puras
  testeables sin canvas nativo.
- **Tests:** `AqShadowGeometryTest` (androidUnitTest) verifica Rectangle,
  Rounded y Generic (squircle `AqSquircles.SurfaceLg`) para las capas Sm,
  Md, Lg, Xl de claro y oscuro, incluyendo la regresión explícita de
  `Sm.light[1]` (blur 6, offsetY 6, spread -6 sobre 100×40 dp → path 88×28 dp
  desplazado (6, 12) dp).

### 2.2 Estilo casi flat en superficies estáticas

Las sombras quedan SOLO para capas flotantes (dropdown, popover, select /
combobox, tooltip, toast, drawer, modal, bottom sheet, pull-to-refresh,
progress pin) y para los componentes del spec que las definen por diseño
(acordeón). Las tarjetas de contenido en pantallas NO llevan sombra: usan
fondo tonal `AqColor.Surface` + borde de 1 dp `AqColor.Border` y la misma
squircle.

Se añade `Modifier.aqFlatCard(shape, padding)` en
`AqAnchoredPopup.kt` (feature/destinations/presentation) y se usa en
`AqChip.kt`, `AqOverlay.kt` (Drawer), `ImportBatchSections.kt` y
`OperationDetailScreen.kt`, sustituyendo el uso de `aqShadow` sobre
tarjetas estáticas. El borde de 1 dp `AqColor.Border` ya estaba registrado
como excepción para `AqChip.kt` (E-17), `AqOverlay.kt` (E-16) y
`AqProgressPin.kt` (E-19); se añade `E-32: border:AqAgendaQrPatterns.kt`
para el nuevo contenedor.

### 2.3 Sombra en tema oscuro (decisión de ADR-0061 §4)

Se adopta la **opción A**: borde de 1 dp `AqColor.Border` en los flotantes en
tema oscuro que usan `Background` sin borde (Dropdown, Popover, Select /
Combobox, Toast; Tooltip ya lo lleva). El borde se aplica mediante
`Modifier.border(...)` condicionado a `LocalAqColorScheme.current ==
DarkAqColorScheme`. El borde no cambia la caja medida (se pinta dentro de
la superficie existente).

Se añaden las excepciones de borde:
- `E-33: border:AqDropdown.kt`
- `E-34: border:AqPopover.kt`
- `E-35: border:AqToast.kt`

(`AqSelect.kt` ya contaba con `E-23`.)

### 2.4 Excepciones retiradas o mantenidas

- **Mantenidas:** E-21 (iOS) y E-22 (wasmJs) se conservan porque la sombra
  exacta Skia no se pudo verificar en este entorno (sin Xcode / toolchain
  wasm).
- **Añadidas:** E-32 (fondo plano), E-33/E-34/E-35 (borde oscuro flotante).

## 3. Consecuencias

- Las sombras de Android ahora son ~1.7x más difusas (se corrigió el doble
  conversión radio→sigma que las dejaba al ~58 %).
- Los popups (Dropdown, Popover, Combobox) ya no recortan la sombra.
- Las tarjetas de contenido en pantallas ya no llevan sombra: usan fondo
  `AqColor.Surface` + borde `AqColor.Border` de 1 dp, visible en ambos temas.
- En tema oscuro, los flotantes (Dropdown, Popover, Select, Toast) llevan
  borde de 1 dp `AqColor.Border`, lo que los hace perceptibles sobre el
  fondo #000000.

## 4. DECISIÓN PENDIENTE (ninguna)

Todas las decisiones de ADR-0061 están resueltas: corrección sigma, geometría
común, margen de bleed, orden del Drawer, sombra exacta en Android (iOS/wasm
mantienen fallback E-21/E-22), orden del Drawer, sombra real del ProgressPin,
borde oscuro de flotantes (opción A), estilo flat en tarjetas estáticas.

## 5. Fuera de alcance

No se reabre el contraste de divisores y bordes `beerus` (ADR-0060, ya
decidido).
