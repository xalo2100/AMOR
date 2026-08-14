package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.data.database.PersonaCustomizationEntity
import com.example.data.database.SavedAccountEntity
import com.example.data.database.SystemConfigEntity
import com.example.data.database.UserProfileEntity
import com.example.data.models.PersonaModel
import com.example.data.models.PersonaRepository
import com.example.ui.theme.SleekAmber
import com.example.ui.theme.SleekRose

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SuperAdminDashboardDialog(
    userProfile: UserProfileEntity,
    currentPersona: PersonaModel,
    customizations: Map<String, PersonaCustomizationEntity>,
    systemConfig: SystemConfigEntity,
    savedAccounts: List<SavedAccountEntity>,
    onDismiss: () -> Unit,
    onLoginAsSuperAdmin: () -> Unit,
    onSaveBotMedia: (personaId: String, customAvatarUrl: String, galleryPhotos: List<String>, galleryVideos: List<String>, unlockPrice: Int) -> Unit,
    onResetBotMedia: (personaId: String) -> Unit,
    onSimulateMediaSend: (personaId: String, isVideo: Boolean) -> Unit,
    onSaveSystemConfig: (SystemConfigEntity) -> Unit,
    onTestApiConnection: (apiKey: String, model: String, endpoint: String, onResult: (Pair<Boolean, String>) -> Unit) -> Unit,
    onPerformTraditionalLogin: (email: String, password: String, isRegister: Boolean, displayName: String, onResult: (Boolean, String) -> Unit) -> Unit,
    onPerformGoogleSignIn: (email: String, displayName: String) -> Unit,
    onDeleteAccount: (email: String) -> Unit
) {
    val isSuperAdmin = userProfile.email.contains("xalo2100", ignoreCase = true)

    var selectedPersona by remember { mutableStateOf(currentPersona) }
    // 0: Portada/Avatar, 1: Fotos Chat, 2: Videos & Reels, 3: APIs de IA, 4: Inicios de Sesión y Cuentas
    var selectedTab by remember { mutableIntStateOf(0) }

    // Active customization state for the selected persona
    val existingCustomization = customizations[selectedPersona.id]

    var avatarInput by remember(selectedPersona.id, existingCustomization) {
        mutableStateOf(existingCustomization?.customAvatarUrl ?: selectedPersona.avatarUrl)
    }

    var photosList by remember(selectedPersona.id, existingCustomization) {
        mutableStateOf(
            existingCustomization?.getEffectivePhotos(selectedPersona.galleryImages)
                ?: selectedPersona.galleryImages
        )
    }

    var videosList by remember(selectedPersona.id, existingCustomization) {
        val defaultVideos = when (selectedPersona.id) {
            "valeria" -> listOf(
                "https://images.unsplash.com/photo-1524504388940-b1c1722653e1?auto=format&fit=crop&w=800&q=80#video_reel_1",
                "https://images.unsplash.com/photo-1517841905240-472988babdf9?auto=format&fit=crop&w=800&q=80#video_reel_2"
            )
            "alexander" -> listOf(
                "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?auto=format&fit=crop&w=800&q=80#video_reel_1"
            )
            "sofia" -> listOf(
                "https://images.unsplash.com/photo-1494790108377-be9c29b29330?auto=format&fit=crop&w=800&q=80#video_reel_1",
                "https://images.unsplash.com/photo-1529626455594-4ff0802cfb7e?auto=format&fit=crop&w=800&q=80#video_reel_2"
            )
            else -> listOf(
                "https://images.unsplash.com/photo-1519085360753-af0119f7cbe7?auto=format&fit=crop&w=800&q=80#video_reel_1"
            )
        }
        mutableStateOf(
            existingCustomization?.getEffectiveVideos()?.takeIf { it.isNotEmpty() } ?: defaultVideos
        )
    }

    var unlockCreditCost by remember(selectedPersona.id, existingCustomization) {
        mutableIntStateOf(existingCustomization?.unlockCreditCost ?: 10)
    }

    // Input fields for adding media
    var newPhotoUrlInput by remember { mutableStateOf("") }
    var newVideoUrlInput by remember { mutableStateOf("") }
    var previewEnlargedUrl by remember { mutableStateOf<String?>(null) }
    var showSuccessBanner by remember { mutableStateOf(false) }

    // --- AI API CONFIG STATE ---
    var geminiApiKeyInput by remember(systemConfig) { mutableStateOf(systemConfig.geminiApiKey) }
    var selectedAiModel by remember(systemConfig) { mutableStateOf(systemConfig.selectedAiModel) }
    var apiEndpointInput by remember(systemConfig) { mutableStateOf(systemConfig.apiEndpointUrl) }
    var safetyLevelSetting by remember(systemConfig) { mutableStateOf(systemConfig.safetyLevel) }
    var defaultTemperature by remember(systemConfig) { mutableFloatStateOf(systemConfig.defaultTemperature) }
    var maxOutputTokens by remember(systemConfig) { mutableIntStateOf(systemConfig.maxOutputTokens) }
    var isTestingApi by remember { mutableStateOf(false) }
    var apiTestResult by remember { mutableStateOf<Pair<Boolean, String>?>(null) }
    var isApiKeyVisible by remember { mutableStateOf(false) }

    // --- AUTH SETTINGS STATE ---
    var isGoogleAuthEnabled by remember(systemConfig) { mutableStateOf(systemConfig.isGoogleAuthEnabled) }
    var isTraditionalAuthEnabled by remember(systemConfig) { mutableStateOf(systemConfig.isTraditionalAuthEnabled) }
    var authSubTab by remember { mutableIntStateOf(0) } // 0: Iniciar Sesión Tradicional, 1: Registrar Nueva Cuenta Local
    var emailInput by remember { mutableStateOf("") }
    var passwordInput by remember { mutableStateOf("") }
    var displayNameInput by remember { mutableStateOf("") }
    var isPasswordVisible by remember { mutableStateOf(false) }
    var authActionFeedback by remember { mutableStateOf<Pair<Boolean, String>?>(null) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.96f)
                .padding(2.dp)
                .border(1.5.dp, SleekAmber.copy(alpha = 0.5f), RoundedCornerShape(24.dp))
                .testTag("super_admin_dashboard_dialog"),
            shape = RoundedCornerShape(24.dp),
            color = Color(0xFF111018)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF1A1528), Color(0xFF0D0B14))
                        )
                    )
                    .padding(16.dp)
            ) {
                // Header Bar with Super Admin Branding
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(SleekAmber, SleekRose))),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AdminPanelSettings,
                                contentDescription = null,
                                tint = Color.Black,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "SUPER ADMIN DASHBOARD",
                                    fontWeight = FontWeight.Black,
                                    fontSize = 13.5.sp,
                                    letterSpacing = 0.5.sp,
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Surface(
                                    color = SleekAmber,
                                    shape = RoundedCornerShape(4.dp)
                                ) {
                                    Text(
                                        text = "MASTER",
                                        fontSize = 8.5.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Color.Black,
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(
                                text = if (isSuperAdmin) "xalo2100@gmail.com (Control Total de Sistema e IAs)" else "Cuenta protegida: xalo2100@gmail.com",
                                fontSize = 10.sp,
                                color = if (isSuperAdmin) SleekAmber else Color(0xFFEF4444),
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Cerrar",
                            tint = Color(0xFF94A3B8),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Security Gating if not logged in as xalo2100@gmail.com
                if (!isSuperAdmin) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(70.dp)
                                .clip(CircleShape)
                                .background(SleekRose.copy(alpha = 0.15f))
                                .border(2.dp, SleekRose, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Security,
                                contentDescription = null,
                                tint = SleekRose,
                                modifier = Modifier.size(36.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = "Acceso Exclusivo para Super Administrador",
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Este panel permite gestionar las imágenes y videos de los bots IA, configurar las APIs de IA (Gemini API Key, endpoints, modelos) y administrar los inicios de sesión (Google y Traditional Email/Password).",
                            fontSize = 12.sp,
                            color = Color(0xFFCBD5E1),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        Button(
                            onClick = { onLoginAsSuperAdmin() },
                            colors = ButtonDefaults.buttonColors(containerColor = SleekAmber),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth(0.9f)
                                .height(48.dp)
                                .testTag("authenticate_super_admin_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.VerifiedUser,
                                contentDescription = null,
                                tint = Color.Black,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Autenticar como xalo2100@gmail.com",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = Color.Black
                            )
                        }
                    }
                } else {
                    // Authenticated Super Admin Dashboard Content
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                    ) {
                        // Success Feedback banner
                        if (showSuccessBanner) {
                            Surface(
                                color = Color(0xFF10B981).copy(alpha = 0.2f),
                                shape = RoundedCornerShape(10.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF10B981)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF10B981), modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("¡Cambios guardados exitosamente en la Base de Datos!", fontSize = 11.5.sp, color = Color.White, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        // Category Navigation Scrollable Tabs
                        ScrollableTabRow(
                            selectedTabIndex = selectedTab,
                            containerColor = Color.White.copy(alpha = 0.04f),
                            contentColor = SleekAmber,
                            edgePadding = 4.dp,
                            modifier = Modifier.clip(RoundedCornerShape(12.dp))
                        ) {
                            Tab(
                                selected = selectedTab == 0,
                                onClick = { selectedTab = 0 },
                                text = { Text("Portada/Avatar", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                icon = { Icon(Icons.Default.AccountCircle, contentDescription = null, modifier = Modifier.size(15.dp)) }
                            )
                            Tab(
                                selected = selectedTab == 1,
                                onClick = { selectedTab = 1 },
                                text = { Text("Fotos Chat (${photosList.size})", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                icon = { Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(15.dp)) }
                            )
                            Tab(
                                selected = selectedTab == 2,
                                onClick = { selectedTab = 2 },
                                text = { Text("Videos/Reels (${videosList.size})", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                icon = { Icon(Icons.Default.VideoLibrary, contentDescription = null, modifier = Modifier.size(15.dp)) }
                            )
                            Tab(
                                selected = selectedTab == 3,
                                onClick = { selectedTab = 3 },
                                text = { Text("APIs de IA", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                icon = { Icon(Icons.Default.Psychology, contentDescription = null, modifier = Modifier.size(15.dp)) }
                            )
                            Tab(
                                selected = selectedTab == 4,
                                onClick = { selectedTab = 4 },
                                text = { Text("Inicios de Sesión", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                icon = { Icon(Icons.Default.LockPerson, contentDescription = null, modifier = Modifier.size(15.dp)) }
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Bot Selector Horizontal Carousel (Shown for Tabs 0, 1, 2)
                        if (selectedTab in 0..2) {
                            Text(
                                text = "1. Selecciona el Bot IA a Administrar:",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFE2E8F0)
                            )
                            Spacer(modifier = Modifier.height(6.dp))

                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                items(PersonaRepository.models) { persona ->
                                    val isSelected = persona.id == selectedPersona.id
                                    val custom = customizations[persona.id]
                                    val effAvatar = custom?.getEffectiveAvatar(persona.avatarUrl) ?: persona.avatarUrl
                                    val effPhotosCount = (custom?.getEffectivePhotos(persona.galleryImages) ?: persona.galleryImages).size
                                    val effVideosCount = (custom?.getEffectiveVideos() ?: emptyList()).size

                                    Surface(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(14.dp))
                                            .clickable { selectedPersona = persona }
                                            .border(
                                                1.5.dp,
                                                if (isSelected) SleekAmber else Color.White.copy(alpha = 0.08f),
                                                RoundedCornerShape(14.dp)
                                            ),
                                        color = if (isSelected) SleekAmber.copy(alpha = 0.15f) else Color.White.copy(alpha = 0.03f)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            AsyncImage(
                                                model = effAvatar,
                                                contentDescription = persona.name,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier
                                                    .size(34.dp)
                                                    .clip(CircleShape)
                                                    .border(1.dp, if (isSelected) SleekAmber else Color.Transparent, CircleShape)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Column {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Text(
                                                        text = persona.name,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 12.sp,
                                                        color = Color.White
                                                    )
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text(if (persona.isHumanProfile) "👤" else "🤖", fontSize = 10.sp)
                                                }
                                                Text(
                                                    text = "$effPhotosCount fotos • $effVideosCount videos",
                                                    fontSize = 9.sp,
                                                    color = if (isSelected) SleekAmber else Color(0xFF94A3B8)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                        }

                        // ==========================================
                        // TAB 0: Portada / Avatar Uploader
                        // ==========================================
                        if (selectedTab == 0) {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                color = Color.White.copy(alpha = 0.03f),
                                shape = RoundedCornerShape(16.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text(
                                        text = "Foto de Portada / Avatar de ${selectedPersona.name}:",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = Color.White
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))

                                    // Live Preview of Avatar
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(80.dp)
                                                .clip(RoundedCornerShape(18.dp))
                                                .border(2.dp, SleekAmber, RoundedCornerShape(18.dp))
                                        ) {
                                            AsyncImage(
                                                model = avatarInput.ifBlank { selectedPersona.avatarUrl },
                                                contentDescription = "Preview Portada",
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        }

                                        Spacer(modifier = Modifier.width(12.dp))

                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "Vista Previa en Tiempo Real",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp,
                                                color = SleekAmber
                                            )
                                            Text(
                                                text = "Esta imagen aparecerá en el encabezado del chat, lista de contactos y perfil VIP.",
                                                fontSize = 10.5.sp,
                                                color = Color(0xFF94A3B8)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))

                                    // URL Input Field
                                    Text(
                                        text = "Enlace / URL de la Foto de Portada:",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(0xFFCBD5E1)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    OutlinedTextField(
                                        value = avatarInput,
                                        onValueChange = { avatarInput = it },
                                        placeholder = { Text("https://ejemplo.com/avatar.jpg", fontSize = 11.sp, color = Color(0xFF64748B)) },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = SleekAmber,
                                            unfocusedBorderColor = Color.White.copy(alpha = 0.15f),
                                            focusedTextColor = Color.White,
                                            unfocusedTextColor = Color.White
                                        ),
                                        trailingIcon = {
                                            if (avatarInput.isNotBlank()) {
                                                IconButton(onClick = { avatarInput = "" }) {
                                                    Icon(Icons.Default.Clear, contentDescription = "Limpiar", tint = Color(0xFF94A3B8), modifier = Modifier.size(16.dp))
                                                }
                                            }
                                        }
                                    )

                                    Spacer(modifier = Modifier.height(10.dp))

                                    // Suggested cover presets
                                    Text(
                                        text = "O elige una portada predeterminada de alta resolución:",
                                        fontSize = 10.5.sp,
                                        color = Color(0xFF94A3B8)
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        val suggestedAvatars = listOf(
                                            "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=600&q=80",
                                            "https://images.unsplash.com/photo-1517841905240-472988babdf9?auto=format&fit=crop&w=600&q=80",
                                            "https://images.unsplash.com/photo-1524504388940-b1c1722653e1?auto=format&fit=crop&w=600&q=80",
                                            "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&w=600&q=80"
                                        )
                                        suggestedAvatars.forEach { url ->
                                            Box(
                                                modifier = Modifier
                                                    .size(46.dp)
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .border(1.dp, if (avatarInput == url) SleekAmber else Color.White.copy(alpha = 0.2f), RoundedCornerShape(10.dp))
                                                    .clickable { avatarInput = url }
                                            ) {
                                                AsyncImage(
                                                    model = url,
                                                    contentDescription = null,
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier.fillMaxSize()
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // ==========================================
                        // TAB 1: Fotos Chat Uploader & Gallery Manager
                        // ==========================================
                        if (selectedTab == 1) {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                color = Color.White.copy(alpha = 0.03f),
                                shape = RoundedCornerShape(16.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text(
                                        text = "Fotos de Chat Exclusivas para ${selectedPersona.name} (${photosList.size} activas):",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = Color.White
                                    )
                                    Text(
                                        text = "Estas son las fotos que ${selectedPersona.name} enviará bloqueadas en el chat para desbloqueo VIP por créditos.",
                                        fontSize = 10.5.sp,
                                        color = Color(0xFF94A3B8)
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))

                                    // Add Photo Input Row
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        OutlinedTextField(
                                            value = newPhotoUrlInput,
                                            onValueChange = { newPhotoUrlInput = it },
                                            placeholder = { Text("https://ejemplo.com/foto_exclusiva.jpg", fontSize = 11.sp, color = Color(0xFF64748B)) },
                                            singleLine = true,
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(12.dp),
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedBorderColor = SleekAmber,
                                                unfocusedBorderColor = Color.White.copy(alpha = 0.15f),
                                                focusedTextColor = Color.White,
                                                unfocusedTextColor = Color.White
                                            )
                                        )
                                        Button(
                                            onClick = {
                                                if (newPhotoUrlInput.isNotBlank()) {
                                                    photosList = photosList + newPhotoUrlInput.trim()
                                                    newPhotoUrlInput = ""
                                                }
                                            },
                                            shape = RoundedCornerShape(12.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = SleekAmber),
                                            enabled = newPhotoUrlInput.isNotBlank()
                                        ) {
                                            Icon(Icons.Default.Add, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Añadir", fontSize = 11.sp, color = Color.Black, fontWeight = FontWeight.Bold)
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))

                                    // Grid of Chat Photos
                                    if (photosList.isEmpty()) {
                                        Text("No hay fotos añadidas. Agrega enlaces arriba.", fontSize = 11.sp, color = Color(0xFF64748B))
                                    } else {
                                        LazyVerticalGrid(
                                            columns = GridCells.Fixed(3),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp),
                                            modifier = Modifier.heightIn(max = 240.dp)
                                        ) {
                                            items(photosList.size) { index ->
                                                val photoUrl = photosList[index]
                                                Box(
                                                    modifier = Modifier
                                                        .aspectRatio(1f)
                                                        .clip(RoundedCornerShape(12.dp))
                                                        .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                                                ) {
                                                    AsyncImage(
                                                        model = photoUrl,
                                                        contentDescription = "Foto ${index + 1}",
                                                        contentScale = ContentScale.Crop,
                                                        modifier = Modifier
                                                            .fillMaxSize()
                                                            .clickable { previewEnlargedUrl = photoUrl }
                                                    )
                                                    Surface(
                                                        color = SleekRose,
                                                        shape = CircleShape,
                                                        modifier = Modifier
                                                            .align(Alignment.TopEnd)
                                                            .padding(4.dp)
                                                            .size(22.dp)
                                                            .clickable {
                                                                photosList = photosList.filterIndexed { i, _ -> i != index }
                                                            }
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Default.Close,
                                                            contentDescription = "Eliminar",
                                                            tint = Color.White,
                                                            modifier = Modifier.padding(3.dp)
                                                        )
                                                    }
                                                    Surface(
                                                        color = Color.Black.copy(alpha = 0.6f),
                                                        shape = RoundedCornerShape(topEnd = 6.dp),
                                                        modifier = Modifier.align(Alignment.BottomStart)
                                                    ) {
                                                        Text("#${index + 1}", fontSize = 9.sp, color = SleekAmber, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp))
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // ==========================================
                        // TAB 2: Videos & Reels Uploader
                        // ==========================================
                        if (selectedTab == 2) {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                color = Color.White.copy(alpha = 0.03f),
                                shape = RoundedCornerShape(16.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text(
                                        text = "Videos y Reels Exclusivos (${videosList.size} configurados):",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = Color.White
                                    )
                                    Text(
                                        text = "Videos HD o clips verticales que el bot IA compartirá como contenido VIP desbloqueable.",
                                        fontSize = 10.5.sp,
                                        color = Color(0xFF94A3B8)
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))

                                    // Add Video Input Row
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        OutlinedTextField(
                                            value = newVideoUrlInput,
                                            onValueChange = { newVideoUrlInput = it },
                                            placeholder = { Text("https://ejemplo.com/reel_video.mp4", fontSize = 11.sp, color = Color(0xFF64748B)) },
                                            singleLine = true,
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(12.dp),
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedBorderColor = SleekAmber,
                                                unfocusedBorderColor = Color.White.copy(alpha = 0.15f),
                                                focusedTextColor = Color.White,
                                                unfocusedTextColor = Color.White
                                            )
                                        )
                                        Button(
                                            onClick = {
                                                if (newVideoUrlInput.isNotBlank()) {
                                                    videosList = videosList + newVideoUrlInput.trim()
                                                    newVideoUrlInput = ""
                                                }
                                            },
                                            shape = RoundedCornerShape(12.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = SleekAmber),
                                            enabled = newVideoUrlInput.isNotBlank()
                                        ) {
                                            Icon(Icons.Default.VideoCall, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Añadir", fontSize = 11.sp, color = Color.Black, fontWeight = FontWeight.Bold)
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(6.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        videosList.forEachIndexed { index, videoUrl ->
                                            Surface(
                                                color = Color.White.copy(alpha = 0.05f),
                                                shape = RoundedCornerShape(10.dp),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(8.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(46.dp)
                                                            .clip(RoundedCornerShape(8.dp))
                                                            .background(Color.Black),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        AsyncImage(
                                                            model = videoUrl.substringBefore("#"),
                                                            contentDescription = null,
                                                            contentScale = ContentScale.Crop,
                                                            modifier = Modifier.fillMaxSize()
                                                        )
                                                        Icon(Icons.Default.PlayArrow, contentDescription = "Play", tint = SleekAmber, modifier = Modifier.size(20.dp))
                                                    }
                                                    Spacer(modifier = Modifier.width(10.dp))
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                                            Text("Reel Exclusivo #${index + 1}", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.White)
                                                            Spacer(modifier = Modifier.width(6.dp))
                                                            Surface(color = SleekAmber.copy(alpha = 0.2f), shape = RoundedCornerShape(4.dp)) {
                                                                Text("HD 1080p", fontSize = 8.sp, color = SleekAmber, fontWeight = FontWeight.Bold, modifier = Modifier.padding(2.dp))
                                                            }
                                                        }
                                                        Text(videoUrl, fontSize = 9.5.sp, color = Color(0xFF64748B), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                    }
                                                    IconButton(
                                                        onClick = { videosList = videosList.filterIndexed { i, _ -> i != index } },
                                                        modifier = Modifier.size(30.dp)
                                                    ) {
                                                        Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = SleekRose, modifier = Modifier.size(16.dp))
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // ==========================================
                        // TAB 3: Configuración de APIs de IA (Gemini)
                        // ==========================================
                        if (selectedTab == 3) {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                color = Color.White.copy(alpha = 0.03f),
                                shape = RoundedCornerShape(16.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.SettingsSuggest, contentDescription = null, tint = SleekAmber, modifier = Modifier.size(20.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Configuración de Google Gemini API:",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.5.sp,
                                            color = Color.White
                                        )
                                    }
                                    Text(
                                        text = "Ajusta las claves maestras de API, modelo generativo, endpoints y parámetros de inferencia de las IAs.",
                                        fontSize = 10.5.sp,
                                        color = Color(0xFF94A3B8)
                                    )
                                    Spacer(modifier = Modifier.height(14.dp))

                                    // 1. API Key Field
                                    Text(
                                        text = "Google Gemini API Key (Secreto de Servidor/Cliente):",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(0xFFE2E8F0)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    OutlinedTextField(
                                        value = geminiApiKeyInput,
                                        onValueChange = { geminiApiKeyInput = it },
                                        placeholder = { Text("AIzaSy... (Dejar vacío para usar BuildConfig por defecto)", fontSize = 11.sp, color = Color(0xFF64748B)) },
                                        visualTransformation = if (isApiKeyVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = SleekAmber,
                                            unfocusedBorderColor = Color.White.copy(alpha = 0.15f),
                                            focusedTextColor = Color.White,
                                            unfocusedTextColor = Color.White
                                        ),
                                        trailingIcon = {
                                            IconButton(onClick = { isApiKeyVisible = !isApiKeyVisible }) {
                                                Icon(
                                                    imageVector = if (isApiKeyVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                                    contentDescription = "Ver Clave",
                                                    tint = Color(0xFF94A3B8),
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    )
                                    if (geminiApiKeyInput.isBlank()) {
                                        Text(
                                            text = "ℹ️ Se está utilizando la clave predeterminada del entorno (BuildConfig.GEMINI_API_KEY).",
                                            fontSize = 9.5.sp,
                                            color = SleekAmber,
                                            modifier = Modifier.padding(top = 2.dp)
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))

                                    // 2. AI Model Selection
                                    Text(
                                        text = "Modelo Generativo de Inteligencia Artificial:",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(0xFFE2E8F0)
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    val aiModels = listOf(
                                        Triple("gemini-2.5-flash", "Gemini 2.5 Flash", "⚡ Recomendado (Rápido y Conversacional)"),
                                        Triple("gemini-2.5-pro", "Gemini 2.5 Pro", "🧠 Máxima Inteligencia & Razonamiento"),
                                        Triple("gemini-2.5-flash-lite", "Gemini 2.5 Flash-Lite", "🚀 Ultra-Ligero / Baja Latencia")
                                    )
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        aiModels.forEach { (modelId, name, desc) ->
                                            val isSelected = selectedAiModel == modelId
                                            Surface(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .border(
                                                        1.dp,
                                                        if (isSelected) SleekAmber else Color.White.copy(alpha = 0.1f),
                                                        RoundedCornerShape(10.dp)
                                                    )
                                                    .clickable { selectedAiModel = modelId },
                                                color = if (isSelected) SleekAmber.copy(alpha = 0.12f) else Color.White.copy(alpha = 0.03f)
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(10.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    RadioButton(
                                                        selected = isSelected,
                                                        onClick = { selectedAiModel = modelId },
                                                        colors = RadioButtonDefaults.colors(selectedColor = SleekAmber)
                                                    )
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Column {
                                                        Text(name, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.White)
                                                        Text(desc, fontSize = 9.5.sp, color = Color(0xFF94A3B8))
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))

                                    // 3. API Base URL / Endpoint
                                    Text(
                                        text = "Endpoint Base de la API (REST):",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(0xFFE2E8F0)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    OutlinedTextField(
                                        value = apiEndpointInput,
                                        onValueChange = { apiEndpointInput = it },
                                        placeholder = { Text("https://generativelanguage.googleapis.com/v1beta", fontSize = 11.sp, color = Color(0xFF64748B)) },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = SleekAmber,
                                            unfocusedBorderColor = Color.White.copy(alpha = 0.15f),
                                            focusedTextColor = Color.White,
                                            unfocusedTextColor = Color.White
                                        )
                                    )

                                    Spacer(modifier = Modifier.height(12.dp))

                                    // 4. Default Temperature Slider
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("Temperatura de Generación Global:", fontSize = 11.sp, color = Color(0xFFE2E8F0), fontWeight = FontWeight.SemiBold)
                                        Text("%.1f".format(defaultTemperature), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SleekAmber)
                                    }
                                    Slider(
                                        value = defaultTemperature,
                                        onValueChange = { defaultTemperature = it },
                                        valueRange = 0.0f..2.0f,
                                        steps = 19,
                                        colors = SliderDefaults.colors(
                                            thumbColor = SleekAmber,
                                            activeTrackColor = SleekAmber,
                                            inactiveTrackColor = Color.White.copy(alpha = 0.15f)
                                        )
                                    )

                                    // 5. Max Output Tokens Chips
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("Tokens Máximos de Respuesta:", fontSize = 11.sp, color = Color(0xFFE2E8F0), fontWeight = FontWeight.SemiBold)
                                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            listOf(512, 1024, 2048, 4096).forEach { tokens ->
                                                FilterChip(
                                                    selected = maxOutputTokens == tokens,
                                                    onClick = { maxOutputTokens = tokens },
                                                    label = { Text("$tokens", fontSize = 9.5.sp) },
                                                    colors = FilterChipDefaults.filterChipColors(
                                                        selectedContainerColor = SleekAmber,
                                                        selectedLabelColor = Color.Black,
                                                        containerColor = Color.White.copy(alpha = 0.05f),
                                                        labelColor = Color(0xFF94A3B8)
                                                    )
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(14.dp))

                                    // 6. Live API Connection Diagnostic Tool
                                    Surface(
                                        modifier = Modifier.fillMaxWidth(),
                                        color = Color(0xFF1E1B28),
                                        shape = RoundedCornerShape(12.dp),
                                        border = androidx.compose.foundation.BorderStroke(1.dp, SleekAmber.copy(alpha = 0.3f))
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Icon(Icons.Default.Speed, contentDescription = null, tint = SleekAmber, modifier = Modifier.size(16.dp))
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text("Diagnóstico en Vivo de Gemini API", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                                }

                                                Button(
                                                    onClick = {
                                                        isTestingApi = true
                                                        apiTestResult = null
                                                        onTestApiConnection(
                                                            geminiApiKeyInput.trim(),
                                                            selectedAiModel.trim(),
                                                            apiEndpointInput.trim()
                                                        ) { result ->
                                                            isTestingApi = false
                                                            apiTestResult = result
                                                        }
                                                    },
                                                    enabled = !isTestingApi,
                                                    colors = ButtonDefaults.buttonColors(containerColor = SleekAmber),
                                                    shape = RoundedCornerShape(8.dp),
                                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                                    modifier = Modifier.testTag("test_gemini_api_btn")
                                                ) {
                                                    if (isTestingApi) {
                                                        CircularProgressIndicator(modifier = Modifier.size(12.dp), color = Color.Black, strokeWidth = 1.5.dp)
                                                        Spacer(modifier = Modifier.width(4.dp))
                                                        Text("Probando...", fontSize = 10.sp, color = Color.Black)
                                                    } else {
                                                        Icon(Icons.Default.Bolt, contentDescription = null, tint = Color.Black, modifier = Modifier.size(13.dp))
                                                        Spacer(modifier = Modifier.width(4.dp))
                                                        Text("Probar Conexión", fontSize = 10.sp, color = Color.Black, fontWeight = FontWeight.Bold)
                                                    }
                                                }
                                            }

                                            apiTestResult?.let { (success, msg) ->
                                                Spacer(modifier = Modifier.height(8.dp))
                                                Surface(
                                                    color = if (success) Color(0xFF10B981).copy(alpha = 0.15f) else Color(0xFFEF4444).copy(alpha = 0.15f),
                                                    shape = RoundedCornerShape(8.dp),
                                                    border = androidx.compose.foundation.BorderStroke(1.dp, if (success) Color(0xFF10B981) else Color(0xFFEF4444))
                                                ) {
                                                    Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                                        Icon(
                                                            imageVector = if (success) Icons.Default.CheckCircle else Icons.Default.Error,
                                                            contentDescription = null,
                                                            tint = if (success) Color(0xFF10B981) else Color(0xFFEF4444),
                                                            modifier = Modifier.size(14.dp)
                                                        )
                                                        Spacer(modifier = Modifier.width(6.dp))
                                                        Text(
                                                            text = msg,
                                                            fontSize = 10.sp,
                                                            color = Color.White,
                                                            fontWeight = FontWeight.SemiBold
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(14.dp))

                                    // Save Button for AI Config
                                    Button(
                                        onClick = {
                                            val updatedConfig = systemConfig.copy(
                                                geminiApiKey = geminiApiKeyInput.trim(),
                                                selectedAiModel = selectedAiModel.trim(),
                                                apiEndpointUrl = apiEndpointInput.trim(),
                                                safetyLevel = safetyLevelSetting,
                                                defaultTemperature = defaultTemperature,
                                                maxOutputTokens = maxOutputTokens,
                                                updatedAt = System.currentTimeMillis()
                                            )
                                            onSaveSystemConfig(updatedConfig)
                                            showSuccessBanner = true
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(44.dp)
                                            .testTag("save_ai_api_config_btn"),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = SleekAmber)
                                    ) {
                                        Icon(Icons.Default.Save, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Guardar Configuración de APIs de IA", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.Black)
                                    }
                                }
                            }
                        }

                        // ==========================================
                        // TAB 4: Inicios de Sesión & Cuentas (Google y Tradicional)
                        // ==========================================
                        if (selectedTab == 4) {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                color = Color.White.copy(alpha = 0.03f),
                                shape = RoundedCornerShape(16.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.ManageAccounts, contentDescription = null, tint = SleekAmber, modifier = Modifier.size(20.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Configuración de Inicios de Sesión & Cuentas:",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.5.sp,
                                            color = Color.White
                                        )
                                    }
                                    Text(
                                        text = "Habilita o restringe los métodos de autenticación (Google One-Tap y Correo/Contraseña tradicional).",
                                        fontSize = 10.5.sp,
                                        color = Color(0xFF94A3B8)
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))

                                    // Global Switches
                                    Surface(
                                        color = Color.White.copy(alpha = 0.04f),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text("Inicio de Sesión con Google", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                                    Text("Permite a los usuarios acceder con su cuenta de Google", fontSize = 9.5.sp, color = Color(0xFF94A3B8))
                                                }
                                                Switch(
                                                    checked = isGoogleAuthEnabled,
                                                    onCheckedChange = { isGoogleAuthEnabled = it },
                                                    colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = SleekAmber)
                                                )
                                            }

                                            HorizontalDivider(color = Color.White.copy(alpha = 0.08f), modifier = Modifier.padding(vertical = 8.dp))

                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text("Inicio Tradicional (Correo y Contraseña)", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                                    Text("Permite crear cuentas locales con email y clave", fontSize = 9.5.sp, color = Color(0xFF94A3B8))
                                                }
                                                Switch(
                                                    checked = isTraditionalAuthEnabled,
                                                    onCheckedChange = { isTraditionalAuthEnabled = it },
                                                    colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = SleekAmber)
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(14.dp))

                                    // Fast Google Sign In Button
                                    Text("1. Acceso con Cuenta Google:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFFE2E8F0))
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Button(
                                        onClick = {
                                            onPerformGoogleSignIn("xalo2100@gmail.com", "Alex (Google Master)")
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(44.dp)
                                            .testTag("google_signin_quick_btn"),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black),
                                        enabled = isGoogleAuthEnabled
                                    ) {
                                        Icon(Icons.Default.AccountCircle, contentDescription = null, tint = Color.Black, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Iniciar Sesión como xalo2100@gmail.com (Google)", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    }

                                    Spacer(modifier = Modifier.height(14.dp))

                                    // Traditional Login / Register Form
                                    Text("2. Inicio Tradicional / Registro Local:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFFE2E8F0))
                                    Spacer(modifier = Modifier.height(6.dp))

                                    Surface(
                                        color = Color.White.copy(alpha = 0.04f),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            TabRow(
                                                selectedTabIndex = authSubTab,
                                                containerColor = Color.Transparent,
                                                contentColor = SleekAmber
                                            ) {
                                                Tab(
                                                    selected = authSubTab == 0,
                                                    onClick = { authSubTab = 0; authActionFeedback = null },
                                                    text = { Text("Iniciar Sesión", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                                                )
                                                Tab(
                                                    selected = authSubTab == 1,
                                                    onClick = { authSubTab = 1; authActionFeedback = null },
                                                    text = { Text("Crear Cuenta", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                                                )
                                            }

                                            Spacer(modifier = Modifier.height(10.dp))

                                            OutlinedTextField(
                                                value = emailInput,
                                                onValueChange = { emailInput = it },
                                                label = { Text("Correo Electrónico", fontSize = 10.5.sp, color = Color(0xFF94A3B8)) },
                                                placeholder = { Text("ejemplo@correo.com", fontSize = 10.5.sp, color = Color(0xFF64748B)) },
                                                singleLine = true,
                                                modifier = Modifier.fillMaxWidth(),
                                                shape = RoundedCornerShape(10.dp),
                                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                                colors = OutlinedTextFieldDefaults.colors(
                                                    focusedBorderColor = SleekAmber,
                                                    unfocusedBorderColor = Color.White.copy(alpha = 0.15f),
                                                    focusedTextColor = Color.White,
                                                    unfocusedTextColor = Color.White
                                                )
                                            )

                                            Spacer(modifier = Modifier.height(8.dp))

                                            OutlinedTextField(
                                                value = passwordInput,
                                                onValueChange = { passwordInput = it },
                                                label = { Text("Contraseña", fontSize = 10.5.sp, color = Color(0xFF94A3B8)) },
                                                visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                                singleLine = true,
                                                modifier = Modifier.fillMaxWidth(),
                                                shape = RoundedCornerShape(10.dp),
                                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                                colors = OutlinedTextFieldDefaults.colors(
                                                    focusedBorderColor = SleekAmber,
                                                    unfocusedBorderColor = Color.White.copy(alpha = 0.15f),
                                                    focusedTextColor = Color.White,
                                                    unfocusedTextColor = Color.White
                                                ),
                                                trailingIcon = {
                                                    IconButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
                                                        Icon(
                                                            imageVector = if (isPasswordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                                            contentDescription = "Ver Contraseña",
                                                            tint = Color(0xFF94A3B8),
                                                            modifier = Modifier.size(16.dp)
                                                        )
                                                    }
                                                }
                                            )

                                            if (authSubTab == 1) {
                                                Spacer(modifier = Modifier.height(8.dp))
                                                OutlinedTextField(
                                                    value = displayNameInput,
                                                    onValueChange = { displayNameInput = it },
                                                    label = { Text("Nombre o Apodo Visible", fontSize = 10.5.sp, color = Color(0xFF94A3B8)) },
                                                    singleLine = true,
                                                    modifier = Modifier.fillMaxWidth(),
                                                    shape = RoundedCornerShape(10.dp),
                                                    colors = OutlinedTextFieldDefaults.colors(
                                                        focusedBorderColor = SleekAmber,
                                                        unfocusedBorderColor = Color.White.copy(alpha = 0.15f),
                                                        focusedTextColor = Color.White,
                                                        unfocusedTextColor = Color.White
                                                    )
                                                )
                                            }

                                            Spacer(modifier = Modifier.height(10.dp))

                                            Button(
                                                onClick = {
                                                    onPerformTraditionalLogin(
                                                        emailInput,
                                                        passwordInput,
                                                        authSubTab == 1,
                                                        displayNameInput
                                                    ) { success, msg ->
                                                        authActionFeedback = Pair(success, msg)
                                                    }
                                                },
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(42.dp)
                                                    .testTag("submit_auth_form_btn"),
                                                shape = RoundedCornerShape(10.dp),
                                                colors = ButtonDefaults.buttonColors(containerColor = SleekRose),
                                                enabled = isTraditionalAuthEnabled && emailInput.isNotBlank() && passwordInput.isNotBlank()
                                            ) {
                                                Icon(
                                                    imageVector = if (authSubTab == 0) Icons.Default.Login else Icons.Default.PersonAdd,
                                                    contentDescription = null,
                                                    tint = Color.White,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = if (authSubTab == 0) "Entrar con Correo y Clave" else "Registrar y Crear Cuenta",
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 11.5.sp,
                                                    color = Color.White
                                                )
                                            }

                                            authActionFeedback?.let { (success, msg) ->
                                                Spacer(modifier = Modifier.height(8.dp))
                                                Text(
                                                    text = msg,
                                                    fontSize = 10.sp,
                                                    color = if (success) Color(0xFF10B981) else Color(0xFFEF4444),
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(14.dp))

                                    // Saved Local Accounts Manager
                                    Text("3. Cuentas Registradas en el Dispositivo (${savedAccounts.size}):", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFFE2E8F0))
                                    Spacer(modifier = Modifier.height(6.dp))

                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        savedAccounts.forEach { acc ->
                                            val isCurrentActive = userProfile.email.equals(acc.email, ignoreCase = true)
                                            Surface(
                                                color = if (isCurrentActive) SleekAmber.copy(alpha = 0.12f) else Color.White.copy(alpha = 0.04f),
                                                shape = RoundedCornerShape(10.dp),
                                                border = androidx.compose.foundation.BorderStroke(1.dp, if (isCurrentActive) SleekAmber else Color.White.copy(alpha = 0.08f)),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(10.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                                        Icon(
                                                            imageVector = if (acc.authProvider == "GOOGLE") Icons.Default.AccountCircle else Icons.Default.Mail,
                                                            contentDescription = null,
                                                            tint = if (acc.isSuperAdmin) SleekAmber else Color(0xFF94A3B8),
                                                            modifier = Modifier.size(20.dp)
                                                        )
                                                        Spacer(modifier = Modifier.width(8.dp))
                                                        Column {
                                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                                Text(acc.displayName, fontWeight = FontWeight.Bold, fontSize = 11.5.sp, color = Color.White)
                                                                if (acc.isSuperAdmin) {
                                                                    Spacer(modifier = Modifier.width(4.dp))
                                                                    Surface(color = SleekAmber, shape = RoundedCornerShape(3.dp)) {
                                                                        Text("SUPER ADMIN", fontSize = 7.5.sp, fontWeight = FontWeight.Black, color = Color.Black, modifier = Modifier.padding(horizontal = 3.dp, vertical = 1.dp))
                                                                    }
                                                                }
                                                                if (isCurrentActive) {
                                                                    Spacer(modifier = Modifier.width(4.dp))
                                                                    Surface(color = Color(0xFF10B981), shape = RoundedCornerShape(3.dp)) {
                                                                        Text("SESIÓN ACTIVA", fontSize = 7.5.sp, fontWeight = FontWeight.Black, color = Color.White, modifier = Modifier.padding(horizontal = 3.dp, vertical = 1.dp))
                                                                    }
                                                                }
                                                            }
                                                            Text(
                                                                text = "${acc.email} • Método: ${acc.authProvider}",
                                                                fontSize = 9.5.sp,
                                                                color = Color(0xFF94A3B8)
                                                            )
                                                        }
                                                    }

                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                        if (!isCurrentActive) {
                                                            OutlinedButton(
                                                                onClick = {
                                                                    if (acc.authProvider == "GOOGLE") {
                                                                        onPerformGoogleSignIn(acc.email, acc.displayName)
                                                                    } else {
                                                                        onPerformTraditionalLogin(acc.email, acc.passwordHash, false, acc.displayName) { _, _ -> }
                                                                    }
                                                                },
                                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                                                shape = RoundedCornerShape(8.dp),
                                                                modifier = Modifier.height(30.dp),
                                                                border = androidx.compose.foundation.BorderStroke(1.dp, SleekAmber)
                                                            ) {
                                                                Text("Usar", fontSize = 10.sp, color = SleekAmber, fontWeight = FontWeight.Bold)
                                                            }
                                                        }
                                                        if (!acc.isSuperAdmin) {
                                                            Spacer(modifier = Modifier.width(4.dp))
                                                            IconButton(
                                                                onClick = { onDeleteAccount(acc.email) },
                                                                modifier = Modifier.size(28.dp)
                                                            ) {
                                                                Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = SleekRose, modifier = Modifier.size(15.dp))
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(14.dp))

                                    // Save Auth switches to System Config
                                    Button(
                                        onClick = {
                                            val updatedConfig = systemConfig.copy(
                                                isGoogleAuthEnabled = isGoogleAuthEnabled,
                                                isTraditionalAuthEnabled = isTraditionalAuthEnabled,
                                                updatedAt = System.currentTimeMillis()
                                            )
                                            onSaveSystemConfig(updatedConfig)
                                            showSuccessBanner = true
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(44.dp)
                                            .testTag("save_auth_config_btn"),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = SleekAmber)
                                    ) {
                                        Icon(Icons.Default.Save, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Guardar Parámetros de Autenticación", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.Black)
                                    }
                                }
                            }
                        }

                        // ==========================================
                        // Bottom Controls for Bot Media (Tabs 0, 1, 2)
                        // ==========================================
                        if (selectedTab in 0..2) {
                            Spacer(modifier = Modifier.height(14.dp))

                            // Unlock Price & Simulation Controls
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                color = Color(0xFF1E1B28),
                                shape = RoundedCornerShape(14.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, SleekAmber.copy(alpha = 0.3f))
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.MonetizationOn, contentDescription = null, tint = SleekAmber, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "Precio de Desbloqueo VIP:",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp,
                                                color = Color.White
                                            )
                                        }

                                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            listOf(5, 10, 20, 50).forEach { cost ->
                                                FilterChip(
                                                    selected = unlockCreditCost == cost,
                                                    onClick = { unlockCreditCost = cost },
                                                    label = { Text("$cost Cr.", fontSize = 10.sp) },
                                                    colors = FilterChipDefaults.filterChipColors(
                                                        selectedContainerColor = SleekAmber,
                                                        selectedLabelColor = Color.Black,
                                                        containerColor = Color.White.copy(alpha = 0.05f),
                                                        labelColor = Color(0xFF94A3B8)
                                                    )
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))

                                    // Quick Test Send buttons
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        OutlinedButton(
                                            onClick = { onSimulateMediaSend(selectedPersona.id, false) },
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(38.dp),
                                            shape = RoundedCornerShape(10.dp),
                                            colors = ButtonDefaults.outlinedButtonColors(contentColor = SleekRose),
                                            border = androidx.compose.foundation.BorderStroke(1.dp, SleekRose.copy(alpha = 0.5f))
                                        ) {
                                            Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(13.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Probar Envío Foto", fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                                        }

                                        OutlinedButton(
                                            onClick = { onSimulateMediaSend(selectedPersona.id, true) },
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(38.dp),
                                            shape = RoundedCornerShape(10.dp),
                                            colors = ButtonDefaults.outlinedButtonColors(contentColor = SleekAmber),
                                            border = androidx.compose.foundation.BorderStroke(1.dp, SleekAmber.copy(alpha = 0.5f))
                                        ) {
                                            Icon(Icons.Default.PlayCircle, contentDescription = null, modifier = Modifier.size(13.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Probar Envío Video", fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Action Buttons: Reset Factory & Save to Room Database
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        onResetBotMedia(selectedPersona.id)
                                        avatarInput = selectedPersona.avatarUrl
                                        photosList = selectedPersona.galleryImages
                                        videosList = listOf(
                                            "https://images.unsplash.com/photo-1524504388940-b1c1722653e1?auto=format&fit=crop&w=800&q=80#video_reel_1"
                                        )
                                        unlockCreditCost = 10
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF94A3B8)),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.15f))
                                ) {
                                    Text("Restaurar Original", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                }

                                Button(
                                    onClick = {
                                        onSaveBotMedia(
                                            selectedPersona.id,
                                            avatarInput.trim(),
                                            photosList,
                                            videosList,
                                            unlockCreditCost
                                        )
                                        showSuccessBanner = true
                                    },
                                    modifier = Modifier
                                        .weight(1.4f)
                                        .height(48.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = SleekAmber)
                                ) {
                                    Icon(Icons.Default.Save, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Guardar Medios en DB", fontWeight = FontWeight.Black, fontSize = 12.sp, color = Color.Black)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Full screen image preview dialog if tapped
    previewEnlargedUrl?.let { imgUrl ->
        Dialog(onDismissRequest = { previewEnlargedUrl = null }) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(400.dp)
                    .clip(RoundedCornerShape(20.dp)),
                color = Color.Black
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    AsyncImage(
                        model = imgUrl,
                        contentDescription = "Preview",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    IconButton(
                        onClick = { previewEnlargedUrl = null },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Cerrar", tint = Color.White)
                    }
                }
            }
        }
    }
}
