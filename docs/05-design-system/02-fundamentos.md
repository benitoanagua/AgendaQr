# Fundamentos del Design System

**Estado:** Normativo — vigente. Espeja `spec/tokens.json` (capas `ref` y `sys`).

## Color

Los valores (primitivas `ref`, derivados y los 60 roles `AqColorScheme` por tema) viven en [`03-tokens.md`](03-tokens.md) y `spec/tokens.json`; este documento fija solo las reglas:

- Tres capas: primitiva (`ref`) → semántica (`sys`) → componente (`comp`). Un componente consume roles semánticos, nunca primitivas.
- `brand` es idéntico en claro y oscuro. En oscuro, texto, icono, borde y foco de énfasis usan `brand` aclarado (`#A58FE5`, ≥ 5:1); los rellenos de botón conservan `brand` (PV-02).
- `functionalBorder` (≥ 3:1) delimita contenido o acciones; `border` (≈ 1,3:1) solo divisores y bordes decorativos (ADR-0060, PV-03).
- El texto de estado usa versiones oscurecidas de `green`, `amber` y `red`; los rellenos conservan el color de estado (PV-04).
- Los contenedores tonales mezclan el color de estado sobre la superficie y cada par contenido/contenedor se prueba a AA (PV-05).
- El QR es siempre negro sobre blanco, en cualquier tema (`qrCanvas`).

## Tipografía

Familia única: **Inter 4.0 (SIL OFL 1.1)**, empaquetada como recurso multiplataforma y cargada desde `AqTheme` (sustituye a Averta Std, comercial; D-05). La escala (11 roles Heading/Body de 12 a 40 sp, más el rol `Amount` del campo hero de importe), pesos (encabezados semibold 600, cuerpo regular 400) e interlineados están en [`03-tokens.md`](03-tokens.md) §3. No se define tracking (0 sp). Un tamaño fuera de la escala aplica el ratio de `heading-2xl` (1,25) o `body-md` (1,5) (PV-06).

## Forma y squircle

Radios (`AqCorner`):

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

Capas `AqShadow`: sm, md, lg, xl; cada una define blur, offsetY, spread y alfa por tema. `Modifier.aqShadow(level, shape)` las apila (`Modifier.shadow` de Compose no expone offset ni spread; D-10) y el color sale de la paleta (negro).

- **Solo las capas flotantes llevan sombra** (dropdown, popover, select, tooltip, toast, drawer, modal, bottom sheet, pull-to-refresh, progress pin) y el acordeón, que la define el spec. Las tarjetas de contenido son **planas**: `AqColor.Surface` + borde de 1 dp `AqColor.Border` (ADR-0062).
- En tema oscuro los flotantes añaden un borde de 1 dp `AqColor.Border`, porque la sombra negra apenas se percibe sobre `#000`.
- Android reproduce `BoxShadow` con `BlurMaskFilter` por capa. iOS y wasmJs usan el fallback por elevación (excepciones E-21/E-22) hasta que exista el pintor Skia exacto.

## Movimiento

Duraciones y curvas (`AqMotion`):

| Rol | Valor |
|---|---|
| durationReduced | 0 ms (reducción de movimiento) |
| durationShort | 150 ms |
| durationMedium | 200 ms (defaultTransitionDurationMs) |
| durationLong | 250 ms |
| toastDuration | 3000 ms |
| easing | cubic-bezier(0.645, 0.045, 0.355, 1) = easeInOutCubic |
| easingFastOutSlowIn | cubic-bezier(0.4, 0, 0.2, 1) (autoplay del carrusel) |
| durationEntryMs | 200 ms (entrada de superficie) |
| durationExitMs | 150 ms (salida de superficie) |
| durationEntryShortMs | 150 ms (entrada de elemento pequeño) |
| durationEntryLongMs | 250 ms (entrada de elemento grande) |
| durationExitShortMs | 100 ms (salida de elemento pequeño) |
| durationExitLongMs | 200 ms (salida de elemento grande) |
| easingEntryIn | cubic-bezier(0.25, 0.1, 0.25, 1) (entrada) |
| easingExitOut | cubic-bezier(0.4, 0, 1, 1) (salida) |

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

Composición de pantalla (D-12): `BetweenOrganisms` (16 dp) y `DockVertical` (12 dp) son tokens de layout de producto, no medidas de anatomía del spec; no alteran el padding, gap, tamaño, radio o altura interna de componentes.

## Estados

Cada componente `Aq*` define matriz de estados (reposo, hover, foco, pressed, disabled, loading, error, seleccionado) × variante. Qué cambia en cada celda se documenta en la ficha de cada componente (`04-componentes.md`). El pressed aplica escala 0,96 sin cambiar relleno ni color de texto (PV-01).

## Iconografía

`AqIcons` mapea 39 conceptos semánticos a 37 glifos Phosphor v2.0.8 (`07-iconografia.md`). Los iconos decorativos se marcan como no accesibles; los interactivos llevan descripción accesible.

## Adaptación a tamaños de ventana

- 360 dp es el ancho de referencia de la galería y las pruebas de layout (ADR-0007).
- `NavigationRail` para tablet/plegable (render en hardware real, revisión manual).
- Escala de fuente hasta 200 %: capacidad conservada en producción; verificación automática cubre 100 % y 150 %; el 200 % requiere revisión manual (ADR-0007).
- Tema claro/oscuro en todos los componentes; pares texto/fondo validados a AA.
