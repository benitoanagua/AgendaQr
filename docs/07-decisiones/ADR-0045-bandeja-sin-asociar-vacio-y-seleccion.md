# ADR-0045 — Bandeja «sin asociar»: explicación del vacío y entrada al modo selección

**Estado:** ACEPTADO — 2026-11-23 (decisión delegada: opción más convencional)
**Relacionado:** ADR-0034, ADR-0063.

## Contexto

La bandeja vacía no explicaba cómo llegan los comprobantes, y el modo selección por lote no tenía entrada de usuario.

## Decisión

- **Vacío:** conserva el título y añade el subtítulo `AppStrings.shareFromAnotherAppHint` («Comparte una imagen o PDF con Agenda QR desde otra app.»). Sin botón CTA: la bandeja es una vista derivada, no una superficie de creación.
- **Selección:** la pulsación larga sobre una fila entra al modo selección con esa fila marcada; dentro del modo, el toque alterna. `onLongClickLabel` = «Seleccionar comprobante». `AqMenuItem` gana `onLongClick`/`onLongClickLabel` opcionales.

## Consecuencias

- Estados del contrato `inbox`: `empty`, `content`, `selection`, `error`; `long-press` pasa a formar parte del vocabulario de gestos del gate.
- No se añaden tokens, literales ni iconos.
- Descartados: un CTA «Importar» en el vacío (duplica Compartir y exige navegación nueva) y un checkbox permanente (rompe la densidad del cell-group).
