# Gobernanza del Design System

**Estado:** Normativo — vigente.
**Relacionado:** ADR-0063, contrato normativo (§4).

## Ciclo de vida de componentes

Cada componente público `Aq*` tiene un estado de ciclo de vida que indica su madurez y estabilidad:

| Estado | Descripción | Puede usarse en producción | Puede ser eliminado sin aviso |
|--------|-------------|---------------------------|------------------------------|
| `experimental` | Componente nuevo, API puede cambiar sin aviso | Sí, con advertencia | Sí |
| `estable` | Componente estable, API estable | Sí | No (requiere ADR y período de deprecación) |
| `deprecado` | Componente retirado, se mantiene por retrocompatibilidad | Sí, con advertencia de deprecación | Sí, después de al menos una versión menor |
| `retirado` | Componente eliminado del catálogo | No | Sí (ya no existe) |

### Proceso de deprecación

1. Se declara el componente como `deprecado` en el catálogo (`04-componentes.md`) y en `spec/componentes.json`.
2. Se añade una nota de deprecación en la ficha del componente indicando la versión de deprecación y la versión en que se eliminará.
3. Se debe esperar al menos una versión menor del Design System antes de eliminar el componente.
4. Se elimina el componente del catálogo, de `spec/componentes.json` y del código.
5. Se actualiza el changelog (`CHANGELOG.md`) con el retiro.

### Proceso de adopción

1. Un componente nuevo se declara como `experimental` en el catálogo y en `spec/componentes.json`.
2. Después de al menos una versión menor de uso en producción sin cambios en la API, puede pasar a `estable`.
3. El cambio de `experimental` a `estable` se documenta en el `CHANGELOG.md`.

## Versionado semver de la spec

El Design System utiliza versionado semántico (SemVer) `MAYOR.MENOR.PARCHE`:

| Componente | Cambio que incrementa |
|------------|----------------------|
| `MAYOR` | Cambio incompatible (eliminación de componente, cambio de nombre de token, cambio de geometría que rompa layout) |
| `MENOR` | Nueva funcionalidad retrocompatible (nuevo componente, nuevo token, nuevo rol semántico) |
| `PARCHE` | Corrección de errores sin cambios de API (corrección de valor de token, corrección de geometría menor) |

### Archivo de versión

La versión actual está en `spec/VERSION`. El formato es `MAYOR.MENOR.PARCHE`.

### Changelog

Los cambios entre versiones se documentan en `docs/05-design-system/CHANGELOG.md`. El detalle de cada cambio queda en `git log`.

## Gobernanza de excepciones

Las excepciones de cobertura (`spec/excepciones.json`) y las excepciones de bordes (`00-contrato-normativo-diseno.md`, tabla «Registro de excepciones del gate`) se revisan en cada versión menor. Las excepciones que no tengan componente correspondiente en el catálogo se eliminan automáticamente como excepciones zombie.

## Flujo de cambio

1. Se crea un ADR para el cambio propuesto.
2. Se implementa el cambio en `spec/tokens.json` y/o `spec/componentes.json`.
3. Se actualizan los componentes de `core/ui` y las pruebas correspondientes.
4. Se actualizan las fichas de componente en `04-componentes.md`.
5. Se actualiza `spec/VERSION` según el tipo de cambio.
6. Se añade una entrada en `docs/05-design-system/CHANGELOG.md`.
7. Se ejecutan todos los gates y pruebas para verificar que no hay regresiones.
