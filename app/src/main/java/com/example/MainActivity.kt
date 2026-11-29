package com.example

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.model.Routes
import com.example.ui.components.GiftCelebrationOverlay
import com.example.ui.components.RoyalBottomBar
import com.example.ui.screens.*
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.PrimaryDark
import com.example.ui.theme.RoyalVibeTheme
import com.example.viewmodel.RoyalVibeViewModel
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )
        setContent {
            RoyalVibeApp()
        }
    }
}

@Composable
fun RoyalVibeApp(vm: RoyalVibeViewModel = viewModel()) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: Routes.SPLASH

    val showBottomBar = currentRoute in setOf(
        Routes.HOME,
        Routes.DISCOVER,
        Routes.GIFT_CENTER,
        Routes.VOICE_HUB,
        Routes.PROFILE,
        Routes.WALLET,
        Routes.SETTINGS
    )

    val unreadMessages = remember(state.conversations) {
        state.conversations.sumOf { it.unreadCount }
    }

    LaunchedEffect(state.bannerMessage) {
        if (state.bannerMessage != null) {
            delay(2600)
            vm.clearBanner()
        }
    }

    fun navigateTopTab(route: String) {
        navController.navigate(route) {
            popUpTo(Routes.HOME) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun openVoiceRoom(roomId: String) {
        vm.joinRoom(roomId)
        navController.navigate(Routes.voiceRoom(roomId))
    }

    RoyalVibeTheme(royalAmethystMode = state.settings.royalAmethystMode) {
        Box(modifier = Modifier.fillMaxSize()) {
            NavHost(
                navController = navController,
                startDestination = Routes.WELCOME
            ) {
                // 1. Welcome Interface (1st Image Background + Get Started CTA)
                composable(Routes.WELCOME) {
                    WelcomeScreen(
                        onGetStarted = {
                            navController.navigate(Routes.LOGIN)
                        }
                    )
                }

                // Splash Screen (accessible from directory)
                composable(Routes.SPLASH) {
                    SplashScreen(
                        onFinished = {
                            navController.navigate(Routes.WELCOME) {
                                popUpTo(Routes.SPLASH) { inclusive = true }
                            }
                        }
                    )
                }

                // 2. Google Sign In & Sign Up Screen (3rd Image Sticker at top)
                composable(Routes.LOGIN) {
                    LoginScreen(
                        onGetOtp = { phone ->
                            vm.setPendingPhone(phone)
                            navController.navigate(Routes.OTP)
                        },
                        onGoogleSignIn = {
                            vm.showToast("Signed in with Google! Complete your 18+ profile.")
                            navController.navigate(Routes.GENDER_DOB_SETUP)
                        },
                        onSignUpClick = {
                            navController.navigate(Routes.GENDER_DOB_SETUP)
                        },
                        onSkipToHome = {
                            navController.navigate(Routes.HOME) {
                                popUpTo(Routes.WELCOME) { inclusive = true }
                            }
                        }
                    )
                }

                // 3. OTP Verification
                composable(Routes.OTP) {
                    OtpVerificationScreen(
                        phoneNumber = state.pendingOtpPhone,
                        onVerifySuccess = {
                            navController.navigate(Routes.GENDER_DOB_SETUP)
                        },
                        onBack = { navController.popBackStack() }
                    )
                }

                // 4A. Gender (Male/Female Cards) & 18+ Date of Birth Verification
                composable(Routes.GENDER_DOB_SETUP) {
                    GenderDobSetupScreen(
                        onSubmitSuccess = { gender, dob ->
                            vm.saveGenderAndDob(gender, dob)
                            navController.navigate(Routes.HOME) {
                                popUpTo(Routes.WELCOME) { inclusive = true }
                            }
                        },
                        onBack = { navController.popBackStack() }
                    )
                }

                // 4B. Full Registration
                composable(Routes.REGISTER) {
                    RegistrationScreen(
                        onRegister = { name, gender, dob, uri ->
                            vm.completeRegistration(name, gender, dob, uri)
                            navController.navigate(Routes.GENDER_DOB_SETUP)
                        },
                        onBackToLogin = { navController.popBackStack() }
                    )
                }

                // 5. Home Screen
                composable(Routes.HOME) {
                    HomeScreen(
                        state = state,
                        onNavigate = { route -> navController.navigate(route) },
                        onOpenRoom = ::openVoiceRoom,
                        onSelectPresetAvatar = vm::selectPresetAvatar,
                        onSelectGalleryPhoto = vm::selectGalleryPhoto,
                        onClaimDailyReward = {
                            if (!state.isDailyCheckedIn) {
                                vm.claimDailyCheckIn()
                            } else {
                                navController.navigate(Routes.EVENTS)
                            }
                        }
                    )
                }

                // 6. Discover
                composable(Routes.DISCOVER) {
                    DiscoverScreen(
                        state = state,
                        onNavigate = { route -> navController.navigate(route) },
                        onOpenRoom = ::openVoiceRoom
                    )
                }

                // 6B. Voice Room Hub (Bottom Bar Voice Tab)
                composable(Routes.VOICE_HUB) {
                    VoiceHubScreen(
                        state = state,
                        onNavigate = { route -> navController.navigate(route) },
                        onOpenRoom = ::openVoiceRoom
                    )
                }

                // 7. Voice Room
                composable(
                    route = Routes.VOICE_ROOM,
                    arguments = listOf(navArgument("roomId") { type = NavType.StringType })
                ) {
                    VoiceRoomScreen(
                        state = state,
                        onBack = { navController.popBackStack() },
                        onMicToggle = vm::toggleMic,
                        onSpeakerToggle = vm::toggleSpeaker,
                        onMusicToggle = vm::toggleMusic,
                        onRaiseHand = vm::toggleRaiseHand,
                        onSeatClick = vm::onSeatClick,
                        onToggleSeatLock = vm::toggleSeatLock,
                        onCapacityChange = vm::updateRoomCapacity,
                        onCycleBackground = vm::cycleRoomBackground,
                        onUpdateAnnouncement = vm::updateRoomAnnouncement,
                        onSendChat = vm::sendRoomChat,
                        onSendGift = vm::sendGift,
                        onOpenFullGiftCenter = { navController.navigate(Routes.GIFT_CENTER) },
                        onOpenRecharge = { navController.navigate(Routes.RECHARGE) }
                    )
                }

                // 8. Gift Center
                composable(Routes.GIFT_CENTER) {
                    GiftCenterScreen(
                        state = state,
                        onBack = { navController.popBackStack() },
                        onSendGift = vm::sendGift,
                        onOpenRecharge = { navController.navigate(Routes.RECHARGE) },
                        onExploreSpecial = { navController.navigate(Routes.LUCKY_WHEEL) }
                    )
                }

                // 9. Ranking
                composable(Routes.RANKING) {
                    RankingScreen(
                        currentUser = state.user,
                        onBack = { navController.popBackStack() },
                        onOpenSearch = { navController.navigate(Routes.SEARCH) },
                        onOpenRoom = ::openVoiceRoom
                    )
                }

                // 10 / 20. Profile
                composable(Routes.PROFILE) {
                    ProfileScreen(
                        state = state,
                        onBack = { navigateTopTab(Routes.HOME) },
                        onNavigate = { route -> navController.navigate(route) },
                        onSelectPresetAvatar = vm::selectPresetAvatar,
                        onSelectGalleryPhoto = vm::selectGalleryPhoto,
                        onShowMessage = vm::showToast,
                        onLogout = {
                            navController.navigate(Routes.LOGIN) {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    )
                }

                // 11. Edit Profile
                composable(Routes.EDIT_PROFILE) {
                    EditProfileScreen(
                        state = state,
                        onBack = { navController.popBackStack() },
                        onSave = vm::updateProfile,
                        onSelectPresetAvatar = vm::selectPresetAvatar
                    )
                }

                // 12. Friends
                composable(Routes.FRIENDS) {
                    FriendsScreen(
                        state = state,
                        onBack = { navController.popBackStack() },
                        onOpenChat = { peerId ->
                            vm.markConversationRead(peerId)
                            navController.navigate(Routes.privateChat(peerId))
                        },
                        onToggleFollow = vm::toggleFollow,
                        onShowMessage = vm::showToast
                    )
                }

                // 13. Messages
                composable(Routes.MESSAGES) {
                    MessagesScreen(
                        state = state,
                        onBack = { navigateTopTab(Routes.HOME) },
                        onOpenChat = { peerId ->
                            vm.markConversationRead(peerId)
                            navController.navigate(Routes.privateChat(peerId))
                        },
                        onOpenFriends = { navController.navigate(Routes.FRIENDS) }
                    )
                }

                // 30. Private Chat
                composable(
                    route = Routes.PRIVATE_CHAT,
                    arguments = listOf(navArgument("peerId") { type = NavType.StringType })
                ) { entry ->
                    val peerId = entry.arguments?.getString("peerId") ?: "sweet_heart"
                    PrivateChatScreen(
                        peerId = peerId,
                        state = state,
                        onBack = { navController.popBackStack() },
                        onSendMessage = { text -> vm.sendPrivateMessage(peerId, text) },
                        onSendGiftClick = { navController.navigate(Routes.GIFT_CENTER) },
                        onReportClick = { navController.navigate(Routes.REPORT_BLOCK) }
                    )
                }

                // 14. Family
                composable(Routes.FAMILY) {
                    FamilyScreen(
                        state = state,
                        onBack = { navController.popBackStack() },
                        onOpenFamilyChat = { navController.navigate(Routes.privateChat("royal_family")) },
                        onOpenRanking = { navController.navigate(Routes.RANKING) },
                        onShowMessage = vm::showToast
                    )
                }

                // 15. Wallet
                composable(Routes.WALLET) {
                    WalletScreen(
                        state = state,
                        onBack = { navController.popBackStack() },
                        onOpenRecharge = { navController.navigate(Routes.RECHARGE) },
                        onRequestWithdrawal = vm::requestWithdrawal,
                        onShowMessage = vm::showToast,
                        onOpenNotifications = { navController.navigate(Routes.NOTIFICATIONS) },
                        onOpenExplore = { navController.navigate(Routes.LUCKY_WHEEL) }
                    )
                }

                // 16. Recharge + Dummy Payment Approval System
                composable(Routes.RECHARGE) {
                    RechargeScreen(
                        state = state,
                        onBack = { navController.popBackStack() },
                        onSubmitPayment = vm::submitDummyPayment,
                        onSimulateAutoApprove = vm::simulateAutoApprovePayment,
                        onApprovePayment = vm::approvePaymentRequest,
                        onRejectPayment = vm::rejectPaymentRequest,
                        onDismissApprovalSheet = vm::dismissActivePaymentSheet,
                        onOpenHome = { navigateTopTab(Routes.HOME) }
                    )
                }

                // 17. VIP Center
                composable(Routes.VIP_CENTER) {
                    VipCenterScreen(
                        state = state,
                        onBack = { navController.popBackStack() },
                        onActivateTier = vm::upgradeVip
                    )
                }

                // 18 / 28. Events
                composable(Routes.EVENTS) {
                    EventsScreen(
                        state = state,
                        onBack = { navController.popBackStack() },
                        onCheckIn = vm::claimDailyCheckIn,
                        onOpenLuckyWheel = { navController.navigate(Routes.LUCKY_WHEEL) },
                        onClaimTask = vm::claimTask,
                        onOpenProfile = { navigateTopTab(Routes.PROFILE) }
                    )
                }

                // 19 / 29. Lucky Wheel
                composable(Routes.LUCKY_WHEEL) {
                    LuckyWheelScreen(
                        state = state,
                        onBack = { navController.popBackStack() },
                        onSpinComplete = vm::applyWheelResult,
                        onOpenEvents = { navController.navigate(Routes.EVENTS) }
                    )
                }

                // 20. Settings
                composable(Routes.SETTINGS) {
                    SettingsScreen(
                        state = state,
                        onBack = { navController.popBackStack() },
                        onNavigate = { route -> navController.navigate(route) },
                        onTogglePush = vm::togglePushNotifications,
                        onToggleTheme = vm::toggleAmethystTheme,
                        onSelectLanguage = vm::setLanguage,
                        onClearCache = vm::clearCache,
                        onLogout = {
                            navController.navigate(Routes.LOGIN) {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    )
                }

                // 21. Privacy Settings
                composable(Routes.PRIVACY_SETTINGS) {
                    PrivacySettingsScreen(
                        state = state,
                        onBack = { navController.popBackStack() },
                        onUpdatePrivacy = vm::updatePrivacy,
                        onOpenReportBlock = { navController.navigate(Routes.REPORT_BLOCK) },
                        onShowMessage = vm::showToast
                    )
                }

                // 22. Help & Support
                composable(Routes.HELP_SUPPORT) {
                    HelpSupportScreen(
                        onBack = { navController.popBackStack() },
                        onShowMessage = vm::showToast
                    )
                }

                // 23. Report & Block
                composable(Routes.REPORT_BLOCK) {
                    ReportBlockScreen(
                        state = state,
                        onBack = { navController.popBackStack() },
                        onBlockUser = vm::blockUser,
                        onUnblockUser = vm::unblockUser,
                        onShowMessage = vm::showToast
                    )
                }

                // 24. Achievements
                composable(Routes.ACHIEVEMENTS) {
                    AchievementsScreen(
                        state = state,
                        onBack = { navController.popBackStack() }
                    )
                }

                // 25. Room Management
                composable(Routes.ROOM_MANAGEMENT) {
                    RoomManagementScreen(
                        state = state,
                        onBack = { navController.popBackStack() },
                        onCreateRoomClick = { navController.navigate(Routes.CREATE_ROOM) },
                        onOpenRoom = ::openVoiceRoom,
                        onShowMessage = vm::showToast
                    )
                }

                // 26. Room Creation
                composable(Routes.CREATE_ROOM) {
                    CreateRoomScreen(
                        onBack = { navController.popBackStack() },
                        onCreateRoom = { name, isPrivate, cap, topic ->
                            val created = vm.createRoom(name, isPrivate, cap, topic)
                            navController.navigate(Routes.voiceRoom(created.id)) {
                                popUpTo(Routes.CREATE_ROOM) { inclusive = true }
                            }
                        }
                    )
                }

                // 27. Notifications
                composable(Routes.NOTIFICATIONS) {
                    NotificationsScreen(
                        state = state,
                        onBack = { navController.popBackStack() },
                        onClearAll = vm::clearNotifications,
                        onOpenEvents = { navController.navigate(Routes.EVENTS) },
                        onOpenRoom = { openVoiceRoom(state.activeRoomId) }
                    )
                }

                // 28. Search
                composable(Routes.SEARCH) {
                    SearchScreen(
                        state = state,
                        onBack = { navController.popBackStack() },
                        onOpenRoom = ::openVoiceRoom,
                        onOpenChat = { peerId -> navController.navigate(Routes.privateChat(peerId)) },
                        onOpenFamily = { navController.navigate(Routes.FAMILY) }
                    )
                }

                // 29. Task Center
                composable(Routes.TASK_CENTER) {
                    TaskCenterScreen(
                        state = state,
                        onBack = { navController.popBackStack() },
                        onClaimTask = vm::claimTask
                    )
                }

                // 30-Screen Quick Preview Directory
                composable(Routes.SCREEN_GALLERY) {
                    ScreenShowcaseScreen(
                        onBack = { navController.popBackStack() },
                        onOpenRoute = { route ->
                            if (route in setOf(Routes.HOME, Routes.DISCOVER, Routes.GIFT_CENTER, Routes.VOICE_HUB, Routes.PROFILE)) {
                                navigateTopTab(route)
                            } else {
                                navController.navigate(route)
                            }
                        }
                    )
                }
            }

            // Persistent 5-Tab Bottom Bar on Main Tabs
            if (showBottomBar) {
                Box(modifier = Modifier.align(Alignment.BottomCenter)) {
                    RoyalBottomBar(
                        currentRoute = currentRoute,
                        unreadMessages = unreadMessages,
                        onNavigate = ::navigateTopTab,
                        onCenterCrownClick = { navigateTopTab(Routes.GIFT_CENTER) }
                    )
                }
            }

            // Full-Screen 3D Gift Celebration Overlay
            GiftCelebrationOverlay(
                celebration = state.activeGiftCelebration,
                onDismiss = vm::dismissGiftCelebration
            )

            // Floating Gold Status Toast Banner
            AnimatedVisibility(
                visible = state.bannerMessage != null,
                enter = slideInVertically { -it } + fadeIn(),
                exit = slideOutVertically { -it } + fadeOut(),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(top = 12.dp, start = 20.dp, end = 20.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = LuxuryGold,
                    shadowElevation = 10.dp
                ) {
                    Text(
                        text = state.bannerMessage.orEmpty(),
                        color = PrimaryDark,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                    )
                }
            }
        }
    }
}
