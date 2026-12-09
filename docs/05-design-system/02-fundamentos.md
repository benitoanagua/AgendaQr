# Fundamentos del Design System

**Estado:** Normativo — vigente. Espeja `spec/tokens.json` (capas `ref` y `sys`).

## Color

### Paleta primitiva (capa `ref`)

Los valores son idénticos a los de `moon_tokens` 0.0.6 (atribución MIT conservada en `10-licencias-terceros.md`), con nombres propios:

| Primitiva | Valor | Notas |
|---|---|---|
| brand | #FF5C33CF | marca (idéntico claro/oscuro) |
| teal | #FF1BD29A | |
| canvas | #FFFFFFFF | fondo de página claro |
| ink | #FF000000 | texto primario claro |
| line | #FFDCDEE3 | borde y divisor claro |
| hoverOverlay | #0A000000 | superposición de hover, alpha 0,04 |
| black | #FF000000 | negro puro (pulgar del switch, sombra del pin) |
| amber | #FFFFB319 | |
| rose | #FFFF4E64 | |
| green | #FF49B356 | estado éxito, insignia de avatar |
| red | #FFD33030 | estado peligro (relleno) |
| bronze | #FFB3804A | |
| umber | #FF725550 | |
| onBrand | #FFFFFFFF | texto sobre marca |
| scrim | #8F000000 | velo de modal, alpha 0,56 |
| tealSoft | #FF95F1D5 | |
| surface | #FFF6F7F9 | superficie claro |
| inkMuted | #FF687083 | texto secundario claro |
| qrCanvas | #FFFFFFFF | QR siempre negro sobre blanco |

Los valores derivados (accentGreen, accentBronze, brandHover, brandActive, darkness variants, emphasis surfaces, selection, danger/success/warning containers, etc.) viven en `spec/tokens.json` capa `ref` → `coloresDerivados*` y se traducen a `AqPalette` vía `generateAqTokens`.

### Roles semánticos (capa `sys`)

Cada tema (claro/oscuro) expone los 60 roles de `AqColorScheme`. Ejemplos clave:

| Rol | Claro | Oscuro | Origen |
|---|---|---|---|
| background | #FFFFFF canvas | #000000 canvas | goku |
| surface | #FFF6F7F9 surface | #FF1F1F1F surface | gohan |
| border | #FFDCDEE3 line | #FF292929 line | beerus |
| functionalBorder | #FF687083 inkMuted | #FF94989E inkMuted | trunks (>= 3:1, PV-03) |
| textPrimary | #000000 ink | #FFFFFF ink | bulma |
| brandFill | #FF5C33CF brand | #FF5C33CF brand | piccolo |
| focus | #FF5C33CF brand | #FFA58FE5 brandTextoOscuro | PV-02 (oscuro) |
| scrim | #8F000000 scrim | #8F000000 scrim | zeno |

`functionalBorder` (≥ 3:1) se usa para bordes que delimitan contenido o acciones; `border` (1,3:1) solo para divisores y bordes decorativos (ADR-0060).

## Tipografía

Familia: **Inter 4.0 (SIL OFL 1.1)**, empaquetada como recursos multiplataforma y cargada desde `AqTheme`. Sustitución de Averta Std (comercial, fuente de Moon) por licencia (D-05).

La escala de texto hereda los tamaños de Moon (12, 14, 16, 18, 20, 24, 32, 40 sp) con interlineados del producto. Moon no define tracking (0 sp).

| Rol | Tamaño / interlineado | Peso |
|---|---|---|
| Heading3Xl | 40 / 48 sp | semibold 600 |
| Heading2Xl | 32 / 40 sp | semibold 600 |
| HeadingXl | 24 / 32 sp | semibold 600 |
| HeadingLg | 18 / 24 sp | semibold 600 |
| HeadingMd | 16 / 20 sp | semibold 600 |
| HeadingSm | 14 / 20 sp | semibold 600 |
| HeadingXs | 12 / 16 sp | semibold 600 |
| BodyLg | 18 / 28 sp | regular 400 |
| BodyMd | 16 / 24 sp | regular 400 |
| BodySm | 14 / 20 sp | regular 400 |
| BodyXs | 12 / 16 sp | regular 400 |

Los tamaños arbitrarios aplican el ratio de `heading-2xl` (1,25) o `body-md` (1,5) (PV-05 original, ahora ratio tipográfico); los roles canónicos conservan su `lineHeight`.

## Forma y squircle

Radios (`AqCorner`, de `MoonBorders.borders`):

| Radio | Valor | Uso |
|---|---|---|
| interactiveXs | 4 dp | controles pequeños |
| interactiveSm | 8 dp | controles medianos |
| interactiveMd | 12 dp | controles grandes |
| surfaceXs | 4 dp | contenedores pequeños |
| surfaceSm | 8 dp | contenedores medianos |
| surfaceMd | 12 dp | contenedores grandes |
| surfaceLg | 16 dp | contenedores muy grandes |

Suavizado squircle por defecto: **0,9** (`AqCorner.Smoothing`); el valor 1,0 produce NaN en la implementación de origen.

## Elevación y sombras

Capas (`AqShadow`, de `MoonShadows`): sm, md, lg, xl. Cada capa define blur, offsetY, spread y alfa, por tema claro/oscuro. `Modifier.aqShadow(level, shape)` las apila; el color de sombra sale de la paleta (negro).

`Modifier.shadow` de Compose no expone offset ni spread (D-10); `aqShadow` reproduce `BoxShadow` de Flutter por plataforma:
- Android: `BlurMaskFilter` por capa (`BlurMaskFilter` ya convierte radio→sigma internamente; no pre-convertir).
- iOS / wasmJs: aproximación por elevación (excepciones E-21 / E-22, pendiente de pintor Skia nativo).

## Movimiento

Duraciones y curvas (`AqMotion`, de `MoonTransitions`):

| Rol | Valor |
|---|---|
| durationReduced | 0 ms (reducción de movimiento) |
| durationShort | 150 ms |
| durationMedium | 200 ms (defaultTransitionDurationMs) |
| durationLong | 250 ms |
| toastDuration | 3000 ms (displayDuration de MoonToast) |
| easing | cubic-bezier(0.645, 0.045, 0.355, 1) = easeInOutCubic |
| easingFastOutSlowIn | cubic-bezier(0.4, 0, 0.2, 1) (autoplay del carrusel) |

"Reducir movimiento" elimina la transición (escala = 1, sin animación).

## Layout y espaciado

Escala de espaciado (`AqSpacing`, `AqSize`, `AqLayout`):

| Token | Valor | Uso |
|---|---|---|
| ScreenMargin / BetweenOrganisms | 16 dp | margen lateral y hueco entre organismos |
| DockVertical | 12 dp | relleno vertical del dock inferior |
| InGroup / CellPadding / LabelToField | 8 / 12 / 8 dp | composición interna de grupos y celdas |
| ControlMinSize | 48 dp | área táctil mínima (D-02) |
| ButtonHeight* | 24/32/40/48/56 dp | por tamaño xs…xl |
| TagHeight* | 16/24/32 dp | x2s/xs/sm |
| SwitchHeight* | 16/24/32 dp | x2s/xs/sm (ancho de pista 32/44/60 dp) |
| TextAreaHeight | 132 dp | altura base del área de texto |
| SidebarWidthExpanded / Collapsed | 280 / 64 dp | riel de navegación |

Composición de pantalla (D-12): `BetweenOrganisms` (16 dp) y `DockVertical` (12 dp) son tokens de layout de producto, no medidas de anatomía de Moon; no alteran el padding, gap, tamaño, radio o altura interna de componentes.

## Estados

Cada componente `Aq*` define matriz de estados (reposo, hover, foco, pressed, disabled, loading, error, seleccionado) × variante. Qué cambia en cada celda se documenta en la ficha de cada componente (`04-componentes.md`). El pressed aplica escala 0,96 sin cambiar relleno ni color de texto (PV-01).

## Iconografía

`AqIcons` mapea 39 conceptos semánticos a 37 glifos Phosphor v2.0.8 (`07-iconografia.md`). Los iconos decorativos se marcan como no accesibles; los interactivos llevan descripción accesible.

## Adaptación a tamaños de ventana

- 360 dp es el ancho de referencia de la galería y las pruebas de layout (ADR-0007).
- `NavigationRail` para tablet/plegable (render en hardware real, revisión manual).
- Escala de fuente hasta 200 %: capacidad conservada en producción; verificación automática cubre 100 % y 150 %; el 200 % requiere revisión manual (ADR-0007).
- Tema claro/oscuro en todos los componentes; pares texto/fondo validados a AA.
