package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.database.PersonaCustomizationEntity
import com.example.data.models.SubscriptionTier
import com.example.ui.components.*
import com.example.ui.theme.SleekAmber
import com.example.ui.theme.SleekBackground
import com.example.ui.theme.SleekHeader
import com.example.ui.theme.SleekRose
import com.example.ui.viewmodel.ChatViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainChatScreen(
    viewModel: ChatViewModel,
    modifier: Modifier = Modifier
) {
    val selectedPersona by viewModel.selectedPersona.collectAsState()
    val messages by viewModel.messages.collectAsState()
    val isGenerating by viewModel.isGenerating.collectAsState()
    val userProfile by viewModel.userProfile.collectAsState()
    val showPaywall by viewModel.showPaywall.collectAsState()
    val showAuthDialog by viewModel.showAuthDialog.collectAsState()
    val showSubscriptionManager by viewModel.showSubscriptionManager.collectAsState()
    val showAiPersonalityAdmin by viewModel.showAiPersonalityAdmin.collectAsState()
    val showSuperAdminDashboard by viewModel.showSuperAdminDashboard.collectAsState()
    val personaCustomizations by viewModel.personaCustomizations.collectAsState()
    val systemConfig by viewModel.systemConfig.collectAsState()
    val savedAccounts by viewModel.savedAccounts.collectAsState()
    val isProcessingPayment by viewModel.isProcessingPayment.collectAsState()
    val paymentSuccessMessage by viewModel.paymentSuccessMessage.collectAsState()
    val transactions by viewModel.transactions.collectAsState()

    val listState = rememberLazyListState()
    val snackbarHostState = remember { SnackbarHostState() }

    // Auto-scroll to bottom on new messages
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    // Show snackbar feedback when payment or subscription updates occur
    LaunchedEffect(paymentSuccessMessage) {
        paymentSuccessMessage?.let { msg ->
            snackbarHostState.showSnackbar(
                message = msg,
                duration = SnackbarDuration.Short
            )
            viewModel.dismissPaymentSuccessMessage()
        }
    }

    Scaffold(
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = SleekRose,
                    contentColor = Color.White,
                    shape = RoundedCornerShape(12.dp)
                )
            }
        },
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable {
                            if (userProfile.isSubscriptionActive()) {
                                viewModel.openSubscriptionManager()
                            } else {
                                viewModel.openPaywall()
                            }
                        }
                    ) {
                        val activeAvatar = personaCustomizations[selectedPersona.id]?.getEffectiveAvatar(selectedPersona.avatarUrl) ?: selectedPersona.avatarUrl
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                        ) {
                            AsyncImage(
                                model = activeAvatar,
                                contentDescription = selectedPersona.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = selectedPersona.name.uppercase(),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    letterSpacing = 0.5.sp,
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Surface(
                                    color = SleekRose.copy(alpha = 0.2f),
                                    shape = RoundedCornerShape(4.dp)
                                ) {
                                    Text(
                                        text = "PRO",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = SleekRose,
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(
                                text = "Status: ${selectedPersona.archetype}",
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                                color = Color(0xFF94A3B8)
                            )
                        }
                    }
                },
                actions = {
                    // Credits balance badge
                    AssistChip(
                        onClick = { viewModel.openPaywall() },
                        label = {
                            Text(
                                text = "${userProfile.vipCredits} Cr.",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = SleekAmber
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                tint = SleekAmber,
                                modifier = Modifier.size(14.dp)
                            )
                        },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = Color.White.copy(alpha = 0.08f)
                        ),
                        modifier = Modifier
                            .padding(end = 4.dp)
                            .testTag("credits_chip")
                    )

                    // Subscription badge status (Weekly, Monthly, Annual or remaining messages)
                    val tierEnum = SubscriptionTier.fromId(userProfile.subscriptionTier)
                    val isVipActive = userProfile.isSubscriptionActive()
                    val subscriptionLabel = if (isVipActive) {
                        when (tierEnum) {
                            SubscriptionTier.WEEKLY -> "Semanal VIP"
                            SubscriptionTier.MONTHLY -> "Mensual VIP"
                            SubscriptionTier.ANNUAL -> "Anual VIP"
                            else -> "PRO VIP"
                        }
                    } else {
                        "${userProfile.freeMessagesRemaining} msgs"
                    }

                    AssistChip(
                        onClick = {
                            if (isVipActive) {
                                viewModel.openSubscriptionManager()
                            } else {
                                viewModel.openPaywall()
                            }
                        },
                        label = {
                            Text(
                                text = subscriptionLabel,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = if (isVipActive) Icons.Default.WorkspacePremium else Icons.Default.Lock,
                                contentDescription = null,
                                tint = if (isVipActive) SleekAmber else SleekRose,
                                modifier = Modifier.size(12.dp)
                            )
                        },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = if (isVipActive) SleekRose else Color.White.copy(alpha = 0.08f)
                        ),
                        modifier = Modifier
                            .padding(end = 4.dp)
                            .testTag("subscription_chip")
                    )

                    // Super Admin Media & Bot Dashboard (xalo2100@gmail.com)
                    IconButton(
                        onClick = { viewModel.openSuperAdminDashboard() },
                        modifier = Modifier.testTag("super_admin_dashboard_btn")
                    ) {
                        BadgedBox(
                            badge = {
                                Box(
                                    modifier = Modifier
                                        .size(6.5.dp)
                                        .clip(CircleShape)
                                        .background(SleekAmber)
                                )
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.AdminPanelSettings,
                                contentDescription = "Super Admin Media Dashboard",
                                tint = SleekAmber
                            )
                        }
                    }

                    // AI Personality Admin Button (VIP Protection)
                    IconButton(
                        onClick = { viewModel.openAiPersonalityAdmin() },
                        modifier = Modifier.testTag("ai_personality_admin_btn")
                    ) {
                        BadgedBox(
                            badge = {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(if (userProfile.isSubscriptionActive()) SleekAmber else SleekRose)
                                )
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Tune,
                                contentDescription = "Personalizar IA VIP",
                                tint = if (userProfile.isSubscriptionActive()) SleekAmber else Color(0xFF94A3B8)
                            )
                        }
                    }

                    IconButton(
                        onClick = { viewModel.openAuthDialog() },
                        modifier = Modifier.testTag("auth_account_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccountCircle,
                            contentDescription = "Cuenta",
                            tint = Color(0xFF94A3B8)
                        )
                    }

                    IconButton(
                        onClick = { viewModel.clearCurrentChat() },
                        modifier = Modifier.testTag("clear_chat_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteSweep,
                            contentDescription = "Borrar Chat",
                            tint = Color(0xFF94A3B8)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = SleekHeader
                )
            )
        },
        bottomBar = {
            MessageInputField(
                onSendMessage = { text, bitmap, price ->
                    viewModel.sendMessage(text, bitmap, price)
                },
                isGenerating = isGenerating
            )
        },
        containerColor = SleekBackground,
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Model Selector Header
            PersonaSelectorHeader(
                personas = viewModel.availablePersonas,
                selectedPersona = selectedPersona,
                onSelectPersona = { persona ->
                    viewModel.selectPersona(persona)
                },
                customizations = personaCustomizations
            )

            // Dynamic User Mood Selector Bar
            MoodSelectorBar(
                currentMood = userProfile.currentMoodState,
                onMoodSelected = { newMood ->
                    viewModel.updateMoodState(newMood)
                }
            )

            HorizontalDivider(color = Color.White.copy(alpha = 0.05f))

            // E2EE Encryption & VIP Custom Personality Banner
            val currentCustomization = personaCustomizations[selectedPersona.id]
            val isCurrentCustomized = currentCustomization?.isCustomized == true

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp, horizontal = 16.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = Color.White.copy(alpha = 0.05f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = null,
                            tint = SleekRose,
                            modifier = Modifier.size(11.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "E2EE Encriptado",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = Color(0xFF94A3B8)
                        )
                    }
                }

                if (isCurrentCustomized) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        color = SleekAmber.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.clickable { viewModel.openAiPersonalityAdmin() }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Tune,
                                contentDescription = null,
                                tint = SleekAmber,
                                modifier = Modifier.size(11.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "System Prompt VIP Activo",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                                color = SleekAmber
                            )
                        }
                    }
                }
            }

            // Message List
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(messages, key = { it.id }) { msg ->
                    MessageBubble(
                        message = msg,
                        onUnlockMedia = { msgId, cost ->
                            viewModel.unlockMediaMessage(msgId, cost)
                        }
                    )
                }
            }
        }
    }

    // Super Admin Media & Bot Dashboard (Master Control for xalo2100@gmail.com)
    if (showSuperAdminDashboard) {
        SuperAdminDashboardDialog(
            userProfile = userProfile,
            currentPersona = selectedPersona,
            customizations = personaCustomizations,
            systemConfig = systemConfig,
            savedAccounts = savedAccounts,
            onDismiss = { viewModel.dismissSuperAdminDashboard() },
            onLoginAsSuperAdmin = { viewModel.loginAsSuperAdmin() },
            onSaveBotMedia = { personaId, avatarUrl, photos, videos, unlockPrice ->
                viewModel.saveBotMedia(personaId, avatarUrl, photos, videos, unlockPrice)
            },
            onResetBotMedia = { personaId ->
                viewModel.resetBotMedia(personaId)
            },
            onSimulateMediaSend = { personaId, isVideo ->
                viewModel.simulateBotMediaSend(personaId, isVideo)
            },
            onSaveSystemConfig = { config ->
                viewModel.saveSystemConfig(config)
            },
            onTestApiConnection = { apiKey, model, endpoint, onResult ->
                viewModel.testAiApiConnection(apiKey, model, endpoint, onResult)
            },
            onPerformTraditionalLogin = { email, password, isRegister, displayName, onResult ->
                viewModel.performTraditionalLogin(email, password, isRegister, displayName, onResult)
            },
            onPerformGoogleSignIn = { email, displayName ->
                viewModel.performGoogleSignIn(email, displayName)
            },
            onDeleteAccount = { email ->
                viewModel.deleteSavedAccount(email)
            }
        )
    }

    // AI Personality Admin Dialog Trigger (Protected Screen)
    if (showAiPersonalityAdmin) {
        AiPersonalityAdminDialog(
            userProfile = userProfile,
            currentPersona = selectedPersona,
            customizations = personaCustomizations,
            onDismiss = { viewModel.dismissAiPersonalityAdmin() },
            onOpenPaywall = { viewModel.openPaywall() },
            onSaveCustomization = { customization -> viewModel.savePersonaCustomization(customization) },
            onResetCustomization = { personaId -> viewModel.resetPersonaCustomization(personaId) },
            onTestPrompt = { persona, testPrompt, customInstructions, temperature, petName, responseStyle, onResult ->
                viewModel.testPersonaSystemPrompt(
                    persona = persona,
                    testPrompt = testPrompt,
                    customInstructions = customInstructions,
                    temperature = temperature,
                    petName = petName,
                    responseStyle = responseStyle,
                    onResult = onResult
                )
            }
        )
    }

    // Paywall Dialog Trigger
    if (showPaywall) {
        PaywallDialog(
            isProcessing = isProcessingPayment,
            onDismiss = { viewModel.dismissPaywall() },
            onSubscribeTier = { tier -> viewModel.subscribeToTier(tier) },
            onBuyCredits = { credits -> viewModel.buyCreditsPackage(credits) },
            onLoginClick = {
                viewModel.dismissPaywall()
                viewModel.openAuthDialog()
            }
        )
    }

    // Subscription Management Dialog Trigger
    if (showSubscriptionManager) {
        SubscriptionManagementDialog(
            userProfile = userProfile,
            transactions = transactions,
            onDismiss = { viewModel.dismissSubscriptionManager() },
            onOpenPaywallChangePlan = {
                viewModel.dismissSubscriptionManager()
                viewModel.openPaywall()
            },
            onCancelSubscription = { viewModel.cancelSubscription() },
            onReactivateSubscription = { viewModel.reactivateSubscription() },
            onSubscribeTier = { tier -> viewModel.subscribeToTier(tier) }
        )
    }

    // Auth Dialog Trigger
    if (showAuthDialog) {
        AuthDialog(
            userProfile = userProfile,
            onDismiss = { viewModel.dismissAuthDialog() },
            onGoogleSignIn = { viewModel.loginWithGoogle() },
            onEmailSignIn = { email -> viewModel.loginWithEmail(email) }
        )
    }
}


