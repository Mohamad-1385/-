package com.example.game.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.game.model.HudSnapshot
import com.example.ui.theme.LobbyBgDeep
import com.example.ui.theme.LobbyBgElevated
import com.example.ui.theme.NesGold
import com.example.ui.theme.NesTextWhite
import kotlinx.coroutines.delay

@Composable
fun GameLobbyShell(
    hud: HudSnapshot,
    isLandscape: Boolean,
    route: LobbyRoute,
    viewModel: GameViewModel,
    onNavigate: (LobbyRoute) -> Unit,
    onBack: () -> Unit,
    onOpenBagDialog: () -> Unit
) {
    val activeTab = (route as? LobbyRoute.Tab)?.tab
    val headerTitle = when (route) {
        LobbyRoute.Settings -> "تنظیمات"
        LobbyRoute.CharacterStudio -> "استودیو ظاهر"
        LobbyRoute.Codex -> "دانشنامه"
        is LobbyRoute.Tab -> when (route.tab) {
            LobbyTab.HOME -> null
            LobbyTab.ARSENAL -> "زرادخانه و مهارت‌ها"
            LobbyTab.HEROES -> "قهرمانان و همراهان"
            LobbyTab.LAB -> "آزمایشگاه ترکیب"
            LobbyTab.WORLDS -> "نقشه مراحل"
        }
    }
    val showBack = route is LobbyRoute.Settings || route is LobbyRoute.CharacterStudio || route is LobbyRoute.Codex

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xFF0A101C),
                            LobbyBgElevated,
                            LobbyBgDeep
                        )
                    )
                )
        ) {
            if (isLandscape) {
                Row(modifier = Modifier.fillMaxSize()) {
                    if (activeTab != null) {
                        LobbySideNavRail(
                            currentTab = activeTab,
                            onSelectTab = { onNavigate(LobbyRoute.Tab(it)) }
                        )
                    }
                    Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                        LobbyTopHeader(
                            hud = hud,
                            titleOverride = headerTitle,
                            showBackButton = showBack,
                            onBack = onBack,
                            onToggleMute = viewModel::toggleQuickMute,
                            onOpenSettings = { onNavigate(LobbyRoute.Settings) },
                            onOpenCodex = { onNavigate(LobbyRoute.Codex) },
                            isCodexActive = route is LobbyRoute.Codex
                        )
                        Box(
                            modifier = Modifier.weight(1f).fillMaxWidth(),
                            contentAlignment = Alignment.TopCenter
                        ) {
                            Box(modifier = Modifier.fillMaxSize().widthIn(max = 940.dp)) {
                                LobbyRouteContent(
                                    route = route,
                                    hud = hud,
                                    isLandscape = true,
                                    viewModel = viewModel,
                                    onNavigate = onNavigate,
                                    onBack = onBack,
                                    onOpenBagDialog = onOpenBagDialog
                                )
                            }
                        }
                    }
                }
            } else {
                Column(modifier = Modifier.fillMaxSize()) {
                    LobbyTopHeader(
                        hud = hud,
                        titleOverride = headerTitle,
                        showBackButton = showBack,
                        onBack = onBack,
                        onToggleMute = viewModel::toggleQuickMute,
                        onOpenSettings = { onNavigate(LobbyRoute.Settings) },
                        onOpenCodex = { onNavigate(LobbyRoute.Codex) },
                        isCodexActive = route is LobbyRoute.Codex
                    )
                    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        LobbyRouteContent(
                            route = route,
                            hud = hud,
                            isLandscape = false,
                            viewModel = viewModel,
                            onNavigate = onNavigate,
                            onBack = onBack,
                            onOpenBagDialog = onOpenBagDialog
                        )
                    }
                    if (activeTab != null) {
                        LobbyBottomNavBar(
                            currentTab = activeTab,
                            onSelectTab = { onNavigate(LobbyRoute.Tab(it)) }
                        )
                    }
                }
            }

            val cheatMsg by viewModel.cheatBannerMessage.collectAsStateWithLifecycle()
            LaunchedEffect(cheatMsg) {
                if (cheatMsg != null) {
                    delay(4200L)
                    viewModel.dismissCheatBanner()
                }
            }
            AnimatedVisibility(
                visible = cheatMsg != null,
                enter = fadeIn() + slideInVertically { -it },
                exit = fadeOut() + slideOutVertically { -it },
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(top = 56.dp, start = 16.dp, end = 16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .shadow(12.dp, RoundedCornerShape(16.dp))
                        .clip(RoundedCornerShape(16.dp))
                        .background(Brush.horizontalGradient(listOf(Color(0xFF14532D), Color(0xFF713F12))))
                        .border(1.5.dp, NesGold, RoundedCornerShape(16.dp))
                        .clickable { viewModel.dismissCheatBanner() }
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                        .testTag("cheat_activation_banner")
                ) {
                    Icon(
                        Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = NesGold,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = cheatMsg.orEmpty(),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = NesTextWhite,
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun LobbyRouteContent(
    route: LobbyRoute,
    hud: HudSnapshot,
    isLandscape: Boolean,
    viewModel: GameViewModel,
    onNavigate: (LobbyRoute) -> Unit,
    onBack: () -> Unit,
    onOpenBagDialog: () -> Unit
) {
    Crossfade(
        targetState = route,
        animationSpec = tween(durationMillis = 180),
        label = "lobby_route_crossfade"
    ) { target ->
        when (target) {
            is LobbyRoute.Tab -> when (target.tab) {
                LobbyTab.HOME -> LobbyHomePage(
                    hud = hud,
                    isLandscape = isLandscape,
                    onStartGame = viewModel::startGame,
                    onSelectDifficulty = viewModel::selectDifficulty,
                    onToggleClassicNoHpMode = viewModel::toggleClassicNoHpMode,
                    onToggleUnexpectedEventsMode = viewModel::toggleUnexpectedEventsMode,
                    onOpenHeroesTab = { onNavigate(LobbyRoute.Tab(LobbyTab.HEROES)) },
                    onOpenCharacterStudio = { onNavigate(LobbyRoute.CharacterStudio) },
                    onOpenWorldsTab = { onNavigate(LobbyRoute.Tab(LobbyTab.WORLDS)) },
                    onOpenBagDialog = onOpenBagDialog
                )
                LobbyTab.HEROES -> LobbyHeroesPage(
                    hud = hud,
                    isLandscape = isLandscape,
                    onSelectCharacter = viewModel::selectCharacter,
                    onUnlockCharacterWithGold = viewModel::unlockCharacterWithGold,
                    onOpenCharacterStudio = { onNavigate(LobbyRoute.CharacterStudio) },
                    onUpgradeCharacter = viewModel::upgradeCharacterProgression,
                    onSetPowers = viewModel::setCharacterPowersProgression,
                    onSelectCompanion = viewModel::selectCompanionProgression,
                    onUnlockCompanionWithGold = viewModel::unlockCompanionWithGold,
                    onSelectTitle = viewModel::selectTitleProgression
                )
                LobbyTab.WORLDS -> LobbyWorldsPage(
                    hud = hud,
                    onSelectStage = viewModel::selectStartStage,
                    onSelectGameMode = viewModel::selectGameMode,
                    onSelectDifficulty = viewModel::selectDifficulty,
                    onSelectChallenge = viewModel::selectChallenge,
                    onToggleClassicNoHpMode = viewModel::toggleClassicNoHpMode,
                    onToggleUnexpectedEventsMode = viewModel::toggleUnexpectedEventsMode,
                    onStartMode = viewModel::startMode
                )
                LobbyTab.ARSENAL -> LobbyArsenalPage(
                    hud = hud,
                    onUnlockWeaponWithGold = viewModel::unlockWeaponWithGold,
                    onUpgradeWeapon = viewModel::upgradeWeaponProgression,
                    onUpgradeSkill = viewModel::upgradeSkill,
                    onResetProgression = viewModel::resetProgression,
                    onSelectElement = viewModel::selectElement
                )
                LobbyTab.LAB -> LobbyLabPage(
                    hud = hud,
                    onSaveLabWeapon = viewModel::saveLabWeapon,
                    onEquipLabWeapon = viewModel::equipLabWeapon,
                    onDeleteLabWeapon = viewModel::deleteLabWeapon,
                    onSaveLabPower = viewModel::saveLabPower,
                    onEquipLabPower = viewModel::equipLabPower,
                    onDeleteLabPower = viewModel::deleteLabPower,
                    onSaveLabHero = viewModel::saveLabHero,
                    onEquipLabHero = viewModel::equipLabHero,
                    onDeleteLabHero = viewModel::deleteLabHero
                )
            }
            LobbyRoute.Codex -> LobbyCodexPage(
                seenTutorials = hud.progression.seenItemTutorials
            )
            LobbyRoute.CharacterStudio -> LobbyCharacterStudioPage(
                initialConfig = hud.customConfig,
                savedProfiles = hud.progression.savedAppearanceProfiles,
                onSave = { config ->
                    viewModel.selectCustomConfig(config)
                    onBack()
                },
                onSaveProfile = viewModel::saveAppearanceProfileProgression,
                onDeleteProfile = viewModel::deleteAppearanceProfileProgression
            )
            LobbyRoute.Settings -> {
                val maxHz by viewModel.deviceMaxRefreshHz.collectAsStateWithLifecycle()
                val liveFps by viewModel.actualFps.collectAsStateWithLifecycle()
                LobbySettingsPage(
                    settings = hud.settings,
                    deviceMaxRefreshHz = maxHz,
                    actualFps = liveFps,
                    onUpdateSettings = viewModel::updateSettings
                )
            }
        }
    }
}
