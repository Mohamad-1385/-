package com.example.game.engine

import com.example.game.audio.ChiptuneEngine
import com.example.game.model.*
import kotlin.math.abs

internal object CompanionSystem {

    fun updateCompanion(engine: GameEngine, dt: Float, p2Input: InputState?) {
        val c = engine.companion
        val selected = engine.progression.selectedCompanion
        c.type = selected
        val humanActive = p2Input != null && (p2Input.left || p2Input.right || p2Input.jumpHeld || p2Input.runFireHeld)
        if (humanActive) c.isHumanP2 = true

        if (!c.active || selected == CompanionType.NONE || (!c.isHumanP2 && !engine.progression.isCompanionUnlocked(selected))) {
            return
        }

        c.animTimer += dt
        if (c.fireCooldown > 0f) c.fireCooldown = (c.fireCooldown - dt).coerceAtLeast(0f)
        if (c.supportCooldown > 0f) c.supportCooldown = (c.supportCooldown - dt).coerceAtLeast(0f)

        val m = engine.mario

        // Passive periodic support actions for each companion type
        if (c.supportCooldown <= 0f) {
            when (c.type) {
                CompanionType.SUPPORT_BOT -> {
                    c.supportCooldown = 11.0f
                    if (!m.hasEnergyShield) {
                        m.hasEnergyShield = true
                        engine.addPopup("سپر ربات!", c.x, c.y - 14f, 0xFF22D3EEL)
                        engine.audio.playSfx(ChiptuneEngine.SfxType.SHIELD_BLOCK)
                    }
                }
                CompanionType.STONE_GUARDIAN -> {
                    c.supportCooldown = 12.0f
                    if (m.armorStacks < 2) {
                        m.armorStacks++
                        engine.addPopup("زره سنگی +۱", c.x, c.y - 14f, 0xFFD97706L)
                    }
                }
                CompanionType.HEALER_CREATURE -> {
                    c.supportCooldown = 8.5f
                    if (m.hp < m.maxHp) {
                        m.hp = (m.hp + 14).coerceAtMost(m.maxHp)
                        engine.addPopup("+14 HP", m.x, m.y - 16f, 0xFFF472B6L)
                        engine.audio.playSfx(ChiptuneEngine.SfxType.HEART_HEAL)
                    }
                }
                CompanionType.WIND_SPIRIT -> {
                    c.supportCooldown = 5.0f
                    m.flightEnergy = (m.flightEnergy + 20f).coerceAtMost(100f)
                }
                CompanionType.THUNDER_HAWK -> {
                    c.supportCooldown = 7.5f
                    m.speedBoostTimer = maxOf(m.speedBoostTimer, 2.5f)
                    engine.addPopup("سرعت عقاب!", c.x, c.y - 14f, 0xFFFACC15L)
                }
                CompanionType.CRYSTAL_FAIRY -> {
                    c.supportCooldown = 9.5f
                    if (m.hp < m.maxHp) m.hp = (m.hp + 10).coerceAtMost(m.maxHp)
                    m.hasEnergyShield = true
                    engine.addPopup("سپر کریستالی!", c.x, c.y - 14f, 0xFF38BDF8L)
                }
                CompanionType.LAVA_GOLEM_PET -> {
                    c.supportCooldown = 11.0f
                    if (m.armorStacks < 3) m.armorStacks++
                    engine.addPopup("زره گدازه‌ای!", c.x, c.y - 14f, 0xFFEA580CL)
                }
                CompanionType.CHRONO_OWL -> {
                    c.supportCooldown = 6.5f
                    m.magicCooldown = (m.magicCooldown - 0.35f).coerceAtLeast(0f)
                    m.elementCooldown = (m.elementCooldown - 0.35f).coerceAtLeast(0f)
                    m.secondaryPowerCooldown = (m.secondaryPowerCooldown - 0.6f).coerceAtLeast(0f)
                    engine.addPopup("کاهش کول‌داون!", c.x, c.y - 14f, 0xFF14B8A6L)
                }
                else -> { c.supportCooldown = 10.0f }
            }
        }

        // Wind Spirit & Crystal Fairy pull nearby coins automatically
        val coinMagnetDist = if (c.type == CompanionType.WIND_SPIRIT || c.type == CompanionType.CRYSTAL_FAIRY) 68f else 16f
        for (item in engine.activeArea.items) {
            if (!item.collected && item.type == ItemType.STATIC_COIN &&
                abs(item.x - c.x) < coinMagnetDist && abs(item.y - c.y) < coinMagnetDist
            ) {
                if ((c.type == CompanionType.WIND_SPIRIT || c.type == CompanionType.CRYSTAL_FAIRY) && abs(item.x - c.x) > 12f) {
                    item.x += (c.x - item.x) * 4.2f * dt
                    item.y += (c.y - item.y) * 4.2f * dt
                } else {
                    item.collected = true
                    engine.collectCoin(item.x, item.y)
                }
            }
        }

        if (c.isHumanP2 && p2Input != null) {
            val dir = when {
                p2Input.left && !p2Input.right -> -1f
                p2Input.right && !p2Input.left -> 1f
                else -> 0f
            }
            c.vx = dir * 105f
            if (dir != 0f) c.facingRight = dir > 0f
            val floorY = 13f * TILE_SIZE - 20f
            if (p2Input.jumpHeld && abs(c.y - floorY) < 2f) {
                c.vy = -265f
            }
            if (p2Input.runFireHeld && c.fireCooldown <= 0f) {
                fireCompanionShot(engine)
            }
        } else {
            val targetX = m.x - if (m.facingRight) 28f else -28f
            val dx = targetX - c.x
            c.vx = when {
                abs(dx) > 95f -> dx.coerceIn(-145f, 145f)
                abs(dx) > 10f -> dx * 2.2f
                else -> 0f
            }
            if (abs(c.vx) > 4f) c.facingRight = c.vx > 0f

            val range = if (c.type in setOf(CompanionType.SHADOW_CREATURE, CompanionType.FIRE_DRAGON, CompanionType.THUNDER_HAWK, CompanionType.CHRONO_OWL)) 165f else 140f
            val nearest = engine.activeArea.enemies.firstOrNull {
                !it.dead && it.state != EnemyState.FLIPPED_DYING &&
                    it.state != EnemyState.FROZEN &&
                    abs(it.x - c.x) < range && abs(it.y - c.y) < 64f
            }
            if (nearest != null) {
                c.facingRight = nearest.x >= c.x
                if (c.fireCooldown <= 0f) fireCompanionShot(engine)
            }
        }

        val isFlyingCompanion = c.type in setOf(
            CompanionType.ICE_BIRD,
            CompanionType.WIND_SPIRIT,
            CompanionType.HEALER_CREATURE,
            CompanionType.FIRE_DRAGON,
            CompanionType.THUNDER_HAWK,
            CompanionType.CRYSTAL_FAIRY,
            CompanionType.CHRONO_OWL
        )
        if (engine.activeArea.isUnderwaterStage || m.inWater || isFlyingCompanion) {
            val hoverOffset = if (isFlyingCompanion && !m.inWater) -12f else 0f
            c.y += ((m.y + hoverOffset) - c.y) * 3.8f * dt
            c.x = (c.x + c.vx * dt).safeCoerceIn(8f, (engine.activeArea.widthTiles * TILE_SIZE - 24f).coerceAtLeast(8f))
        } else {
            c.vy += 650f * dt
            c.x = (c.x + c.vx * dt).safeCoerceIn(8f, (engine.activeArea.widthTiles * TILE_SIZE - 24f).coerceAtLeast(8f))
            c.y += c.vy * dt
            val desiredFloor = if (m.onGround) m.y + m.height - 20f else 13f * TILE_SIZE - 20f
            if (c.y >= desiredFloor) {
                c.y = desiredFloor
                c.vy = 0f
            }
        }
    }

    private fun fireCompanionShot(engine: GameEngine) {
        val c = engine.companion
        val dir = if (c.facingRight) 1f else -1f
        val sx = c.x + if (c.facingRight) 14f else -6f
        val sy = c.y + 8f

        when (c.type) {
            CompanionType.NONE -> return
            CompanionType.FIRE_DRAGON -> {
                c.fireCooldown = 0.72f
                engine.bullets += BulletEntity(
                    id = engine.allocId(), x = sx, y = sy, vx = dir * 265f, vy = 0f,
                    life = 0.75f, damage = 2, isFireInfused = true, burnDuration = 2.5f,
                    kind = BulletKind.FLAME_STREAM, element = ElementType.FIRE
                )
                engine.audio.playSfx(ChiptuneEngine.SfxType.FIREBALL)
            }
            CompanionType.ICE_BIRD -> {
                c.fireCooldown = 0.85f
                engine.bullets += BulletEntity(
                    id = engine.allocId(), x = sx, y = sy, vx = dir * 255f, vy = 0f,
                    life = 0.80f, damage = 1, freezeDuration = 2.6f,
                    kind = BulletKind.ELEMENT_BOLT, element = ElementType.WATER
                )
                engine.audio.playSfx(ChiptuneEngine.SfxType.MAGIC_ICE)
            }
            CompanionType.STONE_GUARDIAN -> {
                c.fireCooldown = 0.95f
                engine.bullets += BulletEntity(
                    id = engine.allocId(), x = sx, y = sy, vx = dir * 220f, vy = 0f,
                    life = 0.65f, damage = 2, kind = BulletKind.WAR_HAMMER_SHOCK, element = ElementType.EARTH
                )
                engine.audio.playSfx(ChiptuneEngine.SfxType.HAMMER_SLAM)
            }
            CompanionType.SHADOW_CREATURE -> {
                c.fireCooldown = 0.58f
                engine.bullets += BulletEntity(
                    id = engine.allocId(), x = sx, y = sy, vx = dir * 320f, vy = 0f,
                    life = 0.85f, damage = 2, pierceRemaining = 2,
                    kind = BulletKind.CALIBER_PIERCING
                )
                engine.audio.playSfx(ChiptuneEngine.SfxType.SWORD_SLASH)
            }
            CompanionType.UPGRADED_YOSHI -> {
                c.fireCooldown = 0.65f
                engine.bullets += BulletEntity(
                    id = engine.allocId(), x = sx, y = sy, vx = dir * 270f, vy = 0f,
                    life = 0.72f, damage = 2, kind = BulletKind.ELEMENT_BOLT, element = ElementType.WIND
                )
                engine.audio.playSfx(ChiptuneEngine.SfxType.YOSHI_GULP)
            }
            CompanionType.THUNDER_HAWK -> {
                c.fireCooldown = 0.55f
                engine.bullets += BulletEntity(
                    id = engine.allocId(), x = sx, y = sy, vx = dir * 335f, vy = 0f,
                    life = 0.78f, damage = 2, kind = BulletKind.TESLA_ARC
                )
                engine.audio.playSfx(ChiptuneEngine.SfxType.MAGIC_LIGHTNING)
            }
            CompanionType.CRYSTAL_FAIRY -> {
                c.fireCooldown = 0.75f
                engine.bullets += BulletEntity(
                    id = engine.allocId(), x = sx, y = sy, vx = dir * 275f, vy = 0f,
                    life = 0.85f, damage = 2, freezeDuration = 2.0f,
                    kind = BulletKind.FROST_BOLT, element = ElementType.WATER
                )
                engine.audio.playSfx(ChiptuneEngine.SfxType.MAGIC_ICE)
            }
            CompanionType.LAVA_GOLEM_PET -> {
                c.fireCooldown = 0.90f
                engine.bullets += BulletEntity(
                    id = engine.allocId(), x = sx, y = sy, vx = dir * 215f, vy = -45f,
                    gravity = 240f, life = 0.9f, damage = 3, isFireInfused = true,
                    kind = BulletKind.CLUSTER_SHELL, element = ElementType.FIRE
                )
                engine.audio.playSfx(ChiptuneEngine.SfxType.RPG_LAUNCH)
            }
            CompanionType.CHRONO_OWL -> {
                c.fireCooldown = 0.62f
                engine.bullets += BulletEntity(
                    id = engine.allocId(), x = sx, y = sy, vx = dir * 355f, vy = 0f,
                    life = 0.82f, damage = 2, pierceRemaining = 2,
                    kind = BulletKind.RAIL_SLUG
                )
                engine.audio.playSfx(ChiptuneEngine.SfxType.LASER_BEAM)
            }
            else -> {
                c.fireCooldown = 0.68f
                engine.bullets += BulletEntity(
                    id = engine.allocId(), x = sx, y = sy, vx = dir * 275f, vy = 0f,
                    life = 0.75f, damage = 1, kind = BulletKind.M4_ROUND
                )
                engine.audio.playSfx(ChiptuneEngine.SfxType.MP4_SHOT)
            }
        }
    }
}
