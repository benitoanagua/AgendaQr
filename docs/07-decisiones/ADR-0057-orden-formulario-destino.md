# ADR-0057 — Orden del formulario de destino

**Estado:** ACEPTADO — 2026-12-08
**Relacionado:** ADR-0033, ADR-0056, ADR-0063.

## Contexto

En `DestinationEditorScreen` el QR —dato obligatorio y central— iba al final del formulario, y el editor no llevaba el foco al primer error ni mostraba el error junto al campo.

## Decisión

Orden del formulario (editor y creación):

| # | Campo | Componente | Validación |
|---|---|---|---|
| 1 | QR | `QrImportControls` + `AqQrPreview` | Obligatorio; error inline junto al preview |
| 2 | Nombre | `AqTextInput` | Obligatorio |
| 3 | Categoría | `AqTextInput` | Opcional; `FieldLimits.Categoria` |
| 4 | Contexto | `AqMenuItem` (picker) | Opcional |
| 5 | Nota | `AqTextArea` | Opcional; `FieldLimits.Nota` |
| 6 | Favorito | `AqSwitch(labelFirst = true)` | Booleano |

Se usa `rememberAqFormFocus` y, al guardar, `focusFirstError(errores)` lleva el foco al primer campo con error, que se muestra junto al campo y se anuncia de forma accesible.

## Consecuencias

El QR se captura al abrir el editor y el formulario cumple ADR-0033, como `OperationEditorScreen`. «Guardar» sigue siendo la única acción primaria fija al pie (`DestinationEditorContractTest`).
