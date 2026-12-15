# Aq Design System — Agenda QR

**Estado:** Normativo — vigente.

Sistema de diseño propio de Agenda QR, implementado nativamente en Kotlin
Multiplatform + Compose (`core/ui`). No hay runtime Flutter ni dependencia de
ejecución de Moon; Moon Design es solo inspiración histórica (licencia MIT en
[10-licencias-terceros.md](10-licencias-terceros.md)).

## Fuentes de verdad

| Archivo | Autoridad |
|---|---|
| `core/ui/src/commonMain/kotlin/com/agendaqr/core/ui/theme/AqTokens.kt` | **Única fuente de los valores** (color, espaciado, radios, tipografía, movimiento, sombras) |
| [`spec/componentes.json`](spec/componentes.json) | Medidas por componente/tamaño (verificadas por `generateSpecFixtures` + `SpecConformanceTest`) |
| [`spec/excepciones.json`](spec/excepciones.json) | Excepciones de cobertura de conformidad (E-nn) |
| [`TOKENS.md`](TOKENS.md) | Categorías, roles semánticos y reglas de tokens |
| [`COMPONENTS.md`](COMPONENTS.md) | Catálogo `Aq*` (inventario, fichas, patrones, iconografía, excepciones del gate) |
| `docs/07-decisiones/ADR-*.md` | Historial de decisiones (no son especificación vigente) |

## Principios

1. **Una sola fuente de verdad por decisión visual.** Nada de duplicar valores
   en JSON, Markdown, tests o fixtures.
2. **Simplicidad antes que abstracción.** No hay generadores de tokens: el
   código Kotlin es la autoridad y los gates lo protegen.
3. **Componentes consumen roles semánticos** (`AqColor`, `AqSpacing`, `AqType`…),
   nunca literales ni primitivas.
4. **Cero cambio visual sin evidencia:** cualquier cambio altera `AqTokens.kt`
   (o `componentes.json`), sus pruebas y su ADR.

## Identidad vigente

- Forma **squircle** (suavizado 0,9) con la escala única de radios `AqCorner`.
- Escala de presión **0,96** en pressed (sin ripple; hit target intacto).
- **Phosphor Icons v2.0.8** como única familia (ADR-0052); `AqIcons` es la API
  semántica (39 conceptos → 37 glifos; mapa en [COMPONENTS.md](COMPONENTS.md)).
- **Inter** (SIL OFL 1.1) como única familia tipográfica.
- Bordes funcionales ≥ 3:1 (`functionalBorder`); `border` solo decorativo.
- Área táctil mínima **48 dp** (`AqMetrics.ControlMinSize`, D-02).
- Switch de rectángulo redondeado (radio = alto/4, ADR-0054).

**Anti-patrones (prohibidos):** paletas HCT/`md.sys.*`, state layers, FAB como
acción primaria, nombres `md-*`, jerarquía tonal de superficies de Material, y
cualquier literal visual o API de iconos Material en producción
(`verifyDesignSystemCompliance`).

## Cómo usar

- Las pantallas (`feature/*/presentation`) componen componentes `Aq*`; no
  redefinen tokens, anatomía ni copy (el copy sale de `AppStrings`).
- Tema claro/oscuro y reduced motion se resuelven en `AqTheme`; los
  componentes no ramifican por tema salvo los roles semánticos.

## Cómo cambiar el sistema

1. Propuesta como ADR en `docs/07-decisiones/`.
2. Cambio en `AqTokens.kt` (valores) o `spec/componentes.json` (medidas).
3. Regenerar fixtures: `./gradlew generateSpecFixtures`.
4. Actualizar catálogo/fichas en [COMPONENTS.md](COMPONENTS.md) y pruebas.
5. Ejecutar `./gradlew verifyAgendaQrArchitecture -PallowDebugSigningForRc=true`.

## Accesibilidad (normativo)

- Contraste AA: texto ≥ 4,5:1 (no textual ≥ 3:1), validado por pares en ambos
  temas (`AqContrastPairsTest`); divisores decorativos quedan ≈ 1,3:1 por
  ADR-0060.
- Área táctil ≥ 48 dp sin deformar el control; rol y etiqueta accesibles en
  cada control; iconos decorativos ocultos a accesibilidad.
- Escala de fuente hasta 200 % (verificación automática 100 %/150 %; 200 %
  manual, ADR-0007); reduced motion elimina transiciones; teclado completo.

## Verificación

`./gradlew verifyAgendaQrArchitecture -PallowDebugSigningForRc=true` ejecuta
todos los gates: `verifyDocs`, `verifyNoScripts`, `verifyDesignSystemCompliance`
(+ fixtures), `verifyControlMinSize`, `verifyLayoutGeometry`,
`verifyArchitectureBoundaries`, `verifyScreenContract` (+ fixtures),
`verifyUxTransitionContracts`, `verifyNoLegacyAnywhere`,
`verifyNoPreviousDesignSystem`, `verifySpecConformance` (+ fixtures +
coverage), `verifyComponentRegistry` (+ fixtures),
`verifySharedComponentConfiguration` (+ fixtures), `verifyProductIconCatalog`,
`verifyCatalogCoversExports`.

Pruebas de `:core:ui`: `SpecConformanceTest`/`SpecRenderedTest` (filas de
`SpecFixtures` vs `SpecActuals` y bounds renderizados, tolerancia 0 dp),
`ComponentsV1Test`, y las suites de tokens/contraste/tipografía/sombras.
Galería estricta por superficie:
`./gradlew captureGallery -Pagendaqr.capture=true -PallowDebugSigningForRc=true`.

## Component Lab

`:core:ui-lab` (wasmJs, ADR-0049) es exclusivamente un showroom de desarrollo
para inspeccionar componentes `Aq*`, estados y variantes. No es una pantalla
de producto, no participa en la navegación, no contiene lógica de negocio y
no es dependencia de runtime de Android/iOS. Su registro de ejemplos sirve
solo al showroom y a la galería visual; la producción consume directamente
los componentes y `AqTheme`, nunca el registro ni las previews.

El showroom es opcional: modificar una pantalla o un componente no debe exigir
actualizar rutas, contratos UX, fixtures de pantallas ni documentación del
showroom salvo que cambie intencionalmente el ejemplo que se exhibe.

Ejecución:
`./gradlew :core:ui-lab:wasmJsBrowserDevelopmentRun -PallowDebugSigningForRc=true`.
Controles de tema, escala de fuente, viewport y búsqueda; deep links
`#AqButton/estado`.

## Gobernanza

Ciclo de vida de componentes (`experimental` → `estable` → `deprecado` →
`retirado`) en [COMPONENTS.md](COMPONENTS.md); SemVer del sistema; excepciones
de cobertura en `spec/excepciones.json` y de implementación en la tabla del
gate de [COMPONENTS.md](COMPONENTS.md) (ambas deben coincidir con el registro
del gate; las zombie fallan). Flujo de cambio: ADR → código/spec → fichas →
pruebas → gates. El detalle de cada cambio queda en `git log`.

## Auditoría

[REFACTOR-AUDIT.md](REFACTOR-AUDIT.md) registra la auditoría y línea base de
la simplificación del sistema (2026-12-11).
