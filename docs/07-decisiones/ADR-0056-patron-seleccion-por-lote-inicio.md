# ADR-0056 — Patrón de selección por lote en Inicio (S01)

**Estado:** ACEPTADO — 2026-12-08  
**Relacionado:** ADR-0034 (selección múltiple por lote), ADR-0063 (Design System spec-first como autoridad visual), ADR-0045 (bandeja sin asociar).

## 1. Contexto

En `DestinationsScreen` (S01) la fila `DestinationRow` recibía `onToggle` siempre no nulo, de modo que tocar una fila siempre alternaba la selección y nunca abría el destino; además la fila no tenía `onLongClick`, así que no había forma de entrar al modo selección desde una fila de Inicio (D1). El borrado por lote solo se mostraba cuando `navDestinations` estaba vacío, con lo que en uso normal (con barra inferior) no era alcanzable (D2). `"Seleccionar todo"` operaba sobre `state.destinations` en vez de los destinos visibles (con búsqueda o filtro de favoritos podía borrar elementos que el usuario no ve) (D3).

Las pantallas de referencia ya implementan el patrón correcto: `UnassociatedScreen` y `OperationListContent` usan `onLongClick` + `onLongClickLabel` para entrar al modo selección y, en modo selección, el tap alterna; la acción destructiva vive siempre en el `bottomAction` del dock cuando hay selección (ADR-0034).

## 2. Decisión

`DestinationRow` y `DestinationsScreen` se alinean al patrón de `UnassociatedScreen`/`OperationListContent`:

1. **Tap abre el detalle** cuando no hay modo selección: `onClick` invoca `onAction(DestinationAction.Open(id))`.
2. **Long-press entra al modo selección** (solo cuando no hay selección activa): `onLongClick` selecciona ese único destino y expone `onLongClickLabel` (`Seleccionar destino`) para el lector de pantalla.
3. **En modo selección el tap alterna**: `onClick` invoca `onToggle()` y `onLongClick` se desactiva (`null`).
4. `DestinationsScreen` pasa `onToggle` solo cuando `selectionMode` es true; de otro modo lo pasa `null`. Pasa `onLongClick` solo cuando no hay selección.
5. **Borrado por lote siempre visible en selección**: el `bottomAction` (botón de peligro con el conteo) se muestra siempre que `selectionMode` sea true, independientemente de `navDestinations` (coherente con Actividades y Sin asociar; dock sobre la barra inferior).
6. **`Seleccionar todo` actúa solo sobre los visibles** (`state.visibleDestinations`, respetando búsqueda y filtro de favoritos), no sobre `state.destinations`.
7. **Un único mecanismo de divisor**: la fila usa `AqMenuItem(showDivider=...)` (el del componente Moon) y `DestinationsScreen` deja de insertar `AqHairline()` aparte (D5).

## 3. Consecuencias

- Tocar una fila de Inicio abre el destino; pulsación larga entra al modo selección; en selección el tap alterna.
- El borrado por lote es alcanzable con barra inferior presente.
- `"Seleccionar todo"` solo afecta a lo que el usuario ve (filtrado por búsqueda/favoritos).
- `verifyScreenContract`, `DestinationsScreenA11yTest` y una nueva prueba de regresión cubren ambos comportamientos (abrir / seleccionar / alternar en selección).

## 4. ADR nuevos necesarios (este cambio)

- ADR-0057: reorden del formulario de destino (QR → nombre → categoría → contexto → nota → favorito).
- ADR-0058: pull-to-refresh recarga datos locales.
- ADR-0060: contraste y divisores (resolución D10).
- (Pendientes de este ciclo: tokens/espaciado, i18n, responsive, puente Material — se registran como ADR propios cuando se aborden.)
