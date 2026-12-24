package com.example.game.ui

import android.app.Activity
import android.hardware.display.DisplayManager
import android.os.Build
import android.view.Display
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Backpack
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.game.levels.LevelDefinitions
import com.example.game.model.ControlStyle
import com.example.game.model.DifficultyLevel
import com.example.game.model.FpsTarget
import com.example.game.model.GameMode
import com.example.game.model.GamePhase
import com.example.game.model.GameSettings
import com.example.game.model.HudSnapshot
import com.example.game.model.UiExperienceMode
import com.example.game.model.MAX_WEAPON_LEVEL
import com.example.game.model.MagicType
import com.example.game.model.TOTAL_STORY_STAGES
import com.example.game.sprites.PixelArtAssets
import com.example.ui.theme.LobbyBgDeep
import com.example.ui.theme.LobbyBgElevated
import com.example.ui.theme.LobbyBorderCrisp
import com.example.ui.theme.LobbyCyanBevel
import com.example.ui.theme.LobbyDockBorder
import com.example.ui.theme.LobbyDockPill
import com.example.ui.theme.LobbyDockSurface
import com.example.ui.theme.LobbyEmeraldGlow
import com.example.ui.theme.LobbyGoldBevel
import com.example.ui.theme.LobbyGreenBevel
import com.example.ui.theme.LobbyIndigoAccent
import com.example.ui.theme.LobbyPurpleAccent
import com.example.ui.theme.LobbyRedBevel
import com.example.ui.theme.LobbySurface
import com.example.ui.theme.LobbySurfaceCard
import com.example.ui.theme.LobbySurfaceHigh
import com.example.ui.theme.NesBlack
import com.example.ui.theme.NesConsoleBezel
import com.example.ui.theme.NesConsoleDark
import com.example.ui.theme.NesConsolePanel
import com.example.ui.theme.NesCyanDash
import com.example.ui.theme.NesGold
import com.example.ui.theme.NesMarioRed
import com.example.ui.theme.NesPipeGreen
import com.example.ui.theme.NesTextMuted
import com.example.ui.theme.NesTextWhite
import com.example.ui.theme.PixelFontFamily
import kotlinx.coroutines.isActive

@Composable
fun GameScreen(viewModel: GameViewModel) {
    val hud by viewModel.hud.collectAsStateWithLifecycle()
    val needsInitialUiChoice by viewModel.needsInitialUiChoice.collectAsStateWithLifecycle()
    val deviceMaxRefreshHz by viewModel.deviceMaxRefreshHz.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current
    val focusRequester = remember { FocusRequester() }
    val context = LocalContext.current
    val view = LocalView.current
    var lobbyRoute by remember { mutableStateOf<LobbyRoute>(LobbyRoute.Tab(LobbyTab.HOME)) }
    var lastLobbyTab by remember { mutableStateOf(LobbyTab.HOME) }
    var showSettingsModal by remember { mutableStateOf(false) }
    var showElementDialog by remember { mutableStateOf(false) }
    var showBagDialog by remember { mutableStateOf(false) }

    // Detect device max refresh rate and apply user-selected FPS / refresh rate to the window
    LaunchedEffect(hud.settings.fpsTarget, view) {
        val displayManager = context.getSystemService(DisplayManager::class.java)
        val display = displayManager?.getDisplay(Display.DEFAULT_DISPLAY) ?: view.display
        val modes = display?.supportedModes
        val maxHz = modes?.maxOfOrNull { it.refreshRate }?.let { kotlin.math.round(it).toInt() }
            ?: display?.refreshRate?.let { kotlin.math.round(it).toInt() }
            ?: 60
        viewModel.setDeviceMaxRefreshHz(maxHz)

        val window = (context as? Activity)?.window
        if (window != null) {
            val desiredHz = when (hud.settings.fpsTarget) {
                FpsTarget.DEVICE_MAX -> maxHz.toFloat()
                else -> hud.settings.fpsTarget.targetFps.toFloat().coerceAtMost(maxHz.toFloat())
            }
            val lp = window.attributes
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && modes != null && modes.isNotEmpty()) {
                val curMode = display.mode
                val sameResModes = modes.filter {
                    it.physicalWidth == curMode.physicalWidth && it.physicalHeight == curMode.physicalHeight
                }.ifEmpty { modes.toList() }
                val bestMode = sameResModes.minByOrNull { kotlin.math.abs(it.refreshRate - desiredHz) }
                if (bestMode != null) {
                    lp.preferredDisplayModeId = bestMode.modeId
                }
            }
            lp.preferredRefreshRate = desiredHz
            window.attributes = lp
        }
    }

    // Immersive sticky fullscreen bars when playing in Modern Fullscreen mode
    val immersiveActive = hud.settings.uiExperienceMode == UiExperienceMode.MODERN_FULLSCREEN &&
        hud.phase != GamePhase.TITLE && !needsInitialUiChoice
    LaunchedEffect(immersiveActive, view) {
        val window = (context as? Activity)?.window ?: return@LaunchedEffect
        val controller = WindowCompat.getInsetsController(window, view)
        if (immersiveActive) {
            controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            controller.hide(WindowInsetsCompat.Type.systemBars())
        } else {
            controller.show(WindowInsetsCompat.Type.systemBars())
        }
    }

    LaunchedEffect(hud.phase) {
        if (hud.phase != GamePhase.TITLE) {
            lobbyRoute = LobbyRoute.Tab(LobbyTab.HOME)
            lastLobbyTab = LobbyTab.HOME
        }
    }

    LaunchedEffect(Unit) {
        var lastNanos = 0L
        while (isActive) {
            withFrameNanos { frameNanos ->
                if (lastNanos != 0L) {
                    val dt = (frameNanos - lastNanos) / 1_000_000_000f
                    viewModel.stepFrame(dt)
                }
                lastNanos = frameNanos
            }
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> viewModel.onAppBackgrounded()
                Lifecycle.Event.ON_RESUME -> viewModel.onAppForegrounded()
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val anyOverlayOpen = showSettingsModal || showElementDialog || showBagDialog
    val canPopLobby = hud.phase == GamePhase.TITLE && lobbyRoute != LobbyRoute.Tab(LobbyTab.HOME)

    BackHandler(enabled = anyOverlayOpen || canPopLobby || hud.phase != GamePhase.TITLE) {
        when {
            showElementDialog -> showElementDialog = false
            showBagDialog -> showBagDialog = false
            showSettingsModal -> showSettingsModal = false
            hud.phase == GamePhase.TITLE -> {
                lobbyRoute = when (lobbyRoute) {
                    LobbyRoute.Settings, LobbyRoute.CharacterStudio, LobbyRoute.Codex -> LobbyRoute.Tab(lastLobbyTab)
                    is LobbyRoute.Tab -> LobbyRoute.Tab(LobbyTab.HOME)
                }
            }
            hud.phase == GamePhase.ITEM_TUTORIAL -> viewModel.dismissItemTutorial()
            hud.phase == GamePhase.PLAYING -> viewModel.togglePause()
            hud.phase == GamePhase.PAUSED || hud.phase == GamePhase.VICTORY || hud.phase == GamePhase.GAME_OVER ->
                viewModel.quitToTitle()
        }
    }

    LaunchedEffect(Unit) {
        try {
            focusRequester.requestFocus()
        } catch (_: Throwable) {
        }
    }

    // Keep physical/touch controller layout strictly LTR (movement left, actions right)
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(NesConsoleDark)
                .focusRequester(focusRequester)
                .focusable()
                .onPreviewKeyEvent { keyEvent ->
                    val isDown = keyEvent.type == KeyEventType.KeyDown
                    val isUp = keyEvent.type == KeyEventType.KeyUp
                    if (!isDown && !isUp) return@onPreviewKeyEvent false

                    when (keyEvent.key) {
                        Key.DirectionLeft, Key.A -> {
                            viewModel.setKeyInput { it.copy(left = isDown) }
                            true
                        }
                        Key.DirectionRight, Key.D -> {
                            viewModel.setKeyInput { it.copy(right = isDown) }
                            true
                        }
                        Key.DirectionDown, Key.S -> {
                            viewModel.setKeyInput { it.copy(down = isDown) }
                            true
                        }
                        Key.Spacebar, Key.Z, Key.W, Key.DirectionUp -> {
                            viewModel.setKeyInput { it.copy(jumpHeld = isDown) }
                            true
                        }
                        Key.X, Key.ShiftLeft, Key.ShiftRight -> {
                            viewModel.setKeyInput { it.copy(runFireHeld = isDown) }
                            true
                        }
                        Key.C, Key.E -> {
                            viewModel.setKeyInput { it.copy(dashHeld = isDown) }
                            true
                        }
                        Key.F -> {
                            viewModel.setKeyInput { it.copy(magicHeld = isDown) }
                            true
                        }
                        Key.Q, Key.G -> {
                            viewModel.setKeyInput { it.copy(swordHeld = isDown) }
                            true
                        }
                        Key.R -> {
                            viewModel.setKeyInput { it.copy(reloadHeld = isDown) }
                            true
                        }
                        Key.U -> {
                            viewModel.setKeyInput { it.copy(ultimateHeld = isDown) }
                            true
                        }
                        Key.J -> {
                            viewModel.setP2KeyInput { it.copy(left = isDown) }
                            true
                        }
                        Key.L -> {
                            viewModel.setP2KeyInput { it.copy(right = isDown) }
                            true
                        }
                        Key.K -> {
                            viewModel.setP2KeyInput { it.copy(down = isDown) }
                            true
                        }
                        Key.I -> {
                            viewModel.setP2KeyInput { it.copy(jumpHeld = isDown) }
                            true
                        }
                        Key.O -> {
                            viewModel.setP2KeyInput { it.copy(runFireHeld = isDown) }
                            true
                        }
                        Key.Tab, Key.V -> {
                            if (isDown && hud.phase == GamePhase.PLAYING) {
                                viewModel.cycleWeapon()
                            }
                            true
                        }
                        Key.P, Key.Escape -> {
                            if (isDown && (hud.phase == GamePhase.PLAYING || hud.phase == GamePhase.PAUSED)) {
                                viewModel.togglePause()
                            }
                            true
                        }
                        Key.Enter -> {
                            if (isDown && hud.phase == GamePhase.TITLE) viewModel.startGame()
                            else if (isDown && hud.phase == GamePhase.STAGE_CLEAR_GRADE) viewModel.continueFromStageGrade()
                            true
                        }
                        else -> false
                    }
                }
        ) {
            val isLandscape = maxWidth > maxHeight
            val isMuted = !hud.settings.musicEnabled && !hud.settings.sfxEnabled

            val isModernFullscreen = hud.settings.uiExperienceMode == UiExperienceMode.MODERN_FULLSCREEN

            if (hud.phase == GamePhase.TITLE) {
                GameLobbyShell(
                    hud = hud,
                    isLandscape = isLandscape,
                    route = lobbyRoute,
                    viewModel = viewModel,
                    onNavigate = { next ->
                        if (next is LobbyRoute.Tab) {
                            if (next.tab == LobbyTab.HOME) {
                                viewModel.onHomeTabCheatTap()
                            }
                            lastLobbyTab = next.tab
                        }
                        lobbyRoute = next
                    },
                    onBack = {
                        lobbyRoute = when (lobbyRoute) {
                            LobbyRoute.Settings, LobbyRoute.CharacterStudio, LobbyRoute.Codex -> LobbyRoute.Tab(lastLobbyTab)
                            is LobbyRoute.Tab -> LobbyRoute.Tab(LobbyTab.HOME)
                        }
                    },
                    onOpenBagDialog = { showBagDialog = true }
                )
            } else if (isModernFullscreen) {
                // MODERN FULLSCREEN NATIVE-MOBILE MODE (Portrait & Landscape edge-to-edge)
                Box(modifier = Modifier.fillMaxSize().background(NesBlack)) {
                    GameViewportContainer(
                        viewModel = viewModel,
                        hud = hud,
                        isLandscape = isLandscape,
                        isModernFullscreen = true,
                        onOpenSettings = { showSettingsModal = true },
                        onOpenElements = { showElementDialog = true },
                        onOpenBag = { showBagDialog = true },
                        modifier = Modifier.fillMaxSize()
                    )

                    ModernFullscreenTopBar(
                        hud = hud,
                        deviceMaxRefreshHz = deviceMaxRefreshHz,
                        isMuted = isMuted,
                        onOpenBag = { showBagDialog = true },
                        onToggleMute = viewModel::toggleQuickMute,
                        onOpenSettings = { showSettingsModal = true },
                        onTogglePause = viewModel::togglePause,
                        modifier = Modifier.align(Alignment.TopCenter)
                    )

                    if (hud.phase == GamePhase.PLAYING || hud.phase == GamePhase.PIPE_TRANSITION) {
                        val modernPadSize = if (isLandscape) 136.dp else 118.dp
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .windowInsetsPadding(WindowInsets.navigationBars)
                                .windowInsetsPadding(WindowInsets.displayCutout)
                                .padding(horizontal = if (isLandscape) 20.dp else 10.dp, vertical = if (isLandscape) 12.dp else 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            MovementPadSwitcher(
                                style = hud.settings.controlStyle,
                                hapticEnabled = hud.settings.hapticEnabled,
                                translucent = true,
                                padSize = modernPadSize,
                                onDirectionChanged = viewModel::setTouchDirection
                            )
                            Column(
                                horizontalAlignment = Alignment.End,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (hud.phase == GamePhase.PLAYING) {
                                    @OptIn(ExperimentalLayoutApi::class)
                                    FlowRow(
                                        modifier = Modifier.widthIn(max = if (isLandscape) 420.dp else 196.dp),
                                        horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.End),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        QuickSecondaryPowerButton(
                                            powerName = hud.activeSecondaryPower.persianName,
                                            accentArgb = hud.activeSecondaryPower.colorArgb,
                                            onTrigger = viewModel::triggerSecondaryHeroPower,
                                            translucent = true
                                        )
                                        if (hud.ultimateRatio >= 0.1f || hud.primaryElement != null) {
                                            QuickUltimateButton(
                                                ultimateRatio = hud.ultimateRatio,
                                                onTriggerUltimate = viewModel::triggerUltimate,
                                                translucent = true
                                            )
                                        }
                                        if (hud.hasAk47 && !hud.infiniteAmmo && hud.akAmmo < hud.akMaxAmmo) {
                                            QuickReloadButton(
                                                onReload = viewModel::triggerManualReload,
                                                translucent = true
                                            )
                                        }
                                        if (hud.hasAk47 && (hud.unlockedWeaponCount > 1 || hud.secondaryWeaponType != null)) {
                                            QuickWeaponSwapButton(
                                                weaponType = hud.weaponType,
                                                secondaryWeaponType = hud.secondaryWeaponType,
                                                akLevel = hud.akLevel,
                                                onSwapWeapon = viewModel::cycleWeapon,
                                                translucent = true
                                            )
                                        }
                                    }
                                }
                                ActionClusterSwitcher(
                                    controlStyle = hud.settings.controlStyle,
                                    hasAk47 = hud.hasAk47,
                                    weaponType = hud.weaponType,
                                    akLevel = hud.akLevel,
                                    akAmmo = hud.akAmmo,
                                    akMaxAmmo = hud.akMaxAmmo,
                                    infiniteAmmo = hud.infiniteAmmo,
                                    akReloadProgress = hud.akReloadProgress,
                                    magicType = hud.magicType,
                                    magicReadyRatio = hud.magicReadyRatio,
                                    hasSword = hud.hasSword,
                                    swordReadyRatio = hud.swordReadyRatio,
                                    dashReadyRatio = hud.dashReadyRatio,
                                    hapticEnabled = hud.settings.hapticEnabled,
                                    onActionChanged = { f, j, d, mg, sw -> viewModel.setTouchActions(f, j, d, mg, sw) },
                                    translucent = true,
                                    compact = !isLandscape
                                )
                            }
                        }
                    }
                }
            } else if (isLandscape) {
                Box(modifier = Modifier.fillMaxSize()) {
                    GameViewportContainer(
                        viewModel = viewModel,
                        hud = hud,
                        isLandscape = true,
                        onOpenSettings = { showSettingsModal = true },
                        onOpenElements = { showElementDialog = true },
                        onOpenBag = { showBagDialog = true },
                        modifier = Modifier.fillMaxSize()
                    )

                    Row(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .windowInsetsPadding(WindowInsets.statusBars)
                            .padding(top = 6.dp, end = 12.dp)
                            .shadow(10.dp, RoundedCornerShape(26.dp), ambientColor = NesCyanDash.copy(alpha = 0.25f))
                            .clip(RoundedCornerShape(26.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color(0xD90A101E), Color(0xE0141E34))
                                )
                            )
                            .border(
                                1.2.dp,
                                Brush.horizontalGradient(
                                    listOf(NesCyanDash.copy(alpha = 0.55f), NesGold.copy(alpha = 0.45f))
                                ),
                                RoundedCornerShape(26.dp)
                            )
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        QuickBagButton(
                            bagTotal = hud.progression.inventory.values.sum(),
                            onOpenBag = { showBagDialog = true },
                            translucent = true,
                            compact = true
                        )
                        IconButton(
                            onClick = viewModel::toggleQuickMute,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .testTag("btn_sound")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(if (isMuted) LobbySurface else NesGold.copy(alpha = 0.14f))
                                    .border(1.dp, (if (isMuted) LobbyBorderCrisp else NesGold).copy(alpha = 0.65f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                                    contentDescription = stringResource(R.string.cd_btn_sound),
                                    tint = if (isMuted) NesTextMuted else NesGold,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }
                        IconButton(
                            onClick = { showSettingsModal = true },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .testTag("btn_settings")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(NesCyanDash.copy(alpha = 0.14f))
                                    .border(1.dp, NesCyanDash.copy(alpha = 0.65f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Settings,
                                    contentDescription = stringResource(R.string.cd_btn_settings),
                                    tint = NesCyanDash,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }
                        if (hud.phase == GamePhase.PLAYING || hud.phase == GamePhase.PAUSED) {
                            IconButton(
                                onClick = viewModel::togglePause,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .testTag("btn_pause")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (hud.phase == GamePhase.PAUSED) NesPipeGreen.copy(alpha = 0.25f)
                                            else NesMarioRed.copy(alpha = 0.18f)
                                        )
                                        .border(
                                            1.dp,
                                            if (hud.phase == GamePhase.PAUSED) NesPipeGreen else NesMarioRed.copy(alpha = 0.75f),
                                            CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (hud.phase == GamePhase.PAUSED) Icons.Filled.PlayArrow else Icons.Filled.Pause,
                                        contentDescription = stringResource(R.string.cd_btn_pause),
                                        tint = NesTextWhite,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }

                    if (hud.phase == GamePhase.PLAYING || hud.phase == GamePhase.PIPE_TRANSITION) {
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .windowInsetsPadding(WindowInsets.navigationBars)
                                .padding(horizontal = 18.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            MovementPadSwitcher(
                                style = hud.settings.controlStyle,
                                hapticEnabled = hud.settings.hapticEnabled,
                                translucent = true,
                                padSize = 134.dp,
                                onDirectionChanged = viewModel::setTouchDirection
                            )
                            Column(
                                horizontalAlignment = Alignment.End,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (hud.phase == GamePhase.PLAYING) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        QuickSecondaryPowerButton(
                                            powerName = hud.activeSecondaryPower.persianName,
                                            accentArgb = hud.activeSecondaryPower.colorArgb,
                                            onTrigger = viewModel::triggerSecondaryHeroPower,
                                            translucent = true
                                        )
                                        if (hud.ultimateRatio >= 0.1f || hud.primaryElement != null) {
                                            QuickUltimateButton(
                                                ultimateRatio = hud.ultimateRatio,
                                                onTriggerUltimate = viewModel::triggerUltimate,
                                                translucent = true
                                            )
                                        }
                                        if (hud.hasAk47 && !hud.infiniteAmmo && hud.akAmmo < hud.akMaxAmmo) {
                                            QuickReloadButton(
                                                onReload = viewModel::triggerManualReload,
                                                translucent = true
                                            )
                                        }
                                        if (hud.hasAk47 && (hud.unlockedWeaponCount > 1 || hud.secondaryWeaponType != null)) {
                                            QuickWeaponSwapButton(
                                                weaponType = hud.weaponType,
                                                secondaryWeaponType = hud.secondaryWeaponType,
                                                akLevel = hud.akLevel,
                                                onSwapWeapon = viewModel::cycleWeapon,
                                                translucent = true
                                            )
                                        }
                                    }
                                }
                                ActionClusterSwitcher(
                                    controlStyle = hud.settings.controlStyle,
                                    hasAk47 = hud.hasAk47,
                                    weaponType = hud.weaponType,
                                    akLevel = hud.akLevel,
                                    akAmmo = hud.akAmmo,
                                    akMaxAmmo = hud.akMaxAmmo,
                                    infiniteAmmo = hud.infiniteAmmo,
                                    akReloadProgress = hud.akReloadProgress,
                                    magicType = hud.magicType,
                                    magicReadyRatio = hud.magicReadyRatio,
                                    hasSword = hud.hasSword,
                                    swordReadyRatio = hud.swordReadyRatio,
                                    dashReadyRatio = hud.dashReadyRatio,
                                    hapticEnabled = hud.settings.hapticEnabled,
                                    onActionChanged = { f, j, d, mg, sw -> viewModel.setTouchActions(f, j, d, mg, sw) },
                                    translucent = true
                                )
                            }
                        }
                    }
                }
            } else {
                val isClassicDeck = hud.settings.controlStyle == ControlStyle.CLASSIC_ARCADE
                // PORTRAIT HANDHELD CONSOLE MODE
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            if (isClassicDeck) {
                                Brush.verticalGradient(
                                    colors = listOf(Color(0xFF2B2D32), Color(0xFF202226), Color(0xFF16181B))
                                )
                            } else {
                                Brush.verticalGradient(
                                    colors = listOf(LobbyBgDeep, Color(0xFF0A0F1D), Color(0xFF050811))
                                )
                            }
                        )
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(0.56f)
                            .windowInsetsPadding(WindowInsets.statusBars)
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                            .shadow(
                                if (isClassicDeck) 6.dp else 12.dp,
                                RoundedCornerShape(if (isClassicDeck) 12.dp else 20.dp),
                                ambientColor = if (isClassicDeck) Color.Black else NesCyanDash.copy(alpha = 0.25f)
                            )
                            .clip(RoundedCornerShape(if (isClassicDeck) 12.dp else 20.dp))
                            .background(NesBlack)
                            .border(
                                width = if (isClassicDeck) 3.dp else 2.dp,
                                brush = if (isClassicDeck) {
                                    Brush.linearGradient(
                                        listOf(Color(0xFF5A5E66), Color(0xFF3E4148), Color(0xFF5A5E66))
                                    )
                                } else {
                                    Brush.linearGradient(
                                        listOf(LobbyBorderCrisp, NesCyanDash.copy(alpha = 0.55f), LobbyBorderCrisp)
                                    )
                                },
                                shape = RoundedCornerShape(if (isClassicDeck) 12.dp else 20.dp)
                            )
                    ) {
                        GameViewportContainer(
                            viewModel = viewModel,
                            hud = hud,
                            isLandscape = false,
                            onOpenSettings = { showSettingsModal = true },
                            onOpenElements = { showElementDialog = true },
                            onOpenBag = { showBagDialog = true },
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    // Console deck divider
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(if (isClassicDeck) 3.dp else 1.5.dp)
                            .background(
                                if (isClassicDeck) {
                                    Brush.horizontalGradient(
                                        listOf(
                                            Color(0xFF8B1E1E),
                                            Color(0xFFC82828),
                                            Color(0xFFC82828),
                                            Color(0xFF8B1E1E)
                                        )
                                    )
                                } else {
                                    Brush.horizontalGradient(
                                        listOf(
                                            Color.Transparent,
                                            NesCyanDash.copy(alpha = 0.55f),
                                            NesGold.copy(alpha = 0.45f),
                                            Color.Transparent
                                        )
                                    )
                                }
                            )
                    )

                    @OptIn(ExperimentalLayoutApi::class)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(0.45f)
                            .background(
                                if (isClassicDeck) {
                                    Brush.verticalGradient(
                                        listOf(Color(0xFF282A2F), Color(0xFF1F2125), Color(0xFF15161A))
                                    )
                                } else {
                                    Brush.verticalGradient(
                                        listOf(LobbyDockSurface, LobbyBgDeep, Color(0xFF04070F))
                                    )
                                }
                            )
                            .windowInsetsPadding(WindowInsets.navigationBars)
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        // Row 1: Console System Dock & Quick Bag
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ConsoleSystemButtons(
                                isPaused = hud.phase == GamePhase.PAUSED,
                                isMuted = isMuted,
                                onTogglePause = viewModel::togglePause,
                                onToggleMute = viewModel::toggleQuickMute,
                                onRestart = viewModel::restartStage,
                                onOpenSettings = { showSettingsModal = true }
                            )
                            QuickBagButton(
                                bagTotal = hud.progression.inventory.values.sum(),
                                onOpenBag = { showBagDialog = true },
                                translucent = false,
                                compact = false
                            )
                        }

                        // Row 2: Clean Tactical Combat Bar (zero scroll, only shown during active play)
                        if (hud.phase == GamePhase.PLAYING) {
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                QuickSecondaryPowerButton(
                                    powerName = hud.activeSecondaryPower.persianName,
                                    accentArgb = hud.activeSecondaryPower.colorArgb,
                                    onTrigger = viewModel::triggerSecondaryHeroPower,
                                    translucent = false
                                )
                                if (hud.hasAk47 && (hud.unlockedWeaponCount > 1 || hud.secondaryWeaponType != null)) {
                                    QuickWeaponSwapButton(
                                        weaponType = hud.weaponType,
                                        secondaryWeaponType = hud.secondaryWeaponType,
                                        akLevel = hud.akLevel,
                                        onSwapWeapon = viewModel::cycleWeapon,
                                        translucent = false
                                    )
                                }
                                if (hud.ultimateRatio >= 0.1f || hud.primaryElement != null) {
                                    QuickUltimateButton(
                                        ultimateRatio = hud.ultimateRatio,
                                        onTriggerUltimate = viewModel::triggerUltimate,
                                        translucent = false
                                    )
                                }
                                if (hud.hasAk47 && !hud.infiniteAmmo && hud.akAmmo < hud.akMaxAmmo) {
                                    QuickReloadButton(
                                        onReload = viewModel::triggerManualReload,
                                        translucent = false
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .padding(bottom = 2.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            MovementPadSwitcher(
                                style = hud.settings.controlStyle,
                                hapticEnabled = hud.settings.hapticEnabled,
                                translucent = false,
                                padSize = 138.dp,
                                onDirectionChanged = viewModel::setTouchDirection
                            )
                            ActionClusterSwitcher(
                                controlStyle = hud.settings.controlStyle,
                                hasAk47 = hud.hasAk47,
                                weaponType = hud.weaponType,
                                akLevel = hud.akLevel,
                                akAmmo = hud.akAmmo,
                                akMaxAmmo = hud.akMaxAmmo,
                                infiniteAmmo = hud.infiniteAmmo,
                                akReloadProgress = hud.akReloadProgress,
                                magicType = hud.magicType,
                                magicReadyRatio = hud.magicReadyRatio,
                                hasSword = hud.hasSword,
                                swordReadyRatio = hud.swordReadyRatio,
                                dashReadyRatio = hud.dashReadyRatio,
                                hapticEnabled = hud.settings.hapticEnabled,
                                onActionChanged = { f, j, d, mg, sw -> viewModel.setTouchActions(f, j, d, mg, sw) },
                                translucent = false
                            )
                        }
                    }
                }
            }

            if (showSettingsModal) {
                OptionsDialogOverlay(
                    settings = hud.settings,
                    deviceMaxRefreshHz = deviceMaxRefreshHz,
                    onUpdateSettings = viewModel::updateSettings,
                    onClose = { showSettingsModal = false }
                )
            }

            if (showElementDialog) {
                ElementSelectOverlay(
                    primary = hud.primaryElement,
                    secondary = hud.secondaryElement,
                    activeCombo = hud.activeCombo,
                    onSelectElement = { elem -> viewModel.selectElement(elem) },
                    onClose = { showElementDialog = false }
                )
            }

            if (showBagDialog) {
                ItemBagDialog(
                    inventory = hud.progression.inventory,
                    onUseItem = { item ->
                        viewModel.useInventoryItem(item)
                        showBagDialog = false
                    },
                    onClose = { showBagDialog = false }
                )
            }

            if (needsInitialUiChoice) {
                FirstLaunchUiModeOverlay(
                    isLandscape = isLandscape,
                    onConfirm = viewModel::chooseInitialUiMode
                )
            }
        }
    }
}

@Composable
private fun MovementPadSwitcher(
    style: ControlStyle,
    hapticEnabled: Boolean,
    translucent: Boolean,
    padSize: androidx.compose.ui.unit.Dp,
    onDirectionChanged: (Boolean, Boolean, Boolean, Float) -> Unit
) {
    when (style) {
        ControlStyle.CLASSIC_ARCADE -> {
            ClassicArcadeJoystick(
                onDirectionChanged = onDirectionChanged,
                hapticEnabled = hapticEnabled,
                translucent = translucent,
                padSize = padSize
            )
        }
        ControlStyle.JOYSTICK -> {
            ModernTouchJoystick(
                onDirectionChanged = onDirectionChanged,
                hapticEnabled = hapticEnabled,
                translucent = translucent,
                padSize = padSize
            )
        }
        ControlStyle.DPAD -> {
            NesDPad(
                onDirectionChanged = onDirectionChanged,
                hapticEnabled = hapticEnabled,
                translucent = translucent,
                padSize = padSize
            )
        }
    }
}

@Composable
private fun ActionClusterSwitcher(
    controlStyle: ControlStyle,
    hasAk47: Boolean,
    weaponType: com.example.game.model.WeaponType,
    akLevel: Int,
    akAmmo: Int,
    akMaxAmmo: Int,
    infiniteAmmo: Boolean,
    akReloadProgress: Float,
    magicType: MagicType,
    magicReadyRatio: Float,
    hasSword: Boolean,
    swordReadyRatio: Float,
    dashReadyRatio: Float,
    hapticEnabled: Boolean,
    onActionChanged: (Boolean, Boolean, Boolean, Boolean, Boolean) -> Unit,
    translucent: Boolean,
    compact: Boolean = false
) {
    if (controlStyle == ControlStyle.CLASSIC_ARCADE) {
        ClassicArcadeActionCluster(
            hasAk47 = hasAk47,
            weaponType = weaponType,
            akLevel = akLevel,
            akAmmo = akAmmo,
            akMaxAmmo = akMaxAmmo,
            infiniteAmmo = infiniteAmmo,
            akReloadProgress = akReloadProgress,
            magicType = magicType,
            magicReadyRatio = magicReadyRatio,
            hasSword = hasSword,
            swordReadyRatio = swordReadyRatio,
            dashReadyRatio = dashReadyRatio,
            hapticEnabled = hapticEnabled,
            onActionChanged = onActionChanged,
            translucent = translucent,
            compact = compact
        )
    } else {
        ModernActionCluster(
            hasAk47 = hasAk47,
            weaponType = weaponType,
            akLevel = akLevel,
            akAmmo = akAmmo,
            akMaxAmmo = akMaxAmmo,
            infiniteAmmo = infiniteAmmo,
            akReloadProgress = akReloadProgress,
            magicType = magicType,
            magicReadyRatio = magicReadyRatio,
            hasSword = hasSword,
            swordReadyRatio = swordReadyRatio,
            dashReadyRatio = dashReadyRatio,
            hapticEnabled = hapticEnabled,
            onActionChanged = onActionChanged,
            translucent = translucent,
            compact = compact
        )
    }
}

@Composable
private fun GameViewportContainer(
    viewModel: GameViewModel,
    hud: HudSnapshot,
    isLandscape: Boolean,
    onOpenSettings: () -> Unit,
    onOpenElements: () -> Unit,
    onOpenBag: () -> Unit,
    modifier: Modifier = Modifier,
    isModernFullscreen: Boolean = false
) {
    Box(modifier = modifier) {
        GameCanvas(
            engine = viewModel.engine,
            renderTick = hud.renderTick,
            onViewportWorldWidthChanged = viewModel::updateViewportWidth,
            modifier = Modifier.fillMaxSize()
        )

        Column(
            modifier = Modifier
                .align(Alignment.TopStart)
                .fillMaxWidth()
                .then(if (isLandscape && !isModernFullscreen) Modifier.windowInsetsPadding(WindowInsets.statusBars) else Modifier)
                .then(if (isModernFullscreen) Modifier.windowInsetsPadding(WindowInsets.displayCutout) else Modifier)
                .padding(
                    start = 10.dp,
                    end = if (isLandscape && !isModernFullscreen) 264.dp else 10.dp,
                    top = if (isModernFullscreen) 58.dp else 6.dp,
                    bottom = 6.dp
                ),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (!isModernFullscreen) {
                PersianTopHud(hud = hud)
            }

            if (hud.phase == GamePhase.PLAYING && !hud.activeEventTitle.isNullOrEmpty()) {
                DynamicEventWarningBanner(
                    title = hud.activeEventTitle,
                    warning = hud.activeEventWarning ?: "",
                    remainingSec = hud.activeEventRemaining
                )
            }

            if (hud.phase == GamePhase.PLAYING && hud.activeBossName != null) {
                BossHealthBanner(hud = hud)
            }

            if (hud.phase == GamePhase.PLAYING) {
                UnifiedGameplayStatusStrip(hud = hud, onOpenElements = onOpenElements)
            }
        }

        if (hud.phase == GamePhase.PLAYING && !hud.dialogueText.isNullOrEmpty()) {
            DialogueBannerToast(
                speaker = hud.dialogueSpeaker ?: "راهنما",
                text = hud.dialogueText,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 14.dp, vertical = if (isLandscape) 12.dp else 8.dp)
            )
        }

        when (hud.phase) {
            GamePhase.WORLD_INTRO -> WorldIntroOverlay(hud = hud)
            GamePhase.WEAPON_SELECT -> {
                WeaponSelectOverlay(
                    currentLevel = hud.akLevel,
                    mushroomStreak = hud.mushroomStreak,
                    hasSword = hud.hasSword,
                    infiniteAmmo = hud.infiniteAmmo,
                    unlockedWeapons = hud.progression.unlockedWeapons,
                    goldCoins = hud.progression.goldCoins,
                    customWeapons = hud.progression.customWeapons,
                    equippedLabWeaponId = hud.progression.equippedLabWeaponId,
                    onSelectLabWeapon = viewModel::selectLabWeaponInGame,
                    onUnlockWeaponWithGold = viewModel::unlockWeaponWithGold,
                    onSelectWeapon = viewModel::selectWeapon
                )
            }
            GamePhase.MAGIC_SELECT -> {
                MagicSelectOverlay(
                    onSelectMagic = viewModel::selectMagic
                )
            }
            GamePhase.ELEMENT_SELECT -> {
                ElementSelectOverlay(
                    primary = hud.primaryElement,
                    secondary = hud.secondaryElement,
                    activeCombo = hud.activeCombo,
                    onSelectElement = viewModel::selectElement
                )
            }
            GamePhase.ITEM_TUTORIAL -> {
                hud.pendingTutorialItem?.let { item ->
                    ItemTutorialOverlay(
                        item = item,
                        onDismiss = viewModel::dismissItemTutorial
                    )
                }
            }
            GamePhase.PAUSED -> {
                PauseOverlay(
                    hud = hud,
                    onResume = viewModel::togglePause,
                    onOpenBag = onOpenBag,
                    onRestart = viewModel::restartStage,
                    onOpenSettings = onOpenSettings,
                    onQuit = viewModel::quitToTitle
                )
            }
            GamePhase.STAGE_CLEAR_GRADE -> {
                hud.stageGradeStats?.let { stats ->
                    val isFinal = if (hud.gameMode == GameMode.BOSS_RUSH) {
                        viewModel.engine.stage >= 14
                    } else {
                        viewModel.engine.stage >= TOTAL_STORY_STAGES
                    }
                    StageClearGradeOverlay(
                        stats = stats,
                        isFinalStage = isFinal,
                        onContinue = viewModel::continueFromStageGrade
                    )
                }
            }
            GamePhase.GAME_OVER -> GameOverOverlay(isTimeUp = hud.isTimeUp)
            GamePhase.BOWSER_DEFEAT -> {
                if (hud.castleMessage.isNotEmpty()) {
                    CastleBannerMessage(message = hud.castleMessage)
                }
            }
            GamePhase.VICTORY -> {
                VictoryOverlay(
                    score = hud.score,
                    onPlayAgain = viewModel::startGame,
                    onTitle = viewModel::quitToTitle
                )
            }
            else -> {}
        }
    }
}

@Composable
private fun PersianTopHud(hud: HudSnapshot) {
    val chaosActive = hud.settings.unexpectedEventsEnabled || hud.gameMode == GameMode.CHALLENGE
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(11.dp))
                .background(
                    Brush.horizontalGradient(
                        listOf(Color(0xD8081124), Color(0xCC0D1B36), Color(0xD8081124))
                    )
                )
                .border(
                    1.dp,
                    Brush.horizontalGradient(
                        listOf(NesCyanDash.copy(alpha = 0.48f), Color(0xFF3E639B).copy(alpha = 0.72f), NesGold.copy(alpha = 0.38f))
                    ),
                    RoundedCornerShape(11.dp)
                )
                .padding(horizontal = 10.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            HudColumn(label = stringResource(R.string.hud_score), value = hud.score.toString().padStart(6, '0'))

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = stringResource(R.string.hud_coins),
                    style = MaterialTheme.typography.labelSmall,
                    color = NesTextWhite,
                    fontSize = 9.sp
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        bitmap = PixelArtAssets.coinA,
                        contentDescription = null,
                        filterQuality = FilterQuality.None,
                        modifier = Modifier.size(11.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = hud.coins.toString().padStart(2, '0'),
                        fontFamily = PixelFontFamily,
                        color = NesGold,
                        fontSize = 10.sp
                    )
                }
            }

            HudColumn(
                label = if (chaosActive) "${stringResource(R.string.hud_world)} ⚡" else stringResource(R.string.hud_world),
                value = "${hud.world}-${hud.stage}"
            )
            HudColumn(label = stringResource(R.string.hud_lives), value = "×${hud.lives}")
            HudColumn(
                label = stringResource(R.string.hud_time),
                value = if (hud.phase == GamePhase.TITLE) "---" else hud.timeRemaining.toString().padStart(3, '0')
            )
        }
    }
}

@Composable
private fun HudColumn(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = NesTextWhite,
            fontSize = 9.sp
        )
        Text(
            text = value,
            fontFamily = PixelFontFamily,
            color = NesTextWhite,
            fontSize = 10.sp
        )
    }
}

@Composable
private fun BossHealthBanner(hud: HudSnapshot) {
    val bossName = hud.activeBossName ?: return
    val ratio = (hud.activeBossHp.toFloat() / hud.activeBossMaxHp.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
    val borderColor = when {
        hud.activeBossRage > 0 || hud.activeBossPhase2 -> NesMarioRed
        !hud.activeBossVulnerable -> NesCyanDash
        else -> NesGold
    }
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(8.dp, RoundedCornerShape(12.dp), ambientColor = borderColor.copy(alpha = 0.40f))
                .clip(RoundedCornerShape(12.dp))
                .background(
                    Brush.horizontalGradient(
                        listOf(Color(0xE81C0B1F), Color(0xE80C1832), Color(0xE81C0B1F))
                    )
                )
                .border(1.dp, borderColor.copy(alpha = 0.88f), RoundedCornerShape(12.dp))
                .padding(horizontal = 10.dp, vertical = 5.dp)
                .testTag("boss_health_banner"),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(borderColor.copy(alpha = 0.22f))
                            .border(1.dp, borderColor, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Whatshot,
                            contentDescription = null,
                            tint = borderColor,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                    Text(
                        text = bossName,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = NesTextWhite,
                        fontSize = 11.sp
                    )
                    if (hud.activeBossPhase3) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFF7E22CE))
                                .border(0.8.dp, NesGold.copy(alpha = 0.6f), RoundedCornerShape(6.dp))
                                .padding(horizontal = 5.dp, vertical = 1.dp)
                        ) {
                            Text(
                                text = "فاز ۳!",
                                style = MaterialTheme.typography.labelSmall,
                                color = NesGold,
                                fontSize = 8.sp
                            )
                        }
                    } else if (hud.activeBossPhase2) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(LobbyRedBevel)
                                .border(0.8.dp, NesGold.copy(alpha = 0.55f), RoundedCornerShape(6.dp))
                                .padding(horizontal = 5.dp, vertical = 1.dp)
                        ) {
                            Text(
                                text = "فاز ۲!",
                                style = MaterialTheme.typography.labelSmall,
                                color = NesGold,
                                fontSize = 8.sp
                            )
                        }
                    }
                    if (hud.activeBossRage > 0) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(NesMarioRed)
                                .padding(horizontal = 5.dp, vertical = 1.dp)
                        ) {
                            Text(
                                text = "خشم ×${hud.activeBossRage}",
                                style = MaterialTheme.typography.labelSmall,
                                color = NesTextWhite,
                                fontSize = 8.sp
                            )
                        }
                    }
                    if (!hud.activeBossVulnerable) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(LobbyCyanBevel.copy(alpha = 0.45f))
                                .border(0.8.dp, NesCyanDash, RoundedCornerShape(6.dp))
                                .padding(horizontal = 5.dp, vertical = 1.dp)
                        ) {
                            Text(
                                text = "سپر هوایی",
                                style = MaterialTheme.typography.labelSmall,
                                color = NesCyanDash,
                                fontSize = 8.sp
                            )
                        }
                    }
                }

                Text(
                    text = "${hud.activeBossHp} / ${hud.activeBossMaxHp}",
                    fontFamily = PixelFontFamily,
                    color = NesGold,
                    fontSize = 11.5.sp,
                    modifier = Modifier.testTag("boss_hp_numeric")
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(9.dp)
                    .clip(RoundedCornerShape(5.dp))
                    .background(LobbyBgDeep)
                    .border(0.8.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(5.dp))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(ratio)
                        .height(9.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(
                            Brush.horizontalGradient(
                                if (hud.activeBossRage > 0 || hud.activeBossPhase2) listOf(Color(0xFFEF4444), Color(0xFFF97316))
                                else listOf(Color(0xFFDC2626), Color(0xFFFACC15))
                            )
                        )
                )
            }

            if (hud.activeBossHint.isNotEmpty()) {
                Text(
                    text = hud.activeBossHint,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (hud.activeBossVulnerable) NesGold else NesCyanDash,
                    fontSize = 8.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun DynamicEventWarningBanner(title: String, warning: String, remainingSec: Int) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(8.dp, RoundedCornerShape(11.dp), ambientColor = NesGold.copy(alpha = 0.25f))
                .clip(RoundedCornerShape(11.dp))
                .background(
                    Brush.horizontalGradient(listOf(Color(0xEA7F1D1D), Color(0xEA450A0A)))
                )
                .border(1.4.dp, NesGold.copy(alpha = 0.9f), RoundedCornerShape(11.dp))
                .padding(horizontal = 9.dp, vertical = 5.dp)
                .testTag("dynamic_event_banner"),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                modifier = Modifier.weight(1f, fill = false)
            ) {
                Icon(
                    imageVector = Icons.Filled.Warning,
                    contentDescription = null,
                    tint = NesGold,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = NesGold,
                    fontSize = 9.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (warning.isNotEmpty()) {
                    Text(
                        text = "• $warning",
                        style = MaterialTheme.typography.labelSmall,
                        color = NesTextWhite,
                        fontSize = 8.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (remainingSec > 0) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(7.dp))
                        .background(LobbyBgDeep.copy(alpha = 0.78f))
                        .border(1.dp, NesGold.copy(alpha = 0.65f), RoundedCornerShape(7.dp))
                        .padding(horizontal = 6.dp, vertical = 1.dp)
                ) {
                    Text(
                        text = "${remainingSec}ث",
                        fontFamily = PixelFontFamily,
                        color = NesGold,
                        fontSize = 8.5.sp
                    )
                }
            }
        }
    }
}

@Composable
internal fun QuickBagButton(
    bagTotal: Int,
    onOpenBag: () -> Unit,
    translucent: Boolean,
    compact: Boolean = false
) {
    Row(
        modifier = Modifier
            .height(48.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(if (translucent) 0xB8182238 else 0xFF1E2942),
                        Color(if (translucent) 0xB80A101E else 0xFF0E1525)
                    )
                )
            )
            .border(1.4.dp, NesGold.copy(alpha = 0.8f), RoundedCornerShape(24.dp))
            .clickable(onClick = onOpenBag)
            .padding(horizontal = if (compact) 8.dp else 11.dp)
            .testTag("btn_bag"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(NesGold.copy(alpha = 0.16f))
                .border(1.dp, NesGold.copy(alpha = 0.55f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Filled.Backpack, contentDescription = "کیف آیتم", tint = NesGold, modifier = Modifier.size(16.dp))
        }
        if (!compact) {
            Text(
                text = "کیف",
                style = MaterialTheme.typography.labelLarge,
                color = NesTextWhite,
                fontSize = 10.sp
            )
        }
        if (bagTotal > 0 || compact) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (bagTotal > 0) NesGold else LobbySurfaceHigh)
                    .padding(horizontal = 5.dp, vertical = 1.dp)
            ) {
                Text(
                    text = if (bagTotal > 0) "$bagTotal" else "کیف",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (bagTotal > 0) LobbyBgDeep else NesTextMuted,
                    fontSize = 8.5.sp
                )
            }
        }
    }
}

@Composable
private fun QuickSecondaryPowerButton(
    powerName: String,
    accentArgb: Long,
    onTrigger: () -> Unit,
    translucent: Boolean
) {
    TacticalQuickPill(
        label = powerName,
        icon = Icons.Filled.Bolt,
        accent = Color(accentArgb),
        translucent = translucent,
        onClick = onTrigger,
        modifier = Modifier.testTag("btn_secondary_power")
    )
}

@Composable
private fun DialogueBannerToast(speaker: String, text: String, modifier: Modifier = Modifier) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Row(
            modifier = modifier
                .widthIn(max = 360.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xCC090D16))
                .border(1.5.dp, NesGold.copy(alpha = 0.85f), RoundedCornerShape(10.dp))
                .padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "$speaker:",
                style = MaterialTheme.typography.labelLarge,
                color = NesGold,
                fontSize = 9.sp
            )
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                color = NesTextWhite,
                fontSize = 9.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun UnifiedGameplayStatusStrip(
    hud: HudSnapshot,
    onOpenElements: () -> Unit
) {
    val hpRatio = (hud.hp.toFloat() / hud.maxHp.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
    val tierColor = if (hud.akLevel >= MAX_WEAPON_LEVEL) NesGold else Color(hud.weaponType.accentArgb)
    val tierTag = if (hud.akLevel >= MAX_WEAPON_LEVEL) "LV.5" else "LV.${hud.akLevel.coerceAtLeast(1)}"
    val ammoText = if (hud.infiniteAmmo) "∞" else "${hud.akAmmo}/${hud.akMaxAmmo}"
    val diffBg = if (hud.difficulty == DifficultyLevel.NIGHTMARE) Color(0xBB7F1D1D) else Color(0x990F172A)
    val diffBorder = if (hud.difficulty == DifficultyLevel.NIGHTMARE) NesMarioRed else Color(0x55FFFFFF)

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            // 1. Health Rule / HP Bar
            if (hud.settings.classicNoHpMode) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xD40A1428))
                        .border(0.9.dp, NesGold.copy(alpha = 0.78f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 7.dp, vertical = 3.dp)
                        .testTag("hud_classic_no_hp_badge"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "اصول کلاسیک • بدون HP",
                        style = MaterialTheme.typography.labelSmall,
                        color = NesGold,
                        fontSize = 8.sp
                    )
                    if (hud.armorStacks > 0) {
                        Text("+${hud.armorStacks} زره", style = MaterialTheme.typography.labelSmall, color = NesCyanDash, fontSize = 8.sp)
                    }
                }
            } else {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xD40A1428))
                        .border(0.9.dp, (if (hpRatio < 0.35f) NesMarioRed else LobbyEmeraldGlow).copy(alpha = 0.78f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 7.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = "HP ${hud.hp}/${hud.maxHp}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (hpRatio < 0.35f) NesMarioRed else Color(0xFF4ADE80),
                        fontSize = 8.sp
                    )
                    Box(
                        modifier = Modifier
                            .width(44.dp)
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(LobbySurface)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(hpRatio)
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        if (hpRatio < 0.35f) listOf(NesMarioRed, Color(0xFFF97316))
                                        else listOf(LobbyGreenBevel, Color(0xFF34D399))
                                    )
                                )
                        )
                    }
                    if (hud.armorStacks > 0) {
                        Text("+${hud.armorStacks} زره", style = MaterialTheme.typography.labelSmall, color = NesCyanDash, fontSize = 8.sp)
                    }
                }
            }

            // 2. Active Weapon Chip
            if (hud.hasAk47) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xD40A1428))
                        .border(0.9.dp, tierColor.copy(alpha = 0.82f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 7.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Image(
                        bitmap = PixelArtAssets.weaponFor(hud.weaponType, hud.akLevel.coerceAtLeast(1)).right,
                        contentDescription = null,
                        filterQuality = FilterQuality.None,
                        modifier = Modifier.size(width = 18.dp, height = 8.dp)
                    )
                    Text(
                        text = "${hud.weaponType.shortTag} $tierTag $ammoText",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (!hud.infiniteAmmo && hud.akAmmo <= 5) NesMarioRed else tierColor,
                        fontSize = 8.sp
                    )
                }
            }

            // 3. Element & Combo Clickable Chip
            val elemText = when {
                hud.activeCombo != null -> "ترکیب: ${hud.activeCombo.persianName}"
                hud.primaryElement != null -> "عنصر: ${hud.primaryElement.persianName}"
                else -> "عناصر +"
            }
            val elemColor = when {
                hud.activeCombo != null -> Color(hud.activeCombo.colorArgb)
                hud.primaryElement != null -> Color(hud.primaryElement.colorArgb)
                else -> NesCyanDash
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xD40A1428))
                    .border(0.9.dp, elemColor.copy(alpha = 0.78f), RoundedCornerShape(8.dp))
                    .clickable(onClick = onOpenElements)
                    .padding(horizontal = 7.dp, vertical = 3.dp)
                    .testTag("hud_element_chip")
            ) {
                Text(text = elemText, style = MaterialTheme.typography.labelSmall, color = elemColor, fontSize = 8.sp)
            }

            // 4. Difficulty Pill
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(9.dp))
                    .background(diffBg)
                    .border(1.dp, diffBorder, RoundedCornerShape(9.dp))
                    .padding(horizontal = 7.dp, vertical = 3.dp)
            ) {
                Text(
                    text = hud.difficulty.persianName,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (hud.difficulty == DifficultyLevel.NIGHTMARE) Color(0xFFFCA5A5) else NesTextWhite,
                    fontSize = 8.sp
                )
            }

            // 5. Conditional Active Buffs / Statuses
            if (hud.magicType != MagicType.NONE) {
                val mColor = Color(hud.magicType.colorArgb)
                HudMiniChip(text = "جادو: ${hud.magicType.persianName}", color = mColor, border = mColor.copy(alpha = 0.8f))
            }
            if (hud.inWater) {
                val oxRatio = (hud.oxygen / 100f).coerceIn(0f, 1f)
                HudMiniChip(
                    text = "اکسیژن ${hud.oxygen.toInt()}%",
                    color = if (oxRatio < 0.30f) Color(0xFFFCA5A5) else NesCyanDash,
                    border = if (oxRatio < 0.30f) NesMarioRed else NesCyanDash,
                    bg = Color(0xBB0C4A6E)
                )
            }
            if (hud.hasEnergyShield) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0x550284C7))
                        .border(1.dp, NesCyanDash, RoundedCornerShape(8.dp))
                        .padding(horizontal = 6.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(Icons.Filled.Shield, contentDescription = null, tint = NesCyanDash, modifier = Modifier.size(10.dp))
                    Text("سپر فعال", style = MaterialTheme.typography.labelSmall, color = NesCyanDash, fontSize = 8.sp)
                }
            }
            if (hud.isOverdriveActive) {
                HudMiniChip(
                    text = "⚡ اوج قدرت ×۲!",
                    color = NesGold,
                    border = NesGold,
                    bg = Color(0xCC991B1B),
                    modifier = Modifier.testTag("overdrive_active_pill")
                )
            }
            if (hud.isRageActive) {
                HudMiniChip(text = "خشم فعال!", color = Color(0xFFFDA4AF), border = Color(0xFFFB7185), bg = Color(0xCC7F1D1D))
            }
            if (hud.comboCount >= 2) {
                HudMiniChip(
                    text = "کمبو ×${hud.comboCount}",
                    color = NesGold,
                    border = Color(0xFFFB923C),
                    bg = Color(0xAA7C2D12),
                    modifier = Modifier.testTag("combo_pill")
                )
            }
            if (hud.hasSword) {
                HudMiniChip(text = "شمشیر ویژه", color = NesCyanDash, border = NesCyanDash)
            } else if (hud.mushroomStreak > 0) {
                HudMiniChip(text = "قارچ: ${hud.mushroomStreak}/۳", color = NesGold, border = NesGold.copy(alpha = 0.7f))
            }
            if (hud.ridingYoshi) {
                HudMiniChip(text = "سوار یوشی", color = Color(0xFF4ADE80), border = NesPipeGreen, bg = Color(0xAA14532D))
            }
            if (hud.hasFlyingLeaf) {
                HudMiniChip(text = "پرواز ${hud.flightEnergy.toInt()}%", color = NesGold, border = NesGold, bg = Color(0xAA422006))
            }
            if (hud.checkpointReached) {
                HudMiniChip(text = "چک‌پوینت ✓", color = Color(0xFF34D399), border = Color(0xFF34D399), bg = Color(0xAA064E3B))
            }
            if (hud.giantActive) {
                HudMiniChip(text = "غول‌پیکر", color = NesGold, border = Color(0xFFFB923C), bg = Color(0xAA7C2D12))
            }
            if (hud.invisibleActive) {
                HudMiniChip(text = "نامرئی", color = Color(0xFFE9D5FF), border = Color(0xFFA78BFA), bg = Color(0xAA312E81))
            }
            if (hud.multiJumpActive) {
                HudMiniChip(text = "چندپرش", color = NesCyanDash, border = NesCyanDash, bg = Color(0xAA0C4A6E))
            }
            if (hud.magnetActive) {
                HudMiniChip(text = "مغناطیس", color = NesGold, border = NesGold, bg = Color(0xAA422006))
            }
            if (hud.gameMode == GameMode.SURVIVAL) {
                HudMiniChip(text = "موج بقا: ${hud.survivalWave}", color = NesGold, border = NesGold, bg = Color(0xAA7F1D1D))
            }
            if (!hud.activeQuestTitle.isNullOrEmpty()) {
                HudMiniChip(
                    text = "${hud.activeQuestTitle} (${hud.activeQuestProgress ?: ""})",
                    color = Color(0xFFC7D2FE),
                    border = Color(0xFF818CF8),
                    bg = Color(0xAA1E1B4B)
                )
            }
        }
    }
}

@Composable
private fun HudMiniChip(
    text: String,
    color: Color,
    border: Color,
    bg: Color = Color(0xCC0A1428),
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(8.dp))
            .padding(horizontal = 6.dp, vertical = 3.dp)
    ) {
        Text(text = text, style = MaterialTheme.typography.labelSmall, color = color, fontSize = 8.sp)
    }
}

@Composable
private fun WorldIntroOverlay(hud: HudSnapshot) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(NesBlack),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "مرحله ${hud.world}-${hud.stage}",
                    style = MaterialTheme.typography.titleLarge,
                    color = NesTextWhite,
                    fontSize = 20.sp
                )
                if (hud.levelName.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = hud.levelName,
                        style = MaterialTheme.typography.labelLarge,
                        color = NesCyanDash,
                        fontSize = 12.sp
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        bitmap = PixelArtAssets.forCharacter(hud.character, hud.customConfig).smallIdle.right,
                        contentDescription = null,
                        filterQuality = FilterQuality.None,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "${hud.character.persianName}  ×  ${hud.lives}",
                        style = MaterialTheme.typography.titleMedium,
                        color = NesGold,
                        fontSize = 15.sp
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "${hud.difficulty.persianName} • ${hud.difficulty.persianDesc}",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (hud.difficulty == DifficultyLevel.NIGHTMARE) NesMarioRed else NesGold,
                    fontSize = 10.sp
                )
            }
        }
    }
}

@Composable
private fun PauseOverlay(
    hud: HudSnapshot,
    onResume: () -> Unit,
    onOpenBag: () -> Unit,
    onRestart: () -> Unit,
    onOpenSettings: () -> Unit,
    onQuit: () -> Unit
) {
    val bagCount = hud.progression.inventory.values.sum()
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xDC03060E)),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .padding(14.dp)
                    .widthIn(max = 356.dp)
                    .shadow(18.dp, RoundedCornerShape(24.dp), ambientColor = NesCyanDash.copy(alpha = 0.35f))
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.verticalGradient(listOf(LobbySurfaceCard, LobbyDockSurface))
                    )
                    .border(
                        1.8.dp,
                        Brush.linearGradient(listOf(NesGold.copy(alpha = 0.9f), NesCyanDash.copy(alpha = 0.85f))),
                        RoundedCornerShape(24.dp)
                    )
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Header Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(NesGold.copy(alpha = 0.16f))
                                .border(1.2.dp, NesGold, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.Pause, contentDescription = null, tint = NesGold, modifier = Modifier.size(19.dp))
                        }
                        Column {
                            Text(
                                text = stringResource(R.string.pause_title),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = NesGold,
                                fontSize = 15.sp
                            )
                            Text(
                                text = "مرحله ${hud.world}-${hud.stage} • ${hud.character.persianName}",
                                style = MaterialTheme.typography.labelSmall,
                                color = NesTextMuted,
                                fontSize = 9.5.sp
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(9.dp))
                            .background(LobbyBgDeep)
                            .border(1.dp, LobbyBorderCrisp, RoundedCornerShape(9.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = hud.difficulty.persianName,
                            style = MaterialTheme.typography.labelSmall,
                            color = NesCyanDash,
                            fontSize = 9.sp
                        )
                    }
                }

                // Hero Resume CTA
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .shadow(8.dp, RoundedCornerShape(14.dp), ambientColor = NesPipeGreen.copy(alpha = 0.5f))
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            Brush.horizontalGradient(listOf(LobbyGreenBevel, NesPipeGreen))
                        )
                        .border(1.4.dp, Color(0xFF6EE7B7), RoundedCornerShape(14.dp))
                        .clickable(onClick = onResume)
                        .testTag("pause_resume_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = NesTextWhite, modifier = Modifier.size(20.dp))
                        Text(
                            text = stringResource(R.string.pause_resume),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = NesTextWhite,
                            fontSize = 14.sp
                        )
                    }
                }

                // 2x2 Action Grid
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PauseGridActionButton(
                        label = if (bagCount > 0) "کیف آیتم‌ها ($bagCount)" else "کیف آیتم‌ها",
                        icon = Icons.Filled.Backpack,
                        accent = NesGold,
                        onClick = onOpenBag,
                        modifier = Modifier.weight(1f).testTag("pause_bag_button")
                    )
                    PauseGridActionButton(
                        label = stringResource(R.string.pause_options),
                        icon = Icons.Filled.Settings,
                        accent = NesCyanDash,
                        onClick = onOpenSettings,
                        modifier = Modifier.weight(1f).testTag("pause_options_button")
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PauseGridActionButton(
                        label = stringResource(R.string.pause_restart),
                        icon = Icons.Filled.Refresh,
                        accent = Color(0xFFFB923C),
                        onClick = onRestart,
                        modifier = Modifier.weight(1f).testTag("pause_restart_button")
                    )
                    PauseGridActionButton(
                        label = stringResource(R.string.pause_quit),
                        icon = Icons.Filled.Home,
                        accent = Color(0xFFFCA5A5),
                        onClick = onQuit,
                        modifier = Modifier.weight(1f).testTag("pause_quit_button")
                    )
                }
            }
        }
    }
}

@Composable
private fun PauseGridActionButton(
    label: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .height(52.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(
                Brush.verticalGradient(listOf(LobbySurface, LobbyBgDeep))
            )
            .border(1.3.dp, accent.copy(alpha = 0.65f), RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(accent.copy(alpha = 0.16f))
                .border(1.dp, accent.copy(alpha = 0.6f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(15.dp))
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = NesTextWhite,
            fontSize = 10.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun OptionsDialogOverlay(
    settings: GameSettings,
    deviceMaxRefreshHz: Int,
    onUpdateSettings: (GameSettings) -> Unit,
    onClose: () -> Unit
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xDC03060E))
                .clickable(onClick = onClose),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .padding(14.dp)
                    .widthIn(max = 396.dp)
                    .shadow(16.dp, RoundedCornerShape(22.dp), ambientColor = NesCyanDash.copy(alpha = 0.3f))
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.verticalGradient(listOf(LobbySurfaceCard, LobbyDockSurface))
                    )
                    .border(1.8.dp, NesCyanDash.copy(alpha = 0.85f), RoundedCornerShape(22.dp))
                    .clickable(enabled = false) {}
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(NesCyanDash.copy(alpha = 0.16f))
                                .border(1.dp, NesCyanDash, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.Tune, contentDescription = null, tint = NesCyanDash, modifier = Modifier.size(18.dp))
                        }
                        Text(
                            text = stringResource(R.string.options_title),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = NesGold,
                            fontSize = 15.sp
                        )
                    }
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                    ) {
                        Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.options_close), tint = NesTextMuted)
                    }
                }

                UiModeSelectorSection(
                    selectedMode = settings.uiExperienceMode,
                    onSelectMode = { mode -> onUpdateSettings(settings.copy(uiExperienceMode = mode)) }
                )

                FpsSelectorSection(
                    selectedFps = settings.fpsTarget,
                    deviceMaxRefreshHz = deviceMaxRefreshHz,
                    onSelectFps = { fps -> onUpdateSettings(settings.copy(fpsTarget = fps)) }
                )

                Text(
                    text = stringResource(R.string.options_control_style),
                    style = MaterialTheme.typography.labelSmall,
                    color = NesTextMuted
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ControlStyleChip(
                        label = stringResource(R.string.options_classic_arcade),
                        selected = settings.controlStyle == ControlStyle.CLASSIC_ARCADE,
                        onClick = { onUpdateSettings(settings.copy(controlStyle = ControlStyle.CLASSIC_ARCADE)) },
                        modifier = Modifier.weight(1f).testTag("opt_classic_arcade")
                    )
                    ControlStyleChip(
                        label = stringResource(R.string.options_joystick),
                        selected = settings.controlStyle == ControlStyle.JOYSTICK,
                        onClick = { onUpdateSettings(settings.copy(controlStyle = ControlStyle.JOYSTICK)) },
                        modifier = Modifier.weight(1f).testTag("opt_joystick")
                    )
                    ControlStyleChip(
                        label = stringResource(R.string.options_dpad),
                        selected = settings.controlStyle == ControlStyle.DPAD,
                        onClick = { onUpdateSettings(settings.copy(controlStyle = ControlStyle.DPAD)) },
                        modifier = Modifier.weight(1f).testTag("opt_dpad")
                    )
                }

                SettingSwitchRow(
                    label = stringResource(R.string.options_classic_no_hp),
                    checked = settings.classicNoHpMode,
                    onCheckedChange = { onUpdateSettings(settings.copy(classicNoHpMode = it)) },
                    testTag = "opt_classic_no_hp"
                )
                SettingSwitchRow(
                    label = stringResource(R.string.options_unexpected_events),
                    checked = settings.unexpectedEventsEnabled,
                    onCheckedChange = { onUpdateSettings(settings.copy(unexpectedEventsEnabled = it)) },
                    testTag = "opt_unexpected_events"
                )
                SettingSwitchRow(
                    label = stringResource(R.string.options_double_jump),
                    checked = settings.doubleJumpEnabled,
                    onCheckedChange = { onUpdateSettings(settings.copy(doubleJumpEnabled = it)) },
                    testTag = "opt_double_jump"
                )
                SettingSwitchRow(
                    label = stringResource(R.string.options_magnet),
                    checked = settings.coinMagnetEnabled,
                    onCheckedChange = { onUpdateSettings(settings.copy(coinMagnetEnabled = it)) },
                    testTag = "opt_magnet"
                )
                SettingSwitchRow(
                    label = stringResource(R.string.options_shake),
                    checked = settings.screenShakeEnabled,
                    onCheckedChange = { onUpdateSettings(settings.copy(screenShakeEnabled = it)) },
                    testTag = "opt_shake"
                )
                SettingSwitchRow(
                    label = stringResource(R.string.options_dmg_numbers),
                    checked = settings.damageNumbersEnabled,
                    onCheckedChange = { onUpdateSettings(settings.copy(damageNumbersEnabled = it)) },
                    testTag = "opt_dmg_numbers"
                )
                SettingSwitchRow(
                    label = stringResource(R.string.options_weather),
                    checked = settings.weatherEnabled,
                    onCheckedChange = { onUpdateSettings(settings.copy(weatherEnabled = it)) },
                    testTag = "opt_weather"
                )
                SettingSwitchRow(
                    label = stringResource(R.string.options_music),
                    checked = settings.musicEnabled,
                    onCheckedChange = { onUpdateSettings(settings.copy(musicEnabled = it)) },
                    testTag = "opt_music"
                )
                SettingSwitchRow(
                    label = stringResource(R.string.options_sfx),
                    checked = settings.sfxEnabled,
                    onCheckedChange = { onUpdateSettings(settings.copy(sfxEnabled = it)) },
                    testTag = "opt_sfx"
                )
                SettingSwitchRow(
                    label = stringResource(R.string.options_tts),
                    checked = settings.ttsEnabled,
                    onCheckedChange = { onUpdateSettings(settings.copy(ttsEnabled = it)) },
                    testTag = "opt_tts"
                )
                SettingSwitchRow(
                    label = stringResource(R.string.options_companion),
                    checked = settings.aiCompanionEnabled,
                    onCheckedChange = { onUpdateSettings(settings.copy(aiCompanionEnabled = it)) },
                    testTag = "opt_companion"
                )
                SettingSwitchRow(
                    label = stringResource(R.string.options_haptic),
                    checked = settings.hapticEnabled,
                    onCheckedChange = { onUpdateSettings(settings.copy(hapticEnabled = it)) },
                    testTag = "opt_haptic"
                )
                VolumeSliderRow(
                    label = "بلندی موسیقی (${(settings.musicVolume * 100).toInt()}%)",
                    value = settings.musicVolume,
                    onValueChange = { onUpdateSettings(settings.copy(musicVolume = it)) },
                    testTag = "slider_music_volume"
                )
                VolumeSliderRow(
                    label = "بلندی افکت صوتی (${(settings.sfxVolume * 100).toInt()}%)",
                    value = settings.sfxVolume,
                    onValueChange = { onUpdateSettings(settings.copy(sfxVolume = it)) },
                    testTag = "slider_sfx_volume"
                )
                VolumeSliderRow(
                    label = "بلندی دوبله فارسی (${(settings.voiceVolume * 100).toInt()}%)",
                    value = settings.voiceVolume,
                    onValueChange = { onUpdateSettings(settings.copy(voiceVolume = it)) },
                    testTag = "slider_voice_volume"
                )

                Button(
                    onClick = onClose,
                    colors = ButtonDefaults.buttonColors(containerColor = NesCyanDash, contentColor = NesBlack),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("options_close_button")
                ) {
                    Text(stringResource(R.string.options_close), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun VolumeSliderRow(
    label: String,
    value: Float,
    onValueChange: (Float) -> Unit,
    testTag: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(LobbyBgDeep)
            .border(1.dp, LobbyBorderCrisp, RoundedCornerShape(14.dp))
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = NesTextWhite, fontSize = 10.sp)
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = 0f..1f,
            colors = SliderDefaults.colors(
                thumbColor = NesCyanDash,
                activeTrackColor = NesPipeGreen,
                inactiveTrackColor = LobbySurfaceHigh
            ),
            modifier = Modifier.testTag(testTag)
        )
    }
}

@Composable
private fun ControlStyleChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) NesCyanDash.copy(alpha = 0.2f) else LobbyBgDeep)
            .border(1.5.dp, if (selected) NesCyanDash else LobbyBorderCrisp, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            color = if (selected) NesCyanDash else NesTextWhite,
            fontSize = 9.5.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun SettingSwitchRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(LobbyBgDeep)
            .border(1.dp, if (checked) NesPipeGreen.copy(alpha = 0.45f) else LobbyBorderCrisp, RoundedCornerShape(14.dp))
            .padding(horizontal = 12.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = NesTextWhite,
            fontSize = 11.5.sp
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = NesTextWhite,
                checkedTrackColor = NesPipeGreen,
                uncheckedTrackColor = LobbySurfaceHigh
            ),
            modifier = Modifier.testTag(testTag)
        )
    }
}

@Composable
private fun GameOverOverlay(isTimeUp: Boolean) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Box(
            modifier = Modifier.fillMaxSize().background(NesBlack),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stringResource(if (isTimeUp) R.string.time_up else R.string.game_over),
                style = MaterialTheme.typography.titleLarge,
                color = NesMarioRed,
                fontSize = 20.sp
            )
        }
    }
}

@Composable
private fun CastleBannerMessage(message: String) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Box(
            modifier = Modifier.fillMaxSize().padding(top = 60.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.titleMedium,
                color = NesGold,
                textAlign = TextAlign.Center,
                fontSize = 14.sp
            )
        }
    }
}

@Composable
private fun VictoryOverlay(
    score: Int,
    onPlayAgain: () -> Unit,
    onTitle: () -> Unit
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Box(
            modifier = Modifier.fillMaxSize().background(Color(0xDD000000)),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(20.dp)
            ) {
                Text(
                    text = stringResource(R.string.victory_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = NesGold,
                    textAlign = TextAlign.Center,
                    fontSize = 18.sp
                )
                Text(
                    text = stringResource(R.string.victory_subtitle),
                    style = MaterialTheme.typography.labelLarge,
                    color = NesTextWhite,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "امتیاز نهایی: $score",
                    style = MaterialTheme.typography.titleMedium,
                    color = NesPipeGreen,
                    fontSize = 15.sp
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(
                        onClick = onPlayAgain,
                        colors = ButtonDefaults.buttonColors(containerColor = NesMarioRed),
                        modifier = Modifier.height(48.dp).testTag("victory_play_again")
                    ) {
                        Text(stringResource(R.string.play_again), style = MaterialTheme.typography.labelLarge, color = NesTextWhite)
                    }
                    OutlinedButton(
                        onClick = onTitle,
                        modifier = Modifier.height(48.dp).testTag("victory_title_button")
                    ) {
                        Text(stringResource(R.string.pause_quit), style = MaterialTheme.typography.labelLarge, color = NesTextWhite)
                    }
                }
            }
        }
    }
}
