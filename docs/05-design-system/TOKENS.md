# Tokens del Design System

**Estado:** Normativo — vigente.

La **única fuente de verdad de los valores** es
`core/ui/src/commonMain/kotlin/com/agendaqr/core/ui/theme/AqTokens.kt`
(el único archivo de producción con literales visuales; el gate
`verifyDesignSystemCompliance` prohíbe hex, dp, sp y duraciones fuera de él).
Este documento fija categorías, roles y convenciones; los valores exactos
viven en el código. Las medidas por componente (alto, radio, relleno, hueco)
viven en [`spec/componentes.json`](spec/componentes.json) y se verifican con
`generateSpecFixtures` + `SpecConformanceTest`.

## Arquitectura de tokens

Tres niveles, sin capas intermedias artificiales:

1. **Primitivas** (`AqPalette`, internas): colores de marca, grises por tema y
   valores derivados (hover/active, contenedores tonales, acentos AA).
2. **Roles semánticos** (`AqColorScheme`, 61 roles por tema claro/oscuro;
   fachada pública `AqColor`): `background`, `surface`, `border`,
   `functionalBorder`, `textPrimary/Secondary/Placeholder/Tertiary`,
   `brandFill*`, `emphasis*`, `danger/success/warning/info*`, `selection*`,
   `focus`, `disabled`, `scrim`, `qrCanvas`, `surfaceContainer*`, etc.
3. **Consumo**: los componentes usan los roles vía `AqColor` o
   `LocalAqColorScheme`, nunca primitivas ni literales.

Valores idénticos con distinto rol se conservan a propósito cuando el rol
difiere (p. ej. `textSecondary`/`textPlaceholder`/`textTertiary` comparten el
mismo color por ADR-0060; `qrCanvas` es blanco en ambos temas por X-03: el QR
es siempre negro sobre blanco).

## Categorías

| Categoría | Objeto(s) en `AqTokens.kt` | Contenido |
|---|---|---|
| Color | `AqPalette`, `AqColorScheme`, `AqColor`, `AqAccents` | primitivas, roles por tema, fachada, acentos de contexto (X-06) |
| Espaciado | `AqSpacing` | escala de huecos de composición (0…96 dp) + `ScreenMargin` |
| Tamaños | `AqSize` | escala geométrica base (2…64 dp) usada por la anatomía de componentes |
| Geometría de componentes | `AqLayout`, `AqMetrics`, `AqComposition` | medidas por componente/tamaño, métricas de interacción (área táctil 48 dp), proporciones |
| Radios y formas | `AqCorner`, `AqSquircles`, `AqThemeShapes` | escala única de radios (2/4/8/12/16/9999 dp, smoothing 0,9) y formas squircle |
| Bordes | `AqStroke` | grosores default 1 dp / activo 1,5 dp |
| Tipografía | `AqType`, `AqTextStyles`, `AqWeight`, `AqTracking` | roles Heading/Body + roles de producto, pesos, tracking 0 |
| Movimiento | `AqMotion` | duraciones reducida/corta/media/larga, toast y carrusel; curvas `Easings.Standard` y `Easings.InOutCubic` |
| Sombras | `AqShadow`, `aqShadow` | niveles sm/md/lg/xl con capas por tema |
| Alfas de estado | `AqAlpha`, `AqStateAlpha` | pressed/selección, disabled 0,6 |
| Ventana | `AqWindowClass`, márgenes y anchos máximos por clase | layout responsive (`AqScreen`) |

## Reglas semánticas (normativas)

- **Color:** `brand` es idéntico en claro y oscuro; en oscuro, texto, icono,
  borde y foco de énfasis usan la versión aclarada de `brand` (≥ 5:1). Los
  bordes funcionales (`functionalBorder`, ≥ 3:1) delimitan contenido o
  acciones; `border` (≈ 1,3:1) solo divisores y bordes decorativos (ADR-0060).
  El texto de estado usa versiones oscurecidas/aclaradas según tema; los
  rellenos conservan el color de estado (PV-04). Los contenedores tonales se
  prueban por pares a AA (PV-05).
- **Forma:** una única escala de radios (`AqCorner`); controles y contenedores
  comparten valores. Suavizado squircle 0,9 (`AqCorner.Smoothing`).
- **Sombras:** solo las capas flotantes llevan sombra (dropdown, popover,
  select, tooltip, toast, drawer, modal, bottom sheet, pull-to-refresh,
  progress pin) y el acordeón. Las tarjetas de contenido son planas
  (`AqColor.Surface` + borde 1 dp, ADR-0062). En tema oscuro los flotantes
  añaden borde 1 dp `AqColor.Border`. Android reproduce las capas con
  `BlurMaskFilter`; iOS/wasmJs usan fallback por elevación (E-21/E-22).
- **Movimiento:** duraciones `DurationReducedMs` (0, reducción de movimiento),
  `DurationShortMs` 150, `DurationMediumMs` 200, `DurationLongMs` 250, más las
  duraciones funcionales de toast (3 s) y carrusel. Las transiciones usan
  `Easings.Standard` o `Easings.InOutCubic`. «Reducir movimiento» elimina la
  transición (escala 1, sin animación).
- **Espaciado:** `AqSpacing` es la escala de huecos entre elementos;
  `AqSize`/`AqLayout` expresan la geometría interna de los componentes.
  `AqLayout.BetweenOrganisms`/`DockVertical` son composición de pantalla
  (D-12), no anatomía. El área táctil mínima es 48 dp (`AqMetrics.ControlMinSize`).
- **Tipografía:** familia única Inter (SIL OFL 1.1, recurso multiplataforma,
  cargada en `AqTheme`); encabezados semibold 600, cuerpo regular 400; sin
  tracking. Un tamaño fuera de escala aplica el ratio heading 1,25 / body 1,5.
- **Layout responsive:** clases de ventana `Compact` (< 600 dp), `Medium`
  (600–839), `Expanded` (≥ 840) con márgenes 16/24/24 dp y anchos máximos de
  contenido 400/800/1200 dp; 360 dp es el ancho de referencia de pruebas y
  galería (ADR-0007).

## Convenciones

- Un token existe solo si tiene consumidores; los alias sin significado
  independiente se eliminan.
- Las dimensiones propias de una variante de componente viven en `AqLayout`
  (cerca de su consumidor), no en escalas globales nuevas.
- Ningún componente define literales visuales; todo sale de `AqTokens.kt`.
