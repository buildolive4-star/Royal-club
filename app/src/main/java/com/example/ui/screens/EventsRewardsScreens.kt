package com.example.ui.screens

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.RoyalVibeSeedData
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.RoyalVibeUiState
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
                            Surface(
                                onClick = { tab = t },
                                shape = RoundedCornerShape(18.dp),
                                color = if (selected) RoyalPurple else GlassSurface,
                                border = BorderStroke(1.dp, if (selected) LuxuryGold else GlassBorderPurple),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 8.dp)) {
                                    Text(t, color = Color.White, fontSize = 12.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium)
                                }
                            }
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
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(PurpleNeonBrush)
                                        .clickable { onClaimTask(task.id) }
                                        .padding(horizontal = 16.dp, vertical = 7.dp)
                                ) {
                                    Text("Go", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }

                // Lucky Wheel Banner
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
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
                                Text("Lucky Wheel", style = MaterialTheme.typography.titleLarge.copy(color = LuxuryGold))
                                Text("Win Big Rewards & Jackpots!", color = Color.White, fontSize = 13.sp)
                            }
                            Text("\uD83C\uDFA1", fontSize = 38.sp)
                        }
                    }
                }
            }
        }
    }
}

/** Screen 18 / 29: Lucky Wheel */
@Composable
fun LuckyWheelScreen(
    state: RoyalVibeUiState,
    onBack: () -> Unit,
    onSpinComplete: (String, Long) -> Unit,
    onOpenEvents: () -> Unit
) {
    val prizes = remember {
        listOf(
            "1,000 Coins" to 1000L,
            "Rose x5" to 50L,
            "500 Coins" to 500L,
            "Diamond Ring" to 500L,
            "250 Coins" to 250L,
            "Sports Car" to 1000L,
            "100 Coins" to 100L,
            "Royal Jackpot" to 2500L
        )
    }

    var targetRotation by remember { mutableFloatStateOf(0f) }
    var isSpinning by remember { mutableStateOf(false) }
    var pendingPrizeIndex by remember { mutableIntStateOf(0) }

    val animatedRotation by animateFloatAsState(
        targetValue = targetRotation,
        animationSpec = tween(durationMillis = 2600, easing = CubicBezierEasing(0.15f, 0.85f, 0.25f, 1f)),
        finishedListener = {
            if (isSpinning) {
                isSpinning = false
                val (label, coins) = prizes[pendingPrizeIndex]
                onSpinComplete(label, coins)
            }
        },
        label = "wheel_spin"
    )

    RoyalBackground(showPalaceGlow = true) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            RoyalTopBar(
                title = "Lucky Wheel",
                onBack = onBack,
                rightText = "\uD83E\uDE99 %,d".format(state.wallet.totalCoins),
                onRightClick = {}
            )

            Text(
                text = "Try Your Luck & Win Amazing Rewards!",
                color = LuxuryGold,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 24.dp)
            )
            Spacer(Modifier.height(16.dp))

            // Pointer Triangle
            Canvas(modifier = Modifier.size(28.dp, 22.dp)) {
                val path = Path().apply {
                    moveTo(size.width / 2f, size.height)
                    lineTo(0f, 0f)
                    lineTo(size.width, 0f)
                    close()
                }
                drawPath(path, LuxuryGold)
            }

            // 8-Segment Spinning Wheel
            Box(
                modifier = Modifier.size(292.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .rotate(animatedRotation)
                ) {
                    val segColors = listOf(
                        Color(0xFF7038DB), Color(0xFFB88632),
                        Color(0xFFD92B8A), Color(0xFF4B1FA3),
                        Color(0xFF9C42F5), Color(0xFFD99326),
                        Color(0xFFE03E9E), Color(0xFF5D2BB8)
                    )
                    val sweep = 360f / prizes.size
                    prizes.forEachIndexed { idx, _ ->
                        drawArc(
                            color = segColors[idx % segColors.size],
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
                            style = Stroke(width = 3.dp.toPx())
                        )
                    }
                    drawCircle(
                        color = LuxuryGold,
                        radius = size.minDimension / 2f,
                        style = Stroke(width = 8.dp.toPx())
                    )
                }

                // Prize Emoji Labels around ring
                val emojis = listOf("\uD83D\uDC51", "\uD83C\uDF39", "\uD83E\uDE99", "\uD83D\uDC8D", "\uD83C\uDF81", "\uD83C\uDFCE\uFE0F", "\u2B50", "\uD83D\uDC8E")
                Box(modifier = Modifier.fillMaxSize().rotate(animatedRotation)) {
                    emojis.forEachIndexed { i, emoji ->
                        val angleRad = Math.toRadians((i * 45.0 - 67.5))
                        val dx = (96.0 * kotlin.math.cos(angleRad)).dp
                        val dy = (96.0 * kotlin.math.sin(angleRad)).dp
                        Text(
                            text = emoji,
                            fontSize = 22.sp,
                            modifier = Modifier
                                .align(Alignment.Center)
                                .offset(x = dx, y = dy)
                        )
                    }
                }

                // Center Spin Button
                Box(
                    modifier = Modifier
                        .size(84.dp)
                        .clip(CircleShape)
                        .background(GoldLinearBrush)
                        .border(3.dp, Color(0xFFFFF4CC), CircleShape)
                        .clickable(enabled = !isSpinning) {
                            if (!isSpinning) {
                                val nextIdx = Random.nextInt(prizes.size)
                                pendingPrizeIndex = nextIdx
                                isSpinning = true
                                val extraSpins = 360f * 5
                                targetRotation += extraSpins + (360f - nextIdx * 45f)
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isSpinning) "..." else "Spin",
                        color = PrimaryDark,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 20.sp
                    )
                }
            }

            Spacer(Modifier.height(18.dp))
            GlassCard(goldBorder = true) {
                Text(
                    text = if (state.luckyWheelChances > 0)
                        "\uD83C\uDF81 Free Chances: ${state.luckyWheelChances}"
                    else "\uD83E\uDE99 100 Coins per Spin",
                    color = LuxuryGold,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
                )
            }

            if (state.lastWheelPrize != null) {
                Spacer(Modifier.height(10.dp))
                Text("Last Won: ${state.lastWheelPrize} \u2728", color = EmeraldOnline, fontWeight = FontWeight.Bold)
            }

            Spacer(Modifier.weight(1f))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(PurpleNeonBrush)
                    .border(1.dp, GoldBorderBrush, RoundedCornerShape(20.dp))
                    .clickable(onClick = onOpenEvents)
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("\uD83C\uDFC6 Win Big Rewards • View Events", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
        }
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
