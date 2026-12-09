# ADR-0031 — Adopción y retiro de componentes del design system

**Estado:** ACEPTADO

## Contexto

`core/ui` no debe acumular componentes «por si acaso» ni crecer como una biblioteca visual paralela.

## Decisión

1. **Sin uso = adoptar o retirar.** Un componente sin consumo en producción se adopta (si mejora un flujo real o es un primitivo transversal: formulario, accesibilidad, composición interna) o se retira. Los primitivos de soporte se identifican como tales y conservan pruebas y presencia en la galería.
2. **Componentes nuevos.** Deben: vivir en `core/ui` y consumir solo tokens semánticos; respetar anatomía, estados, movimiento y accesibilidad de la spec; añadirse a `04-componentes.md` y a `AqComponentRegistry` (galería y Lab); incluir las pruebas de contrato, geometría, estados y accesibilidad que apliquen; y no introducir valores visuales locales, wrappers `AqMoon*`, componentes Material ni tokens paralelos.
3. **Patrones móviles sin equivalente en la spec** se componen con piezas `Aq*` y la mecánica mínima de Compose o de plataforma; la mecánica nativa no introduce una apariencia alternativa.
4. **Límites.** Un componente visual no añade persistencia, red, permisos, telemetría ni cambios de seguridad; solo invoca contratos e intents existentes.

## Consecuencias

`04-componentes.md` y `AqComponentRegistry` son el inventario de componentes; `verifyComponentRegistry` impide exportar un `Aq*` sin entrada en el registro.
