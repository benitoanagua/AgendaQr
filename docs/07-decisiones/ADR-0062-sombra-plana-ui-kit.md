# ADR-0062 — Sombras del UI kit: corrección y estilo plano en superficies estáticas

**Estado:** ACEPTADO — 2026-12-09
**Relacionado:** ADR-0051, ADR-0054, ADR-0060, ADR-0063.
**Absorbe** la decisión previa de corrección de sombras, ya retirada.

## Contexto

La sombra exacta del spec en `core/ui` tenía defectos que las pruebas Robolectric no detectan (no rasteriza blur ni Popups), las tarjetas estáticas llevaban sombra —rompiendo el estilo casi flat del producto— y en tema oscuro, con fondo `#000`, la elevación casi no se percibía.

## Decisión

### 1. Geometría de sombra (Android, referencia)

- `BlurMaskFilter` recibe `layer.blur.toPx()` directamente: su constructor ya convierte radio→sigma; no se pre-convierte. El helper común `aqShadowSigmaPx(blurPx) = 0,57735 · blurPx + 0,5` queda para los pintores Skia.
- `AqShadowLayer.outlinePath` es la única fuente de la silueta: aplica `offsetY` una sola vez y `spread` con el signo correcto (negativo encoge). En squircles (`Outline.Generic`) vuelve a pedir el outline con `size + 2·spread`. El pintor de Android no vuelve a trasladar el canvas.
- `Paint` y `MaskFilter` se cachean por combinación de capas y densidad.
- `AqShadowGeometryTest` cubre las capas Sm, Md, Lg y Xl en claro y oscuro.

### 2. Sombra solo en capas flotantes

- Llevan sombra: dropdown, popover, select/combobox, tooltip, toast, drawer, modal, bottom sheet, pull-to-refresh, progress pin y el acordeón (la define el spec).
- Las tarjetas de contenido en pantallas son **planas**: fondo `AqColor.Surface` + borde de 1 dp `AqColor.Border` con la misma squircle (`Modifier.aqFlatCard`; excepción E-32).

### 3. Flotantes en tema oscuro

Dropdown, popover, select/combobox y toast llevan borde de 1 dp `AqColor.Border` en tema oscuro (el tooltip ya lo tenía); el borde no cambia la caja medida. Excepciones E-33 (dropdown), E-34 (popover), E-35 (toast); el select usa E-23.

### 4. Popups y overlays

- Dentro de un `Popup`, la tarjeta se envuelve con un margen `aqShadowBleed(level)` (máx. `blur + |offsetY|`), compensado en la posición y el ancho máximo, para que la sombra no se recorte.
- En el drawer el orden es `aqShadow → clip → background`, de modo que ni el recorte ni el scrim tapan la sombra.
- `AqProgressPin` usa sombra real con `BlurMaskFilter` (unión círculo + triángulo).

### 5. iOS y wasmJs

Conservan el fallback por elevación (`Modifier.shadow`); las excepciones E-21 y E-22 se mantienen. La sombra exacta con Skia sigue pendiente y no está verificada (sin Xcode ni toolchain wasm): ver `STATE.md` §2.

## Consecuencias

Las sombras de Android son ~1,7× más difusas que antes de la corrección del doble sigma. Las tarjetas estáticas se leen en ambos temas por su borde, no por sombra. El contraste de divisores no se reabre (ADR-0060).
