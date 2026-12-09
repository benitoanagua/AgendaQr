# ADR-0053 — Configuración única de componentes para Lab, galería y producción

**Estado:** ACEPTADO
**Relacionado:** ADR-0049, ADR-0052, ADR-0063.

## Contexto

Lab y galería mantenían composiciones de muestra independientes, de modo que podían mostrar variantes, slots o estados distintos a los de producción y dar una falsa imagen de ella.

## Decisión

1. **`core/ui` es la única implementación.** No hay versiones de feature ni de Lab de ningún `Aq*`; todo valor visual sale de `AqTheme`, `AqTokens` y `LocalAqColorScheme`.
2. **`AqComponentRegistry` es la única fuente de muestras, estados y variantes**, y cada estado compone el componente real (no un mock).
3. **Lab y galería consumen el mismo registro.** El Lab añade navegación, selector de estado y log de eventos; la galería es su vista completa de solo lectura.
4. **Producción aplica `AqTheme` y compone `Aq*`.** Las pantallas pasan únicamente estado, datos y slots que formen parte de la API pública; no redefinen estilos internos.
5. **Las excepciones son globales, no por pantalla:** una variante nueva se añade al API y al registro, se revisa en ambos temas y targets, y la validan los gates.
6. **Iconos:** `AqIcons` (Phosphor, ADR-0052) es la única vía; ni Lab ni producción importan glifos directamente.

## Enforcement

`verifyComponentRegistry`, `verifySharedComponentConfiguration` (Lab y galería usan `AqComponentRegistry` y `AqTheme`, sin previews paralelas) y `verifyProductIconCatalog`, todos dentro de `verifyAgendaQrArchitecture`.
