package com.example.game.engine

import com.example.game.audio.ChiptuneEngine
import com.example.game.audio.ChiptuneEngine.SfxType
import com.example.game.audio.PersianVoiceManager
import com.example.game.audio.VoiceCue
import com.example.game.levels.LevelDefinitions
import com.example.game.model.*
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

internal fun Float.safeCoerceIn(boundA: Float, boundB: Float): Float {
    val lo = minOf(boundA, boundB)
    val hi = maxOf(boundA, boundB)
    return if (this < lo) lo else if (this > hi) hi else this
}

class GameEngine(
    internal val audio: ChiptuneEngine,
    private val onTopScoreChanged: (Int) -> Unit,
    private val voiceManager: PersianVoiceManager = PersianVoiceManager(null),
    private val onProgressionChanged: (PlayerProgressionProfile) -> Unit = {}
) {
    var phase: GamePhase = GamePhase.TITLE
        internal set
    var gameMode: GameMode = GameMode.STORY
        private set
    var difficulty: DifficultyLevel = DifficultyLevel.NORMAL
        private set

    var progression: PlayerProgressionProfile = PlayerProgressionProfile()
        private set

    var score: Int = 0
        private set
    var topScore: Int = 0
    var coins: Int = 0
        private set
    var lives: Int = 3
        private set
    var world: Int = 1
        private set
    var stage: Int = 1
        private set
    var selectedStartStage: Int = 1
    var selectedCharacter: PlayableCharacter = PlayableCharacter.MARIO
    var customConfig: CustomCharacterConfig = CustomCharacterConfig()
    var settings: GameSettings = GameSettings()
    var timeRemaining: Float = 400f
        private set
    var isTimeUp: Boolean = false
        private set
    var castleMessage: String = ""
        private set
    var stageGradeStats: StageGradeStats? = null
        private set
    var survivalWave: Int = 1
        private set

    lateinit var currentLevel: LevelDefinition
        private set
    lateinit var activeArea: LevelArea
        private set
    var inSubArea: Boolean = false
        private set

    val mario = MarioState()
    val companion = CompanionState()
    val fireballs = mutableListOf<FireballEntity>()
    val bullets = mutableListOf<BulletEntity>()
    val magicProjectiles = mutableListOf<MagicProjectileEntity>()
    val gravityVortices = mutableListOf<GravityVortexEntity>()
    val laserBeams = mutableListOf<LaserBeamEffect>()
    val lightningArcs = mutableListOf<LightningArcEffect>()
    val swordWaves = mutableListOf<SwordWaveProjectile>()
    val bossProjectiles = mutableListOf<BossProjectileEntity>()
    val groundHazards = mutableListOf<GroundHazardZone>()
    val explosions = mutableListOf<ExplosionEffect>()
    val swordSlashes = mutableListOf<SwordSlashEffect>()
    val shellCasings = mutableListOf<ShellCasingParticle>()
    val sparks = mutableListOf<SparkParticle>()
    val weatherParticles = mutableListOf<WeatherParticle>()
    val dashGhosts = mutableListOf<DashGhost>()
    val bowserFires = mutableListOf<BowserFireEntity>()
    val brickParticles = mutableListOf<BrickParticle>()
    val popCoins = mutableListOf<PopCoin>()
    val scorePopups = mutableListOf<ScorePopup>()
    val quests = mutableListOf<SideQuestState>()

    var activeDialogue: DialogueBanner? = null
        private set

    var cameraX: Float = 0f
        private set
    var viewportWidthPx: Float = 360f
    var globalAnimTimer: Float = 0f
        private set
    var screenShakeX: Float = 0f
        private set
    var screenShakeY: Float = 0f
        private set
    var slowMoTimer: Float = 0f
        internal set

    var checkpointX: Float? = null
        private set
    var checkpointY: Float? = null
        private set
    private var checkpointSubArea: Boolean = false

    private var screenShakeTimer: Float = 0f
    private var screenShakeMagnitude: Float = 0f
    private var hitStopTimer: Float = 0f
    private var phaseTimer: Float = 0f
    private var prevJumpHeld: Boolean = false
    private var prevRunFireHeld: Boolean = false
    private var prevDashHeld: Boolean = false
    private var prevMagicHeld: Boolean = false
    private var prevSwordHeld: Boolean = false
    private var prevUltimateHeld: Boolean = false
    private var prevDownHeld: Boolean = false
    private var powerUpSpawnCount: Int = 0
    private var nextProjectileId = 10000
    private var pipeTarget: WarpTarget? = null
    private var bridgeCollapseIndex = 0
    private var bridgeCollapseTimer = 0f
    private var flagpoleFlagY = 38f
    private var dashGhostTimer = 0f
    private var bossSupplyTimer = 0f
    private var survivalWaveTimer = 0f
    private var fireworkTimer = 0f
    private var oxygenChipTimer = 0f
    private var thunderFlashTimer = 0f
    private var bossRushDelayTimer = 0f
    private var emergencyReviveUsedInStage = false

    private var stageStartScore = 0
    private var stageElapsedSeconds = 0f
    private var stageTimeBonus = 0
    private var stageEnemiesDefeated = 0
    private var stageTookDamage = false
    private var bossAnnouncedId: Int? = null
    private var bossReinforceMask = 0
    private var bossReinforceTimer = 0f

    var activeChallenge: SpecialChallenge = SpecialChallenge.NONE
        private set
    var activeEvent: ActiveDynamicEvent? = null
        internal set
    var eventCooldownTimer: Float = 20f
        internal set
    var eventSpawnTimer: Float = 0f
        internal set
    var flashFloodY: Float = WORLD_HEIGHT_PX + 16f
        internal set
    var gravityShiftTimer: Float = 0f
        internal set
    var pendingTutorialItem: ItemType? = null
        private set

    private var stageMushroomPicked: Boolean = false
    private var stageCheckpointActivated: Boolean = false
    private val stageWeaponsUsed = mutableSetOf<WeaponType>()
    private var stageComboElementUsed: Boolean = false
    var bossArenaLockedId: Int? = null
        private set
    var bossArenaLeftX: Float = 0f
        private set
    var bossArenaRightX: Float = 0f
        private set

    fun getBossArenaBounds(): Pair<Float, Float>? {
        val lockId = bossArenaLockedId ?: return null
        val boss = activeArea.enemies.firstOrNull {
            it.id == lockId && !it.dead && it.state != EnemyState.FLIPPED_DYING
        }
        if (boss == null) {
            bossArenaLockedId = null
            return null
        }
        return bossArenaLeftX to bossArenaRightX
    }

    private fun computeBossArenaBounds(boss: EnemyEntity): Pair<Float, Float> {
        val worldW = activeArea.widthTiles * TILE_SIZE
        val bMin = minOf(boss.minX, boss.maxX)
        val bMax = maxOf(boss.minX, boss.maxX)
        val rightX = if (!boss.type.isMiniBoss() && activeArea.bossArenaStopX != null) {
            activeArea.bossArenaStopX!!.safeCoerceIn(boss.width + 64f, worldW)
        } else {
            val baseRight = if (bMax > bMin) bMax + boss.width + 26f else boss.x + boss.width + 96f
            baseRight.safeCoerceIn(boss.width + 96f, worldW)
        }
        val rawLeft = if (bMin > 0f) bMin - 30f else rightX - 240f
        val leftX = rawLeft.coerceAtLeast(0f).coerceAtMost((rightX - 160f).coerceAtLeast(0f))
        return minOf(leftX, rightX) to maxOf(leftX, rightX)
    }

    private fun updateBossArenaLock(activeBoss: EnemyEntity?) {
        val lockId = bossArenaLockedId
        if (lockId != null) {
            val lockedBoss = activeArea.enemies.firstOrNull {
                it.id == lockId && !it.dead && it.state != EnemyState.FLIPPED_DYING
            }
            if (lockedBoss == null) {
                bossArenaLockedId = null
                addPopup("عرصه باز شد!", mario.x, mario.y - 16f, 0xFF34D399L)
                audio.playSfx(SfxType.CHECKPOINT)
            } else {
                // Keep locked boss strictly inside its arena so it never leaves camera reach
                val minBossX = (bossArenaLeftX + 4f).coerceAtMost((bossArenaRightX - lockedBoss.width - 4f).coerceAtLeast(0f))
                val maxBossX = (bossArenaRightX - lockedBoss.width - 4f).coerceAtLeast(minBossX)
                lockedBoss.x = lockedBoss.x.safeCoerceIn(minBossX, maxBossX)
            }
            return
        }
        if (activeBoss == null || activeBoss.dead || activeBoss.state == EnemyState.FLIPPED_DYING) return
        val (leftX, rightX) = computeBossArenaBounds(activeBoss)
        // Lock arena as soon as the player enters the boss zone (including sudden mini-bosses!)
        if (mario.x + mario.width >= leftX + 6f && mario.x <= rightX - 6f) {
            bossArenaLockedId = activeBoss.id
            bossArenaLeftX = leftX
            bossArenaRightX = rightX
            val minBossX = (leftX + 4f).coerceAtMost((rightX - activeBoss.width - 4f).coerceAtLeast(0f))
            val maxBossX = (rightX - activeBoss.width - 4f).coerceAtLeast(minBossX)
            activeBoss.x = activeBoss.x.safeCoerceIn(minBossX, maxBossX)
            addPopup("عرصه قفل شد!", mario.x, mario.y - 18f, 0xFFEF4444L)
            audio.playSfx(SfxType.DANGER_ALERT)
        }
    }

    internal enum class BossHitSource { STOMP, WEAPON, MAGIC, SWORD }

    init {
        loadDemoLevel()
    }

    internal fun allocId(): Int = nextProjectileId++

    internal fun recordWeaponUsed(weapon: WeaponType) {
        stageWeaponsUsed += weapon
    }

    internal fun markComboElementUsed() {
        stageComboElementUsed = true
    }

    fun setProgression(profile: PlayerProgressionProfile) {
        progression = profile
        companion.type = profile.selectedCompanion
    }

    fun upgradeSkill(node: SkillNode) {
        val updated = ProgressionSystem.upgradeSkill(progression, node)
        if (updated != progression) {
            progression = updated
            onProgressionChanged(progression)
            addPopup("مهارت ارتقا یافت!", mario.x, mario.y - 16f, node.branch.colorArgb)
        }
    }

    fun upgradeWeaponProgression(type: WeaponType) {
        val updated = ProgressionSystem.upgradeWeapon(progression, type)
        if (updated != progression) {
            progression = updated
            onProgressionChanged(progression)
            audio.playSfx(SfxType.AK47_EQUIP)
        }
    }

    fun upgradeCharacterProgression(character: PlayableCharacter) {
        val updated = ProgressionSystem.upgradeCharacter(progression, character)
        if (updated != progression) {
            progression = updated
            onProgressionChanged(progression)
            addPopup("ارتقای قهرمان!", mario.x, mario.y - 16f, character.accentArgb)
            audio.playSfx(SfxType.ONE_UP)
        }
    }

    fun setCharacterPowersProgression(
        character: PlayableCharacter,
        primary: HeroActivePower,
        secondary: HeroActivePower
    ) {
        progression = ProgressionSystem.setCharacterPowers(progression, character, primary, secondary)
        if (character == selectedCharacter) {
            mario.activePrimaryPower = primary
            mario.activeSecondaryPower = secondary
        }
        onProgressionChanged(progression)
    }

    fun saveAppearanceProfileProgression(name: String, config: CustomCharacterConfig) {
        progression = ProgressionSystem.saveAppearanceProfile(progression, name, config)
        onProgressionChanged(progression)
    }

    fun deleteAppearanceProfileProgression(id: String) {
        progression = ProgressionSystem.deleteAppearanceProfile(progression, id)
        onProgressionChanged(progression)
    }

    fun selectCompanionProgression(type: CompanionType) {
        val updated = ProgressionSystem.selectCompanion(progression, type)
        if (updated != progression) {
            progression = updated
            companion.type = type
            companion.active = settings.aiCompanionEnabled && type != CompanionType.NONE && updated.isCompanionUnlocked(type)
            onProgressionChanged(progression)
        }
    }

    fun unlockCharacterWithGold(character: PlayableCharacter): Boolean {
        val updated = ProgressionSystem.unlockCharacterWithGold(progression, character)
        if (updated != progression) {
            progression = updated
            onProgressionChanged(progression)
            audio.playSfx(SfxType.ONE_UP)
            return true
        }
        return false
    }

    fun unlockWeaponWithGold(weapon: WeaponType): Boolean {
        val updated = ProgressionSystem.unlockWeaponWithGold(progression, weapon)
        if (updated != progression) {
            progression = updated
            onProgressionChanged(progression)
            audio.playSfx(SfxType.AK47_EQUIP)
            return true
        }
        return false
    }

    fun unlockCompanionWithGold(type: CompanionType): Boolean {
        val updated = ProgressionSystem.unlockCompanionWithGold(progression, type)
        if (updated != progression) {
            progression = updated
            companion.type = type
            companion.active = settings.aiCompanionEnabled && type != CompanionType.NONE
            onProgressionChanged(progression)
            audio.playSfx(SfxType.ONE_UP)
            return true
        }
        return false
    }

    fun selectTitleProgression(title: String) {
        val updated = ProgressionSystem.selectTitle(progression, title)
        if (updated != progression) {
            progression = updated
            onProgressionChanged(progression)
        }
    }

    fun selectChallenge(challenge: SpecialChallenge) {
        activeChallenge = challenge
    }

    fun dismissItemTutorial() {
        val item = pendingTutorialItem
        pendingTutorialItem = null
        if (item != null) {
            progression = ProgressionSystem.markTutorialSeen(progression, item)
            onProgressionChanged(progression)
        }
        if (phase == GamePhase.ITEM_TUTORIAL) {
            phase = GamePhase.PLAYING
            audio.setPaused(false)
        }
    }

    fun useInventoryItem(type: ItemType): Boolean {
        if (phase != GamePhase.PLAYING && phase != GamePhase.PAUSED) return false
        val consumed = ProgressionSystem.consumeItemFromBag(progression, type) ?: return false
        progression = consumed
        applyItemEffect(type, ItemEntity(allocId(), type, mario.x, mario.y), fromBag = true)
        onProgressionChanged(progression)
        if (phase == GamePhase.PAUSED) {
            phase = GamePhase.PLAYING
            audio.setPaused(false)
        }
        return true
    }

    fun triggerSecondaryHeroPower() {
        if (phase != GamePhase.PLAYING) return
        CombatSystem.castHeroPower(this, mario.activeSecondaryPower)
    }

    fun resetProgression() {
        progression = PlayerProgressionProfile()
        onProgressionChanged(progression)
    }

    fun applyCheatUnlockAllStages() {
        progression = ProgressionSystem.cheatUnlockAllStages(progression)
        onProgressionChanged(progression)
        audio.playSfx(SfxType.ONE_UP)
    }

    fun applyCheatUnlockAndMaxAll() {
        progression = ProgressionSystem.cheatUnlockAndMaxEverything(progression)
        onProgressionChanged(progression)
        audio.playSfx(SfxType.STAGE_CLEAR)
    }

    fun saveLabWeapon(weapon: CustomLabWeapon, goldCost: Int, autoEquip: Boolean = true): Boolean {
        if (goldCost > 0 && progression.goldCoins < goldCost) return false
        val updatedList = (progression.customWeapons.filterNot { it.id == weapon.id } + weapon).takeLast(24)
        progression = progression.copy(
            goldCoins = (progression.goldCoins - goldCost).coerceAtLeast(0),
            customWeapons = updatedList,
            equippedLabWeaponId = if (autoEquip) weapon.id else progression.equippedLabWeaponId
        )
        if (autoEquip) {
            mario.hasAk47 = true
            mario.akReloadTimer = 0f
            mario.akAmmo = mario.akAmmo.coerceAtLeast(30)
        }
        onProgressionChanged(progression)
        audio.playSfx(SfxType.AK47_EQUIP)
        return true
    }

    fun equipLabWeapon(weaponId: String?) {
        progression = progression.copy(equippedLabWeaponId = weaponId?.takeIf { id -> progression.customWeapons.any { it.id == id } })
        if (progression.equippedLabWeaponId != null) {
            mario.hasAk47 = true
            mario.akReloadTimer = 0f
            mario.akAmmo = mario.akAmmo.coerceAtLeast(30)
            audio.playSfx(SfxType.AK47_EQUIP)
        }
        onProgressionChanged(progression)
    }

    fun selectLabWeaponInGame(weaponId: String) {
        val exists = progression.customWeapons.any { it.id == weaponId }
        if (!exists) return
        progression = progression.copy(equippedLabWeaponId = weaponId)
        mario.hasAk47 = true
        mario.akReloadTimer = 0f
        mario.akFireCooldown = 0f
        mario.akAmmo = mario.akAmmo.coerceAtLeast(30)
        if (phase == GamePhase.WEAPON_SELECT) {
            phase = GamePhase.PLAYING
        }
        audio.playSfx(SfxType.AK47_EQUIP)
        onProgressionChanged(progression)
    }

    fun deleteLabWeapon(weaponId: String) {
        progression = progression.copy(
            customWeapons = progression.customWeapons.filterNot { it.id == weaponId },
            equippedLabWeaponId = if (progression.equippedLabWeaponId == weaponId) null else progression.equippedLabWeaponId
        )
        onProgressionChanged(progression)
    }

    fun saveLabPower(power: CustomLabPower, goldCost: Int, autoEquip: Boolean = true): Boolean {
        if (goldCost > 0 && progression.goldCoins < goldCost) return false
        val updatedList = (progression.customPowers.filterNot { it.id == power.id } + power).takeLast(20)
        progression = progression.copy(
            goldCoins = (progression.goldCoins - goldCost).coerceAtLeast(0),
            customPowers = updatedList,
            equippedLabPowerId = if (autoEquip) power.id else progression.equippedLabPowerId
        )
        if (autoEquip) {
            mario.primaryElement = power.primaryElement
            mario.secondaryElement = power.secondaryElement
            mario.activeCombo = ElementComboSystem.resolveCombo(power.primaryElement, power.secondaryElement)
            if (power.swordEnhanced) mario.hasSword = true
        }
        onProgressionChanged(progression)
        audio.playSfx(SfxType.ELEMENT_COMBO)
        return true
    }

    fun equipLabPower(powerId: String?) {
        val target = powerId?.let { id -> progression.customPowers.firstOrNull { it.id == id } }
        progression = progression.copy(equippedLabPowerId = target?.id)
        if (target != null) {
            mario.primaryElement = target.primaryElement
            mario.secondaryElement = target.secondaryElement
            mario.activeCombo = ElementComboSystem.resolveCombo(target.primaryElement, target.secondaryElement)
            if (target.swordEnhanced) mario.hasSword = true
            audio.playSfx(SfxType.ELEMENT_COMBO)
        }
        onProgressionChanged(progression)
    }

    fun deleteLabPower(powerId: String) {
        progression = progression.copy(
            customPowers = progression.customPowers.filterNot { it.id == powerId },
            equippedLabPowerId = if (progression.equippedLabPowerId == powerId) null else progression.equippedLabPowerId
        )
        onProgressionChanged(progression)
    }

    fun saveLabHero(hero: CustomLabHero, goldCost: Int, autoEquip: Boolean = true): Boolean {
        if (goldCost > 0 && progression.goldCoins < goldCost) return false
        val updatedList = (progression.customHeroes.filterNot { it.id == hero.id } + hero).takeLast(16)
        progression = progression.copy(
            goldCoins = (progression.goldCoins - goldCost).coerceAtLeast(0),
            customHeroes = updatedList,
            equippedLabHeroId = if (autoEquip) hero.id else progression.equippedLabHeroId
        )
        onProgressionChanged(progression)
        audio.playSfx(SfxType.POWERUP_COLLECT)
        return true
    }

    fun equipLabHero(heroId: String?) {
        progression = progression.copy(equippedLabHeroId = heroId?.takeIf { id -> progression.customHeroes.any { it.id == id } })
        onProgressionChanged(progression)
        if (progression.equippedLabHeroId != null) audio.playSfx(SfxType.POWERUP_COLLECT)
    }

    fun deleteLabHero(heroId: String) {
        progression = progression.copy(
            customHeroes = progression.customHeroes.filterNot { it.id == heroId },
            equippedLabHeroId = if (progression.equippedLabHeroId == heroId) null else progression.equippedLabHeroId
        )
        onProgressionChanged(progression)
    }

    private fun grantXp(rawAmount: Int) {
        val modeMult = when (gameMode) {
            GameMode.CHALLENGE -> 2.0f
            GameMode.NEW_GAME_PLUS -> 1.8f
            GameMode.BOSS_RUSH -> 1.5f
            else -> 1.0f
        }
        val finalRaw = (rawAmount * difficulty.xpMult * modeMult).roundToInt().coerceAtLeast(1)
        val (nextProf, levelsGained) = ProgressionSystem.addXp(progression, finalRaw)
        progression = nextProf
        if (levelsGained > 0) {
            addPopup("سطح قهرمان ${progression.level}!", mario.x, mario.y - 24f, 0xFFFACC15L)
            audio.playSfx(SfxType.ONE_UP)
        }
        onProgressionChanged(progression)
    }

    private fun loadDemoLevel() {
        stage = 1
        world = 1
        currentLevel = LevelDefinitions.buildLevel(1)
        activeArea = currentLevel.mainArea
        inSubArea = false
        cameraX = 0f
        powerUpSpawnCount = 0
        resetMarioCombatFields()
        mario.x = activeArea.spawnX
        mario.y = activeArea.spawnY
        mario.vx = 0f
        mario.vy = 0f
        mario.facingRight = true
        mario.onGround = true
    }

    private fun resetMarioCombatFields() {
        val upgradeLv = progression.upgradeLevelFor(selectedCharacter)
        val maxHp = (100 + selectedCharacter.bonusMaxHp + progression.bonusMaxHp() + upgradeLv * 12).coerceAtLeast(100)
        mario.maxHp = maxHp
        mario.hp = maxHp
        mario.form = MarioForm.SMALL
        mario.inWater = false
        mario.oxygen = 100f
        mario.hasAk47 = false
        mario.weaponType = WeaponType.AK47
        mario.slot1 = null
        mario.slot2 = null
        mario.activeSlotIndex = 0
        mario.unlockedWeapons.clear()
        mario.akLevel = 0
        mario.akAmmo = AK47_MAG_SIZE
        mario.reserveAmmo = 90
        mario.akReloadTimer = 0f
        mario.akFireCooldown = 0f
        mario.akRecoilTimer = 0f
        mario.muzzleFlashTimer = 0f
        mario.overdriveMeter = 0f
        mario.overdriveTimer = 0f
        mario.rageMeter = 0f
        mario.rageTimer = 0f
        mario.ultimateMeter = 0f
        mario.comboCount = 0
        mario.comboTimer = 0f
        mario.maxCombo = 0
        mario.hasEnergyShield = false
        mario.magicType = MagicType.NONE
        mario.magicCooldown = 0f
        mario.primaryElement = null
        mario.secondaryElement = null
        mario.activeCombo = null
        mario.elementCooldown = 0f
        mario.shadowCloneTimer = 0f
        mario.orbitBladesTimer = 0f
        mario.orbitAngle = 0f
        mario.mushroomStreak = 0
        mario.hasSword = false
        mario.swordSlashTimer = 0f
        mario.swordCooldown = 0f
        mario.hasFlyingLeaf = false
        mario.flightEnergy = 100f
        mario.hasIcePower = false
        mario.hasElectricPower = false
        mario.hasPoisonPower = false
        mario.speedBoostTimer = 0f
        mario.armorStacks = 0
        mario.explosiveBoostTimer = 0f
        mario.emergencyReviveAvailable = progression.hasEmergencyReviveSkill()
        mario.ridingYoshi = false
        mario.yoshiTongueTimer = 0f
        mario.carryingShellType = null
        mario.coyoteTimer = 0f
        mario.jumpBufferTimer = 0f
        mario.wallSliding = false
        mario.wallSlideDir = 0
        mario.wallJumpLockTimer = 0f
        mario.groundPounding = false
        mario.giantTimer = 0f
        mario.invisibilityTimer = 0f
        mario.multiJumpTimer = 0f
        mario.airJumpsRemaining = 0
        mario.magnetTimer = 0f
        mario.hasWindPower = false
        mario.hasShadowPower = false
        mario.hasLightPower = false
        mario.activePrimaryPower = progression.primaryPowerFor(selectedCharacter)
        mario.activeSecondaryPower = progression.secondaryPowerFor(selectedCharacter)
        mario.secondaryPowerCooldown = 0f
    }

    private fun applyCharacterInnateTraits() {
        val upgradeLv = progression.upgradeLevelFor(selectedCharacter)
        val maxHp = (100 + selectedCharacter.bonusMaxHp + progression.bonusMaxHp() + upgradeLv * 12).coerceAtLeast(100)
        mario.maxHp = maxHp
        if (mario.hp > maxHp || mario.hp <= 0) mario.hp = maxHp
        mario.activePrimaryPower = progression.primaryPowerFor(selectedCharacter)
        mario.activeSecondaryPower = progression.secondaryPowerFor(selectedCharacter)
        if (selectedCharacter.innateShield) mario.hasEnergyShield = true
        if (selectedCharacter.innateSword) {
            mario.hasSword = true
            mario.mushroomStreak = mario.mushroomStreak.coerceAtLeast(3)
        }
        if (selectedCharacter.innateElement != null && mario.primaryElement == null) {
            mario.primaryElement = selectedCharacter.innateElement
        }
        if (selectedCharacter == PlayableCharacter.WIND_HERO) {
            mario.hasFlyingLeaf = true
        }
        if (selectedCharacter == PlayableCharacter.EARTH_HERO || selectedCharacter == PlayableCharacter.ANCIENT_GUARDIAN) {
            mario.armorStacks = mario.armorStacks.coerceAtLeast(if (selectedCharacter == PlayableCharacter.ANCIENT_GUARDIAN) 2 else 1)
        }
        if (selectedCharacter == PlayableCharacter.SHADOW_MAGE) {
            mario.hasShadowPower = true
        }
        if (selectedCharacter == PlayableCharacter.CYBER_KNIGHT || selectedCharacter == PlayableCharacter.MECHA_RANGER) {
            mario.armorStacks = mario.armorStacks.coerceAtLeast(1)
            if (!mario.hasAk47) {
                CombatSystem.selectWeapon(this, if (selectedCharacter == PlayableCharacter.MECHA_RANGER) WeaponType.AK47 else WeaponType.HEAVY_PISTOL)
            }
        }
        when (selectedCharacter) {
            PlayableCharacter.PHOENIX_KNIGHT -> mario.speedBoostTimer = maxOf(mario.speedBoostTimer, 4f)
            PlayableCharacter.FROST_QUEEN -> mario.hasIcePower = true
            PlayableCharacter.VOLT_STRIKER -> mario.hasElectricPower = true
            PlayableCharacter.CHRONO_THIEF -> {
                mario.multiJumpTimer = maxOf(mario.multiJumpTimer, 10f)
                mario.airJumpsRemaining = mario.airJumpsRemaining.coerceAtLeast(3)
            }
            PlayableCharacter.VOID_PALADIN -> {
                mario.armorStacks = mario.armorStacks.coerceAtLeast(2)
                mario.hasShadowPower = true
            }
            PlayableCharacter.SOLAR_MONK -> mario.hasLightPower = true
            PlayableCharacter.BOMBER_GOBLIN -> mario.explosiveBoostTimer = maxOf(mario.explosiveBoostTimer, 6f)
            else -> {}
        }
        val labHero = progression.equippedLabHero()
        if (labHero != null) {
            mario.maxHp = (mario.maxHp + labHero.bonusMaxHp).coerceAtLeast(100)
            mario.hp = mario.maxHp
            if (labHero.speedBoostSeconds > 0f) mario.speedBoostTimer = maxOf(mario.speedBoostTimer, labHero.speedBoostSeconds)
            if (labHero.airJumps >= 2) {
                mario.multiJumpTimer = maxOf(mario.multiJumpTimer, 18f)
                mario.airJumpsRemaining = mario.airJumpsRemaining.coerceAtLeast(labHero.airJumps)
            }
            if (LabTrait.AUTO_SHIELD in labHero.traits) mario.hasEnergyShield = true
            if (LabTrait.SWORD_MASTER in labHero.traits) mario.hasSword = true
            if (LabTrait.FLAME_AURA in labHero.traits) mario.primaryElement = ElementType.FIRE
            if (LabTrait.FROST_TOUCH in labHero.traits) mario.hasIcePower = true
            if (LabTrait.VOLT_CHAIN in labHero.traits) mario.hasElectricPower = true
            if (LabTrait.SHADOW_CLOAK in labHero.traits) mario.hasShadowPower = true
        }
        val labPower = progression.equippedLabPower()
        if (labPower != null) {
            mario.primaryElement = labPower.primaryElement
            mario.secondaryElement = labPower.secondaryElement
            mario.activeCombo = ElementComboSystem.resolveCombo(labPower.primaryElement, labPower.secondaryElement)
            if (labPower.swordEnhanced) mario.hasSword = true
        }
        if (progression.equippedLabWeapon() != null) {
            mario.hasAk47 = true
            mario.akAmmo = mario.akAmmo.coerceAtLeast(30)
            mario.reserveAmmo = mario.reserveAmmo.coerceAtLeast(90)
        }
        mario.emergencyReviveAvailable = !emergencyReviveUsedInStage && (mario.emergencyReviveAvailable || progression.hasEmergencyReviveSkill())
    }

    fun selectStartStage(newStage: Int) {
        selectedStartStage = newStage.coerceIn(1, TOTAL_STORY_STAGES)
        stage = selectedStartStage
        currentLevel = LevelDefinitions.buildLevel(stage)
        world = currentLevel.world
        activeArea = currentLevel.mainArea
        inSubArea = false
        cameraX = 0f
        mario.x = activeArea.spawnX
        mario.y = activeArea.spawnY
    }

    fun selectDifficulty(level: DifficultyLevel) {
        difficulty = level
    }

    fun selectCharacter(character: PlayableCharacter) {
        selectedCharacter = character
    }

    fun selectCustomConfig(config: CustomCharacterConfig) {
        customConfig = config
    }

    fun maxAmmoForWeapon(type: WeaponType): Int {
        if (difficulty.infiniteAmmo) {
            val lvl = mario.akLevel.coerceAtLeast(1)
            return WeaponCatalog.specFor(type).magCapacityForLevel(lvl)
        }
        return type.nightmareBaseAmmo
    }

    fun selectWeapon(weapon: WeaponType) {
        CombatSystem.selectWeapon(this, weapon)
    }

    fun cycleWeapon() {
        if (phase != GamePhase.PLAYING) return
        CombatSystem.cycleWeapon(this)
    }

    fun triggerManualReload() {
        if (phase != GamePhase.PLAYING) return
        CombatSystem.startManualReload(this)
    }

    fun selectMagic(magic: MagicType) {
        mario.magicType = magic
        mario.magicCooldown = 0f
        if (phase == GamePhase.MAGIC_SELECT) {
            phase = GamePhase.PLAYING
            audio.setPaused(false)
        }
        addPopup(magic.persianName, mario.x, mario.y - 16f, magic.colorArgb)
        when (magic) {
            MagicType.LIGHTNING, MagicType.CHAIN_JUDGMENT -> audio.playSfx(SfxType.MAGIC_LIGHTNING)
            MagicType.ICE, MagicType.CHRONO_FREEZE -> audio.playSfx(SfxType.MAGIC_ICE)
            MagicType.WIND -> audio.playSfx(SfxType.MAGIC_WIND)
            MagicType.EARTHQUAKE -> audio.playSfx(SfxType.EARTHQUAKE)
            MagicType.SHADOW_CLONE -> audio.playSfx(SfxType.CLONE_SUMMON)
            MagicType.GRAVITY_VORTEX -> audio.playSfx(SfxType.VORTEX_PULL)
            MagicType.ORBIT_BLADES, MagicType.CRYSTAL_AEGIS -> audio.playSfx(SfxType.SWORD_UNLOCK)
            else -> audio.playSfx(SfxType.FIREBALL)
        }
    }

    fun selectElement(element: ElementType) {
        CombatSystem.selectElement(this, element)
    }

    fun triggerUltimate() {
        if (phase != GamePhase.PLAYING) return
        CombatSystem.castUltimate(this)
    }

    fun updateSettings(newSettings: GameSettings) {
        settings = newSettings
        audio.musicEnabled = newSettings.musicEnabled
        audio.sfxEnabled = newSettings.sfxEnabled
        audio.musicVolume = newSettings.musicVolume
        audio.sfxVolume = newSettings.sfxVolume
        voiceManager.enabled = newSettings.ttsEnabled
        voiceManager.volume = newSettings.voiceVolume
        companion.active = newSettings.aiCompanionEnabled &&
            progression.selectedCompanion != CompanionType.NONE &&
            progression.isCompanionUnlocked(progression.selectedCompanion)
        if (phase == GamePhase.PLAYING && newSettings.musicEnabled) {
            audio.setMusic(activeArea.theme, starActive = mario.starTimer > 0f, bossActive = getActiveBoss() != null)
        } else if (!newSettings.musicEnabled) {
            audio.stopMusic()
        }
    }

    fun selectGameMode(mode: GameMode) {
        gameMode = mode
    }

    fun startNewGame(startStage: Int = selectedStartStage) {
        startMode(GameMode.STORY, startStage)
    }

    fun startMode(mode: GameMode, startStage: Int = selectedStartStage) {
        gameMode = mode
        score = 0
        coins = 0
        lives = when {
            mode == GameMode.SURVIVAL -> 1
            difficulty == DifficultyLevel.EASY -> 4
            else -> 3
        }
        stage = when (mode) {
            GameMode.BOSS_RUSH -> 1
            GameMode.SURVIVAL -> 1
            else -> startStage.coerceIn(1, TOTAL_STORY_STAGES)
        }
        survivalWave = 1
        survivalWaveTimer = 0f
        isTimeUp = false
        castleMessage = ""
        stageGradeStats = null
        powerUpSpawnCount = 0
        checkpointX = null
        checkpointY = null
        checkpointSubArea = false
        emergencyReviveUsedInStage = false
        resetMarioCombatFields()
        applyCharacterInnateTraits()
        if (mode == GameMode.BOSS_RUSH || mode == GameMode.SURVIVAL) {
            CombatSystem.selectWeapon(this, WeaponType.AK47)
        }
        beginStageIntro()
    }

    private fun beginStageIntro(keepCheckpoint: Boolean = false) {
        currentLevel = when (gameMode) {
            GameMode.BOSS_RUSH -> LevelDefinitions.buildBossRush(stage - 1)
            GameMode.SURVIVAL -> LevelDefinitions.buildSurvival()
            else -> LevelDefinitions.buildLevel(stage)
        }
        world = currentLevel.world
        activeArea = if (keepCheckpoint && checkpointSubArea && currentLevel.subArea != null) {
            currentLevel.subArea!!
        } else {
            currentLevel.mainArea
        }
        inSubArea = keepCheckpoint && checkpointSubArea && currentLevel.subArea != null
        powerUpSpawnCount = 0
        bossSupplyTimer = 0f
        bossRushDelayTimer = 0f
        bossAnnouncedId = null
        bossReinforceMask = 0
        bossReinforceTimer = 0f
        stageStartScore = score
        stageElapsedSeconds = 0f
        stageTimeBonus = 0
        stageEnemiesDefeated = 0
        stageTookDamage = false
        stageGradeStats = null
        activeEvent = null
        val chaosActive = settings.unexpectedEventsEnabled || gameMode == GameMode.CHALLENGE
        eventCooldownTimer = if (chaosActive) 5.5f else 22f
        eventSpawnTimer = 0f
        flashFloodY = WORLD_HEIGHT_PX + 16f
        gravityShiftTimer = 0f
        pendingTutorialItem = null
        if (!keepCheckpoint) {
            stageMushroomPicked = false
            stageCheckpointActivated = false
            stageWeaponsUsed.clear()
            stageComboElementUsed = false
        }
        mario.comboCount = 0
        mario.comboTimer = 0f
        mario.maxCombo = 0
        configureAreaForDifficulty(activeArea)
        timeRemaining = when (gameMode) {
            GameMode.TIME_TRIAL -> (currentLevel.timeLimit * 0.55f).roundToInt().toFloat()
            else -> (currentLevel.timeLimit * difficulty.timeMult).roundToInt().toFloat()
        }
        clearTransientEntities()
        resetMarioAtSpawn(useCheckpoint = keepCheckpoint)
        applyCharacterInnateTraits()
        initQuestsForStage()
        seedWeatherParticles()
        audio.musicVolume = settings.musicVolume
        audio.sfxVolume = settings.sfxVolume
        voiceManager.volume = settings.voiceVolume
        companion.type = progression.selectedCompanion
        companion.active = settings.aiCompanionEnabled &&
            progression.selectedCompanion != CompanionType.NONE &&
            progression.isCompanionUnlocked(progression.selectedCompanion)
        companion.x = (mario.x - 24f).coerceAtLeast(8f)
        companion.y = mario.y
        phase = GamePhase.WORLD_INTRO
        phaseTimer = 1.35f
        audio.stopMusic()
        val introLine = if (currentLevel.stageChallengeText.isNotBlank()) {
            "${currentLevel.persianTitle}\n${currentLevel.stageChallengeText}"
        } else {
            currentLevel.persianTitle
        }
        triggerDialogue(VoiceCue.STAGE_START, introLine)
    }

    private fun initQuestsForStage() {
        quests.clear()
        quests += SideQuestState("slay", "شکار دشمنان", 0, 8, rewardXp = 65)
        quests += SideQuestState("combo", "کمبوی ۳ تایی یا ترکیب عناصر", 0, 1, rewardXp = 85)
        quests += SideQuestState("coins", "جمع‌آوری ۵ سکه", 0, 5, rewardXp = 55)
    }

    private fun advanceQuest(id: String, delta: Int = 1) {
        for (i in quests.indices) {
            val q = quests[i]
            if (q.id == id && !q.completed) {
                val nextProg = (q.progress + delta).coerceAtMost(q.target)
                val done = nextProg >= q.target
                quests[i] = q.copy(progress = nextProg, completed = done)
                if (done) {
                    grantXp(q.rewardXp)
                    progression = progression.copy(upgradeTokens = progression.upgradeTokens + 15)
                    onProgressionChanged(progression)
                    addPopup("ماموریت انجام شد +${q.rewardXp}XP!", mario.x, mario.y - 26f, 0xFF4ADE80L)
                }
            }
        }
    }

    private fun configureAreaForDifficulty(area: LevelArea) {
        val ngMult = if (gameMode == GameMode.NEW_GAME_PLUS) 1.45f else 1f
        val challengeMult = if (gameMode == GameMode.CHALLENGE) 1.30f else 1f
        val evoEnemyBoost = if (world >= 2) (1.08f + ((world - 2).coerceAtMost(12) * 0.03f)) else 1f
        for (e in area.enemies) {
            if (e.type.isBoss()) {
                val baseHp = e.maxHp.coerceAtLeast(5)
                val evoMult = if (world >= 2 || gameMode == GameMode.BOSS_RUSH) 1.55f else 1f
                val scaledHp = (baseHp * difficulty.bossHpMult * evoMult * ngMult * challengeMult).roundToInt().coerceAtLeast(1)
                e.maxHp = scaledHp
                e.hp = scaledHp
            } else {
                e.vx *= difficulty.enemySpeedMult * evoEnemyBoost * (if (gameMode == GameMode.NEW_GAME_PLUS) 1.15f else 1f)
            }
        }
        val barBoost = when (difficulty) {
            DifficultyLevel.EASY -> 0.85f
            DifficultyLevel.NORMAL -> if (world >= 2) 1.18f else 1.0f
            DifficultyLevel.HARD -> 1.32f
            DifficultyLevel.VERY_HARD -> 1.46f
            DifficultyLevel.LEGENDARY -> 1.58f
            DifficultyLevel.NIGHTMARE -> 1.68f
        }
        val themeHazardKind = if (world >= 2) RotatingHazardKind.forTheme(area.theme) else RotatingHazardKind.FIRE_BAR
        val themeArms = if (world >= 2) when (themeHazardKind) {
            RotatingHazardKind.ICE_SHARD_WHEEL -> if (world >= 8) 4 else 2
            RotatingHazardKind.FIRE_BAR -> if (world >= 12) 2 else 1
            else -> 2
        } else 1
        for (i in area.fireBars.indices) {
            val b = area.fireBars[i]
            val kind = if (world >= 2) themeHazardKind else b.kind
            area.fireBars[i] = b.copy(
                angularSpeed = b.angularSpeed * barBoost,
                kind = kind,
                arms = if (world >= 2) maxOf(b.arms, themeArms) else b.arms
            )
        }
        // Guarantee every Evolution world (2..26) has its own themed spinning traps (Classic 1-4 stays pure!)
        if (world >= 2 && area.fireBars.size < 3) {
            val stopTile = ((area.bossArenaStopX ?: (area.widthTiles * TILE_SIZE)) / TILE_SIZE).toInt() - 20
            val span = (stopTile - 32).coerceAtLeast(1)
            val needed = (3 - area.fireBars.size).coerceAtLeast(0)
            for (idx in 0 until needed) {
                val tx = 30 + ((idx + 1) * span) / (needed + 1)
                if (tx in 24 until area.widthTiles - 16) {
                    val py = if (themeHazardKind == RotatingHazardKind.ABYSS_JELLY_RING) 7.5f else 9.0f
                    val dir = if (idx % 2 == 0) 1f else -1f
                    area.fireBars += FireBar(
                        centerX = tx * TILE_SIZE + 8f,
                        centerY = py * TILE_SIZE,
                        count = if (world >= 10) 6 else 5,
                        angularSpeed = dir * (1.85f + (world.coerceAtMost(15) * 0.06f)) * barBoost,
                        angle = idx * 1.4f,
                        kind = themeHazardKind,
                        arms = themeArms
                    )
                }
            }
        }
        if (difficulty in setOf(DifficultyLevel.VERY_HARD, DifficultyLevel.LEGENDARY, DifficultyLevel.NIGHTMARE) ||
            gameMode == GameMode.NEW_GAME_PLUS
        ) {
            addNightmareReinforcements(area)
        }
    }

    private fun addNightmareReinforcements(area: LevelArea) {
        val stopTile = ((area.bossArenaStopX ?: (area.widthTiles * TILE_SIZE)) / TILE_SIZE).toInt() - 28
        if (stopTile <= 28) return
        var tx = 26
        var toggle = 0
        while (tx < stopTile && tx in area.grid.indices) {
            var groundY = -1
            for (y in 8 until WORLD_HEIGHT_TILES) {
                val t = area.grid[tx][y].type
                if (t == TileType.GROUND || t == TileType.CASTLE_BRICK || t == TileType.ICE_BLOCK || t == TileType.SAND_BLOCK || t == TileType.DARK_BRICK) {
                    groundY = y
                    break
                }
            }
            if (groundY in 9..13 && area.grid[tx][groundY - 1].type == TileType.EMPTY) {
                val enemyType = when (toggle % 6) {
                    0 -> EnemyType.RED_KOOPA
                    1 -> EnemyType.BOMB_OMB
                    2 -> if (world >= 2) EnemyType.SHIELD_KNIGHT else EnemyType.ARMORED_KOOPA
                    3 -> EnemyType.FAST_RUNNER
                    4 -> if (world >= 5) EnemyType.SHADOW_ASSASSIN else EnemyType.GOOMBA
                    else -> if (world >= 4) EnemyType.AEGIS_MAGE else EnemyType.GOOMBA
                }
                val h = if (enemyType in setOf(EnemyType.RED_KOOPA, EnemyType.ARMORED_KOOPA, EnemyType.SHIELD_KNIGHT, EnemyType.AEGIS_MAGE)) 20f else 15f
                area.enemies += EnemyEntity(
                    id = allocId(),
                    type = enemyType,
                    x = tx * TILE_SIZE,
                    y = groundY * TILE_SIZE - h,
                    vx = if (toggle % 2 == 0) -55f else 55f,
                    vy = 0f,
                    width = 14f,
                    height = h,
                    hp = if (enemyType == EnemyType.SHIELD_KNIGHT || enemyType == EnemyType.AEGIS_MAGE) 4 else 1,
                    maxHp = if (enemyType == EnemyType.SHIELD_KNIGHT || enemyType == EnemyType.AEGIS_MAGE) 4 else 1,
                    armorHits = if (enemyType == EnemyType.ARMORED_KOOPA || enemyType == EnemyType.AEGIS_MAGE) 2 else 0
                )
                toggle++
            }
            tx += 24
        }
    }

    private fun resetMarioAtSpawn(useCheckpoint: Boolean = false) {
        if (useCheckpoint && checkpointX != null && checkpointY != null) {
            mario.x = checkpointX!!
            mario.y = checkpointY!!
            cameraX = (mario.x - viewportWidthPx * 0.35f).coerceIn(
                0f, (activeArea.widthTiles * TILE_SIZE - viewportWidthPx).coerceAtLeast(0f)
            )
        } else {
            mario.x = activeArea.spawnX
            mario.y = activeArea.spawnY
            cameraX = 0f
        }
        mario.vx = 0f
        mario.vy = 0f
        mario.facingRight = true
        mario.onGround = false
        mario.ducking = false
        mario.skidding = false
        mario.invulnerableTimer = 0f
        mario.starTimer = 0f
        mario.growTimer = 0f
        mario.fireThrowTimer = 0f
        mario.stompCombo = 0
        mario.coyoteTimer = 0f
        mario.jumpBufferTimer = 0f
        mario.wallSliding = false
        mario.wallSlideDir = 0
        mario.wallJumpLockTimer = 0f
        mario.groundPounding = false
        mario.doubleJumpUsed = false
        mario.dashTimer = 0f
        mario.dashCooldown = 0f
        mario.akFireCooldown = 0f
        mario.akRecoilTimer = 0f
        mario.muzzleFlashTimer = 0f
        mario.magicCooldown = 0f
        mario.elementCooldown = 0f
        mario.swordSlashTimer = 0f
        mario.swordCooldown = 0f
        flagpoleFlagY = 38f
        screenShakeTimer = 0f
        screenShakeX = 0f
        screenShakeY = 0f
        hitStopTimer = 0f
        slowMoTimer = 0f
        bossArenaLockedId = null
        bossArenaLeftX = 0f
        bossArenaRightX = 0f
    }

    private fun clearTransientEntities() {
        fireballs.clear()
        bullets.clear()
        magicProjectiles.clear()
        gravityVortices.clear()
        laserBeams.clear()
        lightningArcs.clear()
        swordWaves.clear()
        bossProjectiles.clear()
        groundHazards.clear()
        explosions.clear()
        swordSlashes.clear()
        shellCasings.clear()
        sparks.clear()
        weatherParticles.clear()
        dashGhosts.clear()
        bowserFires.clear()
        brickParticles.clear()
        popCoins.clear()
        scorePopups.clear()
    }

    fun togglePause() {
        if (phase == GamePhase.PLAYING) {
            phase = GamePhase.PAUSED
            audio.setPaused(true)
            audio.playSfx(SfxType.PAUSE)
        } else if (phase == GamePhase.PAUSED) {
            phase = GamePhase.PLAYING
            audio.setPaused(false)
        }
    }

    fun restartCurrentStage() {
        checkpointX = null
        checkpointY = null
        checkpointSubArea = false
        emergencyReviveUsedInStage = false
        resetMarioCombatFields()
        applyCharacterInnateTraits()
        audio.setPaused(false)
        beginStageIntro(keepCheckpoint = false)
    }

    fun quitToTitle() {
        audio.setPaused(false)
        audio.stopMusic()
        phase = GamePhase.TITLE
        loadDemoLevel()
    }

    fun continueFromStageGrade() {
        if (phase != GamePhase.STAGE_CLEAR_GRADE) return
        stageGradeStats = null
        val maxStage = when (gameMode) {
            GameMode.BOSS_RUSH -> 14
            else -> TOTAL_STORY_STAGES
        }
        if (stage < maxStage) {
            stage++
            checkpointX = null
            checkpointY = null
            checkpointSubArea = false
            emergencyReviveUsedInStage = false
            beginStageIntro(keepCheckpoint = false)
        } else {
            if (gameMode == GameMode.STORY) {
                progression = progression.copy(
                    highestWorldCleared = TOTAL_WORLDS,
                    highestStageUnlocked = TOTAL_STORY_STAGES,
                    newGamePlusUnlocked = true,
                    achievements = progression.achievements + "فاتح ۱۰۰ دنیا"
                )
                onProgressionChanged(progression)
            }
            phase = GamePhase.VICTORY
            fireworkTimer = 0.05f
        }
    }

    fun update(dt: Float, input: InputState, p2Input: InputState? = null) {
        val rawDt = dt.coerceAtMost(0.05f)
        val clampedDt = if (slowMoTimer > 0f && phase == GamePhase.PLAYING) {
            slowMoTimer = (slowMoTimer - rawDt).coerceAtLeast(0f)
            rawDt * 0.42f
        } else rawDt

        globalAnimTimer += rawDt
        updateScreenShake(rawDt)

        activeDialogue?.let { dlg ->
            dlg.timer -= rawDt
            if (dlg.timer <= 0f) activeDialogue = null
        }

        if (hitStopTimer > 0f && phase == GamePhase.PLAYING) {
            hitStopTimer = (hitStopTimer - rawDt).coerceAtLeast(0f)
            updateParticlesAndPopups(rawDt)
            return
        }

        when (phase) {
            GamePhase.TITLE, GamePhase.PAUSED, GamePhase.WEAPON_SELECT,
            GamePhase.MAGIC_SELECT, GamePhase.ELEMENT_SELECT, GamePhase.ITEM_TUTORIAL,
            GamePhase.STAGE_CLEAR_GRADE -> {}
            GamePhase.WORLD_INTRO -> {
                phaseTimer -= rawDt
                if (phaseTimer <= 0f) {
                    phase = GamePhase.PLAYING
                    audio.setPaused(false)
                    if (settings.musicEnabled) {
                        audio.setMusic(activeArea.theme, starActive = false)
                    }
                }
            }
            GamePhase.PLAYING -> updatePlaying(clampedDt, input, p2Input)
            GamePhase.PIPE_TRANSITION -> {
                phaseTimer -= rawDt
                mario.y += 28f * rawDt
                if (phaseTimer <= 0f) completePipeWarp()
            }
            GamePhase.DYING -> {
                phaseTimer -= rawDt
                if (phaseTimer < 2.25f) {
                    mario.vy += 650f * rawDt
                    mario.y += mario.vy * rawDt
                }
                if (phaseTimer <= 0f) {
                    lives--
                    resetMarioCombatFields()
                    if (lives <= 0) {
                        phase = GamePhase.GAME_OVER
                        phaseTimer = 3.2f
                        audio.playSfx(SfxType.GAME_OVER)
                    } else {
                        isTimeUp = false
                        applyCharacterInnateTraits()
                        beginStageIntro(keepCheckpoint = checkpointX != null)
                    }
                }
            }
            GamePhase.FLAGPOLE_SLIDE -> updateFlagpoleSlide(rawDt)
            GamePhase.CASTLE_WALK -> updateCastleWalk(rawDt)
            GamePhase.BOWSER_DEFEAT -> updateBowserDefeat(rawDt)
            GamePhase.GAME_OVER -> {
                phaseTimer -= rawDt
                if (phaseTimer <= 0f) quitToTitle()
            }
            GamePhase.VICTORY -> {
                updateVictoryFireworks(rawDt)
                updateParticlesAndPopups(rawDt)
            }
        }

        prevJumpHeld = input.jumpHeld
        prevRunFireHeld = input.runFireHeld
        prevDashHeld = input.dashHeld
        prevMagicHeld = input.magicHeld
        prevSwordHeld = input.swordHeld
        prevUltimateHeld = input.ultimateHeld
        prevDownHeld = input.down
    }

    fun getActiveBoss(): EnemyEntity? {
        val mini = activeArea.enemies.firstOrNull {
            it.type.isMiniBoss() && !it.dead && it.state != EnemyState.FLIPPED_DYING &&
                (it.active || abs(mario.x - it.x) <= viewportWidthPx * 0.85f) &&
                abs(mario.x - it.x) <= viewportWidthPx * 1.1f
        }
        if (mini != null) return mini

        val bid = activeArea.bossId ?: activeArea.bowserId ?: return null
        val boss = activeArea.enemies.firstOrNull { it.id == bid } ?: return null
        if (boss.dead || boss.state == EnemyState.FLIPPED_DYING) return null
        if (!boss.active && abs(mario.x - boss.x) > viewportWidthPx * 0.9f) return null
        return boss
    }

    private fun updatePlaying(dt: Float, input: InputState, p2Input: InputState?) {
        stageElapsedSeconds += dt
        if (gameMode != GameMode.SURVIVAL) {
            timeRemaining -= dt * 2.5f
            if (timeRemaining <= 0f) {
                timeRemaining = 0f
                isTimeUp = true
                triggerDeath()
                return
            }
        }

        tickMarioTimers(dt)
        updatePlatforms(dt)
        updateFallingPlatforms(dt)
        updateBouncePads(dt)
        updateTntCrates(dt)
        updateBumpingTiles(dt)
        updateMarioPhysics(dt, input)
        checkCheckpointReached()
        checkHazardTiles()
        if (phase != GamePhase.PLAYING) return

        if (checkPipeWarp(input)) return

        val maxCam = (activeArea.widthTiles * TILE_SIZE - viewportWidthPx).coerceAtLeast(0f)
        val activeBossBeforeCam = getActiveBoss()
        if (activeBossBeforeCam != null && bossAnnouncedId != activeBossBeforeCam.id) {
            bossAnnouncedId = activeBossBeforeCam.id
            bossReinforceMask = 0
            bossReinforceTimer = 0f
            triggerDialogue(VoiceCue.BOSS_APPEAR, activeBossBeforeCam.bossTitle.ifBlank { "باس وارد نبرد شد!" })
            if (settings.musicEnabled) {
                audio.setMusic(activeArea.theme, starActive = mario.starTimer > 0f, bossActive = true)
            }
        }
        updateBossArenaLock(activeBossBeforeCam)
        val activeBoss = getActiveBoss()
        val lockedArena = getBossArenaBounds()
        if (lockedArena != null) {
            val (lockLeft, lockRight) = lockedArena
            val arenaW = lockRight - lockLeft
            val desiredCam = if (arenaW <= viewportWidthPx) {
                ((lockLeft + lockRight) * 0.5f - viewportWidthPx * 0.5f).safeCoerceIn(0f, maxCam)
            } else {
                val maxArenaCam = (lockRight - viewportWidthPx).coerceAtLeast(lockLeft)
                val centerBias = if (activeBoss != null) (mario.x * 0.65f + (activeBoss.x + activeBoss.width * 0.5f) * 0.35f) else mario.x
                (centerBias - viewportWidthPx * 0.5f).safeCoerceIn(lockLeft, maxArenaCam).safeCoerceIn(0f, maxCam)
            }
            if (abs(desiredCam - cameraX) > viewportWidthPx * 0.75f || abs(desiredCam - cameraX) < 0.75f) {
                cameraX = desiredCam
            } else {
                cameraX += (desiredCam - cameraX) * (dt * 7.5f).coerceAtMost(1f)
            }
        } else {
            val targetCam = (mario.x - viewportWidthPx * 0.40f).safeCoerceIn(0f, maxCam)
            if (activeBoss != null && activeBoss.x < cameraX + 12f) {
                // Smoothly pull camera left so a player never gets stranded from a visible boss
                val revealCam = (activeBoss.x - 24f).safeCoerceIn(0f, maxCam)
                if (abs(revealCam - cameraX) > viewportWidthPx * 0.75f) {
                    cameraX = revealCam
                } else {
                    cameraX += (revealCam - cameraX) * (dt * 6f).coerceAtMost(1f)
                }
            } else if (targetCam > cameraX) {
                cameraX = targetCam.coerceAtMost(maxCam)
            }
        }

        if (mario.y > WORLD_HEIGHT_PX + 12f) {
            triggerDeath()
            return
        }

        // Boss unexpected reinforcements & parachute supply
        if (activeBoss != null) {
            updateBossReinforcements(dt, activeBoss)
        }
        if (activeBoss != null && (!mario.hasAk47 || (!difficulty.infiniteAmmo && mario.akAmmo <= 0 && mario.reserveAmmo <= 0)) && mario.magicType == MagicType.NONE) {
            bossSupplyTimer += dt
            if (bossSupplyTimer >= 7.5f && activeArea.items.none { it.type == ItemType.SUPER_MUSHROOM || it.type == ItemType.AMMO_CRATE }) {
                bossSupplyTimer = 0f
                val maxDropX = ((activeArea.bossArenaStopX ?: (mario.x + 40f)) - 24f).coerceAtLeast(24f)
                val dropX = (mario.x + 28f).safeCoerceIn(cameraX + 16f, maxDropX)
                val dropType = if (!mario.hasAk47) ItemType.SUPER_MUSHROOM else ItemType.AMMO_CRATE
                activeArea.items += ItemEntity(
                    id = allocId(), type = dropType, x = dropX, y = 2.5f * TILE_SIZE, vx = 20f, vy = 32f, parachute = true
                )
                addPopup("بسته تدارکات!", dropX, 2f * TILE_SIZE, 0xFF4ADE80L)
            }
        }

        // Boss Rush auto-advance when boss is defeated
        if (gameMode == GameMode.BOSS_RUSH) {
            val endBoss = activeArea.enemies.firstOrNull { it.id == activeArea.bossId && !it.dead && it.state != EnemyState.FLIPPED_DYING }
            if (endBoss == null) {
                bossRushDelayTimer += dt
                if (bossRushDelayTimer >= 1.4f) {
                    progression = progression.copy(bestBossRushStage = maxOf(progression.bestBossRushStage, stage))
                    onProgressionChanged(progression)
                    enterStageClearGrade()
                    return
                }
            }
        }

        // Survival mode endless wave spawner
        if (gameMode == GameMode.SURVIVAL) {
            updateSurvivalSpawner(dt)
        }

        val flagX = activeArea.flagpoleX
        if (flagX != null && mario.x + mario.width >= flagX - 2f && mario.x <= flagX + 8f) {
            val endBoss = activeArea.enemies.firstOrNull { it.id == activeArea.bossId && !it.dead && it.state != EnemyState.FLIPPED_DYING }
            if (endBoss == null) {
                startFlagpoleSlide(flagX)
                return
            }
        }

        if (checkAxeCollision()) {
            startBowserDefeat()
            return
        }

        handleCombatInputs(input)
        updateBullets(dt)
        updateFireballs(dt)
        updateMagicProjectiles(dt)
        updateGravityVortices(dt)
        updateGroundHazards(dt)
        updateSwordWaves(dt)
        updateBossProjectiles(dt)
        updateFireBars(dt)
        updateBowserFires(dt)
        updateItems(dt)
        updateEnemies(dt)
        RandomEventSystem.update(this, dt)
        CompanionSystem.updateCompanion(this, dt, p2Input)
        updateWeatherParticles(dt)
        updateParticlesAndPopups(dt)
    }

    private fun tickMarioTimers(dt: Float) {
        if (mario.invulnerableTimer > 0f) mario.invulnerableTimer = (mario.invulnerableTimer - dt).coerceAtLeast(0f)
        if (mario.growTimer > 0f) mario.growTimer = (mario.growTimer - dt).coerceAtLeast(0f)
        if (mario.fireThrowTimer > 0f) mario.fireThrowTimer = (mario.fireThrowTimer - dt).coerceAtLeast(0f)
        if (mario.dashCooldown > 0f) mario.dashCooldown = (mario.dashCooldown - dt).coerceAtLeast(0f)
        if (mario.akFireCooldown > 0f) mario.akFireCooldown = (mario.akFireCooldown - dt).coerceAtLeast(0f)
        if (mario.akRecoilTimer > 0f) mario.akRecoilTimer = (mario.akRecoilTimer - dt).coerceAtLeast(0f)
        if (mario.muzzleFlashTimer > 0f) mario.muzzleFlashTimer = (mario.muzzleFlashTimer - dt).coerceAtLeast(0f)
        if (mario.magicCooldown > 0f) mario.magicCooldown = (mario.magicCooldown - dt).coerceAtLeast(0f)
        if (mario.elementCooldown > 0f) mario.elementCooldown = (mario.elementCooldown - dt).coerceAtLeast(0f)
        if (mario.swordSlashTimer > 0f) mario.swordSlashTimer = (mario.swordSlashTimer - dt).coerceAtLeast(0f)
        if (mario.swordCooldown > 0f) mario.swordCooldown = (mario.swordCooldown - dt).coerceAtLeast(0f)
        if (mario.yoshiTongueTimer > 0f) mario.yoshiTongueTimer = (mario.yoshiTongueTimer - dt).coerceAtLeast(0f)
        if (mario.speedBoostTimer > 0f) mario.speedBoostTimer = (mario.speedBoostTimer - dt).coerceAtLeast(0f)
        if (mario.explosiveBoostTimer > 0f) mario.explosiveBoostTimer = (mario.explosiveBoostTimer - dt).coerceAtLeast(0f)
        if (mario.wallJumpLockTimer > 0f) mario.wallJumpLockTimer = (mario.wallJumpLockTimer - dt).coerceAtLeast(0f)
        if (mario.giantTimer > 0f) mario.giantTimer = (mario.giantTimer - dt).coerceAtLeast(0f)
        if (mario.invisibilityTimer > 0f) mario.invisibilityTimer = (mario.invisibilityTimer - dt).coerceAtLeast(0f)
        if (mario.multiJumpTimer > 0f) mario.multiJumpTimer = (mario.multiJumpTimer - dt).coerceAtLeast(0f)
        if (mario.magnetTimer > 0f) mario.magnetTimer = (mario.magnetTimer - dt).coerceAtLeast(0f)
        if (mario.secondaryPowerCooldown > 0f) mario.secondaryPowerCooldown = (mario.secondaryPowerCooldown - dt).coerceAtLeast(0f)

        // Magazine reload timer completion
        if (mario.akReloadTimer > 0f) {
            mario.akReloadTimer = (mario.akReloadTimer - dt).coerceAtLeast(0f)
            if (mario.akReloadTimer <= 0f) {
                val cap = maxAmmoForWeapon(mario.weaponType)
                val needed = (cap - mario.akAmmo).coerceAtLeast(0)
                val transfer = minOf(needed, mario.reserveAmmo)
                mario.akAmmo += transfer
                mario.reserveAmmo -= transfer
                CombatSystem.writeMarioToActiveSlot(this)
                addPopup("خشاب پر شد!", mario.x, mario.y - 12f, 0xFF4ADE80L)
            }
        }

        if (mario.comboTimer > 0f) {
            mario.comboTimer = (mario.comboTimer - dt).coerceAtLeast(0f)
            if (mario.comboTimer <= 0f) mario.comboCount = 0
        }

        if (mario.overdriveTimer > 0f) {
            mario.overdriveTimer = (mario.overdriveTimer - dt).coerceAtLeast(0f)
            mario.overdriveMeter = (mario.overdriveTimer / 6.0f) * 100f
            if ((globalAnimTimer * 25f).toInt() % 3 == 0) {
                sparks += SparkParticle(
                    mario.x + Random.nextFloat() * mario.width,
                    mario.y + Random.nextFloat() * mario.height,
                    -mario.vx * 0.1f, -24f, 0xFFFACC15L, 2.2f, 0.22f, 0.22f
                )
            }
        }
        if (mario.rageTimer > 0f) {
            mario.rageTimer = (mario.rageTimer - dt).coerceAtLeast(0f)
            mario.rageMeter = (mario.rageTimer / 7.0f) * 100f
        }
        if (mario.shadowCloneTimer > 0f) mario.shadowCloneTimer = (mario.shadowCloneTimer - dt).coerceAtLeast(0f)
        if (mario.orbitBladesTimer > 0f) {
            mario.orbitBladesTimer = (mario.orbitBladesTimer - dt).coerceAtLeast(0f)
            mario.orbitAngle += 5.2f * dt
            updateOrbitBladesCollisions()
        }
        if (mario.starTimer > 0f) {
            mario.starTimer = (mario.starTimer - dt).coerceAtLeast(0f)
            if (mario.starTimer <= 0f && settings.musicEnabled) {
                audio.setMusic(activeArea.theme, starActive = false, bossActive = getActiveBoss() != null)
            }
        }
    }

    private fun updateSurvivalSpawner(dt: Float) {
        val aliveCount = activeArea.enemies.count { !it.dead && it.state != EnemyState.FLIPPED_DYING }
        survivalWaveTimer += dt
        if (aliveCount == 0 || survivalWaveTimer >= 16f) {
            survivalWaveTimer = 0f
            survivalWave++
            progression = progression.copy(bestSurvivalWave = maxOf(progression.bestSurvivalWave, survivalWave))
            onProgressionChanged(progression)
            addPopup("موج $survivalWave!", mario.x, mario.y - 24f, 0xFFFACC15L)
            grantXp(25 + survivalWave * 5)

            val spawnCount = (2 + survivalWave / 2).coerceAtMost(7)
            for (i in 0 until spawnCount) {
                val fromRight = i % 2 == 0
                val sx = if (fromRight) 40f * TILE_SIZE else 4f * TILE_SIZE
                val type = when ((survivalWave + i) % 7) {
                    0 -> EnemyType.GOOMBA
                    1 -> EnemyType.FAST_RUNNER
                    2 -> EnemyType.ARMORED_KOOPA
                    3 -> EnemyType.FIRE_IMP
                    4 -> EnemyType.SNIPER_SHYGUY
                    5 -> EnemyType.GIANT_BRUTE
                    else -> EnemyType.BOMB_OMB
                }
                activeArea.enemies += EnemyEntity(
                    id = allocId(), type = type, x = sx, y = 11f * TILE_SIZE,
                    vx = (if (fromRight) -52f else 52f) * difficulty.enemySpeedMult,
                    vy = 0f, active = true,
                    hp = if (type == EnemyType.GIANT_BRUTE) 5 else 2,
                    maxHp = if (type == EnemyType.GIANT_BRUTE) 5 else 2,
                    armorHits = if (type == EnemyType.ARMORED_KOOPA) 2 else 0
                )
            }
            if (survivalWave % 2 == 0) {
                activeArea.items += ItemEntity(
                    id = allocId(),
                    type = if (survivalWave % 4 == 0) ItemType.ELEMENT_ORB_FIRE else ItemType.HEALTH_HEART,
                    x = 24f * TILE_SIZE, y = 4f * TILE_SIZE, vx = 0f, vy = 20f, parachute = true
                )
            }
        }
    }

    private fun handleCombatInputs(input: InputState) {
        if (mario.ducking) return
        val fireJustPressed = input.runFireHeld && !prevRunFireHeld
        CombatSystem.handleWeapons(this, input, fireJustPressed)

        val magicJustPressed = input.magicHeld && !prevMagicHeld
        if (magicJustPressed) {
            CombatSystem.castSpecialOrElement(this)
        }

        val ultJustPressed = input.ultimateHeld && !prevUltimateHeld
        if (ultJustPressed) {
            CombatSystem.castUltimate(this)
        }

        val swordJustPressed = input.swordHeld && !prevSwordHeld
        if (swordJustPressed) {
            if (mario.ridingYoshi && mario.yoshiTongueTimer <= 0f) {
                performYoshiTongue()
            } else if (mario.hasSword && mario.swordCooldown <= 0f) {
                performSwordSlash()
            }
        }
    }

    private fun performYoshiTongue() {
        mario.yoshiTongueTimer = 0.24f
        audio.playSfx(SfxType.YOSHI_GULP)
        val dir = if (mario.facingRight) 1f else -1f
        val tx = if (mario.facingRight) mario.x + mario.width else mario.x - 42f
        val tw = 42f
        val ty = mario.y + 4f
        for (e in activeArea.enemies.toList()) {
            if (e.dead || e.type.isBoss() || e.type == EnemyType.PODOBOO) continue
            if (aabbOverlap(tx, ty, tw, 16f, e.x, e.y, e.width, e.height)) {
                e.dead = true
                mario.hp = (mario.hp + 20).coerceAtMost(mario.maxHp)
                addScore(300, e.x, e.y)
                addPopup("+20 HP", mario.x, mario.y - 16f, 0xFF4ADE80L)
                break
            }
        }
    }

    internal fun spawnPowerBall() {
        val dir = if (mario.facingRight) 1f else -1f
        fireballs += FireballEntity(
            id = allocId(),
            x = if (mario.facingRight) mario.x + mario.width else mario.x - 8f,
            y = mario.y + 8f,
            vx = dir * 225f,
            vy = 40f,
            isIceBall = mario.hasIcePower,
            isPoisonOrb = mario.hasPoisonPower
        )
        mario.fireThrowTimer = 0.14f
        audio.playSfx(if (mario.hasIcePower) SfxType.MAGIC_ICE else if (mario.hasPoisonPower) SfxType.POISON_SPLASH else SfxType.FIREBALL)
    }

    internal fun castClassicMagicSpell() {
        val dir = if (mario.facingRight) 1f else -1f
        val castX = if (mario.facingRight) mario.x + mario.width + 4f else mario.x - 14f
        val castY = mario.y + (if (mario.form == MarioForm.SMALL) 3f else 9f)
        val cdScale = (if (selectedCharacter == PlayableCharacter.PEACH) 0.72f else 1f) * progression.cooldownReductionMult()
        mario.fireThrowTimer = 0.18f

        when (mario.magicType) {
            MagicType.LIGHTNING -> {
                magicProjectiles += MagicProjectileEntity(allocId(), MagicType.LIGHTNING, castX, castY, dir * 480f, 0f, life = 0.75f)
                mario.magicCooldown = 0.45f * cdScale
                audio.playSfx(SfxType.MAGIC_LIGHTNING)
            }
            MagicType.ICE -> {
                for (vyIce in listOf(-28f, 22f)) {
                    magicProjectiles += MagicProjectileEntity(allocId(), MagicType.ICE, castX, castY, dir * 275f, vyIce, life = 1.0f)
                }
                mario.magicCooldown = 0.48f * cdScale
                audio.playSfx(SfxType.MAGIC_ICE)
            }
            MagicType.FIRE -> {
                for (vyFire in listOf(-45f, 35f)) {
                    fireballs += FireballEntity(allocId(), castX, castY, dir * 240f, vyFire)
                }
                magicProjectiles += MagicProjectileEntity(allocId(), MagicType.FIRE, castX, castY - 2f, dir * 290f, 0f, life = 0.90f)
                mario.magicCooldown = 0.42f * cdScale
                audio.playSfx(SfxType.FIREBALL)
            }
            MagicType.WIND -> {
                magicProjectiles += MagicProjectileEntity(allocId(), MagicType.WIND, castX, castY - 8f, dir * 240f, 0f, life = 1.25f)
                mario.magicCooldown = 0.50f * cdScale
                audio.playSfx(SfxType.MAGIC_WIND)
            }
            MagicType.EARTHQUAKE -> {
                triggerEarthquakeAtPlayer(2, ElementType.EARTH)
                mario.magicCooldown = 0.80f * cdScale
            }
            MagicType.SHADOW_CLONE -> {
                mario.shadowCloneTimer = 8.0f
                spawnDustPuff(mario.x + mario.width * 0.5f, mario.y + mario.height * 0.5f, 0xFFA78BFAL)
                addPopup("همزاد سایه!", mario.x, mario.y - 16f, 0xFFA78BFAL)
                mario.magicCooldown = 0.70f * cdScale
                audio.playSfx(SfxType.CLONE_SUMMON)
            }
            MagicType.GRAVITY_VORTEX -> {
                gravityVortices += GravityVortexEntity(allocId(), castX + dir * 28f, castY, dir * 48f, 0f)
                mario.magicCooldown = 0.75f * cdScale
                audio.playSfx(SfxType.VORTEX_PULL)
            }
            MagicType.ORBIT_BLADES -> {
                mario.orbitBladesTimer = 8.5f
                addPopup("تیغه‌های نورانی!", mario.x, mario.y - 16f, 0xFF2DD4BFL)
                mario.magicCooldown = 0.70f * cdScale
                audio.playSfx(SfxType.SWORD_UNLOCK)
            }
            MagicType.METEOR_SHOWER -> {
                for (i in -1..1) {
                    magicProjectiles += MagicProjectileEntity(
                        allocId(), MagicType.METEOR_SHOWER,
                        castX + i * 16f, (castY - 26f).coerceAtLeast(12f),
                        dir * 210f + i * 28f, 130f, life = 0.95f, elementOverride = ElementType.FIRE
                    )
                }
                mario.magicCooldown = 0.78f * cdScale
                audio.playSfx(SfxType.RPG_LAUNCH)
            }
            MagicType.CHRONO_FREEZE -> {
                activeArea.enemies.forEach { e ->
                    if (!e.dead && !e.type.isBoss() && abs(e.x - mario.x) < 120f) {
                        e.state = EnemyState.FROZEN
                        e.frozenTimer = 4.5f
                    }
                }
                magicProjectiles += MagicProjectileEntity(
                    allocId(), MagicType.CHRONO_FREEZE, castX, castY, dir * 285f, 0f, life = 0.95f, elementOverride = ElementType.WATER
                )
                mario.magicCooldown = 0.72f * cdScale
                audio.playSfx(SfxType.MAGIC_ICE)
            }
            MagicType.CHAIN_JUDGMENT -> {
                magicProjectiles += MagicProjectileEntity(
                    allocId(), MagicType.CHAIN_JUDGMENT, castX, castY, dir * 460f, 0f, life = 0.75f
                )
                mario.magicCooldown = 0.58f * cdScale
                audio.playSfx(SfxType.MAGIC_LIGHTNING)
            }
            MagicType.CRYSTAL_AEGIS -> {
                mario.hasEnergyShield = true
                mario.armorStacks = (mario.armorStacks + 1).coerceAtMost(3)
                mario.orbitBladesTimer = maxOf(mario.orbitBladesTimer, 7.5f)
                addPopup("حفاظ کریستالی!", mario.x, mario.y - 16f, 0xFF38BDF8L)
                mario.magicCooldown = 0.85f * cdScale
                audio.playSfx(SfxType.SHIELD_BLOCK)
            }
            MagicType.NONE -> {}
        }
    }

    internal fun triggerEarthquakeAtPlayer(dmg: Int, element: ElementType?) {
        triggerScreenShake(7.5f, 0.35f)
        audio.playSfx(SfxType.EARTHQUAKE)
        val cx = mario.x + mario.width * 0.5f
        val cy = mario.y + mario.height
        for (i in -4..4) {
            sparks += SparkParticle(
                cx + i * 24f, cy - 2f, i * 16f, -90f - Random.nextFloat() * 45f,
                0xFFD97706L, 3.2f, 0.35f, 0.35f
            )
        }
        for (e in activeArea.enemies.toList()) {
            if (e.dead || e.state == EnemyState.FLIPPED_DYING || e.state == EnemyState.SQUISHED) continue
            if (e.type == EnemyType.PODOBOO) continue
            val ex = e.x + e.width * 0.5f
            if (abs(ex - cx) <= 135f) {
                e.hitFlashTimer = 0.16f
                if (e.type.isBoss()) {
                    damageBoss(e, dmg, BossHitSource.MAGIC)
                } else {
                    applyEnemyDamage(e, dmg, if (ex >= cx) 80f else -80f, 0xFFD97706L, isCrit = false, element = element)
                }
            }
        }
    }

    private fun performSwordSlash() {
        val dir = if (mario.facingRight) 1f else -1f
        val slashW = 38f
        val slashH = 28f
        val slashX = if (mario.facingRight) mario.x + mario.width - 2f else mario.x - slashW + 2f
        val slashY = mario.y - 4f

        mario.swordSlashTimer = 0.22f
        mario.swordCooldown = 0.32f
        swordSlashes += SwordSlashEffect(x = slashX, y = slashY, facingRight = mario.facingRight)
        audio.playSfx(SfxType.SWORD_SLASH)

        swordWaves += SwordWaveProjectile(
            id = allocId(), x = slashX + (if (mario.facingRight) 12f else 0f),
            y = mario.y + 4f, vx = dir * 270f, facingRight = mario.facingRight
        )

        for (bf in bowserFires.toList()) {
            if (aabbOverlap(slashX, slashY, slashW, slashH, bf.x, bf.y, 18f, 10f)) {
                spawnImpactSparks(bf.x + 8f, bf.y + 4f, 0xFF38BDF8L)
                bowserFires.remove(bf)
            }
        }
        for (bp in bossProjectiles.toList()) {
            if (aabbOverlap(slashX, slashY, slashW, slashH, bp.x, bp.y, bp.damageWidth, bp.damageHeight)) {
                spawnImpactSparks(bp.x, bp.y, 0xFF38BDF8L)
                bossProjectiles.remove(bp)
            }
        }
        checkBulletTntHit(slashX, slashY, slashW, slashH)

        for (e in activeArea.enemies.toList()) {
            if (e.dead || !e.active || e.state == EnemyState.FLIPPED_DYING || e.state == EnemyState.SQUISHED) continue
            if (e.type == EnemyType.PODOBOO) continue
            if (aabbOverlap(slashX, slashY, slashW, slashH, e.x, e.y, e.width, e.height)) {
                if (e.type.isBoss()) {
                    damageBoss(e, 2, BossHitSource.SWORD)
                } else {
                    applyEnemyDamage(e, 3, dir * 95f, 0xFF38BDF8L, isCrit = false, element = mario.primaryElement)
                }
            }
        }
    }

    private fun updateOrbitBladesCollisions() {
        val cx = mario.x + mario.width * 0.5f
        val cy = mario.y + mario.height * 0.5f
        val radius = 26f
        for (i in 0 until 3) {
            val ang = mario.orbitAngle + i * 2.094f
            val bx = cx + cos(ang) * radius
            val by = cy + sin(ang) * radius
            bossProjectiles.removeAll { bp ->
                val hit = aabbOverlap(bx - 6f, by - 6f, 12f, 12f, bp.x, bp.y, bp.damageWidth, bp.damageHeight)
                if (hit) spawnImpactSparks(bx, by, 0xFF2DD4BFL)
                hit
            }
            for (e in activeArea.enemies.toList()) {
                if (e.dead || !e.active || e.state == EnemyState.FLIPPED_DYING || e.state == EnemyState.SQUISHED) continue
                if (e.type == EnemyType.PODOBOO) continue
                if (aabbOverlap(bx - 7f, by - 7f, 14f, 14f, e.x, e.y, e.width, e.height)) {
                    if (e.type.isBoss()) damageBoss(e, 1, BossHitSource.MAGIC)
                    else applyEnemyDamage(e, 2, if (e.x >= cx) 75f else -75f, 0xFF2DD4BFL, false, null)
                }
            }
        }
    }

    private fun updateMarioPhysics(dt: Float, input: InputState) {
        val jumpJustPressed = input.jumpHeld && !prevJumpHeld
        val dashJustPressed = input.dashHeld && !prevDashHeld
        val downJustPressed = input.down && !prevDownHeld

        // Check water tiles, underwater stage, or flash flood
        val centerTx = ((mario.x + mario.width * 0.5f) / TILE_SIZE).toInt().coerceIn(0, activeArea.widthTiles - 1)
        val centerTy = ((mario.y + mario.height * 0.5f) / TILE_SIZE).toInt().coerceIn(0, WORLD_HEIGHT_TILES - 1)
        val tileAtCenter = activeArea.grid[centerTx][centerTy].type
        val inWaterTile = tileAtCenter == TileType.WATER_TOP || tileAtCenter == TileType.WATER_BODY
        val inFloodWater = activeEvent?.type == DynamicEventType.FLASH_FLOOD &&
            activeEvent?.triggered == true && (mario.y + mario.height > flashFloodY + 4f)
        mario.inWater = activeArea.isUnderwaterStage || inWaterTile || inFloodWater

        val waterImmune = selectedCharacter == PlayableCharacter.WATER_HERO || mario.primaryElement == ElementType.WATER
        if (mario.inWater && !waterImmune) {
            mario.oxygen = (mario.oxygen - 4.8f * dt).coerceAtLeast(0f)
            if (mario.oxygen <= 0f) {
                oxygenChipTimer += dt
                if (oxygenChipTimer >= 1.2f) {
                    oxygenChipTimer = 0f
                    damageMario()
                    if (phase != GamePhase.PLAYING) return
                }
            }
        } else {
            mario.oxygen = (mario.oxygen + 38f * dt).coerceAtMost(100f)
            oxygenChipTimer = 0f
        }

        // Check quicksand under feet
        val footTy = ((mario.y + mario.height + 1f) / TILE_SIZE).toInt().coerceIn(0, WORLD_HEIGHT_TILES - 1)
        val standingTile = activeArea.grid[centerTx][footTy].type
        val onIce = standingTile == TileType.ICE_BLOCK
        val inQuicksand = standingTile == TileType.QUICKSAND

        if (jumpJustPressed) {
            mario.jumpBufferTimer = 0.11f
        } else if (mario.jumpBufferTimer > 0f) {
            mario.jumpBufferTimer = (mario.jumpBufferTimer - dt).coerceAtLeast(0f)
        }

        mario.ducking = mario.form != MarioForm.SMALL && mario.onGround && input.down && !mario.inWater

        if (!mario.onGround && !mario.inWater && downJustPressed && !mario.groundPounding && mario.dashTimer <= 0f) {
            mario.groundPounding = true
            mario.vx *= 0.25f
            mario.vy = 360f
        }

        if (dashJustPressed && mario.dashCooldown <= 0f && !mario.ducking) {
            val moveSign = when {
                input.analogX < -0.15f || input.left -> -1f
                input.analogX > 0.15f || input.right -> 1f
                mario.facingRight -> 1f
                else -> -1f
            }
            mario.facingRight = moveSign > 0f
            mario.dashDir = moveSign
            mario.dashTimer = 0.14f
            mario.dashCooldown = if (selectedCharacter == PlayableCharacter.SHADOW_NINJA) 0.50f else 0.85f
            val agilityMult = 1f + progression.agilityBonusPct()
            mario.vx = moveSign * 290f * agilityMult
            mario.vy = 0f
            mario.groundPounding = false
            dashGhostTimer = 0f
            audio.playSfx(SfxType.DASH)
            spawnDustPuff(mario.x + mario.width * 0.5f, mario.y + mario.height * 0.5f, 0xFF06B6D4L)
        }

        if (mario.dashTimer > 0f) {
            mario.dashTimer = (mario.dashTimer - dt).coerceAtLeast(0f)
            mario.vx = mario.dashDir * 290f * (1f + progression.agilityBonusPct())
            mario.vy = 0f
            dashGhostTimer -= dt
            if (dashGhostTimer <= 0f) {
                dashGhosts += DashGhost(mario.x, mario.y, mario.height, mario.facingRight)
                dashGhostTimer = 0.032f
            }
        } else {
            val charMult = selectedCharacter.speedMultiplier *
                (1f + progression.upgradeLevelFor(selectedCharacter) * 0.025f) *
                (if (mario.speedBoostTimer > 0f) 1.32f else 1f) *
                (if (mario.giantTimer > 0f) 1.08f else 1f) *
                (if (mario.ridingYoshi) 1.12f else 1f) *
                (if (inQuicksand) 0.50f else 1f) *
                (if (mario.inWater) (if (waterImmune) 0.96f else 0.74f) else 1f)

            val analogMag = when {
                abs(input.analogX) > 0.12f -> abs(input.analogX).coerceIn(0f, 1f)
                input.left || input.right -> 1f
                else -> 0f
            }
            val sprinting = input.runFireHeld
            val baseMax = if (sprinting) 148f else 92f
            val speedCurve = if (analogMag > 0f) (0.70f + 0.30f * analogMag) else 1f
            val maxSpeed = baseMax * charMult * speedCurve
            val accel = when {
                !mario.onGround -> 240f
                sprinting -> 360f
                else -> 270f
            } * charMult
            val decel = if (onIce) 72f else 290f
            val skidDecel = if (onIce) 180f else 640f

            mario.skidding = false
            val moveDir = when {
                mario.ducking || mario.groundPounding || mario.wallJumpLockTimer > 0f -> 0
                input.analogX < -0.12f || (input.left && !input.right) -> -1
                input.analogX > 0.12f || (input.right && !input.left) -> 1
                else -> 0
            }

            if (moveDir != 0) {
                val targetSign = moveDir.toFloat()
                if (mario.vx * targetSign < -15f && mario.onGround) {
                    mario.skidding = true
                    mario.vx += targetSign * skidDecel * dt
                    if ((globalAnimTimer * 25f).toInt() % 3 == 0) {
                        spawnDustPuff(mario.x + mario.width * 0.5f, mario.y + mario.height, 0xFFE2E8F0L)
                    }
                } else {
                    val speedInDir = mario.vx * targetSign
                    if (speedInDir > maxSpeed) {
                        val slowed = speedInDir - 240f * dt
                        mario.vx = targetSign * slowed.coerceAtLeast(maxSpeed)
                    } else {
                        val nextSpeed = (speedInDir + accel * dt).coerceAtMost(maxSpeed)
                        mario.vx = targetSign * nextSpeed
                    }
                }
                if (mario.onGround || abs(mario.vx) > 5f) {
                    mario.facingRight = moveDir > 0
                }
            } else if (mario.onGround) {
                if (abs(mario.vx) <= decel * dt) {
                    mario.vx = 0f
                } else {
                    mario.vx -= kotlin.math.sign(mario.vx) * decel * dt
                }
            }

            if (mario.onGround) {
                for (cz in activeArea.conveyorZones) {
                    if (mario.x + mario.width > cz.x && mario.x < cz.x + cz.width && abs((mario.y + mario.height) - cz.y) <= 4f) {
                        mario.x += cz.speed * dt
                    }
                }
            }

            // Wall Slide detection
            mario.wallSliding = false
            mario.wallSlideDir = 0
            if (!mario.onGround && !mario.inWater && mario.vy > 20f && !mario.groundPounding && moveDir != 0) {
                val probeTx = if (moveDir > 0) ((mario.x + mario.width + 1.5f) / TILE_SIZE).toInt() else ((mario.x - 1.5f) / TILE_SIZE).toInt()
                val probeTy = ((mario.y + mario.height * 0.5f) / TILE_SIZE).toInt()
                if (isSolidTileAt(probeTx, probeTy)) {
                    mario.wallSliding = true
                    mario.wallSlideDir = moveDir
                }
            }

            val jumpMult = selectedCharacter.jumpMultiplier * (if (mario.hasWindPower) 1.08f else 1f)
            val doubleJumpAvail = settings.doubleJumpEnabled || selectedCharacter.innateDoubleJump || mario.ridingYoshi

            if (mario.inWater) {
                // Underwater Swim Stroke
                if (jumpJustPressed) {
                    val swimMult = (if (waterImmune) 1.18f else 1.0f) * (1f + progression.agilityBonusPct())
                    mario.vy = -175f * swimMult
                    mario.onGround = false
                    spawnDustPuff(mario.x + mario.width * 0.5f, mario.y + mario.height, 0xFFBAE6FDL)
                    audio.playSfx(SfxType.SWIM_STROKE)
                }
                val swimFall = if (input.down) 140f else 88f
                mario.vy = (mario.vy + 230f * dt).coerceAtMost(swimFall)
                if (mario.y < 10f) {
                    mario.y = 10f
                    if (mario.vy < 0f) mario.vy = 0f
                }
            } else {
                if (mario.jumpBufferTimer > 0f) {
                    if (mario.onGround || mario.coyoteTimer > 0f) {
                        val fastBonus = if (abs(mario.vx) > 105f) -22f else 0f
                        mario.vy = (-354f + fastBonus) * jumpMult
                        mario.onGround = false
                        mario.coyoteTimer = 0f
                        mario.jumpBufferTimer = 0f
                        mario.stompCombo = 0
                        mario.doubleJumpUsed = false
                        mario.airJumpsRemaining = if (mario.multiJumpTimer > 0f) 3 else 0
                        spawnDustPuff(mario.x + mario.width * 0.5f, mario.y + mario.height, 0xFFFFFFFFL)
                        audio.playSfx(if (mario.form == MarioForm.SMALL) SfxType.JUMP_SMALL else SfxType.JUMP_BIG)
                    } else if (mario.wallSliding && mario.wallSlideDir != 0) {
                        mario.vx = -mario.wallSlideDir * 125f
                        mario.vy = -315f * jumpMult
                        mario.facingRight = mario.wallSlideDir < 0
                        mario.wallJumpLockTimer = 0.14f
                        mario.wallSliding = false
                        mario.jumpBufferTimer = 0f
                        spawnDustPuff(mario.x + mario.width * 0.5f, mario.y + mario.height * 0.5f, 0xFF38BDF8L)
                        audio.playSfx(SfxType.JUMP_BIG)
                    } else if (jumpJustPressed && mario.multiJumpTimer > 0f && mario.airJumpsRemaining > 0) {
                        mario.vy = -270f * jumpMult
                        mario.airJumpsRemaining--
                        mario.jumpBufferTimer = 0f
                        spawnDustPuff(mario.x + mario.width * 0.5f, mario.y + mario.height, 0xFF38BDF8L)
                        audio.playSfx(SfxType.DOUBLE_JUMP)
                    } else if (jumpJustPressed && mario.hasFlyingLeaf && mario.flightEnergy > 12f) {
                        mario.vy = -195f * jumpMult
                        mario.flightEnergy = (mario.flightEnergy - 22f).coerceAtLeast(0f)
                        mario.jumpBufferTimer = 0f
                        spawnDustPuff(mario.x + mario.width * 0.5f, mario.y + mario.height, 0xFFFB923CL)
                        audio.playSfx(SfxType.DOUBLE_JUMP)
                    } else if (jumpJustPressed && doubleJumpAvail && !mario.doubleJumpUsed) {
                        mario.vy = -265f * jumpMult
                        mario.doubleJumpUsed = true
                        mario.jumpBufferTimer = 0f
                        spawnDustPuff(mario.x + mario.width * 0.5f, mario.y + mario.height, 0xFFFDE047L)
                        audio.playSfx(SfxType.DOUBLE_JUMP)
                    }
                }

                val gravityShiftMult = if (gravityShiftTimer > 0f) 0.58f else 1f
                val gravity = when {
                    mario.groundPounding -> 2400f
                    mario.vy < 0f && input.jumpHeld -> 920f
                    mario.vy < 0f -> 1850f
                    else -> 1620f
                } * gravityShiftMult
                val maxFall = when {
                    mario.wallSliding -> 72f
                    mario.groundPounding -> 420f
                    inQuicksand -> 45f
                    gravityShiftTimer > 0f -> 235f
                    else -> 340f
                }
                mario.vy = (mario.vy + gravity * dt).coerceAtMost(maxFall)

                if ((selectedCharacter.canGlide || mario.hasFlyingLeaf || mario.hasWindPower) && input.jumpHeld && mario.vy > 85f && !mario.groundPounding) {
                    mario.vy = 85f
                }
            }
        }

        mario.x += mario.vx * dt
        val arenaBounds = getBossArenaBounds()
        if (arenaBounds != null) {
            val (lockLeft, lockRight) = arenaBounds
            if (mario.x < lockLeft) {
                mario.x = lockLeft
                if (mario.vx < 0f) mario.vx = 0f
            }
            if (mario.x + mario.width > lockRight) {
                mario.x = lockRight - mario.width
                if (mario.vx > 0f) mario.vx = 0f
            }
        } else {
            if (mario.x < cameraX) {
                mario.x = cameraX
                if (mario.vx < 0f) mario.vx = 0f
            }
            val activeBoss = getActiveBoss()
            val stopX = activeArea.bossArenaStopX
            if (activeBoss != null && !activeBoss.type.isMiniBoss() && stopX != null && mario.x + mario.width > stopX) {
                mario.x = stopX - mario.width
                if (mario.vx > 0f) mario.vx = 0f
            }
        }
        val maxWorldX = activeArea.widthTiles * TILE_SIZE - mario.width
        if (mario.x > maxWorldX) {
            mario.x = maxWorldX
            mario.vx = 0f
        }
        resolveHorizontalTiles()

        val prevBottom = mario.y + mario.height
        val wasOnGround = mario.onGround
        mario.y += mario.vy * dt
        mario.onGround = false
        resolveVerticalTiles(prevBottom)
        resolvePlatforms(prevBottom)
        resolveFallingPlatforms(prevBottom)
        checkBouncePadCollision(prevBottom)

        if (mario.onGround) {
            mario.coyoteTimer = 0.09f
            mario.doubleJumpUsed = false
            mario.airJumpsRemaining = if (mario.multiJumpTimer > 0f) 3 else 0
            mario.stompCombo = 0
            mario.flightEnergy = (mario.flightEnergy + 65f * dt).coerceAtMost(100f)
            mario.animDistance += abs(mario.vx) * dt
            if (mario.groundPounding) {
                mario.groundPounding = false
                triggerGroundPoundImpact()
            } else if (!wasOnGround && mario.vy == 0f) {
                spawnDustPuff(mario.x + mario.width * 0.5f, mario.y + mario.height, 0xFFCBD5E1L)
            }
        } else if (mario.coyoteTimer > 0f) {
            mario.coyoteTimer = (mario.coyoteTimer - dt).coerceAtLeast(0f)
        }
    }

    private fun checkCheckpointReached() {
        val tx = ((mario.x + mario.width * 0.5f) / TILE_SIZE).toInt().coerceIn(0, activeArea.widthTiles - 1)
        val ty = ((mario.y + mario.height * 0.5f) / TILE_SIZE).toInt().coerceIn(0, WORLD_HEIGHT_TILES - 1)
        for (cx in (tx - 1)..(tx + 1)) {
            for (cy in (ty - 2)..(ty + 1)) {
                if (cx in activeArea.grid.indices && cy in 0 until WORLD_HEIGHT_TILES) {
                    val cell = activeArea.grid[cx][cy]
                    if (cell.type == TileType.CHECKPOINT_FLAG && !cell.checkpointActivated) {
                        cell.checkpointActivated = true
                        stageCheckpointActivated = true
                        checkpointX = cx * TILE_SIZE
                        checkpointY = (cy * TILE_SIZE - mario.height).coerceAtLeast(16f)
                        checkpointSubArea = inSubArea
                        mario.hp = (mario.hp + 30).coerceAtMost(mario.maxHp)
                        audio.playSfx(SfxType.CHECKPOINT)
                        addPopup("چک‌پوینت ذخیره شد!", cx * TILE_SIZE, cy * TILE_SIZE - 14f, 0xFF34D399L)
                        triggerDialogue(VoiceCue.CHECKPOINT)
                    }
                }
            }
        }
    }

    private fun checkHazardTiles() {
        if (mario.invisibilityTimer > 0f || mario.starTimer > 0f || mario.invulnerableTimer > 0f) return
        val minTx = ((mario.x + 2f) / TILE_SIZE).toInt().coerceIn(0, activeArea.widthTiles - 1)
        val maxTx = ((mario.x + mario.width - 2f) / TILE_SIZE).toInt().coerceIn(0, activeArea.widthTiles - 1)
        val minTy = ((mario.y + 3f) / TILE_SIZE).toInt().coerceIn(0, WORLD_HEIGHT_TILES - 1)
        val maxTy = ((mario.y + mario.height - 1f) / TILE_SIZE).toInt().coerceIn(0, WORLD_HEIGHT_TILES - 1)
        for (tx in minTx..maxTx) {
            for (ty in minTy..maxTy) {
                val cellType = activeArea.grid[tx][ty].type
                val tileX = tx * TILE_SIZE
                val tileY = ty * TILE_SIZE
                val hit = when (cellType) {
                    TileType.SPIKE_TRAP -> aabbOverlap(
                        mario.x + 2f, mario.y + 2f, mario.width - 4f, mario.height - 3f,
                        tileX + 2f, tileY + 5f, 12f, 11f
                    )
                    TileType.ELECTRIC_COIL -> aabbOverlap(
                        mario.x + 2f, mario.y + 2f, mario.width - 4f, mario.height - 3f,
                        tileX + 1f, tileY + 1f, 14f, 14f
                    )
                    TileType.POISON_POOL_TOP, TileType.POISON_POOL_BODY -> aabbOverlap(
                        mario.x + 2f, mario.y + 4f, mario.width - 4f, mario.height - 4f,
                        tileX, tileY + 3f, 16f, 13f
                    )
                    TileType.LAVA_TOP, TileType.LAVA_BODY -> aabbOverlap(
                        mario.x + 2f, mario.y + 4f, mario.width - 4f, mario.height - 4f,
                        tileX, tileY + 4f, 16f, 12f
                    )
                    TileType.SAW_BLADE -> aabbOverlap(
                        mario.x + 2f, mario.y + 2f, mario.width - 4f, mario.height - 3f,
                        tileX + 1.5f, tileY + 1.5f, 13f, 13f
                    )
                    TileType.LASER_GATE -> {
                        val laserActive = (globalAnimTimer % 2.2f) < 1.35f
                        laserActive && aabbOverlap(
                            mario.x + 2f, mario.y + 2f, mario.width - 4f, mario.height - 3f,
                            tileX + 4.5f, tileY, 7f, 16f
                        )
                    }
                    else -> false
                }
                if (hit) {
                    damageMario()
                    if (phase == GamePhase.PLAYING) {
                        mario.vy = -195f
                        mario.onGround = false
                    }
                    return
                }
            }
        }
    }

    private fun updateBossReinforcements(dt: Float, boss: EnemyEntity) {
        if (boss.maxHp < 10) return
        val activeMinions = activeArea.enemies.count {
            !it.dead && it.id != boss.id && it.state != EnemyState.FLIPPED_DYING &&
                abs(it.x - boss.x) <= viewportWidthPx * 1.15f
        }
        if (activeMinions >= 4) return

        val hpRatio = boss.hp.toFloat() / boss.maxHp.toFloat().coerceAtLeast(1f)
        var spawnCount = 0
        if ((bossReinforceMask and 1) == 0 && hpRatio <= 0.72f) {
            bossReinforceMask = bossReinforceMask or 1
            spawnCount = 1
        } else if ((bossReinforceMask and 2) == 0 && hpRatio <= 0.38f) {
            bossReinforceMask = bossReinforceMask or 2
            spawnCount = 2
        } else if (stage >= 23) {
            bossReinforceTimer += dt
            if (bossReinforceTimer >= 16f) {
                bossReinforceTimer = 0f
                spawnCount = 1
            }
        }
        if (spawnCount <= 0) return

        val allowed = (4 - activeMinions).coerceAtMost(spawnCount)
        val escortPool = when (activeArea.theme) {
            LevelTheme.CANDY_VOID, LevelTheme.ORIGAMI_SKY -> listOf(EnemyType.CANDY_BOMBER, EnemyType.FAST_RUNNER, EnemyType.BOMB_OMB)
            LevelTheme.CLOCKWORK_GEARS, LevelTheme.NEON_CYBERGRID, LevelTheme.CHRONO_CHAOS, LevelTheme.GRAVITY_RIFT, LevelTheme.STORM_LAND ->
                listOf(EnemyType.VOLT_SPHERE, EnemyType.COMBAT_ROBOT, EnemyType.SNIPER_SHYGUY)
            LevelTheme.CRYSTAL_ABYSS, LevelTheme.MIRROR_LABYRINTH ->
                listOf(EnemyType.CRYSTAL_PRISM, EnemyType.MIRROR_PHANTOM, EnemyType.AEGIS_MAGE)
            LevelTheme.ICE -> listOf(EnemyType.SNOWMAN_ROLLER, EnemyType.ICE_GOLEM_JR)
            LevelTheme.BONE_GRAVEYARD, LevelTheme.SHADOW_WORLD, LevelTheme.HAUNTED_OCEAN ->
                listOf(EnemyType.BONE_NECROMANCER, EnemyType.SHADOW_ASSASSIN, EnemyType.INVISIBLE_STALKER)
            LevelTheme.MAGMA_FACTORY, LevelTheme.OBSIDIAN_CITADEL, LevelTheme.FIRE_LAND ->
                listOf(EnemyType.MAGMA_SLIME, EnemyType.FIRE_IMP, EnemyType.SHIELD_KNIGHT)
            LevelTheme.DESERT, LevelTheme.GOLDEN_MIRAGE, LevelTheme.ANCIENT_WORLD ->
                listOf(EnemyType.SAND_SCORPION, EnemyType.SNIPER_SHYGUY, EnemyType.STONE_GOLEM)
            LevelTheme.TOXIC_JUNGLE, LevelTheme.MUSHROOM_GALAXY, LevelTheme.FOREST ->
                listOf(EnemyType.TOXIC_CHOMPER, EnemyType.POISON_SHROOM, EnemyType.MAGE_ACOLYTE)
            LevelTheme.OMEGA_THRONE ->
                listOf(EnemyType.MAGMA_SLIME, EnemyType.BONE_NECROMANCER, EnemyType.VOLT_SPHERE, EnemyType.CRYSTAL_PRISM)
            else -> listOf(EnemyType.GOOMBA, EnemyType.FAST_RUNNER, EnemyType.ARMORED_KOOPA)
        }
        val rawMin = (minOf(boss.minX, boss.maxX) + 16f).coerceAtLeast(16f)
        val rawMax = (maxOf(boss.minX, boss.maxX) - 16f).coerceAtMost((activeArea.widthTiles - 3) * TILE_SIZE)
        val minArenaX = minOf(rawMin, rawMax).coerceAtLeast(16f)
        val maxArenaX = maxOf(rawMin, rawMax).coerceAtLeast(minArenaX)
        for (i in 0 until allowed) {
            val offset = if (i % 2 == 0) -42f else 42f
            val sx = (boss.x + offset).safeCoerceIn(minArenaX, maxArenaX)
            val sy = (boss.y - 8f).coerceAtLeast(4f * TILE_SIZE)
            val eType = escortPool[((stage + i + boss.hp.coerceAtLeast(0)).coerceAtLeast(0)) % escortPool.size]
            activeArea.enemies += EnemyEntity(
                id = allocId(),
                type = eType,
                x = sx,
                y = sy,
                vx = (if (sx > mario.x) -50f else 50f) * difficulty.enemySpeedMult,
                vy = -90f,
                width = 15f,
                height = 18f,
                active = true,
                hp = 2 + (world / 8).coerceAtMost(3),
                maxHp = 2 + (world / 8).coerceAtMost(3),
                armorHits = if (eType == EnemyType.AEGIS_MAGE || eType == EnemyType.COMBAT_ROBOT) 1 else 0
            )
            explosions += ExplosionEffect(sx + 8f, sy + 8f, maxRadius = 18f, life = 0.25f, maxLife = 0.25f, colorArgb = 0xFFA855F7L)
        }
        addPopup("نیروی کمکی باس!", boss.x, boss.y - 22f, 0xFFF43F5EL)
        triggerDialogue(VoiceCue.BOSS_APPEAR, "نیروی کمکی غیرمنتظره برای باس رسید!")
    }

    private fun triggerGroundPoundImpact() {
        triggerScreenShake(5.5f, 0.22f)
        audio.playSfx(SfxType.GROUND_POUND)
        val cx = mario.x + mario.width * 0.5f
        val cy = mario.y + mario.height
        spawnDustPuff(cx, cy, 0xFFFACC15L)

        if (mario.form != MarioForm.SMALL) {
            val ty = ((cy + 2f) / TILE_SIZE).toInt()
            val tx = (cx / TILE_SIZE).toInt()
            if (tx in activeArea.grid.indices && ty in 0 until WORLD_HEIGHT_TILES) {
                val cell = activeArea.grid[tx][ty]
                if (cell.type == TileType.BRICK && cell.content == BlockContent.NONE) {
                    cell.type = TileType.EMPTY
                    spawnBrickParticles(tx * TILE_SIZE, ty * TILE_SIZE)
                    addScore(50)
                    audio.playSfx(SfxType.BRICK_BREAK)
                }
            }
        }

        for (e in activeArea.enemies.toList()) {
            if (e.dead || e.type.isBoss() || e.type == EnemyType.PODOBOO || e.state == EnemyState.FLIPPED_DYING) continue
            if (abs((e.x + e.width * 0.5f) - cx) <= 48f && abs((e.y + e.height) - cy) <= 28f) {
                applyEnemyDamage(e, 3, if (e.x >= cx) 75f else -75f, 0xFFFACC15L, false, ElementType.EARTH)
            }
        }
        for (c in activeArea.tntCrates) {
            if (!c.exploded && abs((c.x + 8f) - cx) <= 36f && abs((c.y + 16f) - cy) <= 24f) {
                c.triggered = true
                c.fuseTimer = 0.05f
            }
        }
    }

    private fun checkBouncePadCollision(prevBottom: Float) {
        if (mario.vy < 0f) return
        val mBottom = mario.y + mario.height
        for (bp in activeArea.bouncePads) {
            val horiz = mario.x + mario.width > bp.x && mario.x < bp.x + bp.width
            if (horiz && prevBottom <= bp.y + 6f && mBottom >= bp.y) {
                mario.y = bp.y - mario.height
                mario.vy = -450f
                mario.onGround = false
                mario.groundPounding = false
                mario.doubleJumpUsed = false
                bp.compressTimer = 0.22f
                audio.playSfx(SfxType.SPRING_BOUNCE)
                spawnDustPuff(bp.x + 8f, bp.y, 0xFFFACC15L)
                return
            }
        }
    }

    private fun resolveFallingPlatforms(prevBottom: Float) {
        if (mario.vy < 0f) return
        val mBottom = mario.y + mario.height
        for (fp in activeArea.fallingPlatforms) {
            if (fp.gone) continue
            val horiz = mario.x + mario.width > fp.x + 1f && mario.x < fp.x + fp.width - 1f
            if (horiz && prevBottom <= fp.y + 4f && mBottom >= fp.y) {
                mario.y = fp.y - mario.height
                mario.vy = 0f
                mario.onGround = true
                fp.triggered = true
                return
            }
        }
    }

    private fun updateFallingPlatforms(dt: Float) {
        for (fp in activeArea.fallingPlatforms) {
            if (fp.gone) continue
            if (fp.triggered && !fp.falling) {
                fp.shakeTimer -= dt
                if (fp.shakeTimer <= 0f) {
                    fp.falling = true
                    fp.vy = 40f
                }
            } else if (fp.falling) {
                fp.vy += 480f * dt
                fp.y += fp.vy * dt
                if (fp.y > WORLD_HEIGHT_PX + 24f) fp.gone = true
            }
        }
    }

    private fun updateBouncePads(dt: Float) {
        for (bp in activeArea.bouncePads) {
            if (bp.compressTimer > 0f) bp.compressTimer = (bp.compressTimer - dt).coerceAtLeast(0f)
        }
    }

    private fun updateTntCrates(dt: Float) {
        for (c in activeArea.tntCrates) {
            if (c.exploded) continue
            if (!c.triggered && aabbOverlap(mario.x, mario.y, mario.width, mario.height, c.x, c.y, 16f, 16f)) {
                c.triggered = true
                audio.playSfx(SfxType.BUMP)
            }
            if (c.triggered) {
                c.fuseTimer -= dt
                if (c.fuseTimer <= 0f) {
                    c.exploded = true
                    triggerExplosion(c.x + 8f, c.y + 8f, radius = 56f, baseDamage = 6, breakBricks = true)
                }
            }
        }
    }

    private fun checkBulletTntHit(rx: Float, ry: Float, rw: Float, rh: Float): Boolean {
        for (c in activeArea.tntCrates) {
            if (!c.exploded && aabbOverlap(rx, ry, rw, rh, c.x, c.y, 16f, 16f)) {
                c.exploded = true
                triggerExplosion(c.x + 8f, c.y + 8f, radius = 56f, baseDamage = 6, breakBricks = true)
                return true
            }
        }
        return false
    }

    internal fun spawnDustPuff(x: Float, y: Float, colorArgb: Long) {
        for (i in 0..3) {
            sparks += SparkParticle(
                x + (Random.nextFloat() - 0.5f) * 6f, y - 2f,
                (Random.nextFloat() - 0.5f) * 55f, -Random.nextFloat() * 32f - 8f,
                colorArgb, 2.4f, 0.22f, 0.22f
            )
        }
    }

    private fun resolveHorizontalTiles() {
        val leftTile = (mario.x / TILE_SIZE).toInt()
        val rightTile = ((mario.x + mario.width - 0.01f) / TILE_SIZE).toInt()
        val topTile = ((mario.y + 1f) / TILE_SIZE).toInt()
        val bottomTile = ((mario.y + mario.height - 1f) / TILE_SIZE).toInt()

        for (tx in leftTile..rightTile) {
            for (ty in topTile..bottomTile) {
                if (isSolidTileAt(tx, ty)) {
                    val tileTopY = ty * TILE_SIZE
                    val marioBottom = mario.y + mario.height
                    if (!mario.onGround && marioBottom - tileTopY in 0f..3.5f && !isSolidTileAt(tx, ty - 1)) {
                        mario.y = tileTopY - mario.height
                        if (mario.vy > 0f) mario.vy = 0f
                        mario.onGround = true
                        return
                    }
                    if (mario.vx > 0f) {
                        mario.x = tx * TILE_SIZE - mario.width
                        mario.vx = 0f
                    } else if (mario.vx < 0f) {
                        mario.x = (tx + 1) * TILE_SIZE
                        mario.vx = 0f
                    }
                    return
                }
            }
        }
    }

    private fun resolveVerticalTiles(@Suppress("UNUSED_PARAMETER") prevBottom: Float) {
        val leftTile = ((mario.x + 1f) / TILE_SIZE).toInt()
        val rightTile = ((mario.x + mario.width - 1.01f) / TILE_SIZE).toInt()

        if (mario.vy >= 0f) {
            val bottomTile = ((mario.y + mario.height) / TILE_SIZE).toInt()
            for (tx in leftTile..rightTile) {
                if (isSolidTileAt(tx, bottomTile)) {
                    mario.y = bottomTile * TILE_SIZE - mario.height
                    mario.vy = 0f
                    mario.onGround = true
                    return
                }
            }
        } else {
            val topTile = (mario.y / TILE_SIZE).toInt()
            val hitTiles = mutableListOf<Int>()
            for (tx in leftTile..rightTile) {
                if (isSolidOrHiddenBlockAt(tx, topTile)) hitTiles += tx
            }
            if (hitTiles.isNotEmpty()) {
                if (hitTiles.size == 1) {
                    val tx = hitTiles[0]
                    val tileLeft = tx * TILE_SIZE
                    val tileRight = tileLeft + TILE_SIZE
                    if (mario.x + mario.width - tileLeft <= 3.5f && !isSolidTileAt(tx - 1, topTile)) {
                        mario.x = tileLeft - mario.width - 0.5f
                        return
                    }
                    if (tileRight - mario.x <= 3.5f && !isSolidTileAt(tx + 1, topTile)) {
                        mario.x = tileRight + 0.5f
                        return
                    }
                }
                val centerX = mario.x + mario.width * 0.5f
                val targetTx = hitTiles.minByOrNull { abs((it + 0.5f) * TILE_SIZE - centerX) } ?: hitTiles[0]
                mario.y = (topTile + 1) * TILE_SIZE
                mario.vy = 0f
                onBlockHitFromBelow(targetTx, topTile)
            }
        }
    }

    private fun resolvePlatforms(prevBottom: Float) {
        if (mario.vy < 0f) return
        val marioBottom = mario.y + mario.height
        for (p in activeArea.platforms) {
            val horizOverlap = mario.x + mario.width > p.x + 1f && mario.x < p.x + p.width - 1f
            if (horizOverlap && prevBottom <= p.y + 4f && marioBottom >= p.y) {
                mario.y = p.y - mario.height
                mario.vy = 0f
                mario.onGround = true
                mario.x += p.dx
                return
            }
        }
    }

    private fun updatePlatforms(dt: Float) {
        for (p in activeArea.platforms) {
            val oldX = p.x
            val totalDx = p.endX - p.startX
            val totalDy = p.endY - p.startY
            val dist = sqrt(totalDx * totalDx + totalDy * totalDy).coerceAtLeast(1f)
            p.t += p.dir * (p.speed / dist) * dt
            if (p.t >= 1f) { p.t = 1f; p.dir = -1f } else if (p.t <= 0f) { p.t = 0f; p.dir = 1f }
            p.x = p.startX + totalDx * p.t
            p.y = p.startY + totalDy * p.t
            p.dx = p.x - oldX
        }
    }

    private fun updateBumpingTiles(dt: Float) {
        for (x in activeArea.grid.indices) {
            for (y in 0 until WORLD_HEIGHT_TILES) {
                val cell = activeArea.grid[x][y]
                if (cell.bumpOffset != 0f || cell.bumpVelocity != 0f) {
                    cell.bumpOffset += cell.bumpVelocity * dt
                    cell.bumpVelocity += 720f * dt
                    if (cell.bumpOffset >= 0f) {
                        cell.bumpOffset = 0f
                        cell.bumpVelocity = 0f
                    }
                }
            }
        }
    }

    private fun onBlockHitFromBelow(tx: Int, ty: Int) {
        if (tx !in activeArea.grid.indices || ty !in 0 until WORLD_HEIGHT_TILES) return
        val cell = activeArea.grid[tx][ty]

        val blockTopY = ty * TILE_SIZE
        val blockLeftX = tx * TILE_SIZE
        for (e in activeArea.enemies.toList()) {
            if (!e.dead && !e.type.isBoss() && e.state != EnemyState.FLIPPED_DYING &&
                e.x + e.width > blockLeftX && e.x < blockLeftX + TILE_SIZE &&
                abs((e.y + e.height) - blockTopY) <= 5f
            ) {
                defeatNormalEnemyWithHit(e, if (e.x < blockLeftX + 8f) -45f else 45f, 0xFFFACC15L, false)
            }
        }

        for (item in activeArea.items) {
            if (!item.collected && item.type == ItemType.STATIC_COIN &&
                abs(item.x - blockLeftX) < 12f && abs(item.y - (blockTopY - TILE_SIZE)) < 12f
            ) {
                item.collected = true
                collectCoin(item.x, item.y)
            }
        }

        when (cell.type) {
            TileType.QUESTION, TileType.INVISIBLE_1UP -> {
                cell.bumpOffset = -1f
                cell.bumpVelocity = -85f
                spawnBlockContent(cell, tx, ty)
                cell.type = TileType.USED_BLOCK
                cell.content = BlockContent.NONE
            }
            TileType.BRICK -> {
                when {
                    cell.content == BlockContent.MULTI_COIN -> {
                        cell.bumpOffset = -1f
                        cell.bumpVelocity = -85f
                        spawnBlockContent(cell, tx, ty)
                        cell.hitsRemaining--
                        if (cell.hitsRemaining <= 0) {
                            cell.type = TileType.USED_BLOCK
                            cell.content = BlockContent.NONE
                        }
                    }
                    cell.content != BlockContent.NONE -> {
                        cell.bumpOffset = -1f
                        cell.bumpVelocity = -85f
                        spawnBlockContent(cell, tx, ty)
                        cell.type = TileType.USED_BLOCK
                        cell.content = BlockContent.NONE
                    }
                    else -> {
                        if (mario.form != MarioForm.SMALL) {
                            cell.type = TileType.EMPTY
                            spawnBrickParticles(tx * TILE_SIZE, ty * TILE_SIZE)
                            addScore(50)
                            audio.playSfx(SfxType.BRICK_BREAK)
                        } else {
                            cell.bumpOffset = -1f
                            cell.bumpVelocity = -80f
                            audio.playSfx(SfxType.BUMP)
                        }
                    }
                }
            }
            else -> audio.playSfx(SfxType.BUMP)
        }
    }

    private fun spawnBlockContent(cell: TileCell, tx: Int, ty: Int) {
        val bx = tx * TILE_SIZE
        val by = ty * TILE_SIZE
        if (cell.content == BlockContent.COIN || cell.content == BlockContent.MULTI_COIN) {
            popCoins += PopCoin(x = bx, y = by - 12f)
            collectCoin(bx, by - 16f)
            return
        }
        if (cell.content == BlockContent.NONE) {
            audio.playSfx(SfxType.BUMP)
            return
        }

        val itemType = when (cell.content) {
            BlockContent.POWER_UP -> {
                powerUpSpawnCount++
                when {
                    mario.form == MarioForm.SMALL -> ItemType.SUPER_MUSHROOM
                    powerUpSpawnCount % 3 == 2 -> ItemType.FIRE_FLOWER
                    else -> ItemType.SUPER_MUSHROOM
                }
            }
            BlockContent.ONE_UP -> ItemType.ONE_UP_MUSHROOM
            BlockContent.STAR -> ItemType.STARMAN
            BlockContent.SHIELD -> ItemType.SHIELD_ORB
            BlockContent.FLYING_LEAF -> ItemType.FLYING_LEAF
            BlockContent.ICE_FLOWER -> ItemType.ICE_FLOWER
            BlockContent.SPEED_MUSHROOM -> ItemType.SPEED_MUSHROOM
            BlockContent.ARMOR_MUSHROOM -> ItemType.ARMOR_MUSHROOM
            BlockContent.EXPLOSIVE_MUSHROOM -> ItemType.EXPLOSIVE_MUSHROOM
            BlockContent.ELECTRIC_FLOWER -> ItemType.ELECTRIC_FLOWER
            BlockContent.POISON_FLOWER -> ItemType.POISON_FLOWER
            BlockContent.WEAPON_CRATE -> ItemType.WEAPON_CRATE
            BlockContent.AMMO_CRATE -> ItemType.AMMO_CRATE
            BlockContent.HEALTH_HEART -> ItemType.HEALTH_HEART
            BlockContent.YOSHI_EGG -> ItemType.YOSHI_EGG
            BlockContent.ELEMENT_ORB -> when (Random.nextInt(4)) {
                0 -> ItemType.ELEMENT_ORB_FIRE
                1 -> ItemType.ELEMENT_ORB_WATER
                2 -> ItemType.ELEMENT_ORB_EARTH
                else -> ItemType.ELEMENT_ORB_WIND
            }
            BlockContent.GIANT_MUSHROOM -> ItemType.GIANT_MUSHROOM
            BlockContent.INVISIBILITY_MUSHROOM -> ItemType.INVISIBILITY_MUSHROOM
            BlockContent.MULTI_JUMP_MUSHROOM -> ItemType.MULTI_JUMP_MUSHROOM
            BlockContent.MAGNET_MUSHROOM -> ItemType.MAGNET_MUSHROOM
            BlockContent.WIND_FLOWER -> ItemType.WIND_FLOWER
            BlockContent.SHADOW_FLOWER -> ItemType.SHADOW_FLOWER
            BlockContent.LIGHT_FLOWER -> ItemType.LIGHT_FLOWER
            BlockContent.ENERGY_ELIXIR -> ItemType.ENERGY_ELIXIR
            BlockContent.REVIVAL_TOTEM -> ItemType.REVIVAL_TOTEM
            BlockContent.MYTHIC_RELIC -> ItemType.MYTHIC_RELIC
            BlockContent.TREASURE_CHEST -> ItemType.TREASURE_CHEST
            else -> ItemType.SUPER_MUSHROOM
        }

        val walkSpeed = when (itemType) {
            ItemType.FIRE_FLOWER, ItemType.ICE_FLOWER, ItemType.ELECTRIC_FLOWER,
            ItemType.POISON_FLOWER, ItemType.WIND_FLOWER, ItemType.SHADOW_FLOWER, ItemType.LIGHT_FLOWER,
            ItemType.WEAPON_CRATE, ItemType.AMMO_CRATE, ItemType.HEALTH_HEART,
            ItemType.ENERGY_ELIXIR, ItemType.REVIVAL_TOTEM, ItemType.MYTHIC_RELIC, ItemType.TREASURE_CHEST,
            ItemType.ELEMENT_ORB_FIRE, ItemType.ELEMENT_ORB_WATER,
            ItemType.ELEMENT_ORB_EARTH, ItemType.ELEMENT_ORB_WIND -> 0f
            ItemType.STARMAN -> 68f
            else -> 50f
        }
        val vyInit = if (itemType == ItemType.STARMAN) -170f else 0f
        activeArea.items += ItemEntity(
            id = allocId(), type = itemType, x = bx, y = by,
            vx = walkSpeed, vy = vyInit, emergeRemaining = TILE_SIZE
        )
        audio.playSfx(SfxType.POWERUP_APPEAR)
    }

    private fun spawnBrickParticles(x: Float, y: Float) {
        brickParticles += BrickParticle(x, y, -65f, -240f)
        brickParticles += BrickParticle(x + 8f, y, 65f, -240f)
        brickParticles += BrickParticle(x, y + 8f, -50f, -160f)
        brickParticles += BrickParticle(x + 8f, y + 8f, 50f, -160f)
    }

    private fun checkPipeWarp(input: InputState): Boolean {
        if (getBossArenaBounds() != null) return false
        if (mario.onGround && input.down) {
            val footTileY = ((mario.y + mario.height + 2f) / TILE_SIZE).toInt()
            val centerTileX = ((mario.x + mario.width * 0.5f) / TILE_SIZE).toInt()
            if (centerTileX in activeArea.grid.indices && footTileY in 0 until WORLD_HEIGHT_TILES) {
                val warp = activeArea.grid[centerTileX][footTileY].warpTarget
                if (warp != null) {
                    pipeTarget = warp
                    phase = GamePhase.PIPE_TRANSITION
                    phaseTimer = 0.65f
                    audio.playSfx(SfxType.PIPE)
                    return true
                }
            }
        }
        if (inSubArea) {
            val rightTileX = ((mario.x + mario.width + 2f) / TILE_SIZE).toInt()
            val midTileY = ((mario.y + mario.height * 0.5f) / TILE_SIZE).toInt()
            if (rightTileX in activeArea.grid.indices && midTileY in 0 until WORLD_HEIGHT_TILES) {
                val warp = activeArea.grid[rightTileX][midTileY].warpTarget
                if (warp != null && (input.right || input.analogX > 0.2f)) {
                    pipeTarget = warp
                    phase = GamePhase.PIPE_TRANSITION
                    phaseTimer = 0.55f
                    audio.playSfx(SfxType.PIPE)
                    return true
                }
            }
        }
        return false
    }

    private fun completePipeWarp() {
        val target = pipeTarget ?: return
        pipeTarget = null
        inSubArea = target.toSubArea
        bossArenaLockedId = null
        activeArea = if (target.toSubArea && currentLevel.subArea != null) currentLevel.subArea!! else currentLevel.mainArea
        mario.x = target.destX
        mario.y = target.destY
        mario.vx = 0f
        mario.vy = 0f
        cameraX = (mario.x - viewportWidthPx * 0.35f).coerceIn(
            0f, (activeArea.widthTiles * TILE_SIZE - viewportWidthPx).coerceAtLeast(0f)
        )
        phase = GamePhase.PLAYING
        if (settings.musicEnabled) {
            audio.setMusic(activeArea.theme, starActive = mario.starTimer > 0f, bossActive = getActiveBoss() != null)
        }
    }

    private fun updateItems(dt: Float) {
        val magnetRange = when {
            mario.magnetTimer > 0f -> 150f
            companion.active && companion.type == CompanionType.WIND_SPIRIT -> 105f
            selectedCharacter == PlayableCharacter.ROSALINA || mario.starTimer > 0f -> 90f
            settings.coinMagnetEnabled -> 62f
            (progression.skillRanks[SkillNode.COIN_GREED] ?: 0) > 0 -> 58f
            else -> 0f
        }
        val itemSnapshot = activeArea.items.toList()
        val removedItems = mutableSetOf<Int>()
        for (item in itemSnapshot) {
            if (item.collected) {
                removedItems += item.id
                continue
            }
            if (item.emergeRemaining > 0f) {
                val step = (28f * dt).coerceAtMost(item.emergeRemaining)
                item.y -= step
                item.emergeRemaining -= step
            } else if (item.type == ItemType.STATIC_COIN && magnetRange > 0f) {
                val dx = (mario.x + mario.width * 0.5f) - (item.x + 8f)
                val dy = (mario.y + mario.height * 0.5f) - (item.y + 8f)
                val dist = sqrt(dx * dx + dy * dy)
                if (dist in 1f..magnetRange) {
                    item.x += (dx / dist) * 165f * dt
                    item.y += (dy / dist) * 165f * dt
                }
            } else if (item.type != ItemType.STATIC_COIN && item.vx != 0f || item.parachute || item.vy != 0f) {
                if (item.parachute) {
                    item.vy = 32f
                    item.x += sin(globalAnimTimer * 3f) * 18f * dt
                } else {
                    item.vy = (item.vy + 760f * dt).coerceAtMost(280f)
                    item.x += item.vx * dt
                }
                val leftT = (item.x / TILE_SIZE).toInt()
                val rightT = ((item.x + 14f) / TILE_SIZE).toInt()
                val midT = ((item.y + 8f) / TILE_SIZE).toInt()
                if (item.vx > 0f && isSolidTileAt(rightT, midT)) {
                    item.x = rightT * TILE_SIZE - 15f
                    item.vx = -item.vx
                } else if (item.vx < 0f && isSolidTileAt(leftT, midT)) {
                    item.x = (leftT + 1) * TILE_SIZE + 1f
                    item.vx = -item.vx
                }

                item.y += item.vy * dt
                val footT = ((item.y + 15f) / TILE_SIZE).toInt()
                val bodyLT = ((item.x + 2f) / TILE_SIZE).toInt()
                val bodyRT = ((item.x + 12f) / TILE_SIZE).toInt()
                if (item.vy >= 0f && (isSolidTileAt(bodyLT, footT) || isSolidTileAt(bodyRT, footT))) {
                    item.y = footT * TILE_SIZE - 16f
                    item.parachute = false
                    item.vy = if (item.type == ItemType.STARMAN) -200f else 0f
                }
            }

            if (aabbOverlap(mario.x, mario.y, mario.width, mario.height, item.x + 1f, item.y + 1f, 14f, 14f)) {
                item.collected = true
                removedItems += item.id
                handleItemPickup(item)
            }
        }
        if (removedItems.isNotEmpty()) {
            activeArea.items.removeAll { it.id in removedItems || it.collected }
        }
    }

    private fun handleItemPickup(item: ItemEntity) {
        if (item.type in setOf(
                ItemType.SUPER_MUSHROOM, ItemType.ONE_UP_MUSHROOM, ItemType.SPEED_MUSHROOM,
                ItemType.ARMOR_MUSHROOM, ItemType.EXPLOSIVE_MUSHROOM, ItemType.GIANT_MUSHROOM,
                ItemType.INVISIBILITY_MUSHROOM, ItemType.MULTI_JUMP_MUSHROOM, ItemType.MAGNET_MUSHROOM
            )
        ) {
            stageMushroomPicked = true
        }
        if (item.isSecret || item.type == ItemType.MYTHIC_RELIC || item.type == ItemType.TREASURE_CHEST) {
            var nextProf = progression.copy(secretsFoundCount = progression.secretsFoundCount + 1)
            nextProf = ProgressionSystem.evaluateUnlocks(nextProf, maxCombo = mario.maxCombo)
            progression = nextProf
            onProgressionChanged(progression)
        }
        if (item.droppedWeapon != null) {
            CombatSystem.selectWeapon(this, item.droppedWeapon)
        }
        applyItemEffect(item.type, item, fromBag = false)
        maybeTriggerItemTutorial(item.type)
    }

    private fun maybeTriggerItemTutorial(type: ItemType) {
        if (type == ItemType.STATIC_COIN) return
        if (type == ItemType.SUPER_MUSHROOM || type == ItemType.FIRE_FLOWER || type == ItemType.WEAPON_CRATE) {
            if (type !in progression.seenItemTutorials) {
                progression = ProgressionSystem.markTutorialSeen(progression, type)
                onProgressionChanged(progression)
            }
            return
        }
        if (phase != GamePhase.PLAYING) return
        if (type !in progression.seenItemTutorials && EncyclopediaData.itemTutorials.containsKey(type)) {
            pendingTutorialItem = type
            phase = GamePhase.ITEM_TUTORIAL
            audio.setPaused(true)
            audio.playSfx(SfxType.ITEM_TUTORIAL)
            voiceManager.speak(VoiceCue.ITEM_TUTORIAL, EncyclopediaData.itemTutorials[type]?.persianName)
        }
    }

    private fun applyItemEffect(type: ItemType, item: ItemEntity, fromBag: Boolean) {
        when (type) {
            ItemType.STATIC_COIN -> collectCoin(item.x, item.y)
            ItemType.SUPER_MUSHROOM -> {
                if (mario.form == MarioForm.SMALL) {
                    mario.y -= 14f
                    mario.form = MarioForm.SUPER
                    mario.growTimer = 0.55f
                }
                mario.hp = (mario.hp + 30).coerceAtMost(mario.maxHp)

                mario.mushroomStreak++
                if (mario.mushroomStreak >= 3 && !mario.hasSword) {
                    mario.hasSword = true
                    addPopup("شمشیر ویژه!", item.x, item.y - 24f, 0xFF38BDF8L)
                    audio.playSfx(SfxType.SWORD_UNLOCK)
                }
                addScore(1000, item.x, item.y)
                audio.playSfx(SfxType.POWERUP_COLLECT)
                if (!fromBag) {
                    phase = GamePhase.WEAPON_SELECT
                    audio.setPaused(true)
                }
            }
            ItemType.FIRE_FLOWER -> {
                if (mario.form == MarioForm.SMALL) mario.y -= 14f
                mario.form = MarioForm.FIRE
                mario.hp = (mario.hp + 30).coerceAtMost(mario.maxHp)
                if (!mario.hasAk47) {
                    mario.hasAk47 = true
                    mario.unlockedWeapons += mario.weaponType
                    mario.akLevel = 1
                    mario.akAmmo = maxAmmoForWeapon(mario.weaponType)
                    mario.akReloadTimer = 0f
                }
                mario.growTimer = 0.55f
                addScore(1000, item.x, item.y)
                audio.playSfx(SfxType.POWERUP_COLLECT)
                if (!fromBag) {
                    phase = GamePhase.MAGIC_SELECT
                    audio.setPaused(true)
                }
            }
            ItemType.ONE_UP_MUSHROOM -> {
                lives++
                mario.emergencyReviveAvailable = true
                addPopup("1UP + احیا!", item.x, item.y - 6f, 0xFF4ADE80L)
                audio.playSfx(SfxType.ONE_UP)
            }
            ItemType.STARMAN -> {
                mario.starTimer = 10f
                addScore(1000, item.x, item.y)
                audio.playSfx(SfxType.POWERUP_COLLECT)
                if (settings.musicEnabled) audio.setMusic(activeArea.theme, starActive = true, bossActive = getActiveBoss() != null)
            }
            ItemType.SHIELD_ORB -> {
                mario.hasEnergyShield = true
                addPopup("سپر انرژی!", item.x, item.y - 10f, 0xFF38BDF8L)
                addScore(500, item.x, item.y)
                audio.playSfx(SfxType.SHIELD_BLOCK)
            }
            ItemType.FLYING_LEAF -> {
                if (mario.form == MarioForm.SMALL) { mario.y -= 14f; mario.form = MarioForm.SUPER }
                mario.hasFlyingLeaf = true
                mario.flightEnergy = 100f
                addPopup("برگ پرواز!", item.x, item.y - 12f, 0xFFFB923CL)
                audio.playSfx(SfxType.POWERUP_COLLECT)
            }
            ItemType.ICE_FLOWER -> {
                if (mario.form == MarioForm.SMALL) { mario.y -= 14f; mario.form = MarioForm.SUPER }
                mario.hasIcePower = true
                CombatSystem.selectElement(this, ElementType.WATER)
                addPopup("گل یخ!", item.x, item.y - 12f, 0xFF67E8F9L)
                audio.playSfx(SfxType.MAGIC_ICE)
            }
            ItemType.SPEED_MUSHROOM -> {
                mario.speedBoostTimer = 14f
                addPopup("قارچ سرعت!", item.x, item.y - 12f, 0xFF34D399L)
                audio.playSfx(SfxType.POWERUP_COLLECT)
            }
            ItemType.ARMOR_MUSHROOM -> {
                mario.armorStacks = (mario.armorStacks + 2).coerceAtMost(4)
                mario.hp = (mario.hp + 25).coerceAtMost(mario.maxHp)
                addPopup("قارچ زره +۲!", item.x, item.y - 12f, 0xFF94A3B8L)
                audio.playSfx(SfxType.SHIELD_BLOCK)
            }
            ItemType.EXPLOSIVE_MUSHROOM -> {
                mario.explosiveBoostTimer = 14f
                addPopup("قارچ انفجاری!", item.x, item.y - 12f, 0xFFEF4444L)
                audio.playSfx(SfxType.EXPLOSION)
            }
            ItemType.ELECTRIC_FLOWER -> {
                mario.hasElectricPower = true
                addPopup("گل برق!", item.x, item.y - 12f, 0xFFFACC15L)
                audio.playSfx(SfxType.ELECTRIC_CHAIN)
            }
            ItemType.POISON_FLOWER -> {
                mario.hasPoisonPower = true
                addPopup("گل سم!", item.x, item.y - 12f, 0xFF22C55EL)
                audio.playSfx(SfxType.POISON_SPLASH)
            }
            ItemType.WEAPON_CRATE -> {
                mario.hp = (mario.hp + 20).coerceAtMost(mario.maxHp)
                mario.hasAk47 = true
                addPopup("جعبه سلاح!", item.x, item.y - 12f, 0xFFFACC15L)
                audio.playSfx(SfxType.AK47_EQUIP)
                if (!fromBag) {
                    phase = GamePhase.WEAPON_SELECT
                    audio.setPaused(true)
                }
            }
            ItemType.AMMO_CRATE -> {
                val cap = maxAmmoForWeapon(mario.weaponType)
                mario.akAmmo = cap
                mario.reserveAmmo = WeaponCatalog.specFor(mario.weaponType).maxReserveAmmo
                mario.slot1?.let { it.magAmmo = it.type.nightmareBaseAmmo; it.reserveAmmo = WeaponCatalog.specFor(it.type).maxReserveAmmo }
                mario.slot2?.let { it.magAmmo = it.type.nightmareBaseAmmo; it.reserveAmmo = WeaponCatalog.specFor(it.type).maxReserveAmmo }
                addPopup("مهمات پر شد!", item.x, item.y - 12f, 0xFF38BDF8L)
                audio.playSfx(SfxType.AK47_RELOAD)
            }
            ItemType.HEALTH_HEART -> {
                if (!fromBag && mario.hp >= mario.maxHp) {
                    progression = ProgressionSystem.addItemToBag(progression, ItemType.HEALTH_HEART, 1)
                    onProgressionChanged(progression)
                    addPopup("قلب در کیف ذخیره شد!", item.x, item.y - 12f, 0xFFF472B6L)
                } else {
                    mario.hp = (mario.hp + 40).coerceAtMost(mario.maxHp)
                    addPopup("+40 HP", item.x, item.y - 12f, 0xFFEF4444L)
                }
                audio.playSfx(SfxType.HEART_HEAL)
            }
            ItemType.YOSHI_EGG -> {
                mario.ridingYoshi = true
                mario.hp = (mario.hp + 20).coerceAtMost(mario.maxHp)
                addPopup("یوشی سوار شد!", item.x, item.y - 14f, 0xFF4ADE80L)
                audio.playSfx(SfxType.YOSHI_MOUNT)
                triggerDialogue(VoiceCue.YOSHI_MOUNT)
            }
            ItemType.ELEMENT_ORB_FIRE -> CombatSystem.selectElement(this, ElementType.FIRE)
            ItemType.ELEMENT_ORB_WATER -> CombatSystem.selectElement(this, ElementType.WATER)
            ItemType.ELEMENT_ORB_EARTH -> CombatSystem.selectElement(this, ElementType.EARTH)
            ItemType.ELEMENT_ORB_WIND -> CombatSystem.selectElement(this, ElementType.WIND)
            ItemType.GIANT_MUSHROOM -> {
                if (mario.form == MarioForm.SMALL) mario.form = MarioForm.SUPER
                mario.giantTimer = 11f
                mario.hp = (mario.hp + 30).coerceAtMost(mario.maxHp)
                addPopup("قارچ غول‌پیکر!", item.x, item.y - 18f, 0xFFFB923CL)
                triggerScreenShake(4.0f, 0.2f)
                audio.playSfx(SfxType.POWERUP_COLLECT)
            }
            ItemType.INVISIBILITY_MUSHROOM -> {
                mario.invisibilityTimer = 10f
                addPopup("نامرئی شدن!", item.x, item.y - 14f, 0xFF94A3B8L)
                audio.playSfx(SfxType.CLONE_SUMMON)
            }
            ItemType.MULTI_JUMP_MUSHROOM -> {
                mario.multiJumpTimer = 15f
                mario.airJumpsRemaining = 3
                addPopup("چندپرش!", item.x, item.y - 14f, 0xFF38BDF8L)
                audio.playSfx(SfxType.DOUBLE_JUMP)
            }
            ItemType.MAGNET_MUSHROOM -> {
                mario.magnetTimer = 16f
                addPopup("مغناطیس سکه!", item.x, item.y - 14f, 0xFFFACC15L)
                audio.playSfx(SfxType.POWERUP_COLLECT)
            }
            ItemType.WIND_FLOWER -> {
                if (mario.form == MarioForm.SMALL) { mario.y -= 14f; mario.form = MarioForm.SUPER }
                mario.hasWindPower = true
                CombatSystem.selectElement(this, ElementType.WIND)
                addPopup("گل باد!", item.x, item.y - 14f, 0xFF34D399L)
                audio.playSfx(SfxType.MAGIC_WIND)
            }
            ItemType.SHADOW_FLOWER -> {
                if (mario.form == MarioForm.SMALL) { mario.y -= 14f; mario.form = MarioForm.SUPER }
                mario.hasShadowPower = true
                mario.shadowCloneTimer = maxOf(mario.shadowCloneTimer, 7f)
                addPopup("گل سایه!", item.x, item.y - 14f, 0xFFA78BFAL)
                audio.playSfx(SfxType.CLONE_SUMMON)
            }
            ItemType.LIGHT_FLOWER -> {
                if (mario.form == MarioForm.SMALL) { mario.y -= 14f; mario.form = MarioForm.SUPER }
                mario.hasLightPower = true
                mario.hp = (mario.hp + 25).coerceAtMost(mario.maxHp)
                addPopup("گل نور!", item.x, item.y - 14f, 0xFFFEF08AL)
                audio.playSfx(SfxType.HEART_HEAL)
            }
            ItemType.ENERGY_ELIXIR -> {
                mario.ultimateMeter = 100f
                mario.overdriveMeter = 100f
                mario.overdriveTimer = 6f
                mario.magicCooldown = 0f
                mario.elementCooldown = 0f
                mario.secondaryPowerCooldown = 0f
                addPopup("معجون انرژی!", item.x, item.y - 16f, 0xFF22D3EEL)
                audio.playSfx(SfxType.OVERDRIVE_SURGE)
            }
            ItemType.REVIVAL_TOTEM -> {
                if (!fromBag && mario.emergencyReviveAvailable) {
                    progression = ProgressionSystem.addItemToBag(progression, ItemType.REVIVAL_TOTEM, 1)
                    onProgressionChanged(progression)
                    addPopup("توتم در کیف ذخیره شد!", item.x, item.y - 14f, 0xFFFACC15L)
                } else {
                    mario.emergencyReviveAvailable = true
                    emergencyReviveUsedInStage = false
                    addPopup("توتم احیا فعال!", item.x, item.y - 14f, 0xFFFACC15L)
                }
                audio.playSfx(SfxType.ONE_UP)
            }
            ItemType.MYTHIC_RELIC -> {
                var nextProf = progression.copy(upgradeTokens = progression.upgradeTokens + 40)
                nextProf = ProgressionSystem.addGold(nextProf, 120)
                progression = nextProf
                onProgressionChanged(progression)
                grantXp(120)
                addScore(2500, item.x, item.y)
                mario.hp = mario.maxHp
                addPopup("یادگار +۱۲۰ طلا و ۴۰ توکن!", item.x, item.y - 18f, 0xFFF43F5EL)
                audio.playSfx(SfxType.TREASURE_OPEN)
                triggerDialogue(VoiceCue.SECRET_FOUND, "یادگار افسانه‌ای را پیدا کردی!")
            }
            ItemType.TREASURE_CHEST -> {
                var nextProf = progression.copy(upgradeTokens = progression.upgradeTokens + 25)
                nextProf = ProgressionSystem.addGold(nextProf, 60)
                nextProf = ProgressionSystem.addItemToBag(nextProf, ItemType.ENERGY_ELIXIR, 1)
                progression = nextProf
                onProgressionChanged(progression)
                repeat(5) { collectCoin(item.x, item.y - 8f) }
                grantXp(75)
                addScore(1500, item.x, item.y)
                addPopup("گنج +۶۰ طلا و ۲۵ توکن!", item.x, item.y - 16f, 0xFFFACC15L)
                audio.playSfx(SfxType.TREASURE_OPEN)
                triggerDialogue(VoiceCue.SECRET_FOUND)
            }
        }
    }

    internal fun damageBoss(
        boss: EnemyEntity,
        rawDmg: Int,
        source: BossHitSource,
        bulletKind: BulletKind? = null
    ): Boolean {
        if (boss.dead || boss.state == EnemyState.FLIPPED_DYING) return false
        if (boss.spawnShieldTimer > 0f) {
            spawnImpactSparks(boss.x + boss.width * 0.5f, boss.y + boss.height * 0.45f, 0xFF38BDF8L)
            addPopup("سپر ورود!", boss.x, boss.y - 12f, 0xFF38BDF8L)
            audio.playSfx(SfxType.SHIELD_BLOCK)
            return false
        }

        val isHeavyOrExplosiveBullet = bulletKind in setOf(
            BulletKind.RPG_ROCKET, BulletKind.CLUSTER_SHELL, BulletKind.GRENADE,
            BulletKind.RAIL_SLUG, BulletKind.WAR_HAMMER_SHOCK, BulletKind.TESLA_ARC, BulletKind.PLASMA_PELLET
        )

        when (boss.type) {
            EnemyType.MUSHROOM_BOSS, EnemyType.GOOMBA_KNIGHT -> {
                if (source == BossHitSource.SWORD) {
                    spawnImpactSparks(boss.x + boss.width * 0.5f, boss.y + 8f, 0xFFCBD5E1L)
                    audio.playSfx(SfxType.RICOCHET)
                    return false
                }
            }
            EnemyType.TURTLE_BOSS, EnemyType.MEGA_BEETLE -> {
                if (source != BossHitSource.WEAPON && source != BossHitSource.MAGIC) {
                    spawnImpactSparks(boss.x + boss.width * 0.5f, boss.y + 4f, 0xFFFACC15L)
                    addPopup("فقط اسلحه و جادو!", boss.x, boss.y - 10f, 0xFFFACC15L)
                    audio.playSfx(SfxType.RICOCHET)
                    return false
                }
                if (boss.bossCharging && source == BossHitSource.WEAPON && !isHeavyOrExplosiveBullet) {
                    spawnImpactSparks(boss.x + boss.width * 0.5f, boss.y + 4f, 0xFFFACC15L)
                    addPopup("هنگام چرخش ضدگلوله است!", boss.x, boss.y - 12f, 0xFFFACC15L)
                    audio.playSfx(SfxType.RICOCHET)
                    return false
                }
            }
            EnemyType.FLYING_TURTLE_BOSS, EnemyType.SKY_CAPTAIN, EnemyType.STORM_DRAGON, EnemyType.STORM_TITAN -> {
                if (!boss.bossGrounded) {
                    val canGroundShot = source == BossHitSource.MAGIC ||
                        bulletKind == BulletKind.RAIL_SLUG ||
                        bulletKind == BulletKind.CALIBER_PIERCING
                    if (canGroundShot) {
                        boss.bossGrounded = true
                        boss.bossPhaseTimer = 2.8f
                        addPopup("فرود اجباری!", boss.x, boss.y - 12f, 0xFF38BDF8L)
                    } else {
                        spawnImpactSparks(boss.x + boss.width * 0.5f, boss.y + boss.height * 0.5f, 0xFF38BDF8L)
                        addPopup("در هوا ضدضربه است!", boss.x, boss.y - 10f, 0xFF38BDF8L)
                        audio.playSfx(SfxType.RICOCHET)
                        return false
                    }
                }
                if (boss.type == EnemyType.FLYING_TURTLE_BOSS && source != BossHitSource.WEAPON && source != BossHitSource.MAGIC) {
                    spawnImpactSparks(boss.x + boss.width * 0.5f, boss.y + 4f, 0xFFFACC15L)
                    audio.playSfx(SfxType.RICOCHET)
                    return false
                }
            }
            EnemyType.STONE_GUARDIAN, EnemyType.ANCIENT_COLOSSUS -> {
                if (source == BossHitSource.STOMP) return false
                if (boss.bossCharging) {
                    if (source == BossHitSource.MAGIC || source == BossHitSource.SWORD || isHeavyOrExplosiveBullet) {
                        boss.bossCharging = false
                        addPopup("سپر سنگی شکست!", boss.x, boss.y - 14f, 0xFFFACC15L)
                    } else {
                        spawnImpactSparks(boss.x + boss.width * 0.5f, boss.y + 8f, 0xFFD97706L)
                        addPopup("سپر سنگی! انفجاری یا جادو بزن", boss.x, boss.y - 12f, 0xFFD97706L)
                        audio.playSfx(SfxType.RICOCHET)
                        return false
                    }
                }
            }
            EnemyType.CYBER_OVERLORD -> {
                if (source == BossHitSource.STOMP) return false
                if (boss.armorHits > 0) {
                    val breaksShield = source == BossHitSource.MAGIC || source == BossHitSource.SWORD || isHeavyOrExplosiveBullet
                    if (breaksShield) {
                        boss.armorHits = (boss.armorHits - 1).coerceAtLeast(0)
                        addPopup(if (boss.armorHits == 0) "سپر سایبری شکست!" else "سپر ${boss.armorHits}", boss.x, boss.y - 12f, 0xFF22D3EEL)
                        audio.playSfx(SfxType.SHIELD_BLOCK)
                    } else {
                        spawnImpactSparks(boss.x + boss.width * 0.5f, boss.y + 8f, 0xFF22D3EEL)
                        addPopup("سپر پلاسما! تسلا/لیزر/جادو بزن", boss.x, boss.y - 12f, 0xFF22D3EEL)
                        audio.playSfx(SfxType.RICOCHET)
                        return false
                    }
                }
            }
            EnemyType.SHADOW_KING -> {
                if (source == BossHitSource.STOMP) return false
                if (boss.armorHits > 0) {
                    spawnImpactSparks(boss.x + boss.width * 0.5f, boss.y + 8f, 0xFFA855F7L)
                    addPopup("اول کلون‌های سایه را بزن!", boss.x, boss.y - 12f, 0xFFC084FCL)
                    audio.playSfx(SfxType.RICOCHET)
                    return false
                }
            }
            EnemyType.DRAGON_BOSS, EnemyType.FOREST_GUARDIAN, EnemyType.ICE_MONSTER,
            EnemyType.FIRE_GIANT, EnemyType.CAVE_HYDRA, EnemyType.SECRET_OVERLORD -> {
                if (source == BossHitSource.STOMP) return false
            }
            else -> {}
        }

        if (boss.bossHurtCooldown > 0f && source != BossHitSource.STOMP) return false

        val dmg = rawDmg.coerceIn(1, 3)
        boss.hp = (boss.hp - dmg).coerceAtLeast(0)
        boss.hitFlashTimer = 0.14f
        boss.bossHurtCooldown = 0.12f
        chargeMeters(rageGain = 10f, ultGain = 12f)
        registerComboAndOverdrive(14f)
        hitStopTimer = 0.025f
        triggerScreenShake(3.2f, 0.12f)
        spawnImpactSparks(boss.x + boss.width * 0.5f, boss.y + boss.height * 0.4f, 0xFFFB923CL)
        addPopup("${boss.hp}", boss.x + boss.width * 0.4f, boss.y - 8f, 0xFFFACC15L)
        audio.playSfx(SfxType.BOSS_HIT)

        if (!boss.phase2Entered && boss.hp > 0 && boss.hp <= boss.maxHp / 2) {
            boss.phase2Entered = true
            boss.telegraphTimer = 0.8f
            boss.telegraphLabel = "!"
            addPopup("فاز ۲ خشم!", boss.x, boss.y - 18f, 0xFFEF4444L)
            audio.playSfx(SfxType.BOSS_ROAR)
        }

        if (boss.type == EnemyType.DRAGON_BOSS && boss.hp > 0) {
            boss.bossDamageTaken += dmg
            val newRage = boss.bossDamageTaken / 2
            if (newRage > boss.bossRageLevel) {
                boss.bossRageLevel = newRage
                addPopup("خشم اژدها سطح $newRage!", boss.x - 10f, boss.y - 18f, 0xFFEF4444L)
                audio.playSfx(SfxType.BOSS_ROAR)
                spawnImpactSparks(boss.x + boss.width * 0.5f, boss.y + boss.height * 0.5f, 0xFFEF4444L)
            }
        }

        if (boss.hp <= 0) {
            boss.state = EnemyState.FLIPPED_DYING
            boss.vy = -165f
            boss.vx = 0f
            stageEnemiesDefeated++
            slowMoTimer = 0.55f
            explosions += ExplosionEffect(boss.x + boss.width * 0.5f, boss.y + boss.height * 0.5f, maxRadius = 48f)
            triggerScreenShake(7.0f, 0.30f)
            addScore(if (boss.type.isMiniBoss()) 2500 else 5000, boss.x, boss.y)
            grantXp(if (boss.type.isMiniBoss()) 80 else 180)
            audio.playSfx(SfxType.BOSS_DEFEAT)
            triggerDialogue(VoiceCue.BOSS_DEFEATED)

            if (boss.type.isMiniBoss()) {
                activeArea.items += ItemEntity(allocId(), ItemType.SHIELD_ORB, boss.x, boss.y - 8f, vx = 36f)
                var nextProf = progression.copy(bossesDefeatedCount = progression.bossesDefeatedCount + 1)
                nextProf = ProgressionSystem.addGold(nextProf, 80)
                nextProf = ProgressionSystem.evaluateUnlocks(nextProf, maxCombo = mario.maxCombo)
                progression = nextProf
                onProgressionChanged(progression)
            } else if (boss.type == EnemyType.DRAGON_BOSS || boss.type == EnemyType.BOWSER) {
                var nextProf = progression.copy(bossesDefeatedCount = progression.bossesDefeatedCount + 1)
                nextProf = ProgressionSystem.addGold(nextProf, 150)
                nextProf = ProgressionSystem.evaluateUnlocks(nextProf, maxCombo = mario.maxCombo)
                progression = nextProf
                onProgressionChanged(progression)
                startBowserDefeat()
            } else {
                activeArea.items += ItemEntity(allocId(), ItemType.TREASURE_CHEST, boss.x, boss.y - 8f, vx = 0f, isSecret = true)
                var nextProf = progression.copy(
                    upgradeTokens = progression.upgradeTokens + 35,
                    bossesDefeatedCount = progression.bossesDefeatedCount + 1,
                    highestWorldCleared = maxOf(progression.highestWorldCleared, world)
                )
                nextProf = ProgressionSystem.addGold(nextProf, 150)
                nextProf = ProgressionSystem.evaluateAchievements(nextProf)
                nextProf = ProgressionSystem.evaluateUnlocks(nextProf, maxCombo = mario.maxCombo)
                progression = nextProf
                onProgressionChanged(progression)
            }
        }
        return true
    }

    private fun isHeavyEnemy(type: EnemyType): Boolean = when (type) {
        EnemyType.BUZZY_BEETLE,
        EnemyType.HAMMER_BRO,
        EnemyType.ARMORED_KOOPA,
        EnemyType.GIANT_BRUTE,
        EnemyType.ICE_GOLEM_JR,
        EnemyType.FIRE_IMP,
        EnemyType.SNIPER_SHYGUY,
        EnemyType.MAGE_ACOLYTE,
        EnemyType.COMBAT_ROBOT,
        EnemyType.STONE_GOLEM,
        EnemyType.SUMMONER,
        EnemyType.MIMIC_CLONE,
        EnemyType.MIMIC_CHEST,
        EnemyType.SHIELD_KNIGHT,
        EnemyType.SPIKE_TANK,
        EnemyType.MIRROR_PHANTOM,
        EnemyType.AEGIS_MAGE,
        EnemyType.CORE_SENTINEL,
        EnemyType.TOXIC_CHOMPER,
        EnemyType.SNOWMAN_ROLLER,
        EnemyType.VOLT_SPHERE,
        EnemyType.CANDY_BOMBER,
        EnemyType.MAGMA_SLIME,
        EnemyType.SAND_SCORPION,
        EnemyType.BONE_NECROMANCER,
        EnemyType.CRYSTAL_PRISM -> true
        else -> false
    }

    internal fun applyEnemyDamage(
        e: EnemyEntity,
        rawDmg: Int,
        knockVx: Float,
        sparkColor: Long,
        isCrit: Boolean,
        element: ElementType?,
        ignoreArmor: Boolean = false
    ) {
        val elemMult = ElementComboSystem.elementalMultiplier(element, e.type)
        val dmg = (rawDmg * elemMult).roundToInt().coerceAtLeast(1)

        if (e.armorHits > 0 && !ignoreArmor && element != ElementType.EARTH) {
            if (e.type == EnemyType.AEGIS_MAGE && element == null && sparkColor == 0xFFFB7185L) {
                spawnImpactSparks(e.x + e.width * 0.5f, e.y + e.height * 0.5f, 0xFF22D3EEL)
                addPopup("سپر جادویی!", e.x, e.y - 10f, 0xFF22D3EEL)
                audio.playSfx(SfxType.RICOCHET)
                return
            }
            e.armorHits--
            e.hitFlashTimer = 0.12f
            spawnImpactSparks(e.x + e.width * 0.5f, e.y + e.height * 0.5f, 0xFF94A3B8L)
            addPopup("زره!", e.x, e.y - 10f, 0xFF94A3B8L)
            audio.playSfx(SfxType.RICOCHET)
            return
        }

        if (!isHeavyEnemy(e.type) || e.state == EnemyState.FROZEN || e.hp <= dmg) {
            defeatNormalEnemyWithHit(e, knockVx, sparkColor, isCrit)
        } else {
            e.hp -= dmg
            e.hitFlashTimer = 0.12f
            spawnImpactSparks(e.x + e.width * 0.5f, e.y + e.height * 0.5f, sparkColor)
            if (elemMult > 1.2f) addPopup("نقطه ضعف!", e.x, e.y - 12f, element?.colorArgb ?: 0xFFFACC15L)
            audio.playSfx(SfxType.BUMP)
        }
    }

    internal fun defeatNormalEnemyWithHit(e: EnemyEntity, knockVx: Float, sparkColor: Long, isCrit: Boolean) {
        e.hitFlashTimer = 0.10f
        e.state = EnemyState.FLIPPED_DYING
        e.vy = -155f
        e.vx = knockVx
        stageEnemiesDefeated++
        advanceQuest("slay", 1)
        chargeMeters(rageGain = 6f, ultGain = 8f)
        registerComboAndOverdrive(10f)
        if (mario.comboCount >= 3) advanceQuest("combo", 1)
        spawnImpactSparks(e.x + e.width * 0.5f, e.y + e.height * 0.5f, sparkColor)
        val basePts = if (isCrit) 400 else 200
        addScore(basePts, e.x, e.y)
        grantXp(if (isCrit) 18 else 10)
        var nextProf = progression.copy(totalKills = progression.totalKills + 1)
        nextProf = ProgressionSystem.addGold(nextProf, if (isCrit) 15 else 8)
        nextProf = ProgressionSystem.evaluateUnlocks(nextProf, maxCombo = mario.maxCombo)
        progression = nextProf
        onProgressionChanged(progression)
        if (e.type == EnemyType.MIMIC_CHEST) {
            activeArea.items += ItemEntity(allocId(), ItemType.TREASURE_CHEST, e.x, e.y - 4f, vx = 0f, isSecret = true)
        } else if (Random.nextFloat() < 0.14f) {
            val dropType = when (Random.nextInt(5)) {
                0 -> ItemType.HEALTH_HEART
                1 -> ItemType.AMMO_CRATE
                2 -> ItemType.ENERGY_ELIXIR
                3 -> ItemType.SHIELD_ORB
                else -> ItemType.WEAPON_CRATE
            }
            val unlockedPool = WeaponType.entries.filter { progression.isWeaponUnlocked(it) }.ifEmpty { listOf(WeaponType.AK47) }
            val dropWep = if (dropType == ItemType.WEAPON_CRATE) unlockedPool[Random.nextInt(unlockedPool.size)] else null
            activeArea.items += ItemEntity(
                id = allocId(), type = dropType, x = e.x, y = e.y - 4f,
                vx = 0f, vy = -80f, droppedWeapon = dropWep
            )
        }
        if (isCrit) {
            addPopup("کریت ×۲!", e.x, e.y - 14f, 0xFFFACC15L)
            audio.playSfx(SfxType.CRIT_HIT)
        } else {
            audio.playSfx(SfxType.KICK)
        }
    }

    internal fun chargeMeters(rageGain: Float = 0f, ultGain: Float = 0f) {
        val mult = progression.ultimateGainMult()
        if (rageGain > 0f && mario.rageTimer <= 0f) {
            mario.rageMeter = (mario.rageMeter + rageGain * mult).coerceAtMost(100f)
            if (mario.rageMeter >= 100f) {
                mario.rageTimer = 7.0f
                addPopup("حالت خشم (Rage)!", mario.x, mario.y - 18f, 0xFFEF4444L)
            }
        }
        if (ultGain > 0f) {
            val prev = mario.ultimateMeter
            mario.ultimateMeter = (mario.ultimateMeter + ultGain * mult).coerceAtMost(100f)
            if (prev < 100f && mario.ultimateMeter >= 100f) {
                triggerDialogue(VoiceCue.ULTIMATE_READY)
                addPopup("آلتیمیت آماده!", mario.x, mario.y - 24f, 0xFFFACC15L)
            }
        }
    }

    private fun registerComboAndOverdrive(overdriveGain: Float) {
        mario.comboCount++
        mario.comboTimer = 3.2f
        if (mario.comboCount > mario.maxCombo) mario.maxCombo = mario.comboCount
        if (mario.overdriveTimer <= 0f) {
            mario.overdriveMeter = (mario.overdriveMeter + overdriveGain).coerceAtMost(100f)
            if (mario.overdriveMeter >= 100f) {
                mario.overdriveTimer = 6.0f
                addPopup("فشار اوج (Overdrive)!", mario.x, mario.y - 22f, 0xFFFACC15L)
                audio.playSfx(SfxType.OVERDRIVE_SURGE)
                triggerScreenShake(3.8f, 0.16f)
            }
        }
    }

    private fun spawnClusterBomblets(cx: Float, cy: Float, damage: Int, out: MutableList<BulletEntity>) {
        for (vxOff in listOf(-95f, 0f, 95f)) {
            out += BulletEntity(
                id = allocId(), x = cx, y = cy - 4f,
                vx = vxOff, vy = -135f, gravity = 380f,
                life = 0.42f, damage = (damage * 0.65f).toInt().coerceAtLeast(1),
                kind = BulletKind.GRENADE, bouncesRemaining = 1
            )
        }
    }

    private fun updateBullets(dt: Float) {
        val bulletSnapshot = bullets.toList()
        val removedBulletIds = mutableSetOf<Int>()
        val pendingBullets = mutableListOf<BulletEntity>()
        for (b in bulletSnapshot) {
            val prevX = b.x
            val prevY = b.y
            b.vy += b.gravity * dt
            b.x += b.vx * dt
            b.y += b.vy * dt
            b.life -= dt

            if ((b.kind == BulletKind.RPG_ROCKET || b.kind == BulletKind.CLUSTER_SHELL) && (globalAnimTimer * 60f).toInt() % 2 == 0) {
                sparks += SparkParticle(
                    b.x, b.y + 1.5f, -b.vx * 0.15f, (Random.nextFloat() - 0.5f) * 20f,
                    0xFFCBD5E1L, 2.0f, 0.16f, 0.16f
                )
            }

            if (b.life <= 0f || b.x < cameraX - 24f || b.x > cameraX + viewportWidthPx + 48f || b.y > WORLD_HEIGHT_PX + 16f) {
                if (b.kind == BulletKind.GRENADE || b.kind == BulletKind.CLUSTER_SHELL || b.explosiveRadius > 0f) {
                    val rad = if (b.explosiveRadius > 0f) b.explosiveRadius else 48f
                    triggerExplosion(b.x, b.y, radius = rad, baseDamage = b.damage, breakBricks = true, color = b.customColorArgb ?: 0xFFFB923CL)
                    if (b.kind == BulletKind.CLUSTER_SHELL) spawnClusterBomblets(b.x, b.y, b.damage, pendingBullets)
                }
                removedBulletIds += b.id
                continue
            }

            val tx = ((b.x + 3f) / TILE_SIZE).toInt()
            val ty = ((b.y + 1f) / TILE_SIZE).toInt()
            if (isSolidTileAt(tx, ty)) {
                if (b.kind == BulletKind.RPG_ROCKET || b.kind == BulletKind.GRENADE || b.kind == BulletKind.CLUSTER_SHELL || b.explosiveRadius > 0f) {
                    val mult = (if (selectedCharacter == PlayableCharacter.WARIO || selectedCharacter == PlayableCharacter.BOMBER_GOBLIN) 1.25f else 1f) *
                        (if (mario.explosiveBoostTimer > 0f) 1.3f else 1f)
                    val baseRad = if (b.explosiveRadius > 0f) b.explosiveRadius else 44f
                    triggerExplosion(b.x, b.y, radius = baseRad * mult, baseDamage = b.damage, breakBricks = true, color = b.customColorArgb ?: 0xFFFB923CL)
                    if (b.kind == BulletKind.CLUSTER_SHELL) spawnClusterBomblets(b.x, b.y - 6f, b.damage, pendingBullets)
                    removedBulletIds += b.id
                    continue
                } else if (b.bouncesRemaining > 0) {
                    b.bouncesRemaining--
                    b.x = prevX
                    b.y = prevY
                    if (b.kind == BulletKind.SHELL_PROJECTILE) {
                        b.vy = -80f
                        b.vx = -b.vx
                    } else {
                        b.vx = -b.vx
                        b.vy = -b.vy + (Random.nextFloat() - 0.5f) * 25f
                    }
                    spawnImpactSparks(b.x, b.y, 0xFFFACC15L)
                    audio.playSfx(SfxType.RICOCHET)
                    continue
                } else {
                    spawnImpactSparks(b.x, b.y, 0xFFFACC15L)
                    removedBulletIds += b.id
                    continue
                }
            }

            val segMinX = minOf(prevX, b.x)
            val segMaxX = maxOf(prevX, b.x) + 6f
            val segMinY = minOf(prevY, b.y)
            val segMaxY = maxOf(prevY, b.y) + 4f

            if (checkBulletTntHit(segMinX, segMinY, segMaxX - segMinX, segMaxY - segMinY)) {
                removedBulletIds += b.id
                continue
            }

            var removeBullet = false
            for (e in activeArea.enemies.toList()) {
                if (e.dead || !e.active || e.state == EnemyState.FLIPPED_DYING || e.state == EnemyState.SQUISHED) continue
                if (e.type == EnemyType.PODOBOO) continue
                if (b.hitEnemyIds.contains(e.id)) continue
                if (segMaxX >= e.x && segMinX <= e.x + e.width && segMaxY >= e.y && segMinY <= e.y + e.height) {
                    b.hitEnemyIds += e.id
                    if (b.kind == BulletKind.RPG_ROCKET || b.kind == BulletKind.GRENADE || b.kind == BulletKind.CLUSTER_SHELL || b.explosiveRadius > 0f) {
                        val mult = (if (selectedCharacter == PlayableCharacter.WARIO || selectedCharacter == PlayableCharacter.BOMBER_GOBLIN) 1.25f else 1f) *
                            (if (mario.explosiveBoostTimer > 0f) 1.3f else 1f)
                        val baseRad = if (b.explosiveRadius > 0f) b.explosiveRadius else 44f
                        triggerExplosion(b.x, b.y, radius = baseRad * mult, baseDamage = b.damage, breakBricks = true, color = b.customColorArgb ?: 0xFFFB923CL)
                        if (b.kind == BulletKind.CLUSTER_SHELL) spawnClusterBomblets(b.x, b.y - 6f, b.damage, pendingBullets)
                        removeBullet = true
                        break
                    }

                    if (e.type.isBoss()) {
                        val bossDmg = if (b.kind == BulletKind.CALIBER_PIERCING || b.kind == BulletKind.RAIL_SLUG || b.isCrit) 2 else 1
                        damageBoss(e, bossDmg, BossHitSource.WEAPON, b.kind)
                        if (b.burnDuration > 0f) e.burnTimer = b.burnDuration
                        if (b.poisonDuration > 0f) e.poisonTimer = b.poisonDuration
                        removeBullet = true
                        break
                    }

                    // Tactical Enemy #1: SHIELD_KNIGHT blocks frontal standard bullets
                    if (e.type == EnemyType.SHIELD_KNIGHT) {
                        val hitsFront = (b.vx > 0f && !e.facingRight) || (b.vx < 0f && e.facingRight)
                        val bypassShield = b.kind in setOf(
                            BulletKind.RAIL_SLUG, BulletKind.WAR_HAMMER_SHOCK, BulletKind.KATANA_SLASH,
                            BulletKind.ELEMENT_BOLT, BulletKind.TESLA_ARC
                        )
                        if (hitsFront && !bypassShield) {
                            spawnImpactSparks(b.x, b.y, 0xFF38BDF8L)
                            addPopup("سپر جلو! از پشت بزن", e.x, e.y - 10f, 0xFF38BDF8L)
                            audio.playSfx(SfxType.RICOCHET)
                            removeBullet = true
                            break
                        }
                    }

                    // Tactical Enemy #2: SPIKE_TANK resists light bullets
                    if (e.type == EnemyType.SPIKE_TANK) {
                        val heavyEnough = b.kind in setOf(
                            BulletKind.CALIBER_PIERCING, BulletKind.RAIL_SLUG, BulletKind.PLASMA_PELLET,
                            BulletKind.WAR_HAMMER_SHOCK, BulletKind.TESLA_ARC, BulletKind.FROST_BOLT,
                            BulletKind.ELEMENT_BOLT, BulletKind.KATANA_SLASH
                        )
                        if (!heavyEnough) {
                            spawnImpactSparks(b.x, b.y, 0xFFE2E8F0L)
                            addPopup("زره ضدگلوله!", e.x, e.y - 10f, 0xFFE2E8F0L)
                            audio.playSfx(SfxType.RICOCHET)
                            removeBullet = true
                            break
                        }
                    }

                    // Tactical Enemy #3: MIRROR_PHANTOM reflects projectiles while mirror aura is active
                    if (e.type == EnemyType.MIRROR_PHANTOM && e.cloakAlpha >= 0.9f) {
                        val piercesMirror = b.kind in setOf(BulletKind.KATANA_SLASH, BulletKind.TESLA_ARC, BulletKind.RAIL_SLUG, BulletKind.ELEMENT_BOLT)
                        if (!piercesMirror) {
                            val dirBack = if (mario.x >= e.x) 1f else -1f
                            bossProjectiles += BossProjectileEntity(
                                allocId(), BossProjectileKind.DARK_ORB,
                                e.x + e.width * 0.5f, e.y + 6f, dirBack * 165f, 0f,
                                damageWidth = 8f, damageHeight = 8f
                            )
                            addPopup("آینه بازتاب!", e.x, e.y - 12f, 0xFFC084FCL)
                            audio.playSfx(SfxType.RICOCHET)
                            removeBullet = true
                            break
                        } else {
                            e.cloakAlpha = 0.45f
                        }
                    }

                    // Tactical Enemy #4: AEGIS_MAGE ward only breaks to energy / heavy / katana
                    if (e.type == EnemyType.AEGIS_MAGE && e.armorHits > 0) {
                        val breaksWard = b.kind in setOf(
                            BulletKind.TESLA_ARC, BulletKind.RAIL_SLUG, BulletKind.PLASMA_PELLET,
                            BulletKind.ELEMENT_BOLT, BulletKind.KATANA_SLASH
                        )
                        if (breaksWard) {
                            e.armorHits = (e.armorHits - 1).coerceAtLeast(0)
                            addPopup(if (e.armorHits == 0) "سپر جادویی شکست!" else "سپر ${e.armorHits}", e.x, e.y - 10f, 0xFF22D3EEL)
                            audio.playSfx(SfxType.SHIELD_BLOCK)
                        } else {
                            spawnImpactSparks(b.x, b.y, 0xFF22D3EEL)
                            addPopup("سپر جادویی!", e.x, e.y - 10f, 0xFF22D3EEL)
                            audio.playSfx(SfxType.RICOCHET)
                        }
                        removeBullet = true
                        break
                    }

                    // Tactical Enemy #5: CORE_SENTINEL closed vs exposed glowing core
                    var coreBonusDmg = b.damage
                    if (e.type == EnemyType.CORE_SENTINEL) {
                        if (!e.bossCharging) {
                            if (b.kind == BulletKind.TESLA_ARC || b.kind == BulletKind.RAIL_SLUG) {
                                e.bossCharging = true
                                e.bossPhaseTimer = 2.2f
                                addPopup("هسته باز شد!", e.x, e.y - 12f, 0xFFEF4444L)
                            } else {
                                spawnImpactSparks(b.x, b.y, 0xFF94A3B8L)
                                addPopup("هسته بسته است!", e.x, e.y - 12f, 0xFF94A3B8L)
                                audio.playSfx(SfxType.RICOCHET)
                                removeBullet = true
                                break
                            }
                        } else {
                            coreBonusDmg = b.damage * 2
                            addPopup("ضربه به هسته!", e.x, e.y - 12f, 0xFFEF4444L)
                        }
                    }

                    // Biome-Exclusive Tactical Defeat Rules
                    when (e.type) {
                        EnemyType.SNOWMAN_ROLLER -> {
                            val isFire = b.element == ElementType.FIRE || b.kind == BulletKind.FLAME_STREAM ||
                                b.kind == BulletKind.RPG_ROCKET || b.kind == BulletKind.GRENADE
                            val isIce = b.kind == BulletKind.FROST_BOLT || b.element == ElementType.WATER
                            if (isIce) {
                                addPopup("مقاوم در برابر یخ!", e.x, e.y - 12f, 0xFF7DD3FCL)
                                audio.playSfx(SfxType.RICOCHET)
                                removeBullet = true
                                break
                            } else if (isFire) {
                                coreBonusDmg = (coreBonusDmg * 2).coerceAtLeast(2)
                                addPopup("ذوب شد! x2", e.x, e.y - 12f, 0xFFFB923CL)
                            }
                        }
                        EnemyType.VOLT_SPHERE -> {
                            if (e.bossCharging && b.element != ElementType.EARTH && b.kind != BulletKind.WAR_HAMMER_SHOCK) {
                                spawnImpactSparks(b.x, b.y, 0xFFFACC15L)
                                addPopup("سپـر برقـی!", e.x, e.y - 12f, 0xFFFACC15L)
                                audio.playSfx(SfxType.RICOCHET)
                                removeBullet = true
                                break
                            }
                        }
                        EnemyType.CANDY_BOMBER -> {
                            if (e.armorHits > 0) {
                                val breaksCandy = b.element == ElementType.FIRE || b.kind in setOf(
                                    BulletKind.FLAME_STREAM, BulletKind.RPG_ROCKET, BulletKind.GRENADE,
                                    BulletKind.CLUSTER_SHELL, BulletKind.SMG_ROUND, BulletKind.MINIGUN_ROUND
                                )
                                if (breaksCandy) {
                                    e.armorHits = 0
                                    addPopup("سپر شکری شکست!", e.x, e.y - 12f, 0xFFF472B6L)
                                } else {
                                    addPopup("پوسته شکری!", e.x, e.y - 12f, 0xFFF472B6L)
                                    audio.playSfx(SfxType.RICOCHET)
                                    removeBullet = true
                                    break
                                }
                            }
                        }
                        EnemyType.MAGMA_SLIME -> {
                            val isFire = b.element == ElementType.FIRE || b.kind == BulletKind.FLAME_STREAM
                            val isCool = b.kind == BulletKind.FROST_BOLT || b.element == ElementType.WATER
                            if (isFire) {
                                addPopup("ضد آتش!", e.x, e.y - 12f, 0xFFF97316L)
                                audio.playSfx(SfxType.RICOCHET)
                                removeBullet = true
                                break
                            } else if (isCool) {
                                coreBonusDmg = (coreBonusDmg * 2).coerceAtLeast(3)
                                e.state = EnemyState.FROZEN
                                e.frozenTimer = 1.6f
                                addPopup("سرد و شکننده! x2", e.x, e.y - 12f, 0xFF38BDF8L)
                            }
                        }
                        EnemyType.SAND_SCORPION -> {
                            if (e.bossCharging) {
                                addPopup("زیر شن پنهان است!", e.x, e.y - 12f, 0xFFD97706L)
                                removeBullet = true
                                break
                            } else if (b.element == ElementType.WATER || b.element == ElementType.WIND) {
                                coreBonusDmg = (coreBonusDmg * 2).coerceAtLeast(2)
                                addPopup("نقطه ضعف شن!", e.x, e.y - 12f, 0xFF38BDF8L)
                            }
                        }
                        EnemyType.BONE_NECROMANCER -> {
                            if (e.armorHits > 0) {
                                val breaksBone = b.element == ElementType.FIRE || b.kind in setOf(
                                    BulletKind.FLAME_STREAM, BulletKind.RPG_ROCKET, BulletKind.GRENADE,
                                    BulletKind.WAR_HAMMER_SHOCK, BulletKind.RAIL_SLUG, BulletKind.PLASMA_PELLET
                                )
                                if (breaksBone) {
                                    e.armorHits = (e.armorHits - 1).coerceAtLeast(0)
                                    addPopup("سپر استخوانی ${e.armorHits}", e.x, e.y - 12f, 0xFFCBD5E1L)
                                    audio.playSfx(SfxType.SHIELD_BLOCK)
                                    removeBullet = true
                                    break
                                } else {
                                    addPopup("سپر استخوانی!", e.x, e.y - 12f, 0xFFCBD5E1L)
                                    audio.playSfx(SfxType.RICOCHET)
                                    removeBullet = true
                                    break
                                }
                            }
                        }
                        EnemyType.CRYSTAL_PRISM -> {
                            if (e.bossCharging) {
                                val shatters = b.element == ElementType.EARTH || b.kind in setOf(
                                    BulletKind.WAR_HAMMER_SHOCK, BulletKind.RAIL_SLUG,
                                    BulletKind.TESLA_ARC, BulletKind.ELEMENT_BOLT
                                )
                                if (shatters) {
                                    e.bossCharging = false
                                    e.bossPhaseTimer = 2.6f
                                    addPopup("منشور ترک خورد!", e.x, e.y - 12f, 0xFF22D3EEL)
                                } else {
                                    val dirBack = if (mario.x >= e.x) 1f else -1f
                                    bossProjectiles += BossProjectileEntity(
                                        allocId(), BossProjectileKind.ICE_SHARD,
                                        e.x + e.width * 0.5f, e.y + 6f, dirBack * 165f, 0f,
                                        damageWidth = 8f, damageHeight = 8f
                                    )
                                    addPopup("بازتاب منشور!", e.x, e.y - 12f, 0xFF22D3EEL)
                                    audio.playSfx(SfxType.RICOCHET)
                                    removeBullet = true
                                    break
                                }
                            }
                        }
                        else -> {}
                    }

                    if (b.freezeDuration > 0f && e.state == EnemyState.WALKING && (isHeavyEnemy(e.type) || b.kind == BulletKind.FROST_BOLT)) {
                        e.state = EnemyState.FROZEN
                        e.frozenTimer = b.freezeDuration
                    }
                    if (b.poisonDuration > 0f) e.poisonTimer = b.poisonDuration

                    if (e.type == EnemyType.BUZZY_BEETLE) {
                        e.bulletHits += coreBonusDmg
                        spawnImpactSparks(b.x, b.y, 0xFF93C5FDL)
                        if (e.bulletHits >= 3) {
                            defeatNormalEnemyWithHit(e, if (b.vx > 0f) 55f else -55f, 0xFF93C5FDL, b.isCrit)
                        } else {
                            audio.playSfx(SfxType.RICOCHET)
                        }
                    } else if (b.burnDuration > 0f && e.burnTimer <= 0f && b.kind == BulletKind.FLAME_STREAM) {
                        e.burnTimer = b.burnDuration
                        e.burnTickTimer = 0.25f
                        e.hitFlashTimer = 0.1f
                        spawnImpactSparks(b.x, b.y, 0xFFEF4444L)
                    } else {
                        val knock = if (b.kind == BulletKind.SHOTGUN_PELLET || b.kind == BulletKind.PLASMA_PELLET) (if (b.vx > 0f) 135f else -135f) else (if (b.vx > 0f) 75f else -75f)
                        applyEnemyDamage(
                            e, coreBonusDmg, knock, 0xFFFB7185L, b.isCrit, b.element,
                            ignoreArmor = b.kind == BulletKind.RAIL_SLUG || b.kind == BulletKind.PLASMA_PELLET
                        )
                    }

                    if ((mario.hasElectricPower || b.kind == BulletKind.TESLA_ARC || b.chainLightning) && !e.type.isBoss()) {
                        chainLightningFrom(e)
                    }

                    if (b.pierceRemaining > 0) {
                        b.pierceRemaining--
                    } else {
                        removeBullet = true
                        break
                    }
                }
            }
            if (removeBullet) removedBulletIds += b.id
        }
        if (removedBulletIds.isNotEmpty()) {
            bullets.removeAll { it.id in removedBulletIds }
        }
        if (pendingBullets.isNotEmpty()) {
            bullets.addAll(pendingBullets)
        }
    }

    internal fun triggerExplosion(cx: Float, cy: Float, radius: Float, baseDamage: Int, breakBricks: Boolean = false, color: Long = 0xFFFB923CL) {
        explosions += ExplosionEffect(x = cx, y = cy, maxRadius = radius, colorArgb = color)
        triggerScreenShake(5.0f, 0.22f)
        audio.playSfx(SfxType.EXPLOSION)
        for (i in 0..10) {
            val ang = Random.nextFloat() * 6.283f
            val spd = 70f + Random.nextFloat() * 140f
            sparks += SparkParticle(
                cx, cy, cos(ang) * spd, sin(ang) * spd,
                if (i % 2 == 0) color else 0xFFFACC15L, 3.2f, 0.28f, 0.28f
            )
        }
        if (breakBricks) {
            val minTx = ((cx - radius * 0.65f) / TILE_SIZE).toInt()
            val maxTx = ((cx + radius * 0.65f) / TILE_SIZE).toInt()
            val minTy = ((cy - radius * 0.65f) / TILE_SIZE).toInt()
            val maxTy = ((cy + radius * 0.65f) / TILE_SIZE).toInt()
            for (tx in minTx..maxTx) {
                for (ty in minTy..maxTy) {
                    if (tx in activeArea.grid.indices && ty in 0 until WORLD_HEIGHT_TILES) {
                        val cell = activeArea.grid[tx][ty]
                        if (cell.type == TileType.BRICK && cell.content == BlockContent.NONE) {
                            cell.type = TileType.EMPTY
                            spawnBrickParticles(tx * TILE_SIZE, ty * TILE_SIZE)
                            addScore(50)
                        }
                    }
                }
            }
        }
        for (c in activeArea.tntCrates) {
            if (!c.exploded) {
                val dx = (c.x + 8f) - cx
                val dy = (c.y + 8f) - cy
                if (dx * dx + dy * dy <= radius * radius) {
                    c.triggered = true
                    c.fuseTimer = 0.08f
                }
            }
        }
        if (baseDamage <= 0) return
        for (e in activeArea.enemies.toList()) {
            if (e.dead || !e.active || e.state == EnemyState.FLIPPED_DYING || e.state == EnemyState.SQUISHED) continue
            if (e.type == EnemyType.PODOBOO) continue
            val ex = e.x + e.width * 0.5f
            val ey = e.y + e.height * 0.5f
            val dx = ex - cx
            val dy = ey - cy
            if (dx * dx + dy * dy <= radius * radius) {
                if (e.type.isBoss()) damageBoss(e, 2, BossHitSource.WEAPON)
                else applyEnemyDamage(e, baseDamage, if (dx >= 0f) 90f else -90f, color, false, null)
            }
        }
    }

    private fun updateMagicProjectiles(dt: Float) {
        val iterList = magicProjectiles.toList()
        val removed = mutableSetOf<MagicProjectileEntity>()
        for (mp in iterList) {
            mp.animTimer += dt
            mp.x += mp.vx * dt
            mp.y += mp.vy * dt
            mp.life -= dt

            if (mp.life <= 0f || mp.x < cameraX - 32f || mp.x > cameraX + viewportWidthPx + 48f) {
                removed += mp
                continue
            }

            if (mp.type == MagicType.WIND) {
                bowserFires.removeAll { bf ->
                    val hit = aabbOverlap(mp.x, mp.y, 18f, 24f, bf.x, bf.y, 18f, 10f)
                    if (hit) spawnImpactSparks(bf.x, bf.y, 0xFF34D399L)
                    hit
                }
                bossProjectiles.removeAll { bp ->
                    val hit = aabbOverlap(mp.x, mp.y, 18f, 24f, bp.x, bp.y, bp.damageWidth, bp.damageHeight)
                    if (hit) spawnImpactSparks(bp.x, bp.y, 0xFF34D399L)
                    hit
                }
            }

            val boxW = if (mp.type == MagicType.WIND) 18f else 12f
            val boxH = if (mp.type == MagicType.WIND) 24f else 10f
            var removeSpell = false
            for (e in activeArea.enemies.toList()) {
                if (e.dead || !e.active || e.state == EnemyState.FLIPPED_DYING || e.state == EnemyState.SQUISHED) continue
                if (e.type == EnemyType.PODOBOO) continue
                if (mp.hitEnemyIds.contains(e.id)) continue
                if (aabbOverlap(mp.x, mp.y, boxW, boxH, e.x, e.y, e.width, e.height)) {
                    mp.hitEnemyIds += e.id
                    if (e.type.isBoss()) {
                        val bDmg = if (mp.comboOverride != null) 3 else if (mp.type == MagicType.LIGHTNING || mp.type == MagicType.FIRE) 2 else 1
                        damageBoss(e, bDmg, BossHitSource.MAGIC)
                        removeSpell = true
                        break
                    }
                    e.hitFlashTimer = 0.12f
                    spawnImpactSparks(e.x + e.width * 0.5f, e.y + e.height * 0.5f, mp.type.colorArgb)
                    when (mp.type) {
                        MagicType.ICE, MagicType.CHRONO_FREEZE -> {
                            if (e.state == EnemyState.FROZEN) {
                                if (e.frozenTimer > 4.30f) continue
                                defeatNormalEnemyWithHit(e, if (mp.vx > 0f) 75f else -75f, 0xFF38BDF8L, false)
                            } else {
                                e.state = EnemyState.FROZEN
                                e.frozenTimer = 4.5f
                                e.vx = 0f
                                addScore(150, e.x, e.y)
                                audio.playSfx(SfxType.MAGIC_ICE)
                            }
                            if (mp.type == MagicType.ICE) {
                                removeSpell = true
                                break
                            }
                        }
                        MagicType.LIGHTNING, MagicType.CHAIN_JUDGMENT -> {
                            if (e.type == EnemyType.AEGIS_MAGE) e.armorHits = 0
                            if (e.type == EnemyType.CORE_SENTINEL) e.bossCharging = true
                            applyEnemyDamage(e, if (mp.type == MagicType.CHAIN_JUDGMENT) 4 else 3, if (mp.vx > 0f) 80f else -80f, 0xFFFACC15L, false, mp.elementOverride, ignoreArmor = true)
                            chainLightningFrom(e)
                        }
                        MagicType.WIND -> {
                            applyEnemyDamage(e, 3, if (mp.vx > 0f) 140f else -140f, 0xFF34D399L, false, ElementType.WIND)
                            e.vy = -210f
                        }
                        MagicType.FIRE -> {
                            e.burnTimer = 2.5f
                            applyEnemyDamage(e, 3, if (mp.vx > 0f) 75f else -75f, 0xFFFB923CL, false, ElementType.FIRE)
                            removeSpell = true
                            break
                        }
                        MagicType.METEOR_SHOWER -> {
                            triggerExplosion(e.x + e.width * 0.5f, e.y + e.height * 0.5f, radius = 46f, baseDamage = 4, breakBricks = true, color = 0xFFEA580CL)
                            removeSpell = true
                            break
                        }
                        else -> {}
                    }
                }
            }
            if (removeSpell) removed += mp
        }
        if (removed.isNotEmpty()) magicProjectiles.removeAll(removed)
    }

    private fun chainLightningFrom(sourceEnemy: EnemyEntity) {
        val pts = mutableListOf(Pair(sourceEnemy.x + sourceEnemy.width * 0.5f, sourceEnemy.y + sourceEnemy.height * 0.5f))
        var chains = 0
        for (other in activeArea.enemies.toList()) {
            if (other.id == sourceEnemy.id || other.dead || !other.active || other.type.isBoss() || other.type == EnemyType.PODOBOO) continue
            if (other.state == EnemyState.FLIPPED_DYING || other.state == EnemyState.SQUISHED) continue
            val ox = other.x + other.width * 0.5f
            val oy = other.y + other.height * 0.5f
            val dx = ox - pts.last().first
            val dy = oy - pts.last().second
            if (dx * dx + dy * dy <= 76f * 76f) {
                pts += Pair(ox, oy)
                defeatNormalEnemyWithHit(other, if (dx >= 0f) 70f else -70f, 0xFFFACC15L, false)
                chains++
                if (chains >= 3) break
            }
        }
        if (pts.size >= 2) lightningArcs += LightningArcEffect(pts)
    }

    private fun updateGravityVortices(dt: Float) {
        val vortexSnapshot = gravityVortices.toList()
        val removedVortices = mutableSetOf<GravityVortexEntity>()
        for (v in vortexSnapshot) {
            v.x += v.vx * dt
            v.y += v.vy * dt
            v.life -= dt

            for (e in activeArea.enemies.toList()) {
                if (e.dead || !e.active || e.type == EnemyType.PODOBOO || e.state == EnemyState.FLIPPED_DYING) continue
                val ex = e.x + e.width * 0.5f
                val ey = e.y + e.height * 0.5f
                val dx = v.x - ex
                val dy = v.y - ey
                val dist = sqrt(dx * dx + dy * dy)
                if (dist in 4f..v.pullRadius && !e.type.isBoss()) {
                    e.x += (dx / dist) * 125f * dt
                    e.y += (dy / dist) * 95f * dt
                }
            }
            bossProjectiles.removeAll { bp ->
                val dx = v.x - bp.x
                val dy = v.y - bp.y
                dx * dx + dy * dy <= (v.pullRadius * 0.55f) * (v.pullRadius * 0.55f)
            }

            if (v.life <= 0f) {
                triggerExplosion(v.x, v.y, radius = 48f, baseDamage = 3)
                removedVortices += v
            }
        }
        if (removedVortices.isNotEmpty()) gravityVortices.removeAll(removedVortices)
    }

    private fun updateGroundHazards(dt: Float) {
        val hzSnapshot = groundHazards.toList()
        val deadHz = mutableSetOf<GroundHazardZone>()
        for (hz in hzSnapshot) {
            hz.life -= dt
            if (hz.life <= 0f) {
                deadHz += hz
                continue
            }
            for (e in activeArea.enemies.toList()) {
                if (e.dead || !e.active || e.state == EnemyState.FLIPPED_DYING) continue
                if (e.x + e.width > hz.x - hz.width * 0.5f && e.x < hz.x + hz.width * 0.5f && abs((e.y + e.height) - hz.y) < 18f) {
                    when (hz.kind) {
                        HazardKind.FIRE_TRAIL, HazardKind.LAVA_POOL -> if (e.burnTimer <= 0f) e.burnTimer = 2.0f
                        HazardKind.THORN_VINES -> if (!e.type.isBoss()) { e.state = EnemyState.ROOTED; e.rootTimer = 1.5f }
                        HazardKind.ICE_BRIDGE -> {}
                    }
                }
            }
        }
        if (deadHz.isNotEmpty()) groundHazards.removeAll(deadHz)
    }

    private fun updateSwordWaves(dt: Float) {
        val waveSnapshot = swordWaves.toList()
        val deadWaves = mutableSetOf<Int>()
        for (w in waveSnapshot) {
            w.x += w.vx * dt
            w.life -= dt
            if (w.life <= 0f || w.x < cameraX - 24f || w.x > cameraX + viewportWidthPx + 40f) {
                deadWaves += w.id
                continue
            }
            for (e in activeArea.enemies.toList()) {
                if (e.dead || !e.active || e.type == EnemyType.PODOBOO || e.state == EnemyState.FLIPPED_DYING || e.state == EnemyState.SQUISHED) continue
                if (e.id in w.hitEnemyIds) continue
                if (aabbOverlap(w.x, w.y, 12f, 20f, e.x, e.y, e.width, e.height)) {
                    w.hitEnemyIds += e.id
                    if (e.type.isBoss()) damageBoss(e, 1, BossHitSource.SWORD)
                    else applyEnemyDamage(e, w.damage, if (w.vx > 0f) 90f else -90f, w.colorArgb, false, mario.primaryElement)
                }
            }
        }
        if (deadWaves.isNotEmpty()) swordWaves.removeAll { it.id in deadWaves }
    }

    private fun updateBossProjectiles(dt: Float) {
        val bpSnapshot = bossProjectiles.toList()
        val deadBp = mutableSetOf<Int>()
        for (p in bpSnapshot) {
            p.animTimer += dt
            p.vy += p.gravity * dt
            p.x += p.vx * dt
            p.y += p.vy * dt
            if (p.y > WORLD_HEIGHT_PX + 16f || p.x < cameraX - 32f || p.x > cameraX + viewportWidthPx + 64f) {
                deadBp += p.id
                continue
            }
            if (aabbOverlap(mario.x + 1f, mario.y + 1f, mario.width - 2f, mario.height - 2f, p.x, p.y, p.damageWidth, p.damageHeight)) {
                deadBp += p.id
                if (deadBp.isNotEmpty()) bossProjectiles.removeAll { it.id in deadBp }
                damageMario()
                if (phase != GamePhase.PLAYING) return
            }
        }
        if (deadBp.isNotEmpty()) bossProjectiles.removeAll { it.id in deadBp }
    }

    internal fun spawnImpactSparks(x: Float, y: Float, colorArgb: Long) {
        for (i in 0..4) {
            sparks += SparkParticle(
                x, y, (Random.nextFloat() - 0.5f) * 140f, (Random.nextFloat() - 0.5f) * 140f,
                colorArgb, 2.2f, 0.18f, 0.18f
            )
        }
    }

    private fun updateFireballs(dt: Float) {
        val fbSnapshot = fireballs.toList()
        val deadFb = mutableSetOf<FireballEntity>()
        for (fb in fbSnapshot) {
            fb.animTimer += dt
            if (fb.explodingTimer > 0f) {
                fb.explodingTimer -= dt
                if (fb.explodingTimer <= 0f) deadFb += fb
                continue
            }
            if (!fb.alive || fb.x < cameraX - 16f || fb.x > cameraX + viewportWidthPx + 32f || fb.y > WORLD_HEIGHT_PX + 16f) {
                deadFb += fb
                continue
            }

            fb.vy = (fb.vy + 900f * dt).coerceAtMost(280f)
            fb.x += fb.vx * dt
            val tx = ((fb.x + 4f) / TILE_SIZE).toInt()
            val tyMid = ((fb.y + 4f) / TILE_SIZE).toInt()
            if (isSolidTileAt(tx, tyMid)) {
                fb.explodingTimer = 0.12f
                audio.playSfx(SfxType.BUMP)
                continue
            }

            fb.y += fb.vy * dt
            val tyFoot = ((fb.y + 8f) / TILE_SIZE).toInt()
            if (fb.vy > 0f && isSolidTileAt(tx, tyFoot)) {
                fb.y = tyFoot * TILE_SIZE - 8f
                fb.vy = -165f
            }

            for (e in activeArea.enemies.toList()) {
                if (e.dead || !e.active || e.state == EnemyState.FLIPPED_DYING || e.state == EnemyState.SQUISHED) continue
                if (e.type == EnemyType.PODOBOO) continue
                if (aabbOverlap(fb.x, fb.y, 8f, 8f, e.x, e.y, e.width, e.height)) {
                    fb.explodingTimer = 0.12f
                    if (e.type.isBoss()) {
                        damageBoss(e, 1, BossHitSource.MAGIC)
                    } else if (fb.isIceBall) {
                        e.state = EnemyState.FROZEN
                        e.frozenTimer = 4.0f
                        e.vx = 0f
                    } else if (fb.isPoisonOrb) {
                        e.poisonTimer = 3.5f
                        applyEnemyDamage(e, 2, if (fb.vx > 0f) 55f else -55f, 0xFF22C55EL, false, null)
                    } else if (e.type == EnemyType.BUZZY_BEETLE) {
                        audio.playSfx(SfxType.BUMP)
                    } else {
                        defeatNormalEnemyWithHit(e, if (fb.vx > 0f) 55f else -55f, 0xFFFB923CL, false)
                    }
                    break
                }
            }
        }
        if (deadFb.isNotEmpty()) fireballs.removeAll(deadFb)
    }

    private fun updateEnemies(dt: Float) {
        val enemySnapshot = activeArea.enemies.toList()
        for (e in enemySnapshot) {
            if (e.dead) continue
            if (e.bossHurtCooldown > 0f) e.bossHurtCooldown = (e.bossHurtCooldown - dt).coerceAtLeast(0f)
            if (e.spawnShieldTimer > 0f) e.spawnShieldTimer = (e.spawnShieldTimer - dt).coerceAtLeast(0f)
            if (!e.active) {
                if (e.x <= cameraX + viewportWidthPx + 48f) {
                    e.active = true
                    if (e.type.isBoss()) {
                        e.spawnShieldTimer = 1.15f
                        e.telegraphTimer = 0.85f
                        e.telegraphLabel = "سپر ورود!"
                    }
                } else continue
            }
            e.animTimer += dt

            when (e.state) {
                EnemyState.SQUISHED -> {
                    e.stateTimer -= dt
                    if (e.stateTimer <= 0f) e.dead = true
                    continue
                }
                EnemyState.FLIPPED_DYING -> {
                    e.vy += 760f * dt
                    e.x += e.vx * dt
                    e.y += e.vy * dt
                    if (e.y > WORLD_HEIGHT_PX + 32f) e.dead = true
                    continue
                }
                EnemyState.FROZEN -> {
                    e.frozenTimer -= dt
                    if (e.frozenTimer <= 0f) {
                        e.state = EnemyState.WALKING
                        e.vx = if (e.facingRight) 36f else -36f
                    } else if (aabbOverlap(mario.x + 1f, mario.y + 1f, mario.width - 2f, mario.height - 2f, e.x + 1f, e.y + 1f, e.width - 2f, e.height - 2f)) {
                        defeatNormalEnemyWithHit(e, if (mario.x < e.x) 95f else -95f, 0xFF38BDF8L, false)
                    }
                    continue
                }
                else -> {}
            }

            EnemyAISystem.updateEnemyBehavior(this, e, dt)

            if (e.y > WORLD_HEIGHT_PX + 24f) {
                e.dead = true
                continue
            }

            if (e.state == EnemyState.SHELL_MOVING) {
                for (other in enemySnapshot) {
                    if (other.id == e.id || other.dead || !other.active) continue
                    if (other.state == EnemyState.FLIPPED_DYING || other.state == EnemyState.SQUISHED) continue
                    if (other.type == EnemyType.PODOBOO || other.type.isBoss()) continue
                    if (aabbOverlap(e.x, e.y, e.width, e.height, other.x, other.y, other.width, other.height)) {
                        other.state = EnemyState.FLIPPED_DYING
                        other.vy = -150f
                        other.vx = if (e.vx > 0f) 55f else -55f
                        stageEnemiesDefeated++
                        e.shellCombo++
                        awardComboScore(e.shellCombo, other.x, other.y)
                        audio.playSfx(SfxType.KICK)
                    }
                }
            }

            if (e.stateTimer > 0f && e.state == EnemyState.SHELL_MOVING) {
                e.stateTimer = (e.stateTimer - dt).coerceAtLeast(0f)
            }
            if (aabbOverlap(mario.x + 1f, mario.y + 1f, mario.width - 2f, mario.height - 2f, e.x + 1f, e.y + 1f, e.width - 2f, e.height - 2f)) {
                handleMarioEnemyContact(e)
                if (phase != GamePhase.PLAYING) break
            }
        }
        activeArea.enemies.removeAll { it.dead }
    }

    internal fun updateClassicEnemyOrBoss(e: EnemyEntity, dt: Float) {
        when (e.type) {
            EnemyType.PIRANHA_PLANT -> updatePiranha(e)
            EnemyType.PODOBOO -> updatePodoboo(e, dt)
            EnemyType.BOMB_OMB -> updateBombOmb(e, dt)
            EnemyType.HAMMER_BRO -> updateHammerBro(e, dt)
            EnemyType.GOOMBA_KNIGHT -> updateMushroomBoss(e, dt)
            EnemyType.MEGA_BEETLE -> updateTurtleBoss(e, dt)
            EnemyType.SKY_CAPTAIN -> updateFlyingTurtleBoss(e, dt)
            EnemyType.MAGIKOOPA -> updateMagikoopaMiniBoss(e, dt)
            EnemyType.BOWSER -> updateBowser(e, dt)
            EnemyType.MUSHROOM_BOSS -> updateMushroomBoss(e, dt)
            EnemyType.TURTLE_BOSS -> updateTurtleBoss(e, dt)
            EnemyType.FLYING_TURTLE_BOSS -> updateFlyingTurtleBoss(e, dt)
            EnemyType.DRAGON_BOSS -> updateDragonBoss(e, dt)
            EnemyType.TOXIC_CHOMPER -> updateToxicChomper(e, dt)
            EnemyType.SNOWMAN_ROLLER -> updateSnowmanRoller(e, dt)
            EnemyType.VOLT_SPHERE -> updateVoltSphere(e, dt)
            EnemyType.CANDY_BOMBER -> updateCandyBomber(e, dt)
            EnemyType.MAGMA_SLIME -> updateMagmaSlime(e, dt)
            EnemyType.SAND_SCORPION -> updateSandScorpion(e, dt)
            EnemyType.BONE_NECROMANCER -> updateBoneNecromancer(e, dt)
            EnemyType.CRYSTAL_PRISM -> updateCrystalPrism(e, dt)
            else -> updateWalkingOrShellEnemy(e, dt)
        }
    }

    private fun updateToxicChomper(e: EnemyEntity, dt: Float) {
        val distX = abs(mario.x - e.x)
        val ambush = distX <= 62f && mario.invisibilityTimer <= 0f
        e.bossCharging = ambush
        val targetY = if (ambush) (e.baseY - 11f) else (e.baseY + 5f)
        e.y += (targetY - e.y) * (dt * if (ambush) 10f else 4f).coerceAtMost(1f)
        if (ambush && e.telegraphTimer <= 0f) {
            e.telegraphTimer = 0.45f
            e.telegraphLabel = "!"
        }
        e.facingRight = mario.x >= e.x
    }

    private fun updateSnowmanRoller(e: EnemyEntity, dt: Float) {
        val dist = abs(mario.x - e.x)
        if (dist < 140f && mario.invisibilityTimer <= 0f) {
            val dir = if (mario.x >= e.x) 1f else -1f
            e.vx = dir * 40f * difficulty.enemySpeedMult
        }
        updateWalkingOrShellEnemy(e, dt)
        if (dist > 170f || mario.invisibilityTimer > 0f) return
        e.fireTimer -= dt
        if (e.fireTimer <= 0f) {
            e.fireTimer = 2.4f / difficulty.enemySpeedMult
            val dir = if (mario.x >= e.x) 1f else -1f
            bossProjectiles += BossProjectileEntity(
                allocId(), BossProjectileKind.ROCK,
                e.x + e.width * 0.5f, e.y + 4f,
                dir * 105f, -155f, gravity = 330f, damageWidth = 8f, damageHeight = 8f
            )
            audio.playSfx(SfxType.BUMP)
        }
    }

    private fun updateVoltSphere(e: EnemyEntity, dt: Float) {
        e.bossPhaseTimer -= dt
        if (e.bossPhaseTimer <= 0f) {
            e.bossCharging = !e.bossCharging // true = active electric shield!
            e.bossPhaseTimer = if (e.bossCharging) 2.2f else 1.8f
            if (e.bossCharging) {
                e.telegraphTimer = 0.35f
                e.telegraphLabel = "!"
            }
        }
        e.x += e.vx * difficulty.enemySpeedMult * dt
        val leftBound = if (e.minX > 0f) e.minX else 16f
        val rightBound = if (e.maxX > e.minX) e.maxX else activeArea.widthTiles * TILE_SIZE - 24f
        if (e.x < leftBound) { e.x = leftBound; e.vx = abs(e.vx).coerceAtLeast(28f) }
        if (e.x > rightBound) { e.x = rightBound; e.vx = -abs(e.vx).coerceAtLeast(28f) }
        e.y = (e.baseY + sin(e.animTimer * 3.8f) * 14f).coerceIn(28f, 180f)
        e.facingRight = e.vx >= 0f
    }

    private fun updateCandyBomber(e: EnemyEntity, dt: Float) {
        val dist = abs(mario.x - e.x)
        e.jumpTimer -= dt
        if (e.jumpTimer <= 0f && e.vy == 0f) {
            e.vy = -175f
            e.jumpTimer = 1.6f
        }
        updateWalkingOrShellEnemy(e, dt)
        if (dist > 165f || mario.invisibilityTimer > 0f) return
        e.fireTimer -= dt
        if (e.fireTimer <= 0f) {
            e.fireTimer = 2.5f / difficulty.enemySpeedMult
            bossProjectiles += BossProjectileEntity(
                allocId(), BossProjectileKind.BOMB_DROP,
                e.x + e.width * 0.5f, e.y + 4f,
                if (mario.x >= e.x) 48f else -48f, -135f, gravity = 320f,
                damageWidth = 9f, damageHeight = 9f
            )
            audio.playSfx(SfxType.BUMP)
        }
    }

    private fun updateMagmaSlime(e: EnemyEntity, dt: Float) {
        e.jumpTimer -= dt
        if (e.jumpTimer <= 0f && e.vy == 0f) {
            e.vy = -145f
            e.jumpTimer = 1.35f
            spawnImpactSparks(e.x + e.width * 0.5f, e.y + e.height, 0xFFF97316L)
        }
        updateWalkingOrShellEnemy(e, dt)
    }

    private fun updateSandScorpion(e: EnemyEntity, dt: Float) {
        e.bossPhaseTimer -= dt
        if (e.bossPhaseTimer <= 0f) {
            e.bossCharging = !e.bossCharging // true = burrowed under sand (invulnerable)
            e.bossPhaseTimer = if (e.bossCharging) 2.0f else 2.6f
            e.cloakAlpha = if (e.bossCharging) 0.25f else 1.0f
            if (!e.bossCharging) {
                e.telegraphTimer = 0.35f
                e.telegraphLabel = "!"
                val dir = if (mario.x >= e.x) 1f else -1f
                e.vx = dir * 68f * difficulty.enemySpeedMult
            }
        }
        if (e.bossCharging) {
            e.vx = (if (mario.x >= e.x) 1f else -1f) * 24f
        }
        updateWalkingOrShellEnemy(e, dt)
    }

    private fun updateBoneNecromancer(e: EnemyEntity, dt: Float) {
        val dist = abs(mario.x - e.x)
        if (dist < 72f && mario.invisibilityTimer <= 0f) {
            e.vx = (if (mario.x >= e.x) -1f else 1f) * 34f * difficulty.enemySpeedMult
        }
        updateWalkingOrShellEnemy(e, dt)
        if (dist > 175f || mario.invisibilityTimer > 0f) return
        e.summonCooldown -= dt
        if (e.summonCooldown <= 0f) {
            e.summonCooldown = 4.8f / difficulty.enemySpeedMult
            val nearby = activeArea.enemies.count { !it.dead && !it.type.isBoss() && abs(it.x - e.x) < 120f }
            if (nearby < 3) {
                e.telegraphTimer = 0.35f
                e.telegraphLabel = "احضار!"
                val sx = (e.x + if (mario.x >= e.x) 18f else -18f).coerceIn(16f, activeArea.widthTiles * TILE_SIZE - 24f)
                activeArea.enemies += EnemyEntity(
                    id = allocId(), type = EnemyType.GOOMBA,
                    x = sx, y = e.y, vx = (if (mario.x >= sx) 1f else -1f) * 48f, vy = -85f,
                    active = true, hp = 1, maxHp = 1
                )
                audio.playSfx(SfxType.CLONE_SUMMON)
            }
        }
    }

    private fun updateCrystalPrism(e: EnemyEntity, dt: Float) {
        e.bossPhaseTimer -= dt
        if (e.bossPhaseTimer <= 0f) {
            e.bossCharging = !e.bossCharging // true = closed reflective prism
            e.bossPhaseTimer = if (e.bossCharging) 2.2f else 2.0f
        }
        e.x += e.vx * difficulty.enemySpeedMult * dt
        val leftBound = if (e.minX > 0f) e.minX else 16f
        val rightBound = if (e.maxX > e.minX) e.maxX else activeArea.widthTiles * TILE_SIZE - 24f
        if (e.x < leftBound) { e.x = leftBound; e.vx = abs(e.vx).coerceAtLeast(22f) }
        if (e.x > rightBound) { e.x = rightBound; e.vx = -abs(e.vx).coerceAtLeast(22f) }
        e.y = (e.baseY + sin(e.animTimer * 2.5f) * 10f).coerceIn(30f, 178f)
        e.facingRight = e.vx >= 0f
    }

    private fun updateBombOmb(e: EnemyEntity, dt: Float) {
        updateWalkingOrShellEnemy(e, dt)
        if (!e.fuseTriggered && abs(e.x - mario.x) <= 28f && abs(e.y - mario.y) <= 24f) {
            e.fuseTriggered = true
            e.telegraphTimer = 0.5f
            e.telegraphLabel = "!"
        }
        if (e.fuseTriggered) {
            e.fuseTimer -= dt
            if (e.fuseTimer <= 0f) {
                e.dead = true
                triggerExplosion(e.x + e.width * 0.5f, e.y + e.height * 0.5f, radius = 44f, baseDamage = 4)
            }
        }
    }

    private fun updateHammerBro(e: EnemyEntity, dt: Float) {
        val diffScale = difficulty.enemySpeedMult
        e.facingRight = mario.x >= e.x
        e.x += e.vx * dt
        if (e.x < e.minX) { e.x = e.minX; e.vx = 28f * diffScale }
        else if (e.x > e.maxX) { e.x = e.maxX; e.vx = -28f * diffScale }
        e.jumpTimer -= dt
        if (e.jumpTimer <= 0f && e.vy == 0f) { e.vy = -170f; e.jumpTimer = 2.6f }
        e.vy = (e.vy + 650f * dt).coerceAtMost(280f)
        e.y += e.vy * dt
        val footT = ((e.y + e.height) / TILE_SIZE).toInt()
        val midT = ((e.x + e.width * 0.5f) / TILE_SIZE).toInt()
        if (e.vy >= 0f && isSolidTileAt(midT, footT)) { e.y = footT * TILE_SIZE - e.height; e.vy = 0f }

        e.fireTimer -= dt
        if (e.fireTimer <= 0f && abs(mario.x - e.x) < 170f) {
            e.fireTimer = 1.9f / diffScale
            e.telegraphTimer = 0.25f
            e.telegraphLabel = "!"
            bossProjectiles += BossProjectileEntity(
                allocId(), BossProjectileKind.HAMMER, e.x + 4f, e.y - 2f,
                if (e.facingRight) 75f else -75f, -185f, gravity = 380f, damageWidth = 8f, damageHeight = 8f
            )
            audio.playSfx(SfxType.BUMP)
        }
    }

    private fun updateMagikoopaMiniBoss(e: EnemyEntity, dt: Float) {
        val diffScale = difficulty.enemySpeedMult
        e.facingRight = mario.x >= e.x
        e.x += e.vx * dt
        if (e.x < e.minX) { e.x = e.minX; e.vx = 42f * diffScale }
        else if (e.x > e.maxX) { e.x = e.maxX; e.vx = -42f * diffScale }

        e.bossAttackTimer -= dt
        if (e.bossAttackTimer <= 0f) {
            e.bossAttackTimer = if (e.phase2Entered) 1.25f else 1.85f
            e.telegraphTimer = 0.35f
            e.telegraphLabel = "!"
            val dx = mario.x - e.x
            val dy = mario.y - e.y
            val len = sqrt(dx * dx + dy * dy).coerceAtLeast(1f)
            bossProjectiles += BossProjectileEntity(
                allocId(), BossProjectileKind.DARK_ORB, e.x + e.width * 0.5f, e.y + 6f,
                (dx / len) * 120f * diffScale, (dy / len) * 120f * diffScale, damageWidth = 10f, damageHeight = 10f
            )
            audio.playSfx(SfxType.MAGIC_LIGHTNING)
        }
    }

    private fun updateMushroomBoss(e: EnemyEntity, dt: Float) {
        val diffScale = difficulty.enemySpeedMult * if (e.phase2Entered) 1.25f else 1f
        e.facingRight = mario.x > e.x
        e.x += e.vx * dt
        if (e.x < e.minX) { e.x = e.minX; e.vx = 48f * diffScale }
        else if (e.x > e.maxX) { e.x = e.maxX; e.vx = -48f * diffScale }
        e.jumpTimer -= dt
        if (e.jumpTimer <= 0f && e.vy == 0f) { e.vy = -195f; e.jumpTimer = 2.0f / diffScale }
        e.vy += 600f * dt
        e.y += e.vy * dt
        val groundY = 13f * TILE_SIZE - e.height
        if (e.y >= groundY) { e.y = groundY; e.vy = 0f }

        e.bossAttackTimer -= dt
        if (e.bossAttackTimer <= 0f) {
            e.bossAttackTimer = if (difficulty == DifficultyLevel.NIGHTMARE || e.phase2Entered) 1.05f else 1.55f
            e.telegraphTimer = 0.25f
            e.telegraphLabel = "!"
            val dx = (mario.x - e.x).coerceIn(-160f, 160f)
            bossProjectiles += BossProjectileEntity(
                allocId(), BossProjectileKind.ROCK, e.x + e.width * 0.4f, e.y + 4f,
                (dx * 1.1f).let { if (abs(it) < 40f) (if (e.facingRight) 65f else -65f) else it },
                -185f, gravity = 360f, damageWidth = 10f, damageHeight = 10f
            )
            if (difficulty == DifficultyLevel.NIGHTMARE || e.phase2Entered) {
                bossProjectiles += BossProjectileEntity(
                    allocId(), BossProjectileKind.ROCK, e.x + e.width * 0.4f, e.y + 4f,
                    if (e.facingRight) 125f else -125f, -230f, gravity = 360f, damageWidth = 10f, damageHeight = 10f
                )
            }
            audio.playSfx(SfxType.BUMP)
        }
    }

    private fun updateTurtleBoss(e: EnemyEntity, dt: Float) {
        val diffScale = difficulty.enemySpeedMult * if (e.phase2Entered) 1.25f else 1f
        e.bossPhaseTimer -= dt
        if (e.bossPhaseTimer <= 0f) {
            e.bossCharging = !e.bossCharging
            if (e.bossCharging) {
                val dir = if (mario.x >= e.x) 1f else -1f
                e.vx = dir * 165f * diffScale
                e.facingRight = dir > 0f
                e.bossPhaseTimer = 1.6f
                e.telegraphTimer = 0.35f
                e.telegraphLabel = "!"
                audio.playSfx(SfxType.DASH)
            } else {
                e.vx = 0f
                e.bossPhaseTimer = if (difficulty == DifficultyLevel.NIGHTMARE || e.phase2Entered) 0.45f else 0.75f
            }
        }
        if (e.bossCharging) {
            e.x += e.vx * dt
            if (e.x <= e.minX) {
                e.x = e.minX; e.vx = abs(e.vx); e.facingRight = true
                spawnImpactSparks(e.x, e.y + e.height * 0.5f, 0xFFFACC15L); audio.playSfx(SfxType.BUMP)
            } else if (e.x >= e.maxX) {
                e.x = e.maxX; e.vx = -abs(e.vx); e.facingRight = false
                spawnImpactSparks(e.x + e.width, e.y + e.height * 0.5f, 0xFFFACC15L); audio.playSfx(SfxType.BUMP)
            }
        } else {
            e.facingRight = mario.x >= e.x
        }
    }

    private fun updateFlyingTurtleBoss(e: EnemyEntity, dt: Float) {
        val diffScale = difficulty.enemySpeedMult * if (e.phase2Entered) 1.22f else 1f
        e.bossPhaseTimer -= dt
        if (e.bossPhaseTimer <= 0f) {
            e.bossGrounded = !e.bossGrounded
            if (e.bossGrounded) {
                e.bossPhaseTimer = if (difficulty == DifficultyLevel.NIGHTMARE) 2.5f else 3.4f
                e.vx = if (mario.x >= e.x) 42f * diffScale else -42f * diffScale
            } else {
                e.bossPhaseTimer = 4.2f
                e.vy = -120f
                e.vx = 56f * diffScale
            }
        }

        if (!e.bossGrounded) {
            val targetY = (4.5f + sin(e.animTimer * 2.5f) * 1.1f) * TILE_SIZE
            e.y += ((targetY - e.y) * 3.5f) * dt
            e.x += e.vx * dt
            if (e.x < e.minX) { e.x = e.minX; e.vx = abs(e.vx) } else if (e.x > e.maxX) { e.x = e.maxX; e.vx = -abs(e.vx) }
            e.facingRight = mario.x >= e.x

            e.bossAttackTimer -= dt
            if (e.bossAttackTimer <= 0f) {
                e.bossAttackTimer = if (difficulty == DifficultyLevel.NIGHTMARE || e.phase2Entered) 0.72f else 1.15f
                e.telegraphTimer = 0.25f
                e.telegraphLabel = "!"
                val dx = mario.x - e.x
                val dy = (mario.y - e.y).coerceAtLeast(30f)
                val len = sqrt(dx * dx + dy * dy).coerceAtLeast(1f)
                val speed = if (difficulty == DifficultyLevel.NIGHTMARE) 175f else 145f
                bossProjectiles += BossProjectileEntity(
                    allocId(), BossProjectileKind.SPEAR, e.x + e.width * 0.5f, e.y + e.height * 0.7f,
                    (dx / len) * speed, (dy / len) * speed, gravity = 0f, damageWidth = 12f, damageHeight = 6f
                )
                audio.playSfx(SfxType.FIREBALL)
            }
        } else {
            val groundY = 13f * TILE_SIZE - e.height
            if (e.y < groundY) e.y = (e.y + 160f * dt).coerceAtMost(groundY)
            e.x += e.vx * dt
            if (e.x < e.minX) { e.x = e.minX; e.vx = abs(e.vx) } else if (e.x > e.maxX) { e.x = e.maxX; e.vx = -abs(e.vx) }
            e.facingRight = e.vx >= 0f
        }
    }

    private fun updateDragonBoss(e: EnemyEntity, dt: Float) {
        val diffScale = difficulty.enemySpeedMult
        val rageMult = 1f + e.bossRageLevel * 0.22f
        e.facingRight = mario.x > e.x

        val speedSign = if (e.vx >= 0f) 1f else -1f
        e.vx = speedSign * 34f * rageMult * diffScale
        e.x += e.vx * dt
        if (e.x < e.minX) { e.x = e.minX; e.vx = abs(e.vx) } else if (e.x > e.maxX) { e.x = e.maxX; e.vx = -abs(e.vx) }

        e.jumpTimer -= dt
        if (e.jumpTimer <= 0f && e.vy == 0f) {
            e.vy = -180f - e.bossRageLevel * 12f
            e.jumpTimer = (2.1f / rageMult).coerceAtLeast(0.85f)
        }
        e.vy += 580f * dt
        e.y += e.vy * dt
        val groundY = 9f * TILE_SIZE - e.height
        if (e.y >= groundY) { e.y = groundY; e.vy = 0f }

        e.fireTimer -= dt
        if (e.fireTimer <= 0f && abs(mario.x - e.x) < 250f) {
            e.fireTimer = (1.85f / (rageMult * diffScale)).coerceAtLeast(0.55f)
            e.telegraphTimer = 0.28f
            e.telegraphLabel = "!"
            val baseVx = if (e.facingRight) (105f + e.bossRageLevel * 18f) else -(105f + e.bossRageLevel * 18f)
            val offsets = when {
                e.bossRageLevel >= 3 -> listOf(-32f, 0f, 32f)
                e.bossRageLevel >= 1 -> listOf(-18f, 18f)
                else -> listOf(0f)
            }
            for (vyOff in offsets) {
                bossProjectiles += BossProjectileEntity(
                    allocId(), BossProjectileKind.DRAGON_FIRE,
                    if (e.facingRight) e.x + e.width else e.x - 14f, e.y + 10f,
                    baseVx, vyOff + ((mario.y - e.y) * 0.35f).coerceIn(-35f, 35f),
                    gravity = 0f, damageWidth = 14f, damageHeight = 10f
                )
            }
            audio.playSfx(SfxType.FIREBALL)
        }
    }

    private fun updatePiranha(e: EnemyEntity) {
        val nearPipe = abs((mario.x + mario.width * 0.5f) - (e.x + e.width * 0.5f)) < 22f
        val cycle = e.animTimer % 3.2f
        val targetOffset = when {
            cycle < 0.9f -> 1f - (cycle / 0.9f)
            cycle < 1.7f -> 0f
            cycle < 2.5f -> (cycle - 1.7f) / 0.8f
            else -> 1f
        }
        if (cycle > 2.4f && nearPipe) e.animTimer = 2.55f
        e.y = e.baseY - 20f + targetOffset * 22f
    }

    private fun updatePodoboo(e: EnemyEntity, dt: Float) {
        e.vy += 450f * dt
        e.y += e.vy * dt
        if (e.y > e.baseY + 16f) {
            e.y = e.baseY + 16f
            e.vy = if (difficulty == DifficultyLevel.NIGHTMARE) -300f else -275f
        }
    }

    private fun updateBowser(e: EnemyEntity, dt: Float) {
        e.facingRight = mario.x > e.x
        e.x += e.vx * dt
        if (e.x < e.minX) { e.x = e.minX; e.vx = abs(e.vx) } else if (e.x > e.maxX) { e.x = e.maxX; e.vx = -abs(e.vx) }

        e.jumpTimer -= dt
        if (e.jumpTimer <= 0f && e.vy == 0f) { e.vy = -175f; e.jumpTimer = 2.2f }
        e.vy += 580f * dt
        e.y += e.vy * dt
        val groundY = 9f * TILE_SIZE - e.height
        if (e.y >= groundY) { e.y = groundY; e.vy = 0f }

        e.fireTimer -= dt
        if (e.fireTimer <= 0f && abs(mario.x - e.x) < 220f) {
            e.fireTimer = 2.3f
            bowserFires += BowserFireEntity(
                allocId(), e.x - 10f, e.y + 6f, mario.y.coerceIn(5f * TILE_SIZE, 8.2f * TILE_SIZE),
                vx = if (e.facingRight) 95f else -95f
            )
            audio.playSfx(SfxType.FIREBALL)
        }
    }

    private fun EnemyType.usesClassicSimpleAi(): Boolean = when (this) {
        EnemyType.GOOMBA,
        EnemyType.GREEN_KOOPA,
        EnemyType.RED_KOOPA,
        EnemyType.BUZZY_BEETLE,
        EnemyType.PARATROOPA,
        EnemyType.PIRANHA_PLANT,
        EnemyType.PODOBOO,
        EnemyType.BOMB_OMB,
        EnemyType.HAMMER_BRO -> true
        else -> false
    }

    internal fun updateWalkingOrShellEnemy(e: EnemyEntity, dt: Float) {
        val gravity = if (e.type == EnemyType.PARATROOPA) 520f else 760f
        val isClassicSimple = e.type.usesClassicSimpleAi()
        e.vy = (e.vy + gravity * dt).coerceAtMost(290f)
        if (e.jumpTimer > 0f) e.jumpTimer = (e.jumpTimer - dt).coerceAtLeast(0f)

        // Advanced defensive AI ONLY for new modern enemies (classic enemies keep original patrol behavior)
        if (!isClassicSimple && e.state == EnemyState.WALKING && abs(e.vx) > 5f && e.vy == 0f && e.type != EnemyType.SPIKE_TANK) {
            val threatBullet = bullets.firstOrNull { b ->
                val dx = (e.x + e.width * 0.5f) - b.x
                val approaching = (b.vx > 0f && dx in 18f..62f) || (b.vx < 0f && dx in -62f..-18f)
                approaching && abs(b.y - (e.y + e.height * 0.5f)) < 16f
            }
            if (threatBullet != null) {
                if (e.type == EnemyType.SHIELD_KNIGHT || e.type == EnemyType.ARMORED_KOOPA) {
                    // Turn shield toward incoming bullet!
                    e.facingRight = threatBullet.x >= e.x
                } else if (e.jumpTimer <= 0f) {
                    e.vy = -170f
                    e.jumpTimer = 1.65f
                    e.telegraphTimer = 0.2f
                    e.telegraphLabel = "!"
                }
            }
        }

        e.x += e.vx * dt
        val leftT = (e.x / TILE_SIZE).toInt()
        val rightT = ((e.x + e.width) / TILE_SIZE).toInt()
        val topT = ((e.y + 2f) / TILE_SIZE).toInt()
        val bottomT = ((e.y + e.height - 2f) / TILE_SIZE).toInt()

        var hitWall = false
        for (ty in topT..bottomT) {
            if (e.vx > 0f && isSolidTileAt(rightT, ty)) {
                // Only new/advanced enemies hop over low 1-tile obstacles; classic enemies turn around simply
                if (!isClassicSimple && e.state == EnemyState.WALKING && e.vy == 0f && e.jumpTimer <= 0f &&
                    !isSolidTileAt(rightT, ty - 1) && !isSolidTileAt(rightT, ty - 2)
                ) {
                    e.x = rightT * TILE_SIZE - e.width - 0.5f
                    e.vy = -195f
                    e.jumpTimer = 1.2f
                } else {
                    e.x = rightT * TILE_SIZE - e.width - 0.5f
                    e.vx = -abs(e.vx)
                    hitWall = true
                }
                break
            } else if (e.vx < 0f && isSolidTileAt(leftT, ty)) {
                if (!isClassicSimple && e.state == EnemyState.WALKING && e.vy == 0f && e.jumpTimer <= 0f &&
                    !isSolidTileAt(leftT, ty - 1) && !isSolidTileAt(leftT, ty - 2)
                ) {
                    e.x = (leftT + 1) * TILE_SIZE + 0.5f
                    e.vy = -195f
                    e.jumpTimer = 1.2f
                } else {
                    e.x = (leftT + 1) * TILE_SIZE + 0.5f
                    e.vx = abs(e.vx)
                    hitWall = true
                }
                break
            }
        }
        if (hitWall && e.state == EnemyState.SHELL_MOVING) audio.playSfx(SfxType.BUMP)
        e.facingRight = e.vx > 0f

        e.y += e.vy * dt
        val footT = ((e.y + e.height) / TILE_SIZE).toInt()
        val bodyLT = ((e.x + 2f) / TILE_SIZE).toInt()
        val bodyRT = ((e.x + e.width - 2f) / TILE_SIZE).toInt()
        if (e.vy >= 0f && (isSolidTileAt(bodyLT, footT) || isSolidTileAt(bodyRT, footT))) {
            e.y = footT * TILE_SIZE - e.height
            e.vy = if (e.type == EnemyType.PARATROOPA && e.state == EnemyState.WALKING) -200f else 0f

            // Classic Red Koopa and new advanced enemies turn safely at ledges; classic Goomba/Green Koopa walk like original SMB
            val shouldTurnAtLedge = !isClassicSimple || e.type == EnemyType.RED_KOOPA
            if (shouldTurnAtLedge && e.state == EnemyState.WALKING && e.type != EnemyType.PARATROOPA && abs(e.vx) > 2f) {
                val aheadX = if (e.vx > 0f) ((e.x + e.width + 3f) / TILE_SIZE).toInt() else ((e.x - 3f) / TILE_SIZE).toInt()
                val hasFloorAhead = isSolidTileAt(aheadX, footT) || isSolidTileAt(aheadX, footT + 1)
                if (!hasFloorAhead) {
                    e.vx = -e.vx
                    e.facingRight = e.vx > 0f
                }
            }
        }
    }

    private fun handleMarioEnemyContact(e: EnemyEntity) {
        if (mario.giantTimer > 0f) {
            if (e.type.isBoss()) {
                mario.vy = -180f
                damageBoss(e, 2, BossHitSource.STOMP)
            } else if (e.type != EnemyType.PODOBOO) {
                defeatNormalEnemyWithHit(e, if (mario.x < e.x) 95f else -95f, 0xFFFACC15L, true)
            }
            return
        }

        if (e.type.isBoss()) {
            val canStompBoss = mario.vy > 0f && (mario.y + mario.height) - e.y <= 14f
            if (canStompBoss) {
                mario.y = e.y - mario.height - 2f
                mario.vy = -245f
                mario.doubleJumpUsed = false
                if (e.type == EnemyType.MUSHROOM_BOSS || e.type == EnemyType.GOOMBA_KNIGHT) {
                    damageBoss(e, 1, BossHitSource.STOMP)
                } else {
                    damageBoss(e, 0, BossHitSource.STOMP)
                }
                return
            }
            damageMario()
            return
        }

        if (mario.starTimer > 0f || mario.dashTimer > 0f) {
            if (e.type != EnemyType.PODOBOO) {
                defeatNormalEnemyWithHit(e, if (mario.x < e.x) 60f else -60f, 0xFF06B6D4L, false)
            }
            return
        }

        val canStomp = e.type != EnemyType.PIRANHA_PLANT &&
            e.type != EnemyType.PODOBOO &&
            mario.vy > 0f &&
            (mario.y + mario.height) - e.y <= 11f

        if (canStomp) {
            if (e.type == EnemyType.SPIKE_TANK && mario.starTimer <= 0f && mario.giantTimer <= 0f) {
                mario.vy = -190f
                addPopup("تیغ ضدپرش!", e.x, e.y - 12f, 0xFFEF4444L)
                damageMario()
                return
            }
            mario.y = e.y - mario.height
            mario.vy = if (selectedCharacter == PlayableCharacter.YOSHI || mario.ridingYoshi) -255f else -215f
            mario.doubleJumpUsed = false
            mario.groundPounding = false
            mario.stompCombo++
            when (e.type) {
                EnemyType.GOOMBA, EnemyType.POISON_SHROOM, EnemyType.FAST_RUNNER -> {
                    e.state = EnemyState.SQUISHED
                    e.stateTimer = 0.45f
                    stageEnemiesDefeated++
                    advanceQuest("slay", 1)
                    registerComboAndOverdrive(10f)
                    awardComboScore(mario.stompCombo, e.x, e.y)
                    audio.playSfx(SfxType.STOMP)
                }
                EnemyType.BOMB_OMB -> {
                    e.fuseTriggered = true
                    e.fuseTimer = 0.6f
                    addPopup("بمب روشن شد!", e.x, e.y - 10f, 0xFFFACC15L)
                    audio.playSfx(SfxType.STOMP)
                }
                EnemyType.PARATROOPA -> {
                    val newKoopa = e.copy(type = EnemyType.GREEN_KOOPA, vy = 0f)
                    val idx = activeArea.enemies.indexOfFirst { it.id == e.id }
                    if (idx >= 0) activeArea.enemies[idx] = newKoopa
                    registerComboAndOverdrive(8f)
                    awardComboScore(mario.stompCombo, e.x, e.y)
                    audio.playSfx(SfxType.STOMP)
                }
                EnemyType.GREEN_KOOPA, EnemyType.RED_KOOPA, EnemyType.BUZZY_BEETLE, EnemyType.ARMORED_KOOPA -> {
                    if (e.state == EnemyState.WALKING || e.state == EnemyState.SHELL_MOVING) {
                        e.state = EnemyState.SHELL_IDLE
                        e.vx = 0f
                        e.height = 14f
                        e.y += 6f
                        registerComboAndOverdrive(8f)
                        awardComboScore(mario.stompCombo, e.x, e.y)
                        audio.playSfx(SfxType.STOMP)
                    } else if (e.state == EnemyState.SHELL_IDLE) {
                        kickShell(e)
                    }
                }
                EnemyType.MIRROR_PHANTOM -> {
                    if (e.cloakAlpha >= 0.9f) {
                        addPopup("آینه فعال است!", e.x, e.y - 10f, 0xFFC084FCL)
                        audio.playSfx(SfxType.RICOCHET)
                    } else {
                        applyEnemyDamage(e, 3, if (mario.x < e.x) 80f else -80f, 0xFFC084FCL, false, null, ignoreArmor = true)
                    }
                }
                EnemyType.CORE_SENTINEL -> {
                    if (!e.bossCharging) {
                        addPopup("زره بسته!", e.x, e.y - 10f, 0xFF94A3B8L)
                        audio.playSfx(SfxType.RICOCHET)
                    } else {
                        applyEnemyDamage(e, 3, if (mario.x < e.x) 80f else -80f, 0xFFEF4444L, true, null, ignoreArmor = true)
                    }
                }
                EnemyType.TOXIC_CHOMPER -> {
                    if (mario.starTimer <= 0f && mario.giantTimer <= 0f) {
                        addPopup("گل سمی خوردت! با آتش بزن!", e.x, e.y - 14f, 0xFF84CC16L)
                        damageMario()
                    } else {
                        applyEnemyDamage(e, 4, if (mario.x < e.x) 80f else -80f, 0xFF84CC16L, true, ElementType.FIRE, ignoreArmor = true)
                    }
                }
                EnemyType.MAGMA_SLIME -> {
                    if (mario.starTimer <= 0f && mario.giantTimer <= 0f) {
                        addPopup("داغ و سوزان! با یخ بزن!", e.x, e.y - 14f, 0xFFF97316L)
                        damageMario()
                    } else {
                        applyEnemyDamage(e, 4, if (mario.x < e.x) 80f else -80f, 0xFFF97316L, true, ElementType.WATER, ignoreArmor = true)
                    }
                }
                EnemyType.VOLT_SPHERE -> {
                    if (e.bossCharging && mario.starTimer <= 0f && mario.giantTimer <= 0f) {
                        addPopup("شوک برقی!", e.x, e.y - 14f, 0xFFFACC15L)
                        damageMario()
                    } else {
                        applyEnemyDamage(e, 3, if (mario.x < e.x) 80f else -80f, 0xFFFACC15L, true, ElementType.EARTH, ignoreArmor = true)
                    }
                }
                EnemyType.SAND_SCORPION -> {
                    if (e.bossCharging) {
                        addPopup("زیر شن پنهان است!", e.x, e.y - 12f, 0xFFD97706L)
                        audio.playSfx(SfxType.BUMP)
                    } else if (mario.starTimer <= 0f && mario.giantTimer <= 0f) {
                        addPopup("نیش عقرب!", e.x, e.y - 14f, 0xFFD97706L)
                        damageMario()
                    } else {
                        applyEnemyDamage(e, 3, if (mario.x < e.x) 80f else -80f, 0xFFD97706L, true, ElementType.WATER, ignoreArmor = true)
                    }
                }
                EnemyType.CRYSTAL_PRISM -> {
                    if (e.bossCharging) {
                        addPopup("منشور بسته است!", e.x, e.y - 12f, 0xFF22D3EEL)
                        audio.playSfx(SfxType.RICOCHET)
                    } else {
                        applyEnemyDamage(e, 3, if (mario.x < e.x) 80f else -80f, 0xFF22D3EEL, true, ElementType.EARTH, ignoreArmor = true)
                    }
                }
                EnemyType.SNOWMAN_ROLLER -> {
                    val dmg = if (mario.form == MarioForm.FIRE) 3 else 1
                    if (dmg == 1) addPopup("با آتش ذوب کنید!", e.x, e.y - 12f, 0xFF7DD3FCL)
                    applyEnemyDamage(e, dmg, if (mario.x < e.x) 70f else -70f, 0xFF7DD3FCL, dmg > 1, if (dmg > 1) ElementType.FIRE else null)
                }
                EnemyType.CANDY_BOMBER -> {
                    if (e.armorHits > 0) {
                        e.armorHits = 0
                        addPopup("سپر شکری شکست!", e.x, e.y - 12f, 0xFFF472B6L)
                        audio.playSfx(SfxType.SHIELD_BLOCK)
                    } else {
                        applyEnemyDamage(e, 3, if (mario.x < e.x) 75f else -75f, 0xFFF472B6L, false, null)
                    }
                }
                EnemyType.BONE_NECROMANCER -> {
                    if (e.armorHits > 0) {
                        e.armorHits = (e.armorHits - 1).coerceAtLeast(0)
                        addPopup("سپر استخوانی ${e.armorHits}", e.x, e.y - 12f, 0xFFCBD5E1L)
                        audio.playSfx(SfxType.SHIELD_BLOCK)
                    } else {
                        applyEnemyDamage(e, 3, if (mario.x < e.x) 75f else -75f, 0xFFCBD5E1L, false, null)
                    }
                }
                else -> {
                    applyEnemyDamage(e, 2, if (mario.x < e.x) 60f else -60f, 0xFF4ADE80L, false, null)
                }
            }
            return
        }

        if (e.state == EnemyState.SHELL_IDLE) {
            if (mario.carryingShellType == null && prevDownHeld) {
                mario.carryingShellType = e.type
                e.dead = true
                addPopup("لاک برداشته شد!", e.x, e.y - 12f, 0xFF4ADE80L)
                audio.playSfx(SfxType.KICK)
            } else {
                kickShell(e)
            }
            return
        }

        if (e.state == EnemyState.SHELL_MOVING && e.stateTimer > 0f) return
        if (mario.invisibilityTimer > 0f) return
        damageMario()
    }

    private fun kickShell(e: EnemyEntity) {
        val dir = if ((mario.x + mario.width * 0.5f) <= (e.x + e.width * 0.5f)) 1f else -1f
        e.state = EnemyState.SHELL_MOVING
        e.vx = dir * 215f
        e.stateTimer = 0.16f
        e.shellCombo = 0
        addScore(400, e.x, e.y)
        audio.playSfx(SfxType.KICK)
    }

    private fun updateFireBars(dt: Float) {
        for (bar in activeArea.fireBars) {
            // Theme-unique rotation behavior per world!
            val stepSpeed = when (bar.kind) {
                RotatingHazardKind.ELECTRIC_ROTOR -> {
                    bar.reverseTimer += dt
                    if (bar.reverseTimer >= 2.2f) {
                        bar.reverseTimer = 0f
                        bar.dirSign = -bar.dirSign
                    }
                    bar.angularSpeed * bar.dirSign
                }
                RotatingHazardKind.GEAR_BLADE -> {
                    bar.reverseTimer += dt
                    val tickPhase = bar.reverseTimer % 1.4f
                    if (tickPhase < 0.35f) bar.angularSpeed * 0.15f else bar.angularSpeed * 1.45f
                }
                RotatingHazardKind.SHADOW_SCYTHE -> {
                    val distToMario = kotlin.math.hypot(
                        (mario.x - bar.centerX).toDouble(),
                        (mario.y - bar.centerY).toDouble()
                    ).toFloat()
                    if (distToMario < 86f) bar.angularSpeed * 1.65f else bar.angularSpeed * 0.85f
                }
                RotatingHazardKind.POISON_WHIP -> {
                    bar.reverseTimer += dt
                    bar.angularSpeed * (0.65f + kotlin.math.abs(sin(bar.reverseTimer * 2.4f)) * 0.9f)
                }
                RotatingHazardKind.ICE_SHARD_WHEEL -> {
                    bar.reverseTimer += dt
                    bar.angularSpeed * (0.75f + 0.5f * sin(bar.reverseTimer * 3.0f))
                }
                else -> bar.angularSpeed
            }
            bar.angle += stepSpeed * dt

            val arms = bar.arms.coerceIn(1, 4)
            var hit = false
            for (armIdx in 0 until arms) {
                val armAngle = bar.angle + (armIdx * (Math.PI * 2.0) / arms).toFloat()
                val cosA = cos(armAngle)
                val sinA = sin(armAngle)
                val startIdx = if (bar.kind == RotatingHazardKind.FIRE_BAR) 0 else 1
                for (i in startIdx until bar.count) {
                    val pulse = if (bar.kind == RotatingHazardKind.ABYSS_JELLY_RING) {
                        1f + sin(globalAnimTimer * 6f + i).toFloat() * 0.14f
                    } else 1f
                    val dist = i * bar.radiusStep * pulse
                    val fx = bar.centerX + cosA * dist - 3f
                    val fy = bar.centerY + sinA * dist - 3f
                    if (aabbOverlap(mario.x + 2f, mario.y + 2f, mario.width - 4f, mario.height - 4f, fx, fy, 6f, 6f)) {
                        // Theme-unique contact knockback & feedback
                        val pushDir = if (mario.x >= bar.centerX) 1f else -1f
                        when (bar.kind) {
                            RotatingHazardKind.SAND_WHIRLWIND -> {
                                mario.vx = pushDir * 175f
                                mario.vy = -120f
                                addPopup("طوفان شن!", mario.x, mario.y - 10f, bar.kind.primaryColorArgb)
                            }
                            RotatingHazardKind.ICE_SHARD_WHEEL -> {
                                mario.vx *= 0.25f
                                mario.vy = -90f
                                addPopup("یخ‌زدگی!", mario.x, mario.y - 10f, bar.kind.primaryColorArgb)
                            }
                            RotatingHazardKind.ELECTRIC_ROTOR -> {
                                mario.vx = pushDir * 145f
                                mario.vy = -165f
                                addPopup("شوک برق!", mario.x, mario.y - 10f, bar.kind.primaryColorArgb)
                            }
                            RotatingHazardKind.POISON_WHIP -> {
                                mario.vx = pushDir * 95f
                                addPopup("سم!", mario.x, mario.y - 10f, bar.kind.primaryColorArgb)
                            }
                            RotatingHazardKind.SHADOW_SCYTHE -> {
                                mario.vx = pushDir * 165f
                                mario.vy = -140f
                                addPopup("داس سایه!", mario.x, mario.y - 10f, bar.kind.secondaryColorArgb)
                            }
                            RotatingHazardKind.GEAR_BLADE -> {
                                mario.vx = pushDir * 190f
                                mario.vy = -135f
                                addPopup("تیغ چرخ‌دنده!", mario.x, mario.y - 10f, bar.kind.primaryColorArgb)
                            }
                            RotatingHazardKind.ABYSS_JELLY_RING -> {
                                mario.vx = pushDir * 135f
                                mario.vy = -110f
                                addPopup("گزش دریایی!", mario.x, mario.y - 10f, bar.kind.primaryColorArgb)
                            }
                            RotatingHazardKind.FIRE_BAR -> Unit
                        }
                        damageMario()
                        hit = true
                        if (phase != GamePhase.PLAYING) return
                        break
                    }
                }
                if (hit) break
            }
        }
    }

    private fun updateBowserFires(dt: Float) {
        val bfSnapshot = bowserFires.toList()
        val deadBf = mutableSetOf<BowserFireEntity>()
        for (bf in bfSnapshot) {
            bf.animTimer += dt
            bf.x += bf.vx * dt
            if (abs(bf.y - bf.targetY) > 1f) {
                bf.y += kotlin.math.sign(bf.targetY - bf.y) * 35f * dt
            }
            if (bf.x < cameraX - 32f || bf.x > cameraX + viewportWidthPx + 64f) {
                deadBf += bf
                continue
            }
            if (aabbOverlap(mario.x + 2f, mario.y + 2f, mario.width - 4f, mario.height - 4f, bf.x + 2f, bf.y + 2f, 16f, 6f)) {
                damageMario()
                if (phase != GamePhase.PLAYING) break
            }
        }
        if (deadBf.isNotEmpty()) bowserFires.removeAll(deadBf)
    }

    private fun damageMario() {
        if (mario.invulnerableTimer > 0f || mario.starTimer > 0f || mario.dashTimer > 0f || mario.giantTimer > 0f) return
        if (mario.ridingYoshi) {
            mario.ridingYoshi = false
            mario.invulnerableTimer = 1.6f
            addPopup("یوشی فرار کرد!", mario.x, mario.y - 12f, 0xFF4ADE80L)
            audio.playSfx(SfxType.YOSHI_GULP)
            return
        }
        if (mario.hasEnergyShield) {
            mario.hasEnergyShield = false
            mario.invulnerableTimer = 1.6f
            spawnImpactSparks(mario.x + mario.width * 0.5f, mario.y + mario.height * 0.5f, 0xFF38BDF8L)
            addPopup("سپر شکست!", mario.x, mario.y - 12f, 0xFF38BDF8L)
            audio.playSfx(SfxType.SHIELD_BLOCK)
            triggerScreenShake(3.2f, 0.14f)
            return
        }
        if (mario.armorStacks > 0) {
            mario.armorStacks--
            mario.invulnerableTimer = 1.35f
            addPopup("زره دفع کرد!", mario.x, mario.y - 12f, 0xFF94A3B8L)
            audio.playSfx(SfxType.SHIELD_BLOCK)
            return
        }

        stageTookDamage = true
        mario.comboCount = 0
        mario.mushroomStreak = 0
        mario.hasSword = false
        mario.magicType = MagicType.NONE
        mario.shadowCloneTimer = 0f
        mario.orbitBladesTimer = 0f

        if (settings.classicNoHpMode) {
            if (mario.form != MarioForm.SMALL) {
                mario.form = MarioForm.SMALL
                mario.hasAk47 = false
                mario.weaponType = WeaponType.AK47
                mario.akLevel = 0
                mario.invulnerableTimer = if (difficulty == DifficultyLevel.NIGHTMARE) 1.15f else 2.0f
                mario.y += 14f
                triggerScreenShake(3.6f, 0.16f)
                audio.playSfx(SfxType.PIPE)
            } else if (mario.emergencyReviveAvailable && !emergencyReviveUsedInStage) {
                emergencyReviveUsedInStage = true
                mario.emergencyReviveAvailable = false
                mario.invulnerableTimer = 2.4f
                addPopup("احیای اضطراری!", mario.x, mario.y - 20f, 0xFF22D3EEL)
                triggerDialogue(VoiceCue.EMERGENCY_REVIVE)
                audio.playSfx(SfxType.ONE_UP)
            } else if (progression.bagCount(ItemType.REVIVAL_TOTEM) > 0) {
                progression = ProgressionSystem.consumeItemFromBag(progression, ItemType.REVIVAL_TOTEM) ?: progression
                onProgressionChanged(progression)
                mario.hasEnergyShield = true
                mario.invulnerableTimer = 2.6f
                addPopup("توتم احیا فعال شد!", mario.x, mario.y - 20f, 0xFFFACC15L)
                triggerDialogue(VoiceCue.EMERGENCY_REVIVE)
                audio.playSfx(SfxType.ONE_UP)
            } else {
                triggerDeath()
            }
            return
        }

        val hpLoss = (28f * difficulty.damageTakenMult * (1f - progression.damageReductionPct())).toInt().coerceAtLeast(10)
        mario.hp = (mario.hp - hpLoss).coerceAtLeast(0)

        if (mario.form != MarioForm.SMALL) {
            mario.form = MarioForm.SMALL
            mario.hasAk47 = false
            mario.weaponType = WeaponType.AK47
            mario.akLevel = 0
            mario.invulnerableTimer = if (difficulty == DifficultyLevel.NIGHTMARE) 1.15f else 2.0f
            mario.y += 14f
            triggerScreenShake(3.6f, 0.16f)
            audio.playSfx(SfxType.PIPE)
        } else if (mario.hp > 0) {
            mario.invulnerableTimer = if (difficulty == DifficultyLevel.NIGHTMARE) 1.0f else 1.6f
            triggerScreenShake(3.0f, 0.12f)
            audio.playSfx(SfxType.BUMP)
        } else if (mario.emergencyReviveAvailable && !emergencyReviveUsedInStage) {
            emergencyReviveUsedInStage = true
            mario.emergencyReviveAvailable = false
            mario.hp = (mario.maxHp * 0.40f).toInt().coerceAtLeast(35)
            mario.invulnerableTimer = 2.4f
            addPopup("احیای اضطراری!", mario.x, mario.y - 20f, 0xFF22D3EEL)
            triggerDialogue(VoiceCue.EMERGENCY_REVIVE)
            audio.playSfx(SfxType.ONE_UP)
        } else if (progression.bagCount(ItemType.REVIVAL_TOTEM) > 0) {
            progression = ProgressionSystem.consumeItemFromBag(progression, ItemType.REVIVAL_TOTEM) ?: progression
            onProgressionChanged(progression)
            mario.hp = (mario.maxHp * 0.70f).toInt().coerceAtLeast(50)
            mario.hasEnergyShield = true
            mario.invulnerableTimer = 2.6f
            addPopup("توتم احیا فعال شد!", mario.x, mario.y - 20f, 0xFFFACC15L)
            triggerDialogue(VoiceCue.EMERGENCY_REVIVE)
            audio.playSfx(SfxType.ONE_UP)
        } else {
            triggerDeath()
        }
    }

    private fun triggerDeath() {
        if (phase == GamePhase.DYING) return
        phase = GamePhase.DYING
        phaseTimer = 2.8f
        mario.mushroomStreak = 0
        mario.hasSword = false
        mario.magicType = MagicType.NONE
        mario.hasEnergyShield = false
        mario.ridingYoshi = false
        mario.vx = 0f
        mario.vy = -245f
        audio.stopMusic()
        audio.playSfx(SfxType.DIE)
    }

    private fun startFlagpoleSlide(flagX: Float) {
        phase = GamePhase.FLAGPOLE_SLIDE
        mario.x = flagX - 8f
        mario.vx = 0f
        mario.vy = 0f
        mario.facingRight = true
        val heightRatio = ((208f - mario.y) / 170f).coerceIn(0f, 1f)
        val bonus = when {
            heightRatio > 0.85f -> 5000; heightRatio > 0.65f -> 2000; heightRatio > 0.45f -> 800
            heightRatio > 0.25f -> 400; else -> 100
        }
        addScore(bonus, mario.x + 12f, mario.y)
        audio.stopMusic()
        audio.playSfx(SfxType.FLAGPOLE)
        phaseTimer = 1.1f
    }

    private fun updateFlagpoleSlide(dt: Float) {
        val groundY = 12f * TILE_SIZE - mario.height
        if (mario.y < groundY) mario.y = (mario.y + 135f * dt).coerceAtMost(groundY)
        if (flagpoleFlagY < 11f * TILE_SIZE) flagpoleFlagY = (flagpoleFlagY + 135f * dt).coerceAtMost(11f * TILE_SIZE)
        phaseTimer -= dt
        if (phaseTimer <= 0f && mario.y >= groundY - 1f) {
            phase = GamePhase.CASTLE_WALK
            phaseTimer = 2.4f
            audio.playSfx(SfxType.STAGE_CLEAR)
        }
    }

    fun getFlagY(): Float = flagpoleFlagY

    private fun enterStageClearGrade() {
        val grade = when {
            !stageTookDamage && mario.maxCombo >= 5 -> "S"
            !stageTookDamage || mario.maxCombo >= 3 -> "A"
            else -> "B"
        }
        val xpBonus = if (grade == "S") 120 else if (grade == "A") 85 else 55
        grantXp(xpBonus)
        val clearSec = stageElapsedSeconds.roundToInt().coerceAtLeast(1)
        val prevBest = progression.bestTimeTrialSec[stage]
        val bestMap = progression.bestTimeTrialSec.toMutableMap()
        if (prevBest == null || clearSec < prevBest) bestMap[stage] = clearSec

        val clearedVeryHard = progression.veryHardCleared || difficulty == DifficultyLevel.VERY_HARD || difficulty == DifficultyLevel.NIGHTMARE
        val clearedNightmare = progression.nightmareCleared || difficulty == DifficultyLevel.NIGHTMARE
        var extraTokens = 0
        val completedChals = progression.completedChallenges.toMutableSet()
        val titles = progression.unlockedTitles.toMutableSet()

        if (activeChallenge != SpecialChallenge.NONE) {
            val challengeOk = when (activeChallenge) {
                SpecialChallenge.NO_DAMAGE -> !stageTookDamage
                SpecialChallenge.BOSS_NO_MUSHROOM -> !stageMushroomPicked
                SpecialChallenge.SINGLE_WEAPON -> stageWeaponsUsed.size <= 1
                SpecialChallenge.TIMED_RUN -> stageElapsedSeconds <= 90f
                SpecialChallenge.ALL_SECRETS -> progression.secretsFoundCount > 0 || coins >= 5
                SpecialChallenge.NO_CHECKPOINT -> !stageCheckpointActivated
                SpecialChallenge.NONE -> false
            }
            if (challengeOk) {
                completedChals += activeChallenge.name
                extraTokens += activeChallenge.rewardTokens
                if (activeChallenge.rewardTitle.isNotBlank()) titles += activeChallenge.rewardTitle
                triggerDialogue(VoiceCue.CHALLENGE_COMPLETE, "چالش ${activeChallenge.persianName} تکمیل شد!")
            }
        }

        val goldClearBonus = if (grade == "S") 100 else if (grade == "A") 70 else 45
        val nextUnlockedStage = if (gameMode == GameMode.STORY) {
            maxOf(progression.highestStageUnlocked, (stage + 1).coerceAtMost(TOTAL_STORY_STAGES))
        } else {
            progression.highestStageUnlocked
        }
        var nextProf = progression.copy(
            highestWorldCleared = maxOf(progression.highestWorldCleared, world),
            highestStageUnlocked = nextUnlockedStage,
            stagesClearedCount = progression.stagesClearedCount + 1,
            bestTimeTrialSec = bestMap,
            veryHardCleared = clearedVeryHard,
            nightmareCleared = clearedNightmare,
            upgradeTokens = progression.upgradeTokens + extraTokens,
            completedChallenges = completedChals,
            unlockedTitles = titles
        )
        nextProf = ProgressionSystem.addGold(nextProf, goldClearBonus)
        nextProf = ProgressionSystem.evaluateAchievements(
            profile = nextProf,
            comboReached = mario.maxCombo,
            usedComboElement = stageComboElementUsed,
            clearedNoDamage = !stageTookDamage,
            clearedDiff = difficulty
        )
        nextProf = ProgressionSystem.evaluateUnlocks(nextProf, maxCombo = mario.maxCombo)
        progression = nextProf
        onProgressionChanged(progression)

        stageGradeStats = StageGradeStats(
            world = world,
            stage = currentLevel.stage,
            stageScore = (score - stageStartScore).coerceAtLeast(0),
            timeBonus = stageTimeBonus,
            xpEarned = xpBonus,
            maxCombo = mario.maxCombo,
            enemiesDefeated = stageEnemiesDefeated,
            tookDamage = stageTookDamage,
            grade = grade
        )
        phase = GamePhase.STAGE_CLEAR_GRADE
    }

    private fun updateCastleWalk(dt: Float) {
        val doorX = activeArea.castleDoorX ?: (mario.x + 96f)
        if (mario.x < doorX) {
            mario.vx = 62f
            mario.x += mario.vx * dt
            mario.animDistance += mario.vx * dt
            mario.y = 13f * TILE_SIZE - mario.height
        } else {
            mario.vx = 0f
            if (timeRemaining > 0f) {
                val tick = (dt * 120f).coerceAtMost(timeRemaining)
                val pts = (tick.toInt().coerceAtLeast(1)) * 50
                timeRemaining = (timeRemaining - tick).coerceAtLeast(0f)
                stageTimeBonus += pts
                addScore(pts)
            }
        }
        phaseTimer -= dt
        if (phaseTimer <= 0f && timeRemaining <= 0.5f) {
            enterStageClearGrade()
        }
    }

    private fun checkAxeCollision(): Boolean {
        if (getActiveBoss() != null) return false
        val leftT = (mario.x / TILE_SIZE).toInt()
        val rightT = ((mario.x + mario.width) / TILE_SIZE).toInt()
        val topT = (mario.y / TILE_SIZE).toInt()
        val botT = ((mario.y + mario.height) / TILE_SIZE).toInt()
        for (tx in leftT..rightT) {
            for (ty in topT..botT) {
                if (tx in activeArea.grid.indices && ty in 0 until WORLD_HEIGHT_TILES &&
                    activeArea.grid[tx][ty].type == TileType.AXE
                ) {
                    activeArea.grid[tx][ty].type = TileType.EMPTY
                    return true
                }
            }
        }
        return false
    }

    private fun startBowserDefeat() {
        if (phase == GamePhase.BOWSER_DEFEAT) return
        phase = GamePhase.BOWSER_DEFEAT
        phaseTimer = 4.0f
        mario.vx = 0f
        mario.vy = 0f
        bowserFires.clear()
        bossProjectiles.clear()
        bridgeCollapseIndex = activeArea.bridgeEndTileX ?: 137
        bridgeCollapseTimer = 0f
        castleMessage = "اژدهای آتشین شکست خورد! ماموریت انجام شد!"
        audio.stopMusic()
        audio.playSfx(SfxType.BOWSER_FALL)
    }

    private fun updateBowserDefeat(dt: Float) {
        val startX = activeArea.bridgeStartTileX ?: 118
        val by = activeArea.bridgeTileY ?: 9

        if (bridgeCollapseIndex >= startX) {
            bridgeCollapseTimer -= dt
            if (bridgeCollapseTimer <= 0f) {
                activeArea.grid[bridgeCollapseIndex][by].type = TileType.EMPTY
                bridgeCollapseIndex--
                bridgeCollapseTimer = 0.05f
                if (bridgeCollapseIndex < startX) {
                    val boss = activeArea.enemies.firstOrNull { it.type == EnemyType.DRAGON_BOSS || it.type == EnemyType.BOWSER }
                    if (boss != null && boss.state != EnemyState.FLIPPED_DYING) {
                        boss.state = EnemyState.FLIPPED_DYING
                        boss.vy = 20f
                        addScore(5000, boss.x, boss.y)
                    }
                    audio.playSfx(SfxType.STAGE_CLEAR)
                }
            }
        } else {
            val boss = activeArea.enemies.firstOrNull { it.type == EnemyType.DRAGON_BOSS || it.type == EnemyType.BOWSER }
            if (boss != null && !boss.dead) {
                boss.vy += 650f * dt
                boss.y += boss.vy * dt
                if (boss.y > WORLD_HEIGHT_PX + 24f) boss.dead = true
            }
            val targetX = 146f * TILE_SIZE
            if (mario.x < targetX) {
                mario.x += 62f * dt
                mario.animDistance += 62f * dt
                mario.vy = (mario.vy + 760f * dt).coerceAtMost(260f)
                val prevBottom = mario.y + mario.height
                mario.y += mario.vy * dt
                resolveVerticalTiles(prevBottom)
            } else {
                castleMessage = if (stage >= TOTAL_STORY_STAGES) {
                    "تبریک! تمام ۱۰۰ دنیا و ۴۰۰ مرحله حماسی فتح شد!"
                } else {
                    "تبریک! مرحله به پایان رسید! مسیر مرحله بعدی باز شد!"
                }
            }
        }

        phaseTimer -= dt
        if (phaseTimer <= 0f) enterStageClearGrade()
    }

    private fun updateVictoryFireworks(dt: Float) {
        fireworkTimer -= dt
        if (fireworkTimer <= 0f) {
            fireworkTimer = 0.55f
            val fx = cameraX + 40f + Random.nextFloat() * (viewportWidthPx - 80f)
            val fy = 28f + Random.nextFloat() * 72f
            val palette = listOf(0xFFFACC15L, 0xFF38BDF8L, 0xFFEF4444L, 0xFF4ADE80L, 0xFFEC4899L)
            val color = palette[Random.nextInt(palette.size)]
            explosions += ExplosionEffect(fx, fy, maxRadius = 26f, life = 0.35f, maxLife = 0.35f, colorArgb = color)
            for (i in 0..8) {
                val ang = i * 0.7f
                sparks += SparkParticle(fx, fy, cos(ang) * 90f, sin(ang) * 90f, color, 2.5f, 0.45f, 0.45f)
            }
            audio.playSfx(SfxType.FIREBALL)
        }
    }

    internal fun triggerScreenShake(magnitude: Float, duration: Float) {
        if (!settings.screenShakeEnabled) return
        if (magnitude >= screenShakeMagnitude || screenShakeTimer <= 0f) {
            screenShakeMagnitude = magnitude
            screenShakeTimer = duration
        }
    }

    private fun updateScreenShake(dt: Float) {
        if (screenShakeTimer > 0f && settings.screenShakeEnabled) {
            screenShakeTimer = (screenShakeTimer - dt).coerceAtLeast(0f)
            screenShakeX = (Random.nextFloat() * 2f - 1f) * screenShakeMagnitude
            screenShakeY = (Random.nextFloat() * 2f - 1f) * screenShakeMagnitude
        } else {
            screenShakeX = 0f
            screenShakeY = 0f
            screenShakeMagnitude = 0f
        }
    }

    private fun seedWeatherParticles() {
        weatherParticles.clear()
        if (!settings.weatherEnabled) return
        val w = activeArea.weather
        var cnt = 14
        var col = 0x554ADE80L
        var vxB = -12f
        var vyB = 12f
        when (w) {
            WeatherType.RAIN -> { cnt = 28; col = 0x8838BDF8L; vxB = -35f; vyB = 165f }
            WeatherType.THUNDERSTORM -> { cnt = 34; col = 0xAA60A5FAL; vxB = -55f; vyB = 200f }
            WeatherType.SNOW -> { cnt = 26; col = 0xAAFFFFFFL; vxB = -16f; vyB = 38f }
            WeatherType.SANDSTORM -> { cnt = 32; col = 0x88FBBF24L; vxB = -95f; vyB = 14f }
            WeatherType.ASH_EMBERS -> { cnt = 24; col = 0x99FB923CL; vxB = -12f; vyB = -24f }
            WeatherType.CLEAR -> {}
        }
        repeat(cnt) {
            weatherParticles += WeatherParticle(
                x = Random.nextFloat() * viewportWidthPx,
                y = Random.nextFloat() * WORLD_HEIGHT_PX,
                vx = vxB + (Random.nextFloat() - 0.5f) * 14f,
                vy = vyB + (Random.nextFloat() - 0.5f) * 10f,
                size = if (w == WeatherType.SNOW) 2.2f else 1.5f + Random.nextFloat() * 1.2f,
                colorArgb = col
            )
        }
    }

    private fun updateWeatherParticles(dt: Float) {
        if (!settings.weatherEnabled) return
        if (activeArea.weather == WeatherType.THUNDERSTORM) {
            thunderFlashTimer -= dt
            if (thunderFlashTimer <= 0f) thunderFlashTimer = 4.5f + Random.nextFloat() * 4f
        }
        for (wp in weatherParticles) {
            wp.x += wp.vx * dt
            wp.y += wp.vy * dt
            if (wp.y > WORLD_HEIGHT_PX) wp.y = 0f
            if (wp.y < 0f) wp.y = WORLD_HEIGHT_PX
            if (wp.x < 0f) wp.x = viewportWidthPx
            if (wp.x > viewportWidthPx) wp.x = 0f
        }
    }

    private fun updateParticlesAndPopups(dt: Float) {
        val bpIter = brickParticles.iterator()
        while (bpIter.hasNext()) { val p = bpIter.next(); p.vy += 850f * dt; p.x += p.vx * dt; p.y += p.vy * dt; p.rotation += 480f * dt; p.life -= dt; if (p.life <= 0f) bpIter.remove() }
        val scIter = shellCasings.iterator()
        while (scIter.hasNext()) { val sc = scIter.next(); sc.vy += 760f * dt; sc.x += sc.vx * dt; sc.y += sc.vy * dt; sc.angle += 720f * dt; sc.life -= dt; if (sc.life <= 0f || sc.y > WORLD_HEIGHT_PX + 8f) scIter.remove() }
        val spkIter = sparks.iterator()
        while (spkIter.hasNext()) { val sp = spkIter.next(); sp.x += sp.vx * dt; sp.y += sp.vy * dt; sp.life -= dt; if (sp.life <= 0f) spkIter.remove() }
        val dgIter = dashGhosts.iterator()
        while (dgIter.hasNext()) { val dg = dgIter.next(); dg.life -= dt; if (dg.life <= 0f) dgIter.remove() }
        val pcIter = popCoins.iterator()
        while (pcIter.hasNext()) { val c = pcIter.next(); c.vy += 900f * dt; c.y += c.vy * dt; c.animTimer += dt; c.life -= dt; if (c.life <= 0f) pcIter.remove() }
        val spIter = scorePopups.iterator()
        while (spIter.hasNext()) { val s = spIter.next(); s.y -= 28f * dt; s.life -= dt; if (s.life <= 0f) spIter.remove() }
        val expIter = explosions.iterator()
        while (expIter.hasNext()) { val ex = expIter.next(); ex.life -= dt; if (ex.life <= 0f) expIter.remove() }
        val swIter = swordSlashes.iterator()
        while (swIter.hasNext()) { val sw = swIter.next(); sw.life -= dt; if (sw.life <= 0f) swIter.remove() }
        val lbIter = laserBeams.iterator()
        while (lbIter.hasNext()) { val lb = lbIter.next(); lb.life -= dt; if (lb.life <= 0f) lbIter.remove() }
        val laIter = lightningArcs.iterator()
        while (laIter.hasNext()) { val la = laIter.next(); la.life -= dt; if (la.life <= 0f) laIter.remove() }
    }

    internal fun spawnShellCasing(dir: Float, muzzleY: Float) {
        val ejectorX = if (mario.facingRight) mario.x + mario.width + 2f else mario.x - 4f
        shellCasings += ShellCasingParticle(
            x = ejectorX, y = muzzleY - 1f,
            vx = -dir * (44f + Random.nextFloat() * 34f), vy = -(88f + Random.nextFloat() * 48f)
        )
    }

    internal fun addPopup(text: String, x: Float, y: Float, colorArgb: Long = 0xFFFFFFFFL) {
        scorePopups += ScorePopup(text, x, y, colorArgb)
    }

    internal fun triggerDialogue(cue: VoiceCue, customText: String? = null) {
        val txt = customText ?: cue.text
        activeDialogue = DialogueBanner(cue.speaker, txt, cue.accentArgb, timer = 3.2f)
        voiceManager.speak(cue, txt)
    }

    internal fun collectCoin(x: Float, y: Float) {
        coins++
        advanceQuest("coins", 1)
        addScore(200, x, y)
        grantXp(5)
        progression = ProgressionSystem.addGold(progression, 2)
        onProgressionChanged(progression)
        audio.playSfx(SfxType.COIN)
        if (coins >= 100) {
            coins -= 100
            lives++
            addPopup("1UP", x, y - 10f, 0xFF4ADE80L)
            audio.playSfx(SfxType.ONE_UP)
        }
    }

    private fun awardComboScore(combo: Int, x: Float, y: Float) {
        val pts = when (combo) {
            1 -> 100; 2 -> 200; 3 -> 400; 4 -> 500; 5 -> 800
            6 -> 1000; 7 -> 2000; 8 -> 4000; 9 -> 8000
            else -> {
                lives++
                addPopup("1UP", x, y - 6f, 0xFF4ADE80L)
                audio.playSfx(SfxType.ONE_UP)
                return
            }
        }
        addScore(pts, x, y)
    }

    private fun addScore(points: Int, popupX: Float? = null, popupY: Float? = null) {
        val charBonus = when (selectedCharacter) {
            PlayableCharacter.MARIO -> 1.10f
            PlayableCharacter.CUSTOM -> 1.05f
            else -> 1f
        }
        val comboMult = 1f + (mario.comboCount.coerceAtMost(10) * 0.05f)
        val overdriveMult = if (mario.overdriveTimer > 0f) 2f else 1f
        val finalPts = (points * charBonus * comboMult * overdriveMult).roundToInt()

        score += finalPts
        if (score > topScore) {
            topScore = score
            onTopScoreChanged(topScore)
        }
        if (popupX != null && popupY != null) {
            scorePopups += ScorePopup(finalPts.toString(), popupX, popupY)
        }
    }

    private fun isSolidTileAt(tx: Int, ty: Int): Boolean {
        if (ty < 0 || ty >= WORLD_HEIGHT_TILES) return false
        if (tx < 0 || tx >= activeArea.widthTiles) return false
        return when (activeArea.grid[tx][ty].type) {
            TileType.GROUND, TileType.BRICK, TileType.QUESTION, TileType.USED_BLOCK,
            TileType.HARD_BLOCK, TileType.CASTLE_BRICK, TileType.PIPE_TL, TileType.PIPE_TR,
            TileType.PIPE_BL, TileType.PIPE_BR, TileType.BRIDGE,
            TileType.TREE_TOP_LEFT, TileType.TREE_TOP_MID, TileType.TREE_TOP_RIGHT,
            TileType.ICE_BLOCK, TileType.SAND_BLOCK, TileType.CLOUD_PLATFORM, TileType.DARK_BRICK -> true
            else -> false
        }
    }

    private fun isSolidOrHiddenBlockAt(tx: Int, ty: Int): Boolean {
        if (ty < 0 || ty >= WORLD_HEIGHT_TILES) return false
        if (tx < 0 || tx >= activeArea.widthTiles) return false
        return isSolidTileAt(tx, ty) || activeArea.grid[tx][ty].type == TileType.INVISIBLE_1UP
    }

    private fun aabbOverlap(
        ax: Float, ay: Float, aw: Float, ah: Float,
        bx: Float, by: Float, bw: Float, bh: Float
    ): Boolean = ax < bx + bw && ax + aw > bx && ay < by + bh && ay + ah > by
}
