package com.example.game.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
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
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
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
import com.example.game.model.AK47_MAG_SIZE
import com.example.game.model.ControlStyle
import com.example.game.model.GamePhase
import com.example.game.model.GameSettings
import com.example.game.model.HudSnapshot
import com.example.game.model.PlayableCharacter
import com.example.game.sprites.PixelArtAssets
import com.example.ui.theme.NesAmber
import com.example.ui.theme.NesBlack
import com.example.ui.theme.NesBrickOrange
import com.example.ui.theme.NesConsoleBezel
import com.example.ui.theme.NesConsoleDark
import com.example.ui.theme.NesConsolePanel
import com.example.ui.theme.NesCyanDash
import com.example.ui.theme.NesGold
import com.example.ui.theme.NesMarioRed
import com.example.ui.theme.NesPipeGreen
import com.example.ui.theme.NesPurplePeach
import com.example.ui.theme.NesTextMuted
import com.example.ui.theme.NesTextWhite
import com.example.ui.theme.PixelFontFamily
import kotlinx.coroutines.isActive

@Composable
fun GameScreen(viewModel: GameViewModel) {
    val hud by viewModel.hud.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current
    val focusRequester = remember { FocusRequester() }
    var showSettingsModal by remember { mutableStateOf(false) }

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

    BackHandler(enabled = showSettingsModal || hud.phase != GamePhase.TITLE) {
        when {
            showSettingsModal -> showSettingsModal = false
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
                        Key.P, Key.Escape -> {
                            if (isDown && (hud.phase == GamePhase.PLAYING || hud.phase == GamePhase.PAUSED)) {
                                viewModel.togglePause()
                            }
                            true
                        }
                        Key.Enter -> {
                            if (isDown && hud.phase == GamePhase.TITLE) viewModel.startGame()
                            true
                        }
                        else -> false
                    }
                }
        ) {
            val isLandscape = maxWidth > maxHeight
            val isMuted = !hud.settings.musicEnabled && !hud.settings.sfxEnabled

            if (isLandscape) {
                Box(modifier = Modifier.fillMaxSize()) {
                    GameViewportContainer(
                        viewModel = viewModel,
                        hud = hud,
                        isLandscape = true,
                        onOpenSettings = { showSettingsModal = true },
                        modifier = Modifier.fillMaxSize()
                    )

                    Row(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .windowInsetsPadding(WindowInsets.statusBars)
                            .padding(top = 6.dp, end = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IconButton(
                            onClick = viewModel::toggleQuickMute,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Color(0x88000000))
                                .testTag("btn_sound")
                        ) {
                            Icon(
                                imageVector = if (isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = stringResource(R.string.cd_btn_sound),
                                tint = if (isMuted) NesTextMuted else NesGold
                            )
                        }
                        IconButton(
                            onClick = { showSettingsModal = true },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Color(0x88000000))
                                .testTag("btn_settings")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Settings,
                                contentDescription = stringResource(R.string.cd_btn_settings),
                                tint = NesCyanDash
                            )
                        }
                        if (hud.phase == GamePhase.PLAYING || hud.phase == GamePhase.PAUSED) {
                            IconButton(
                                onClick = viewModel::togglePause,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(Color(0x88000000))
                                    .testTag("btn_pause")
                            ) {
                                Icon(
                                    imageVector = if (hud.phase == GamePhase.PAUSED) Icons.Filled.PlayArrow else Icons.Filled.Pause,
                                    contentDescription = stringResource(R.string.cd_btn_pause),
                                    tint = NesTextWhite
                                )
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
                            ModernActionCluster(
                                hasAk47 = hud.hasAk47,
                                akLevel = hud.akLevel,
                                akAmmo = hud.akAmmo,
                                akMaxAmmo = hud.akMaxAmmo,
                                akReloadProgress = hud.akReloadProgress,
                                dashReadyRatio = hud.dashReadyRatio,
                                hapticEnabled = hud.settings.hapticEnabled,
                                onActionChanged = viewModel::setTouchActions,
                                translucent = true
                            )
                        }
                    }
                }
            } else {
                // PORTRAIT HANDHELD MODE: Sleek Bezel Screen Top + Modern Touch Controller Deck Bottom
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color(0xFF131824), NesConsoleDark)
                            )
                        )
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(0.56f)
                            .windowInsetsPadding(WindowInsets.statusBars)
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(NesBlack)
                            .border(2.5.dp, NesConsoleBezel, RoundedCornerShape(18.dp))
                    ) {
                        GameViewportContainer(
                            viewModel = viewModel,
                            hud = hud,
                            isLandscape = false,
                            onOpenSettings = { showSettingsModal = true },
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(0.44f)
                            .windowInsetsPadding(WindowInsets.navigationBars)
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        ConsoleSystemButtons(
                            isPaused = hud.phase == GamePhase.PAUSED,
                            isMuted = isMuted,
                            onTogglePause = viewModel::togglePause,
                            onToggleMute = viewModel::toggleQuickMute,
                            onRestart = viewModel::restartStage,
                            onOpenSettings = { showSettingsModal = true }
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .padding(bottom = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            MovementPadSwitcher(
                                style = hud.settings.controlStyle,
                                hapticEnabled = hud.settings.hapticEnabled,
                                translucent = false,
                                padSize = 148.dp,
                                onDirectionChanged = viewModel::setTouchDirection
                            )
                            ModernActionCluster(
                                hasAk47 = hud.hasAk47,
                                akLevel = hud.akLevel,
                                akAmmo = hud.akAmmo,
                                akMaxAmmo = hud.akMaxAmmo,
                                akReloadProgress = hud.akReloadProgress,
                                dashReadyRatio = hud.dashReadyRatio,
                                hapticEnabled = hud.settings.hapticEnabled,
                                onActionChanged = viewModel::setTouchActions,
                                translucent = false
                            )
                        }
                    }
                }
            }

            if (showSettingsModal) {
                OptionsDialogOverlay(
                    settings = hud.settings,
                    onUpdateSettings = viewModel::updateSettings,
                    onClose = { showSettingsModal = false }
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
    if (style == ControlStyle.JOYSTICK) {
        ModernTouchJoystick(
            onDirectionChanged = onDirectionChanged,
            hapticEnabled = hapticEnabled,
            translucent = translucent,
            padSize = padSize
        )
    } else {
        NesDPad(
            onDirectionChanged = onDirectionChanged,
            hapticEnabled = hapticEnabled,
            translucent = translucent,
            padSize = padSize
        )
    }
}

@Composable
private fun GameViewportContainer(
    viewModel: GameViewModel,
    hud: HudSnapshot,
    isLandscape: Boolean,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier) {
        GameCanvas(
            engine = viewModel.engine,
            renderTick = hud.renderTick,
            onViewportWorldWidthChanged = viewModel::updateViewportWidth,
            modifier = Modifier.fillMaxSize()
        )

        // Persian Top HUD + AK-47 Ammo Pill
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .then(if (isLandscape) Modifier.windowInsetsPadding(WindowInsets.statusBars) else Modifier)
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            PersianTopHud(hud = hud)

            if (hud.hasAk47 && hud.phase == GamePhase.PLAYING) {
                Spacer(modifier = Modifier.height(6.dp))
                Ak47StatusBadge(
                    level = hud.akLevel,
                    ammo = hud.akAmmo,
                    maxAmmo = hud.akMaxAmmo,
                    reloadProgress = hud.akReloadProgress
                )
            }
        }

        when (hud.phase) {
            GamePhase.TITLE -> {
                TitleScreenOverlay(
                    hud = hud,
                    onSelectStage = viewModel::selectStartStage,
                    onSelectCharacter = viewModel::selectCharacter,
                    onStartGame = viewModel::startGame,
                    onOpenSettings = onOpenSettings
                )
            }
            GamePhase.WORLD_INTRO -> WorldIntroOverlay(hud = hud)
            GamePhase.PAUSED -> {
                PauseOverlay(
                    onResume = viewModel::togglePause,
                    onRestart = viewModel::restartStage,
                    onOpenSettings = onOpenSettings,
                    onQuit = viewModel::quitToTitle
                )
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
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0x66090D16))
                .padding(horizontal = 10.dp, vertical = 5.dp),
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

            HudColumn(label = stringResource(R.string.hud_world), value = "${hud.world}-${hud.stage}")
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
private fun Ak47StatusBadge(level: Int, ammo: Int, maxAmmo: Int, reloadProgress: Float) {
    val tierColor = when (level) {
        2 -> NesGold
        3 -> NesCyanDash
        4 -> Color(0xFFFB7185)
        else -> NesAmber
    }
    val tierTag = if (level >= 4) "MAX" else "LV.$level"
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xAA0F172A))
            .border(1.dp, tierColor.copy(alpha = 0.85f), RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Image(
            bitmap = PixelArtAssets.ak47ForLevel(level).right,
            contentDescription = null,
            filterQuality = FilterQuality.None,
            modifier = Modifier.size(width = 24.dp, height = 10.dp)
        )
        Text(
            text = if (reloadProgress > 0f) "خشاب‌گذاری..." else "AK-47 $tierTag  $ammo/$maxAmmo",
            style = MaterialTheme.typography.labelSmall,
            color = if (reloadProgress > 0f) NesCyanDash else tierColor,
            fontSize = 9.sp
        )
    }
}

@Composable
private fun TitleScreenOverlay(
    hud: HudSnapshot,
    onSelectStage: (Int) -> Unit,
    onSelectCharacter: (PlayableCharacter) -> Unit,
    onStartGame: () -> Unit,
    onOpenSettings: () -> Unit
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 48.dp, bottom = 8.dp, start = 10.dp, end = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .widthIn(max = 460.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // Title Plaque
                Box(
                    modifier = Modifier
                        .shadow(8.dp, RoundedCornerShape(12.dp))
                        .background(
                            Brush.linearGradient(listOf(NesBrickOrange, Color(0xFFB91C1C))),
                            RoundedCornerShape(12.dp)
                        )
                        .border(2.dp, Color(0xFFFDE68A), RoundedCornerShape(12.dp))
                        .padding(horizontal = 18.dp, vertical = 8.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = stringResource(R.string.title_main),
                            style = MaterialTheme.typography.titleLarge,
                            color = NesTextWhite,
                            fontSize = 18.sp,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "${stringResource(R.string.title_top_score)}: ${hud.topScore}",
                            style = MaterialTheme.typography.labelSmall,
                            color = NesGold,
                            fontSize = 10.sp
                        )
                    }
                }

                // Character Selector Cards
                Text(
                    text = stringResource(R.string.title_select_char),
                    style = MaterialTheme.typography.labelSmall,
                    color = NesTextWhite,
                    fontSize = 10.sp
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)
                ) {
                    PlayableCharacter.entries.forEach { character ->
                        val selected = hud.character == character
                        val sprite = PixelArtAssets.forCharacter(character).smallIdle.right
                        val accent = when (character) {
                            PlayableCharacter.MARIO -> NesMarioRed
                            PlayableCharacter.LUIGI -> NesPipeGreen
                            PlayableCharacter.TOAD -> NesCyanDash
                            PlayableCharacter.PEACH -> NesPurplePeach
                        }
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (selected) Color(0xEE1E293B) else Color(0xAA0F172A))
                                .border(
                                    width = if (selected) 2.dp else 1.dp,
                                    color = if (selected) accent else Color(0x44FFFFFF),
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable { onSelectCharacter(character) }
                                .padding(vertical = 6.dp, horizontal = 3.dp)
                                .testTag("char_card_${character.name.lowercase()}")
                        ) {
                            Image(
                                bitmap = sprite,
                                contentDescription = character.persianName,
                                filterQuality = FilterQuality.None,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = character.persianName,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) accent else NesTextWhite,
                                fontSize = 9.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = character.persianTrait,
                                style = MaterialTheme.typography.labelSmall,
                                color = NesTextMuted,
                                fontSize = 7.sp,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // World Stage Chips (1-1 .. 1-4)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    for (st in 1..4) {
                        val selected = hud.selectedStartStage == st
                        Box(
                            modifier = Modifier
                                .height(36.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (selected) NesGold else Color(0xCC1E293B))
                                .border(1.5.dp, if (selected) NesTextWhite else Color(0x55FFFFFF), RoundedCornerShape(8.dp))
                                .clickable { onSelectStage(st) }
                                .padding(horizontal = 12.dp)
                                .testTag("world_chip_$st"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "مرحله $st",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) NesBlack else NesTextWhite,
                                fontSize = 10.sp
                            )
                        }
                    }
                }

                // Start + Settings Buttons
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = onStartGame,
                        colors = ButtonDefaults.buttonColors(containerColor = NesPipeGreen, contentColor = NesTextWhite),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("start_game_button")
                    ) {
                        Image(
                            bitmap = PixelArtAssets.superMushroom,
                            contentDescription = null,
                            filterQuality = FilterQuality.None,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.title_start_game),
                            style = MaterialTheme.typography.titleMedium,
                            fontSize = 13.sp
                        )
                    }

                    OutlinedButton(
                        onClick = onOpenSettings,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .background(Color(0x990F172A), RoundedCornerShape(10.dp))
                            .testTag("title_options_button")
                    ) {
                        Icon(Icons.Filled.Settings, contentDescription = null, tint = NesCyanDash, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.title_options),
                            style = MaterialTheme.typography.labelLarge,
                            color = NesTextWhite
                        )
                    }
                }
            }
        }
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
                Spacer(modifier = Modifier.height(16.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        bitmap = PixelArtAssets.forCharacter(hud.character).smallIdle.right,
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
                    text = "نکته: با خوردن اولین قارچ، اسلحه AK-47 باز می‌شود!",
                    style = MaterialTheme.typography.labelSmall,
                    color = NesCyanDash,
                    fontSize = 10.sp
                )
            }
        }
    }
}

@Composable
private fun PauseOverlay(
    onResume: () -> Unit,
    onRestart: () -> Unit,
    onOpenSettings: () -> Unit,
    onQuit: () -> Unit
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xCC000000)),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 290.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(NesConsolePanel)
                    .border(2.dp, NesGold, RoundedCornerShape(14.dp))
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = stringResource(R.string.pause_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = NesGold,
                    fontSize = 16.sp
                )

                Button(
                    onClick = onResume,
                    colors = ButtonDefaults.buttonColors(containerColor = NesPipeGreen),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("pause_resume_button")
                ) {
                    Text(stringResource(R.string.pause_resume), style = MaterialTheme.typography.labelLarge, color = NesTextWhite)
                }

                OutlinedButton(
                    onClick = onOpenSettings,
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("pause_options_button")
                ) {
                    Text(stringResource(R.string.pause_options), style = MaterialTheme.typography.labelLarge, color = NesCyanDash)
                }

                OutlinedButton(
                    onClick = onRestart,
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("pause_restart_button")
                ) {
                    Text(stringResource(R.string.pause_restart), style = MaterialTheme.typography.labelLarge, color = NesTextWhite)
                }

                OutlinedButton(
                    onClick = onQuit,
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("pause_quit_button")
                ) {
                    Text(stringResource(R.string.pause_quit), style = MaterialTheme.typography.labelLarge, color = NesTextMuted)
                }
            }
        }
    }
}

@Composable
private fun OptionsDialogOverlay(
    settings: GameSettings,
    onUpdateSettings: (GameSettings) -> Unit,
    onClose: () -> Unit
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xCC000000))
                .clickable(onClick = onClose),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .widthIn(max = 380.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(NesConsolePanel)
                    .border(2.dp, NesCyanDash, RoundedCornerShape(16.dp))
                    .clickable(enabled = false) {}
                    .padding(18.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = stringResource(R.string.options_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = NesGold,
                    fontSize = 15.sp
                )

                Text(
                    text = stringResource(R.string.options_control_style),
                    style = MaterialTheme.typography.labelSmall,
                    color = NesTextMuted
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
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
                    label = stringResource(R.string.options_haptic),
                    checked = settings.hapticEnabled,
                    onCheckedChange = { onUpdateSettings(settings.copy(hapticEnabled = it)) },
                    testTag = "opt_haptic"
                )

                Button(
                    onClick = onClose,
                    colors = ButtonDefaults.buttonColors(containerColor = NesCyanDash, contentColor = NesBlack),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("options_close_button")
                ) {
                    Text(stringResource(R.string.options_close), style = MaterialTheme.typography.labelLarge)
                }
            }
        }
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
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) NesCyanDash.copy(alpha = 0.22f) else NesConsoleDark)
            .border(1.5.dp, if (selected) NesCyanDash else NesConsoleBezel, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) NesCyanDash else NesTextWhite,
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
            .clip(RoundedCornerShape(10.dp))
            .background(NesConsoleDark)
            .padding(horizontal = 12.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = NesTextWhite,
            fontSize = 12.sp
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = NesTextWhite, checkedTrackColor = NesPipeGreen),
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
