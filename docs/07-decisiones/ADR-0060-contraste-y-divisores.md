# ADR-0060 — Contraste de texto y divisores (D10)

**Estado:** ACEPTADO — 2026-12-08  
**Relacionado:** ADR-0063, contrato normativo §4 (contraste).

## 1. Contexto

D10 detectó varios problemas de contraste y jerarquía de color sobre la paleta actual:

- `textSecondary` y `textTertiary` apuntan al mismo color (`trunks`, #687083 light / #94989E dark). Texto secundario sobre surface claro = 4,63:1 (apenas AA).
- Divisores/hairlines: `beerus` sobre blanco = 1,35:1; oscuro `292929` sobre `1F1F1F` = 1,13:1 (casi invisibles).
- No estaba claro si Moon define un tercer nivel de texto distinto.

## 2. Decisión

**Texto:** No se define un tercer nivel de texto distinto de `textSecondary`; `textTertiary = textSecondary = inkMuted` es el mapeo explícito y deliberado, documentado en el tema. No se inventa un nivel nuevo. Se añaden pruebas de contraste AA para todos los pares texto/fondo y control/fondo semánticos en ambos temas (`AqContrastPairsTest`), que fallan el build si se rompen.

**Divisores:** Los valores `line` (claro) y `292929` (oscuro) son los de la referencia del spec original. Se conservan fieles (no se oscurecen para forzar 3:1, pues eso rompería el spec y el switch pista OFF de ADR-0055). Se compensan con espaciado y superficies en la estructura de lista. Los bordes funcionales (`functionalBorder = trunks`) sí exigen >= 3:1 y ya están cubiertos por prueba.

## 3. Consecuencias

- `textSecondary` sobre surface claro = 4,63:1 (>= 4.5, pasa AA, apenas). Se monitoriza con prueba.
- `textTertiary` == `textSecondary` (sin tercer nivel); mapeo explícito en `AqColorScheme`.
- Divisores decorativos se mantienen en `line`/`292929` (fidelidad al spec), documentados como excepción consciente al umbral 3:1 (solo aplica a bordes funcionales).
- `AqContrastPairsTest` cubre texto y controles en ambos temas y rompe el build si se rompe el contraste AA.
