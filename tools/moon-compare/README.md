# Moon Compare — Harness de verificación de fidelidad

Este directorio contiene el andamiaje local de verificación de fidelidad visual
contra Moon Design (código Flutter fijado en `tools/moonref/`). No es código
del producto: solo se usa para regenerar métricas de referencia y comparar
capturas.

## Estructura

- `harness/` — extractor Dart de métricas de `moon_design` 1.1.0 /
  `moon_tokens` 0.0.6 (código Flutter fijado en `tools/moonref/`).
  Genera `docs/05-design-system/evidencia/moon-ref-metricas.json`.
- `compare.py` — comparador de píxeles Moon↔Aq (ejecución local, requiere
  Flutter + entorno de render).
- `out/` — salidas del comparador (ignoradas, regenerables).

## Regenerar métricas de referencia

```bash
cd tools/moon-compare/harness
flutter pub get
flutter test test/extract_metrics_test.dart
```

Esto escribe `docs/05-design-system/evidencia/moon-ref-metricas.json` a partir
del código Flutter de `tools/moonref/`. Es determinista: regenerar sin cambios
no produce diff.

## Archivos ignorados

- `tools/moonref/` — SDK Flutter de referencia (regenerable, no versionado).
- `tools/moon-compare/.venv/` — venv del comparador (regenerable).
- `tools/moon-compare/out/` — salidas del comparador (regenerable).
