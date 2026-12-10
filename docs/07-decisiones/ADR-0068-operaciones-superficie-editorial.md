# ADR-0068 — Operaciones como superficie raíz editorial con agrupación por fecha

**Estado:** Aprobado  
**Fecha:** 2026-12-10

## Decisión

La lista de operaciones (`OperationRoute.List`) se rediseña como superficie raíz editorial siguiendo el patrón del ZIP de referencia:

1. `AqEditorialHeader` reemplaza el `title` de `AqScreen`: título "Actividades", badge con el mes más reciente abreviado (ej. "dic 2026") y overflow con "Comprobantes sin asociar (n)" cuando hay comprobantes sueltos.
2. Tarjeta resumen del mes más reciente con balance neto por moneda (Pagos/Cobros), usando `balanceByCurrency` del dominio.
3. Lista agrupada por mes y día usando `groupOperationsByMonthAndDay` (ya existente en dominio, no usada en UI — "G4 UI pendiente").
4. Encabezados de día en rol mono, mayúsculas pequeñas, día + mes abreviado.
5. Paginación (`visibleCount`) aplicada sobre operaciones antes de agrupar.

## Motivo

La superficie de operaciones era la única lista raíz sin header editorial (Inicio y Contextos ya lo usan tras la iteración 1). La agrupación por fecha es el patrón dominante del ZIP (Actividades, Detalle de destino) y `groupOperationsByMonthAndDay` ya existía en dominio sin consumidor en UI.

## Consecuencias

- `OperationListScreen` deja de usar `title = AppStrings.Operaciones` en `AqScreen`.
- Nueva función de formato `monthAbbreviatedLabel` para abreviar meses en español.
- `AqEditorialHeader` se reutiliza sin cambios (ya existe en `core/ui`).
- No se porte `EditorialUnderlineTabs`: `AqSegmentedControl` con contadores ya cubre el filtro de tipo.
