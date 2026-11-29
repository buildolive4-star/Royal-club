package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.RoyalVibeSeedData
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.RoyalVibeUiState
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/** Screen 17 / 28: Events */
@Composable
fun EventsScreen(
    state: RoyalVibeUiState,
    onBack: () -> Unit,
    onCheckIn: () -> Unit,
    onOpenLuckyWheel: () -> Unit,
    onClaimTask: (String) -> Unit,
    onOpenProfile: () -> Unit
) {
    var tab by remember { mutableStateOf("All") }
    val filtered = remember(state.tasks, tab) {
        if (tab == "All") state.tasks else state.tasks.filter { it.period == tab }
    }

    RoyalBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            RoyalTopBar(
                title = "Events",
                onBack = onBack,
                rightIcon = Icons.Rounded.Person,
                onRightClick = onOpenProfile
            )

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Daily Check-in Banner
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .royalNeonGlow(NeonPink, RoyalPurple, cornerRadius = 22.dp, intensity = 0.8f)
                            .clip(RoundedCornerShape(22.dp))
                            .background(PurpleNeonBrush)
                            .border(1.5.dp, GoldBorderBrush, RoundedCornerShape(22.dp))
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Text("\uD83C\uDF81", fontSize = 38.sp)
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text("Daily Check-in", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                                    Text("Get 500 Coins", color = LuxuryGold, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                                }
                            }
                            GoldGradientButton(
                                text = if (state.isDailyCheckedIn) "Claimed" else "Check In",
                                onClick = onCheckIn,
                                enabled = !state.isDailyCheckedIn
                            )
                        }
                    }
                }

                // Period Tabs
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("All", "Daily", "Weekly", "Special").forEach { t ->
                            val selected = tab == t
                            Royal3DPillButton(
                                text = t,
                                goldStyle = selected,
                                fontSizeSp = 12,
                                onClick = { tab = t },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // Event Missions
                items(filtered) { task ->
                    GlassCard {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(Color(0x447038DB))
                                    .border(1.dp, LuxuryGold.copy(alpha = 0.5f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("\uD83E\uDE99", fontSize = 22.sp)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(task.title, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text(
                                    text = "${task.progress}/${task.target} • +${task.rewardCoins} Coins",
                                    color = LuxuryGold,
                                    fontSize = 12.sp
                                )
                            }
                            if (task.isClaimed) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = "Claimed", tint = EmeraldOnline, modifier = Modifier.size(28.dp))
                            } else {
                                Royal3DPillButton(
                                    text = "Go",
                                    goldStyle = false,
                                    fontSizeSp = 12,
                                    onClick = { onClaimTask(task.id) }
                                )
                            }
                        }
                    }
                }

                // Lucky Wheel Banner
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .royalNeonGlow(LuxuryGold, NeonPink, cornerRadius = 20.dp, intensity = 0.9f)
                            .clip(RoundedCornerShape(20.dp))
                            .background(Brush.horizontalGradient(listOf(Color(0xFF8325D9), Color(0xFFFF3877))))
                            .border(1.5.dp, GoldBorderBrush, RoundedCornerShape(20.dp))
                            .clickable(onClick = onOpenLuckyWheel)
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("\uD83C\uDFAE Lucky Wheel Game", style = MaterialTheme.typography.titleLarge.copy(color = LuxuryGold))
                                Text("Spin & Win Exciting Rewards!", color = Color.White, fontSize = 13.sp)
                            }
                            Image(
                                painter = painterResource(R.drawable.sticker_lucky_wheel),
                                contentDescription = "Lucky Wheel Game",
                                modifier = Modifier.size(56.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

private data class WheelSlice(
    val title: String,
    val shortLabel: String,
    val emoji: String,
    val coins: Long,
    val sliceColor: Color
)

/** Screen 18 / 29: Lucky Wheel Game (1st Stage Background + Interactive 3D Spin Wheel + 2nd Bottom Sticker) */
@Composable
fun LuckyWheelScreen(
    state: RoyalVibeUiState,
    onBack: () -> Unit,
    onSpinComplete: (String, Long) -> Unit,
    onOpenEvents: () -> Unit
) {
    val slices = remember {
        listOf(
            WheelSlice("500 Coins", "500", "\uD83E\uDE99", 500L, Color(0xFFD81B43)),
            WheelSlice("Free Gift", "Gift", "\uD83C\uDF81", 150L, Color(0xFF7B2FF7)),
            WheelSlice("VIP Pass", "VIP", "\uD83D\uDC51", 500L, Color(0xFFE09F1F)),
            WheelSlice("100 Coins", "100", "\u2B50", 100L, Color(0xFF531AB8)),
            WheelSlice("250 Coins", "250", "\uD83D\uDC8E", 250L, Color(0xFF0A84E3)),
            WheelSlice("Mega 2,500", "2.5K", "\uD83C\uDFC6", 2500L, Color(0xFF10A36C)),
            WheelSlice("Rose x5", "Rose", "\uD83C\uDF39", 80L, Color(0xFFE02B8A)),
            WheelSlice("1,000 Coins", "1,000", "\uD83D\uDCB0", 1000L, Color(0xFFD96414))
        )
    }

    var targetRotation by remember { mutableFloatStateOf(0f) }
    var isSpinning by remember { mutableStateOf(false) }
    var pendingPrizeIndex by remember { mutableIntStateOf(0) }
    var wonSliceDialog by remember { mutableStateOf<WheelSlice?>(null) }
    var insufficientAlert by remember { mutableStateOf(false) }

    val canPaidSpin = state.luckyWheelChances > 0 || state.wallet.totalCoins >= 100L

    val animatedRotation by animateFloatAsState(
        targetValue = targetRotation,
        animationSpec = tween(durationMillis = 3200, easing = CubicBezierEasing(0.12f, 0.88f, 0.22f, 1f)),
        finishedListener = {
            if (isSpinning) {
                isSpinning = false
                val won = slices[pendingPrizeIndex]
                wonSliceDialog = won
                onSpinComplete(won.title, won.coins)
            }
        },
        label = "wheel_spin"
    )

    val infinite = rememberInfiniteTransition(label = "wheel_glow_anim")
    val bulbPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 2f,
        animationSpec = infiniteRepeatable(tween(700, easing = LinearEasing)),
        label = "bulbs"
    )
    val stickerFloat by infinite.animateFloat(
        initialValue = -4f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "sticker_float"
    )
    val stickerTilt by infinite.animateFloat(
        initialValue = -4f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(tween(2400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "sticker_tilt"
    )
    val density = LocalDensity.current.density

    fun startSpin() {
        if (isSpinning) return
        if (!canPaidSpin) {
            insufficientAlert = true
            return
        }
        val nextIdx = Random.nextInt(slices.size)
        pendingPrizeIndex = nextIdx
        isSpinning = true
        // Slice center in Canvas coords is (nextIdx * 45 - 67.5); align it cleanly to top pointer (-90 deg)
        val desiredAngleMod = (360f - (nextIdx * 45f + 22.5f)) % 360f
        val currentMod = ((targetRotation % 360f) + 360f) % 360f
        var delta = desiredAngleMod - currentMod
        if (delta <= 0f) delta += 360f
        targetRotation += (360f * 6f) + delta
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgMidnight)
    ) {
        // 1st Uploaded Background Image (Royal Stage + Curtains + Crown + Coins + Gift Boxes + Podium)
        Image(
            painter = painterResource(R.drawable.bg_lucky_wheel_stage),
            contentDescription = "Lucky Wheel Royal Stage",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        // Subtle vignette to keep wheel & top controls crisp
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0x990A041C), Color(0x3D12062E), Color(0x5512062E), Color(0x990A041C))
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Bar: 3D Back | "Lucky Wheel" Pill | 3D Coin Balance
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .royalNeonGlow(NeonPink, RoyalPurple, cornerRadius = 22.dp, intensity = 0.9f)
                        .clip(CircleShape)
                        .background(Brush.verticalGradient(listOf(Color(0xFF5A25C2), Color(0xFF1F0A4A))))
                        .border(1.3.dp, GoldBorderBrush, CircleShape)
                        .clickable(onClick = onBack)
                        .testTag("lucky_wheel_back"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }

                Box(
                    modifier = Modifier
                        .royalNeonGlow(LuxuryGold, NeonPink, cornerRadius = 20.dp, intensity = 0.85f)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Brush.verticalGradient(listOf(Color(0xDD3D1682), Color(0xEE180838))))
                        .border(1.4.dp, GoldBorderBrush, RoundedCornerShape(20.dp))
                        .padding(horizontal = 18.dp, vertical = 7.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "\uD83C\uDFAE Lucky Wheel",
                        color = LuxuryGold,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp
                    )
                }

                Box(
                    modifier = Modifier
                        .royalNeonGlow(LuxuryGold, Color(0xFFFF9800), cornerRadius = 18.dp, intensity = 0.85f)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0xCC1B0B3D))
                        .border(1.2.dp, GoldBorderBrush, RoundedCornerShape(18.dp))
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "\uD83E\uDE99 %,d".format(state.wallet.totalCoins),
                        color = LuxuryGold,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(Modifier.height(6.dp))

            // Free Chances / Spin Cost Banner
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .royalNeonGlow(RoyalPurple, NeonPink, cornerRadius = 16.dp, intensity = 0.7f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xBB190A3B))
                        .border(1.dp, GoldBorderBrush, RoundedCornerShape(16.dp))
                        .padding(horizontal = 14.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = if (state.luckyWheelChances > 0)
                            "\uD83C\uDF81 Free Spins Left: ${state.luckyWheelChances}"
                        else "\uD83E\uDE99 100 Coins / Spin",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
                if (state.lastWheelPrize != null) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xAA0A3B28))
                            .border(1.dp, EmeraldOnline, RoundedCornerShape(16.dp))
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = "\u2728 Won: ${state.lastWheelPrize}",
                            color = EmeraldOnline,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            // Top Pointer Triangle Arrow (gold + ruby jewel)
            Canvas(
                modifier = Modifier
                    .size(34.dp, 26.dp)
                    .rotate(if (isSpinning) ((bulbPhase - 1f) * 8f) else 0f)
            ) {
                val outer = Path().apply {
                    moveTo(size.width / 2f, size.height)
                    lineTo(0f, 0f)
                    lineTo(size.width, 0f)
                    close()
                }
                drawPath(outer, LuxuryGold)
                val inner = Path().apply {
                    moveTo(size.width / 2f, size.height - 5.dp.toPx())
                    lineTo(6.dp.toPx(), 3.dp.toPx())
                    lineTo(size.width - 6.dp.toPx(), 3.dp.toPx())
                    close()
                }
                drawPath(inner, NeonPink)
            }

            // 8-Segment 3D Glowing Interactive Spinning Wheel with 16 Chasing Rim Bulbs
            Box(
                modifier = Modifier
                    .size(288.dp)
                    .royalNeonGlow(LuxuryGold, NeonPink, cornerRadius = 144.dp, intensity = 1.05f),
                contentAlignment = Alignment.Center
            ) {
                // Static outer golden bezel + chasing neon lights
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val outerRadius = size.minDimension / 2f
                    drawCircle(
                        brush = Brush.radialGradient(listOf(Color(0x99FFD36A), Color(0x44FF4FAD), Color.Transparent)),
                        radius = outerRadius
                    )
                    drawCircle(
                        brush = Brush.sweepGradient(listOf(Color(0xFFFFF3B0), LuxuryGold, Color(0xFFD98700), LuxuryGold, Color(0xFFFFF3B0))),
                        radius = outerRadius - 6.dp.toPx(),
                        style = Stroke(width = 14.dp.toPx())
                    )
                    val bulbRingR = outerRadius - 6.dp.toPx()
                    val onOdd = bulbPhase.toInt() % 2 == 0
                    for (i in 0 until 16) {
                        val a = Math.toRadians(i * 22.5)
                        val bx = center.x + bulbRingR * cos(a).toFloat()
                        val by = center.y + bulbRingR * sin(a).toFloat()
                        val lit = (i % 2 == 0) == onOdd
                        drawCircle(
                            color = if (lit) Color(0xFFFFF8CC) else Color(0xFF9C4D00),
                            radius = if (lit) 4.2.dp.toPx() else 3.dp.toPx(),
                            center = Offset(bx, by)
                        )
                    }
                }

                // Rotating 8-Slice Wheel + Slice Labels
                Box(
                    modifier = Modifier
                        .size(258.dp)
                        .rotate(animatedRotation),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val sweep = 360f / slices.size
                        slices.forEachIndexed { idx, slice ->
                            drawArc(
                                color = slice.sliceColor,
                                startAngle = idx * sweep - 90f,
                                sweepAngle = sweep,
                                useCenter = true,
                                topLeft = Offset.Zero,
                                size = Size(size.width, size.height)
                            )
                            drawArc(
                                color = LuxuryGold,
                                startAngle = idx * sweep - 90f,
                                sweepAngle = sweep,
                                useCenter = true,
                                style = Stroke(width = 2.6.dp.toPx())
                            )
                        }
                        drawCircle(
                            color = LuxuryGold,
                            radius = size.minDimension / 2f,
                            style = Stroke(width = 4.dp.toPx())
                        )
                    }

                    slices.forEachIndexed { idx, slice ->
                        val angleDeg = idx * 45.0 - 67.5
                        val angleRad = Math.toRadians(angleDeg)
                        val radiusDp = 82.0
                        val dx = (radiusDp * cos(angleRad)).dp
                        val dy = (radiusDp * sin(angleRad)).dp
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .align(Alignment.Center)
                                .offset(x = dx, y = dy)
                                .rotate((idx * 45f) + 22.5f)
                        ) {
                            Text(text = slice.emoji, fontSize = 18.sp)
                            Text(
                                text = slice.shortLabel,
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1
                            )
                        }
                    }
                }

                // Center 3D Glowing Golden SPIN Dome Button
                Box(
                    modifier = Modifier
                        .size(82.dp)
                        .royalNeonGlow(LuxuryGold, NeonPink, cornerRadius = 41.dp, intensity = 1.1f)
                        .clip(CircleShape)
                        .background(Color(0xFF7A4500))
                        .padding(bottom = 4.dp)
                        .clickable(enabled = !isSpinning) { startSpin() }
                        .testTag("lucky_wheel_center_spin"),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    listOf(Color(0xFFFFFBE0), Color(0xFFFFD36A), Color(0xFFE08B00))
                                )
                            )
                            .border(2.5.dp, Color(0xFFFFF7CC), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = if (isSpinning) "..." else "SPIN",
                                color = PrimaryDark,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 19.sp
                            )
                            if (!isSpinning) {
                                Text(
                                    text = if (state.luckyWheelChances > 0) "FREE" else "100\uD83E\uDE99",
                                    color = Color(0xFF5A189A),
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 9.sp
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // 3D Glowing Action Row: Big "SPIN & WIN" Gold Button + "Events" Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                GoldGradientButton(
                    text = if (isSpinning) "Spinning..." else if (state.luckyWheelChances > 0) "Free Spin Now!" else "Spin (100 Coins)",
                    leadingEmoji = "\uD83C\uDFB0",
                    onClick = { startSpin() },
                    enabled = !isSpinning,
                    modifier = Modifier.weight(1f),
                    testTag = "lucky_wheel_spin_button"
                )
                Royal3DPillButton(
                    text = "Events",
                    goldStyle = false,
                    icon = Icons.Rounded.EmojiEvents,
                    fontSizeSp = 12,
                    onClick = onOpenEvents
                )
            }

            Spacer(Modifier.height(8.dp))

            // 2nd Uploaded Sticker at Bottom Over Stage Podium ("Lucky Wheel - Spin & Win Exciting Rewards!")
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        rotationY = stickerTilt
                        translationY = stickerFloat * density
                        cameraDistance = 16f * density
                    }
                    .clickable(enabled = !isSpinning) { startSpin() }
                    .testTag("lucky_wheel_bottom_sticker"),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.sticker_lucky_wheel),
                    contentDescription = "Lucky Wheel Spin & Win Exciting Rewards",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(214.dp)
                )
            }
        }
    }

    // Winning Celebration Dialog
    wonSliceDialog?.let { won ->
        AlertDialog(
            onDismissRequest = { wonSliceDialog = null },
            containerColor = PrimaryDark,
            titleContentColor = LuxuryGold,
            textContentColor = TextPrimary,
            title = {
                Text("\uD83C\uDF89 Royal Jackpot Win!", fontWeight = FontWeight.ExtraBold)
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(text = won.emoji, fontSize = 52.sp)
                    Text(
                        text = won.title,
                        color = LuxuryGold,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 22.sp
                    )
                    Text(
                        text = "+${won.coins} Coins added to your Royal Wallet!",
                        color = EmeraldOnline,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center
                    )
                }
            },
            confirmButton = {
                Royal3DPillButton(
                    text = "Collect & Spin!",
                    goldStyle = true,
                    onClick = { wonSliceDialog = null }
                )
            }
        )
    }

    if (insufficientAlert) {
        AlertDialog(
            onDismissRequest = { insufficientAlert = false },
            containerColor = PrimaryDark,
            titleContentColor = LuxuryGold,
            textContentColor = TextPrimary,
            title = { Text("Need More Coins") },
            text = { Text("Free spins are used up and each spin costs 100 Coins. Claim Daily Check-in in Events or recharge coins in Wallet!") },
            confirmButton = {
                Royal3DPillButton(
                    text = "Open Events",
                    goldStyle = true,
                    onClick = {
                        insufficientAlert = false
                        onOpenEvents()
                    }
                )
            },
            dismissButton = {
                TextButton(onClick = { insufficientAlert = false }) {
                    Text("Close", color = TextSecondary)
                }
            }
        )
    }
}

/** Screen 30 (Image 3): Task Center */
@Composable
fun TaskCenterScreen(
    state: RoyalVibeUiState,
    onBack: () -> Unit,
    onClaimTask: (String) -> Unit
) {
    var period by remember { mutableStateOf("Daily") }
    val filtered = state.tasks.filter { it.period == period }
    val claimableTotal = state.tasks.filter { !it.isClaimed }.sumOf { it.rewardCoins }

    RoyalBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            RoyalTopBar(title = "Task Center", onBack = onBack)

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .background(PurpleNeonBrush)
                            .border(1.5.dp, GoldBorderBrush, RoundedCornerShape(22.dp))
                            .padding(18.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("\uD83D\uDCCB", fontSize = 36.sp)
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text("Complete Tasks", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                                Text("Earn More Coins!", color = LuxuryGold, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }
                        }
                    }
                }

                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Daily", "Weekly", "Special").forEach { tab ->
                            val selected = period == tab
                            Surface(
                                onClick = { period = tab },
                                shape = RoundedCornerShape(18.dp),
                                color = if (selected) RoyalPurple else GlassSurface,
                                border = BorderStroke(1.dp, if (selected) LuxuryGold else GlassBorderPurple),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 9.dp)) {
                                    Text(tab, color = Color.White, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium)
                                }
                            }
                        }
                    }
                }

                items(filtered) { task ->
                    GlassCard {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(task.title, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Spacer(Modifier.height(2.dp))
                                Text("Get ${task.rewardCoins} Coins  •  ${task.progress}/${task.target}", color = LuxuryGold, fontSize = 12.sp)
                            }
                            if (task.isClaimed) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = "Done", tint = EmeraldOnline, modifier = Modifier.size(30.dp))
                            } else {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(if (task.progress >= task.target) GoldLinearBrush else PurpleNeonBrush)
                                        .clickable { onClaimTask(task.id) }
                                        .padding(horizontal = 16.dp, vertical = 8.dp)
                                ) {
                                    Text(
                                        text = if (task.progress >= task.target) "Claim" else "Go",
                                        color = if (task.progress >= task.target) PrimaryDark else Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    GlassCard(goldBorder = true) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("Total Rewards Available", color = TextSecondary, fontSize = 12.sp)
                                Text("%,d Coins".format(claimableTotal), color = LuxuryGold, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
                            }
                            Text("\uD83C\uDF81", fontSize = 36.sp)
                        }
                    }
                }
            }
        }
    }
}

/** Screen 24 (23 in Image 3): Achievements */
@Composable
fun AchievementsScreen(
    state: RoyalVibeUiState,
    onBack: () -> Unit
) {
    var filter by remember { mutableStateOf("All") }
    val itemsList = remember(filter) {
        if (filter == "All") RoyalVibeSeedData.achievements
        else RoyalVibeSeedData.achievements.filter { it.category == filter }
    }

    RoyalBackground(showPalaceGlow = true) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            RoyalTopBar(title = "My Achievements", onBack = onBack)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("\uD83C\uDFC6", fontSize = 62.sp)
                Text("${state.user.username} \uD83D\uDC51", color = LuxuryGold, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text("Total Achievements: 42", color = TextSecondary, fontSize = 13.sp)
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("All", "Gifts", "Social", "Activity").forEach { tab ->
                        val active = filter == tab
                        Surface(
                            onClick = { filter = tab },
                            shape = RoundedCornerShape(18.dp),
                            color = if (active) RoyalPurple else GlassSurface,
                            border = BorderStroke(1.dp, if (active) LuxuryGold else GlassBorderPurple),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 8.dp)) {
                                Text(tab, color = Color.White, fontSize = 12.sp, fontWeight = if (active) FontWeight.Bold else FontWeight.Medium)
                            }
                        }
                    }
                }
            }

            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(itemsList) { badge ->
                    GlassCard(goldBorder = badge.unlocked) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(badge.emoji, fontSize = 32.sp)
                            Spacer(Modifier.height(6.dp))
                            Text(badge.title, color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                            Text(badge.levelText, color = LuxuryGold, fontSize = 11.sp)
                        }
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(PurpleNeonBrush)
                    .border(1.dp, GoldBorderBrush, RoundedCornerShape(18.dp))
                    .padding(14.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("\u2B50 Keep Going! You are Amazing!", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}
