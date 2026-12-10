# Patrones de producto

**Estado:** Normativo — vigente.

El spec no define algunos patrones de producto como componentes independientes. Se componen con componentes `Aq*` y mecánica de plataforma mínima, sin crear un segundo sistema visual.

| Patrón de producto | Composición permitida |
|---|---|
| Navegación inferior / riel | `AqTabBar` / `AqPillTab` + navegación Compose |
| Acción fija | `AqButton` (tamaño del spec) + token `AqShadow` cuando la referencia lo requiera |
| Search bar | `AqTextInput` + `AqIcons` (Phosphor) |
| Celda de lista | `AqMenuItem` + `AqAvatar` / `AqTag` |
| Empty state | icono Phosphor + texto + `AqButton` |
| Skeleton | `AqLinearLoader` y formas squircle |
| Date/time picker | `AqModal` + controles del spec; selector nativo solo cuando el contrato de plataforma lo exige |
| Swipe actions | `AqButton` revelado por gesto Compose |
| Pull-to-refresh | `AqCircularLoader` + gesto Compose |

## Jerarquía de acciones (4 niveles)

| Nivel | Componente | Tratamiento | Uso |
|---|---|---|---|
| 1 — Primaria | `AqPrimaryButton` / `AqBottomAction` | Relleno de acento (`brandFill`) | Objetivo principal del usuario por sección; como máximo una por pantalla |
| 2 — Secundaria | `AqSecondaryButton` / `AqOutlineButton` | Tonal (`surfaceContainerLow` + hairline) o contorno | Alternativas importantes que no compiten con la primaria |
| 3 — Terciaria | `AqTextAction` | Texto con área táctil de 48 dp | Acciones contextuales y navegación auxiliar |
| 4 — Destructiva | `AqDangerButton` / `AqTextActionVariant.Danger` | Tono peligro + texto específico; `AqDialog(destructive = true)` si es irreversible | Descartar/eliminar; nunca compite con la primaria |

- En la barra superior caben como máximo 2 acciones visibles más un overflow: las contextuales a la vista, las destructivas o infrecuentes en el overflow, y nunca la misma acción en ambos sitios.
- En el detalle, la acción secundaria vive dentro de su sección y la destructiva va separada al final (o en overflow, según el modelo de acciones de la pantalla), con una sola vía de ejecución.

## Formularios

Jerarquía fija:

1. **Campo hero:** `AqAmountInput` (tipografía `Amount` + símbolo de moneda).
2. **Secundarios** en `AqFormSection` con un único encabezado: el título nombra el grupo y nunca se repite como etiqueta de campo.
3. **Opcionales** con un solo marcador discreto (`optionalLabel`, p. ej. «Opcional»); está prohibido «(opcional)» dentro de la etiqueta.
4. **Acción primaria fija y dominante:** `AqBottomAction`.

Los campos compuestos usan `AqFormField` (etiqueta + opcional + ayuda/error). Los atajos de fecha (Hoy/Ayer) son un `AqChipGroup` acoplado al campo y reflejan el día elegido; «Otra…» muestra el valor elegido en la etiqueta del chip, sin duplicar la etiqueta del grupo.

## Selección

Un solo lenguaje visual: pista `surfaceSecondary` + píldora activa + badge de conteo.

- `AqTabs`: navegación entre vistas hermanas de una misma superficie (QR · Actividades · Comprobantes). Semántica `Role.Tab` + `selected`, fila desplazable, objetivo ≥ 48 dp. El conteo vive en `AqTab.count`, nunca como texto suelto bajo la barra.
- `AqSegmentedControl`: elección excluyente dentro de un formulario o filtro (Pago/Cobro, Todos/Favoritos). Semántica de radio.
- `AqChipGroup`: conjunto compacto de opciones o atajos (moneda, Hoy/Ayer, sugerencias). La selección no depende solo del color: check + relleno de acento + borde reforzado.

## Alertas y feedback

- `AqStatusBanner`: estado persistente o accionable bajo la barra superior (vía `AppStatusHost` o local). El icono leading es la semántica del tono (`AqTone.iconVector`, distinto por variante); el cierre es `AqIcons.Close` (X simple, acción ≥ 48 dp con descripción), nunca el mismo glifo del estado.
- `AqSnackbarHost` / `AqToastHost` / `AqFeedbackEvent`: confirmaciones transitorias (toast 3000 ms, `AqMotion.ToastDurationMs`).
- Los indicadores offline/pendientes compactos usan badge o píldora, no un banner completo.

### AqSectionTitle

1. **Propósito y cuándo usar / cuándo no.** Título de sección dentro de un formulario o lista. Usar para agrupar visualmente; no como título de pantalla (usar `AqAppBar`).
2. **Anatomía.** texto de título, divisor opcional.
3. **Variantes y tamaños.** md (alto 48 = `AqSize.Lg`, texto `SectionHeader` = 14 sp semibold).
4. **Matriz de estados.** reposo, disabled (opacidad 0,6).
5. **Comportamiento e interacción.** texto estático, sin interacción.
6. **Accesibilidad.** texto expuesto como `contentDescription`, rol no interactivo.
7. **Contenido.** título del llamador.
8. **Adaptación.** claro/oscuro, fuente grande, 360 dp.
9. **Conformidad.** `SpecConformanceTest`, excepción E-25 (composición de formulario).

## Adaptación por plataforma

El Design System especifica el comportamiento visual y de interacción de forma consistente en todas las plataformas (Android, iOS, wasmJs). Algunos elementos son idénticos en todas las plataformas; otros se adaptan a las convenciones de cada plataforma.

### Aspectos idénticos en todas las plataformas

| Aspecto | Descripción |
|---------|-------------|
| Tokens de color | `AqColorScheme` (claro/oscuro) idéntico en todas las plataformas |
| Tokens de tamaño | `AqSize`, `AqCorner`, `AqSpacing`, `AqMetrics` idénticos en todas las plataformas |
| Tipografía | Inter 4.0, mismos pesos y tamaños en todas las plataformas |
| Iconografía | Phosphor v2.0.8, mismos vectores y pesos en todas las plataformas |
| Movimiento | `AqMotion` (duraciones y curvas) idéntico en todas las plataformas |
| Sombras | `AqShadow` (capas, blur, offset, spread, alfa) idéntico en Android; aproximación por elevación en iOS/wasmJs (excepciones E-21, E-22) |

### Adaptaciones específicas por plataforma

| Aspecto | Android | iOS | wasmJs |
|---------|-------------|-----|--------|
| Sombras nativas | `BlurMaskFilter` (blur/offset/spread reales) | `Modifier.shadow` (aproximación por elevación) | `Modifier.shadow` (aproximación por elevación) |
| Navegación inferior | `AqBottomNavigation` con `BottomNavigation` de Compose | `UITabBarController` nativo | `AqBottomNavigation` con Compose |
| Navegación inferior (3+ pestañas) | `AqBottomNavigation` | `UINavigationController` con `UITabBar` | `AqBottomNavigation` |
| Navegación superior | `AqAppBar` con `TopAppBar` | `UINavigationBar` nativo | `AqAppBar` con Compose |
| Botón de retroceso | Flecha en `AqAppBar` + `onBack` | Botón nativo de iOS (swipe desde borde) | Flecha en `AqAppBar` + `onBack` |
| Teclado | `KeyboardOptions` / `keyboardType` | `UIKeyboardType` nativo | `KeyboardOptions` |
| Área táctil | 48 dp mínimo (`AqTouchTarget`) | 44 dp mínimo (iOS Human Interface Guidelines) | 48 dp mínimo (`AqTouchTarget`) |

### Reglas de adaptación

1. **Los tokens visuales (color, tamaño, espaciado, tipografía) son idénticos en todas las plataformas.** No se adaptan por plataforma.
2. **Los componentes `Aq*` se comportan de forma idéntica en todas las plataformas.** Las diferencias de plataforma solo afectan al contenedor nativo (barra de navegación, teclado, gestos de borde), no a los componentes del design system.
3. **La navegación inferior usa `AqBottomNavigation` en todas las plataformas.** En iOS, el componente nativo `UITabBarController` se usa como contenedor nativo, pero el contenido y el estilo son los mismos que en Android.
4. **La flecha de retroceso usa `AqAppBar` con `onBack` en todas las plataformas.** En iOS, además del gesto de borde nativo, la app muestra una flecha de retroceso en la barra superior para consistencia.

