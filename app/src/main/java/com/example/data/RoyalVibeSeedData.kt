package com.example.data

import com.example.R
import com.example.model.*

object RoyalVibeSeedData {

    val all30Screens: List<PrototypeScreenMeta> = listOf(
        PrototypeScreenMeta(1, "Welcome Interface", "Palace background & Get Started CTA", Routes.WELCOME, "Onboarding"),
        PrototypeScreenMeta(2, "Sign In / Sign Up", "Sticker logo, Google & mobile auth", Routes.LOGIN, "Onboarding"),
        PrototypeScreenMeta(3, "OTP Verification", "6-digit secure OTP verification", Routes.OTP, "Onboarding"),
        PrototypeScreenMeta(4, "Gender & 18+ DOB", "Male/Female cards & 18+ age check", Routes.GENDER_DOB_SETUP, "Onboarding"),
        PrototypeScreenMeta(5, "Home Screen", "Grand Live Party, quick actions & rooms", Routes.HOME, "Core"),
        PrototypeScreenMeta(6, "Discover", "Live categories & trending voice rooms", Routes.DISCOVER, "Core"),
        PrototypeScreenMeta(7, "Voice Room", "8/12/16 seats, mic, host & live gifts", Routes.voiceRoom("10258"), "Core"),
        PrototypeScreenMeta(8, "Gift Center", "10 categories & 3D gift celebration", Routes.GIFT_CENTER, "Core"),
        PrototypeScreenMeta(9, "Ranking", "Honor, Charm & Room podiums", Routes.RANKING, "Core"),
        PrototypeScreenMeta(10, "My Profile", "VIP5 laurel frame, stats & family", Routes.PROFILE, "Profile"),
        PrototypeScreenMeta(11, "Edit Profile", "Photo picker, bio, gender & country", Routes.EDIT_PROFILE, "Profile"),
        PrototypeScreenMeta(12, "Friends", "All, Online & Follow friend directory", Routes.FRIENDS, "Social"),
        PrototypeScreenMeta(13, "Messages", "Chats, groups, unread & voice notes", Routes.MESSAGES, "Social"),
        PrototypeScreenMeta(14, "Family", "Royal Family ID 6666 & No.1 rank", Routes.FAMILY, "Social"),
        PrototypeScreenMeta(15, "Wallet", "Coins, income, history & withdrawal", Routes.WALLET, "Economy"),
        PrototypeScreenMeta(16, "Recharge", "100% first bonus & INR coin packs", Routes.RECHARGE, "Economy"),
        PrototypeScreenMeta(17, "VIP Center", "VIP 1-10 & SVIP 1-10 privileges", Routes.VIP_CENTER, "Economy"),
        PrototypeScreenMeta(18, "Events", "Daily Check-in 500 coins & missions", Routes.EVENTS, "Rewards"),
        PrototypeScreenMeta(19, "Lucky Wheel", "Spinning prize wheel & rewards", Routes.LUCKY_WHEEL, "Rewards"),
        PrototypeScreenMeta(20, "Settings", "Account, language, theme & cache", Routes.SETTINGS, "Account"),
        PrototypeScreenMeta(21, "Privacy Settings", "Shield privacy toggles & block list", Routes.PRIVACY_SETTINGS, "Safety"),
        PrototypeScreenMeta(22, "Help & Support", "24x7 support, FAQ & live chat", Routes.HELP_SUPPORT, "Safety"),
        PrototypeScreenMeta(23, "Report & Block", "Report user/room & community safety", Routes.REPORT_BLOCK, "Safety"),
        PrototypeScreenMeta(24, "Achievements", "Winged trophy & 42 collectible badges", Routes.ACHIEVEMENTS, "Profile"),
        PrototypeScreenMeta(25, "Room Management", "My Rooms, capacity & room tools", Routes.ROOM_MANAGEMENT, "Rooms"),
        PrototypeScreenMeta(26, "Room Creation", "Public/Private, 8/12/16 seats & topic", Routes.CREATE_ROOM, "Rooms"),
        PrototypeScreenMeta(27, "Notifications", "Gifts, followers, invites & alerts", Routes.NOTIFICATIONS, "Social"),
        PrototypeScreenMeta(28, "Search", "Search users, rooms & families", Routes.SEARCH, "Core"),
        PrototypeScreenMeta(29, "Task Center", "Daily/Weekly tasks & 1,000 coins", Routes.TASK_CENTER, "Rewards"),
        PrototypeScreenMeta(30, "Private Chat", "1-on-1 encrypted messaging & voice", Routes.privateChat("sweet_heart"), "Social")
    )

    val presetAvatars: List<PresetAvatar> = listOf(
        PresetAvatar("av1", "Vibely", R.drawable.avatar_01),
        PresetAvatar("av2", "Beat Kid", R.drawable.avatar_02),
        PresetAvatar("av3", "Rohan", R.drawable.avatar_03),
        PresetAvatar("av4", "Crimson", R.drawable.avatar_04),
        PresetAvatar("av5", "Shadow", R.drawable.avatar_05),
        PresetAvatar("av6", "Flame Queen", R.drawable.avatar_06),
        PresetAvatar("av7", "Red Lord", R.drawable.avatar_07),
        PresetAvatar("av8", "Void King", R.drawable.avatar_08),
        PresetAvatar("av9", "Amethyst", R.drawable.avatar_09),
        PresetAvatar("av10", "Ice Wolf", R.drawable.avatar_10),
        PresetAvatar("av11", "Sky Rider", R.drawable.avatar_11),
        PresetAvatar("av12", "Ice Lord", R.drawable.avatar_12),
        PresetAvatar("av13", "Raven", R.drawable.avatar_13),
        PresetAvatar("av14", "Galaxy", R.drawable.avatar_14),
        PresetAvatar("av15", "Ice Queen", R.drawable.avatar_15)
    )

    val allRoomsCategoryBadge = RoomCategoryBadge(
        id = "cat_all",
        label = "All Rooms",
        filterKey = "All",
        imageRes = R.drawable.cat_all_rooms
    )

    val scrollableRoomCategoryBadges: List<RoomCategoryBadge> = listOf(
        RoomCategoryBadge("cat_music", "Music", "Music", R.drawable.cat_music),
        RoomCategoryBadge("cat_chat", "Chat", "Chat", R.drawable.cat_chat),
        RoomCategoryBadge("cat_fun", "Fun", "Fun", R.drawable.cat_fun),
        RoomCategoryBadge("cat_friends", "Friends", "Friends", R.drawable.cat_friends),
        RoomCategoryBadge("cat_voice", "Voice", "Voice", R.drawable.cat_voice),
        RoomCategoryBadge("cat_popular", "Popular", "Popular", R.drawable.cat_popular),
        RoomCategoryBadge("cat_trending", "Trending", "Trending", R.drawable.cat_trending)
    )

    val initialRooms: List<VoiceRoomItem> = listOf(
        VoiceRoomItem(
            id = "10258",
            name = "Music Vibes",
            hostName = "Darshan S",
            onlineCount = 7800,
            popularityText = "7.8K",
            category = "Music",
            language = "Hindi",
            isVip = true,
            capacity = 8,
            announcement = "Welcome to Royal Room \uD83D\uDC9C Enjoy the Voice Chat!",
            topic = "Sing & Chill Together",
            isOwnedByMe = true,
            coverRes = R.drawable.avatar_14
        ),
        VoiceRoomItem(
            id = "1001",
            name = "Fun Time",
            hostName = "Rohan",
            onlineCount = 12500,
            popularityText = "12.5K",
            category = "Popular",
            language = "Hindi",
            isVip = true,
            capacity = 12,
            announcement = "Night chill & acoustic jamming \uD83C\uDFB5",
            topic = "Party Lounge",
            isOwnedByMe = true,
            coverRes = R.drawable.avatar_03
        ),
        VoiceRoomItem(
            id = "1002",
            name = "Cool Chat",
            hostName = "Galaxy Queen",
            onlineCount = 724,
            popularityText = "724",
            category = "Chat",
            language = "English",
            isVip = true,
            capacity = 8,
            topic = "Friends Forever",
            isOwnedByMe = true,
            coverRes = R.drawable.avatar_13
        ),
        VoiceRoomItem(
            id = "1003",
            name = "VIP Lounge",
            hostName = "Ice Lord",
            onlineCount = 6700,
            popularityText = "6.7K",
            category = "Voice",
            language = "Hindi",
            isVip = true,
            capacity = 12,
            topic = "Royal Voice Stage",
            isOwnedByMe = true,
            coverRes = R.drawable.img_hero_party_banner
        ),
        VoiceRoomItem(
            id = "2045",
            name = "King Room",
            hostName = "DreamBoy",
            onlineCount = 856,
            popularityText = "856",
            category = "Friends",
            language = "English",
            isVip = true,
            capacity = 16,
            topic = "Late Night Talks",
            rating = 4.7,
            coverRes = R.drawable.avatar_08
        ),
        VoiceRoomItem(
            id = "3091",
            name = "Fun Zone",
            hostName = "Queen",
            onlineCount = 932,
            popularityText = "932",
            category = "Fun",
            language = "Punjabi",
            isVip = false,
            capacity = 8,
            topic = "Play & Talk",
            rating = 4.8,
            coverRes = R.drawable.avatar_06
        ),
        VoiceRoomItem(
            id = "4088",
            name = "Sweet Talks",
            hostName = "SweetHeart",
            onlineCount = 689,
            popularityText = "689",
            category = "Trending",
            language = "Hindi",
            isVip = true,
            capacity = 12,
            topic = "Make New Friends",
            rating = 4.9,
            coverRes = R.drawable.avatar_09
        ),
        VoiceRoomItem(
            id = "5500",
            name = "Couple Zone",
            hostName = "RoyalKing",
            onlineCount = 521,
            popularityText = "521",
            category = "Popular",
            language = "Global",
            isVip = true,
            capacity = 16,
            topic = "Grand Live Concert",
            rating = 4.4,
            coverRes = R.drawable.avatar_15
        )
    )

    val giftCategories = listOf(
        "Love", "Premium", "Special", "Fun", "Royal", "Luxury", "Legendary"
    )

    val gifts: List<GiftItem> = listOf(
        GiftItem("rose_bouquet", "Rose Bouquet", 100, "Love", "\uD83C\uDF39", false, 0xFFFF3864, R.drawable.gift_05_rose_bouquet, "Hot \uD83D\uDD25"),
        GiftItem("teddy_heart", "Teddy Heart", 500, "Love", "\uD83E\uDDF8", false, 0xFFFF4FAD, R.drawable.gift_06_teddy_heart, "Popular \u2B50"),
        GiftItem("love_heart", "Love Heart", 1000, "Love", "\uD83D\uDC9D", true, 0xFFFF4FAD, R.drawable.gift_04_winged_heart, "3D \u2728"),
        GiftItem("treasure_box", "Treasure Box", 2500, "Premium", "\uD83D\uDC8E", true, 0xFF7BE8FF, R.drawable.gift_10_treasure_chest, "3D \u2728"),
        GiftItem("royal_crown", "Royal Crown", 5000, "Royal", "\uD83D\uDC51", true, 0xFFFFD36A, R.drawable.gift_01_crown, "3D \u2728"),
        GiftItem("rocket_gift", "Rocket Gift", 1000, "Fun", "\uD83D\uDE80", true, 0xFF9C6BFF, R.drawable.gift_15_rocket, "Hot \uD83D\uDD25"),
        GiftItem("vip_gift", "VIP Gift", 3000, "Premium", "\uD83C\uDFC6", true, 0xFFFFD36A, R.drawable.gift_11_vip_badge, "VIP \uD83D\uDC51"),
        GiftItem("mega_gift", "Mega Gift", 10000, "Legendary", "\uD83C\uDF81", true, 0xFF7038DB, R.drawable.gift_16_mega_gift, "3D \u2728"),
        GiftItem("gem_heart", "Diamond Heart", 7500, "Luxury", "\uD83D\uDC9C", true, 0xFFB85CFF, R.drawable.gift_13_gem_heart, "3D \u2728"),
        GiftItem("coin_bag", "Royal Coin Bag", 2000, "Premium", "\uD83D\uDCB0", false, 0xFFFFD36A, R.drawable.gift_08_coin_bag),
        GiftItem("open_gift", "Surprise Crown", 1500, "Special", "\uD83C\uDF81", true, 0xFFFFC145, R.drawable.gift_02_open, "Popular \u2B50"),
        GiftItem("special_gift", "Special Gift", 3500, "Special", "\u2728", true, 0xFF9C6BFF, R.drawable.gift_12_special_gift, "3D \u2728"),
        GiftItem("pink_bow", "Pink Bow Box", 250, "Fun", "\uD83C\uDF80", false, 0xFFFF4FAD, R.drawable.gift_09_pink_bow),
        GiftItem("heart_box", "Heart Velvet", 400, "Love", "\uD83D\uDC96", false, 0xFFFF3864, R.drawable.gift_07_heart_box),
        GiftItem("for_you", "For You Gift", 150, "Fun", "\uD83D\uDC8C", false, 0xFF9C6BFF, R.drawable.gift_14_for_you),
        GiftItem("heart_gift", "Royal Heart", 50, "Love", "\u2764\uFE0F", false, 0xFFFF4FAD, R.drawable.gift_03_heart)
    )

    val honorRankings: List<RankingEntry> = listOf(
        RankingEntry(1, "10258", "Darshan S", 78, 5, "12.85M", 0, R.drawable.img_avatar_king),
        RankingEntry(2, "10001", "Queen \u2764\uFE0F", 74, 9, "8.45M", 1, R.drawable.avatar_09),
        RankingEntry(3, "10003", "StarGirl", 68, 7, "6.78M", -1, R.drawable.avatar_06),
        RankingEntry(4, "10004", "DreamBoy", 64, 3, "5.20M", 2, R.drawable.avatar_03),
        RankingEntry(5, "10005", "SweetHeart", 61, 2, "4.87M", 0, R.drawable.avatar_15),
        RankingEntry(6, "10006", "RoyalKing", 59, 2, "4.29M", 1, R.drawable.avatar_08),
        RankingEntry(7, "10007", "LoveVibes", 55, 1, "3.95M", 1, R.drawable.avatar_13),
        RankingEntry(8, "10008", "CoolDude", 52, 1, "3.62M", 0, R.drawable.avatar_10),
        RankingEntry(9, "10009", "HappyGirl", 49, 1, "3.21M", 2, R.drawable.avatar_14),
        RankingEntry(10, "10010", "KingOfHearts", 46, 1, "2.87M", -1, R.drawable.avatar_12)
    )

    val charmRankings: List<RankingEntry> = listOf(
        RankingEntry(1, "10005", "SweetHeart", 61, 7, "14.2M", 1, R.drawable.img_avatar_queen),
        RankingEntry(2, "10003", "StarGirl", 68, 7, "12.1M", -1, R.drawable.img_avatar_queen),
        RankingEntry(3, "10001", "Queen", 74, 9, "11.4M", 0, R.drawable.img_avatar_queen),
        RankingEntry(4, "10008", "Madhur", 54, 4, "8.9M", 2, R.drawable.img_avatar_king),
        RankingEntry(5, "10009", "Riya Sharma", 52, 5, "7.6M", 1, R.drawable.img_avatar_queen),
        RankingEntry(6, "10006", "RoyalKing", 59, 5, "6.8M", -1, R.drawable.img_avatar_king)
    )

    val roomRankings: List<RankingEntry> = listOf(
        RankingEntry(1, "10258", "Royal Music Room", 80, 10, "18.6M", 0, R.drawable.img_avatar_queen),
        RankingEntry(2, "5500", "Music Vibes", 76, 9, "15.3M", 1, R.drawable.img_avatar_king),
        RankingEntry(3, "1003", "Sweet Girl", 70, 8, "12.7M", 0, R.drawable.img_avatar_queen),
        RankingEntry(4, "2045", "King Room", 65, 7, "9.4M", 2, R.drawable.img_avatar_king),
        RankingEntry(5, "3091", "Dance Room", 60, 6, "8.1M", -1, R.drawable.img_avatar_queen),
        RankingEntry(6, "4088", "Love Vibes", 58, 6, "7.2M", 0, R.drawable.img_avatar_queen)
    )

    val initialFriends: List<FriendItem> = listOf(
        FriendItem("sweet_heart", "Sweet Heart \u2764\uFE0F", true, true, "VIP6", 45, R.drawable.img_avatar_queen),
        FriendItem("royal_girl", "Royal Girl \uD83D\uDC51", true, true, "VIP5", 39, R.drawable.img_avatar_queen),
        FriendItem("madhur", "Madhur", true, true, "Lv.32", 32, R.drawable.img_avatar_king),
        FriendItem("queen", "Queen \uD83D\uDC51", true, true, "SVIP1", 68, R.drawable.img_avatar_queen),
        FriendItem("prince", "Prince \uD83D\uDC51", false, true, "VIP4", 29, R.drawable.img_avatar_king),
        FriendItem("dream_boy", "Dream Boy", false, false, "Lv.24", 24, R.drawable.img_avatar_king),
        FriendItem("cute_riya", "Cute Riya \u2764\uFE0F", true, true, "VIP3", 28, R.drawable.img_avatar_queen)
    )

    val initialConversations: List<ConversationItem> = listOf(
        ConversationItem("royal_family", "Royal Family \uD83D\uDC51", "Good Morning \u2764\uFE0F", "09:30", 12, isGroup = true, isOnline = true, avatarRes = R.drawable.img_avatar_king),
        ConversationItem("sweet_heart", "Sweet Heart \u2764\uFE0F", "Nice \uD83D\uDC4D", "09:25", 5, isOnline = true, avatarRes = R.drawable.img_avatar_queen),
        ConversationItem("gaming_friends", "Gaming Friends", "Let's Play ?", "08:50", 2, isGroup = true, isOnline = true, avatarRes = R.drawable.img_avatar_king),
        ConversationItem("madhur", "Madhur", "Ok bro \uD83D\uDE0E", "08:20", 0, isOnline = true, avatarRes = R.drawable.img_avatar_king),
        ConversationItem("queen", "Queen \uD83D\uDC51", "See you soon \u2764\uFE0F", "Yesterday", 0, isOnline = true, avatarRes = R.drawable.img_avatar_queen),
        ConversationItem("cute_riya", "Riya Sharma", "0:12 Voice message", "Yesterday", 0, isVoiceNote = true, isOnline = true, avatarRes = R.drawable.img_avatar_queen),
        ConversationItem("king_star", "King Star \uD83D\uDC51", "Hii \uD83D\uDE0A", "Yesterday", 0, isOnline = false, avatarRes = R.drawable.img_avatar_king)
    )

    val initialDirectMessages: Map<String, List<DirectMessage>> = mapOf(
        "sweet_heart" to listOf(
            DirectMessage("m1", false, "Hey Darshan! Loved your singing in Royal Music Room \uD83C\uDFB5", "09:20"),
            DirectMessage("m2", true, "Thank you so much! Join the VIP seat tonight \uD83D\uDC51", "09:22"),
            DirectMessage("m3", false, "Nice \uD83D\uDC4D Count me in!", "09:25")
        ),
        "royal_family" to listOf(
            DirectMessage("f1", false, "King Darshan: Family event starts at 9 PM IST!", "09:15"),
            DirectMessage("f2", false, "Queen: Good Morning \u2764\uFE0F Let's hit Rank #1 today!", "09:30")
        )
    )

    val coinPackages: List<CoinPackage> = listOf(
        CoinPackage("p1", 500, 49, 50),
        CoinPackage("p2", 1000, 99, 100),
        CoinPackage("p3", 2500, 249, 250, "Most Popular"),
        CoinPackage("p4", 5000, 499, 500),
        CoinPackage("p5", 10000, 999, 1000),
        CoinPackage("p6", 25000, 2499, 2500, "Best Value")
    )

    val initialTasks: List<MissionTask> = listOf(
        MissionTask("t1", "Login Daily", 100, 1, 1, "Daily", isClaimed = false),
        MissionTask("t2", "Watch 5 Rooms", 150, 2, 5, "Daily", isClaimed = false),
        MissionTask("t3", "Send 5 Gifts", 200, 1, 5, "Daily", isClaimed = false),
        MissionTask("t4", "Join 3 Rooms", 200, 1, 3, "Daily", isClaimed = false),
        MissionTask("t5", "Follow 5 Users", 100, 2, 5, "Daily", isClaimed = false),
        MissionTask("t6", "Invite 1 Friend", 250, 0, 1, "Weekly", isClaimed = false),
        MissionTask("t7", "Host 30m Voice Party", 500, 18, 30, "Weekly", isClaimed = false),
        MissionTask("t8", "Grand Live Party Check-in", 1000, 1, 1, "Special", isClaimed = false)
    )

    val achievements: List<AchievementBadge> = listOf(
        AchievementBadge("a1", "Gift Star", "Lv.1", "Gifts", true, "\uD83C\uDF81"),
        AchievementBadge("a2", "Chat Master", "Lv.1", "Social", true, "\uD83D\uDCAC"),
        AchievementBadge("a3", "Family Star", "Lv.1", "Social", true, "\uD83C\uDFF0"),
        AchievementBadge("a4", "Room King", "Lv.1", "Activity", true, "\uD83D\uDC51"),
        AchievementBadge("a5", "Lucky Wheel", "Lv.1", "Activity", true, "\uD83C\uDFB0"),
        AchievementBadge("a6", "Social Hero", "Lv.1", "Social", true, "\uD83E\uDD8B"),
        AchievementBadge("a7", "Diamond Patron", "Lv.3", "Gifts", true, "\uD83D\uDC8E"),
        AchievementBadge("a8", "Golden Voice", "Lv.2", "Activity", false, "\uD83C\uDFA4")
    )

    val initialNotifications: List<NotificationEntry> = listOf(
        NotificationEntry("n1", "New Gift Received", "Riya sent you a Rose \uD83C\uDF39", "2m ago", "Gift", true),
        NotificationEntry("n2", "New Follower", "Sonu started following you", "5m ago", "Follower", true),
        NotificationEntry("n3", "Room Invitation", "You are invited to Royal Room", "10m ago", "Room", true),
        NotificationEntry("n4", "Family Update", "You joined Royal Family", "15m ago", "Family", false),
        NotificationEntry("n5", "Event Alert", "Lucky Wheel is live now!", "20m ago", "Event", false),
        NotificationEntry("n6", "System Message", "App updated successfully", "1h ago", "System", false)
    )

    val initialWalletHistory: List<WalletHistoryItem> = listOf(
        WalletHistoryItem("w1", "Sent Golden Crown x1", "To Queen • Royal Music Room", "-2,500", false, "Gift"),
        WalletHistoryItem("w2", "Received Diamond Ring", "From StarGirl • Gift Income", "+500", true, "Income"),
        WalletHistoryItem("w3", "UPI Recharge Pack", "2,500 + 250 Bonus Coins", "+2,750", true, "Transaction"),
        WalletHistoryItem("w4", "Daily Check-in Bonus", "Streak Day 5 Reward", "+500", true, "Transaction"),
        WalletHistoryItem("w5", "Bank UPI Withdrawal", "darshan@okaxis • Settled", "-1,500", false, "Withdrawal")
    )

    val vipTiers: List<VipTierInfo> = (1..10).map { lvl ->
        VipTierInfo(
            level = lvl,
            isSvip = false,
            title = "VIP $lvl",
            frameName = when {
                lvl <= 3 -> "Amethyst Halo"
                lvl <= 6 -> "Golden Laurel"
                else -> "Imperial Wings"
            },
            perks = listOf(
                "Special VIP $lvl Profile Frame",
                "Exclusive VIP Gifts Unlocked",
                "Golden Entry Sparkle Effect",
                "+${lvl * 5}% Extra Recharge Bonus"
            ),
            costCoins = lvl * 1500L
        )
    }

    val svipTiers: List<VipTierInfo> = (1..10).map { lvl ->
        VipTierInfo(
            level = lvl,
            isSvip = true,
            title = "SVIP $lvl",
            frameName = "Sovereign Dragon Crown",
            perks = listOf(
                "Royal Animated SVIP $lvl Crest",
                "Full-Screen Entrance Banner",
                "Priority Seat & Room Protection",
                "Custom Name Aura & +${lvl * 10}% Bonus"
            ),
            costCoins = lvl * 6000L
        )
    }

    val initialPaymentRequests: List<DummyPaymentRequest> = listOf(
        DummyPaymentRequest(
            id = "pay_sample_pending",
            orderRef = "RV-PAY-84920",
            packTitle = "2,500 Coins Pack",
            coins = 2500,
            bonusCoins = 250,
            amountInr = 249,
            method = "UPI (GPay / PhonePe)",
            payerDetail = "darshan@okaxis",
            timestamp = "Just now",
            status = PaymentStatus.PENDING
        ),
        DummyPaymentRequest(
            id = "pay_sample_approved",
            orderRef = "RV-PAY-84715",
            packTitle = "1,000 Coins Pack",
            coins = 1000,
            bonusCoins = 100,
            amountInr = 99,
            method = "Dummy Card (4242)",
            payerDetail = "•••• 4242",
            timestamp = "Today, 09:15 AM",
            status = PaymentStatus.APPROVED
        )
    )
}
