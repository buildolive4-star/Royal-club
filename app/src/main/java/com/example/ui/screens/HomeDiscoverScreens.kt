package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.example.model.PresetAvatar
import com.example.model.Routes
import com.example.model.VoiceRoomItem
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.RoyalVibeUiState

private val HexagonShape = GenericShape { size, _ ->
    val w = size.width
    val h = size.height
    moveTo(w * 0.5f, 0f)
    lineTo(w, h * 0.25f)
    lineTo(w, h * 0.75f)
    lineTo(w * 0.5f, h)
    lineTo(0f, h * 0.75f)
    lineTo(0f, h * 0.25f)
    close()
}

/** Screen 5: Home Screen (1st image bg + glassy translucent patti + 2nd image layout) */
@Composable
fun HomeScreen(
    state: RoyalVibeUiState,
    onNavigate: (String) -> Unit,
    onOpenRoom: (String) -> Unit,
    onSelectPresetAvatar: (PresetAvatar) -> Unit,
    onSelectGalleryPhoto: (String) -> Unit,
    onClaimDailyReward: () -> Unit
) {
    val unreadNotifs = state.notifications.count { it.isUnread }
    val unreadMessages = state.conversations.sumOf { it.unreadCount }
    var showAvatarSheet by remember { mutableStateOf(false) }
    var selectedRoomCategory by remember { mutableStateOf("All") }
    val filteredHomeRooms = remember(state.rooms, selectedRoomCategory) {
        if (selectedRoomCategory.equals("All", ignoreCase = true)) state.rooms
        else state.rooms.filter {
            it.category.equals(selectedRoomCategory, ignoreCase = true) ||
                it.topic.contains(selectedRoomCategory, ignoreCase = true)
        }.ifEmpty { state.rooms }
    }

    val galleryPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) onSelectGalleryPhoto(uri.toString())
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgMidnight)
    ) {
        // 1st Image Background
        Image(
            painter = painterResource(R.drawable.img_welcome_bg),
            contentDescription = "Royal Vibe Home Background",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Subtle glassy translucent patti overlay so every card and text shines clearly
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0x880B071B),
                            Color(0x5A120D29),
                            Color(0xB8090817),
                            Color(0xEC090817)
                        )
                    )
                )
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 10.dp, bottom = 108.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top Bar: Profile Avatar (tap to open Gallery + 15 Avatars), ID, Lv.12 | Bell + Settings Icons
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(Color(0x78140C30))
                        .border(1.dp, Color(0x55FFD36A), RoundedCornerShape(22.dp))
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { showAvatarSheet = true }
                            .testTag("home_avatar_picker_trigger")
                    ) {
                        Box {
                            RoyalAvatar(
                                avatarRes = state.user.avatarRes,
                                customPhotoUri = state.user.customPhotoUri,
                                size = 48.dp,
                                frameColor = LuxuryGold,
                                hasRoyalWreath = true
                            )
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .offset(x = (-2).dp, y = (-2).dp)
                                    .size(12.dp)
                                    .clip(CircleShape)
                                    .background(EmeraldOnline)
                                    .border(1.5.dp, PrimaryDark, CircleShape)
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = state.user.username,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    maxLines = 1
                                )
                                Spacer(Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.Rounded.Verified,
                                    contentDescription = "Verified",
                                    tint = LuxuryGold,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "ID: ${state.user.userId}",
                                    color = TextSecondary,
                                    fontSize = 11.sp
                                )
                                Spacer(Modifier.width(6.dp))
                                BadgeChip("\uD83D\uDC51 Lv.${state.user.level}", brush = PurpleNeonBrush)
                            }
                        }
                    }

                    // Messages Quick Icon
                    IconButton(
                        onClick = { onNavigate(Routes.MESSAGES) },
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color(0x881C1140))
                            .border(1.dp, Color(0x66FFD36A), CircleShape)
                            .testTag("home_messages_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.ChatBubble,
                                contentDescription = "Messages",
                                tint = LuxuryGold,
                                modifier = Modifier.size(20.dp)
                            )
                            if (unreadMessages > 0) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .offset(x = 5.dp, y = (-5).dp)
                                        .clip(CircleShape)
                                        .background(LiveCrimson)
                                        .padding(horizontal = 4.dp, vertical = 0.5.dp)
                                ) {
                                    Text(
                                        text = if (unreadMessages > 9) "9+" else "$unreadMessages",
                                        color = Color.White,
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.width(6.dp))

                    // Bell Icon with Notification Badge
                    IconButton(
                        onClick = { onNavigate(Routes.NOTIFICATIONS) },
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color(0x881C1140))
                            .border(1.dp, Color(0x66FFD36A), CircleShape)
                            .testTag("home_bell_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Notifications,
                                contentDescription = "Notifications",
                                tint = LuxuryGold,
                                modifier = Modifier.size(21.dp)
                            )
                            if (unreadNotifs > 0) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .offset(x = 5.dp, y = (-5).dp)
                                        .clip(CircleShape)
                                        .background(LiveCrimson)
                                        .padding(horizontal = 4.dp, vertical = 0.5.dp)
                                ) {
                                    Text(
                                        text = "$unreadNotifs",
                                        color = Color.White,
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.width(6.dp))

                    // Settings Gear Icon
                    IconButton(
                        onClick = { onNavigate(Routes.SETTINGS) },
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color(0x881C1140))
                            .border(1.dp, Color(0x66FFD36A), CircleShape)
                            .testTag("home_settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = "Settings",
                            tint = LuxuryGold,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                }
            }

            // Hero Stage Row: Left = Royal Family (18th Image Crown Sticker) | Right = Daily Rewards (Animated Gift Box)
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Left Side: Royal Family Card with 18th Image Crown Sticker
                        GlassCard(
                            goldBorder = true,
                            cornerRadius = 18.dp,
                            onClick = { onNavigate(Routes.FAMILY) },
                            modifier = Modifier
                                .width(114.dp)
                                .testTag("home_royal_family_card")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0x99190E3B))
                                    .padding(8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Image(
                                    painter = painterResource(R.drawable.img_crown_sticker),
                                    contentDescription = "Royal Family Crown",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.size(52.dp)
                                )
                                Text(
                                    text = "Royal\nFamily",
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    lineHeight = 14.sp,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(Modifier.height(6.dp))
                                Box(
                                    modifier = Modifier
                                        .royalNeonGlow(LuxuryGold, Color(0xFFFF8800), cornerRadius = 12.dp, intensity = 0.9f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color(0xFF7A4500))
                                        .padding(bottom = 2.5.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(GoldLinearBrush)
                                            .border(0.9.dp, Color(0xCCFFF8DC), RoundedCornerShape(12.dp))
                                            .padding(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Text("Join Now >", color = PrimaryDark, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                                    }
                                }
                            }
                        }

                        // Center 3D Glowing Lucky Spin Game Orb over Palace Emblem
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 4.dp)
                                .clickable { onNavigate(Routes.LUCKY_WHEEL) }
                                .testTag("home_game_button"),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Spacer(Modifier.height(44.dp))
                            AnimatedGlowingSticker(
                                resId = R.drawable.sticker_lucky_wheel,
                                contentDescription = "Lucky Wheel Game",
                                size = 66.dp,
                                glowColor = LuxuryGold,
                                secondaryGlow = NeonPink,
                                tiltAmplitude = 12f,
                                floatAmplitudeDp = 3f
                            )
                            Spacer(Modifier.height(2.dp))
                            Box(
                                modifier = Modifier
                                    .royalNeonGlow(NeonPink, LuxuryGold, cornerRadius = 14.dp, intensity = 0.9f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(PurpleNeonBrush)
                                    .border(1.dp, GoldBorderBrush, RoundedCornerShape(14.dp))
                                    .padding(horizontal = 10.dp, vertical = 4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "\uD83C\uDFAE Game",
                                    color = LuxuryGold,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1
                                )
                            }
                        }

                        // Right Side: Daily Rewards Card with Animated Gift Box Surprise
                        GlassCard(
                            goldBorder = true,
                            cornerRadius = 18.dp,
                            onClick = onClaimDailyReward,
                            modifier = Modifier
                                .width(114.dp)
                                .testTag("home_daily_rewards_card")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0x99190E3B))
                                    .padding(8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                AnimatedGlowingSticker(
                                    resId = R.drawable.gift_09_pink_bow,
                                    contentDescription = "Daily Rewards Gift",
                                    size = 58.dp,
                                    glowColor = NeonPink,
                                    secondaryGlow = LuxuryGold
                                )
                                Text(
                                    text = "Daily\nRewards",
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    lineHeight = 14.sp,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(Modifier.height(6.dp))
                                Box(
                                    modifier = Modifier
                                        .royalNeonGlow(LuxuryGold, NeonPink, cornerRadius = 12.dp, intensity = 0.9f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color(0xFF7A4500))
                                        .padding(bottom = 2.5.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(GoldLinearBrush)
                                            .border(0.9.dp, Color(0xCCFFF8DC), RoundedCornerShape(12.dp))
                                            .padding(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = if (state.isDailyCheckedIn) "Events >" else "Claim Now >",
                                            color = PrimaryDark,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 6 Hexagonal Quick Action Badges with Uploaded Hexagon Artwork: Rooms, Ranking, Events, Family, VIP, Wallet
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0x88140C30))
                        .border(1.dp, Color(0x44FFD36A), RoundedCornerShape(20.dp))
                        .padding(horizontal = 6.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    HexQuickAction("Rooms", R.drawable.hex_rooms) { onNavigate(Routes.VOICE_HUB) }
                    HexQuickAction("Ranking", R.drawable.hex_ranking) { onNavigate(Routes.RANKING) }
                    HexQuickAction("Events", R.drawable.hex_events) { onNavigate(Routes.EVENTS) }
                    HexQuickAction("Family", R.drawable.hex_family) { onNavigate(Routes.FAMILY) }
                    HexQuickAction("VIP", R.drawable.hex_vip) { onNavigate(Routes.VIP_CENTER) }
                    HexQuickAction("Wallet", R.drawable.hex_wallet) { onNavigate(Routes.WALLET) }
                }
            }

            // Same Pinned 'All Rooms' Box + Scrollable Category Boxes Strip on Home Page
            item {
                RoomCategoryBoxStrip(
                    selectedCategory = selectedRoomCategory,
                    onSelectCategory = { selectedRoomCategory = it }
                )
            }

            // Popular Rooms Header + See All >
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0x99190E3B))
                            .border(1.dp, Color(0x88FFD36A), RoundedCornerShape(16.dp))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Image(
                            painter = painterResource(R.drawable.img_crown_sticker),
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (selectedRoomCategory == "All") "Popular Rooms" else "$selectedRoomCategory Rooms",
                            color = LuxuryGold,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }

                    Surface(
                        onClick = { onNavigate(Routes.VOICE_HUB) },
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0x99190E3B),
                        border = BorderStroke(1.dp, GlassBorderPurple)
                    ) {
                        Text(
                            text = "See All >",
                            color = TextPrimary,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // Popular Rooms Row (dynamically filtered by selected category box)
            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(filteredHomeRooms.take(6)) { room ->
                        HomePopularRoomTile(
                            room = room,
                            onClick = { onOpenRoom(room.id) }
                        )
                    }
                }
            }

            // Side-by-Side Promo Cards: Discover More | Join Special Event
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Discover More
                    GlassCard(
                        goldBorder = true,
                        cornerRadius = 18.dp,
                        onClick = { onNavigate(Routes.DISCOVER) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0x99190E3B))
                                .padding(12.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Explore, null, tint = LuxuryGold, modifier = Modifier.size(22.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Discover More", color = LuxuryGold, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Explore amazing rooms & make new friends",
                                color = TextSecondary,
                                fontSize = 10.sp,
                                lineHeight = 13.sp,
                                maxLines = 2
                            )
                            Spacer(Modifier.height(8.dp))
                            Royal3DPillButton(
                                text = "Explore >",
                                goldStyle = true,
                                fontSizeSp = 11,
                                onClick = { onNavigate(Routes.DISCOVER) }
                            )
                        }
                    }

                    // Join Special Event
                    GlassCard(
                        goldBorder = true,
                        cornerRadius = 18.dp,
                        onClick = { onNavigate(Routes.EVENTS) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0x99190E3B))
                                .padding(12.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("\uD83C\uDF81", fontSize = 18.sp)
                                Spacer(Modifier.width(6.dp))
                                Text("Special Event", color = NeonPink, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Win rewards & enjoy special gifts",
                                color = TextSecondary,
                                fontSize = 10.sp,
                                lineHeight = 13.sp,
                                maxLines = 2
                            )
                            Spacer(Modifier.height(8.dp))
                            Royal3DPillButton(
                                text = "Join Now >",
                                goldStyle = true,
                                fontSizeSp = 11,
                                onClick = { onNavigate(Routes.EVENTS) }
                            )
                        }
                    }
                }
            }

            // Bottom Royal Family Banner (with 18th Image Crown Sticker)
            item {
                GlassCard(
                    goldBorder = true,
                    cornerRadius = 20.dp,
                    onClick = { onNavigate(Routes.FAMILY) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color(0xBB281451), Color(0xBB7038DB), Color(0xBB281451))
                                )
                            )
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(R.drawable.img_crown_sticker),
                            contentDescription = "Royal Family Crown",
                            modifier = Modifier.size(44.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Royal Family",
                                style = MaterialTheme.typography.titleMedium.copy(color = LuxuryGold, fontWeight = FontWeight.ExtraBold)
                            )
                            Text(
                                text = "Together Forever \uD83D\uDC9C",
                                color = TextPrimary,
                                fontSize = 12.sp
                            )
                        }
                        Royal3DPillButton(
                            text = "Join Now >",
                            goldStyle = true,
                            fontSizeSp = 12,
                            onClick = { onNavigate(Routes.FAMILY) }
                        )
                    }
                }
            }
        }
    }

    if (showAvatarSheet) {
        AvatarPickerBottomSheet(
            currentAvatarRes = state.user.avatarRes,
            currentPhotoUri = state.user.customPhotoUri,
            onSelectPreset = onSelectPresetAvatar,
            onPickFromGallery = {
                galleryPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            },
            onDismiss = { showAvatarSheet = false }
        )
    }
}

@Composable
private fun HexQuickAction(
    label: String,
    @DrawableRes imageRes: Int,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag("home_hex_${label.lowercase()}")
            .padding(horizontal = 2.dp, vertical = 2.dp)
    ) {
        Box(
            modifier = Modifier
                .size(50.dp)
                .shadow(8.dp, HexagonShape, ambientColor = LuxuryGold, spotColor = NeonPink)
                .clip(HexagonShape)
                .background(
                    Brush.verticalGradient(listOf(Color(0xFF411E8A), Color(0xFF170B36)))
                )
                .border(1.6.dp, LuxuryGold, HexagonShape),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(imageRes),
                contentDescription = label,
                contentScale = ContentScale.Crop,
                alignment = BiasAlignment(0f, -0.45f),
                modifier = Modifier.fillMaxSize()
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(label, color = TextPrimary, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun HomePopularRoomTile(
    room: VoiceRoomItem,
    onClick: () -> Unit
) {
    val infinite = rememberInfiniteTransition(label = "home_tile_${room.id}")
    val tileTilt by infinite.animateFloat(
        initialValue = -2f,
        targetValue = 2f,
        animationSpec = infiniteRepeatable(tween(2400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "tilt"
    )
    val density = LocalDensity.current.density
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier = Modifier
            .width(120.dp)
            .graphicsLayer {
                rotationY = tileTilt
                cameraDistance = 15f * density
            }
            .royalNeonGlow(LuxuryGold, NeonPink, cornerRadius = 16.dp, intensity = 0.72f)
            .clip(shape)
            .background(
                Brush.verticalGradient(listOf(Color(0xCC2C155E), Color(0xEE130A2E)))
            )
            .border(1.4.dp, GoldBorderBrush, shape)
            .clickable(onClick = onClick)
            .padding(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(106.dp)
                .clip(RoundedCornerShape(12.dp))
        ) {
            Image(
                painter = painterResource(room.coverRes),
                contentDescription = room.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(Color(0x22000000), Color(0xAA090817))))
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(5.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(LiveCrimson)
                        .padding(horizontal = 5.dp, vertical = 2.dp)
                ) {
                    Text("Live", color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xAA090817))
                        .padding(horizontal = 5.dp, vertical = 2.dp)
                ) {
                    Text("\uD83C\uDFA7 ${room.popularityText}", color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        Spacer(Modifier.height(5.dp))
        Text(
            text = "\uD83D\uDC51 ${room.name}",
            color = LuxuryGold,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .royalNeonGlow(NeonPink, RoyalPurple, cornerRadius = 10.dp, intensity = 0.78f)
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFF2B0866))
                .padding(bottom = 2.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(PurpleNeonBrush)
                    .border(0.8.dp, Color(0xAAFFE0F4), RoundedCornerShape(10.dp))
                    .padding(vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("Join Now >", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun RoomGridCard(
    room: VoiceRoomItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    index: Int = 0
) {
    val infinite = rememberInfiniteTransition(label = "room_3d_${room.id}")
    val glowPulse by infinite.animateFloat(
        initialValue = 0.7f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(1200 + (index % 3) * 200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "glow"
    )
    val tiltY by infinite.animateFloat(
        initialValue = if (index % 2 == 0) -2.2f else 2.2f,
        targetValue = if (index % 2 == 0) 2.2f else -2.2f,
        animationSpec = infiniteRepeatable(tween(2800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "tilt"
    )
    val density = LocalDensity.current.density

    Box(
        modifier = modifier
            .height(216.dp)
            .graphicsLayer {
                rotationY = tiltY
                cameraDistance = 16f * density
            }
            .shadow(12.dp, RoundedCornerShape(20.dp), ambientColor = LuxuryGold, spotColor = NeonPink)
            .clip(RoundedCornerShape(20.dp))
            .background(GlassSurface)
            .border(
                width = 1.4.dp,
                brush = Brush.linearGradient(
                    listOf(
                        LuxuryGold.copy(alpha = glowPulse),
                        NeonPink.copy(alpha = 0.7f),
                        RoyalPurple.copy(alpha = glowPulse)
                    )
                ),
                shape = RoundedCornerShape(20.dp)
            )
            .clickable(onClick = onClick)
            .testTag("room_card_${room.id}")
    ) {
        Image(
            painter = painterResource(room.coverRes),
            contentDescription = room.name,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0x22090817), Color(0x33090817), Color(0xEE0B081C))
                    )
                )
        )
        // Top Row: LIVE pill + Viewer count pill
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(LiveCrimson)
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = glowPulse))
                )
                Spacer(Modifier.width(4.dp))
                Text("LIVE", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xAA0A061A))
                    .border(0.8.dp, Color(0x55FFD36A), RoundedCornerShape(10.dp))
                    .padding(horizontal = 7.dp, vertical = 3.dp)
            ) {
                Icon(Icons.Rounded.Visibility, null, tint = Color.White, modifier = Modifier.size(11.dp))
                Spacer(Modifier.width(3.dp))
                Text(room.popularityText, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
        }

        // Bottom info + Host + Rating + Join CTA (matching 1st Discover mockup)
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(10.dp)
        ) {
            Text(
                text = if (room.isVip) "${room.name} \uD83D\uDC51" else room.name,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "Host: ${room.hostName}",
                color = Color(0xFFD6CEFF),
                fontSize = 10.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(5.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Star, null, tint = LuxuryGold, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(3.dp))
                    Text("${room.rating}", color = LuxuryGold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                Box(
                    modifier = Modifier
                        .royalNeonGlow(NeonPink, RoyalPurple, cornerRadius = 12.dp, intensity = 0.85f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF2D096B))
                        .padding(bottom = 2.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(PurpleNeonBrush)
                            .border(0.9.dp, Color(0xAAFFD36A), RoundedCornerShape(12.dp))
                            .padding(horizontal = 14.dp, vertical = 4.dp)
                    ) {
                        Text("Join", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }
}

/** Screen 6: Discover (Matching Image 1 + Left Signup Sticker + Center Royal Vibe + Right Treasure Chest) */
@Composable
fun DiscoverScreen(
    state: RoyalVibeUiState,
    onNavigate: (String) -> Unit,
    onOpenRoom: (String) -> Unit
) {
    var selectedTab by remember { mutableStateOf("All") }
    val tabs = listOf(
        "All" to Icons.Rounded.WorkspacePremium,
        "Music" to Icons.Rounded.MusicNote,
        "Fun" to Icons.Rounded.Mood,
        "Friends" to Icons.Rounded.Groups,
        "Popular" to Icons.Rounded.LocalFireDepartment
    )
    val filtered = remember(state.rooms, selectedTab) {
        if (selectedTab == "All") state.rooms
        else state.rooms.filter { it.category.equals(selectedTab, ignoreCase = true) }.ifEmpty { state.rooms }
    }

    RoyalBackground(showPalaceGlow = true) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 10.dp, bottom = 108.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top Header: Left = Signup Sticker | Center = Crown + Royal Vibe | Right = Search + Glowing Treasure Chest
            item(span = { GridItemSpan(2) }) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(Color(0x88140C30))
                        .border(1.dp, Color(0x55FFD36A), RoundedCornerShape(22.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Left: Signup Sticker (glowing & 3D animated)
                    AnimatedGlowingSticker(
                        resId = R.drawable.img_royal_vibe_sticker,
                        contentDescription = "Royal Vibe Sticker",
                        size = 54.dp,
                        glowColor = RoyalPurple,
                        secondaryGlow = NeonPink,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable { onNavigate(Routes.PROFILE) }
                            .testTag("discover_left_sticker")
                    )

                    // Center: Crown + "Royal Vibe"
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Image(
                                painter = painterResource(R.drawable.img_crown_sticker),
                                contentDescription = "Crown",
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "Royal Vibe",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    color = LuxuryGold,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            )
                        }
                        Text(
                            text = "Discover Live Rooms",
                            color = TextSecondary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    // Right: Search + 2nd Uploaded Treasure Chest Sticker (glowing & animated)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { onNavigate(Routes.SEARCH) },
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(Color(0x771C1140))
                                .border(1.dp, Color(0x66FFD36A), CircleShape)
                                .testTag("discover_search_button")
                        ) {
                            Icon(Icons.Rounded.Search, contentDescription = "Search", tint = LuxuryGold, modifier = Modifier.size(20.dp))
                        }
                        Spacer(Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onNavigate(Routes.GIFT_CENTER) }
                                .testTag("discover_treasure_sticker")
                        ) {
                            AnimatedGlowingSticker(
                                resId = R.drawable.gift_10_treasure_chest,
                                contentDescription = "Treasure Chest Rewards",
                                size = 50.dp,
                                glowColor = LuxuryGold,
                                secondaryGlow = Color(0xFF7BE8FF)
                            )
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .clip(CircleShape)
                                    .background(LiveCrimson)
                                    .padding(horizontal = 5.dp, vertical = 1.dp)
                            ) {
                                Text("1", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Category Pills + Create Live Room Action
            item(span = { GridItemSpan(2) }) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    tabs.forEach { (tab, icon) ->
                        val active = tab == selectedTab
                        Surface(
                            onClick = { selectedTab = tab },
                            shape = RoundedCornerShape(20.dp),
                            color = if (active) LuxuryGold else GlassSurface,
                            border = BorderStroke(1.dp, if (active) Color(0xFFFFF3C4) else GlassBorderPurple)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = if (active) PrimaryDark else LuxuryGold,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = tab,
                                    color = if (active) PrimaryDark else TextPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                    Royal3DPillButton(
                        text = "Go Live",
                        goldStyle = false,
                        icon = Icons.Rounded.Add,
                        fontSizeSp = 12,
                        onClick = { onNavigate(Routes.CREATE_ROOM) }
                    )
                    Royal3DPillButton(
                        text = "Game",
                        goldStyle = true,
                        icon = Icons.Rounded.SportsEsports,
                        fontSizeSp = 12,
                        onClick = { onNavigate(Routes.LUCKY_WHEEL) },
                        testTag = "discover_game_button"
                    )
                }
            }

            // Live Room Cards Grid (all live user-created & seeded rooms in 3D animated frames)
            items(filtered.size) { index ->
                val room = filtered[index]
                RoomGridCard(
                    room = room,
                    index = index,
                    onClick = { onOpenRoom(room.id) }
                )
            }

            // Bottom Special Event Banner with glowing 3D Pink Bow Gift Sticker
            item(span = { GridItemSpan(2) }) {
                GlassCard(
                    goldBorder = true,
                    cornerRadius = 20.dp,
                    onClick = { onNavigate(Routes.EVENTS) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(PurpleNeonBrush)
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Join Special Event", style = MaterialTheme.typography.titleLarge.copy(color = Color.White))
                            Text("Win up to 5,000 Coins & VIP Frames", color = Color(0xFFFFE594), fontSize = 12.sp)
                        }
                        AnimatedGlowingSticker(
                            resId = R.drawable.gift_09_pink_bow,
                            contentDescription = "Special Event Gift",
                            size = 56.dp,
                            glowColor = LuxuryGold,
                            secondaryGlow = NeonPink
                        )
                    }
                }
            }
        }
    }
}

/** Screen 27: Search */
@Composable
fun SearchScreen(
    state: RoyalVibeUiState,
    onBack: () -> Unit,
    onOpenRoom: (String) -> Unit,
    onOpenChat: (String) -> Unit,
    onOpenFamily: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    var activeTab by remember { mutableStateOf("Users") }
    var onlineOnly by remember { mutableStateOf(false) }

    val matchingRooms = state.rooms.filter {
        (query.isBlank() || it.name.contains(query, true) || it.id.contains(query, true))
    }
    val matchingUsers = state.friends.filter {
        (!onlineOnly || it.isOnline) && (query.isBlank() || it.name.contains(query, true))
    }

    RoyalBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            RoyalTopBar(
                title = "Search",
                onBack = onBack,
                rightIcon = Icons.Rounded.FilterList,
                onRightClick = { onlineOnly = !onlineOnly }
            )

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                leadingIcon = { Icon(Icons.Rounded.Search, null, tint = LuxuryGold) },
                placeholder = { Text("Search users, rooms, IDs...", color = TextMuted) },
                singleLine = true,
                shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = LuxuryGold,
                    unfocusedBorderColor = GlassBorderPurple,
                    focusedContainerColor = GlassSurface,
                    unfocusedContainerColor = GlassSurface,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            )

            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Users", "Rooms", "Families").forEach { tab ->
                    val selected = activeTab == tab
                    Surface(
                        onClick = { activeTab = tab },
                        shape = RoundedCornerShape(18.dp),
                        color = if (selected) RoyalPurple else GlassSurface,
                        border = BorderStroke(1.dp, if (selected) LuxuryGold else GlassBorderPurple),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 10.dp)) {
                            Text(tab, color = Color.White, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium)
                        }
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Text(
                        text = if (query.isBlank()) "Popular Searches" else "Results",
                        color = TextSecondary,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    )
                }

                when (activeTab) {
                    "Users" -> {
                        items(matchingUsers) { friend ->
                            GlassCard(onClick = { onOpenChat(friend.id) }) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RoyalAvatar(avatarRes = friend.avatarRes, size = 44.dp)
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(friend.name, color = TextPrimary, fontWeight = FontWeight.Bold)
                                        Text(
                                            text = if (friend.isOnline) "Online • Lv.${friend.level}" else "Offline • Lv.${friend.level}",
                                            color = if (friend.isOnline) EmeraldOnline else TextMuted,
                                            fontSize = 12.sp
                                        )
                                    }
                                    Icon(Icons.Rounded.ChevronRight, null, tint = LuxuryGold)
                                }
                            }
                        }
                    }
                    "Rooms" -> {
                        items(matchingRooms) { room ->
                            GlassCard(onClick = { onOpenRoom(room.id) }) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RoyalAvatar(avatarRes = room.coverRes, size = 44.dp)
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(room.name, color = TextPrimary, fontWeight = FontWeight.Bold)
                                        Text("ID: ${room.id} • ${room.onlineCount} online", color = TextSecondary, fontSize = 12.sp)
                                    }
                                    BadgeChip("Join", brush = GoldLinearBrush, textColor = PrimaryDark)
                                }
                            }
                        }
                    }
                    else -> {
                        item {
                            GlassCard(goldBorder = true, onClick = onOpenFamily) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RoyalAvatar(avatarRes = R.drawable.img_avatar_king, size = 50.dp, hasRoyalWreath = true)
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Royal Family \uD83D\uDC51", color = LuxuryGold, fontWeight = FontWeight.Bold)
                                        Text("ID: 6666 • 128 Members • Rank #1", color = TextSecondary, fontSize = 12.sp)
                                    }
                                    Icon(Icons.Rounded.ChevronRight, null, tint = LuxuryGold)
                                }
                            }
                        }
                    }
                }

                item {
                    Spacer(Modifier.height(6.dp))
                    Text("Trending Rooms", color = TextPrimary, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    GlassCard(goldBorder = true, onClick = { onOpenRoom("5500") }) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(PurpleNeonBrush)
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RoyalAvatar(avatarRes = R.drawable.img_avatar_queen, size = 48.dp)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Music Vibes", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Text("12.5K Online • Global", color = Color(0xFFFFE594), fontSize = 12.sp)
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(GoldLinearBrush)
                                    .padding(horizontal = 14.dp, vertical = 6.dp)
                            ) {
                                Text("Join", color = PrimaryDark, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}
