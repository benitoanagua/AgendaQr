# ADR-0049 — Component Lab web (wasmJs) como módulo `:core:ui-lab`

**Estado:** ACEPTADO — 2026-11-26
**Relacionado:** ADR-0007, ADR-0053, ADR-0063.

## Contexto

El design system solo se inspeccionaba con `@Preview` y la galería de capturas Robolectric. Para iterar componentes hacía falta un banco navegable (lista por componente, variantes y estados, tema, escala de fuente, viewport, log de interacciones), al estilo storybook.

## Decisión

1. **Target `wasmJs { browser() }` solo en `core/ui`**, no en el convention plugin compartido, para no contagiar a dominio ni datos. Los `expect` de plataforma tienen `actual` wasmJs; la sombra usa la aproximación por elevación (excepción E-22).
2. **Módulo `:core:ui-lab`:** app wasmJs que depende únicamente de `:core:ui` (convención `agendaqr.wasm-app` en build-logic). Es harness de desarrollo, no UI de producto: queda fuera de `productionKotlinSources()`.
3. **`AqComponentRegistry`** (`core/ui`) es el registro declarativo de los componentes públicos, con categoría, estados y preview. El Lab (búsqueda, filtro, selector de estado, enlace `#Componente[/estado]`) y la galería consumen el mismo registro.
4. **Gate `verifyComponentRegistry`:** todo `Aq*` público de `core/ui/components` tiene entrada con al menos un estado, y toda entrada corresponde a un componente.
5. **Sin capturas versionadas:** la evidencia del lab va a `build/`, nunca a git (ADR-0007).

## Alternativas descartadas

- Target Desktop JVM: exige distribuir un binario por plataforma y no comparte el stack web.
- Portar la maquinaria de contratos de WaraWerse: sus escenarios y gobernanza exceden el alcance; aquí el registro es una lista plana de previews por estado.

## Consecuencias

`verifyAgendaQrArchitecture` incluye `verifyComponentRegistry`. Ejecución y toolchain del lab: [`08-component-lab.md`](../05-design-system/08-component-lab.md).
