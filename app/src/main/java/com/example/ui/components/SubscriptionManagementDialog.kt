package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.database.UserProfileEntity
import com.example.data.models.PaymentTransaction
import com.example.data.models.SubscriptionStatus
import com.example.data.models.SubscriptionTier
import com.example.ui.theme.SleekAmber
import com.example.ui.theme.SleekRose

@Composable
fun SubscriptionManagementDialog(
    userProfile: UserProfileEntity,
    transactions: List<PaymentTransaction>,
    onDismiss: () -> Unit,
    onOpenPaywallChangePlan: () -> Unit,
    onCancelSubscription: () -> Unit,
    onReactivateSubscription: () -> Unit,
    onSubscribeTier: (SubscriptionTier) -> Unit
) {
    var showCancelConfirmation by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableIntStateOf(0) } // 0: Mi Plan & Beneficios, 1: Cambiar Plan, 2: Historial Pagos

    val currentTier = SubscriptionTier.fromId(userProfile.subscriptionTier)
    val isVipActive = userProfile.isSubscriptionActive()

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.92f)
                .padding(4.dp)
                .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(24.dp))
                .testTag("subscription_management_dialog"),
            shape = RoundedCornerShape(24.dp),
            color = Color(0xFF14141B)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color(0xFF1E1C27),
                                Color(0xFF100F15)
                            )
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
                                .background(
                                    Brush.linearGradient(listOf(SleekRose, SleekAmber))
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.WorkspacePremium,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Mi Suscripción VIP",
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp,
                                color = Color.White
                            )
                            Text(
                                text = "FansClub PRO Member",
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

                Spacer(modifier = Modifier.height(14.dp))

                // Navigation Tabs
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White.copy(alpha = 0.05f), RoundedCornerShape(12.dp))
                        .padding(3.dp)
                ) {
                    TabItem(
                        title = "Mi Plan",
                        isSelected = selectedTab == 0,
                        modifier = Modifier.weight(1f),
                        onClick = { selectedTab = 0 }
                    )
                    TabItem(
                        title = "Cambiar Plan",
                        isSelected = selectedTab == 1,
                        modifier = Modifier.weight(1f),
                        onClick = { selectedTab = 1 }
                    )
                    TabItem(
                        title = "Facturación",
                        isSelected = selectedTab == 2,
                        modifier = Modifier.weight(1f),
                        onClick = { selectedTab = 2 }
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Content Views
                when (selectedTab) {
                    0 -> MyPlanContent(
                        userProfile = userProfile,
                        currentTier = currentTier,
                        isVipActive = isVipActive,
                        onChangePlanClick = { selectedTab = 1 },
                        onCancelClick = { showCancelConfirmation = true },
                        onReactivateClick = onReactivateSubscription
                    )
                    1 -> ChangePlanContent(
                        currentTier = currentTier,
                        onSelectTier = { tier ->
                            onSubscribeTier(tier)
                        }
                    )
                    2 -> BillingHistoryContent(
                        userProfile = userProfile,
                        transactions = transactions
                    )
                }
            }
        }
    }

    // Cancel Subscription Confirmation Alert
    if (showCancelConfirmation) {
        AlertDialog(
            onDismissRequest = { showCancelConfirmation = false },
            title = {
                Text(
                    text = "¿Cancelar renovación automática?",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = Color.White
                )
            },
            text = {
                Text(
                    text = "Tu pase continuará activo con todos los privilegios VIP hasta ${userProfile.getFormattedExpiry()}. No se te cobrará en el siguiente ciclo.",
                    fontSize = 13.sp,
                    color = Color(0xFFCBD5E1)
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onCancelSubscription()
                        showCancelConfirmation = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE11D48))
                ) {
                    Text("Confirmar Cancelación", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCancelConfirmation = false }) {
                    Text("Mantener Suscripción", color = Color(0xFF94A3B8))
                }
            },
            containerColor = Color(0xFF1E1C27)
        )
    }
}

@Composable
private fun TabItem(
    title: String,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (isSelected) SleekRose else Color.Transparent)
            .clickable { onClick() }
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = title,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
    }
}

@Composable
private fun MyPlanContent(
    userProfile: UserProfileEntity,
    currentTier: SubscriptionTier,
    isVipActive: Boolean,
    onChangePlanClick: () -> Unit,
    onCancelClick: () -> Unit,
    onReactivateClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        // Active Plan Main Card
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    1.5.dp,
                    if (isVipActive) SleekRose else Color(0xFFEF4444),
                    RoundedCornerShape(18.dp)
                ),
            color = Color.White.copy(alpha = 0.05f),
            shape = RoundedCornerShape(18.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = if (isVipActive) currentTier.displayName else "Sin Suscripción Activa",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                color = if (isVipActive) SleekAmber else Color(0xFFEF4444),
                                shape = RoundedCornerShape(4.dp)
                            ) {
                                Text(
                                    text = if (isVipActive) "VIP ACTIVO" else "EXPIRADO",
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color.Black,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = if (isVipActive) currentTier.priceLabel else "Plan Gratuito",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = SleekRose
                        )
                    }

                    Icon(
                        imageVector = if (isVipActive) Icons.Default.CheckCircle else Icons.Default.Cancel,
                        contentDescription = null,
                        tint = if (isVipActive) Color(0xFF10B981) else Color(0xFFEF4444),
                        modifier = Modifier.size(28.dp)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
                Spacer(modifier = Modifier.height(12.dp))

                // Expiry / Renewal Details
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    DetailItem(
                        label = "Vencimiento / Renovación",
                        value = userProfile.getFormattedExpiry()
                    )
                    DetailItem(
                        label = "Tiempo Restante",
                        value = "${userProfile.getRemainingDays()} días"
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    DetailItem(
                        label = "Estado de Facturación",
                        value = if (userProfile.subscriptionAutoRenew) "Renovación Automática ON" else "Cancelado (No renovará)"
                    )
                    DetailItem(
                        label = "ID Transacción",
                        value = userProfile.lastPaymentTransactionId.ifEmpty { "TX-FREE" }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Active Benefits Section
        Text(
            text = "Beneficios VIP Activos",
            fontWeight = FontWeight.Bold,
            fontSize = 13.5.sp,
            color = Color.White
        )
        Spacer(modifier = Modifier.height(8.dp))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = Color.White.copy(alpha = 0.03f),
            shape = RoundedCornerShape(14.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.06f))
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BenefitRow(title = "Mensajes Ilimitados de Chat", subtitle = "Sin límite de tokens ni esperas con IA")
                BenefitRow(title = "Desbloqueo de Fotos Exclusivas", subtitle = "Visualización completa en alta definición")
                BenefitRow(title = "Chat con Creadores Humanos PRO", subtitle = "Conexiones privadas y directas")
                BenefitRow(title = "Bono Periódico de Créditos VIP", subtitle = "Créditos acreditados directamente a tu cuenta")
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Action Buttons: Change Plan & Cancel
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = onChangePlanClick,
                modifier = Modifier.weight(1f).height(46.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SleekRose)
            ) {
                Icon(Icons.Default.Upgrade, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Cambiar Plan", fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }

            if (userProfile.subscriptionAutoRenew) {
                OutlinedButton(
                    onClick = onCancelClick,
                    modifier = Modifier.weight(1f).height(46.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFFB7185)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFB7185).copy(alpha = 0.4f))
                ) {
                    Text("Cancelar Plan", fontWeight = FontWeight.SemiBold, fontSize = 11.5.sp)
                }
            } else {
                Button(
                    onClick = onReactivateClick,
                    modifier = Modifier.weight(1f).height(46.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981))
                ) {
                    Text("Reactivar Plan", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
private fun ChangePlanContent(
    currentTier: SubscriptionTier,
    onSelectTier: (SubscriptionTier) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Elige un nuevo nivel de suscripción",
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = Color.White
        )

        SubscriptionTierOptionCard(
            tier = SubscriptionTier.WEEKLY,
            isCurrentPlan = currentTier == SubscriptionTier.WEEKLY,
            onSelect = { onSelectTier(SubscriptionTier.WEEKLY) }
        )

        SubscriptionTierOptionCard(
            tier = SubscriptionTier.MONTHLY,
            isCurrentPlan = currentTier == SubscriptionTier.MONTHLY,
            onSelect = { onSelectTier(SubscriptionTier.MONTHLY) }
        )

        SubscriptionTierOptionCard(
            tier = SubscriptionTier.ANNUAL,
            isCurrentPlan = currentTier == SubscriptionTier.ANNUAL,
            onSelect = { onSelectTier(SubscriptionTier.ANNUAL) }
        )
    }
}

@Composable
private fun SubscriptionTierOptionCard(
    tier: SubscriptionTier,
    isCurrentPlan: Boolean,
    onSelect: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onSelect() },
        color = if (isCurrentPlan) SleekRose.copy(alpha = 0.12f) else Color.White.copy(alpha = 0.04f),
        shape = RoundedCornerShape(16.dp),
        border = if (isCurrentPlan) androidx.compose.foundation.BorderStroke(1.5.dp, SleekRose)
                 else if (tier.isPopular) androidx.compose.foundation.BorderStroke(1.dp, SleekAmber)
                 else androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = tier.displayName,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Surface(
                        color = if (tier.isPopular) SleekAmber else SleekRose,
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = tier.badge,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Black,
                            color = if (tier.isPopular) Color.Black else Color.White,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                        )
                    }
                }

                Text(
                    text = tier.priceLabel,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = SleekRose
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            tier.perks.take(3).forEach { perk ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(vertical = 1.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = SleekAmber,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = perk,
                        fontSize = 11.sp,
                        color = Color(0xFFCBD5E1)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = onSelect,
                modifier = Modifier.fillMaxWidth().height(38.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isCurrentPlan) Color.White.copy(alpha = 0.15f) else SleekRose
                )
            ) {
                Text(
                    text = if (isCurrentPlan) "Plan Actual (Renovar)" else "Seleccionar ${tier.displayName}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
private fun BillingHistoryContent(
    userProfile: UserProfileEntity,
    transactions: List<PaymentTransaction>
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = "Historial de Pagos y Transacciones",
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = Color.White
        )

        if (transactions.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxWidth().padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No hay transacciones registradas aún.",
                    color = Color(0xFF94A3B8),
                    fontSize = 12.sp
                )
            }
        } else {
            transactions.forEach { tx ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = Color.White.copy(alpha = 0.04f),
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.06f))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = tx.tier.displayName.ifBlank { "Compra de Créditos" },
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Surface(
                                    color = Color(0xFF10B981).copy(alpha = 0.2f),
                                    shape = RoundedCornerShape(4.dp)
                                ) {
                                    Text(
                                        text = tx.status,
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF10B981),
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(
                                text = "${tx.paymentMethod} • ${tx.transactionId}",
                                fontSize = 10.sp,
                                color = Color(0xFF94A3B8)
                            )
                            Text(
                                text = tx.getFormattedDate(),
                                fontSize = 9.5.sp,
                                color = Color(0xFF64748B)
                            )
                        }

                        Text(
                            text = "$${tx.amount}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = SleekRose
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailItem(label: String, value: String) {
    Column {
        Text(
            text = label,
            fontSize = 10.sp,
            color = Color(0xFF94A3B8)
        )
        Text(
            text = value,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.White
        )
    }
}

@Composable
private fun BenefitRow(title: String, subtitle: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = Icons.Default.CheckCircle,
            contentDescription = null,
            tint = SleekRose,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column {
            Text(
                text = title,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                text = subtitle,
                fontSize = 10.sp,
                color = Color(0xFF94A3B8)
            )
        }
    }
}
