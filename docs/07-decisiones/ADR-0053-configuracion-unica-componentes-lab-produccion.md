# ADR-0053 — Componentes de producción y showroom desacoplados

**Estado:** ACEPTADO
**Relacionado:** ADR-0049, ADR-0052, ADR-0063.

## Contexto

La aplicación y el showroom necesitan inspeccionar la misma implementación visual, pero el catálogo de ejemplos no debe convertirse en una dependencia de producción ni en un contrato adicional para modificar pantallas.

## Decisión

1. **`core/ui` es la implementación de producción.** Las pantallas consumen directamente los componentes `Aq*` y `AqTheme`.
2. **El showroom es una herramienta aparte.** `:core:ui-lab` depende de `:core:ui` para exhibir componentes reales; producción no depende de `:core:ui-lab`.
3. **`AqComponentRegistry` es un índice de muestras.** Sus categorías, estados y previews existen para la vitrina/galería. No define el catálogo normativo de APIs, las reglas de navegación ni la conformidad de pantallas.
4. **Sin obligación de sincronización en producción.** Un componente puede utilizarse en una pantalla aunque todavía no tenga ejemplo en el showroom. Agregar o modificar una muestra no requiere cambios de producto.
5. **La calidad de producción se valida donde corresponde:** comportamiento, accesibilidad, geometría, tokens y compatibilidad multiplataforma. La compilación del showroom se valida como herramienta independiente.
6. **Iconografía:** `AqIcons` (Phosphor, ADR-0052) sigue siendo la API de iconos de producción; el showroom la utiliza al mostrar los componentes.

## Enforcement

La verificación del showroom puede comprobar sus propias referencias y ejemplos, pero no debe exigir que producción importe el registro ni bloquear el uso de componentes `Aq*` que no estén exhibidos. `AqTheme` y los componentes reales siguen siendo compartidos porque son implementación de producto, no infraestructura del showroom.
