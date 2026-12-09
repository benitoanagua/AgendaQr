# Contrato normativo de diseño

**Estado:** Normativo — vigente.
**Autoridad:** ADR-0063 y este contrato. UX/UI V1 conserva el contrato funcional; su dirección visual se rige por el Design System spec-first (`docs/05-design-system/`).

El Design System de Agenda QR (Aq*) es la autoridad visual para color, anatomía, geometría, espaciado, elevación, opacidades, tipografía, estados, movimiento y accesibilidad visual. La iconografía de producto corresponde exclusivamente a Phosphor Icons (ADR-0052). Las composiciones específicas de Agenda QR se construyen con componentes compartidos `Aq*`; los mecanismos de plataforma no crean una apariencia alternativa.

## 1. Fuente de valores y versión

| Concepto | Valor |
|---|---|
| Sistema | Design System Aq (spec-first, Kotlin/Compose, sin runtime Flutter ni web) |
| Colores | `spec/tokens.json` (capa `ref`/`sys`) y `03-tokens.md` |
| Geometría, sombras, opacidades, transiciones | `spec/componentes.json` (capa `ref`) y `04-componentes.md` |
| Iconos de producto | `@phosphor-icons/core` v2.0.8, SVG oficiales, vectores Compose locales (ADR-0052) |
| Licencia | MIT © Yolo Group (ver [licencias](10-licencias-terceros.md)) |
| Valores | [`03-tokens.md`](03-tokens.md) |
| Tipografía | Inter (SIL OFL 1.1) con la escala de texto |

**Decisiones de derivación**

| ID | Tema | Decisión |
|---|---|---|
| PV-01 | Estados hover/pressed | Se aplican los efectos de foco, escala y pulso (escala de presión 0,96) con sus parámetros del spec. No se reemplazan por cambios inventados de relleno. Los tokens `brandFillHover` y `brandFillActive` son derivaciones semánticas del producto y no se aplican como estado de `AqButton` salvo que el spec del componente lo indique expresamente. |
| PV-02 | Contraste del tema oscuro | `brand` sobre negro da 2,8:1. Texto, icono, borde y foco de énfasis usan `brand` aclarado (`#A58FE5`, ≥ 5:1 sobre las superficies oscuras). Rellenos de botón conservan `brand`. |
| PV-03 | Bordes funcionales | `line` (1,3:1) no sirve como límite de control; el borde funcional usa `inkMuted` (≥ 3:1) y `line` queda para divisores y bordes decorativos. |
| PV-04 | Texto de estado | `green`, `amber` y `red` no alcanzan 4,5:1 como texto sobre claro. El texto de estado usa versiones oscurecidas (`success` `#2C6B34`, `warning` `#805A0C`, `danger` `#BA2A2A`); los rellenos conservan el color de estado. |
| PV-05 | Contenedores tonales | Mezcla del color de marca al 8-12 % sobre la superficie (claro) o al 16-20 % sobre superficie oscuro. Cada par contenido/contenedor se prueba a AA. |
| PV-06 | Interlineado de tamaños arbitrarios | Si un componente recibe un `sp` fuera de la escala, se aplica el ratio de `heading-2xl` (1,25) o `body-md` (1,5). Los tamaños canónicos conservan su `lineHeight`. |

## 2. Reglas de uso

1. **Un solo origen por nivel.** La anatomía, dimensiones, variantes, estados y métricas internas de cada componente se definen en `spec/componentes.json` y se exponen mediante tokens semánticos de `core/ui`. Los espacios de composición de Agenda QR que el spec no especifica como patrón o componente se declaran por separado como tokens de layout de producto; nunca se presentan como medidas propias del spec ni alteran la geometría interna de sus componentes.
2. **Capas.** La capa primitiva reproduce las escalas del spec. La capa semántica expone roles: `surface`, `text`, `border`, `action` y tonos `info`, `success`, `warning`, `critical`. Ningún componente referencia un token primitivo.
3. **Sin aproximaciones inventadas.** Cada valor visual debe estar respaldado por el spec o por una adaptación explícita en este contrato. Si falta la fuente, no se inventa ni se elige un valor «parecido»: se registra la limitación y se resuelve antes de declarar conformidad.
4. **Puente interno.** `MaterialTheme` solo adapta tipos; no aporta ningún valor visual. Está prohibido fuera del adaptador.
5. **Inter se empaqueta** como recurso multiplataforma con su aviso de licencia. Los roles tipográficos usan los tamaños y pesos del spec (cuerpo regular, encabezado semibold) y escalan con la fuente del sistema hasta 200 %.
6. **Contraste AA.** Cada par texto/fondo usado por un componente se prueba a 4.5:1 como mínimo (3:1 para elementos no textuales).
7. **Movimiento.** Se usan las duraciones y curvas del spec (`AqMotion`); «reducir movimiento» elimina la transición.
8. **Atribución.** Los valores iniciales derivan de Moon Design (MIT); el aviso de licencia va en los avisos de terceros del paquete. El producto no usa nombre ni logo de Moon en su UI.
9. **Espaciado y geometría.** Las separaciones, rellenos y gaps propios de cada componente reproducen sus medidas de `spec/componentes.json`. `AqLayout` centraliza la composición de producto (`BetweenOrganisms`, `InGroup`, `CellPadding`, `CardPadding`, `LabelToField`, `DockVertical`) y declara cada valor como token; una separación de pantalla no se etiqueta como token del spec si el spec no define ese patrón. Nunca se usa `AqSize` como escala genérica de huecos ni se escriben literales visuales en componentes.


### Roles semánticos de partida (tema claro / oscuro)

| Rol semántico | Claro | Oscuro |
|---|---|---|
| Fondo de página | `#FFFFFF` canvas | `#000000` canvas |
| Superficie | `#FFF6F7F9` surface | `#FF1F1F1F` surface |
| Texto primario | `#000000` ink | `#FFFFFF` ink |
| Texto secundario | `#FF687083` inkMuted | `#FF94989E` inkMuted |
| Borde / divisor | `#FFDCDEE3` line | `#FF292929` line |
| Acción rellena, foco | `#FF5C33CF` brand | `#FF5C33CF` brand (foco `#FFA58FE5`) |
| Texto sobre acción | `#FFFFFF` onBrand | `#FFFFFF` onBrand |
| Crítico (relleno) | `#FFD33030` red | `#FFD33030` red |
| Éxito (relleno) | `#FF337D3C` | `#FF337D3C` |
| Advertencia (relleno) | `#FFFFB319` amber | `#FFFFB319` amber |
| Información | `#FF3448F0` tealSoft | `#FF8F9AF7` |
| Velo de modal | `#8F000000` scrim | `#8F000000` scrim |

El resto de roles se deriva según PV-01…PV-05 y se valida a AA en `AqSchemeTest` y `AqContrastPairsTest`.

### Jerarquía de selección, alertas, formularios y acciones (8.4)

Reglas únicas del sistema; una pantalla nunca crea un patrón paralelo.

**Selección — tabs vs segmentado vs chips.** Un solo lenguaje visual de selección: pista `surfaceSecondary` + píldora activa + badge de conteo.
- `AqTabs` = navegación entre vistas hermanas de una misma superficie (QR · Actividades · Comprobantes). Semántica `Role.Tab` + `selected`, fila desplazable, objetivo ≥48 dp. El conteo vive en `AqTab.count`, nunca como texto suelto bajo la barra.
- `AqSegmentedControl` = elección excluyente dentro de un formulario o filtro (Pago/Cobro, Todos/Favoritos). Semántica de radio.
- `AqChipGroup` = conjunto compacto de opciones o atajos (moneda, Hoy/Ayer, sugerencias). La selección no depende solo del color: check + relleno de acento + borde reforzado.

**Alertas.** `AqStatusBanner` = estado persistente/accionable bajo la barra superior (vía `AppStatusHost` o local). `AqSnackbarHost`/`AqFeedbackEvent` = confirmaciones transitorias. Los indicadores offline/pendientes compactos usan badge/píldora, no banner completo. En el banner, el icono leading es la semántica del tono (`AqTone.iconVector`, distinto por variante) y el cierre es `AqIcons.Close` (X simple, acción ≥48 dp con descripción), nunca el mismo glifo del estado.

**Formularios.** Jerarquía fija: 1) campo hero (`AqAmountInput`, tipografía `Amount` + símbolo de moneda); 2) secundarios en `AqFormSection` con encabezado ÚNICO — el título nombra el grupo y nunca se repite como label de campo; 3) opcionales con UN marcador discreto (`optionalLabel`, p. ej. "Opcional"), prohibido "(opcional)" dentro de la etiqueta; 4) acción primaria fija y dominante (`AqBottomAction`). Campos compuestos usan `AqFormField` (label + opcional + ayuda/error). Los atajos de fecha (Hoy/Ayer) son `AqChipGroup` acoplados al campo y reflejan el día elegido. "Otra…" muestra el valor elegido en la etiqueta del chip, sin duplicar el label del grupo.

**Acciones.** Una acción primaria por pantalla. Jerarquía: `AqPrimaryButton` > `AqSecondaryButton`/`AqOutlineButton` > `AqTextAction` > destructiva (`AqDangerButton` o `AqTextActionVariant.Danger`) que exige `AqDialog(destructive = true)` cuando es irreversible. En la barra superior caben máximo 2 acciones visibles + overflow: visibles las contextuales, en overflow las destructivas o infrecuentes, y nunca la misma acción en ambos sitios. En el detalle, la acción secundaria vive dentro de su sección y la destructiva va separada al final (o en overflow según el modelo de acciones de la pantalla), con una sola vía de ejecución.

**Filas clave-valor.** Los metadatos de detalle usan `AqMetaRow` (etiqueta/valor con icono opcional); el monto y el tipo conservan la jerarquía hero (cifra grande + `AqTonalTag`).

## 3. Extensiones del producto

Construidas solo con tokens y componentes del spec; no son valores propios.

| ID | Extensión | Regla |
|---|---|---|
| X-01 | Insignia de evidencia | Icono + texto «Comprobante recibido». Nunca «Verificado» ni «Pagado». No implica dinero verificado. |
| X-02 | Indicador de sincronización | Estados local, pendiente, sincronizado y error con reintento. Discreto y no bloqueante. |
| X-03 | Mostrar QR | Negro sobre blanco con zona de silencio en cualquier tema, subida de brillo y acceso en máximo 2 toques. |
| X-04 | Roles de movimiento derivados | Derivados de la duración de 200 ms y la curva `easeInOutCubic` del spec. |
| X-05 | Tema oscuro | Los roles que el spec no define se derivan según PV-02. |
| X-06 | Acentos de contexto | La asignación determinista por dominio se conserva (hash FNV-1a); los 11 pares se eligen entre colores del spec (más `green` y `bronze` oscurecidos) y se validan a AA. |
| X-07 | Iconografía de producto | `AqIcons` usa exclusivamente Phosphor v2.0.8; 37 conceptos semánticos en vectores KMP locales. |

## 4. Adaptaciones móviles

| ID | Adaptación | Justificación |
|---|---|---|
| D-01 | Unidades en `dp`/`sp` | En Compose se transcriben 1:1 a dp. |
| D-02 | Targets táctiles ≥ 48dp | Accesibilidad Android/iOS. `AqTouchTarget` amplía el hit target sin cambiar la caja visual; altura, padding y forma visibles siguen el tamaño del spec. No usar `defaultMinSize(48.dp)` dentro de la superficie visual de un control de menor altura. |
| D-03 | Navegación y gestos de plataforma | El spec no define algunos mecanismos de navegación móvil; se componen con piezas `Aq*` y APIs de plataforma, conservando tokens y apariencia. |
| D-04 | Bottom sheet con arrastre y expansión | Anatomía de `AqBottomSheet` adaptada al back predictivo. |
| D-05 | Inter empaquetado | Averta Std (fuente de Moon) es comercial; la app necesita una familia redistribuible, multiplataforma y consistente. |
| D-06 | Escalado de fuente del sistema hasta 200 % | Requisito de accesibilidad móvil. La capacidad se conserva en producción; la verificación automática cubre 100 %/150 % y el 200 % queda como revisión manual (ADR-0007). |
| D-07 | Roles semánticos derivados | Solo los roles no definidos directamente por el spec se derivan y registran en PV-01…PV-05; nunca se crea una paleta paralela. |
| D-08 | Proporciones internas de composición | Alfas de selección y fracciones de ancho/glifo/desplazamiento no son escalas del spec; se concentran en `AqTokens.kt` y se conservan para no alterar el layout verificado. |
| D-10 | Modelo de sombras de Compose | `Modifier.shadow` no expone `offsetY` ni `spread`; `AqShadow` conserva las capas (blur, offset, spread, alfa) y `Modifier.aqShadow` apila una sombra por capa. |
| D-11 | Contenedores tonales del tema oscuro | Se derivan mezclando el color de cada estado al 16-20 % sobre superficie oscuro, de modo que el bloque tonal se distinga de `surface` y conserve el par de contenido en AA. |
| D-12 | Composición de página | `AqLayout.BetweenOrganisms` (16 dp) y `DockVertical` (12 dp) son tokens de composición de Agenda QR, no medidas de anatomía del spec. Solo se aplican en el nivel de pantalla; no alteran el padding, gap, tamaño, radio o altura interna de componentes. |

## 5. Gobernanza

- Todo cambio visual se implementa en `core/ui`; las pantallas solo componen.
- El gate `verifyAgendaQrArchitecture` falla si aparecen literales visuales fuera de tokens, si un componente usa tokens primitivos o si reaparece una referencia a un sistema de diseño eliminado.
- Las pruebas de componentes y pantallas cubren claro/oscuro y fuente al 100 % y 150 %, contraste AA, tamaño táctil y semántica de accesibilidad. El escalado al 200 % se conserva en producción, pero no tiene verificación automática (ADR-0007).
- Los valores y su procedencia se consolidan en [`03-tokens.md`](03-tokens.md); el catálogo único está en [`04-componentes.md`](04-componentes.md). Los ADR vigentes registran decisiones puntuales, no constituyen especificaciones visuales paralelas.

### Registro de excepciones del gate

Excepciones de implementación vigentes: el gate y esta tabla deben coincidir.
No autorizan valores visuales nuevos: solo permiten invocar la API indicada
en el archivo señalado con valores tomados de tokens semánticos.

| ID | API permitida | Archivo | Motivo |
|---|---|---|---|
| E-01 | `border` | `AqButtons.kt` | Borde de foco y variante contorneada |
| E-08 | `border` | `AqPinEntry.kt` | Borde de tecla del teclado PIN (contraste en tema oscuro) |
| E-12 | `border` | `AqTextInput.kt` | Borde de reposo, foco y error de campo de texto |
| E-13 | `border` | `AqTextArea.kt` | Borde de reposo, foco y error de área de texto |
| E-15 | `border` | `AqAuthCode.kt` | Borde de reposo y error de campos del código de auth |
| E-16 | `border` | `AqAccordion.kt` | Borde de la tarjeta del acordeón |
| E-17 | `border` | `AqChip.kt` | Borde de chips seleccionados/filtro |
| E-18 | `border` | `AqTextInputGroup.kt` | Borde del contenedor de grupo de campos |
| E-19 | `border` | `AqProgressPin.kt` | Borde del clavo de progreso |
| E-23 | `border` | `AqSelect.kt` | Borde de reposo, foco y error del selector |
| E-31 | `border` | `AqTooltip.kt` | Borde `line` de 1 px de la burbuja de tooltip |
| E-32 | `border` | `AgendaQrPatterns.kt` | Borde de 1 dp del contenedor de tarjeta plana (sin sombra) en superficies estáticas |
| E-33 | `border` | `AqDropdown.kt` | Borde de 1 dp `AqColor.Border` en tema oscuro del Dropdown flotante |
| E-34 | `border` | `AqPopover.kt` | Borde de 1 dp `AqColor.Border` en tema oscuro del Popover flotante |
| E-35 | `border` | `AqToast.kt` | Borde de 1 dp `AqColor.Border` en tema oscuro del Toast flotante |
| E-21 | `shadow` | `AqShadowPlatform.ios.kt` | Fallback iOS de `aqShadowPlatform` (sombra por elevación; la geometría exacta solo existe en Android) |
| E-22 | `shadow` | `AqShadowPlatform.wasmJs.kt` | Mismo fallback por elevación en wasmJs (Component Lab, ADR-0049) |

E-06 (elevación de botones) está retirada: los botones son planos y un registro sin uso se detecta como excepción zombie.

### Excepciones de cobertura de conformidad

Las excepciones de cobertura (componentes sin geometría invariante en el spec) viven en el archivo único `spec/excepciones.json` (ámbito `cobertura`). El gate `verifySpecConformanceCoverage` lee ese JSON. Un id listado en el JSON sin componente correspondiente en el registro se detecta como excepción zombie; un componente del registro sin filas ni excepción genera violación.

## 6. Autoridad normativa única

El spec es la única autoridad del Design System: anatomía, variantes, tamaños, color, tipografía, iconografía, radios, squircle, bordes, sombras, opacidades, estados, feedback, movimiento y accesibilidad.

La implementación es Kotlin/Compose en `core/ui`; no se incorpora runtime Flutter ni paquete Moon de ejecución. Los componentes `Aq*` son la API de Agenda QR que implementa el spec. Las pantallas de `feature/*/presentation` componen esa API y no redefinen tokens ni anatomía.

Los patrones de producto que el spec no ofrece como componente se construyen con piezas `Aq*` y mecanismos de plataforma mínimos. No se utilizan componentes Material 2/3 como autoridad visual ni como sustitutos estilísticos. `MaterialTheme` solo puede existir en el adaptador interno de tipos, sin aportar valores visuales.

Fuentes normativas activas:

- Este contrato: reglas y adaptaciones permitidas.
- [Tokens](03-tokens.md): valores exactos y roles semánticos.
- [Catálogo](04-componentes.md): componentes, equivalencias y geometría.
- [Licencias](10-licencias-terceros.md): atribución y distribución.

No existen matrices de auditoría, fichas duplicadas ni documentos históricos como fuentes normativas. La historia de decisiones permanece en Git; cualquier cambio futuro se realiza en estas fuentes activas y en código, pruebas y gates correspondientes.
