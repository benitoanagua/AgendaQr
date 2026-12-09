# Design System — Agenda QR

**Estado:** Normativo. **Decisión vigente:** ADR-0063 (Design System spec-first; Moon como inspiración histórica). **Implementación:** Kotlin Multiplatform / Compose en `core/ui`.

El Design System de Agenda QR (provisionalmente "Aq Design System", coherente con el prefijo público `Aq*`) es **spec-first**: la única autoridad es la especificación de este directorio y sus archivos máquina-legibles bajo `spec/`. `core/ui` es la implementación de referencia de la spec; la implementación nunca redefine la spec.

## Jerarquía de fuentes

| Nivel | Archivo | Responsabilidad |
|---|---|---|
| [README](README.md) | Entrada única: principios, precedencia, gobernanza y validación |
| [01-principios.md](01-principios.md) | Identidad, principios y anti-patrones (no es Material) |
| [02-fundamentos.md](02-fundamentos.md) | Color, tipografía, forma/squircle, elevación, movimiento, layout, estados, iconografía, adaptación a tamaños de ventana |
| [03-tokens.md](03-tokens.md) | Tablas legibles de tokens; espeja `spec/tokens.json` |
| [04-componentes.md](04-componentes.md) | Catálogo `Aq*`: inventario, medidas por tamaño, reglas de ancho/altura/área táctil; espeja `spec/componentes.json` |
| [05-patrones.md](05-patrones.md) | Composiciones de producto (nav, búsqueda, empty state, swipe, refresh, formularios, acciones, selección, alertas) |
| [06-accesibilidad.md](06-accesibilidad.md) | Contraste AA, foco, área táctil 48 dp, escala de fuente 200 %, reduced motion, semántica |
| [07-iconografia.md](07-iconografia.md) | Mapa semántico de los conceptos `AqIcons` hacia Phosphor |
| [08-component-lab.md](08-component-lab.md) | Component Lab web (wasmJs): ejecución y registro de componentes |
| [09-verificacion.md](09-verificacion.md) | Qué gates/pruebas verifican la spec y cómo se ejecutan |
| [10-licencias-terceros.md](10-licencias-terceros.md) | Licencias, atribución y distribución de recursos |
| [00-contrato-normativo-diseno.md](00-contrato-normativo-diseno.md) | Contrato normativo, reglas obligatorias y registro de excepciones del gate |

## Archivos máquina-legible (fuente de verdad)

| Archivo | Responsabilidad |
|---|---|
| [`spec/tokens.json`](spec/tokens.json) | Tokens DTCG (capas `ref`, `sys`, `comp`); generados en `AqGeneratedTokens` |
| [`spec/componentes.json`](spec/componentes.json) | Medidas por componente y tamaño, en dp |
| [`spec/excepciones.json`](spec/excepciones.json) | Excepciones de cobertura de conformidad |

## Reglas de uso

1. **La spec es la autoridad.** Ningún valor numérico, color, radio, sombra ni duración se define fuera de `spec/tokens.json`, `spec/componentes.json` y la capa de tokens `AqTokens.kt`. Los componentes y pantallas consumen roles semánticos (`AqColor`, `AqSpacing`, `AqType`, `AqMotion`, `AqCorner`, `AqSize`, `AqLayout`, `AqMetrics`, `AqShadow`), nunca literales visuales.
2. **Nombres públicos `Aq*` inmutables.** Los nombres de componentes y roles semánticos no cambian; las pantallas de `feature/` no se tocan salvo comentarios.
3. **Material solo en el adaptador.** `MaterialTheme` solo puede existir en el adaptador interno de tipos (`AqTheme` / `AqMaterialTypography`); no aporta valores visuales ni se usa en `feature/`, `androidApp`, `iosApp` ni `shared`.
4. **Sin wrappers `AqMoon*`.** No crear wrappers, componentes duplicados ni estilos locales.
5. **Cero cambio visual sin tocar la spec.** Cualquier cambio visual se hace editando `spec/tokens.json` o `spec/componentes.json`, regenerando (`./gradlew generateAqTokens` / `./gradlew generateSpecFixtures`), actualizando la ficha de componente, las pruebas y la galería, y registrando la decisión como ADR.

## Cómo cambiar la spec

1. Editar `spec/tokens.json` (valores) o `spec/componentes.json` (medidas).
2. Regenerar: `./gradlew generateAqTokens` (tokens) y `./gradlew generateSpecFixtures` (medidas).
3. El gate `verifyTokensInSync` verifica que `spec/tokens.json` siga siendo la fuente de verdad de `AqTokens.kt`.
4. Actualizar la ficha del componente en `04-componentes.md` y las tablas de `03-tokens.md`.
5. Registrar la decisión de identidad como ADR nuevo (ver `01-principios.md`, "Registro de decisiones de identidad").

## Validación

Ejecutar las tareas de `docs/QUALITY.md`. Como mínimo:

- `./gradlew verifyAgendaQrArchitecture` (incluye `verifyDocs`, `verifyNoScripts`, `verifyDesignSystemCompliance`, `verifyDesignSystemFixtures`, `verifyControlMinSize`, `verifyLayoutGeometry`, `verifySpecConformance`, `verifySpecConformanceCoverage`, `verifyComponentRegistry`, `verifySharedComponentConfiguration`, `verifyProductIconCatalog`, `verifyTokensInSync`, `verifyScreenContract`, `verifyUxTransitionContracts`).
- `./gradlew :core:ui:testDebugUnitTest` y `:feature:destinations:presentation:testDebugUnitTest` (mismos resultados que la línea base; sin relajar umbrales ni tolerancias — R1: cero cambio visual).
- `./gradlew captureGallery -Pagendaqr.capture=true -PallowDebugSigningForRc=true` (capturas claro/oscuro idénticas a la línea base).

La historia de cambios vive en `git log`; los documentos describen el estado actual, sin rondas, fases, auditorías ni evidencia pixel obsoleta.
