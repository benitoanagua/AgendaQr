# ADR-0019 — Enmienda V1.9: inicio vacío y separadores oscuros

**Estado:** ACEPTADO

## Decisión

- En primera ejecución (sin destinos ni búsqueda activa) Inicio muestra el estado vacío con la acción «Traer un QR». El FAB se oculta y no hay encabezado «Todos los destinos» sobre el vacío.
- Separadores y bordes usan los roles semánticos `divider` y `border` del tema; esta decisión no fija colores.

## Consecuencias

Se registra como V1.9 de la especificación UX/UI. `DestinationsScreen` implementa el comportamiento.
