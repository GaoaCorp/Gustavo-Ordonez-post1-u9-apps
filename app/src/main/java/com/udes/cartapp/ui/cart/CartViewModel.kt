package com.udes.cartapp.ui.cart

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.udes.cartapp.domain.model.CartItem
import com.udes.cartapp.domain.repository.CartRepository
import com.udes.cartapp.domain.service.AnalyticsService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.IOException

/**
 * ViewModel del carrito de compras.
 *
 * Diseñado siguiendo el ciclo Red-Green-Refactor de TDD:
 *  - RED: se escribieron primero 3 tests (Success, Error, Loading→Success)
 *         que fallaban por inexistencia de esta clase.
 *  - GREEN: se implementó el mínimo código necesario para hacerlos pasar.
 *  - REFACTOR (esta versión): se extrae el cálculo del total a una función
 *    pura `calculateTotal`, se diferencia IOException de errores genéricos
 *    con `errorMessage`, y se documenta la invariante del estado Loading.
 *
 * Invariante: cada llamada a [loadCart] emite primero `Loading` y luego
 * un estado terminal (`Success` o `Error`), nunca dos terminales seguidos.
 */
class CartViewModel(
    private val repository: CartRepository,
    private val analytics: AnalyticsService
) : ViewModel() {

    private val _uiState =
        MutableStateFlow<CartUiState>(CartUiState.Loading)

    /** Estado observable expuesto a la UI (read-only). */
    val uiState: StateFlow<CartUiState> = _uiState.asStateFlow()

    /**
     * Carga los items del carrito.
     *
     * Emite `Loading` de forma síncrona y luego, en una corutina,
     * intenta obtener los items del repositorio. El resultado se
     * mapea a `Success` (con total calculado) o a `Error` (con un
     * mensaje localizado según el tipo de excepción).
     */
    fun loadCart() {
        viewModelScope.launch {
            _uiState.value = CartUiState.Loading
            _uiState.value = runCatching { repository.getItems() }
                .map { items -> CartUiState.Success(items, calculateTotal(items)) }
                .getOrElse { e -> CartUiState.Error(errorMessage(e)) }
        }
    }

    /**
     * Función pura: dado un listado de items, calcula el total.
     * Es `internal` para poder ser invocada directamente desde los tests
     * sin tener que pasar por el flujo del ViewModel.
     */
    internal fun calculateTotal(items: List<CartItem>): Double =
        items.sumOf { it.price * it.qty }

    /**
     * Traduce una excepción en un mensaje legible para el usuario final.
     * Diferencia errores de red de errores genéricos para mejorar la UX.
     */
    private fun errorMessage(e: Throwable): String = when (e) {
        is IOException -> "Sin conexión. Verificar red."
        else           -> e.message ?: "Error inesperado"
    }
}
