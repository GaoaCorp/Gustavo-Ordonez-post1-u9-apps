package com.udes.cartapp.domain.repository

import com.udes.cartapp.domain.model.CartItem

/**
 * Contrato de acceso a los datos del carrito.
 *
 * Definido como interfaz para que el ViewModel dependa de la abstracción
 * y no de una implementación concreta. En tests se reemplaza por un
 * mock de MockK, lo que aísla al ViewModel de la red, base de datos
 * o cualquier otra fuente de datos real.
 *
 * Todas las funciones son `suspend` porque el acceso a datos en
 * Android debe hacerse fuera del hilo principal.
 */
interface CartRepository {
    suspend fun getItems(): List<CartItem>
    suspend fun addItem(item: CartItem): Boolean
    suspend fun removeItem(id: String): Boolean
}
