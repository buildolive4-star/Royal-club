package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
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

/** Screen 10 / 20: My Profile */
@Composable
fun ProfileScreen(
    state: RoyalVibeUiState,
    onNavigate: (String) -> Unit,
    onSelectPresetAvatar: (com.example.model.PresetAvatar) -> Unit,
    onSelectGalleryPhoto: (String) -> Unit,
    onShowMessage: (String) -> Unit
) {
    var showAvatarSheet by remember { mutableStateOf(false) }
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
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top bar with Settings & Edit & Share
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { onNavigate(Routes.SETTINGS) }, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Rounded.Settings, contentDescription = "Settings", tint = TextPrimary)
                    }
                    Text("My Profile", style = MaterialTheme.typography.titleLarge.copy(color = TextPrimary))
                    IconButton(onClick = { onNavigate(Routes.EDIT_PROFILE) }, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Rounded.Edit, contentDescription = "Edit Profile", tint = LuxuryGold)
                    }
                }
            }

            // Golden Laurel Avatar & Badges
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier.clickable { showAvatarSheet = true }
                    ) {
                        RoyalAvatar(
                            avatarRes = state.user.avatarRes,
                            customPhotoUri = state.user.customPhotoUri,
                            size = 102.dp,
                            frameColor = LuxuryGold,
                            hasRoyalWreath = true,
                            vipLabel = "VIP ${state.user.vipLevel}"
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Text("${state.user.username} \u2728", style = MaterialTheme.typography.headlineMedium.copy(color = TextPrimary))
                    Text("ID: ${state.user.userId}  •  ${state.user.country}", color = TextSecondary, fontSize = 13.sp)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        BadgeChip("Lv.${state.user.level}", brush = PurpleNeonBrush)
                        BadgeChip("VIP${state.user.vipLevel}", brush = GoldLinearBrush, textColor = PrimaryDark)
                        BadgeChip("SVIP${state.user.svipLevel}", brush = Brush.horizontalGradient(listOf(NeonPink, RoyalPurple)))
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(state.user.bio, color = TextSecondary, fontSize = 13.sp)
                }
            }

            // Followers / Following / Gifts Row
            item {
                GlassCard(goldBorder = true) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        ProfileStat("%,d".format(state.user.followers), "Followers") { onNavigate(Routes.FRIENDS) }
                        ProfileStat("%,d".format(state.user.following), "Following") { onNavigate(Routes.FRIENDS) }
                        ProfileStat("%,d".format(state.user.giftsReceived), "Gifts") { onNavigate(Routes.GIFT_CENTER) }
                    }
                }
            }

            // My Family Card
            item {
                GlassCard(
                    goldBorder = true,
                    onClick = { onNavigate(Routes.FAMILY) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(PurpleNeonBrush)
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("\uD83D\uDC51", fontSize = 32.sp)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(state.user.familyName, color = LuxuryGold, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text("Together Forever \u2764\uFE0F • ID: ${state.user.familyId}", color = Color.White, fontSize = 12.sp)
                        }
                        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = LuxuryGold)
                    }
                }
            }

            // Quick Action Tiles Grid (matching all screens!)
            item {
                Text("Royal Features", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Spacer(Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ProfileTile("Wallet", Icons.Rounded.AccountBalanceWallet, Modifier.weight(1f)) { onNavigate(Routes.WALLET) }
                        ProfileTile("VIP Center", Icons.Rounded.WorkspacePremium, Modifier.weight(1f)) { onNavigate(Routes.VIP_CENTER) }
                        ProfileTile("Friends", Icons.Rounded.People, Modifier.weight(1f)) { onNavigate(Routes.FRIENDS) }
                        ProfileTile("Tasks", Icons.Rounded.Checklist, Modifier.weight(1f)) { onNavigate(Routes.TASK_CENTER) }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ProfileTile("My Rooms", Icons.Rounded.MeetingRoom, Modifier.weight(1f)) { onNavigate(Routes.ROOM_MANAGEMENT) }
                        ProfileTile("Badges", Icons.Rounded.MilitaryTech, Modifier.weight(1f)) { onNavigate(Routes.ACHIEVEMENTS) }
                        ProfileTile("Wheel", Icons.Rounded.Casino, Modifier.weight(1f)) { onNavigate(Routes.LUCKY_WHEEL) }
                        ProfileTile("30 Pages", Icons.Rounded.Apps, Modifier.weight(1f)) { onNavigate(Routes.SCREEN_GALLERY) }
                    }
                }
            }

            // Share Profile CTA
            item {
                OutlinedButton(
                    onClick = { onShowMessage("Profile link royalvibe.app/u/${state.user.userId} copied!") },
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, GlassBorderGold),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.Share, null, tint = LuxuryGold, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Share Royal Profile", color = LuxuryGold)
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
private fun ProfileStat(value: String, label: String, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 4.dp)
    ) {
        Text(value, color = LuxuryGold, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
        Text(label, color = TextSecondary, fontSize = 12.sp)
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

/** Screen 19: Settings */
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

    RoyalBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            RoyalTopBar(title = "Settings", onBack = onBack)

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    GlassCard {
                        Column {
                            SettingsNavRow("Account Settings", Icons.Rounded.ManageAccounts) { onNavigate(Routes.EDIT_PROFILE) }
                            HorizontalDivider(color = Color(0x22FFFFFF))
                            SettingsNavRow("Privacy Settings", Icons.Rounded.Lock) { onNavigate(Routes.PRIVACY_SETTINGS) }
                            HorizontalDivider(color = Color(0x22FFFFFF))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.NotificationsActive, null, tint = LuxuryGold)
                                Spacer(Modifier.width(12.dp))
                                Text("Notification Settings", color = TextPrimary, modifier = Modifier.weight(1f))
                                Switch(
                                    checked = state.settings.pushNotifications,
                                    onCheckedChange = onTogglePush
                                )
                            }
                            HorizontalDivider(color = Color(0x22FFFFFF))
                            SettingsNavRow("Language (${state.settings.language})", Icons.Rounded.Language) { showLanguageDialog = true }
                            HorizontalDivider(color = Color(0x22FFFFFF))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.DarkMode, null, tint = LuxuryGold)
                                Spacer(Modifier.width(12.dp))
                                Text("Royal Amethyst Glow", color = TextPrimary, modifier = Modifier.weight(1f))
                                Switch(
                                    checked = state.settings.royalAmethystMode,
                                    onCheckedChange = onToggleTheme
                                )
                            }
                            HorizontalDivider(color = Color(0x22FFFFFF))
                            SettingsNavRow("Help & Support", Icons.Rounded.SupportAgent) { onNavigate(Routes.HELP_SUPPORT) }
                            HorizontalDivider(color = Color(0x22FFFFFF))
                            SettingsNavRow("Report & Block", Icons.Rounded.GppMaybe) { onNavigate(Routes.REPORT_BLOCK) }
                            HorizontalDivider(color = Color(0x22FFFFFF))
                            SettingsNavRow("Clear Cache (${state.settings.cacheSizeMb})", Icons.Rounded.CleaningServices) { onClearCache() }
                            HorizontalDivider(color = Color(0x22FFFFFF))
                            SettingsNavRow("Log Out", Icons.Rounded.Logout, textColor = DangerRed) { onLogout() }
                        }
                    }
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
                            Text(lang, color = TextPrimary)
                        }
                    }
                }
            },
            confirmButton = {}
        )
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
                                "App Guide" to Icons.Rounded.MenuBook,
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
                icon = Icons.Rounded.Send,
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
