package com.example.ui.components

import android.net.Uri
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.RoyalVibeSeedData
import com.example.model.GiftCelebration
import com.example.model.RoomCategoryBadge
import com.example.model.Routes
import com.example.ui.theme.*
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun RoyalBackground(
    modifier: Modifier = Modifier,
    showPalaceGlow: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    val infinite = rememberInfiniteTransition(label = "bg_3d_glow")
    val drift by infinite.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(tween(3400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "drift"
    )
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(RoyalBackdropBrush)
    ) {
        if (showPalaceGlow) {
            Image(
                painter = painterResource(R.drawable.img_royal_palace_bg),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alpha = 0.24f,
                modifier = Modifier.fillMaxSize()
            )
        }
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x557038DB), Color(0x22FFD36A), Color.Transparent),
                    center = Offset(size.width * 0.5f, size.height * 0.16f),
                    radius = size.width * 0.82f * drift
                ),
                center = Offset(size.width * 0.5f, size.height * 0.16f),
                radius = size.width * 0.82f * drift
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x36FF4FAD), Color(0x169C6BFF), Color.Transparent),
                    center = Offset(size.width * 0.85f, size.height * 0.78f),
                    radius = size.width * 0.68f * drift
                ),
                center = Offset(size.width * 0.85f, size.height * 0.78f),
                radius = size.width * 0.68f * drift
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x28FFD36A), Color.Transparent),
                    center = Offset(size.width * 0.15f, size.height * 0.52f),
                    radius = size.width * 0.45f
                ),
                center = Offset(size.width * 0.15f, size.height * 0.52f),
                radius = size.width * 0.45f
            )
        }
        content()
    }
}

@Composable
fun RoyalTopBar(
    title: String,
    onBack: (() -> Unit)? = null,
    rightIcon: ImageVector? = null,
    rightActionDescription: String = "Action",
    onRightClick: (() -> Unit)? = null,
    rightText: String? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onBack != null) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(46.dp)
                    .shadow(10.dp, CircleShape, ambientColor = LuxuryGold, spotColor = NeonPink)
                    .clip(CircleShape)
                    .background(
                        Brush.verticalGradient(listOf(Color(0xBB3E1B7E), Color(0xBB180B36)))
                    )
                    .border(1.2.dp, GoldBorderBrush, CircleShape)
                    .testTag("top_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = LuxuryGold
                )
            }
        } else {
            Spacer(Modifier.width(12.dp))
        }

        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge.copy(
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 10.dp)
        )

        if (rightText != null && onRightClick != null) {
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .shadow(10.dp, RoundedCornerShape(16.dp), ambientColor = LuxuryGold, spotColor = NeonPink)
                    .clip(RoundedCornerShape(16.dp))
                    .background(PurpleNeonBrush)
                    .border(1.dp, GoldBorderBrush, RoundedCornerShape(16.dp))
                    .clickable(onClick = onRightClick)
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = rightText,
                    color = LuxuryGold,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        } else if (rightIcon != null && onRightClick != null) {
            IconButton(
                onClick = onRightClick,
                modifier = Modifier
                    .size(46.dp)
                    .shadow(10.dp, CircleShape, ambientColor = LuxuryGold, spotColor = NeonPink)
                    .clip(CircleShape)
                    .background(
                        Brush.verticalGradient(listOf(Color(0xBB3E1B7E), Color(0xBB180B36)))
                    )
                    .border(1.2.dp, GoldBorderBrush, CircleShape)
            ) {
                Icon(
                    imageVector = rightIcon,
                    contentDescription = rightActionDescription,
                    tint = LuxuryGold
                )
            }
        } else {
            Spacer(Modifier.size(46.dp))
        }
    }
}

/** Draws a true multi-layer outer neon bloom halo behind any 3D button or card */
fun Modifier.royalNeonGlow(
    glowColor: Color = NeonPink,
    secondaryColor: Color = RoyalPurple,
    cornerRadius: Dp = 28.dp,
    intensity: Float = 1f
): Modifier = this.drawBehind {
    val cr = cornerRadius.toPx()
    val layers = listOf(
        1.5.dp.toPx() to (0.48f * intensity),
        4.dp.toPx() to (0.30f * intensity),
        7.dp.toPx() to (0.17f * intensity),
        11.dp.toPx() to (0.08f * intensity)
    )
    layers.forEach { (spread, alpha) ->
        drawRoundRect(
            brush = Brush.horizontalGradient(
                listOf(glowColor.copy(alpha = alpha), secondaryColor.copy(alpha = alpha), glowColor.copy(alpha = alpha))
            ),
            topLeft = Offset(-spread, -spread),
            size = Size(size.width + spread * 2f, size.height + spread * 2f),
            cornerRadius = CornerRadius(cr + spread, cr + spread)
        )
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    goldBorder: Boolean = false,
    cornerRadius: Dp = 20.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val borderBrush = if (goldBorder) {
        Brush.linearGradient(listOf(Color(0xFFFFF2B2), LuxuryGold, Color(0xFFB37412)))
    } else {
        Brush.linearGradient(listOf(Color(0xCCBA9CFF), GlassBorderPurple, Color(0x88FF4FAD)))
    }
    Box(
        modifier = modifier
            .royalNeonGlow(
                glowColor = if (goldBorder) LuxuryGold else RoyalPurple,
                secondaryColor = NeonPink,
                cornerRadius = cornerRadius,
                intensity = if (goldBorder) 0.85f else 0.62f
            )
            .clip(shape)
            .background(
                if (goldBorder) Color(0xFF472508) else Color(0xFF140933)
            )
            .padding(bottom = 3.dp)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = shape,
            color = Color.Transparent,
            border = BorderStroke(if (goldBorder) 1.5.dp else 1.2.dp, borderBrush),
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color(0xD933196D),
                                GlassSurface,
                                Color(0xF00F0828)
                            )
                        )
                    ),
                content = content
            )
        }
    }
}

@Composable
fun GoldGradientButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingEmoji: String? = null,
    enabled: Boolean = true,
    testTag: String = "gold_button"
) {
    val shape = RoundedCornerShape(28.dp)
    val glowAnim = rememberInfiniteTransition(label = "gold_btn_3d")
    val pulse by glowAnim.animateFloat(
        initialValue = 0.82f,
        targetValue = 1.18f,
        animationSpec = infiniteRepeatable(tween(1150, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "gold_aura"
    )
    Box(
        modifier = modifier
            .heightIn(min = 54.dp)
            .then(
                if (enabled) Modifier.royalNeonGlow(
                    glowColor = LuxuryGold,
                    secondaryColor = Color(0xFFFF8800),
                    cornerRadius = 28.dp,
                    intensity = pulse
                ) else Modifier
            )
            .clip(shape)
            .background(
                if (enabled) Brush.verticalGradient(listOf(Color(0xFFA66300), Color(0xFF5E3400)))
                else Brush.verticalGradient(listOf(Color(0xFF39324D), Color(0xFF282238)))
            )
            .padding(bottom = 5.dp)
            .clickable(enabled = enabled, onClick = onClick)
            .testTag(testTag)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 49.dp)
                .clip(shape)
                .background(
                    brush = if (enabled) Brush.verticalGradient(
                        listOf(Color(0xFFFFF7C2), Color(0xFFFFD36A), Color(0xFFE59500))
                    ) else Brush.horizontalGradient(
                        listOf(Color(0xFF4B4263), Color(0xFF39324D))
                    )
                )
                .border(1.6.dp, Color(0xEEFFFBE0), shape)
        ) {
            if (enabled) {
                // Glossy top-half 3D highlight sheen
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(22.dp)
                        .background(
                            Brush.verticalGradient(listOf(Color(0x66FFFFFF), Color.Transparent))
                        )
                )
            }
            Row(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (leadingEmoji != null) {
                    Text(text = leadingEmoji, fontSize = 16.sp)
                    Spacer(Modifier.width(8.dp))
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = if (enabled) PrimaryDark else TextMuted,
                        fontWeight = FontWeight.ExtraBold
                    )
                )
            }
        }
    }
}

@Composable
fun PurpleNeonButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    testTag: String = "purple_button"
) {
    val shape = RoundedCornerShape(28.dp)
    val glowAnim = rememberInfiniteTransition(label = "purple_btn_3d")
    val pulse by glowAnim.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.22f,
        animationSpec = infiniteRepeatable(tween(1200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "purple_aura"
    )
    Box(
        modifier = modifier
            .heightIn(min = 54.dp)
            .royalNeonGlow(
                glowColor = NeonPink,
                secondaryColor = Color(0xFF8C3BF7),
                cornerRadius = 28.dp,
                intensity = pulse
            )
            .clip(shape)
            .background(Brush.verticalGradient(listOf(Color(0xFF4F13A8), Color(0xFF230552))))
            .padding(bottom = 5.dp)
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 49.dp)
                .clip(shape)
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFFD685FF), Color(0xFF9337FF), Color(0xFFD81B8C))
                    )
                )
                .border(1.5.dp, Color(0xDDFFE0F4), shape)
        ) {
            // Glossy 3D top specular reflection
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(22.dp)
                    .background(
                        Brush.verticalGradient(listOf(Color(0x55FFFFFF), Color.Transparent))
                    )
            )
            Row(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (icon != null) {
                    Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold
                    )
                )
            }
        }
    }
}

/** Compact 3D Beveled + Glowing Neon Pill Button for secondary & card actions */
@Composable
fun Royal3DPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    goldStyle: Boolean = false,
    icon: ImageVector? = null,
    fontSizeSp: Int = 11,
    testTag: String? = null
) {
    val shape = RoundedCornerShape(18.dp)
    val glowAnim = rememberInfiniteTransition(label = "pill_3d_$text")
    val pulse by glowAnim.animateFloat(
        initialValue = 0.78f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(tween(1300, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pill_pulse"
    )
    Box(
        modifier = modifier
            .royalNeonGlow(
                glowColor = if (goldStyle) LuxuryGold else NeonPink,
                secondaryColor = if (goldStyle) Color(0xFFFF9800) else RoyalPurple,
                cornerRadius = 18.dp,
                intensity = pulse
            )
            .clip(shape)
            .background(if (goldStyle) Color(0xFF7A4500) else Color(0xFF2D096B))
            .padding(bottom = 3.dp)
            .clickable(onClick = onClick)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
    ) {
        Box(
            modifier = Modifier
                .clip(shape)
                .background(
                    if (goldStyle) Brush.verticalGradient(
                        listOf(Color(0xFFFFF5B8), Color(0xFFFFD36A), Color(0xFFE09200))
                    ) else Brush.verticalGradient(
                        listOf(Color(0xFFC978FF), Color(0xFF8C3BF7), Color(0xFFD81B8C))
                    )
                )
                .border(1.2.dp, Color(0xCCFFF8DC), shape)
                .padding(horizontal = 12.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (goldStyle) PrimaryDark else Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                }
                Text(
                    text = text,
                    color = if (goldStyle) PrimaryDark else Color.White,
                    fontSize = fontSizeSp.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun RoyalAvatar(
    @DrawableRes avatarRes: Int,
    customPhotoUri: String? = null,
    size: Dp = 64.dp,
    frameColor: Color = LuxuryGold,
    isSpeaking: Boolean = false,
    hasRoyalWreath: Boolean = false,
    vipLabel: String? = null,
    contentDescription: String = "User avatar"
) {
    val infiniteTransition = rememberInfiniteTransition(label = "speaking_pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(850, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.size(if (hasRoyalWreath) size + 22.dp else size + 8.dp)
    ) {
        if (isSpeaking || hasRoyalWreath) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val radius = (this.size.minDimension / 2f) * (if (isSpeaking) pulseScale else 1f)
                drawCircle(
                    brush = Brush.sweepGradient(
                        listOf(frameColor, NeonPink, LuxuryGold, frameColor)
                    ),
                    radius = radius - 3.dp.toPx(),
                    style = Stroke(width = if (hasRoyalWreath) 4.dp.toPx() else 2.5.dp.toPx())
                )
                if (hasRoyalWreath) {
                    for (i in -3..3) {
                        val angle = Math.toRadians((90 + i * 22).toDouble())
                        val x = center.x + (radius - 2.dp.toPx()) * cos(angle).toFloat()
                        val y = center.y + (radius - 2.dp.toPx()) * sin(angle).toFloat()
                        drawCircle(LuxuryGold, radius = 3.dp.toPx(), center = Offset(x, y))
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .border(2.dp, frameColor, CircleShape)
                .background(SecondaryPurple)
        ) {
            if (!customPhotoUri.isNullOrBlank()) {
                AsyncImage(
                    model = Uri.parse(customPhotoUri),
                    contentDescription = contentDescription,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Image(
                    painter = painterResource(avatarRes),
                    contentDescription = contentDescription,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        if (vipLabel != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .background(GoldLinearBrush, RoundedCornerShape(10.dp))
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text(
                    text = vipLabel,
                    color = PrimaryDark,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}

@Composable
fun BadgeChip(
    text: String,
    brush: Brush = PurpleNeonBrush,
    textColor: Color = Color.White
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(brush)
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(
            text = text,
            color = textColor,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun RoyalBottomBar(
    currentRoute: String,
    unreadMessages: Int,
    onNavigate: (String) -> Unit,
    onCenterCrownClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0x00090817), Color(0xF5120D29), Color(0xFF090817))
                )
            )
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(68.dp)
                .background(Color(0xEB150E30))
                .border(BorderStroke(0.8.dp, Color(0x44FFD36A)))
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            BottomNavItem(
                label = "Home",
                icon = if (currentRoute == Routes.HOME) Icons.Rounded.Home else Icons.Outlined.Home,
                selected = currentRoute == Routes.HOME,
                onClick = { onNavigate(Routes.HOME) }
            )
            BottomNavItem(
                label = "Discover",
                icon = if (currentRoute == Routes.DISCOVER) Icons.Rounded.Explore else Icons.Outlined.Explore,
                selected = currentRoute == Routes.DISCOVER,
                onClick = { onNavigate(Routes.DISCOVER) }
            )
            Spacer(Modifier.width(64.dp))
            BottomNavItem(
                label = "Voice Room",
                icon = if (currentRoute == Routes.VOICE_HUB) Icons.Rounded.Mic else Icons.Outlined.MicNone,
                selected = currentRoute == Routes.VOICE_HUB,
                onClick = { onNavigate(Routes.VOICE_HUB) }
            )
            BottomNavItem(
                label = "Profile",
                icon = if (currentRoute == Routes.PROFILE) Icons.Rounded.Person else Icons.Outlined.PersonOutline,
                selected = currentRoute == Routes.PROFILE,
                onClick = { onNavigate(Routes.PROFILE) }
            )
        }

        // Floating glowing 3D Gift Center action (replaces mic icon per 4th reference mockup)
        val centerSelected = currentRoute == Routes.GIFT_CENTER
        val centerTransition = rememberInfiniteTransition(label = "center_gift_glow")
        val centerPulse by centerTransition.animateFloat(
            initialValue = 0.94f,
            targetValue = 1.08f,
            animationSpec = infiniteRepeatable(tween(1100, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "center_pulse"
        )
        val centerTilt by centerTransition.animateFloat(
            initialValue = -8f,
            targetValue = 8f,
            animationSpec = infiniteRepeatable(tween(1700, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "center_tilt"
        )
        val centerSpin by centerTransition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(tween(6500, easing = LinearEasing)),
            label = "center_spin"
        )

        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = (-22).dp)
                .size(72.dp)
                .clickable(onClick = onCenterCrownClick)
                .testTag("bottom_center_crown"),
            contentAlignment = Alignment.Center
        ) {
            // Rotating golden-neon halo rays behind center gift icon
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(
                            if (centerSelected) Color(0xCCFFD36A) else Color(0xAAFF4FAD),
                            Color(0x557038DB),
                            Color.Transparent
                        )
                    ),
                    radius = size.minDimension * 0.54f * centerPulse
                )
                rotate(centerSpin) {
                    drawCircle(
                        brush = Brush.sweepGradient(
                            listOf(LuxuryGold, Color.Transparent, NeonPink, Color.Transparent, LuxuryGold)
                        ),
                        radius = size.minDimension * 0.44f,
                        style = Stroke(width = 2.5.dp.toPx())
                    )
                }
            }

            Box(
                modifier = Modifier
                    .size(58.dp)
                    .shadow(16.dp, CircleShape, ambientColor = LuxuryGold, spotColor = NeonPink)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(Color(0xFF9C42F5), Color(0xFF33146D), Color(0xFF140A2E))
                        )
                    )
                    .border(
                        width = if (centerSelected) 2.5.dp else 1.8.dp,
                        brush = GoldBorderBrush,
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                val density = LocalDensity.current.density
                Image(
                    painter = painterResource(R.drawable.gift_12_special_gift),
                    contentDescription = "Gift Center",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(44.dp)
                        .graphicsLayer {
                            rotationY = centerTilt
                            scaleX = centerPulse
                            scaleY = centerPulse
                            cameraDistance = 12f * density
                        }
                )
            }
        }
    }
}

@Composable
private fun BottomNavItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    badgeCount: Int = 0,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(14.dp))
            .then(
                if (selected) Modifier.background(
                    Brush.radialGradient(listOf(Color(0x66FF4FAD), Color(0x447038DB)))
                ) else Modifier
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) LuxuryGold else TextMuted,
                modifier = Modifier.size(24.dp)
            )
            if (badgeCount > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 6.dp, y = (-4).dp)
                        .background(LiveCrimson, CircleShape)
                        .padding(horizontal = 5.dp, vertical = 1.dp)
                ) {
                    Text(
                        text = if (badgeCount > 99) "99+" else badgeCount.toString(),
                        color = Color.White,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            fontSize = 10.sp,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) LuxuryGold else TextMuted
        )
    }
}

/** Reusable 3D Animated + Glowing Sticker Composable */
@Composable
fun AnimatedGlowingSticker(
    @DrawableRes resId: Int,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    size: Dp = 64.dp,
    glowColor: Color = LuxuryGold,
    secondaryGlow: Color = NeonPink,
    tiltAmplitude: Float = 11f,
    floatAmplitudeDp: Float = 4f
) {
    val infinite = rememberInfiniteTransition(label = "sticker_3d_$resId")
    val rotY by infinite.animateFloat(
        initialValue = -tiltAmplitude,
        targetValue = tiltAmplitude,
        animationSpec = infiniteRepeatable(tween(2200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "rotY"
    )
    val rotX by infinite.animateFloat(
        initialValue = -tiltAmplitude * 0.45f,
        targetValue = tiltAmplitude * 0.45f,
        animationSpec = infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "rotX"
    )
    val bobDp by infinite.animateFloat(
        initialValue = -floatAmplitudeDp,
        targetValue = floatAmplitudeDp,
        animationSpec = infiniteRepeatable(tween(1450, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "bob"
    )
    val auraPulse by infinite.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(tween(1200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "aura"
    )
    val density = LocalDensity.current.density

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(
                        glowColor.copy(alpha = 0.55f),
                        secondaryGlow.copy(alpha = 0.25f),
                        Color.Transparent
                    )
                ),
                radius = (this.size.minDimension * 0.56f) * auraPulse
            )
        }
        Image(
            painter = painterResource(resId),
            contentDescription = contentDescription,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .size(size * 0.9f)
                .graphicsLayer {
                    rotationY = rotY
                    rotationX = rotX
                    translationY = bobDp * density
                    cameraDistance = 14f * density
                }
        )
    }
}

/** Animated Gift Box Surprise Sticker for Daily Rewards */
@Composable
fun AnimatedGiftBoxSurprise(modifier: Modifier = Modifier) {
    val infinite = rememberInfiniteTransition(label = "gift_surprise")
    val bounce by infinite.animateFloat(
        initialValue = 0f,
        targetValue = -6f,
        animationSpec = infiniteRepeatable(tween(650, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "bounce"
    )
    val lidLift by infinite.animateFloat(
        initialValue = 0f,
        targetValue = -9f,
        animationSpec = infiniteRepeatable(tween(750, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "lid"
    )
    val sparkleAlpha by infinite.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(550), RepeatMode.Reverse),
        label = "sparkle"
    )

    Box(
        modifier = modifier.size(58.dp),
        contentAlignment = Alignment.Center
    ) {
        // Golden burst aura behind gift box
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0x99FFD36A), Color(0x44FF4FAD), Color.Transparent)
                ),
                radius = size.minDimension * 0.5f
            )
        }
        // Floating surprise sparkles & hearts
        Text(
            text = "\u2728",
            fontSize = 14.sp,
            modifier = Modifier
                .align(Alignment.TopStart)
                .offset(x = 4.dp, y = (2 + lidLift * 0.5f).dp)
        )
        Text(
            text = "\uD83D\uDC9C",
            fontSize = 12.sp,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = (-4).dp, y = (1 + lidLift * 0.6f).dp)
        )
        // Gift Box Body + Animated Lid
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.offset(y = bounce.dp)
        ) {
            // Bow + Lid
            Box(
                modifier = Modifier
                    .offset(y = (lidLift * 0.45f).dp)
                    .width(42.dp)
                    .height(14.dp)
                    .clip(RoundedCornerShape(5.dp))
                    .background(GoldLinearBrush)
                    .border(1.dp, Color(0xFFFFF4CC), RoundedCornerShape(5.dp)),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .width(10.dp)
                        .fillMaxHeight()
                        .background(NeonPink)
                )
            }
            Spacer(Modifier.height(1.dp))
            // Box Base
            Box(
                modifier = Modifier
                    .width(36.dp)
                    .height(26.dp)
                    .clip(RoundedCornerShape(bottomStart = 7.dp, bottomEnd = 7.dp))
                    .background(
                        Brush.verticalGradient(listOf(Color(0xFF9C42F5), Color(0xFF561BB8)))
                    )
                    .border(1.dp, LuxuryGold, RoundedCornerShape(bottomStart = 7.dp, bottomEnd = 7.dp)),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .width(8.dp)
                        .fillMaxHeight()
                        .background(GoldLinearBrush)
                )
            }
        }
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = (lidLift * 0.5f).dp)
        ) {
            Text(
                text = "\u2B50",
                fontSize = (11 + sparkleAlpha * 2).sp
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AvatarPickerBottomSheet(
    currentAvatarRes: Int,
    currentPhotoUri: String?,
    onSelectPreset: (com.example.model.PresetAvatar) -> Unit,
    onPickFromGallery: () -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = PrimaryDark,
        contentColor = TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Choose Profile Avatar",
                        style = MaterialTheme.typography.titleLarge.copy(color = LuxuryGold)
                    )
                    Text(
                        text = "Pick from Gallery or choose from 15 Royal Avatars",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = TextSecondary)
                }
            }

            PurpleNeonButton(
                text = "Choose Photo from Gallery",
                icon = Icons.Rounded.PhotoLibrary,
                onClick = {
                    onPickFromGallery()
                    onDismiss()
                },
                modifier = Modifier.fillMaxWidth(),
                testTag = "avatar_gallery_button"
            )

            androidx.compose.foundation.lazy.grid.LazyVerticalGrid(
                columns = androidx.compose.foundation.lazy.grid.GridCells.Fixed(3),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(340.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(com.example.data.RoyalVibeSeedData.presetAvatars.size) { index ->
                    val avatar = com.example.data.RoyalVibeSeedData.presetAvatars[index]
                    val isSelected = currentPhotoUri == null && currentAvatarRes == avatar.resId
                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (isSelected) Color(0x557038DB) else GlassSurface)
                            .border(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) LuxuryGold else GlassBorderPurple,
                                shape = RoundedCornerShape(16.dp)
                            )
                            .clickable {
                                onSelectPreset(avatar)
                                onDismiss()
                            }
                            .padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Image(
                            painter = painterResource(avatar.resId),
                            contentDescription = avatar.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(72.dp)
                                .clip(RoundedCornerShape(14.dp))
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = avatar.title,
                            color = if (isSelected) LuxuryGold else TextPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
fun GiftCelebrationOverlay(
    celebration: GiftCelebration?,
    onDismiss: () -> Unit
) {
    AnimatedVisibility(
        visible = celebration != null,
        enter = fadeIn() + scaleIn(initialScale = 0.8f),
        exit = fadeOut() + scaleOut(targetScale = 0.9f)
    ) {
        if (celebration != null) {
            val infinite = rememberInfiniteTransition(label = "gift_sparkle")
            val scale by infinite.animateFloat(
                initialValue = 0.92f,
                targetValue = 1.1f,
                animationSpec = infiniteRepeatable(tween(600), RepeatMode.Reverse),
                label = "gift_scale"
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xAA070414))
                    .clickable(onClick = onDismiss),
                contentAlignment = Alignment.Center
            ) {
                GlassCard(
                    goldBorder = true,
                    cornerRadius = 28.dp,
                    modifier = Modifier
                        .padding(24.dp)
                        .fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        BadgeChip(
                            text = if (celebration.gift.isLegendary) "LEGENDARY 3D EFFECT" else "ROYAL GIFT SENT",
                            brush = if (celebration.gift.isLegendary) GoldLinearBrush else PurpleNeonBrush,
                            textColor = if (celebration.gift.isLegendary) PrimaryDark else Color.White
                        )
                        Spacer(Modifier.height(16.dp))
                        AnimatedGlowingSticker(
                            resId = celebration.gift.imageRes,
                            contentDescription = celebration.gift.name,
                            size = 132.dp,
                            glowColor = Color(celebration.gift.accentHex),
                            secondaryGlow = LuxuryGold,
                            tiltAmplitude = 18f,
                            floatAmplitudeDp = 6f,
                            modifier = Modifier.graphicsLayer {
                                scaleX = scale
                                scaleY = scale
                            }
                        )
                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = "${celebration.gift.name} x${celebration.quantity}",
                            style = MaterialTheme.typography.displaySmall.copy(color = LuxuryGold)
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "${celebration.senderName} \u279C ${celebration.receiverName}",
                            style = MaterialTheme.typography.titleMedium.copy(color = TextPrimary)
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Value: ${celebration.gift.price * celebration.quantity} Coins \u2728",
                            color = NeonPink,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Spacer(Modifier.height(12.dp))
                        Text("Tap anywhere to continue", color = TextMuted, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

/** Shared Pinned 'All Rooms' Box + Horizontally Scrollable Category Boxes (Image 9 + Music..Trending) */
@Composable
fun RoomCategoryBoxStrip(
    selectedCategory: String,
    onSelectCategory: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0x88140C30))
            .border(1.dp, Color(0x44FFD36A), RoundedCornerShape(18.dp))
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left pinned compact box (9th image: All Rooms)
        CategoryStickerBox(
            badge = RoyalVibeSeedData.allRoomsCategoryBadge,
            selected = selectedCategory.equals("All", ignoreCase = true),
            onClick = { onSelectCategory("All") }
        )

        // Glowing separator between pinned All Rooms box and scrollable category boxes
        Box(
            modifier = Modifier
                .padding(horizontal = 7.dp)
                .width(1.5.dp)
                .height(48.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, LuxuryGold, Color.Transparent)
                    )
                )
        )

        // Right horizontally scrollable small category boxes
        LazyRow(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            items(RoyalVibeSeedData.scrollableRoomCategoryBadges, key = { it.id }) { badge ->
                CategoryStickerBox(
                    badge = badge,
                    selected = selectedCategory.equals(badge.filterKey, ignoreCase = true),
                    onClick = { onSelectCategory(badge.filterKey) }
                )
            }
        }
    }
}

@Composable
private fun CategoryStickerBox(
    badge: RoomCategoryBadge,
    selected: Boolean,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(13.dp)
    Box(
        modifier = Modifier
            .width(56.dp)
            .height(68.dp)
            .then(
                if (selected) Modifier.shadow(10.dp, shape, ambientColor = LuxuryGold, spotColor = NeonPink)
                else Modifier
            )
            .clip(shape)
            .background(if (selected) Color(0xFF3A1A78) else Color(0xFF1A0E38))
            .border(
                width = if (selected) 2.dp else 1.dp,
                brush = if (selected) GoldBorderBrush else Brush.linearGradient(
                    listOf(Color(0x669C6BFF), Color(0x44FF4FAD))
                ),
                shape = shape
            )
            .clickable(onClick = onClick)
            .testTag("category_box_${badge.filterKey.lowercase()}")
    ) {
        Image(
            painter = painterResource(badge.imageRes),
            contentDescription = badge.label,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        if (selected) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(3.dp)
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(LuxuryGold)
                    .border(1.dp, PrimaryDark, CircleShape)
            )
        }
    }
}

enum class RoyalFrameRole {
    USER,
    VIP,
    COHOST,
    ADMIN
}

/** 3D Animated Role Frame wrapping User, VIP, Co-Host, or Admin circular avatar */
@Composable
fun RoyalFramedAvatar(
    @DrawableRes avatarRes: Int,
    role: RoyalFrameRole,
    modifier: Modifier = Modifier,
    frameSize: Dp = 74.dp,
    isSpeaking: Boolean = false,
    contentDescription: String = "Member Avatar"
) {
    val infinite = rememberInfiniteTransition(label = "role_frame_${role.name}")
    val pulse by infinite.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(tween(950, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pulse"
    )
    val tiltY by infinite.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(tween(2600, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "tilt"
    )
    val density = LocalDensity.current.density

    val (frameRes, boxWidth, boxHeight, avatarSize, biasY, glowColor) = when (role) {
        RoyalFrameRole.ADMIN -> RoleFrameSpec(
            frameRes = R.drawable.frame_admin,
            boxWidth = frameSize,
            boxHeight = frameSize * 1.04f,
            avatarSize = frameSize * 0.51f,
            biasY = -0.15f,
            glowColor = LuxuryGold
        )
        RoyalFrameRole.COHOST -> RoleFrameSpec(
            frameRes = R.drawable.frame_cohost,
            boxWidth = frameSize * 1.38f,
            boxHeight = frameSize * 0.82f,
            avatarSize = frameSize * 0.43f,
            biasY = -0.13f,
            glowColor = NeonPink
        )
        RoyalFrameRole.VIP -> RoleFrameSpec(
            frameRes = R.drawable.frame_vip,
            boxWidth = frameSize,
            boxHeight = frameSize,
            avatarSize = frameSize * 0.54f,
            biasY = -0.05f,
            glowColor = LuxuryGold
        )
        RoyalFrameRole.USER -> RoleFrameSpec(
            frameRes = R.drawable.frame_user,
            boxWidth = frameSize,
            boxHeight = frameSize * 1.04f,
            avatarSize = frameSize * 0.53f,
            biasY = -0.14f,
            glowColor = RoyalPurple
        )
    }

    Box(
        modifier = modifier
            .size(width = boxWidth, height = boxHeight)
            .graphicsLayer {
                if (role == RoyalFrameRole.ADMIN || role == RoyalFrameRole.VIP) {
                    rotationY = tiltY
                    cameraDistance = 16f * density
                }
            },
        contentAlignment = Alignment.Center
    ) {
        // Ambient 3D glow behind frame
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(
                        glowColor.copy(alpha = if (isSpeaking) 0.58f else 0.34f),
                        NeonPink.copy(alpha = 0.16f),
                        Color.Transparent
                    )
                ),
                radius = (this.size.minDimension * 0.54f) * (if (isSpeaking) pulse else 1f)
            )
        }

        // Circular user photo centered inside the transparent ring hole
        Image(
            painter = painterResource(avatarRes),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .align(androidx.compose.ui.BiasAlignment(0f, biasY))
                .size(avatarSize)
                .clip(CircleShape)
        )

        // Overlay uploaded decorative Role Frame PNG
        Image(
            painter = painterResource(frameRes),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize()
        )
    }
}

private data class RoleFrameSpec(
    @DrawableRes val frameRes: Int,
    val boxWidth: Dp,
    val boxHeight: Dp,
    val avatarSize: Dp,
    val biasY: Float,
    val glowColor: Color
)

/** 3D Animated Podium Rank Frame (1st, 2nd, 3rd Rank frames from uploaded assets) */
@Composable
fun RoyalRankBadgeAvatar(
    rank: Int,
    @DrawableRes avatarRes: Int,
    customPhotoUri: String? = null,
    frameWidth: Dp = 128.dp,
    modifier: Modifier = Modifier,
    contentDescription: String = "Rank Avatar"
) {
    val frameHeight = frameWidth * 0.57f
    val (frameRes, avatarSize, biasX, biasY, glowColor) = when (rank) {
        1 -> TripleRankSpec(
            frameRes = R.drawable.rank_frame_1st,
            avatarSize = frameHeight * 0.49f,
            biasX = 0f,
            biasY = -0.20f,
            glowColor = LuxuryGold
        )
        2 -> TripleRankSpec(
            frameRes = R.drawable.rank_frame_2nd,
            avatarSize = frameHeight * 0.48f,
            biasX = 0.08f,
            biasY = -0.20f,
            glowColor = Color(0xFFCEB8FF)
        )
        else -> TripleRankSpec(
            frameRes = R.drawable.rank_frame_3rd,
            avatarSize = frameHeight * 0.48f,
            biasX = 0.05f,
            biasY = -0.20f,
            glowColor = Color(0xFFFFB74D)
        )
    }

    val infinite = rememberInfiniteTransition(label = "rank_podium_$rank")
    val pulse by infinite.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(tween(1150, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pulse"
    )
    val tiltY by infinite.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(tween(2400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "tilt"
    )
    val density = LocalDensity.current.density

    Box(
        modifier = modifier
            .size(width = frameWidth, height = frameHeight)
            .graphicsLayer {
                rotationY = tiltY
                scaleX = if (rank == 1) pulse else 1f
                scaleY = if (rank == 1) pulse else 1f
                cameraDistance = 16f * density
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(glowColor.copy(alpha = 0.52f), NeonPink.copy(alpha = 0.20f), Color.Transparent)
                ),
                radius = size.maxDimension * 0.48f
            )
        }

        val avatarMod = Modifier
            .align(androidx.compose.ui.BiasAlignment(biasX, biasY))
            .size(avatarSize)
            .clip(CircleShape)
        if (!customPhotoUri.isNullOrBlank()) {
            AsyncImage(
                model = Uri.parse(customPhotoUri),
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = avatarMod
            )
        } else {
            Image(
                painter = painterResource(avatarRes),
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = avatarMod
            )
        }

        Image(
            painter = painterResource(frameRes),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize()
        )
    }
}

private data class TripleRankSpec(
    @DrawableRes val frameRes: Int,
    val avatarSize: Dp,
    val biasX: Float,
    val biasY: Float,
    val glowColor: Color
)

/** 3D Animated Ornate Royal Vibe Profile Frame wrapping User Avatar / Gallery Photo */
@Composable
fun RoyalProfileFrameAvatar(
    @DrawableRes avatarRes: Int,
    customPhotoUri: String? = null,
    frameWidth: Dp = 150.dp,
    modifier: Modifier = Modifier,
    contentDescription: String = "Profile Avatar"
) {
    val frameHeight = frameWidth * (560f / 528f)
    val avatarSize = frameHeight * (244f / 560f)

    val infinite = rememberInfiniteTransition(label = "profile_frame_3d")
    val pulse by infinite.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(tween(1300, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pulse"
    )
    val tiltY by infinite.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(tween(2600, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "tilt"
    )
    val density = LocalDensity.current.density

    Box(
        modifier = modifier
            .size(width = frameWidth, height = frameHeight)
            .graphicsLayer {
                rotationY = tiltY
                cameraDistance = 18f * density
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0x99FFD36A), Color(0x55FF4FAD), Color.Transparent)
                ),
                radius = (size.maxDimension * 0.50f) * pulse
            )
        }

        val avatarMod = Modifier
            .align(androidx.compose.ui.BiasAlignment(0f, -0.272f))
            .size(avatarSize)
            .clip(CircleShape)
        if (!customPhotoUri.isNullOrBlank()) {
            AsyncImage(
                model = Uri.parse(customPhotoUri),
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = avatarMod
            )
        } else {
            Image(
                painter = painterResource(avatarRes),
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = avatarMod
            )
        }

        Image(
            painter = painterResource(R.drawable.frame_profile_royal),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize()
        )
    }
}



