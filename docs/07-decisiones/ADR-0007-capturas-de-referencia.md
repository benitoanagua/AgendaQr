# ADR-0007 — Verificación de layout sin capturas versionadas

**Estado:** APROBADA (técnica)
**Relaciona:** ADR-0010 (instrumentados).

## Contexto

El repo no versiona imágenes (`.gitignore` ignora png/jpg/jpeg/gif/webp/bmp) y la suite de UI corre sobre Robolectric en JVM, sin emulador en CI. El render nativo de Robolectric depende del entorno (JDK, sistema operativo): el mismo código produce hashes distintos, así que un hash de captura no es una referencia estable ni formó parte del gate.

## Decisión

1. **Aceptación por aserciones** sobre la suite Robolectric. No se versionan capturas ni manifiestos de hashes.
2. **Una sola galería, bajo demanda,** fuera de git: la galería estricta por superficie en `build/captures/gallery/`, con nombres `<superficie>--<estado>--<tema>.png`, ancho único de 360 dp (metadato del manifiesto), temas `light` y `dark` y fuente al 100 %. Se genera con `./gradlew captureGallery -Pagendaqr.capture=true` (siempre completa y fresca; sin el flag es no-op). El productor es `LayoutReferenceTest`, con un mapa explícito escenario → (superficie, estado).
3. **Manifiesto** `build/captures/manifest.json` (schema `agendaqr.captures/6`): superficie, estado, tema, ancho, densidad, dimensiones reales, hash, obligatoriedad, motivo de inclusión y test de origen.
4. **`verifyScreenContract` valida la galería cuando existe:** dimensiones coherentes con 360 dp, sin duplicados byte-exactos ni repeticiones, y cobertura de `light` y `dark`. Cada estado declarado en `captureStates` debe existir en todas las configuraciones, y `captureGallery` falla si la galería queda incompleta o inválida. Sin artefactos, el gate no falla.
5. **Layout por aserciones** (`LayoutReferenceTest` y otras), en claro/oscuro, 360 dp y fuentes largas: la raíz se compone y tiene tamaño, el árbol semántico contiene texto visible y ningún nodo sobresale lateralmente (salvo contenido con scroll horizontal). Se complementa con `AqAccessibilityContractTest`, `ScreensA11yCoverageTest`, `AqTabsLayoutTest` y `AqResponsiveLayoutContractTest` (fuente 100 %/150 %) y `AqNavRailLayoutTest` (riel a 720 dp y 200 %).

## Consecuencias

- Verificación determinista, independiente de JDK y sistema operativo; el repo no contiene capturas.
- No hay galería de tablet ni de fuente al 200 %. Esas superficies y la regresión puramente estética (color o espaciado sutil) quedan cubiertas por el contrato de tokens (`AqSchemeTest`, `AqContrastPairsTest`, `AqTypographyTest`) y por revisión humana en dispositivo, declarada NO VERIFICADO en CI.
- La captura toma la raíz de la pantalla: los diálogos de confirmación y las hojas no aparecen en la imagen de la pantalla que las abre; se verifican por semántica (`*_has_no_destructive_dialog_by_default`).
- `-PallowDebugSigningForRc=true` solo afecta a la firma `release` de `androidApp`; la galería no lo necesita.
- Compilar y pasar estas pruebas no sustituye la validación en hardware real.
