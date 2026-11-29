package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.RoyalVibeSeedData
import com.example.model.CoinPackage
import com.example.model.PaymentStatus
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.RoyalVibeUiState

/** Branded Top Header shared across Wallet, Recharge, and Settings */
@Composable
fun RoyalVibeMemberTopBar(
    onBack: () -> Unit,
    rightIcon: ImageVector,
    rightContentDescription: String,
    onRightClick: () -> Unit,
    badgeCount: Int = 0
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier
                .size(46.dp)
                .royalNeonGlow(RoyalPurple, NeonPink, 23.dp, 0.7f)
                .shadow(10.dp, CircleShape, ambientColor = LuxuryGold, spotColor = NeonPink)
                .clip(CircleShape)
                .background(Brush.verticalGradient(listOf(Color(0xCC4B1D93), Color(0xDD1A0B3B))))
                .border(1.4.dp, GoldBorderBrush, CircleShape)
                .testTag("top_back_button")
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Back",
                tint = Color.White
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.img_crown_sticker),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(30.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "Royal Vibe",
                    color = LuxuryGold,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontStyle = FontStyle.Italic
                )
            }
            Text(
                text = "— Premium Member —",
                color = Color(0xFFFFE58F),
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.8.sp
            )
        }

        Box(modifier = Modifier.size(48.dp), contentAlignment = Alignment.Center) {
            IconButton(
                onClick = onRightClick,
                modifier = Modifier
                    .size(46.dp)
                    .royalNeonGlow(RoyalPurple, NeonPink, 23.dp, 0.7f)
                    .shadow(10.dp, CircleShape, ambientColor = LuxuryGold, spotColor = NeonPink)
                    .clip(CircleShape)
                    .background(Brush.verticalGradient(listOf(Color(0xCC4B1D93), Color(0xDD1A0B3B))))
                    .border(1.4.dp, GoldBorderBrush, CircleShape)
            ) {
                Icon(
                    imageVector = rightIcon,
                    contentDescription = rightContentDescription,
                    tint = Color.White
                )
            }
            if (badgeCount > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = (-1).dp, y = 1.dp)
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(LiveCrimson)
                        .border(1.dp, Color.White, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = badgeCount.coerceAtMost(9).toString(),
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}

/** Screen 14: My Wallet (Winged Hero Balance, Add Money & Redeem Coins, History, Treasure Promo) */
@Composable
fun WalletScreen(
    state: RoyalVibeUiState,
    onBack: () -> Unit,
    onOpenRecharge: () -> Unit,
    onRequestWithdrawal: (Long, String) -> Unit,
    onShowMessage: (String) -> Unit,
    onOpenNotifications: () -> Unit = {},
    onOpenExplore: () -> Unit = onOpenRecharge
) {
    var activeHistoryFilter by remember { mutableStateOf("All") }
    var showAllTransactions by remember { mutableStateOf(false) }
    var showWithdrawDialog by remember { mutableStateOf(false) }
    var showBreakdownDialog by remember { mutableStateOf(false) }

    val unreadNotifications = remember(state.notifications) {
        state.notifications.count { it.isUnread }
    }
    val pendingApprovals = remember(state.paymentRequests) {
        state.paymentRequests.count {
            it.status == PaymentStatus.PENDING || it.status == PaymentStatus.VERIFYING
        }
    }

    RoyalBackground(showPalaceGlow = true) {
        Column(modifier = Modifier.fillMaxSize()) {
            RoyalVibeMemberTopBar(
                onBack = onBack,
                rightIcon = Icons.Rounded.Notifications,
                rightContentDescription = "Notifications",
                onRightClick = onOpenNotifications,
                badgeCount = unreadNotifications
            )

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 108.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Ornate Winged Hero Balance Card
                item {
                    WingedWalletHeroCard(
                        balance = state.wallet.totalCoins,
                        onClick = { showBreakdownDialog = true }
                    )
                }

                // Side-by-Side 3D Glowing Action Cards: Add Money | Redeem Coins
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Add Money -> Opens Recharge Screen
                        Wallet3DActionCard(
                            title = "Add Money",
                            subtitle = "Recharge Wallet",
                            isGold = false,
                            iconContent = {
                                Icon(
                                    imageVector = Icons.Rounded.AccountBalanceWallet,
                                    contentDescription = "Add Money",
                                    tint = LuxuryGold,
                                    modifier = Modifier.size(34.dp)
                                )
                            },
                            onClick = onOpenRecharge,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("wallet_add_money_button")
                        )

                        // Redeem Coins -> Opens Withdrawal / Redeem Flow
                        Wallet3DActionCard(
                            title = "Redeem Coins",
                            subtitle = "Get Exclusive Benefits",
                            isGold = true,
                            iconContent = {
                                Image(
                                    painter = painterResource(R.drawable.gift_02_open),
                                    contentDescription = "Redeem Coins",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.size(38.dp)
                                )
                            },
                            onClick = { showWithdrawDialog = true },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("wallet_redeem_button")
                        )
                    }
                }

                // Pending Dummy Approval Alert Pill if any
                if (pendingApprovals > 0) {
                    item {
                        GlassCard(
                            goldBorder = true,
                            cornerRadius = 18.dp,
                            onClick = onOpenRecharge
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.VerifiedUser, null, tint = LuxuryGold, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = "$pendingApprovals Dummy Payment Approval pending • Tap to review",
                                    color = LuxuryGold,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(Icons.AutoMirrored.Rounded.ArrowForward, null, tint = LuxuryGold, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }

                // Transaction History Section Header
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .royalNeonGlow(RoyalPurple, NeonPink, 18.dp, 0.55f)
                            .clip(RoundedCornerShape(18.dp))
                            .background(
                                Brush.horizontalGradient(listOf(Color(0xCC2C1162), Color(0xCC4B1B8E), Color(0xCC280F56)))
                            )
                            .border(1.2.dp, GoldBorderBrush, RoundedCornerShape(18.dp))
                            .clickable { showAllTransactions = !showAllTransactions }
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.History, null, tint = LuxuryGold, modifier = Modifier.size(22.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Transaction History",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = if (showAllTransactions) "Show Less" else "View All",
                                color = LuxuryGold,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                            Spacer(Modifier.width(4.dp))
                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, null, tint = LuxuryGold, modifier = Modifier.size(16.dp))
                        }
                    }
                }

                // Quick Category Filter Pills when viewing all
                if (showAllTransactions) {
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(listOf("All", "Transaction", "Gift", "Income", "Withdrawal")) { cat ->
                                val selected = activeHistoryFilter == cat
                                Royal3DPillButton(
                                    text = cat,
                                    goldStyle = selected,
                                    onClick = { activeHistoryFilter = cat }
                                )
                            }
                        }
                    }
                }

                // Individual 3D Glowing Transaction Capsule Rows
                val filteredHistory = if (activeHistoryFilter == "All") {
                    state.walletHistory
                } else {
                    state.walletHistory.filter { it.category == activeHistoryFilter }
                }
                val visibleHistory = if (showAllTransactions) filteredHistory else filteredHistory.take(5)

                items(visibleHistory, key = { it.id }) { entry ->
                    WalletTransactionPillRow(entry = entry)
                }

                // Bottom Treasure Promo Banner: More Coins More Entertainment
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .royalNeonGlow(NeonPink, LuxuryGold, 22.dp, 0.85f)
                            .clip(RoundedCornerShape(22.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color(0xEE2B0E63), Color(0xEE5B1FA8), Color(0xEE351073))
                                )
                            )
                            .border(1.4.dp, GoldBorderBrush, RoundedCornerShape(22.dp))
                            .clickable(onClick = onOpenExplore)
                            .padding(horizontal = 12.dp, vertical = 12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AnimatedGlowingSticker(
                                resId = R.drawable.gift_10_treasure_chest,
                                contentDescription = "Treasure Chest",
                                size = 64.dp,
                                glowColor = LuxuryGold,
                                secondaryGlow = NeonPink
                            )
                            Spacer(Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "More Coins",
                                    color = Color(0xFFFFE58F),
                                    fontWeight = FontWeight.ExtraBold,
                                    fontStyle = FontStyle.Italic,
                                    fontSize = 15.sp
                                )
                                Text(
                                    text = "More Entertainment",
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontStyle = FontStyle.Italic,
                                    fontSize = 14.sp
                                )
                            }
                            Royal3DPillButton(
                                text = "Explore Now >",
                                goldStyle = true,
                                fontSizeSp = 12,
                                onClick = onOpenExplore
                            )
                        }
                    }
                }
            }
        }
    }

    if (showBreakdownDialog) {
        AlertDialog(
            onDismissRequest = { showBreakdownDialog = false },
            containerColor = PrimaryDark,
            titleContentColor = LuxuryGold,
            textContentColor = TextPrimary,
            title = { Text("Wallet Breakdown") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        WalletSubBox("Gift Income", "%,d".format(state.wallet.giftIncomeCoins), NeonPink, Modifier.weight(1f))
                        WalletSubBox("Purchased", "%,d".format(state.wallet.purchasedCoins), RoyalPurple, Modifier.weight(1f))
                        WalletSubBox("Bonus", "%,d".format(state.wallet.bonusCoins), LuxuryGold, Modifier.weight(1f))
                    }
                    Text(
                        text = "Tip: Tap Add Money to recharge coins or Redeem Coins to withdraw Gift Income via UPI.",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showBreakdownDialog = false }) {
                    Text("Close", color = LuxuryGold, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    if (showWithdrawDialog) {
        var amountStr by remember { mutableStateOf("1000") }
        var upiId by remember { mutableStateOf("darshan@okaxis") }
        AlertDialog(
            onDismissRequest = { showWithdrawDialog = false },
            containerColor = PrimaryDark,
            titleContentColor = LuxuryGold,
            textContentColor = TextPrimary,
            title = { Text("Redeem / Withdraw Coins") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Redeemable Gift Income: %,d Coins".format(state.wallet.giftIncomeCoins),
                        color = TextSecondary,
                        fontSize = 13.sp
                    )
                    OutlinedTextField(
                        value = amountStr,
                        onValueChange = { if (it.all { c -> c.isDigit() }) amountStr = it },
                        label = { Text("Coins to Redeem") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = upiId,
                        onValueChange = { upiId = it },
                        label = { Text("Verified UPI ID") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                GoldGradientButton(
                    text = "Redeem Now",
                    onClick = {
                        val amt = amountStr.toLongOrNull() ?: 0L
                        onRequestWithdrawal(amt, upiId.ifBlank { "darshan@okaxis" })
                        showWithdrawDialog = false
                    }
                )
            },
            dismissButton = {
                TextButton(onClick = { showWithdrawDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun WingedWalletHeroCard(
    balance: Long,
    onClick: () -> Unit
) {
    val infinite = rememberInfiniteTransition(label = "wallet_wings")
    val shimmer by infinite.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(tween(1600, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "shimmer"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(172.dp)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        // Winged Gold & Amethyst Frame behind the balance card
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Soft central violet-gold spotlight
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0x669C42F5), Color(0x33FFD36A), Color.Transparent)
                ),
                radius = w * 0.48f * shimmer,
                center = Offset(w * 0.5f, h * 0.5f)
            )

            // Left & Right Golden Wings
            listOf(-1f, 1f).forEach { dir ->
                val anchorX = if (dir < 0f) w * 0.14f else w * 0.86f
                for (feather in 0..4) {
                    val spreadY = h * (0.18f + feather * 0.13f)
                    val tipX = anchorX + dir * (36.dp.toPx() - feather * 4.dp.toPx())
                    val tipY = h * (0.10f + feather * 0.14f)
                    val path = Path().apply {
                        moveTo(anchorX, spreadY)
                        quadraticTo(
                            anchorX + dir * 24.dp.toPx(),
                            spreadY - 12.dp.toPx(),
                            tipX,
                            tipY
                        )
                        quadraticTo(
                            anchorX + dir * 16.dp.toPx(),
                            spreadY + 12.dp.toPx(),
                            anchorX,
                            spreadY + 11.dp.toPx()
                        )
                        close()
                    }
                    drawPath(
                        path = path,
                        brush = Brush.linearGradient(
                            listOf(Color(0xFFFFF4B8), LuxuryGold, Color(0xFFB36B00))
                        )
                    )
                }
                // Amethyst gem on each wing shoulder
                drawCircle(
                    brush = Brush.radialGradient(listOf(Color(0xFFE5A4FF), Color(0xFF7038DB))),
                    radius = 7.dp.toPx(),
                    center = Offset(anchorX - dir * 2.dp.toPx(), h * 0.25f)
                )
                drawCircle(
                    color = Color(0xFFFFF4B8),
                    radius = 7.dp.toPx(),
                    center = Offset(anchorX - dir * 2.dp.toPx(), h * 0.25f),
                    style = Stroke(width = 1.5.dp.toPx())
                )
            }
        }

        // Inner Gold-Bordered Royal Balance Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 8.dp)
                .royalNeonGlow(LuxuryGold, NeonPink, 26.dp, 0.9f)
                .clip(RoundedCornerShape(26.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xEE3C177D), Color(0xF51B0B3F), Color(0xEE2B0E61))
                    )
                )
                .border(2.dp, GoldBorderBrush, RoundedCornerShape(26.dp))
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "My Wallet",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .royalNeonGlow(LuxuryGold, Color(0xFFFF9800), 27.dp, 0.9f)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(listOf(Color(0xFFFFF3B0), LuxuryGold, Color(0xFFC47B00)))
                            )
                            .border(2.dp, Color(0xFFFFFBE0), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(R.drawable.img_crown_sticker),
                            contentDescription = "Coin Crown",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                    Spacer(Modifier.width(14.dp))
                    Text(
                        text = "%,d".format(balance),
                        color = Color.White,
                        fontSize = 36.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.5.sp
                    )
                }
                Spacer(Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(GoldLinearBrush)
                        .border(1.dp, Color(0xFFFFF8D6), RoundedCornerShape(16.dp))
                        .padding(horizontal = 22.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = "Available Balance",
                        color = PrimaryDark,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}

@Composable
private fun Wallet3DActionCard(
    title: String,
    subtitle: String,
    isGold: Boolean,
    iconContent: @Composable () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(20.dp)
    Box(
        modifier = modifier
            .royalNeonGlow(
                glowColor = if (isGold) LuxuryGold else NeonPink,
                secondaryColor = if (isGold) Color(0xFFFF9800) else RoyalPurple,
                cornerRadius = 20.dp,
                intensity = 0.95f
            )
            .clip(shape)
            .background(if (isGold) Color(0xFF7D4800) else Color(0xFF2D0A6A))
            .padding(bottom = 4.dp)
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(
                    if (isGold) {
                        Brush.verticalGradient(listOf(Color(0xFFFFF2A8), Color(0xFFFFC947), Color(0xFFE58C00)))
                    } else {
                        Brush.verticalGradient(listOf(Color(0xFFB55EFF), Color(0xFF7024DC), Color(0xFF47129A)))
                    }
                )
                .border(1.4.dp, Color(0xCCFFF8DC), shape)
                .padding(horizontal = 12.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            iconContent()
            Spacer(Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = if (isGold) PrimaryDark else Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    color = if (isGold) Color(0xFF3D2200) else Color(0xFFE7DAFF),
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 10.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun WalletTransactionPillRow(entry: com.example.model.WalletHistoryItem) {
    val (icon, iconTint, badgeBg) = when (entry.category) {
        "Income" -> Triple(Icons.Rounded.PlayArrow, Color.White, Color(0xFFE040FB))
        "Gift" -> Triple(Icons.Rounded.CardGiftcard, LuxuryGold, Color(0xFF9C27B0))
        "Withdrawal" -> Triple(Icons.Rounded.WorkspacePremium, Color(0xFFE8C8FF), Color(0xFF5D2BB8))
        else -> Triple(Icons.Rounded.MonetizationOn, PrimaryDark, LuxuryGold)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .royalNeonGlow(RoyalPurple, NeonPink, 22.dp, 0.52f)
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.horizontalGradient(listOf(Color(0xDE240E4E), Color(0xE8160836), Color(0xDE270E55)))
            )
            .border(1.2.dp, GoldBorderBrush, RoundedCornerShape(22.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(badgeBg)
                    .border(1.2.dp, Color(0xFFFFF2B8), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(21.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = entry.title,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = entry.subtitle,
                    color = TextSecondary,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(8.dp))
            Text(
                text = "${entry.amountText} \uD83E\uDE99",
                color = if (entry.isCredit) Color(0xFF4DFF9E) else Color(0xFFFF5E7E),
                fontWeight = FontWeight.ExtraBold,
                fontSize = 14.sp
            )
            Spacer(Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(if (entry.isCredit) EmeraldOnline else Color(0xFF2CC877)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = "Settled",
                    tint = Color.White,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

@Composable
private fun WalletSubBox(title: String, value: String, accent: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0x88140C2E))
            .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(title, color = TextSecondary, fontSize = 11.sp)
        Spacer(Modifier.height(3.dp))
        Text(value, color = accent, fontWeight = FontWeight.Bold, fontSize = 15.sp)
    }
}

/** Screen 15: Recharge + Dummy Payment Gateway & Approval Center */
@Composable
fun RechargeScreen(
    state: RoyalVibeUiState,
    onBack: () -> Unit,
    onSubmitPayment: (CoinPackage, String, String) -> String,
    onSimulateAutoApprove: (String) -> Unit,
    onApprovePayment: (String) -> Unit,
    onRejectPayment: (String) -> Unit,
    onDismissApprovalSheet: () -> Unit,
    onOpenHome: () -> Unit = onBack
) {
    var activeTab by remember { mutableStateOf("Packages") }
    var selectedPack by remember {
        mutableStateOf(RoyalVibeSeedData.coinPackages.getOrElse(1) { RoyalVibeSeedData.coinPackages.first() })
    }
    var paymentMethod by remember { mutableStateOf("UPI") }
    var payerDetail by remember { mutableStateOf("darshan@okaxis") }
    var showCheckoutDialog by remember { mutableStateOf(false) }

    val pendingCount = state.paymentRequests.count {
        it.status == PaymentStatus.PENDING || it.status == PaymentStatus.VERIFYING
    }
    val activeRequest = state.paymentRequests.find { it.id == state.activePaymentRequestId }

    val paymentMethodOptions = remember {
        listOf(
            "UPI" to "UPI",
            "PhonePe" to "पे",
            "Paytm" to "paytm",
            "Google Pay" to "G",
            "Debit / Credit Card" to "CARD",
            "Net Banking" to "BANK",
            "Wallet" to "WALLET",
            "Other UPI Apps" to "OTHER"
        )
    }

    RoyalBackground(showPalaceGlow = true) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            RoyalVibeMemberTopBar(
                onBack = onBack,
                rightIcon = Icons.Rounded.Home,
                rightContentDescription = "Home",
                onRightClick = onOpenHome
            )

            // Tab Switch: Coin Packs | Approvals (Dummy Gateway)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                listOf("Packages" to "Recharge Plans", "Approvals" to "Approvals ($pendingCount)").forEach { (key, label) ->
                    val selected = activeTab == key
                    Royal3DPillButton(
                        text = label,
                        goldStyle = selected,
                        fontSizeSp = 12,
                        onClick = { activeTab = key },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            if (activeTab == "Packages") {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 6.dp, bottom = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Hero Spotlight Banner (Avatar + Crown + 3 Golden Benefit Checks)
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .royalNeonGlow(NeonPink, LuxuryGold, 22.dp, 0.7f)
                                .clip(RoundedCornerShape(22.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(Color(0xAA3A147A), Color(0xCC21094E), Color(0xAA4D158A))
                                    )
                                )
                                .border(1.4.dp, GoldBorderBrush, RoundedCornerShape(22.dp))
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Left Royal Spotlight Portrait
                                Box(
                                    modifier = Modifier
                                        .size(106.dp)
                                        .royalNeonGlow(LuxuryGold, NeonPink, 53.dp, 0.8f)
                                        .clip(CircleShape)
                                        .background(
                                            Brush.radialGradient(listOf(Color(0xFF9C42F5), Color(0xFF280B54)))
                                        )
                                        .border(2.2.dp, GoldBorderBrush, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Image(
                                        painter = painterResource(R.drawable.img_avatar_queen),
                                        contentDescription = "Royal Benefits",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(3.dp)
                                            .clip(CircleShape)
                                    )
                                }

                                Spacer(Modifier.width(12.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        AnimatedGlowingSticker(
                                            resId = R.drawable.img_crown_sticker,
                                            contentDescription = "Crown",
                                            size = 32.dp
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = "Recharge Now &\nEnjoy More Benefits!",
                                            color = Color(0xFFFFE58F),
                                            fontWeight = FontWeight.ExtraBold,
                                            fontStyle = FontStyle.Italic,
                                            fontSize = 15.sp,
                                            lineHeight = 18.sp
                                        )
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    listOf(
                                        "Get Exclusive Content",
                                        "Unlock Premium Features",
                                        "Enjoy Non-Stop Entertainment"
                                    ).forEach { benefit ->
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.padding(vertical = 2.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(16.dp)
                                                    .clip(CircleShape)
                                                    .background(GoldLinearBrush),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Check,
                                                    contentDescription = null,
                                                    tint = PrimaryDark,
                                                    modifier = Modifier.size(12.dp)
                                                )
                                            }
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                text = benefit,
                                                color = Color.White,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Select Recharge Plan Section (2 rows x 3 columns)
                    item {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 16.dp)
                                    .royalNeonGlow(LuxuryGold, NeonPink, 22.dp, 0.72f)
                                    .clip(RoundedCornerShape(22.dp))
                                    .background(
                                        Brush.verticalGradient(listOf(Color(0xDD270C57), Color(0xEB150734)))
                                    )
                                    .border(1.5.dp, GoldBorderBrush, RoundedCornerShape(22.dp))
                                    .padding(start = 10.dp, end = 10.dp, top = 26.dp, bottom = 12.dp)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    RoyalVibeSeedData.coinPackages.chunked(3).forEach { rowPacks ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            rowPacks.forEach { pack ->
                                                val isSelected = selectedPack.id == pack.id
                                                val isPopular = pack.tag != null
                                                RechargePlanGridCard(
                                                    pack = pack,
                                                    selected = isSelected,
                                                    highlightedPopular = isPopular,
                                                    onSelect = { selectedPack = pack },
                                                    onRechargeClick = {
                                                        selectedPack = pack
                                                        showCheckoutDialog = true
                                                    },
                                                    modifier = Modifier.weight(1f)
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // Overlapping Section Pill Header
                            SectionCrownPillHeader(
                                title = "Select Recharge Plan",
                                modifier = Modifier.align(Alignment.TopCenter)
                            )
                        }
                    }

                    // Payment Methods Section (3-column grid)
                    item {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 16.dp)
                                    .royalNeonGlow(RoyalPurple, NeonPink, 22.dp, 0.65f)
                                    .clip(RoundedCornerShape(22.dp))
                                    .background(
                                        Brush.verticalGradient(listOf(Color(0xDD270C57), Color(0xEB150734)))
                                    )
                                    .border(1.4.dp, GoldBorderBrush, RoundedCornerShape(22.dp))
                                    .padding(start = 10.dp, end = 10.dp, top = 26.dp, bottom = 12.dp)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    paymentMethodOptions.chunked(3).forEach { rowMethods ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            rowMethods.forEach { (methodName, code) ->
                                                val active = paymentMethod == methodName
                                                PaymentMethodPill(
                                                    title = methodName,
                                                    badgeCode = code,
                                                    selected = active,
                                                    onClick = {
                                                        paymentMethod = methodName
                                                        payerDetail = when (methodName) {
                                                            "Debit / Credit Card" -> "4242 •••• •••• 4242"
                                                            "Net Banking" -> "HDFC Test Bank"
                                                            "Wallet" -> "RoyalPay Wallet"
                                                            else -> "darshan@okaxis"
                                                        }
                                                    },
                                                    modifier = Modifier.weight(1f)
                                                )
                                            }
                                            repeat(3 - rowMethods.size) {
                                                Spacer(modifier = Modifier.weight(1f))
                                            }
                                        }
                                    }
                                }
                            }

                            SectionCrownPillHeader(
                                title = "Payment Methods",
                                modifier = Modifier.align(Alignment.TopCenter)
                            )
                        }
                    }
                }

                // Bottom Giant Glowing 3D CTA Bar flanked by Gift Stickers
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AnimatedGlowingSticker(
                        resId = R.drawable.gift_09_pink_bow,
                        contentDescription = null,
                        size = 44.dp
                    )
                    Spacer(Modifier.width(6.dp))
                    GoldGradientButton(
                        text = "Recharge Now  •  ₹%,d  >".format(selectedPack.priceInr),
                        leadingEmoji = "\u26A1",
                        onClick = { showCheckoutDialog = true },
                        modifier = Modifier.weight(1f),
                        testTag = "recharge_now_cta"
                    )
                    Spacer(Modifier.width(6.dp))
                    AnimatedGlowingSticker(
                        resId = R.drawable.gift_12_special_gift,
                        contentDescription = null,
                        size = 44.dp
                    )
                }
            } else {
                // Payment Approval Queue & Status Log
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 16.dp),
                    contentPadding = PaddingValues(vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        GlassCard(goldBorder = true) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.AdminPanelSettings, null, tint = LuxuryGold, modifier = Modifier.size(28.dp))
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text("Payment Approval Console (Dummy)", color = LuxuryGold, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text("Approve, auto-verify, or reject payment requests below.", color = TextSecondary, fontSize = 11.sp)
                                }
                            }
                        }
                    }

                    items(state.paymentRequests, key = { it.id }) { req ->
                        DummyPaymentRequestCard(
                            request = req,
                            onSimulateAutoApprove = { onSimulateAutoApprove(req.id) },
                            onApprove = { onApprovePayment(req.id) },
                            onReject = { onRejectPayment(req.id) }
                        )
                    }
                }
            }
        }
    }

    // Step 1: Dummy Checkout Confirmation Dialog
    if (showCheckoutDialog) {
        AlertDialog(
            onDismissRequest = { showCheckoutDialog = false },
            containerColor = PrimaryDark,
            titleContentColor = LuxuryGold,
            textContentColor = TextPrimary,
            title = { Text("Dummy Payment Checkout") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Plan: %,d Coins (+%,d Bonus)\nAmount: ₹%,d via %s".format(
                            selectedPack.coins, selectedPack.bonusCoins, selectedPack.priceInr, paymentMethod
                        ),
                        color = TextPrimary,
                        fontSize = 13.sp
                    )
                    OutlinedTextField(
                        value = payerDetail,
                        onValueChange = { payerDetail = it },
                        label = { Text("Test UPI ID / Card / Bank Ref") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = "Creates a test transaction in Pending state for instant or auto approval.",
                        color = TextSecondary,
                        fontSize = 11.sp
                    )
                }
            },
            confirmButton = {
                GoldGradientButton(
                    text = "Submit Payment",
                    onClick = {
                        onSubmitPayment(selectedPack, paymentMethod, payerDetail)
                        showCheckoutDialog = false
                        activeTab = "Approvals"
                    }
                )
            },
            dismissButton = {
                TextButton(onClick = { showCheckoutDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }

    // Step 2: Live Approval Modal immediately after submitting dummy payment
    if (activeRequest != null) {
        AlertDialog(
            onDismissRequest = onDismissApprovalSheet,
            containerColor = PrimaryDark,
            titleContentColor = LuxuryGold,
            textContentColor = TextPrimary,
            title = { Text("Payment Approval (${activeRequest.orderRef})") },
            text = {
                DummyPaymentRequestCard(
                    request = activeRequest,
                    onSimulateAutoApprove = { onSimulateAutoApprove(activeRequest.id) },
                    onApprove = { onApprovePayment(activeRequest.id) },
                    onReject = { onRejectPayment(activeRequest.id) }
                )
            },
            confirmButton = {
                TextButton(onClick = onDismissApprovalSheet) {
                    Text("Done", color = LuxuryGold, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
private fun SectionCrownPillHeader(title: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .royalNeonGlow(LuxuryGold, NeonPink, 18.dp, 0.7f)
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.horizontalGradient(listOf(Color(0xFF39127C), Color(0xFF6B22C8), Color(0xFF39127C)))
            )
            .border(1.4.dp, GoldBorderBrush, RoundedCornerShape(18.dp))
            .padding(horizontal = 16.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(R.drawable.img_crown_sticker),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = title,
            color = Color(0xFFFFE58F),
            fontWeight = FontWeight.ExtraBold,
            fontStyle = FontStyle.Italic,
            fontSize = 14.sp
        )
    }
}

@Composable
private fun RechargePlanGridCard(
    pack: CoinPackage,
    selected: Boolean,
    highlightedPopular: Boolean,
    onSelect: () -> Unit,
    onRechargeClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeGlow = selected || highlightedPopular
    Box(modifier = modifier) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp)
                .then(
                    if (activeGlow) Modifier.royalNeonGlow(LuxuryGold, NeonPink, 16.dp, if (selected) 0.95f else 0.55f)
                    else Modifier
                )
                .clip(RoundedCornerShape(16.dp))
                .background(
                    Brush.verticalGradient(
                        if (selected) listOf(Color(0xAA6A25C9), Color(0xCC2C0F66))
                        else listOf(Color(0x883A1478), Color(0xBB19093C))
                    )
                )
                .border(
                    width = if (selected) 2.dp else 1.2.dp,
                    brush = if (selected) GoldBorderBrush else Brush.linearGradient(listOf(Color(0xAAFFD36A), Color(0x669C6BFF))),
                    shape = RoundedCornerShape(16.dp)
                )
                .clickable(onClick = onSelect)
                .padding(horizontal = 6.dp, vertical = 10.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    StackedGoldCoinsIcon(size = 30.dp)
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "₹%,d".format(pack.priceInr),
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp,
                        maxLines = 1
                    )
                }
                Spacer(Modifier.height(3.dp))
                Text(
                    text = "Get %,d Coins".format(pack.coins),
                    color = Color(0xFFFFE699),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(7.dp))
                // Mini 3D Gold Recharge Pill
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF8C5100))
                        .padding(bottom = 2.dp)
                        .clickable(onClick = onRechargeClick)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(GoldLinearBrush)
                            .border(1.dp, Color(0xFFFFF8D6), RoundedCornerShape(12.dp))
                            .padding(vertical = 5.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Recharge",
                            color = PrimaryDark,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }

        if (highlightedPopular) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Brush.horizontalGradient(listOf(Color(0xFFFF2E63), Color(0xFFD50032))))
                    .border(1.dp, LuxuryGold, RoundedCornerShape(10.dp))
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "Most Popular",
                    color = Color.White,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}

@Composable
private fun StackedGoldCoinsIcon(size: Dp) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        // Left coin stack
        for (i in 0..3) {
            val y = h * (0.72f - i * 0.13f)
            drawOval(
                color = Color(0xFFB36B00),
                topLeft = Offset(w * 0.08f, y + 1.5.dp.toPx()),
                size = Size(w * 0.44f, h * 0.18f)
            )
            drawOval(
                brush = Brush.horizontalGradient(listOf(Color(0xFFFFF3B0), LuxuryGold, Color(0xFFE08E00))),
                topLeft = Offset(w * 0.08f, y),
                size = Size(w * 0.44f, h * 0.18f)
            )
        }
        // Right taller coin stack
        for (i in 0..4) {
            val y = h * (0.76f - i * 0.12f)
            drawOval(
                color = Color(0xFFB36B00),
                topLeft = Offset(w * 0.44f, y + 1.5.dp.toPx()),
                size = Size(w * 0.46f, h * 0.18f)
            )
            drawOval(
                brush = Brush.horizontalGradient(listOf(Color(0xFFFFF8CC), LuxuryGold, Color(0xFFD48000))),
                topLeft = Offset(w * 0.44f, y),
                size = Size(w * 0.46f, h * 0.18f)
            )
        }
    }
}

@Composable
private fun PaymentMethodPill(
    title: String,
    badgeCode: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .height(44.dp)
            .then(
                if (selected) Modifier.royalNeonGlow(LuxuryGold, NeonPink, 14.dp, 0.85f)
                else Modifier
            )
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) Color(0xAA4D1E96) else Color(0xB81E0B42))
            .border(
                width = if (selected) 1.6.dp else 1.dp,
                brush = if (selected) GoldBorderBrush else Brush.linearGradient(listOf(Color(0x66FFD36A), Color(0x44BA9CFF))),
                shape = RoundedCornerShape(14.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        when (badgeCode) {
            "PhonePe" -> Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF5F259F)),
                contentAlignment = Alignment.Center
            ) {
                Text("\u092A\u0947", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
            }
            "paytm" -> Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color.White)
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("Paytm", color = Color(0xFF002970), fontSize = 8.sp, fontWeight = FontWeight.ExtraBold)
            }
            "G" -> Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF1A73E8)),
                contentAlignment = Alignment.Center
            ) {
                Text("G", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
            }
            "CARD" -> Icon(Icons.Rounded.CreditCard, null, tint = Color(0xFF4FC3F7), modifier = Modifier.size(19.dp))
            "BANK" -> Icon(Icons.Rounded.AccountBalance, null, tint = Color(0xFF81D4FA), modifier = Modifier.size(19.dp))
            "WALLET" -> Icon(Icons.Rounded.AccountBalanceWallet, null, tint = Color(0xFF29B6F6), modifier = Modifier.size(19.dp))
            "OTHER" -> Icon(Icons.Rounded.PlayArrow, null, tint = Color(0xFF00E676), modifier = Modifier.size(20.dp))
            else -> Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.sweepGradient(listOf(Color(0xFFFF6F00), Color(0xFF00C853), Color(0xFF2979FF), Color(0xFFFF6F00)))
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text("U", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
            }
        }
        Spacer(Modifier.width(5.dp))
        Text(
            text = title,
            color = if (selected) LuxuryGold else Color.White,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 2,
            lineHeight = 11.sp,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun DummyPaymentRequestCard(
    request: com.example.model.DummyPaymentRequest,
    onSimulateAutoApprove: () -> Unit,
    onApprove: () -> Unit,
    onReject: () -> Unit
) {
    val (statusLabel, statusColor) = when (request.status) {
        PaymentStatus.PENDING -> "Pending Approval" to LuxuryGold
        PaymentStatus.VERIFYING -> "Verifying Gateway..." to Color(0xFF7BE8FF)
        PaymentStatus.APPROVED -> "Approved • Credited" to EmeraldOnline
        PaymentStatus.REJECTED -> "Rejected" to LiveCrimson
    }

    GlassCard(goldBorder = request.status == PaymentStatus.PENDING) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(request.orderRef, color = LuxuryGold, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(statusColor.copy(alpha = 0.2f))
                        .border(1.dp, statusColor, RoundedCornerShape(10.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(statusLabel, color = statusColor, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }

            Text(
                text = "${request.packTitle} (+${request.bonusCoins} Bonus) • ₹${request.amountInr}",
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
            Text(
                text = "${request.method} • ${request.payerDetail} • ${request.timestamp}",
                color = TextSecondary,
                fontSize = 11.sp
            )

            if (request.status == PaymentStatus.VERIFYING) {
                LinearProgressIndicator(
                    color = LuxuryGold,
                    trackColor = Color(0x44FFFFFF),
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(6.dp))
                )
            }

            if (request.status == PaymentStatus.PENDING) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onReject,
                        border = BorderStroke(1.dp, LiveCrimson),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Reject", color = LiveCrimson, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = onSimulateAutoApprove,
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1.2f)
                    ) {
                        Text("Auto (2s)", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = onApprove,
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldOnline),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1.2f)
                    ) {
                        Text("Approve ✓", color = PrimaryDark, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }
}

/** Screen 16: VIP Center */
@Composable
fun VipCenterScreen(
    state: RoyalVibeUiState,
    onBack: () -> Unit,
    onActivateTier: (com.example.model.VipTierInfo) -> Unit
) {
    var showSvip by remember { mutableStateOf(false) }
    val tiers = if (showSvip) RoyalVibeSeedData.svipTiers else RoyalVibeSeedData.vipTiers
    var selectedTier by remember(showSvip) {
        mutableStateOf(
            if (showSvip) tiers.getOrElse((state.user.svipLevel - 1).coerceAtLeast(0)) { tiers.first() }
            else tiers.getOrElse((state.user.vipLevel - 1).coerceAtLeast(0)) { tiers.first() }
        )
    }

    RoyalBackground(showPalaceGlow = true) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            RoyalTopBar(title = "VIP Center", onBack = onBack)

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // VIP / SVIP Toggle
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Surface(
                            onClick = { showSvip = false },
                            shape = RoundedCornerShape(18.dp),
                            color = if (!showSvip) RoyalPurple else GlassSurface,
                            border = BorderStroke(1.5.dp, if (!showSvip) LuxuryGold else GlassBorderPurple),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 12.dp)) {
                                Text("\uD83D\uDC51 VIP (1–10)", color = LuxuryGold, fontWeight = FontWeight.Bold)
                            }
                        }
                        Surface(
                            onClick = { showSvip = true },
                            shape = RoundedCornerShape(18.dp),
                            color = if (showSvip) RoyalPurple else GlassSurface,
                            border = BorderStroke(1.5.dp, if (showSvip) NeonPink else GlassBorderPurple),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 12.dp)) {
                                Text("\uD83D\uDC8E SVIP (1–10)", color = NeonPink, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // Winged Crest Showcase
                item {
                    GlassCard(goldBorder = true) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(22.dp))
                                    .background(if (showSvip) PurpleNeonBrush else GoldLinearBrush)
                                    .padding(horizontal = 24.dp, vertical = 10.dp)
                            ) {
                                Text(
                                    text = "\uD83D\uDC51 ${selectedTier.title}",
                                    color = if (showSvip) Color.White else PrimaryDark,
                                    style = MaterialTheme.typography.displaySmall
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = "Current Status: VIP ${state.user.vipLevel} • SVIP ${state.user.svipLevel}",
                                color = TextSecondary,
                                fontSize = 13.sp
                            )
                            Spacer(Modifier.height(12.dp))
                            Text("Enjoy Exclusive Privileges", color = LuxuryGold, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(10.dp))
                            selectedTier.perks.forEach { perk ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Rounded.CheckCircle, null, tint = LuxuryGold, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(10.dp))
                                    Text(perk, color = TextPrimary, fontSize = 14.sp)
                                }
                            }
                            Spacer(Modifier.height(14.dp))
                            LinearProgressIndicator(
                                progress = { (state.user.vipXp.toFloat() / state.user.vipNextXp.toFloat()).coerceIn(0f, 1f) },
                                color = LuxuryGold,
                                trackColor = Color(0x44FFFFFF),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp))
                            )
                            Spacer(Modifier.height(6.dp))
                            Text("${state.user.vipXp} / ${state.user.vipNextXp} XP", color = TextSecondary, fontSize = 12.sp)
                        }
                    }
                }

                // Tier Selector Pills 1..10
                item {
                    Text("Select Tier Level", color = TextPrimary, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(tiers) { tier ->
                            val isSel = tier.title == selectedTier.title
                            Surface(
                                onClick = { selectedTier = tier },
                                shape = RoundedCornerShape(14.dp),
                                color = if (isSel) RoyalPurple else GlassSurface,
                                border = BorderStroke(1.dp, if (isSel) LuxuryGold else GlassBorderPurple)
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                ) {
                                    Text(tier.title, color = LuxuryGold, fontWeight = FontWeight.Bold)
                                    Text("${tier.costCoins} \uD83E\uDE99", color = TextSecondary, fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }

                item {
                    GoldGradientButton(
                        text = "Upgrade to ${selectedTier.title} (${selectedTier.costCoins} Coins)",
                        leadingEmoji = "\uD83D\uDC51",
                        onClick = { onActivateTier(selectedTier) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
