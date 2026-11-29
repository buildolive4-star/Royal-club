package com.example.viewmodel

import android.app.Application
import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.RoyalVibeSeedData
import com.example.model.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private val Context.royalDataStore by preferencesDataStore(name = "royal_vibe_prefs")

data class RoyalVibeUiState(
    val user: UserProfile = UserProfile(),
    val wallet: WalletState = WalletState(),
    val rooms: List<VoiceRoomItem> = RoyalVibeSeedData.initialRooms,
    val activeRoomId: String = "10258",
    val roomSeats: List<VoiceSeat> = defaultSeats(10),
    val roomMessages: List<RoomChatMessage> = defaultRoomMessages(),
    val roomBackgroundIndex: Int = 0,
    val isRoomMusicPlaying: Boolean = false,
    val isMicOn: Boolean = true,
    val isSpeakerOn: Boolean = true,
    val isHandRaised: Boolean = false,
    val activeGiftCelebration: GiftCelebration? = null,
    val friends: List<FriendItem> = RoyalVibeSeedData.initialFriends,
    val conversations: List<ConversationItem> = RoyalVibeSeedData.initialConversations,
    val directMessages: Map<String, List<DirectMessage>> = RoyalVibeSeedData.initialDirectMessages,
    val tasks: List<MissionTask> = RoyalVibeSeedData.initialTasks,
    val notifications: List<NotificationEntry> = RoyalVibeSeedData.initialNotifications,
    val walletHistory: List<WalletHistoryItem> = RoyalVibeSeedData.initialWalletHistory,
    val blockedUsers: List<String> = listOf("SpamBot_99", "FakePromo12"),
    val privacy: PrivacyState = PrivacyState(),
    val settings: AppSettingsState = AppSettingsState(),
    val isDailyCheckedIn: Boolean = false,
    val luckyWheelChances: Int = 2,
    val lastWheelPrize: String? = null,
    val pendingOtpPhone: String = "+91 98765 43210",
    val isLoggedIn: Boolean = true,
    val bannerMessage: String? = null,
    val paymentRequests: List<DummyPaymentRequest> = RoyalVibeSeedData.initialPaymentRequests,
    val activePaymentRequestId: String? = null
)

private fun defaultSeats(capacity: Int): List<VoiceSeat> {
    val targetCap = if (capacity == 8) 10 else capacity
    val presets = listOf(
        VoiceSeat(0, "Rohan", null, 14, isVipMember = false, isMuted = false, isSpeaking = true, avatarRes = R.drawable.avatar_03),
        VoiceSeat(1, "Prince", "VIP", 48, isVipMember = true, isMuted = false, isSpeaking = false, avatarRes = R.drawable.avatar_08),
        VoiceSeat(2), // Join as Speaker
        VoiceSeat(3, "Anjali", null, 19, isVipMember = false, isMuted = false, isSpeaking = false, avatarRes = R.drawable.avatar_09),
        VoiceSeat(4, "King", "VIP", 68, isVipMember = true, isMuted = false, isSpeaking = true, avatarRes = R.drawable.avatar_12),
        VoiceSeat(5, "LoveBoy", null, 22, isVipMember = false, isMuted = false, isSpeaking = false, avatarRes = R.drawable.avatar_05),
        VoiceSeat(6, "Divya", null, 16, isVipMember = false, isMuted = true, isSpeaking = false, avatarRes = R.drawable.avatar_06),
        VoiceSeat(7), // Join as Listener
        VoiceSeat(8, "Baby", null, 25, isVipMember = false, isMuted = false, isSpeaking = false, avatarRes = R.drawable.avatar_15),
        VoiceSeat(9, "Ravi", null, 18, isVipMember = false, isMuted = true, isSpeaking = false, avatarRes = R.drawable.avatar_10)
    )
    return (0 until targetCap).map { idx ->
        presets.getOrNull(idx) ?: VoiceSeat(index = idx)
    }
}

private fun defaultRoomMessages(): List<RoomChatMessage> = listOf(
    RoomChatMessage("c1", "System", null, "Welcome to Royal Room \uD83D\uDC9C Enjoy the Voice Chat!", true),
    RoomChatMessage("c2", "Queen", "SVIP1", "Hey everyone! Drop some music vibes \uD83C\uDFB5"),
    RoomChatMessage("c3", "Admin", "VIP5", "Tap any empty seat to join the mic!")
)

class RoyalVibeViewModel(application: Application) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(RoyalVibeUiState())
    val uiState: StateFlow<RoyalVibeUiState> = _uiState.asStateFlow()

    private object PrefKeys {
        val USERNAME = stringPreferencesKey("username")
        val BIO = stringPreferencesKey("bio")
        val GENDER = stringPreferencesKey("gender")
        val COUNTRY = stringPreferencesKey("country")
        val PHOTO_URI = stringPreferencesKey("photo_uri")
        val AVATAR_ID = stringPreferencesKey("avatar_id")
        val TOTAL_COINS = longPreferencesKey("total_coins")
        val VIP_LEVEL = intPreferencesKey("vip_level")
        val SVIP_LEVEL = intPreferencesKey("svip_level")
        val CHECKED_IN = booleanPreferencesKey("checked_in")
        val WHEEL_CHANCES = intPreferencesKey("wheel_chances")
        val AMETHYST_MODE = booleanPreferencesKey("amethyst_mode")
        val PUSH_NOTIF = booleanPreferencesKey("push_notif")
        val LANGUAGE = stringPreferencesKey("language")
        val SHOW_PROFILE = booleanPreferencesKey("show_profile")
        val ALLOW_FRIEND_REQ = booleanPreferencesKey("allow_friend_req")
        val ALLOW_MESSAGES = booleanPreferencesKey("allow_messages")
        val SHOW_ONLINE = booleanPreferencesKey("show_online")
    }

    init {
        viewModelScope.launch {
            val prefs = getApplication<Application>().royalDataStore.data.first()
            val savedAvatarId = prefs[PrefKeys.AVATAR_ID]
            val resolvedRes = RoyalVibeSeedData.presetAvatars.find { it.id == savedAvatarId }?.resId
                ?: R.drawable.img_avatar_king
            _uiState.update { state ->
                state.copy(
                    user = state.user.copy(
                        username = prefs[PrefKeys.USERNAME] ?: state.user.username,
                        bio = prefs[PrefKeys.BIO] ?: state.user.bio,
                        gender = prefs[PrefKeys.GENDER] ?: state.user.gender,
                        country = prefs[PrefKeys.COUNTRY] ?: state.user.country,
                        customPhotoUri = prefs[PrefKeys.PHOTO_URI],
                        avatarRes = resolvedRes,
                        vipLevel = prefs[PrefKeys.VIP_LEVEL] ?: state.user.vipLevel,
                        svipLevel = prefs[PrefKeys.SVIP_LEVEL] ?: state.user.svipLevel
                    ),
                    wallet = state.wallet.copy(
                        totalCoins = prefs[PrefKeys.TOTAL_COINS] ?: state.wallet.totalCoins
                    ),
                    isDailyCheckedIn = prefs[PrefKeys.CHECKED_IN] ?: false,
                    luckyWheelChances = prefs[PrefKeys.WHEEL_CHANCES] ?: state.luckyWheelChances,
                    settings = state.settings.copy(
                        royalAmethystMode = prefs[PrefKeys.AMETHYST_MODE] ?: false,
                        pushNotifications = prefs[PrefKeys.PUSH_NOTIF] ?: true,
                        language = prefs[PrefKeys.LANGUAGE] ?: "English"
                    ),
                    privacy = state.privacy.copy(
                        showProfile = prefs[PrefKeys.SHOW_PROFILE] ?: true,
                        allowFriendRequests = prefs[PrefKeys.ALLOW_FRIEND_REQ] ?: true,
                        allowMessages = prefs[PrefKeys.ALLOW_MESSAGES] ?: true,
                        showOnlineStatus = prefs[PrefKeys.SHOW_ONLINE] ?: true
                    )
                )
            }
        }
    }

    fun selectPresetAvatar(avatar: PresetAvatar) {
        _uiState.update { state ->
            state.copy(
                user = state.user.copy(avatarRes = avatar.resId, customPhotoUri = null),
                bannerMessage = "Avatar '${avatar.title}' saved to your profile!"
            )
        }
        viewModelScope.launch {
            getApplication<Application>().royalDataStore.edit {
                it[PrefKeys.AVATAR_ID] = avatar.id
                it.remove(PrefKeys.PHOTO_URI)
            }
        }
    }

    fun selectGalleryPhoto(uri: String) {
        _uiState.update { state ->
            state.copy(
                user = state.user.copy(customPhotoUri = uri),
                bannerMessage = "Gallery photo saved as profile picture!"
            )
        }
        viewModelScope.launch {
            getApplication<Application>().royalDataStore.edit {
                it[PrefKeys.PHOTO_URI] = uri
            }
        }
    }

    private fun persistCoins(total: Long) {
        viewModelScope.launch {
            getApplication<Application>().royalDataStore.edit { it[PrefKeys.TOTAL_COINS] = total }
        }
    }

    fun showToast(message: String) {
        _uiState.update { it.copy(bannerMessage = message) }
    }

    fun clearBanner() {
        _uiState.update { it.copy(bannerMessage = null) }
    }

    fun setPendingPhone(phone: String) {
        val formatted = if (phone.startsWith("+")) phone else "+91 $phone"
        _uiState.update { it.copy(pendingOtpPhone = formatted) }
    }

    fun completeRegistration(username: String, gender: String, dob: String, photoUri: String?) {
        val finalName = username.ifBlank { "Darshan S" }
        _uiState.update { state ->
            state.copy(
                user = state.user.copy(
                    username = finalName,
                    gender = gender.ifBlank { "Male" },
                    dob = dob.ifBlank { "14 Aug 1999" },
                    customPhotoUri = photoUri ?: state.user.customPhotoUri
                ),
                isLoggedIn = true,
                bannerMessage = "Welcome to Royal Vibe, $finalName!"
            )
        }
        viewModelScope.launch {
            getApplication<Application>().royalDataStore.edit {
                it[PrefKeys.USERNAME] = finalName
                it[PrefKeys.GENDER] = gender.ifBlank { "Male" }
                if (photoUri != null) it[PrefKeys.PHOTO_URI] = photoUri
            }
        }
    }

    fun saveGenderAndDob(gender: String, dob: String) {
        _uiState.update { state ->
            state.copy(
                user = state.user.copy(
                    gender = gender,
                    dob = dob
                ),
                isLoggedIn = true,
                bannerMessage = "Welcome to Royal Vibe! Profile verified (18+)."
            )
        }
        viewModelScope.launch {
            getApplication<Application>().royalDataStore.edit {
                it[PrefKeys.GENDER] = gender
            }
        }
    }

    fun updateProfile(username: String, gender: String, bio: String, country: String, photoUri: String?) {
        _uiState.update { state ->
            state.copy(
                user = state.user.copy(
                    username = username.ifBlank { state.user.username },
                    gender = gender,
                    bio = bio,
                    country = country,
                    customPhotoUri = photoUri ?: state.user.customPhotoUri
                ),
                bannerMessage = "Profile updated successfully"
            )
        }
        viewModelScope.launch {
            getApplication<Application>().royalDataStore.edit {
                it[PrefKeys.USERNAME] = username
                it[PrefKeys.GENDER] = gender
                it[PrefKeys.BIO] = bio
                it[PrefKeys.COUNTRY] = country
                if (photoUri != null) it[PrefKeys.PHOTO_URI] = photoUri
            }
        }
    }

    fun joinRoom(roomId: String) {
        val room = _uiState.value.rooms.find { it.id == roomId } ?: _uiState.value.rooms.first()
        _uiState.update { state ->
            state.copy(
                activeRoomId = room.id,
                roomSeats = defaultSeats(room.capacity),
                roomMessages = listOf(
                    RoomChatMessage("sys_${System.currentTimeMillis()}", "System", null, room.announcement, true),
                    RoomChatMessage("join_${System.currentTimeMillis()}", state.user.username, "VIP${state.user.vipLevel}", "entered the royal stage \uD83D\uDC51")
                )
            )
        }
    }

    fun toggleMic() {
        _uiState.update { state ->
            val next = !state.isMicOn
            val updatedSeats = state.roomSeats.map { seat ->
                if (seat.isCurrentUser) seat.copy(isMuted = !next, isSpeaking = next) else seat
            }
            state.copy(isMicOn = next, roomSeats = updatedSeats)
        }
    }

    fun toggleSpeaker() {
        _uiState.update { it.copy(isSpeakerOn = !it.isSpeakerOn) }
    }

    fun toggleMusic() {
        _uiState.update { state ->
            val next = !state.isRoomMusicPlaying
            state.copy(
                isRoomMusicPlaying = next,
                bannerMessage = if (next) "Background Royal Beats playing" else "Background music paused"
            )
        }
    }

    fun toggleRaiseHand() {
        _uiState.update { state ->
            val next = !state.isHandRaised
            val msg = if (next) "${state.user.username} raised hand to speak \u270B" else null
            state.copy(
                isHandRaised = next,
                roomMessages = if (msg != null) state.roomMessages + RoomChatMessage("rh_${System.currentTimeMillis()}", "System", null, msg, true) else state.roomMessages
            )
        }
    }

    fun onSeatClick(index: Int) {
        _uiState.update { state ->
            val target = state.roomSeats.getOrNull(index) ?: return@update state
            if (target.isLocked) {
                return@update state.copy(bannerMessage = "Seat ${index + 1} is locked by Host")
            }
            val isVipBuyer = state.user.vipLevel > 0 || state.wallet.purchasedCoins >= 1000L
            val updatedSeats = state.roomSeats.map { seat ->
                when {
                    seat.index == index && seat.occupantName == null -> seat.copy(
                        occupantName = state.user.username,
                        roleTag = if (isVipBuyer) "VIP" else null,
                        level = state.user.level,
                        isVipMember = isVipBuyer,
                        isMuted = !state.isMicOn,
                        isSpeaking = state.isMicOn,
                        isCurrentUser = true,
                        avatarRes = state.user.avatarRes
                    )
                    seat.index == index && seat.isCurrentUser -> seat.copy(
                        occupantName = null,
                        roleTag = null,
                        level = 0,
                        isVipMember = false,
                        isMuted = false,
                        isSpeaking = false,
                        isCurrentUser = false
                    )
                    seat.isCurrentUser -> seat.copy(
                        occupantName = null,
                        roleTag = null,
                        level = 0,
                        isVipMember = false,
                        isMuted = false,
                        isSpeaking = false,
                        isCurrentUser = false
                    )
                    else -> seat
                }
            }
            state.copy(roomSeats = updatedSeats)
        }
    }

    fun toggleSeatLock(index: Int) {
        _uiState.update { state ->
            val updated = state.roomSeats.map {
                if (it.index == index) it.copy(isLocked = !it.isLocked) else it
            }
            state.copy(roomSeats = updated)
        }
    }

    fun updateRoomCapacity(capacity: Int) {
        _uiState.update { state ->
            val updatedRooms = state.rooms.map {
                if (it.id == state.activeRoomId) it.copy(capacity = capacity) else it
            }
            state.copy(
                rooms = updatedRooms,
                roomSeats = defaultSeats(capacity),
                bannerMessage = "Room seats updated to $capacity"
            )
        }
    }

    fun cycleRoomBackground() {
        _uiState.update { state ->
            state.copy(
                roomBackgroundIndex = (state.roomBackgroundIndex + 1) % 3,
                bannerMessage = "Room royal theme updated"
            )
        }
    }

    fun updateRoomAnnouncement(text: String) {
        if (text.isBlank()) return
        _uiState.update { state ->
            val updatedRooms = state.rooms.map {
                if (it.id == state.activeRoomId) it.copy(announcement = text) else it
            }
            state.copy(
                rooms = updatedRooms,
                roomMessages = state.roomMessages + RoomChatMessage("ann_${System.currentTimeMillis()}", "Announcement", null, text, true)
            )
        }
    }

    fun sendRoomChat(text: String) {
        if (text.isBlank()) return
        _uiState.update { state ->
            state.copy(
                roomMessages = state.roomMessages + RoomChatMessage(
                    id = "msg_${System.currentTimeMillis()}",
                    sender = state.user.username,
                    vipTag = "VIP${state.user.vipLevel}",
                    text = text.trim()
                )
            )
        }
    }

    fun sendGift(gift: GiftItem, recipientName: String = "Queen", quantity: Int = 1): Boolean {
        val totalCost = gift.price * quantity
        val current = _uiState.value.wallet.totalCoins
        if (current < totalCost) {
            _uiState.update { it.copy(bannerMessage = "Need $totalCost coins! Tap Recharge to add coins.") }
            return false
        }
        val newBalance = current - totalCost
        _uiState.update { state ->
            val celebration = GiftCelebration(gift, state.user.username, recipientName, quantity)
            val updatedTasks = state.tasks.map {
                if (it.id == "t3" && it.progress < it.target) it.copy(progress = (it.progress + 1).coerceAtMost(it.target)) else it
            }
            state.copy(
                wallet = state.wallet.copy(totalCoins = newBalance),
                user = state.user.copy(giftsSent = state.user.giftsSent + quantity),
                tasks = updatedTasks,
                activeGiftCelebration = celebration,
                walletHistory = listOf(
                    WalletHistoryItem(
                        id = "gh_${System.currentTimeMillis()}",
                        title = "Sent ${gift.name} x$quantity",
                        subtitle = "To $recipientName",
                        amountText = "-$totalCost",
                        isCredit = false,
                        category = "Gift"
                    )
                ) + state.walletHistory,
                roomMessages = state.roomMessages + RoomChatMessage(
                    id = "g_${System.currentTimeMillis()}",
                    sender = state.user.username,
                    vipTag = "VIP${state.user.vipLevel}",
                    text = "sent ${gift.emoji} ${gift.name} x$quantity to $recipientName!",
                    isSystem = false
                )
            )
        }
        persistCoins(newBalance)
        viewModelScope.launch {
            delay(2800)
            _uiState.update { it.copy(activeGiftCelebration = null) }
        }
        return true
    }

    fun dismissGiftCelebration() {
        _uiState.update { it.copy(activeGiftCelebration = null) }
    }

    fun submitDummyPayment(pack: CoinPackage, method: String, payerDetail: String): String {
        val reqId = "pay_${System.currentTimeMillis()}"
        val orderRef = "RV-PAY-${(10000..99999).random()}"
        val newRequest = DummyPaymentRequest(
            id = reqId,
            orderRef = orderRef,
            packTitle = "%,d Coins Pack".format(pack.coins),
            coins = pack.coins,
            bonusCoins = pack.bonusCoins,
            amountInr = pack.priceInr,
            method = method,
            payerDetail = payerDetail.ifBlank { "test@royalupi" },
            timestamp = "Just now",
            status = PaymentStatus.PENDING
        )
        _uiState.update { state ->
            state.copy(
                paymentRequests = listOf(newRequest) + state.paymentRequests,
                activePaymentRequestId = reqId,
                bannerMessage = "Payment $orderRef submitted • Awaiting Approval"
            )
        }
        return reqId
    }

    fun simulateAutoApprovePayment(requestId: String) {
        val req = _uiState.value.paymentRequests.find { it.id == requestId } ?: return
        if (req.status == PaymentStatus.APPROVED || req.status == PaymentStatus.REJECTED) return
        _uiState.update { state ->
            state.copy(
                paymentRequests = state.paymentRequests.map {
                    if (it.id == requestId) it.copy(status = PaymentStatus.VERIFYING) else it
                }
            )
        }
        viewModelScope.launch {
            delay(1600)
            approvePaymentRequest(requestId)
        }
    }

    fun approvePaymentRequest(requestId: String) {
        val req = _uiState.value.paymentRequests.find { it.id == requestId } ?: return
        if (req.status == PaymentStatus.APPROVED) return
        val added = req.coins + req.bonusCoins
        val newBalance = _uiState.value.wallet.totalCoins + added
        _uiState.update { state ->
            state.copy(
                paymentRequests = state.paymentRequests.map {
                    if (it.id == requestId) it.copy(status = PaymentStatus.APPROVED) else it
                },
                wallet = state.wallet.copy(
                    totalCoins = newBalance,
                    purchasedCoins = state.wallet.purchasedCoins + req.coins,
                    bonusCoins = state.wallet.bonusCoins + req.bonusCoins
                ),
                walletHistory = listOf(
                    WalletHistoryItem(
                        id = "rc_${System.currentTimeMillis()}",
                        title = "Approved: ${req.packTitle}",
                        subtitle = "₹${req.amountInr} ${req.method} • Ref ${req.orderRef}",
                        amountText = "+%,d".format(added),
                        isCredit = true,
                        category = "Transaction"
                    )
                ) + state.walletHistory,
                bannerMessage = "Payment ${req.orderRef} Approved! +%,d Coins added!".format(added)
            )
        }
        persistCoins(newBalance)
    }

    fun rejectPaymentRequest(requestId: String) {
        val req = _uiState.value.paymentRequests.find { it.id == requestId } ?: return
        if (req.status == PaymentStatus.APPROVED) return
        _uiState.update { state ->
            state.copy(
                paymentRequests = state.paymentRequests.map {
                    if (it.id == requestId) it.copy(status = PaymentStatus.REJECTED) else it
                },
                bannerMessage = "Payment ${req.orderRef} Rejected."
            )
        }
    }

    fun dismissActivePaymentSheet() {
        _uiState.update { it.copy(activePaymentRequestId = null) }
    }

    fun rechargeCoins(pack: CoinPackage) {
        val added = pack.coins + pack.bonusCoins
        val newBalance = _uiState.value.wallet.totalCoins + added
        _uiState.update { state ->
            state.copy(
                wallet = state.wallet.copy(
                    totalCoins = newBalance,
                    purchasedCoins = state.wallet.purchasedCoins + pack.coins,
                    bonusCoins = state.wallet.bonusCoins + pack.bonusCoins
                ),
                walletHistory = listOf(
                    WalletHistoryItem(
                        id = "rc_${System.currentTimeMillis()}",
                        title = "Recharged ${pack.coins} Coins",
                        subtitle = "₹${pack.priceInr} UPI • +${pack.bonusCoins} Bonus",
                        amountText = "+$added",
                        isCredit = true,
                        category = "Transaction"
                    )
                ) + state.walletHistory,
                bannerMessage = "+$added Coins credited to your wallet!"
            )
        }
        persistCoins(newBalance)
    }

    fun requestWithdrawal(coinsAmount: Long, upiId: String) {
        val income = _uiState.value.wallet.giftIncomeCoins
        if (coinsAmount <= 0 || coinsAmount > income) {
            _uiState.update { it.copy(bannerMessage = "Insufficient Gift Income balance for withdrawal") }
            return
        }
        val newTotal = (_uiState.value.wallet.totalCoins - coinsAmount).coerceAtLeast(0)
        _uiState.update { state ->
            state.copy(
                wallet = state.wallet.copy(
                    totalCoins = newTotal,
                    giftIncomeCoins = income - coinsAmount
                ),
                walletHistory = listOf(
                    WalletHistoryItem(
                        id = "wd_${System.currentTimeMillis()}",
                        title = "Withdrawal Request",
                        subtitle = "UPI: $upiId • Processing",
                        amountText = "-$coinsAmount",
                        isCredit = false,
                        category = "Withdrawal"
                    )
                ) + state.walletHistory,
                bannerMessage = "Withdrawal request for $coinsAmount coins submitted!"
            )
        }
        persistCoins(newTotal)
    }

    fun claimDailyCheckIn() {
        if (_uiState.value.isDailyCheckedIn) {
            showToast("Today's 500 coins already claimed!")
            return
        }
        val newTotal = _uiState.value.wallet.totalCoins + 500
        _uiState.update { state ->
            state.copy(
                isDailyCheckedIn = true,
                wallet = state.wallet.copy(
                    totalCoins = newTotal,
                    bonusCoins = state.wallet.bonusCoins + 500
                ),
                walletHistory = listOf(
                    WalletHistoryItem(
                        id = "ci_${System.currentTimeMillis()}",
                        title = "Daily Check-in Reward",
                        subtitle = "Royal Vibe Streak Bonus",
                        amountText = "+500",
                        isCredit = true,
                        category = "Transaction"
                    )
                ) + state.walletHistory,
                bannerMessage = "+500 Coins Daily Check-in claimed!"
            )
        }
        persistCoins(newTotal)
        viewModelScope.launch {
            getApplication<Application>().royalDataStore.edit { it[PrefKeys.CHECKED_IN] = true }
        }
    }

    fun applyWheelResult(prizeLabel: String, prizeCoins: Long) {
        val currentChances = _uiState.value.luckyWheelChances
        val usedPaidSpin = currentChances <= 0
        val baseCoins = _uiState.value.wallet.totalCoins - if (usedPaidSpin) 100L else 0L
        val newTotal = (baseCoins + prizeCoins).coerceAtLeast(0L)
        val nextChances = (currentChances - 1).coerceAtLeast(0)

        _uiState.update { state ->
            state.copy(
                luckyWheelChances = nextChances,
                lastWheelPrize = prizeLabel,
                wallet = state.wallet.copy(
                    totalCoins = newTotal,
                    bonusCoins = state.wallet.bonusCoins + prizeCoins
                ),
                walletHistory = if (prizeCoins > 0) {
                    listOf(
                        WalletHistoryItem(
                            id = "lw_${System.currentTimeMillis()}",
                            title = "Lucky Wheel: $prizeLabel",
                            subtitle = "Spin Reward",
                            amountText = "+$prizeCoins",
                            isCredit = true,
                            category = "Transaction"
                        )
                    ) + state.walletHistory
                } else state.walletHistory,
                bannerMessage = "Congratulations! You won $prizeLabel!"
            )
        }
        persistCoins(newTotal)
        viewModelScope.launch {
            getApplication<Application>().royalDataStore.edit { it[PrefKeys.WHEEL_CHANCES] = nextChances }
        }
    }

    fun claimTask(taskId: String) {
        val task = _uiState.value.tasks.find { it.id == taskId } ?: return
        if (task.isClaimed) return
        val newTotal = _uiState.value.wallet.totalCoins + task.rewardCoins
        _uiState.update { state ->
            state.copy(
                tasks = state.tasks.map {
                    if (it.id == taskId) it.copy(progress = it.target, isClaimed = true) else it
                },
                wallet = state.wallet.copy(
                    totalCoins = newTotal,
                    bonusCoins = state.wallet.bonusCoins + task.rewardCoins
                ),
                bannerMessage = "+${task.rewardCoins} Coins claimed from ${task.title}!"
            )
        }
        persistCoins(newTotal)
    }

    fun upgradeVip(tier: VipTierInfo) {
        val current = _uiState.value.wallet.totalCoins
        if (current < tier.costCoins) {
            showToast("Need ${tier.costCoins} coins to activate ${tier.title}")
            return
        }
        val newTotal = current - tier.costCoins
        _uiState.update { state ->
            state.copy(
                wallet = state.wallet.copy(totalCoins = newTotal),
                user = if (tier.isSvip) {
                    state.user.copy(svipLevel = tier.level.coerceAtLeast(state.user.svipLevel))
                } else {
                    state.user.copy(vipLevel = tier.level.coerceAtLeast(state.user.vipLevel), vipXp = state.user.vipNextXp)
                },
                bannerMessage = "${tier.title} activated! Exclusive privileges unlocked."
            )
        }
        persistCoins(newTotal)
        viewModelScope.launch {
            getApplication<Application>().royalDataStore.edit {
                if (tier.isSvip) it[PrefKeys.SVIP_LEVEL] = _uiState.value.user.svipLevel
                else it[PrefKeys.VIP_LEVEL] = _uiState.value.user.vipLevel
            }
        }
    }

    fun sendPrivateMessage(peerId: String, text: String) {
        if (text.isBlank()) return
        _uiState.update { state ->
            val currentList = state.directMessages[peerId].orEmpty()
            val updatedMap = state.directMessages.toMutableMap().apply {
                put(peerId, currentList + DirectMessage("dm_${System.currentTimeMillis()}", true, text.trim(), "Just now"))
            }
            val updatedConversations = state.conversations.map { conv ->
                if (conv.peerId == peerId) conv.copy(lastMessage = text.trim(), time = "Just now", unreadCount = 0) else conv
            }
            state.copy(directMessages = updatedMap, conversations = updatedConversations)
        }
    }

    fun markConversationRead(peerId: String) {
        _uiState.update { state ->
            state.copy(
                conversations = state.conversations.map {
                    if (it.peerId == peerId) it.copy(unreadCount = 0) else it
                }
            )
        }
    }

    fun toggleFollow(friendId: String) {
        _uiState.update { state ->
            state.copy(
                friends = state.friends.map {
                    if (it.id == friendId) it.copy(isFollowing = !it.isFollowing) else it
                }
            )
        }
    }

    fun createRoom(name: String, isPrivate: Boolean, capacity: Int, topic: String): VoiceRoomItem {
        val newId = (1050..9999).random().toString()
        val room = VoiceRoomItem(
            id = newId,
            name = name.ifBlank { "${_uiState.value.user.username}'s Royal Room" },
            hostName = _uiState.value.user.username,
            onlineCount = 1,
            popularityText = "NEW",
            category = "Popular",
            language = "Hindi",
            isVip = _uiState.value.user.vipLevel >= 3,
            isPrivate = isPrivate,
            capacity = capacity,
            topic = topic.ifBlank { "Music & Chill" },
            isOwnedByMe = true,
            coverRes = _uiState.value.user.avatarRes
        )
        _uiState.update { state ->
            state.copy(
                rooms = listOf(room) + state.rooms,
                activeRoomId = room.id,
                roomSeats = defaultSeats(capacity),
                bannerMessage = "Room '${room.name}' created!"
            )
        }
        return room
    }

    fun clearNotifications() {
        _uiState.update { state ->
            state.copy(
                notifications = state.notifications.map { it.copy(isUnread = false) },
                bannerMessage = "All notifications marked as read"
            )
        }
    }

    fun updatePrivacy(transform: (PrivacyState) -> PrivacyState) {
        _uiState.update { state ->
            val next = transform(state.privacy)
            viewModelScope.launch {
                getApplication<Application>().royalDataStore.edit {
                    it[PrefKeys.SHOW_PROFILE] = next.showProfile
                    it[PrefKeys.ALLOW_FRIEND_REQ] = next.allowFriendRequests
                    it[PrefKeys.ALLOW_MESSAGES] = next.allowMessages
                    it[PrefKeys.SHOW_ONLINE] = next.showOnlineStatus
                }
            }
            state.copy(privacy = next)
        }
    }

    fun togglePushNotifications(enabled: Boolean) {
        _uiState.update { it.copy(settings = it.settings.copy(pushNotifications = enabled)) }
        viewModelScope.launch {
            getApplication<Application>().royalDataStore.edit { it[PrefKeys.PUSH_NOTIF] = enabled }
        }
    }

    fun toggleAmethystTheme(enabled: Boolean) {
        _uiState.update { it.copy(settings = it.settings.copy(royalAmethystMode = enabled)) }
        viewModelScope.launch {
            getApplication<Application>().royalDataStore.edit { it[PrefKeys.AMETHYST_MODE] = enabled }
        }
    }

    fun setLanguage(lang: String) {
        _uiState.update { it.copy(settings = it.settings.copy(language = lang), bannerMessage = "Language set to $lang") }
        viewModelScope.launch {
            getApplication<Application>().royalDataStore.edit { it[PrefKeys.LANGUAGE] = lang }
        }
    }

    fun clearCache() {
        _uiState.update { it.copy(settings = it.settings.copy(cacheSizeMb = "0.0 MB"), bannerMessage = "App cache cleared") }
    }

    fun blockUser(username: String) {
        if (username.isBlank()) return
        _uiState.update { state ->
            state.copy(
                blockedUsers = (state.blockedUsers + username.trim()).distinct(),
                bannerMessage = "$username has been blocked"
            )
        }
    }

    fun unblockUser(username: String) {
        _uiState.update { state ->
            state.copy(
                blockedUsers = state.blockedUsers - username,
                bannerMessage = "$username unblocked"
            )
        }
    }
}
