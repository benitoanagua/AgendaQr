# ADR-0061 — Corrección de sombras y defectos relacionados del UI kit (core/ui)

**Estado:** ACEPTADO — 2026-12-09  
**Relacionado:** ADR-0063, ADR-0051, ADR-0054, ADR-0060.  
**Enmendado por:** ADR-0062 (corrección de doble conversión radio→sigma, doble
offsetY, signo invertido de spread en squircles, estilo plano en tarjetas
estáticas y borde de 1 dp en flotantes de tema oscuro). Las secciones 2.2,
2.3 y 4 de este ADR quedan enmendadas por ADR-0062.  
**Modifica:** `core/ui/src/commonMain/.../theme/AqShadowPlatform*.kt`,
`core/ui/src/{androidMain,iosMain,wasmJsMain}/.../theme/AqShadowPlatform.*.kt`,
`core/ui/src/commonMain/.../theme/AqPinShadowPlatform.kt`,
`core/ui/src/androidMain/.../theme/AqPinShadowPlatform.android.kt`,
`core/ui/src/commonMain/.../components/AqDropdown.kt`,
`core/ui/src/commonMain/.../components/AqPopover.kt`,
`core/ui/src/commonMain/.../components/AqSelect.kt`,
`core/ui/src/commonMain/.../components/AqAnchoredPopup.kt`,
`core/ui/src/commonMain/.../components/AqOverlay.kt`,
`core/ui/src/commonMain/.../components/AqChip.kt`,
`core/ui/src/commonMain/.../components/AqScreen.kt`,
`core/ui/src/commonMain/.../components/AqButtons.kt`.

## 1. Contexto

La fase 1 de sombras del UI kit detectó varios defectos estáticos (no cubiertos por pruebas porque Robolectric no rasteriza blur ni Popups):

- **1.1 Android: doble conversión radio→sigma.** `aqShadowPlatform.android.kt`
  pasaba `blur*0.57735f + 0.5f` a `BlurMaskFilter(radius, ...)`, cuyo constructor
  ya convierte radio→sigma internamente (`0.57735*radius + 0.5`). El desenfoque
  quedaba al ~58 % del definido en el spec original.
- **1.2 Geometría común con `spread` correcto.** Las squircles llegan como
  `Outline.Generic`; el actual de Android descartaba el `spread` negativo en ese
  caso. La capa Sm.light[1] (`blur 6, offsetY 6, spread -6`) se veía más ancha de
  lo que define Moon.
- **1.3 Cache de `Paint` y `MaskFilter`.** Se creaban por capa y por frame en
  `drawBehind`.
- **1.4 iOS y wasmJs.** Usaban `Modifier.shadow(elevation = blur)` por capa,
  ignorando offset y spread (excepciones E-21/E-22).
- **1.5 Popups (Dropdown, Popover, Select/Combobox).** La tarjeta se renderiza
  dentro de un `Popup` que mide lo mismo que el contenido y recorta lo que se
  dibuja fuera (la sombra).
- **1.6 Drawer.** El panel usaba `.clip(drawerShape).aqShadow(...)`; todo lo que
  va después de `clip` se recorta, incluida la sombra.
- **1.7 AqProgressPin.** `aqPinShadowPlatform.android.kt` usaba un degradado
  radial con la excusa de Robolectric; esa aproximación se ejecutaba en
  producción.

## 2. Decisión

### 2.1 Corrección sigma (1.1)

Se pasa `layer.blur.toPx()` directamente como radio de `BlurMaskFilter` (el
constructor aplica la conversión internamente). Se define en common un helper
único compartido por las tres plataformas:

```kotlin
internal fun aqShadowSigmaPx(blurPx: Float): Float = 0.57735f * blurPx + 0.5f
```

que es idéntico al algoritmo de conversión radio→sigma de la referencia de sombra. Se añade test
unitario común que fija la fórmula.

Efecto visual: las sombras de Android ahora son ~1.7x más difusas (se corrigió
el ~58 % previo).

### 2.2 Geometría común con `spread` (1.2)

Se añade `internal fun AqShadowLayer.outlinePath(shape, size, layoutDirection,
density): Path` en commonMain que devuelve el path de la sombra ya desplazado
por `offsetY` y contraído/expandido por `spread`:
- Rectangle y Rounded: ajusta el rect y los radios (spread negativo reduce el
  radio, piso en 0, como `BoxShadow` de la referencia de sombra).
- Generic (squircles): vuelve a pedir `shape.createOutline` con
  `size - 2*spread` por eje y traslada el path `spread` en x e y. Nunca se
  contrae un `Path` directamente.

Cada actual (Android, iOS, wasm) solo pinta ese Path con blur. Se elimina la
lógica duplicada por tipo de Outline del actual de Android.

### 2.3 Cachear `Paint` y `MaskFilter` (1.3)

Android crea el `Paint` y el `BlurMaskFilter` una vez por combinación de
capas y densidad (`remember(layers, density)`) y los reutiliza por frame.
El `Path` se recalcula cuando cambia `size`. Sin cambio del resultado visual.

### 2.4 Sombra exacta en iOS y wasmJs (1.4)

Se implementa el actual con `drawBehind` sobre el canvas nativo de Skia
(`org.jetbrains.skia.Canvas`): `Paint` de Skia con
`maskFilter = MaskFilter.makeBlur(FilterBlurMode.NORMAL,
aqShadowSigmaPx(blurPx))`, color negro con el alfa de la capa, y dibujo del
Path de 2.2.

**Estado de verificación:** no se pudo compilar/verificar el target Kotlin
Native ni wasm en este entorno (errores de toolchain no capturables por el
entorno de ejecución). Por lo tanto:
- Las excepciones **E-21** (`AqShadowPlatform.ios.kt`) y **E-22**
  (`AqShadowPlatform.wasmJs.kt`) se **mantienen** (no se retiran del gate ni
  del contrato normativo).
- iOS y wasmJs conservan el fallback por elevación de `Modifier.shadow`
  (código original) para que el build compile.
- Se marca como **NO VERIFICADO** en STATE.md. Cuando se disponga de Xcode /
  toolchain wasm, se reemplaza por la implementación Skia de este ADR y se
  evalúa el retiro de E-21/E-22.

### 2.5 Margen de sombra en popups (1.5)

Se añade `internal fun aqShadowBleed(level: AqShadow, density: Density): Dp`
(`máximo(blur + |offsetY|)` entre todas las capas, claro y oscuro, toma el
mayor).

Dentro del `Popup`, la tarjeta se envuelve con `padding(bleed)`. Se compensa
en `AqCenteredAnchorPositionProvider` (gap y posición) y en el cálculo de ancho
máximo de `AqAnchoredPopup` (`aqAnchorMaxWidthDp` resta el `bleedDp`) para que
la tarjeta quede exactamente donde estaba y no cambie su ancho visible. El
`testTag` queda en la tarjeta, no en el margen.

`AqTooltip` no vive en un `Popup` (se pinta como overlay normal dentro de un
`Box`), por lo que no se toca.

### 2.6 Orden del Drawer (1.6)

En `AqOverlay.kt` el panel del cajón pasa de
`.clip(drawerShape).aqShadow(...).background(...)` a
`.aqShadow(...) → .clip(...) → .background(...)`, como en `AqAccordion`. Así
la sombra hacia el contenido se ve y el scrim no la tapa.

`AqSwitch` no se toca: el recorte del pulgar es intencional (ADR-0051/0054).

### 2.7 Sombra del AqProgressPin (1.7)

`aqPinShadowPlatform.android.kt` se reemplaza por la sombra real: path unión
(círculo + triángulo) pintado con `BlurMaskFilter` (sigma =
`aqShadowSigmaPx(ProgressPinShadowBlur)`), desplazamiento de
`ProgressPinShadowOffset` y alfa de `ProgressPinShadowAlpha`. Los tests
Robolectric del pin no dependen de que el blur se rasterice (no hay test que
compare el degradado).

### 2.8 Excepciones retiradas o mantenidas

- **Mantenidas:** E-21 (iOS) y E-22 (wasmJs) se conservan en el gate y en el
  contrato normativo (`docs/05-design-system/00-contrato-normativo-diseno.md`)
  porque la sombra exacta de estas plataformas no se pudo verificar en este
  entorno.
- **No retiradas:** no se modifica `verifyMoonFidelityCoverage` ni sus fixtures
  por este motivo.

## 3. Consecuencias

- Las sombras de Android ahora son ~1.7x más difusas (se corrigió el doble
  conversión radio→sigma que las dejaba al ~58 %).
- Las capas de sombra (blur, offset, spread, alfa) son idénticas en las tres
  plataformas donde se implementa la sombra exacta (Android).
- Los popups (Dropdown, Popover, Combobox) ya no recortan la sombra.
- La sombra del Drawer hacia el contenido se ve.
- La sombra del ProgressPin usa blur real en Android (producción), no solo un
  degradado aproximado.

## 4. DECISIÓN PENDIENTE (no implementada en esta tarea)

En tema oscuro la elevación casi no se percibe: las sombras son negras, el
fondo es #000, y Dropdown, Popover, Select y Toast usan `Background` (#000)
sin borde; solo Tooltip lleva borde. Se redactan dos opciones para decisión de
producto, sin cambiar colores en esta tarea:

- **(A)** Borde de 1 dp `AqColor.Border` en todos los flotantes en oscuro.
- **(B)** Fondo `surfaceContainerHigh` + borde en oscuro en los flotantes.

Se incluyen capturas comparativas como nota pendiente (deben tomarse con el
Component Lab o en dispositivo, porque Robolectric no rasteriza blur ni
Popups). Queda fuera de alcance de esta tarea.

## 5. Fuera de alcance

No se reabre el contraste de divisores y bordes `beerus` (ADR-0060, ya
decidido).
