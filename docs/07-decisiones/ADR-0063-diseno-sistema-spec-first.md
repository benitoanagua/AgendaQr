# ADR-0063 — Design System spec-first; Moon como inspiración histórica

**Estado:** ACEPTADO — 2026-12-09  
**Relacionado:** ADR-0063 es la decisión vigente; sustituye a los ADR retirados de fidelidad y evidencia Moon (ver historial en `git log`).

## 1. Contexto

El Design System de Agenda QR era un port fiel de Moon Design (Flutter): Moon definía tokens, anatomía, componentes, geometría, estados, movimiento y accesibilidad, y `core/ui` reproducía cada valor 1:1. La autoridad visual residía en Moon y en el comparador pixel Moon↔Aq (`tools/moon-compare`, `docs/05-design-system/evidencia/`), no en una especificación propia del producto.

Ese acoplamiento deja al sistema sin una autoridad interna: si Moon deja de ser referencia, no existe un documento que diga qué es el design system de Agenda QR ni qué valores lo definen.

## 2. Decisión

El Design System pasa a ser **spec-first** y se denomina provisionalmente **Aq Design System** (coherente con el prefijo público `Aq*`):

- La única autoridad es la especificación en `docs/05-design-system/` (principios, fundamentos, tokens, componentes, patrones, accesibilidad, iconografía, verificación, licencias) y sus archivos máquina-legibles bajo `docs/05-design-system/spec/` (`tokens.json`, `componentes.json`, `excepciones.json`).
- `core/ui` (Kotlin/Compose) es la implementación de referencia de la spec; la implementación nunca redefine la spec.
- Los nombres públicos `Aq*` de componentes y roles semánticos no cambian.
- Moon pasa a ser **inspiración histórica**: se conserva el crédito y la licencia MIT mientras queden valores derivados (colores `moon_tokens`, medidas `moon_design`), y el aviso de atribución permanece en `10-licencias-terceros.md` y en los avisos Android/iOS.
- Se retira: `tools/moon-compare/` (harness Dart/Flutter y comparador pixel), `docs/05-design-system/evidencia/` (informes y `moon-ref-metricas.json`), los gates `verifyMoonFidelity*` y `verifyNoPreviousDesignSystem`, los ADR de fidelidad/evidencia Moon (0044, 0046, 0047, 0048, 0050), y toda referencia colgante al SDK `tools/moonref/` y al JSON de Figma no versionado.
- Se añaden: `spec/tokens.json` (origen máquina-legible de los tokens) y `spec/componentes.json` (medidas por componente/tamaño), una tarea de generación `generateAqTokens` y el gate `verifyTokensInSync`.

## 3. Consecuencias

- Ningún valor numérico, color, radio, sombra ni duración cambia (R1: cero cambio visual). La fuente de verificación pasa de Moon a la spec propia; las pruebas de geometría, estados y contraste existentes deben seguir pasando sin relajar umbrales ni tolerancias.
- La especificación es legible por máquina y por humanos; `03-tokens.md` espeja `spec/tokens.json` y `04-componentes.md` espeja `spec/componentes.json`.
- Los nombres de paleta de Moon (`piccolo`, `beerus`, `goku`, …) dejan de usarse como identificadores de código; se sustituyen por nombres propios (`brand`, `line`, `canvas`, …) con los mismos valores.
- La historia de la transición vive en `git log`; los documentos describen el estado actual, sin rondas, fases, auditorías ni evidencia pixel obsoleta.
