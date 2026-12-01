package com.example

import com.example.game.audio.ChiptuneEngine
import com.example.game.engine.GameEngine
import com.example.game.model.AK47_MAG_SIZE
import com.example.game.model.EnemyState
import com.example.game.model.GamePhase
import com.example.game.model.InputState
import com.example.game.model.ItemEntity
import com.example.game.model.ItemType
import com.example.game.model.MarioForm
import com.example.game.model.PlayableCharacter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GameEngineUnitTest {

    private fun createEngine(): GameEngine {
        val audio = ChiptuneEngine().apply {
            musicEnabled = false
            sfxEnabled = false
        }
        return GameEngine(audio) {}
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
    fun `eating first mushroom unlocks AK47 and supports full auto burst`() {
        val engine = createEngine()
        advanceToPlay(engine)
        // Spawn a Super Mushroom right on Mario
        engine.activeArea.items += ItemEntity(
            id = 999,
            type = ItemType.SUPER_MUSHROOM,
            x = engine.mario.x,
            y = engine.mario.y
        )
        engine.update(1f / 60f, InputState())
        assertEquals(MarioForm.SUPER, engine.mario.form)
        assertTrue("First mushroom must equip AK-47", engine.mario.hasAk47)
        assertEquals(AK47_MAG_SIZE, engine.mario.akAmmo)

        // Hold fire for 0.35s (~21 frames) -> should fire multiple rounds & eject casings
        repeat(21) {
            engine.update(1f / 60f, InputState(runFireHeld = true))
        }
        assertTrue("AK-47 should fire burst rounds", engine.mario.akAmmo < AK47_MAG_SIZE - 1)
        assertTrue("Bullets should be active", engine.bullets.isNotEmpty())
        assertTrue("Brass shell casings should eject", engine.shellCasings.isNotEmpty())
    }

    @Test
    fun `double jump and air dash work in midair`() {
        val engine = createEngine()
        advanceToPlay(engine)
        // Jump off ground
        engine.update(1f / 60f, InputState(jumpHeld = true))
        repeat(10) { engine.update(1f / 60f, InputState(jumpHeld = false)) }
        // Trigger double jump in midair
        engine.update(1f / 60f, InputState(jumpHeld = true))
        assertTrue("Double jump should be marked used", engine.mario.doubleJumpUsed)
        assertTrue("Mario should ascend on double jump", engine.mario.vy < -150f)

        // Trigger dash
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
        val goomba = engine.activeArea.enemies.first()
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
    fun `all playable characters and stages initialize cleanly`() {
        val engine = createEngine()
        for (character in PlayableCharacter.entries) {
            engine.selectCharacter(character)
            assertEquals(character, engine.selectedCharacter)
        }
        for (stage in 1..4) {
            engine.selectStartStage(stage)
            engine.startNewGame(stage)
            assertEquals(stage, engine.stage)
            assertTrue(engine.activeArea.widthTiles > 100)
        }
    }

    @Test
    fun `single jump clears tall 4-tile green pipe cleanly`() {
        val engine = createEngine()
        advanceToPlay(engine)
        val startY = engine.mario.y
        var minY = startY
        repeat(40) {
            engine.update(1f / 60f, InputState(jumpHeld = true))
            if (engine.mario.y < minY) minY = engine.mario.y
        }
        val jumpHeight = startY - minY
        assertTrue("Single jump height ($jumpHeight px) must exceed 4-tile pipe (64px)", jumpHeight >= 66f)
    }

    @Test
    fun `eating consecutive mushrooms levels up AK47 from Lv1 to Lv4`() {
        val engine = createEngine()
        advanceToPlay(engine)

        // Mushroom 1 -> Lv.1 (30 mag)
        engine.activeArea.items += ItemEntity(id = 1001, type = ItemType.SUPER_MUSHROOM, x = engine.mario.x, y = engine.mario.y)
        engine.update(1f / 60f, InputState())
        assertEquals(1, engine.mario.akLevel)
        assertEquals(30, engine.mario.akAmmo)

        // Mushroom 2 -> Lv.2 Gold Tactical (38 mag)
        engine.activeArea.items += ItemEntity(id = 1002, type = ItemType.SUPER_MUSHROOM, x = engine.mario.x, y = engine.mario.y)
        engine.update(1f / 60f, InputState())
        assertEquals(2, engine.mario.akLevel)
        assertEquals(38, engine.mario.akAmmo)

        // Mushroom 3 -> Lv.3 Twin Plasma (45 mag, fires 2 bullets per shot)
        engine.activeArea.items += ItemEntity(id = 1003, type = ItemType.SUPER_MUSHROOM, x = engine.mario.x, y = engine.mario.y)
        engine.update(1f / 60f, InputState())
        assertEquals(3, engine.mario.akLevel)
        assertEquals(45, engine.mario.akAmmo)
        engine.update(1f / 60f, InputState(runFireHeld = true))
        assertEquals("Lv.3 twin barrel should spawn 2 bullets on shot", 2, engine.bullets.size)

        // Mushroom 4 -> Lv.4 Dragon MAX (60 mag, fires 3-way spread)
        engine.bullets.clear()
        engine.activeArea.items += ItemEntity(id = 1004, type = ItemType.SUPER_MUSHROOM, x = engine.mario.x, y = engine.mario.y)
        engine.update(1f / 60f, InputState())
        assertEquals(4, engine.mario.akLevel)
        assertEquals(60, engine.mario.akAmmo)
        repeat(6) { engine.update(1f / 60f, InputState(runFireHeld = true)) }
        assertTrue("Lv.4 dragon spread should spawn at least 3 bullets", engine.bullets.size >= 3)
    }
}
