package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.RoyalVibeSeedData
import com.example.model.GiftItem
import com.example.model.VoiceSeat
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.RoyalVibeUiState

/** Screen 7: Voice Chat Room (Stage BG + Admin, Co-Host, VIP & User Frames + Animated Gift CTA) */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VoiceRoomScreen(
    state: RoyalVibeUiState,
    onBack: () -> Unit,
    onMicToggle: () -> Unit,
    onSpeakerToggle: () -> Unit,
    onMusicToggle: () -> Unit,
    onRaiseHand: () -> Unit,
    onSeatClick: (Int) -> Unit,
    onToggleSeatLock: (Int) -> Unit,
    onCapacityChange: (Int) -> Unit,
    onCycleBackground: () -> Unit,
    onUpdateAnnouncement: (String) -> Unit,
    onSendChat: (String) -> Unit,
    onSendGift: (GiftItem, String, Int) -> Boolean,
    onOpenFullGiftCenter: () -> Unit,
    onOpenRecharge: () -> Unit
) {
    val context = LocalContext.current
    val room = state.rooms.find { it.id == state.activeRoomId } ?: state.rooms.first()

    var chatInput by remember { mutableStateOf("") }
    var isFollowing by remember { mutableStateOf(false) }
    var showGiftSheet by remember { mutableStateOf(false) }
    var showToolsSheet by remember { mutableStateOf(false) }
    var selectedSeatForAction by remember { mutableStateOf<VoiceSeat?>(null) }
    var giftRecipient by remember { mutableStateOf(room.hostName) }
    var announcementDraft by remember { mutableStateOf(room.announcement) }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) {
        onMicToggle()
    }

    val bgDrawable = when (state.roomBackgroundIndex) {
        1 -> R.drawable.img_royal_palace_bg
        2 -> R.drawable.img_hero_party_banner
        else -> R.drawable.bg_voice_room_stage
    }

    val infinite = rememberInfiniteTransition(label = "room_3d_pulse")
    val stageGlow by infinite.animateFloat(
        initialValue = 0.78f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1500, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "stage_glow"
    )
    val cardTilt by infinite.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(tween(2200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "card_tilt"
    )
    val density = LocalDensity.current.density

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgMidnight)
    ) {
        // 1st Uploaded Voice Room Stage Background
        Image(
            painter = painterResource(bgDrawable),
            contentDescription = "Royal Vibe Voice Room Stage",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .alpha(0.76f)
        )
        // Subtle glassy gradient vignette for seat/text readability
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xA60B061D), Color(0x52150B33), Color(0xD809061A))
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // Top Bar: Back | Room Emblem + Name + ID + Heat | Follow Button | More Menu
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(42.dp)
                        .shadow(8.dp, CircleShape, ambientColor = LuxuryGold, spotColor = NeonPink)
                        .clip(CircleShape)
                        .background(Color(0x9923104C))
                        .border(1.2.dp, GoldBorderBrush, CircleShape)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Leave Room", tint = LuxuryGold)
                }

                Spacer(Modifier.width(8.dp))

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(22.dp))
                        .background(Color(0x8C170C36))
                        .border(1.dp, Color(0x55FFD36A), RoundedCornerShape(22.dp))
                        .padding(horizontal = 8.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(R.drawable.img_crown_sticker),
                        contentDescription = null,
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                    )
                    Spacer(Modifier.width(6.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${room.name} \uD83D\uDC9C",
                            color = TextPrimary,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("ID: ${room.id}", color = TextSecondary, fontSize = 10.sp)
                            Spacer(Modifier.width(6.dp))
                            Text("\uD83D\uDD25 ${room.popularityText}", color = LuxuryGold, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(Modifier.width(6.dp))

                // 3D Glowing Follow Pill
                Box(
                    modifier = Modifier
                        .royalNeonGlow(if (isFollowing) LuxuryGold else NeonPink, RoyalPurple, cornerRadius = 20.dp, intensity = 0.9f)
                        .clip(RoundedCornerShape(20.dp))
                        .background(if (isFollowing) Color(0xFF7A4500) else Color(0xFF2D096B))
                        .padding(bottom = 2.5.dp)
                        .clickable { isFollowing = !isFollowing }
                        .testTag("room_follow_button")
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (isFollowing) GoldLinearBrush else PurpleNeonBrush)
                            .border(1.2.dp, Color(0xCCFFF3C4), RoundedCornerShape(20.dp))
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (isFollowing) Icons.Rounded.Check else Icons.Rounded.PersonAdd,
                                contentDescription = "Follow",
                                tint = if (isFollowing) PrimaryDark else Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = if (isFollowing) "Following" else "Follow",
                                color = if (isFollowing) PrimaryDark else Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }

                Spacer(Modifier.width(6.dp))

                IconButton(
                    onClick = { showToolsSheet = true },
                    modifier = Modifier
                        .size(40.dp)
                        .shadow(8.dp, CircleShape, ambientColor = LuxuryGold, spotColor = RoyalPurple)
                        .clip(CircleShape)
                        .background(Color(0x9923104C))
                        .border(1.dp, GoldBorderBrush, CircleShape)
                ) {
                    Icon(Icons.Rounded.MoreVert, contentDescription = "Room Tools", tint = LuxuryGold, modifier = Modifier.size(20.dp))
                }
            }

            // Announcement Strip + Online Count + Coins
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0x991A0D3D))
                        .border(1.dp, Color(0x559C6BFF), RoundedCornerShape(14.dp))
                        .clickable { showToolsSheet = true }
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.AutoMirrored.Rounded.VolumeUp, null, tint = LuxuryGold, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = room.announcement,
                        color = TextPrimary,
                        fontSize = 10.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(Icons.Rounded.ChevronRight, null, tint = LuxuryGold, modifier = Modifier.size(14.dp))
                }

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xAA21124A))
                        .border(1.dp, Color(0x55FFD36A), RoundedCornerShape(14.dp))
                        .clickable(onClick = onOpenRecharge)
                        .padding(horizontal = 9.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Group, null, tint = Color.White, modifier = Modifier.size(12.dp))
                    Spacer(Modifier.width(3.dp))
                    Text(room.popularityText, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }

            // Stage Row: Left Co-Host (5th Frame) | Center Big Admin/Host (6th Frame) | Right Co-Host (5th Frame)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left Co-Host Seat (5th uploaded frame: frame_cohost)
                StageRoleSeat(
                    name = state.user.username,
                    avatarRes = state.user.avatarRes,
                    role = RoyalFrameRole.COHOST,
                    frameSize = 68.dp,
                    isSpeaking = state.isMicOn,
                    isMuted = !state.isMicOn,
                    onClick = {
                        giftRecipient = state.user.username
                        showGiftSheet = true
                    }
                )

                // Center Big Admin / Host Seat (6th uploaded frame: frame_admin)
                StageRoleSeat(
                    name = room.hostName,
                    avatarRes = room.coverRes,
                    role = RoyalFrameRole.ADMIN,
                    frameSize = 106.dp,
                    isSpeaking = true,
                    isMuted = false,
                    onClick = {
                        giftRecipient = room.hostName
                        showGiftSheet = true
                    }
                )

                // Right Co-Host Seat (5th uploaded frame: frame_cohost)
                StageRoleSeat(
                    name = "Sweet Girl",
                    avatarRes = R.drawable.avatar_09,
                    role = RoyalFrameRole.COHOST,
                    frameSize = 68.dp,
                    isSpeaking = false,
                    isMuted = true,
                    onClick = {
                        giftRecipient = "Sweet Girl"
                        showGiftSheet = true
                    }
                )
            }

            // Speaker & Listener Grid (2 rows of 5 seats: VIP Frame 4th + Normal User Frame 3rd + Join Speaker/Listener)
            val seatRows = (state.roomSeats.size + 4) / 5
            LazyVerticalGrid(
                columns = GridCells.Fixed(5),
                modifier = Modifier
                    .fillMaxWidth()
                    .height((seatRows * 86).coerceAtMost(195).dp)
                    .padding(horizontal = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(state.roomSeats, key = { it.index }) { seat ->
                    VoiceSeatCell(
                        seat = seat,
                        onClick = {
                            if (seat.occupantName == null && !seat.isLocked) {
                                onSeatClick(seat.index)
                            } else {
                                selectedSeatForAction = seat
                            }
                        }
                    )
                }
            }

            Spacer(Modifier.height(4.dp))

            // Chat Feed (Left) + Floating Glowing Animated Send Gift Card (Right, matching 2nd mockup)
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                    contentPadding = PaddingValues(vertical = 4.dp)
                ) {
                    items(state.roomMessages) { msg ->
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (msg.isSystem) Color(0xAA3A1A78) else Color(0x99150B33))
                                .border(
                                    width = 0.8.dp,
                                    color = if (msg.isSystem) Color(0x66FFD36A) else Color(0x449C6BFF),
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .padding(horizontal = 9.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (msg.isSystem) {
                                Icon(Icons.Rounded.WorkspacePremium, null, tint = LuxuryGold, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(5.dp))
                            } else if (msg.vipTag != null) {
                                BadgeChip(msg.vipTag, brush = GoldLinearBrush, textColor = PrimaryDark)
                                Spacer(Modifier.width(5.dp))
                            }
                            Text(
                                text = if (msg.isSystem) msg.text else "${msg.sender}: ${msg.text}",
                                color = if (msg.isSystem) LuxuryGold else TextPrimary,
                                fontSize = 11.sp,
                                lineHeight = 14.sp
                            )
                        }
                    }
                }

                // Floating 3D Animated Send Gift Card with GIF-like animated gift icon
                val giftCardShape = RoundedCornerShape(18.dp)
                Column(
                    modifier = Modifier
                        .width(102.dp)
                        .graphicsLayer {
                            rotationY = cardTilt
                            cameraDistance = 14f * density
                        }
                        .royalNeonGlow(NeonPink, LuxuryGold, cornerRadius = 18.dp, intensity = 0.95f)
                        .clip(giftCardShape)
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xD945188F), Color(0xE621094D))
                            )
                        )
                        .border(1.4.dp, GoldBorderBrush, giftCardShape)
                        .clickable { showGiftSheet = true }
                        .testTag("room_floating_gift_card")
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    AnimatedGlowingSticker(
                        resId = R.drawable.gift_02_open,
                        contentDescription = "Animated Gift Box",
                        size = 54.dp,
                        glowColor = NeonPink,
                        secondaryGlow = LuxuryGold,
                        tiltAmplitude = 15f,
                        floatAmplitudeDp = 4f
                    )
                    Text(
                        text = "Send Gift",
                        color = LuxuryGold,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Show Love \u2764\uFE0F >",
                        color = Color.White,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }
            }

            // Bottom Control Row: Mute | Speaker | Animated Gift Icon | Type a message... + Send | More
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(listOf(Color.Transparent, Color(0xEE0B061D)))
                    )
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                RoomActionOrb(
                    icon = if (state.isMicOn) Icons.Rounded.Mic else Icons.Rounded.MicOff,
                    active = state.isMicOn,
                    label = "Mute",
                    onClick = {
                        val granted = ContextCompat.checkSelfPermission(
                            context, Manifest.permission.RECORD_AUDIO
                        ) == PackageManager.PERMISSION_GRANTED
                        if (!granted && !state.isMicOn) {
                            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        } else {
                            onMicToggle()
                        }
                    }
                )
                RoomActionOrb(
                    icon = if (state.isSpeakerOn) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                    active = state.isSpeakerOn,
                    label = "Speaker",
                    onClick = onSpeakerToggle
                )

                // Animated Glowing GIF-like Gift Button Orb
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clickable { showGiftSheet = true }
                        .testTag("room_gift_button")
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .royalNeonGlow(LuxuryGold, NeonPink, cornerRadius = 22.dp, intensity = 0.95f)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(listOf(Color(0xFF9C42F5), Color(0xFF2D105E)))
                            )
                            .border(1.4.dp, GoldBorderBrush, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        AnimatedGlowingSticker(
                            resId = R.drawable.gift_09_pink_bow,
                            contentDescription = "Send Gift",
                            size = 34.dp,
                            glowColor = LuxuryGold,
                            secondaryGlow = NeonPink,
                            tiltAmplitude = 14f,
                            floatAmplitudeDp = 2.5f
                        )
                    }
                    Text("Gift", color = LuxuryGold, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }

                // Message Input Pill with Send Button
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .shadow(8.dp, RoundedCornerShape(22.dp), ambientColor = RoyalPurple, spotColor = NeonPink)
                        .clip(RoundedCornerShape(22.dp))
                        .background(Color(0xCC170C38))
                        .border(1.1.dp, Brush.linearGradient(listOf(LuxuryGold.copy(alpha = stageGlow), NeonPink)), RoundedCornerShape(22.dp))
                        .padding(start = 12.dp, end = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BasicTextField(
                        value = chatInput,
                        onValueChange = { chatInput = it },
                        singleLine = true,
                        textStyle = TextStyle(color = TextPrimary, fontSize = 12.sp),
                        cursorBrush = SolidColor(LuxuryGold),
                        modifier = Modifier.weight(1f),
                        decorationBox = { innerTextField ->
                            if (chatInput.isEmpty()) {
                                Text("Type a message...", color = TextMuted, fontSize = 11.sp, maxLines = 1)
                            }
                            innerTextField()
                        }
                    )
                    IconButton(
                        onClick = {
                            onSendChat(chatInput)
                            chatInput = ""
                        },
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(PurpleNeonBrush)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = "Send Chat",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                RoomActionOrb(
                    icon = Icons.Rounded.MoreHoriz,
                    active = showToolsSheet,
                    label = "More",
                    onClick = { showToolsSheet = true }
                )
            }
        }
    }

    // Quick Gift Bottom Sheet inside Voice Room
    if (showGiftSheet) {
        ModalBottomSheet(
            onDismissRequest = { showGiftSheet = false },
            containerColor = PrimaryDark,
            contentColor = TextPrimary
        ) {
            var selectedGift by remember { mutableStateOf(RoyalVibeSeedData.gifts.first()) }
            var qty by remember { mutableIntStateOf(1) }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Send Royal Gift", style = MaterialTheme.typography.titleLarge.copy(color = LuxuryGold))
                        Text("To: $giftRecipient • Balance: %,d".format(state.wallet.totalCoins), color = TextSecondary, fontSize = 12.sp)
                    }
                    TextButton(onClick = {
                        showGiftSheet = false
                        onOpenFullGiftCenter()
                    }) {
                        Text("Full Gift Center >", color = NeonPink, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(Modifier.height(8.dp))
                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    modifier = Modifier.height(210.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(RoyalVibeSeedData.gifts.take(8)) { gift ->
                        val isSel = selectedGift.id == gift.id
                        Column(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (isSel) Color(0x557038DB) else GlassSurface)
                                .border(1.5.dp, if (isSel) LuxuryGold else GlassBorderPurple, RoundedCornerShape(14.dp))
                                .clickable { selectedGift = gift }
                                .padding(6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            AnimatedGlowingSticker(
                                resId = gift.imageRes,
                                contentDescription = gift.name,
                                size = 40.dp,
                                glowColor = Color(gift.accentHex),
                                secondaryGlow = LuxuryGold
                            )
                            Text(gift.name, color = TextPrimary, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("\uD83E\uDE99 ${gift.price}", color = LuxuryGold, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(1, 5, 10).forEach { q ->
                        Surface(
                            onClick = { qty = q },
                            shape = RoundedCornerShape(12.dp),
                            color = if (qty == q) RoyalPurple else GlassSurface,
                            border = BorderStroke(1.dp, if (qty == q) LuxuryGold else GlassBorderPurple)
                        ) {
                            Text("x$q", color = TextPrimary, modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp), fontWeight = FontWeight.Bold)
                        }
                    }
                    PurpleNeonButton(
                        text = "Send ${selectedGift.price * qty} \uD83E\uDE99",
                        onClick = {
                            if (onSendGift(selectedGift, giftRecipient, qty)) {
                                showGiftSheet = false
                            }
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(12.dp))
            }
        }
    }

    // Room Tools / Owner Controls Sheet
    if (showToolsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showToolsSheet = false },
            containerColor = PrimaryDark,
            contentColor = TextPrimary
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Room Controls & Effects", style = MaterialTheme.typography.titleLarge.copy(color = LuxuryGold))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    PurpleNeonButton(
                        text = if (state.isHandRaised) "Hand Raised \u270B" else "Raise Hand",
                        onClick = { onRaiseHand() },
                        modifier = Modifier.weight(1f)
                    )
                    GoldGradientButton(
                        text = if (state.isRoomMusicPlaying) "Pause Music" else "Play Music \uD83C\uDFB5",
                        onClick = { onMusicToggle() },
                        modifier = Modifier.weight(1f)
                    )
                }
                Text("Seat Capacity", color = TextSecondary, fontSize = 13.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf(10, 12, 16).forEach { cap ->
                        val active = state.roomSeats.size == cap
                        Surface(
                            onClick = { onCapacityChange(cap) },
                            shape = RoundedCornerShape(14.dp),
                            color = if (active) RoyalPurple else GlassSurface,
                            border = BorderStroke(1.dp, if (active) LuxuryGold else GlassBorderPurple),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 10.dp)) {
                                Text("$cap Seats", color = TextPrimary, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
                OutlinedTextField(
                    value = announcementDraft,
                    onValueChange = { announcementDraft = it },
                    label = { Text("Room Announcement") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = { onCycleBackground() },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Switch Stage BG", color = LuxuryGold)
                    }
                    GoldGradientButton(
                        text = "Save Notice",
                        onClick = {
                            onUpdateAnnouncement(announcementDraft)
                            showToolsSheet = false
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(10.dp))
            }
        }
    }

    // Seat Action Dialog
    selectedSeatForAction?.let { seat ->
        AlertDialog(
            onDismissRequest = { selectedSeatForAction = null },
            containerColor = PrimaryDark,
            titleContentColor = LuxuryGold,
            textContentColor = TextPrimary,
            title = { Text("Seat ${seat.index + 1} • ${seat.occupantName ?: "Empty"}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (seat.occupantName != null) {
                        val badgeLabel = if (seat.isVipMember) "VIP Frame Active \uD83D\uDC51" else "Standard User Frame"
                        Text("$badgeLabel\nSend a royal gift or manage seat permissions.")
                    } else {
                        Text("Lock this seat or invite a listener from the room.")
                    }
                }
            },
            confirmButton = {
                if (seat.occupantName != null) {
                    TextButton(onClick = {
                        giftRecipient = seat.occupantName
                        selectedSeatForAction = null
                        showGiftSheet = true
                    }) {
                        Text("Send Gift \uD83C\uDF81", color = LuxuryGold)
                    }
                } else {
                    TextButton(onClick = {
                        onToggleSeatLock(seat.index)
                        selectedSeatForAction = null
                    }) {
                        Text(if (seat.isLocked) "Unlock Seat" else "Lock Seat", color = LuxuryGold)
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    if (seat.isCurrentUser) onSeatClick(seat.index)
                    else onToggleSeatLock(seat.index)
                    selectedSeatForAction = null
                }) {
                    Text(
                        text = if (seat.isCurrentUser) "Leave Seat" else if (seat.isLocked) "Unlock" else "Lock / Mute",
                        color = NeonPink
                    )
                }
            }
        )
    }
}

@Composable
private fun StageRoleSeat(
    name: String,
    avatarRes: Int,
    role: RoyalFrameRole,
    frameSize: androidx.compose.ui.unit.Dp,
    isSpeaking: Boolean,
    isMuted: Boolean,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 2.dp, vertical = 2.dp)
    ) {
        RoyalFramedAvatar(
            avatarRes = avatarRes,
            role = role,
            frameSize = frameSize,
            isSpeaking = isSpeaking && !isMuted,
            contentDescription = name
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xBB160B35))
                .border(
                    width = 0.9.dp,
                    color = if (role == RoyalFrameRole.ADMIN) LuxuryGold else Color(0x88FF4FAD),
                    shape = RoundedCornerShape(12.dp)
                )
                .padding(horizontal = 8.dp, vertical = 2.dp)
        ) {
            Icon(
                imageVector = if (isMuted) Icons.Rounded.MicOff else Icons.Rounded.Mic,
                contentDescription = null,
                tint = if (isMuted) LiveCrimson else EmeraldOnline,
                modifier = Modifier.size(11.dp)
            )
            Spacer(Modifier.width(3.dp))
            Text(
                text = if (role == RoyalFrameRole.ADMIN) "$name \uD83D\uDC51" else name,
                color = if (role == RoyalFrameRole.ADMIN) LuxuryGold else TextPrimary,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun VoiceSeatCell(
    seat: VoiceSeat,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 2.dp)
    ) {
        if (seat.occupantName != null) {
            val frameRole = if (seat.isVipMember || seat.roleTag?.contains("VIP", ignoreCase = true) == true) {
                RoyalFrameRole.VIP
            } else {
                RoyalFrameRole.USER
            }
            RoyalFramedAvatar(
                avatarRes = seat.avatarRes,
                role = frameRole,
                frameSize = 60.dp,
                isSpeaking = seat.isSpeaking && !seat.isMuted,
                contentDescription = seat.occupantName
            )
            Spacer(Modifier.height(1.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xAA160C35))
                    .padding(horizontal = 4.dp, vertical = 1.dp)
            ) {
                Text(
                    text = seat.occupantName,
                    color = if (frameRole == RoyalFrameRole.VIP) LuxuryGold else TextPrimary,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.widthIn(max = 48.dp)
                )
                Spacer(Modifier.width(2.dp))
                Icon(
                    imageVector = if (seat.isMuted) Icons.Rounded.MicOff else Icons.Rounded.Mic,
                    contentDescription = null,
                    tint = if (seat.isMuted) LiveCrimson else EmeraldOnline,
                    modifier = Modifier.size(9.dp)
                )
            }
        } else {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .shadow(8.dp, CircleShape, ambientColor = RoyalPurple, spotColor = NeonPink)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(listOf(Color(0xAA4D1DA8), Color(0xCC1A0C3B)))
                    )
                    .border(
                        width = 1.3.dp,
                        brush = if (seat.isLocked) Brush.linearGradient(listOf(DangerRed, DangerRed))
                        else Brush.linearGradient(listOf(LuxuryGold, NeonPink)),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (seat.isLocked) Icons.Rounded.Lock else Icons.Rounded.Mic,
                    contentDescription = "Join seat ${seat.index + 1}",
                    tint = if (seat.isLocked) DangerRed else Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(Modifier.height(3.dp))
            Text(
                text = when {
                    seat.isLocked -> "Locked"
                    seat.index < 5 -> "Speaker"
                    else -> "Listener"
                },
                color = TextSecondary,
                fontSize = 9.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun RoomActionOrb(
    icon: ImageVector,
    active: Boolean,
    label: String,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .royalNeonGlow(
                    glowColor = if (active) LuxuryGold else RoyalPurple,
                    secondaryColor = NeonPink,
                    cornerRadius = 21.dp,
                    intensity = if (active) 0.9f else 0.55f
                )
                .clip(CircleShape)
                .background(
                    if (active) Brush.verticalGradient(listOf(Color(0xFF6B2AD6), Color(0xFF33116E)))
                    else Brush.verticalGradient(listOf(Color(0xCC291454), Color(0xCC130A2B)))
                )
                .border(1.2.dp, if (active) LuxuryGold else GlassBorderPurple, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = label, tint = if (active) LuxuryGold else TextSecondary, modifier = Modifier.size(20.dp))
        }
        Text(label, color = if (active) LuxuryGold else TextSecondary, fontSize = 9.sp, fontWeight = FontWeight.Medium)
    }
}
