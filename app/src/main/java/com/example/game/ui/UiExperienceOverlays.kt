package com.example.game.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.model.FpsTarget
import com.example.game.model.GamePhase
import com.example.game.model.HudSnapshot
import com.example.game.model.UiExperienceMode
import com.example.ui.theme.LobbyBgDeep
import com.example.ui.theme.LobbyBorderCrisp
import com.example.ui.theme.LobbySurface
import com.example.ui.theme.LobbySurfaceCard
import com.example.ui.theme.LobbySurfaceHigh
import com.example.ui.theme.NesCyanDash
import com.example.ui.theme.NesGold
import com.example.ui.theme.NesMarioRed
import com.example.ui.theme.NesPipeGreen
import com.example.ui.theme.NesTextMuted
import com.example.ui.theme.NesTextWhite
import com.example.ui.theme.PixelFontFamily

@Composable
fun FirstLaunchUiModeOverlay(
    isLandscape: Boolean,
    initialSelection: UiExperienceMode = UiExperienceMode.MODERN_FULLSCREEN,
    onConfirm: (UiExperienceMode) -> Unit
) {
    var selected by remember { mutableStateOf(initialSelection) }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(LobbyBgDeep)
        ) {
            Image(
                painter = painterResource(id = R.drawable.dark_kingdom_lobby_bg_1798086371799),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xD8050912),
                                Color(0xB8070B12),
                                Color(0xE8070B12)
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .windowInsetsPadding(WindowInsets.displayCutout)
                    .padding(horizontal = if (isLandscape) 24.dp else 18.dp, vertical = if (isLandscape) 12.dp else 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = if (isLandscape) 660.dp else 430.dp)
                        .shadow(18.dp, RoundedCornerShape(24.dp), ambientColor = NesCyanDash.copy(alpha = 0.25f))
                        .clip(RoundedCornerShape(24.dp))
                        .background(Brush.verticalGradient(listOf(LobbySurfaceCard.copy(alpha = 0.96f), LobbyBgDeep.copy(alpha = 0.98f))))
                        .border(
                            1.5.dp,
                            Brush.linearGradient(listOf(NesCyanDash.copy(alpha = 0.65f), LobbyBorderCrisp, NesGold.copy(alpha = 0.55f))),
                            RoundedCornerShape(24.dp)
                        )
                        .padding(horizontal = if (isLandscape) 18.dp else 16.dp, vertical = if (isLandscape) 14.dp else 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(if (isLandscape) 10.dp else 14.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = stringResource(R.string.onboarding_ui_title),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = NesTextWhite,
                            fontSize = if (isLandscape) 17.sp else 18.sp,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = stringResource(R.string.onboarding_ui_subtitle),
                            style = MaterialTheme.typography.labelSmall,
                            color = NesTextMuted,
                            fontSize = 11.sp,
                            textAlign = TextAlign.Center
                        )
                    }

                    if (isLandscape) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OnboardingModeCard(
                                mode = UiExperienceMode.CLASSIC_DECK,
                                badge = stringResource(R.string.onboarding_ui_classic_badge),
                                badgeColor = NesGold,
                                selected = selected == UiExperienceMode.CLASSIC_DECK,
                                onClick = { selected = UiExperienceMode.CLASSIC_DECK },
                                compact = true,
                                modifier = Modifier.weight(1f).testTag("onboarding_ui_classic")
                            )
                            OnboardingModeCard(
                                mode = UiExperienceMode.MODERN_FULLSCREEN,
                                badge = stringResource(R.string.onboarding_ui_modern_badge),
                                badgeColor = NesCyanDash,
                                selected = selected == UiExperienceMode.MODERN_FULLSCREEN,
                                onClick = { selected = UiExperienceMode.MODERN_FULLSCREEN },
                                compact = true,
                                modifier = Modifier.weight(1f).testTag("onboarding_ui_modern")
                            )
                        }
                    } else {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OnboardingModeCard(
                                mode = UiExperienceMode.MODERN_FULLSCREEN,
                                badge = stringResource(R.string.onboarding_ui_modern_badge),
                                badgeColor = NesCyanDash,
                                selected = selected == UiExperienceMode.MODERN_FULLSCREEN,
                                onClick = { selected = UiExperienceMode.MODERN_FULLSCREEN },
                                compact = false,
                                modifier = Modifier.fillMaxWidth().testTag("onboarding_ui_modern")
                            )
                            OnboardingModeCard(
                                mode = UiExperienceMode.CLASSIC_DECK,
                                badge = stringResource(R.string.onboarding_ui_classic_badge),
                                badgeColor = NesGold,
                                selected = selected == UiExperienceMode.CLASSIC_DECK,
                                onClick = { selected = UiExperienceMode.CLASSIC_DECK },
                                compact = false,
                                modifier = Modifier.fillMaxWidth().testTag("onboarding_ui_classic")
                            )
                        }
                    }

                    Button(
                        onClick = { onConfirm(selected) },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (selected == UiExperienceMode.MODERN_FULLSCREEN) NesCyanDash else NesGold,
                            contentColor = LobbyBgDeep
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("onboarding_ui_confirm")
                    ) {
                        Text(
                            text = stringResource(R.string.onboarding_ui_confirm),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.5.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OnboardingModeCard(
    mode: UiExperienceMode,
    badge: String,
    badgeColor: Color,
    selected: Boolean,
    onClick: () -> Unit,
    compact: Boolean,
    modifier: Modifier = Modifier
) {
    val accent = if (mode == UiExperienceMode.MODERN_FULLSCREEN) NesCyanDash else NesGold
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(
                if (selected) Brush.verticalGradient(listOf(LobbySurfaceHigh, LobbySurface))
                else Brush.verticalGradient(listOf(LobbySurface, LobbyBgDeep))
            )
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) accent else LobbyBorderCrisp,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = if (compact) 10.dp else 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ModeWireframePreview(
            isModernFullscreen = mode == UiExperienceMode.MODERN_FULLSCREEN,
            accent = accent,
            modifier = Modifier.size(width = if (compact) 54.dp else 62.dp, height = if (compact) 82.dp else 94.dp)
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(7.dp))
                        .background(badgeColor.copy(alpha = 0.16f))
                        .border(0.8.dp, badgeColor.copy(alpha = 0.65f), RoundedCornerShape(7.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = badgeColor,
                        fontSize = 8.5.sp
                    )
                }
                if (selected) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Text(
                text = mode.persianName,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = if (selected) NesTextWhite else NesTextWhite.copy(alpha = 0.9f),
                fontSize = if (compact) 12.5.sp else 13.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = mode.persianSubtitle,
                style = MaterialTheme.typography.labelSmall,
                color = NesTextMuted,
                fontSize = if (compact) 9.sp else 9.8.sp,
                lineHeight = 14.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ModeWireframePreview(
    isModernFullscreen: Boolean,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val frameCorner = CornerRadius(10.dp.toPx(), 10.dp.toPx())
        // Phone outer frame
        drawRoundRect(
            color = Color(0xFF0A0F1A),
            topLeft = Offset.Zero,
            size = Size(w, h),
            cornerRadius = frameCorner
        )

        val pad = 3.5.dp.toPx()
        val innerW = w - pad * 2
        val innerH = h - pad * 2

        if (isModernFullscreen) {
            // Full edge-to-edge world sky + ground
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF1D4ED8), Color(0xFF38BDF8), Color(0xFF0F172A))),
                topLeft = Offset(pad, pad),
                size = Size(innerW, innerH),
                cornerRadius = CornerRadius(7.dp.toPx(), 7.dp.toPx())
            )
            // Ground strip
            drawRoundRect(
                color = Color(0xFF15803D),
                topLeft = Offset(pad, h - pad - innerH * 0.19f),
                size = Size(innerW, innerH * 0.19f),
                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
            )
            // Floating glass top HUD pill
            drawRoundRect(
                color = Color(0xCC070B12),
                topLeft = Offset(pad + 3.dp.toPx(), pad + 4.dp.toPx()),
                size = Size(innerW - 6.dp.toPx(), 6.dp.toPx()),
                cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
            )
            // Translucent bottom thumbstick
            drawCircle(
                color = Color(0x991E293B),
                radius = 7.dp.toPx(),
                center = Offset(pad + 10.dp.toPx(), h - pad - 11.dp.toPx())
            )
            drawCircle(
                color = accent,
                radius = 3.2.dp.toPx(),
                center = Offset(pad + 10.dp.toPx(), h - pad - 11.dp.toPx())
            )
            // Radial pro action buttons
            drawCircle(
                color = Color(0xCC22C55E),
                radius = 4.6.dp.toPx(),
                center = Offset(w - pad - 8.dp.toPx(), h - pad - 10.dp.toPx())
            )
            drawCircle(
                color = Color(0xCCF43F5E),
                radius = 3.8.dp.toPx(),
                center = Offset(w - pad - 18.dp.toPx(), h - pad - 8.dp.toPx())
            )
        } else {
            // Top viewport screen (55%)
            val topH = innerH * 0.54f
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF2563EB), Color(0xFF60A5FA))),
                topLeft = Offset(pad, pad),
                size = Size(innerW, topH),
                cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx())
            )
            drawRect(
                color = Color(0xFF15803D),
                topLeft = Offset(pad, pad + topH - 7.dp.toPx()),
                size = Size(innerW, 7.dp.toPx())
            )
            // Red divider bar
            drawRect(
                color = Color(0xFFC82828),
                topLeft = Offset(pad, pad + topH + 2.dp.toPx()),
                size = Size(innerW, 2.dp.toPx())
            )
            // Solid console bottom deck
            val deckY = pad + topH + 5.dp.toPx()
            val deckH = h - pad - deckY
            drawRoundRect(
                color = Color(0xFF23262B),
                topLeft = Offset(pad, deckY),
                size = Size(innerW, deckH),
                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
            )
            // Classic stick on left
            drawRoundRect(
                color = Color(0xFFD6D2C8),
                topLeft = Offset(pad + 3.dp.toPx(), deckY + 8.dp.toPx()),
                size = Size(16.dp.toPx(), 16.dp.toPx()),
                cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
            )
            drawCircle(
                color = Color(0xFFDC2626),
                radius = 4.dp.toPx(),
                center = Offset(pad + 11.dp.toPx(), deckY + 16.dp.toPx())
            )
            // Two classic round buttons on right
            drawCircle(
                color = Color(0xFFDC2626),
                radius = 4.dp.toPx(),
                center = Offset(w - pad - 8.dp.toPx(), deckY + 13.dp.toPx())
            )
            drawCircle(
                color = Color(0xFF16A34A),
                radius = 4.dp.toPx(),
                center = Offset(w - pad - 17.dp.toPx(), deckY + 19.dp.toPx())
            )
        }

        drawRoundRect(
            color = accent.copy(alpha = 0.8f),
            topLeft = Offset.Zero,
            size = Size(w, h),
            cornerRadius = frameCorner,
            style = Stroke(width = 1.6.dp.toPx())
        )
    }
}

@Composable
fun UiModeSelectorSection(
    selectedMode: UiExperienceMode,
    onSelectMode: (UiExperienceMode) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
        Text(
            text = stringResource(R.string.options_ui_mode),
            style = MaterialTheme.typography.titleMedium,
            color = NesGold,
            fontSize = 12.5.sp
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            UiModeChipCard(
                label = stringResource(R.string.options_ui_classic),
                icon = Icons.Filled.SportsEsports,
                accent = NesGold,
                selected = selectedMode == UiExperienceMode.CLASSIC_DECK,
                onClick = { onSelectMode(UiExperienceMode.CLASSIC_DECK) },
                modifier = Modifier.weight(1f).testTag("opt_ui_classic")
            )
            UiModeChipCard(
                label = stringResource(R.string.options_ui_modern),
                icon = Icons.Filled.Fullscreen,
                accent = NesCyanDash,
                selected = selectedMode == UiExperienceMode.MODERN_FULLSCREEN,
                onClick = { onSelectMode(UiExperienceMode.MODERN_FULLSCREEN) },
                modifier = Modifier.weight(1f).testTag("opt_ui_modern")
            )
        }
    }
}

@Composable
private fun UiModeChipCard(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .height(50.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) accent.copy(alpha = 0.16f) else LobbyBgDeep)
            .border(if (selected) 1.8.dp else 1.dp, if (selected) accent else LobbyBorderCrisp, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (selected) accent else NesTextMuted,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) accent else NesTextWhite,
            fontSize = 10.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun FpsSelectorSection(
    selectedFps: FpsTarget,
    deviceMaxRefreshHz: Int,
    onSelectFps: (FpsTarget) -> Unit
) {
    val activeLabel = if (selectedFps == FpsTarget.DEVICE_MAX) {
        "حداکثر گوشی (${deviceMaxRefreshHz}Hz)"
    } else {
        "${selectedFps.targetFps} FPS • ${selectedFps.persianSubtitle}"
    }
    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(Icons.Filled.Speed, contentDescription = null, tint = NesCyanDash, modifier = Modifier.size(16.dp))
                Text(
                    text = stringResource(R.string.options_fps_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = NesCyanDash,
                    fontSize = 12.5.sp
                )
            }
            Text(
                text = activeLabel,
                style = MaterialTheme.typography.labelSmall,
                color = NesGold,
                fontSize = 9.sp,
                maxLines = 1
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            FpsTarget.entries.forEach { target ->
                val isSelected = selectedFps == target
                val chipAccent = when (target) {
                    FpsTarget.CLASSIC_30 -> NesTextMuted
                    FpsTarget.STANDARD_60 -> NesGold
                    FpsTarget.HIGH_90 -> NesPipeGreen
                    FpsTarget.ULTRA_120 -> NesCyanDash
                    FpsTarget.DEVICE_MAX -> Color(0xFFC084FC)
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(if (isSelected) chipAccent.copy(alpha = 0.22f) else LobbyBgDeep)
                        .border(if (isSelected) 1.7.dp else 1.dp, if (isSelected) chipAccent else LobbyBorderCrisp, RoundedCornerShape(11.dp))
                        .clickable { onSelectFps(target) }
                        .testTag("opt_fps_${target.name.lowercase()}"),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = target.shortLabel,
                            fontFamily = PixelFontFamily,
                            color = if (isSelected) chipAccent else NesTextWhite,
                            fontSize = if (target == FpsTarget.DEVICE_MAX) 8.sp else 9.5.sp,
                            maxLines = 1
                        )
                        Text(
                            text = if (target == FpsTarget.DEVICE_MAX) "${deviceMaxRefreshHz}Hz" else "FPS",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isSelected) NesTextWhite else NesTextMuted,
                            fontSize = 7.5.sp,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ModernFullscreenTopBar(
    hud: HudSnapshot,
    deviceMaxRefreshHz: Int,
    isMuted: Boolean,
    onOpenBag: () -> Unit,
    onToggleMute: () -> Unit,
    onOpenSettings: () -> Unit,
    onTogglePause: () -> Unit,
    modifier: Modifier = Modifier
) {
    val hpRatio = (hud.hp.toFloat() / hud.maxHp.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
    val fpsChipText = if (hud.settings.fpsTarget == FpsTarget.DEVICE_MAX) {
        "${deviceMaxRefreshHz}Hz"
    } else {
        "${hud.settings.fpsTarget.targetFps}FPS"
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.displayCutout)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left: Sleek Floating Glass Status Pill (HP + Coins + Stage + FPS)
        Row(
            modifier = Modifier
                .weight(1f, fill = false)
                .clip(RoundedCornerShape(22.dp))
                .background(Color(0x9E070B14))
                .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(22.dp))
                .padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (!hud.settings.classicNoHpMode) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "${hud.hp}/${hud.maxHp}",
                        fontFamily = PixelFontFamily,
                        color = if (hpRatio < 0.30f) NesMarioRed else NesTextWhite,
                        fontSize = 7.5.sp
                    )
                    Box(
                        modifier = Modifier
                            .width(56.dp)
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(Color(0xAA1E293B))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(hpRatio)
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(if (hpRatio < 0.30f) NesMarioRed else NesPipeGreen)
                        )
                    }
                }
            } else {
                Text(
                    text = "×${hud.lives}",
                    fontFamily = PixelFontFamily,
                    color = NesGold,
                    fontSize = 9.sp
                )
            }

            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(18.dp)
                    .background(Color.White.copy(alpha = 0.16f))
            )

            Text(
                text = "${hud.world}-${hud.stage}",
                fontFamily = PixelFontFamily,
                color = NesCyanDash,
                fontSize = 8.5.sp
            )

            Text(
                text = "●${hud.coins.toString().padStart(2, '0')}",
                fontFamily = PixelFontFamily,
                color = NesGold,
                fontSize = 8.5.sp
            )

            Text(
                text = hud.timeRemaining.toString().padStart(3, '0'),
                fontFamily = PixelFontFamily,
                color = if (hud.timeRemaining < 40) NesMarioRed else NesTextWhite,
                fontSize = 8.5.sp
            )

            if (hud.settings.fpsTarget != FpsTarget.STANDARD_60) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(NesCyanDash.copy(alpha = 0.18f))
                        .padding(horizontal = 4.dp, vertical = 1.dp)
                ) {
                    Text(
                        text = fpsChipText,
                        fontFamily = PixelFontFamily,
                        color = NesCyanDash,
                        fontSize = 6.5.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(6.dp))

        // Right: Floating Glass Circular Actions
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0x9E070B14))
                .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(24.dp))
                .padding(horizontal = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            QuickBagButton(
                bagTotal = hud.progression.inventory.values.sum(),
                onOpenBag = onOpenBag,
                translucent = true,
                compact = true
            )
            IconButton(
                onClick = onToggleMute,
                modifier = Modifier.size(48.dp).testTag("btn_sound")
            ) {
                Icon(
                    imageVector = if (isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = stringResource(R.string.cd_btn_sound),
                    tint = if (isMuted) NesTextMuted else NesGold,
                    modifier = Modifier.size(18.dp)
                )
            }
            IconButton(
                onClick = onOpenSettings,
                modifier = Modifier.size(48.dp).testTag("btn_settings")
            ) {
                Icon(
                    imageVector = Icons.Filled.Settings,
                    contentDescription = stringResource(R.string.cd_btn_settings),
                    tint = NesCyanDash,
                    modifier = Modifier.size(18.dp)
                )
            }
            if (hud.phase == GamePhase.PLAYING || hud.phase == GamePhase.PAUSED) {
                IconButton(
                    onClick = onTogglePause,
                    modifier = Modifier.size(48.dp).testTag("btn_pause")
                ) {
                    Icon(
                        imageVector = if (hud.phase == GamePhase.PAUSED) Icons.Filled.PlayArrow else Icons.Filled.Pause,
                        contentDescription = stringResource(R.string.cd_btn_pause),
                        tint = NesTextWhite,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}
