# ADR-0071 — Compose Fluent UI definitivo para V1 y ajustes móviles

**Estado:** ACEPTADO — 2026-12-16  
**Relacionado:** contrato UX/UI V1 (`docs/04-ux/02-especificacion-ux-ui-v1.md`); sustituye al Design System spec-first previo (retirado).

## 1. Contexto

El parche `agendaqr-fluent-fidelity` migró la presentación a Compose Fluent UI (`io.github.compose-fluent:fluent:v0.1.0`) como única autoridad visual, pero quedaban ajustes de fidelidad visual para móvil: fondo de tema en oscuro, manejo de insets, jerarquía de botones, navegación inferior con indicador de selección, InfoBar con severidad, formularios, tarjetas, divisores, íconos y estados vacíos.

## 2. Decisión

Compose Fluent UI es el sistema visual definitivo para V1 (versión vigente: 1.1.2, fork activo `dev.nucleusframework.composefluent`; la librería original `io.github.compose-fluent` dejó de mantenerse; los paquetes de código no cambian). No se crea `AqTheme`, ni tokens propios, ni `MaterialTheme`, ni wrappers genéricos, ni Component Lab ni galería propia. Las pantallas componen directamente los componentes oficiales de `io.github.composefluent.component.*`.

La única envoltura documentada es `AgendaQrFluentRoot` (tema raíz: claro/oscuro según sistema, fondo del tema e insets seguros), con `compactMode = false` (densidad táctil). Producción y la galería de capturas comparten esta raíz.

## 3. Ajustes móviles aplicados sobre Fluent

- **Tema raíz y fondo:** `AgendaQrFluentRoot` pinta `background.solid.base` y aplica `screenInsetsPadding()` (`WindowInsets.safeDrawing`). Oscuro según sistema (`values-night/styles.xml`).
- **Márgenes de pantalla:** 16 dp horizontales. `ScreenHeader` margina por sí salvo que el contenedor ya lo haga (`padded = false`).
- **Tipografía:** `title` (28 sp) solo para el título de la pantalla. Tarjetas y filas: `bodyStrong` / `subtitle`; texto secundario: `caption` con `text.text.secondary`.
- **Jerarquía de botones:** una acción principal de acento por pantalla (`AccentButton`). Acción de regreso y terciarias: `SubtleButton`. Destructivas (Eliminar): sin acento principal, distinguidas en el diálogo de confirmación.
- **Navegación inferior:** barra propia en superficies raíz, fondo de acento en la pestaña activa, `semantics { selected = ...; role = Role.Tab }`, objetivo táctil ≥ 48 dp, una línea de etiqueta.
- **InfoBar:** severidad `Critical` (errores), `Success` / `Warning` según caso, título y descripción reales, margen horizontal 16 dp.
- **Divisores:** `FluentTheme.colors.stroke.divider.default` (1 dp), nunca `Spacer` sin color.
- **Estados vacíos:** centrados (`fillMaxSize` + `Arrangement.Center`) con texto centrado.
- **Ícono de favorito:** estrella de Fluent (`StarEmphasis` rellena/vacía), realmente clicable con objetivo táctil ≥ 48 dp.

## 4. Consecuencias

- La autoridad visual es Compose Fluent UI; el código no introduce valores visuales inventados.
- La documentación anterior de Design System spec-first (`docs/05-design-system` y los ADRs retirados de Component Lab, AqSwitch y Phosphor) se retira; este ADR la sustituye para V1.
- Los ajustes se verifican con `verifyAgendaQrArchitecture`, `verifyDocs`, `verifyScreenContract` y la galería de capturas (360 dp, claro/oscuro, con chrome de navegación).
