# ADR-0060 — Contraste de texto y divisores

**Estado:** ACEPTADO — 2026-12-08
**Relacionado:** ADR-0055, ADR-0063.

## Contexto

`textSecondary` y `textTertiary` apuntan al mismo color (`inkMuted`: 4,63:1 sobre `surface` claro, apenas AA). Los divisores `line` miden 1,35:1 sobre blanco en claro y `292929` sobre `1F1F1F` 1,13:1 en oscuro.

## Decisión

- **Texto:** no existe un tercer nivel; `textTertiary = textSecondary = inkMuted` es un mapeo explícito, documentado en `AqColorScheme`. `AqContrastPairsTest` prueba a AA todos los pares texto/fondo y control/fondo en ambos temas y rompe el build si fallan.
- **Divisores y bordes decorativos:** se conservan fieles al spec (`line` / `292929`); oscurecerlos para forzar 3:1 rompería el spec y la pista OFF del switch (ADR-0055). Se compensan con espaciado y superficies en la estructura de lista. El umbral de 3:1 aplica solo a bordes funcionales (`functionalBorder = inkMuted`), que también cubre la prueba.

## Consecuencias

El contraste de `textSecondary` sobre `surface` claro (4,63:1) se vigila con prueba. Los divisores decorativos son una excepción consciente al 3:1.
