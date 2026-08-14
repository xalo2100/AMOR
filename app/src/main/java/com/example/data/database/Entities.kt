package com.example.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val conversationId: String,
    val sender: String, // "USER", "BOT", or "HUMAN"
    val encryptedText: String, // Encrypted payload
    val imageUriOrBase64: String? = null,
    val isMediaLocked: Boolean = false,
    val mediaUnlockCost: Int = 10,
    val isMediaUnlocked: Boolean = false,
    val sellerSharePercent: Int = 70,
    val appCommissionPercent: Int = 30,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "user_profiles")
data class UserProfileEntity(
    @PrimaryKey val id: String = "current_user",
    val email: String,
    val displayName: String,
    val isSubscribed: Boolean = false,
    val subscriptionTier: String = "FREE", // "FREE", "WEEKLY", "MONTHLY", "ANNUAL"
    val subscriptionStatus: String = "NONE", // "ACTIVE", "EXPIRED", "CANCELED", "NONE"
    val subscriptionStartDate: Long = 0L,
    val subscriptionExpiryTimestamp: Long = 0L,
    val subscriptionAutoRenew: Boolean = true,
    val lastPaymentTransactionId: String = "",
    val lastPaymentAmount: Double = 0.0,
    val lastPaymentDate: Long = 0L,
    val vipCredits: Int = 30, // Coins/Credits balance to unlock exclusive media
    val freeMessagesRemaining: Int = 10,
    val currentMoodState: String = "Curioso",
    val appCommissionTotalCredits: Int = 120, // Cumulative App Commission earned (30% cut)
    val sellerEarnedCredits: Int = 280, // Cumulative Creator Earnings earned (70% cut)
    val isCreatorModeEnabled: Boolean = true,
    val instagramHandle: String = "creator.vip.official",
    val tiktokHandle: String = "creator_vip_oficial",
    val onlyfansUrl: String = "onlyfans.com/creator_vip",
    val telegramUrl: String = "t.me/creator_vip_official"
) {
    fun isSubscriptionActive(): Boolean {
        if (email.contains("xalo2100", ignoreCase = true)) return true
        if (!isSubscribed) return false
        if (subscriptionStatus == "EXPIRED") return false
        return subscriptionExpiryTimestamp > System.currentTimeMillis()
    }

    fun getRemainingDays(): Long {
        if (email.contains("xalo2100", ignoreCase = true)) return 999L
        val diff = subscriptionExpiryTimestamp - System.currentTimeMillis()
        if (diff <= 0) return 0L
        return (diff / (1000 * 60 * 60 * 24)).coerceAtLeast(1)
    }

    fun getFormattedExpiry(): String {
        if (email.contains("xalo2100", ignoreCase = true)) return "Acceso Vitalicio (Super Admin)"
        if (subscriptionExpiryTimestamp <= 0L) return "Sin suscripción activa"
        val sdf = java.text.SimpleDateFormat("dd/MM/yyyy HH:mm", java.util.Locale.getDefault())
        return sdf.format(java.util.Date(subscriptionExpiryTimestamp))
    }
}

@Entity(tableName = "persona_customizations")
data class PersonaCustomizationEntity(
    @PrimaryKey val personaId: String,
    val customArchetype: String = "",
    val flirtinessLevel: Float = 0.8f, // 0.0f (Sutil) to 1.0f (Máxima Picardía)
    val creativityTemperature: Float = 0.7f, // 0.0f to 1.0f
    val responseStyle: String = "Corta y dinámica", // "Corta y dinámica", "Profunda y romántica", "Provocativa y sensorial"
    val petName: String = "Mi amor",
    val customSystemInstructions: String = "",
    val photoSharingFrequency: String = "Frecuente 🔥",
    val customAvatarUrl: String = "",
    val customGalleryPhotos: String = "", // Delimited by "||"
    val customGalleryVideos: String = "", // Delimited by "||"
    val unlockCreditCost: Int = 10,
    val isCustomized: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
) {
    fun getEffectiveAvatar(defaultAvatar: String): String {
        return if (customAvatarUrl.isNotBlank()) customAvatarUrl else defaultAvatar
    }

    fun getEffectivePhotos(defaultGallery: List<String>): List<String> {
        if (customGalleryPhotos.isNotBlank()) {
            val list = customGalleryPhotos.split("||").map { it.trim() }.filter { it.isNotEmpty() }
            if (list.isNotEmpty()) return list
        }
        return defaultGallery
    }

    fun getEffectiveVideos(): List<String> {
        if (customGalleryVideos.isNotBlank()) {
            return customGalleryVideos.split("||").map { it.trim() }.filter { it.isNotEmpty() }
        }
        return emptyList()
    }
}

@Entity(tableName = "system_configs")
data class SystemConfigEntity(
    @PrimaryKey val id: String = "global_config",
    val geminiApiKey: String = "",
    val selectedAiModel: String = "gemini-2.5-flash", // "gemini-2.5-flash", "gemini-2.5-pro", "gemini-2.5-flash-lite"
    val apiEndpointUrl: String = "https://generativelanguage.googleapis.com/v1beta",
    val safetyLevel: String = "BLOCK_NONE",
    val defaultTemperature: Float = 0.7f,
    val maxOutputTokens: Int = 1024,
    val superAdminPassword: String = "xalo2026admin",
    val isGoogleAuthEnabled: Boolean = true,
    val isTraditionalAuthEnabled: Boolean = true,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "saved_accounts")
data class SavedAccountEntity(
    @PrimaryKey val email: String,
    val passwordHash: String,
    val displayName: String,
    val authProvider: String = "EMAIL", // "GOOGLE" or "EMAIL"
    val isSuperAdmin: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

