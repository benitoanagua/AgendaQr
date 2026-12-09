# ADR-0055 — Colores de `AqSwitch` según el spec

**Estado:** ACEPTADO — 2026-11-28  
**Relacionado:** ADR-0051, ADR-0054, ADR-0060, ADR-0063, ADR-0064.  
**Supersede:** la excepción de color de ADR-0051 (pista inactiva con `FunctionalBorder`).

## 1. Contexto

La pista OFF se dibujaba con `line`/`Border` (`#FFDCDEE3` claro / `#FF292929` oscuro), que queda a ~1,3:1 sobre la superficie, por debajo del 3:1 exigido a componentes (PV-03 / D-02).

## 2. Decisión

`AqSwitch` asigna sus colores como el spec, siempre vía `LocalAqColorScheme`:

| Rol | `AqColor` | Claro | Oscuro |
|---|---|---|---|
| Pista ON | `BrandFill` | `#FF5C33CF` | `#FF5C33CF` |
| Pista OFF | `Border` | `#FFDCDEE3` | `#FF292929` |
| Pulgar | `OnBrandFill` | blanco | blanco |
| Glifo del pulgar | `PureBlack` | negro | negro |

La pista OFF lleva un contorno de 1 dp `FunctionalBorder` (≥ 3:1) dentro de la caja, sin alterar la medida visual (ADR-0064). La pista ON en oscuro lleva un contorno de 1 dp `EmphasisBorder`. En claro la pista ON (`brandFill`) ya tiene suficiente contraste sobre la superficie sin contorno adicional.

Todos los colores se resuelven desde `LocalAqColorScheme` vía los getters composables de `AqColor`, por lo que claro/oscuro se recomponen solos. No se tocan los tokens globales ni otros componentes: `FunctionalBorder` sigue existiendo para los usos que sí lo justifican (bordes funcionales de campos de entrada, botón Default, etc.).

## 3. Consecuencias

- La pista OFF del switch cumple ≥ 3:1 de contraste contra la superficie (verificado por `AqContrastPairsTest`).
- `AqSwitchRenderTest` fija por píxeles la asignación de colores y el contorno en las cuatro combinaciones tema × estado.
- La desviación de contraste documentada anteriormente queda resuelta mediante el contorno, no mediante cambio de color de pista.
