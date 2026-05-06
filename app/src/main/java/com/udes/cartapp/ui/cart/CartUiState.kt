package com.udes.cartapp.ui.cart

import com.udes.cartapp.domain.model.CartItem

/**
 * Estados posibles de la pantalla de carrito.
 *
 * Se modela como `sealed class` para que el compilador exija un
 * `when` exhaustivo en la UI. Eso garantiza que cuando se agregue
 * un nuevo estado en el futuro, todas las pantallas que consuman
 * el flujo deban actualizarse.
 *
 *   Loading -> mostrar spinner
 *   Success -> renderizar la lista y el total
 *   Error   -> mostrar mensaje + botón Reintentar
 */
sealed class CartUiState {

    /** Estado inicial mientras se cargan datos. */
    data object Loading : CartUiState()

    /** Datos disponibles: lista de items y total calculado. */
    data class Success(
        val items: List<CartItem>,
        val total: Double
    ) : CartUiState()

    /** Falla la operación: contiene el mensaje a mostrar al usuario. */
    data class Error(val message: String) : CartUiState()
}
