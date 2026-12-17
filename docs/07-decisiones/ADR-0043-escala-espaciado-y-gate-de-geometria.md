# ADR-0043 — Geometría del spec y contrato de layout

**Estado:** ACEPTADO
**Relacionado:** contrato normativo §4 (geometría y escala).

## Contexto

La geometría de cada componente `Aq*` (alto visual, ancho intrínseco, padding, gap, radio, borde, icono) está definida en `spec/componentes.json` y `04-componentes.md`. Los tokens de composición de pantalla no pueden alterarla.

## Decisión

1. Cada `Aq*` reproduce la geometría del spec; ningún token de composición de Agenda QR la modifica.
2. `AqLayout` centraliza la composición de pantalla. `BetweenOrganisms` (16 dp) y `DockVertical` (12 dp) son decisiones de layout de producto, no anatomía del spec, y se aplican solo a nivel de pantalla.
3. `AqButton.fullWidth` llena el ancho del padre; desactivado, mantiene el ancho intrínseco. El alto depende siempre del tamaño.
4. `AqTextInput` y `AqSelect` llenan el ancho disponible y conservan la altura del spec (p. ej. md = 40 dp). El área táctil de 48 dp se añade con `AqTouchTarget`, fuera de la caja visual.
5. Los paneles de estados y variantes de la galería se adaptan al contenido (wrap), sin ancho fijo que corte estados o etiquetas.
6. `AqLayoutGeometryTest` y `AqControlGeometryTest` (ejecutados por `:core:ui:testDebugUnitTest`) protegen la geometría; `verifyDesignSystemCompliance` detecta ancho fijo en `AqQuickAction` y `weight` dentro de `horizontalScroll` en `AqTabBar`/`AqPillTab`.

## Consecuencias

La accesibilidad táctil no altera el aspecto, y la geometría interna no cambia al variar `AqLayout`. Los síntomas históricos y las notas de migración no se conservan aquí: viven en `git log`.
