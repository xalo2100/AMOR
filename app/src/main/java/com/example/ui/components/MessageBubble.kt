package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ui.theme.SleekAmber
import com.example.ui.theme.SleekRose
import com.example.ui.viewmodel.UiChatMessage
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun MessageBubble(
    message: UiChatMessage,
    onUnlockMedia: (Long, Int) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier
) {
    val isUser = message.sender == "USER"
    val alignment = if (isUser) Alignment.CenterEnd else Alignment.CenterStart
    val bubbleColor = if (isUser) SleekRose.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.05f)
    val borderColor = if (isUser) SleekRose.copy(alpha = 0.4f) else Color.White.copy(alpha = 0.08f)
    val textColor = Color(0xFFE2E8F0)

    val shape = if (isUser) {
        RoundedCornerShape(20.dp).copy(bottomEnd = CornerSize(4.dp))
    } else {
        RoundedCornerShape(20.dp).copy(bottomStart = CornerSize(4.dp))
    }

    val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
    val formattedTime = timeFormat.format(Date(message.timestamp))

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp),
        contentAlignment = alignment
    ) {
        Surface(
            color = bubbleColor,
            shape = shape,
            modifier = Modifier
                .widthIn(max = 290.dp)
                .border(1.dp, borderColor, shape)
                .testTag("chat_bubble_${message.id}")
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                // If message contains image attachment/url from bot, human or user
                message.imageUrl?.let { imgUrl ->
                    if (message.isMediaLocked && !message.isMediaUnlocked && !isUser) {
                        // Blurred / Locked Media Container
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(210.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .border(1.dp, SleekRose.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                                .padding(bottom = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            AsyncImage(
                                model = imgUrl,
                                contentDescription = "Media Exclusiva Bloqueada",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .blur(25.dp)
                            )

                            Surface(
                                color = Color.Black.copy(alpha = 0.75f),
                                modifier = Modifier.fillMaxSize()
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                    modifier = Modifier.padding(12.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Lock,
                                        contentDescription = "Bloqueado",
                                        tint = SleekRose,
                                        modifier = Modifier.size(32.dp)
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                     Text(
                                        text = if (message.sender == "HUMAN") "Foto de Pago Creador Humano" else "Foto Exclusiva VIP",
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp
                                        ),
                                        color = Color.White
                                    )
                                    Text(
                                        text = "Reparto de Venta: 70% Creador • 30% Comisión App",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                                        color = SleekAmber
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))

                                    Button(
                                        onClick = { onUnlockMedia(message.id, message.mediaUnlockCost) },
                                        shape = RoundedCornerShape(20.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = SleekRose
                                        ),
                                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Default.Star,
                                                contentDescription = null,
                                                tint = SleekAmber,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = "Desbloquear (${message.mediaUnlockCost} Créditos)",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        // Unlocked or user image
                        AsyncImage(
                            model = imgUrl,
                            contentDescription = "Imagen de chat",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(190.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .padding(bottom = 8.dp)
                        )
                    }
                }

                Text(
                    text = message.text,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 13.5.sp,
                        lineHeight = 19.sp
                    ),
                    color = textColor
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "E2EE Encrypted",
                        tint = Color(0xFF64748B),
                        modifier = Modifier.size(10.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "$formattedTime · ${if (isUser) "E2EE" else if (message.sender == "HUMAN") "Humano VIP · E2EE" else "IA Response · E2EE"}",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                        color = Color(0xFF64748B)
                    )
                }
            }
        }
    }
}


