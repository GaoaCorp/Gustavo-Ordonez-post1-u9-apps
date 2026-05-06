package com.udes.cartapp.ui.cart

import app.cash.turbine.test
import com.udes.cartapp.domain.model.CartItem
import com.udes.cartapp.domain.repository.CartRepository
import com.udes.cartapp.domain.service.AnalyticsService
import io.mockk.coEvery
import io.mockk.impl.annotations.MockK
import io.mockk.junit5.MockKExtension
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import java.io.IOException

/**
 * Tests del CartViewModel siguiendo el ciclo TDD Red-Green-Refactor.
 *
 * Configuración:
 *  - @ExtendWith(MockKExtension::class) habilita las anotaciones @MockK.
 *  - En @BeforeEach se reemplaza Dispatchers.Main por un
 *    UnconfinedTestDispatcher para que las corutinas se ejecuten de forma
 *    determinista en el mismo hilo del test.
 *  - En @AfterEach se resetea Dispatchers.Main para no contaminar
 *    otros tests.
 *
 * Cobertura:
 *  1. Camino feliz: Success con total correcto (25*2 + 5*1 = 55.0).
 *  2. Error de red: Error cuando el repositorio lanza IOException.
 *  3. Estado intermedio: Loading antes de Success usando Turbine.
 *  4. Función pura: calculateTotal con lista vacía retorna 0.0
 *     (test agregado en el Checkpoint 3).
 */
@OptIn(ExperimentalCoroutinesApi::class)
@ExtendWith(MockKExtension::class)
class CartViewModelTest {

    @MockK lateinit var repository: CartRepository
    @MockK(relaxed = true) lateinit var analyticsService: AnalyticsService

    private lateinit var viewModel: CartViewModel

    // Reemplaza Dispatchers.Main por un TestDispatcher para coroutines.
    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        viewModel = CartViewModel(repository, analyticsService)
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    // -----------------------------------------------------------------
    // Test 1 — RED original — Camino feliz
    // -----------------------------------------------------------------
    @Test
    fun `loadCart emits Success state with items and total`() = runTest {
        val items = listOf(
            CartItem("1", "Libro", 25.0, 2),
            CartItem("2", "Pen",   5.0,  1)
        )
        coEvery { repository.getItems() } returns items

        viewModel.loadCart()

        val state = viewModel.uiState.value as CartUiState.Success
        assertEquals(2, state.items.size)
        assertEquals(55.0, state.total, 0.001) // 25*2 + 5*1
    }

    // -----------------------------------------------------------------
    // Test 2 — RED original — Error de red
    // -----------------------------------------------------------------
    @Test
    fun `loadCart emits Error when repository throws`() = runTest {
        coEvery { repository.getItems() } throws IOException("sin red")

        viewModel.loadCart()

        assertTrue(viewModel.uiState.value is CartUiState.Error)
    }

    // -----------------------------------------------------------------
    // Test 3 — RED original — Secuencia Loading → Success con Turbine
    // -----------------------------------------------------------------
    @Test
    fun `loadCart emits Loading before Success`() = runTest {
        coEvery { repository.getItems() } returns emptyList()

        viewModel.uiState.test {
            viewModel.loadCart()
            assertEquals(CartUiState.Loading, awaitItem())
            assertTrue(awaitItem() is CartUiState.Success)
            cancelAndIgnoreRemainingEvents()
        }
    }

    // -----------------------------------------------------------------
    // Test 4 — Agregado en el Checkpoint 3 (REFACTOR)
    // Verifica calculateTotal como función pura.
    // -----------------------------------------------------------------
    @Test
    fun `calculateTotal with empty list returns zero`() {
        assertEquals(0.0, viewModel.calculateTotal(emptyList()), 0.001)
    }
}
