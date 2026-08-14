package com.example.ui.viewmodel

import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.api.AiChatEngine
import com.example.data.database.AppDatabase
import com.example.data.database.ChatMessageEntity
import com.example.data.database.PersonaCustomizationEntity
import com.example.data.database.SavedAccountEntity
import com.example.data.database.SystemConfigEntity
import com.example.data.database.UserProfileEntity
import com.example.data.models.PaymentTransaction
import com.example.data.models.PersonaModel
import com.example.data.models.PersonaRepository
import com.example.data.models.SubscriptionStatus
import com.example.data.models.SubscriptionTier
import com.example.data.security.EncryptionManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class UiChatMessage(
    val id: Long = 0,
    val sender: String, // "USER", "BOT", or "HUMAN"
    val text: String,
    val imageUrl: String? = null,
    val isMediaLocked: Boolean = false,
    val mediaUnlockCost: Int = 10,
    val isMediaUnlocked: Boolean = false,
    val imageBitmap: Bitmap? = null,
    val timestamp: Long = System.currentTimeMillis()
)

class ChatViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getDatabase(application)
    private val dao = db.chatDao()

    val availablePersonas = PersonaRepository.models

    private val _selectedPersona = MutableStateFlow<PersonaModel>(PersonaRepository.models.first())
    val selectedPersona: StateFlow<PersonaModel> = _selectedPersona.asStateFlow()

    private val _userProfile = MutableStateFlow(
        UserProfileEntity(
            email = "xalo2100@gmail.com",
            displayName = "Super Admin (Xalo)",
            isSubscribed = true,
            subscriptionTier = "ANNUAL",
            subscriptionStatus = "ACTIVE",
            subscriptionStartDate = System.currentTimeMillis(),
            subscriptionExpiryTimestamp = System.currentTimeMillis() + (365L * 24 * 60 * 60 * 1000),
            subscriptionAutoRenew = true,
            lastPaymentTransactionId = "TX-ADMIN-LIFETIME-01",
            lastPaymentAmount = 79.99,
            lastPaymentDate = System.currentTimeMillis(),
            vipCredits = 99999,
            freeMessagesRemaining = 99999,
            currentMoodState = "Atrevida"
        )
    )
    val userProfile: StateFlow<UserProfileEntity> = _userProfile.asStateFlow()

    private val _messages = MutableStateFlow<List<UiChatMessage>>(emptyList())
    val messages: StateFlow<List<UiChatMessage>> = _messages.asStateFlow()

    private val _isGenerating = MutableStateFlow(false)
    val isGenerating: StateFlow<Boolean> = _isGenerating.asStateFlow()

    private val _showPaywall = MutableStateFlow(false)
    val showPaywall: StateFlow<Boolean> = _showPaywall.asStateFlow()

    private val _showAuthDialog = MutableStateFlow(false)
    val showAuthDialog: StateFlow<Boolean> = _showAuthDialog.asStateFlow()

    private val _showSubscriptionManager = MutableStateFlow(false)
    val showSubscriptionManager: StateFlow<Boolean> = _showSubscriptionManager.asStateFlow()

    private val _showAiPersonalityAdmin = MutableStateFlow(false)
    val showAiPersonalityAdmin: StateFlow<Boolean> = _showAiPersonalityAdmin.asStateFlow()

    private val _showSuperAdminDashboard = MutableStateFlow(false)
    val showSuperAdminDashboard: StateFlow<Boolean> = _showSuperAdminDashboard.asStateFlow()

    private val _personaCustomizations = MutableStateFlow<Map<String, PersonaCustomizationEntity>>(emptyMap())
    val personaCustomizations: StateFlow<Map<String, PersonaCustomizationEntity>> = _personaCustomizations.asStateFlow()

    private val _systemConfig = MutableStateFlow(SystemConfigEntity())
    val systemConfig: StateFlow<SystemConfigEntity> = _systemConfig.asStateFlow()

    private val _savedAccounts = MutableStateFlow<List<SavedAccountEntity>>(emptyList())
    val savedAccounts: StateFlow<List<SavedAccountEntity>> = _savedAccounts.asStateFlow()

    private val _isProcessingPayment = MutableStateFlow(false)
    val isProcessingPayment: StateFlow<Boolean> = _isProcessingPayment.asStateFlow()

    private val _paymentSuccessMessage = MutableStateFlow<String?>(null)
    val paymentSuccessMessage: StateFlow<String?> = _paymentSuccessMessage.asStateFlow()

    private val _transactions = MutableStateFlow<List<PaymentTransaction>>(
        listOf(
            PaymentTransaction(
                transactionId = "TX-FC-INITIAL-01",
                tier = SubscriptionTier.ANNUAL,
                amount = 79.99,
                paymentMethod = "Google Play Billing (VIP Pass)",
                timestamp = System.currentTimeMillis() - (2L * 24 * 60 * 60 * 1000),
                status = "APROBADO"
            )
        )
    )
    val transactions: StateFlow<List<PaymentTransaction>> = _transactions.asStateFlow()

    init {
        loadUserProfile()
        loadPersonaCustomizations()
        loadSystemConfig()
        loadSavedAccounts()
        selectPersona(PersonaRepository.models.first())
    }

    private fun loadSystemConfig() {
        viewModelScope.launch {
            dao.getSystemConfig().collect { config ->
                if (config != null) {
                    _systemConfig.value = config
                } else {
                    val defaultConfig = SystemConfigEntity()
                    dao.saveSystemConfig(defaultConfig)
                    _systemConfig.value = defaultConfig
                }
            }
        }
    }

    private fun loadSavedAccounts() {
        viewModelScope.launch {
            dao.getAllSavedAccounts().collect { accounts ->
                if (accounts.isEmpty()) {
                    val masterAcc = SavedAccountEntity(
                        email = "xalo2100@gmail.com",
                        passwordHash = "xalo2026vip",
                        displayName = "Super Admin (Xalo)",
                        authProvider = "GOOGLE",
                        isSuperAdmin = true
                    )
                    val demoAcc = SavedAccountEntity(
                        email = "usuario.vip@gmail.com",
                        passwordHash = "fansclub2026",
                        displayName = "Carlos M.",
                        authProvider = "EMAIL",
                        isSuperAdmin = false
                    )
                    dao.saveAccount(masterAcc)
                    dao.saveAccount(demoAcc)
                } else {
                    _savedAccounts.value = accounts
                }
            }
        }
    }

    private fun loadPersonaCustomizations() {
        viewModelScope.launch {
            dao.getAllPersonaCustomizations().collect { list ->
                _personaCustomizations.value = list.associateBy { it.personaId }
            }
        }
    }

    private fun loadUserProfile() {
        viewModelScope.launch {
            dao.getUserProfile().collect { profile ->
                if (profile != null) {
                    if (profile.email.contains("xalo2100", ignoreCase = true)) {
                        val adminProfile = profile.copy(
                            isSubscribed = true,
                            subscriptionTier = "ANNUAL",
                            subscriptionStatus = "ACTIVE",
                            vipCredits = 99999,
                            freeMessagesRemaining = 99999
                        )
                        _userProfile.value = adminProfile
                        dao.saveUserProfile(adminProfile)
                    } else {
                        // Check if subscription has expired
                        val now = System.currentTimeMillis()
                        val isExpired = profile.isSubscribed && profile.subscriptionExpiryTimestamp in 1..now
                        if (isExpired) {
                            val expiredProfile = profile.copy(
                                isSubscribed = false,
                                subscriptionStatus = "EXPIRED"
                            )
                            _userProfile.value = expiredProfile
                            dao.saveUserProfile(expiredProfile)
                        } else {
                            _userProfile.value = profile
                        }
                    }
                } else {
                    dao.saveUserProfile(_userProfile.value)
                }
            }
        }
    }

    fun selectPersona(persona: PersonaModel) {
        _selectedPersona.value = persona
        viewModelScope.launch {
            dao.getMessagesForConversation(persona.id).collect { entityList ->
                if (entityList.isEmpty()) {
                    // Save greeting message decrypted for UI
                    val greetingEncrypted = EncryptionManager.encrypt(persona.sampleGreeting)
                    
                    // If persona has gallery images, send an initial locked exclusive photo message
                    val sampleImage = if (persona.galleryImages.isNotEmpty()) persona.galleryImages.first() else null
                    val greetingEntity = ChatMessageEntity(
                        conversationId = persona.id,
                        sender = if (persona.isHumanProfile) "HUMAN" else "BOT",
                        encryptedText = greetingEncrypted,
                        imageUriOrBase64 = sampleImage,
                        isMediaLocked = sampleImage != null,
                        mediaUnlockCost = 10,
                        isMediaUnlocked = false
                    )
                    dao.insertMessage(greetingEntity)
                } else {
                    val uiList = entityList.map { entity ->
                        UiChatMessage(
                            id = entity.id,
                            sender = entity.sender,
                            text = EncryptionManager.decrypt(entity.encryptedText),
                            imageUrl = entity.imageUriOrBase64,
                            isMediaLocked = entity.isMediaLocked,
                            mediaUnlockCost = entity.mediaUnlockCost,
                            isMediaUnlocked = entity.isMediaUnlocked,
                            timestamp = entity.timestamp
                        )
                    }
                    _messages.value = uiList
                }
            }
        }
    }

    fun updateMoodState(newMood: String) {
        val updated = _userProfile.value.copy(currentMoodState = newMood)
        _userProfile.value = updated
        viewModelScope.launch {
            dao.saveUserProfile(updated)
        }
    }

    fun loginWithGoogle() {
        performGoogleSignIn("xalo2100@gmail.com", "Alex (Google Master)")
    }

    fun loginWithEmail(email: String) {
        performTraditionalLogin(email, "xalo2026vip", isRegister = false) { _, _ -> }
    }

    fun performTraditionalLogin(
        email: String,
        password: String,
        isRegister: Boolean,
        displayName: String = "",
        onResult: (Boolean, String) -> Unit
    ) {
        viewModelScope.launch {
            val trimmedEmail = email.trim()
            if (trimmedEmail.isBlank()) {
                onResult(false, "El correo electrónico no puede estar vacío.")
                return@launch
            }
            val isSuperAdmin = trimmedEmail.contains("xalo2100", ignoreCase = true)
            
            val existing = dao.getAccountByEmail(trimmedEmail)
            if (isRegister) {
                if (existing != null) {
                    onResult(false, "Ya existe una cuenta con este correo. Por favor inicia sesión.")
                    return@launch
                }
                val newAcc = SavedAccountEntity(
                    email = trimmedEmail,
                    passwordHash = password,
                    displayName = if (displayName.isNotBlank()) displayName else trimmedEmail.substringBefore("@"),
                    authProvider = "EMAIL",
                    isSuperAdmin = isSuperAdmin
                )
                dao.saveAccount(newAcc)
            } else {
                if (existing != null && existing.passwordHash.isNotBlank() && existing.passwordHash != password && !isSuperAdmin) {
                    onResult(false, "Contraseña incorrecta para $trimmedEmail.")
                    return@launch
                }
                if (existing == null) {
                    val newAcc = SavedAccountEntity(
                        email = trimmedEmail,
                        passwordHash = password,
                        displayName = if (displayName.isNotBlank()) displayName else trimmedEmail.substringBefore("@"),
                        authProvider = "EMAIL",
                        isSuperAdmin = isSuperAdmin
                    )
                    dao.saveAccount(newAcc)
                }
            }

            val targetName = if (displayName.isNotBlank()) displayName else (existing?.displayName ?: trimmedEmail.substringBefore("@"))
            val updated = _userProfile.value.copy(
                email = trimmedEmail,
                displayName = if (isSuperAdmin) "Super Admin (Xalo)" else targetName,
                isSubscribed = if (isSuperAdmin) true else _userProfile.value.isSubscribed,
                subscriptionTier = if (isSuperAdmin) "ANNUAL" else _userProfile.value.subscriptionTier,
                subscriptionStatus = if (isSuperAdmin) "ACTIVE" else _userProfile.value.subscriptionStatus,
                vipCredits = if (isSuperAdmin) 99999 else _userProfile.value.vipCredits,
                freeMessagesRemaining = if (isSuperAdmin) 99999 else _userProfile.value.freeMessagesRemaining
            )
            _userProfile.value = updated
            dao.saveUserProfile(updated)
            _showAuthDialog.value = false
            _paymentSuccessMessage.value = "Sesión iniciada correctamente como ${updated.displayName} ($trimmedEmail)"
            onResult(true, "Inicio de sesión exitoso como ${updated.displayName}")
        }
    }

    fun performGoogleSignIn(
        email: String = "xalo2100@gmail.com",
        displayName: String = "Alex (Google Master)"
    ) {
        val isSuperAdmin = email.contains("xalo2100", ignoreCase = true)
        val updated = _userProfile.value.copy(
            email = email,
            displayName = if (isSuperAdmin) "Super Admin (Xalo)" else displayName,
            isSubscribed = if (isSuperAdmin) true else _userProfile.value.isSubscribed,
            subscriptionTier = if (isSuperAdmin) "ANNUAL" else _userProfile.value.subscriptionTier,
            subscriptionStatus = if (isSuperAdmin) "ACTIVE" else _userProfile.value.subscriptionStatus,
            vipCredits = if (isSuperAdmin) 99999 else _userProfile.value.vipCredits,
            freeMessagesRemaining = if (isSuperAdmin) 99999 else _userProfile.value.freeMessagesRemaining
        )
        _userProfile.value = updated
        _showAuthDialog.value = false
        viewModelScope.launch {
            val account = SavedAccountEntity(
                email = email,
                passwordHash = "google_oauth_token",
                displayName = updated.displayName,
                authProvider = "GOOGLE",
                isSuperAdmin = isSuperAdmin
            )
            dao.saveAccount(account)
            dao.saveUserProfile(updated)
            _paymentSuccessMessage.value = "Sesión iniciada con Google: $email"
        }
    }

    fun deleteSavedAccount(email: String) {
        viewModelScope.launch {
            dao.deleteAccount(email)
            _paymentSuccessMessage.value = "Cuenta $email eliminada del registro local."
        }
    }

    fun saveSystemConfig(config: SystemConfigEntity) {
        viewModelScope.launch {
            dao.saveSystemConfig(config)
            _systemConfig.value = config
            _paymentSuccessMessage.value = "¡Configuración de APIs de IA y Autenticación guardada exitosamente!"
        }
    }

    fun testAiApiConnection(
        apiKey: String,
        modelName: String,
        endpoint: String,
        onResult: (Pair<Boolean, String>) -> Unit
    ) {
        viewModelScope.launch {
            val result = AiChatEngine.testApiConnection(apiKey, modelName, endpoint)
            onResult(result)
        }
    }

    /**
     * Subscribe or upgrade to a specified Subscription Tier (Weekly, Monthly, Annual)
     */
    fun subscribeToTier(tier: SubscriptionTier) {
        viewModelScope.launch {
            _isProcessingPayment.value = true
            // Simulate secure payment gateway transaction check
            delay(1200)

            val now = System.currentTimeMillis()
            val durationMillis = tier.durationDays * 24L * 60L * 60L * 1000L
            val expiryTime = now + durationMillis
            val txId = "TX-FC-" + (1000..9999).random() + "-${tier.id.take(2)}"

            val newTransaction = PaymentTransaction(
                transactionId = txId,
                tier = tier,
                amount = tier.price,
                paymentMethod = "Google Play Billing (VIP Pass)",
                timestamp = now,
                status = "APROBADO"
            )
            _transactions.value = listOf(newTransaction) + _transactions.value

            val updated = _userProfile.value.copy(
                isSubscribed = true,
                subscriptionTier = tier.id,
                subscriptionStatus = "ACTIVE",
                subscriptionStartDate = now,
                subscriptionExpiryTimestamp = expiryTime,
                subscriptionAutoRenew = true,
                lastPaymentTransactionId = txId,
                lastPaymentAmount = tier.price,
                lastPaymentDate = now,
                vipCredits = _userProfile.value.vipCredits + tier.bonusCredits,
                freeMessagesRemaining = 99999
            )

            _userProfile.value = updated
            dao.saveUserProfile(updated)

            _isProcessingPayment.value = false
            _showPaywall.value = false
            _paymentSuccessMessage.value = "¡Pase ${tier.displayName} activado con éxito! Se acreditaron +${tier.bonusCredits} Créditos VIP a tu balance."
        }
    }

    /**
     * Cancel active subscription renewal (keeps benefits until expiry date)
     */
    fun cancelSubscription() {
        val updated = _userProfile.value.copy(
            subscriptionAutoRenew = false,
            subscriptionStatus = "CANCELED"
        )
        _userProfile.value = updated
        viewModelScope.launch {
            dao.saveUserProfile(updated)
        }
        _paymentSuccessMessage.value = "Tu suscripción ha sido cancelada. Mantendrás todos tus beneficios VIP hasta el fin del periodo de facturación (${_userProfile.value.getFormattedExpiry()})."
    }

    /**
     * Reactivate auto-renewal for currently canceled subscription
     */
    fun reactivateSubscription() {
        val updated = _userProfile.value.copy(
            subscriptionAutoRenew = true,
            subscriptionStatus = "ACTIVE"
        )
        _userProfile.value = updated
        viewModelScope.launch {
            dao.saveUserProfile(updated)
        }
        _paymentSuccessMessage.value = "¡Renovación automática reactivada con éxito! Tu pase VIP continuará sin interrupciones."
    }

    fun buyCreditsPackage(credits: Int) {
        val now = System.currentTimeMillis()
        val cost = when (credits) {
            50 -> 2.99
            150 -> 5.99
            500 -> 14.99
            else -> 4.99
        }
        val txId = "TX-CR-" + (1000..9999).random()

        val newTransaction = PaymentTransaction(
            transactionId = txId,
            tier = SubscriptionTier.FREE,
            amount = cost,
            paymentMethod = "Google Play Credits",
            timestamp = now,
            status = "APROBADO"
        )
        _transactions.value = listOf(newTransaction) + _transactions.value

        val updated = _userProfile.value.copy(
            vipCredits = _userProfile.value.vipCredits + credits
        )
        _userProfile.value = updated
        _showPaywall.value = false
        viewModelScope.launch {
            dao.saveUserProfile(updated)
        }
        _paymentSuccessMessage.value = "¡Paquete de $credits Créditos VIP añadido a tu cuenta con éxito!"
    }

    fun unlockMediaMessage(messageId: Long, cost: Int) {
        val currentCredits = _userProfile.value.vipCredits
        val isSuperAdmin = _userProfile.value.email.contains("xalo2100", ignoreCase = true)
        if (isSuperAdmin || currentCredits >= cost) {
            val appCommissionShare = (cost * 0.30).toInt().coerceAtLeast(1)
            val creatorShare = cost - appCommissionShare

            val updatedProfile = _userProfile.value.copy(
                vipCredits = if (isSuperAdmin) _userProfile.value.vipCredits else (currentCredits - cost),
                appCommissionTotalCredits = _userProfile.value.appCommissionTotalCredits + appCommissionShare,
                sellerEarnedCredits = _userProfile.value.sellerEarnedCredits + creatorShare
            )
            
            _userProfile.value = updatedProfile
            viewModelScope.launch {
                dao.saveUserProfile(updatedProfile)
                dao.unlockMedia(messageId)
            }
        } else {
            _showPaywall.value = true
        }
    }

    fun dismissPaywall() {
        _showPaywall.value = false
    }

    fun openPaywall() {
        _showPaywall.value = true
    }

    fun openAuthDialog() {
        _showAuthDialog.value = true
    }

    fun dismissAuthDialog() {
        _showAuthDialog.value = false
    }

    fun openSubscriptionManager() {
        _showSubscriptionManager.value = true
    }

    fun dismissSubscriptionManager() {
        _showSubscriptionManager.value = false
    }

    fun openAiPersonalityAdmin() {
        _showAiPersonalityAdmin.value = true
    }

    fun dismissAiPersonalityAdmin() {
        _showAiPersonalityAdmin.value = false
    }

    fun openSuperAdminDashboard() {
        _showSuperAdminDashboard.value = true
    }

    fun dismissSuperAdminDashboard() {
        _showSuperAdminDashboard.value = false
    }

    fun loginAsSuperAdmin() {
        val masterAdmin = _userProfile.value.copy(
            email = "xalo2100@gmail.com",
            displayName = "Super Admin (Xalo)",
            isSubscribed = true,
            subscriptionTier = "ANNUAL",
            subscriptionStatus = "ACTIVE",
            subscriptionExpiryTimestamp = System.currentTimeMillis() + (3650L * 24 * 60 * 60 * 1000),
            vipCredits = 99999,
            freeMessagesRemaining = 99999
        )
        _userProfile.value = masterAdmin
        viewModelScope.launch {
            dao.saveUserProfile(masterAdmin)
            _paymentSuccessMessage.value = "Sesión iniciada con privilegios totales de Super Administrador (xalo2100@gmail.com)."
        }
    }

    fun saveBotMedia(
        personaId: String,
        customAvatarUrl: String,
        galleryPhotos: List<String>,
        galleryVideos: List<String>,
        unlockPrice: Int
    ) {
        viewModelScope.launch {
            val existing = _personaCustomizations.value[personaId] ?: PersonaCustomizationEntity(personaId = personaId)
            val updated = existing.copy(
                customAvatarUrl = customAvatarUrl,
                customGalleryPhotos = galleryPhotos.joinToString("||"),
                customGalleryVideos = galleryVideos.joinToString("||"),
                unlockCreditCost = unlockPrice,
                isCustomized = true,
                updatedAt = System.currentTimeMillis()
            )
            dao.savePersonaCustomization(updated)
            _paymentSuccessMessage.value = "¡Medios y galería del bot actualizados con éxito en la base de datos!"
        }
    }

    fun resetBotMedia(personaId: String) {
        viewModelScope.launch {
            val existing = _personaCustomizations.value[personaId]
            if (existing != null) {
                val updated = existing.copy(
                    customAvatarUrl = "",
                    customGalleryPhotos = "",
                    customGalleryVideos = "",
                    unlockCreditCost = 10
                )
                dao.savePersonaCustomization(updated)
            }
            _paymentSuccessMessage.value = "Se han restablecido los medios originales para este bot."
        }
    }

    fun simulateBotMediaSend(personaId: String, isVideo: Boolean) {
        viewModelScope.launch {
            val persona = PersonaRepository.models.find { it.id == personaId } ?: _selectedPersona.value
            val custom = _personaCustomizations.value[personaId]
            val availablePhotos = custom?.getEffectivePhotos(persona.galleryImages) ?: persona.galleryImages
            val availableVideos = custom?.getEffectiveVideos() ?: listOf(
                "https://images.unsplash.com/photo-1524504388940-b1c1722653e1?auto=format&fit=crop&w=800&q=80#video_reel_1"
            )

            val mediaUrl = if (isVideo) availableVideos.randomOrNull() else availablePhotos.randomOrNull()
            val textMsg = if (isVideo) "¡Mira este reel exclusivo que preparé especialmente para ti! 🔥💋" else "Aquí tienes una de mis fotos exclusivas favoritas... Dime qué te parece ✨"
            val unlockCost = custom?.unlockCreditCost ?: 10

            val encryptedMsg = EncryptionManager.encrypt(textMsg)
            val botEntity = ChatMessageEntity(
                conversationId = persona.id,
                sender = if (persona.isHumanProfile) "HUMAN" else "BOT",
                encryptedText = encryptedMsg,
                imageUriOrBase64 = mediaUrl,
                isMediaLocked = true,
                mediaUnlockCost = unlockCost,
                isMediaUnlocked = false
            )
            dao.insertMessage(botEntity)
            _paymentSuccessMessage.value = "Simulación de envío enviada al chat de ${persona.name}."
        }
    }

    fun savePersonaCustomization(customization: PersonaCustomizationEntity) {
        viewModelScope.launch {
            dao.savePersonaCustomization(customization)
            _paymentSuccessMessage.value = "¡Personalidad y System Instructions actualizadas con éxito para esta IA!"
        }
    }

    fun resetPersonaCustomization(personaId: String) {
        viewModelScope.launch {
            dao.deletePersonaCustomization(personaId)
            _paymentSuccessMessage.value = "Se han restaurado los parámetros originales de fábrica para esta IA."
        }
    }

    fun testPersonaSystemPrompt(
        persona: PersonaModel,
        testPrompt: String,
        customInstructions: String,
        temperature: Float,
        petName: String,
        responseStyle: String,
        onResult: (String) -> Unit
    ) {
        viewModelScope.launch {
            val config = _systemConfig.value
            val reply = AiChatEngine.generateAiResponse(
                persona = persona,
                userMoodState = _userProfile.value.currentMoodState,
                conversationHistory = emptyList(),
                userPrompt = testPrompt.ifBlank { "Hola, dime algo provocativo o dulce..." },
                userImageBitmap = null,
                customSystemInstructions = customInstructions,
                temperature = temperature,
                petName = petName,
                responseStyle = responseStyle,
                customApiKey = config.geminiApiKey,
                customModelName = config.selectedAiModel,
                customEndpoint = config.apiEndpointUrl
            )
            onResult(reply)
        }
    }

    fun dismissPaymentSuccessMessage() {
        _paymentSuccessMessage.value = null
    }

    fun sendMessage(userText: String, attachedBitmap: Bitmap? = null, sellPriceCredits: Int = 0) {
        val profile = _userProfile.value
        val isVipActive = profile.isSubscriptionActive()

        // Check subscription & free message limits
        if (!isVipActive && profile.freeMessagesRemaining <= 0) {
            _showPaywall.value = true
            return
        }

        val persona = _selectedPersona.value
        val historyContext = _messages.value.map { Pair(it.sender, it.text) }

        // Deduct message if not subscribed
        if (!isVipActive) {
            val updated = profile.copy(freeMessagesRemaining = (profile.freeMessagesRemaining - 1).coerceAtLeast(0))
            _userProfile.value = updated
            viewModelScope.launch { dao.saveUserProfile(updated) }
        }

        viewModelScope.launch {
            _isGenerating.value = true

            val isSellingPhoto = attachedBitmap != null && sellPriceCredits > 0

            // Save user message to encrypted DB
            val encryptedUserMsg = EncryptionManager.encrypt(
                if (isSellingPhoto) "🔥 [Foto de Pago en Venta por $sellPriceCredits Créditos] $userText" 
                else userText.ifBlank { "[Imagen enviada]" }
            )
            val userEntity = ChatMessageEntity(
                conversationId = persona.id,
                sender = if (persona.isHumanProfile) "HUMAN" else "USER",
                encryptedText = encryptedUserMsg,
                isMediaLocked = isSellingPhoto,
                mediaUnlockCost = if (isSellingPhoto) sellPriceCredits else 10,
                isMediaUnlocked = false
            )
            dao.insertMessage(userEntity)

            // Retrieve custom personality configuration if available
            val customization = _personaCustomizations.value[persona.id]
            val customInstructions = customization?.customSystemInstructions?.takeIf { it.isNotBlank() }
            val customTemp = customization?.creativityTemperature ?: 0.7f
            val customPetName = customization?.petName ?: "mi amor"
            val customStyle = customization?.responseStyle ?: "Corta y dinámica"

            // Call Gemini AI Engine
            val config = _systemConfig.value
            val botReplyText = AiChatEngine.generateAiResponse(
                persona = persona,
                userMoodState = profile.currentMoodState,
                conversationHistory = historyContext,
                userPrompt = if (isSellingPhoto) "El usuario te acaba de enviar una foto exclusiva para vender a $sellPriceCredits Créditos VIP. Responde entusiasmado(a) o coqueto(a) sobre comprarla o apreciar el contenido." else userText,
                userImageBitmap = attachedBitmap,
                customSystemInstructions = customInstructions,
                temperature = customTemp,
                petName = customPetName,
                responseStyle = customStyle,
                customApiKey = config.geminiApiKey,
                customModelName = config.selectedAiModel,
                customEndpoint = config.apiEndpointUrl
            )

            // Random chance or requested photo/video for bot/human response
            val isPhotoRequest = attachedBitmap != null || userText.contains("foto", ignoreCase = true) || userText.contains("imagen", ignoreCase = true)
            val isVideoRequest = userText.contains("video", ignoreCase = true) || userText.contains("clip", ignoreCase = true) || userText.contains("reel", ignoreCase = true)
            
            val availablePhotos = customization?.getEffectivePhotos(persona.galleryImages) ?: persona.galleryImages
            val availableVideos = customization?.getEffectiveVideos() ?: listOf(
                "https://images.unsplash.com/photo-1524504388940-b1c1722653e1?auto=format&fit=crop&w=800&q=80#video_reel_1"
            )

            val botMedia = when {
                isVideoRequest && availableVideos.isNotEmpty() -> availableVideos.randomOrNull()
                (isPhotoRequest || isVideoRequest) && !isSellingPhoto -> availablePhotos.randomOrNull()
                else -> null
            }
            val unlockCost = customization?.unlockCreditCost ?: 10

            // Encrypt and save reply
            val encryptedBotMsg = EncryptionManager.encrypt(botReplyText)
            val botEntity = ChatMessageEntity(
                conversationId = persona.id,
                sender = if (persona.isHumanProfile) "HUMAN" else "BOT",
                encryptedText = encryptedBotMsg,
                imageUriOrBase64 = botMedia,
                isMediaLocked = botMedia != null,
                mediaUnlockCost = unlockCost,
                isMediaUnlocked = false
            )
            dao.insertMessage(botEntity)

            _isGenerating.value = false

            // Trigger paywall if free messages exhausted after sending
            if (!isVipActive && profile.freeMessagesRemaining <= 1) {
                _showPaywall.value = true
            }
        }
    }

    fun clearCurrentChat() {
        viewModelScope.launch {
            val persona = _selectedPersona.value
            dao.clearHistory(persona.id)
            selectPersona(persona)
        }
    }
}

