# ADR-0065 — Layout responsive con clases de ventana

**Estado:** ACEPTADO — 2026-12-09  
**Relacionado:** ADR-0063, contrato normativo §4 (D-12).

## 1. Contexto

El Design System define un contrato de layout para pantallas de 360 dp como ancho de referencia. Sin embargo, la app debe renderizar correctamente en diferentes anchos de ventana (teléfonos pequeños, tabletas grandes, plegables, web). Actualmente `AqScreen` usa un margen fijo de 16 dp y un alto fijo de contenido sin adaptarse al ancho disponible.

## 2. Decisión

Se definen tres **clases de ventana** basadas en el ancho disponible (dp):

| Clase | Rango | Márgenes laterales | Columnas | Hueco entre columnas | Ancho máximo de contenido |
|-------|-------|-------------------|----------|---------------------|--------------------------|
| Compact | < 600 dp | 16 dp | 4 | 8 dp | 400 dp |
| Medium | 600–839 dp | 24 dp | 8 | 8 dp | 800 dp |
| Expanded | ≥ 840 dp | 24 dp | 12 | 8 dp | 1200 dp |

Se añaden los siguientes tokens en `spec/tokens.json` y `AqLayout`:
- `AqLayout.WindowClass`: `Compact`, `Medium`, `Expanded`
- `AqLayout.WindowMargin`: margen lateral según clase
- `AqLayout.ContentMaxWidth`: ancho máximo de contenido según clase
- `AqLayout.ColumnCount`: número de columnas según clase

`AqScreen` detecta la clase de ventana desde el ancho disponible y aplica el margen correspondiente. El contenido se centra y no excede `ContentMaxWidth`. En pantallas grandes (Medium/Expanded) el contenido se centra con márgenes laterales mayores en lugar de expandirse por todo el ancho.

## 3. Consecuencias

- Las pantallas se ven correctamente en teléfonos pequeños (360 dp) y en tablet/web (anchos mayores).
- No hay cambio visual en el rango compact (360 dp), que sigue siendo el ancho de referencia.
- Las pruebas de geometría existentes siguen pasando sin modificaciones.
- Se añaden pruebas determinísticas para verificar el ancho de contenido y los márgenes en 360, 600 y 840 dp.
