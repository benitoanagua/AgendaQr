# Principios del Design System

**Estado:** Normativo — vigente.

El Design System de Agenda QR (Aq*) es un sistema propio, spec-first. Moon Design es solo inspiración histórica: se conserva el crédito y la licencia MIT mientras queden valores derivados, pero Moon no es autoridad.

## Identidad propia vigente

La identidad actual del producto (ya existente, no nueva) se basa en:

- **Forma squircle:** esquinas suavizadas (suavizado 0,9) en controles y contenedores; `AqCorner` define radios `interactive*` (controles) y `surface*` (contenedores).
- **Escala de presión 0,96:** `AqButton` aplica el scale pressed de Moon (0,96) al contenido visual; preserva el hit target y lo desactiva con reducción de movimiento.
- **Phosphor Icons:** única familia de iconos de producto (`@phosphor-icons/core` v2.0.8, MIT, ADR-0052); `AqIcons` es la API semántica estable (39 conceptos → 37 glifos).
- **Inter 4.0 (SIL OFL 1.1):** única familia tipográfica; sustitución de Averta Std (comercial) por redistribución y licencia.
- **Contenedores tonales PV-05:** mezcla del color de marca al 8-12 % sobre superficie claro, o al 16-20 % sobre superficie oscuro; cada par contenido/contenedor se prueba a AA.
- **Bordes funcionales PV-03:** los bordes que delimitan contenido o acciones usan `functionalBorder` (≥ 3:1); `border` (beerus/line) queda para divisores y bordes decorativos.
- **Switch rectangular redondeado (ADR-0054):** pista y pulgar usan un rectángulo redondeado con radio = un cuarto del alto (4/6/8 dp), no la cápsula del spec Moon v1.
- **Área táctil 48 dp (D-02, ADR-0063):** todo control con alto visual < 48 dp conserva su alto y amplía el área táctil a 48 dp sin deformar el aspecto.

## Anti-patrones (lo que haría parecer Material y no es parte de la identidad)

La siguiente sección documenta qué **no** es el Design System de Agenda QR, para evitar regresiones:

- **Paletas tonales HCT / `md.sys.*`:** no se usan paletas tonales generadas desde un color semilla (estado layer de Material).
- **State layers / ripples circulares como lenguaje de estado:** el feedback de pulsación es escala (0,96) y opacidad, no una capa de tono circular sobre el componente.
- **FAB como acción primaria:** no existe un botón flotante de acción primaria; la jerarquía de acciones es primaria > secundaria > terciaria > destructiva.
- **Nomenclatura `md-*`:** no se usan nombres de tokens ni clases de Material (`md.sys.color`, `md.sys.elevation`, etc.).
- **Jerarquía tonal de superficies de Material:** no se reproducen los niveles de superficie de Material (surface, surfaceContainer, surfaceDim, etc. con su semántica tonal propia).

Estos anti-patrones son de aplicación repo-wide; `verifyDesignSystemCompliance` prohíbe literales visuales, `MaterialTheme.colorScheme` como autoridad y los APIs de iconos de Material en producción.
