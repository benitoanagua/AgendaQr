# ADR-0070 — Superficie unificada `AqSurface` para evitar halos en esquinas squircle

**Estado:** Aprobado  
**Fecha:** 2026-12-10

## Decisión

Se introduce el componente `AqSurface` en `core/ui` como primitiva unificada para dibujar fondo y borde dentro del mismo recorte squircle, evitando halos, costuras y artefactos visuales en esquinas squircle cuando se aplican fondo y borde por separado.

## Motivo

Cuando se aplica `Modifier.background()` y `Modifier.border()` por separado sobre un componente con forma squircle, el borde puede extenderse más allá del recorte del fondo en las esquinas, generando halos y artefactos visuales. Esto es especialmente visible en controles con esquinas squircle pequeñas (interactiveXs, interactiveSm) y bordes de 1 dp.

`AqSurface` pinta fondo y borde como una sola operación de dibujo dentro del mismo recorte squircle, eliminando el problema en origen.

## Consecuencias

### Positivas
- Eliminación de halos y costuras en esquinas squircle cuando se combina fondo y borde
- API consistente para superficies con borde en todo el Design System
- Reducción de código duplicado en componentes que pintan fondo + borde

### Negativas
- Nuevo componente público que debe mantenerse y documentarse
- Los componentes existentes que usan `.background().border()` por separado deben migrarse gradualmente a `AqSurface` o `Modifier.aqSurface()`

### Componentes migrados
- `AqChip`: fondo y borde ahora usan `Modifier.aqSurface()`
- `AqTextInput`: fondo y borde ahora usan `Modifier.aqSurface()`
- `AqTextArea`: fondo y borde ahora usan `Modifier.aqSurface()`

### Componentes pendientes de migración
- `AqMenuItem`: usa `.clip(shape).background()` sin borde, sin halo visible
- `AqTag`: usa solo `.background()`, sin borde
- Otros componentes que usan fondo + borde por separado

## Archivos afectados
- `core/ui/src/commonMain/kotlin/com/agendaqr/core/ui/components/AqSurface.kt` (nuevo)
- `core/ui/src/commonMain/kotlin/com/agendaqr/core/ui/components/AqChip.kt` (modificado)
- `core/ui/src/commonMain/kotlin/com/agendaqr/core/ui/components/AqTextInput.kt` (modificado)
- `core/ui/src/commonMain/kotlin/com/agendaqr/core/ui/components/AqTextArea.kt` (modificado)
- `core/ui/src/commonMain/kotlin/com/agendaqr/core/ui/theme/AqComponentRegistry.kt` (entrada de registro)
- `docs/05-design-system/04-componentes.md` (ficha de catálogo)
- `docs/05-design-system/03-tokens.md` (documentación de tokens)