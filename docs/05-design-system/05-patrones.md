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
| 1 — Primaria | `AqPrimaryButton` / `AqBottomAction` | Relleno de acento (`brandFill`) | Objetivo principal del usuario por sección; como máximo una por contexto |
| 2 — Secundaria | `AqSecondaryButton` | Tonal (`surfaceContainerLow` + hairline) | Alternativas importantes que no compiten con la primaria |
| 3 — Terciaria | `AqTextAction` | Texto con área táctil de 48 dp | Acciones contextuales y navegación auxiliar |
| 4 — Destructiva | `AqDangerButton` / `AqDialog(destructive = true)` | Tono peligro + texto específico; confirmación si es irreversible | Descartar/eliminar; nunca compite con la primaria |

## Formularios

Jerarquía fija: 1) campo hero (`AqAmountInput`, tipografía `Amount` + símbolo de moneda); 2) secundarios en `AqFormSection` con encabezado único; 3) opcionales con un marcador discreto (`optionalLabel`, p. ej. "Opcional"), prohibido "(opcional)" dentro de la etiqueta; 4) acción primaria fija y dominante (`AqBottomAction`). Campos compuestos usan `AqFormField` (label + opcional + ayuda/error).

## Selección

Un solo lenguaje visual de selección: pista `surfaceSecondary` + píldora activa + badge de conteo.
- `AqTabs`: navegación entre vistas hermanas de una misma superficie. Semántica `Role.Tab` + `selected`, fila desplazable, objetivo ≥ 48 dp.
- `AqSegmentedControl`: elección excluyente dentro de un formulario o filtro. Semántica de radio.
- `AqChipGroup`: conjunto compacto de opciones o atajos. La selección no depende solo del color: check + relleno de acento + borde reforzado.

## Alertas y feedback

`AqStatusBanner`: estado persistente/accionable bajo la barra superior. `AqToastHost`/`AqSnackbarHost`: confirmaciones transitorias (toast 3000 ms, `AqMotion.ToastDurationMs`). Indicadores offline/pendientes compactos usan badge/píldora, no banner completo. El cierre de un banner es `AqIcons.Close` (X simple, acción ≥ 48 dp con descripción).
