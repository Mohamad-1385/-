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
    HOME("خانه", Icons.Filled.Home, Icons.Outlined.Home, Color(0xFF22C55E), "nav_tab_home"),
    ARSENAL("اسلحه‌خانه", Icons.Filled.Shield, Icons.Outlined.Shield, Color(0xFFFFC938), "nav_tab_arsenal"),
    HEROES("قهرمانان", Icons.Filled.Groups, Icons.Outlined.Groups, Color(0xFF38BDF8), "nav_tab_heroes"),
    LAB("آزمایشگاه", Icons.Filled.Science, Icons.Outlined.Science, Color(0xFF2DD4BF), "nav_tab_lab"),
    WORLDS("مراحل", Icons.Filled.Public, Icons.Outlined.Public, Color(0xFFF472B6), "nav_tab_worlds")
}

sealed interface LobbyRoute {
    data class Tab(val tab: LobbyTab) : LobbyRoute
    data object Settings : LobbyRoute
    data object CharacterStudio : LobbyRoute
    data object Codex : LobbyRoute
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
    // Modern Classic Arcade Card: rounded glossy royal-indigo panel with subtle tactile 3D bottom lip
    Box(
        modifier = modifier
            .shadow(10.dp, RoundedCornerShape(cornerRadius), ambientColor = Color.Black.copy(alpha = 0.35f))
            .clip(RoundedCornerShape(cornerRadius))
            .background(LobbyBgDeep.copy(alpha = 0.90f))
            .padding(bottom = 3.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape((cornerRadius - 2.dp).coerceAtLeast(10.dp)))
                .background(
                    Brush.verticalGradient(
                        listOf(backgroundColor.copy(alpha = 0.97f), LobbySurface.copy(alpha = 0.98f))
                    )
                )
                .border(
                    width = 1.25.dp,
                    brush = Brush.verticalGradient(
                        listOf(
                            Color.White.copy(alpha = 0.24f),
                            borderColor.copy(alpha = 0.88f),
                            borderColor.copy(alpha = 0.55f)
                        )
                    ),
                    shape = RoundedCornerShape((cornerRadius - 2.dp).coerceAtLeast(10.dp))
                )
                .padding(horizontal = paddingHorizontal, vertical = paddingVertical),
            content = content
        )
    }
}

@Composable
fun TactileArcadeButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    topColor: Color = NesPipeGreen,
    bevelColor: Color = LobbyGreenBevel,
    contentColor: Color = LobbyBgDeep,
    icon: ImageVector? = null,
    subtitle: String? = null,
    height: Dp = 58.dp,
    enabled: Boolean = true
) {
    val activeTop = if (enabled) topColor else LobbySurfaceHigh
    val activeBevel = if (enabled) bevelColor else LobbySurface
    val activeText = if (enabled) contentColor else NesTextMuted
    val gradEnd = if (enabled && topColor == NesPipeGreen) Color(0xFF00D4AA) else activeTop.copy(alpha = 0.88f)

    Box(
        modifier = modifier
            .height(height)
            .shadow(if (enabled) 16.dp else 0.dp, RoundedCornerShape(18.dp), ambientColor = activeTop.copy(alpha = 0.55f), spotColor = activeTop.copy(alpha = 0.55f))
            .clip(RoundedCornerShape(18.dp))
            .background(activeBevel)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(bottom = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight()
                .clip(RoundedCornerShape(15.dp))
                .background(
                    Brush.horizontalGradient(
                        listOf(activeTop, gradEnd)
                    )
                )
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        listOf(Color.White.copy(alpha = 0.55f), Color.White.copy(alpha = 0.08f))
                    ),
                    shape = RoundedCornerShape(15.dp)
                )
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(activeText.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = activeText,
                        modifier = Modifier.size(21.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = text,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = activeText,
                    fontSize = 15.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = activeText.copy(alpha = 0.80f),
                        fontSize = 9.2.sp,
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
            .background(LobbyDockSurface.copy(alpha = 0.92f))
            .border(
                1.dp,
                Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.14f), LobbyBorderCrisp)),
                RoundedCornerShape(16.dp)
            )
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        labels.forEachIndexed { index, label ->
            val selected = index == selectedIndex
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        if (selected) Brush.horizontalGradient(listOf(accent, accent.copy(alpha = 0.80f)))
                        else Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                    )
                    .clickable { onSelect(index) }
                    .testTag("${tagPrefix}_$index"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                    color = if (selected) LobbyBgDeep else NesTextMuted,
                    fontSize = 9.8.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 4.dp)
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
    onOpenSettings: () -> Unit,
    onOpenCodex: () -> Unit = {},
    isCodexActive: Boolean = false
) {
    val isMuted = !hud.settings.musicEnabled && !hud.settings.sfxEnabled
    val needXp = hud.progression.xpForNextLevel().coerceAtLeast(1)
    val xpRatio = (hud.progression.xp.toFloat() / needXp.toFloat()).coerceIn(0f, 1f)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xE6050912), Color(0xCC0A1224))
                )
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 12.dp, vertical = 7.dp),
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
                        modifier = Modifier.testTag("lobby_back_button")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(LobbySurfaceCard)
                                .border(1.dp, NesCyanDash.copy(alpha = 0.55f), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "بازگشت",
                                tint = NesTextWhite,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Text(
                        text = titleOverride ?: stringResource(R.string.title_main),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = NesTextWhite,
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
                            .size(40.dp)
                            .shadow(8.dp, RoundedCornerShape(12.dp), ambientColor = NesGold.copy(alpha = 0.5f))
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                Brush.linearGradient(listOf(Color(0xFFFFE066), NesGold, Color(0xFFE07A00)))
                            )
                            .border(1.2.dp, Color(0xFFFFF3C4), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${hud.progression.level}",
                            fontFamily = PixelFontFamily,
                            color = LobbyBgDeep,
                            fontSize = 13.sp
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = titleOverride ?: hud.progression.activeTitle,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = NesTextWhite,
                            fontSize = 11.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Box(
                            modifier = Modifier
                                .width(72.dp)
                                .height(5.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(LobbySurfaceHigh)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(xpRatio)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(Brush.horizontalGradient(listOf(NesCyanDash, NesPipeGreen)))
                            )
                        }
                    }
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(Brush.horizontalGradient(listOf(Color(0xFF1F2B44), Color(0xFF121B30))))
                        .border(1.dp, NesGold.copy(alpha = 0.65f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 9.dp, vertical = 7.dp)
                        .testTag("wallet_gold_pill"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.MonetizationOn,
                        contentDescription = "طلا",
                        tint = NesGold,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "${hud.progression.goldCoins}",
                        fontFamily = PixelFontFamily,
                        color = NesGold,
                        fontSize = 10.sp
                    )
                }

                IconButton(
                    onClick = onOpenCodex,
                    modifier = Modifier.testTag("nav_tab_codex")
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isCodexActive) NesCyanDash.copy(alpha = 0.22f) else LobbySurfaceCard)
                            .border(
                                1.dp,
                                if (isCodexActive) NesCyanDash else LobbyBorderCrisp,
                                RoundedCornerShape(12.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isCodexActive) Icons.Filled.MenuBook else Icons.Outlined.MenuBook,
                            contentDescription = "دانشنامه",
                            tint = if (isCodexActive) NesCyanDash else NesTextWhite,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                IconButton(
                    onClick = onToggleMute,
                    modifier = Modifier.testTag("btn_sound")
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(LobbySurfaceCard)
                            .border(1.dp, LobbyBorderCrisp, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = stringResource(R.string.cd_btn_sound),
                            tint = if (isMuted) NesTextMuted else NesGold,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier.testTag("btn_settings")
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(LobbySurfaceCard)
                            .border(1.dp, LobbyBorderCrisp, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Settings,
                            contentDescription = stringResource(R.string.cd_btn_settings),
                            tint = NesCyanDash,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(1.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            Color.Transparent,
                            NesCyanDash.copy(alpha = 0.45f),
                            NesGold.copy(alpha = 0.35f),
                            Color.Transparent
                        )
                    )
                )
        )
    }
}

@Composable
fun LobbyBottomNavBar(
    currentTab: LobbyTab?,
    onSelectTab: (LobbyTab) -> Unit
) {
    // Modern Floating Glass Capsule Dock
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(listOf(Color.Transparent, LobbyBgDeep.copy(alpha = 0.92f), LobbyBgDeep))
            )
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(18.dp, RoundedCornerShape(26.dp), ambientColor = NesCyanDash.copy(alpha = 0.25f))
                .clip(RoundedCornerShape(26.dp))
                .background(
                    Brush.verticalGradient(listOf(Color(0xF0172544), Color(0xF50B1326)))
                )
                .border(
                    width = 1.2.dp,
                    brush = Brush.horizontalGradient(
                        listOf(
                            LobbyBorderCrisp,
                            NesCyanDash.copy(alpha = 0.65f),
                            NesGold.copy(alpha = 0.50f),
                            LobbyBorderCrisp
                        )
                    ),
                    shape = RoundedCornerShape(26.dp)
                )
                .padding(horizontal = 6.dp, vertical = 5.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LobbyTab.entries.forEach { tab ->
                val selected = currentTab == tab
                val tint by animateColorAsState(
                    targetValue = if (selected) LobbyBgDeep else NesTextMuted,
                    animationSpec = tween(180),
                    label = "dock_tint_${tab.name}"
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            if (selected) Brush.verticalGradient(listOf(tab.accent, tab.accent.copy(alpha = 0.80f)))
                            else Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
                        )
                        .clickable { onSelectTab(tab) }
                        .testTag(tab.testTag),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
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
                            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                            color = tint,
                            fontSize = 8.2.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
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
                .width(84.dp)
                .fillMaxHeight()
                .shadow(14.dp, RoundedCornerShape(24.dp), ambientColor = NesCyanDash.copy(alpha = 0.25f))
                .clip(RoundedCornerShape(24.dp))
                .background(Brush.verticalGradient(listOf(Color(0xF0172544), Color(0xF50B1326))))
                .border(1.1.dp, LobbyBorderCrisp, RoundedCornerShape(24.dp))
                .padding(horizontal = 6.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            LobbyTab.entries.forEach { tab ->
                val selected = currentTab == tab
                val tint = if (selected) LobbyBgDeep else NesTextMuted
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            if (selected) Brush.verticalGradient(listOf(tab.accent, tab.accent.copy(alpha = 0.80f)))
                            else Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
                        )
                        .clickable { onSelectTab(tab) }
                        .testTag(tab.testTag),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                            contentDescription = tab.persianLabel,
                            tint = tint,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = tab.persianLabel,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                            color = tint,
                            fontSize = 8.2.sp,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
