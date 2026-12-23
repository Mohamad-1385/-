package com.example.game.engine

import com.example.game.audio.ChiptuneEngine
import com.example.game.audio.VoiceCue
import com.example.game.model.*
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

internal object CombatSystem {

    fun syncSlotToMario(engine: GameEngine) {
        val m = engine.mario
        val activeSlot = if (m.activeSlotIndex == 1 && m.slot2 != null) m.slot2 else m.slot1
        if (activeSlot != null) {
            m.hasAk47 = true
            m.weaponType = activeSlot.type
            m.akLevel = activeSlot.level
            m.akAmmo = activeSlot.magAmmo
            m.reserveAmmo = activeSlot.reserveAmmo
            m.akReloadTimer = activeSlot.reloadTimer
        }
    }

    fun writeMarioToActiveSlot(engine: GameEngine) {
        val m = engine.mario
        val slot = if (m.activeSlotIndex == 1 && m.slot2 != null) m.slot2 else m.slot1
        slot?.apply {
            magAmmo = m.akAmmo
            reserveAmmo = m.reserveAmmo
            level = m.akLevel.coerceIn(1, MAX_WEAPON_LEVEL)
            reloadTimer = m.akReloadTimer
        }
    }

    fun selectWeapon(engine: GameEngine, weapon: WeaponType) {
        val m = engine.mario
        // Switching to a standard weapon explicitly un-equips any Lab override so pickup menu works naturally.
        if (engine.progression.equippedLabWeaponId != null) {
            engine.equipLabWeapon(null)
        }
        engine.recordWeaponUsed(weapon)
        val progEntry = engine.progression.weaponEntry(weapon)
        val spec = WeaponCatalog.specFor(weapon)
        val isNewUnlock = !m.unlockedWeapons.contains(weapon)
        m.unlockedWeapons += weapon
        val nextLevel = if (!m.hasAk47) {
            progEntry.level
        } else {
            (m.akLevel.coerceAtLeast(progEntry.level) + 1).coerceIn(1, MAX_WEAPON_LEVEL)
        }
        val magCap = spec.magCapacityForLevel(nextLevel)
        val startMag = if (engine.difficulty.infiniteAmmo) magCap else weapon.nightmareBaseAmmo
        val newSlot = WeaponSlotState(
            type = weapon,
            magAmmo = startMag,
            reserveAmmo = if (engine.difficulty.infiniteAmmo) spec.maxReserveAmmo else spec.maxReserveAmmo / 2,
            level = nextLevel,
            rarity = progEntry.rarity,
            reloadTimer = 0f
        )
        when {
            m.slot1 == null || m.slot1?.type == weapon -> {
                m.slot1 = newSlot
                m.activeSlotIndex = 0
            }
            m.slot2 == null || m.slot2?.type == weapon -> {
                m.slot2 = newSlot
                m.activeSlotIndex = 1
            }
            else -> {
                if (m.activeSlotIndex == 1) m.slot2 = newSlot else m.slot1 = newSlot
            }
        }
        m.hasAk47 = true
        m.weaponType = weapon
        m.akLevel = nextLevel
        m.akAmmo = startMag
        m.reserveAmmo = newSlot.reserveAmmo
        m.akReloadTimer = 0f
        m.akFireCooldown = 0f

        if (engine.phase == GamePhase.WEAPON_SELECT) {
            engine.phase = GamePhase.PLAYING
            engine.audio.setPaused(false)
            engine.audio.playSfx(ChiptuneEngine.SfxType.AK47_EQUIP)
            engine.triggerDialogue(VoiceCue.WEAPON_PICKUP, "${weapon.persianName} آماده شد!")
        } else if (isNewUnlock) {
            engine.audio.playSfx(ChiptuneEngine.SfxType.AK47_EQUIP)
        }
        engine.addPopup(
            "${weapon.shortTag} LV.$nextLevel",
            m.x, m.y - 14f, weapon.accentArgb
        )
    }

    fun cycleWeapon(engine: GameEngine) {
        val m = engine.mario
        if (!m.hasAk47) return
        writeMarioToActiveSlot(engine)
        if (m.slot1 != null && m.slot2 != null) {
            m.activeSlotIndex = if (m.activeSlotIndex == 0) 1 else 0
            syncSlotToMario(engine)
            engine.recordWeaponUsed(m.weaponType)
            engine.audio.playSfx(ChiptuneEngine.SfxType.WEAPON_SWAP)
            engine.addPopup(m.weaponType.shortTag, m.x, m.y - 12f, m.weaponType.accentArgb)
            return
        }
        if (m.unlockedWeapons.size <= 1) return
        val ordered = WeaponType.entries.filter { it in m.unlockedWeapons }
        val curIdx = ordered.indexOf(m.weaponType)
        val next = ordered[(curIdx + 1) % ordered.size]
        m.weaponType = next
        engine.recordWeaponUsed(next)
        m.akAmmo = if (engine.difficulty.infiniteAmmo) engine.maxAmmoForWeapon(next) else minOf(m.akAmmo.coerceAtLeast(1), engine.maxAmmoForWeapon(next))
        m.akReloadTimer = 0f
        m.akFireCooldown = 0f
        engine.audio.playSfx(ChiptuneEngine.SfxType.WEAPON_SWAP)
        engine.addPopup(next.shortTag, m.x, m.y - 12f, next.accentArgb)
    }

    fun startManualReload(engine: GameEngine) {
        val m = engine.mario
        if (!m.hasAk47 || engine.difficulty.infiniteAmmo) return
        val cap = engine.maxAmmoForWeapon(m.weaponType)
        if (m.akReloadTimer > 0f || m.akAmmo >= cap || m.reserveAmmo <= 0) return
        val spec = WeaponCatalog.specFor(m.weaponType)
        val dur = (spec.reloadDuration * (1f - engine.progression.reloadReductionPct())).coerceAtLeast(0.22f)
        m.akReloadTimer = dur
        engine.audio.playSfx(ChiptuneEngine.SfxType.AK47_RELOAD)
        engine.addPopup("خشاب‌گذاری...", m.x, m.y - 12f, 0xFFFACC15L)
    }

    fun selectElement(engine: GameEngine, element: ElementType) {
        val m = engine.mario
        if (m.primaryElement != null && m.primaryElement != element) {
            m.secondaryElement = m.primaryElement
        }
        m.primaryElement = element
        val resolved = ElementComboSystem.resolveCombo(m.primaryElement, m.secondaryElement)
        m.activeCombo = resolved
        if (resolved != null) {
            engine.markComboElementUsed()
            engine.audio.playSfx(ChiptuneEngine.SfxType.ELEMENT_COMBO)
            engine.triggerDialogue(VoiceCue.ELEMENT_COMBO, "ترکیب فعال: ${resolved.persianName}!")
            engine.addPopup(resolved.persianName, m.x - 10f, m.y - 18f, resolved.colorArgb)
        } else {
            engine.addPopup("عنصر ${element.persianName}", m.x, m.y - 14f, element.colorArgb)
        }
        if (engine.phase == GamePhase.ELEMENT_SELECT) {
            engine.phase = GamePhase.PLAYING
            engine.audio.setPaused(false)
        }
    }

    fun handleWeapons(engine: GameEngine, input: InputState, fireJustPressed: Boolean) {
        val m = engine.mario
        if (input.reloadHeld) {
            startManualReload(engine)
        }

        if (m.carryingShellType != null && fireJustPressed) {
            val dir = if (m.facingRight) 1f else -1f
            m.carryingShellType = null
            engine.bullets += BulletEntity(
                id = engine.allocId(),
                x = m.x + if (m.facingRight) m.width else -10f,
                y = m.y + m.height - 14f,
                vx = dir * 240f,
                vy = 0f,
                life = 2.4f,
                damage = 5,
                kind = BulletKind.SHELL_PROJECTILE,
                pierceRemaining = 8,
                bouncesRemaining = 4
            )
            engine.audio.playSfx(ChiptuneEngine.SfxType.KICK)
            return
        }

        if (m.hasAk47) {
            if (m.akReloadTimer <= 0f && input.runFireHeld && m.akFireCooldown <= 0f) {
                if (engine.difficulty.infiniteAmmo || m.akAmmo > 0) {
                    fireCurrentWeapon(engine)
                } else if (m.reserveAmmo > 0) {
                    startManualReload(engine)
                } else if (fireJustPressed) {
                    engine.audio.playSfx(ChiptuneEngine.SfxType.EMPTY_CLIP)
                    engine.addPopup("تیر تمام شد!", m.x, m.y - 10f, 0xFFEF4444L)
                }
            }
        } else if ((m.form == MarioForm.FIRE || m.hasIcePower || m.hasElectricPower || m.hasPoisonPower || m.hasLightPower || m.hasShadowPower) && fireJustPressed) {
            engine.spawnPowerBall()
        }
    }

    fun fireCurrentWeapon(engine: GameEngine) {
        val m = engine.mario
        val labWeapon = engine.progression.equippedLabWeapon()
        if (labWeapon != null) {
            fireCustomLabWeapon(engine, labWeapon)
            return
        }
        val spec = WeaponCatalog.specFor(m.weaponType)
        val lvl = m.akLevel.coerceIn(1, MAX_WEAPON_LEVEL)
        val rarity = engine.progression.weaponEntry(m.weaponType).rarity
        val rateMult = (if (m.overdriveTimer > 0f) 0.65f else 1f) *
            (if (m.rageTimer > 0f) 0.78f else 1f) *
            (1f - (lvl - 1) * 0.06f)

        m.akFireCooldown = (spec.fireInterval * rateMult).coerceAtLeast(0.04f)
        m.akRecoilTimer = 0.09f
        m.muzzleFlashTimer = 0.065f
        m.fireThrowTimer = 0.14f

        if (!engine.difficulty.infiniteAmmo) {
            m.akAmmo = (m.akAmmo - 1).coerceAtLeast(0)
            writeMarioToActiveSlot(engine)
            if (m.akAmmo == 0 && m.reserveAmmo > 0) {
                startManualReload(engine)
            }
        }

        val dir = if (m.facingRight) 1f else -1f
        val muzzleX = m.x + if (m.facingRight) m.width + 8f else -10f
        val muzzleY = m.y + m.height * 0.44f
        val critChance = (spec.critChance +
            engine.progression.critBonus() +
            (if (m.overdriveTimer > 0f) 0.20f else 0f) +
            (if (m.invisibilityTimer > 0f) 0.35f else 0f) +
            (if (m.hasLightPower) 0.12f else 0f)).coerceAtMost(0.85f)
        val isCrit = Random.nextFloat() < critChance
        val heroAtkBonus = engine.progression.attackBonusPct() +
            engine.progression.upgradeLevelFor(engine.selectedCharacter) * 0.06f
        val dmgBase = spec.damageFor(lvl, rarity, heroAtkBonus)
        val finalDmg = (dmgBase *
            (if (isCrit) 2 else 1) *
            (if (m.rageTimer > 0f) 1.35f else 1f) *
            (if (m.giantTimer > 0f) 1.4f else 1f)).toInt().coerceAtLeast(1)
        val fireInfused = m.form == MarioForm.FIRE || m.primaryElement == ElementType.FIRE

        if (spec.isMelee) {
            val slashW = if (m.weaponType == WeaponType.DUAL_KATANA) 44f else 36f
            val slashH = 28f
            val slashX = if (m.facingRight) m.x + m.width - 2f else m.x - slashW + 2f
            val slashY = m.y - 2f
            engine.swordSlashes += SwordSlashEffect(
                x = m.x + if (m.facingRight) m.width + 2f else -24f,
                y = m.y + m.height * 0.22f,
                facingRight = m.facingRight,
                colorArgb = m.weaponType.accentArgb
            )
            if (m.weaponType == WeaponType.WAR_HAMMER) {
                engine.audio.playSfx(ChiptuneEngine.SfxType.HAMMER_SLAM)
                engine.triggerScreenShake(4.2f, 0.20f)
                engine.triggerExplosion(muzzleX + dir * 12f, m.y + m.height, radius = 38f, baseDamage = finalDmg, breakBricks = true)
            } else {
                engine.audio.playSfx(ChiptuneEngine.SfxType.SWORD_SLASH)
                // Direct close-range melee slice that cuts through shields & mirror wards
                for (e in engine.activeArea.enemies) {
                    if (e.dead || !e.active || e.state == EnemyState.FLIPPED_DYING || e.state == EnemyState.SQUISHED) continue
                    if (e.type == EnemyType.PODOBOO) continue
                    if (e.x + e.width >= slashX && e.x <= slashX + slashW && e.y + e.height >= slashY && e.y <= slashY + slashH) {
                        if (e.type == EnemyType.MIRROR_PHANTOM) e.cloakAlpha = 0.45f
                        if (e.type == EnemyType.AEGIS_MAGE && e.armorHits > 0) e.armorHits = (e.armorHits - 1).coerceAtLeast(0)
                        if (e.type.isBoss()) {
                            engine.damageBoss(e, finalDmg, GameEngine.BossHitSource.SWORD)
                        } else {
                            engine.applyEnemyDamage(e, finalDmg, dir * 105f, m.weaponType.accentArgb, isCrit, m.primaryElement)
                        }
                    }
                }
                val waveCount = if (m.weaponType == WeaponType.DUAL_KATANA) 2 else 1
                for (wIdx in 0 until waveCount) {
                    engine.swordWaves += SwordWaveProjectile(
                        id = engine.allocId(),
                        x = muzzleX + dir * (wIdx * 10f),
                        y = m.y + 2f + wIdx * 5f,
                        vx = dir * (spec.projectileSpeed + wIdx * 35f),
                        facingRight = m.facingRight,
                        colorArgb = m.weaponType.accentArgb,
                        damage = finalDmg
                    )
                }
                if (m.weaponType == WeaponType.DUAL_KATANA) {
                    engine.bullets += BulletEntity(
                        id = engine.allocId(),
                        x = muzzleX, y = muzzleY - 2f,
                        vx = dir * spec.projectileSpeed, vy = 0f,
                        life = 0.45f, damage = finalDmg,
                        kind = BulletKind.KATANA_SLASH, pierceRemaining = 3, isCrit = isCrit
                    )
                }
            }
            return
        }

        if (spec.isHitscanLaser) {
            firePlasmaLaserBeam(engine, muzzleX, muzzleY, dir, lvl, finalDmg, isCrit, isRailgun = m.weaponType == WeaponType.RAILGUN)
            return
        }

        val totalPellets = spec.pellets + if (lvl >= 4 && spec.pellets > 1) 1 else 0
        for (i in 0 until totalPellets) {
            val offsetAngle = if (totalPellets == 1) {
                (Random.nextFloat() - 0.5f) * spec.spreadRad
            } else {
                ((i.toFloat() / (totalPellets - 1)) - 0.5f) * spec.spreadRad * 2f
            }
            val speed = spec.projectileSpeed * (1f + (lvl - 1) * 0.04f)
            val vx = cos(offsetAngle.toDouble()).toFloat() * speed * dir
            val vy = sin(offsetAngle.toDouble()).toFloat() * speed - (if (spec.gravity > 0f) 95f else 0f)
            engine.bullets += BulletEntity(
                id = engine.allocId(),
                x = muzzleX,
                y = muzzleY,
                vx = vx,
                vy = vy,
                gravity = spec.gravity,
                life = when (spec.bulletKind) {
                    BulletKind.FLAME_STREAM -> 0.40f
                    BulletKind.SHOTGUN_PELLET, BulletKind.PLASMA_PELLET -> 0.54f
                    BulletKind.GRENADE, BulletKind.CLUSTER_SHELL -> 1.45f
                    else -> 1.0f
                },
                isFireInfused = fireInfused || m.weaponType == WeaponType.FLAMETHROWER,
                weaponLevel = lvl,
                damage = finalDmg,
                kind = spec.bulletKind,
                element = if (m.weaponType == WeaponType.ELEMENT_STAFF) (m.primaryElement ?: ElementType.FIRE) else m.primaryElement,
                pierceRemaining = spec.pierceCount +
                    (if (lvl >= 5 && (spec.bulletKind == BulletKind.CALIBER_PIERCING || spec.bulletKind == BulletKind.RAIL_SLUG)) 2 else 0) +
                    (if (m.hasShadowPower) 1 else 0),
                bouncesRemaining = if (spec.bulletKind == BulletKind.GRENADE) 2 else 0,
                isCrit = isCrit,
                burnDuration = if (fireInfused || m.weaponType == WeaponType.FLAMETHROWER) 2.5f else 0f,
                poisonDuration = if (m.hasPoisonPower) 3.0f else 0f,
                freezeDuration = if (m.hasIcePower || m.primaryElement == ElementType.WATER || spec.bulletKind == BulletKind.FROST_BOLT) 2.6f else 0f
            )
        }

        // Shadow clone mimics shot
        if (m.shadowCloneTimer > 0f) {
            engine.bullets += BulletEntity(
                id = engine.allocId(),
                x = muzzleX - dir * 10f,
                y = muzzleY - 6f,
                vx = dir * spec.projectileSpeed,
                vy = 0f,
                life = 0.85f,
                damage = (finalDmg * 0.7f).toInt().coerceAtLeast(1),
                kind = BulletKind.ELEMENT_BOLT,
                pierceRemaining = 1
            )
        }

        val sfx = when (m.weaponType) {
            WeaponType.MP4, WeaponType.MP5, WeaponType.UZI -> ChiptuneEngine.SfxType.MP4_SHOT
            WeaponType.RPG, WeaponType.GRENADE_LAUNCHER, WeaponType.CLUSTER_MORTAR -> ChiptuneEngine.SfxType.RPG_LAUNCH
            WeaponType.CALIBER, WeaponType.HEAVY_PISTOL -> ChiptuneEngine.SfxType.CALIBER_SHOT
            WeaponType.SHOTGUN, WeaponType.PLASMA_SHOTGUN -> ChiptuneEngine.SfxType.SHOTGUN_BLAST
            WeaponType.MINIGUN -> ChiptuneEngine.SfxType.MINIGUN_SPIN
            WeaponType.FLAMETHROWER -> ChiptuneEngine.SfxType.FLAMETHROWER
            WeaponType.BOW -> ChiptuneEngine.SfxType.BOW_TWANG
            WeaponType.FROST_CANNON -> ChiptuneEngine.SfxType.MAGIC_ICE
            WeaponType.TESLA_COIL, WeaponType.ELEMENT_STAFF -> ChiptuneEngine.SfxType.MAGIC_LIGHTNING
            else -> ChiptuneEngine.SfxType.AK47_SHOT
        }
        engine.audio.playSfx(sfx)

        if (spec.bulletKind !in setOf(
                BulletKind.ARROW, BulletKind.FLAME_STREAM, BulletKind.ELEMENT_BOLT,
                BulletKind.FROST_BOLT, BulletKind.TESLA_ARC, BulletKind.KATANA_SLASH
            )
        ) {
            engine.spawnShellCasing(dir, muzzleY)
        }
        if (m.weaponType in setOf(WeaponType.RPG, WeaponType.SHOTGUN, WeaponType.PLASMA_SHOTGUN, WeaponType.CALIBER, WeaponType.CLUSTER_MORTAR, WeaponType.FROST_CANNON)) {
            engine.triggerScreenShake(if (m.weaponType == WeaponType.RPG || m.weaponType == WeaponType.CLUSTER_MORTAR) 2.8f else 1.8f, 0.11f)
        }
    }

    private fun fireCustomLabWeapon(engine: GameEngine, w: CustomLabWeapon) {
        val m = engine.mario
        val rateMult = (if (m.overdriveTimer > 0f) 0.65f else 1f) * (if (m.rageTimer > 0f) 0.78f else 1f)
        m.akFireCooldown = (w.effectiveFireInterval * rateMult).coerceAtLeast(0.05f)
        m.akRecoilTimer = 0.08f
        m.muzzleFlashTimer = 0.07f
        m.fireThrowTimer = 0.14f

        val dir = if (m.facingRight) 1f else -1f
        val muzzleX = m.x + if (m.facingRight) m.width + 9f else -11f
        val muzzleY = m.y + m.height * 0.44f
        val isCrit = Random.nextFloat() < (0.14f + engine.progression.critBonus())
        val finalDmg = (w.effectiveDamage * (if (isCrit) 2 else 1) * (if (m.rageTimer > 0f) 1.35f else 1f)).toInt().coerceAtLeast(1)

        when (w.fireStyle) {
            LabFireStyle.HYBRID_FUSION -> {
                val arch = w.resolvedHybridArchetype
                val hybridDmg = (finalDmg * 1.45f).toInt().coerceAtLeast(2)
                val spd = (w.effectiveProjectileSpeed * 1.15f).coerceAtLeast(260f)
                val life = (w.effectiveLifeSec * 1.18f).coerceAtLeast(0.6f)
                val baseRadius = (w.effectiveBulletRadius * 1.35f).coerceAtLeast(4.5f)
                val c = arch.colorArgb

                when (arch) {
                    HybridArchetype.NOVA_BEAM -> {
                        val beamLen = 220f + w.rangeSlider * 2.3f
                        val endX = muzzleX + dir * beamLen
                        val minX = minOf(muzzleX, endX)
                        val maxX = maxOf(muzzleX, endX)
                        engine.laserBeams += LaserBeamEffect(muzzleX, muzzleY, endX, muzzleY, c)
                        engine.audio.playSfx(ChiptuneEngine.SfxType.LASER_BEAM)
                        engine.triggerScreenShake(3.2f, 0.12f)
                        val targets = engine.activeArea.enemies.filter {
                            !it.dead && it.state != EnemyState.FLIPPED_DYING &&
                                it.x + it.width >= minX && it.x <= maxX &&
                                it.y <= muzzleY + 18f && it.y + it.height >= muzzleY - 18f
                        }
                        for (e in targets) {
                            if (e.type.isBoss()) {
                                engine.damageBoss(e, hybridDmg, GameEngine.BossHitSource.WEAPON, BulletKind.RAIL_SLUG)
                            } else {
                                engine.applyEnemyDamage(e, hybridDmg, dir * 150f, c, isCrit, w.element, ignoreArmor = true)
                            }
                        }
                        // Signature nova burst right at the end of the synthesized beam
                        engine.triggerExplosion(
                            endX, muzzleY,
                            radius = w.effectiveExplosiveRadius.coerceAtLeast(46f),
                            baseDamage = (hybridDmg * 0.7f).toInt().coerceAtLeast(1),
                            breakBricks = true,
                            color = c
                        )
                    }
                    HybridArchetype.RICOCHET_WAVE -> {
                        engine.bullets += BulletEntity(
                            id = engine.allocId(),
                            x = muzzleX, y = muzzleY,
                            vx = dir * (spd * 1.05f), vy = -12f,
                            gravity = 20f,
                            life = life * 1.25f,
                            isFireInfused = w.burn,
                            weaponLevel = 5, damage = hybridDmg,
                            kind = BulletKind.KATANA_SLASH,
                            element = w.element,
                            pierceRemaining = 4,
                            bouncesRemaining = 4,
                            isCrit = isCrit,
                            burnDuration = if (w.burn) 2.5f else 0f,
                            poisonDuration = if (w.poison) 2.8f else 0f,
                            freezeDuration = if (w.freeze) 2.2f else 0f,
                            customColorArgb = c,
                            customRadius = baseRadius * 1.15f,
                            explosiveRadius = if (w.explosive) w.effectiveExplosiveRadius else 0f,
                            chainLightning = w.chainLightning,
                            hybridVisualId = arch.name
                        )
                        engine.audio.playSfx(ChiptuneEngine.SfxType.SWORD_SLASH)
                    }
                    HybridArchetype.METEOR_SHARD -> {
                        engine.bullets += BulletEntity(
                            id = engine.allocId(),
                            x = muzzleX, y = muzzleY,
                            vx = dir * (spd * 0.88f), vy = -110f,
                            gravity = 230f,
                            life = life * 1.15f,
                            isFireInfused = true,
                            weaponLevel = 5, damage = hybridDmg,
                            kind = BulletKind.GRENADE,
                            element = ElementType.FIRE,
                            pierceRemaining = 0,
                            bouncesRemaining = 1,
                            isCrit = isCrit,
                            burnDuration = 3.2f,
                            poisonDuration = if (w.poison) 2.5f else 0f,
                            freezeDuration = if (w.freeze) 2.0f else 0f,
                            customColorArgb = c,
                            customRadius = baseRadius * 1.3f,
                            explosiveRadius = w.effectiveExplosiveRadius.coerceAtLeast(52f),
                            chainLightning = w.chainLightning,
                            hybridVisualId = arch.name
                        )
                        engine.audio.playSfx(ChiptuneEngine.SfxType.RPG_LAUNCH)
                        engine.triggerScreenShake(2.8f, 0.11f)
                    }
                    else -> {
                        val isPierceHigh = arch == HybridArchetype.HELIX_ORB || arch == HybridArchetype.RAIL_ARC_BOLT
                        val isExp = arch == HybridArchetype.CLUSTER_LANCE || w.explosive
                        val isArc = arch == HybridArchetype.RAIL_ARC_BOLT || w.chainLightning
                        val isFrostFire = arch == HybridArchetype.FROSTFIRE_SURGE
                        engine.bullets += BulletEntity(
                            id = engine.allocId(),
                            x = muzzleX, y = muzzleY,
                            vx = dir * (if (arch == HybridArchetype.RAIL_ARC_BOLT) spd * 1.4f else spd),
                            vy = 0f,
                            gravity = 0f,
                            life = life,
                            isFireInfused = isFrostFire || w.burn,
                            weaponLevel = 5, damage = hybridDmg,
                            kind = if (arch == HybridArchetype.RAIL_ARC_BOLT) BulletKind.RAIL_SLUG else BulletKind.PLASMA_PELLET,
                            element = w.element ?: if (isFrostFire) ElementType.FIRE else null,
                            pierceRemaining = if (isPierceHigh) 5 else maxOf(2, w.effectivePierce),
                            bouncesRemaining = if (arch == HybridArchetype.VORTEX_ROUND) 3 else 0,
                            isCrit = isCrit,
                            burnDuration = if (isFrostFire || w.burn) 2.8f else 0f,
                            poisonDuration = if (w.poison) 3.0f else 0f,
                            freezeDuration = if (isFrostFire || w.freeze) 2.4f else 0f,
                            customColorArgb = c,
                            customRadius = baseRadius,
                            explosiveRadius = if (isExp) w.effectiveExplosiveRadius.coerceAtLeast(42f) else 0f,
                            chainLightning = isArc,
                            hybridVisualId = arch.name
                        )
                        engine.audio.playSfx(
                            if (arch == HybridArchetype.CLUSTER_LANCE) ChiptuneEngine.SfxType.RPG_LAUNCH
                            else ChiptuneEngine.SfxType.MAGIC_LIGHTNING
                        )
                        if (isExp || arch == HybridArchetype.RAIL_ARC_BOLT) engine.triggerScreenShake(2.2f, 0.09f)
                    }
                }
            }
            LabFireStyle.LASER_BEAM -> {
                val beamLen = 190f + w.rangeSlider * 2.2f
                val endX = muzzleX + dir * beamLen
                val minX = minOf(muzzleX, endX)
                val maxX = maxOf(muzzleX, endX)
                engine.laserBeams += LaserBeamEffect(muzzleX, muzzleY, endX, muzzleY, w.glowColorArgb)
                engine.audio.playSfx(ChiptuneEngine.SfxType.LASER_BEAM)
                engine.triggerScreenShake(2.4f, 0.10f)
                val targets = engine.activeArea.enemies.filter {
                    !it.dead && it.state != EnemyState.FLIPPED_DYING &&
                        it.x + it.width >= minX && it.x <= maxX &&
                        it.y <= muzzleY + 14f && it.y + it.height >= muzzleY - 14f
                }
                for (e in targets) {
                    if (e.type.isBoss()) {
                        engine.damageBoss(e, finalDmg, GameEngine.BossHitSource.WEAPON, BulletKind.RAIL_SLUG)
                    } else {
                        engine.applyEnemyDamage(e, finalDmg, dir * 130f, w.primaryColorArgb, isCrit, w.element, ignoreArmor = true)
                        if (w.burn) e.burnTimer = 2.6f
                        if (w.poison) e.poisonTimer = 3.0f
                        if (w.freeze) {
                            e.state = EnemyState.FROZEN
                            e.frozenTimer = 2.0f
                        }
                    }
                }
            }
            LabFireStyle.SWORD_WAVE -> {
                engine.audio.playSfx(ChiptuneEngine.SfxType.SWORD_SLASH)
                engine.swordSlashes += SwordSlashEffect(
                    x = m.x + if (m.facingRight) m.width + 2f else -24f,
                    y = m.y + m.height * 0.22f,
                    facingRight = m.facingRight,
                    colorArgb = w.primaryColorArgb
                )
                val waveCount = w.effectivePellets
                for (idx in 0 until waveCount) {
                    engine.swordWaves += SwordWaveProjectile(
                        id = engine.allocId(),
                        x = muzzleX + dir * (idx * 10f),
                        y = m.y + 2f + idx * 4f,
                        vx = dir * (w.effectiveProjectileSpeed + idx * 25f),
                        facingRight = m.facingRight,
                        colorArgb = if (idx == 0) w.primaryColorArgb else w.secondaryColorArgb,
                        damage = finalDmg
                    )
                }
            }
            else -> {
                val pellets = w.effectivePellets
                val grav = if (w.fireStyle == LabFireStyle.ARC_LOB) 240f else 0f
                val spread = w.effectiveSpreadRad
                for (i in 0 until pellets) {
                    val angle = if (pellets == 1) {
                        (Random.nextFloat() - 0.5f) * spread
                    } else {
                        ((i.toFloat() / (pellets - 1)) - 0.5f) * spread * 2f
                    }
                    val spd = w.effectiveProjectileSpeed
                    val vx = cos(angle.toDouble()).toFloat() * spd * dir
                    val vy = sin(angle.toDouble()).toFloat() * spd - (if (grav > 0f) 95f else 0f)
                    engine.bullets += BulletEntity(
                        id = engine.allocId(),
                        x = muzzleX,
                        y = muzzleY,
                        vx = vx,
                        vy = vy,
                        gravity = grav,
                        life = w.effectiveLifeSec,
                        isFireInfused = w.burn || w.element == ElementType.FIRE,
                        weaponLevel = 5,
                        damage = finalDmg,
                        kind = if (w.fireStyle == LabFireStyle.ARC_LOB) BulletKind.GRENADE else BulletKind.PLASMA_PELLET,
                        element = w.element,
                        pierceRemaining = w.effectivePierce,
                        bouncesRemaining = if (w.fireStyle == LabFireStyle.ARC_LOB) 1 else 0,
                        isCrit = isCrit,
                        burnDuration = if (w.burn) 2.8f else 0f,
                        poisonDuration = if (w.poison) 3.0f else 0f,
                        freezeDuration = if (w.freeze) 2.4f else 0f,
                        customColorArgb = if (i % 2 == 0) w.primaryColorArgb else w.secondaryColorArgb,
                        customRadius = w.effectiveBulletRadius,
                        explosiveRadius = w.effectiveExplosiveRadius,
                        chainLightning = w.chainLightning
                    )
                }
                val sfx = when (w.fireStyle) {
                    LabFireStyle.ARC_LOB -> ChiptuneEngine.SfxType.RPG_LAUNCH
                    LabFireStyle.SPREAD -> ChiptuneEngine.SfxType.SHOTGUN_BLAST
                    LabFireStyle.BURST -> ChiptuneEngine.SfxType.MP4_SHOT
                    else -> ChiptuneEngine.SfxType.MAGIC_LIGHTNING
                }
                engine.audio.playSfx(sfx)
                if (w.explosive) engine.triggerScreenShake(2.2f, 0.10f)
            }
        }
    }

    private fun firePlasmaLaserBeam(
        engine: GameEngine,
        startX: Float,
        startY: Float,
        dir: Float,
        lvl: Int,
        dmg: Int,
        isCrit: Boolean,
        isRailgun: Boolean = false
    ) {
        val beamLen = (if (isRailgun) 310f else 210f) + lvl * 22f
        val endX = startX + dir * beamLen
        val minX = minOf(startX, endX)
        val maxX = maxOf(startX, endX)
        engine.laserBeams += LaserBeamEffect(
            x1 = startX, y1 = startY, x2 = endX, y2 = startY,
            colorArgb = if (isRailgun) 0xFF38BDF8L else if (isCrit) 0xFFFACC15L else 0xFF22D3EEL
        )
        engine.audio.playSfx(if (isRailgun) ChiptuneEngine.SfxType.CALIBER_SHOT else ChiptuneEngine.SfxType.LASER_BEAM)
        engine.triggerScreenShake(if (isRailgun) 3.0f else 1.6f, 0.10f)

        val targets = engine.activeArea.enemies.filter {
            !it.dead && it.state != EnemyState.FLIPPED_DYING &&
                it.x + it.width >= minX && it.x <= maxX &&
                it.y <= startY + 13f && it.y + it.height >= startY - 13f
        }
        for (e in targets) {
            if (e.type == EnemyType.AEGIS_MAGE && e.armorHits > 0) {
                e.armorHits = (e.armorHits - if (isRailgun) 2 else 1).coerceAtLeast(0)
            }
            if (isRailgun && e.type == EnemyType.CORE_SENTINEL) {
                e.bossCharging = true
            }
            if (e.type.isBoss()) {
                if (isRailgun && (e.type == EnemyType.FLYING_TURTLE_BOSS || e.type == EnemyType.SKY_CAPTAIN || e.type == EnemyType.STORM_DRAGON || e.type == EnemyType.STORM_TITAN)) {
                    e.bossGrounded = true
                    e.bossPhaseTimer = 2.6f
                }
                engine.damageBoss(
                    e,
                    if (isRailgun) (dmg + 1) else dmg,
                    GameEngine.BossHitSource.WEAPON,
                    bulletKind = BulletKind.RAIL_SLUG
                )
            } else {
                engine.applyEnemyDamage(e, dmg, dir * 130f, 0xFF22D3EEL, isCrit, null, ignoreArmor = isRailgun)
            }
        }
    }

    fun castSpecialOrElement(engine: GameEngine) {
        val m = engine.mario
        val combo = m.activeCombo
        if (combo != null && m.elementCooldown <= 0f) {
            castElementCombo(engine, combo)
            return
        }
        if (m.magicType != MagicType.NONE && m.magicCooldown <= 0f) {
            engine.castClassicMagicSpell()
            return
        }
        val elem = m.primaryElement ?: engine.selectedCharacter.innateElement
        if (elem != null && m.elementCooldown <= 0f) {
            castCoreElementSkill(engine, elem)
            return
        }
        if (m.secondaryPowerCooldown <= 0f) {
            castHeroPower(engine, m.activePrimaryPower)
        }
    }

    fun castHeroPower(engine: GameEngine, power: HeroActivePower) {
        val m = engine.mario
        if (m.secondaryPowerCooldown > 0f) return
        m.secondaryPowerCooldown = (1.6f * engine.progression.cooldownReductionMult()).coerceAtLeast(0.6f)
        val dir = if (m.facingRight) 1f else -1f
        val mult = engine.progression.elementDamageMult()
        engine.addPopup(power.persianName, m.x, m.y - 14f, power.colorArgb)
        when (power) {
            HeroActivePower.FIRE_BURST -> {
                for (vyOff in listOf(-40f, 0f, 40f)) {
                    engine.magicProjectiles += MagicProjectileEntity(
                        engine.allocId(), MagicType.FIRE, m.x + m.width * 0.5f, m.y + 4f,
                        dir * 235f, vyOff, life = 0.85f, elementOverride = ElementType.FIRE
                    )
                }
                engine.audio.playSfx(ChiptuneEngine.SfxType.FIREBALL)
            }
            HeroActivePower.ICE_NOVA -> {
                m.hasEnergyShield = true
                engine.magicProjectiles += MagicProjectileEntity(
                    engine.allocId(), MagicType.ICE, m.x + m.width * 0.5f, m.y + 2f,
                    dir * 240f, 0f, life = 0.95f, elementOverride = ElementType.WATER
                )
                engine.audio.playSfx(ChiptuneEngine.SfxType.MAGIC_ICE)
            }
            HeroActivePower.LIGHTNING_STRIKE -> {
                engine.magicProjectiles += MagicProjectileEntity(
                    engine.allocId(), MagicType.LIGHTNING, m.x + m.width * 0.5f, m.y + 4f,
                    dir * 440f, 0f, life = 0.75f
                )
                engine.audio.playSfx(ChiptuneEngine.SfxType.MAGIC_LIGHTNING)
            }
            HeroActivePower.WIND_CYCLONE -> {
                m.vy = -255f
                engine.magicProjectiles += MagicProjectileEntity(
                    engine.allocId(), MagicType.WIND, m.x + m.width * 0.5f, m.y,
                    dir * 210f, 0f, life = 1.25f, elementOverride = ElementType.WIND
                )
                engine.audio.playSfx(ChiptuneEngine.SfxType.MAGIC_WIND)
            }
            HeroActivePower.SHADOW_STEP -> {
                m.shadowCloneTimer = maxOf(m.shadowCloneTimer, 6.0f)
                m.invulnerableTimer = maxOf(m.invulnerableTimer, 0.75f)
                engine.spawnDustPuff(m.x + m.width * 0.5f, m.y + m.height * 0.5f, 0xFFA78BFAL)
                engine.audio.playSfx(ChiptuneEngine.SfxType.CLONE_SUMMON)
            }
            HeroActivePower.LIGHT_HEAL -> {
                m.hp = (m.hp + 25).coerceAtMost(m.maxHp)
                engine.activeArea.enemies.forEach { e ->
                    if (!e.dead && !e.type.isBoss() && abs(e.x - m.x) < 110f) {
                        e.cloakAlpha = if (e.type == EnemyType.MIRROR_PHANTOM) 0.45f else 1f
                        engine.applyEnemyDamage(e, (2 * mult).toInt(), if (e.x >= m.x) 70f else -70f, 0xFFFEF08AL, false, null, ignoreArmor = true)
                    }
                }
                engine.audio.playSfx(ChiptuneEngine.SfxType.HEART_HEAL)
            }
            HeroActivePower.EARTH_QUAKE -> {
                m.armorStacks = (m.armorStacks + 1).coerceAtMost(4)
                engine.triggerEarthquakeAtPlayer((3 * mult).toInt(), ElementType.EARTH)
            }
            HeroActivePower.POISON_MIST -> {
                engine.fireballs += FireballEntity(
                    engine.allocId(), m.x + m.width * 0.5f, m.y + 4f, dir * 215f, -30f, isPoisonOrb = true
                )
                engine.audio.playSfx(ChiptuneEngine.SfxType.POISON_SPLASH)
            }
            HeroActivePower.CHRONO_BUBBLE -> {
                m.speedBoostTimer = maxOf(m.speedBoostTimer, 4.5f)
                m.invulnerableTimer = maxOf(m.invulnerableTimer, 0.7f)
                engine.activeArea.enemies.forEach { e ->
                    if (!e.dead && !e.type.isBoss() && abs(e.x - m.x) < 125f) {
                        e.state = EnemyState.FROZEN
                        e.frozenTimer = 4.5f
                    }
                }
                engine.magicProjectiles += MagicProjectileEntity(
                    engine.allocId(), MagicType.CHRONO_FREEZE, m.x + m.width * 0.5f, m.y + 2f,
                    dir * 230f, 0f, life = 1.0f, elementOverride = ElementType.WATER
                )
                engine.audio.playSfx(ChiptuneEngine.SfxType.MAGIC_ICE)
            }
            HeroActivePower.MAGMA_ERUPTION -> {
                engine.groundHazards += GroundHazardZone(engine.allocId(), m.x + dir * 22f, m.y + m.height - 4f, width = 60f, kind = HazardKind.LAVA_POOL, life = 4.0f)
                for (vxOff in listOf(-95f, 0f, 95f)) {
                    engine.fireballs += FireballEntity(
                        engine.allocId(), m.x + m.width * 0.5f, m.y, vxOff + dir * 110f, -155f
                    )
                }
                engine.triggerExplosion(m.x + dir * 28f, m.y + 8f, radius = 52f, baseDamage = (3 * mult).toInt(), breakBricks = true)
            }
            HeroActivePower.SOLAR_FLARE -> {
                m.hp = (m.hp + 20).coerceAtMost(m.maxHp)
                m.hasLightPower = true
                engine.activeArea.enemies.forEach { e ->
                    if (!e.dead && abs(e.x - m.x) < 140f) {
                        if (e.type == EnemyType.MIRROR_PHANTOM) e.cloakAlpha = 0.4f
                        else if (e.type == EnemyType.INVISIBLE_STALKER) e.cloakAlpha = 1f
                        if (e.type.isBoss()) engine.damageBoss(e, (2 * mult).toInt(), GameEngine.BossHitSource.MAGIC)
                        else engine.applyEnemyDamage(e, (3 * mult).toInt(), if (e.x >= m.x) 95f else -95f, 0xFFFACC15L, true, null, ignoreArmor = true)
                    }
                }
                engine.spawnImpactSparks(m.x + m.width * 0.5f, m.y + m.height * 0.5f, 0xFFFACC15L)
                engine.audio.playSfx(ChiptuneEngine.SfxType.OVERDRIVE_SURGE)
            }
            HeroActivePower.GRAVITY_CRUSH -> {
                engine.gravityVortices += GravityVortexEntity(
                    engine.allocId(), m.x + dir * 36f, m.y, dir * 55f, 0f, life = 2.2f, pullRadius = 92f
                )
                engine.audio.playSfx(ChiptuneEngine.SfxType.VORTEX_PULL)
            }
        }
    }

    fun castCoreElementSkill(engine: GameEngine, elem: ElementType) {
        val m = engine.mario
        m.elementCooldown = (0.55f * engine.progression.cooldownReductionMult()).coerceAtLeast(0.22f)
        val dir = if (m.facingRight) 1f else -1f
        val mult = engine.progression.elementDamageMult()

        when (elem) {
            ElementType.FIRE -> {
                for (vyOff in listOf(-45f, 0f, 45f)) {
                    engine.magicProjectiles += MagicProjectileEntity(
                        id = engine.allocId(), type = MagicType.FIRE,
                        x = m.x + m.width / 2f, y = m.y + 4f,
                        vx = dir * 240f, vy = vyOff, life = 0.9f, elementOverride = ElementType.FIRE
                    )
                }
                engine.groundHazards += GroundHazardZone(engine.allocId(), m.x + dir * 18f, m.y + m.height - 4f, width = 34f, kind = HazardKind.FIRE_TRAIL, life = 3.0f)
                engine.audio.playSfx(ChiptuneEngine.SfxType.FIREBALL)
            }
            ElementType.WATER -> {
                m.hasEnergyShield = true
                m.oxygen = 100f
                engine.magicProjectiles += MagicProjectileEntity(
                    id = engine.allocId(), type = MagicType.ICE,
                    x = m.x + m.width / 2f, y = m.y + 2f,
                    vx = dir * 220f, vy = 0f, life = 1.0f, elementOverride = ElementType.WATER
                )
                engine.audio.playSfx(ChiptuneEngine.SfxType.MAGIC_ICE)
            }
            ElementType.EARTH -> {
                m.armorStacks = (m.armorStacks + 1).coerceAtMost(3)
                engine.triggerEarthquakeAtPlayer((3 * mult).toInt(), ElementType.EARTH)
            }
            ElementType.WIND -> {
                m.vy = -265f
                m.flightEnergy = (m.flightEnergy + 35f).coerceAtMost(100f)
                engine.magicProjectiles += MagicProjectileEntity(
                    id = engine.allocId(), type = MagicType.WIND,
                    x = m.x + m.width / 2f, y = m.y,
                    vx = dir * 195f, vy = 0f, life = 1.3f, elementOverride = ElementType.WIND
                )
                engine.audio.playSfx(ChiptuneEngine.SfxType.MAGIC_WIND)
            }
        }
        engine.addPopup(elem.persianName, m.x, m.y - 12f, elem.colorArgb)
    }

    fun castElementCombo(engine: GameEngine, combo: ElementComboType) {
        val m = engine.mario
        engine.markComboElementUsed()
        m.elementCooldown = (0.85f * engine.progression.cooldownReductionMult()).coerceAtLeast(0.35f)
        val dir = if (m.facingRight) 1f else -1f
        val mult = engine.progression.elementDamageMult()
        engine.audio.playSfx(ChiptuneEngine.SfxType.ELEMENT_COMBO)
        engine.addPopup(combo.persianName, m.x - 10f, m.y - 16f, combo.colorArgb)
        engine.chargeMeters(rageGain = 14f, ultGain = 16f)

        when (combo) {
            ElementComboType.STEAM_EXPLOSION -> {
                engine.triggerExplosion(m.x + dir * 28f, m.y + 8f, radius = 64f, baseDamage = (5 * mult).toInt(), breakBricks = true)
            }
            ElementComboType.MOLTEN_LAVA -> {
                engine.groundHazards += GroundHazardZone(engine.allocId(), m.x + dir * 16f, m.y + m.height - 4f, width = 58f, kind = HazardKind.LAVA_POOL, life = 4.2f)
                engine.magicProjectiles += MagicProjectileEntity(engine.allocId(), MagicType.FIRE, m.x, m.y, dir * 210f, -60f, life = 1.2f, comboOverride = combo)
            }
            ElementComboType.FIRESTORM -> {
                engine.magicProjectiles += MagicProjectileEntity(engine.allocId(), MagicType.WIND, m.x, m.y - 4f, dir * 185f, 0f, life = 1.6f, comboOverride = combo)
                engine.magicProjectiles += MagicProjectileEntity(engine.allocId(), MagicType.FIRE, m.x, m.y + 4f, dir * 235f, 0f, life = 1.2f, comboOverride = combo)
            }
            ElementComboType.BLIZZARD_STORM -> {
                engine.activeArea.enemies.forEach { e ->
                    if (!e.dead && abs(e.x - m.x) < 160f) {
                        if (e.type.isBoss()) engine.damageBoss(e, (3 * mult).toInt(), GameEngine.BossHitSource.MAGIC)
                        else {
                            e.state = EnemyState.FROZEN
                            e.frozenTimer = 4.5f
                            engine.spawnImpactSparks(e.x + e.width / 2f, e.y + 4f, 0xFF67E8F9L)
                        }
                    }
                }
            }
            ElementComboType.TANGLING_VINES -> {
                m.hp = (m.hp + 15).coerceAtMost(m.maxHp)
                engine.groundHazards += GroundHazardZone(engine.allocId(), m.x + dir * 18f, m.y + m.height - 4f, width = 62f, kind = HazardKind.THORN_VINES, life = 4.5f)
                engine.activeArea.enemies.forEach { e ->
                    if (!e.dead && !e.type.isBoss() && abs(e.x - m.x) < 130f) {
                        e.state = EnemyState.ROOTED
                        e.rootTimer = 3.5f
                        e.vx = 0f
                    }
                }
            }
            ElementComboType.SANDSTORM -> {
                engine.gravityVortices += GravityVortexEntity(engine.allocId(), m.x + dir * 32f, m.y, dir * 95f, 0f, life = 2.4f, pullRadius = 96f, elementCombo = combo)
            }
        }
    }

    fun castUltimate(engine: GameEngine) {
        val m = engine.mario
        if (m.ultimateMeter < 100f) return
        m.ultimateMeter = 0f
        engine.slowMoTimer = 0.65f
        engine.triggerScreenShake(5.5f, 0.35f)
        engine.audio.playSfx(ChiptuneEngine.SfxType.ULTIMATE_SURGE)
        val elem = m.primaryElement ?: engine.selectedCharacter.innateElement ?: ElementType.FIRE
        engine.triggerDialogue(VoiceCue.ULTIMATE_READY, "آلتیمیت: ${elem.ultimateName}!")
        engine.addPopup("★ ${elem.ultimateName} ★", m.x - 20f, m.y - 22f, elem.colorArgb)

        val dmg = (9 * engine.progression.elementDamageMult()).toInt()
        engine.activeArea.enemies.forEach { e ->
            if (!e.dead && e.state != EnemyState.FLIPPED_DYING && abs(e.x - m.x) < 220f) {
                if (e.type.isBoss()) {
                    engine.damageBoss(e, (dmg * 0.65f).toInt().coerceAtLeast(3), GameEngine.BossHitSource.MAGIC)
                } else {
                    engine.applyEnemyDamage(e, dmg, if (e.x >= m.x) 140f else -140f, elem.colorArgb, true, elem, ignoreArmor = true)
                }
            }
        }
        engine.triggerExplosion(m.x + 8f, m.y + 8f, radius = 92f, baseDamage = 0, breakBricks = true, color = elem.colorArgb)
    }
}
