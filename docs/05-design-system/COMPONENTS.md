# Catálogo de componentes Aq*

**Estado:** Normativo — catálogo único de componentes del Aq Design System.
La autoridad de valores (color, espaciado, radios, tipografía, movimiento,
sombras) es `core/ui/.../theme/AqTokens.kt` (ver [TOKENS.md](TOKENS.md)); las
medidas por tamaño espejan [`spec/componentes.json`](spec/componentes.json)
(en dp, estado en reposo, tolerancia 0, verificadas por `SpecConformanceTest`).

## Tabla de inventario
| Componente | Variantes / tamaños | Aq* | Estado |
|---|---|---|---|
| AqButton | lg, md, sm, xl, xs | AqButton | vigente |
| AqTextInput | lg, md, sm, xl | AqTextInput | vigente |
| AqChip | md, sm | AqChip | vigente |
| AqTag | sm, x2s, xs | AqTag | vigente |
| AqAvatar | lg, md, sm, x2l, xl, xs | AqAvatar | vigente |
| AqSwitch | sm, x2s, xs | AqSwitch | vigente |
| AqSegmentedControl | md, sm | AqSegmentedControl | vigente |
| AqTabBar | md, sm | AqTabBar | vigente |
| AqPillTab | md, sm | AqPillTab | vigente |
| AqMenuItem | md | AqMenuItem | vigente |
| AqAccordion | lg, md, sm, xl | AqAccordion | vigente |
| AqAlert | xl | AqAlert | vigente |
| AqModal | md | AqModal | vigente |
| AqDrawer | md | AqDrawer | vigente |
| AqSidebar | md | AqSidebar | vigente |
| AqDropdown | md | AqDropdown | vigente |
| AqPopover | md | AqPopover | vigente |
| AqTooltip | md | AqTooltip | vigente |
| AqToast | md | AqToast | vigente |
| AqTextArea | md | AqTextArea | vigente |
| AqTextInputGroup | xl | AqTextInputGroup | vigente |
| AqAuthCode | xl | AqAuthCode | vigente |
| AqSelect | lg, md, sm, xl | AqSelect | vigente |
| AqCombobox | lg, md, sm, xl | AqCombobox | vigente |
| AqSearchInput | lg, md, sm, xl | AqSearchInput | vigente |
| AqRadio | xs | AqRadio | vigente |
| AqCheckbox | xs | AqCheckbox | vigente |
| AqCircularLoader | lg, md, sm, x2s, xs | AqCircularLoader | vigente |
| AqCircularProgress | lg, md, sm, x2s, xs | AqCircularProgress | vigente |
| AqLinearProgress | md | AqLinearProgress | vigente |
| AqProgressBar | md | AqProgressBar | vigente |
| AqProgressPin | md | AqProgressPin | vigente |
| AqLeaderboard | md | AqLeaderboard | vigente |
| AqPagination | sm | AqPagination | vigente |
| AqEmptyPlaceholder | md | AqEmptyPlaceholder | vigente |
| AqLinearLoader | x2s, x3s, x4s, x5s, x6s | AqLinearLoader | vigente |
| AqTable | md | AqTable | vigente |
| AqActionGroup | md | AqActionGroup | vigente |
| AqAmountInput | md | AqAmountInput | vigente |
| AqAppBar | md | AqAppBar | vigente |
| AqBottomNavigation | md | AqBottomNavigation | vigente |
| AqBottomSheet | md | AqBottomSheet | vigente |
| AqCarousel | sm, md | AqCarousel | vigente |
| AqCheckboxSet | md | AqCheckboxSet | vigente |
| AqChipRow | md | AqChipRow | vigente |
| AqChoiceSet | md | AqChoiceSet | vigente |
| AqDockAction | md | AqDockAction | vigente |
| AqDotIndicator | md | AqDotIndicator | vigente |
| AqEditorialHeader | md | AqEditorialHeader | vigente |
| AqSurface | md | AqSurface | vigente |
| AqErrorMessage | md | AqErrorMessage | vigente |
| AqEvidenceTag | md | AqEvidenceTag | vigente |
| AqFavoriteToggle | md | AqFavoriteToggle | vigente |
| AqFormEntry | md | AqFormEntry | vigente |
| AqFormSection | md | AqFormSection | vigente |
| AqHairline | md | AqHairline | vigente |
| AqHelperMessage | md | AqHelperMessage | vigente |
| AqKeypad | md | AqKeypad | excepción |
| AqListSection | md | AqListSection | vigente |
| AqLoadMore | md | AqLoadMore | vigente |
| AqNavLink | md | AqNavLink | vigente |
| AqPinDots | md | AqPinDots | vigente |
| AqProgressBlock | md | AqProgressBlock | vigente |
| AqPullToRefresh | md | AqPullToRefresh | vigente |
| AqQrPreview | md | AqQrPreview | excepción |
| AqQuickAction | md | AqQuickAction | vigente |
| AqScannerFrame | md | AqScannerFrame | excepción |
| AqScreen | md | AqScreen | vigente |
| AqSectionTitle | md | AqSectionTitle | vigente |
| AqSelectAll | md | AqSelectAll | vigente |
| AqSelectionToolbar | md | AqSelectionToolbar | vigente |
| AqSkeletonBlock | md | AqSkeletonBlock | vigente |
| AqSkeletonLine | md | AqSkeletonLine | vigente |
| AqSuccessCheck | md | AqSuccessCheck | vigente |
| AqSwipeActions | md | AqSwipeActions | vigente |
| AqText | md | AqText | vigente |
| AqThumbnail | md | AqThumbnail | vigente |
| AqThumbnailFallback | md | AqThumbnailFallback | vigente |
| AqThumbnailSkeleton | md | AqThumbnailSkeleton | vigente |
| AqToastHost | md | AqToastHost | vigente |

Un componente está en el catálogo o no está; no existen estados "adoptado" / "pendiente".
Cada Aq* público está registrado en `AqComponentRegistry` (`verifyComponentRegistry`); `verifySharedComponentConfiguration` comprueba que la galería y el showroom consumen ese mismo registro.

## Fichas de componente

Cada ficha sigue la plantilla obligatoria: propósito, anatomía, variantes y tamaños (tokens), matriz de estados, comportamiento, accesibilidad, contenido, adaptación y conformidad. Las medidas se expresan con tokens (`AqSize.*`, `AqCorner.*`, `AqSpacing.*`), nunca literales, y espejan `spec/componentes.json`.

### AqButton

1. **Propósito y cuándo usar / cuándo no.** Acción primaria, secundaria o terciaria de una pantalla. Usar para la acción principal del usuario; no como navegación pura (usar `AqTab`/`AqNavLink`).
2. **Anatomía.** contenedor, etiqueta, icono opcional (leading/trailing), indicador de loading.
3. **Variantes y tamaños.** xs (alto 24 = `AqSize.Xs`, radio 4 = `AqCorner.Small`, relleno 8 = `AqSize.X4s`, hueco 4 = `AqSize.X5s`), sm (32 / `AqCorner.Medium` / 12 / 4), md (40 / `AqCorner.Medium` / 16 / 8), lg (48 / `AqCorner.Medium` / 16 / 12), xl (56 / `AqCorner.Large` / 24 / 16). `fullWidth` llena el ancho del padre; el alto sigue el tamaño.
4. **Matriz de estados.** reposo (relleno `surface`, borde `functionalBorder` ≥ 3:1 en variante Default; relleno `brandFill` en Primary), hover (`brandFillHover`), pressed (escala 0,96, sin cambiar relleno ni texto, `AqMotion.DurationMediumMs`), disabled (opacidad 0,6), loading (indicador, sin relleno nuevo), seleccionado (`brandFillSelected`), error (`dangerFill` si es variante destructiva).
5. **Comportamiento e interacción.** clic, foco visible, área táctil ≥ 48 dp (`AqTouchTarget` sin deformar la caja), desactivar animación con reduced motion.
6. **Accesibilidad.** rol `Role.Button`, etiqueta accesible, contraste texto/fondo ≥ 4,5:1.
7. **Contenido.** etiqueta del llamador (AppStrings), nunca copy hardcodeado en el componente.
8. **Adaptación.** 360 dp, claro/oscuro, fuente 150–200 %, fullWidth opcional.
9. **Conformidad.** `SpecConformanceTest` / `SpecRenderedTest` (tolerancia 0 dp).

### AqTextInput

1. **Propósito.** Campo de entrada de texto. Usar para entrada libre; no para selección cerrada (usar `AqSelect`).
2. **Anatomía.** etiqueta (superior en sm/md/lg, flotante solo en xl), caja, icono leading/trailing opcional, mensaje de ayuda/error.
3. **Variantes y tamaños.** sm (alto 32 = `AqSize.Xs`, radio `AqCorner.Small`, relleno 8), md (40 / `AqCorner.Medium` / 12), lg (48 / `AqCorner.Medium` / 12), xl (56 / `AqCorner.Medium` / 16). Padding vertical sm 2 / md 4 / lg 6 / xl 9 (`AqLayout.InputPaddingVertical*`).
4. **Matriz de estados.** reposo (borde `functionalBorder` ≥ 3:1), foco (borde `brand`), error (borde `Danger`), disabled (opacidad 0,6), readonly.
5. **Comportamiento.** entrada de texto, foco, validación en blur, área táctil ≥ 48 dp sin deformar caja.
6. **Accesibilidad.** rol `Role.TextInput`, `contentDescription` = nombre accesible, label visual no duplica semántica.
7. **Contenido.** valor y placeholder del llamador.
8. **Adaptación.** 360 dp, claro/oscuro, fuente grande, etiqueta superior vs flotante por tamaño.
9. **Conformidad.** `SpecConformanceTest`, `AqTextAreaContractTest`, `verifySpecConformance`.

### AqChip

1. **Propósito.** Opción compacta, atajo o filtro. Usar en grupos (`AqChipGroup`); no como botón de acción principal.
2. **Anatomía.** fondo, etiqueta, icono opcional, conteo opcional, borde opcional.
3. **Variantes y tamaños.** sm (alto 32, radio `AqCorner.Small`, relleno 12, hueco 8), md (40 / `AqCorner.Medium` / 16 / 8).
4. **Matriz de estados.** reposo (fondo `surface`, borde `line`), seleccionado (fondo `brandElevated`, borde `brandFill`), disabled (opacidad 0,6), hover.
5. **Comportamiento.** toggle de selección, clic, área táctil 48 dp.
6. **Accesibilidad.** rol, estado `selected`, conteo anunciado por separado.
7. **Contenido.** texto/icono del llamador.
8. **Adaptación.** claro/oscuro, fuente grande, no recortar label.
9. **Conformidad.** `SpecConformanceTest`, `verifyComponentRegistry`.

### AqTag

1. **Propósito.** Etiqueta de estado pequeña. Usar para estados cortos; no para acciones.
2. **Anatomía.** fondo, texto, icono opcional.
3. **Variantes y tamaños.** x2s (alto 16, radio `AqCorner.Small`, relleno 8, hueco 2), xs (24 / `AqCorner.Small` / 8 / 2), sm (24 / `AqCorner.Small` / 8 / 8).
4. **Matriz de estados.** reposo (color por variante), disabled (opacidad 0,6).
5. **Comportamiento.** estático, sin interacción.
6. **Accesibilidad.** texto expuesto como `contentDescription`, rol no interactivo.
7. **Contenido.** texto corto del llamador.
8. **Adaptación.** claro/oscuro, fuente grande (mínimo 11 sp).
9. **Conformidad.** `SpecConformanceTest`.

### AqAvatar

1. **Propósito.** Foto o iniciales de usuario/contexto. Usar en filas y headers.
2. **Anatomía.** círculo, iniciales o imagen, insignia opcional.
3. **Variantes y tamaños.** xs (24 / radio `AqCorner.Small`), sm (32 / `AqCorner.Medium`), md (40 / `AqCorner.Medium`), lg (48 / `AqCorner.Medium`), xl (56 / `AqCorner.Large`), x2l (64 / `AqCorner.Large`). Insignia = tamaño × 12/64, margen × 4/64 (`AqComposition`).
4. **Matriz de estados.** reposo (fondo `surface`, insignia `StatusGreen`), disabled (opacidad 0,6).
5. **Comportamiento.** clic opcional, área táctil 48 dp.
6. **Accesibilidad.** `contentDescription` con iniciales, insignia anunciada si es informativa.
7. **Contenido.** iniciales/imagen del llamador.
8. **Adaptación.** claro/oscuro, fuente grande, insignia proporcional.
9. **Conformidad.** `SpecConformanceTest`.

### AqSwitch

1. **Propósito.** Control binario ON/OFF. Usar para ajustes de toggle; no para selección múltiple (usar `AqCheckbox`).
2. **Anatomía.** pista, pulgar, glifo Check/X (Phosphor), etiqueta opcional (`labelFirst`).
3. **Variantes y tamaños.** x2s (alto 16, radio 4 = alto/4, ancho 32, pulgar 12), xs (24 / radio 6 / ancho 44 / pulgar 16), sm (32 / radio 8 / ancho 60 / pulgar 20). Rectángulo redondeado, no cápsula (ADR-0054).
4. **Matriz de estados.** OFF (pista `border` + contorno `functionalBorder` ≥ 3:1, pulgar `black`), ON (pista `brandFill` + contorno `border` en claro / `EmphasisBorder` en oscuro, pulgar `black`), disabled (opacidad 0,6), checked/unchecked animado (200 ms, `InOutCubic`).
5. **Comportamiento.** toggle, clic, área táctil ≥ 48 dp sin deformar pista, glifo Check/X Phosphor.
6. **Accesibilidad.** rol `Role.Switch`, estado `selected`, nombre accesible.
7. **Contenido.** etiqueta del llamador.
8. **Adaptación.** claro/oscuro, reduced motion (sin animación), 360 dp.
9. **Conformidad.** `AqSwitchRenderTest` (píxeles), `SpecConformanceTest` (radio = desviación documentada ADR-0054).

### AqSegmentedControl

1. **Propósito.** Elección excluyente dentro de formulario/filtro. Usar para 2-4 opciones; no para navegación de vistas (usar `AqTabs`).
2. **Anatomía.** pista, segmentos, píldora activa, icono/etiqueta por segmento.
3. **Variantes y tamaños.** sm (alto 40 = `AqSize.Md`, radio `AqCorner.Medium`, relleno 12, hueco 4 = `AqSize.X5s`), md (48 / `AqCorner.Medium` / 16 / 8 = `AqSize.X4s`).
4. **Matriz de estados.** segmento activo (relleno `brandElevated`), inactivo (fondo `surface`), disabled.
5. **Comportamiento.** selección excluyente, clic, `Role.Radio`/`selected`.
6. **Accesibilidad.** rol `Role.Radio`, estado `selected`, etiqueta de cada segmento.
7. **Contenido.** etiquetas del llamador.
8. **Adaptación.** 360 dp, claro/oscuro, fuente grande, scroll horizontal si no caben.
9. **Conformidad.** `SpecConformanceTest`, `verifyComponentRegistry`.

### AqTabBar / AqPillTab

1. **Propósito.** Navegación entre vistas hermanas de una misma superficie. Usar en header; no dentro de formularios (usar `AqSegmentedControl`).
2. **Anatomía.** pista, pestañas, indicador activo, icono/etiqueta.
3. **Variantes y tamaños.** sm (alto 32, radio `AqCorner.Small` para pill, relleno 8/12, hueco 4 = `AqSize.X5s`), md (40 / `AqCorner.Medium` para pill / 16 / 8 = `AqSize.X4s`).
4. **Matriz de estados.** activa (indicador, texto `textPrimary`), inactiva (texto `textSecondary`), disabled.
5. **Comportamiento.** cambio de vista, `Role.Tab` + `selected`, fila desplazable.
6. **Accesibilidad.** rol `Role.Tab`, estado `selected`, conteo en `AqTab.count`.
7. **Contenido.** etiquetas del llamador.
8. **Adaptación.** 360 dp, claro/oscuro, wrap de contenido, sin ancho fijo.
9. **Conformidad.** `SpecConformanceTest`, `verifyDesignSystemCompliance` (sin `weight` en `horizontalScroll`).

### AqMenuItem

1. **Propósito.** Fila de lista con título, avatar/tag opcional y acción. Usar en listas de destinos; no como botón aislado.
2. **Anatomía.** leading opcional, título, trailing opcional, divisor.
3. **Variantes y tamaños.** md (alto 40 = `AqSize.Md`, radio `AqCorner.Medium`).
4. **Matriz de estados.** reposo, presionado, selected, disabled.
5. **Comportamiento.** clic, long-press (modo selección), área táctil 48 dp, divisor único.
6. **Accesibilidad.** rol `Role.Button` o `ListItem`, etiqueta, descripción.
7. **Contenido.** título/metadatos del llamador.
8. **Adaptación.** 360 dp, claro/oscuro, texto largo sin recortar acción primaria.
9. **Conformidad.** `SpecConformanceTest`, `AqLayoutGeometryTest`.

### AqAccordion

1. **Propósito.** Panel plegable de contenido. Usar para secciones colapsables; no para navegación.
2. **Anatomía.** cabecera (título + chevron), contenido plegable, borde.
3. **Variantes y tamaños.** sm (alto 32, radio `AqCorner.Medium`, relleno 8), md (40 / `AqCorner.Medium` / 12), lg (48 / `AqCorner.Medium` / 12), xl (56 / `AqCorner.Large` / 16).
4. **Matriz de estados.** expandido/colapsado, disabled, foco.
5. **Comportamiento.** toggle expandir/colapsar, animación 200 ms, área táctil en cabecera.
6. **Accesibilidad.** `Role.Button`, estado `expanded`, `contentDescription`.
7. **Contenido.** título y contenido del llamador.
8. **Adaptación.** claro/oscuro, fuente grande, contenido envuelto.
9. **Conformidad.** `SpecConformanceTest`.

### AqAlert / AqModal / AqDrawer / AqSidebar / AqDropdown / AqPopover / AqTooltip / AqToast

1. **Propósito.** Overlays y superficies flotantes (ver `05-patrones.md` y `02-fundamentos.md`).
2. **Anatomía.** superficie, contenido, borde (1 dp `functionalBorder` en oscuro para flotantes), sombra (`AqShadow`).
3. **Variantes y tamaños.** medidas en `spec/componentes.json` (padding `AqLayout.DropdownContentPadding`/`PopoverContentPadding` = `AqSize.X5s`; radio `AqCorner.Large` = 12; `AqSidebar` 280/64 dp; `AqDrawer` 448 dp).
4. **Matriz de estados.** abierto/cerrado, disabled, foco, error (para alertas).
5. **Comportamiento.** abrir/cerrar con gesto, scrim clicable, back predictivo, área táctil ≥ 48 dp, sombra sin recorte en popups.
6. **Accesibilidad.** `paneTitle` una vez por overlay, `Role.Dialog`/`Alert`, foco gestionado.
7. **Contenido.** del llamador.
8. **Adaptación.** claro/oscuro, 360 dp, anclado al objetivo (`AqAnchoredPopup`), bleed de sombra.
9. **Conformidad.** `SpecConformanceTest`, excepciones E-33/E-34/E-35 (borde oscuro flotantes), E-21/E-22 (sombra iOS/wasm).

### AqTextArea

1. **Propósito.** Área de texto multilínea. Usar para notas largas; no para entrada corta (usar `AqTextInput`).
2. **Anatomía.** etiqueta, caja multilínea, contador n/máx opcional.
3. **Variantes y tamaños.** md (alto 132 = `AqLayout.TextAreaHeight`, radio `AqCorner.Medium`, relleno 12, borde `functionalBorder` ≥ 3:1).
4. **Matriz de estados.** reposo (borde `functionalBorder`), foco (borde `brand`), error (borde `Danger`), disabled (opacidad 0,6), readonly.
5. **Comportamiento.** entrada multilínea, auto-altura opcional, contador alineado derecho, área táctil 48 dp.
6. **Accesibilidad.** rol `Role.TextInput`, etiqueta, mensajes de error anunciados.
7. **Contenido.** valor del llamador.
8. **Adaptación.** claro/oscuro, fuente grande, sin recortar texto.
9. **Conformidad.** `AqTextAreaContractTest`, `SpecConformanceTest`.

### AqTextInputGroup

1. **Propósito.** Grupo de campos relacionados. Usar para campos con label compartido; no como contenedor decorativo.
2. **Anatomía.** contenedor, campos hijos, borde.
3. **Variantes y tamaños.** xl (alto 56, radio `AqCorner.Medium`).
4. **Matriz de estados.** reposo, foco, error de algún hijo, disabled.
5. **Comportamiento.** propagación de foco entre hijos, validación del grupo.
6. **Accesibilidad.** rol de grupo, etiquetas de hijos anunciadas.
7. **Contenido.** campos del llamador.
8. **Adaptación.** claro/oscuro, fuente grande.
9. **Conformidad.** `SpecConformanceTest`.

### AqAuthCode

1. **Propósito.** Campo de código de autenticación (PIN). Usar para verificación de 4-6 dígitos.
2. **Anatomía.** casillas individuales, borde de tecla, animación de error.
3. **Variantes y tamaños.** xl (alto 56, radio `AqCorner.Medium`, hueco 8 = `AqSize.X4s`).
4. **Matriz de estados.** reposo (borde `functionalBorder` ≥ 3:1), foco (borde `brand`), error (borde `Danger`), completed.
5. **Comportamiento.** entrada dígito a dígito, auto-avance, borrado, área táctil 48 dp por tecla.
6. **Accesibilidad.** cada casilla anunciada, rol de entrada.
7. **Contenido.** valor del llamador.
8. **Adaptación.** claro/oscuro, fuente grande, teclado numérico.
9. **Conformidad.** `SpecConformanceTest`, excepción E-15.

### AqSelect / AqCombobox / AqSearchInput

1. **Propósito.** Campo de selección cerrado (`AqSelect`) o con búsqueda (`AqCombobox`/`AqSearchInput`). Usar para elegir de una lista; no para entrada libre (usar `AqTextInput`).
2. **Anatomía.** etiqueta, caja, chevron, menú `AqDropdown` anclado, etiqueta flotante solo en xl.
3. **Variantes y tamaños.** sm (alto 32, radio `AqCorner.Small`, relleno 8), md (40 / `AqCorner.Medium` / 12), lg (48 / `AqCorner.Medium` / 12), xl (56 / `AqCorner.Medium` / 16).
4. **Matriz de estados.** reposo (borde `functionalBorder` ≥ 3:1), expandido, foco (borde `brand`), error (borde `Danger`), disabled.
5. **Comportamiento.** abrir menú anclado, seleccionar opción, área táctil ≥ 48 dp sin deformar caja, `AqDropdown` solo como menú.
6. **Accesibilidad.** rol `Role.TextInput`/`Role.Menu`, etiqueta, opción seleccionada anunciada.
7. **Contenido.** opciones y valor del llamador.
8. **Adaptación.** 360 dp, claro/oscuro, etiqueta superior vs flotante, menú dentro de viewport.
9. **Conformidad.** `SpecConformanceTest`, `ComponentsV1Test`, excepción E-23 (`AqSelect`).

### AqRadio / AqCheckbox

1. **Propósito.** Selección excluyente (`AqRadio`) o múltiple (`AqCheckbox`). Usar en formularios; no como toggle (usar `AqSwitch`).
2. **Anatomía.** glifo (24 × 24 = `AqSize.Xs`), etiqueta, borde (`AqStroke.Default` = 1 dp).
3. **Variantes y tamaños.** xs (alto 24, radio 12 = `RadioOuterRadius`, punto interior 6 = `RadioInnerRadius`).
4. **Matriz de estados.** seleccionado/no seleccionado, disabled, error. Borde inactivo del checkbox: `functionalBorder` ≥ 3:1.
5. **Comportamiento.** toggle, `Role.Radio`/`Role.Checkbox`, estado `selected`, área táctil 48 dp.
6. **Accesibilidad.** rol, estado, etiqueta accesible, glifo con contraste AA.
7. **Contenido.** etiqueta del llamador.
8. **Adaptación.** claro/oscuro, fuente grande, glifo 24 dp.
9. **Conformidad.** `SpecConformanceTest`.

### AqCircularLoader / AqLinearLoader / AqCircularProgress / AqLinearProgress / AqProgressBar / AqProgressPin

1. **Propósito.** Indicadores de carga y progreso. Usar para feedback de espera; no decorativamente.
2. **Anatomía.** indicador giratorio/barra, etiqueta de contenido opcional, pin con flecha (`AqProgressPin`).
3. **Variantes y tamaños.** circular (x2s 16 … lg 48 = `AqSize`), lineal (x2s 16 … x6s 2 = `AqSize`, altura 8 = `AqSize.X4s` para barra fija), pin (ancho 36, flecha 6 × 8, distancia 4, borde 2 = `AqSize.X6s`).
4. **Matriz de estados.** activo, completado, disabled.
5. **Comportamiento.** animación 200 ms, progreso 0-1, `AqProgressPin` con sombra real (Android) / elevación (iOS/wasm, E-21/E-22).
6. **Accesibilidad.** `contentDescription` con porcentaje, rol de indicador de progreso.
7. **Contenido.** porcentaje/etiqueta del llamador.
8. **Adaptación.** claro/oscuro, reduced motion (detener animación), 360 dp.
9. **Conformidad.** `SpecConformanceTest`, `AqProgressPin` sombra.

### AqLeaderboard / AqPagination / AqEmptyPlaceholder / AqTable / AqBreadcrumb / AqAlert

1. **Propósito.** Componentes de lista, paginación, estado vacío, tabla, navegación de migas y alerta persistente (ver `05-patrones.md`).
2. **Anatomía.** filas, ítems, iconos, divisores, borde.
3. **Variantes y tamaños.** medidas en `spec/componentes.json` (p. ej. `AqLeaderboard` insignia 24 = `AqSize.Xs`, gap 12 = `AqSize.X3s`; `AqPagination` alto 32, hueco 4 = `AqSize.X5s`; `AqTable` relleno 12 = `AqSize.X3s`, hueco 4 = `AqSize.X5s`; `AqBreadcrumb` gap 8 = `AqSize.X4s`).
4. **Matriz de estados.** activo, seleccionado, disabled, vacío.
5. **Comportamiento.** paginación, selección de fila, scroll, área táctil ≥ 48 dp en ítems interactivos.
6. **Accesibilidad.** roles de lista/tabla, etiquetas de fila, anuncios de paginación.
7. **Contenido.** datos del llamador.
8. **Adaptación.** 360 dp, claro/oscuro, fuente grande, scroll horizontal en tabla.
9. **Conformidad.** `SpecConformanceTest`, `verifyComponentRegistry`; excepciones E-40/E-46/E-47/E-60/E-62 (sin geometría invariante en spec).

### AqActionGroup

1. **Propósito y cuándo usar / cuándo no.** Agrupa varias acciones relacionadas (p. ej. «Guardar», «Descartar», «Reintentar») en una barra horizontal. Usar para acciones secundarias o terciarias de una misma sección; no como sustituto de la acción primaria (usar `AqBottomAction`).
2. **Anatomía.** contenedor, botones de acción, separadores visuales opcionales.
3. **Variantes y tamaños.** sm (alto 32 = `AqSize.Sm`, relleno 8 = `AqSize.X4s`), md (40 / `AqSize.Md`, relleno 12 = `AqSize.X3s`). Alto igual al de `AqButton` del mismo tamaño.
4. **Matriz de estados.** reposo (fondo `surface`), activo/seleccionado (relleno `brandFill` o `brandElevated`), disabled (opacidad 0,6).
5. **Comportamiento e interacción.** cada botón es independiente; clic, foco visible, área táctil ≥ 48 dp (`AqTouchTarget` sin deformar la caja).
6. **Accesibilidad.** rol `Role.Button` por botón, etiquetas accesibles individuales.
7. **Contenido.** etiquetas del llamador (AppStrings).
8. **Adaptación.** claro/oscuro, fuente grande, scroll horizontal si no caben en el ancho disponible.
9. **Conformidad.** `SpecConformanceTest`, `verifyComponentRegistry`.

### AqAmountInput

1. **Propósito y cuándo usar / cuándo no.** Campo de importe hero (cifra grande + símbolo de moneda). Usar como campo hero de formularios de operación; no para texto libre (usar `AqTextInput`).
2. **Anatomía.** símbolo de moneda, caja de cifra, decimales opcionales, mensaje de error.
3. **Variantes y tamaños.** md (alto 40 = `AqSize.Md`, radio `AqCorner.Medium`, relleno 12 = `AqSize.X3s`), lg (48 / `AqSize.Lg`, relleno 12 = `AqSize.X3s`). Tipografía `Amount` (32 sp, semibold, tnum).
4. **Matriz de estados.** reposo (borde `functionalBorder` ≥ 3:1), foco (borde `brand`), error (borde `Danger`), disabled (opacidad 0,6).
5. **Comportamiento e interacción.** entrada numérica, formateo de moneda, foco, área táctil ≥ 48 dp sin deformar caja.
6. **Accesibilidad.** rol `Role.TextInput`, `contentDescription` con importe y moneda, anuncios de error.
7. **Contenido.** importe y moneda del llamador (AppStrings).
8. **Adaptación.** claro/oscuro, fuente grande, 360 dp, etiqueta superior vs flotante por tamaño.
9. **Conformidad.** `SpecConformanceTest`, excepción E-30 (variante de familia TextInput).

### AqAppBar

1. **Propósito y cuándo usar / cuándo no.** Barra superior de pantalla con título, acciones y flecha atrás. Usar en pantallas de detalle y editores; no en pantallas de lista (usar `AqTabBar`/`AqPillTab`).
2. **Anatomía.** flecha atrás, título, acciones (hasta 2 visibles), overflow.
3. **Variantes y tamaños.** md (alto 48 = `AqMetrics.TopBarHeight`, radio 0, relleno 16 = `AqSize.X2s`).
4. **Matriz de estados.** reposo (fondo `surface`), foco, disabled (opacidad 0,6).
5. **Comportamiento e interacción.** clic en acciones, back predictivo, flecha atrás navega, área táctil ≥ 48 dp.
6. **Accesibilidad.** rol `Role.Button` por acción, etiquetas accesibles, título como `Role.Header`.
7. **Contenido.** título y acciones del llamador (AppStrings).
8. **Adaptación.** claro/oscuro, fuente grande, 360 dp, overflow para acciones extra.
9. **Conformidad.** `SpecConformanceTest`, excepción E-26 (chrome de producto).

### AqBottomNavigation

1. **Propósito y cuándo usar / cuándo no.** Barra inferior de navegación entre pestañas principales. Usar en pantallas de inicio y destinos principales; no dentro de modales (usar `AqTabBar`).
2. **Anatomía.** pestañas, indicador activo, icono/etiqueta por pestaña.
3. **Variantes y tamaños.** md (alto 56 = `AqSize.Xl`, radio 0, relleno 16 = `AqSize.X2s`, píldora 56×32 = `AqMetrics.NavPillWidth`/`NavPillHeight`).
4. **Matriz de estados.** activa (relleno `brandElevado`, texto `textPrimary`), inactiva (texto `textSecondary`), disabled (opacidad 0,6).
5. **Comportamiento e interacción.** cambio de vista, `Role.Tab` + `selected`, área táctil ≥ 48 dp, swipe entre pestañas.
6. **Accesibilidad.** rol `Role.Tab`, estado `selected`, conteo en `AqTab.count` si aplica.
7. **Contenido.** etiquetas e iconos del llamador (AppStrings).
8. **Adaptación.** claro/oscuro, fuente grande, 360 dp, tablet usa `NavigationRail` (ver `02-fundamentos.md`).
9. **Conformidad.** `SpecConformanceTest`, excepción E-26 (chrome de producto).

### AqBottomSheet

1. **Propósito y cuándo usar / cuándo no.** Panel flotante que surge desde abajo con contenido secundario. Usar para menús y acciones secundarias; no para navegación principal (usar `AqDrawer`).
2. **Anatomía.** handle de arrastre, encabezado, contenido, acciones.
3. **Variantes y tamaños.** md (alto variable, radio `AqCorner.Large` = 12, relleno 16 = `AqSize.X2s`, ancho 280 = `AqLayout.DrawerWidth` expandido / 64 = `AqLayout.SidebarWidthCollapsed` colapsado).
4. **Matriz de estados.** abierto (sombra `AqShadow.Sm`), cerrado, disabled.
5. **Comportamiento e interacción.** arrastre para expandir/colapsar, back predictivo, clic en scrim para cerrar, área táctil ≥ 48 dp.
6. **Accesibilidad.** `Role.Dialog`, `paneTitle`, foco gestionado.
7. **Contenido.** título y contenido del llamador.
8. **Adaptación.** claro/oscuro, fuente grande, 360 dp, tablet/plegable.
9. **Conformidad.** `SpecConformanceTest`, excepción E-32 (sin geometría invariante en spec).

### AqCarousel

1. **Propósito y cuándo usar / cuándo no.** Carrusel de ítems con desplazamiento horizontal. Usar para galerías de imágenes o tarjetas destacadas; no para listas de texto (usar lista virtualizada).
2. **Anatomía.** contenedor scrollable, ítems, indicador de página opcional.
3. **Variantes y tamaños.** md (alto variable, hueco 16 = `AqLayout.CarouselGap` = `AqSize.X2s`).
4. **Matriz de estados.** activo, deslizando, disabled.
5. **Comportamiento e interacción.** swipe horizontal, auto-play opcional, loop, área táctil ≥ 48 dp en ítems interactivos.
6. **Accesibilidad.** roles de lista, anuncios de cambio de ítem.
7. **Contenido.** ítems del llamador.
8. **Adaptación.** claro/oscuro, fuente grande, scroll horizontal en tablet.
9. **Conformidad.** `SpecConformanceTest`, excepción E-29 (patrón de producto).

### AqCheckboxSet

1. **Propósito y cuándo usar / cuándo no.** Grupo de casillas de selección múltiple. Usar para opciones no excluyentes; no para selección única (usar `AqRadio`/`AqSegmentedControl`).
2. **Anatomía.** casillas individuales, etiquetas, divisores opcionales.
3. **Variantes y tamaños.** md (alto 24 = `AqSize.Xs`, radio 12 = `RadioOuterRadius`, punto interior 6 = `RadioInnerRadius`).
4. **Matriz de estados.** seleccionado/no seleccionado, disabled, error.
5. **Comportamiento e interacción.** toggle independiente por casilla, `Role.Checkbox`, estado `selected`, área táctil 48 dp.
6. **Accesibilidad.** rol `Role.Checkbox`, estado, etiqueta accesible, glifo con contraste AA.
7. **Contenido.** etiquetas del llamador.
8. **Adaptación.** claro/oscuro, fuente grande, glifo 24 dp.
9. **Conformidad.** `SpecConformanceTest`, excepción E-30 (variante de familia Checkbox).

### AqChipRow

1. **Propósito y cuándo usar / cuándo no.** Fila de chips relacionados. Usar para filtros o etiquetas compactas; no para acciones (usar `AqSegmentedControl`).
2. **Anatomía.** fila, chips, separadores opcionales.
3. **Variantes y tamaños.** md (alto 40 = `AqSize.Md`, hueco 8 = `AqSize.X4s`).
4. **Matriz de estados.** reposo, seleccionado, disabled.
5. **Comportamiento e interacción.** clic en chips individuales, área táctil ≥ 48 dp por chip.
6. **Accesibilidad.** rol `Role.Button` por chip, etiquetas individuales.
7. **Contenido.** etiquetas del llamador.
8. **Adaptación.** claro/oscuro, fuente grande, scroll horizontal si no caben.
9. **Conformidad.** `SpecConformanceTest`, excepción E-30 (variante de familia Chip).

### AqChoiceSet

1. **Propósito y cuándo usar / cuándo no.** Grupo de opciones de selección múltiple (como casillas pero con forma de chip). Usar para opciones no excluyentes de forma compacta; no para selección única (usar `AqRadio`).
2. **Anatomía.** contenedor, chips de opción, divisores opcionales.
3. **Variantes y tamaños.** md (alto 40 = `AqSize.Md`, hueco 8 = `AqSize.X4s`).
4. **Matriz de estados.** seleccionado/no seleccionado, disabled.
5. **Comportamiento e interacción.** toggle independiente por opción, `Role.Checkbox` por opción, área táctil 48 dp.
6. **Accesibilidad.** rol `Role.Checkbox` por opción, estado `selected`, etiquetas individuales.
7. **Contenido.** etiquetas del llamador.
8. **Adaptación.** claro/oscuro, fuente grande, scroll horizontal si no caben.
9. **Conformidad.** `SpecConformanceTest`, excepción E-30 (variante de familia Checkbox).

### AqDockAction

1. **Propósito y cuándo usar / cuándo no.** Barra inferior de acciones fijas. Usar para la acción primaria fija en pantallas de detalle; no para navegación (usar `AqBottomNavigation`).
2. **Anatomía.** contenedor, botón(es) de acción, iconos opcionales.
3. **Variantes y tamaños.** md (alto 48 = `AqSize.Lg`, radio 0, relleno 12 = `AqSize.X2s`).
4. **Matriz de estados.** reposo (fondo `surface`, borde `line`), activo (relleno `brandFill`), disabled (opacidad 0,6).
5. **Comportamiento e interacción.** clic en acciones, área táctil ≥ 48 dp.
6. **Accesibilidad.** rol `Role.Button` por acción, etiquetas accesibles.
7. **Contenido.** acciones del llamador (AppStrings).
8. **Adaptación.** claro/oscuro, fuente grande, 360 dp.
9. **Conformidad.** `SpecConformanceTest`, excepción E-26 (chrome de producto).

### AqDotIndicator

1. **Propósito y cuándo usar / cuándo no.** Indicador de paginación con puntos. Usar para carruseles o indicadores de paso; no para botones de acción.
2. **Anatomía.** puntos individuales, punto activo diferenciado.
3. **Variantes y tamaños.** md (alto 8 = `AqSize.X4s`, hueco 8 = `AqSize.X4s`).
4. **Matriz de estados.** activo (relleno `brandFill`), inactivo (relleno `surface` o `line`), disabled (opacidad 0,6).
5. **Comportamiento e interacción.** cambio de página, área táctil ≥ 48 dp por punto.
6. **Accesibilidad.** rol `Role.Button` por punto, etiqueta accesible con índice.
7. **Contenido.** datos del llamador.
8. **Adaptación.** claro/oscuro, fuente grande, 360 dp.
9. **Conformidad.** `SpecConformanceTest`, excepción E-29 (patrón de producto).

### AqErrorMessage

1. **Propósito y cuándo usar / cuándo no.** Mensaje de error persistente con icono y acción de reintento. Usar para estados de error persistente en pantalla; no para toasts transitorios (usar `AqToast`).
2. **Anatomía.** icono de error, título, mensaje, botón de reintento opcional.
3. **Variantes y tamaños.** md (alto 56 = `AqSize.Xl`, radio `AqCorner.Medium`, relleno 16 = `AqSize.X2s`).
4. **Matriz de estados.** reposo (fondo `dangerContainer`, borde `danger`), foco, disabled (opacidad 0,6).
5. **Comportamiento e interacción.** clic en reintento, área táctil ≥ 48 dp.
6. **Accesibilidad.** rol `Role.Alert`, anuncio de error automático.
7. **Contenido.** título y mensaje del llamador (AppStrings).
8. **Adaptación.** claro/oscuro, fuente grande, 360 dp.
9. **Conformidad.** `SpecConformanceTest`, excepción E-26 (chrome de producto).

### AqEvidenceTag

1. **Propósito y cuándo usar / cuándo no.** Insignia de comprobante recibido. Usar para marcar comprobantes recibidos; no implica dinero verificado (X-01).
2. **Anatomía.** icono, texto «Comprobante recibido».
3. **Variantes y tamaños.** md (alto 40 = `AqSize.Md`, radio `AqCorner.Medium`, relleno 12 = `AqSize.X3s`).
4. **Matriz de estados.** reposo, seleccionado, disabled.
5. **Comportamiento e interacción.** clic, área táctil ≥ 48 dp.
6. **Accesibilidad.** rol `Role.Button`, etiqueta accesible.
7. **Contenido.** texto «Comprobante recibido».
8. **Adaptación.** claro/oscuro, fuente grande, 360 dp.
9. **Conformidad.** `SpecConformanceTest`, excepción E-30 (variante de familia Chip).

### AqFavoriteToggle

1. **Propósito y cuándo usar / cuándo no.** Botón de favorito con icono de estrella. Usar para marcar elementos como favoritos; no para selección (usar `AqCheckbox`).
2. **Anatomía.** estrella, estado relleno/vacío.
3. **Variantes y tamaños.** md (alto 40 = `AqSize.Md`, radio `AqCorner.Medium`, relleno 12 = `AqSize.X3s`).
4. **Matriz de estados.** activado (relleno `brandFill`, estrella rellena), desactivado (fondo `surface`, estrella vacía), disabled (opacidad 0,6).
5. **Comportamiento e interacción.** toggle, clic, área táctil 48 dp.
6. **Accesibilidad.** rol `Role.Switch`, estado `selected`, nombre accesible.
7. **Contenido.** estado del llamador.
8. **Adaptación.** claro/oscuro, fuente grande, 360 dp.
9. **Conformidad.** `SpecConformanceTest`, excepción E-29 (patrón de producto).

### AqFormEntry

1. **Propósito y cuándo usar / cuándo no.** Campo individual dentro de un formulario con label, ayuda y error. Usar para campos de formulario; no como campo independiente (usar `AqTextInput`).
2. **Anatomía.** label, caja de entrada, ayuda, error.
3. **Variantes y tamaños.** md (alto 40 = `AqSize.Md`, radio `AqCorner.Medium`, relleno 12 = `AqSize.X3s`).
4. **Matriz de estados.** reposo (borde `functionalBorder` ≥ 3:1), foco (borde `brand`), error (borde `Danger`), disabled (opacidad 0,6).
5. **Comportamiento e interacción.** entrada de texto, validación, foco, área táctil ≥ 48 dp.
6. **Accesibilidad.** rol `Role.TextInput`, etiqueta accesible, mensajes de error anunciados.
7. **Contenido.** valor y placeholder del llamador.
8. **Adaptación.** claro/oscuro, fuente grande, 360 dp.
9. **Conformidad.** `SpecConformanceTest`, excepción E-25 (composición de formulario).

### AqFormSection

1. **Propósito y cuándo usar / cuándo no.** Sección de formulario con encabezado y campos relacionados. Usar para agrupar campos relacionados; no como contenedor decorativo.
2. **Anatomía.** encabezado, campos, divisores opcionales.
3. **Variantes y tamaños.** md (alto variable, radio `AqCorner.Medium` = 8, relleno 16 = `AqSize.X2s`).
4. **Matriz de estados.** reposo, disabled.
5. **Comportamiento e interacción.** agrupación de campos, foco secuencial, área táctil ≥ 48 dp en campos interactivos.
6. **Accesibilidad.** rol de grupo, etiquetas de campos anunciadas.
7. **Contenido.** campos del llamador.
8. **Adaptación.** claro/oscuro, fuente grande, 360 dp.
9. **Conformidad.** `SpecConformanceTest`, excepción E-25 (composición de formulario).

### AqHairline

1. **Propósito y cuándo usar / cuándo no.** Divisor decorativo de 1 dp. Usar para separar elementos visuales; no como borde funcional (usar `functionalBorder`).
2. **Anatomía.** línea horizontal de 1 dp.
3. **Variantes y tamaños.** md (alto 1 = `AqMetrics.Border`, ancho variable).
4. **Matriz de estados.** reposo (color `line`/`beerus`), disabled (opacidad 0,6).
5. **Comportamiento e interacción.** sin interacción, decorativo.
6. **Accesibilidad.** rol no interactivo, marcado como no accesible.
7. **Contenido.** sin contenido.
8. **Adaptación.** claro/oscuro, fuente grande, 360 dp.
9. **Conformidad.** `SpecConformanceTest`, excepción E-24 (primitiva sin geometría propia).

### AqHelperMessage

1. **Propósito y cuándo usar / cuándo no.** Mensaje de ayuda debajo de un campo. Usar para ayudar al usuario con el campo; no como error (usar mensaje de error).
2. **Anatomía.** texto de ayuda.
3. **Variantes y tamaños.** md (alto variable, texto `Caption` = 12 sp).
4. **Matriz de estados.** reposo, disabled (opacidad 0,6).
5. **Comportamiento e interacción.** texto estático, sin interacción.
6. **Accesibilidad.** texto expuesto como `contentDescription`, rol no interactivo.
7. **Contenido.** texto de ayuda del llamador.
8. **Adaptación.** claro/oscuro, fuente grande, 360 dp.
9. **Conformidad.** `SpecConformanceTest`, excepción E-25 (composición de formulario).

### AqKeypad

1. **Propósito y cuándo usar / cuándo no.** Teclado numérico para entrada de PIN o importe. Usar para entrada numérica rápida; no para texto alfanumérico (usar `AqTextInput`).
2. **Anatomía.** teclas numéricas (0-9), borrar, punto decimal.
3. **Variantes y tamaños.** md (tecla 48 dp objetivo táctil, tecla visual 32 dp).
4. **Matriz de estados.** presionado (fondo `surfaceActive`), disabled (opacidad 0,6).
5. **Comportamiento e interacción.** entrada dígito a dígito, borrado, área táctil 48 dp por tecla (`AqTouchTarget`).
6. **Accesibilidad.** rol `Role.Button` por tecla, etiqueta accesible con dígito.
7. **Contenido.** dígitos del llamador.
8. **Adaptación.** claro/oscuro, fuente grande, 360 dp.
9. **Conformidad.** `SpecConformanceTest`, excepción E-27 (dominio QR/PIN).

### AqListSection

1. **Propósito y cuándo usar / cuándo no.** Sección de lista con encabezado y elementos. Usar para agrupar elementos de lista relacionados; no para componentes independientes.
2. **Anatomía.** encabezado, elementos, divisores opcionales.
3. **Variantes y tamaños.** md (alto variable, relleno 16 = `AqSize.X2s`).
4. **Matriz de estados.** reposo, disabled.
5. **Comportamiento e interacción.** elementos clicables, área táctil ≥ 48 dp por elemento.
6. **Accesibilidad.** rol de lista, etiquetas de elementos.
7. **Contenido.** elementos del llamador.
8. **Adaptación.** claro/oscuro, fuente grande, 360 dp.
9. **Conformidad.** `SpecConformanceTest`, excepción E-29 (patrón de producto).

### AqLoadMore

1. **Propósito y cuándo usar / cuándo no.** Indicador de carga de más elementos. Usar al final de listas paginadas; no como botón de acción (usar `AqButton`).
2. **Anatomía.** indicador de carga (cargador circular), texto de estado.
3. **Variantes y tamaños.** md (alto 40 = `AqSize.Md`, radio `AqCorner.Medium`, relleno 12 = `AqSize.X3s`).
4. **Matriz de estados.** cargando (animación), completado, disabled.
5. **Comportamiento e interacción.** mostrar/ocultar según estado de carga, área táctil ≥ 48 dp si es clickeable.
6. **Accesibilidad.** rol de indicador de progreso, anuncio de estado.
7. **Contenido.** estado de carga del llamador.
8. **Adaptación.** claro/oscuro, fuente grande, 360 dp.
9. **Conformidad.** `SpecConformanceTest`, excepción E-29 (patrón de producto).

### AqNavLink

1. **Propósito y cuándo usar / cuándo no.** Enlace de navegación entre superficies. Usar para navegación entre vistas hermanas; no para acciones (usar `AqButton`).
2. **Anatomía.** icono/etiqueta, indicador activo opcional.
3. **Variantes y tamaños.** md (alto 48 = `AqSize.Lg`, radio 0, relleno 16 = `AqSize.X2s`).
4. **Matriz de estados.** activo (indicador, texto `textPrimary`), inactivo (texto `textSecondary`), disabled (opacidad 0,6).
5. **Comportamiento e interacción.** cambio de vista, `Role.Tab` + `selected`, área táctil ≥ 48 dp.
6. **Accesibilidad.** rol `Role.Tab`, estado `selected`, etiqueta accesible.
7. **Contenido.** etiquetas e iconos del llamador.
8. **Adaptación.** claro/oscuro, fuente grande, 360 dp.
9. **Conformidad.** `SpecConformanceTest`, excepción E-26 (chrome de producto).

### AqPinDots

1. **Propósito y cuándo usar / cuándo no.** Puntos de entrada de PIN. Usar para entrada de PIN en pantalla de bloqueo; no para entrada numérica general (usar `AqKeypad`).
2. **Anatomía.** puntos individuales, punto activo.
3. **Variantes y tamaños.** md (alto 24 = `AqSize.Xs`, punto 12 dp = `PinDotSize`).
4. **Matriz de estados.** vacío (punto vacío), activo (punto relleno), error (punto `danger`).
5. **Comportamiento e interacción.** entrada dígito a dígito, borrado, área táctil 48 dp por punto (`AqTouchTarget`).
6. **Accesibilidad.** rol `Role.TextInput` por punto, nombre accesible.
7. **Contenido.** valor del PIN del llamador.
8. **Adaptación.** claro/oscuro, fuente grande, 360 dp.
9. **Conformidad.** `SpecConformanceTest`, excepción E-27 (dominio QR/PIN).

### AqProgressBlock

1. **Propósito y cuándo usar / cuándo no.** Indicador de progreso bloqueado con barra y etiqueta. Usar para progreso de larga duración; no para indicador rápido (usar `AqCircularLoader`).
2. **Anatomía.** barra de progreso, etiqueta de porcentaje, estado.
3. **Variantes y tamaños.** md (alto 8 = `AqSize.X4s`, radio 4 = `AqCorner.Small`).
4. **Matriz de estados.** activo, completado, disabled.
5. **Comportamiento e interacción.** progreso 0-1, área táctil ≥ 48 dp si es clickeable.
6. **Accesibilidad.** rol de indicador de progreso, porcentaje anunciado.
7. **Contenido.** porcentaje y estado del llamador.
8. **Adaptación.** claro/oscuro, fuente grande, 360 dp.
9. **Conformidad.** `SpecConformanceTest`, excepción E-29 (patrón de producto).

### AqPullToRefresh

1. **Propósito y cuándo usar / cuándo no.** Gesto de pull-to-refresh para recargar contenido. Usar en listas desplazables; no como botón de acción (usar `AqButton`).
2. **Anatomía.** indicador de carga, flecha circular, texto de estado.
3. **Variantes y tamaños.** md (alto variable, animación 200 ms = `AqMotion.DurationMediumMs`).
4. **Matriz de estados.** reposo, tirando, cargando, completado.
5. **Comportamiento e interacción.** gesto de pull, activación en umbral, animación 200 ms.
6. **Accesibilidad.** anuncio de estado de carga.
7. **Contenido.** estado de carga del llamador.
8. **Adaptación.** claro/oscuro, fuente grande, 360 dp, reduced motion.
9. **Conformidad.** `SpecConformanceTest`, excepción E-29 (patrón de producto).

### AqQrPreview

1. **Propósito y cuándo usar / cuándo no.** Previsualización de código QR. Usar para mostrar código QR generado; no para escaneo (usar `AqScannerFrame`).
2. **Anatomía.** cuadrado QR, margen de silencio, etiqueta opcional.
3. **Variantes y tamaños.** md (alto 240 = `AqMetrics.QrPreviewSize`, radio 0, relleno 16 = `AqSize.X2s`).
4. **Matriz de estados.** reposo, error (borde `danger`).
5. **Comportamiento e interacción.** clic para ampliar, área táctil ≥ 48 dp.
6. **Accesibilidad.** rol `Role.Image`, descripción accesible del contenido QR.
7. **Contenido.** datos QR del llamador.
8. **Adaptación.** claro/oscuro, fuente grande, 360 dp.
9. **Conformidad.** `SpecConformanceTest`, excepción E-27 (dominio QR/PIN).

### AqQuickAction

1. **Propósito y cuándo usar / cuándo no.** Acción rápida en rejilla. Usar para acciones rápidas en pantalla de inicio; no como acción primaria (usar `AqPrimaryButton`).
2. **Anatomía.** icono, etiqueta, fondo.
3. **Variantes y tamaños.** md (alto 48 = `AqSize.Lg`, ancho 48 = `AqSize.Lg`, radio 8 = `AqCorner.Medium`).
4. **Matriz de estados.** reposo, presionado (escala 0,96), disabled (opacidad 0,6).
5. **Comportamiento e interacción.** clic, área táctil ≥ 48 dp (`AqTouchTarget`).
6. **Accesibilidad.** rol `Role.Button`, etiqueta accesible.
7. **Contenido.** icono y etiqueta del llamador.
8. **Adaptación.** claro/oscuro, fuente grande, 360 dp.
9. **Conformidad.** `SpecConformanceTest`, excepción E-26 (chrome de producto).

### AqScannerFrame

1. **Propósito y cuándo usar / cuándo no.** Marco de escaneo de QR. Usar en pantalla de escaneo; no como elemento decorativo.
2. **Anatomía.** marco de escaneo, área de detección, retícula.
3. **Variantes y tamaños.** md (alto 320 = `AqMetrics.QrReviewSize`, radio 12 = `AqCorner.Large`).
4. **Matriz de estados.** escaneando (animación), detectado, error.
5. **Comportamiento e interacción.** detección automática, área táctil ≥ 48 dp si es clickeable.
6. **Accesibilidad.** rol de indicador de progreso, anuncio de detección.
7. **Contenido.** estado del escaneo del llamador.
8. **Adaptación.** claro/oscuro, fuente grande, 360 dp.
9. **Conformidad.** `SpecConformanceTest`, excepción E-27 (dominio QR/PIN).

### AqScreen

1. **Propósito y cuándo usar / cuándo no.** Contenedor de pantalla principal. Usar como raíz de cada pantalla; no como componente interno.
2. **Anatomía.** área de contenido, posible dock inferior.
3. **Variantes y tamaños.** md (ancho disponible, alto disponible, relleno 16 = `AqSize.X2s`).
4. **Matriz de estados.** reposo, claro/oscuro.
5. **Comportamiento e interacción.** composición de contenido, gestión de zona táctil.
6. **Accesibilidad.** rol de contenedor, semántica de pantalla.
7. **Contenido.** contenido del llamador.
8. **Adaptación.** claro/oscuro, fuente grande, 360 dp, tablet/plegable.
9. **Conformidad.** `SpecConformanceTest`, excepción E-26 (chrome de producto).

### AqSectionTitle

1. **Propósito y cuándo usar / cuándo no.** Título de sección dentro de un formulario o lista. Usar para agrupar visualmente; no como título de pantalla (usar `AqAppBar`).
2. **Anatomía.** texto de título, divisor opcional.
3. **Variantes y tamaños.** md (alto 48 = `AqSize.Lg`, texto `SectionHeader` = 14 sp semibold).
4. **Matriz de estados.** reposo, disabled (opacidad 0,6).
5. **Comportamiento e interacción.** texto estático, sin interacción.
6. **Accesibilidad.** texto expuesto como `contentDescription`, rol no interactivo.
7. **Contenido.** título del llamador.
8. **Adaptación.** claro/oscuro, fuente grande, 360 dp.
9. **Conformidad.** `SpecConformanceTest`, excepción E-25 (composición de formulario).

### AqSelectAll

1. **Propósito y cuándo usar / cuándo no.** Casilla de seleccionar todo. Usar para selección masiva de elementos; no como checkbox individual (usar `AqCheckbox`).
2. **Anatomía.** casilla, etiqueta «Seleccionar todo».
3. **Variantes y tamaños.** md (alto 24 = `AqSize.Xs`, radio 12 = `RadioOuterRadius`, punto interior 6 = `RadioInnerRadius`).
4. **Matriz de estados.** seleccionado/no seleccionado, disabled, indeterminado.
5. **Comportamiento e interacción.** toggle de todos los elementos, `Role.Checkbox`, estado `selected`, área táctil 48 dp.
6. **Accesibilidad.** rol `Role.Checkbox`, estado, etiqueta accesible.
7. **Contenido.** etiqueta del llamador.
8. **Adaptación.** claro/oscuro, fuente grande, glifo 24 dp.
9. **Conformidad.** `SpecConformanceTest`, excepción E-30 (variante de familia Checkbox).

### AqSelectionToolbar

1. **Propósito y cuándo usar / cuándo no.** Barra de acciones para selección múltiple. Usar en modo selección de listas; no como barra de navegación (usar `AqTabBar`).
2. **Anatomía.** acciones de selección (archivar, eliminar, etc.), indicador de cuenta.
3. **Variantes y tamaños.** md (alto 48 = `AqSize.Lg`, radio 0, relleno 16 = `AqSize.X2s`).
4. **Matriz de estados.** activo, seleccionado (selección no vacía), disabled.
5. **Comportamiento e interacción.** clic en acciones, área táctil ≥ 48 dp por acción.
6. **Accesibilidad.** rol `Role.Button` por acción, etiquetas accesibles.
7. **Contenido.** acciones del llamador (AppStrings).
8. **Adaptación.** claro/oscuro, fuente grande, 360 dp.
9. **Conformidad.** `SpecConformanceTest`, excepción E-29 (patrón de producto).

### AqSkeletonBlock

1. **Propósito y cuándo usar / cuándo no.** Bloque de esqueleto para carga. Usar como placeholder durante carga; no como contenido real.
2. **Anatomía.** rectángulos de esqueleto (título, texto, imagen).
3. **Variantes y tamaños.** md (alto variable, radio `AqCorner.Small` = 4).
4. **Matriz de estados.** cargando (animación de shimmer), oculto.
5. **Comportamiento e interacción.** animación de esqueleto, sin interacción táctil.
6. **Accesibilidad.** marcado como no accesible (oculto para lectores de pantalla).
7. **Contenido.** sin contenido (esqueleto).
8. **Adaptación.** claro/oscuro, fuente grande, 360 dp.
9. **Conformidad.** `SpecConformanceTest`, excepción E-29 (patrón de producto).

### AqSkeletonLine

1. **Propósito y cuándo usar / cuándo no.** Línea de esqueleto para carga. Usar como placeholder de texto durante carga; no como elemento decorativo.
2. **Anatomía.** línea de esqueleto.
3. **Variantes y tamaños.** md (alto variable, radio `AqCorner.Small` = 4).
4. **Matriz de estados.** cargando (animación de shimmer), oculto.
5. **Comportamiento e interacción.** animación de esqueleto, sin interacción táctil.
6. **Accesibilidad.** marcado como no accesible (oculto para lectores de pantalla).
7. **Contenido.** sin contenido (esqueleto).
8. **Adaptación.** claro/oscuro, fuente grande, 360 dp.
9. **Conformidad.** `SpecConformanceTest`, excepción E-29 (patrón de producto).

### AqSuccessCheck

1. **Propósito y cuándo usar / cuándo no.** Insignia de éxito con glifo de check. Usar para indicar éxito de operación; no como botón (usar `AqButton`).
2. **Anatomía.** círculo verde, glifo de check.
3. **Variantes y tamaños.** md (alto 40 = `AqSize.Md`, radio 12 = `RadioOuterRadius`, glifo 24 dp).
4. **Matriz de estados.** activo (glifo visible), inactivo (oculto), disabled (opacidad 0,6).
5. **Comportamiento e interacción.** mostrar/ocultar según estado, área táctil ≥ 48 dp si es clickeable.
6. **Accesibilidad.** rol de indicador de estado, anuncio de éxito.
7. **Contenido.** estado del llamador.
8. **Adaptación.** claro/oscuro, fuente grande, 360 dp.
9. **Conformidad.** `SpecConformanceTest`, excepción E-27 (dominio QR/PIN).

### AqSwipeActions

1. **Propósito y cuándo usar / cuándo no.** Acciones reveladas por gesto de swipe en filas de lista. Usar para acciones secundarias en listas; no como acciones principales (usar `AqPrimaryButton`).
2. **Anatomía.** acciones deslizables, fondo de acción.
3. **Variantes y tamaños.** md (alto variable = fila de lista, radio `AqCorner.Medium` = 8).
4. **Matriz de estados.** oculto, revelado, seleccionado, disabled.
5. **Comportamiento e interacción.** gesto de swipe, acción al soltar, área táctil ≥ 48 dp por acción.
6. **Accesibilidad.** rol `Role.Button` por acción, etiquetas accesibles.
7. **Contenido.** acciones del llamador (AppStrings).
8. **Adaptación.** claro/oscuro, fuente grande, 360 dp.
9. **Conformidad.** `SpecConformanceTest`, excepción E-29 (patrón de producto).

### AqText

1. **Propósito y cuándo usar / cuándo no.** Componente de texto básico. Usar para mostrar texto estático; no como entrada (usar `AqTextInput`).
2. **Anatomía.** texto.
3. **Variantes y tamaños.** md (tamaño `AqType.BodySm` = 14 sp, interlineado 20 sp).
4. **Matriz de estados.** reposo, disabled (opacidad 0,6).
5. **Comportamiento e interacción.** texto estático, sin interacción.
6. **Accesibilidad.** texto expuesto como `contentDescription`, rol no interactivo.
7. **Contenido.** texto del llamador.
8. **Adaptación.** claro/oscuro, fuente grande, 360 dp.
9. **Conformidad.** `SpecConformanceTest`, excepción E-24 (texto sin geometría propia).

### AqThumbnail

1. **Propósito y cuándo usar / cuándo no.** Miniatura de imagen. Usar para mostrar miniaturas de comprobantes o imágenes; no como imagen principal (usar `AqQrPreview` para QR).
2. **Anatomía.** imagen, placeholder opcional, borde opcional.
3. **Variantes y tamaños.** md (alto 56 = `AqReceiptThumbnailSize`, radio `AqCorner.Medium` = 8).
4. **Matriz de estados.** carga (esqueleto), cargado (imagen), error (borde `danger`).
5. **Comportamiento e interacción.** clic para ampliar, área táctil ≥ 48 dp si es clickeable.
6. **Accesibilidad.** rol `Role.Image`, descripción accesible de la imagen.
7. **Contenido.** imagen del llamador.
8. **Adaptación.** claro/oscuro, fuente grande, 360 dp.
9. **Conformidad.** `SpecConformanceTest`, excepción E-28 (marco de media).

### AqThumbnailFallback

1. **Propósito y cuándo usar / cuándo no.** Icono de placeholder para miniatura. Usar cuando no hay imagen disponible; no como imagen real (usar `AqThumbnail`).
2. **Anatomía.** icono de imagen, fondo.
3. **Variantes y tamaños.** md (alto 56 = `AqReceiptThumbnailSize`, radio `AqCorner.Medium` = 8).
4. **Matriz de estados.** reposo, disabled (opacidad 0,6).
5. **Comportamiento e interacción.** texto estático, sin interacción.
6. **Accesibilidad.** rol `Role.Image`, descripción accesible.
7. **Contenido.** descripción del llamador.
8. **Adaptación.** claro/oscuro, fuente grande, 360 dp.
9. **Conformidad.** `SpecConformanceTest`, excepción E-28 (marco de media).

### AqThumbnailSkeleton

1. **Propósito y cuándo usar / cuándo no.** Esqueleto de miniatura para carga. Usar durante carga de imagen; no como imagen real (usar `AqThumbnail`).
2. **Anatomía.** rectángulo de esqueleto.
3. **Variantes y tamaños.** md (alto 56 = `AqReceiptThumbnailSize`, radio `AqCorner.Medium` = 8).
4. **Matriz de estados.** cargando (animación de shimmer), oculto.
5. **Comportamiento e interacción.** animación de esqueleto, sin interacción táctil.
6. **Accesibilidad.** marcado como no accesible (oculto para lectores de pantalla).
7. **Contenido.** sin contenido (esqueleto).
8. **Adaptación.** claro/oscuro, fuente grande, 360 dp.
9. **Conformidad.** `SpecConformanceTest`, excepción E-28 (marco de media).

### AqToastHost

1. **Propósito y cuándo usar / cuándo no.** Contenedor de toasts. Usar para mostrar notificaciones transitorias; no como componente individual (usar `AqToast`).
2. **Anatomía.** contenedor de toasts, área de apilamiento.
3. **Variantes y tamaños.** md (alto variable, ancho disponible, relleno 16 = `AqSize.X2s`).
4. **Matriz de estados.** vacío, con toasts activos, disabled.
5. **Comportamiento e interacción.** apilamiento de toasts, separación 3000 ms (`AqMotion.ToastDurationMs`), área táctil ≥ 48 dp por toast.
6. **Accesibilidad.** anuncios de toast automáticos.
7. **Contenido.** toasts del llamador.
8. **Adaptación.** claro/oscuro, fuente grande, 360 dp.
9. **Conformidad.** `SpecConformanceTest`, excepción E-29 (patrón de producto).


## Excepciones del gate de implementación

### Registro de excepciones del gate

Excepciones de implementación vigentes: el gate y esta tabla deben coincidir.
No autorizan valores visuales nuevos: solo permiten invocar la API indicada
en el archivo señalado con valores tomados de tokens semánticos.

| ID | API permitida | Archivo | Motivo |
|---|---|---|---|
| E-01 | `border` | `AqButtons.kt` | Borde de foco y variante contorneada |
| E-08 | `border` | `AqPinEntry.kt` | Borde de tecla del teclado PIN (contraste en tema oscuro) |
| E-15 | `border` | `AqAuthCode.kt` | Borde de reposo y error de campos del código de auth |
| E-16 | `border` | `AqAccordion.kt` | Borde de la tarjeta del acordeón |
| E-18 | `border` | `AqTextInputGroup.kt` | Borde del contenedor de grupo de campos |
| E-19 | `border` | `AqProgressPin.kt` | Borde del clavo de progreso |
| E-23 | `border` | `AqSelect.kt` | Borde de reposo, foco y error del selector |
| E-31 | `border` | `AqTooltip.kt` | Borde `line` de 1 px de la burbuja de tooltip |
| E-32 | `border` | `AgendaQrPatterns.kt` | Borde de 1 dp del contenedor de tarjeta plana (sin sombra) en superficies estáticas |
| E-33 | `border` | `AqDropdown.kt` | Borde de 1 dp `AqColor.Border` en tema oscuro del Dropdown flotante |
| E-34 | `border` | `AqPopover.kt` | Borde de 1 dp `AqColor.Border` en tema oscuro del Popover flotante |
| E-35 | `border` | `AqToast.kt` | Borde de 1 dp `AqColor.Border` en tema oscuro del Toast flotante |
| E-36 | `border` | `AqSwitch.kt` | Contorno de 1 dp de la pista del switch (OFF: `functionalBorder`; ON oscuro: `EmphasisBorder`, T2) |
| E-21 | `shadow` | `AqShadowPlatform.ios.kt` | Fallback iOS de `aqShadowPlatform` (sombra por elevación; la geometría exacta solo existe en Android) |
| E-22 | `shadow` | `AqShadowPlatform.wasmJs.kt` | Mismo fallback por elevación en wasmJs (Component Lab, ADR-0049) |

E-06 (elevación de botones) está retirada: los botones son planos y un registro sin uso se detecta como excepción zombie.

---

# Patrones de producto

**Estado:** Normativo — vigente.

El spec no define algunos patrones de producto como componentes independientes. Se componen con componentes `Aq*` y mecánica de plataforma mínima, sin crear un segundo sistema visual.

| Patrón de producto | Composición permitida |
|---|---|
| Navegación inferior / riel | `AqTabBar` / `AqPillTab` + navegación Compose |
| Acción fija | `AqButton` (tamaño del spec) + token `AqShadow` cuando la referencia lo requiera |
| Search bar | `AqTextInput` + `AqIcons` (Phosphor) |
| Celda de lista | `AqMenuItem` + `AqAvatar` / `AqTag` |
| Empty state | icono Phosphor + texto + `AqButton` |
| Skeleton | `AqLinearLoader` y formas squircle |
| Date/time picker | `AqModal` + controles del spec; selector nativo solo cuando el contrato de plataforma lo exige |
| Swipe actions | `AqButton` revelado por gesto Compose |
| Pull-to-refresh | `AqCircularLoader` + gesto Compose |

## Jerarquía de acciones (4 niveles)

| Nivel | Componente | Tratamiento | Uso |
|---|---|---|---|
| 1 — Primaria | `AqPrimaryButton` / `AqBottomAction` | Relleno de acento (`brandFill`) | Objetivo principal del usuario por sección; como máximo una por pantalla |
| 2 — Secundaria | `AqSecondaryButton` / `AqOutlineButton` | Tonal (`surfaceContainerLow` + hairline) o contorno | Alternativas importantes que no compiten con la primaria |
| 3 — Terciaria | `AqTextAction` | Texto con área táctil de 48 dp | Acciones contextuales y navegación auxiliar |
| 4 — Destructiva | `AqDangerButton` / `AqTextActionVariant.Danger` | Tono peligro + texto específico; `AqDialog(destructive = true)` si es irreversible | Descartar/eliminar; nunca compite con la primaria |

- En la barra superior caben como máximo 2 acciones visibles más un overflow: las contextuales a la vista, las destructivas o infrecuentes en el overflow, y nunca la misma acción en ambos sitios.
- En el detalle, la acción secundaria vive dentro de su sección y la destructiva va separada al final (o en overflow, según el modelo de acciones de la pantalla), con una sola vía de ejecución.

## Formularios

Jerarquía fija:

1. **Campo hero:** `AqAmountInput` (tipografía `Amount` + símbolo de moneda).
2. **Secundarios** en `AqFormSection` con un único encabezado: el título nombra el grupo y nunca se repite como etiqueta de campo.
3. **Opcionales** con un solo marcador discreto (`optionalLabel`, p. ej. «Opcional»); está prohibido «(opcional)» dentro de la etiqueta.
4. **Acción primaria fija y dominante:** `AqBottomAction`.

Los campos compuestos usan `AqFormField` (etiqueta + opcional + ayuda/error). Los atajos de fecha (Hoy/Ayer) son un `AqChipGroup` acoplado al campo y reflejan el día elegido; «Otra…» muestra el valor elegido en la etiqueta del chip, sin duplicar la etiqueta del grupo.

## Selección

Un solo lenguaje visual: pista `surfaceSecondary` + píldora activa + badge de conteo.

- `AqTabs`: navegación entre vistas hermanas de una misma superficie (QR · Actividades · Comprobantes). Semántica `Role.Tab` + `selected`, fila desplazable, objetivo ≥ 48 dp. El conteo vive en `AqTab.count`, nunca como texto suelto bajo la barra.
- `AqSegmentedControl`: elección excluyente dentro de un formulario o filtro (Pago/Cobro, Todos/Favoritos). Semántica de radio.
- `AqChipGroup`: conjunto compacto de opciones o atajos (moneda, Hoy/Ayer, sugerencias). La selección no depende solo del color: check + relleno de acento + borde reforzado.

## Alertas y feedback

- `AqStatusBanner`: estado persistente o accionable bajo la barra superior (vía `AppStatusHost` o local). El icono leading es la semántica del tono (`AqTone.iconVector`, distinto por variante); el cierre es `AqIcons.Close` (X simple, acción ≥ 48 dp con descripción), nunca el mismo glifo del estado.
- `AqSnackbarHost` / `AqToastHost` / `AqFeedbackEvent`: confirmaciones transitorias (toast 3000 ms, `AqMotion.ToastDurationMs`).
- Los indicadores offline/pendientes compactos usan badge o píldora, no un banner completo.

### AqSectionTitle

1. **Propósito y cuándo usar / cuándo no.** Título de sección dentro de un formulario o lista. Usar para agrupar visualmente; no como título de pantalla (usar `AqAppBar`).
2. **Anatomía.** texto de título, divisor opcional.
3. **Variantes y tamaños.** md (alto 48 = `AqSize.Lg`, texto `SectionHeader` = 14 sp semibold).
4. **Matriz de estados.** reposo, disabled (opacidad 0,6).
5. **Comportamiento e interacción.** texto estático, sin interacción.
6. **Accesibilidad.** texto expuesto como `contentDescription`, rol no interactivo.
7. **Contenido.** título del llamador.
8. **Adaptación.** claro/oscuro, fuente grande, 360 dp.
9. **Conformidad.** `SpecConformanceTest`, excepción E-25 (composición de formulario).

## Adaptación por plataforma

El Design System especifica el comportamiento visual y de interacción de forma consistente en todas las plataformas (Android, iOS, wasmJs). Algunos elementos son idénticos en todas las plataformas; otros se adaptan a las convenciones de cada plataforma.

### Aspectos idénticos en todas las plataformas

| Aspecto | Descripción |
|---------|-------------|
| Tokens de color | `AqColorScheme` (claro/oscuro) idéntico en todas las plataformas |
| Tokens de tamaño | `AqSize`, `AqCorner`, `AqSpacing`, `AqMetrics` idénticos en todas las plataformas |
| Tipografía | Inter 4.0, mismos pesos y tamaños en todas las plataformas |
| Iconografía | Phosphor v2.0.8, mismos vectores y pesos en todas las plataformas |
| Movimiento | `AqMotion` (duraciones y curvas) idéntico en todas las plataformas |
| Sombras | `AqShadow` (capas, blur, offset, spread, alfa) idéntico en Android; aproximación por elevación en iOS/wasmJs (excepciones E-21, E-22) |

### Adaptaciones específicas por plataforma

| Aspecto | Android | iOS | wasmJs |
|---------|-------------|-----|--------|
| Sombras nativas | `BlurMaskFilter` (blur/offset/spread reales) | `Modifier.shadow` (aproximación por elevación) | `Modifier.shadow` (aproximación por elevación) |
| Navegación inferior | `AqBottomNavigation` con `BottomNavigation` de Compose | `UITabBarController` nativo | `AqBottomNavigation` con Compose |
| Navegación inferior (3+ pestañas) | `AqBottomNavigation` | `UINavigationController` con `UITabBar` | `AqBottomNavigation` |
| Navegación superior | `AqAppBar` con `TopAppBar` | `UINavigationBar` nativo | `AqAppBar` con Compose |
| Botón de retroceso | Flecha en `AqAppBar` + `onBack` | Botón nativo de iOS (swipe desde borde) | Flecha en `AqAppBar` + `onBack` |
| Teclado | `KeyboardOptions` / `keyboardType` | `UIKeyboardType` nativo | `KeyboardOptions` |
| Área táctil | 48 dp mínimo (`AqTouchTarget`) | 44 dp mínimo (iOS Human Interface Guidelines) | 48 dp mínimo (`AqTouchTarget`) |

### Reglas de adaptación

1. **Los tokens visuales (color, tamaño, espaciado, tipografía) son idénticos en todas las plataformas.** No se adaptan por plataforma.
2. **Los componentes `Aq*` se comportan de forma idéntica en todas las plataformas.** Las diferencias de plataforma solo afectan al contenedor nativo (barra de navegación, teclado, gestos de borde), no a los componentes del design system.
3. **La navegación inferior usa `AqBottomNavigation` en todas las plataformas.** En iOS, el componente nativo `UITabBarController` se usa como contenedor nativo, pero el contenido y el estilo son los mismos que en Android.
4. **La flecha de retroceso usa `AqAppBar` con `onBack` en todas las plataformas.** En iOS, además del gesto de borde nativo, la app muestra una flecha de retroceso en la barra superior para consistencia.


---

# Agenda QR — mapa semántico de iconos Phosphor

**Estado:** normativo (ADR-0052).
**Fuente:** Phosphor Icons `@phosphor-icons/core` v2.0.8, MIT.
**API pública:** `AqIcons` en `core/ui`; los features no importan vectores del paquete ni crean iconos.

| Concepto Agenda QR | Glifo Phosphor objetivo | Peso base | Nota de revisión |
|---|---|---|---|
| Search | MagnifyingGlass | Regular | Búsqueda general |
| Add | Plus | Regular | Acción de agregar |
| Register | Receipt | Regular | Registro/recibo; validar contexto comercial |
| Favorite | Star | Regular | Estado favorito; Filled queda pendiente de una variante global de AqFavoriteToggle |
| Context | Folder | Regular | Contexto/colección |
| Back | ArrowLeft | Regular | Navegación |
| Cancel | XCircle | Regular | Acción cancelar; diferenciar de Close |
| Close | X | Regular | Cierre sin círculo |
| More | DotsThree | Regular | Menú de más acciones |
| Home | House | Regular | Inicio |
| Gallery | Image | Regular | Galería/imagen |
| Camera | Camera | Regular | Captura |
| Info | Info | Regular | Información |
| Warning | Warning | Regular | Aviso |
| CircleCheck | CheckCircle | Regular | Estado completado |
| Check | Check | Regular | Selección simple |
| QrCode | QrCode | Regular | QR |
| AlertCircle | WarningCircle | Regular | Alerta con círculo |
| Inbox | Tray | Regular | Bandeja |
| ScanLine | Scan | Regular | Escaneo |
| Income | ArrowDown | Regular | Entrada; dirección confirmada por layout/copy |
| Expense | ArrowUp | Regular | Salida; dirección confirmada por layout/copy |
| Attachment | Paperclip | Regular | Archivo adjunto |
| Store | Basket | Regular | Comercio |
| Calendar | CalendarBlank | Regular | Calendario |
| Clock | Clock | Regular | Hora |
| ChevronRight | CaretRight | Regular | Indicador de navegación |
| ShieldCheck | ShieldCheck | Regular | Seguridad/verificación |
| Wallet | Wallet | Regular | Billetera |
| Lock | LockKey | Regular | Bloqueo |
| Erase | Backspace | Regular | Borrar texto; no es Delete |
| NoteEdit | NotePencil | Regular | Edición de nota |
| Edit | PencilSimple | Regular | Editar |
| Trash | Trash | Regular | Eliminar |
| Share | ShareNetwork | Regular | Compartir |
| Copy | Copy | Regular | Copiar |
| Maximize | ArrowsOut | Regular | Expandir; verificar frente a CornersOut en captura |

`AqIcons.ArrowDown` y `AqIcons.ArrowUp` son aliases semánticos de `Income` y `Expense` respectivamente. El catálogo expone 39 conceptos API y usa 37 glifos Phosphor distintos.

## Reglas de peso y estado

- **Regular:** peso base de iconografía de navegación, campos, acciones y contenido.
- **Bold:** controles pequeños de estado y acciones de alto énfasis (por ejemplo, Check/X dentro de `AqSwitch`).
- **Filled:** solo estados seleccionados/activos cuando el significado del estado lo requiera (por ejemplo, favorito activo); no usarlo como sustituto arbitrario de Regular.
- **Light/Thin:** no son el default de producción; solo se usan si el catálogo o una comparación de referencia define explícitamente el peso.
- Los iconos semánticos deben mantener caja óptica y tamaño del slot del componente; no se cambian las medidas del componente para compensar un glifo diferente.

## Verificación requerida por mapping

Cada fila debe quedar cubierta por:
1. una propiedad `AqIcons` que devuelve el vector Phosphor exacto;
2. un test que compara `ImageVector.name` con el nombre esperado y confirma dimensiones no nulas;
3. una captura de galería con tema claro/oscuro para revisar peso, caja óptica y significado;
4. gate `verifyProductIconCatalog` que confirme que no existe una referencia productiva directa a la familia de iconos retirada.

Las equivalencias de Register, Cancel, Warning/AlertCircle, Income/Expense y Maximize requieren revisión visual de contexto antes de cerrar ADR-0052.
