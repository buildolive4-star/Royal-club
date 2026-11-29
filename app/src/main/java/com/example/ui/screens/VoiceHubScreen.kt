package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.Routes
import com.example.model.VoiceRoomItem
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.RoyalVibeUiState

/** Voice Room Hub Screen (7th Mockup + 8th 16:9 Banner + Create Room + Pinned/Scrollable Boxes + Live Voice Rooms) */
@Composable
fun VoiceHubScreen(
    state: RoyalVibeUiState,
    onNavigate: (String) -> Unit,
    onOpenRoom: (String) -> Unit
) {
    var selectedCategory by remember { mutableStateOf("All") }

    val filteredRooms = remember(state.rooms, selectedCategory) {
        if (selectedCategory.equals("All", ignoreCase = true)) {
            state.rooms
        } else {
            state.rooms.filter {
                it.category.equals(selectedCategory, ignoreCase = true) ||
                    it.topic.contains(selectedCategory, ignoreCase = true) ||
                    it.name.contains(selectedCategory, ignoreCase = true)
            }.ifEmpty { state.rooms }
        }
    }
    val roomRows = remember(filteredRooms) { filteredRooms.chunked(2) }
    val featuredRoomId = state.rooms.firstOrNull()?.id ?: state.activeRoomId

    RoyalBackground(showPalaceGlow = true) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 8.dp, bottom = 108.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top Header (matching 7th mockup: Golden Mic Emblem + Crown "Voice Room" + Search)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(Color(0x88140C30))
                        .border(1.dp, Color(0x55FFD36A), RoundedCornerShape(22.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AnimatedGlowingSticker(
                        resId = R.drawable.cat_voice,
                        contentDescription = "Voice Room Emblem",
                        size = 52.dp,
                        glowColor = LuxuryGold,
                        secondaryGlow = NeonPink
                    )
                    Spacer(Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Image(
                                painter = painterResource(R.drawable.img_crown_sticker),
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = "Voice Room",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    color = LuxuryGold,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                maxLines = 1
                            )
                        }
                        Text(
                            text = "Talk • Sing • Make Friends \uD83D\uDC9C",
                            color = TextSecondary,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(
                        onClick = { onNavigate(Routes.LUCKY_WHEEL) },
                        modifier = Modifier
                            .size(42.dp)
                            .royalNeonGlow(LuxuryGold, NeonPink, cornerRadius = 21.dp, intensity = 0.85f)
                            .clip(CircleShape)
                            .background(Color(0xAA291454))
                            .border(1.2.dp, GoldBorderBrush, CircleShape)
                            .testTag("voice_hub_game_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SportsEsports,
                            contentDescription = "Lucky Wheel Game",
                            tint = LuxuryGold,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                    Spacer(Modifier.width(6.dp))
                    IconButton(
                        onClick = { onNavigate(Routes.SEARCH) },
                        modifier = Modifier
                            .size(42.dp)
                            .royalNeonGlow(RoyalPurple, NeonPink, cornerRadius = 21.dp, intensity = 0.7f)
                            .clip(CircleShape)
                            .background(Color(0x881C1140))
                            .border(1.dp, Color(0x66FFD36A), CircleShape)
                            .testTag("voice_hub_search_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "Search Voice Rooms",
                            tint = LuxuryGold,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                }
            }

            // 1. Top 16:9 Card displaying the 8th uploaded image
            item {
                val bannerShape = RoundedCornerShape(20.dp)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .shadow(14.dp, bannerShape, ambientColor = LuxuryGold, spotColor = NeonPink)
                        .clip(bannerShape)
                        .border(1.5.dp, GoldBorderBrush, bannerShape)
                        .clickable { onOpenRoom(featuredRoomId) }
                        .testTag("voice_hub_banner_card")
                ) {
                    Image(
                        painter = painterResource(R.drawable.banner_voice_room),
                        contentDescription = "Royal Vibe Voice Room Featured Banner",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    // Subtle live & join overlay pills at corners without blocking banner art
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(10.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(LiveCrimson)
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(Color.White)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text("Live", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }

                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(10.dp)
                            .royalNeonGlow(NeonPink, RoyalPurple, cornerRadius = 14.dp, intensity = 0.9f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(PurpleNeonBrush)
                            .border(1.2.dp, Color(0xCCFFD36A), RoundedCornerShape(14.dp))
                            .padding(horizontal = 12.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Join Now",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Spacer(Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            tint = LuxuryGold,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }

            // 2. Right below 16:9 card: Create Room CTA icon/button
            item {
                val ctaShape = RoundedCornerShape(26.dp)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .royalNeonGlow(NeonPink, RoyalPurple, cornerRadius = 26.dp, intensity = 0.95f)
                        .clip(ctaShape)
                        .background(Color(0xFF2A0864))
                        .padding(bottom = 4.dp)
                        .clickable { onNavigate(Routes.CREATE_ROOM) }
                        .testTag("voice_hub_create_room_cta")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 54.dp)
                            .clip(ctaShape)
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color(0xFFAA5CFF), Color(0xFF7B2FF7), Color(0xFF47169E))
                                )
                            )
                            .border(1.5.dp, GoldBorderBrush, ctaShape)
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(GoldLinearBrush),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = "Create Room",
                                    tint = PrimaryDark,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Create Your Room",
                                    color = TextPrimary,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = "Start live voice party • 8 / 12 / 16 seats",
                                    color = Color(0xFFFFE594),
                                    fontSize = 10.sp
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = null,
                            tint = LuxuryGold,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
            }

            // 3. Pinned small 'All Rooms' box on left + Scrollable small category boxes on right
            item {
                RoomCategoryBoxStrip(
                    selectedCategory = selectedCategory,
                    onSelectCategory = { selectedCategory = it }
                )
            }

            // Live Rooms Section Label
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (selectedCategory == "All") "Live Voice Rooms" else "$selectedCategory Voice Rooms",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = LuxuryGold,
                            fontWeight = FontWeight.ExtraBold
                        )
                    )
                    Text(
                        text = "${filteredRooms.size} Live",
                        color = TextSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // 4. Live Voice Rooms Grid matching 7th mockup cards
            items(roomRows) { rowRooms ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowRooms.forEachIndexed { idx, room ->
                        VoiceHubRoomCard(
                            room = room,
                            index = idx,
                            onClick = { onOpenRoom(room.id) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (rowRooms.size == 1) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun VoiceHubRoomCard(
    room: VoiceRoomItem,
    index: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "vh_room_${room.id}")
    val tiltY by infinite.animateFloat(
        initialValue = if (index % 2 == 0) -2f else 2f,
        targetValue = if (index % 2 == 0) 2f else -2f,
        animationSpec = infiniteRepeatable(tween(2600, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "tilt"
    )
    val glowPulse by infinite.animateFloat(
        initialValue = 0.72f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1300, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "glow"
    )
    val density = LocalDensity.current.density
    val cardShape = RoundedCornerShape(18.dp)

    val (tagText, tagColor, cornerEmoji) = when (room.category.lowercase()) {
        "popular" -> Triple("\uD83D\uDD25 Popular", RoyalPurple, "\uD83C\uDFAE")
        "trending" -> Triple("\u2B50 Trending", Color(0xFFD99A14), "\uD83D\uDC95")
        "chat" -> Triple("\u2022 Live", LiveCrimson, "\uD83D\uDCAC")
        else -> Triple("\u2022 Live", LiveCrimson, "\uD83C\uDFB5")
    }

    Column(
        modifier = modifier
            .graphicsLayer {
                rotationY = tiltY
                cameraDistance = 16f * density
            }
            .shadow(10.dp, cardShape, ambientColor = LuxuryGold, spotColor = NeonPink)
            .clip(cardShape)
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xD8271158), Color(0xEA12082B))
                )
            )
            .border(
                width = 1.2.dp,
                brush = Brush.linearGradient(
                    listOf(LuxuryGold.copy(alpha = glowPulse), NeonPink.copy(alpha = 0.75f))
                ),
                shape = cardShape
            )
            .clickable(onClick = onClick)
            .testTag("voice_hub_room_${room.id}")
            .padding(9.dp)
    ) {
        // Top tag + corner decorative icon
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(tagColor)
                    .padding(horizontal = 7.dp, vertical = 2.dp)
            ) {
                Text(
                    text = tagText,
                    color = Color.White,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(text = cornerEmoji, fontSize = 14.sp)
        }

        Spacer(Modifier.height(6.dp))

        // Crowned circular avatar + Room info
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(contentAlignment = Alignment.TopCenter) {
                RoyalAvatar(
                    avatarRes = room.coverRes,
                    size = 50.dp,
                    frameColor = LuxuryGold,
                    isSpeaking = true
                )
                Image(
                    painter = painterResource(R.drawable.img_crown_sticker),
                    contentDescription = null,
                    modifier = Modifier
                        .offset(y = (-5).dp)
                        .size(18.dp)
                )
            }
            Spacer(Modifier.width(7.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = room.name,
                    color = TextPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = room.topic,
                    color = TextSecondary,
                    fontSize = 10.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Group,
                        contentDescription = null,
                        tint = LuxuryGold,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(Modifier.width(3.dp))
                    Text(
                        text = room.popularityText,
                        color = TextPrimary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.width(7.dp))
                    Icon(
                        imageVector = Icons.Rounded.Mic,
                        contentDescription = null,
                        tint = EmeraldOnline,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = "ON",
                        color = EmeraldOnline,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        // 3D Glowing Join > Button
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .royalNeonGlow(NeonPink, RoyalPurple, cornerRadius = 14.dp, intensity = 0.85f)
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFF2D096B))
                .padding(bottom = 2.5.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(30.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(PurpleNeonBrush)
                    .border(1.dp, Color(0xAAFFD36A), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Join",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }
    }
}
