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

## Filas clave-valor

Los metadatos de detalle usan `AqMetaRow` (etiqueta/valor con icono opcional). El monto y el tipo conservan la jerarquía hero: cifra grande + `AqTonalTag`.
