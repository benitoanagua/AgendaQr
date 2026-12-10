# Accesibilidad

**Estado:** Normativo — vigente.

## Contraste

Cada par texto/fondo usado por un componente se prueba a **4,5:1 como mínimo** (3:1 para elementos no textuales). Los pares texto/fondo y control/fondo semánticos se validan en ambos temas (`AqContrastPairsTest`); el build falla si se rompe el contraste AA.

Divisores y bordes decorativos (`line` / `beerus`) se mantienen fieles a la referencia (≈ 1,3:1) y se compensan con espaciado y superficies; son una excepción consciente al umbral 3:1 que solo aplica a bordes no funcionales (ADR-0060). Los bordes funcionales (`functionalBorder`, `inkMuted`) sí exigen ≥ 3:1.

## Área táctil

Todo control interactivo expone un área táctil de **48 dp** (`AqMetrics.ControlMinSize`, D-02, ADR-0063) sin cambiar el alto visual ni el aspecto del componente.

## Foco y semántica

Cada control expone su rol (`Role`) y etiqueta accesible (`contentDescription`). El nodo táctil expone `mergeDescendants = true` con el texto del control. Los iconos decorativos se marcan como no accesibles; los interactivos llevan descripción accesible.

## Escala de fuente

Los componentes escalan con la fuente del sistema hasta el 200 %. La verificación automática cubre 100 % y 150 %; el 200 % se conserva en producción pero requiere revisión manual (ADR-0007).

## Reduced motion

"Reducir movimiento" elimina las transiciones (escala de presión = 1, sin animación). Se respeta `LocalReducedMotion`.

## Movimiento reducido en swipe / pull

La política de movimiento reducido del contrato normativo se aplica a swipe y pull-to-refresh.

## Texto en negrita

AgendaQR respeta el ajuste de texto en negrita del sistema. Cuando el usuario activa texto en negrita en la configuración de accesibilidad del sistema, los componentes que usan `FontWeight.Semibold` o `FontWeight.Bold` mantienen su peso relativo. Los componentes que usan `AqType` roles heredan automáticamente el peso definido en el sistema de diseño.

## Alto contraste del sistema

El sistema respeta los ajustes de alto contraste del sistema operativo. Cuando el usuario activa alto contraste, los colores se adaptan automáticamente a través de `LocalAqColorScheme`. Los colores semánticos (`brandFill`, `textPrimary`, `surface`, etc.) se adaptan automáticamente al tema de alto contraste del sistema.

## Teclado y foco

Todos los controles interactivos (`AqButton`, `AqChip`, `AqSwitch`, `AqCheckbox`, `AqRadio`, `AqTextInput`, `AqTextArea`, `AqSelect`, `AqCombobox`, `AqMenuItem`, etc.) son navegables mediante teclado y responden a la tecla Enter o espacio para activar la acción principal. El orden de foco sigue el orden de composición en el árbol de Compose (orden de declaración).

