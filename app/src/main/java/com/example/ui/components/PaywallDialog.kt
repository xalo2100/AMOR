package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.models.SubscriptionTier
import com.example.ui.theme.SleekAmber
import com.example.ui.theme.SleekRose

@Composable
fun PaywallDialog(
    isProcessing: Boolean = false,
    onDismiss: () -> Unit,
    onSubscribeTier: (SubscriptionTier) -> Unit,
    onBuyCredits: (Int) -> Unit = {},
    onLoginClick: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0: Subscription, 1: Credits
    var selectedTier by remember { mutableStateOf(SubscriptionTier.MONTHLY) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp)
                .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(28.dp))
                .testTag("paywall_dialog"),
            shape = RoundedCornerShape(28.dp),
            color = Color(0xFF16161D)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF1F1F26),
                                Color(0xFF120817)
                            )
                        )
                    )
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                listOf(SleekRose, SleekAmber)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "VIP",
                        tint = Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Pase de Acceso FansClub VIP",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 20.sp
                    ),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Elige tu nivel de suscripción para chatear sin límites y desbloquear contenido exclusivo.",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = Color(0xFF94A3B8),
                        fontSize = 12.sp
                    ),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Selector: Suscripción PRO vs Paquetes de Créditos
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White.copy(alpha = 0.05f), RoundedCornerShape(12.dp))
                        .padding(3.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selectedTab == 0) SleekRose else Color.Transparent)
                            .clickable { selectedTab = 0 }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Planes Suscripción",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selectedTab == 1) SleekAmber else Color.Transparent)
                            .clickable { selectedTab = 1 }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Paquetes Créditos",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (selectedTab == 1) Color.Black else Color.White
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (selectedTab == 0) {
                    // Planes de Suscripción: Semanal, Mensual y Anual
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SubscriptionPlanCard(
                            tier = SubscriptionTier.WEEKLY,
                            isSelected = selectedTier == SubscriptionTier.WEEKLY,
                            onClick = { selectedTier = SubscriptionTier.WEEKLY }
                        )

                        SubscriptionPlanCard(
                            tier = SubscriptionTier.MONTHLY,
                            isSelected = selectedTier == SubscriptionTier.MONTHLY,
                            onClick = { selectedTier = SubscriptionTier.MONTHLY }
                        )

                        SubscriptionPlanCard(
                            tier = SubscriptionTier.ANNUAL,
                            isSelected = selectedTier == SubscriptionTier.ANNUAL,
                            onClick = { selectedTier = SubscriptionTier.ANNUAL }
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        FeatureRow(text = "Chat 1-a-1 sin censura con Modelos & Creadores")
                        FeatureRow(text = "Fotografías privadas en alta resolución")
                        FeatureRow(text = "+${selectedTier.bonusCredits} Créditos VIP de regalo con este plan")
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = { onSubscribeTier(selectedTier) },
                        enabled = !isProcessing,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("subscribe_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SleekRose
                        )
                    ) {
                        if (isProcessing) {
                            CircularProgressIndicator(
                                color = Color.White,
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Procesando pago seguro...", color = Color.White, fontSize = 13.sp)
                        } else {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = null,
                                    tint = SleekAmber,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Activar ${selectedTier.displayName} (${selectedTier.priceLabel})",
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }
                } else {
                    // Credits Packages
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CreditPackageCard(
                            title = "50 Créditos VIP",
                            subtitle = "Desbloquea 5 fotos/videos provocativos",
                            price = "$2.99",
                            onClick = { onBuyCredits(50) }
                        )

                        CreditPackageCard(
                            title = "150 Créditos VIP",
                            subtitle = "Desbloquea 15 fotos/videos + Chat Creador",
                            price = "$5.99",
                            isBestValue = true,
                            onClick = { onBuyCredits(150) }
                        )

                        CreditPackageCard(
                            title = "500 Créditos Ilimitados",
                            subtitle = "Para fans súper exclusivos y fotos HD",
                            price = "$14.99",
                            onClick = { onBuyCredits(500) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                TextButton(
                    onClick = onLoginClick,
                    modifier = Modifier.testTag("paywall_login_btn")
                ) {
                    Text(
                        text = "Iniciar Sesión / Registrarse",
                        color = Color(0xFFFB7185),
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun SubscriptionPlanCard(
    tier: SubscriptionTier,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(14.dp),
        color = if (isSelected) Color.White.copy(alpha = 0.12f) else Color.White.copy(alpha = 0.04f),
        border = if (isSelected) androidx.compose.foundation.BorderStroke(1.5.dp, SleekRose) 
                 else if (tier.isPopular) androidx.compose.foundation.BorderStroke(1.dp, SleekAmber)
                 else androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = tier.displayName,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Surface(
                        color = if (tier.isPopular) SleekAmber else SleekRose.copy(alpha = 0.8f),
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = tier.badge,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Black,
                            color = if (tier.isPopular) Color.Black else Color.White,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                        )
                    }
                }
                Text(
                    text = "${tier.priceLabel} • +${tier.bonusCredits} Créditos VIP",
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFFF43F5E)
                )
            }

            RadioButton(
                selected = isSelected,
                onClick = onClick,
                colors = RadioButtonDefaults.colors(
                    selectedColor = SleekRose,
                    unselectedColor = Color.White.copy(alpha = 0.4f)
                )
            )
        }
    }
}

@Composable
private fun CreditPackageCard(
    title: String,
    subtitle: String,
    price: String,
    isBestValue: Boolean = false,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(14.dp),
        color = Color.White.copy(alpha = 0.06f),
        border = if (isBestValue) androidx.compose.foundation.BorderStroke(1.5.dp, SleekAmber) else androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Color.White
                    )
                    if (isBestValue) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            color = SleekAmber,
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = "POPULAR",
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.Black,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Text(
                    text = subtitle,
                    fontSize = 11.sp,
                    color = Color(0xFF94A3B8)
                )
            }

            Surface(
                color = SleekRose,
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(
                    text = price,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
private fun FeatureRow(text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Start,
        modifier = Modifier.fillMaxWidth()
    ) {
        Icon(
            imageVector = Icons.Default.Check,
            contentDescription = null,
            tint = SleekRose,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            color = Color.White,
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp)
        )
    }
}



