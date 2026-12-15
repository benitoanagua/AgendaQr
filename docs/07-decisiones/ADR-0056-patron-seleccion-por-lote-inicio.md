# ADR-0056 — Patrón de selección por lote en Inicio (S01)

**Estado:** ACEPTADO — 2026-12-08
**Relacionado:** ADR-0034, ADR-0045, ADR-0063.

## Contexto

En `DestinationsScreen`, tocar una fila siempre alternaba la selección y nunca abría el destino, no había forma de entrar al modo selección, el borrado por lote solo aparecía sin barra inferior y «Seleccionar todo» operaba sobre todos los destinos aunque la búsqueda o el filtro ocultaran algunos. `UnassociatedScreen` y `OperationListContent` ya implementan el patrón correcto.

## Decisión

Inicio adopta el patrón de esas pantallas:

1. Sin selección activa, **tocar una fila abre el destino**.
2. **Pulsación larga entra al modo selección** con ese destino marcado, y expone `onLongClickLabel` («Seleccionar destino») para lectores de pantalla.
3. En modo selección, **el toque alterna** y la pulsación larga se desactiva. `DestinationsScreen` pasa `onToggle` solo en selección y `onLongClick` solo fuera de ella.
4. **El borrado por lote es visible siempre que haya selección**: botón de peligro con el conteo en el `bottomAction`, sobre la barra inferior.
5. **«Seleccionar todo» actúa solo sobre los destinos visibles** (`state.visibleDestinations`).
6. **Un único divisor:** `AqMenuItem(showDivider = …)`; la pantalla no inserta `AqHairline()` aparte.

## Consecuencias

`verifyScreenContract`, `DestinationsScreenA11yTest` y `DestinationSelectionRegressionTest` cubren abrir, seleccionar y alternar.
