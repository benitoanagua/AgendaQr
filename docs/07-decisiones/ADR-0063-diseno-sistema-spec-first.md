# ADR-0063 — Design System spec-first; Moon como inspiración histórica

**Estado:** ACEPTADO — 2026-12-09

## Contexto

El design system era un port fiel de Moon Design (Flutter): Moon definía tokens, anatomía, geometría, estados, movimiento y accesibilidad, y un comparador pixel Moon↔Aq era la evidencia. El producto no tenía una autoridad propia: sin Moon como referencia no había documento que dijera qué es el design system de Agenda QR.

## Decisión

El sistema pasa a ser **spec-first** y se denomina provisionalmente **Aq Design System** (por el prefijo público `Aq*`):

- La única autoridad es la especificación de `docs/05-design-system/` y sus archivos máquina-legibles en `spec/` (`tokens.json`, `componentes.json`, `excepciones.json`).
- `core/ui` (Kotlin/Compose) es la implementación de referencia; nunca redefine la spec.
- Los nombres públicos `Aq*` no cambian. Los nombres de paleta de Moon (`piccolo`, `beerus`, `goku`…) dejan de usarse como identificadores y se sustituyen por nombres propios (`brand`, `line`, `canvas`…) con los mismos valores.
- Moon es **inspiración histórica**: se conservan el crédito y la licencia MIT mientras queden valores derivados (ver `10-licencias-terceros.md`).
- Se retiran el harness de comparación pixel, la evidencia Moon, los gates `verifyMoonFidelity*` y los ADR de fidelidad. Se añaden `generateAqTokens` y el gate `verifyTokensInSync`.

## Consecuencias

La verificación pasa de Moon a la spec propia: geometría, estados y contraste se prueban contra `spec/` sin relajar umbrales. La historia de la transición vive en `git log`.
