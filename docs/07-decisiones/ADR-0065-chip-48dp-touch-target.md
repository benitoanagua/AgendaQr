# ADR-0065 — Área táctil de 48 dp en `AqChip`

**Estado:** ACEPTADO — 2026-12-09  
**Relacionado:** ADR-0063, ADR-0043 (contrato normativo §4, D-02).

## 1. Contexto

`AqChip` es un componente interactivo con alto visual de 32 dp (sm) o 40 dp (md), inferior al objetivo táctil mínimo de 48 dp exigido por D-02 (contrato normativo §4) y ADR-0043 §4.4. El proyecto requiere que todo control interactivo tenga un área táctil de al menos 48 dp sin deformar el aspecto visual del componente.

## 2. Decisión

`AqChip` envuelve su nodo visual (`Row`) en `AqTouchTarget` con `minTouchSize = 48.dp`. El nodo táctil tiene 48 dp de ancho y alto, mientras que el contenido visual (fondo, borde, etiqueta, icono) conserva su alto visual de 32 dp (sm) o 40 dp (md) centrado dentro del área táctil.

El componente `AqChip` ya no expone su propio `clickable` en el nodo visual; el `clickable` y la semántica (`Role.Button`, `selected`) residen en el nodo táctil de 48 dp (`AqTouchTarget`). El contenido visual dentro del `Row` no es el objetivo táctil directo.

## 3. Consecuencias

- El área táctil de `AqChip` es ≥ 48 dp en ambos temas, cumpliendo D-02 y ADR-0043 §4.4.
- El alto visual del chip se conserva (32 dp sm, 40 dp md), sin distorsión visual.
- `AqAccessibilityContractTest` verifica que el chip md tenga 40 dp de alto visual y que el área táctil sea ≥ 48 dp.
- Ningún otro componente se ve afectado por este cambio.
