package com.udes.cartapp.domain.model

/**
 * Representa un item del carrito de compras.
 *
 * Modelo de dominio puro: no tiene anotaciones de Room, Retrofit ni Compose.
 * Esto permite testear la lógica de negocio sin instrumentación.
 *
 * @param id   identificador único del producto
 * @param name nombre comercial del producto
 * @param price precio unitario en moneda local
 * @param qty  cantidad seleccionada por el usuario
 */
data class CartItem(
    val id: String,
    val name: String,
    val price: Double,
    val qty: Int
)
