package com.example.game.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import com.example.game.audio.ChiptuneEngine
import com.example.game.audio.PersianVoiceManager
import com.example.game.engine.GameEngine
import com.example.game.model.ArmorStyle
import com.example.game.model.CapeStyle
import com.example.game.model.CompanionType
import com.example.game.model.ControlStyle
import com.example.game.model.CustomCharacterConfig
import com.example.game.model.CustomColorTheme
import com.example.game.model.CustomLabHero
import com.example.game.model.CustomLabPower
import com.example.game.model.CustomLabWeapon
import com.example.game.model.DifficultyLevel
import com.example.game.model.ElementType
import com.example.game.model.EnemyType
import com.example.game.model.FaceStyle
import com.example.game.model.FpsTarget
import com.example.game.model.GameMode
import com.example.game.model.GamePhase
import com.example.game.model.GameSettings
import com.example.game.model.UiExperienceMode
import com.example.game.model.GloveStyle
import com.example.game.model.HairColor
import com.example.game.model.HairStyle
import com.example.game.model.HatStyle
import com.example.game.model.HeroActivePower
import com.example.game.model.HudSnapshot
import com.example.game.model.InputState
import com.example.game.model.ItemType
import com.example.game.model.MagicType
import com.example.game.model.MaskStyle
import com.example.game.model.OutfitStyle
import com.example.game.model.PlayableCharacter
import com.example.game.model.ProgressionSystem
import com.example.game.model.SavedAppearanceProfile
import com.example.game.model.ShoeStyle
import com.example.game.model.SkillNode
import com.example.game.model.SpecialChallenge
import com.example.game.model.WeaponCatalog
import com.example.game.model.WeaponType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.abs

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences("super_mario_prefs", Context.MODE_PRIVATE)
    private val audioEngine = ChiptuneEngine()
    private val voiceManager = PersianVoiceManager(application)

    val engine = GameEngine(
        audio = audioEngine,
        onTopScoreChanged = { newTop ->
            prefs.edit().putInt("top_score", newTop).apply()
        },
        voiceManager = voiceManager,
        onProgressionChanged = { profile ->
            prefs.edit().putString("progression_json", ProgressionSystem.toJson(profile)).apply()
        }
    )

    private val _hud = MutableStateFlow(HudSnapshot())
    val hud: StateFlow<HudSnapshot> = _hud.asStateFlow()

    private val _cheatBannerMessage = MutableStateFlow<String?>(null)
    val cheatBannerMessage: StateFlow<String?> = _cheatBannerMessage.asStateFlow()

    private val _needsInitialUiChoice = MutableStateFlow(!prefs.getBoolean("ui_mode_selected", false))
    val needsInitialUiChoice: StateFlow<Boolean> = _needsInitialUiChoice.asStateFlow()

    private val _deviceMaxRefreshHz = MutableStateFlow(60)
    val deviceMaxRefreshHz: StateFlow<Int> = _deviceMaxRefreshHz.asStateFlow()

    private var homeCheatTapCount = 0

    @Volatile
    private var touchInput = InputState()

    @Volatile
    private var keyInput = InputState()

    @Volatile
    private var p2KeyInput = InputState()

    private var accumulator = 0f
    private var renderAccumulator = 0f
    private var tickCounter = 0L

    init {
        engine.topScore = prefs.getInt("top_score", 0)

        val savedProgJson = prefs.getString("progression_json", null)
        if (!savedProgJson.isNullOrBlank()) {
            engine.setProgression(ProgressionSystem.fromJson(savedProgJson))
        }

        val savedDiff = DifficultyLevel.entries.firstOrNull {
            it.name == prefs.getString("difficulty_level", null)
        } ?: DifficultyLevel.NORMAL
        val initialDiff = if (engine.progression.isDifficultyUnlocked(savedDiff)) savedDiff else DifficultyLevel.NORMAL
        engine.selectDifficulty(initialDiff)

        val savedCharName = prefs.getString("selected_character", PlayableCharacter.MARIO.name)
        val savedChar = PlayableCharacter.entries.firstOrNull { it.name == savedCharName } ?: PlayableCharacter.MARIO
        val initialChar = if (engine.progression.isCharacterUnlocked(savedChar)) savedChar else PlayableCharacter.MARIO
        engine.selectCharacter(initialChar)

        val savedCustom = CustomCharacterConfig(
            hairStyle = HairStyle.entries.firstOrNull { it.name == prefs.getString("custom_hair_style", null) } ?: HairStyle.SPIKY,
            hairColor = HairColor.entries.firstOrNull { it.name == prefs.getString("custom_hair_color", null) } ?: HairColor.BROWN,
            outfitStyle = OutfitStyle.entries.firstOrNull { it.name == prefs.getString("custom_outfit_style", null) } ?: OutfitStyle.NINJA_BLUE,
            faceStyle = FaceStyle.entries.firstOrNull { it.name == prefs.getString("custom_face_style", null) } ?: FaceStyle.COOL_SHADES,
            hatStyle = HatStyle.entries.firstOrNull { it.name == prefs.getString("custom_hat_style", null) } ?: HatStyle.DEFAULT_CAP,
            shoeStyle = ShoeStyle.entries.firstOrNull { it.name == prefs.getString("custom_shoe_style", null) } ?: ShoeStyle.LEATHER,
            gloveStyle = GloveStyle.entries.firstOrNull { it.name == prefs.getString("custom_glove_style", null) } ?: GloveStyle.WHITE,
            armorStyle = ArmorStyle.entries.firstOrNull { it.name == prefs.getString("custom_armor_style", null) } ?: ArmorStyle.NONE,
            maskStyle = MaskStyle.entries.firstOrNull { it.name == prefs.getString("custom_mask_style", null) } ?: MaskStyle.NONE,
            capeStyle = CapeStyle.entries.firstOrNull { it.name == prefs.getString("custom_cape_style", null) } ?: CapeStyle.NONE,
            colorTheme = CustomColorTheme.entries.firstOrNull { it.name == prefs.getString("custom_color_theme", null) } ?: CustomColorTheme.CLASSIC
        )
        engine.selectCustomConfig(savedCustom)

        val savedStyle = prefs.getString("control_style", ControlStyle.CLASSIC_ARCADE.name)
        val savedUiMode = prefs.getString("ui_experience_mode", UiExperienceMode.CLASSIC_DECK.name)
        val savedFps = prefs.getString("fps_target", FpsTarget.STANDARD_60.name)
        val loadedSettings = GameSettings(
            controlStyle = ControlStyle.entries.firstOrNull { it.name == savedStyle } ?: ControlStyle.CLASSIC_ARCADE,
            uiExperienceMode = UiExperienceMode.entries.firstOrNull { it.name == savedUiMode } ?: UiExperienceMode.CLASSIC_DECK,
            fpsTarget = FpsTarget.entries.firstOrNull { it.name == savedFps } ?: FpsTarget.STANDARD_60,
            doubleJumpEnabled = prefs.getBoolean("double_jump_v3", true),
            coinMagnetEnabled = prefs.getBoolean("coin_magnet", false),
            screenShakeEnabled = prefs.getBoolean("screen_shake", true),
            damageNumbersEnabled = prefs.getBoolean("damage_numbers", true),
            weatherEnabled = prefs.getBoolean("weather_enabled", true),
            musicEnabled = prefs.getBoolean("music_enabled", true),
            sfxEnabled = prefs.getBoolean("sfx_enabled", true),
            ttsEnabled = prefs.getBoolean("tts_enabled", true),
            musicVolume = prefs.getFloat("music_volume", 0.85f).coerceIn(0f, 1f),
            sfxVolume = prefs.getFloat("sfx_volume", 0.90f).coerceIn(0f, 1f),
            voiceVolume = prefs.getFloat("voice_volume", 1.00f).coerceIn(0f, 1f),
            aiCompanionEnabled = prefs.getBoolean("ai_companion_enabled", true),
            hapticEnabled = prefs.getBoolean("haptic_enabled", true),
            classicNoHpMode = prefs.getBoolean("classic_no_hp_mode", false),
            unexpectedEventsEnabled = prefs.getBoolean("unexpected_events_enabled", false)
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
        dashHeld: Boolean = touchInput.dashHeld,
        magicHeld: Boolean = touchInput.magicHeld,
        swordHeld: Boolean = touchInput.swordHeld,
        ultimateHeld: Boolean = touchInput.ultimateHeld,
        reloadHeld: Boolean = touchInput.reloadHeld
    ) {
        touchInput = touchInput.copy(
            runFireHeld = runFireHeld,
            jumpHeld = jumpHeld,
            dashHeld = dashHeld,
            magicHeld = magicHeld,
            swordHeld = swordHeld,
            ultimateHeld = ultimateHeld,
            reloadHeld = reloadHeld
        )
    }

    fun setKeyInput(updater: (InputState) -> InputState) {
        keyInput = updater(keyInput)
    }

    fun setP2KeyInput(updater: (InputState) -> InputState) {
        p2KeyInput = updater(p2KeyInput)
    }

    fun startGame() {
        val safeStage = if (engine.gameMode == GameMode.STORY && !engine.progression.isStageUnlocked(engine.selectedStartStage)) {
            engine.progression.highestStageUnlocked
        } else {
            engine.selectedStartStage
        }
        engine.startMode(engine.gameMode, safeStage)
        emitHud()
    }

    fun selectGameMode(mode: GameMode) {
        engine.selectGameMode(mode)
        emitHud()
    }

    fun startMode(mode: GameMode, stage: Int = engine.selectedStartStage) {
        if (mode == GameMode.STORY && !engine.progression.isStageUnlocked(stage)) return
        engine.startMode(mode, stage)
        emitHud()
    }

    fun selectStartStage(stage: Int) {
        if (!engine.progression.isStageUnlocked(stage)) return
        engine.selectStartStage(stage)
        emitHud()
    }

    fun selectDifficulty(level: DifficultyLevel) {
        if (!engine.progression.isDifficultyUnlocked(level)) return
        engine.selectDifficulty(level)
        prefs.edit().putString("difficulty_level", level.name).apply()
        emitHud()
    }

    fun selectCharacter(character: PlayableCharacter) {
        if (!engine.progression.isCharacterUnlocked(character)) return
        engine.selectCharacter(character)
        prefs.edit().putString("selected_character", character.name).apply()
        emitHud()
    }

    fun selectCustomConfig(config: CustomCharacterConfig) {
        engine.selectCustomConfig(config)
        engine.selectCharacter(PlayableCharacter.CUSTOM)
        prefs.edit()
            .putString("selected_character", PlayableCharacter.CUSTOM.name)
            .putString("custom_hair_style", config.hairStyle.name)
            .putString("custom_hair_color", config.hairColor.name)
            .putString("custom_outfit_style", config.outfitStyle.name)
            .putString("custom_face_style", config.faceStyle.name)
            .putString("custom_hat_style", config.hatStyle.name)
            .putString("custom_shoe_style", config.shoeStyle.name)
            .putString("custom_glove_style", config.gloveStyle.name)
            .putString("custom_armor_style", config.armorStyle.name)
            .putString("custom_mask_style", config.maskStyle.name)
            .putString("custom_cape_style", config.capeStyle.name)
            .putString("custom_color_theme", config.colorTheme.name)
            .apply()
        emitHud()
    }

    fun selectWeapon(weapon: WeaponType) {
        if (!engine.progression.isWeaponUnlocked(weapon)) return
        engine.selectWeapon(weapon)
        emitHud()
    }

    fun cycleWeapon() {
        engine.cycleWeapon()
        emitHud()
    }

    fun triggerManualReload() {
        engine.triggerManualReload()
        emitHud()
    }

    fun selectMagic(magic: MagicType) {
        engine.selectMagic(magic)
        emitHud()
    }

    fun selectElement(element: ElementType) {
        engine.selectElement(element)
        emitHud()
    }

    fun triggerUltimate() {
        engine.triggerUltimate()
        emitHud()
    }

    fun triggerSecondaryHeroPower() {
        engine.triggerSecondaryHeroPower()
        emitHud()
    }

    fun upgradeSkill(node: SkillNode) {
        engine.upgradeSkill(node)
        emitHud()
    }

    fun upgradeWeaponProgression(type: WeaponType) {
        engine.upgradeWeaponProgression(type)
        emitHud()
    }

    fun saveLabWeapon(weapon: CustomLabWeapon, goldCost: Int): Boolean {
        val ok = engine.saveLabWeapon(weapon, goldCost, autoEquip = true)
        emitHud()
        return ok
    }

    fun equipLabWeapon(weaponId: String?) {
        engine.equipLabWeapon(weaponId)
        emitHud()
    }

    fun selectLabWeaponInGame(weaponId: String) {
        engine.selectLabWeaponInGame(weaponId)
        emitHud()
    }

    fun deleteLabWeapon(weaponId: String) {
        engine.deleteLabWeapon(weaponId)
        emitHud()
    }

    fun saveLabPower(power: CustomLabPower, goldCost: Int): Boolean {
        val ok = engine.saveLabPower(power, goldCost, autoEquip = true)
        emitHud()
        return ok
    }

    fun equipLabPower(powerId: String?) {
        engine.equipLabPower(powerId)
        emitHud()
    }

    fun deleteLabPower(powerId: String) {
        engine.deleteLabPower(powerId)
        emitHud()
    }

    fun saveLabHero(hero: CustomLabHero, goldCost: Int): Boolean {
        val ok = engine.saveLabHero(hero, goldCost, autoEquip = true)
        emitHud()
        return ok
    }

    fun equipLabHero(heroId: String?) {
        engine.equipLabHero(heroId)
        emitHud()
    }

    fun deleteLabHero(heroId: String) {
        engine.deleteLabHero(heroId)
        emitHud()
    }

    fun upgradeCharacterProgression(character: PlayableCharacter) {
        engine.upgradeCharacterProgression(character)
        emitHud()
    }

    fun setCharacterPowersProgression(
        character: PlayableCharacter,
        primary: HeroActivePower,
        secondary: HeroActivePower
    ) {
        engine.setCharacterPowersProgression(character, primary, secondary)
        emitHud()
    }

    fun saveAppearanceProfileProgression(name: String, config: CustomCharacterConfig) {
        engine.saveAppearanceProfileProgression(name, config)
        emitHud()
    }

    fun deleteAppearanceProfileProgression(id: String) {
        engine.deleteAppearanceProfileProgression(id)
        emitHud()
    }

    fun applyAppearanceProfile(profile: SavedAppearanceProfile) {
        selectCustomConfig(profile.config)
    }

    fun selectCompanionProgression(type: CompanionType) {
        engine.selectCompanionProgression(type)
        emitHud()
    }

    fun unlockCharacterWithGold(character: PlayableCharacter) {
        if (engine.unlockCharacterWithGold(character)) {
            engine.selectCharacter(character)
            prefs.edit().putString("selected_character", character.name).apply()
            emitHud()
        }
    }

    fun unlockWeaponWithGold(weapon: WeaponType) {
        if (engine.unlockWeaponWithGold(weapon)) {
            emitHud()
        }
    }

    fun unlockCompanionWithGold(type: CompanionType) {
        if (engine.unlockCompanionWithGold(type)) {
            emitHud()
        }
    }

    fun toggleClassicNoHpMode(classicNoHp: Boolean) {
        updateSettings(engine.settings.copy(classicNoHpMode = classicNoHp))
    }

    fun toggleUnexpectedEventsMode(enabled: Boolean) {
        updateSettings(engine.settings.copy(unexpectedEventsEnabled = enabled))
    }

    fun selectTitleProgression(title: String) {
        engine.selectTitleProgression(title)
        emitHud()
    }

    fun selectChallenge(challenge: SpecialChallenge) {
        engine.selectChallenge(challenge)
        emitHud()
    }

    fun dismissItemTutorial() {
        engine.dismissItemTutorial()
        emitHud()
    }

    fun useInventoryItem(type: ItemType) {
        engine.useInventoryItem(type)
        emitHud()
    }

    fun resetProgression() {
        engine.resetProgression()
        homeCheatTapCount = 0
        _cheatBannerMessage.value = null
        emitHud()
    }

    fun onHomeTabCheatTap() {
        homeCheatTapCount++
        val allStagesUnlocked = engine.progression.highestStageUnlocked >= com.example.game.model.TOTAL_STORY_STAGES
        if (!allStagesUnlocked && homeCheatTapCount >= 20) {
            homeCheatTapCount = 0
            engine.applyCheatUnlockAllStages()
            _cheatBannerMessage.value = "چیت کد فعال شد! تمام ۱۰۰ دنیا و ۴۰۰ مرحله باز شدند."
            emitHud()
        } else if (allStagesUnlocked && homeCheatTapCount >= 20) {
            homeCheatTapCount = 0
            engine.applyCheatUnlockAndMaxAll()
            _cheatBannerMessage.value = "چیت کد نهایی فعال شد! همه چیز باز و مکس شد!"
            emitHud()
        }
    }

    fun dismissCheatBanner() {
        _cheatBannerMessage.value = null
    }

    fun continueFromStageGrade() {
        engine.continueFromStageGrade()
        emitHud()
    }

    fun setDeviceMaxRefreshHz(hz: Int) {
        val clamped = hz.coerceIn(60, 240)
        if (_deviceMaxRefreshHz.value != clamped) {
            _deviceMaxRefreshHz.value = clamped
        }
    }

    fun chooseInitialUiMode(mode: UiExperienceMode) {
        val preferredControl = when (mode) {
            UiExperienceMode.MODERN_FULLSCREEN -> ControlStyle.JOYSTICK
            UiExperienceMode.CLASSIC_DECK -> ControlStyle.CLASSIC_ARCADE
        }
        prefs.edit().putBoolean("ui_mode_selected", true).apply()
        _needsInitialUiChoice.value = false
        updateSettings(
            engine.settings.copy(
                uiExperienceMode = mode,
                controlStyle = preferredControl
            )
        )
    }

    fun updateSettings(newSettings: GameSettings) {
        engine.updateSettings(newSettings)
        prefs.edit()
            .putString("control_style", newSettings.controlStyle.name)
            .putString("ui_experience_mode", newSettings.uiExperienceMode.name)
            .putString("fps_target", newSettings.fpsTarget.name)
            .putBoolean("double_jump_v3", newSettings.doubleJumpEnabled)
            .putBoolean("coin_magnet", newSettings.coinMagnetEnabled)
            .putBoolean("screen_shake", newSettings.screenShakeEnabled)
            .putBoolean("damage_numbers", newSettings.damageNumbersEnabled)
            .putBoolean("weather_enabled", newSettings.weatherEnabled)
            .putBoolean("music_enabled", newSettings.musicEnabled)
            .putBoolean("sfx_enabled", newSettings.sfxEnabled)
            .putBoolean("tts_enabled", newSettings.ttsEnabled)
            .putFloat("music_volume", newSettings.musicVolume)
            .putFloat("sfx_volume", newSettings.sfxVolume)
            .putFloat("voice_volume", newSettings.voiceVolume)
            .putBoolean("ai_companion_enabled", newSettings.aiCompanionEnabled)
            .putBoolean("haptic_enabled", newSettings.hapticEnabled)
            .putBoolean("classic_no_hp_mode", newSettings.classicNoHpMode)
            .putBoolean("unexpected_events_enabled", newSettings.unexpectedEventsEnabled)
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
        val mergedAnalog = if (abs(touchInput.analogX) > 0.05f) {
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
            dashHeld = touchInput.dashHeld || keyInput.dashHeld,
            magicHeld = touchInput.magicHeld || keyInput.magicHeld,
            swordHeld = touchInput.swordHeld || keyInput.swordHeld,
            ultimateHeld = touchInput.ultimateHeld || keyInput.ultimateHeld,
            reloadHeld = touchInput.reloadHeld || keyInput.reloadHeld
        )
        val hasP2 = p2KeyInput.left || p2KeyInput.right || p2KeyInput.down ||
            p2KeyInput.jumpHeld || p2KeyInput.runFireHeld
        val p2 = if (hasP2) p2KeyInput else null

        val clampedDt = deltaSeconds.coerceIn(0f, 0.06f)
        val maxHz = _deviceMaxRefreshHz.value.coerceIn(60, 240)
        val targetFps = when (val pref = engine.settings.fpsTarget) {
            FpsTarget.DEVICE_MAX -> maxHz
            else -> pref.targetFps.coerceIn(30, 240)
        }

        if (targetFps <= 60) {
            // Classic fixed 60Hz physics step; throttle visual redraw for 30/60 FPS caps
            val fixedStep = 1f / 60f
            accumulator = (accumulator + clampedDt).coerceAtMost(0.12f)
            var stepped = false
            while (accumulator >= fixedStep) {
                engine.update(fixedStep, merged, p2)
                accumulator -= fixedStep
                stepped = true
            }
            val minRenderInterval = 1f / targetFps.toFloat()
            renderAccumulator += clampedDt
            if (stepped && renderAccumulator >= minRenderInterval * 0.90f) {
                renderAccumulator = (renderAccumulator - minRenderInterval).coerceIn(0f, minRenderInterval)
                tickCounter++
                emitHud()
            }
        } else {
            // High-refresh mode (90 / 120 / MAX): smooth sub-stepped dt pacing for every display frame
            val minRenderInterval = 1f / targetFps.toFloat()
            renderAccumulator += clampedDt
            accumulator = (accumulator + clampedDt).coerceAtMost(0.12f)
            if (renderAccumulator >= minRenderInterval * 0.88f) {
                val maxSubStep = 1f / 60f
                while (accumulator > maxSubStep) {
                    engine.update(maxSubStep, merged, p2)
                    accumulator -= maxSubStep
                }
                if (accumulator > 0.0005f) {
                    engine.update(accumulator, merged, p2)
                    accumulator = 0f
                }
                renderAccumulator = 0f
                tickCounter++
                emitHud()
            }
        }
    }

    fun updateViewportWidth(worldWidthPx: Float) {
        engine.viewportWidthPx = worldWidthPx.coerceAtLeast(240f)
    }

    private fun emitHud() {
        val m = engine.mario
        val boss = engine.getActiveBoss()
        val bossHint = when (boss?.type) {
            EnemyType.GOOMBA_KNIGHT -> "مینی‌باس زرهی! پرش روی سر یا شلیک سنگین بزن!"
            EnemyType.MEGA_BEETLE -> if (boss.bossCharging) "سپر لاکی فعال است! صبر کن تا یورش متوقف شود!" else "حالا به نقطه ضعفش شلیک کن!"
            EnemyType.SKY_CAPTAIN -> if (boss.bossGrounded) "فرود آمد! با تمام قدرت بزن!" else "در آسمان پرواز می‌کند — منتظر فرود باش!"
            EnemyType.MAGIKOOPA -> "جادوگر قلعه! از گوی‌های جادویی جاخالی بده!"
            EnemyType.MUSHROOM_BOSS -> "فقط پرش روی سر، اسلحه و جادو!"
            EnemyType.TURTLE_BOSS -> if (boss.bossCharging) "در حال چرخش ضدضربه — هنگام توقف یا با جادو بزن!" else "توقف کرد! حالا با سلاح و جادو ضربه بزن!"
            EnemyType.FLYING_TURTLE_BOSS -> if (boss.bossGrounded) "روی زمین آمد! سریع شلیک کن!" else "در هوا ضدضربه است — منتظر فرود بمان!"
            EnemyType.DRAGON_BOSS -> "هر ۲ ضربه خشمگین‌تر و قوی‌تر می‌شود!"
            EnemyType.FOREST_GUARDIAN -> "نگهبان جنگل! به عنصر آتش آسیب‌پذیر است!"
            EnemyType.ICE_MONSTER -> "هیولای یخی! از تیرهای آتشین و لیزر استفاده کن!"
            EnemyType.FIRE_GIANT -> "غول آتشین! با جادوی آب و یخ خنکش کن!"
            EnemyType.STONE_GUARDIAN -> if (boss.bossCharging) "زره سنگی دفاعی فعال است — منتظر شکستن گارد بمان!" else "نگهبان سنگی! با چکش، انفجار یا آب ضربه بزن!"
            EnemyType.STORM_DRAGON -> if (boss.bossGrounded) "فرود آمد! با خاک و سلاح سنگین بزن!" else "در آسمان طوفان می‌سازد — منتظر فرود باش!"
            EnemyType.CAVE_HYDRA -> "هیدرای غار! با آتش و ترکیب عناصر به سرهایش ضربه بزن!"
            EnemyType.STORM_TITAN -> if (boss.bossGrounded) "تایتان فرود آمد! حالا حمله کن!" else "تایتان در طوفان! صبر کن تا فرود بیاید!"
            EnemyType.CYBER_OVERLORD -> if (boss.armorHits > 0) "سپر پلاسما (${boss.armorHits}) فعال است! با جادو، تسلا یا آب بشکنش!" else "سپر سایبری شکسته شد — تمام قدرت را رها کن!"
            EnemyType.SHADOW_KING -> if (boss.armorHits > 0) "پادشاه سایه در پناه همزادهاست! با نور، آتش یا جادو سپرش را بشکن!" else "پادشاه سایه آشکار شد — سریع ضربه بزن!"
            EnemyType.ANCIENT_COLOSSUS -> if (boss.bossCharging) "گارد باستانی فعال است! از لرزش بپرهیز تا باز شود!" else "غول باستانی آسیب‌پذیر شد — حمله کن!"
            EnemyType.SECRET_OVERLORD -> "ارباب مخفی افسانه‌ای! تمام قدرت‌ها و آلتیمیت را آزاد کن!"
            EnemyType.BOWSER -> "با اسلحه و جادو بزن یا تبر پل را قطع کن!"
            else -> ""
        }
        val maxAmmo = engine.maxAmmoForWeapon(m.weaponType)
        val activeSlot = if (m.activeSlotIndex == 0) m.slot1 else m.slot2
        val otherSlot = if (m.activeSlotIndex == 0) m.slot2 else m.slot1
        val spec = WeaponCatalog.specFor(m.weaponType)
        val maxReload = (spec.reloadDuration * (1f - engine.progression.reloadReductionPct())).coerceAtLeast(0.20f)
        val rarity = activeSlot?.rarity ?: engine.progression.weaponEntry(m.weaponType).rarity
        val activeQuest = engine.quests.firstOrNull { !it.completed } ?: engine.quests.firstOrNull()
        val dialogue = engine.activeDialogue

        _hud.value = HudSnapshot(
            phase = engine.phase,
            gameMode = engine.gameMode,
            activeChallenge = engine.activeChallenge,
            difficulty = engine.difficulty,
            score = engine.score,
            topScore = engine.topScore,
            coins = engine.coins,
            lives = engine.lives,
            hp = m.hp,
            maxHp = m.maxHp,
            armorStacks = m.armorStacks,
            emergencyReviveAvailable = m.emergencyReviveAvailable,
            inWater = m.inWater,
            oxygen = m.oxygen,
            ridingYoshi = m.ridingYoshi,
            hasFlyingLeaf = m.hasFlyingLeaf,
            flightEnergy = m.flightEnergy,
            carryingShell = m.carryingShellType != null,
            giantActive = m.giantTimer > 0f,
            invisibleActive = m.invisibilityTimer > 0f,
            multiJumpActive = m.multiJumpTimer > 0f,
            magnetActive = m.magnetTimer > 0f,
            world = engine.world,
            stage = engine.currentLevel.stage,
            selectedStartStage = engine.selectedStartStage,
            levelName = engine.currentLevel.persianTitle,
            character = engine.selectedCharacter,
            customConfig = engine.customConfig,
            form = m.form,
            hasAk47 = m.hasAk47,
            weaponType = m.weaponType,
            secondaryWeaponType = otherSlot?.type,
            activeSlotIndex = m.activeSlotIndex,
            unlockedWeaponCount = m.unlockedWeapons.size,
            akLevel = m.akLevel,
            weaponRarity = rarity,
            akAmmo = m.akAmmo,
            akMaxAmmo = maxAmmo,
            reserveAmmo = m.reserveAmmo,
            infiniteAmmo = engine.difficulty.infiniteAmmo,
            akReloadProgress = if (m.akReloadTimer > 0f) (1f - (m.akReloadTimer / maxReload)).coerceIn(0f, 1f) else 0f,
            overdriveRatio = (m.overdriveMeter / 100f).coerceIn(0f, 1f),
            isOverdriveActive = m.overdriveTimer > 0f,
            rageRatio = (m.rageMeter / 100f).coerceIn(0f, 1f),
            isRageActive = m.rageTimer > 0f,
            ultimateRatio = (m.ultimateMeter / 100f).coerceIn(0f, 1f),
            comboCount = m.comboCount,
            hasEnergyShield = m.hasEnergyShield,
            magicType = m.magicType,
            magicReadyRatio = if (m.magicCooldown > 0f) (1f - (m.magicCooldown / 0.50f)).coerceIn(0f, 1f) else 1f,
            primaryElement = m.primaryElement,
            secondaryElement = m.secondaryElement,
            activeCombo = m.activeCombo,
            activePrimaryPower = m.activePrimaryPower,
            activeSecondaryPower = m.activeSecondaryPower,
            mushroomStreak = m.mushroomStreak,
            hasSword = m.hasSword,
            swordReadyRatio = if (m.swordCooldown > 0f) (1f - (m.swordCooldown / 0.32f)).coerceIn(0f, 1f) else 1f,
            dashReadyRatio = if (m.dashCooldown > 0f) (1f - (m.dashCooldown / 0.85f)).coerceIn(0f, 1f) else 1f,
            checkpointReached = engine.checkpointX != null,
            companionActive = engine.companion.active,
            selectedCompanion = engine.progression.selectedCompanion,
            survivalWave = engine.survivalWave,
            activeBossName = boss?.bossTitle?.takeIf { it.isNotEmpty() },
            activeBossHp = boss?.hp ?: 0,
            activeBossMaxHp = boss?.maxHp ?: 0,
            activeBossRage = boss?.bossRageLevel ?: 0,
            activeBossHint = bossHint,
            activeBossVulnerable = when (boss?.type) {
                EnemyType.TURTLE_BOSS, EnemyType.MEGA_BEETLE -> !boss.bossCharging
                EnemyType.FLYING_TURTLE_BOSS, EnemyType.SKY_CAPTAIN, EnemyType.STORM_DRAGON, EnemyType.STORM_TITAN -> boss.bossGrounded
                EnemyType.STONE_GUARDIAN, EnemyType.ANCIENT_COLOSSUS -> !boss.bossCharging
                EnemyType.CYBER_OVERLORD, EnemyType.SHADOW_KING -> boss.armorHits == 0
                else -> true
            },
            activeBossPhase2 = boss?.phase2Entered == true,
            activeBossPhase3 = boss?.phase3Entered == true,
            activeBossWeakness = boss?.type?.weakness,
            dialogueSpeaker = dialogue?.speaker,
            dialogueText = dialogue?.text,
            activeEventTitle = engine.activeEvent?.type?.persianTitle,
            activeEventWarning = engine.activeEvent?.type?.warningText,
            activeEventRemaining = kotlin.math.ceil(
                (engine.activeEvent?.let { if (it.telegraphRemaining > 0f) it.telegraphRemaining else it.activeRemaining } ?: 0f).toDouble()
            ).toInt(),
            pendingTutorialItem = engine.pendingTutorialItem,
            activeQuestTitle = activeQuest?.title,
            activeQuestProgress = activeQuest?.let { "${it.progress}/${it.target}" },
            stageGradeStats = engine.stageGradeStats,
            progression = engine.progression,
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
        voiceManager.release()
    }
}
