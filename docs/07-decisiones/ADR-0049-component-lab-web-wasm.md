# ADR-0049 — Component Lab web (wasmJs) como módulo `:core:ui-lab`

**Estado:** ACEPTADO — showroom de desarrollo (no producto)
**Relacionado:** ADR-0007, ADR-0053, ADR-0063.

## Contexto

El design system necesita una vitrina navegable para inspeccionar componentes, estados y variantes sin convertir esa herramienta en una segunda aplicación de producto ni en una autoridad de navegación o comportamiento.

## Decisión

1. **Módulo aislado `:core:ui-lab`:** app wasmJs que depende únicamente de `:core:ui`. Es una herramienta de desarrollo/showroom; no es UI de producto, no participa en el grafo de navegación ni contiene lógica de negocio.
2. **Propósito acotado:** exhibir componentes `Aq*` reales, estados y variantes, con controles de tema, escala de fuente, viewport, búsqueda y enlaces a ejemplos. No define requisitos de producción.
3. **Registro de muestras:** `AqComponentRegistry` describe exclusivamente qué ejemplos se muestran en el showroom y la galería. No es una fuente de verdad de APIs de producción ni un contrato de pantallas.
4. **Sin acoplamiento:** una pantalla o componente puede cambiar sin modificar el Lab, salvo que el ejemplo visual correspondiente quede obsoleto. La ausencia de una muestra no puede bloquear el uso de un componente en producción.
5. **Sin capturas versionadas:** las capturas de inspección del showroom van a `build/`, nunca a git (ADR-0007).

## Alternativas descartadas

- Target Desktop JVM: exige distribuir un binario por plataforma y no comparte el stack web.
- Portar la maquinaria de contratos de WaraWerse: sus escenarios y gobernanza exceden el alcance; aquí el registro es una lista plana de previews por estado.

## Consecuencias

La verificación del showroom se limita a la integridad de sus propios ejemplos; no debe bloquear el uso de componentes en producción. Ejecución y toolchain del lab: documentación retirada junto con el Component Lab.
