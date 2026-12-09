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

El Design System es spec-first (ADR-0063): la autoridad es la especificación en
`docs/05-design-system/` y sus archivos máquina-legibles bajo
`docs/05-design-system/spec/` (`tokens.json`, `componentes.json`).
`core/ui` es la implementación de referencia de la spec; no hay runtime Flutter.

- Normas: `docs/05-design-system/` (contrato, tokens, catálogo).
- Gates: `./gradlew verifyAgendaQrArchitecture` (ver `docs/QUALITY.md`).
- Galería: `./gradlew captureGallery -Pagendaqr.capture=true
  -PallowDebugSigningForRc=true`.
- Component Lab (wasmJs): `./gradlew :core:ui-lab:wasmJsBrowserDevelopmentRun`
  o `wasmJsBrowserDistribution`; registro en
  `docs/05-design-system/08-component-lab.md` (ADR-0049).
