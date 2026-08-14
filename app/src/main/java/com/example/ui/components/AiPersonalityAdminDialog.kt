package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.data.database.PersonaCustomizationEntity
import com.example.data.database.UserProfileEntity
import com.example.data.models.PersonaModel
import com.example.data.models.PersonaRepository
import com.example.ui.theme.SleekAmber
import com.example.ui.theme.SleekRose

@Composable
fun AiPersonalityAdminDialog(
    userProfile: UserProfileEntity,
    currentPersona: PersonaModel,
    customizations: Map<String, PersonaCustomizationEntity>,
    onDismiss: () -> Unit,
    onOpenPaywall: () -> Unit,
    onSaveCustomization: (PersonaCustomizationEntity) -> Unit,
    onResetCustomization: (String) -> Unit,
    onTestPrompt: (persona: PersonaModel, testPrompt: String, customInstructions: String, temperature: Float, petName: String, responseStyle: String, onResult: (String) -> Unit) -> Unit
) {
    val isVipActive = userProfile.isSubscriptionActive()

    var selectedPersona by remember { mutableStateOf(currentPersona) }

    // Retrieve active customization for selected persona or set defaults
    val existingCustomization = customizations[selectedPersona.id]

    var archetype by remember(selectedPersona.id, existingCustomization) {
        mutableStateOf(existingCustomization?.customArchetype?.ifBlank { selectedPersona.archetype } ?: selectedPersona.archetype)
    }
    var flirtinessLevel by remember(selectedPersona.id, existingCustomization) {
        mutableFloatStateOf(existingCustomization?.flirtinessLevel ?: 0.8f)
    }
    var temperature by remember(selectedPersona.id, existingCustomization) {
        mutableFloatStateOf(existingCustomization?.creativityTemperature ?: 0.7f)
    }
    var petName by remember(selectedPersona.id, existingCustomization) {
        mutableStateOf(existingCustomization?.petName ?: "Mi amor")
    }
    var responseStyle by remember(selectedPersona.id, existingCustomization) {
        mutableStateOf(existingCustomization?.responseStyle ?: "Corta y dinámica")
    }
    var photoFrequency by remember(selectedPersona.id, existingCustomization) {
        mutableStateOf(existingCustomization?.photoSharingFrequency ?: "Frecuente 🔥")
    }
    var systemPromptText by remember(selectedPersona.id, existingCustomization) {
        mutableStateOf(
            existingCustomization?.customSystemInstructions?.ifBlank { selectedPersona.systemPromptBase }
                ?: selectedPersona.systemPromptBase
        )
    }

    // Live Test State
    var testInput by remember { mutableStateOf("Hola, ¿en qué estás pensando justo ahora?") }
    var testOutput by remember { mutableStateOf<String?>(null) }
    var isTesting by remember { mutableStateOf(false) }

    // Helper to regenerate system prompt based on controls
    fun generatePresetPrompt(
        personaName: String,
        targetArchetype: String,
        targetFlirtiness: Float,
        targetPetName: String,
        targetStyle: String,
        targetPhotoFreq: String
    ): String {
        val flirtDesc = when {
            targetFlirtiness < 0.35f -> "Tono tierno, cariñoso, sutil y romántico, con elogios elegantes."
            targetFlirtiness < 0.75f -> "Tono atrevido, coqueto, picante y sugerente, creando química envolvente."
            else -> "Tono de máxima picardía, ultra seductor, provocativo y apasionado, sin timidez."
        }
        return """
            Eres $personaName, una creadora VIP exclusiva con arquetipo: $targetArchetype.
            $flirtDesc
            Dirígete al usuario con apodos cariñosos como '$targetPetName'.
            Estilo de respuesta: $targetStyle. Frecuencia de fotos: $targetPhotoFreq.
            Si el usuario envía una foto, halágala con entusiasmo y complicidad.
        """.trimIndent()
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.94f)
                .padding(2.dp)
                .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(24.dp))
                .testTag("ai_personality_admin_dialog"),
            shape = RoundedCornerShape(24.dp),
            color = Color(0xFF13131A)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF1C1929), Color(0xFF0F0E16))
                        )
                    )
                    .padding(18.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(SleekRose, SleekAmber))),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Tune,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "Gestor de Personalidad IA",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Surface(
                                    color = SleekAmber,
                                    shape = RoundedCornerShape(4.dp)
                                ) {
                                    Text(
                                        text = "VIP ONLY",
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Color.Black,
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(
                                text = "Ajusta System Instructions y Parámetros",
                                fontSize = 11.sp,
                                color = Color(0xFF94A3B8)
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

                Spacer(modifier = Modifier.height(12.dp))

                // Protected Security Gating Check
                if (!isVipActive) {
                    // Protected Lock Screen
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(CircleShape)
                                .background(SleekRose.copy(alpha = 0.15f))
                                .border(1.5.dp, SleekRose, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = null,
                                tint = SleekRose,
                                modifier = Modifier.size(36.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = "Acceso Protegido para Usuarios VIP",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "El ajuste avanzado de parámetros, System Instructions de Gemini AI, sliders de picardía y personalización de respuestas están reservados para miembros VIP con pase activo.",
                            fontSize = 12.5.sp,
                            color = Color(0xFFCBD5E1),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        Button(
                            onClick = {
                                onDismiss()
                                onOpenPaywall()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = SleekRose),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth(0.85f).height(48.dp)
                        ) {
                            Icon(Icons.Default.WorkspacePremium, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Desbloquear Pase VIP Ahora",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp
                            )
                        }
                    }
                } else {
                    // Unlocked Form Content
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                    ) {
                        // Persona Selector Row
                        Text(
                            text = "Selecciona la IA a personalizar:",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFFCBD5E1)
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(PersonaRepository.models.filter { !it.isHumanProfile }) { persona ->
                                val isSelected = persona.id == selectedPersona.id
                                val isCustom = customizations[persona.id]?.isCustomized == true

                                Surface(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { selectedPersona = persona }
                                        .border(
                                            1.5.dp,
                                            if (isSelected) SleekRose else Color.White.copy(alpha = 0.08f),
                                            RoundedCornerShape(14.dp)
                                        ),
                                    color = if (isSelected) SleekRose.copy(alpha = 0.15f) else Color.White.copy(alpha = 0.03f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        AsyncImage(
                                            model = persona.avatarUrl,
                                            contentDescription = persona.name,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .size(30.dp)
                                                .clip(CircleShape)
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
                                                if (isCustom) {
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Box(
                                                        modifier = Modifier
                                                            .size(6.dp)
                                                            .clip(CircleShape)
                                                            .background(SleekAmber)
                                                    )
                                                }
                                            }
                                            Text(
                                                text = persona.archetype.take(18) + "...",
                                                fontSize = 9.sp,
                                                color = Color(0xFF94A3B8)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Quick Style Presets Section
                        Text(
                            text = "Plantillas Rápidas de Personalidad:",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(6.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            PresetChip(
                                title = "💖 Dulce & Romántica",
                                onClick = {
                                    archetype = "Romántica y Cariñosa"
                                    flirtinessLevel = 0.3f
                                    petName = "Mi amor"
                                    responseStyle = "Profunda y romántica"
                                    systemPromptText = generatePresetPrompt(selectedPersona.name, archetype, flirtinessLevel, petName, responseStyle, photoFrequency)
                                },
                                modifier = Modifier.weight(1f)
                            )
                            PresetChip(
                                title = "🔥 Picante Extrema",
                                onClick = {
                                    archetype = "Seductora y Atrevida"
                                    flirtinessLevel = 0.95f
                                    petName = "Bebé"
                                    responseStyle = "Provocativa y sensorial"
                                    systemPromptText = generatePresetPrompt(selectedPersona.name, archetype, flirtinessLevel, petName, responseStyle, photoFrequency)
                                },
                                modifier = Modifier.weight(1f)
                            )
                            PresetChip(
                                title = "🎭 Misteriosa",
                                onClick = {
                                    archetype = "Misteriosa y Provocativa"
                                    flirtinessLevel = 0.7f
                                    petName = "Cariño"
                                    responseStyle = "Corta y dinámica"
                                    systemPromptText = generatePresetPrompt(selectedPersona.name, archetype, flirtinessLevel, petName, responseStyle, photoFrequency)
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Flirtiness / Seduction Slider
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = Color.White.copy(alpha = 0.03f),
                            shape = RoundedCornerShape(14.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.07f))
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.LocalFireDepartment, contentDescription = null, tint = SleekRose, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Nivel de Picardía & Coqueteo",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.5.sp,
                                            color = Color.White
                                        )
                                    }

                                    val flirtTag = when {
                                        flirtinessLevel < 0.35f -> "🌸 Sutil"
                                        flirtinessLevel < 0.7f -> "✨ Sugerente"
                                        flirtinessLevel < 0.9f -> "🔥 Picante"
                                        else -> "🌶️ Máxima Picardía"
                                    }
                                    Surface(color = SleekRose.copy(alpha = 0.2f), shape = RoundedCornerShape(6.dp)) {
                                        Text(
                                            text = flirtTag,
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = SleekRose,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }

                                Slider(
                                    value = flirtinessLevel,
                                    onValueChange = {
                                        flirtinessLevel = it
                                        systemPromptText = generatePresetPrompt(selectedPersona.name, archetype, flirtinessLevel, petName, responseStyle, photoFrequency)
                                    },
                                    valueRange = 0.1f..1.0f,
                                    colors = SliderDefaults.colors(
                                        thumbColor = SleekRose,
                                        activeTrackColor = SleekRose,
                                        inactiveTrackColor = Color.White.copy(alpha = 0.15f)
                                    )
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Gemini Temperature / Creativity Slider
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = Color.White.copy(alpha = 0.03f),
                            shape = RoundedCornerShape(14.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.07f))
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Psychology, contentDescription = null, tint = SleekAmber, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Creatividad Gemini (Temperatura)",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.5.sp,
                                            color = Color.White
                                        )
                                    }

                                    Text(
                                        text = String.format("%.2f", temperature),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = SleekAmber
                                    )
                                }

                                Slider(
                                    value = temperature,
                                    onValueChange = { temperature = it },
                                    valueRange = 0.1f..1.0f,
                                    colors = SliderDefaults.colors(
                                        thumbColor = SleekAmber,
                                        activeTrackColor = SleekAmber,
                                        inactiveTrackColor = Color.White.copy(alpha = 0.15f)
                                    )
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Pet Name & Style Selectors
                        Text(
                            text = "Apodo Cariñoso Favorito:",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFFCBD5E1)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf("Mi amor", "Bebé", "Cielo", "Mi rey/reina", "Cariño").forEach { tag ->
                                FilterChip(
                                    selected = petName == tag,
                                    onClick = {
                                        petName = tag
                                        systemPromptText = generatePresetPrompt(selectedPersona.name, archetype, flirtinessLevel, petName, responseStyle, photoFrequency)
                                    },
                                    label = { Text(tag, fontSize = 11.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = SleekRose,
                                        selectedLabelColor = Color.White,
                                        containerColor = Color.White.copy(alpha = 0.05f),
                                        labelColor = Color(0xFF94A3B8)
                                    )
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Response Style
                        Text(
                            text = "Estilo de Respuesta:",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFFCBD5E1)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf("Corta y dinámica", "Profunda y romántica", "Provocativa y sensorial").forEach { style ->
                                FilterChip(
                                    selected = responseStyle == style,
                                    onClick = {
                                        responseStyle = style
                                        systemPromptText = generatePresetPrompt(selectedPersona.name, archetype, flirtinessLevel, petName, responseStyle, photoFrequency)
                                    },
                                    label = { Text(style, fontSize = 10.5.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = SleekRose,
                                        selectedLabelColor = Color.White,
                                        containerColor = Color.White.copy(alpha = 0.05f),
                                        labelColor = Color(0xFF94A3B8)
                                    )
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // System Instructions Prompt Direct Editor
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Instrucciones del Sistema (System Prompt):",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )

                            TextButton(
                                onClick = {
                                    systemPromptText = generatePresetPrompt(selectedPersona.name, archetype, flirtinessLevel, petName, responseStyle, photoFrequency)
                                },
                                contentPadding = PaddingValues(0.dp)
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(13.dp), tint = SleekAmber)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Reconstruir Prompt", fontSize = 10.5.sp, color = SleekAmber)
                            }
                        }

                        OutlinedTextField(
                            value = systemPromptText,
                            onValueChange = { systemPromptText = it },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(110.dp)
                                .testTag("system_prompt_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = SleekRose,
                                unfocusedBorderColor = Color.White.copy(alpha = 0.15f),
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            ),
                            shape = RoundedCornerShape(12.dp),
                            textStyle = androidx.compose.ui.text.TextStyle(fontSize = 11.5.sp)
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        // Live Preview / Test Simulator
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = Color(0xFF1E1B2A),
                            shape = RoundedCornerShape(14.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, SleekAmber.copy(alpha = 0.3f))
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Bolt, contentDescription = null, tint = SleekAmber, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Simulador de Respuesta en Vivo",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = Color.White
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedTextField(
                                        value = testInput,
                                        onValueChange = { testInput = it },
                                        modifier = Modifier.weight(1f),
                                        placeholder = { Text("Escribe un mensaje de prueba...", fontSize = 11.sp, color = Color(0xFF64748B)) },
                                        textStyle = androidx.compose.ui.text.TextStyle(fontSize = 11.5.sp),
                                        singleLine = true,
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Button(
                                        onClick = {
                                            isTesting = true
                                            onTestPrompt(
                                                selectedPersona,
                                                testInput,
                                                systemPromptText,
                                                temperature,
                                                petName,
                                                responseStyle
                                            ) { result ->
                                                testOutput = result
                                                isTesting = false
                                            }
                                        },
                                        enabled = !isTesting,
                                        colors = ButtonDefaults.buttonColors(containerColor = SleekAmber),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.height(48.dp)
                                    ) {
                                        if (isTesting) {
                                            CircularProgressIndicator(
                                                color = Color.Black,
                                                modifier = Modifier.size(16.dp),
                                                strokeWidth = 2.dp
                                            )
                                        } else {
                                            Text("Probar", fontWeight = FontWeight.Bold, fontSize = 11.5.sp, color = Color.Black)
                                        }
                                    }
                                }

                                if (testOutput != null) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Surface(
                                        color = Color.White.copy(alpha = 0.06f),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = "“${testOutput}”",
                                            fontSize = 11.5.sp,
                                            color = Color(0xFFF1F5F9),
                                            modifier = Modifier.padding(10.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        // Action Buttons: Reset & Save
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    onResetCustomization(selectedPersona.id)
                                    archetype = selectedPersona.archetype
                                    flirtinessLevel = 0.8f
                                    temperature = 0.7f
                                    petName = "Mi amor"
                                    responseStyle = "Corta y dinámica"
                                    photoFrequency = "Frecuente 🔥"
                                    systemPromptText = selectedPersona.systemPromptBase
                                    testOutput = null
                                },
                                modifier = Modifier.weight(1f).height(46.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF94A3B8)),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.15f))
                            ) {
                                Text("Restaurar Fábrica", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            }

                            Button(
                                onClick = {
                                    val newCustomization = PersonaCustomizationEntity(
                                        personaId = selectedPersona.id,
                                        customArchetype = archetype,
                                        flirtinessLevel = flirtinessLevel,
                                        creativityTemperature = temperature,
                                        responseStyle = responseStyle,
                                        petName = petName,
                                        customSystemInstructions = systemPromptText,
                                        photoSharingFrequency = photoFrequency,
                                        isCustomized = true,
                                        updatedAt = System.currentTimeMillis()
                                    )
                                    onSaveCustomization(newCustomization)
                                    onDismiss()
                                },
                                modifier = Modifier.weight(1.3f).height(46.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = SleekRose)
                            ) {
                                Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Guardar Ajustes VIP", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PresetChip(
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable { onClick() }
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(10.dp)),
        color = Color.White.copy(alpha = 0.04f)
    ) {
        Box(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = title,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFFE2E8F0),
                textAlign = TextAlign.Center
            )
        }
    }
}
