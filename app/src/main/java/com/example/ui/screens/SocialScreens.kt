package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.automirrored.rounded.Send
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.RoyalVibeUiState

/** Screen 11: Friends */
@Composable
fun FriendsScreen(
    state: RoyalVibeUiState,
    onBack: () -> Unit,
    onOpenChat: (String) -> Unit,
    onToggleFollow: (String) -> Unit,
    onShowMessage: (String) -> Unit
) {
    var activeTab by remember { mutableStateOf("All") }
    var search by remember { mutableStateOf("") }

    val list = remember(state.friends, activeTab, search) {
        state.friends.filter { f ->
            val tabOk = when (activeTab) {
                "Online" -> f.isOnline
                "Follow" -> f.isFollowing
                else -> true
            }
            tabOk && (search.isBlank() || f.name.contains(search, true))
        }
    }

    RoyalBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            RoyalTopBar(
                title = "Friends",
                onBack = onBack,
                rightIcon = Icons.Rounded.PersonAdd,
                onRightClick = { onShowMessage("Friend invite link copied!") }
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("All", "Online", "Follow").forEach { tab ->
                    val selected = activeTab == tab
                    Surface(
                        onClick = { activeTab = tab },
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

            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                leadingIcon = { Icon(Icons.Rounded.Search, null, tint = LuxuryGold) },
                placeholder = { Text("Search Friends...", color = TextMuted) },
                singleLine = true,
                shape = RoundedCornerShape(22.dp),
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

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(list) { friend ->
                    GlassCard {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RoyalAvatar(
                                avatarRes = friend.avatarRes,
                                size = 48.dp,
                                frameColor = if (friend.isOnline) EmeraldOnline else TextMuted
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(friend.name, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                    Spacer(Modifier.width(6.dp))
                                    BadgeChip(friend.badge, brush = GoldLinearBrush, textColor = PrimaryDark)
                                }
                                Spacer(Modifier.height(2.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(if (friend.isOnline) EmeraldOnline else TextMuted)
                                    )
                                    Spacer(Modifier.width(5.dp))
                                    Text(
                                        text = if (friend.isOnline) "Online" else "Offline",
                                        color = if (friend.isOnline) EmeraldOnline else TextMuted,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                            TextButton(onClick = { onToggleFollow(friend.id) }) {
                                Text(
                                    text = if (friend.isFollowing) "Following" else "+ Follow",
                                    color = if (friend.isFollowing) TextMuted else LuxuryGold,
                                    fontSize = 12.sp
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(PurpleNeonBrush)
                                    .clickable { onOpenChat(friend.id) }
                                    .padding(horizontal = 14.dp, vertical = 7.dp)
                            ) {
                                Text("Chat", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

/** Screen 12: Messages */
@Composable
fun MessagesScreen(
    state: RoyalVibeUiState,
    onBack: () -> Unit,
    onOpenChat: (String) -> Unit,
    onOpenFriends: () -> Unit
) {
    var activeTab by remember { mutableStateOf("All") }
    val filtered = remember(state.conversations, activeTab) {
        when (activeTab) {
            "Chat" -> state.conversations.filter { !it.isGroup }
            "Group" -> state.conversations.filter { it.isGroup }
            else -> state.conversations
        }
    }

    RoyalBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            RoyalTopBar(
                title = "Messages",
                onBack = onBack,
                rightIcon = Icons.Rounded.GroupAdd,
                onRightClick = onOpenFriends
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("All", "Chat", "Group").forEach { tab ->
                    val selected = activeTab == tab
                    Surface(
                        onClick = { activeTab = tab },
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

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filtered) { conv ->
                    GlassCard(onClick = { onOpenChat(conv.peerId) }) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RoyalAvatar(
                                avatarRes = conv.avatarRes,
                                size = 50.dp,
                                frameColor = if (conv.isGroup) LuxuryGold else RoyalPurple
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(conv.name, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Spacer(Modifier.height(3.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (conv.isVoiceNote) {
                                        Icon(Icons.Rounded.GraphicEq, null, tint = NeonPink, modifier = Modifier.size(14.dp))
                                        Spacer(Modifier.width(4.dp))
                                    }
                                    Text(
                                        text = conv.lastMessage,
                                        color = TextSecondary,
                                        fontSize = 13.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(conv.time, color = TextMuted, fontSize = 11.sp)
                                Spacer(Modifier.height(6.dp))
                                if (conv.unreadCount > 0) {
                                    Box(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(LiveCrimson)
                                            .padding(horizontal = 7.dp, vertical = 2.dp)
                                    ) {
                                        Text("${conv.unreadCount}", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/** Screen 30: Private Chat Conversation */
@Composable
fun PrivateChatScreen(
    peerId: String,
    state: RoyalVibeUiState,
    onBack: () -> Unit,
    onSendMessage: (String) -> Unit,
    onSendGiftClick: () -> Unit,
    onReportClick: () -> Unit
) {
    val conv = state.conversations.find { it.peerId == peerId } ?: state.conversations.first()
    val messages = state.directMessages[peerId].orEmpty()
    var input by remember { mutableStateOf("") }

    RoyalBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            RoyalTopBar(
                title = conv.name,
                onBack = onBack,
                rightIcon = Icons.Rounded.Shield,
                onRightClick = onReportClick
            )

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(messages) { msg ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (msg.senderIsMe) Arrangement.End else Arrangement.Start
                    ) {
                        Column(
                            horizontalAlignment = if (msg.senderIsMe) Alignment.End else Alignment.Start,
                            modifier = Modifier.widthIn(max = 280.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(if (msg.senderIsMe) PurpleNeonBrush else Brush.horizontalGradient(listOf(GlassSurfaceElevated, GlassSurface)))
                                    .border(1.dp, if (msg.senderIsMe) LuxuryGold.copy(alpha = 0.4f) else GlassBorderPurple, RoundedCornerShape(18.dp))
                                    .padding(horizontal = 14.dp, vertical = 10.dp)
                            ) {
                                Text(msg.text, color = TextPrimary, fontSize = 14.sp)
                            }
                            Spacer(Modifier.height(3.dp))
                            Text(msg.time, color = TextMuted, fontSize = 10.sp)
                        }
                    }
                }
            }

            // Quick emojis & gift bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf("\u2764\uFE0F", "\uD83D\uDC51", "\uD83D\uDD25", "\uD83C\uDF39", "\uD83D\uDE0E").forEach { emoji ->
                    Text(
                        text = emoji,
                        fontSize = 20.sp,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable { onSendMessage(emoji) }
                            .padding(4.dp)
                    )
                }
                Spacer(Modifier.weight(1f))
                TextButton(onClick = onSendGiftClick) {
                    Text("\uD83C\uDF81 Gift", color = LuxuryGold, fontWeight = FontWeight.Bold)
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    placeholder = { Text("Type a message...", color = TextMuted) },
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
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(GoldLinearBrush)
                        .clickable {
                            if (input.isNotBlank()) {
                                onSendMessage(input)
                                input = ""
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send", tint = PrimaryDark)
                }
            }
        }
    }
}

/** Screen 13: Family */
@Composable
fun FamilyScreen(
    state: RoyalVibeUiState,
    onBack: () -> Unit,
    onOpenFamilyChat: () -> Unit,
    onOpenRanking: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    RoyalBackground {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(235.dp)
                ) {
                    Image(
                        painter = painterResource(R.drawable.img_royal_palace_bg),
                        contentDescription = "Royal Family Castle",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color(0x99090817), Color(0x44120D29), BgMidnight)
                                )
                            )
                    )
                    RoyalTopBar(
                        title = "Family",
                        onBack = onBack,
                        rightIcon = Icons.Rounded.Leaderboard,
                        onRightClick = onOpenRanking
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "${state.user.familyName} \uD83D\uDC51",
                            style = MaterialTheme.typography.displaySmall.copy(color = LuxuryGold)
                        )
                        Text("ID: ${state.user.familyId}  |  Members: 128", color = TextSecondary, fontSize = 13.sp)
                        Spacer(Modifier.height(6.dp))
                        BadgeChip("\uD83D\uDC51 Family Rank: No.1", brush = GoldLinearBrush, textColor = PrimaryDark)
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FamilyTile("Members", Icons.Rounded.Groups, Modifier.weight(1f)) { onShowMessage("128 active Royal Family members") }
                    FamilyTile("Chat", Icons.AutoMirrored.Rounded.Chat, Modifier.weight(1f)) { onOpenFamilyChat() }
                    FamilyTile("Invite", Icons.Rounded.PersonAdd, Modifier.weight(1f)) { onShowMessage("Family invite code ROYAL6666 copied!") }
                    FamilyTile("Settings", Icons.Rounded.Settings, Modifier.weight(1f)) { onShowMessage("Family notifications enabled") }
                }
            }

            item {
                GlassCard(
                    goldBorder = true,
                    modifier = Modifier.padding(horizontal = 16.dp)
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
                            Icon(Icons.Rounded.Campaign, null, tint = Color.White)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Family Announcement", color = LuxuryGold, fontWeight = FontWeight.Bold)
                            Text("Together Forever \u2764\uFE0F Join nightly party at 9 PM!", color = TextSecondary, fontSize = 13.sp)
                        }
                    }
                }
            }

            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Text("Family Leader", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Spacer(Modifier.height(8.dp))
                    GlassCard {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RoyalAvatar(avatarRes = R.drawable.img_avatar_king, size = 50.dp, hasRoyalWreath = true)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("King Darshan", color = LuxuryGold, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Text("Lv.72 • Founder & Sovereign", color = TextSecondary, fontSize = 12.sp)
                            }
                            BadgeChip("Leader", brush = GoldLinearBrush, textColor = PrimaryDark)
                        }
                    }
                }
            }

            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Family Members", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text("See All >", color = LuxuryGold, fontSize = 12.sp)
                    }
                    Spacer(Modifier.height(10.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(state.friends) { member ->
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                RoyalAvatar(avatarRes = member.avatarRes, size = 56.dp, frameColor = LuxuryGold)
                                Spacer(Modifier.height(4.dp))
                                Text(member.name.substringBefore(" "), color = TextSecondary, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FamilyTile(
    label: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    GlassCard(modifier = modifier, onClick = onClick) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = label, tint = LuxuryGold, modifier = Modifier.size(24.dp))
            Spacer(Modifier.height(4.dp))
            Text(label, color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}
