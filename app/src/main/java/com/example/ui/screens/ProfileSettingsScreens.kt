package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.RoyalVibeSeedData
import com.example.model.Routes
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.RoyalVibeUiState

/** Screen 10 / 20: Profile (Mockup Layout + Ornate Royal Vibe Frame + 3D Glowing Cards & Buttons) */
@Composable
fun ProfileScreen(
    state: RoyalVibeUiState,
    onBack: () -> Unit = {},
    onNavigate: (String) -> Unit,
    onSelectPresetAvatar: (com.example.model.PresetAvatar) -> Unit,
    onSelectGalleryPhoto: (String) -> Unit,
    onShowMessage: (String) -> Unit,
    onLogout: () -> Unit = { onNavigate(Routes.LOGIN) }
) {
    var showAvatarSheet by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }
    val galleryPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) onSelectGalleryPhoto(uri.toString())
    }

    RoyalBackground(showPalaceGlow = true) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 8.dp, bottom = 108.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top Bar: 3D Back Button | "Profile" Pill | 3D Settings Button
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .royalNeonGlow(NeonPink, RoyalPurple, cornerRadius = 22.dp, intensity = 0.85f)
                            .clip(CircleShape)
                            .background(Brush.verticalGradient(listOf(Color(0xFF5A25C2), Color(0xFF1F0A4A))))
                            .border(1.3.dp, GoldBorderBrush, CircleShape)
                            .clickable(onClick = onBack),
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
                            .royalNeonGlow(RoyalPurple, NeonPink, cornerRadius = 20.dp, intensity = 0.7f)
                            .clip(RoundedCornerShape(20.dp))
                            .background(Brush.verticalGradient(listOf(Color(0xDD2E1463), Color(0xEE13082C))))
                            .border(1.2.dp, GoldBorderBrush, RoundedCornerShape(20.dp))
                            .padding(horizontal = 24.dp, vertical = 7.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Profile",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold
                            )
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .royalNeonGlow(NeonPink, RoyalPurple, cornerRadius = 22.dp, intensity = 0.85f)
                            .clip(CircleShape)
                            .background(Brush.verticalGradient(listOf(Color(0xFF5A25C2), Color(0xFF1F0A4A))))
                            .border(1.3.dp, GoldBorderBrush, CircleShape)
                            .clickable { onNavigate(Routes.SETTINGS) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = "Settings",
                            tint = LuxuryGold
                        )
                    }
                }
            }

            // Hero Section: Left Ornate Royal Frame Avatar + Camera Badge | Right Brand + Username + Lv + VIP Badge
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left: Profile Photo inside 2nd Uploaded Ornate Frame + Camera Picker Orb
                    Box(
                        modifier = Modifier
                            .clickable { showAvatarSheet = true }
                    ) {
                        RoyalProfileFrameAvatar(
                            avatarRes = state.user.avatarRes,
                            customPhotoUri = state.user.customPhotoUri,
                            frameWidth = 152.dp,
                            contentDescription = state.user.username
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .offset(x = (-6).dp, y = (-32).dp)
                                .size(34.dp)
                                .royalNeonGlow(NeonPink, LuxuryGold, cornerRadius = 17.dp, intensity = 0.95f)
                                .clip(CircleShape)
                                .background(PurpleNeonBrush)
                                .border(1.5.dp, LuxuryGold, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PhotoCamera,
                                contentDescription = "Change Profile Photo",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Spacer(Modifier.width(10.dp))

                    // Right: Royal Vibe Crown Header + User Name + Lv + VIP Shield
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Image(
                                painter = painterResource(R.drawable.img_crown_sticker),
                                contentDescription = null,
                                modifier = Modifier.size(26.dp)
                            )
                            Text(
                                text = "ROYAL VIBE",
                                color = LuxuryGold,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = "— ORIGINALS —",
                                color = Color(0xFFE5DBFF),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.8.sp
                            )
                        }

                        Spacer(Modifier.height(2.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "${state.user.username} \uD83D\uDC51",
                                        color = TextPrimary,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 15.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                // Lv.12 Glowing Pill + Edit Trigger
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .royalNeonGlow(RoyalPurple, NeonPink, cornerRadius = 14.dp, intensity = 0.7f)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(Brush.horizontalGradient(listOf(Color(0xFF471894), Color(0xFF210B47))))
                                            .border(1.dp, NeonPink, RoundedCornerShape(14.dp))
                                            .padding(horizontal = 9.dp, vertical = 3.dp)
                                    ) {
                                        Icon(Icons.Rounded.Star, null, tint = LuxuryGold, modifier = Modifier.size(13.dp))
                                        Spacer(Modifier.width(3.dp))
                                        Text(
                                            text = "Lv.${state.user.level}",
                                            color = Color.White,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(Color(0xAA291454))
                                            .border(0.8.dp, GlassBorderGold, RoundedCornerShape(10.dp))
                                            .clickable { onNavigate(Routes.EDIT_PROFILE) }
                                            .padding(horizontal = 7.dp, vertical = 3.dp)
                                    ) {
                                        Text("Edit", color = LuxuryGold, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                }

                                Text(
                                    text = state.user.bio.ifBlank { "Royal Vibe Lover ❤️" },
                                    color = Color(0xFFE7DEFF),
                                    fontSize = 11.sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Spacer(Modifier.width(4.dp))

                            // Right VIP5 Wreath Badge
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onNavigate(Routes.VIP_CENTER) }
                                    .padding(2.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(60.dp)
                                        .royalNeonGlow(LuxuryGold, Color(0xFFFF8800), cornerRadius = 30.dp, intensity = 0.95f)
                                        .clip(CircleShape)
                                        .background(
                                            Brush.radialGradient(listOf(Color(0xFF6A29C7), Color(0xFF240B4D)))
                                        )
                                        .border(2.dp, GoldLinearBrush, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("\uD83D\uDC51", fontSize = 13.sp)
                                        Text(
                                            text = "VIP${state.user.vipLevel}",
                                            color = LuxuryGold,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 13.sp
                                        )
                                    }
                                }
                                Spacer(Modifier.height(2.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(GoldLinearBrush)
                                        .padding(horizontal = 6.dp, vertical = 1.5.dp)
                                ) {
                                    Text(
                                        text = "Premium Member",
                                        color = PrimaryDark,
                                        fontSize = 7.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 4-Column Stats Bar: Points | Followers | Following | Gifts (matching 1st image)
            item {
                GlassCard(goldBorder = true, cornerRadius = 20.dp) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 11.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ProfileStatColumn(
                            icon = Icons.Rounded.PlayArrow,
                            iconTint = LuxuryGold,
                            value = "%,d".format(state.wallet.totalCoins),
                            label = "Points",
                            modifier = Modifier.weight(1f),
                            onClick = { onNavigate(Routes.RANKING) }
                        )
                        StatsGoldDivider()
                        ProfileStatColumn(
                            icon = Icons.Rounded.Star,
                            iconTint = LuxuryGold,
                            value = "%,d".format(state.user.followers),
                            label = "Followers",
                            modifier = Modifier.weight(1f),
                            onClick = { onNavigate(Routes.FRIENDS) }
                        )
                        StatsGoldDivider()
                        ProfileStatColumn(
                            icon = Icons.Rounded.Groups,
                            iconTint = Color(0xFFE9DBFF),
                            value = "%,d".format(state.user.following),
                            label = "Following",
                            modifier = Modifier.weight(1f),
                            onClick = { onNavigate(Routes.FRIENDS) }
                        )
                        StatsGoldDivider()
                        ProfileStatColumn(
                            icon = Icons.Rounded.CardGiftcard,
                            iconTint = LuxuryGold,
                            value = "%,d".format(state.user.giftsReceived),
                            label = "Gifts",
                            modifier = Modifier.weight(1f),
                            onClick = { onNavigate(Routes.GIFT_CENTER) }
                        )
                    }
                }
            }

            // Menu Item 1: My Membership + Glowing Upgrade Pill
            item {
                ProfileMenuRowCard(
                    icon = Icons.Rounded.WorkspacePremium,
                    iconTint = LuxuryGold,
                    title = "My Membership",
                    subtitle = "VIP${state.user.vipLevel} - Premium Member",
                    subtitleColor = LuxuryGold,
                    onClick = { onNavigate(Routes.VIP_CENTER) },
                    trailingContent = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Royal3DPillButton(
                                text = "Upgrade",
                                goldStyle = true,
                                fontSizeSp = 11,
                                onClick = { onNavigate(Routes.VIP_CENTER) }
                            )
                            Spacer(Modifier.width(6.dp))
                            Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = Color.White)
                        }
                    }
                )
            }

            // Menu Item 2: My Favourite
            item {
                ProfileMenuRowCard(
                    icon = Icons.Rounded.Favorite,
                    iconTint = NeonPink,
                    title = "My Favourite",
                    subtitle = "Your favourite rooms & friends",
                    onClick = { onNavigate(Routes.FRIENDS) }
                )
            }

            // Menu Item 3: Room History
            item {
                ProfileMenuRowCard(
                    icon = Icons.Rounded.Schedule,
                    iconTint = Color(0xFFE6D4FF),
                    title = "Room History",
                    subtitle = "Recently visited voice rooms",
                    onClick = { onNavigate(Routes.ROOM_MANAGEMENT) }
                )
            }

            // Menu Item 4: My Wallet
            item {
                ProfileMenuRowCard(
                    icon = Icons.Rounded.AccountBalanceWallet,
                    iconTint = LuxuryGold,
                    title = "My Wallet",
                    subtitle = "Balance: \uD83E\uDE99 %,d Coins".format(state.wallet.totalCoins),
                    subtitleColor = LuxuryGold,
                    onClick = { onNavigate(Routes.WALLET) }
                )
            }

            // Menu Item 5: Help & Support
            item {
                ProfileMenuRowCard(
                    icon = Icons.Rounded.HeadsetMic,
                    iconTint = Color(0xFFE6D4FF),
                    title = "Help & Support",
                    subtitle = "Get help anytime",
                    onClick = { onNavigate(Routes.HELP_SUPPORT) }
                )
            }

            // Menu Item 6: About Royal Vibe
            item {
                ProfileMenuRowCard(
                    icon = Icons.Rounded.Info,
                    iconTint = Color(0xFFE6D4FF),
                    title = "About Royal Vibe",
                    subtitle = "Version 1.0.0",
                    onClick = { showAboutDialog = true }
                )
            }

            // Quick Utility Strip: Family, Wheel, Badges, Share (keeps deep features 1-tap away!)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ProfileMiniAction("Family", Icons.Rounded.Castle, Modifier.weight(1f)) { onNavigate(Routes.FAMILY) }
                    ProfileMiniAction("Game", Icons.Rounded.SportsEsports, Modifier.weight(1f)) { onNavigate(Routes.LUCKY_WHEEL) }
                    ProfileMiniAction("Badges", Icons.Rounded.MilitaryTech, Modifier.weight(1f)) { onNavigate(Routes.ACHIEVEMENTS) }
                    ProfileMiniAction("Share", Icons.Rounded.Share, Modifier.weight(1f)) {
                        onShowMessage("Profile link royalvibe.app/u/${state.user.userId} copied!")
                    }
                }
            }

            // Bottom Full-Width 3D Glowing Purple Logout Button (matching 1st image)
            item {
                Spacer(Modifier.height(2.dp))
                PurpleNeonButton(
                    text = "Logout",
                    icon = Icons.AutoMirrored.Rounded.Logout,
                    onClick = onLogout,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "profile_logout_button"
                )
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

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            containerColor = PrimaryDark,
            titleContentColor = LuxuryGold,
            textContentColor = TextPrimary,
            title = { Text("\uD83D\uDC51 About Royal Vibe") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Royal Vibe Originals — Version 1.0.0", fontWeight = FontWeight.Bold)
                    Text("Live voice party rooms, 3D luxury gifts, VIP clubs, and royal rankings.", color = TextSecondary, fontSize = 13.sp)
                    Text("User ID: ${state.user.userId} • ${state.user.country}", color = LuxuryGold, fontSize = 12.sp)
                }
            },
            confirmButton = {
                Royal3DPillButton(
                    text = "30 Screens",
                    goldStyle = true,
                    onClick = {
                        showAboutDialog = false
                        onNavigate(Routes.SCREEN_GALLERY)
                    }
                )
            },
            dismissButton = {
                TextButton(onClick = { showAboutDialog = false }) {
                    Text("Close", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun StatsGoldDivider() {
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(34.dp)
            .background(
                Brush.verticalGradient(listOf(Color.Transparent, LuxuryGold.copy(alpha = 0.7f), Color.Transparent))
            )
    )
}

@Composable
private fun ProfileStatColumn(
    icon: ImageVector,
    iconTint: Color,
    value: String,
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 3.dp)
    ) {
        Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(18.dp))
        Spacer(Modifier.height(2.dp))
        Text(value, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, maxLines = 1)
        Text(label, color = Color(0xFFD9CFFF), fontSize = 10.sp, maxLines = 1)
    }
}

@Composable
private fun ProfileMenuRowCard(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    subtitleColor: Color = Color(0xFFD2C7F5),
    onClick: () -> Unit,
    trailingContent: (@Composable () -> Unit)? = null
) {
    GlassCard(
        goldBorder = true,
        cornerRadius = 24.dp,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .royalNeonGlow(iconTint, RoyalPurple, cornerRadius = 19.dp, intensity = 0.6f)
                    .clip(CircleShape)
                    .background(Color(0xBB261052))
                    .border(1.dp, iconTint.copy(alpha = 0.6f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = title, tint = iconTint, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp,
                    maxLines = 1
                )
                Text(
                    text = subtitle,
                    color = subtitleColor,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (trailingContent != null) {
                trailingContent()
            } else {
                Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = Color.White)
            }
        }
    }
}

@Composable
private fun ProfileMiniAction(
    label: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    GlassCard(modifier = modifier, cornerRadius = 16.dp, onClick = onClick) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = label, tint = LuxuryGold, modifier = Modifier.size(18.dp))
            Spacer(Modifier.height(2.dp))
            Text(label, color = TextPrimary, fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1)
        }
    }
}

@Composable
private fun ProfileTile(label: String, icon: ImageVector, modifier: Modifier = Modifier, onClick: () -> Unit) {
    GlassCard(modifier = modifier, onClick = onClick) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = label, tint = LuxuryGold, modifier = Modifier.size(22.dp))
            Spacer(Modifier.height(4.dp))
            Text(label, color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
        }
    }
}

/** Screen 11 (10 in Image 2): Edit Profile */
@Composable
fun EditProfileScreen(
    state: RoyalVibeUiState,
    onBack: () -> Unit,
    onSave: (String, String, String, String, String?) -> Unit,
    onSelectPresetAvatar: (com.example.model.PresetAvatar) -> Unit
) {
    var username by remember { mutableStateOf(state.user.username) }
    var gender by remember { mutableStateOf(state.user.gender) }
    var bio by remember { mutableStateOf(state.user.bio) }
    var country by remember { mutableStateOf(state.user.country) }
    var photoUri by remember { mutableStateOf(state.user.customPhotoUri) }
    var selectedPreset by remember { mutableStateOf<com.example.model.PresetAvatar?>(null) }
    val selectedAvatarRes = selectedPreset?.resId ?: state.user.avatarRes

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            photoUri = uri.toString()
            selectedPreset = null
        }
    }

    RoyalBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            RoyalTopBar(
                title = "Edit Profile",
                onBack = onBack,
                rightIcon = Icons.Rounded.Check,
                onRightClick = {
                    onSave(username, gender, bio, country, photoUri)
                    if (photoUri == null) selectedPreset?.let(onSelectPresetAvatar)
                    onBack()
                }
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier.clickable {
                        picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    }
                ) {
                    RoyalAvatar(
                        avatarRes = selectedAvatarRes,
                        customPhotoUri = photoUri,
                        size = 96.dp,
                        hasRoyalWreath = true
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(GoldLinearBrush),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.CameraAlt, contentDescription = "Change Photo", tint = PrimaryDark, modifier = Modifier.size(18.dp))
                    }
                }

                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text("Username") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = state.user.userId,
                    onValueChange = {},
                    enabled = false,
                    label = { Text("User ID") },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    listOf("Male", "Female").forEach { g ->
                        val active = gender == g
                        Surface(
                            onClick = { gender = g },
                            shape = RoundedCornerShape(16.dp),
                            color = if (active) RoyalPurple else GlassSurface,
                            border = BorderStroke(1.dp, if (active) LuxuryGold else GlassBorderPurple),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 12.dp)) {
                                Text(g, color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = bio,
                    onValueChange = { bio = it },
                    label = { Text("Bio") },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = country,
                    onValueChange = { country = it },
                    label = { Text("Country") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                // Preset Avatars + Gallery Strip
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    item {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(GlassSurface)
                                .border(1.dp, GlassBorderPurple, RoundedCornerShape(12.dp))
                                .clickable {
                                    picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = "Add Gallery Photo", tint = LuxuryGold)
                        }
                    }
                    items(RoyalVibeSeedData.presetAvatars) { preset ->
                        val active = photoUri == null && selectedAvatarRes == preset.resId
                        Image(
                            painter = painterResource(preset.resId),
                            contentDescription = preset.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(64.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .border(if (active) 2.dp else 1.dp, if (active) LuxuryGold else GlassBorderPurple, RoundedCornerShape(12.dp))
                                .clickable {
                                    photoUri = null
                                    selectedPreset = preset
                                }
                        )
                    }
                }

                Spacer(Modifier.height(6.dp))
                GoldGradientButton(
                    text = "Save Changes",
                    leadingEmoji = "\uD83D\uDC51",
                    onClick = {
                        onSave(username, gender, bio, country, photoUri)
                        if (photoUri == null) selectedPreset?.let(onSelectPresetAvatar)
                        onBack()
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

/** Screen 19: Settings (3D Glowing Gold-Bordered Capsule List) */
@Composable
fun SettingsScreen(
    state: RoyalVibeUiState,
    onBack: () -> Unit,
    onNavigate: (String) -> Unit,
    onTogglePush: (Boolean) -> Unit,
    onToggleTheme: (Boolean) -> Unit,
    onSelectLanguage: (String) -> Unit,
    onClearCache: () -> Unit,
    onLogout: () -> Unit
) {
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showDownloadDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }
    var showLogoutConfirm by remember { mutableStateOf(false) }
    var wifiOnlyDownloads by remember { mutableStateOf(true) }
    var downloadQuality by remember { mutableStateOf("HD 1080p") }

    val unreadNotifications = remember(state.notifications) {
        state.notifications.count { it.isUnread }
    }

    RoyalBackground(showPalaceGlow = true) {
        Column(modifier = Modifier.fillMaxSize()) {
            RoyalVibeMemberTopBar(
                onBack = onBack,
                rightIcon = Icons.Rounded.Notifications,
                rightContentDescription = "Notifications",
                onRightClick = { onNavigate(Routes.NOTIFICATIONS) },
                badgeCount = unreadNotifications
            )

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 2.dp, bottom = 108.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Ornate Laurel Settings Header Pill
                item {
                    SettingsLaurelHeader()
                }

                // 1. Account Settings
                item {
                    Settings3DCapsuleCard(
                        title = "Account Settings",
                        subtitle = "Update your profile information",
                        icon = Icons.Rounded.Groups,
                        onClick = { onNavigate(Routes.EDIT_PROFILE) }
                    )
                }

                // 2. Privacy Settings
                item {
                    Settings3DCapsuleCard(
                        title = "Privacy Settings",
                        subtitle = "Manage your privacy and data",
                        icon = Icons.Rounded.Lock,
                        onClick = { onNavigate(Routes.PRIVACY_SETTINGS) }
                    )
                }

                // 3. Notification Settings
                item {
                    Settings3DCapsuleToggleCard(
                        title = "Notification Settings",
                        subtitle = "Control your notifications",
                        icon = Icons.Rounded.Notifications,
                        checked = state.settings.pushNotifications,
                        onCheckedChange = onTogglePush
                    )
                }

                // 4. Language
                item {
                    Settings3DCapsuleCard(
                        title = "Language",
                        subtitle = null,
                        trailingText = state.settings.language,
                        icon = Icons.Rounded.Language,
                        onClick = { showLanguageDialog = true }
                    )
                }

                // 5. Dark Mode
                item {
                    Settings3DCapsuleToggleCard(
                        title = "Dark Mode",
                        subtitle = null,
                        icon = Icons.Rounded.DarkMode,
                        checked = state.settings.royalAmethystMode,
                        onCheckedChange = onToggleTheme
                    )
                }

                // 6. Download Settings
                item {
                    Settings3DCapsuleCard(
                        title = "Download Settings",
                        subtitle = "Manage video download options",
                        icon = Icons.Rounded.DownloadForOffline,
                        onClick = { showDownloadDialog = true }
                    )
                }

                // 7. Clear Cache
                item {
                    Settings3DCapsuleCard(
                        title = "Clear Cache",
                        subtitle = null,
                        trailingText = state.settings.cacheSizeMb,
                        icon = Icons.Rounded.DeleteOutline,
                        onClick = onClearCache
                    )
                }

                // 8. Help & Support
                item {
                    Settings3DCapsuleCard(
                        title = "Help & Support",
                        subtitle = "Get help and contact us",
                        icon = Icons.Rounded.HeadsetMic,
                        onClick = { onNavigate(Routes.HELP_SUPPORT) }
                    )
                }

                // 9. About Royal Vibe
                item {
                    Settings3DCapsuleCard(
                        title = "About Royal Vibe",
                        subtitle = "App version, terms and policies",
                        icon = Icons.Rounded.Info,
                        onClick = { showAboutDialog = true }
                    )
                }

                // 10. Log Out
                item {
                    Settings3DCapsuleCard(
                        title = "Log Out",
                        subtitle = "Sign out from your account",
                        icon = Icons.AutoMirrored.Rounded.Logout,
                        isDestructive = true,
                        onClick = { showLogoutConfirm = true }
                    )
                }
            }
        }
    }

    if (showLanguageDialog) {
        AlertDialog(
            onDismissRequest = { showLanguageDialog = false },
            containerColor = PrimaryDark,
            titleContentColor = LuxuryGold,
            title = { Text("Choose Language") },
            text = {
                Column {
                    listOf("English", "Hindi (\u0939\u093F\u0928\u094D\u0926\u0940)", "Punjabi", "Tamil").forEach { lang ->
                        TextButton(
                            onClick = {
                                onSelectLanguage(lang)
                                showLanguageDialog = false
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = lang,
                                color = if (state.settings.language == lang) LuxuryGold else TextPrimary,
                                fontWeight = if (state.settings.language == lang) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showLanguageDialog = false }) {
                    Text("Close", color = TextSecondary)
                }
            }
        )
    }

    if (showDownloadDialog) {
        AlertDialog(
            onDismissRequest = { showDownloadDialog = false },
            containerColor = PrimaryDark,
            titleContentColor = LuxuryGold,
            textContentColor = TextPrimary,
            title = { Text("Download Settings") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Wi-Fi Only Downloads", color = TextPrimary, fontWeight = FontWeight.SemiBold)
                            Text("Save mobile data for room audio", color = TextSecondary, fontSize = 11.sp)
                        }
                        Switch(
                            checked = wifiOnlyDownloads,
                            onCheckedChange = { wifiOnlyDownloads = it }
                        )
                    }
                    Text("Default Video Quality", color = LuxuryGold, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    listOf("HD 1080p", "Standard 720p", "Data Saver").forEach { quality ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (downloadQuality == quality) Color(0x447038DB) else Color.Transparent)
                                .clickable { downloadQuality = quality }
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = downloadQuality == quality,
                                onClick = { downloadQuality = quality }
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(quality, color = TextPrimary)
                        }
                    }
                }
            },
            confirmButton = {
                GoldGradientButton(
                    text = "Save",
                    onClick = { showDownloadDialog = false }
                )
            }
        )
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            containerColor = PrimaryDark,
            titleContentColor = LuxuryGold,
            textContentColor = TextPrimary,
            title = { Text("About Royal Vibe") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Royal Vibe — Premium Voice & Party Community", fontWeight = FontWeight.Bold, color = TextPrimary)
                    Text("Version 1.0.0 (Build 2026)", color = LuxuryGold, fontSize = 13.sp)
                    Text("18+ Verified Community • Encrypted Messaging • 24x7 Moderation & Safety Tools.", color = TextSecondary, fontSize = 12.sp)
                    Spacer(Modifier.height(4.dp))
                    TextButton(
                        onClick = {
                            showAboutDialog = false
                            onNavigate(Routes.REPORT_BLOCK)
                        }
                    ) {
                        Text("Open Community Safety & Block List >", color = LuxuryGold, fontWeight = FontWeight.Bold)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAboutDialog = false }) {
                    Text("OK", color = LuxuryGold, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    if (showLogoutConfirm) {
        AlertDialog(
            onDismissRequest = { showLogoutConfirm = false },
            containerColor = PrimaryDark,
            titleContentColor = DangerRed,
            textContentColor = TextPrimary,
            title = { Text("Log Out") },
            text = { Text("Are you sure you want to sign out of your Royal Vibe account?") },
            confirmButton = {
                TextButton(onClick = {
                    showLogoutConfirm = false
                    onLogout()
                }) {
                    Text("Log Out", color = DangerRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutConfirm = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun SettingsLaurelHeader() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            // Left Gold Laurel Leaf Branch
            Canvas(modifier = Modifier.size(34.dp, 40.dp)) {
                val w = size.width
                val h = size.height
                for (i in 0..4) {
                    val y = h * (0.82f - i * 0.16f)
                    val x = w * (0.72f - i * 0.08f)
                    val path = Path().apply {
                        moveTo(x, y)
                        quadraticTo(x - 12.dp.toPx(), y - 6.dp.toPx(), x - 10.dp.toPx(), y - 12.dp.toPx())
                        quadraticTo(x - 1.dp.toPx(), y - 8.dp.toPx(), x, y)
                    }
                    drawPath(path, brush = GoldLinearBrush)
                }
            }
            Spacer(Modifier.width(4.dp))
            Row(
                modifier = Modifier
                    .royalNeonGlow(LuxuryGold, NeonPink, 26.dp, 0.72f)
                    .clip(RoundedCornerShape(26.dp))
                    .background(
                        Brush.horizontalGradient(listOf(Color(0xEE351272), Color(0xEE6D25C9), Color(0xEE351272)))
                    )
                    .border(1.5.dp, GoldBorderBrush, RoundedCornerShape(26.dp))
                    .padding(horizontal = 24.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Settings,
                    contentDescription = null,
                    tint = LuxuryGold,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = "Settings",
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontStyle = FontStyle.Italic
                )
            }
            Spacer(Modifier.width(4.dp))
            // Right Gold Laurel Leaf Branch
            Canvas(modifier = Modifier.size(34.dp, 40.dp)) {
                val w = size.width
                val h = size.height
                for (i in 0..4) {
                    val y = h * (0.82f - i * 0.16f)
                    val x = w * (0.28f + i * 0.08f)
                    val path = Path().apply {
                        moveTo(x, y)
                        quadraticTo(x + 12.dp.toPx(), y - 6.dp.toPx(), x + 10.dp.toPx(), y - 12.dp.toPx())
                        quadraticTo(x + 1.dp.toPx(), y - 8.dp.toPx(), x, y)
                    }
                    drawPath(path, brush = GoldLinearBrush)
                }
            }
        }
    }
}

@Composable
private fun Settings3DCapsuleCard(
    title: String,
    subtitle: String?,
    icon: ImageVector,
    trailingText: String? = null,
    isDestructive: Boolean = false,
    onClick: () -> Unit
) {
    val accent = if (isDestructive) DangerRed else LuxuryGold
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .royalNeonGlow(
                glowColor = if (isDestructive) DangerRed else RoyalPurple,
                secondaryColor = if (isDestructive) NeonPink else LuxuryGold,
                cornerRadius = 26.dp,
                intensity = 0.62f
            )
            .clip(RoundedCornerShape(26.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(Color(0xE02A0E5C), Color(0xEC46188E), Color(0xE0260C54))
                )
            )
            .border(1.4.dp, GoldBorderBrush, RoundedCornerShape(26.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(listOf(Color(0xFF6B28C9), Color(0xFF280954)))
                    )
                    .border(1.4.dp, if (isDestructive) Brush.linearGradient(listOf(DangerRed, LuxuryGold)) else GoldBorderBrush, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = if (isDestructive) Color(0xFFFF4D6D) else Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        color = Color(0xFFD2C4F6),
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (trailingText != null) {
                Text(
                    text = trailingText,
                    color = Color(0xFFE7DAFF),
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp
                )
                Spacer(Modifier.width(6.dp))
            }
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = Color(0xFFFFE58F),
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
private fun Settings3DCapsuleToggleCard(
    title: String,
    subtitle: String?,
    icon: ImageVector,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .royalNeonGlow(RoyalPurple, LuxuryGold, 26.dp, 0.62f)
            .clip(RoundedCornerShape(26.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(Color(0xE02A0E5C), Color(0xEC46188E), Color(0xE0260C54))
                )
            )
            .border(1.4.dp, GoldBorderBrush, RoundedCornerShape(26.dp))
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(listOf(Color(0xFF6B28C9), Color(0xFF280954)))
                    )
                    .border(1.4.dp, GoldBorderBrush, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = LuxuryGold, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        color = Color(0xFFD2C4F6),
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = Color(0xFF9C37FF),
                    uncheckedThumbColor = Color(0xFFD0C4F0),
                    uncheckedTrackColor = Color(0xFF2A1456),
                    checkedBorderColor = LuxuryGold,
                    uncheckedBorderColor = GlassBorderPurple
                )
            )
        }
    }
}

@Composable
private fun SettingsNavRow(
    title: String,
    icon: ImageVector,
    textColor: Color = TextPrimary,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = if (textColor == DangerRed) DangerRed else LuxuryGold, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(12.dp))
        Text(title, color = textColor, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = TextMuted)
    }
}

/** Screen 20 (Image 3): Privacy Settings */
@Composable
fun PrivacySettingsScreen(
    state: RoyalVibeUiState,
    onBack: () -> Unit,
    onUpdatePrivacy: ((com.example.model.PrivacyState) -> com.example.model.PrivacyState) -> Unit,
    onOpenReportBlock: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    var showDeleteDialog by remember { mutableStateOf(false) }

    RoyalBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            RoyalTopBar(title = "Privacy Settings", onBack = onBack)

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Box(
                            modifier = Modifier
                                .size(92.dp)
                                .clip(CircleShape)
                                .background(PurpleNeonBrush)
                                .border(2.dp, GoldBorderBrush, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Security, contentDescription = null, tint = LuxuryGold, modifier = Modifier.size(48.dp))
                        }
                    }
                }

                item {
                    Text("Account Privacy", color = TextSecondary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Spacer(Modifier.height(6.dp))
                    GlassCard {
                        Column {
                            PrivacyToggleRow("Show My Profile", state.privacy.showProfile) { v -> onUpdatePrivacy { it.copy(showProfile = v) } }
                            HorizontalDivider(color = Color(0x22FFFFFF))
                            PrivacyToggleRow("Allow Friend Request", state.privacy.allowFriendRequests) { v -> onUpdatePrivacy { it.copy(allowFriendRequests = v) } }
                            HorizontalDivider(color = Color(0x22FFFFFF))
                            PrivacyToggleRow("Allow Messages", state.privacy.allowMessages) { v -> onUpdatePrivacy { it.copy(allowMessages = v) } }
                            HorizontalDivider(color = Color(0x22FFFFFF))
                            PrivacyToggleRow("Show Online Status", state.privacy.showOnlineStatus) { v -> onUpdatePrivacy { it.copy(showOnlineStatus = v) } }
                        }
                    }
                }

                item {
                    Text("Content Control & Security", color = TextSecondary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Spacer(Modifier.height(6.dp))
                    GlassCard {
                        Column {
                            SettingsNavRow("Block List (${state.blockedUsers.size})", Icons.Rounded.Block) { onOpenReportBlock() }
                            HorizontalDivider(color = Color(0x22FFFFFF))
                            SettingsNavRow("Report History", Icons.Rounded.History) { onShowMessage("No active violations on your account.") }
                            HorizontalDivider(color = Color(0x22FFFFFF))
                            SettingsNavRow("Delete Account", Icons.Rounded.DeleteForever, textColor = DangerRed) { showDeleteDialog = true }
                        }
                    }
                }
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            containerColor = PrimaryDark,
            titleContentColor = DangerRed,
            textContentColor = TextPrimary,
            title = { Text("Delete Account?") },
            text = { Text("Account deletion schedules permanent removal of profile, coins, and VIP membership within 7 days.") },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                    onShowMessage("Account deletion request submitted.")
                }) { Text("Confirm", color = DangerRed) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Cancel", color = TextSecondary) }
            }
        )
    }
}

@Composable
private fun PrivacyToggleRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = TextPrimary, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

/** Screen 21: Help & Support */
@Composable
fun HelpSupportScreen(
    onBack: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    RoyalBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            RoyalTopBar(title = "Help & Support", onBack = onBack)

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
                            .border(1.dp, GoldBorderBrush, RoundedCornerShape(22.dp))
                            .padding(18.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("How can we help you?", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 19.sp)
                                Spacer(Modifier.height(4.dp))
                                Text("24x7 Royal Support Team", color = LuxuryGold, fontWeight = FontWeight.SemiBold)
                            }
                            RoyalAvatar(avatarRes = R.drawable.img_avatar_queen, size = 60.dp)
                        }
                    }
                }

                item {
                    GlassCard {
                        Column {
                            listOf(
                                "FAQ" to Icons.Rounded.Quiz,
                                "Contact Us" to Icons.Rounded.Email,
                                "Live Chat" to Icons.Rounded.SupportAgent,
                                "Report a Problem" to Icons.Rounded.BugReport,
                                "App Guide" to Icons.AutoMirrored.Rounded.MenuBook,
                                "Terms & Conditions" to Icons.Rounded.Description
                            ).forEachIndexed { idx, (label, icon) ->
                                if (idx > 0) HorizontalDivider(color = Color(0x22FFFFFF))
                                SettingsNavRow(label, icon) {
                                    onShowMessage("$label opened — Support ticket #RV2026 ready.")
                                }
                            }
                        }
                    }
                }
            }

            PurpleNeonButton(
                text = "Chat Now",
                icon = Icons.AutoMirrored.Rounded.Send,
                onClick = { onShowMessage("Connected to Royal Vibe 24x7 Support!") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            )
        }
    }
}

/** Screen 22: Report & Block */
@Composable
fun ReportBlockScreen(
    state: RoyalVibeUiState,
    onBack: () -> Unit,
    onBlockUser: (String) -> Unit,
    onUnblockUser: (String) -> Unit,
    onShowMessage: (String) -> Unit
) {
    var showBlockDialog by remember { mutableStateOf(false) }

    RoyalBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            RoyalTopBar(title = "Report & Block", onBack = onBack)

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(86.dp)
                                .clip(CircleShape)
                                .background(Color(0x33FF2E63))
                                .border(2.dp, LiveCrimson, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = LiveCrimson, modifier = Modifier.size(46.dp))
                        }
                        Spacer(Modifier.height(10.dp))
                        Text("Keep the Community Safe", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text("Report bad behavior or block unwanted users.", color = TextSecondary, fontSize = 13.sp)
                    }
                }

                item {
                    GlassCard {
                        Column {
                            SettingsNavRow("Report User", Icons.Rounded.PersonOff) { onShowMessage("User report submitted for moderator review.") }
                            HorizontalDivider(color = Color(0x22FFFFFF))
                            SettingsNavRow("Block User", Icons.Rounded.Block) { showBlockDialog = true }
                            HorizontalDivider(color = Color(0x22FFFFFF))
                            SettingsNavRow("Report Room", Icons.Rounded.Flag) { onShowMessage("Room report logged with Trust & Safety.") }
                        }
                    }
                }

                item {
                    Text("Blocked Users (${state.blockedUsers.size})", color = TextSecondary, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    state.blockedUsers.forEach { blocked ->
                        GlassCard(modifier = Modifier.padding(vertical = 4.dp)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(blocked, color = TextPrimary, modifier = Modifier.weight(1f))
                                TextButton(onClick = { onUnblockUser(blocked) }) {
                                    Text("Unblock", color = LuxuryGold)
                                }
                            }
                        }
                    }
                }
            }

            GlassCard(
                goldBorder = true,
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "\uD83E\uDD1D Together for a Better Community",
                    color = LuxuryGold,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp)
                )
            }
        }
    }

    if (showBlockDialog) {
        var username by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showBlockDialog = false },
            containerColor = PrimaryDark,
            titleContentColor = LuxuryGold,
            title = { Text("Block User") },
            text = {
                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text("Enter Username or ID") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onBlockUser(username)
                    showBlockDialog = false
                }) { Text("Block", color = DangerRed) }
            },
            dismissButton = {
                TextButton(onClick = { showBlockDialog = false }) { Text("Cancel", color = TextSecondary) }
            }
        )
    }
}

/** Screen 24 (Image 3): Room Management */
@Composable
fun RoomManagementScreen(
    state: RoyalVibeUiState,
    onBack: () -> Unit,
    onCreateRoomClick: () -> Unit,
    onOpenRoom: (String) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val myRooms = state.rooms.filter { it.isOwnedByMe }

    RoyalBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            RoyalTopBar(title = "Room Management", onBack = onBack)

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
                            .clickable(onClick = onCreateRoomClick)
                            .padding(18.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Icon(Icons.Rounded.AddCircle, null, tint = LuxuryGold, modifier = Modifier.size(34.dp))
                                Spacer(Modifier.height(6.dp))
                                Text("Create Room", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                                Text("Start Your Own Voice Room", color = Color(0xFFFFE594), fontSize = 12.sp)
                            }
                            Icon(Icons.Rounded.Mic, null, tint = LuxuryGold, modifier = Modifier.size(54.dp))
                        }
                    }
                }

                item { Text("My Rooms", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp) }

                items(myRooms) { room ->
                    GlassCard(onClick = { onOpenRoom(room.id) }) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RoyalAvatar(avatarRes = room.coverRes, size = 48.dp)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(room.name, color = TextPrimary, fontWeight = FontWeight.Bold)
                                Text("ID: ${room.id} | ${room.onlineCount} Online | ${room.capacity} Seats", color = TextSecondary, fontSize = 12.sp)
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(PurpleNeonBrush)
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text("Manage", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                item {
                    Spacer(Modifier.height(6.dp))
                    Text("Room Tools", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ProfileTile("Settings", Icons.Rounded.Settings, Modifier.weight(1f)) { onOpenRoom(state.activeRoomId) }
                        ProfileTile("Background", Icons.Rounded.Wallpaper, Modifier.weight(1f)) { onShowMessage("Open any room to switch background!") }
                        ProfileTile("Music", Icons.Rounded.MusicNote, Modifier.weight(1f)) { onShowMessage("Background music player ready in Voice Room!") }
                        ProfileTile("Lock Room", Icons.Rounded.Lock, Modifier.weight(1f)) { onShowMessage("Private password lock available in Create Room.") }
                    }
                }
            }
        }
    }
}

/** Screen 25 (Image 3): Room Creation */
@Composable
fun CreateRoomScreen(
    onBack: () -> Unit,
    onCreateRoom: (String, Boolean, Int, String) -> Unit
) {
    var isPrivate by remember { mutableStateOf(false) }
    var capacity by remember { mutableIntStateOf(16) }
    var roomName by remember { mutableStateOf("") }
    var topic by remember { mutableStateOf("Music & Party") }

    RoyalBackground(showPalaceGlow = true) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            RoyalTopBar(title = "Create Room", onBack = onBack)

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text("\uD83C\uDFF0", fontSize = 68.sp)
                Text("Create Your Room", style = MaterialTheme.typography.headlineMedium.copy(color = LuxuryGold))
                Text("Invite Friends & Host Live Audio", color = TextSecondary, fontSize = 13.sp)

                // Public / Private
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text("Room Type", color = TextSecondary, fontSize = 13.sp)
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        listOf(false to "Public", true to "\uD83D\uDD12 Private").forEach { (priv, label) ->
                            val active = isPrivate == priv
                            Surface(
                                onClick = { isPrivate = priv },
                                shape = RoundedCornerShape(16.dp),
                                color = if (active) RoyalPurple else GlassSurface,
                                border = BorderStroke(1.dp, if (active) LuxuryGold else GlassBorderPurple),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 12.dp)) {
                                    Text(label, color = Color.White, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                // 8 / 12 / 16 Capacity
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text("Room Capacity", color = TextSecondary, fontSize = 13.sp)
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        listOf(8, 12, 16).forEach { cap ->
                            val active = capacity == cap
                            Surface(
                                onClick = { capacity = cap },
                                shape = RoundedCornerShape(16.dp),
                                color = if (active) RoyalPurple else GlassSurface,
                                border = BorderStroke(1.dp, if (active) LuxuryGold else GlassBorderPurple),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 12.dp)) {
                                    Text("$cap", color = Color.White, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = roomName,
                    onValueChange = { roomName = it },
                    label = { Text("Room Name") },
                    placeholder = { Text("Enter Room Name...") },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Column(modifier = Modifier.fillMaxWidth()) {
                    Text("Room Topic", color = TextSecondary, fontSize = 13.sp)
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Music & Party", "Chill & Chat", "Gaming").forEach { t ->
                            val sel = topic == t
                            Surface(
                                onClick = { topic = t },
                                shape = RoundedCornerShape(14.dp),
                                color = if (sel) RoyalPurple else GlassSurface,
                                border = BorderStroke(1.dp, if (sel) LuxuryGold else GlassBorderPurple),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 10.dp)) {
                                    Text(t, color = Color.White, fontSize = 11.sp, maxLines = 1)
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))
                GoldGradientButton(
                    text = "Create Room",
                    leadingEmoji = "\uD83D\uDC51",
                    onClick = { onCreateRoom(roomName, isPrivate, capacity, topic) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

/** Screen 26 (Image 3): Notifications */
@Composable
fun NotificationsScreen(
    state: RoyalVibeUiState,
    onBack: () -> Unit,
    onClearAll: () -> Unit,
    onOpenEvents: () -> Unit,
    onOpenRoom: () -> Unit
) {
    RoyalBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            RoyalTopBar(
                title = "Notifications",
                onBack = onBack,
                rightText = "Clear All",
                onRightClick = onClearAll
            )

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(state.notifications) { item ->
                    GlassCard(
                        goldBorder = item.isUnread,
                        onClick = {
                            if (item.type == "Event") onOpenEvents() else onOpenRoom()
                        }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(PurpleNeonBrush),
                                contentAlignment = Alignment.Center
                            ) {
                                val emoji = when (item.type) {
                                    "Gift" -> "\uD83C\uDF81"
                                    "Follower" -> "\uD83D\uDC64"
                                    "Room" -> "\uD83C\uDFA4"
                                    "Family" -> "\uD83D\uDC51"
                                    "Event" -> "\uD83C\uDF89"
                                    else -> "\uD83D\uDD14"
                                }
                                Text(emoji, fontSize = 20.sp)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.title, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text(item.body, color = TextSecondary, fontSize = 12.sp)
                            }
                            Text(item.timeAgo, color = TextMuted, fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }
}

/** Interactive 30-Screen Prototype Showcase Directory */
@Composable
fun ScreenShowcaseScreen(
    onBack: () -> Unit,
    onOpenRoute: (String) -> Unit
) {
    RoyalBackground(showPalaceGlow = true) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            RoyalTopBar(title = "All 30 Royal Vibe Screens", onBack = onBack)

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(RoyalVibeSeedData.all30Screens) { meta ->
                    GlassCard(
                        goldBorder = meta.number in listOf(1, 5, 7, 8, 9, 16, 19),
                        onClick = { onOpenRoute(meta.route) }
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                BadgeChip("#${meta.number}", brush = GoldLinearBrush, textColor = PrimaryDark)
                                Text(meta.category, color = NeonPink, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = meta.title,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = meta.subtitle,
                                color = TextSecondary,
                                fontSize = 11.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}
