package com.example.model

import androidx.annotation.DrawableRes
import com.example.R

object Routes {
    const val WELCOME = "welcome"
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val OTP = "otp"
    const val REGISTER = "register"
    const val GENDER_DOB_SETUP = "gender_dob_setup"
    const val HOME = "home"
    const val DISCOVER = "discover"
    const val VOICE_HUB = "voice_hub"
    const val VOICE_ROOM = "voice_room/{roomId}"
    const val GIFT_CENTER = "gift_center"
    const val RANKING = "ranking"
    const val PROFILE = "profile"
    const val EDIT_PROFILE = "edit_profile"
    const val FRIENDS = "friends"
    const val MESSAGES = "messages"
    const val PRIVATE_CHAT = "private_chat/{peerId}"
    const val FAMILY = "family"
    const val WALLET = "wallet"
    const val RECHARGE = "recharge"
    const val VIP_CENTER = "vip_center"
    const val EVENTS = "events"
    const val LUCKY_WHEEL = "lucky_wheel"
    const val SETTINGS = "settings"
    const val PRIVACY_SETTINGS = "privacy_settings"
    const val HELP_SUPPORT = "help_support"
    const val REPORT_BLOCK = "report_block"
    const val ACHIEVEMENTS = "achievements"
    const val ROOM_MANAGEMENT = "room_management"
    const val CREATE_ROOM = "create_room"
    const val NOTIFICATIONS = "notifications"
    const val SEARCH = "search"
    const val TASK_CENTER = "task_center"
    const val SCREEN_GALLERY = "screen_gallery"

    fun voiceRoom(roomId: String) = "voice_room/$roomId"
    fun privateChat(peerId: String) = "private_chat/$peerId"
}

data class RoomCategoryBadge(
    val id: String,
    val label: String,
    val filterKey: String,
    @DrawableRes val imageRes: Int
)

data class PrototypeScreenMeta(
    val number: Int,
    val title: String,
    val subtitle: String,
    val route: String,
    val category: String
)

data class PresetAvatar(
    val id: String,
    val title: String,
    @DrawableRes val resId: Int
)

data class UserProfile(
    val userId: String = "10258",
    val username: String = "Darshan S",
    val phone: String = "+91 98765 43210",
    val gender: String = "Male",
    val dob: String = "14 Aug 1999",
    val bio: String = "Live Life King Size... \uD83D\uDC51",
    val country: String = "India",
    val level: Int = 12,
    val vipLevel: Int = 5,
    val svipLevel: Int = 1,
    val vipXp: Int = 2500,
    val vipNextXp: Int = 5000,
    val followers: Int = 2540,
    val following: Int = 895,
    val friendsCount: Int = 148,
    val giftsReceived: Int = 12800,
    val giftsSent: Int = 8420,
    val familyName: String = "Royal Family",
    val familyId: String = "6666",
    val customPhotoUri: String? = null,
    @DrawableRes val avatarRes: Int = R.drawable.img_avatar_king
)

data class WalletState(
    val totalCoins: Long = 12850,
    val giftIncomeCoins: Long = 8560,
    val purchasedCoins: Long = 4290,
    val bonusCoins: Long = 1000
)

data class VoiceRoomItem(
    val id: String,
    val name: String,
    val hostName: String,
    val onlineCount: Int,
    val popularityText: String,
    val category: String,
    val language: String,
    val isVip: Boolean,
    val isPrivate: Boolean = false,
    val password: String = "",
    val capacity: Int = 8,
    val announcement: String = "Welcome to Royal Room \uD83D\uDC9C Enjoy the Voice Chat!",
    val topic: String = "Music & Chill",
    val isOwnedByMe: Boolean = false,
    val rating: Double = 4.8,
    @DrawableRes val coverRes: Int = R.drawable.img_avatar_queen
)

data class VoiceSeat(
    val index: Int,
    val occupantName: String? = null,
    val roleTag: String? = null, // "Host", "Admin", "Co-Host", "VIP"
    val level: Int = 0,
    val isVipMember: Boolean = false,
    val isMuted: Boolean = false,
    val isSpeaking: Boolean = false,
    val isLocked: Boolean = false,
    val isCurrentUser: Boolean = false,
    @DrawableRes val avatarRes: Int = R.drawable.img_avatar_king
)

data class RoomChatMessage(
    val id: String,
    val sender: String,
    val vipTag: String?,
    val text: String,
    val isSystem: Boolean = false
)

data class GiftItem(
    val id: String,
    val name: String,
    val price: Long,
    val category: String,
    val emoji: String,
    val isLegendary: Boolean = false,
    val accentHex: Long,
    @DrawableRes val imageRes: Int = R.drawable.gift_05_rose_bouquet,
    val badgeTag: String? = null
)

data class GiftCelebration(
    val gift: GiftItem,
    val senderName: String,
    val receiverName: String,
    val quantity: Int
)

data class RankingEntry(
    val rank: Int,
    val userId: String,
    val name: String,
    val level: Int,
    val vipLevel: Int,
    val pointsLabel: String,
    val delta: Int, // +1, -1, 0
    @DrawableRes val avatarRes: Int
)

data class FriendItem(
    val id: String,
    val name: String,
    val isOnline: Boolean,
    val isFollowing: Boolean = true,
    val badge: String = "VIP",
    val level: Int = 24,
    @DrawableRes val avatarRes: Int
)

data class ConversationItem(
    val peerId: String,
    val name: String,
    val lastMessage: String,
    val time: String,
    val unreadCount: Int,
    val isGroup: Boolean = false,
    val isVoiceNote: Boolean = false,
    val isOnline: Boolean = true,
    @DrawableRes val avatarRes: Int
)

data class DirectMessage(
    val id: String,
    val senderIsMe: Boolean,
    val text: String,
    val time: String,
    val isVoice: Boolean = false
)

data class CoinPackage(
    val id: String,
    val coins: Long,
    val priceInr: Int,
    val bonusCoins: Long,
    val tag: String? = null
)

data class MissionTask(
    val id: String,
    val title: String,
    val rewardCoins: Long,
    val progress: Int,
    val target: Int,
    val period: String, // Daily, Weekly, Special
    val isClaimed: Boolean = false
)

data class AchievementBadge(
    val id: String,
    val title: String,
    val levelText: String,
    val category: String, // Gifts, Social, Activity
    val unlocked: Boolean = true,
    val emoji: String
)

data class NotificationEntry(
    val id: String,
    val title: String,
    val body: String,
    val timeAgo: String,
    val type: String, // Gift, Follower, Room, Family, Event, System
    val isUnread: Boolean = true
)

data class WalletHistoryItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val amountText: String,
    val isCredit: Boolean,
    val category: String // Transaction, Gift, Income, Withdrawal
)

data class PrivacyState(
    val showProfile: Boolean = true,
    val allowFriendRequests: Boolean = true,
    val allowMessages: Boolean = true,
    val showOnlineStatus: Boolean = true
)

data class AppSettingsState(
    val pushNotifications: Boolean = true,
    val language: String = "English",
    val royalAmethystMode: Boolean = false,
    val cacheSizeMb: String = "12.5 MB"
)

data class VipTierInfo(
    val level: Int,
    val isSvip: Boolean,
    val title: String,
    val frameName: String,
    val perks: List<String>,
    val costCoins: Long
)

enum class PaymentStatus {
    PENDING,
    VERIFYING,
    APPROVED,
    REJECTED
}

data class DummyPaymentRequest(
    val id: String,
    val orderRef: String,
    val packTitle: String,
    val coins: Long,
    val bonusCoins: Long,
    val amountInr: Int,
    val method: String,
    val payerDetail: String,
    val timestamp: String,
    val status: PaymentStatus
)
