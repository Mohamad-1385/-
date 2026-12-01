package com.example.game.engine

import com.example.game.audio.ChiptuneEngine
import com.example.game.audio.ChiptuneEngine.SfxType
import com.example.game.levels.LevelDefinitions
import com.example.game.model.*
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

class GameEngine(
    private val audio: ChiptuneEngine,
    private val onTopScoreChanged: (Int) -> Unit
) {
    var phase: GamePhase = GamePhase.TITLE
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
    var settings: GameSettings = GameSettings()
    var timeRemaining: Float = 400f
        private set
    var isTimeUp: Boolean = false
        private set
    var castleMessage: String = ""
        private set

    lateinit var currentLevel: LevelDefinition
        private set
    lateinit var activeArea: LevelArea
        private set
    var inSubArea: Boolean = false
        private set

    val mario = MarioState()
    val fireballs = mutableListOf<FireballEntity>()
    val bullets = mutableListOf<BulletEntity>()
    val shellCasings = mutableListOf<ShellCasingParticle>()
    val sparks = mutableListOf<SparkParticle>()
    val dashGhosts = mutableListOf<DashGhost>()
    val bowserFires = mutableListOf<BowserFireEntity>()
    val brickParticles = mutableListOf<BrickParticle>()
    val popCoins = mutableListOf<PopCoin>()
    val scorePopups = mutableListOf<ScorePopup>()

    var cameraX: Float = 0f
        private set
    var viewportWidthPx: Float = 360f
    var globalAnimTimer: Float = 0f
        private set

    private var phaseTimer: Float = 0f
    private var prevJumpHeld: Boolean = false
    private var prevRunFireHeld: Boolean = false
    private var prevDashHeld: Boolean = false
    private var nextProjectileId = 10000
    private var pipeTarget: WarpTarget? = null
    private var bridgeCollapseIndex = 0
    private var bridgeCollapseTimer = 0f
    private var flagpoleFlagY = 38f
    private var dashGhostTimer = 0f

    init {
        loadDemoLevel()
    }

    private fun loadDemoLevel() {
        currentLevel = LevelDefinitions.buildLevel(1)
        activeArea = currentLevel.mainArea
        inSubArea = false
        cameraX = 0f
        mario.apply {
            x = activeArea.spawnX
            y = activeArea.spawnY
            vx = 0f
            vy = 0f
            form = MarioForm.SMALL
            hasAk47 = false
            akLevel = 0
            akAmmo = AK47_MAG_SIZE
            facingRight = true
            onGround = true
        }
    }

    fun selectStartStage(newStage: Int) {
        selectedStartStage = newStage.coerceIn(1, 4)
        stage = selectedStartStage
        currentLevel = LevelDefinitions.buildLevel(selectedStartStage)
        activeArea = currentLevel.mainArea
        inSubArea = false
        cameraX = 0f
        mario.x = activeArea.spawnX
        mario.y = activeArea.spawnY
    }

    fun selectCharacter(character: PlayableCharacter) {
        selectedCharacter = character
    }

    fun updateSettings(newSettings: GameSettings) {
        settings = newSettings
        audio.musicEnabled = newSettings.musicEnabled
        audio.sfxEnabled = newSettings.sfxEnabled
        if (phase == GamePhase.PLAYING && newSettings.musicEnabled) {
            audio.setMusic(activeArea.theme, starActive = mario.starTimer > 0f)
        } else if (!newSettings.musicEnabled) {
            audio.stopMusic()
        }
    }

    fun startNewGame(startStage: Int = selectedStartStage) {
        score = 0
        coins = 0
        lives = 3
        world = 1
        stage = startStage.coerceIn(1, 4)
        isTimeUp = false
        castleMessage = ""
        mario.form = MarioForm.SMALL
        mario.hasAk47 = false
        mario.akLevel = 0
        mario.akAmmo = AK47_MAG_SIZE
        mario.akReloadTimer = 0f
        beginStageIntro()
    }

    private fun beginStageIntro() {
        currentLevel = LevelDefinitions.buildLevel(stage)
        activeArea = currentLevel.mainArea
        inSubArea = false
        // Give Bowser 15 HP so AK-47 burst & fireballs feel great
        activeArea.enemies.firstOrNull { it.type == EnemyType.BOWSER }?.let { it.hp = 15 }
        timeRemaining = currentLevel.timeLimit.toFloat()
        clearTransientEntities()
        resetMarioAtSpawn()
        phase = GamePhase.WORLD_INTRO
        phaseTimer = 1.6f
        audio.stopMusic()
    }

    private fun resetMarioAtSpawn() {
        mario.x = activeArea.spawnX
        mario.y = activeArea.spawnY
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
        mario.doubleJumpUsed = false
        mario.dashTimer = 0f
        mario.dashCooldown = 0f
        mario.akFireCooldown = 0f
        mario.akRecoilTimer = 0f
        mario.muzzleFlashTimer = 0f
        cameraX = 0f
        flagpoleFlagY = 38f
    }

    private fun clearTransientEntities() {
        fireballs.clear()
        bullets.clear()
        shellCasings.clear()
        sparks.clear()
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
        mario.form = MarioForm.SMALL
        mario.hasAk47 = false
        mario.akLevel = 0
        mario.akAmmo = AK47_MAG_SIZE
        mario.akReloadTimer = 0f
        audio.setPaused(false)
        beginStageIntro()
    }

    fun quitToTitle() {
        audio.setPaused(false)
        audio.stopMusic()
        phase = GamePhase.TITLE
        loadDemoLevel()
    }

    fun update(dt: Float, input: InputState) {
        val clampedDt = dt.coerceAtMost(0.05f)
        globalAnimTimer += clampedDt

        when (phase) {
            GamePhase.TITLE -> {}
            GamePhase.WORLD_INTRO -> {
                phaseTimer -= clampedDt
                if (phaseTimer <= 0f) {
                    phase = GamePhase.PLAYING
                    audio.setPaused(false)
                    if (settings.musicEnabled) {
                        audio.setMusic(activeArea.theme, starActive = false)
                    }
                }
            }
            GamePhase.PAUSED -> {}
            GamePhase.PLAYING -> updatePlaying(clampedDt, input)
            GamePhase.PIPE_TRANSITION -> {
                phaseTimer -= clampedDt
                mario.y += 28f * clampedDt
                if (phaseTimer <= 0f) completePipeWarp()
            }
            GamePhase.DYING -> {
                phaseTimer -= clampedDt
                if (phaseTimer < 2.25f) {
                    mario.vy += 650f * clampedDt
                    mario.y += mario.vy * clampedDt
                }
                if (phaseTimer <= 0f) {
                    lives--
                    mario.form = MarioForm.SMALL
                    mario.hasAk47 = false
                    mario.akLevel = 0
                    mario.akAmmo = AK47_MAG_SIZE
                    if (lives <= 0) {
                        phase = GamePhase.GAME_OVER
                        phaseTimer = 3.2f
                        audio.playSfx(SfxType.GAME_OVER)
                    } else {
                        isTimeUp = false
                        beginStageIntro()
                    }
                }
            }
            GamePhase.FLAGPOLE_SLIDE -> updateFlagpoleSlide(clampedDt)
            GamePhase.CASTLE_WALK -> updateCastleWalk(clampedDt)
            GamePhase.BOWSER_DEFEAT -> updateBowserDefeat(clampedDt)
            GamePhase.GAME_OVER -> {
                phaseTimer -= clampedDt
                if (phaseTimer <= 0f) quitToTitle()
            }
            GamePhase.VICTORY -> updateParticlesAndPopups(clampedDt)
        }

        prevJumpHeld = input.jumpHeld
        prevRunFireHeld = input.runFireHeld
        prevDashHeld = input.dashHeld
    }

    private fun updatePlaying(dt: Float, input: InputState) {
        timeRemaining -= dt * 2.5f
        if (timeRemaining <= 0f) {
            timeRemaining = 0f
            isTimeUp = true
            triggerDeath()
            return
        }

        if (mario.invulnerableTimer > 0f) mario.invulnerableTimer = (mario.invulnerableTimer - dt).coerceAtLeast(0f)
        if (mario.growTimer > 0f) mario.growTimer = (mario.growTimer - dt).coerceAtLeast(0f)
        if (mario.fireThrowTimer > 0f) mario.fireThrowTimer = (mario.fireThrowTimer - dt).coerceAtLeast(0f)
        if (mario.dashCooldown > 0f) mario.dashCooldown = (mario.dashCooldown - dt).coerceAtLeast(0f)
        if (mario.akFireCooldown > 0f) mario.akFireCooldown = (mario.akFireCooldown - dt).coerceAtLeast(0f)
        if (mario.akRecoilTimer > 0f) mario.akRecoilTimer = (mario.akRecoilTimer - dt).coerceAtLeast(0f)
        if (mario.muzzleFlashTimer > 0f) mario.muzzleFlashTimer = (mario.muzzleFlashTimer - dt).coerceAtLeast(0f)

        if (mario.akReloadTimer > 0f) {
            mario.akReloadTimer = (mario.akReloadTimer - dt).coerceAtLeast(0f)
            if (mario.akReloadTimer <= 0f) {
                mario.akAmmo = mario.akMagCapacity
                audio.playSfx(SfxType.AK47_EQUIP)
            }
        }

        if (mario.starTimer > 0f) {
            mario.starTimer = (mario.starTimer - dt).coerceAtLeast(0f)
            if (mario.starTimer <= 0f && settings.musicEnabled) {
                audio.setMusic(activeArea.theme, starActive = false)
            }
        }

        updatePlatforms(dt)
        updateBumpingTiles(dt)
        updateMarioPhysics(dt, input)

        if (checkPipeWarp(input)) return

        val targetCam = mario.x - viewportWidthPx * 0.40f
        val maxCam = (activeArea.widthTiles * TILE_SIZE - viewportWidthPx).coerceAtLeast(0f)
        if (targetCam > cameraX) {
            cameraX = targetCam.coerceAtMost(maxCam)
        }

        if (mario.y > WORLD_HEIGHT_PX + 12f) {
            triggerDeath()
            return
        }

        val flagX = activeArea.flagpoleX
        if (flagX != null && mario.x + mario.width >= flagX - 2f && mario.x <= flagX + 8f) {
            startFlagpoleSlide(flagX)
            return
        }

        if (checkAxeCollision()) {
            startBowserDefeat()
            return
        }

        // AK-47 Full-Auto Burst Fire + Fire Flower Fireballs
        handleWeapons(input)
        updateBullets(dt)
        updateFireballs(dt)

        updateFireBars(dt)
        updateBowserFires(dt)
        updateItems(dt)
        updateEnemies(dt)
        updateParticlesAndPopups(dt)
    }

    private fun handleWeapons(input: InputState) {
        if (mario.ducking) return

        // AK-47 Full-Auto Spray when holding Fire!
        if (mario.hasAk47 && input.runFireHeld && mario.akReloadTimer <= 0f && mario.akFireCooldown <= 0f) {
            if (mario.akAmmo > 0) {
                fireAk47Round()
            } else {
                mario.akReloadTimer = 0.72f
                audio.playSfx(SfxType.AK47_RELOAD)
            }
        }

        // Classic Fireball on tap if Fire Mario (while firing or reloading!)
        val fireJustPressed = input.runFireHeld && !prevRunFireHeld
        if (fireJustPressed && mario.form == MarioForm.FIRE && fireballs.count { it.alive && it.explodingTimer <= 0f } < 2) {
            spawnFireball()
        }
    }

    private fun fireAk47Round() {
        val dir = if (mario.facingRight) 1f else -1f
        val muzzleX = if (mario.facingRight) mario.x + mario.width + 13f else mario.x - 16f
        val muzzleY = mario.y + (if (mario.form == MarioForm.SMALL) 6f else 12f)
        val lvl = mario.akLevel.coerceIn(1, 4)
        val isFire = mario.form == MarioForm.FIRE || lvl >= 4

        when (lvl) {
            1 -> {
                val spreadY = (Random.nextFloat() * 20f - 10f)
                bullets += BulletEntity(
                    id = nextProjectileId++, x = muzzleX, y = muzzleY, prevX = muzzleX, prevY = muzzleY,
                    vx = dir * 380f, vy = spreadY, isFireInfused = isFire, weaponLevel = 1, damage = 1
                )
            }
            2 -> {
                val spreadY = (Random.nextFloat() * 14f - 7f)
                bullets += BulletEntity(
                    id = nextProjectileId++, x = muzzleX, y = muzzleY, prevX = muzzleX, prevY = muzzleY,
                    vx = dir * 410f, vy = spreadY, isFireInfused = isFire, weaponLevel = 2, damage = 2
                )
            }
            3 -> {
                // Twin-barrel plasma rounds!
                for (offsetY in listOf(-3.5f, 3.5f)) {
                    bullets += BulletEntity(
                        id = nextProjectileId++, x = muzzleX, y = muzzleY + offsetY, prevX = muzzleX, prevY = muzzleY + offsetY,
                        vx = dir * 425f, vy = offsetY * 3f, isFireInfused = isFire, weaponLevel = 3, damage = 2
                    )
                }
            }
            else -> {
                // Level 4 Dragon MAX: 3-way explosive spread barrage!
                for (vySpread in listOf(-42f, 0f, 42f)) {
                    bullets += BulletEntity(
                        id = nextProjectileId++, x = muzzleX, y = muzzleY, prevX = muzzleX, prevY = muzzleY,
                        vx = dir * 440f, vy = vySpread, isFireInfused = true, weaponLevel = 4, damage = 3
                    )
                }
            }
        }

        val ejectorX = if (mario.facingRight) mario.x + mario.width + 2f else mario.x - 4f
        shellCasings += ShellCasingParticle(
            x = ejectorX,
            y = muzzleY - 1f,
            vx = -dir * (44f + Random.nextFloat() * 34f),
            vy = -(88f + Random.nextFloat() * 48f)
        )

        val sparkColor = when (lvl) {
            2 -> 0xFFFDE047L
            3 -> 0xFF22D3EEL
            4 -> 0xFFFB7185L
            else -> 0xFFFF9800L
        }
        for (i in 0..2) {
            sparks += SparkParticle(
                x = muzzleX,
                y = muzzleY,
                vx = dir * (85f + Random.nextFloat() * 75f),
                vy = (Random.nextFloat() - 0.5f) * 65f,
                colorArgb = if (i == 0) 0xFFFFFFFFL else sparkColor,
                size = if (lvl >= 3) 2.8f else 2.2f,
                life = 0.11f,
                maxLife = 0.11f
            )
        }

        mario.akAmmo--
        mario.akFireCooldown = when (lvl) {
            2 -> 0.078f
            3 -> 0.082f
            4 -> 0.072f
            else -> 0.092f
        }
        mario.akRecoilTimer = 0.06f
        mario.muzzleFlashTimer = 0.048f
        audio.playSfx(SfxType.AK47_SHOT)

        if (mario.akAmmo <= 0) {
            mario.akReloadTimer = 0.72f
            audio.playSfx(SfxType.AK47_RELOAD)
        }
    }

    private fun updateMarioPhysics(dt: Float, input: InputState) {
        val jumpJustPressed = input.jumpHeld && !prevJumpHeld
        val dashJustPressed = input.dashHeld && !prevDashHeld

        mario.ducking = mario.form != MarioForm.SMALL && mario.onGround && input.down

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
            mario.dashCooldown = 0.85f
            mario.vx = moveSign * 290f
            mario.vy = 0f
            dashGhostTimer = 0f
            audio.playSfx(SfxType.DASH)
            spawnDustPuff(mario.x + mario.width * 0.5f, mario.y + mario.height * 0.5f, 0xFF06B6D4L)
        }

        if (mario.dashTimer > 0f) {
            mario.dashTimer = (mario.dashTimer - dt).coerceAtLeast(0f)
            mario.vx = mario.dashDir * 290f
            mario.vy = 0f
            dashGhostTimer -= dt
            if (dashGhostTimer <= 0f) {
                dashGhosts += DashGhost(mario.x, mario.y, mario.height, mario.facingRight)
                dashGhostTimer = 0.032f
            }
        } else {
            val charMult = selectedCharacter.speedMultiplier
            val analogMag = when {
                abs(input.analogX) > 0.12f -> abs(input.analogX).coerceIn(0f, 1f)
                input.left || input.right -> 1f
                else -> 0f
            }
            val sprinting = input.runFireHeld || analogMag > 0.72f
            // Authentic crisp Mario walk & sprint speeds!
            val baseMax = if (sprinting) 164f else 108f
            val speedCurve = if (analogMag > 0f) (0.85f + 0.15f * analogMag) else 1f
            val maxSpeed = baseMax * charMult * speedCurve
            val accel = (if (mario.onGround) 560f else 380f) * charMult
            val decel = 440f
            val skidDecel = 780f

            mario.skidding = false
            val moveDir = when {
                mario.ducking -> 0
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
                    mario.vx += targetSign * accel * dt
                    if (abs(mario.vx) > maxSpeed) {
                        mario.vx = if (abs(mario.vx) - 180f * dt > maxSpeed) {
                            mario.vx - targetSign * 180f * dt
                        } else {
                            targetSign * maxSpeed
                        }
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

            // Authentic SMB1 jump height (~73..84px) so 4-tile green pipes are cleared cleanly!
            val jumpMult = selectedCharacter.jumpMultiplier
            if (jumpJustPressed) {
                if (mario.onGround) {
                    val fastBonus = if (abs(mario.vx) > 105f) -24f else 0f
                    mario.vy = (-334f + fastBonus) * jumpMult
                    mario.onGround = false
                    mario.stompCombo = 0
                    mario.doubleJumpUsed = false
                    spawnDustPuff(mario.x + mario.width * 0.5f, mario.y + mario.height, 0xFFFFFFFFL)
                    audio.playSfx(if (mario.form == MarioForm.SMALL) SfxType.JUMP_SMALL else SfxType.JUMP_BIG)
                } else if (settings.doubleJumpEnabled && !mario.doubleJumpUsed) {
                    mario.vy = -275f * jumpMult
                    mario.doubleJumpUsed = true
                    spawnDustPuff(mario.x + mario.width * 0.5f, mario.y + mario.height, 0xFFFDE047L)
                    audio.playSfx(SfxType.DOUBLE_JUMP)
                }
            }

            val gravity = if (mario.vy < 0f && input.jumpHeld) 760f else 1420f
            mario.vy = (mario.vy + gravity * dt).coerceAtMost(330f)
            if (selectedCharacter.canGlide && input.jumpHeld && mario.vy > 52f) {
                mario.vy = 52f
                if ((globalAnimTimer * 20f).toInt() % 4 == 0) {
                    sparks += SparkParticle(
                        x = mario.x + mario.width * 0.5f,
                        y = mario.y + mario.height,
                        vx = (Random.nextFloat() - 0.5f) * 30f,
                        vy = 20f,
                        colorArgb = 0xFFF472B6L,
                        size = 2f,
                        life = 0.25f,
                        maxLife = 0.25f
                    )
                }
            }
        }

        // Horizontal tile resolution
        mario.x += mario.vx * dt
        if (mario.x < cameraX) {
            mario.x = cameraX
            if (mario.vx < 0f) mario.vx = 0f
        }
        val maxWorldX = activeArea.widthTiles * TILE_SIZE - mario.width
        if (mario.x > maxWorldX) {
            mario.x = maxWorldX
            mario.vx = 0f
        }
        resolveHorizontalTiles()

        // Vertical tile & platform resolution
        val prevBottom = mario.y + mario.height
        val wasOnGround = mario.onGround
        mario.y += mario.vy * dt
        mario.onGround = false
        resolveVerticalTiles(prevBottom)
        resolvePlatforms(prevBottom)

        if (mario.onGround) {
            mario.doubleJumpUsed = false
            mario.stompCombo = 0
            mario.animDistance += abs(mario.vx) * dt
            if (!wasOnGround && mario.vy == 0f) {
                spawnDustPuff(mario.x + mario.width * 0.5f, mario.y + mario.height, 0xFFCBD5E1L)
            }
        }
    }

    private fun spawnDustPuff(x: Float, y: Float, colorArgb: Long) {
        for (i in 0..3) {
            sparks += SparkParticle(
                x = x + (Random.nextFloat() - 0.5f) * 6f,
                y = y - 2f,
                vx = (Random.nextFloat() - 0.5f) * 55f,
                vy = -Random.nextFloat() * 32f - 8f,
                colorArgb = colorArgb,
                size = 2.4f,
                life = 0.22f,
                maxLife = 0.22f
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
                    // Ledge / pipe-rim forgiveness: if jumping near the top 3.5px of a pipe/block and tile above is clear, step cleanly onto it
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

    private fun resolveVerticalTiles(prevBottom: Float) {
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
                if (isSolidOrHiddenBlockAt(tx, topTile)) {
                    hitTiles += tx
                }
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
            val oldY = p.y
            val totalDx = p.endX - p.startX
            val totalDy = p.endY - p.startY
            val dist = sqrt(totalDx * totalDx + totalDy * totalDy).coerceAtLeast(1f)
            p.t += p.dir * (p.speed / dist) * dt
            if (p.t >= 1f) {
                p.t = 1f; p.dir = -1f
            } else if (p.t <= 0f) {
                p.t = 0f; p.dir = 1f
            }
            p.x = p.startX + totalDx * p.t
            p.y = p.startY + totalDy * p.t
            p.dx = p.x - oldX
            p.dy = p.y - oldY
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
        for (e in activeArea.enemies) {
            if (!e.dead && e.state != EnemyState.FLIPPED_DYING &&
                e.x + e.width > blockLeftX && e.x < blockLeftX + TILE_SIZE &&
                abs((e.y + e.height) - blockTopY) <= 5f
            ) {
                e.state = EnemyState.FLIPPED_DYING
                e.vy = -160f
                e.vx = if (e.x < blockLeftX + 8f) -45f else 45f
                addScore(100, e.x, e.y)
                audio.playSfx(SfxType.KICK)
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
                when (cell.content) {
                    BlockContent.MULTI_COIN -> {
                        cell.bumpOffset = -1f
                        cell.bumpVelocity = -85f
                        spawnBlockContent(cell, tx, ty)
                        cell.hitsRemaining--
                        if (cell.hitsRemaining <= 0) {
                            cell.type = TileType.USED_BLOCK
                            cell.content = BlockContent.NONE
                        }
                    }
                    BlockContent.POWER_UP, BlockContent.STAR, BlockContent.ONE_UP -> {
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
        when (cell.content) {
            BlockContent.COIN, BlockContent.MULTI_COIN -> {
                popCoins += PopCoin(x = bx, y = by - 12f)
                collectCoin(bx, by - 16f)
            }
            BlockContent.POWER_UP -> {
                val itemType = if (mario.form == MarioForm.SMALL || mario.akLevel < 4) {
                    ItemType.SUPER_MUSHROOM
                } else {
                    ItemType.FIRE_FLOWER
                }
                activeArea.items += ItemEntity(
                    id = nextProjectileId++,
                    type = itemType,
                    x = bx,
                    y = by,
                    vx = if (itemType == ItemType.SUPER_MUSHROOM) 52f else 0f,
                    emergeRemaining = TILE_SIZE
                )
                audio.playSfx(SfxType.POWERUP_APPEAR)
            }
            BlockContent.ONE_UP -> {
                activeArea.items += ItemEntity(
                    id = nextProjectileId++,
                    type = ItemType.ONE_UP_MUSHROOM,
                    x = bx,
                    y = by,
                    vx = 52f,
                    emergeRemaining = TILE_SIZE
                )
                audio.playSfx(SfxType.POWERUP_APPEAR)
            }
            BlockContent.STAR -> {
                activeArea.items += ItemEntity(
                    id = nextProjectileId++,
                    type = ItemType.STARMAN,
                    x = bx,
                    y = by,
                    vx = 68f,
                    vy = -170f,
                    emergeRemaining = TILE_SIZE
                )
                audio.playSfx(SfxType.POWERUP_APPEAR)
            }
            BlockContent.NONE -> audio.playSfx(SfxType.BUMP)
        }
    }

    private fun spawnBrickParticles(x: Float, y: Float) {
        brickParticles += BrickParticle(x, y, -65f, -240f)
        brickParticles += BrickParticle(x + 8f, y, 65f, -240f)
        brickParticles += BrickParticle(x, y + 8f, -50f, -160f)
        brickParticles += BrickParticle(x + 8f, y + 8f, 50f, -160f)
    }

    private fun checkPipeWarp(input: InputState): Boolean {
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
        activeArea = if (target.toSubArea && currentLevel.subArea != null) {
            currentLevel.subArea!!
        } else {
            currentLevel.mainArea
        }
        mario.x = target.destX
        mario.y = target.destY
        mario.vx = 0f
        mario.vy = 0f
        cameraX = (mario.x - viewportWidthPx * 0.35f).coerceIn(
            0f,
            (activeArea.widthTiles * TILE_SIZE - viewportWidthPx).coerceAtLeast(0f)
        )
        phase = GamePhase.PLAYING
        if (settings.musicEnabled) {
            audio.setMusic(activeArea.theme, starActive = mario.starTimer > 0f)
        }
    }

    private fun updateItems(dt: Float) {
        val iter = activeArea.items.iterator()
        while (iter.hasNext()) {
            val item = iter.next()
            if (item.collected) {
                iter.remove()
                continue
            }
            if (item.emergeRemaining > 0f) {
                val step = (28f * dt).coerceAtMost(item.emergeRemaining)
                item.y -= step
                item.emergeRemaining -= step
            } else if (item.type == ItemType.STATIC_COIN && settings.coinMagnetEnabled) {
                val dx = (mario.x + mario.width * 0.5f) - (item.x + 8f)
                val dy = (mario.y + mario.height * 0.5f) - (item.y + 8f)
                val dist = sqrt(dx * dx + dy * dy)
                if (dist in 1f..62f) {
                    item.x += (dx / dist) * 165f * dt
                    item.y += (dy / dist) * 165f * dt
                }
            } else if (item.type == ItemType.SUPER_MUSHROOM || item.type == ItemType.ONE_UP_MUSHROOM || item.type == ItemType.STARMAN) {
                item.vy = (item.vy + 760f * dt).coerceAtMost(280f)
                item.x += item.vx * dt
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
                    item.vy = if (item.type == ItemType.STARMAN) -200f else 0f
                }
            }

            if (aabbOverlap(mario.x, mario.y, mario.width, mario.height, item.x + 1f, item.y + 1f, 14f, 14f)) {
                item.collected = true
                when (item.type) {
                    ItemType.STATIC_COIN -> collectCoin(item.x, item.y)
                    ItemType.SUPER_MUSHROOM -> {
                        if (mario.form == MarioForm.SMALL) {
                            mario.y -= 14f
                            mario.form = MarioForm.SUPER
                            mario.growTimer = 0.55f
                        }
                        mario.hasAk47 = true
                        val newLv = (mario.akLevel + 1).coerceIn(1, 4)
                        val leveledUp = newLv > mario.akLevel
                        mario.akLevel = newLv
                        mario.akAmmo = mario.akMagCapacity
                        mario.akReloadTimer = 0f
                        val label = when {
                            newLv == 1 -> "AK-47 LV.1!"
                            newLv >= 4 -> "AK-47 MAX!"
                            else -> "AK-47 LV.$newLv!"
                        }
                        val color = when (newLv) {
                            2 -> 0xFFFDE047L
                            3 -> 0xFF22D3EEL
                            4 -> 0xFFFB7185L
                            else -> 0xFFFACC15L
                        }
                        if (leveledUp) {
                            scorePopups += ScorePopup(label, item.x, item.y - 12f, color)
                            audio.playSfx(SfxType.AK47_EQUIP)
                        }
                        addScore(1000, item.x, item.y)
                        audio.playSfx(SfxType.POWERUP_COLLECT)
                    }
                    ItemType.FIRE_FLOWER -> {
                        if (mario.form == MarioForm.SMALL) {
                            mario.y -= 14f
                        }
                        mario.form = MarioForm.FIRE
                        mario.hasAk47 = true
                        val newLv = (mario.akLevel + 1).coerceIn(1, 4)
                        val leveledUp = newLv > mario.akLevel
                        mario.akLevel = newLv
                        mario.akAmmo = mario.akMagCapacity
                        mario.akReloadTimer = 0f
                        mario.growTimer = 0.55f
                        if (leveledUp) {
                            val label = if (newLv >= 4) "AK-47 MAX!" else "AK-47 LV.$newLv!"
                            scorePopups += ScorePopup(label, item.x, item.y - 12f, 0xFFFB7185L)
                            audio.playSfx(SfxType.AK47_EQUIP)
                        }
                        addScore(1000, item.x, item.y)
                        audio.playSfx(SfxType.POWERUP_COLLECT)
                    }
                    ItemType.ONE_UP_MUSHROOM -> {
                        lives++
                        scorePopups += ScorePopup("1UP", item.x, item.y - 6f, 0xFF4ADE80L)
                        audio.playSfx(SfxType.ONE_UP)
                    }
                    ItemType.STARMAN -> {
                        mario.starTimer = 10f
                        addScore(1000, item.x, item.y)
                        audio.playSfx(SfxType.POWERUP_COLLECT)
                        if (settings.musicEnabled) {
                            audio.setMusic(activeArea.theme, starActive = true)
                        }
                    }
                }
            }
        }
    }

    private fun updateBullets(dt: Float) {
        val iter = bullets.iterator()
        while (iter.hasNext()) {
            val b = iter.next()
            val prevX = b.x
            val prevY = b.y
            b.x += b.vx * dt
            b.y += b.vy * dt
            b.life -= dt

            if (b.life <= 0f || b.x < cameraX - 24f || b.x > cameraX + viewportWidthPx + 48f) {
                iter.remove()
                continue
            }

            // Solid wall check
            val tx = ((b.x + 3f) / TILE_SIZE).toInt()
            val ty = ((b.y + 1f) / TILE_SIZE).toInt()
            if (isSolidTileAt(tx, ty)) {
                spawnImpactSparks(b.x, b.y, 0xFFFACC15L)
                iter.remove()
                continue
            }

            // Enemy hit check (swept X interval to prevent tunneling at high bullet speed)
            val segMinX = minOf(prevX, b.x)
            val segMaxX = maxOf(prevX, b.x) + 6f
            val segMinY = minOf(prevY, b.y)
            val segMaxY = maxOf(prevY, b.y) + 3f

            var hitEnemy = false
            for (e in activeArea.enemies) {
                if (e.dead || !e.active || e.state == EnemyState.FLIPPED_DYING || e.state == EnemyState.SQUISHED) continue
                if (e.type == EnemyType.PODOBOO) continue
                if (segMaxX >= e.x && segMinX <= e.x + e.width && segMaxY >= e.y && segMinY <= e.y + e.height) {
                    hitEnemy = true
                    e.hitFlashTimer = 0.08f
                    val hitSparkColor = when (b.weaponLevel) {
                        2 -> 0xFFFDE047L
                        3 -> 0xFF22D3EEL
                        4 -> 0xFFFB7185L
                        else -> 0xFFEF4444L
                    }
                    when (e.type) {
                        EnemyType.BUZZY_BEETLE -> {
                            e.bulletHits += b.damage
                            spawnImpactSparks(b.x, b.y, if (b.weaponLevel >= 3) 0xFF22D3EEL else 0xFF93C5FDL)
                            if (e.bulletHits >= 3) {
                                e.state = EnemyState.FLIPPED_DYING
                                e.vy = -140f
                                e.vx = if (b.vx > 0f) 55f else -55f
                                addScore(200, e.x, e.y)
                                audio.playSfx(SfxType.KICK)
                            } else {
                                audio.playSfx(SfxType.RICOCHET)
                            }
                        }
                        EnemyType.BOWSER -> {
                            val dmg = b.damage + (if (b.isFireInfused) 1 else 0)
                            e.hp -= dmg
                            spawnImpactSparks(b.x, b.y, hitSparkColor)
                            if (e.hp <= 0) {
                                e.state = EnemyState.FLIPPED_DYING
                                e.vy = -120f
                                addScore(5000, e.x, e.y)
                                audio.playSfx(SfxType.BOWSER_FALL)
                            } else {
                                audio.playSfx(SfxType.BUMP)
                            }
                        }
                        else -> {
                            e.state = EnemyState.FLIPPED_DYING
                            e.vy = -155f
                            e.vx = if (b.vx > 0f) 75f else -75f
                            spawnImpactSparks(b.x, b.y, hitSparkColor)
                            addScore(200, e.x, e.y)
                            audio.playSfx(SfxType.KICK)
                        }
                    }
                    break
                }
            }
            if (hitEnemy) {
                iter.remove()
            }
        }
    }

    private fun spawnImpactSparks(x: Float, y: Float, colorArgb: Long) {
        for (i in 0..4) {
            sparks += SparkParticle(
                x = x,
                y = y,
                vx = (Random.nextFloat() - 0.5f) * 140f,
                vy = (Random.nextFloat() - 0.5f) * 140f,
                colorArgb = colorArgb,
                size = 2.2f,
                life = 0.18f,
                maxLife = 0.18f
            )
        }
    }

    private fun spawnFireball() {
        val dir = if (mario.facingRight) 1f else -1f
        fireballs += FireballEntity(
            id = nextProjectileId++,
            x = if (mario.facingRight) mario.x + mario.width else mario.x - 8f,
            y = mario.y + 8f,
            vx = dir * 225f,
            vy = 40f
        )
        mario.fireThrowTimer = 0.14f
        audio.playSfx(SfxType.FIREBALL)
    }

    private fun updateFireballs(dt: Float) {
        val iter = fireballs.iterator()
        while (iter.hasNext()) {
            val fb = iter.next()
            fb.animTimer += dt
            if (fb.explodingTimer > 0f) {
                fb.explodingTimer -= dt
                if (fb.explodingTimer <= 0f) iter.remove()
                continue
            }
            if (!fb.alive || fb.x < cameraX - 16f || fb.x > cameraX + viewportWidthPx + 32f || fb.y > WORLD_HEIGHT_PX + 16f) {
                iter.remove()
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

            for (e in activeArea.enemies) {
                if (e.dead || !e.active || e.state == EnemyState.FLIPPED_DYING || e.state == EnemyState.SQUISHED) continue
                if (e.type == EnemyType.PODOBOO) continue
                if (aabbOverlap(fb.x, fb.y, 8f, 8f, e.x, e.y, e.width, e.height)) {
                    fb.explodingTimer = 0.12f
                    if (e.type == EnemyType.BUZZY_BEETLE) {
                        audio.playSfx(SfxType.BUMP)
                    } else if (e.type == EnemyType.BOWSER) {
                        e.hp -= 3
                        e.hitFlashTimer = 0.12f
                        audio.playSfx(SfxType.KICK)
                        if (e.hp <= 0) {
                            e.state = EnemyState.FLIPPED_DYING
                            e.vy = -120f
                            addScore(5000, e.x, e.y)
                            audio.playSfx(SfxType.BOWSER_FALL)
                        }
                    } else {
                        e.state = EnemyState.FLIPPED_DYING
                        e.vy = -150f
                        e.vx = if (fb.vx > 0f) 55f else -55f
                        addScore(200, e.x, e.y)
                        audio.playSfx(SfxType.KICK)
                    }
                    break
                }
            }
        }
    }

    private fun updateEnemies(dt: Float) {
        val iter = activeArea.enemies.iterator()
        while (iter.hasNext()) {
            val e = iter.next()
            if (e.dead) {
                iter.remove()
                continue
            }
            if (e.hitFlashTimer > 0f) e.hitFlashTimer = (e.hitFlashTimer - dt).coerceAtLeast(0f)
            if (!e.active) {
                if (e.x <= cameraX + viewportWidthPx + 40f) e.active = true else continue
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
                else -> {}
            }

            when (e.type) {
                EnemyType.PIRANHA_PLANT -> updatePiranha(e)
                EnemyType.PODOBOO -> updatePodoboo(e, dt)
                EnemyType.BOWSER -> updateBowser(e, dt)
                else -> updateWalkingOrShellEnemy(e, dt)
            }

            if (e.y > WORLD_HEIGHT_PX + 24f) {
                e.dead = true
                continue
            }

            if (e.state == EnemyState.SHELL_MOVING) {
                for (other in activeArea.enemies) {
                    if (other.id == e.id || other.dead || !other.active) continue
                    if (other.state == EnemyState.FLIPPED_DYING || other.state == EnemyState.SQUISHED) continue
                    if (other.type == EnemyType.PODOBOO || other.type == EnemyType.BOWSER) continue
                    if (aabbOverlap(e.x, e.y, e.width, e.height, other.x, other.y, other.width, other.height)) {
                        other.state = EnemyState.FLIPPED_DYING
                        other.vy = -150f
                        other.vx = if (e.vx > 0f) 55f else -55f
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
                if (phase != GamePhase.PLAYING) return
            }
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
            e.vy = -275f
        }
    }

    private fun updateBowser(e: EnemyEntity, dt: Float) {
        e.facingRight = mario.x > e.x
        e.x += e.vx * dt
        if (e.x < e.minX) {
            e.x = e.minX; e.vx = abs(e.vx)
        } else if (e.x > e.maxX) {
            e.x = e.maxX; e.vx = -abs(e.vx)
        }

        e.jumpTimer -= dt
        if (e.jumpTimer <= 0f && e.vy == 0f) {
            e.vy = -175f
            e.jumpTimer = 2.2f
        }
        e.vy += 580f * dt
        e.y += e.vy * dt
        val groundY = 9f * TILE_SIZE - e.height
        if (e.y >= groundY) {
            e.y = groundY; e.vy = 0f
        }

        e.fireTimer -= dt
        if (e.fireTimer <= 0f && abs(mario.x - e.x) < 220f) {
            e.fireTimer = 2.3f
            bowserFires += BowserFireEntity(
                id = nextProjectileId++,
                x = e.x - 10f,
                y = e.y + 6f,
                targetY = mario.y.coerceIn(5f * TILE_SIZE, 8.2f * TILE_SIZE),
                vx = if (e.facingRight) 95f else -95f
            )
            audio.playSfx(SfxType.FIREBALL)
        }
    }

    private fun updateWalkingOrShellEnemy(e: EnemyEntity, dt: Float) {
        val gravity = if (e.type == EnemyType.PARATROOPA) 520f else 760f
        e.vy = (e.vy + gravity * dt).coerceAtMost(290f)

        e.x += e.vx * dt
        val leftT = (e.x / TILE_SIZE).toInt()
        val rightT = ((e.x + e.width) / TILE_SIZE).toInt()
        val topT = ((e.y + 2f) / TILE_SIZE).toInt()
        val bottomT = ((e.y + e.height - 2f) / TILE_SIZE).toInt()

        var hitWall = false
        for (ty in topT..bottomT) {
            if (e.vx > 0f && isSolidTileAt(rightT, ty)) {
                e.x = rightT * TILE_SIZE - e.width - 0.5f
                e.vx = -abs(e.vx)
                hitWall = true
                break
            } else if (e.vx < 0f && isSolidTileAt(leftT, ty)) {
                e.x = (leftT + 1) * TILE_SIZE + 0.5f
                e.vx = abs(e.vx)
                hitWall = true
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

            if (e.type == EnemyType.RED_KOOPA && e.state == EnemyState.WALKING) {
                val aheadX = if (e.vx > 0f) ((e.x + e.width + 2f) / TILE_SIZE).toInt() else ((e.x - 2f) / TILE_SIZE).toInt()
                if (!isSolidTileAt(aheadX, footT)) {
                    e.vx = -e.vx
                    e.facingRight = e.vx > 0f
                }
            }
        }
    }

    private fun handleMarioEnemyContact(e: EnemyEntity) {
        if (mario.starTimer > 0f || mario.dashTimer > 0f) {
            if (e.type != EnemyType.BOWSER && e.type != EnemyType.PODOBOO) {
                e.state = EnemyState.FLIPPED_DYING
                e.vy = -160f
                e.vx = if (mario.x < e.x) 60f else -60f
                spawnImpactSparks(e.x + e.width * 0.5f, e.y + e.height * 0.5f, 0xFF06B6D4L)
                addScore(200, e.x, e.y)
                audio.playSfx(SfxType.KICK)
            }
            return
        }

        val canStomp = e.type != EnemyType.PIRANHA_PLANT &&
            e.type != EnemyType.PODOBOO &&
            e.type != EnemyType.BOWSER &&
            mario.vy > 0f &&
            (mario.y + mario.height) - e.y <= 11f

        if (canStomp) {
            mario.y = e.y - mario.height
            mario.vy = -215f
            mario.doubleJumpUsed = false
            mario.stompCombo++
            when (e.type) {
                EnemyType.GOOMBA -> {
                    e.state = EnemyState.SQUISHED
                    e.stateTimer = 0.45f
                    awardComboScore(mario.stompCombo, e.x, e.y)
                    audio.playSfx(SfxType.STOMP)
                }
                EnemyType.PARATROOPA -> {
                    val newKoopa = e.copy(type = EnemyType.GREEN_KOOPA, vy = 0f)
                    val idx = activeArea.enemies.indexOfFirst { it.id == e.id }
                    if (idx >= 0) activeArea.enemies[idx] = newKoopa
                    awardComboScore(mario.stompCombo, e.x, e.y)
                    audio.playSfx(SfxType.STOMP)
                }
                EnemyType.GREEN_KOOPA, EnemyType.RED_KOOPA, EnemyType.BUZZY_BEETLE -> {
                    if (e.state == EnemyState.WALKING || e.state == EnemyState.SHELL_MOVING) {
                        e.state = EnemyState.SHELL_IDLE
                        e.vx = 0f
                        e.height = 14f
                        e.y += 6f
                        awardComboScore(mario.stompCombo, e.x, e.y)
                        audio.playSfx(SfxType.STOMP)
                    } else if (e.state == EnemyState.SHELL_IDLE) {
                        kickShell(e)
                    }
                }
                else -> {}
            }
            return
        }

        if (e.state == EnemyState.SHELL_IDLE) {
            kickShell(e)
            return
        }

        if (e.state == EnemyState.SHELL_MOVING && e.stateTimer > 0f) return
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
            bar.angle += bar.angularSpeed * dt
            for (i in 0 until bar.count) {
                val dist = i * 8f
                val fx = bar.centerX + cos(bar.angle) * dist - 3f
                val fy = bar.centerY + sin(bar.angle) * dist - 3f
                if (aabbOverlap(mario.x + 2f, mario.y + 2f, mario.width - 4f, mario.height - 4f, fx, fy, 6f, 6f)) {
                    damageMario()
                    if (phase != GamePhase.PLAYING) return
                }
            }
        }
    }

    private fun updateBowserFires(dt: Float) {
        val iter = bowserFires.iterator()
        while (iter.hasNext()) {
            val bf = iter.next()
            bf.animTimer += dt
            bf.x += bf.vx * dt
            if (abs(bf.y - bf.targetY) > 1f) {
                bf.y += kotlin.math.sign(bf.targetY - bf.y) * 35f * dt
            }
            if (bf.x < cameraX - 32f || bf.x > cameraX + viewportWidthPx + 64f) {
                iter.remove()
                continue
            }
            if (aabbOverlap(mario.x + 2f, mario.y + 2f, mario.width - 4f, mario.height - 4f, bf.x + 2f, bf.y + 2f, 16f, 6f)) {
                damageMario()
                if (phase != GamePhase.PLAYING) return
            }
        }
    }

    private fun damageMario() {
        if (mario.invulnerableTimer > 0f || mario.starTimer > 0f || mario.dashTimer > 0f) return
        if (mario.form != MarioForm.SMALL) {
            mario.form = MarioForm.SMALL
            mario.hasAk47 = false
            mario.akLevel = 0
            mario.invulnerableTimer = 2.0f
            mario.y += 14f
            audio.playSfx(SfxType.PIPE)
        } else {
            triggerDeath()
        }
    }

    private fun triggerDeath() {
        if (phase == GamePhase.DYING) return
        phase = GamePhase.DYING
        phaseTimer = 2.8f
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
            heightRatio > 0.85f -> 5000
            heightRatio > 0.65f -> 2000
            heightRatio > 0.45f -> 800
            heightRatio > 0.25f -> 400
            else -> 100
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
            phaseTimer = 3.2f
            audio.playSfx(SfxType.STAGE_CLEAR)
        }
    }

    fun getFlagY(): Float = flagpoleFlagY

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
                addScore(pts)
            }
        }
        phaseTimer -= dt
        if (phaseTimer <= 0f && timeRemaining <= 0.5f) {
            stage++
            if (stage > 4) phase = GamePhase.VICTORY else beginStageIntro()
        }
    }

    private fun checkAxeCollision(): Boolean {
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
        phase = GamePhase.BOWSER_DEFEAT
        phaseTimer = 4.6f
        mario.vx = 0f
        mario.vy = 0f
        bowserFires.clear()
        bridgeCollapseIndex = activeArea.bridgeEndTileX ?: 130
        bridgeCollapseTimer = 0f
        castleMessage = "آفرین قهرمان!"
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
                bridgeCollapseTimer = 0.06f
                if (bridgeCollapseIndex < startX) {
                    val bowser = activeArea.enemies.firstOrNull { it.type == EnemyType.BOWSER }
                    if (bowser != null && bowser.state != EnemyState.FLIPPED_DYING) {
                        bowser.state = EnemyState.FLIPPED_DYING
                        bowser.vy = 20f
                        addScore(5000, bowser.x, bowser.y)
                    }
                    audio.playSfx(SfxType.STAGE_CLEAR)
                }
            }
        } else {
            val bowser = activeArea.enemies.firstOrNull { it.type == EnemyType.BOWSER }
            if (bowser != null && !bowser.dead) {
                bowser.vy += 650f * dt
                bowser.y += bowser.vy * dt
                if (bowser.y > WORLD_HEIGHT_PX + 24f) bowser.dead = true
            }
            val targetX = 138f * TILE_SIZE
            if (mario.x < targetX) {
                mario.x += 58f * dt
                mario.animDistance += 58f * dt
                mario.vy = (mario.vy + 760f * dt).coerceAtMost(260f)
                val prevBottom = mario.y + mario.height
                mario.y += mario.vy * dt
                resolveVerticalTiles(prevBottom)
            } else {
                castleMessage = "تبریک! پرنسس نجات یافت!"
            }
        }

        phaseTimer -= dt
        if (phaseTimer <= 0f) phase = GamePhase.VICTORY
    }

    private fun updateParticlesAndPopups(dt: Float) {
        val bpIter = brickParticles.iterator()
        while (bpIter.hasNext()) {
            val p = bpIter.next()
            p.vy += 850f * dt
            p.x += p.vx * dt
            p.y += p.vy * dt
            p.rotation += 480f * dt
            p.life -= dt
            if (p.life <= 0f) bpIter.remove()
        }

        val scIter = shellCasings.iterator()
        while (scIter.hasNext()) {
            val sc = scIter.next()
            sc.vy += 760f * dt
            sc.x += sc.vx * dt
            sc.y += sc.vy * dt
            sc.angle += 720f * dt
            sc.life -= dt
            if (sc.life <= 0f || sc.y > WORLD_HEIGHT_PX + 8f) scIter.remove()
        }

        val spkIter = sparks.iterator()
        while (spkIter.hasNext()) {
            val sp = spkIter.next()
            sp.x += sp.vx * dt
            sp.y += sp.vy * dt
            sp.life -= dt
            if (sp.life <= 0f) spkIter.remove()
        }

        val dgIter = dashGhosts.iterator()
        while (dgIter.hasNext()) {
            val dg = dgIter.next()
            dg.life -= dt
            if (dg.life <= 0f) dgIter.remove()
        }

        val pcIter = popCoins.iterator()
        while (pcIter.hasNext()) {
            val c = pcIter.next()
            c.vy += 900f * dt
            c.y += c.vy * dt
            c.animTimer += dt
            c.life -= dt
            if (c.life <= 0f) pcIter.remove()
        }

        val spIter = scorePopups.iterator()
        while (spIter.hasNext()) {
            val s = spIter.next()
            s.y -= 28f * dt
            s.life -= dt
            if (s.life <= 0f) spIter.remove()
        }
    }

    private fun collectCoin(x: Float, y: Float) {
        coins++
        addScore(200, x, y)
        audio.playSfx(SfxType.COIN)
        if (coins >= 100) {
            coins -= 100
            lives++
            scorePopups += ScorePopup("1UP", x, y - 10f, 0xFF4ADE80L)
            audio.playSfx(SfxType.ONE_UP)
        }
    }

    private fun awardComboScore(combo: Int, x: Float, y: Float) {
        val pts = when (combo) {
            1 -> 100; 2 -> 200; 3 -> 400; 4 -> 500; 5 -> 800
            6 -> 1000; 7 -> 2000; 8 -> 4000; 9 -> 8000
            else -> {
                lives++
                scorePopups += ScorePopup("1UP", x, y - 6f, 0xFF4ADE80L)
                audio.playSfx(SfxType.ONE_UP)
                return
            }
        }
        addScore(pts, x, y)
    }

    private fun addScore(points: Int, popupX: Float? = null, popupY: Float? = null) {
        score += points
        if (score > topScore) {
            topScore = score
            onTopScoreChanged(topScore)
        }
        if (popupX != null && popupY != null) {
            scorePopups += ScorePopup(points.toString(), popupX, popupY)
        }
    }

    private fun isSolidTileAt(tx: Int, ty: Int): Boolean {
        if (ty < 0 || ty >= WORLD_HEIGHT_TILES) return false
        if (tx < 0 || tx >= activeArea.widthTiles) return false
        return when (activeArea.grid[tx][ty].type) {
            TileType.GROUND, TileType.BRICK, TileType.QUESTION, TileType.USED_BLOCK,
            TileType.HARD_BLOCK, TileType.CASTLE_BRICK, TileType.PIPE_TL, TileType.PIPE_TR,
            TileType.PIPE_BL, TileType.PIPE_BR, TileType.BRIDGE,
            TileType.TREE_TOP_LEFT, TileType.TREE_TOP_MID, TileType.TREE_TOP_RIGHT -> true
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
