package com.udes.cartapp.domain.service

/**
 * Servicio de analítica para registrar eventos del carrito.
 *
 * Se modela como interfaz para poder mockearlo en los tests.
 * En producción se inyectará una implementación basada en Firebase
 * Analytics, Amplitude o el proveedor que use la app.
 */
interface AnalyticsService {
    fun trackEvent(name: String, properties: Map<String, Any> = emptyMap())
}
