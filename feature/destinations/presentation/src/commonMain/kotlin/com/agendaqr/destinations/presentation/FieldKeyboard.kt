package com.agendaqr.destinations.presentation

import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType

/*
 * Comportamiento de teclado propio de una app móvil: tipo de teclado,
 * mayúsculas, acción del botón de IME (Siguiente / Hecho / Buscar) y
 * encadenado de foco. No es un wrapper del TextField de Fluent: solo
 * produce los `KeyboardOptions` / `KeyboardActions` que el componente oficial
 * ya acepta. Los campos de una línea deben llevar además `singleLine = true`.
 */

private fun options(
    capitalization: KeyboardCapitalization,
    keyboardType: KeyboardType = KeyboardType.Text,
    last: Boolean,
): KeyboardOptions = KeyboardOptions(
    capitalization = capitalization,
    keyboardType = keyboardType,
    imeAction = if (last) ImeAction.Done else ImeAction.Next,
)

/** Nombres propios (destino, persona, categoría): cada palabra en mayúscula. */
internal fun nameKeyboard(last: Boolean = false): KeyboardOptions =
    options(KeyboardCapitalization.Words, last = last)

/** Texto libre de una línea (concepto, nota corta): mayúscula al inicio de frase. */
internal fun textKeyboard(last: Boolean = false): KeyboardOptions =
    options(KeyboardCapitalization.Sentences, last = last)

/** Códigos cortos (moneda ISO): todo en mayúsculas. */
internal fun codeKeyboard(last: Boolean = false): KeyboardOptions =
    options(KeyboardCapitalization.Characters, last = last)

/** Importes: teclado numérico decimal sin mayúsculas. */
internal fun amountKeyboard(last: Boolean = false): KeyboardOptions =
    options(KeyboardCapitalization.None, KeyboardType.Decimal, last = last)

/** Búsqueda: acción «Buscar» del teclado y sin mayúscula automática. */
internal fun searchKeyboard(): KeyboardOptions = KeyboardOptions(
    capitalization = KeyboardCapitalization.None,
    keyboardType = KeyboardType.Text,
    imeAction = ImeAction.Search,
)

/**
 * Acciones del IME: «Siguiente» mueve el foco al campo de abajo; «Hecho» y
 * «Buscar» cierran el teclado (la búsqueda ya se filtra mientras se escribe).
 */
@Composable
internal fun fieldKeyboardActions(): KeyboardActions {
    val focus = LocalFocusManager.current
    return KeyboardActions(
        onNext = { focus.moveFocus(FocusDirection.Down) },
        onDone = { focus.clearFocus() },
        onSearch = { focus.clearFocus() },
    )
}
