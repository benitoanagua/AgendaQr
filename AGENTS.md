# Reglas del repositorio

## Atribución de commits

- El autor y committer de todo commit es la persona responsable:
  `Benito Anagua <benito.anagua@gmail.com>`.
- No añadir trailers `Co-Authored-By`, ni firmas `Generated with ...`,
  ni ninguna otra atribución automática de herramientas o agentes
  (Devin, Copilot, etc.) en los mensajes de commit.
- Antes de commitear, revisar `git config user.name` y `git config user.email`
  (local y global) y confirmar que corresponden a la identidad humana.

## Design System (Compose Fluent UI)

Compose Fluent UI (`dev.nucleusframework.composefluent:fluent:1.1.2`) es la única
autoridad visual de Agenda QR. No existe un Design System propio, no existe
AqTheme, no existe MaterialTheme como sistema visual alternativo, no existe
capa de wrappers genéricos, no existe Component Lab ni galería propia.

- Dependencia: declarada en `gradle/libs.versions.toml` (`fluent`,
  `fluent-icons-extended`), publicada en Maven Central.
- Tema raíz: `FluentTheme` envuelve toda la aplicación (ver
  `AgendaQrApp` en `feature/destinations/presentation`).
- Componentes: se usan directamente desde los paquetes oficiales de Fluent
  (`io.github.composefluent.component.*`). No se crean wrappers ni
  abstracciones paralelas.
- Iconografía: los iconos de Fluent (`io.github.composefluent.icons.*`).
- Gates: `./gradlew verifyAgendaQrArchitecture` (ver `docs/QUALITY.md`).
- No existe Component Lab ni `:core:ui-lab`.
- No existe documentación de Design System anterior (`docs/05-design-system`
  fue eliminado).
