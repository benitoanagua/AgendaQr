# Verificación del Design System

**Estado:** Normativo — vigente.

La spec se verifica mediante gates y pruebas estáticas (no hay comparador pixel ni harness Flutter). Todas las pruebas de geometría, estados y contraste existentes deben seguir pasando sin relajar umbrales ni tolerancias (R1: cero cambio visual).

## Gates y qué verifican

| Gate | Qué verifica | Cómo ejecutar |
|---|---|---|
| `verifyTokensInSync` | `spec/tokens.json` es fuente de verdad de `AqTokens.kt` (mismos valores) | `./gradlew verifyTokensInSync` |
| `verifySpecConformance` | literales visuales fuera de tokens, símbolos legacy, catálogo completo, excepciones, cobertura de galería | `./gradlew verifySpecConformance` |
| `verifySpecConformanceCoverage` | cada `Aq*` del registro tiene fixture en `spec/componentes.json` o excepción E-nn | `./gradlew verifySpecConformanceCoverage` |
| `verifySpecConformanceFixtures` | self-test del gate de cobertura | `./gradlew verifySpecConformanceFixtures` |
| `verifyDesignSystemCompliance` + `verifyDesignSystemFixtures` | invariantes de diseño (literales, imports, copy, bordes, interacción cruda, tabla de excepciones) | `./gradlew verifyDesignSystemCompliance verifyDesignSystemFixtures` |
| `verifyControlMinSize` | `AqMetrics.ControlMinSize == 48.dp` | `./gradlew verifyControlMinSize` |
| `verifyLayoutGeometry` | suite `AqLayoutGeometryTest` (360 dp, claro/oscuro, fuente 100 %/150 %) + patrones prohibidos | `./gradlew verifyLayoutGeometry` |
| `verifyComponentRegistry` | todo `Aq*` público tiene entrada en `AqComponentRegistry` | `./gradlew verifyComponentRegistry` |
| `verifyProductIconCatalog` | `AqIcons` → Phosphor v2.0.8; sin vectores de la familia retirada | `./gradlew verifyProductIconCatalog` |
| `verifyDocs` | enlaces vivos, todo `.md` alcanzable desde `docs/README.md`, sin marcadores transitorios, ADR citadas existentes | `./gradlew verifyDocs` |
| `verifyNoScripts` | sin scripts sh/py/js fuera de herramientas | `./gradlew verifyNoScripts` |

Todas estas tareas se agregan en `./gradlew verifyAgendaQrArchitecture`.

## Pruebas de componentes (`:core:ui`)

- `SpecConformanceTest`: cada fila de `SpecFixtures` (generada desde `spec/componentes.json`) contra `SpecActuals`, tolerancia 0 dp.
- `SpecRenderedTest`: bounds renderizados de cada `Aq*` contra `SpecFixtures`.
- `ComponentsV1Test`: geometría de componentes sin familia en el spec (`AqSelect`, `AqCombobox`, `AqPagination`, `AqSidebar`, `AqLeaderboard`).
- `AqContrastPairsTest`, `AqSchemeTest`, `AqAccentTest`, `AqTokenTest`, `AqTypographyTest`, `AqShadowGeometryTest`: tokens, contraste, tipografía, sombras.

## Galería de capturas

`./gradlew captureGallery -Pagendaqr.capture=true -PallowDebugSigningForRc=true` produce la galería estricta por superficie (360 dp, claro/oscuro, fuente 100 %) y `verifyScreenContract` la valida cuando existe. Las capturas claro/oscuro deben ser idénticas a la línea base (R1).

## Qué se retiró

El comparador pixel y el harness Flutter (`tools/moon-compare`), el SDK Flutter de referencia (`tools/moonref`), la evidencia pixel (`docs/05-design-system/evidencia/`), los gates `verifyMoonFidelity*` y el haránez Dart/Flutter se retiraron. La fuente de verdad geométrica es ahora `spec/componentes.json` y la fuente de tokens es `spec/tokens.json`.
