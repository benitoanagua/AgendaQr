# Layout Contracts y Responsive Design

**Estado:** Normativo — vigente.
**Relacionado:** ADR-0066 (Layout Responsivo), ADR-0068 (Operaciones como superficie editorial), ADR-0063 (Design System spec-first).

## 1. Introducción

El Design System de AgendaQR especifica contratos de layout que definen cómo se disponen los componentes en pantalla, cómo se adaptan a diferentes tamaños de ventana, y cómo se comportan bajo diferentes configuraciones de fuente y orientación.

Todos los componentes públicos de `Aq*` deben respetar estos contratos para garantizar consistencia visual y accesibilidad en todas las plataformas (Android, iOS, wasmJs).

## 2. AqScreen — Contenedor de Pantalla

`AqScreen` es el contenedor raíz para todas las pantallas de producto. Proporciona:

- **Margen de ventana**: `windowMargin` varía según `AqWindowClass` (Compact, Medium, Expanded).
- **Ancho máximo de contenido**: `contentMaxWidth` limita el ancho del contenido en pantallas anchas.
- **Espaciado entre organismos**: `contentSpacing` aplica `AqLayout.BetweenOrganisms` (16 dp) entre organismos consecutivos.
- **Acción fija inferior**: `bottomAction` se renderiza en un dock que respeta barras de navegación e IME.
- **Toasts superpuestos**: `toastHost` se renderiza como último hijo del contenedor Box.

### Jerarquía de AqScreen

```
Box (contenedor raíz, fillMaxSize)
├── AqAppBar (opcional, si hay título/acciones)
│   └── Título, acciones, overflow
├── statusContent (opcional, banners de estado)
│   └── AqAlert, etc.
├── Column (contenido principal, weight=1f, fillMaxWidth)
│   ├── padding(horizontal=windowMargin, vertical=ScreenMargin)
    └── widthIn(max=contentMaxWidth)
        ├── Organismo 1
        ├── Organismo 2 (separado por contentSpacing)
        └── ...
├── bottomAction (opcional, dock inferior)
│   └── AqButton (primaria, ancho completo)
├── AqBottomNavigation (opcional, navegación raíz)
└── toastHost (superpuesto, último hijo)
```

## 3. AqWindowClass y Ventanas de Ventana

`AqWindowClass` define tres clases de ventana basadas en `screenWidthDp`:

| Clase | Rango (dp) | Uso típico |
|-------|------------|------------|
| `Compact` | < 600 dp | Teléfonos pequeños, orientación vertical |
| `Medium` | 600–839 dp | Teléfonos grandes, tablets pequeñas, orientación horizontal |
| `Expanded` | ≥ 840 dp | Tabletas grandes, escritorio, modo dividido |

### Tokens por Clase de Ventana

| Token | Compact | Medium | Expanded |
|-------|---------|--------|----------|
| `WindowMarginCompact` | 16 dp | — | — |
| `WindowMarginMedium` | — | 24 dp | — |
| `WindowMarginExpanded` | — | — | 32 dp |
| `ContentMaxWidthCompact` | 360 dp | — | — |
| `ContentMaxWidthMedium` | — | 600 dp | — |
| `ContentMaxWidthExpanded` | — | — | 840 dp |
| `ColumnCountCompact` | 1 | — | — |
| `ContentMaxWidthMedium` | — | 2 | — |
| `ContentMaxWidthExpanded` | — | — | 3 |

## 4. Reglas de Composición

### 4.1. Márgenes de Pantalla

Todos los organismos de contenido deben usar `AqLayout.ScreenMargin` (16 dp) como margen lateral. El margen superior/inferior también usa `AqLayout.ScreenMargin`.

**No usar literales de dp para márgenes de pantalla.** Usar siempre `AqSpacing.ScreenMargin` o `AqLayout.ScreenMargin`.

### 4.2. Espaciado entre Organismos

El espacio entre organismos consecutivos usa `AqLayout.BetweenOrganisms` (16 dp = `AqSpacing.Lg`). Este espacio se aplica mediante `Arrangement.spacedBy()` en el `Column` de contenido.

### 4.3. Área Táctil Mínima

Todos los controles interactivos deben tener un área táctil mínima de 48 dp (`AqMetrics.ControlMinSize`). Esto se garantiza mediante `AqTouchTarget` sin cambiar la caja visual del componente.

### 4.4. Líneas de Base de Tipografía

Todos los textos deben alinearse a las líneas de base definidas en `AqType`:
- `Heading3Xl`: 40 sp / 48 sp
- `Heading2Xl`: 32 sp / 40 sp
- `HeadingXl`: 24 sp / 32 sp
- `HeadingLg`: 18 sp / 24 sp
- `HeadingMd`: 16 sp / 20 sp
- `HeadingSm`: 14 sp / 20 sp
- `BodyLg`: 18 sp / 28 sp
- `BodyMd`: 16 sp / 24 sp
- `BodySm`: 14 sp / 20 sp
- `BodyXs`: 12 sp / 16 sp

## 5. Adaptación por Plataforma

### 5.1. Aspectos Idénticos en Todas las Plataformas

| Aspecto | Descripción |
|---------|-------------|
| Tokens de color | `AqColorScheme` (claro/oscuro) idéntico en todas las plataformas |
| Tokens de tamaño | `AqSize`, `AqCorner`, `AqSpacing`, `AqMetrics` idénticos |
| Tipografía | Inter 4.0, mismos pesos y tamaños en todas las plataformas |
| Iconografía | Phosphor v2.0.8, mismos vectores y pesos |
| Movimiento | `AqMotion` (duraciones y curvas) idéntico |
| Sombras | `AqShadow` idéntico en Android; aproximación por elevación en iOS/wasmJs |

### 5.2. Adaptaciones por Plataforma

| Aspecto | Android | iOS | wasmJs |
|---------|---------|-----|--------|
| Sombras | `BlurMaskFilter` (blur/offset/spread reales) | `Modifier.shadow` (aproximación) | `Modifier.shadow` (aproximación) |
| Navegación inferior | `AqBottomNavigation` + `BottomNavigation` | `UITabBarController` nativo | `AqBottomNavigation` + Compose |
| Navegación superior | `AqAppBar` + `TopAppBar` | `UINavigationBar` nativo | `AqAppBar` + Compose |
| Teclado | `KeyboardOptions` / `keyboardType` | `UIKeyboardType` nativo | `KeyboardOptions` |
| Área táctil | 48 dp mínimo | 44 dp mínimo (iOS HIG) | 48 dp mínimo |

## 6. Reglas de Adaptación

1. **Los tokens visuales (color, tamaño, espaciado, tipografía) son idénticos en todas las plataformas.** No se adaptan por plataforma.
2. **Los componentes `Aq*` se comportan de forma idéntica en todas las plataformas.** Las diferencias de plataforma solo afectan al contenedor nativo (barra de navegación, teclado, gestos de borde), no a los componentes del design system.
3. **La navegación inferior usa `AqBottomNavigation` en todas las plataformas.** En iOS, el componente nativo `UITabBarController` se usa como contenedor nativo, pero el contenido y el estilo son los mismos que en Android.
4. **La flecha de retroceso usa `AqAppBar` con `onBack` en todas las plataformas.** En iOS, además del gesto de borde nativo, la app muestra una flecha de retroceso en la barra superior para consistencia.

## 7. Ejemplos de Uso

### Pantalla de Lista con Header Editorial

```kotlin
@Composable
fun InicioScreen() {
    AqScreen(
        title = "",
        navDestinations = navDestinations,
        navSelectedId = navSelectedId,
        onNavSelect = { id -> onNavSelect(id) },
        statusContent = appHosts?.status,
        toastHost = appHosts?.toastHost?.let { host -> { AqToastHost(host) } },
    ) {
        // Header editorial con título, badge y overflow
        AqEditorialHeader(
            title = AppStrings.Inicio,
            badge = "${state.destinations.size} ${AppStrings.DestinosPlural}",
            overflowActions = listOf(
                AqAppBarAction(AppStrings.CuentaYRespaldo, onClick = onOpenAccount),
                AqAppBarAction(AppStrings.Bloquear, AqIcons.Lock, onLock),
            ),
            overflowLabel = AppStrings.Mas,
        )
        
        // Contenido de la pantalla
        AqPullToRefresh(...) {
            LazyColumn(...) {
                item { AqSearchInput(...) }
                item { AqSegmentedControl(...) }
                itemsIndexed(items = paged) { index, destination ->
                    DestinationRow(destination, onAction)
                }
            }
        }
    }
}
```

### Tarjeta de Destino con Superficie Unificada

```kotlin
@Composable
fun DestinationRow(destination: Destination) {
    AqSurface(
        shape = AqSquircles.InteractiveMd,
        color = AqColor.Surface,
        border = AqMetrics.Border to AqColor.Border,
        modifier = Modifier.fillMaxWidth(),
    ) {
        AqMenuItem(
            title = destination.name,
            leading = { AqQrPreview(encodedQr = destination.qr.encoded) },
            trailing = {
                AqText(
                    text = FormatUtils.formatAmount(destination.amount),
                    size = AqType.MonoAmount,
                    fontWeight = AqWeight.SemiBold,
                    fontFamily = LocalAqMonoFontFamily.current,
                )
            }
        )
    }
}
```

## 8. Contrato de Accesibilidad

Todos los componentes deben:

1. Exponer semántica de heading (`SemanticsProperties.Heading`) en títulos de sección.
2. Exponer `contentDescription` para iconos no decorativos.
3. Tener área táctil mínima de 48 dp (`AqMetrics.ControlMinSize`).
4. Respetar el escalado de fuente del sistema hasta 200 %.
5. Respetar el modo de movimiento reducido (`LocalReducedMotion`).

## 9. Referencias

- [ADR-0063](../07-decisiones/ADR-0063-diseno-sistema-spec-first.md): Design System spec-first
- [ADR-0066](../07-decisiones/ADR-0066-layout-responsivo.md): Layout responsive con clases de ventana
- [ADR-0068](../07-decisiones/ADR-0068-operaciones-superficie-editorial.md): Operaciones como superficie editorial
- [04-componentes.md](04-componentes.md): Catálogo de componentes
- [06-accesibilidad.md](06-accesibilidad.md): Accesibilidad
- `spec/tokens.json`: Tokens de diseño máquina-legibles