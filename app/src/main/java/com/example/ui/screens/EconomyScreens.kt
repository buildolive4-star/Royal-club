package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.RoyalVibeSeedData
import com.example.model.CoinPackage
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.RoyalVibeUiState

/** Screen 14: Wallet */
@Composable
fun WalletScreen(
    state: RoyalVibeUiState,
    onBack: () -> Unit,
    onOpenRecharge: () -> Unit,
    onRequestWithdrawal: (Long, String) -> Unit,
    onShowMessage: (String) -> Unit
) {
    var activeHistoryFilter by remember { mutableStateOf<String?>(null) }
    var showWithdrawDialog by remember { mutableStateOf(false) }

    RoyalBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            RoyalTopBar(
                title = "My Wallet",
                onBack = onBack,
                rightIcon = Icons.Rounded.HelpOutline,
                onRightClick = { onShowMessage("All transactions are encrypted & verified server-side.") }
            )

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Main Coin Balance Card
                item {
                    GlassCard(goldBorder = true, cornerRadius = 24.dp) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.verticalGradient(listOf(Color(0x557038DB), Color(0xCC120D29)))
                                )
                                .padding(18.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(CircleShape)
                                            .background(GoldLinearBrush),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Rounded.MonetizationOn, null, tint = PrimaryDark, modifier = Modifier.size(30.dp))
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column {
                                        Text("Available Coins", color = TextSecondary, fontSize = 12.sp)
                                        Text(
                                            text = "%,d".format(state.wallet.totalCoins),
                                            color = LuxuryGold,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 28.sp
                                        )
                                    }
                                }
                                GoldGradientButton(
                                    text = "Recharge",
                                    onClick = onOpenRecharge
                                )
                            }
                            Spacer(Modifier.height(16.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                WalletSubBox("Gift Income", "%,d".format(state.wallet.giftIncomeCoins), NeonPink, Modifier.weight(1f))
                                WalletSubBox("Purchased", "%,d".format(state.wallet.purchasedCoins), RoyalPurple, Modifier.weight(1f))
                                WalletSubBox("Bonus", "%,d".format(state.wallet.bonusCoins), LuxuryGold, Modifier.weight(1f))
                            }
                        }
                    }
                }

                // Menu Rows
                item {
                    val pendingCount = state.paymentRequests.count { it.status == com.example.model.PaymentStatus.PENDING || it.status == com.example.model.PaymentStatus.VERIFYING }
                    GlassCard {
                        Column {
                            WalletMenuRow("Transaction History", Icons.Rounded.ReceiptLong) { activeHistoryFilter = "All" }
                            HorizontalDivider(color = Color(0x22FFFFFF))
                            WalletMenuRow("Gift History", Icons.Rounded.CardGiftcard) { activeHistoryFilter = "Gift" }
                            HorizontalDivider(color = Color(0x22FFFFFF))
                            WalletMenuRow("Income History", Icons.Rounded.TrendingUp) { activeHistoryFilter = "Income" }
                            HorizontalDivider(color = Color(0x22FFFFFF))
                            WalletMenuRow(
                                label = if (pendingCount > 0) "Dummy Payment Approvals ($pendingCount Pending)" else "Dummy Payment Approvals",
                                icon = Icons.Rounded.VerifiedUser
                            ) { onOpenRecharge() }
                            HorizontalDivider(color = Color(0x22FFFFFF))
                            WalletMenuRow("Withdrawal Request", Icons.Rounded.AccountBalanceWallet) { showWithdrawDialog = true }
                            HorizontalDivider(color = Color(0x22FFFFFF))
                            WalletMenuRow("Referral Bonus", Icons.Rounded.GroupAdd) {
                                onShowMessage("Share code ROYAL10258 to earn 1,000 bonus coins per friend!")
                            }
                        }
                    }
                }

                // Recent Ledger Entries
                item {
                    val itemsToShow = when (activeHistoryFilter) {
                        null, "All" -> state.walletHistory
                        else -> state.walletHistory.filter { it.category == activeHistoryFilter }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (activeHistoryFilter == null || activeHistoryFilter == "All") "Recent Ledger" else "$activeHistoryFilter Ledger",
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        if (activeHistoryFilter != null && activeHistoryFilter != "All") {
                            TextButton(onClick = { activeHistoryFilter = "All" }) {
                                Text("Show All", color = LuxuryGold)
                            }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        itemsToShow.take(6).forEach { entry ->
                            GlassCard {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(entry.title, color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                        Text(entry.subtitle, color = TextMuted, fontSize = 11.sp)
                                    }
                                    Text(
                                        text = "${entry.amountText} \uD83E\uDE99",
                                        color = if (entry.isCredit) EmeraldOnline else NeonPink,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                }
                            }
                        }
                    }
                }

                // Bottom Invite Banner
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(PurpleNeonBrush)
                            .border(1.dp, GoldBorderBrush, RoundedCornerShape(20.dp))
                            .clickable { onShowMessage("Invite link copied! Earn 1,000 Coins.") }
                            .padding(16.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Column {
                                Text("Invite Friends", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Text("Get 1,000 Coins Bonus!", color = LuxuryGold, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                            Text("\uD83C\uDF81", fontSize = 34.sp)
                        }
                    }
                }
            }
        }
    }

    if (showWithdrawDialog) {
        var amountStr by remember { mutableStateOf("1000") }
        var upiId by remember { mutableStateOf("darshan@okaxis") }
        AlertDialog(
            onDismissRequest = { showWithdrawDialog = false },
            containerColor = PrimaryDark,
            titleContentColor = LuxuryGold,
            textContentColor = TextPrimary,
            title = { Text("Withdrawal Request") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Gift Income Available: %,d Coins".format(state.wallet.giftIncomeCoins), color = TextSecondary, fontSize = 13.sp)
                    OutlinedTextField(
                        value = amountStr,
                        onValueChange = { if (it.all { c -> c.isDigit() }) amountStr = it },
                        label = { Text("Coins to Withdraw") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = upiId,
                        onValueChange = { upiId = it },
                        label = { Text("Verified UPI ID") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val amt = amountStr.toLongOrNull() ?: 0L
                    onRequestWithdrawal(amt, upiId.ifBlank { "darshan@okaxis" })
                    showWithdrawDialog = false
                }) {
                    Text("Submit", color = LuxuryGold, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showWithdrawDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun WalletSubBox(title: String, value: String, accent: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0x88140C2E))
            .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(title, color = TextSecondary, fontSize = 11.sp)
        Spacer(Modifier.height(3.dp))
        Text(value, color = accent, fontWeight = FontWeight.Bold, fontSize = 15.sp)
    }
}

@Composable
private fun WalletMenuRow(label: String, icon: ImageVector, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = LuxuryGold, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(12.dp))
        Text(label, color = TextPrimary, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = TextMuted)
    }
}

/** Screen 15: Recharge + Dummy Payment Gateway & Approval Center */
@Composable
fun RechargeScreen(
    state: RoyalVibeUiState,
    onBack: () -> Unit,
    onSubmitPayment: (CoinPackage, String, String) -> String,
    onSimulateAutoApprove: (String) -> Unit,
    onApprovePayment: (String) -> Unit,
    onRejectPayment: (String) -> Unit,
    onDismissApprovalSheet: () -> Unit
) {
    var activeTab by remember { mutableStateOf("Packages") }
    var selectedPack by remember { mutableStateOf(RoyalVibeSeedData.coinPackages[2]) }
    var paymentMethod by remember { mutableStateOf("UPI (GPay / PhonePe)") }
    var payerDetail by remember { mutableStateOf("darshan@okaxis") }
    var showCheckoutDialog by remember { mutableStateOf(false) }

    val pendingCount = state.paymentRequests.count {
        it.status == com.example.model.PaymentStatus.PENDING || it.status == com.example.model.PaymentStatus.VERIFYING
    }
    val activeRequest = state.paymentRequests.find { it.id == state.activePaymentRequestId }

    RoyalBackground(showPalaceGlow = true) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            RoyalTopBar(
                title = "Recharge & Approvals",
                onBack = onBack,
                rightText = "\uD83E\uDE99 %,d".format(state.wallet.totalCoins),
                onRightClick = {}
            )

            // Tab Switch: Coin Packs | Payment Approvals
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                listOf("Packages" to "Coin Packs", "Approvals" to "Approvals ($pendingCount)").forEach { (key, label) ->
                    val selected = activeTab == key
                    Surface(
                        onClick = { activeTab = key },
                        shape = RoundedCornerShape(16.dp),
                        color = if (selected) RoyalPurple else GlassSurface,
                        border = BorderStroke(1.dp, if (selected) LuxuryGold else GlassBorderPurple),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 10.dp)) {
                            Text(label, color = if (selected) LuxuryGold else TextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                }
            }

            if (activeTab == "Packages") {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // First Recharge Banner with 3D Animated Coin Bag Sticker
                    GlassCard(goldBorder = true, cornerRadius = 20.dp) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(PurpleNeonBrush)
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                BadgeChip("DUMMY TEST GATEWAY", brush = GoldLinearBrush, textColor = PrimaryDark)
                                Spacer(Modifier.height(6.dp))
                                Text("First Recharge Bonus", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                                Text("Instant Approval • +100% Bonus Coins", color = LuxuryGold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                            AnimatedGlowingSticker(
                                resId = com.example.R.drawable.gift_08_coin_bag,
                                contentDescription = "Royal Coin Bag",
                                size = 62.dp,
                                glowColor = LuxuryGold,
                                secondaryGlow = NeonPink
                            )
                        }
                    }

                    // 2x3 Coin Packages
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(RoyalVibeSeedData.coinPackages) { pack ->
                            val selected = selectedPack.id == pack.id
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(if (selected) Color(0x664A219E) else GlassSurface)
                                    .border(
                                        width = if (selected) 2.dp else 1.dp,
                                        color = if (selected) LuxuryGold else GlassBorderPurple,
                                        shape = RoundedCornerShape(18.dp)
                                    )
                                    .clickable { selectedPack = pack }
                                    .padding(14.dp)
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    if (pack.tag != null) {
                                        BadgeChip(pack.tag, brush = PurpleNeonBrush)
                                        Spacer(Modifier.height(4.dp))
                                    }
                                    Text("\uD83E\uDE99 %,d".format(pack.coins), color = LuxuryGold, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
                                    Spacer(Modifier.height(4.dp))
                                    Text("₹%,d".format(pack.priceInr), color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    Spacer(Modifier.height(2.dp))
                                    Text("+${pack.bonusCoins} Bonus", color = NeonPink, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }

                    // Payment Method Pills
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        listOf("UPI (GPay / PhonePe)", "Dummy Card", "NetBanking Test").forEach { method ->
                            val active = paymentMethod == method
                            Surface(
                                onClick = {
                                    paymentMethod = method
                                    payerDetail = when (method) {
                                        "Dummy Card" -> "4242 •••• •••• 4242"
                                        "NetBanking Test" -> "HDFC Test Bank"
                                        else -> "darshan@okaxis"
                                    }
                                },
                                shape = RoundedCornerShape(14.dp),
                                color = if (active) RoyalPurple else GlassSurface,
                                border = BorderStroke(1.dp, if (active) LuxuryGold else GlassBorderPurple),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 4.dp, vertical = 10.dp)) {
                                    Text(method, color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                                }
                            }
                        }
                    }

                    GoldGradientButton(
                        text = "Pay Now • ₹%,d".format(selectedPack.priceInr),
                        leadingEmoji = "\u26A1",
                        onClick = { showCheckoutDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                    )
                }
            } else {
                // Payment Approval Queue & Status Log
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 16.dp),
                    contentPadding = PaddingValues(vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        GlassCard(goldBorder = true) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.AdminPanelSettings, null, tint = LuxuryGold, modifier = Modifier.size(28.dp))
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text("Payment Approval Console (Dummy)", color = LuxuryGold, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text("Approve, auto-verify, or reject payment requests below.", color = TextSecondary, fontSize = 11.sp)
                                }
                            }
                        }
                    }

                    items(state.paymentRequests) { req ->
                        DummyPaymentRequestCard(
                            request = req,
                            onSimulateAutoApprove = { onSimulateAutoApprove(req.id) },
                            onApprove = { onApprovePayment(req.id) },
                            onReject = { onRejectPayment(req.id) }
                        )
                    }
                }
            }
        }
    }

    // Step 1: Dummy Checkout Confirmation Dialog
    if (showCheckoutDialog) {
        AlertDialog(
            onDismissRequest = { showCheckoutDialog = false },
            containerColor = PrimaryDark,
            titleContentColor = LuxuryGold,
            textContentColor = TextPrimary,
            title = { Text("Dummy Payment Checkout") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Pack: %,d + %,d Bonus Coins\nAmount: ₹%,d via %s".format(
                            selectedPack.coins, selectedPack.bonusCoins, selectedPack.priceInr, paymentMethod
                        ),
                        color = TextPrimary,
                        fontSize = 13.sp
                    )
                    OutlinedTextField(
                        value = payerDetail,
                        onValueChange = { payerDetail = it },
                        label = { Text("Test UPI ID / Card / Bank Ref") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = "Creates a test transaction in Pending state for gateway/admin approval.",
                        color = TextSecondary,
                        fontSize = 11.sp
                    )
                }
            },
            confirmButton = {
                GoldGradientButton(
                    text = "Submit Payment",
                    onClick = {
                        onSubmitPayment(selectedPack, paymentMethod, payerDetail)
                        showCheckoutDialog = false
                        activeTab = "Approvals"
                    }
                )
            },
            dismissButton = {
                TextButton(onClick = { showCheckoutDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }

    // Step 2: Live Approval Modal immediately after submitting dummy payment
    if (activeRequest != null) {
        AlertDialog(
            onDismissRequest = onDismissApprovalSheet,
            containerColor = PrimaryDark,
            titleContentColor = LuxuryGold,
            textContentColor = TextPrimary,
            title = { Text("Payment Approval (${activeRequest.orderRef})") },
            text = {
                DummyPaymentRequestCard(
                    request = activeRequest,
                    onSimulateAutoApprove = { onSimulateAutoApprove(activeRequest.id) },
                    onApprove = { onApprovePayment(activeRequest.id) },
                    onReject = { onRejectPayment(activeRequest.id) }
                )
            },
            confirmButton = {
                TextButton(onClick = onDismissApprovalSheet) {
                    Text("Done", color = LuxuryGold, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
private fun DummyPaymentRequestCard(
    request: com.example.model.DummyPaymentRequest,
    onSimulateAutoApprove: () -> Unit,
    onApprove: () -> Unit,
    onReject: () -> Unit
) {
    val (statusLabel, statusColor) = when (request.status) {
        com.example.model.PaymentStatus.PENDING -> "Pending Approval" to LuxuryGold
        com.example.model.PaymentStatus.VERIFYING -> "Verifying Gateway..." to Color(0xFF7BE8FF)
        com.example.model.PaymentStatus.APPROVED -> "Approved • Credited" to EmeraldOnline
        com.example.model.PaymentStatus.REJECTED -> "Rejected" to LiveCrimson
    }

    GlassCard(goldBorder = request.status == com.example.model.PaymentStatus.PENDING) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(request.orderRef, color = LuxuryGold, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(statusColor.copy(alpha = 0.2f))
                        .border(1.dp, statusColor, RoundedCornerShape(10.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(statusLabel, color = statusColor, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }

            Text(
                text = "${request.packTitle} (+${request.bonusCoins} Bonus) • ₹${request.amountInr}",
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
            Text(
                text = "${request.method} • ${request.payerDetail} • ${request.timestamp}",
                color = TextSecondary,
                fontSize = 11.sp
            )

            if (request.status == com.example.model.PaymentStatus.VERIFYING) {
                LinearProgressIndicator(
                    color = LuxuryGold,
                    trackColor = Color(0x44FFFFFF),
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(6.dp))
                )
            }

            if (request.status == com.example.model.PaymentStatus.PENDING) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onReject,
                        border = BorderStroke(1.dp, LiveCrimson),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Reject", color = LiveCrimson, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = onSimulateAutoApprove,
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1.2f)
                    ) {
                        Text("Auto (2s)", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = onApprove,
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldOnline),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1.2f)
                    ) {
                        Text("Approve ✓", color = PrimaryDark, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }
}

/** Screen 16: VIP Center */
@Composable
fun VipCenterScreen(
    state: RoyalVibeUiState,
    onBack: () -> Unit,
    onActivateTier: (com.example.model.VipTierInfo) -> Unit
) {
    var showSvip by remember { mutableStateOf(false) }
    val tiers = if (showSvip) RoyalVibeSeedData.svipTiers else RoyalVibeSeedData.vipTiers
    var selectedTier by remember(showSvip) {
        mutableStateOf(
            if (showSvip) tiers.getOrElse((state.user.svipLevel - 1).coerceAtLeast(0)) { tiers.first() }
            else tiers.getOrElse((state.user.vipLevel - 1).coerceAtLeast(0)) { tiers.first() }
        )
    }

    RoyalBackground(showPalaceGlow = true) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            RoyalTopBar(title = "VIP Center", onBack = onBack)

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // VIP / SVIP Toggle
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Surface(
                            onClick = { showSvip = false },
                            shape = RoundedCornerShape(18.dp),
                            color = if (!showSvip) RoyalPurple else GlassSurface,
                            border = BorderStroke(1.5.dp, if (!showSvip) LuxuryGold else GlassBorderPurple),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 12.dp)) {
                                Text("\uD83D\uDC51 VIP (1–10)", color = LuxuryGold, fontWeight = FontWeight.Bold)
                            }
                        }
                        Surface(
                            onClick = { showSvip = true },
                            shape = RoundedCornerShape(18.dp),
                            color = if (showSvip) RoyalPurple else GlassSurface,
                            border = BorderStroke(1.5.dp, if (showSvip) NeonPink else GlassBorderPurple),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 12.dp)) {
                                Text("\uD83D\uDC8E SVIP (1–10)", color = NeonPink, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // Winged Crest Showcase
                item {
                    GlassCard(goldBorder = true) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(22.dp))
                                    .background(if (showSvip) PurpleNeonBrush else GoldLinearBrush)
                                    .padding(horizontal = 24.dp, vertical = 10.dp)
                            ) {
                                Text(
                                    text = "\uD83D\uDC51 ${selectedTier.title}",
                                    color = if (showSvip) Color.White else PrimaryDark,
                                    style = MaterialTheme.typography.displaySmall
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = "Current Status: VIP ${state.user.vipLevel} • SVIP ${state.user.svipLevel}",
                                color = TextSecondary,
                                fontSize = 13.sp
                            )
                            Spacer(Modifier.height(12.dp))
                            Text("Enjoy Exclusive Privileges", color = LuxuryGold, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(10.dp))
                            selectedTier.perks.forEach { perk ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Rounded.CheckCircle, null, tint = LuxuryGold, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(10.dp))
                                    Text(perk, color = TextPrimary, fontSize = 14.sp)
                                }
                            }
                            Spacer(Modifier.height(14.dp))
                            LinearProgressIndicator(
                                progress = { (state.user.vipXp.toFloat() / state.user.vipNextXp.toFloat()).coerceIn(0f, 1f) },
                                color = LuxuryGold,
                                trackColor = Color(0x44FFFFFF),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp))
                            )
                            Spacer(Modifier.height(6.dp))
                            Text("${state.user.vipXp} / ${state.user.vipNextXp} XP", color = TextSecondary, fontSize = 12.sp)
                        }
                    }
                }

                // Tier Selector Pills 1..10
                item {
                    Text("Select Tier Level", color = TextPrimary, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(tiers) { tier ->
                            val isSel = tier.title == selectedTier.title
                            Surface(
                                onClick = { selectedTier = tier },
                                shape = RoundedCornerShape(14.dp),
                                color = if (isSel) RoyalPurple else GlassSurface,
                                border = BorderStroke(1.dp, if (isSel) LuxuryGold else GlassBorderPurple)
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                ) {
                                    Text(tier.title, color = LuxuryGold, fontWeight = FontWeight.Bold)
                                    Text("${tier.costCoins} \uD83E\uDE99", color = TextSecondary, fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }

                item {
                    GoldGradientButton(
                        text = "Upgrade to ${selectedTier.title} (${selectedTier.costCoins} Coins)",
                        leadingEmoji = "\uD83D\uDC51",
                        onClick = { onActivateTier(selectedTier) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
