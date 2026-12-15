# Auditoría del Design System (refactor de simplificación)

Documento temporal de la auditoría previa a la refactorización. Registra la
línea base (estado inicial verificado) y el inventario de duplicaciones.
La historia de decisiones queda en `git log` y en los ADR de `docs/07-decisiones`.

Fecha: 2026-12-11. Rama de trabajo: refactor del design system sin cambio
visual, de comportamiento ni de accesibilidad.

## 1. Línea base (antes de modificar código)

- Compilación y tests: `./gradlew :core:ui:testDebugUnitTest -PallowDebugSigningForRc=true`
  → BUILD SUCCESSFUL (48 tareas, todas las pruebas existentes pasan; ninguna
  falla conocida antes del refactor).
- `verifyAgendaQrArchitecture` agrupa 29 tareas registradas en
  `build-logic/src/main/kotlin/agendaqr.design-system.gradle.kts`.
- Nota de entorno: el build exige `-PallowDebugSigningForRc=true` para firmar
  debug en local (ver `docs/OPERATIONS.md`).

## 2. Inventario cuantitativo inicial

| Métrica | Valor inicial |
|---|---:|
| Líneas de `AqTokens.kt` | 1381 |
| Roles semánticos (`AqColorScheme`) | 61 |
| Miembros de la fachada `AqColor` | 63 |
| Colores en `AqPalette` (incl. derivados por tema) | 65 |
| `AqSpacing` / `AqSize` (dos escalas con valores solapados 2–48 dp) | 12 / 11 |
| `AqLayout` (geometría por componente) | 112 |
| `AqMetrics` | 43 |
| `AqRadius` + `AqCorner` (radios duplicados) | 7 / 8 |
| `AqType` / `AqTracking` / `AqTextStyles` | 68 / 10 / 25 |
| `AqMotion` (constantes + curvas) | 20 + 9 |
| `AqShadow` (niveles) | 4 |
| Archivos normativos en `docs/05-design-system/` | 14 md + 3 JSON |
| Generadores en build-logic | 2 (`generateAqTokens`, `generateSpecFixtures`) |
| Gates (tareas `tasks.register`) | 29 |
| Excepciones de gate (registro E-xx) | 15 |
| Tests `@Test` en `:core:ui` | 137 androidUnitTest + 60 commonTest |

## 3. Hallazgos de duplicación y sobreingeniería

### 3.1 Generación muerta y doble fuente de verdad

- `generateAqTokens` (`GenerateAqTokensTask.kt`) genera
  `core/ui/build/generated/aqTokens/kotlin/AqGeneratedTokens.kt` desde
  `spec/tokens.json`, pero **ningún source set lo compila ni lo consume**
  (no hay `srcDir("generated/aqTokens")`; cero referencias a
  `AqGeneratedTokens` en `src/`). Artefacto muerto.
- `verifyTokensInSync` compara textualmente `spec/tokens.json` contra el
  `AqTokens.kt` escrito a mano: obliga a mantener **dos copias** de cada valor
  (JSON + Kotlin) con un gate débil (comprueba que el literal aparezca, no el
  nombre). La tercera copia vive en los tests (`AqSchemeTest` fija 168 literales
  ARGB; `AqTokenTest`/`AqTokenScaleTest` re-listan dp).
- `spec/tokens.json` además duplica valores bajo nombres legacy
  (Dragon Ball: `goku`/`gohan`/`bulma`/`beerus`/`trunks`/`heles`/`jiren`/
  `piccolo`) idénticos a `canvas`/`surface`/`ink`/`line`/`inkMuted`/
  `onBrand`/`qrCanvas`, y una capa `comp` que reedita valores de `AqLayout`.
- `spec/componentes.json` + `generateSpecFixtures` SÍ tienen consumidor real
  (`SpecFixtures.kt` → `SpecConformanceTest`, `SpecRenderedTest`,
  `verifySpecConformanceCoverage`); se conservan.

### 3.2 Tokens sin consumidores (0 usos en todo el repo, .kt y .kts)

- `AqMotion`: `DurationEntryMs`, `DurationExitMs`, `DurationEntryShortMs`,
  `DurationEntryLongMs`, `DurationExitShortMs`, `DurationExitLongMs`
  (duplicados de `DurationShort/Medium/LongMs`); curvas `Easings.In`, `Out`,
  `InOut`, `Linear`, `FastOutSlowIn`, `EntryIn`, `ExitOut` (solo se usan
  `Standard` ×6 e `InOutCubic` ×23).
- `AqLayout` (11): `BreadcrumbItemGap`, `ChipGap`, `DropdownMargin`,
  `OverlayDistanceToTarget`, `RadioOuterRadius`, `TableSortIconGap`,
  `TableSortIconSize`, `TooltipArrowBaseWidth`, `TooltipArrowLength`,
  `TooltipArrowTipDistance`, `TooltipContentPadding`.
- `AqMetrics` (7): `ButtonLargeHorizontalPadding`, `ContentMaxWidth`,
  `DialogMaxWidthFraction`, `FabClearance`, `GridIconContainerSize` (solo
  referenciado por el propio gate), `ListRowEndMetaMinWidth`,
  `ListRowEndMetaStackFontScale`.
- `AqComposition.AvatarBadgeMarginFraction`; `AqTracking` (9 de 10 miembros
  son alias de `Normal`); `AqType` (13 alias `LineHeight*`/`Body6`/`Body8` sin
  uso); `AqTextStyles.Mono`/`MonoAmount`.
- `AqLayout.Zero` (11 usos) y `AqLayout.ScreenMargin` (1) duplican
  `AqSpacing.None` y `AqSpacing.ScreenMargin`.

### 3.3 Radios duplicados

`AqRadius` (ExtraSmall 2, Small 4, Medium 8, Large 12, ExtraLarge 16, GridIcon
8, Round 9999) y `AqCorner` (InteractiveXs/SurfaceXs 4, InteractiveSm/SurfaceSm
8, InteractiveMd/SurfaceMd 12, SurfaceLg 16) son la misma escala partida en dos
objetos con categorías artificiales `Interactive*`/`Surface*` sin diferencia
funcional. `AqRadius` solo lo usa `AqThemeShapes`, `AqSquircleShape.Circle` y
un test.

### 3.4 Documentación

- 14 archivos md normativos; las tablas de tokens de `02`/`03` espejan
  `tokens.json` y `AqTokens.kt` (triplicación); `04-componentes.md` (890
  líneas) repite fichas duplicadas al final y espeja `componentes.json`;
  `11-layout-responsive.md` duplica la tabla tipográfica de `03` y las
  secciones de `05-patrones.md`.
- Gates anclados a rutas concretas: `00-contrato-normativo-diseno.md`
  (tabla de excepciones del gate), `04-componentes.md` (catálogo `vigente`),
  `spec/tokens.json`, `spec/componentes.json`, `spec/excepciones.json`.
- `verifyDocs`: todo `.md` bajo `docs/` debe enlazarse desde `docs/README.md`;
  los enlaces `.md` rotos fallan; no admite marcadores transitorios de trabajo
  pendiente ni numeración de rondas/fases en los textos.
- `spec/excepciones.json` tiene el id `E-58` duplicado y re-lista
  componentes ya cubiertos por E-25/E-27/E-29/E-30 (E-63…E-67).
- Punteros obsoletos: `agendaqr.wasm-app.gradle.kts` cita
  `15-component-lab.md` (no existe); `12-gobernanza.md` cita `spec/VERSION` y
  `CHANGELOG.md` (no existen); `docs/04-ux/03-contrato-interaccion-pantallas.md`
  (generado por `ScreenContractGate.kt`) enlaza `00-contrato-normativo-diseno.md`.

### 3.5 Colores

En Kotlin (`AqPalette`/`AqColorScheme`) los valores idénticos tienen roles
semánticos distintos y documentados (p. ej. `textSecondary`/`textPlaceholder`/
`textTertiary` comparten `inkMuted` por ADR-0060; `qrCanvas` es blanco en
ambos temas por X-03; `black`/`lightInk` son roles distintos). Se conservan.
Los alias puros (nombres legacy) viven solo en `tokens.json` y desaparecen al
eliminar ese archivo.

## 4. Plan ejecutado (resumen de decisiones)

1. **Tokens (fase 1):** eliminar los miembros sin consumidores listados en
   3.2; fusionar `AqRadius` en `AqCorner` (una sola escala de radios);
   colapsar `AqTracking` a `Normal`; unificar ceros y margen de pantalla en
   `AqSpacing`; reducir `AqMotion` a las duraciones y curvas usadas.
2. **Generación (fase 2):** eliminar `GenerateAqTokensTask`, `generateAqTokens`,
   `verifyTokensInSync` y `spec/tokens.json`. `AqTokens.kt` pasa a ser la única
   fuente de verdad de tokens (opción B: el generador parcial producía un
   artefacto muerto y forzaba duplicación). Se conservan `componentes.json` +
   `generateSpecFixtures` y `excepciones.json` por tener consumidores reales.
3. **Documentación (fase 3):** consolidar la normativa en `README.md`,
   `TOKENS.md` y `COMPONENTS.md` (los gates se actualizan a las nuevas rutas);
   licencias en archivo aparte; ADR históricos permanecen en `docs/07-decisiones`.
4. **Gates (fase 4):** retirar `verifyTokensInSync`; actualizar rutas del
   catálogo y del registro de excepciones; simplificar la regla de ancho fijo de
   `AqQuickAction`; eliminar la función muerta `fidelityCoverageExceptions`.
5. **Componentes (fase 5):** solo renombrados mecánicos de tokens; sin cambios
   de API, apariencia ni comportamiento.
6. **Verificación (fase 6):** `./gradlew verifyAgendaQrArchitecture
   -PallowDebugSigningForRc=true` + tests de `:core:ui` y de
   `:feature:destinations:presentation`.

## 5. Resultado (después)

Verificación ejecutada el 2026-12-11:

- `./gradlew verifyAgendaQrArchitecture -PallowDebugSigningForRc=true` →
  **BUILD SUCCESSFUL** (todos los gates: verifyDocs 54 documentos,
  verifyDesignSystemCompliance + fixtures, verifySpecConformance +
  cobertura, verifyCatalogCoversExports 85 componentes, verifyComponentRegistry
  85/85, verifyScreenContract 19 superficies/66 capturas, verifyLayoutGeometry,
  verifyControlMinSize, etc.).
- Tests: 593 tests en `:core:ui` + `:feature:destinations:presentation`
  (testDebugUnitTest) → **0 fallos, 0 errores**.
- Corrección incidental: `AqPalette.popo` (referencia inexistente en
  `AqShadowPlatform.ios/wasmJs.kt`, error de compilación preexistente en esos
  targets) → `AqPalette.black`, coherente con Android.

| Métrica | Antes | Después |
|---|---:|---:|
| Líneas de `AqTokens.kt` | 1381 | 1266 |
| Miembros de objetos de tokens (suma) | 361 | 322 |
| `AqLayout` | 112 | 99 |
| `AqMetrics` | 43 | 36 |
| `AqType` | 68 | 53 |
| `AqTracking` | 10 | 1 |
| `AqTextStyles` | 25 | 23 |
| `AqMotion` constantes + curvas | 20 + 9 | 12 + 2 |
| Escalas de radios (`AqRadius`+`AqCorner`+`AqSquircles` cats) | 7 + 8 (15 vals, 2 objetos + cats) | 7 (1 objeto) |
| Roles semánticos `AqColorScheme` | 61 | 61 (sin cambio: roles con semántica propia) |
| Archivos normativos en `docs/05-design-system/` | 14 md + 3 JSON | 5 md + 2 JSON |
| Generadores en build-logic | 2 | 1 (`generateSpecFixtures`; `generateAqTokens` y `AqGeneratedTokens` muertos eliminados) |
| Gates (tareas registradas) | 29 | 27 |
| Excepciones de gate (registro E-xx) | 15 | 15 (sin zombies; duplicados de `excepciones.json` limpiados: E-58 duplicado → E-72, E-63…E-67 redundantes eliminados) |
| Fuentes de verdad de tokens | 3 (tokens.json + AqTokens.kt + tests) | 1 (`AqTokens.kt`; `componentes.json` solo para medidas con consumidor real) |

Notas: los valores visuales no cambiaron (los renombrados son 1:1;
`verifyTokensInSync` ya no existe porque ya no hay segunda copia que sincronizar).
El target wasmJs tenía un error de compilación preexistente no cubierto por los
gates (`LocalConfiguration` en `AqTheme.kt`); no introducido ni agravado por
este refactor.
