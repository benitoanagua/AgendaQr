# ADR-0051 — Switch sin halo e iconografía Phosphor en slots

**Estado:** ACEPTADO — 2026-11-26
**Relacionado:** ADR-0052, ADR-0054 (geometría), ADR-0055 (color), ADR-0063.

## Contexto

La sombra del pulgar de `AqSwitch` desbordaba la pista y se veía como un halo: el blur de `BlurMaskFilter` (Android) y `Modifier.shadow(clip = false)` (iOS/wasmJs) no se recortan solos. Además, los slots del pulgar necesitaban glifos Check/X.

## Decisión

- El contenido interior de la pista recibe `clip` con la forma de la pista, de modo que la sombra del pulgar queda confinada en las tres plataformas. Se eligió recortar, en lugar de una sombra de capa contenida, porque conserva intactos los tokens de sombra y las implementaciones de plataforma.
- `AqSwitch` usa Phosphor Check/X Bold como valores por defecto de `activeThumbWidget`/`inactiveThumbWidget`; pantallas, galería y Lab no los sobrescriben (ADR-0052, ADR-0053).

## Consecuencias

`AqSwitchRenderTest` mide píxeles reales con Roborazzi (`captureToImage` no produce frame bajo Robolectric): cualquier dibujo fuera de `aq-switch-track`, con 2 px de tolerancia de antialiasing, rompe el build.
