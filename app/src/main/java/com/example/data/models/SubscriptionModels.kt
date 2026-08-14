package com.example.data.models

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class SubscriptionTier(
    val id: String,
    val displayName: String,
    val price: Double,
    val priceLabel: String,
    val billingCycle: String,
    val durationDays: Int,
    val bonusCredits: Int,
    val badge: String,
    val isPopular: Boolean = false,
    val perks: List<String>
) {
    FREE(
        id = "FREE",
        displayName = "Prueba Gratis",
        price = 0.0,
        priceLabel = "Gratis",
        billingCycle = "Sin costo",
        durationDays = 0,
        bonusCredits = 0,
        badge = "Básico",
        perks = listOf(
            "10 mensajes de chat gratuitos",
            "Acceso básico a perfiles de IA",
            "Historial cifrado local"
        )
    ),
    WEEKLY(
        id = "WEEKLY",
        displayName = "Pase Semanal VIP",
        price = 4.99,
        priceLabel = "$4.99 / semana",
        billingCycle = "Facturación semanal (7 días)",
        durationDays = 7,
        bonusCredits = 25,
        badge = "FLEXIBLE",
        isPopular = false,
        perks = listOf(
            "Mensajes ilimitados sin esperas",
            "+25 Créditos VIP de bienvenida cada semana",
            "Chat 1-a-1 sin restricciones de IA y Creadores",
            "Desbloqueo de fotos en alta definición",
            "Cancelación flexible en cualquier momento"
        )
    ),
    MONTHLY(
        id = "MONTHLY",
        displayName = "Pase Mensual VIP",
        price = 14.99,
        priceLabel = "$14.99 / mes",
        billingCycle = "Facturación mensual (30 días)",
        durationDays = 30,
        bonusCredits = 120,
        badge = "MÁS POPULAR",
        isPopular = true,
        perks = listOf(
            "Mensajes ilimitados con todas las modelos",
            "+120 Créditos VIP gratis al mes",
            "3 fotos exclusivas de bienvenida",
            "Respuestas ultra rápidas con Gemini AI",
            "Acceso completo a chat con Creadores Humanos PRO",
            "Soporte prioritario 24/7"
        )
    ),
    ANNUAL(
        id = "ANNUAL",
        displayName = "Pase Anual VIP Legendario",
        price = 79.99,
        priceLabel = "$79.99 / año",
        billingCycle = "Facturación anual (365 días)",
        durationDays = 365,
        bonusCredits = 600,
        badge = "AHORRA 55%",
        isPopular = false,
        perks = listOf(
            "Acceso VIP ilimitado por 1 año completo",
            "+600 Créditos VIP cargados a tu cuenta",
            "Descuento exclusivo del 55% en comparación mensual",
            "Desbloqueo prioritario de todas las galerías secretas",
            "Insignia Dorada de Fan VIP en tu perfil",
            "Todas las actualizaciones y nuevas modelos incluidas"
        )
    );

    companion object {
        fun fromId(id: String?): SubscriptionTier {
            return entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: FREE
        }
    }
}

enum class SubscriptionStatus(val label: String) {
    ACTIVE("Activa"),
    EXPIRED("Expirada"),
    CANCELED("Cancelada (Activa hasta el vencimiento)"),
    NONE("Sin Suscripción")
}

data class PaymentTransaction(
    val transactionId: String,
    val tier: SubscriptionTier,
    val amount: Double,
    val paymentMethod: String = "Google Play Billing",
    val timestamp: Long = System.currentTimeMillis(),
    val status: String = "APROBADO"
) {
    fun getFormattedDate(): String {
        val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        return sdf.format(Date(timestamp))
    }
}
