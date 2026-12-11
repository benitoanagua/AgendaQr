# Agenda QR — Documentación

Índice de la documentación. Cada sección tiene una única fuente de verdad.

## Núcleo

| Documento | Contenido |
|---|---|
| [`PRODUCT.md`](PRODUCT.md) | Producto, alcance, límites, requisitos, dominio y exclusiones de V1 |
| [`ARCHITECTURE.md`](ARCHITECTURE.md) | Módulos, fuentes de verdad, local-first, identidad local, Supabase, sync y hosts |
| [`QUALITY.md`](QUALITY.md) | Estrategia de pruebas, suite de estados/eventos, puertas y validación |
| [`STATE.md`](STATE.md) | Estado actual de implementación, NO VERIFICADO, límites y bloqueos |
| [`OPERATIONS.md`](OPERATIONS.md) | Build y pruebas, firma/distribución Android, checklist runtime iOS |

## UX

| Documento | Contenido |
|---|---|
| [`04-ux/01-flujos-confirmados.md`](04-ux/01-flujos-confirmados.md) | Flujos confirmados |
| [`04-ux/02-especificacion-ux-ui-v1.md`](04-ux/02-especificacion-ux-ui-v1.md) | Especificación UX/UI V1 (composición visual; contrato funcional congelado) |
| [`04-ux/03-contrato-interaccion-pantallas.md`](04-ux/03-contrato-interaccion-pantallas.md) | Contrato de interacción por pantalla (generado; verificado por `verifyScreenContract`) |
| [`04-ux/04-capacidades-y-comportamientos.md`](04-ux/04-capacidades-y-comportamientos.md) | Capacidades y comportamientos |
| [`04-ux/05-guia-de-voz.md`](04-ux/05-guia-de-voz.md) | Guía de voz (tuteo) |

## Sistema de diseño

| Documento | Autoridad |
|---|---|
| [`05-design-system/README.md`](05-design-system/README.md) | Entrada única: principios, precedencia, gobernanza y validación |
| [`05-design-system/00-contrato-normativo-diseno.md`](05-design-system/00-contrato-normativo-diseno.md) | Contrato normativo: reglas obligatorias, gobernanza y excepciones del gate |
| [`05-design-system/01-principios.md`](05-design-system/01-principios.md) | Identidad, principios y anti-patrones (no es Material) |
| [`05-design-system/02-fundamentos.md`](05-design-system/02-fundamentos.md) | Color, tipografía, forma/squircle, elevación, movimiento, layout, estados, iconografía, adaptación a tamaños de ventana |
| [`05-design-system/03-tokens.md`](05-design-system/03-tokens.md) | Tablas legibles de tokens; espeja spec/tokens.json |
| [`05-design-system/04-componentes.md`](05-design-system/04-componentes.md) | Catálogo Aq*: inventario, medidas por tamaño, reglas de ancho/altura/área táctil |
| [`05-design-system/05-patrones.md`](05-design-system/05-patrones.md) | Composiciones de producto (nav, búsqueda, empty state, swipe, refresh, formularios, acciones, selección, alertas) |
| [`05-design-system/06-accesibilidad.md`](05-design-system/06-accesibilidad.md) | Contraste AA, foco, área táctil 48 dp, escala de fuente 200 %, reduced motion, semántica |
| [`05-design-system/07-iconografia.md`](05-design-system/07-iconografia.md) | Mapa semántico de los conceptos AqIcons hacia Phosphor (ADR-0052) |
| [`05-design-system/08-component-lab.md`](05-design-system/08-component-lab.md) | Component Lab web (wasmJs): ejecución y registro de componentes |
| [`05-design-system/09-verificacion.md`](05-design-system/09-verificacion.md) | Qué gates/pruebas verifican la spec y cómo se ejecutan |
| [`05-design-system/10-licencias-terceros.md`](05-design-system/10-licencias-terceros.md) | Licencias, atribución y distribución de recursos |
| [`05-design-system/11-layout-responsive.md`](05-design-system/11-layout-responsive.md) | Contratos de layout y adaptación por plataforma (clases de ventana, márgenes, ancho máximo de contenido) |
| [`05-design-system/12-gobernanza.md`](05-design-system/12-gobernanza.md) | Ciclo de vida de componentes, versionado semver de la spec, gobernanza de excepciones y flujo de cambio |

## Decisiones

| Documento | Contenido |
|---|---|
| [`07-decisiones/01-decisiones-aprobadas.md`](07-decisiones/01-decisiones-aprobadas.md) | Decisiones aprobadas D-01…D-20 |
| [`07-decisiones/ADR-0003-creacion-de-contextos.md`](07-decisiones/ADR-0003-creacion-de-contextos.md) | Creación de contextos |
| [`07-decisiones/ADR-0004-requeue-dead-letter.md`](07-decisiones/ADR-0004-requeue-dead-letter.md) | Recuperación de mutaciones en cuarentena (`DEAD_LETTER`); propuesta |
| [`07-decisiones/ADR-0006-politica-orientacion.md`](07-decisiones/ADR-0006-politica-orientacion.md) | Política de orientación |
| [`07-decisiones/ADR-0007-capturas-de-referencia.md`](07-decisiones/ADR-0007-capturas-de-referencia.md) | Verificación de layout sin capturas versionadas |
| [`07-decisiones/ADR-0008-guia-de-voz.md`](07-decisiones/ADR-0008-guia-de-voz.md) | Guía de voz |
| [`07-decisiones/ADR-0009-privacidad-en-pantalla.md`](07-decisiones/ADR-0009-privacidad-en-pantalla.md) | Privacidad en pantalla (propuesto) |
| [`07-decisiones/ADR-0010-uiautomator-en-instrumentados.md`](07-decisiones/ADR-0010-uiautomator-en-instrumentados.md) | UiAutomator en instrumentados |
| [`07-decisiones/ADR-0016-identidad-local-sin-cuenta.md`](07-decisiones/ADR-0016-identidad-local-sin-cuenta.md) | Identidad local sin cuenta, PIN, namespace por perfil y migración |
| [`07-decisiones/ADR-0018-correcciones-ux-captura-rapida.md`](07-decisiones/ADR-0018-correcciones-ux-captura-rapida.md) | Correcciones UX de captura rápida (enmienda ADR-0016) |
| [`07-decisiones/ADR-0019-enmienda-v1-9-inicio-vacio.md`](07-decisiones/ADR-0019-enmienda-v1-9-inicio-vacio.md) | Inicio vacío y separadores oscuros (V1.9) |
| [`07-decisiones/ADR-0031-adopcion-primitivos-componentes-sin-uso.md`](07-decisiones/ADR-0031-adopcion-primitivos-componentes-sin-uso.md) | Adopción y retiro de componentes del design system |
| [`07-decisiones/ADR-0033-limites-de-campo-y-contador.md`](07-decisiones/ADR-0033-limites-de-campo-y-contador.md) | Límites de campo y contador de caracteres |
| [`07-decisiones/ADR-0034-seleccion-multiple-por-lote.md`](07-decisiones/ADR-0034-seleccion-multiple-por-lote.md) | Selección múltiple por lote y confirmación destructiva |
| [`07-decisiones/ADR-0035-insignia-navegacion-badge.md`](07-decisiones/ADR-0035-insignia-navegacion-badge.md) | Insignia de navegación (comprobantes sin asociar) |
| [`07-decisiones/ADR-0036-descarte-teclado-propio-importe.md`](07-decisiones/ADR-0036-descarte-teclado-propio-importe.md) | Descarte del teclado propio para el importe |
| [`07-decisiones/ADR-0037-capacidad-share-extension.md`](07-decisiones/ADR-0037-capacidad-share-extension.md) | Capacidad de plataforma para Share Extension |
| [`07-decisiones/ADR-0043-escala-espaciado-y-gate-de-geometria.md`](07-decisiones/ADR-0043-escala-espaciado-y-gate-de-geometria.md) | Geometría del spec y contrato de layout |
| [`07-decisiones/ADR-0045-bandeja-sin-asociar-vacio-y-seleccion.md`](07-decisiones/ADR-0045-bandeja-sin-asociar-vacio-y-seleccion.md) | Bandeja sin asociar: vacío y pulsación larga |
| [`07-decisiones/ADR-0049-component-lab-web-wasm.md`](07-decisiones/ADR-0049-component-lab-web-wasm.md) | Component Lab web (wasmJs) y `AqComponentRegistry` |
| [`07-decisiones/ADR-0051-switch-sin-halo-e-iconos-phosphor.md`](07-decisiones/ADR-0051-switch-sin-halo-e-iconos-phosphor.md) | Switch sin halo; Check/X Phosphor por defecto |
| [`07-decisiones/ADR-0052-phosphor-catalogo-unico-de-iconos.md`](07-decisiones/ADR-0052-phosphor-catalogo-unico-de-iconos.md) | Phosphor como catálogo único de iconos |
| [`07-decisiones/ADR-0053-configuracion-unica-componentes-lab-produccion.md`](07-decisiones/ADR-0053-configuracion-unica-componentes-lab-produccion.md) | Una configuración de componentes para Lab, galería y producción |
| [`07-decisiones/ADR-0054-switch-rectangulo-redondeado.md`](07-decisiones/ADR-0054-switch-rectangulo-redondeado.md) | `AqSwitch` rectangular redondeado (radio = alto/4) |
| [`07-decisiones/ADR-0055-switch-colores-segun-spec.md`](07-decisiones/ADR-0055-switch-colores-segun-spec.md) | Colores de `AqSwitch` según el spec y desviación de contraste |
| [`07-decisiones/ADR-0056-patron-seleccion-por-lote-inicio.md`](07-decisiones/ADR-0056-patron-seleccion-por-lote-inicio.md) | Selección por lote en Inicio |
| [`07-decisiones/ADR-0057-orden-formulario-destino.md`](07-decisiones/ADR-0057-orden-formulario-destino.md) | Orden del formulario de destino y foco al primer error |
| [`07-decisiones/ADR-0058-pull-to-refresh-inicio.md`](07-decisiones/ADR-0058-pull-to-refresh-inicio.md) | Pull-to-refresh en Inicio recarga datos locales |
| [`07-decisiones/ADR-0060-contraste-y-divisores.md`](07-decisiones/ADR-0060-contraste-y-divisores.md) | Contraste de texto y divisores |
| [`07-decisiones/ADR-0062-sombra-plana-ui-kit.md`](07-decisiones/ADR-0062-sombra-plana-ui-kit.md) | Sombras del UI kit: corrección, estilo plano y borde oscuro en flotantes |
| [`07-decisiones/ADR-0063-diseno-sistema-spec-first.md`](07-decisiones/ADR-0063-diseno-sistema-spec-first.md) | Design System spec-first; Moon como inspiración histórica |
| [`07-decisiones/ADR-0064-bordes-funcionales-controles.md`](07-decisiones/ADR-0064-bordes-funcionales-controles.md) | Bordes funcionales (≥ 3:1) en controles de entrada y acción |
| [`07-decisiones/ADR-0065-chip-48dp-touch-target.md`](07-decisiones/ADR-0065-chip-48dp-touch-target.md) | ADR: Área táctil de 48 dp en `AqChip` |
| [`07-decisiones/ADR-0066-layout-responsivo.md`](07-decisiones/ADR-0066-layout-responsivo.md) | ADR: Layout responsive con clases de ventana |
| [`07-decisiones/ADR-0067-movimiento-roles.md`](07-decisiones/ADR-0067-movimiento-roles.md) | ADR: Roles de movimiento: entrada y salida |
| [`07-decisiones/ADR-0068-operaciones-superficie-editorial.md`](07-decisiones/ADR-0068-operaciones-superficie-editorial.md) | ADR: Operaciones como superficie raíz editorial con agrupación por fecha |
| [`07-decisiones/ADR-0069-purga-supabase-modo-offline.md`](07-decisiones/ADR-0069-purga-supabase-modo-offline.md) | ADR: Purga de Supabase, sincronización y cuenta; modo offline |
| [`07-decisiones/ADR-0070-superficie-unificada-aqsurface.md`](07-decisiones/ADR-0070-superficie-unificada-aqsurface.md) | ADR: Superficie unificada AqSurface para evitar halos en esquinas squircle |

## Cómo se mantiene

- Una sola fuente por tema: producto, arquitectura, calidad, estado y operaciones
  viven en los cinco documentos núcleo; los ADR registran decisiones puntuales.
- `verifyDocs` (dentro de `verifyAgendaQrArchitecture`) verifica enlaces vivos,
  alcanzabilidad de todo `.md` desde este índice y ausencia de marcadores
  transitorios.
- No se documentan aquí resultados de pruebas ad-hoc ni hashes de artefactos: el
  estado verificable vive en `STATE.md` y la historia de cambios en `git log`.
