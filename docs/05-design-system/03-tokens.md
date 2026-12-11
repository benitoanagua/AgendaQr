# Tokens del Design System (valores)

**Estado:** Normativo — fuente única de tokens (ADR-0063).
**Fuente máquina-legible:** [`spec/tokens.json`](spec/tokens.json) (tres capas DTCG: `ref`, `sys`, `comp`).
Este documento espeja `spec/tokens.json` y los valores de `core/ui/.../theme/AqTokens.kt` (capas `AqPalette`, `AqColorScheme`, `AqColor`).

## 1. Primitivas de color (capa `ref`)

| Primitiva | Valor | Notas |
|---|---|---|
| `brand` | #FF5C33CF | marca (idéntico claro/oscuro) |
| `teal` | #FF1BD29A | |
| `canvas` | #FFFFFFFF | fondo de página claro |
| `ink` | #FF000000 | texto primario claro |
| `line` | #FFDCDEE3 | borde y divisor claro |
| `hoverOverlay` | #0A000000 | superposición de hover, alfa 0,04 |
| `black` | #FF000000 | negro puro (glifo del pulgar del switch, sombra del pin) |
| `amber` | #FFFFB319 | |
| `rose` | #FFFF4E64 | |
| `green` | #FF49B356 | estado éxito, insignia de avatar |
| `red` | #FFD33030 | estado peligro (relleno) |
| `bronze` | #FFB3804A | |
| `umber` | #FF725550 | |
| `onBrand` | #FFFFFFFF | texto sobre marca |
| `scrim` | #8F000000 | velo de modal, alfa 0,56 |
| `tealSoft` | #FF95F1D5 | |
| `surface` | #FFF6F7F9 | superficie claro |
| `inkMuted` | #FF687083 | texto secundario claro |
| `qrCanvas` | #FFFFFFFF | QR siempre negro sobre blanco |

**Colores por tema (claro / oscuro):**

| Primitiva | Claro | Oscuro |
|---|---|---|
| `line` | #FFDCDEE3 | #FF292929 |
| `canvas` | #FFFFFFFF | #FF000000 |
| `surface` | #FFF6F7F9 | #FF1F1F1F |
| `ink` | #FF000000 | #FFFFFFFF |
| `inkMuted` | #FF687083 | #FF94989E |
| `hoverOverlay` | #0A000000 | #14FFFFFF |

**Colores derivados claro:**

| Derivado | Valor |
|---|---|
| `brandHover` | #FF512DB6 |
| `brandActive` | #FF46279D |
| `emphasisSurface` | #FFEBE7F9 |
| `emphasisSurfaceHover` | #FFDED6F5 |
| `selectionFill` | #FFDED6F5 |
| `surfaceHigh` | #FFECEDEF |
| `danger` | #FFBA2A2A |
| `dangerActive` | #FFA02424 |
| `dangerContainer` | #FFFBEEEE |
| `dangerDisabled` | #FFEDACAC |
| `success` | #FF2C6B34 |
| `successFill` | #FF337D3C |
| `successContainer` | #FFEDF7EE |
| `warning` | #FF805A0C |
| `warningContainer` | #FFFFF6E3 |
| `info` | #FF3448F0 |
| `infoContainer` | #FFEFF0FE |
| `brandDisabled` | #995C33CF (alfa 0,60) |
| `inkMutedDisabled` | #99687083 (alfa 0,60) |

**Colores derivados oscuro:**

| Derivado | Valor |
|---|---|
| `brandHover` | #FF6943D3 |
| `brandActive` | #FF7654D7 |
| `brandTextoOscuro` | #FFA58FE5 (al menos 5:1 sobre oscuro) |
| `emphasisSurface` | #FF2B2342 |
| `emphasisSurfaceHover` | #FF332557 |
| `selectionFill` | #FF372765 |
| `selectionSurface` | #FF302550 |
| `surfaceHighest` | #FF3A3A3A |
| `danger` | #FFFF7A8B |
| `dangerActive` | #FFBA2A2A |
| `dangerContainer` | #FF43272A |
| `dangerDisabled` | #FF6A1818 |
| `successContainer` | #FF263728 |
| `warningContainer` | #FF43371E |
| `info` | #FF8F9AF7 |
| `infoContainer` | #FF232749 |
| `inkMutedDisabled` | #9994989E (alfa 0,60) |

## 2. Roles semánticos (capa `sys`)

Cada tema (claro/oscuro) expone los 60 roles de `AqColorScheme`. Ejemplos clave:

| Rol | Claro | Oscuro | Origen |
|---|---|---|---|
| `background` | #FFFFFF canvas | #000000 canvas | `canvas` |
| `surface` | #FFF6F7F9 surface | #FF1F1F1F surface | `surface` |
| `surfaceSecondary` | #FFF6F7F9 surface | #FF1F1F1F surface | `surface` |
| `inputSurface` | #FFF6F7F9 surface | #FF1F1F1F surface | `surface` |
| `border` | #FFDCDEE3 line | #FF292929 line | `line` |
| `functionalBorder` | #FF687083 inkMuted | #FF94989E inkMuted | `inkMuted` (≥ 3:1, PV-03) |
| `divider` | #FFDCDEE3 line | #FF292929 line | `line` |
| `textPrimary` | #FF000000 ink | #FFFFFFFF ink | `ink` |
| `textSecondary` | #FF687083 inkMuted | #FF94989E inkMuted | `inkMuted` |
| `textPlaceholder` | #FF687083 inkMuted | #FF94989E inkMuted | `inkMuted` |
| `textTertiary` | #FF687083 inkMuted | #FF94989E inkMuted | = textSecondary (no hay tercer nivel, ADR-0060) |
| `brandFill` | #FF5C33CF brand | #FF5C33CF brand | `brand` |
| `brandFillHover` | #FF512DB6 | #FF6943D3 | derivado |
| `brandFillActive` | #FF46279D | #FF7654D7 | derivado |
| `brandFillSelected` | #FF5C33CF brand | #FF5C33CF brand | `brand` |
| `brandFillDisabled` | #995C33CF | #995C33CF | `brandDisabled` |
| `onBrandFill` | #FFFFFF onBrand | #FFFFFF onBrand | `onBrand` |
| `emphasisFill` | #FF5C33CF brand | #FF5C33CF brand | `brand` |
| `emphasisBorder` | #FF5C33CF brand | #FFA58FE5 | `brand` / `brandTextoOscuro` (PV-02) |
| `emphasisText` | #FF5C33CF brand | #FFA58FE5 | `brand` / `brandTextoOscuro` (PV-02) |
| `emphasisIcon` | #FF5C33CF brand | #FFA58FE5 | `brand` / `brandTextoOscuro` (PV-02) |
| `emphasisSurface` | #FFEBE7F9 | #FF2B2342 | derivado |
| `emphasisSurfaceHover` | #FFDED6F5 | #FF332557 | derivado |
| `link` | #FF5C33CF brand | #FFA58FE5 | `brand` / `brandTextoOscuro` (PV-02) |
| `focus` | #FF5C33CF brand | #FFA58FE5 | `brand` / `brandTextoOscuro` (PV-02) |
| `disabled` | #0A000000 (alfa 0,04) | #14FFFFFF (alfa 0,08) | `hoverOverlay` |
| `scrim` | #8F000000 scrim | #8F000000 scrim | `scrim` |
| `qrCanvas` | #FFFFFFFF | #FFFFFFFF | `qrCanvas` |

El resto de roles (`selection*`, `danger*`, `success*`, `warning*`, `info*`, `surfaceContainer*`, `componentActive`, `dangerActive/Disabled`, etc.) se listan en `spec/tokens.json` capa `sys` y se validan a AA en `AqSchemeTest` y `AqContrastPairsTest`.

## 3. Tipografía

Familia: **Inter 4.0 (SIL OFL 1.1)**, empaquetada como recursos multiplataforma y cargada desde `AqTheme`. Sustitución de Averta Std (comercial) por licencia (D-05).

| Rol | Tamaño / interlineado | Peso |
|---|---|---|
| `Heading3Xl` | 40 / 48 sp | semibold 600 |
| `Heading2Xl` | 32 / 40 sp | semibold 600 |
| `HeadingXl` | 24 / 32 sp | semibold 600 |
| `HeadingLg` | 18 / 24 sp | semibold 600 |
| `HeadingMd` | 16 / 20 sp | semibold 600 |
| `HeadingSm` | 14 / 20 sp | semibold 600 |
| `HeadingXs` | 12 / 16 sp | semibold 600 |
| `BodyLg` | 18 / 28 sp | regular 400 |
| `BodyMd` | 16 / 24 sp | regular 400 |
| `BodySm` | 14 / 20 sp | regular 400 |
| `BodyXs` | 12 / 16 sp | regular 400 |

**Roles de producto** (derivados de los anteriores, `AqTypography`):

| Rol | Definición | Uso |
|---|---|---|
| `Amount` | 32 / 40 sp, semibold 600, numerales tabulares (`tnum`) | cifra hero del importe (`AqAmountInput`, detalle) |
| `AmountSymbol` | 14 / 20 sp, bold 700 | símbolo de moneda junto al importe |
| `RowTitle` | `BodyMd` (16 / 24 sp) en semibold 600 | título de fila de lista |
| `Body` / `Label` / `Caption` | `BodySm` / `BodyMd` / `BodyXs` | cuerpo, etiqueta de campo, texto auxiliar |

Los tamaños heredan la escala del spec (12, 14, 16, 18, 20, 24, 32, 40 sp). No se define tracking (0 sp). Los tamaños arbitrarios aplican el ratio de `heading-2xl` (1,25) o `body-md` (1,5) (PV-06).

## 4. Geometría y movimiento

La geometría (`AqSize`, `AqCorner`, `AqStroke`, `AqStateAlpha`, `AqMotion`, `AqShadow`, `AqLayout`, `AqMetrics`) está en [`04-componentes.md`](04-componentes.md) §1 y en [`spec/componentes.json`](spec/componentes.json).

**Tamaños (`AqSize`, dp):** x6s 2 · x5s 4 · x4s 8 · x3s 12 · x2s 16 · xs 24 · sm 32 · md 40 · lg 48 · xl 56 · x2l 64.

**Radios (`AqCorner`, dp):** interactiveXs 4 · interactiveSm 8 · interactiveMd 12 · surfaceXs 4 · surfaceSm 8 · surfaceMd 12 · surfaceLg 16; suavizado squircle 0,9.

**Grosores de borde (`AqStroke`, dp):** default 1 · active 1,5.

**Opacidad deshabilitada (`AqStateAlpha`):** 0,6.

**Movimiento (`AqMotion`, ms):** reducido 0 · corto 150 · medio 200 (defaultTransitionDuration) · largo 250 · toast 3000. Curva por defecto: easeInOutCubic (cubic-bezier 0,645, 0,045, 0,355, 1).

**Área táctil mínima:** 48 dp (`AqMetrics.ControlMinSize`, D-02).

## 5. Superficie unificada (`AqSurface`)

`AqSurface` es el componente primitivo para dibujar fondo y borde dentro del mismo recorte squircle, evitando halos, costuras y artefactos en esquinas. En lugar de aplicar `Modifier.background()` y `Modifier.border()` por separado (lo que puede generar un borde pintado fuera del recorte del fondo en esquinas squircle), `AqSurface` pinta fondo y borde como una sola operación de dibujo.

| Parámetro | Valor por defecto | Notas |
|---|---|---|
| `shape` | `AqSquircles.SurfaceMd` | forma squircle del spec |
| `color` | `AqColor.Surface` | fondo de superficie |
| `border` | `null` | par `(grosor: Dp, color: Color)` opcional |
| `modifier` | `Modifier` | modificador adicional |
| `content` | `{}` | contenido opcional dentro de la superficie |

También está disponible como modificador `Modifier.aqSurface(shape, color, border)` para uso inline sin contenedor `Box`.

**Ejemplo:**
```kotlin
AqSurface(
    shape = AqSquircles.InteractiveSm,
    color = AqColor.Surface,
    border = AqMetrics.Border to AqColor.Border,
    modifier = Modifier.fillMaxWidth().height(48.dp),
) {
    // contenido
}
```

## 6. Iconos de producto

Phosphor `@phosphor-icons/core` v2.0.8 (MIT; ADR-0052) es la única familia de iconos de producto. Los 37 conceptos semánticos de `AqIcons` se mapean a SVG oficiales convertidos a `ImageVector` KMP locales en `core/ui/.../icons/PhosphorProduct*IconVectors.kt`.

- Peso base: Regular para iconos de navegación, contenido y acciones.
- Check/X de `AqSwitch`: Phosphor Bold en 12–14 dp.
- Tinte y tamaño proceden de `AqIcon`/tokens semánticos.
- La licencia MIT y la atribución Phosphor se mantienen en [`10-licencias-terceros.md`](10-licencias-terceros.md) y en el aviso Android.

La antigua referencia a la familia de iconos retirada (ADR-0052); no se permite como fuente ni fallback.
