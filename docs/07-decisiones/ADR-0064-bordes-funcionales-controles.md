# ADR-0064 — Bordes funcionales en controles de entrada y acción

**Estado:** ACEPTADO — 2026-12-09  
**Relacionado:** ADR-0063, contrato normativo §4 (PV-03).

## 1. Contexto

PV-03 establece que `line`/`border` (≈1,3:1) no sirve como límite de control y que el borde funcional debe usar `functionalBorder` (≥ 3:1). Sin embargo, varios controles que delimitan entrada o acción dibujaban el borde de reposo con `AqColor.Border` (`line`), incumpliendo el umbral de 3:1 para elementos no textuales (WCAG 1.4.11).

## 2. Decisión

El borde de reposo de los controles que delimitan entrada o acción pasa a `AqColor.FunctionalBorder` (≥ 3:1) sin alterar la caja medida ni el alto visual. `AqColor.Border` (`line`) se reserva para divisores y bordes decorativos.

Controles afectados:
- `AqTextInput`, `AqTextArea`, `AqSelect`, `AqCombobox`, `AqSearchInput`: borde de reposo del campo.
- `AqTextInputGroup`: borde del contenedor del grupo.
- `AqAuthCode`: borde de las celdas del código.
- `AqPinEntry`: borde de las teclas del teclado numérico.
- `AqCheckbox`: borde inactivo del glifo de la casilla.
- `AqButton` variante Default: borde del botón de acción secundaria.

`AqCombobox` y `AqSearchInput` delegan en `AqTextInput`, por lo que heredan el cambio automáticamente.

## 3. Consecuencias

- Todos los bordes de reposo de controles de entrada y acción cumplen ≥ 3:1 en ambos temas (verificado por `AqContrastPairsTest`).
- `AqColor.Border` (`line`) queda limitado a divisores y bordes decorativos (registrados como excepciones E-nn en el gate).
- Las fichas de `04-componentes.md` se actualizan con la nueva matriz de estados.
- Ningún valor de la caja medida cambia; las pruebas de geometría (`SpecConformanceTest`, `SpecRenderedTest`) siguen pasando con tolerancia 0 dp.
