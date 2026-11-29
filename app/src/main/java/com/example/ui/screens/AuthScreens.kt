package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.components.*
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/** Screen 1: Welcome Interface (1st Image Background + Get Started CTA) */
@Composable
fun WelcomeScreen(
    onGetStarted: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "welcome_pulse")
    val buttonPulse by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.03f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgMidnight)
    ) {
        // Full-bleed 1st uploaded welcome palace background image
        Image(
            painter = painterResource(R.drawable.img_welcome_bg),
            contentDescription = "Royal Vibe Welcome Palace",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Subtle bottom glassy translucent patti so content & Get Started shine over the palace floor
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.Transparent,
                            Color(0x99090817),
                            Color(0xEE090817)
                        )
                    )
                )
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 22.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .background(Color(0x7A160D35))
                    .border(
                        width = 1.2.dp,
                        brush = Brush.linearGradient(listOf(Color(0xAAFFD36A), Color(0x66FF4FAD), Color(0xAA7038DB))),
                        shape = RoundedCornerShape(26.dp)
                    )
                    .padding(horizontal = 20.dp, vertical = 18.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Connect • Talk • Celebrate",
                        color = LuxuryGold,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Step into Live Voice Parties, Royal Gifts & VIP Glory",
                        color = Color(0xFFE9E0FF),
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(14.dp))
                    GoldGradientButton(
                        text = "Get Started",
                        leadingEmoji = "\uD83D\uDC51",
                        onClick = onGetStarted,
                        modifier = Modifier
                            .fillMaxWidth()
                            .scale(buttonPulse),
                        testTag = "welcome_get_started_button"
                    )
                }
            }
        }
    }
}

/** Optional Splash Screen (2nd Image App Logo) */
@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val infiniteTransition = rememberInfiniteTransition(label = "splash")
    val logoScale by infiniteTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(tween(1200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "scale"
    )
    var visible by remember { mutableStateOf(false) }
    val alpha by animateFloatAsState(if (visible) 1f else 0f, tween(700), label = "fade")

    LaunchedEffect(Unit) {
        visible = true
        delay(2000)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgMidnight)
    ) {
        Image(
            painter = painterResource(R.drawable.img_royal_palace_bg),
            contentDescription = "Royal Palace Backdrop",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .alpha(0.5f)
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(24.dp)
                .alpha(alpha),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(R.drawable.ic_royal_vibe_app_logo),
                contentDescription = "Royal Vibe App Logo",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(180.dp)
                    .scale(logoScale)
                    .clip(RoundedCornerShape(38.dp))
                    .border(2.5.dp, GoldBorderBrush, RoundedCornerShape(38.dp))
            )
            Spacer(Modifier.height(22.dp))
            CircularProgressIndicator(
                color = LuxuryGold,
                trackColor = Color(0x33FFD36A),
                strokeWidth = 3.5.dp,
                modifier = Modifier.size(38.dp)
            )
        }
    }
}

/** Screen 2: Google Sign In & Sign Up Screen (with 3rd Image Sticker Logo on Top) */
@Composable
fun LoginScreen(
    onGetOtp: (String) -> Unit,
    onGoogleSignIn: () -> Unit,
    onSignUpClick: () -> Unit,
    onSkipToHome: () -> Unit
) {
    var mobile by remember { mutableStateOf("98765 43210") }
    var isSignUpMode by remember { mutableStateOf(false) }

    RoyalBackground(showPalaceGlow = true) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onSkipToHome) {
                    Text("Preview Home >", color = LuxuryGold, fontWeight = FontWeight.SemiBold)
                }
            }

            // 3rd uploaded transparent sticker logo at the top
            Image(
                painter = painterResource(R.drawable.img_royal_vibe_sticker),
                contentDescription = "Royal Vibe Sticker Logo",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .height(172.dp)
                    .fillMaxWidth()
            )

            Spacer(Modifier.height(8.dp))
            Text(
                text = if (isSignUpMode) "Create Royal Account \uD83D\uDC51" else "Welcome to Royal Vibe \uD83D\uDC4B",
                style = MaterialTheme.typography.headlineMedium.copy(color = TextPrimary),
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Sign in with Google or Sign up to enter the party",
                style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary),
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(18.dp))

            // Primary Google Sign-In / Sign-Up Card Button
            Surface(
                onClick = onGoogleSignIn,
                shape = RoundedCornerShape(28.dp),
                color = Color.White,
                shadowElevation = 10.dp,
                border = BorderStroke(1.5.dp, GoldBorderBrush),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("google_signin_button")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFF3F3F3)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "G",
                            color = Color(0xFFDB4437),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = if (isSignUpMode) "Sign Up with Google" else "Continue with Google",
                        color = PrimaryDark,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            // Dedicated Sign Up Button
            PurpleNeonButton(
                text = if (isSignUpMode) "Quick Sign Up & Setup Profile" else "Sign Up (New User)",
                icon = Icons.Rounded.PersonAdd,
                onClick = onSignUpClick,
                modifier = Modifier.fillMaxWidth(),
                testTag = "signup_button"
            )

            Spacer(Modifier.height(22.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                HorizontalDivider(modifier = Modifier.weight(1f), color = GlassBorderPurple)
                Text("  or sign in with mobile  ", color = TextSecondary, fontSize = 12.sp)
                HorizontalDivider(modifier = Modifier.weight(1f), color = GlassBorderPurple)
            }

            Spacer(Modifier.height(16.dp))
            OutlinedTextField(
                value = mobile,
                onValueChange = { if (it.length <= 13) mobile = it },
                leadingIcon = {
                    Box(
                        modifier = Modifier
                            .padding(start = 10.dp)
                            .background(Color(0x337038DB), RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text("+91", color = LuxuryGold, fontWeight = FontWeight.Bold)
                    }
                },
                placeholder = { Text("Enter Mobile Number", color = TextMuted) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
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
                    .testTag("login_phone_input")
            )

            Spacer(Modifier.height(14.dp))
            GoldGradientButton(
                text = "Get OTP & Sign In",
                onClick = { onGetOtp(mobile.ifBlank { "98765 43210" }) },
                modifier = Modifier.fillMaxWidth(),
                testTag = "get_otp_button"
            )

            Spacer(Modifier.height(14.dp))
            TextButton(onClick = { isSignUpMode = !isSignUpMode }) {
                Text(
                    text = if (isSignUpMode) "Already have an account? " else "New to Royal Vibe? ",
                    color = TextSecondary
                )
                Text(
                    text = if (isSignUpMode) "Sign In" else "Switch to Sign Up",
                    color = LuxuryGold,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

/** Screen 3: OTP Verification */
@Composable
fun OtpVerificationScreen(
    phoneNumber: String,
    onVerifySuccess: () -> Unit,
    onBack: () -> Unit
) {
    var otpDigits by remember { mutableStateOf("482916") }
    var countdown by remember { mutableIntStateOf(30) }

    LaunchedEffect(countdown) {
        if (countdown > 0) {
            delay(1000)
            countdown--
        }
    }

    RoyalBackground(showPalaceGlow = true) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(modifier = Modifier.fillMaxWidth()) {
                IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Rounded.ChevronLeft, contentDescription = "Back", tint = TextPrimary, modifier = Modifier.size(32.dp))
                }
            }
            Image(
                painter = painterResource(R.drawable.img_royal_vibe_sticker),
                contentDescription = "Royal Vibe Logo",
                contentScale = ContentScale.Fit,
                modifier = Modifier.height(130.dp)
            )
            Spacer(Modifier.height(18.dp))
            Text("Verify Your Number", style = MaterialTheme.typography.headlineMedium.copy(color = TextPrimary))
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Enter 6 digit OTP sent to\n$phoneNumber",
                textAlign = TextAlign.Center,
                color = TextSecondary,
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(Modifier.height(24.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                for (i in 0 until 6) {
                    val ch = otpDigits.getOrNull(i)?.toString() ?: ""
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(GlassSurface)
                            .border(
                                1.5.dp,
                                if (ch.isNotEmpty()) LuxuryGold else GlassBorderPurple,
                                RoundedCornerShape(14.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(ch, color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = otpDigits,
                onValueChange = { if (it.length <= 6 && it.all { c -> c.isDigit() }) otpDigits = it },
                label = { Text("Edit 6-digit OTP", color = TextMuted) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = LuxuryGold,
                    unfocusedBorderColor = GlassBorderPurple,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(24.dp))
            GoldGradientButton(
                text = "Verify & Continue",
                onClick = onVerifySuccess,
                enabled = otpDigits.length == 6,
                modifier = Modifier.fillMaxWidth(),
                testTag = "verify_otp_button"
            )
            Spacer(Modifier.height(18.dp))
            TextButton(onClick = { if (countdown == 0) countdown = 30 }) {
                Text(
                    text = if (countdown > 0) "Resend OTP in 00:${countdown.toString().padStart(2, '0')}" else "Resend OTP Now",
                    color = LuxuryGold
                )
            }
            TextButton(onClick = onBack) {
                Text("Back to Login", color = TextSecondary)
            }
        }
    }
}

/** Screen 4A: Gender (Male/Female Side-by-Side Cards with Images 4 & 5) + 18+ Date of Birth Verification */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GenderDobSetupScreen(
    onSubmitSuccess: (gender: String, dobFormatted: String) -> Unit,
    onBack: () -> Unit
) {
    var selectedGender by remember { mutableStateOf("Male") }
    var showDatePicker by remember { mutableStateOf(false) }

    // Default to a valid 18+ birthday (14 Aug 1999)
    val defaultCal = remember {
        Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            set(1999, Calendar.AUGUST, 14, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
    }
    var selectedDobMillis by remember { mutableLongStateOf(defaultCal.timeInMillis) }

    val eighteenYearsAgoCal = remember {
        Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            add(Calendar.YEAR, -18)
        }
    }
    val maxAllowedMillis = eighteenYearsAgoCal.timeInMillis
    val maxYearAllowed = eighteenYearsAgoCal.get(Calendar.YEAR)

    val calculatedAge = remember(selectedDobMillis) {
        calculateAgeFromUtcMillis(selectedDobMillis)
    }
    val isAgeValid = calculatedAge >= 18

    val dobFormatted = remember(selectedDobMillis) {
        val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        sdf.format(Date(selectedDobMillis))
    }

    RoyalBackground(showPalaceGlow = true) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(modifier = Modifier.fillMaxWidth()) {
                IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Rounded.ChevronLeft, contentDescription = "Back", tint = TextPrimary, modifier = Modifier.size(30.dp))
                }
            }

            // 3rd image sticker logo at the very top
            Image(
                painter = painterResource(R.drawable.img_royal_vibe_sticker),
                contentDescription = "Royal Vibe Top Logo",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .height(136.dp)
                    .fillMaxWidth()
            )

            Spacer(Modifier.height(6.dp))
            Text(
                text = "Choose Your Identity",
                style = MaterialTheme.typography.headlineMedium.copy(color = LuxuryGold),
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Select Gender & Verify Date of Birth (18+ Only)",
                color = TextSecondary,
                fontSize = 13.sp,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(18.dp))

            // Side-by-side Male & Female Cards using 4th & 5th Images
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                GenderCharacterCard(
                    label = "Male",
                    subtitle = "Sky Rider",
                    imageRes = R.drawable.img_gender_male,
                    selected = selectedGender == "Male",
                    accentColor = Color(0xFF47B5FF),
                    onClick = { selectedGender = "Male" },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("gender_card_male")
                )
                GenderCharacterCard(
                    label = "Female",
                    subtitle = "Ice Queen",
                    imageRes = R.drawable.img_gender_female,
                    selected = selectedGender == "Female",
                    accentColor = NeonPink,
                    onClick = { selectedGender = "Female" },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("gender_card_female")
                )
            }

            Spacer(Modifier.height(20.dp))

            // 18+ Date of Birth Card
            GlassCard(
                goldBorder = isAgeValid,
                cornerRadius = 20.dp,
                onClick = { showDatePicker = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("dob_picker_card")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(if (isAgeValid) Color(0x33FFD36A) else Color(0x33FF2E63)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Cake,
                            contentDescription = "Date of Birth",
                            tint = if (isAgeValid) LuxuryGold else LiveCrimson
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Date of Birth (18+ Required)", color = TextSecondary, fontSize = 12.sp)
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = dobFormatted,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp
                        )
                    }
                    BadgeChip(
                        text = if (isAgeValid) "$calculatedAge Yrs ✓ 18+" else "Under 18",
                        brush = if (isAgeValid) {
                            Brush.horizontalGradient(listOf(EmeraldOnline, Color(0xFF17A572)))
                        } else {
                            Brush.horizontalGradient(listOf(LiveCrimson, DangerRed))
                        },
                        textColor = if (isAgeValid) PrimaryDark else Color.White
                    )
                }
            }

            if (!isAgeValid) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Only users aged 18 years or above can join Royal Vibe.",
                    color = LiveCrimson,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(Modifier.height(24.dp))

            GoldGradientButton(
                text = "Submit & Enter Home",
                leadingEmoji = "\uD83D\uDC51",
                enabled = isAgeValid,
                onClick = { onSubmitSuccess(selectedGender, dobFormatted) },
                modifier = Modifier.fillMaxWidth(),
                testTag = "gender_dob_submit_button"
            )
            Spacer(Modifier.height(16.dp))
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = selectedDobMillis,
            yearRange = 1940..maxYearAllowed,
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                    return utcTimeMillis <= maxAllowedMillis
                }

                override fun isSelectableYear(year: Int): Boolean {
                    return year <= maxYearAllowed
                }
            }
        )

        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { picked ->
                            selectedDobMillis = picked
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("Confirm", color = LuxuryGold, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            },
            colors = DatePickerDefaults.colors(
                containerColor = PrimaryDark
            )
        ) {
            DatePicker(
                state = datePickerState,
                title = {
                    Text(
                        text = "Select Date of Birth (18+ Only)",
                        color = LuxuryGold,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(start = 24.dp, top = 16.dp)
                    )
                },
                colors = DatePickerDefaults.colors(
                    containerColor = PrimaryDark,
                    titleContentColor = LuxuryGold,
                    headlineContentColor = TextPrimary,
                    weekdayContentColor = TextSecondary,
                    subheadContentColor = TextSecondary,
                    yearContentColor = TextPrimary,
                    currentYearContentColor = LuxuryGold,
                    selectedYearContentColor = PrimaryDark,
                    selectedYearContainerColor = LuxuryGold,
                    dayContentColor = TextPrimary,
                    disabledDayContentColor = Color(0x44FFFFFF),
                    selectedDayContentColor = PrimaryDark,
                    selectedDayContainerColor = LuxuryGold,
                    todayContentColor = LuxuryGold,
                    todayDateBorderColor = LuxuryGold
                )
            )
        }
    }
}

@Composable
private fun GenderCharacterCard(
    label: String,
    subtitle: String,
    imageRes: Int,
    selected: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val borderBrush = if (selected) {
        Brush.linearGradient(listOf(LuxuryGold, accentColor, LuxuryGold))
    } else {
        Brush.linearGradient(listOf(GlassBorderPurple, Color(0x33FFFFFF)))
    }
    Box(
        modifier = modifier
            .height(248.dp)
            .then(
                if (selected) Modifier.shadow(14.dp, RoundedCornerShape(22.dp), ambientColor = accentColor, spotColor = LuxuryGold)
                else Modifier
            )
            .clip(RoundedCornerShape(22.dp))
            .background(
                if (selected) {
                    Brush.verticalGradient(listOf(accentColor.copy(alpha = 0.25f), Color(0xE6140D30)))
                } else {
                    Brush.verticalGradient(listOf(GlassSurface, Color(0xCC0D091F)))
                }
            )
            .border(width = if (selected) 2.5.dp else 1.dp, brush = borderBrush, shape = RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0x55090817)),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(imageRes),
                    contentDescription = "$label Character",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(4.dp)
                )
                if (selected) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(6.dp)
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(GoldLinearBrush),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = "Selected",
                            tint = PrimaryDark,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = label,
                color = if (selected) LuxuryGold else TextPrimary,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 17.sp
            )
            Text(
                text = subtitle,
                color = accentColor,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

private fun calculateAgeFromUtcMillis(dobMillis: Long): Int {
    val dob = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
        timeInMillis = dobMillis
    }
    val today = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
    var age = today.get(Calendar.YEAR) - dob.get(Calendar.YEAR)
    if (today.get(Calendar.DAY_OF_YEAR) < dob.get(Calendar.DAY_OF_YEAR)) {
        age--
    }
    return age
}

/** Screen 4B: Full Registration (Optional Details) */
@Composable
fun RegistrationScreen(
    onRegister: (String, String, String, String?) -> Unit,
    onBackToLogin: () -> Unit
) {
    var username by remember { mutableStateOf("Darshan S") }
    var gender by remember { mutableStateOf("Male") }
    var dob by remember { mutableStateOf("14 Aug 1999") }
    var referral by remember { mutableStateOf("") }
    var selectedPhotoUri by remember { mutableStateOf<String?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) selectedPhotoUri = uri.toString()
    }

    RoyalBackground(showPalaceGlow = true) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(modifier = Modifier.fillMaxWidth()) {
                IconButton(onClick = onBackToLogin, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Rounded.ChevronLeft, contentDescription = "Back", tint = TextPrimary, modifier = Modifier.size(32.dp))
                }
            }
            Image(
                painter = painterResource(R.drawable.img_royal_vibe_sticker),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.height(110.dp)
            )
            Spacer(Modifier.height(8.dp))
            Text("Create Account", style = MaterialTheme.typography.headlineMedium.copy(color = TextPrimary))
            Text("Join the Royal Family \u2764\uFE0F", color = TextSecondary, fontSize = 14.sp)
            Spacer(Modifier.height(14.dp))

            Box(
                modifier = Modifier
                    .size(84.dp)
                    .clip(CircleShape)
                    .background(GlassSurface)
                    .border(2.dp, GoldBorderBrush, CircleShape)
                    .clickable {
                        photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                contentAlignment = Alignment.Center
            ) {
                if (selectedPhotoUri != null) {
                    AsyncImage(
                        model = selectedPhotoUri,
                        contentDescription = "Selected Profile Photo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(Icons.Rounded.AddAPhoto, contentDescription = "Pick Photo", tint = LuxuryGold, modifier = Modifier.size(30.dp))
                }
            }
            Spacer(Modifier.height(14.dp))

            OutlinedTextField(
                value = username,
                onValueChange = { username = it },
                leadingIcon = { Icon(Icons.Rounded.Person, null, tint = LuxuryGold) },
                label = { Text("Choose Username") },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = LuxuryGold,
                    unfocusedBorderColor = GlassBorderPurple,
                    focusedContainerColor = GlassSurface,
                    unfocusedContainerColor = GlassSurface,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                ),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = referral,
                onValueChange = { referral = it },
                leadingIcon = { Icon(Icons.Rounded.CardGiftcard, null, tint = NeonPink) },
                label = { Text("Referral Code (Optional)") },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = LuxuryGold,
                    unfocusedBorderColor = GlassBorderPurple,
                    focusedContainerColor = GlassSurface,
                    unfocusedContainerColor = GlassSurface,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(20.dp))
            GoldGradientButton(
                text = "Continue to Gender & DOB",
                onClick = { onRegister(username, gender, dob, selectedPhotoUri) },
                modifier = Modifier.fillMaxWidth(),
                testTag = "register_submit_button"
            )
            Spacer(Modifier.height(12.dp))
            TextButton(onClick = onBackToLogin) {
                Text("Have an account? ", color = TextSecondary)
                Text("Login", color = LuxuryGold, fontWeight = FontWeight.Bold)
            }
        }
    }
}
