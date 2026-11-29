package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import com.example.model.GiftItem
import com.example.model.RankingEntry
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.RoyalVibeUiState

/** Screen 8: Gift Center (Matching 4th Image Mockup + 5th Image Hero + All 16 3D Gift Stickers) */
@Composable
fun GiftCenterScreen(
    state: RoyalVibeUiState,
    onBack: () -> Unit,
    onSendGift: (GiftItem, String, Int) -> Boolean,
    onOpenRecharge: () -> Unit,
    onExploreSpecial: () -> Unit = {}
) {
    var selectedCategory by remember { mutableStateOf("All") }
    var selectedGift by remember { mutableStateOf(RoyalVibeSeedData.gifts.first()) }
    var quantity by remember { mutableIntStateOf(1) }
    var recipient by remember { mutableStateOf("Queen") }

    val categories = listOf("All") + RoyalVibeSeedData.giftCategories
    val visibleGifts = remember(selectedCategory) {
        if (selectedCategory == "All") RoyalVibeSeedData.gifts
        else RoyalVibeSeedData.gifts.filter { it.category.equals(selectedCategory, ignoreCase = true) }
            .ifEmpty { RoyalVibeSeedData.gifts }
    }

    val heroTransition = rememberInfiniteTransition(label = "hero_gift_3d")
    val heroTilt by heroTransition.animateFloat(
        initialValue = -7f,
        targetValue = 7f,
        animationSpec = infiniteRepeatable(tween(2400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "hero_tilt"
    )
    val heroPulse by heroTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(tween(1500, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "hero_pulse"
    )
    val density = LocalDensity.current.density

    RoyalBackground(showPalaceGlow = true) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // Top Bar: Back | Crown Royal Vibe | Coins + Recharge (+)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color(0x661C1140))
                        .border(1.dp, GlassBorderGold, CircleShape)
                        .testTag("gift_center_back")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = LuxuryGold)
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(R.drawable.img_crown_sticker),
                        contentDescription = null,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = "Royal Vibe",
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = LuxuryGold,
                            fontWeight = FontWeight.ExtraBold
                        )
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0x99180D36))
                        .border(1.dp, GoldBorderBrush, RoundedCornerShape(20.dp))
                        .clickable(onClick = onOpenRecharge)
                        .padding(start = 10.dp, end = 6.dp, top = 5.dp, bottom = 5.dp)
                        .testTag("gift_center_coins_pill")
                ) {
                    Text("\uD83E\uDE99 %,d".format(state.wallet.totalCoins), color = LuxuryGold, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Spacer(Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(PurpleNeonBrush),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "Recharge", tint = Color.White, modifier = Modifier.size(15.dp))
                    }
                }
            }

            // Hero Banner (5th Uploaded Image on Left + Gift Center Copy on Right)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(112.dp)
                        .shadow(14.dp, RoundedCornerShape(22.dp), ambientColor = LuxuryGold, spotColor = NeonPink)
                        .graphicsLayer {
                            rotationY = heroTilt
                            scaleX = heroPulse
                            scaleY = heroPulse
                            cameraDistance = 14f * density
                        }
                        .clip(RoundedCornerShape(22.dp))
                        .border(1.5.dp, GoldBorderBrush, RoundedCornerShape(22.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(R.drawable.gift_hero_crown),
                        contentDescription = "Gift Center Hero",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Spacer(Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Gift Center",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            color = LuxuryGold,
                            fontWeight = FontWeight.ExtraBold
                        )
                    )
                    Text(
                        text = "Send Gifts • Spread Love • Earn More",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Make Her Smile \u2764\uFE0F",
                        color = LuxuryGold,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Category Pills (matching 4th mockup: All, Love, Premium, Special, Fun...)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.forEach { cat ->
                    val selected = cat == selectedCategory
                    Surface(
                        onClick = { selectedCategory = cat },
                        shape = RoundedCornerShape(18.dp),
                        color = if (selected) LuxuryGold else GlassSurface,
                        border = BorderStroke(1.dp, if (selected) Color(0xFFFFF3C4) else GlassBorderPurple)
                    ) {
                        Text(
                            text = cat,
                            color = if (selected) PrimaryDark else TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                        )
                    }
                }
            }

            // Compact Recipient + Quantity Strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier.weight(1f).horizontalScroll(rememberScrollState())
                ) {
                    Text("To:", color = TextSecondary, fontSize = 11.sp)
                    listOf("Queen", "Royal Music", "SweetHeart").forEach { target ->
                        val sel = recipient == target
                        Surface(
                            onClick = { recipient = target },
                            shape = RoundedCornerShape(10.dp),
                            color = if (sel) Color(0x55FFD36A) else GlassSurface,
                            border = BorderStroke(0.8.dp, if (sel) LuxuryGold else GlassBorderPurple)
                        ) {
                            Text(
                                text = target,
                                color = if (sel) LuxuryGold else TextSecondary,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
                Spacer(Modifier.width(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf(1, 5, 10).forEach { q ->
                        Surface(
                            onClick = { quantity = q },
                            shape = RoundedCornerShape(10.dp),
                            color = if (quantity == q) RoyalPurple else GlassSurface,
                            border = BorderStroke(0.8.dp, if (quantity == q) LuxuryGold else GlassBorderPurple)
                        ) {
                            Text("x$q", color = TextPrimary, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp))
                        }
                    }
                }
            }

            // 3-Column Animated & Glowing Gift Stickers Grid + Bottom Special Gift Banner
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 14.dp),
                contentPadding = PaddingValues(top = 6.dp, bottom = 108.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(visibleGifts) { gift ->
                    val isSelected = selectedGift.id == gift.id
                    Box(
                        modifier = Modifier
                            .shadow(if (isSelected) 12.dp else 4.dp, RoundedCornerShape(16.dp), ambientColor = LuxuryGold, spotColor = Color(gift.accentHex))
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        if (isSelected) Color(0xAA4A219E) else Color(0x991D1042),
                                        Color(0xCC0D0721)
                                    )
                                )
                            )
                            .border(
                                width = if (isSelected) 1.8.dp else 1.dp,
                                color = if (isSelected) LuxuryGold else GlassBorderGold,
                                shape = RoundedCornerShape(16.dp)
                            )
                            .clickable { selectedGift = gift }
                            .padding(horizontal = 6.dp, vertical = 8.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            if (gift.badgeTag != null) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.End)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (gift.isLegendary) PurpleNeonBrush else GoldLinearBrush)
                                        .padding(horizontal = 5.dp, vertical = 1.dp)
                                ) {
                                    Text(
                                        text = gift.badgeTag,
                                        color = if (gift.isLegendary) Color.White else PrimaryDark,
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            } else {
                                Spacer(Modifier.height(14.dp))
                            }

                            AnimatedGlowingSticker(
                                resId = gift.imageRes,
                                contentDescription = gift.name,
                                size = 64.dp,
                                glowColor = Color(gift.accentHex),
                                secondaryGlow = LuxuryGold,
                                tiltAmplitude = 10f,
                                floatAmplitudeDp = 3f
                            )

                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = gift.name,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(3.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "\uD83E\uDE99%,d".format(gift.price),
                                    color = LuxuryGold,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 10.sp,
                                    maxLines = 1
                                )
                                Box(
                                    modifier = Modifier
                                        .royalNeonGlow(NeonPink, RoyalPurple, cornerRadius = 10.dp, intensity = 0.85f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color(0xFF2D096B))
                                        .padding(bottom = 2.dp)
                                        .clickable {
                                            selectedGift = gift
                                            onSendGift(gift, recipient, quantity)
                                        }
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(PurpleNeonBrush)
                                            .border(0.8.dp, Color(0xAAFFE0F4), RoundedCornerShape(10.dp))
                                            .padding(horizontal = 8.dp, vertical = 3.dp)
                                    ) {
                                        Text("Send", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }

                // Bottom "Special Gift" Banner matching Image 4
                item(span = { GridItemSpan(3) }) {
                    GlassCard(
                        goldBorder = true,
                        cornerRadius = 18.dp,
                        onClick = onExploreSpecial,
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(Color(0xCC2C1361), Color(0xCC7038DB), Color(0xCC2C1361))
                                    )
                                )
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AnimatedGlowingSticker(
                                resId = R.drawable.gift_14_for_you,
                                contentDescription = "Special Gift",
                                size = 48.dp,
                                glowColor = LuxuryGold,
                                secondaryGlow = NeonPink
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Special Gift",
                                    color = LuxuryGold,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 15.sp
                                )
                                Text(
                                    text = "Make the moment more special...",
                                    color = TextPrimary,
                                    fontSize = 11.sp
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .royalNeonGlow(LuxuryGold, Color(0xFFFF8800), cornerRadius = 14.dp, intensity = 0.9f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color(0xFF7A4500))
                                    .padding(bottom = 2.5.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(GoldLinearBrush)
                                        .border(1.dp, Color(0xCCFFF8DC), RoundedCornerShape(14.dp))
                                        .padding(horizontal = 12.dp, vertical = 7.dp)
                                ) {
                                    Text("Explore Now >", color = PrimaryDark, fontWeight = FontWeight.ExtraBold, fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/** Screen 9: Ranking (1st Hero Banner + 2nd Mockup Layout + 1st/2nd/3rd Rank Frames + 3D Glowing Cards) */
@Composable
fun RankingScreen(
    currentUser: com.example.model.UserProfile = com.example.model.UserProfile(),
    onBack: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenRoom: (String) -> Unit
) {
    var audienceTab by remember { mutableStateOf("All Users") }
    var category by remember { mutableStateOf("Honor") }
    var period by remember { mutableStateOf("Daily") }
    var showMyRankDialog by remember { mutableStateOf(false) }

    val baseList = remember(category, audienceTab) {
        val raw = when (category) {
            "Charm" -> RoyalVibeSeedData.charmRankings
            "Room" -> RoyalVibeSeedData.roomRankings
            else -> RoyalVibeSeedData.honorRankings
        }
        when (audienceTab) {
            "Friends" -> raw.reversed().mapIndexed { idx, e -> e.copy(rank = idx + 1) }
            "Family" -> raw.sortedByDescending { it.vipLevel }.mapIndexed { idx, e -> e.copy(rank = idx + 1) }
            else -> raw
        }
    }

    val top1 = baseList.getOrNull(0)
    val top2 = baseList.getOrNull(1)
    val top3 = baseList.getOrNull(2)
    val rest = baseList.drop(3)

    RoyalBackground(showPalaceGlow = true) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Top Bar: 3D Back Button | Search + 3D Glowing "My Rank" Button
            item {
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
                            .testTag("ranking_back_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .royalNeonGlow(RoyalPurple, NeonPink, cornerRadius = 20.dp, intensity = 0.7f)
                                .clip(CircleShape)
                                .background(Brush.verticalGradient(listOf(Color(0xFF4B1D9E), Color(0xFF1B0940))))
                                .border(1.1.dp, GoldBorderBrush, CircleShape)
                                .clickable(onClick = onOpenSearch),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Search, contentDescription = "Search Rankings", tint = LuxuryGold, modifier = Modifier.size(20.dp))
                        }

                        Royal3DPillButton(
                            text = "\uD83C\uDFC6 My Rank",
                            goldStyle = false,
                            fontSizeSp = 12,
                            onClick = { showMyRankDialog = true },
                            testTag = "my_rank_button"
                        )
                    }
                }
            }

            // 1st Uploaded Image: "Ranking - Top Users of Royal Vibe" Hero Banner
            item {
                val infinite = rememberInfiniteTransition(label = "rank_banner_3d")
                val bannerFloat by infinite.animateFloat(
                    initialValue = -3f,
                    targetValue = 3f,
                    animationSpec = infiniteRepeatable(tween(2000, easing = FastOutSlowInEasing), RepeatMode.Reverse),
                    label = "banner_float"
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .offset(y = bannerFloat.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(R.drawable.rank_header_banner),
                        contentDescription = "Ranking Top Users of Royal Vibe",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth(0.92f)
                            .height(144.dp)
                    )
                }
            }

            // Top 3 Podium: Rank 1 Highest in Center (3rd img), Rank 2 Left (4th img), Rank 3 Right (5th new img)
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp, bottom = 4.dp)
                ) {
                    // Bottom Tier Row: Rank 2 (Left) & Rank 3 (Right) pedestals + frames
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 48.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        if (top2 != null) {
                            PodiumSideColumn(
                                entry = top2,
                                displayName = if (top2.userId == currentUser.userId) currentUser.username else top2.name,
                                isMe = top2.userId == currentUser.userId,
                                customPhotoUri = currentUser.customPhotoUri,
                                myAvatarRes = currentUser.avatarRes,
                                pedestalTopColor = Color(0xFFCEC7E8),
                                pedestalBottomColor = Color(0xFF423175),
                                borderColor = Color(0xFFE6DCFF),
                                modifier = Modifier.weight(1f),
                                onClick = { if (category == "Room") onOpenRoom(top2.userId) }
                            )
                        }
                        Spacer(Modifier.weight(0.92f))
                        if (top3 != null) {
                            PodiumSideColumn(
                                entry = top3,
                                displayName = if (top3.userId == currentUser.userId) currentUser.username else top3.name,
                                isMe = top3.userId == currentUser.userId,
                                customPhotoUri = currentUser.customPhotoUri,
                                myAvatarRes = currentUser.avatarRes,
                                pedestalTopColor = Color(0xFFFFB74D),
                                pedestalBottomColor = Color(0xFF6B3208),
                                borderColor = Color(0xFFFFD180),
                                modifier = Modifier.weight(1f),
                                onClick = { if (category == "Room") onOpenRoom(top3.userId) }
                            )
                        }
                    }

                    // Highest Center Podium: Rank 1
                    if (top1 != null) {
                        Column(
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .width(156.dp)
                                .clickable { if (category == "Room") onOpenRoom(top1.userId) },
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            RoyalRankBadgeAvatar(
                                rank = 1,
                                avatarRes = if (top1.userId == currentUser.userId) currentUser.avatarRes else top1.avatarRes,
                                customPhotoUri = if (top1.userId == currentUser.userId) currentUser.customPhotoUri else null,
                                frameWidth = 152.dp,
                                contentDescription = top1.name
                            )
                            Spacer(Modifier.height(2.dp))
                            // 3D Glowing Golden #1 Pedestal
                            Box(
                                modifier = Modifier
                                    .width(126.dp)
                                    .royalNeonGlow(LuxuryGold, Color(0xFFFF9800), cornerRadius = 16.dp, intensity = 1.05f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(Color(0xFFFFF0A6), Color(0xFFE6A118), Color(0xFF8C5100))
                                        )
                                    )
                                    .border(1.5.dp, Color(0xFFFFF7D6), RoundedCornerShape(16.dp))
                                    .padding(horizontal = 8.dp, vertical = 7.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = if (top1.userId == currentUser.userId) currentUser.username else top1.name,
                                            color = PrimaryDark,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 12.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(PrimaryDark)
                                                .padding(horizontal = 4.dp, vertical = 1.dp)
                                        ) {
                                            Text(
                                                "VIP${top1.vipLevel}",
                                                color = LuxuryGold,
                                                fontSize = 8.sp,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                        }
                                    }
                                    Spacer(Modifier.height(3.dp))
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(Color(0xCC210C48))
                                            .padding(horizontal = 10.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "\uD83E\uDE99 ${top1.pointsLabel}",
                                            color = LuxuryGold,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 11.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Glowing 3D Audience Switcher: All Users | Friends | Family (matching 2nd image)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .royalNeonGlow(RoyalPurple, NeonPink, cornerRadius = 24.dp, intensity = 0.75f)
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color(0xDD1A0C3B))
                        .border(1.2.dp, GoldBorderBrush, RoundedCornerShape(24.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf(
                        "All Users" to Icons.Rounded.WorkspacePremium,
                        "Friends" to Icons.Rounded.Groups,
                        "Family" to Icons.Rounded.Home
                    ).forEach { (tab, icon) ->
                        val selected = audienceTab == tab
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .then(
                                    if (selected) Modifier.royalNeonGlow(NeonPink, RoyalPurple, cornerRadius = 20.dp, intensity = 0.9f)
                                    else Modifier
                                )
                                .clip(RoundedCornerShape(20.dp))
                                .background(
                                    if (selected) Brush.verticalGradient(listOf(Color(0xFFCC72FF), Color(0xFF7B2FF7), Color(0xFFC91882)))
                                    else Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
                                )
                                .then(
                                    if (selected) Modifier.border(1.dp, Color(0xBBFFF3C4), RoundedCornerShape(20.dp))
                                    else Modifier
                                )
                                .clickable { audienceTab = tab }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = if (selected) LuxuryGold else TextSecondary,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = tab,
                                    color = if (selected) Color.White else TextSecondary,
                                    fontSize = 12.sp,
                                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            // Compact Mode & Period 3D Pills (Honor / Charm / Room + Daily / Weekly / Monthly)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf("Honor", "Charm", "Room").forEach { tab ->
                        val sel = category == tab
                        Royal3DPillButton(
                            text = tab,
                            goldStyle = sel,
                            fontSizeSp = 10,
                            onClick = { category = tab },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    listOf("Daily", "Weekly", "Monthly").forEach { p ->
                        val sel = period == p
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (sel) Color(0xFF5A23C4) else Color(0xAA170C33))
                                .border(1.dp, if (sel) LuxuryGold else GlassBorderPurple, RoundedCornerShape(14.dp))
                                .clickable { period = p }
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                        ) {
                            Text(p.take(1), color = if (sel) LuxuryGold else TextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Ranks #4 to #10 Glowing 3D Rows (matching 2nd image)
            items(rest) { item ->
                val badgeBrush = when {
                    item.rank <= 6 -> GoldLinearBrush
                    item.rank % 2 == 1 -> PurpleNeonBrush
                    else -> Brush.linearGradient(listOf(EmeraldOnline, Color(0xFF0B8A56)))
                }
                GlassCard(
                    goldBorder = item.rank <= 6,
                    cornerRadius = 18.dp,
                    onClick = if (category == "Room") { { onOpenRoom(item.userId) } } else null
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(badgeBrush)
                                .border(1.5.dp, Color(0xCCFFF8DC), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${item.rank}",
                                color = if (item.rank <= 6) PrimaryDark else Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        RoyalAvatar(
                            avatarRes = item.avatarRes,
                            size = 40.dp,
                            frameColor = if (item.rank <= 6) LuxuryGold else NeonPink
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.name,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "ID: ${item.userId}",
                                color = TextMuted,
                                fontSize = 10.sp
                            )
                        }
                        BadgeChip(
                            text = "\uD83D\uDC51 VIP${item.vipLevel}",
                            brush = if (item.vipLevel >= 2) GoldLinearBrush else PurpleNeonBrush,
                            textColor = if (item.vipLevel >= 2) PrimaryDark else Color.White
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "\uD83E\uDE99 ${item.pointsLabel}",
                            color = LuxuryGold,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp
                        )
                    }
                }
            }

            // Bottom Banner: "Be Active • Earn More • Climb Higher" (matching 2nd image)
            item {
                GlassCard(
                    goldBorder = true,
                    cornerRadius = 20.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color(0xCC3C167D), Color(0xCC6B25B8), Color(0xCC3C167D))
                                )
                            )
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("\uD83C\uDFC6", fontSize = 22.sp)
                        Text(
                            text = "Be Active • Earn More • Climb Higher",
                            color = LuxuryGold,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f)
                        )
                        Text("\uD83D\uDCC8", fontSize = 22.sp)
                    }
                }
            }
        }
    }

    if (showMyRankDialog) {
        AlertDialog(
            onDismissRequest = { showMyRankDialog = false },
            containerColor = PrimaryDark,
            titleContentColor = LuxuryGold,
            textContentColor = TextPrimary,
            title = { Text("\uD83C\uDFC6 My Royal Ranking") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("${currentUser.username} (ID: ${currentUser.userId})", fontWeight = FontWeight.Bold, color = LuxuryGold)
                    Text("Current Rank: #1 on Honor Board • VIP${currentUser.vipLevel}")
                    Text("Total Score: 12.85M Royal Points ✨", color = NeonPink, fontWeight = FontWeight.SemiBold)
                }
            },
            confirmButton = {
                Royal3DPillButton(
                    text = "Awesome!",
                    goldStyle = true,
                    onClick = { showMyRankDialog = false }
                )
            }
        )
    }
}

@Composable
private fun PodiumSideColumn(
    entry: RankingEntry,
    displayName: String,
    isMe: Boolean,
    customPhotoUri: String?,
    myAvatarRes: Int,
    pedestalTopColor: Color,
    pedestalBottomColor: Color,
    borderColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier.clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        RoyalRankBadgeAvatar(
            rank = entry.rank,
            avatarRes = if (isMe) myAvatarRes else entry.avatarRes,
            customPhotoUri = if (isMe) customPhotoUri else null,
            frameWidth = 114.dp,
            contentDescription = displayName
        )
        Spacer(Modifier.height(2.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .royalNeonGlow(borderColor, RoyalPurple, cornerRadius = 14.dp, intensity = 0.78f)
                .clip(RoundedCornerShape(14.dp))
                .background(Brush.verticalGradient(listOf(pedestalTopColor.copy(alpha = 0.85f), pedestalBottomColor)))
                .border(1.2.dp, borderColor, RoundedCornerShape(14.dp))
                .padding(horizontal = 6.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = displayName,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(2.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xAA170A36))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "\uD83E\uDE99 ${entry.pointsLabel}",
                        color = LuxuryGold,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp
                    )
                }
            }
        }
    }
}


