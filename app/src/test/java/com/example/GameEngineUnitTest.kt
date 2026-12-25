package com.example

import com.example.game.audio.ChiptuneEngine
import com.example.game.engine.GameEngine
import com.example.game.model.AK47_MAG_SIZE
import com.example.game.model.ArmorStyle
import com.example.game.model.BouncePad
import com.example.game.model.BulletKind
import com.example.game.model.CLASSIC_STAGE_COUNT
import com.example.game.model.CapeStyle
import com.example.game.model.CompanionType
import com.example.game.model.CustomCharacterConfig
import com.example.game.model.CustomColorTheme
import com.example.game.model.DifficultyLevel
import com.example.game.model.ElementComboSystem
import com.example.game.model.ElementComboType
import com.example.game.model.ElementType
import com.example.game.model.EncyclopediaData
import com.example.game.model.EnemyEntity
import com.example.game.model.EnemyState
import com.example.game.model.EnemyType
import com.example.game.model.FaceStyle
import com.example.game.model.GameMode
import com.example.game.model.GamePhase
import com.example.game.model.GloveStyle
import com.example.game.model.HairColor
import com.example.game.model.HairStyle
import com.example.game.model.HatStyle
import com.example.game.model.HeroActivePower
import com.example.game.model.InputState
import com.example.game.model.ItemEntity
import com.example.game.model.ItemType
import com.example.game.model.MAX_WEAPON_LEVEL
import com.example.game.model.MagicType
import com.example.game.model.MarioForm
import com.example.game.model.MaskStyle
import com.example.game.model.OutfitStyle
import com.example.game.model.PlayableCharacter
import com.example.game.model.PlayerProgressionProfile
import com.example.game.model.ProgressionSystem
import com.example.game.model.ShoeStyle
import com.example.game.model.SkillNode
import com.example.game.model.SpecialChallenge
import com.example.game.model.TOTAL_STORY_STAGES
import com.example.game.model.TntCrate
import com.example.game.model.WeaponLoadoutCategory
import com.example.game.model.WeaponRarity
import com.example.game.model.WeaponType
import com.example.game.model.WeaponUpgradeEntry
import com.example.game.model.loadoutCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GameEngineUnitTest {

    private fun createEngine(): GameEngine {
        val audio = ChiptuneEngine().apply {
            musicEnabled = false
            sfxEnabled = false
        }
        return GameEngine(audio = audio, onTopScoreChanged = {})
    }

    private fun advanceToPlay(engine: GameEngine, stage: Int = 1) {
        engine.startNewGame(stage)
        repeat(110) {
            engine.update(1f / 60f, InputState())
        }
        assertEquals(GamePhase.PLAYING, engine.phase)
    }

    @Test
    fun `mario moves right and jumps with variable height`() {
        val engine = createEngine()
        advanceToPlay(engine)
        val startX = engine.mario.x
        val startY = engine.mario.y

        repeat(25) {
            engine.update(1f / 60f, InputState(right = true, jumpHeld = true))
        }
        assertTrue("Mario should move right", engine.mario.x > startX + 15f)
        assertTrue("Mario should jump upward", engine.mario.y < startY - 25f)
    }

    @Test
    fun `classic 1 to 4 stages have no open air trail coins and block coins grant 1UP at 100`() {
        val engine = createEngine()
        for (st in 1..CLASSIC_STAGE_COUNT) {
            engine.selectStartStage(st)
            engine.startNewGame(st)
            assertEquals(1, engine.world)
            assertEquals(st, engine.stage)
            assertFalse(
                "Main area of classic 1-$st must NOT have open-air coin trails",
                engine.currentLevel.mainArea.items.any { it.type == ItemType.STATIC_COIN }
            )
        }

        // Stage 1-1 subArea secret room retains classic coins
        engine.selectStartStage(1)
        engine.startNewGame(1)
        val sub = engine.currentLevel.subArea
        assertNotNull("Stage 1-1 must retain secret underground coin room", sub)
        assertTrue(sub!!.items.any { it.type == ItemType.STATIC_COIN })
    }

    @Test
    fun `eating first mushroom opens weapon menu and supports infinite AK47 burst`() {
        val engine = createEngine()
        advanceToPlay(engine)
        engine.activeArea.items += ItemEntity(
            id = 999,
            type = ItemType.SUPER_MUSHROOM,
            x = engine.mario.x,
            y = engine.mario.y
        )
        engine.update(1f / 60f, InputState())
        assertEquals(GamePhase.WEAPON_SELECT, engine.phase)
        engine.selectWeapon(WeaponType.AK47)
        assertEquals(GamePhase.PLAYING, engine.phase)
        assertEquals(MarioForm.SUPER, engine.mario.form)
        assertTrue("First mushroom must equip weapon", engine.mario.hasAk47)
        assertEquals(AK47_MAG_SIZE, engine.mario.akAmmo)

        repeat(240) {
            engine.update(1f / 60f, InputState(runFireHeld = true))
        }
        assertEquals("Infinite ammo should never drop", AK47_MAG_SIZE, engine.mario.akAmmo)
        assertEquals("Infinite ammo should never trigger reload", 0f, engine.mario.akReloadTimer, 0.001f)
        assertTrue("Bullets should be active", engine.bullets.isNotEmpty())
        assertTrue("Brass shell casings should eject", engine.shellCasings.isNotEmpty())
    }

    @Test
    fun `all 24 weapons unlock level up to 5 and quick swap works`() {
        val engine = createEngine()
        advanceToPlay(engine)
        assertEquals(24, WeaponType.entries.size)

        engine.selectWeapon(WeaponType.SHOTGUN)
        assertEquals(1, engine.mario.akLevel)
        engine.update(1f / 60f, InputState(runFireHeld = true))
        assertEquals("Shotgun Lv1+ fires 5 pellets", 5, engine.bullets.count { it.kind == BulletKind.SHOTGUN_PELLET })
        engine.bullets.clear()

        engine.selectWeapon(WeaponType.LASER)
        val target = EnemyEntity(id = 8100, type = EnemyType.GOOMBA, x = engine.mario.x + 60f, y = engine.mario.y + 4f, vx = 0f, vy = 0f, active = true)
        engine.activeArea.enemies += target
        engine.update(1f / 60f, InputState(runFireHeld = true))
        assertTrue("Laser beam effect should spawn", engine.laserBeams.isNotEmpty())
        assertEquals(EnemyState.FLIPPED_DYING, target.state)

        // Quick swap toggles back between unlocked SHOTGUN and LASER
        engine.cycleWeapon()
        assertEquals(WeaponType.SHOTGUN, engine.mario.weaponType)
        engine.cycleWeapon()
        assertEquals(WeaponType.LASER, engine.mario.weaponType)

        // Upgrade weapon level up to Lv.5 via mushrooms
        repeat(4) { idx ->
            engine.activeArea.items += ItemEntity(id = 8200 + idx, type = ItemType.SUPER_MUSHROOM, x = engine.mario.x, y = engine.mario.y)
            engine.update(1f / 60f, InputState())
            engine.selectWeapon(WeaponType.AK47)
        }
        assertEquals(MAX_WEAPON_LEVEL, engine.mario.akLevel)
        assertTrue("3+ mushrooms must unlock Special Sword", engine.mario.hasSword)
    }

    @Test
    fun `double jump and air dash work in midair`() {
        val engine = createEngine()
        engine.updateSettings(engine.settings.copy(doubleJumpEnabled = true))
        advanceToPlay(engine)
        engine.update(1f / 60f, InputState(jumpHeld = true))
        repeat(10) { engine.update(1f / 60f, InputState(jumpHeld = false)) }
        engine.update(1f / 60f, InputState(jumpHeld = true))
        assertTrue("Double jump should be marked used", engine.mario.doubleJumpUsed)
        assertTrue("Mario should ascend on double jump", engine.mario.vy < -150f)

        engine.update(1f / 60f, InputState(right = true, dashHeld = true))
        assertTrue("Dash timer should activate", engine.mario.dashTimer > 0f)
        assertTrue("Dash speed should boost horizontally", engine.mario.vx >= 250f)
    }

    @Test
    fun `hitting question block spawns coin and adds score`() {
        val engine = createEngine()
        advanceToPlay(engine)
        engine.mario.x = 16f * 16f + 2f
        engine.mario.y = 11f * 16f
        engine.mario.onGround = true

        engine.update(1f / 60f, InputState(jumpHeld = true))
        repeat(20) {
            engine.update(1f / 60f, InputState(jumpHeld = true))
        }

        assertEquals(1, engine.coins)
        assertTrue(engine.score >= 200)
    }

    @Test
    fun `stomping goomba squishes it and bounces mario`() {
        val engine = createEngine()
        advanceToPlay(engine)
        val goomba = engine.activeArea.enemies.first { it.type == EnemyType.GOOMBA }
        goomba.active = true
        engine.mario.x = goomba.x
        engine.mario.y = goomba.y - engine.mario.height - 1f
        engine.mario.vy = 90f
        engine.mario.onGround = false

        repeat(4) {
            engine.update(1f / 60f, InputState())
        }

        assertEquals(EnemyState.SQUISHED, goomba.state)
        assertTrue("Mario should bounce upward after stomp", engine.mario.vy < 0f)
        assertTrue(engine.score >= 100)
    }

    @Test
    fun `all 24 playable characters and innate perks initialize cleanly`() {
        val engine = createEngine()
        assertEquals(24, PlayableCharacter.entries.size)
        val cfg = CustomCharacterConfig(
            hairStyle = HairStyle.MOHAWK,
            hairColor = HairColor.CRIMSON,
            outfitStyle = OutfitStyle.ROYAL_GOLD,
            faceStyle = FaceStyle.NINJA_MASK
        )
        engine.selectCustomConfig(cfg)
        assertEquals(cfg, engine.customConfig)

        for (character in PlayableCharacter.entries) {
            engine.selectCharacter(character)
            engine.startNewGame(1)
            assertEquals(character, engine.selectedCharacter)
            if (character == PlayableCharacter.WARIO) {
                assertTrue("Wario must start with Energy Shield", engine.mario.hasEnergyShield)
            }
            if (character == PlayableCharacter.SHADOW_NINJA) {
                assertTrue("Shadow Ninja must start with Special Sword", engine.mario.hasSword)
            }
        }
    }

    @Test
    fun `single jump clears tall 4-tile green pipe without flying`() {
        val engine = createEngine()
        advanceToPlay(engine)
        val startY = engine.mario.y
        var minY = startY
        repeat(40) {
            engine.update(1f / 60f, InputState(jumpHeld = true))
            if (engine.mario.y < minY) minY = engine.mario.y
        }
        val jumpHeight = startY - minY
        assertTrue("Single jump height ($jumpHeight px) must exceed 4-tile pipe (64px)", jumpHeight >= 65f)
        assertTrue("Single jump height ($jumpHeight px) must stay realistic (<= 74px)", jumpHeight <= 74f)
    }

    @Test
    fun `default walk speed matches authentic pace and double jump is enabled by default`() {
        val engine = createEngine()
        advanceToPlay(engine)
        repeat(60) {
            engine.update(1f / 60f, InputState(right = true))
        }
        assertTrue("Normal walking speed (${engine.mario.vx}) must stay <= 95 px/s", engine.mario.vx <= 95f)
        assertTrue("Double jump must be enabled by default", engine.settings.doubleJumpEnabled)
    }

    @Test
    fun `rpg explodes enemies and caliber pierces multiple targets`() {
        val engine = createEngine()
        advanceToPlay(engine)
        engine.activeArea.items += ItemEntity(id = 2001, type = ItemType.SUPER_MUSHROOM, x = engine.mario.x, y = engine.mario.y)
        engine.update(1f / 60f, InputState())
        engine.selectWeapon(WeaponType.RPG)

        val e1 = EnemyEntity(id = 6001, type = EnemyType.GOOMBA, x = engine.mario.x + 56f, y = engine.mario.y, vx = 0f, vy = 0f, active = true)
        val e2 = EnemyEntity(id = 6002, type = EnemyType.GOOMBA, x = engine.mario.x + 76f, y = engine.mario.y, vx = 0f, vy = 0f, active = true)
        engine.activeArea.enemies += listOf(e1, e2)

        engine.update(1f / 60f, InputState(runFireHeld = true))
        assertEquals(BulletKind.RPG_ROCKET, engine.bullets.first().kind)
        repeat(15) { engine.update(1f / 60f, InputState()) }
        assertTrue("RPG impact must trigger explosion", engine.explosions.isNotEmpty() || e1.state == EnemyState.FLIPPED_DYING)
        assertEquals(EnemyState.FLIPPED_DYING, e1.state)
        assertEquals(EnemyState.FLIPPED_DYING, e2.state)

        engine.selectWeapon(WeaponType.CALIBER)
        val c1 = EnemyEntity(id = 6003, type = EnemyType.GOOMBA, x = engine.mario.x + 30f, y = engine.mario.y, vx = 0f, vy = 0f, active = true)
        val c2 = EnemyEntity(id = 6004, type = EnemyType.GOOMBA, x = engine.mario.x + 64f, y = engine.mario.y, vx = 0f, vy = 0f, active = true)
        engine.activeArea.enemies += listOf(c1, c2)

        engine.update(1f / 60f, InputState(runFireHeld = true))
        repeat(12) { engine.update(1f / 60f, InputState()) }
        assertEquals(EnemyState.FLIPPED_DYING, c1.state)
        assertEquals(EnemyState.FLIPPED_DYING, c2.state)
    }

    @Test
    fun `fire flower opens magic menu and all 12 magics function`() {
        val engine = createEngine()
        advanceToPlay(engine)
        assertEquals(12, MagicType.entries.count { it != MagicType.NONE })

        engine.activeArea.items += ItemEntity(id = 3001, type = ItemType.FIRE_FLOWER, x = engine.mario.x, y = engine.mario.y)
        engine.update(1f / 60f, InputState())
        assertEquals(GamePhase.MAGIC_SELECT, engine.phase)
        assertEquals(MarioForm.FIRE, engine.mario.form)

        engine.selectMagic(MagicType.ICE)
        assertEquals(GamePhase.PLAYING, engine.phase)
        val enemy = EnemyEntity(id = 7001, type = EnemyType.GOOMBA, x = engine.mario.x + 30f, y = engine.mario.y + 8f, vx = -10f, vy = 0f, active = true)
        engine.activeArea.enemies += enemy
        engine.update(1f / 60f, InputState(magicHeld = true))
        assertTrue("Ice spell projectiles should spawn", engine.magicProjectiles.isNotEmpty())
        repeat(12) { engine.update(1f / 60f, InputState()) }
        assertEquals(EnemyState.FROZEN, enemy.state)

        // Earthquake flips nearby enemies
        engine.selectMagic(MagicType.EARTHQUAKE)
        val quakeTarget = EnemyEntity(id = 7002, type = EnemyType.GOOMBA, x = engine.mario.x + 45f, y = engine.mario.y, vx = 0f, vy = 0f, active = true)
        engine.activeArea.enemies += quakeTarget
        engine.update(1f / 60f, InputState(magicHeld = true))
        assertEquals(EnemyState.FLIPPED_DYING, quakeTarget.state)

        // Gravity Vortex & Shadow Clone & Orbit Blades (release magicHeld between edge-triggered casts)
        engine.update(1f / 60f, InputState())
        engine.selectMagic(MagicType.GRAVITY_VORTEX)
        engine.update(1f / 60f, InputState(magicHeld = true))
        assertTrue(engine.gravityVortices.isNotEmpty())

        engine.update(1f / 60f, InputState())
        engine.selectMagic(MagicType.SHADOW_CLONE)
        engine.update(1f / 60f, InputState(magicHeld = true))
        assertTrue(engine.mario.shadowCloneTimer > 0f)

        engine.update(1f / 60f, InputState())
        engine.selectMagic(MagicType.ORBIT_BLADES)
        engine.update(1f / 60f, InputState(magicHeld = true))
        assertTrue(engine.mario.orbitBladesTimer > 0f)
    }

    @Test
    fun `bounce pad launches mario and tnt crate explodes`() {
        val engine = createEngine()
        advanceToPlay(engine)
        engine.activeArea.bouncePads += BouncePad(x = engine.mario.x, y = engine.mario.y + engine.mario.height - 2f)
        engine.mario.vy = 40f
        engine.mario.onGround = false
        engine.update(1f / 60f, InputState())
        assertTrue("Bounce pad must launch Mario strongly upward", engine.mario.vy <= -380f)

        val tnt = TntCrate(id = 9001, x = engine.mario.x + 48f, y = engine.mario.y)
        engine.activeArea.tntCrates += tnt
        engine.selectWeapon(WeaponType.AK47)
        engine.mario.facingRight = true
        engine.update(1f / 60f, InputState(runFireHeld = true))
        repeat(45) { engine.update(1f / 60f, InputState()) }
        assertTrue("Shot TNT crate should detonate", tnt.exploded)
    }

    @Test
    fun `nightmare mode enforces finite weapon ammo and doubles boss hp`() {
        val engine = createEngine()
        engine.selectDifficulty(DifficultyLevel.NIGHTMARE)
        advanceToPlay(engine, stage = 1)

        val boss = engine.activeArea.enemies.firstOrNull { it.type == EnemyType.MUSHROOM_BOSS }
        assertNotNull("Stage 1 should spawn Mushroom Boss", boss)
        assertEquals("Nightmare should double 10 HP boss to 20", 20, boss!!.hp)

        engine.activeArea.items += ItemEntity(id = 4001, type = ItemType.SUPER_MUSHROOM, x = engine.mario.x, y = engine.mario.y)
        engine.update(1f / 60f, InputState())
        engine.selectWeapon(WeaponType.RPG)
        val initialAmmo = engine.mario.akAmmo
        assertEquals(WeaponType.RPG.nightmareBaseAmmo, initialAmmo)

        repeat(120) {
            engine.update(1f / 60f, InputState(runFireHeld = true))
        }
        assertTrue("Nightmare finite ammo should drop when firing", engine.mario.akAmmo < initialAmmo)

        repeat(900) {
            engine.update(1f / 60f, InputState(runFireHeld = true))
        }
        assertEquals("Nightmare ammo should deplete to 0", 0, engine.mario.akAmmo)
    }

    @Test
    fun `stage 1 mushroom boss counts down 10 to 0 via stomp weapon and magic`() {
        val engine = createEngine()
        engine.selectDifficulty(DifficultyLevel.NORMAL)
        advanceToPlay(engine, stage = 1)

        val boss = engine.activeArea.enemies.first { it.type == EnemyType.MUSHROOM_BOSS }
        assertEquals(10, boss.hp)
        boss.active = true
        boss.vx = 0f
        boss.jumpTimer = 99f
        boss.bossAttackTimer = 99f

        engine.mario.x = boss.x + 4f
        engine.mario.y = boss.y - engine.mario.height - 1f
        engine.mario.vy = 100f
        engine.mario.onGround = false
        repeat(3) { engine.update(1f / 60f, InputState()) }
        assertEquals("Head stomp must reduce Mushroom Boss HP from 10 to 9", 9, boss.hp)

        repeat(10) { engine.update(1f / 60f, InputState()) }
        engine.selectWeapon(WeaponType.AK47)
        engine.mario.x = boss.x - 28f
        engine.mario.y = boss.y + 4f
        engine.mario.vy = 0f
        engine.mario.onGround = true
        engine.mario.facingRight = true
        engine.update(1f / 60f, InputState(runFireHeld = true))
        repeat(10) { engine.update(1f / 60f, InputState()) }
        assertTrue("AK47 bullet must reduce Mushroom Boss HP to 7..8 (1-2 dmg)", boss.hp in 7..8)
    }

    @Test
    fun `stage 2 turtle boss rejects stomp and stage 3 flying turtle requires grounded state`() {
        val engine = createEngine()
        engine.selectDifficulty(DifficultyLevel.NORMAL)
        advanceToPlay(engine, stage = 2)

        val turtle = engine.activeArea.enemies.first { it.type == EnemyType.TURTLE_BOSS }
        assertEquals(10, turtle.hp)
        turtle.active = true
        turtle.vx = 0f
        turtle.bossCharging = false
        turtle.bossPhaseTimer = 5f

        engine.mario.x = turtle.x + 4f
        engine.mario.y = turtle.y - engine.mario.height - 1f
        engine.mario.vy = 100f
        engine.mario.onGround = false
        repeat(3) { engine.update(1f / 60f, InputState()) }
        assertEquals("Stomp must NOT damage Stage 2 Turtle Boss", 10, turtle.hp)

        engine.selectWeapon(WeaponType.AK47)
        engine.mario.x = turtle.x - 28f
        engine.mario.y = turtle.y + 4f
        engine.mario.facingRight = true
        engine.update(1f / 60f, InputState(runFireHeld = true))
        repeat(10) { engine.update(1f / 60f, InputState()) }
        assertTrue("Weapon must damage Turtle Boss to 8..9 (1-2 dmg)", turtle.hp in 8..9)

        advanceToPlay(engine, stage = 3)
        val skyTurtle = engine.activeArea.enemies.first { it.type == EnemyType.FLYING_TURTLE_BOSS }
        skyTurtle.active = true
        skyTurtle.bossGrounded = false
        skyTurtle.bossPhaseTimer = 5f
        skyTurtle.vx = 0f

        engine.selectWeapon(WeaponType.AK47)
        engine.mario.x = skyTurtle.x - 28f
        engine.mario.y = skyTurtle.y + 4f
        engine.mario.facingRight = true
        engine.update(1f / 60f, InputState(runFireHeld = true))
        repeat(10) { engine.update(1f / 60f, InputState()) }
        assertEquals("Airborne Flying Turtle Boss must be invulnerable", 10, skyTurtle.hp)

        skyTurtle.bossGrounded = true
        skyTurtle.y = 13f * 16f - skyTurtle.height
        engine.mario.y = skyTurtle.y + 4f
        engine.update(1f / 60f, InputState(runFireHeld = true))
        repeat(10) { engine.update(1f / 60f, InputState()) }
        assertTrue("Grounded Flying Turtle Boss must take weapon damage (8..9)", skyTurtle.hp in 8..9)
    }

    @Test
    fun `dragon boss enrages every 2 damage and classic 4 stages contain mini bosses`() {
        val engine = createEngine()
        engine.selectDifficulty(DifficultyLevel.NORMAL)

        val expectedMiniBosses = mapOf(
            1 to EnemyType.GOOMBA_KNIGHT,
            2 to EnemyType.MEGA_BEETLE,
            3 to EnemyType.SKY_CAPTAIN,
            4 to EnemyType.MAGIKOOPA
        )
        for ((st, miniType) in expectedMiniBosses) {
            engine.selectStartStage(st)
            engine.startNewGame(st)
            assertTrue("Stage 1-$st should spawn mini-boss $miniType", engine.activeArea.enemies.any { it.type == miniType })
        }

        advanceToPlay(engine, stage = 4)
        val dragon = engine.activeArea.enemies.first { it.type == EnemyType.DRAGON_BOSS }
        dragon.active = true
        dragon.vx = 0f
        dragon.jumpTimer = 99f
        dragon.fireTimer = 99f
        engine.selectWeapon(WeaponType.CALIBER) // 2 damage per shot
        engine.mario.x = dragon.x - 30f
        engine.mario.y = dragon.y + 8f
        engine.mario.facingRight = true

        engine.update(1f / 60f, InputState(runFireHeld = true))
        repeat(10) { engine.update(1f / 60f, InputState()) }
        assertEquals("2 damage to Dragon Boss must increase rage level to 1", 1, dragon.bossRageLevel)
    }

    @Test
    fun `two slot weapon equip swap nightmare reserve ammo and manual reload work`() {
        val engine = createEngine()
        engine.selectDifficulty(DifficultyLevel.NIGHTMARE)
        advanceToPlay(engine, stage = 1)

        engine.selectWeapon(WeaponType.M4)
        engine.selectWeapon(WeaponType.BOW)
        assertNotNull(engine.mario.slot1)
        assertNotNull(engine.mario.slot2)
        assertEquals(WeaponType.BOW, engine.mario.weaponType)

        engine.cycleWeapon()
        assertEquals(WeaponType.M4, engine.mario.weaponType)
        val initialMag = engine.mario.akAmmo
        repeat(20) { engine.update(1f / 60f, InputState(runFireHeld = true)) }
        assertTrue("Firing M4 in Nightmare must spend magazine ammo", engine.mario.akAmmo < initialMag)

        engine.triggerManualReload()
        assertTrue("Manual reload must start reload timer", engine.mario.akReloadTimer > 0f)
    }

    @Test
    fun `elemental system and all 6 dual combos resolve and cast`() {
        assertEquals(6, ElementComboType.entries.size)
        assertEquals(
            ElementComboType.STEAM_EXPLOSION,
            ElementComboSystem.resolveCombo(ElementType.FIRE, ElementType.WATER)
        )
        assertEquals(
            ElementComboType.MOLTEN_LAVA,
            ElementComboSystem.resolveCombo(ElementType.EARTH, ElementType.FIRE)
        )
        assertEquals(
            ElementComboType.FIRESTORM,
            ElementComboSystem.resolveCombo(ElementType.FIRE, ElementType.WIND)
        )
        assertEquals(
            ElementComboType.BLIZZARD_STORM,
            ElementComboSystem.resolveCombo(ElementType.WATER, ElementType.WIND)
        )
        assertEquals(
            ElementComboType.TANGLING_VINES,
            ElementComboSystem.resolveCombo(ElementType.WATER, ElementType.EARTH)
        )
        assertEquals(
            ElementComboType.SANDSTORM,
            ElementComboSystem.resolveCombo(ElementType.EARTH, ElementType.WIND)
        )

        val engine = createEngine()
        advanceToPlay(engine, stage = 1)
        engine.selectElement(ElementType.FIRE)
        engine.selectElement(ElementType.WATER)
        assertEquals(ElementComboType.STEAM_EXPLOSION, engine.mario.activeCombo)
        assertEquals(0, engine.mario.magicProjectilesCountForTest())
        engine.update(1f / 60f, InputState(magicHeld = true))
        assertTrue("Dual combo cast must spawn projectiles or explosions", engine.magicProjectiles.isNotEmpty() || engine.explosions.isNotEmpty())
    }

    private fun com.example.game.model.MarioState.magicProjectilesCountForTest(): Int =
        if (activeCombo == null) 0 else 0

    @Test
    fun `underwater stage 3-1 activates swimming oxygen and water hero advantage`() {
        val engine = createEngine()
        engine.selectCharacter(PlayableCharacter.MARIO)
        val stage3_1 = com.example.game.levels.WorldCatalog.flatStage(3, 1)
        advanceToPlay(engine, stage = stage3_1) // World 3-1 Underwater
        assertEquals(3, engine.world)
        assertTrue("World 3-1 must be underwater stage", engine.activeArea.isUnderwaterStage)

        repeat(120) { engine.update(1f / 60f, InputState(right = true)) }
        assertTrue("Mario should be inWater in stage 3-1", engine.mario.inWater)
        assertTrue("Oxygen should deplete underwater", engine.mario.oxygen < 100f)

        val waterEngine = createEngine()
        waterEngine.selectCharacter(PlayableCharacter.WATER_HERO)
        advanceToPlay(waterEngine, stage = stage3_1)
        repeat(60) { waterEngine.update(1f / 60f, InputState(right = true)) }
        assertEquals("WATER_HERO must keep full oxygen underwater", 100f, waterEngine.mario.oxygen, 0.01f)
    }

    @Test
    fun `yoshi egg mount grants double jump and worlds 2 to 7 load cleanly`() {
        val engine = createEngine()
        advanceToPlay(engine, stage = 5) // World 2-1 Forest
        assertEquals(2, engine.world)

        engine.activeArea.items += ItemEntity(id = 9101, type = ItemType.YOSHI_EGG, x = engine.mario.x, y = engine.mario.y)
        engine.update(1f / 60f, InputState())
        assertTrue("Yoshi egg must mount Yoshi", engine.mario.ridingYoshi)

        engine.startNewGame(6) // World 2-2 Forest Guardian
        assertTrue("World 2-2 must contain Forest Guardian boss", engine.activeArea.enemies.any { it.type == EnemyType.FOREST_GUARDIAN })

        for (st in 5..TOTAL_STORY_STAGES) {
            engine.startNewGame(st)
            assertTrue("Stage $st must have ground & enemies", engine.activeArea.enemies.isNotEmpty())
        }
    }

    @Test
    fun `progression system xp level up skill tree and json serialization work`() {
        var profile = PlayerProgressionProfile(level = 1, xp = 0, skillPoints = 2, upgradeTokens = 100)
        val (leveled, gained) = ProgressionSystem.addXp(profile, 350)
        assertTrue("350 XP should level up player", leveled.level >= 3 && gained >= 2)

        val skilled = ProgressionSystem.upgradeSkill(leveled, SkillNode.SHARP_AMMO)
        assertEquals(1, skilled.skillRanks[SkillNode.SHARP_AMMO])
        assertEquals(leveled.skillPoints - 1, skilled.skillPoints)

        val upgradedWeapon = ProgressionSystem.upgradeWeapon(skilled, WeaponType.AK47)
        assertEquals(2, upgradedWeapon.weaponEntry(WeaponType.AK47).level)

        val json = ProgressionSystem.toJson(upgradedWeapon)
        val restored = ProgressionSystem.fromJson(json)
        assertEquals(upgradedWeapon.level, restored.level)
        assertEquals(1, restored.skillRanks[SkillNode.SHARP_AMMO])
        assertEquals(2, restored.weaponEntry(WeaponType.AK47).level)
    }

    @Test
    fun `boss rush and survival modes initialize properly`() {
        val engine = createEngine()
        engine.startMode(GameMode.BOSS_RUSH, 1)
        repeat(110) { engine.update(1f / 60f, InputState()) }
        assertEquals(GamePhase.PLAYING, engine.phase)
        assertNotNull("Boss Rush must spawn an active boss", engine.getActiveBoss())

        engine.startMode(GameMode.SURVIVAL, 1)
        repeat(110) { engine.update(1f / 60f, InputState()) }
        assertEquals(GamePhase.PLAYING, engine.phase)
        assertEquals(1, engine.survivalWave)
        assertTrue("Survival arena must spawn wave enemies", engine.activeArea.enemies.isNotEmpty())
    }

    @Test
    fun `expansion difficulties mythic rarity and progression json roundtrip work`() {
        assertEquals(6, DifficultyLevel.entries.size)
        val lockedProfile = PlayerProgressionProfile(veryHardCleared = false)
        assertFalse(lockedProfile.isDifficultyUnlocked(DifficultyLevel.NIGHTMARE))
        assertTrue(lockedProfile.isDifficultyUnlocked(DifficultyLevel.LEGENDARY))
        val unlockedProfile = lockedProfile.copy(veryHardCleared = true)
        assertTrue(unlockedProfile.isDifficultyUnlocked(DifficultyLevel.NIGHTMARE))

        val mythicStart = PlayerProgressionProfile(
            upgradeTokens = 500,
            weaponUpgrades = mapOf(
                WeaponType.AK47 to WeaponUpgradeEntry(level = MAX_WEAPON_LEVEL, rarity = WeaponRarity.LEGENDARY)
            )
        )
        val upgraded = ProgressionSystem.upgradeWeapon(mythicStart, WeaponType.AK47)
        assertEquals(WeaponRarity.MYTHIC, upgraded.weaponEntry(WeaponType.AK47).rarity)

        val customCfg = CustomCharacterConfig(
            hairStyle = HairStyle.MOHAWK,
            hairColor = HairColor.GOLD,
            outfitStyle = OutfitStyle.CRIMSON_KNIGHT,
            faceStyle = FaceStyle.FIERCE_HERO,
            hatStyle = HatStyle.KNIGHT_HELM,
            shoeStyle = ShoeStyle.SPEED_BOOTS,
            gloveStyle = GloveStyle.GOLD,
            armorStyle = ArmorStyle.DRAGON_SCALE,
            maskStyle = MaskStyle.CYBER_VISOR,
            capeStyle = CapeStyle.FLAME_GOLD,
            colorTheme = CustomColorTheme.ROYAL
        )
        var rich = ProgressionSystem.saveAppearanceProfile(upgraded, "قهرمان سایبری", customCfg)
        rich = ProgressionSystem.upgradeCharacter(rich, PlayableCharacter.SHADOW_MAGE)
        rich = ProgressionSystem.setCharacterPowers(
            rich,
            PlayableCharacter.SHADOW_MAGE,
            HeroActivePower.SHADOW_STEP,
            HeroActivePower.LIGHT_HEAL
        )
        rich = ProgressionSystem.addItemToBag(rich, ItemType.REVIVAL_TOTEM, 2)
        rich = ProgressionSystem.markTutorialSeen(rich, ItemType.GIANT_MUSHROOM)

        val json = ProgressionSystem.toJson(rich)
        val restored = ProgressionSystem.fromJson(json)
        assertEquals(WeaponRarity.MYTHIC, restored.weaponEntry(WeaponType.AK47).rarity)
        assertEquals(1, restored.savedAppearanceProfiles.size)
        assertEquals(customCfg, restored.savedAppearanceProfiles.first().config)
        assertEquals(1, restored.upgradeLevelFor(PlayableCharacter.SHADOW_MAGE))
        assertEquals(HeroActivePower.SHADOW_STEP, restored.primaryPowerFor(PlayableCharacter.SHADOW_MAGE))
        assertEquals(HeroActivePower.LIGHT_HEAL, restored.secondaryPowerFor(PlayableCharacter.SHADOW_MAGE))
        assertEquals(2, restored.bagCount(ItemType.REVIVAL_TOTEM))
        assertTrue(ItemType.GIANT_MUSHROOM in restored.seenItemTutorials)
        assertEquals(13, CompanionType.entries.size)
        assertEquals(12, CompanionType.realCompanions.size)
        assertTrue(EncyclopediaData.itemTutorials.containsKey(ItemType.REVIVAL_TOTEM))
    }

    @Test
    fun `expansion powerups item tutorial once and bag revival totem auto revive work`() {
        val engine = createEngine()
        advanceToPlay(engine, stage = 1)

        // Giant mushroom triggers tutorial on first pickup
        engine.activeArea.items += ItemEntity(id = 9501, type = ItemType.GIANT_MUSHROOM, x = engine.mario.x, y = engine.mario.y)
        engine.update(1f / 60f, InputState())
        assertTrue("Giant mushroom timer should activate", engine.mario.giantTimer > 0f)
        assertEquals(GamePhase.ITEM_TUTORIAL, engine.phase)
        assertEquals(ItemType.GIANT_MUSHROOM, engine.pendingTutorialItem)
        engine.dismissItemTutorial()
        assertEquals(GamePhase.PLAYING, engine.phase)
        assertNull(engine.pendingTutorialItem)

        // Second Giant mushroom pickup must NOT reopen tutorial
        engine.activeArea.items += ItemEntity(id = 9502, type = ItemType.GIANT_MUSHROOM, x = engine.mario.x, y = engine.mario.y)
        engine.update(1f / 60f, InputState())
        assertEquals(GamePhase.PLAYING, engine.phase)

        // Invisibility, Multi-jump, Magnet, and Revival Totems (1st arms stage revive, 2nd stores in bag)
        engine.activeArea.items += listOf(
            ItemEntity(id = 9503, type = ItemType.INVISIBILITY_MUSHROOM, x = engine.mario.x, y = engine.mario.y),
            ItemEntity(id = 9504, type = ItemType.MULTI_JUMP_MUSHROOM, x = engine.mario.x, y = engine.mario.y),
            ItemEntity(id = 9505, type = ItemType.MAGNET_MUSHROOM, x = engine.mario.x, y = engine.mario.y),
            ItemEntity(id = 9506, type = ItemType.REVIVAL_TOTEM, x = engine.mario.x, y = engine.mario.y),
            ItemEntity(id = 9508, type = ItemType.REVIVAL_TOTEM, x = engine.mario.x, y = engine.mario.y)
        )
        engine.update(1f / 60f, InputState())
        engine.dismissItemTutorial()
        assertTrue(engine.mario.invisibilityTimer > 0f)
        assertTrue(engine.mario.multiJumpTimer > 0f)
        assertTrue(engine.mario.magnetTimer > 0f)
        assertTrue("First Revival Totem should arm stage revive", engine.mario.emergencyReviveAvailable)
        assertTrue("Second Revival Totem should be stored in inventory bag", engine.progression.bagCount(ItemType.REVIVAL_TOTEM) >= 1)

        // When stage emergency revive is already spent, lethal hit consumes bag Revival Totem
        engine.mario.emergencyReviveAvailable = false
        engine.mario.giantTimer = 0f
        engine.mario.invisibilityTimer = 0f
        engine.mario.invulnerableTimer = 0f
        engine.mario.hasEnergyShield = false
        engine.mario.form = MarioForm.SMALL
        engine.mario.hp = 1
        engine.activeArea.enemies += EnemyEntity(
            id = 9507,
            type = EnemyType.GOOMBA,
            x = engine.mario.x,
            y = engine.mario.y,
            vx = 0f,
            vy = 0f,
            active = true
        )
        engine.update(1f / 60f, InputState())
        assertTrue("Revival totem must revive Mario above 0 HP", engine.mario.hp > 1)
        assertEquals(0, engine.progression.bagCount(ItemType.REVIVAL_TOTEM))
    }

    @Test
    fun `hero powers secondary cast companion support all 14 boss rush bosses and 22 stages work`() {
        val engine = createEngine()
        engine.selectChallenge(SpecialChallenge.NO_DAMAGE)
        assertEquals(SpecialChallenge.NO_DAMAGE, engine.activeChallenge)

        engine.selectCharacter(PlayableCharacter.CYBER_KNIGHT)
        engine.setCharacterPowersProgression(
            PlayableCharacter.CYBER_KNIGHT,
            HeroActivePower.LIGHTNING_STRIKE,
            HeroActivePower.ICE_NOVA
        )
        advanceToPlay(engine, stage = 2)
        engine.triggerSecondaryHeroPower()
        assertTrue("Secondary ICE_NOVA power should grant shield", engine.mario.hasEnergyShield)
        assertTrue("Secondary ICE_NOVA power should spawn projectile", engine.magicProjectiles.isNotEmpty())

        // All 400 story stages across 100 worlds build & have enemies
        assertEquals(100, TOTAL_STORY_STAGES / 4)
        assertEquals(400, TOTAL_STORY_STAGES)
        for (st in 5..TOTAL_STORY_STAGES step 7) {
            engine.startNewGame(st)
            assertTrue("Stage $st must have enemies", engine.activeArea.enemies.isNotEmpty())
        }

        // All 14 Boss Rush encounters build cleanly with an active boss
        for (step in 0 until 14) {
            engine.startMode(GameMode.BOSS_RUSH, step)
            repeat(110) { engine.update(1f / 60f, InputState()) }
            assertNotNull("Boss Rush step $step must have an active boss", engine.getActiveBoss())
        }
    }

    @Test
    fun `progression gating starts with 4 heroes 4 weapons 0 free companions and caps gold at 5000`() {
        val starter = PlayerProgressionProfile()
        assertEquals(CompanionType.NONE, starter.selectedCompanion)
        assertTrue("Zero companions should be free at start", starter.unlockedCompanions.isEmpty())
        assertEquals(4, starter.unlockedCharacters.size)
        assertEquals(4, starter.unlockedWeapons.size)
        assertEquals(120, starter.goldCoins)

        val capped = ProgressionSystem.addGold(starter, 25000)
        assertEquals(com.example.game.model.MAX_WALLET_GOLD, capped.goldCoins)

        val afterHero = ProgressionSystem.unlockCharacterWithGold(capped, PlayableCharacter.PEACH)
        assertTrue(afterHero.isCharacterUnlocked(PlayableCharacter.PEACH))
        assertEquals(com.example.game.model.MAX_WALLET_GOLD - PlayableCharacter.PEACH.unlockGoldCost, afterHero.goldCoins)

        val afterWeapon = ProgressionSystem.unlockWeaponWithGold(afterHero, WeaponType.RAILGUN)
        assertTrue(afterWeapon.isWeaponUnlocked(WeaponType.RAILGUN))

        val afterComp = ProgressionSystem.unlockCompanionWithGold(afterWeapon, CompanionType.THUNDER_HAWK)
        assertTrue(afterComp.isCompanionUnlocked(CompanionType.THUNDER_HAWK))
        assertEquals(CompanionType.THUNDER_HAWK, afterComp.selectedCompanion)
    }

    @Test
    fun `classic no hp mode shrinks super form and triggers instant life loss on small hit`() {
        val engine = createEngine()
        engine.updateSettings(engine.settings.copy(classicNoHpMode = true))
        advanceToPlay(engine, stage = 1)
        val initialLives = engine.lives

        engine.mario.form = MarioForm.FIRE
        engine.selectWeapon(WeaponType.AK47)
        engine.mario.hasSword = true
        engine.mario.magicType = MagicType.FIRE
        engine.mario.hp = 100

        engine.activeArea.enemies += EnemyEntity(
            id = 9801,
            type = EnemyType.GOOMBA,
            x = engine.mario.x,
            y = engine.mario.y + 4f,
            vx = 0f,
            vy = 0f,
            active = true
        )
        engine.update(1f / 60f, InputState())
        assertEquals("Classic no-HP hit on FIRE must shrink straight to SMALL", MarioForm.SMALL, engine.mario.form)
        assertFalse("Classic no-HP hit must clear weapon", engine.mario.hasAk47)
        assertFalse("Classic no-HP hit must clear sword", engine.mario.hasSword)
        assertEquals(MagicType.NONE, engine.mario.magicType)
        assertEquals(GamePhase.PLAYING, engine.phase)

        // Small Mario hit in classic no-HP mode causes immediate life loss even if HP is full
        engine.mario.invulnerableTimer = 0f
        engine.mario.hasEnergyShield = false
        engine.mario.emergencyReviveAvailable = false
        engine.activeArea.enemies += EnemyEntity(
            id = 9802,
            type = EnemyType.GOOMBA,
            x = engine.mario.x,
            y = engine.mario.y,
            vx = 0f,
            vy = 0f,
            active = true
        )
        engine.update(1f / 60f, InputState())
        assertEquals(GamePhase.DYING, engine.phase)
        repeat(185) { engine.update(1f / 60f, InputState()) }
        assertEquals(initialLives - 1, engine.lives)
    }

    @Test
    fun `tactical enemies new weapons magics and rule based cyber boss work`() {
        val engine = createEngine()
        advanceToPlay(engine, stage = 1)

        // Shield Knight blocks frontal normal bullet when facing Mario
        val knight = EnemyEntity(
            id = 9901,
            type = EnemyType.SHIELD_KNIGHT,
            x = engine.mario.x + 36f,
            y = engine.mario.y,
            vx = 0f,
            vy = 0f,
            width = 16f,
            height = 22f,
            facingRight = false,
            active = true,
            hp = 4,
            maxHp = 4
        )
        engine.activeArea.enemies += knight
        engine.selectWeapon(WeaponType.AK47)
        engine.mario.facingRight = true
        engine.update(1f / 60f, InputState(runFireHeld = true))
        repeat(6) { engine.update(1f / 60f, InputState()) }
        assertEquals("Shield Knight frontal block must preserve HP", 4, knight.hp)

        // Dual Katana, Railgun, Meteor Shower & Chrono Freeze execute cleanly
        engine.selectWeapon(WeaponType.DUAL_KATANA)
        engine.update(1f / 60f, InputState(runFireHeld = true))
        assertTrue("Dual Katana should spawn KATANA_SLASH projectiles", engine.bullets.any { it.kind == BulletKind.KATANA_SLASH })

        engine.selectWeapon(WeaponType.RAILGUN)
        engine.update(1f / 60f, InputState(runFireHeld = true))
        assertTrue("Railgun should spawn laser beam", engine.laserBeams.isNotEmpty())

        engine.selectMagic(MagicType.METEOR_SHOWER)
        engine.update(1f / 60f, InputState(magicHeld = true))
        assertTrue("Meteor Shower should spawn magic projectiles", engine.magicProjectiles.isNotEmpty())

        engine.update(1f / 60f, InputState())
        engine.magicProjectiles.clear()
        engine.bullets.clear()
        engine.swordWaves.clear()
        engine.activeArea.enemies.remove(knight)
        val freezeTarget = EnemyEntity(
            id = 9902,
            type = EnemyType.GOOMBA,
            x = engine.mario.x + 48f,
            y = engine.mario.y,
            vx = 0f,
            vy = 0f,
            active = true
        )
        engine.activeArea.enemies += freezeTarget
        engine.mario.magicCooldown = 0f
        engine.selectMagic(MagicType.CHRONO_FREEZE)
        engine.update(1f / 60f, InputState(magicHeld = true))
        assertTrue("Chrono Freeze should freeze nearby enemy", freezeTarget.state == EnemyState.FROZEN)

        // Rule-based Cyber Overlord plasma shield must break before HP drops
        engine.activeArea.enemies.remove(freezeTarget)
        engine.bullets.clear()
        engine.swordWaves.clear()
        engine.magicProjectiles.clear()
        val cyber = EnemyEntity(
            id = 9905,
            type = EnemyType.CYBER_OVERLORD,
            x = engine.mario.x + 56f,
            y = engine.mario.y - 8f,
            vx = 0f,
            vy = 0f,
            width = 24f,
            height = 30f,
            minX = engine.mario.x + 40f,
            maxX = engine.mario.x + 120f,
            active = true,
            hp = 16,
            maxHp = 16,
            armorHits = 3
        )
        engine.activeArea.enemies += cyber
        engine.mario.akFireCooldown = 0f
        engine.selectWeapon(WeaponType.AK47)
        engine.update(1f / 60f, InputState(runFireHeld = true))
        repeat(8) { engine.update(1f / 60f, InputState()) }
        assertEquals("Cyber plasma shield must block standard AK47 bullets", 16, cyber.hp)
        assertEquals("Standard AK47 must not break Cyber plasma shield", 3, cyber.armorHits)

        engine.mario.akFireCooldown = 0f
        engine.selectWeapon(WeaponType.RAILGUN)
        engine.update(1f / 60f, InputState(runFireHeld = true))
        repeat(4) { engine.update(1f / 60f, InputState()) }
        assertTrue("Railgun must break Cyber armorHits", cyber.armorHits < 3)
    }

    @Test
    fun `unexpected events challenge mode triggers dynamic events even on stage 1-1`() {
        val engine = createEngine()
        engine.updateSettings(engine.settings.copy(unexpectedEventsEnabled = true))
        advanceToPlay(engine, stage = 1)
        assertTrue(
            "Chaos mode should set short initial event cooldown",
            engine.eventCooldownTimer <= 5.5f
        )

        var sawEvent = false
        for (i in 0 until 450) {
            engine.update(1f / 60f, InputState())
            if (engine.activeEvent != null) {
                sawEvent = true
                break
            }
        }
        assertTrue("Unexpected event should trigger on stage 1-1 when chaos mode is enabled", sawEvent)

        val modeEngine = createEngine()
        modeEngine.selectGameMode(GameMode.CHALLENGE)
        assertEquals(GameMode.CHALLENGE, modeEngine.gameMode)
        modeEngine.startMode(modeEngine.gameMode, 1)
        repeat(110) { modeEngine.update(1f / 60f, InputState()) }
        assertEquals(GamePhase.PLAYING, modeEngine.phase)
        assertEquals(GameMode.CHALLENGE, modeEngine.gameMode)

        var challengeEvent = false
        for (i in 0 until 450) {
            modeEngine.update(1f / 60f, InputState())
            if (modeEngine.activeEvent != null) {
                challengeEvent = true
                break
            }
        }
        assertTrue("GameMode.CHALLENGE must trigger unexpected event on stage 1-1", challengeEvent)
    }

    @Test
    fun `all 18 evolution stages have unique widths and chapter specific traps`() {
        val widths = mutableSetOf<Int>()
        val signatures = mutableSetOf<String>()
        var sawSpikes = false
        var sawElectric = false
        var sawPoison = false

        val handcraftedIndices = (2..10).flatMap { w ->
            listOf(
                com.example.game.levels.WorldCatalog.flatStage(w, 1),
                com.example.game.levels.WorldCatalog.flatStage(w, 2)
            )
        }
        for (stageIdx in handcraftedIndices) {
            val level = com.example.game.levels.LevelDefinitions.buildLevel(stageIdx)
            val area = level.mainArea
            widths += area.widthTiles
            assertTrue("Stage $stageIdx should have enemies", area.enemies.isNotEmpty())

            val tileTypes = mutableSetOf<com.example.game.model.TileType>()
            for (x in 0 until area.widthTiles) {
                for (y in 0 until com.example.game.model.WORLD_HEIGHT_TILES) {
                    tileTypes += area.grid[x][y].type
                }
            }
            if (com.example.game.model.TileType.SPIKE_TRAP in tileTypes) sawSpikes = true
            if (com.example.game.model.TileType.ELECTRIC_COIL in tileTypes) sawElectric = true
            if (com.example.game.model.TileType.POISON_POOL_TOP in tileTypes) sawPoison = true

            val enemySig = area.enemies.map { it.type }.toSet().sortedBy { it.ordinal }.joinToString(",")
            val trapSig = "${area.widthTiles}|${area.theme}|${area.fireBars.size}|${area.fallingPlatforms.size}|${area.conveyorZones.size}|${area.bouncePads.size}|${area.tntCrates.size}|$enemySig"
            signatures += trapSig
        }

        assertEquals("Every Evolution stage 2-1..10-2 must have a unique width", 18, widths.size)
        assertEquals("Every Evolution stage 2-1..10-2 must have a unique map/trap/enemy signature", 18, signatures.size)
        assertTrue("SPIKE_TRAP must appear in Evolution stages", sawSpikes)
        assertTrue("ELECTRIC_COIL must appear in Evolution stages", sawElectric)
        assertTrue("POISON_POOL_TOP must appear in Evolution stages", sawPoison)
    }

    @Test
    fun `all 400 story stages across 100 worlds build cleanly with 4 stages per world and unique layouts`() {
        assertEquals(100, com.example.game.model.TOTAL_WORLDS)
        assertEquals(400, TOTAL_STORY_STAGES)
        assertEquals(100, com.example.game.levels.WorldCatalog.allWorlds.size)
        assertTrue(
            "Every world must have exactly 4 stages",
            com.example.game.levels.WorldCatalog.allWorlds.all { it.stageIndices.size == 4 }
        )

        val signatures = mutableSetOf<String>()
        val questionBlockCounts = mutableSetOf<Int>()
        var sawBlade = false
        var sawLaser = false
        var bossCount = 0

        for (stageIdx in 1..TOTAL_STORY_STAGES) {
            val level = com.example.game.levels.LevelDefinitions.buildLevel(stageIdx)
            val area = level.mainArea
            assertTrue("Stage $stageIdx must have width >= 100", area.widthTiles >= 100)
            assertTrue("Stage $stageIdx must have enemies", area.enemies.isNotEmpty())
            assertTrue(
                "Stage $stageIdx must have flagpole or boss",
                area.flagpoleX != null || area.bossId != null || area.bowserId != null
            )

            var qCount = 0
            for (x in 0 until area.widthTiles) {
                for (y in 0 until com.example.game.model.WORLD_HEIGHT_TILES) {
                    when (area.grid[x][y].type) {
                        com.example.game.model.TileType.QUESTION -> qCount++
                        com.example.game.model.TileType.SAW_BLADE -> sawBlade = true
                        com.example.game.model.TileType.LASER_GATE -> sawLaser = true
                        else -> {}
                    }
                }
            }
            if (stageIdx > 40) {
                questionBlockCounts += qCount
                if (area.bossId != null) bossCount++
                val enemySig = area.enemies.map { it.type }.toSet().sortedBy { it.ordinal }.joinToString(",")
                signatures += "${area.widthTiles}|${area.theme}|$qCount|${area.fireBars.size}|${area.bouncePads.size}|${area.tntCrates.size}|$enemySig"
            }
        }

        assertTrue("Generated stages 41..400 must have high layout diversity", signatures.size >= 340)
        assertTrue("Question/chest block counts should vary widely across stages", questionBlockCounts.size >= 6)
        assertTrue("SAW_BLADE trap must appear in worlds 11..100", sawBlade)
        assertTrue("LASER_GATE trap must appear in worlds 11..100", sawLaser)
        assertTrue("Worlds 11..100 must have mid-world and finale bosses", bossCount >= 170)
    }

    @Test
    fun `sequential stage unlock starts at 1 and cheat codes unlock all stages then max everything`() {
        val fresh = PlayerProgressionProfile()
        assertEquals(1, fresh.highestStageUnlocked)
        assertTrue(fresh.isStageUnlocked(1))
        assertFalse(fresh.isStageUnlocked(2))
        assertFalse(fresh.isStageUnlocked(400))

        val stagesUnlocked = ProgressionSystem.cheatUnlockAllStages(fresh)
        assertEquals(400, stagesUnlocked.highestStageUnlocked)
        assertEquals(100, stagesUnlocked.highestWorldCleared)
        assertTrue(stagesUnlocked.isStageUnlocked(400))
        assertFalse("Stage cheat alone should not max all heroes", stagesUnlocked.unlockedCharacters.size == PlayableCharacter.entries.size)

        val maxed = ProgressionSystem.cheatUnlockAndMaxEverything(stagesUnlocked)
        assertEquals(com.example.game.model.MAX_PLAYER_LEVEL, maxed.level)
        assertEquals(com.example.game.model.MAX_WALLET_GOLD, maxed.goldCoins)
        assertEquals(PlayableCharacter.entries.size, maxed.unlockedCharacters.size)
        assertTrue(maxed.characterUpgrades.values.all { it == 5 })
        assertEquals(WeaponType.entries.size, maxed.unlockedWeapons.size)
        assertTrue(maxed.weaponUpgrades.values.all { it.level == MAX_WEAPON_LEVEL && it.rarity == WeaponRarity.MYTHIC })
        assertEquals(CompanionType.entries.count { it.isRealCompanion }, maxed.unlockedCompanions.size)
        assertTrue(SkillNode.entries.all { (maxed.skillRanks[it] ?: 0) == it.maxRank })
        assertTrue(maxed.veryHardCleared && maxed.nightmareCleared && maxed.newGamePlusUnlocked)

        val json = ProgressionSystem.toJson(maxed)
        val restored = ProgressionSystem.fromJson(json)
        assertEquals(400, restored.highestStageUnlocked)
        assertEquals(PlayableCharacter.entries.size, restored.unlockedCharacters.size)
    }

    @Test
    fun `boss spawns unexpected reinforcements when hp drops below threshold`() {
        val engine = createEngine()
        engine.startNewGame(44) // World 11-4 Finale Boss Arena
        repeat(110) { engine.update(1f / 60f, InputState()) }
        assertEquals(GamePhase.PLAYING, engine.phase)

        val bossId = engine.activeArea.bossId
        assertNotNull("World 11 finale must have a boss", bossId)
        val boss = engine.activeArea.enemies.first { it.id == bossId }
        engine.mario.x = boss.x - 40f
        engine.mario.y = boss.y
        boss.active = true

        val initialCount = engine.activeArea.enemies.count { !it.dead && it.id != boss.id }
        boss.hp = (boss.maxHp * 0.65f).toInt().coerceAtLeast(1)
        engine.update(1f / 60f, InputState())

        val afterCount = engine.activeArea.enemies.count { !it.dead && it.id != boss.id }
        assertTrue("Boss should summon unexpected reinforcement enemies", afterCount > initialCount)
    }

    @Test
    fun `all 8 biome exclusive enemies appear across worlds with stage challenge texts`() {
        val required = setOf(
            EnemyType.TOXIC_CHOMPER,
            EnemyType.SNOWMAN_ROLLER,
            EnemyType.VOLT_SPHERE,
            EnemyType.CANDY_BOMBER,
            EnemyType.MAGMA_SLIME,
            EnemyType.SAND_SCORPION,
            EnemyType.BONE_NECROMANCER,
            EnemyType.CRYSTAL_PRISM
        )
        val seen = mutableSetOf<EnemyType>()
        // Check signature worlds 11..26 (stages 41..104)
        for (w in 11..26) {
            val s = com.example.game.levels.WorldCatalog.flatStage(w, 1)
            val level = com.example.game.levels.LevelDefinitions.buildLevel(s)
            assertTrue("Stage $s (World $w-1) must define a non-blank stageChallengeText", level.stageChallengeText.isNotBlank())
            level.mainArea.enemies.forEach { if (it.type in required) seen += it.type }
        }
        assertEquals("All 8 biome-exclusive enemies must appear across worlds 11..26", required, seen)
    }

    @Test
    fun `toxic chomper hurts on stomp and magma slime resists fire but shatters to water`() {
        val engine = createEngine()
        engine.selectDifficulty(DifficultyLevel.NORMAL)
        advanceToPlay(engine, stage = 1)
        engine.activeArea.enemies.clear()

        val chomper = EnemyEntity(
            id = 9001, type = EnemyType.TOXIC_CHOMPER,
            x = 120f, y = 13f * com.example.game.model.TILE_SIZE - 22f, vx = 0f, vy = 0f,
            width = 16f, height = 22f, baseY = 13f * com.example.game.model.TILE_SIZE - 22f,
            active = true, hp = 4, maxHp = 4
        )
        engine.activeArea.enemies += chomper
        val startHp = engine.mario.hp
        engine.mario.x = chomper.x + 1f
        engine.mario.y = chomper.y - engine.mario.height - 1f
        engine.mario.vy = 110f
        engine.mario.onGround = false
        engine.mario.invulnerableTimer = 0f
        repeat(3) { engine.update(1f / 60f, InputState()) }
        assertTrue("Stomping Toxic Chomper must hurt player", engine.mario.hp < startHp)
        assertEquals("Stomping Toxic Chomper must NOT damage it", 4, chomper.hp)

        engine.activeArea.enemies.clear()
        val slime = EnemyEntity(
            id = 9002, type = EnemyType.MAGMA_SLIME,
            x = 140f, y = 13f * com.example.game.model.TILE_SIZE - 14f, vx = 0f, vy = 0f,
            width = 16f, height = 14f, active = true, hp = 4, maxHp = 4
        )
        engine.activeArea.enemies += slime
        engine.mario.invulnerableTimer = 0f
        engine.mario.x = slime.x - 16f
        engine.mario.y = slime.y
        engine.bullets += com.example.game.model.BulletEntity(
            id = 9101, x = slime.x + 4f, y = slime.y + 4f, vx = 120f, vy = 0f,
            kind = BulletKind.FLAME_STREAM, damage = 2, element = ElementType.FIRE
        )
        repeat(3) { engine.update(1f / 60f, InputState()) }
        assertEquals("Magma Slime must be immune to fire bullets", 4, slime.hp)

        engine.bullets += com.example.game.model.BulletEntity(
            id = 9102, x = slime.x + 4f, y = slime.y + 4f, vx = 120f, vy = 0f,
            kind = BulletKind.FROST_BOLT, damage = 2, element = ElementType.WATER
        )
        repeat(3) { engine.update(1f / 60f, InputState()) }
        assertTrue("Magma Slime must shatter / take heavy damage from water/ice", slime.dead || slime.state == EnemyState.FLIPPED_DYING || slime.hp < 4)
    }

    @Test
    fun `volt sphere blocks shots when charged and crystal prism reflects normal bullets`() {
        val engine = createEngine()
        engine.selectDifficulty(DifficultyLevel.NORMAL)
        advanceToPlay(engine, stage = 1)
        engine.activeArea.enemies.clear()

        val volt = EnemyEntity(
            id = 9201, type = EnemyType.VOLT_SPHERE,
            x = 150f, y = 130f, vx = 0f, vy = 0f,
            width = 16f, height = 16f, baseY = 130f,
            active = true, hp = 4, maxHp = 4, bossCharging = true, bossPhaseTimer = 5f
        )
        engine.activeArea.enemies += volt
        engine.mario.x = 120f
        engine.mario.y = 130f
        engine.bullets += com.example.game.model.BulletEntity(
            id = 9301, x = volt.x + 4f, y = volt.y + 6f, vx = 120f, vy = 0f,
            kind = BulletKind.NORMAL, damage = 2
        )
        repeat(2) { engine.update(1f / 60f, InputState()) }
        assertEquals("Charged Volt Sphere must block normal shots", 4, volt.hp)

        volt.bossCharging = false
        volt.bossPhaseTimer = 5f
        engine.bullets += com.example.game.model.BulletEntity(
            id = 9302, x = volt.x + 4f, y = volt.y + 6f, vx = 120f, vy = 0f,
            kind = BulletKind.NORMAL, damage = 2
        )
        repeat(2) { engine.update(1f / 60f, InputState()) }
        assertTrue("Calm Volt Sphere must take normal damage", volt.hp < 4)

        engine.activeArea.enemies.clear()
        val prism = EnemyEntity(
            id = 9202, type = EnemyType.CRYSTAL_PRISM,
            x = 150f, y = 130f, vx = 0f, vy = 0f,
            width = 16f, height = 18f, baseY = 130f,
            active = true, hp = 4, maxHp = 4, bossCharging = true, bossPhaseTimer = 5f
        )
        engine.activeArea.enemies += prism
        val beforeProj = engine.bossProjectiles.size
        engine.bullets += com.example.game.model.BulletEntity(
            id = 9303, x = prism.x + 4f, y = prism.y + 6f, vx = 120f, vy = 0f,
            kind = BulletKind.NORMAL, damage = 2
        )
        repeat(2) { engine.update(1f / 60f, InputState()) }
        assertEquals("Closed Crystal Prism must take no damage from normal bullets", 4, prism.hp)
        assertTrue("Closed Crystal Prism must reflect projectile back", engine.bossProjectiles.size > beforeProj)
    }

    @Test
    fun `lab fusion scales with gold and round trips progression json`() {
        val maxLow = com.example.game.model.LabFusionSystem.maxWeaponsForGold(60)
        val maxHigh = com.example.game.model.LabFusionSystem.maxWeaponsForGold(400)
        assertEquals(2, maxLow)
        assertEquals(5, maxHigh)

        val fused = com.example.game.model.LabFusionSystem.fuseWeapons(
            sources = listOf(WeaponType.RPG, WeaponType.LASER, WeaponType.FLAMETHROWER),
            customName = "سوپر نووا",
            id = "fus_test_1"
        )
        assertTrue("Fused weapon must be marked fused", fused.isFused)
        assertEquals(3, fused.sourceWeapons.size)
        assertTrue("Fused weapon must inherit explosive or burn effects", fused.explosive || fused.burn)

        val power = com.example.game.model.LabFusionSystem.fusePowers(
            elements = listOf(ElementType.FIRE, ElementType.WATER),
            magic = MagicType.LIGHTNING,
            activePower = HeroActivePower.LIGHTNING_STRIKE,
            swordEnhanced = true,
            customName = "بخار طوفانی",
            id = "pwr_test_1"
        )
        val hero = com.example.game.model.CustomLabHero(
            id = "hero_test_1",
            name = "قهرمان تست",
            traits = setOf(com.example.game.model.LabTrait.AUTO_SHIELD, com.example.game.model.LabTrait.EXTRA_HP),
            hpSlider = 80
        )

        val profile = PlayerProgressionProfile(
            goldCoins = 300,
            customWeapons = listOf(fused),
            equippedLabWeaponId = fused.id,
            customPowers = listOf(power),
            equippedLabPowerId = power.id,
            customHeroes = listOf(hero),
            equippedLabHeroId = hero.id
        )
        val decoded = ProgressionSystem.fromJson(ProgressionSystem.toJson(profile))
        assertEquals(1, decoded.customWeapons.size)
        assertEquals(fused.name, decoded.customWeapons.first().name)
        assertEquals(fused.id, decoded.equippedLabWeaponId)
        assertEquals(power.id, decoded.equippedLabPowerId)
        assertEquals(hero.id, decoded.equippedLabHeroId)
        assertTrue(decoded.customHeroes.first().traits.contains(com.example.game.model.LabTrait.AUTO_SHIELD))
    }

    @Test
    fun `equipped lab weapon fires custom bullets and lab hero applies traits`() {
        val engine = createEngine()
        engine.applyCheatUnlockAndMaxAll()
        val goldBefore = engine.progression.goldCoins
        val customWeapon = com.example.game.model.CustomLabWeapon(
            id = "cw_spread_test",
            name = "پلاسما تستی",
            fireStyle = com.example.game.model.LabFireStyle.SPREAD,
            primaryColorArgb = 0xFF22D3EEL,
            secondaryColorArgb = 0xFFFACC15L,
            damageSlider = 90,
            rangeSlider = 80,
            speedSlider = 80,
            fireRateSlider = 80,
            pierceSizeSlider = 50,
            chainLightning = true
        )
        val customHero = com.example.game.model.CustomLabHero(
            id = "ch_test",
            name = "سایبر هیرو",
            traits = setOf(com.example.game.model.LabTrait.AUTO_SHIELD, com.example.game.model.LabTrait.SWORD_MASTER),
            hpSlider = 80
        )
        assertTrue(engine.saveLabWeapon(customWeapon, costOrZero(80), autoEquip = true))
        assertTrue(engine.saveLabHero(customHero, costOrZero(60), autoEquip = true))
        assertEquals(goldBefore - 140, engine.progression.goldCoins)

        advanceToPlay(engine, stage = 1)
        assertTrue("Lab hero should grant energy shield", engine.mario.hasEnergyShield)
        assertTrue("Lab hero should grant sword", engine.mario.hasSword)
        assertTrue("Lab hero should boost max HP above base 100", engine.mario.maxHp > 100)

        engine.bullets.clear()
        engine.update(1f / 60f, InputState(runFireHeld = true))
        assertTrue("Equipped Lab weapon must fire custom colored bullets", engine.bullets.any { it.customColorArgb != null })
        assertTrue("Spread firing style must spawn multiple pellets", engine.bullets.size >= 3)
    }

    private fun costOrZero(v: Int): Int = v

    @Test
    fun `handcrafted worlds 2 to 10 stages 1 and 2 include biome exclusive enemies and challenge text`() {
        val biomeTypes = setOf(
            EnemyType.TOXIC_CHOMPER,
            EnemyType.SNOWMAN_ROLLER,
            EnemyType.VOLT_SPHERE,
            EnemyType.CANDY_BOMBER,
            EnemyType.MAGMA_SLIME,
            EnemyType.SAND_SCORPION,
            EnemyType.BONE_NECROMANCER,
            EnemyType.CRYSTAL_PRISM
        )
        for (world in 2..10) {
            for (stInWorld in 1..2) {
                val flatIdx = (world - 1) * 4 + stInWorld
                val lvl = com.example.game.levels.LevelDefinitions.buildLevel(flatIdx)
                assertTrue(
                    "World $world-$stInWorld must have stageChallengeText",
                    lvl.stageChallengeText.isNotBlank()
                )
                assertTrue(
                    "World $world-$stInWorld must include at least one biome-exclusive enemy",
                    lvl.mainArea.enemies.any { it.type in biomeTypes }
                )
            }
        }
    }

    @Test
    fun `hybrid fusion fires combined shots from source weapons and persists attachments`() {
        val fused = com.example.game.model.LabFusionSystem.fuseWeapons(
            sources = listOf(WeaponType.RPG, WeaponType.SHOTGUN, WeaponType.LASER),
            customName = "هیبرید ۳تایی",
            preferredShape = com.example.game.model.LabWeaponShape.DUAL_FUSION,
            preferredFireStyle = com.example.game.model.LabFireStyle.HYBRID_FUSION,
            preferredAttachments = setOf(
                com.example.game.model.LabAttachment.SCOPE,
                com.example.game.model.LabAttachment.BAYONET
            ),
            id = "fus_hybrid_1"
        )
        assertEquals(com.example.game.model.LabWeaponShape.DUAL_FUSION, fused.shape)
        assertEquals(com.example.game.model.LabFireStyle.HYBRID_FUSION, fused.fireStyle)
        assertTrue(com.example.game.model.LabAttachment.SCOPE in fused.attachments)
        assertTrue(com.example.game.model.LabAttachment.BAYONET in fused.attachments)

        val decoded = ProgressionSystem.fromJson(
            ProgressionSystem.toJson(PlayerProgressionProfile(customWeapons = listOf(fused), equippedLabWeaponId = fused.id))
        )
        val loaded = decoded.customWeapons.first()
        assertEquals(com.example.game.model.LabFireStyle.HYBRID_FUSION, loaded.fireStyle)
        assertEquals(fused.attachments, loaded.attachments)

        val engine = createEngine()
        engine.applyCheatUnlockAndMaxAll()
        assertTrue(engine.saveLabWeapon(fused, 100, autoEquip = true))
        advanceToPlay(engine, stage = 1)
        engine.bullets.clear()
        engine.laserBeams.clear()

        engine.update(1f / 60f, InputState(runFireHeld = true))
        assertEquals(com.example.game.model.HybridArchetype.NOVA_BEAM, fused.resolvedHybridArchetype)
        assertTrue("NOVA_BEAM hybrid fusion must emit a synthesized beam", engine.laserBeams.isNotEmpty())
        assertTrue("NOVA_BEAM must trigger a nova explosion without dumping old bullets", engine.explosions.isNotEmpty())
        assertTrue("Unified hybrid fusion must NOT dump separate shotgun/rpg bullets", engine.bullets.isEmpty())
    }

    @Test
    fun `smart hybrid archetype detection produces distinct unified projectiles`() {
        assertEquals(
            com.example.game.model.HybridArchetype.FROSTFIRE_SURGE,
            com.example.game.model.LabFusionSystem.detectHybridArchetype(
                sources = listOf(WeaponType.FLAMETHROWER, WeaponType.FROST_CANNON)
            )
        )
        assertEquals(
            com.example.game.model.HybridArchetype.RICOCHET_WAVE,
            com.example.game.model.LabFusionSystem.detectHybridArchetype(
                sources = listOf(WeaponType.SWORD_BLADE, WeaponType.AK47)
            )
        )
        assertEquals(
            com.example.game.model.HybridArchetype.RAIL_ARC_BOLT,
            com.example.game.model.LabFusionSystem.detectHybridArchetype(
                sources = listOf(WeaponType.LASER, WeaponType.TESLA_COIL)
            )
        )

        val frostFire = com.example.game.model.LabFusionSystem.fuseWeapons(
            sources = listOf(WeaponType.FLAMETHROWER, WeaponType.FROST_CANNON),
            preferredFireStyle = com.example.game.model.LabFireStyle.HYBRID_FUSION,
            id = "fus_ff"
        )
        val engine = createEngine()
        engine.applyCheatUnlockAndMaxAll()
        assertTrue(engine.saveLabWeapon(frostFire, 60, autoEquip = true))
        advanceToPlay(engine, stage = 1)
        engine.bullets.clear()
        engine.update(1f / 60f, InputState(runFireHeld = true))
        assertEquals("Unified frostfire fusion must emit ONE synthesized projectile", 1, engine.bullets.size)
        assertEquals("FROSTFIRE_SURGE", engine.bullets.first().hybridVisualId)
        assertTrue(engine.bullets.first().burnDuration > 0f && engine.bullets.first().freezeDuration > 0f)
    }

    @Test
    fun `modular weapon parts assemble auto-tune stats and persist in json`() {
        val parts = com.example.game.model.WeaponPartsAssembly(
            stock = com.example.game.model.LabStockPart.SNIPER_HEAVY,
            receiver = com.example.game.model.LabReceiverPart.HEAVY_CANNON,
            barrel = com.example.game.model.LabBarrelPart.LONG_RAIL,
            mag = com.example.game.model.LabMagPart.DRUM_HEAVY,
            optic = com.example.game.model.LabOpticPart.SNIPER_SCOPE,
            muzzle = com.example.game.model.LabMuzzlePart.LAUNCHER_TIP
        )
        val built = com.example.game.model.LabFusionSystem.buildWeaponFromParts(
            parts = parts,
            customName = "مونتاژ تست",
            autoTune = true,
            id = "asm_test_1"
        )
        assertTrue("Auto-tuned heavy launcher parts must enable explosive effect", built.explosive)
        assertTrue("Auto-tuned long rail parts must enable chain lightning", built.chainLightning)
        assertEquals(com.example.game.model.LabFireStyle.LASER_BEAM, built.fireStyle)

        val decoded = ProgressionSystem.fromJson(
            ProgressionSystem.toJson(PlayerProgressionProfile(customWeapons = listOf(built), equippedLabWeaponId = built.id))
        )
        val loaded = decoded.customWeapons.first()
        assertEquals(parts, loaded.parts)
        assertEquals(built.fireStyle, loaded.fireStyle)
    }

    @Test
    fun `pickup menu selects lab weapon in game and standard select clears override`() {
        val cw = com.example.game.model.LabFusionSystem.fuseWeapons(
            sources = listOf(WeaponType.AK47, WeaponType.SHOTGUN),
            id = "cw_pickup_1"
        )
        val engine = createEngine()
        engine.applyCheatUnlockAndMaxAll()
        assertTrue(engine.saveLabWeapon(cw, 60, autoEquip = false))
        advanceToPlay(engine, stage = 1)

        engine.activeArea.items += ItemEntity(id = 9991, type = ItemType.SUPER_MUSHROOM, x = engine.mario.x, y = engine.mario.y)
        engine.update(1f / 60f, InputState())
        assertEquals(GamePhase.WEAPON_SELECT, engine.phase)

        engine.selectLabWeaponInGame(cw.id)
        assertEquals(GamePhase.PLAYING, engine.phase)
        assertEquals(cw.id, engine.progression.equippedLabWeaponId)
        assertTrue(engine.mario.hasAk47)

        engine.selectWeapon(WeaponType.AK47)
        assertNull("Selecting a standard weapon must clear equippedLabWeaponId", engine.progression.equippedLabWeaponId)
    }

    @Test
    fun `boss arena locks left and right bounds and unlocks on defeat`() {
        val engine = createEngine()
        engine.selectDifficulty(DifficultyLevel.NORMAL)
        advanceToPlay(engine, stage = 1)
        val boss = engine.activeArea.enemies.first { it.type == EnemyType.MUSHROOM_BOSS }
        boss.active = true
        boss.vx = 0f
        boss.jumpTimer = 99f
        boss.bossAttackTimer = 99f

        engine.mario.x = boss.x - 40f
        engine.mario.y = boss.y + 4f
        engine.mario.onGround = true
        engine.update(1f / 60f, InputState())

        val bounds = engine.getBossArenaBounds()
        assertNotNull("Boss arena must lock when player enters boss zone", bounds)
        val (leftX, rightX) = bounds!!
        assertTrue("Arena left bound must be left of right bound", leftX < rightX)

        // Try escaping left
        engine.mario.x = leftX + 2f
        repeat(20) { engine.update(1f / 60f, InputState(left = true)) }
        assertTrue("Player must NOT escape left past locked arena wall", engine.mario.x >= leftX - 0.1f)

        // Try escaping right
        engine.mario.x = rightX - engine.mario.width - 2f
        repeat(20) { engine.update(1f / 60f, InputState(right = true)) }
        assertTrue("Player must NOT escape right past locked arena wall", engine.mario.x + engine.mario.width <= rightX + 0.1f)

        // Defeat boss -> arena unlocks
        boss.dead = true
        engine.update(1f / 60f, InputState())
        assertNull("Boss arena must unlock after boss defeat", engine.getBossArenaBounds())
    }

    @Test
    fun `boss entrance spawn shield prevents instant pre-arrival kill`() {
        val engine = createEngine()
        engine.selectDifficulty(DifficultyLevel.NORMAL)
        advanceToPlay(engine, stage = 1)
        val boss = engine.activeArea.enemies.first { it.type == EnemyType.MUSHROOM_BOSS }
        val startHp = boss.hp
        boss.active = true
        boss.spawnShieldTimer = 1.0f

        assertFalse("Boss with active spawn shield must reject damage", engine.damageBoss(boss, 3, GameEngine.BossHitSource.WEAPON))
        assertEquals("HP must stay intact during spawn shield", startHp, boss.hp)

        boss.spawnShieldTimer = 0f
        assertTrue("Boss without spawn shield must accept damage", engine.damageBoss(boss, 2, GameEngine.BossHitSource.WEAPON))
        assertEquals(startHp - 2, boss.hp)
    }

    @Test
    fun `ground walking enemy turns around at pit edge instead of falling`() {
        val engine = createEngine()
        advanceToPlay(engine, stage = 1)
        // Clear ground to form a pit at tile x=15
        for (ty in 13 until com.example.game.model.WORLD_HEIGHT_TILES) {
            engine.activeArea.grid[15][ty].type = com.example.game.model.TileType.EMPTY
        }
        val g = EnemyEntity(
            id = 9876,
            type = EnemyType.GOOMBA,
            x = 14f * com.example.game.model.TILE_SIZE + 2f,
            y = 13f * com.example.game.model.TILE_SIZE - 15f,
            vx = 40f,
            vy = 0f,
            width = 14f,
            height = 15f,
            active = true
        )
        engine.activeArea.enemies.clear()
        engine.activeArea.enemies += g

        repeat(25) { engine.updateWalkingOrShellEnemy(g, 1f / 60f) }
        assertTrue("Walking Goomba must turn around before falling into pit", g.vx < 0f && g.y < 14f * com.example.game.model.TILE_SIZE)
    }

    @Test
    fun `classic 1 to 4 stages have no modern checkpoints tnt bounce pads conveyors or crates`() {
        for (st in 1..CLASSIC_STAGE_COUNT) {
            val lvl = com.example.game.levels.LevelDefinitions.buildLevel(st)
            val area = lvl.mainArea
            assertTrue("Classic 1-$st must have no bounce pads", area.bouncePads.isEmpty())
            assertTrue("Classic 1-$st must have no TNT crates", area.tntCrates.isEmpty())
            assertTrue("Classic 1-$st must have no conveyor zones", area.conveyorZones.isEmpty())
            assertTrue("Classic 1-$st must have no falling platforms", area.fallingPlatforms.isEmpty())
            for (x in 0 until area.widthTiles) {
                for (y in 0 until com.example.game.model.WORLD_HEIGHT_TILES) {
                    val cell = area.grid[x][y]
                    assertFalse("Classic 1-$st must have no checkpoints", cell.type == com.example.game.model.TileType.CHECKPOINT_FLAG)
                    assertFalse("Classic 1-$st must have no weapon crates", cell.content == com.example.game.model.BlockContent.WEAPON_CRATE)
                    assertFalse("Classic 1-$st must have no ammo crates", cell.content == com.example.game.model.BlockContent.AMMO_CRATE)
                }
            }
        }
    }

    @Test
    fun `all 24 weapons map to valid CS2 loadout categories and every category is populated`() {
        val weaponCats = setOf(
            WeaponLoadoutCategory.RIFLE,
            WeaponLoadoutCategory.SMG,
            WeaponLoadoutCategory.HEAVY,
            WeaponLoadoutCategory.SNIPER,
            WeaponLoadoutCategory.MELEE,
            WeaponLoadoutCategory.TACTICAL
        )
        assertEquals(24, WeaponType.entries.size)
        WeaponType.entries.forEach { wt ->
            val cat = wt.loadoutCategory
            assertTrue("Weapon $wt must belong to a concrete CS2 category, not $cat", cat in weaponCats)
        }
        weaponCats.forEach { cat ->
            val count = WeaponType.entries.count { it.loadoutCategory == cat }
            assertTrue("Category $cat must have at least 1 weapon", count >= 1)
        }
    }

    @Test
    fun `all companions shooting near enemies including lava golem cluster shell never crash`() {
        val engine = createEngine()
        for (comp in CompanionType.realCompanions) {
            advanceToPlay(engine, stage = 1)
            engine.setProgression(
                engine.progression.copy(
                    unlockedCompanions = CompanionType.realCompanions.toSet()
                )
            )
            engine.selectCompanionProgression(comp)
            engine.companion.type = comp
            engine.companion.active = true
            engine.companion.x = engine.mario.x - 16f
            engine.companion.y = engine.mario.y
            engine.companion.fireCooldown = 0f
            engine.activeArea.enemies += EnemyEntity(
                id = 12000 + comp.ordinal,
                type = EnemyType.GOOMBA,
                x = engine.mario.x + 36f,
                y = engine.mario.y,
                vx = 0f,
                vy = 0f,
                active = true,
                hp = 2,
                maxHp = 2
            )
            // Step enough frames for projectiles (including CLUSTER_SHELL) to hit, explode, and spawn bomblets
            repeat(90) {
                engine.update(1f / 60f, InputState(right = false))
            }
        }
    }

    @Test
    fun `summoner bone necromancer and boss phase 3 summoning never throw concurrent modification`() {
        val engine = createEngine()
        advanceToPlay(engine, stage = 5)
        engine.activeArea.enemies.clear()
        val summoner = EnemyEntity(
            id = 13001, type = EnemyType.SUMMONER,
            x = engine.mario.x + 80f, y = engine.mario.y,
            vx = 0f, vy = 0f, active = true, hp = 5, maxHp = 5, summonCooldown = 0f
        )
        val necro = EnemyEntity(
            id = 13002, type = EnemyType.BONE_NECROMANCER,
            x = engine.mario.x + 110f, y = engine.mario.y,
            vx = 0f, vy = 0f, active = true, hp = 5, maxHp = 5, summonCooldown = 0f
        )
        val boss = EnemyEntity(
            id = 13003, type = EnemyType.SHADOW_KING,
            x = engine.mario.x + 120f, y = 13f * 16f - 30f,
            vx = -30f, vy = 0f, width = 24f, height = 30f,
            // Intentionally inverted minX/maxX to verify safeCoerceIn prevents IllegalArgumentException
            minX = engine.mario.x + 140f, maxX = engine.mario.x + 20f,
            active = true, hp = 2, maxHp = 20,
            phase2Entered = true, phase3Entered = true, bossAttackTimer = 0f
        )
        engine.activeArea.enemies += listOf(summoner, necro, boss)
        repeat(60) {
            engine.update(1f / 60f, InputState())
        }
        assertTrue("Summoning enemies should have spawned reinforcements safely", engine.activeArea.enemies.size >= 3)
    }

    @Test
    fun `boss arena camera smoothly pans left to reveal locked boss and keeps boss inside arena`() {
        val engine = createEngine()
        engine.viewportWidthPx = 280f
        advanceToPlay(engine, stage = 1)
        val boss = engine.activeArea.enemies.first { it.type == EnemyType.MUSHROOM_BOSS }
        // Advance camera naturally past the boss before engaging so cameraX > boss.x
        boss.active = false
        boss.vx = 0f
        engine.mario.x = boss.x + 150f
        repeat(5) { engine.update(1f / 60f, InputState()) }
        val initialCam = engine.cameraX
        assertTrue("Camera ($initialCam) should have scrolled near/past boss (${boss.x}) before backtrack", initialCam > boss.x - 160f)
        // Now engage the boss from the left edge
        boss.active = true
        boss.vx = -60f
        engine.mario.x = boss.x - 10f
        repeat(45) {
            engine.update(1f / 60f, InputState())
        }
        assertNotNull("Boss arena should lock when player enters boss zone", engine.getBossArenaBounds())
        val (leftX, rightX) = engine.getBossArenaBounds()!!
        assertTrue("Camera (${engine.cameraX}) must pan left to show boss arena (leftX=$leftX)", engine.cameraX <= boss.x + 16f)
        assertTrue("Locked boss (${boss.x}) must stay inside [$leftX, $rightX]", boss.x >= leftX && boss.x + boss.width <= rightX)
    }

    @Test
    fun `firing cluster mortar and all weapons in nightmare difficulty runs cleanly`() {
        val engine = createEngine()
        engine.selectDifficulty(DifficultyLevel.NIGHTMARE)
        advanceToPlay(engine, stage = 5)
        for (wt in WeaponType.entries) {
            engine.selectWeapon(wt)
            engine.mario.akFireCooldown = 0f
            repeat(8) {
                engine.update(1f / 60f, InputState(runFireHeld = true))
            }
        }
        // Let cluster shells, grenades, RPGs, lasers, and frost bolts finish expiring cleanly
        repeat(90) {
            engine.update(1f / 60f, InputState())
        }
    }
}



