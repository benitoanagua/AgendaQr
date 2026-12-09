# ADR-0052 — Phosphor como catálogo único de iconos de producto

**Estado:** ACEPTADO — 2026-11-26
**Relacionado:** ADR-0051, ADR-0053, ADR-0063.

## Contexto

Los iconos de producto procedían de la familia previa (Moon). Phosphor la sustituye por completo; la spec es referencia de anatomía, tokens y comportamiento, no fuente de glifos.

## Decisión

1. **Phosphor es la única familia de iconos de producto** (`@phosphor-icons/core` v2.0.8, MIT). No se admiten la familia previa, Material Icons, emoji ni otra familia como fallback.
2. **`AqIcons` es la API semántica estable.** Las pantallas no importan iconos de terceros; la correspondencia semántica y el peso se resuelven en `core/ui` (mapa en [`07-iconografia.md`](../05-design-system/07-iconografia.md)).
3. **Peso por función y tamaño** (Bold/Regular/Light); no se infiere del nombre del icono ni se mezcla en un patrón sin regla explícita.
4. **Sin wrapper Compose de terceros en runtime:** su versión de Kotlin/Compose es incompatible con el stack fijado. Se importan los SVG oficiales desde una fuente versionada y se convierten a `ImageVector` locales durante la actualización de iconos; la app no carga SVG ni usa red en runtime.
5. **Importación reproducible:** cada glifo conserva nombre Phosphor, archivo original, peso, versión de origen y licencia; la conversión no modifica el path y el tinte se aplica desde `AqIcon`.
6. **Retirada verificable:** `verifyProductIconCatalog` falla si reaparece la familia previa.

## Consecuencias

- `AqIconMappingTest` y `verifyProductIconCatalog` fijan el catálogo; ampliar glifos es añadir rutas al mismo archivo sin ADR nuevo, mientras se respeten el peso y la licencia.
- Atribución MIT en `androidApp/third-party-notices/THIRD_PARTY_LICENSES.txt` e `iosApp/ThirdPartyNotices.txt`. Falta añadirla al target Xcode y enlazarla desde la pantalla legal; la verificación en CI iOS/wasmJs está registrada en `STATE.md` §2.
