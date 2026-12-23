package com.example.game.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.model.HudSnapshot
import com.example.game.model.MAX_WALLET_GOLD
import com.example.ui.theme.LobbyBgDeep
import com.example.ui.theme.LobbyBorderCrisp
import com.example.ui.theme.LobbyDockPill
import com.example.ui.theme.LobbyDockSurface
import com.example.ui.theme.LobbyGreenBevel
import com.example.ui.theme.LobbyNavBg
import com.example.ui.theme.LobbySurface
import com.example.ui.theme.LobbySurfaceCard
import com.example.ui.theme.LobbySurfaceHigh
import com.example.ui.theme.NesCyanDash
import com.example.ui.theme.NesGold
import com.example.ui.theme.NesPipeGreen
import com.example.ui.theme.NesTextMuted
import com.example.ui.theme.NesTextWhite
import com.example.ui.theme.PixelFontFamily

enum class LobbyTab(
    val persianLabel: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val accent: Color,
    val testTag: String
) {
    HOME("خانه", Icons.Filled.Home, Icons.Outlined.Home, Color(0xFF4ADE80), "nav_tab_home"),
    HEROES("قهرمانان", Icons.Filled.Groups, Icons.Outlined.Groups, Color(0xFFFACC15), "nav_tab_heroes"),
    WORLDS("مراحل", Icons.Filled.Public, Icons.Outlined.Public, Color(0xFF38BDF8), "nav_tab_worlds"),
    ARSENAL("تجهیزات", Icons.Filled.Shield, Icons.Outlined.Shield, Color(0xFFFB923C), "nav_tab_arsenal"),
    LAB("آزمایشگاه", Icons.Filled.Science, Icons.Outlined.Science, Color(0xFF2DD4BF), "nav_tab_lab"),
    CODEX("دانشنامه", Icons.Filled.MenuBook, Icons.Outlined.MenuBook, Color(0xFFA78BFA), "nav_tab_codex")
}

sealed interface LobbyRoute {
    data class Tab(val tab: LobbyTab) : LobbyRoute
    data object Settings : LobbyRoute
    data object CharacterStudio : LobbyRoute
}

@Composable
fun SolidConsoleCard(
    modifier: Modifier = Modifier,
    borderColor: Color = LobbyBorderCrisp,
    backgroundColor: Color = LobbySurfaceCard,
    cornerRadius: Dp = 18.dp,
    paddingHorizontal: Dp = 14.dp,
    paddingVertical: Dp = 12.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .shadow(8.dp, RoundedCornerShape(cornerRadius))
            .clip(RoundedCornerShape(cornerRadius))
            .background(
                Brush.verticalGradient(
                    listOf(backgroundColor.copy(alpha = 0.98f), LobbySurface.copy(alpha = 0.98f))
                )
            )
            .border(1.2.dp, borderColor, RoundedCornerShape(cornerRadius))
            .padding(horizontal = paddingHorizontal, vertical = paddingVertical),
        content = content
    )
}

@Composable
fun TactileArcadeButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    topColor: Color = NesPipeGreen,
    bevelColor: Color = LobbyGreenBevel,
    contentColor: Color = NesTextWhite,
    icon: ImageVector? = null,
    subtitle: String? = null,
    height: Dp = 54.dp,
    enabled: Boolean = true
) {
    val activeTop = if (enabled) topColor else LobbySurfaceHigh
    val activeBevel = if (enabled) bevelColor else LobbySurface
    val activeText = if (enabled) contentColor else NesTextMuted

    Box(
        modifier = modifier
            .height(height)
            .shadow(if (enabled) 10.dp else 0.dp, RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .background(activeBevel)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(bottom = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight()
                .clip(RoundedCornerShape(14.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(activeTop.copy(alpha = 0.96f), activeTop)
                    )
                )
                .border(1.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(14.dp))
                .padding(horizontal = 14.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = activeText,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = text,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = activeText,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = activeText.copy(alpha = 0.90f),
                        fontSize = 9.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun SegmentedPillBar(
    labels: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    accent: Color = NesCyanDash,
    tagPrefix: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(LobbyDockSurface)
            .border(1.dp, LobbyBorderCrisp, RoundedCornerShape(16.dp))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        labels.forEachIndexed { index, label ->
            val selected = index == selectedIndex
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        if (selected) Brush.horizontalGradient(listOf(accent, accent.copy(alpha = 0.85f)))
                        else Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                    )
                    .clickable { onSelect(index) }
                    .padding(horizontal = 6.dp)
                    .testTag("${tagPrefix}_$index"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    color = if (selected) LobbyBgDeep else NesTextMuted,
                    fontSize = 10.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun LobbyTopHeader(
    hud: HudSnapshot,
    titleOverride: String? = null,
    showBackButton: Boolean = false,
    onBack: () -> Unit = {},
    onToggleMute: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val isMuted = !hud.settings.musicEnabled && !hud.settings.sfxEnabled
    val needXp = hud.progression.xpForNextLevel().coerceAtLeast(1)
    val xpRatio = (hud.progression.xp.toFloat() / needXp.toFloat()).coerceIn(0f, 1f)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(listOf(LobbyDockSurface, LobbyNavBg))
            )
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(horizontal = 12.dp, vertical = 9.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (showBackButton) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(LobbySurfaceCard)
                        .border(1.dp, LobbyBorderCrisp, RoundedCornerShape(14.dp))
                        .testTag("lobby_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "بازگشت",
                        tint = NesTextWhite
                    )
                }
                Text(
                    text = titleOverride ?: stringResource(R.string.title_main),
                    style = MaterialTheme.typography.titleMedium,
                    color = NesGold,
                    fontSize = 15.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(9.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(
                            Brush.verticalGradient(listOf(NesGold, Color(0xFFD97706)))
                        )
                        .border(1.5.dp, Color(0xFFFEF08A), RoundedCornerShape(13.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${hud.progression.level}",
                        fontFamily = PixelFontFamily,
                        color = LobbyBgDeep,
                        fontSize = 13.sp
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = titleOverride ?: hud.progression.activeTitle,
                        style = MaterialTheme.typography.labelLarge,
                        color = NesTextWhite,
                        fontSize = 11.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(56.dp)
                                .height(5.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(LobbySurfaceHigh)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(xpRatio)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(NesCyanDash)
                            )
                        }
                        Text(
                            text = "توکن ${hud.progression.upgradeTokens}",
                            style = MaterialTheme.typography.labelSmall,
                            color = NesCyanDash,
                            fontSize = 9.sp
                        )
                    }
                }
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Capped Gold Wallet Pill
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(LobbySurfaceCard)
                    .border(1.dp, NesGold.copy(alpha = 0.65f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 8.dp, vertical = 6.dp)
                    .testTag("wallet_gold_pill"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.MonetizationOn,
                    contentDescription = "طلا",
                    tint = NesGold,
                    modifier = Modifier.size(16.dp)
                )
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "${hud.progression.goldCoins}/$MAX_WALLET_GOLD",
                        fontFamily = PixelFontFamily,
                        color = NesGold,
                        fontSize = 9.sp
                    )
                    Text(
                        text = "رکورد ${hud.topScore}",
                        style = MaterialTheme.typography.labelSmall,
                        color = NesTextMuted,
                        fontSize = 7.5.sp
                    )
                }
            }

            IconButton(
                onClick = onToggleMute,
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(LobbySurfaceCard)
                    .border(1.dp, LobbyBorderCrisp, RoundedCornerShape(14.dp))
                    .testTag("btn_sound")
            ) {
                Icon(
                    imageVector = if (isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = stringResource(R.string.cd_btn_sound),
                    tint = if (isMuted) NesTextMuted else NesGold
                )
            }
            IconButton(
                onClick = onOpenSettings,
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(LobbySurfaceCard)
                    .border(1.dp, LobbyBorderCrisp, RoundedCornerShape(14.dp))
                    .testTag("btn_settings")
            ) {
                Icon(
                    imageVector = Icons.Filled.Settings,
                    contentDescription = stringResource(R.string.cd_btn_settings),
                    tint = NesCyanDash
                )
            }
        }
    }
}

@Composable
fun LobbyBottomNavBar(
    currentTab: LobbyTab?,
    onSelectTab: (LobbyTab) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(LobbyBgDeep)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        // Floating Ultra-Modern Capsule Dock
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(14.dp, RoundedCornerShape(24.dp))
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.verticalGradient(listOf(LobbyDockPill, LobbyDockSurface))
                )
                .border(
                    width = 1.2.dp,
                    brush = Brush.horizontalGradient(
                        listOf(
                            LobbyBorderCrisp,
                            NesCyanDash.copy(alpha = 0.55f),
                            NesGold.copy(alpha = 0.45f),
                            LobbyBorderCrisp
                        )
                    ),
                    shape = RoundedCornerShape(24.dp)
                )
                .padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LobbyTab.entries.forEach { tab ->
                val selected = currentTab == tab
                val tint by animateColorAsState(
                    targetValue = if (selected) tab.accent else NesTextMuted,
                    animationSpec = tween(180),
                    label = "dock_tint_${tab.name}"
                )
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            if (selected) tab.accent.copy(alpha = 0.16f) else Color.Transparent
                        )
                        .border(
                            width = if (selected) 1.dp else 0.dp,
                            color = if (selected) tab.accent.copy(alpha = 0.65f) else Color.Transparent,
                            shape = RoundedCornerShape(18.dp)
                        )
                        .clickable { onSelectTab(tab) }
                        .padding(vertical = 4.dp)
                        .testTag(tab.testTag)
                ) {
                    Icon(
                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                        contentDescription = tab.persianLabel,
                        tint = tint,
                        modifier = Modifier.size(21.dp)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = tab.persianLabel,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = tint,
                        fontSize = 8.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun LobbySideNavRail(
    currentTab: LobbyTab?,
    onSelectTab: (LobbyTab) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxHeight()
            .background(LobbyBgDeep)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(start = 8.dp, top = 8.dp, bottom = 8.dp)
    ) {
        Column(
            modifier = Modifier
                .width(86.dp)
                .fillMaxHeight()
                .shadow(12.dp, RoundedCornerShape(22.dp))
                .clip(RoundedCornerShape(22.dp))
                .background(Brush.verticalGradient(listOf(LobbyDockPill, LobbyDockSurface)))
                .border(1.dp, LobbyBorderCrisp, RoundedCornerShape(22.dp))
                .padding(horizontal = 6.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            LobbyTab.entries.forEach { tab ->
                val selected = currentTab == tab
                val tint = if (selected) tab.accent else NesTextMuted
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (selected) tab.accent.copy(alpha = 0.16f) else Color.Transparent)
                        .border(
                            width = if (selected) 1.dp else 0.dp,
                            color = if (selected) tab.accent.copy(alpha = 0.65f) else Color.Transparent,
                            shape = RoundedCornerShape(16.dp)
                        )
                        .clickable { onSelectTab(tab) }
                        .testTag(tab.testTag)
                ) {
                    Icon(
                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                        contentDescription = tab.persianLabel,
                        tint = tint,
                        modifier = Modifier.size(21.dp)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = tab.persianLabel,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = tint,
                        fontSize = 9.sp,
                        maxLines = 1
                    )
                }
            }
        }
    }
}
