package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.database.PersonaCustomizationEntity
import com.example.data.models.PersonaModel
import com.example.ui.theme.SleekAmber
import com.example.ui.theme.SleekRose

@Composable
fun PersonaSelectorHeader(
    personas: List<PersonaModel>,
    selectedPersona: PersonaModel,
    onSelectPersona: (PersonaModel) -> Unit,
    customizations: Map<String, PersonaCustomizationEntity> = emptyMap(),
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedCategoryTab by remember { mutableIntStateOf(if (selectedPersona.isHumanProfile) 1 else 0) }

    val filteredPersonas = remember(selectedCategoryTab, personas) {
        if (selectedCategoryTab == 1) {
            personas.filter { it.isHumanProfile }
        } else {
            personas.filter { !it.isHumanProfile }
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
    ) {
        // Tab Selector between Modelos IA and Chat Humano PRO
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .clickable { selectedCategoryTab = 0 },
                shape = RoundedCornerShape(12.dp),
                color = if (selectedCategoryTab == 0) SleekRose.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.04f),
                border = if (selectedCategoryTab == 0) androidx.compose.foundation.BorderStroke(1.dp, SleekRose) else null
            ) {
                Row(
                    modifier = Modifier.padding(vertical = 6.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = if (selectedCategoryTab == 0) SleekRose else Color(0xFF94A3B8),
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Modelos IA",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        ),
                        color = if (selectedCategoryTab == 0) Color.White else Color(0xFF94A3B8)
                    )
                }
            }

            Surface(
                modifier = Modifier
                    .weight(1f)
                    .clickable { selectedCategoryTab = 1 },
                shape = RoundedCornerShape(12.dp),
                color = if (selectedCategoryTab == 1) SleekAmber.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.04f),
                border = if (selectedCategoryTab == 1) androidx.compose.foundation.BorderStroke(1.dp, SleekAmber) else null
            ) {
                Row(
                    modifier = Modifier.padding(vertical = 6.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.People,
                        contentDescription = null,
                        tint = if (selectedCategoryTab == 1) SleekAmber else Color(0xFF94A3B8),
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Humanos VIP",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        ),
                        color = if (selectedCategoryTab == 1) Color.White else Color(0xFF94A3B8)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Surface(
                        color = SleekAmber,
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = "PRO",
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.Black,
                            modifier = Modifier.padding(horizontal = 3.dp, vertical = 1.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(filteredPersonas, key = { it.id }) { persona ->
                val isSelected = persona.id == selectedPersona.id

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .testTag("persona_item_${persona.id}")
                        .clickable { onSelectPersona(persona) }
                ) {
                    Box(modifier = Modifier.size(56.dp)) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                                .background(
                                    if (isSelected) {
                                        Brush.linearGradient(listOf(SleekRose, SleekAmber))
                                    } else {
                                        Brush.linearGradient(listOf(Color.White.copy(alpha = 0.1f), Color.White.copy(alpha = 0.05f)))
                                    }
                                )
                                .padding(if (isSelected) 2.5.dp else 1.dp)
                        ) {
                            val effAvatar = customizations[persona.id]?.getEffectiveAvatar(persona.avatarUrl) ?: persona.avatarUrl
                            AsyncImage(
                                model = effAvatar,
                                contentDescription = persona.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape)
                            )
                        }

                        if (persona.isVerified) {
                            Icon(
                                imageVector = Icons.Default.Verified,
                                contentDescription = "Verificado",
                                tint = SleekAmber,
                                modifier = Modifier
                                    .size(16.dp)
                                    .align(Alignment.TopEnd)
                                    .background(Color.Black, CircleShape)
                            )
                        }

                        // Online green dot
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF22C55E))
                                .border(2.dp, MaterialTheme.colorScheme.background, CircleShape)
                                .align(Alignment.BottomEnd)
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = persona.name,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 11.sp
                        ),
                        color = if (isSelected) SleekRose else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Creator Profile & Social Media Bar for Selected Creator
        if (selectedPersona.bio.isNotBlank() || selectedPersona.instagramHandle.isNotBlank()) {
            Spacer(modifier = Modifier.height(6.dp))
            Surface(
                color = Color.White.copy(alpha = 0.04f),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .border(1.dp, SleekRose.copy(alpha = 0.2f), RoundedCornerShape(14.dp))
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "Perfil Creador VIP: ${selectedPersona.name}",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.5.sp
                                    ),
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.Default.Verified,
                                    contentDescription = null,
                                    tint = SleekAmber,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                            Text(
                                text = selectedPersona.bio,
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                                color = Color(0xFF94A3B8)
                            )
                        }

                        // Share Profile Button
                        Button(
                            onClick = {
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_SUBJECT, "Perfil Creador FansClub VIP - ${selectedPersona.name}")
                                    putExtra(
                                        Intent.EXTRA_TEXT,
                                        "🔥 ¡Sigue a ${selectedPersona.name} en FansClub VIP! 🔥\n\n" +
                                        "✨ ${selectedPersona.bio}\n" +
                                        "📸 Instagram: @${selectedPersona.instagramHandle}\n" +
                                        "🔥 VIP Club: https://${selectedPersona.onlyfansLink}\n" +
                                        "✈️ Telegram: https://${selectedPersona.telegramLink}\n\n" +
                                        "Chatea directo y obtén fotos exclusivas en la App FansClub VIP."
                                    )
                                }
                                context.startActivity(Intent.createChooser(shareIntent, "Compartir Perfil en Redes Sociales..."))
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = SleekRose),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                            modifier = Modifier.height(30.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Compartir", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Social Chips
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (selectedPersona.instagramHandle.isNotBlank()) {
                            SocialChip(
                                label = "IG: @${selectedPersona.instagramHandle}",
                                color = Color(0xFFE1306C),
                                onClick = {
                                    openUrl(context, "https://instagram.com/${selectedPersona.instagramHandle}")
                                }
                            )
                        }

                        if (selectedPersona.onlyfansLink.isNotBlank()) {
                            SocialChip(
                                label = "🔥 OnlyFans",
                                color = Color(0xFF00AFF0),
                                onClick = {
                                    openUrl(context, "https://${selectedPersona.onlyfansLink}")
                                }
                            )
                        }

                        if (selectedPersona.telegramLink.isNotBlank()) {
                            SocialChip(
                                label = "✈️ Telegram",
                                color = Color(0xFF24A1DE),
                                onClick = {
                                    openUrl(context, "https://${selectedPersona.telegramLink}")
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SocialChip(
    label: String,
    color: Color,
    onClick: () -> Unit
) {
    Surface(
        color = color.copy(alpha = 0.2f),
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier
            .clickable { onClick() }
            .border(1.dp, color.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
    ) {
        Text(
            text = label,
            fontSize = 9.5.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
        )
    }
}

private fun openUrl(context: android.content.Context, url: String) {
    try {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        context.startActivity(intent)
    } catch (e: Exception) {
        android.widget.Toast.makeText(context, "Link: $url", android.widget.Toast.LENGTH_SHORT).show()
    }
}



