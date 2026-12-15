# Reglas del repositorio

## Atribución de commits

- El autor y committer de todo commit es la persona responsable:
  `Benito Anagua <benito.anagua@gmail.com>`.
- No añadir trailers `Co-Authored-By`, ni firmas `Generated with ...`,
  ni ninguna otra atribución automática de herramientas o agentes
  (Devin, Copilot, etc.) en los mensajes de commit.
- Antes de commitear, revisar `git config user.name` y `git config user.email`
  (local y global) y confirmar que corresponden a la identidad humana.

## Design System (`Aq*`)

El Design System es spec-first (ADR-0063): la autoridad de valores visuales es
`core/ui/src/commonMain/kotlin/com/agendaqr/core/ui/theme/AqTokens.kt` (único
archivo con literales visuales) y la de medidas por componente es
`docs/05-design-system/spec/componentes.json`. La normativa vive en
`docs/05-design-system/` (`README.md`, `TOKENS.md`, `COMPONENTS.md`).
`core/ui` es la implementación de referencia de la spec; no hay runtime Flutter.

- Normas: `docs/05-design-system/` (README, TOKENS, COMPONENTS).
- Gates: `./gradlew verifyAgendaQrArchitecture` (ver `docs/QUALITY.md`).
- Galería: `./gradlew captureGallery -Pagendaqr.capture=true
  -PallowDebugSigningForRc=true`.
- Component Lab (wasmJs): showroom opcional de desarrollo; no es UI de producto,
  no participa en navegación ni es dependencia de runtime. Se ejecuta con
  `./gradlew :core:ui-lab:wasmJsBrowserDevelopmentRun` o
  `wasmJsBrowserDistribution` (ADR-0049). Su catálogo solo alimenta el showroom
  y la galería de componentes; no define contratos de pantallas.
