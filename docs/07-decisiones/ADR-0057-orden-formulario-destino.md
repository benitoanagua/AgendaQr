# ADR-0057 — Orden del formulario de destino (editor y creación)

**Estado:** ACEPTADO — 2026-12-08  
**Relacionado:** ADR-0063 (Design System spec-first como autoridad visual), ADR-0056 (selección por lote Inicio), ADR-0033 (límites de campo).

## 1. Contexto

En `DestinationEditorScreen` el campo QR —dato obligatorio y central de un destino— iba al final del formulario, después de nombre, categoría, nota, favorito y contexto. Eso fuerza al usuario a recorrer todo el formulario antes de alcanzar el dato principal (D7). Además, el editor no usaba `rememberAqFormFocus` ni anunciaba errores junto al campo (D6).

## 2. Decisión

El formulario del destino se reordena según ADR-0057, poniendo el dato central primero:

| Posición | Campo | Componente | Validación |
| --- | --- | --- | --- |
| 1 | QR | `QrImportControls` + `AqQrPreview` | Obligatorio; error inline junto al preview |
| 2 | Nombre | `AqTextInput` | Obligatorio (`El nombre es obligatorio`) |
| 3 | Categoría | `AqTextInput` | Opcional, límite `FieldLimits.Categoria` |
| 4 | Contexto | `AqMenuItem` (picker) | Opcional |
| 5 | Nota | `AqTextArea` | Opcional, límite `FieldLimits.Nota` |
| 6 | Favorito | `AqSwitch(labelFirst = true)` | Booleano |

Se añade `rememberAqFormFocus("nombre", "categoria", "contexto", "nota", "favorito")` y, al guardar, `formFocus.focusFirstError(errores)` para llevar el foco al primer campo con error, con el error visible junto al campo (no solo un `Caption` al final) y anuncio accesible.

## 3. Consecuencias

- El QR se edita/captura al abrir el editor, coherente con su papel de identidad del destino.
- `DestinationEditorScreen` ahora cumple G1/ADR-0033 (foco al primer error, error visible junto al campo) al igual que `OperationEditorScreen`.
- `DestinationEditorContractTest` sigue validando que "Guardar" es la única acción primaria fija al pie.

## 4. ADR nuevos necesarios (este cambio)

- ADR-0058: pull-to-refresh dispara recarga/sincronización.
