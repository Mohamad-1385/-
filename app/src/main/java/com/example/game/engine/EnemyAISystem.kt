package com.example.game.engine

import com.example.game.audio.ChiptuneEngine
import com.example.game.audio.VoiceCue
import com.example.game.model.*
import kotlin.math.abs
import kotlin.math.sin
import kotlin.random.Random

internal object EnemyAISystem {

    fun updateEnemyBehavior(engine: GameEngine, e: EnemyEntity, dt: Float) {
        if (e.dead) return
        if (e.hitFlashTimer > 0f) e.hitFlashTimer = (e.hitFlashTimer - dt).coerceAtLeast(0f)
        if (e.telegraphTimer > 0f) e.telegraphTimer = (e.telegraphTimer - dt).coerceAtLeast(0f)

        // Fire Burn DOT
        if (e.burnTimer > 0f) {
            e.burnTimer -= dt
            e.burnTickTimer -= dt
            if (e.burnTickTimer <= 0f) {
                e.burnTickTimer = 0.55f
                if (e.type.isBoss()) {
                    engine.damageBoss(e, 1, GameEngine.BossHitSource.MAGIC)
                } else {
                    engine.applyEnemyDamage(e, 1, 35f, 0xFFFB923CL, false, ElementType.FIRE)
                    if (e.dead || e.state == EnemyState.FLIPPED_DYING) return
                }
            }
        }

        // Poison DOT
        if (e.poisonTimer > 0f) {
            e.poisonTimer -= dt
            e.poisonTickTimer -= dt
            if (e.poisonTickTimer <= 0f) {
                e.poisonTickTimer = 0.65f
                if (e.type.isBoss()) {
                    engine.damageBoss(e, 1, GameEngine.BossHitSource.MAGIC)
                } else {
                    engine.applyEnemyDamage(e, 1, 20f, 0xFF22C55EL, false, null)
                    if (e.dead || e.state == EnemyState.FLIPPED_DYING) return
                }
            }
        }

        // Freeze state
        if (e.state == EnemyState.FROZEN) {
            e.frozenTimer -= dt
            if (e.frozenTimer <= 0f) e.state = EnemyState.WALKING
            return
        }

        // Rooted state (Water + Earth vine trap)
        if (e.state == EnemyState.ROOTED) {
            e.rootTimer -= dt
            if (e.rootTimer <= 0f) e.state = EnemyState.WALKING
            return
        }

        when (e.type) {
            EnemyType.CHEEP_CHEEP, EnemyType.BLOOPER -> updateAquaticEnemy(engine, e, dt)
            EnemyType.SNIPER_SHYGUY, EnemyType.MAGE_ACOLYTE, EnemyType.FIRE_IMP -> updateRangedEnemy(engine, e, dt)
            EnemyType.FAST_RUNNER -> {
                val dist = engine.mario.x - e.x
                if (abs(dist) < 120f && e.state == EnemyState.WALKING && engine.mario.invisibilityTimer <= 0f) {
                    val chaseDir = if (dist >= 0f) 1f else -1f
                    e.vx = chaseDir * 92f * engine.difficulty.enemySpeedMult
                }
                engine.updateWalkingOrShellEnemy(e, dt)
            }
            EnemyType.SHADOW_ASSASSIN -> updateShadowAssassin(engine, e, dt)
            EnemyType.MINI_DRAGON -> updateMiniDragon(engine, e, dt)
            EnemyType.COMBAT_ROBOT -> updateCombatRobot(engine, e, dt)
            EnemyType.STONE_GOLEM -> updateStoneGolem(engine, e, dt)
            EnemyType.INVISIBLE_STALKER -> updateInvisibleStalker(engine, e, dt)
            EnemyType.SUMMONER -> updateSummoner(engine, e, dt)
            EnemyType.MIMIC_CLONE -> updateMimicClone(engine, e, dt)
            EnemyType.MIMIC_CHEST -> updateMimicChest(engine, e, dt)
            EnemyType.SHIELD_KNIGHT -> updateShieldKnight(engine, e, dt)
            EnemyType.SPIKE_TANK -> updateSpikeTank(engine, e, dt)
            EnemyType.MIRROR_PHANTOM -> updateMirrorPhantom(engine, e, dt)
            EnemyType.AEGIS_MAGE -> updateAegisMage(engine, e, dt)
            EnemyType.CORE_SENTINEL -> updateCoreSentinel(engine, e, dt)
            EnemyType.FOREST_GUARDIAN,
            EnemyType.ICE_MONSTER,
            EnemyType.FIRE_GIANT,
            EnemyType.STONE_GUARDIAN,
            EnemyType.STORM_DRAGON,
            EnemyType.CAVE_HYDRA,
            EnemyType.STORM_TITAN,
            EnemyType.CYBER_OVERLORD,
            EnemyType.SHADOW_KING,
            EnemyType.ANCIENT_COLOSSUS,
            EnemyType.SECRET_OVERLORD -> updateEvolutionWorldBoss(engine, e, dt)
            else -> {
                // Delegate classic enemies & stage 1-4 bosses to existing proven handlers in GameEngine
                engine.updateClassicEnemyOrBoss(e, dt)
            }
        }
    }

    private fun updateShadowAssassin(engine: GameEngine, e: EnemyEntity, dt: Float) {
        val m = engine.mario
        val dist = abs(m.x - e.x)
        if (m.invisibilityTimer > 0f || dist > 150f) {
            e.aiState = TacticalAIState.PATROL
            e.cloakAlpha = 0.85f
            engine.updateWalkingOrShellEnemy(e, dt)
            return
        }
        e.aiState = TacticalAIState.AMBUSH
        e.fireTimer -= dt
        if (dist in 52f..120f && e.fireTimer <= 0f) {
            e.fireTimer = 2.8f / engine.difficulty.enemySpeedMult
            e.telegraphTimer = 0.35f
            e.telegraphLabel = "!"
            // Shadow dash behind Mario
            val behindX = (m.x + if (m.facingRight) -28f else 28f)
                .safeCoerceIn(engine.cameraX + 12f, (engine.activeArea.widthTiles * TILE_SIZE - 24f).coerceAtLeast(24f))
            engine.spawnDustPuff(e.x, e.y + 8f, 0xFFA78BFAL)
            e.x = behindX
            e.y = m.y
            e.cloakAlpha = 1f
            val dir = if (m.x >= e.x) 1f else -1f
            e.vx = dir * 96f * engine.difficulty.enemySpeedMult
        } else {
            e.cloakAlpha = if (dist > 64f) 0.35f else 1f
            val dir = if (m.x >= e.x) 1f else -1f
            e.vx = dir * 74f * engine.difficulty.enemySpeedMult
            engine.updateWalkingOrShellEnemy(e, dt)
        }
    }

    private fun updateMiniDragon(engine: GameEngine, e: EnemyEntity, dt: Float) {
        val speed = engine.difficulty.enemySpeedMult
        e.x += e.vx * speed * dt
        val minBound = if (e.minX > 0f) e.minX else (e.x - 16f).coerceAtLeast(16f)
        val maxBound = if (e.maxX > e.minX) e.maxX else engine.activeArea.widthTiles * TILE_SIZE - 24f
        if (e.x < minBound) { e.x = minBound; e.vx = abs(e.vx).coerceAtLeast(38f) }
        if (e.x > maxBound) { e.x = maxBound; e.vx = -abs(e.vx).coerceAtLeast(38f) }
        e.y = (e.baseY + sin(e.animTimer * 3.2f) * 16f).coerceIn(24f, 165f)
        e.facingRight = engine.mario.x >= e.x

        if (engine.mario.invisibilityTimer > 0f || abs(engine.mario.x - e.x) > 170f) return
        e.fireTimer -= dt
        if (e.fireTimer <= 0f) {
            e.fireTimer = 2.2f / speed
            e.telegraphTimer = 0.25f
            e.telegraphLabel = "!"
            val dir = if (e.facingRight) 1f else -1f
            engine.bossProjectiles += BossProjectileEntity(
                id = engine.allocId(),
                kind = BossProjectileKind.DRAGON_FIRE,
                x = e.x + e.width * 0.5f,
                y = e.y + e.height * 0.6f,
                vx = dir * 115f,
                vy = 38f,
                gravity = 25f,
                damageWidth = 10f,
                damageHeight = 10f
            )
            engine.audio.playSfx(ChiptuneEngine.SfxType.FIREBALL)
        }
    }

    private fun updateCombatRobot(engine: GameEngine, e: EnemyEntity, dt: Float) {
        val m = engine.mario
        val dist = abs(m.x - e.x)
        e.aiState = if (dist < 48f) TacticalAIState.RETREAT else if (dist < 165f) TacticalAIState.CHASE else TacticalAIState.PATROL
        if (m.invisibilityTimer <= 0f && dist < 165f) {
            val dir = if (m.x >= e.x) 1f else -1f
            e.vx = when (e.aiState) {
                TacticalAIState.RETREAT -> -dir * 45f * engine.difficulty.enemySpeedMult
                else -> dir * 48f * engine.difficulty.enemySpeedMult
            }
        }
        engine.updateWalkingOrShellEnemy(e, dt)
        if (m.invisibilityTimer > 0f || dist > 175f) return

        e.fireTimer -= dt
        if (e.fireTimer <= 0f) {
            e.fireTimer = 1.9f / engine.difficulty.enemySpeedMult
            e.telegraphTimer = 0.25f
            e.telegraphLabel = "!"
            val dir = if (m.x >= e.x) 1f else -1f
            e.facingRight = dir > 0f
            engine.bossProjectiles += BossProjectileEntity(
                id = engine.allocId(),
                kind = BossProjectileKind.DARK_ORB,
                x = e.x + e.width * 0.5f,
                y = e.y + 5f,
                vx = dir * 165f,
                vy = 0f,
                gravity = 0f,
                damageWidth = 10f,
                damageHeight = 6f
            )
            engine.audio.playSfx(ChiptuneEngine.SfxType.LASER_BEAM)
        }
    }

    private fun updateStoneGolem(engine: GameEngine, e: EnemyEntity, dt: Float) {
        val m = engine.mario
        val dist = abs(m.x - e.x)
        if (e.hp <= e.maxHp / 3 && dist < 80f) {
            e.aiState = TacticalAIState.RETREAT
            val away = if (m.x >= e.x) -1f else 1f
            e.vx = away * 32f * engine.difficulty.enemySpeedMult
        } else if (dist < 130f && m.invisibilityTimer <= 0f) {
            e.aiState = TacticalAIState.CHASE
            e.vx = (if (m.x >= e.x) 1f else -1f) * 34f * engine.difficulty.enemySpeedMult
        }
        engine.updateWalkingOrShellEnemy(e, dt)
        if (m.invisibilityTimer > 0f || dist > 160f) return

        e.fireTimer -= dt
        if (e.fireTimer <= 0f) {
            e.fireTimer = 2.6f / engine.difficulty.enemySpeedMult
            val dir = if (m.x >= e.x) 1f else -1f
            engine.bossProjectiles += BossProjectileEntity(
                id = engine.allocId(),
                kind = BossProjectileKind.ROCK,
                x = e.x + e.width * 0.5f,
                y = e.y + 2f,
                vx = dir * 95f,
                vy = -175f,
                gravity = 360f,
                damageWidth = 10f,
                damageHeight = 10f
            )
            engine.audio.playSfx(ChiptuneEngine.SfxType.BUMP)
        }
    }

    private fun updateInvisibleStalker(engine: GameEngine, e: EnemyEntity, dt: Float) {
        val m = engine.mario
        val dist = abs(m.x - e.x)
        e.cloakAlpha = if (m.hasLightPower || dist < 44f) 0.92f else 0.16f
        if (m.invisibilityTimer <= 0f && dist < 135f) {
            val dir = if (m.x >= e.x) 1f else -1f
            e.vx = dir * 70f * engine.difficulty.enemySpeedMult
        }
        engine.updateWalkingOrShellEnemy(e, dt)
    }

    private fun updateSummoner(engine: GameEngine, e: EnemyEntity, dt: Float) {
        val m = engine.mario
        val dist = abs(m.x - e.x)
        if (dist < 76f && m.invisibilityTimer <= 0f) {
            e.aiState = TacticalAIState.RETREAT
            e.vx = (if (m.x >= e.x) -1f else 1f) * 46f * engine.difficulty.enemySpeedMult
        }
        engine.updateWalkingOrShellEnemy(e, dt)
        if (m.invisibilityTimer > 0f || dist > 180f) return

        e.summonCooldown -= dt
        if (e.summonCooldown <= 0f) {
            e.summonCooldown = 4.5f / engine.difficulty.enemySpeedMult
            val nearby = engine.activeArea.enemies.count { !it.dead && !it.type.isBoss() && abs(it.x - e.x) < 120f }
            if (nearby < 4) {
                e.telegraphTimer = 0.35f
                e.telegraphLabel = "احضار!"
                val spawnX = (e.x + if (m.x >= e.x) 18f else -18f).coerceIn(16f, engine.activeArea.widthTiles * TILE_SIZE - 24f)
                engine.activeArea.enemies += EnemyEntity(
                    id = engine.allocId(),
                    type = EnemyType.FAST_RUNNER,
                    x = spawnX,
                    y = e.y,
                    vx = (if (m.x >= spawnX) 1f else -1f) * 65f,
                    vy = -90f,
                    active = true,
                    hp = 1,
                    maxHp = 1
                )
                engine.audio.playSfx(ChiptuneEngine.SfxType.CLONE_SUMMON)
            }
        }
    }

    private fun updateMimicClone(engine: GameEngine, e: EnemyEntity, dt: Float) {
        val m = engine.mario
        val dist = abs(m.x - e.x)
        if (dist < 150f && m.invisibilityTimer <= 0f) {
            val dir = if (m.x >= e.x) 1f else -1f
            e.vx = dir * 68f * engine.difficulty.enemySpeedMult
            e.jumpTimer -= dt
            if (e.jumpTimer <= 0f && e.vy == 0f) {
                e.vy = -205f
                e.jumpTimer = 1.9f
            }
        }
        engine.updateWalkingOrShellEnemy(e, dt)
        if (m.invisibilityTimer > 0f || dist > 165f) return

        e.fireTimer -= dt
        if (e.fireTimer <= 0f) {
            e.fireTimer = 1.75f / engine.difficulty.enemySpeedMult
            val dir = if (m.x >= e.x) 1f else -1f
            val projKind = if (m.form == MarioForm.FIRE) BossProjectileKind.DRAGON_FIRE else BossProjectileKind.SPEAR
            engine.bossProjectiles += BossProjectileEntity(
                id = engine.allocId(),
                kind = projKind,
                x = e.x + e.width * 0.5f,
                y = e.y + 4f,
                vx = dir * 155f,
                vy = 0f,
                gravity = 0f,
                damageWidth = 9f,
                damageHeight = 9f
            )
            engine.audio.playSfx(ChiptuneEngine.SfxType.AK47_SHOT)
        }
    }

    private fun updateMimicChest(engine: GameEngine, e: EnemyEntity, dt: Float) {
        val m = engine.mario
        val dist = abs(m.x - e.x)
        if (!e.mimicAwakened) {
            e.vx = 0f
            if (dist < 46f || e.hitFlashTimer > 0f) {
                e.mimicAwakened = true
                e.vy = -170f
                e.telegraphTimer = 0.45f
                e.telegraphLabel = "تله!"
                engine.audio.playSfx(ChiptuneEngine.SfxType.DANGER_ALERT)
                engine.addPopup("صندوق تله!", e.x, e.y - 12f, 0xFFF59E0BL)
            }
            return
        }
        val dir = if (m.x >= e.x) 1f else -1f
        e.vx = dir * 82f * engine.difficulty.enemySpeedMult
        e.jumpTimer -= dt
        if (e.jumpTimer <= 0f && e.vy == 0f) {
            e.vy = -175f
            e.jumpTimer = 1.3f
        }
        engine.updateWalkingOrShellEnemy(e, dt)
    }

    private fun updateShieldKnight(engine: GameEngine, e: EnemyEntity, dt: Float) {
        val m = engine.mario
        val dist = abs(m.x - e.x)
        if (m.invisibilityTimer <= 0f && dist < 170f) {
            val dir = if (m.x >= e.x) 1f else -1f
            e.vx = dir * 44f * engine.difficulty.enemySpeedMult
        }
        engine.updateWalkingOrShellEnemy(e, dt)
        if (m.invisibilityTimer <= 0f && dist < 170f) {
            e.facingRight = m.x >= e.x
        }
    }

    private fun updateSpikeTank(engine: GameEngine, e: EnemyEntity, dt: Float) {
        val m = engine.mario
        val dist = abs(m.x - e.x)
        if (m.invisibilityTimer <= 0f && dist < 140f) {
            val dir = if (m.x >= e.x) 1f else -1f
            e.vx = dir * 52f * engine.difficulty.enemySpeedMult
        }
        engine.updateWalkingOrShellEnemy(e, dt)
    }

    private fun updateMirrorPhantom(engine: GameEngine, e: EnemyEntity, dt: Float) {
        val m = engine.mario
        val dist = abs(m.x - e.x)
        val cycle = e.animTimer % 3.6f
        val mirrorActive = cycle < 2.0f
        e.cloakAlpha = if (mirrorActive) 1.0f else 0.45f
        if (cycle in 1.75f..2.0f) {
            e.telegraphTimer = 0.2f
            e.telegraphLabel = "!"
        }
        if (m.invisibilityTimer <= 0f && dist < 150f) {
            val dir = if (m.x >= e.x) 1f else -1f
            e.vx = dir * (if (mirrorActive) 40f else 62f) * engine.difficulty.enemySpeedMult
        }
        engine.updateWalkingOrShellEnemy(e, dt)
    }

    private fun updateAegisMage(engine: GameEngine, e: EnemyEntity, dt: Float) {
        val m = engine.mario
        val dist = abs(m.x - e.x)
        if (dist < 64f && m.invisibilityTimer <= 0f) {
            e.vx = (if (m.x >= e.x) -1f else 1f) * 42f * engine.difficulty.enemySpeedMult
        } else if (dist > 140f && m.invisibilityTimer <= 0f) {
            e.vx = (if (m.x >= e.x) 1f else -1f) * 26f * engine.difficulty.enemySpeedMult
        }
        engine.updateWalkingOrShellEnemy(e, dt)
        if (m.invisibilityTimer <= 0f) e.facingRight = m.x >= e.x

        // Recharge 1 arcane ward if left untouched
        if (e.armorHits == 0) {
            e.summonCooldown -= dt
            if (e.summonCooldown <= 0f) {
                e.armorHits = 1
                e.summonCooldown = 6.5f
                engine.addPopup("تجدید سپر!", e.x, e.y - 10f, 0xFF22D3EEL)
            }
        } else {
            e.summonCooldown = 6.5f
        }

        if (m.invisibilityTimer > 0f || dist > 180f) return
        e.fireTimer -= dt
        if (e.fireTimer <= 0f) {
            e.fireTimer = 2.2f / engine.difficulty.enemySpeedMult
            val dir = if (m.x >= e.x) 1f else -1f
            engine.bossProjectiles += BossProjectileEntity(
                id = engine.allocId(),
                kind = BossProjectileKind.DARK_ORB,
                x = e.x + e.width * 0.5f,
                y = e.y + 4f,
                vx = dir * 150f,
                vy = 0f,
                gravity = 0f,
                damageWidth = 9f,
                damageHeight = 9f
            )
            engine.audio.playSfx(ChiptuneEngine.SfxType.MAGIC_LIGHTNING)
        }
    }

    private fun updateCoreSentinel(engine: GameEngine, e: EnemyEntity, dt: Float) {
        val m = engine.mario
        val dist = abs(m.x - e.x)
        e.bossPhaseTimer -= dt
        if (e.bossPhaseTimer <= 0f) {
            e.bossCharging = !e.bossCharging // true = exposed glowing red core!
            e.bossPhaseTimer = if (e.bossCharging) 2.2f else 2.4f
            if (e.bossCharging) {
                e.telegraphTimer = 0.4f
                e.telegraphLabel = "!"
            }
        }
        if (m.invisibilityTimer <= 0f && dist < 160f) {
            e.vx = (if (m.x >= e.x) 1f else -1f) * (if (e.bossCharging) 18f else 38f) * engine.difficulty.enemySpeedMult
        }
        engine.updateWalkingOrShellEnemy(e, dt)

        if (e.bossCharging && dist < 180f && m.invisibilityTimer <= 0f) {
            e.fireTimer -= dt
            if (e.fireTimer <= 0f) {
                e.fireTimer = 1.15f / engine.difficulty.enemySpeedMult
                val dir = if (m.x >= e.x) 1f else -1f
                engine.bossProjectiles += BossProjectileEntity(
                    id = engine.allocId(),
                    kind = BossProjectileKind.DARK_ORB,
                    x = e.x + e.width * 0.5f,
                    y = e.y + 6f,
                    vx = dir * 165f,
                    vy = 0f,
                    gravity = 0f,
                    damageWidth = 10f,
                    damageHeight = 8f
                )
                engine.audio.playSfx(ChiptuneEngine.SfxType.LASER_BEAM)
            }
        }
    }

    private fun updateAquaticEnemy(engine: GameEngine, e: EnemyEntity, dt: Float) {
        val speedMult = engine.difficulty.enemySpeedMult
        if (e.type == EnemyType.CHEEP_CHEEP) {
            e.x += e.vx * speedMult * dt
            e.y = e.baseY + sin(e.animTimer * 3.5f) * 18f
            if (e.x < 16f || e.x > engine.activeArea.widthTiles * TILE_SIZE - 40f) e.vx = -e.vx
        } else {
            // Blooper: periodic jet upward & chase Mario underwater
            e.jumpTimer -= dt
            if (e.jumpTimer <= 0f) {
                e.jumpTimer = 1.5f
                val dx = (engine.mario.x - e.x).coerceIn(-65f, 65f)
                e.vx = dx * 0.9f * speedMult
                e.vy = -85f
            }
            e.vy += 90f * dt
            e.x += e.vx * dt
            e.y = (e.y + e.vy * dt).coerceIn(36f, 196f)
        }
        e.facingRight = e.vx > 0f
    }

    private fun updateRangedEnemy(engine: GameEngine, e: EnemyEntity, dt: Float) {
        val distSigned = engine.mario.x - e.x
        val dist = abs(distSigned)
        if (e.state == EnemyState.WALKING && engine.mario.invisibilityTimer <= 0f) {
            val speed = engine.difficulty.enemySpeedMult
            if (dist < 62f) {
                // Keep safe firing range by backing away from player
                e.vx = (if (distSigned >= 0f) -1f else 1f) * 44f * speed
            } else if (dist > 145f && dist < 210f) {
                e.vx = (if (distSigned >= 0f) 1f else -1f) * 28f * speed
            }
        }
        engine.updateWalkingOrShellEnemy(e, dt)
        if (e.state != EnemyState.WALKING) return
        if (dist > 195f || engine.mario.invisibilityTimer > 0f) return
        e.fireTimer -= dt
        if (e.fireTimer <= 0f) {
            e.fireTimer = (if (e.type == EnemyType.SNIPER_SHYGUY) 1.85f else 2.25f) / engine.difficulty.enemySpeedMult
            val dir = if (engine.mario.x >= e.x) 1f else -1f
            e.facingRight = dir > 0f
            e.telegraphTimer = 0.25f
            e.telegraphLabel = "!"
            val projKind = when (e.type) {
                EnemyType.FIRE_IMP -> BossProjectileKind.DRAGON_FIRE
                EnemyType.MAGE_ACOLYTE -> BossProjectileKind.DARK_ORB
                else -> BossProjectileKind.SPEAR
            }
            engine.bossProjectiles += BossProjectileEntity(
                id = engine.allocId(),
                kind = projKind,
                x = e.x + e.width / 2f,
                y = e.y + 4f,
                vx = dir * 135f,
                vy = if (projKind == BossProjectileKind.SPEAR) -30f else 0f,
                gravity = if (projKind == BossProjectileKind.SPEAR) 90f else 0f,
                damageWidth = 9f,
                damageHeight = 9f
            )
        }
    }

    private fun updateEvolutionWorldBoss(engine: GameEngine, boss: EnemyEntity, dt: Float) {
        if (boss.bossHurtCooldown > 0f) boss.bossHurtCooldown = (boss.bossHurtCooldown - dt).coerceAtLeast(0f)

        // Phase transitions
        val hpRatio = boss.hp.toFloat() / boss.maxHp.coerceAtLeast(1)
        if (!boss.phase2Entered && hpRatio <= 0.65f) {
            boss.phase2Entered = true
            boss.bossRageLevel++
            boss.telegraphTimer = 1.0f
            boss.telegraphLabel = "فاز ۲: خشم باس!"
            if (boss.type == EnemyType.CYBER_OVERLORD) boss.armorHits = 3
            if (boss.type == EnemyType.ANCIENT_COLOSSUS || boss.type == EnemyType.STONE_GUARDIAN) boss.bossCharging = true
            engine.audio.playSfx(ChiptuneEngine.SfxType.BOSS_ROAR)
            engine.triggerDialogue(VoiceCue.BOSS_ENRAGED)
        }
        if (!boss.phase3Entered && hpRatio <= 0.32f) {
            boss.phase3Entered = true
            boss.bossRageLevel++
            boss.telegraphTimer = 1.1f
            boss.telegraphLabel = "فاز ۳: اوج قدرت!"
            if (boss.type == EnemyType.CYBER_OVERLORD) boss.armorHits = 2
            engine.audio.playSfx(ChiptuneEngine.SfxType.BOSS_ROAR)
            engine.triggerDialogue(VoiceCue.BOSS_ENRAGED, "هشدار! باس وارد فاز نهایی شد!")
        }

        // Shadow King rule: shielded while shadow clones / assassins remain alive
        if (boss.type == EnemyType.SHADOW_KING) {
            val activeMinions = engine.activeArea.enemies.count {
                !it.dead && it.state != EnemyState.FLIPPED_DYING &&
                    (it.type == EnemyType.SHADOW_ASSASSIN || it.type == EnemyType.MIMIC_CLONE)
            }
            boss.armorHits = if (activeMinions > 0) 1 else 0
        }

        // Stone Guardian & Ancient Colossus alternate rock-shield windows
        if (boss.type == EnemyType.STONE_GUARDIAN || boss.type == EnemyType.ANCIENT_COLOSSUS) {
            boss.bossPhaseTimer -= dt
            if (boss.bossPhaseTimer <= 0f) {
                boss.bossCharging = !boss.bossCharging
                boss.bossPhaseTimer = if (boss.bossCharging) 2.2f else 2.6f
            }
        }

        val speedScale = engine.difficulty.enemySpeedMult * (1f + boss.bossRageLevel * 0.22f)
        val facingDir = if (engine.mario.x >= boss.x) 1f else -1f
        boss.facingRight = facingDir > 0f

        val lockedBounds = engine.getBossArenaBounds()
        val rawMinX = if (lockedBounds != null) {
            lockedBounds.first + 4f
        } else {
            val mLo = minOf(boss.minX, boss.maxX)
            if (mLo > 0f) mLo else (engine.cameraX + 8f)
        }
        val rawMaxX = if (lockedBounds != null) {
            lockedBounds.second - boss.width - 4f
        } else {
            val mHi = maxOf(boss.minX, boss.maxX)
            if (mHi > rawMinX) mHi else (engine.activeArea.widthTiles * TILE_SIZE - boss.width - 8f)
        }
        val arenaMinX = minOf(rawMinX, rawMaxX).coerceAtLeast(4f)
        val arenaMaxX = maxOf(rawMinX, rawMaxX).coerceAtLeast(arenaMinX)

        val isFlyingBoss = boss.type == EnemyType.STORM_DRAGON || boss.type == EnemyType.STORM_TITAN
        if (isFlyingBoss) {
            boss.bossPhaseTimer -= dt
            if (boss.bossPhaseTimer <= 0f) {
                boss.bossGrounded = !boss.bossGrounded
                boss.bossPhaseTimer = if (boss.bossGrounded) 3.4f else 4.0f
            }
            if (!boss.bossGrounded) {
                boss.x += boss.vx * speedScale * dt
                if (boss.x <= arenaMinX) { boss.x = arenaMinX; boss.vx = abs(boss.vx) }
                if (boss.x >= arenaMaxX) { boss.x = arenaMaxX; boss.vx = -abs(boss.vx) }
                boss.y = boss.baseY + sin(boss.animTimer * 3.0f) * 14f
            } else {
                boss.y = 13f * TILE_SIZE - boss.height
                boss.x = (boss.x + facingDir * 28f * speedScale * dt).safeCoerceIn(arenaMinX, arenaMaxX)
            }
        } else {
            val moveVx = if (boss.bossCharging) facingDir * 124f else boss.vx
            boss.x += moveVx * speedScale * dt
            if (boss.x <= arenaMinX) { boss.x = arenaMinX; boss.vx = abs(boss.vx); boss.bossCharging = false }
            if (boss.x >= arenaMaxX) { boss.x = arenaMaxX; boss.vx = -abs(boss.vx); boss.bossCharging = false }

            val floorY = 13f * TILE_SIZE - boss.height
            boss.vy += 650f * dt
            boss.y += boss.vy * dt
            if (boss.y >= floorY) {
                boss.y = floorY
                boss.vy = 0f
                boss.bossGrounded = true
            }
        }

        if (boss.jumpTimer > 0f) boss.jumpTimer = (boss.jumpTimer - dt).coerceAtLeast(0f)
        // Defensive reaction: jump over or guard incoming player bullet volleys
        if (!isFlyingBoss && boss.bossGrounded && boss.jumpTimer <= 0f && boss.spawnShieldTimer <= 0f) {
            val incoming = engine.bullets.any { b ->
                val dx = (boss.x + boss.width * 0.5f) - b.x
                ((b.vx > 0f && dx in 16f..68f) || (b.vx < 0f && dx in -68f..-16f)) &&
                    abs(b.y - (boss.y + boss.height * 0.55f)) < 22f
            }
            if (incoming) {
                boss.vy = -210f
                boss.bossGrounded = false
                boss.jumpTimer = 2.4f
                boss.telegraphTimer = 0.28f
                boss.telegraphLabel = "جاخالی!"
            }
        }

        boss.bossAttackTimer -= dt
        if (boss.bossAttackTimer <= 0f) {
            boss.bossAttackTimer = (1.5f / (1f + boss.bossRageLevel * 0.24f)).coerceAtLeast(0.6f)
            val kind = when (boss.type) {
                EnemyType.FOREST_GUARDIAN -> BossProjectileKind.LEAF_RAZOR
                EnemyType.ICE_MONSTER -> BossProjectileKind.ICE_SHARD
                EnemyType.FIRE_GIANT -> BossProjectileKind.DRAGON_FIRE
                EnemyType.STONE_GUARDIAN, EnemyType.ANCIENT_COLOSSUS -> BossProjectileKind.ROCK
                EnemyType.STORM_DRAGON, EnemyType.STORM_TITAN -> BossProjectileKind.SAND_WAVE
                EnemyType.CAVE_HYDRA -> if (boss.phase2Entered) BossProjectileKind.DRAGON_FIRE else BossProjectileKind.ROCK
                EnemyType.CYBER_OVERLORD -> BossProjectileKind.DARK_ORB
                EnemyType.SHADOW_KING -> BossProjectileKind.DARK_ORB
                EnemyType.SECRET_OVERLORD -> when ((boss.animTimer * 2f).toInt() % 3) {
                    0 -> BossProjectileKind.DRAGON_FIRE
                    1 -> BossProjectileKind.ICE_SHARD
                    else -> BossProjectileKind.DARK_ORB
                }
                else -> BossProjectileKind.DARK_ORB
            }
            val shots = if (boss.phase3Entered) 3 else if (boss.phase2Entered) 2 else 1
            for (s in 0 until shots) {
                val spreadY = (s - (shots - 1) / 2f) * 42f
                engine.bossProjectiles += BossProjectileEntity(
                    id = engine.allocId(),
                    kind = kind,
                    x = boss.x + boss.width / 2f,
                    y = boss.y + boss.height * 0.45f,
                    vx = facingDir * (145f + s * 22f),
                    vy = if (kind == BossProjectileKind.ROCK) -195f - s * 22f else spreadY,
                    gravity = if (kind == BossProjectileKind.ROCK) 420f else 0f,
                    damageWidth = 13f,
                    damageHeight = 13f
                )
            }
            if (boss.phase2Entered && boss.bossGrounded && Random.nextFloat() < 0.45f) {
                boss.vy = -215f
                boss.bossGrounded = false
                boss.bossCharging = boss.type == EnemyType.STONE_GUARDIAN ||
                    boss.type == EnemyType.SHADOW_KING ||
                    boss.type == EnemyType.CYBER_OVERLORD ||
                    boss.type == EnemyType.ANCIENT_COLOSSUS ||
                    boss.type == EnemyType.SECRET_OVERLORD
            }
            // Phase 3 minion summons for tactical endgame bosses
            if (boss.phase3Entered && engine.activeArea.enemies.count { !it.dead && !it.type.isBoss() } < 2) {
                val minionType = when (boss.type) {
                    EnemyType.SHADOW_KING -> EnemyType.SHADOW_ASSASSIN
                    EnemyType.CYBER_OVERLORD -> EnemyType.COMBAT_ROBOT
                    EnemyType.SECRET_OVERLORD -> EnemyType.MIMIC_CLONE
                    EnemyType.CAVE_HYDRA -> EnemyType.MINI_DRAGON
                    else -> null
                }
                if (minionType != null) {
                    engine.activeArea.enemies += EnemyEntity(
                        id = engine.allocId(),
                        type = minionType,
                        x = (boss.x - facingDir * 24f).safeCoerceIn(arenaMinX, arenaMaxX),
                        y = if (minionType == EnemyType.MINI_DRAGON) 6f * TILE_SIZE else 12f * TILE_SIZE,
                        vx = facingDir * 72f,
                        vy = 0f,
                        active = true,
                        hp = 2,
                        maxHp = 2
                    )
                }
            }
        }
    }
}
