package com.example.game.engine

import com.example.game.audio.ChiptuneEngine
import com.example.game.audio.VoiceCue
import com.example.game.model.*
import kotlin.math.abs
import kotlin.random.Random

internal object RandomEventSystem {

    fun update(engine: GameEngine, dt: Float) {
        // Decay gravity shift & flood water smoothly
        if (engine.gravityShiftTimer > 0f) {
            engine.gravityShiftTimer = (engine.gravityShiftTimer - dt).coerceAtLeast(0f)
        }
        val active = engine.activeEvent
        if (active == null) {
            if (engine.flashFloodY < WORLD_HEIGHT_PX + 16f) {
                engine.flashFloodY = (engine.flashFloodY + 28f * dt).coerceAtMost(WORLD_HEIGHT_PX + 16f)
            }
            val chaosOn = engine.settings.unexpectedEventsEnabled || engine.gameMode == GameMode.CHALLENGE
            val allowEvents = chaosOn || engine.stage >= 2 || engine.gameMode == GameMode.SURVIVAL
            if (!allowEvents || engine.getActiveBoss() != null || engine.inSubArea) return

            engine.eventCooldownTimer -= dt
            if (engine.eventCooldownTimer <= 0f) {
                val baseInterval = if (chaosOn) {
                    when (engine.difficulty) {
                        DifficultyLevel.EASY -> 14f
                        DifficultyLevel.NORMAL -> 12f
                        DifficultyLevel.HARD -> 10.5f
                        else -> 9.0f
                    }
                } else {
                    when (engine.difficulty) {
                        DifficultyLevel.EASY -> 34f
                        DifficultyLevel.NORMAL -> 28f
                        DifficultyLevel.HARD -> 24f
                        DifficultyLevel.VERY_HARD -> 20f
                        DifficultyLevel.LEGENDARY -> 17f
                        DifficultyLevel.NIGHTMARE -> 15f
                    }
                }
                engine.eventCooldownTimer = baseInterval + Random.nextFloat() * if (chaosOn) 5f else 8f
                triggerRandomEvent(engine)
            }
            return
        }

        // Handle active event telegraph -> execution
        if (active.telegraphRemaining > 0f) {
            val nextTele = (active.telegraphRemaining - dt).coerceAtLeast(0f)
            engine.activeEvent = active.copy(telegraphRemaining = nextTele)
            if (nextTele <= 0f && !active.triggered) {
                executeEventStart(engine, active)
            }
            return
        }

        // Ongoing effects during activeRemaining
        active.activeRemaining -= dt
        engine.eventSpawnTimer -= dt
        when (active.type) {
            DynamicEventType.FALLING_BOULDERS -> {
                if (engine.eventSpawnTimer <= 0f && engine.bossProjectiles.size < 8) {
                    engine.eventSpawnTimer = 0.58f
                    val dropX = (engine.mario.x - 40f + Random.nextFloat() * 140f)
                        .safeCoerceIn(engine.cameraX + 12f, engine.cameraX + engine.viewportWidthPx.coerceAtLeast(36f) - 12f)
                    engine.bossProjectiles += BossProjectileEntity(
                        id = engine.allocId(),
                        kind = BossProjectileKind.ROCK,
                        x = dropX,
                        y = -8f,
                        vx = (Random.nextFloat() - 0.5f) * 24f,
                        vy = 95f,
                        gravity = 210f,
                        damageWidth = 10f,
                        damageHeight = 10f
                    )
                }
            }
            DynamicEventType.LIGHTNING_STORM -> {
                if (engine.eventSpawnTimer <= 0f && engine.bossProjectiles.size < 8) {
                    engine.eventSpawnTimer = 0.68f
                    val strikeX = (engine.mario.x - 24f + Random.nextFloat() * 110f)
                        .safeCoerceIn(engine.cameraX + 16f, engine.cameraX + engine.viewportWidthPx.coerceAtLeast(48f) - 16f)
                    engine.lightningArcs += LightningArcEffect(
                        listOf(strikeX to 0f, strikeX + 6f to 70f, strikeX - 4f to 140f, strikeX to 208f)
                    )
                    engine.bossProjectiles += BossProjectileEntity(
                        id = engine.allocId(),
                        kind = BossProjectileKind.DARK_ORB,
                        x = strikeX - 4f,
                        y = 4f,
                        vx = 0f,
                        vy = 210f,
                        gravity = 0f,
                        damageWidth = 10f,
                        damageHeight = 12f
                    )
                    engine.audio.playSfx(ChiptuneEngine.SfxType.MAGIC_LIGHTNING)
                }
            }
            DynamicEventType.FLASH_FLOOD -> {
                val targetFloodY = 10.6f * TILE_SIZE
                if (engine.flashFloodY > targetFloodY) {
                    engine.flashFloodY = (engine.flashFloodY - 45f * dt).coerceAtLeast(targetFloodY)
                }
                if (engine.mario.y + engine.mario.height > engine.flashFloodY + 4f) {
                    engine.mario.inWater = true
                }
            }
            DynamicEventType.GRAVITY_SHIFT -> {
                engine.gravityShiftTimer = 0.25f
            }
            else -> {}
        }

        if (active.activeRemaining <= 0f) {
            engine.activeEvent = null
            engine.addPopup("پایان رویداد!", engine.mario.x, engine.mario.y - 18f, 0xFF34D399L)
        }
    }

    private fun triggerRandomEvent(engine: GameEngine) {
        val candidates = DynamicEventType.entries.filter {
            if (engine.activeArea.isUnderwaterStage && it == DynamicEventType.FLASH_FLOOD) false
            else if (engine.activeArea.flagpoleX == null && it == DynamicEventType.TIMED_ESCAPE) false
            else true
        }
        val chosen = candidates[Random.nextInt(candidates.size)]
        val duration = when (chosen) {
            DynamicEventType.ENEMY_HORDE, DynamicEventType.PIPE_AMBUSH -> 4.5f
            DynamicEventType.TIMED_ESCAPE -> 10.0f
            DynamicEventType.SURPRISE_MINIBOSS -> 8.0f
            else -> 7.5f
        }
        engine.activeEvent = ActiveDynamicEvent(
            type = chosen,
            telegraphRemaining = 2.2f,
            activeRemaining = duration,
            triggered = false,
            targetX = (engine.mario.x + 56f).coerceAtMost(engine.activeArea.widthTiles * TILE_SIZE - 32f)
        )
        engine.audio.playSfx(ChiptuneEngine.SfxType.DANGER_ALERT)
        engine.triggerDialogue(VoiceCue.EVENT_WARNING, chosen.warningText)
        engine.addPopup("⚠ ${chosen.persianTitle}", engine.mario.x, engine.mario.y - 24f, chosen.accentArgb)
    }

    private fun executeEventStart(engine: GameEngine, active: ActiveDynamicEvent) {
        engine.activeEvent = active.copy(triggered = true)
        val m = engine.mario
        val maxX = (engine.activeArea.widthTiles - 3) * TILE_SIZE
        when (active.type) {
            DynamicEventType.ENEMY_HORDE -> {
                val types = listOf(EnemyType.FAST_RUNNER, EnemyType.SHADOW_ASSASSIN, EnemyType.MINI_DRAGON)
                for (i in 0 until 3) {
                    val sx = (m.x + 88f + i * 26f).safeCoerceIn(24f, maxX)
                    val et = types[i % types.size]
                    engine.activeArea.enemies += EnemyEntity(
                        id = engine.allocId(),
                        type = et,
                        x = sx,
                        y = if (et == EnemyType.MINI_DRAGON) 5f * TILE_SIZE else 11f * TILE_SIZE,
                        vx = -62f * engine.difficulty.enemySpeedMult,
                        vy = 0f,
                        active = true,
                        hp = 3,
                        maxHp = 3
                    )
                }
            }
            DynamicEventType.PIPE_AMBUSH -> {
                for (off in listOf(-48f, 64f)) {
                    val sx = (m.x + off).safeCoerceIn(24f, maxX)
                    engine.activeArea.enemies += EnemyEntity(
                        id = engine.allocId(),
                        type = EnemyType.BOMB_OMB,
                        x = sx,
                        y = 11f * TILE_SIZE,
                        vx = if (off < 0f) 48f else -48f,
                        vy = -120f,
                        active = true,
                        hp = 2,
                        maxHp = 2
                    )
                }
            }
            DynamicEventType.GIANT_PURSUER -> {
                val sx = (m.x - 84f).coerceAtLeast(engine.cameraX + 8f)
                engine.activeArea.enemies += EnemyEntity(
                    id = engine.allocId(),
                    type = EnemyType.GIANT_BRUTE,
                    x = sx,
                    y = 10f * TILE_SIZE,
                    vx = 78f * engine.difficulty.enemySpeedMult,
                    vy = 0f,
                    width = 20f,
                    height = 24f,
                    active = true,
                    hp = 6,
                    maxHp = 6
                )
            }
            DynamicEventType.TIMED_ESCAPE -> {
                m.speedBoostTimer = maxOf(m.speedBoostTimer, 8f)
                engine.activeArea.items += ItemEntity(
                    id = engine.allocId(),
                    type = ItemType.SPEED_MUSHROOM,
                    x = (m.x + 36f).coerceAtMost(maxX),
                    y = 3f * TILE_SIZE,
                    vx = 0f,
                    vy = 24f,
                    parachute = true
                )
            }
            DynamicEventType.SURPRISE_MINIBOSS -> {
                if (engine.getActiveBoss() == null) {
                    val sx = (m.x + 92f).safeCoerceIn(32f, maxX)
                    val hp = (6 * engine.difficulty.bossHpMult).toInt().coerceAtLeast(4)
                    engine.activeArea.enemies += EnemyEntity(
                        id = engine.allocId(),
                        type = EnemyType.MAGIKOOPA,
                        x = sx,
                        y = 6f * TILE_SIZE,
                        vx = -42f,
                        vy = 0f,
                        width = 18f,
                        height = 22f,
                        minX = (sx - 56f).coerceAtLeast(16f),
                        maxX = (sx + 56f).coerceAtMost(maxX),
                        active = true,
                        hp = hp,
                        maxHp = hp,
                        bossTitle = "مینی‌باس غافلگیرکننده"
                    )
                }
            }
            DynamicEventType.GRAVITY_SHIFT -> {
                engine.gravityShiftTimer = 7.5f
            }
            else -> {}
        }
    }
}
