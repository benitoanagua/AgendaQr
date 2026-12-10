# ADR-0067 — Roles de movimiento: entrada y salida

**Estado:** ACEPTADO — 2026-12-09  
**Relacionado:** ADR-0063, contrato normativo §4 (movimiento).

## 1. Contexto

El Design System define duraciones y curvas para movimiento (AqMotion), pero no distingue entre roles de entrada y salida. Sin distinción, todas las transiciones usan la misma duración y curva, lo que reduce la claridad visual: las entradas deberían ser más lentas y suaves para dar contexto, mientras que las salidas pueden ser más rápidas para no retrasar al usuario.

## 2. Decisión

Se definen roles de movimiento con duraciones y curvas específicas:

| Rol | Duración | Curva | Uso |
|-----|----------|-------|-----|
| `durationEntryMs` | 200 ms | `Easings.EntryIn` | Entrada de superficie (aparece) |
| `durationExitMs` | 150 ms | `Easings.ExitOut` | Salida de superficie (desaparece) |
| `durationEntryShortMs` | 150 ms | `Easings.EntryIn` | Entrada de elemento pequeño |
| `durationEntryLongMs` | 250 ms | `Easings.EntryIn` | Entrada de elemento grande |
| `durationExitShortMs` | 100 ms | `Easings.ExitOut` | Salida de elemento pequeño |
| `durationExitLongMs` | 200 ms | `Easings.ExitOut` | Salida de elemento grande |

`Easings.EntryIn` = `cubic-bezier(0.25, 0.1, 0.25, 1)` — desaceleración suave para entrada.  
`Easings.ExitOut` = `cubic-bezier(0.4, 0, 1, 1)` — aceleración suave para salida.

Los tokens `DurationShortMs` (150 ms), `DurationMediumMs` (200 ms) y `DurationLongMs` (250 ms) se conservan para uso general.

## 3. Consecuencias

- Las transiciones de entrada usan `DurationEntryMs` con `Easings.EntryIn`, las de salida usan `DurationExitMs` con `Easings.ExitOut`.
- No hay cambio visual inmediato: los componentes existentes siguen usando `DurationMediumMs` / `DurationShortMs` hasta que se migren a los nuevos roles.
- Se añaden tokens a `spec/tokens.json` y `AqMotion` en `AqTokens.kt`.
- Se documenta en `02-fundamentos.md`.
