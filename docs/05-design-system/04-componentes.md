# Catálogo de componentes Aq*

**Estado:** Normativo — catálogo único de componentes del Aq Design System.
Las medidas espejan `docs/05-design-system/spec/componentes.json` (en dp, estado en reposo, tolerancia 0).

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

Un componente está en el catálogo o no está; no existen estados "adoptado" / "pendiente".
Cada Aq* listado tiene cobertura en la galería (`AqDesignSystemGallery` / `AqPreviews` / `AqComponentRegistry`), verificada por `verifySpecConformance`.

## Fichas de componente

Cada ficha sigue la plantilla obligatoria: propósito, anatomía, variantes y tamaños (tokens), matriz de estados, comportamiento, accesibilidad, contenido, adaptación y conformidad. Las medidas se expresan con tokens (`AqSize.*`, `AqCorner.*`, `AqSpacing.*`), nunca literales, y espejan `spec/componentes.json`.

### AqButton

1. **Propósito y cuándo usar / cuándo no.** Acción primaria, secundaria o terciaria de una pantalla. Usar para la acción principal del usuario; no como navegación pura (usar `AqTab`/`AqNavLink`).
2. **Anatomía.** contenedor, etiqueta, icono opcional (leading/trailing), indicador de loading.
3. **Variantes y tamaños.** xs (alto 24 = `AqSize.Xs`, radio 4 = `AqCorner.InteractiveXs`, relleno 8 = `AqSize.X4s`, hueco 4 = `AqSize.X5s`), sm (32 / `InteractiveSm` / 12 / 4), md (40 / `InteractiveSm` / 16 / 8), lg (48 / `InteractiveSm` / 16 / 12), xl (56 / `InteractiveMd` / 24 / 16). `fullWidth` llena el ancho del padre; el alto sigue el tamaño.
4. **Matriz de estados.** reposo (relleno `surface`, borde `functionalBorder` ≥ 3:1 en variante Default; relleno `brandFill` en Primary), hover (`brandFillHover`), pressed (escala 0,96, sin cambiar relleno ni texto, `AqMotion.DurationMediumMs`), disabled (opacidad 0,6), loading (indicador, sin relleno nuevo), seleccionado (`brandFillSelected`), error (`dangerFill` si es variante destructiva).
5. **Comportamiento e interacción.** clic, foco visible, área táctil ≥ 48 dp (`AqTouchTarget` sin deformar la caja), desactivar animación con reduced motion.
6. **Accesibilidad.** rol `Role.Button`, etiqueta accesible, contraste texto/fondo ≥ 4,5:1.
7. **Contenido.** etiqueta del llamador (AppStrings), nunca copy hardcodeado en el componente.
8. **Adaptación.** 360 dp, claro/oscuro, fuente 150–200 %, fullWidth opcional.
9. **Conformidad.** `SpecConformanceTest` / `SpecRenderedTest` (tolerancia 0 dp), `verifySpecConformance`.

### AqTextInput

1. **Propósito.** Campo de entrada de texto. Usar para entrada libre; no para selección cerrada (usar `AqSelect`).
2. **Anatomía.** etiqueta (superior en sm/md/lg, flotante solo en xl), caja, icono leading/trailing opcional, mensaje de ayuda/error.
3. **Variantes y tamaños.** sm (alto 32 = `AqSize.Xs`, radio `InteractiveXs`, relleno 8), md (40 / `InteractiveSm` / 12), lg (48 / `InteractiveSm` / 12), xl (56 / `InteractiveSm` / 16). Padding vertical sm 2 / md 4 / lg 6 / xl 9 (`AqLayout.InputPaddingVertical*`).
4. **Matriz de estados.** reposo (borde `functionalBorder` ≥ 3:1), foco (borde `brand`), error (borde `Danger`), disabled (opacidad 0,6), readonly.
5. **Comportamiento.** entrada de texto, foco, validación en blur, área táctil ≥ 48 dp sin deformar caja.
6. **Accesibilidad.** rol `Role.TextInput`, `contentDescription` = nombre accesible, label visual no duplica semántica.
7. **Contenido.** valor y placeholder del llamador.
8. **Adaptación.** 360 dp, claro/oscuro, fuente grande, etiqueta superior vs flotante por tamaño.
9. **Conformidad.** `SpecConformanceTest`, `AqTextAreaContractTest`, `verifySpecConformance`.

### AqChip

1. **Propósito.** Opción compacta, atajo o filtro. Usar en grupos (`AqChipGroup`); no como botón de acción principal.
2. **Anatomía.** fondo, etiqueta, icono opcional, conteo opcional, borde opcional.
3. **Variantes y tamaños.** sm (alto 32, radio `InteractiveXs`, relleno 12, hueco 8), md (40 / `InteractiveSm` / 16 / 8).
4. **Matriz de estados.** reposo (fondo `surface`, borde `line`), seleccionado (fondo `brandElevated`, borde `brandFill`), disabled (opacidad 0,6), hover.
5. **Comportamiento.** toggle de selección, clic, área táctil 48 dp.
6. **Accesibilidad.** rol, estado `selected`, conteo anunciado por separado.
7. **Contenido.** texto/icono del llamador.
8. **Adaptación.** claro/oscuro, fuente grande, no recortar label.
9. **Conformidad.** `SpecConformanceTest`, `verifyComponentRegistry`.

### AqTag

1. **Propósito.** Etiqueta de estado pequeña. Usar para estados cortos; no para acciones.
2. **Anatomía.** fondo, texto, icono opcional.
3. **Variantes y tamaños.** x2s (alto 16, radio `InteractiveXs`, relleno 8, hueco 2), xs (24 / `InteractiveXs` / 8 / 2), sm (24 / `InteractiveXs` / 8 / 8).
4. **Matriz de estados.** reposo (color por variante), disabled (opacidad 0,6).
5. **Comportamiento.** estático, sin interacción.
6. **Accesibilidad.** texto expuesto como `contentDescription`, rol no interactivo.
7. **Contenido.** texto corto del llamador.
8. **Adaptación.** claro/oscuro, fuente grande (mínimo 11 sp).
9. **Conformidad.** `SpecConformanceTest`.

### AqAvatar

1. **Propósito.** Foto o iniciales de usuario/contexto. Usar en filas y headers.
2. **Anatomía.** círculo, iniciales o imagen, insignia opcional.
3. **Variantes y tamaños.** xs (24 / radio `InteractiveXs`), sm (32 / `InteractiveSm`), md (40 / `InteractiveSm`), lg (48 / `InteractiveSm`), xl (56 / `InteractiveMd`), x2l (64 / `InteractiveMd`). Insignia = tamaño × 12/64, margen × 4/64 (`AqComposition`).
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
3. **Variantes y tamaños.** sm (alto 40 = `AqSize.Md`, radio `InteractiveSm`, relleno 12, hueco 4 = `AqSize.X5s`), md (48 / `InteractiveSm` / 16 / 8 = `AqSize.X4s`).
4. **Matriz de estados.** segmento activo (relleno `brandElevated`), inactivo (fondo `surface`), disabled.
5. **Comportamiento.** selección excluyente, clic, `Role.Radio`/`selected`.
6. **Accesibilidad.** rol `Role.Radio`, estado `selected`, etiqueta de cada segmento.
7. **Contenido.** etiquetas del llamador.
8. **Adaptación.** 360 dp, claro/oscuro, fuente grande, scroll horizontal si no caben.
9. **Conformidad.** `SpecConformanceTest`, `verifyComponentRegistry`.

### AqTabBar / AqPillTab

1. **Propósito.** Navegación entre vistas hermanas de una misma superficie. Usar en header; no dentro de formularios (usar `AqSegmentedControl`).
2. **Anatomía.** pista, pestañas, indicador activo, icono/etiqueta.
3. **Variantes y tamaños.** sm (alto 32, radio `InteractiveXs` para pill, relleno 8/12, hueco 4 = `AqSize.X5s`), md (40 / `InteractiveSm` para pill / 16 / 8 = `AqSize.X4s`).
4. **Matriz de estados.** activa (indicador, texto `textPrimary`), inactiva (texto `textSecondary`), disabled.
5. **Comportamiento.** cambio de vista, `Role.Tab` + `selected`, fila desplazable.
6. **Accesibilidad.** rol `Role.Tab`, estado `selected`, conteo en `AqTab.count`.
7. **Contenido.** etiquetas del llamador.
8. **Adaptación.** 360 dp, claro/oscuro, wrap de contenido, sin ancho fijo.
9. **Conformidad.** `SpecConformanceTest`, `verifyLayoutGeometry` (sin `weight` en `horizontalScroll`).

### AqMenuItem

1. **Propósito.** Fila de lista con título, avatar/tag opcional y acción. Usar en listas de destinos; no como botón aislado.
2. **Anatomía.** leading opcional, título, trailing opcional, divisor.
3. **Variantes y tamaños.** md (alto 40 = `AqSize.Md`, radio `InteractiveSm`).
4. **Matriz de estados.** reposo, presionado, selected, disabled.
5. **Comportamiento.** clic, long-press (modo selección), área táctil 48 dp, divisor único.
6. **Accesibilidad.** rol `Role.Button` o `ListItem`, etiqueta, descripción.
7. **Contenido.** título/metadatos del llamador.
8. **Adaptación.** 360 dp, claro/oscuro, texto largo sin recortar acción primaria.
9. **Conformidad.** `SpecConformanceTest`, `verifyLayoutGeometry`.

### AqAccordion

1. **Propósito.** Panel plegable de contenido. Usar para secciones colapsables; no para navegación.
2. **Anatomía.** cabecera (título + chevron), contenido plegable, borde.
3. **Variantes y tamaños.** sm (alto 32, radio `InteractiveSm`, relleno 8), md (40 / `InteractiveSm` / 12), lg (48 / `InteractiveSm` / 12), xl (56 / `InteractiveMd` / 16).
4. **Matriz de estados.** expandido/colapsado, disabled, foco.
5. **Comportamiento.** toggle expandir/colapsar, animación 200 ms, área táctil en cabecera.
6. **Accesibilidad.** `Role.Button`, estado `expanded`, `contentDescription`.
7. **Contenido.** título y contenido del llamador.
8. **Adaptación.** claro/oscuro, fuente grande, contenido envuelto.
9. **Conformidad.** `SpecConformanceTest`.

### AqAlert / AqModal / AqDrawer / AqSidebar / AqDropdown / AqPopover / AqTooltip / AqToast

1. **Propósito.** Overlays y superficies flotantes (ver `05-patrones.md` y `02-fundamentos.md`).
2. **Anatomía.** superficie, contenido, borde (1 dp `functionalBorder` en oscuro para flotantes), sombra (`AqShadow`).
3. **Variantes y tamaños.** medidas en `spec/componentes.json` (padding `AqLayout.DropdownContentPadding`/`PopoverContentPadding`/`TooltipContentPadding` = `AqSize.X5s`/`X3s`; radio `InteractiveMd` = 12; `AqSidebar` 280/64 dp; `AqDrawer` 448 dp).
4. **Matriz de estados.** abierto/cerrado, disabled, foco, error (para alertas).
5. **Comportamiento.** abrir/cerrar con gesto, scrim clicable, back predictivo, área táctil ≥ 48 dp, sombra sin recorte en popups.
6. **Accesibilidad.** `paneTitle` una vez por overlay, `Role.Dialog`/`Alert`, foco gestionado.
7. **Contenido.** del llamador.
8. **Adaptación.** claro/oscuro, 360 dp, anclado al objetivo (`AqAnchoredPopup`), bleed de sombra.
9. **Conformidad.** `SpecConformanceTest`, excepciones E-33/E-34/E-35 (borde oscuro flotantes), E-21/E-22 (sombra iOS/wasm).

### AqTextArea

1. **Propósito.** Área de texto multilínea. Usar para notas largas; no para entrada corta (usar `AqTextInput`).
2. **Anatomía.** etiqueta, caja multilínea, contador n/máx opcional.
3. **Variantes y tamaños.** md (alto 132 = `AqLayout.TextAreaHeight`, radio `InteractiveSm`, relleno 12, borde `functionalBorder` ≥ 3:1).
4. **Matriz de estados.** reposo (borde `functionalBorder`), foco (borde `brand`), error (borde `Danger`), disabled (opacidad 0,6), readonly.
5. **Comportamiento.** entrada multilínea, auto-altura opcional, contador alineado derecho, área táctil 48 dp.
6. **Accesibilidad.** rol `Role.TextInput`, etiqueta, mensajes de error anunciados.
7. **Contenido.** valor del llamador.
8. **Adaptación.** claro/oscuro, fuente grande, sin recortar texto.
9. **Conformidad.** `AqTextAreaContractTest`, `SpecConformanceTest`.

### AqTextInputGroup

1. **Propósito.** Grupo de campos relacionados. Usar para campos con label compartido; no como contenedor decorativo.
2. **Anatomía.** contenedor, campos hijos, borde.
3. **Variantes y tamaños.** xl (alto 56, radio `InteractiveSm`).
4. **Matriz de estados.** reposo, foco, error de algún hijo, disabled.
5. **Comportamiento.** propagación de foco entre hijos, validación del grupo.
6. **Accesibilidad.** rol de grupo, etiquetas de hijos anunciadas.
7. **Contenido.** campos del llamador.
8. **Adaptación.** claro/oscuro, fuente grande.
9. **Conformidad.** `SpecConformanceTest`.

### AqAuthCode

1. **Propósito.** Campo de código de autenticación (PIN). Usar para verificación de 4-6 dígitos.
2. **Anatomía.** casillas individuales, borde de tecla, animación de error.
3. **Variantes y tamaños.** xl (alto 56, radio `InteractiveSm`, hueco 8 = `AqSize.X4s`).
4. **Matriz de estados.** reposo (borde `functionalBorder` ≥ 3:1), foco (borde `brand`), error (borde `Danger`), completed.
5. **Comportamiento.** entrada dígito a dígito, auto-avance, borrado, área táctil 48 dp por tecla.
6. **Accesibilidad.** cada casilla anunciada, rol de entrada.
7. **Contenido.** valor del llamador.
8. **Adaptación.** claro/oscuro, fuente grande, teclado numérico.
9. **Conformidad.** `SpecConformanceTest`, excepción E-15.

### AqSelect / AqCombobox / AqSearchInput

1. **Propósito.** Campo de selección cerrado (`AqSelect`) o con búsqueda (`AqCombobox`/`AqSearchInput`). Usar para elegir de una lista; no para entrada libre (usar `AqTextInput`).
2. **Anatomía.** etiqueta, caja, chevron, menú `AqDropdown` anclado, etiqueta flotante solo en xl.
3. **Variantes y tamaños.** sm (alto 32, radio `InteractiveXs`, relleno 8), md (40 / `InteractiveSm` / 12), lg (48 / `InteractiveSm` / 12), xl (56 / `InteractiveSm` / 16).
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


