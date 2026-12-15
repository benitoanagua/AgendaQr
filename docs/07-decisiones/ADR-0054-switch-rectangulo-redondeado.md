# ADR-0054 — Switch con geometría de rectángulo redondeado

**Estado:** ACEPTADO — 2026-11-27
**Relacionado:** ADR-0051, ADR-0053, ADR-0055, ADR-0063.
**Supersede:** la geometría de pista y pulgar de ADR-0051 (cápsula del spec original).

## Contexto

`AqSwitch` se dibujaba como cápsula (radio = mitad del alto) en ambos temas. El diseño de producto lo quiere como un rectángulo horizontal de esquinas redondeadas, no como una píldora.

## Decisión

- Pista y pulgar usan `AqSquircleShape` con radio igual a **un cuarto del alto visual**: 4 / 6 / 8 dp para los tamaños x2s / xs / sm (alto 16 / 24 / 32 dp). La cápsula queda descartada.
- El pulgar pasa de disco a **cuadrado redondeado** con el mismo radio que la pista, de modo que su esquina casa con el contorno interior y no cierra el conjunto en cápsula.
- Los radios son tokens propios (`AqLayout.SwitchCornerRadiusX2s/Xs/Sm`): la proporción «alto/4» no coincide con la escala `AqCorner.Interactive*` (solo `Sm` = 8 dp coincide).
- Una única instancia de forma alimenta `background`, `clip` del contenido de la pista y `aqShadow` del pulgar, así relleno, recorte y sombra comparten geometría en las tres plataformas.
- Colores y estados: ADR-0055. Área táctil ≥ 48 dp y semántica (`Role.Switch`, `selected`, nombre accesible) no cambian.

## Desviación del spec

`spec/componentes.json` conserva el radio de cápsula; `SpecConformanceTest` registra `radius` como **desviación documentada** de `AqSwitch` (mismo mecanismo que las excepciones E-nn). Ancho, alto, padding y gap se siguen verificando contra el spec. La geometría real la cubre `AqSwitchRenderTest` (píxeles en las cuatro combinaciones tema × estado).

## Consecuencias

Todo consumidor de `AqSwitch` recibe la geometría sin overrides (ADR-0053). `04-componentes.md` documenta la geometría implementada.
