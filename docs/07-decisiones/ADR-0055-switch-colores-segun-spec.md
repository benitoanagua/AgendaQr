# ADR-0055 — Colores de `AqSwitch` según el spec

**Estado:** ACEPTADO — 2026-11-28
**Relacionado:** ADR-0051, ADR-0054, ADR-0060, ADR-0063.
**Supersede:** la excepción de color de ADR-0051 (pista inactiva con `FunctionalBorder`).

## Contexto

La pista OFF se dibujaba con `FunctionalBorder` (`#687083` claro / `#94989E` oscuro), mucho más marcada que la referencia del spec, para alcanzar el 3:1 que el proyecto exige a componentes.

## Decisión

`AqSwitch` asigna sus colores como el spec, siempre vía `LocalAqColorScheme`:

| Rol | `AqColor` | Claro | Oscuro |
|---|---|---|---|
| Pista ON | `BrandFill` | `#FF5C33CF` | `#FF5C33CF` |
| Pista OFF | `Border` | `#FFDCDEE3` | `#FF292929` |
| Pulgar | `OnBrandFill` | blanco | blanco |
| Glifo del pulgar | `PureBlack` | negro | negro |

## Desviación de contraste (documentada)

La pista OFF queda a ~1,3:1 sobre `surface` y la ON a ~2,2:1 sobre el fondo oscuro, por debajo del 3:1 exigido a componentes. Se acepta porque:

1. La asignación `line`/`brand` es la del spec; sustituir `line` reproduce el defecto observado y oscurecer `brand` rompe el color de marca.
2. El estado no depende del color de la pista: lo codifican la posición animada del pulgar y el glifo Check/X.
3. TalkBack anuncia el estado por semántica; el glifo (`black` sobre `onBrand`) mantiene contraste AA, lo que verifica `AqSwitchRenderTest`.
4. Alcance acotado: solo las pistas de `AqSwitch`; el resto de superficies que delimitan contenido o acciones conservan `FunctionalBorder` ≥ 3:1.

Si el spec eleva el contraste de la pista inactiva, este ADR se revisa junto a él.

## Consecuencias

`AqSwitchRenderTest` fija por píxeles la asignación de colores contra el esquema activo (`border`, `brandFill`, `onBrandFill`) en las cuatro combinaciones tema × estado.
