package com.example.game.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import com.example.game.audio.ChiptuneEngine
import com.example.game.engine.GameEngine
import com.example.game.model.ControlStyle
import com.example.game.model.GamePhase
import com.example.game.model.GameSettings
import com.example.game.model.HudSnapshot
import com.example.game.model.InputState
import com.example.game.model.PlayableCharacter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences("super_mario_prefs", Context.MODE_PRIVATE)
    private val audioEngine = ChiptuneEngine()

    val engine = GameEngine(audioEngine) { newTop ->
        prefs.edit().putInt("top_score", newTop).apply()
    }

    private val _hud = MutableStateFlow(HudSnapshot())
    val hud: StateFlow<HudSnapshot> = _hud.asStateFlow()

    @Volatile
    private var touchInput = InputState()

    @Volatile
    private var keyInput = InputState()

    private var accumulator = 0f
    private var tickCounter = 0L

    init {
        engine.topScore = prefs.getInt("top_score", 0)
        val savedCharName = prefs.getString("selected_character", PlayableCharacter.MARIO.name)
        val savedChar = PlayableCharacter.entries.firstOrNull { it.name == savedCharName } ?: PlayableCharacter.MARIO
        engine.selectCharacter(savedChar)

        val savedStyle = prefs.getString("control_style", ControlStyle.JOYSTICK.name)
        val loadedSettings = GameSettings(
            controlStyle = ControlStyle.entries.firstOrNull { it.name == savedStyle } ?: ControlStyle.JOYSTICK,
            doubleJumpEnabled = prefs.getBoolean("double_jump", true),
            coinMagnetEnabled = prefs.getBoolean("coin_magnet", false),
            musicEnabled = prefs.getBoolean("music_enabled", true),
            sfxEnabled = prefs.getBoolean("sfx_enabled", true),
            hapticEnabled = prefs.getBoolean("haptic_enabled", true)
        )
        engine.updateSettings(loadedSettings)
        audioEngine.start()
        emitHud()
    }

    fun setTouchDirection(
        left: Boolean = false,
        right: Boolean = false,
        down: Boolean = false,
        analogX: Float = 0f
    ) {
        touchInput = touchInput.copy(left = left, right = right, down = down, analogX = analogX)
    }

    fun setTouchActions(
        runFireHeld: Boolean = touchInput.runFireHeld,
        jumpHeld: Boolean = touchInput.jumpHeld,
        dashHeld: Boolean = touchInput.dashHeld
    ) {
        touchInput = touchInput.copy(runFireHeld = runFireHeld, jumpHeld = jumpHeld, dashHeld = dashHeld)
    }

    fun setKeyInput(updater: (InputState) -> InputState) {
        keyInput = updater(keyInput)
    }

    fun startGame() {
        engine.startNewGame(engine.selectedStartStage)
        emitHud()
    }

    fun selectStartStage(stage: Int) {
        engine.selectStartStage(stage)
        emitHud()
    }

    fun selectCharacter(character: PlayableCharacter) {
        engine.selectCharacter(character)
        prefs.edit().putString("selected_character", character.name).apply()
        emitHud()
    }

    fun updateSettings(newSettings: GameSettings) {
        engine.updateSettings(newSettings)
        prefs.edit()
            .putString("control_style", newSettings.controlStyle.name)
            .putBoolean("double_jump", newSettings.doubleJumpEnabled)
            .putBoolean("coin_magnet", newSettings.coinMagnetEnabled)
            .putBoolean("music_enabled", newSettings.musicEnabled)
            .putBoolean("sfx_enabled", newSettings.sfxEnabled)
            .putBoolean("haptic_enabled", newSettings.hapticEnabled)
            .apply()
        emitHud()
    }

    fun toggleQuickMute() {
        val currentlyMuted = !engine.settings.musicEnabled && !engine.settings.sfxEnabled
        updateSettings(
            engine.settings.copy(
                musicEnabled = currentlyMuted,
                sfxEnabled = currentlyMuted
            )
        )
    }

    fun togglePause() {
        engine.togglePause()
        emitHud()
    }

    fun restartStage() {
        engine.restartCurrentStage()
        emitHud()
    }

    fun quitToTitle() {
        engine.quitToTitle()
        emitHud()
    }

    fun onAppBackgrounded() {
        audioEngine.setPaused(true)
        if (engine.phase == GamePhase.PLAYING) {
            engine.togglePause()
            emitHud()
        }
    }

    fun onAppForegrounded() {
        if (engine.phase == GamePhase.PLAYING) {
            audioEngine.setPaused(false)
        }
    }

    fun stepFrame(deltaSeconds: Float) {
        val mergedAnalog = if (kotlin.math.abs(touchInput.analogX) > 0.05f) {
            touchInput.analogX
        } else when {
            keyInput.left && !keyInput.right -> -1f
            keyInput.right && !keyInput.left -> 1f
            else -> 0f
        }
        val merged = InputState(
            left = touchInput.left || keyInput.left,
            right = touchInput.right || keyInput.right,
            down = touchInput.down || keyInput.down,
            analogX = mergedAnalog,
            jumpHeld = touchInput.jumpHeld || keyInput.jumpHeld,
            runFireHeld = touchInput.runFireHeld || keyInput.runFireHeld,
            dashHeld = touchInput.dashHeld || keyInput.dashHeld
        )

        val fixedStep = 1f / 60f
        accumulator = (accumulator + deltaSeconds.coerceAtMost(0.06f)).coerceAtMost(0.12f)
        while (accumulator >= fixedStep) {
            engine.update(fixedStep, merged)
            accumulator -= fixedStep
        }
        tickCounter++
        emitHud()
    }

    fun updateViewportWidth(worldWidthPx: Float) {
        engine.viewportWidthPx = worldWidthPx.coerceAtLeast(240f)
    }

    private fun emitHud() {
        val m = engine.mario
        _hud.value = HudSnapshot(
            phase = engine.phase,
            score = engine.score,
            topScore = engine.topScore,
            coins = engine.coins,
            lives = engine.lives,
            world = engine.world,
            stage = engine.stage,
            selectedStartStage = engine.selectedStartStage,
            character = engine.selectedCharacter,
            form = m.form,
            hasAk47 = m.hasAk47,
            akLevel = m.akLevel,
            akAmmo = m.akAmmo,
            akMaxAmmo = m.akMagCapacity,
            akReloadProgress = if (m.akReloadTimer > 0f) (1f - (m.akReloadTimer / 0.72f)).coerceIn(0f, 1f) else 0f,
            dashReadyRatio = if (m.dashCooldown > 0f) (1f - (m.dashCooldown / 0.85f)).coerceIn(0f, 1f) else 1f,
            settings = engine.settings,
            timeRemaining = engine.timeRemaining.toInt(),
            isTimeUp = engine.isTimeUp,
            castleMessage = engine.castleMessage,
            renderTick = tickCounter
        )
    }

    override fun onCleared() {
        super.onCleared()
        audioEngine.release()
    }
}
