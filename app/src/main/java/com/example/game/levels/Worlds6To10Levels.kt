package com.example.game.levels

import com.example.game.levels.LevelBuilderHelpers.aegisMage
import com.example.game.levels.LevelBuilderHelpers.armoredKoopa
import com.example.game.levels.LevelBuilderHelpers.buildSecretCellarSubArea
import com.example.game.levels.LevelBuilderHelpers.buildThemeScenery
import com.example.game.levels.LevelBuilderHelpers.buzzy
import com.example.game.levels.LevelBuilderHelpers.combatRobot
import com.example.game.levels.LevelBuilderHelpers.coreSentinel
import com.example.game.levels.LevelBuilderHelpers.emptyGrid
import com.example.game.levels.LevelBuilderHelpers.fastRunner
import com.example.game.levels.LevelBuilderHelpers.fillGround
import com.example.game.levels.LevelBuilderHelpers.giantBrute
import com.example.game.levels.LevelBuilderHelpers.hammerBro
import com.example.game.levels.LevelBuilderHelpers.invisibleStalker
import com.example.game.levels.LevelBuilderHelpers.koopa
import com.example.game.levels.LevelBuilderHelpers.mageAcolyte
import com.example.game.levels.LevelBuilderHelpers.mimicClone
import com.example.game.levels.LevelBuilderHelpers.miniDragon
import com.example.game.levels.LevelBuilderHelpers.mirrorPhantom
import com.example.game.levels.LevelBuilderHelpers.nextId
import com.example.game.levels.LevelBuilderHelpers.placeCheckpoint
import com.example.game.levels.LevelBuilderHelpers.placeCoinArc
import com.example.game.levels.LevelBuilderHelpers.placeElectricCoils
import com.example.game.levels.LevelBuilderHelpers.placeFlagpole
import com.example.game.levels.LevelBuilderHelpers.placeLavaPool
import com.example.game.levels.LevelBuilderHelpers.placePipe
import com.example.game.levels.LevelBuilderHelpers.placePoisonPool
import com.example.game.levels.LevelBuilderHelpers.placeQuicksandPool
import com.example.game.levels.LevelBuilderHelpers.placeRow
import com.example.game.levels.LevelBuilderHelpers.placeSpikes
import com.example.game.levels.LevelBuilderHelpers.placeStairDown
import com.example.game.levels.LevelBuilderHelpers.placeStairUp
import com.example.game.levels.LevelBuilderHelpers.placeWall
import com.example.game.levels.LevelBuilderHelpers.shadowAssassin
import com.example.game.levels.LevelBuilderHelpers.shieldKnight
import com.example.game.levels.LevelBuilderHelpers.spikeTank
import com.example.game.levels.LevelBuilderHelpers.stoneGolem
import com.example.game.levels.LevelBuilderHelpers.summoner
import com.example.game.levels.LevelBuilderHelpers.worldBoss
import com.example.game.model.*

/**
 * Handcrafted stages for Worlds 6 to 10 (flat indices 13..22).
 * Each chapter has its own distinct enemy family, trap language, verticality, and pacing.
 */
internal object Worlds6To10Levels {

    // =========================================================================
    // WORLD 6 — SKY ISLANDS (Cloud Routes, Bounce Launches, Crumbling Cloud Bridges)
    // Shared enemies: PARATROOPA, MINI_DRAGON, FAST_RUNNER, MAGE_ACOLYTE
    // =========================================================================

    fun buildWorld6_1Sky(): LevelDefinition {
        val w = 208
        val grid = emptyGrid(w)
        // High & low split floating cloud islands — NO continuous ground!
        fillGround(grid, 0, 18, 12, TileType.CLOUD_PLATFORM)
        placeRow(grid, 24, 34, 10, TileType.CLOUD_PLATFORM)
        placeRow(grid, 30, 42, 6, TileType.CLOUD_PLATFORM) // Upper sky path
        placeRow(grid, 40, 52, 12, TileType.CLOUD_PLATFORM) // Lower sky path
        placeRow(grid, 48, 60, 8, TileType.CLOUD_PLATFORM)
        placeRow(grid, 58, 72, 11, TileType.CLOUD_PLATFORM)
        placeRow(grid, 66, 80, 5, TileType.CLOUD_PLATFORM) // Bonus cloud highway
        placeRow(grid, 78, 92, 10, TileType.CLOUD_PLATFORM)
        fillGround(grid, 98, 118, 12, TileType.CLOUD_PLATFORM) // Sanctuary island
        placeRow(grid, 124, 134, 9, TileType.CLOUD_PLATFORM)
        placeRow(grid, 139, 152, 7, TileType.CLOUD_PLATFORM)
        placeRow(grid, 142, 156, 12, TileType.CLOUD_PLATFORM)
        placeRow(grid, 162, 174, 10, TileType.CLOUD_PLATFORM)
        fillGround(grid, 180, w - 1, 13, TileType.CLOUD_PLATFORM)

        // Cloud secret treasury pipe
        placePipe(grid, 72, 2, 5, WarpTarget(toSubArea = true, destX = 2.5f * TILE_SIZE, destY = 10f * TILE_SIZE))

        grid[11][8] = TileCell(TileType.QUESTION, BlockContent.FLYING_LEAF, 1)
        grid[36][2] = TileCell(TileType.QUESTION, BlockContent.MULTI_JUMP_MUSHROOM, 1)
        grid[54][4] = TileCell(TileType.QUESTION, BlockContent.WEAPON_CRATE, 1)
        grid[108][8] = TileCell(TileType.QUESTION, BlockContent.LIGHT_FLOWER, 1)
        grid[146][3] = TileCell(TileType.QUESTION, BlockContent.STAR, 1)

        placeCheckpoint(grid, 104, 12)
        placeFlagpole(grid, 192, 13)

        val enemies = mutableListOf(
            koopa(28f, EnemyType.PARATROOPA, 7), fastRunner(34f, 5),
            mageAcolyte(45f, 10), miniDragon(54f, 4.5f),
            koopa(68f, EnemyType.PARATROOPA, 9), mageAcolyte(75f, 3),
            fastRunner(84f, 8), miniDragon(96f, 6f),
            mageAcolyte(112f, 10), koopa(128f, EnemyType.PARATROOPA, 6),
            miniDragon(145f, 4.5f), fastRunner(150f, 10),
            koopa(166f, EnemyType.PARATROOPA, 7)
        )

        val bouncePads = mutableListOf(
            BouncePad(17f * TILE_SIZE, 12f * TILE_SIZE - 12f),
            BouncePad(43f * TILE_SIZE, 12f * TILE_SIZE - 12f),
            BouncePad(61f * TILE_SIZE, 11f * TILE_SIZE - 12f),
            BouncePad(117f * TILE_SIZE, 12f * TILE_SIZE - 12f),
            BouncePad(154f * TILE_SIZE, 12f * TILE_SIZE - 12f)
        )
        val fallingPlatforms = mutableListOf(
            FallingPlatform(20f * TILE_SIZE, 11.5f * TILE_SIZE, width = 32f),
            FallingPlatform(36f * TILE_SIZE, 11f * TILE_SIZE, width = 32f),
            FallingPlatform(54f * TILE_SIZE, 11.5f * TILE_SIZE, width = 32f),
            FallingPlatform(74f * TILE_SIZE, 10.5f * TILE_SIZE, width = 32f),
            FallingPlatform(94f * TILE_SIZE, 11.5f * TILE_SIZE, width = 32f),
            FallingPlatform(120f * TILE_SIZE, 10.5f * TILE_SIZE, width = 32f),
            FallingPlatform(135f * TILE_SIZE, 8f * TILE_SIZE, width = 32f),
            FallingPlatform(158f * TILE_SIZE, 11f * TILE_SIZE, width = 32f),
            FallingPlatform(176f * TILE_SIZE, 12f * TILE_SIZE, width = 32f)
        )
        val conveyorZones = mutableListOf(
            ConveyorZone(48f * TILE_SIZE, 8f * TILE_SIZE, 12f * TILE_SIZE, 54f),
            ConveyorZone(139f * TILE_SIZE, 7f * TILE_SIZE, 13f * TILE_SIZE, -48f)
        )
        val items = mutableListOf<ItemEntity>()
        placeCoinArc(items, 19, 5, 8.5f, 2.2f)
        placeCoinArc(items, 62, 6, 4f, 1.5f)
        placeCoinArc(items, 122, 6, 7f, 2f)
        placeCoinArc(items, 158, 6, 8f, 2f)

        return LevelDefinition(
            world = 6, stage = 1, flatStageIndex = 13,
            name = "WORLD 6-1", persianTitle = "مرحله ۶-۱: جزایر معلق و بزرگراه ابرها",
            timeLimit = 440,
            mainArea = LevelArea(
                widthTiles = w, theme = LevelTheme.SKY_ISLANDS, weather = WeatherType.THUNDERSTORM,
                grid = grid, enemies = enemies, items = items,
                platforms = mutableListOf(
                    MovingPlatform(74f * TILE_SIZE, 7.5f * TILE_SIZE, 40f, 8f, startX = 72f * TILE_SIZE, startY = 7.5f * TILE_SIZE, endX = 84f * TILE_SIZE, endY = 5.5f * TILE_SIZE, speed = 44f)
                ),
                fireBars = mutableListOf(),
                bouncePads = bouncePads, fallingPlatforms = fallingPlatforms, conveyorZones = conveyorZones,
                scenery = buildThemeScenery(LevelTheme.SKY_ISLANDS, w, castleTileX = 198),
                spawnX = 40f, spawnY = 160f,
                flagpoleX = 192f * TILE_SIZE, castleDoorX = 200f * TILE_SIZE
            ),
            subArea = buildSecretCellarSubArea(LevelTheme.SKY_ISLANDS, 73f * TILE_SIZE, 48f, BlockContent.FLYING_LEAF, hasTrap = false)
        )
    }

    fun buildWorld6_2SkyBoss(): LevelDefinition {
        val w = 156
        val grid = emptyGrid(w)
        // Ascending storm spire of rising sky steps straight into Storm Dragon summit
        fillGround(grid, 0, 16, 13, TileType.CLOUD_PLATFORM)
        placeRow(grid, 22, 30, 11, TileType.CLOUD_PLATFORM)
        placeRow(grid, 35, 43, 9, TileType.CLOUD_PLATFORM)
        placeRow(grid, 48, 56, 7, TileType.CLOUD_PLATFORM)
        placeRow(grid, 62, 70, 9, TileType.CLOUD_PLATFORM)
        placeRow(grid, 76, 84, 11, TileType.CLOUD_PLATFORM)
        fillGround(grid, 90, w - 1, 13, TileType.CLOUD_PLATFORM)

        // Aerial arena cloud decks
        placeRow(grid, 102, 110, 9, TileType.CLOUD_PLATFORM)
        placeRow(grid, 122, 130, 9, TileType.CLOUD_PLATFORM)

        grid[10][9] = TileCell(TileType.QUESTION, BlockContent.MULTI_JUMP_MUSHROOM, 1)
        grid[52][3] = TileCell(TileType.QUESTION, BlockContent.WEAPON_CRATE, 1)
        grid[80][7] = TileCell(TileType.QUESTION, BlockContent.HEALTH_HEART, 1)

        placeCheckpoint(grid, 92, 13)
        placeFlagpole(grid, 144, 13)

        val bossId = nextId()
        val boss = worldBoss(bossId, EnemyType.STORM_DRAGON, 118f, 96f, 136f, hp = 24, title = "باس فصل ۶: اژدهای طوفان آسمان")
        val enemies = mutableListOf(
            koopa(26f, EnemyType.PARATROOPA, 7),
            mageAcolyte(39f, 7), miniDragon(52f, 3.5f),
            fastRunner(66f, 7), koopa(80f, EnemyType.PARATROOPA, 7),
            boss
        )
        val platforms = mutableListOf(
            MovingPlatform(108f * TILE_SIZE, 6.5f * TILE_SIZE, 40f, 8f, startX = 100f * TILE_SIZE, startY = 6.5f * TILE_SIZE, endX = 128f * TILE_SIZE, endY = 6.5f * TILE_SIZE, speed = 48f)
        )
        val bouncePads = mutableListOf(
            BouncePad(15f * TILE_SIZE, 13f * TILE_SIZE - 12f),
            BouncePad(29f * TILE_SIZE, 11f * TILE_SIZE - 12f),
            BouncePad(42f * TILE_SIZE, 9f * TILE_SIZE - 12f),
            BouncePad(97f * TILE_SIZE, 13f * TILE_SIZE - 12f),
            BouncePad(133f * TILE_SIZE, 13f * TILE_SIZE - 12f)
        )
        val fallingPlatforms = mutableListOf(
            FallingPlatform(58f * TILE_SIZE, 8f * TILE_SIZE, width = 32f),
            FallingPlatform(72f * TILE_SIZE, 10f * TILE_SIZE, width = 32f),
            FallingPlatform(86f * TILE_SIZE, 12f * TILE_SIZE, width = 32f)
        )
        val items = mutableListOf<ItemEntity>()
        placeCoinArc(items, 20, 6, 8f, 2f)
        placeCoinArc(items, 46, 6, 5f, 1.5f)

        return LevelDefinition(
            world = 6, stage = 2, flatStageIndex = 14,
            name = "WORLD 6-2", persianTitle = "مرحله ۶-۲: صعود به قله اژدهای طوفان",
            timeLimit = 380,
            mainArea = LevelArea(
                widthTiles = w, theme = LevelTheme.SKY_ISLANDS, weather = WeatherType.THUNDERSTORM,
                grid = grid, enemies = enemies, items = items,
                platforms = platforms, fireBars = mutableListOf(),
                bouncePads = bouncePads, fallingPlatforms = fallingPlatforms,
                scenery = buildThemeScenery(LevelTheme.SKY_ISLANDS, w, castleTileX = 149),
                spawnX = 40f, spawnY = 180f,
                flagpoleX = 144f * TILE_SIZE, castleDoorX = 151f * TILE_SIZE,
                bossId = bossId, bossArenaStopX = 138f * TILE_SIZE
            )
        )
    }

    // =========================================================================
    // WORLD 7 — DARK CAVES & STORM LAND (Cavern Tunnels, Spikes, Electric Coils)
    // Shared enemies: INVISIBLE_STALKER, COMBAT_ROBOT, BUZZY_BEETLE, HAMMER_BRO, AEGIS_MAGE
    // =========================================================================

    fun buildWorld7_1DarkCaves(): LevelDefinition {
        val w = 192
        val grid = emptyGrid(w)
        fillGround(grid, 0, w - 1, 13, TileType.DARK_BRICK)
        // Full subterranean cavern ceiling
        placeRow(grid, 0, w - 1, 0, TileType.DARK_BRICK)
        placeRow(grid, 0, w - 1, 1, TileType.DARK_BRICK)

        // Cavern stalactite columns & split upper/lower tunnels
        placeWall(grid, 28, 2, 7, TileType.DARK_BRICK)
        placeWall(grid, 56, 2, 6, TileType.DARK_BRICK)
        placeRow(grid, 38, 52, 8, TileType.DARK_BRICK) // Lower tunnel roof / upper path
        placeRow(grid, 72, 88, 7, TileType.DARK_BRICK)
        placeWall(grid, 106, 2, 8, TileType.DARK_BRICK)

        // Deadly cavern floor spike trenches & ambush fire bar
        placeSpikes(grid, 22, 25, 12)
        placeSpikes(grid, 44, 48, 12)
        placeSpikes(grid, 64, 68, 12)
        placeSpikes(grid, 90, 94, 12)
        placeElectricCoils(grid, listOf(78, 84, 118), 12)

        // Hidden cavern treasury pipe
        placePipe(grid, 80, 3, 7, WarpTarget(toSubArea = true, destX = 2.5f * TILE_SIZE, destY = 10f * TILE_SIZE))

        // Cave Hydra chamber framing
        for (y in 2..9) grid[126][y] = TileCell(TileType.DARK_BRICK)
        for (y in 2..9) grid[166][y] = TileCell(TileType.DARK_BRICK)
        placeRow(grid, 136, 144, 9, TileType.DARK_BRICK)
        placeRow(grid, 150, 158, 9, TileType.DARK_BRICK)

        grid[14][9] = TileCell(TileType.QUESTION, BlockContent.LIGHT_FLOWER, 1)
        grid[45][4] = TileCell(TileType.QUESTION, BlockContent.WEAPON_CRATE, 1)
        grid[99][9] = TileCell(TileType.QUESTION, BlockContent.HEALTH_HEART, 1)
        grid[140][5] = TileCell(TileType.QUESTION, BlockContent.AMMO_CRATE, 1)

        placeCheckpoint(grid, 98, 13)
        placeFlagpole(grid, 176, 13)

        val bossId = nextId()
        val boss = worldBoss(bossId, EnemyType.CAVE_HYDRA, 146f, 129f, 163f, hp = 26, title = "باس ۷-۱: هیدرای غار تاریک")
        val enemies = mutableListOf(
            buzzy(18f), invisibleStalker(34f),
            hammerBro(44f, 6), invisibleStalker(50f, 11),
            buzzy(60f), aegisMage(76f, 5),
            combatRobot(112f), invisibleStalker(121f),
            boss
        )
        val fireBars = mutableListOf(
            FireBar(34f * TILE_SIZE + 8f, 9f * TILE_SIZE + 8f, count = 5, angularSpeed = 2.0f),
            FireBar(114f * TILE_SIZE + 8f, 9f * TILE_SIZE + 8f, count = 5, angularSpeed = -2.1f)
        )
        val items = mutableListOf<ItemEntity>()
        placeCoinArc(items, 21, 5, 9.5f, 1.8f)
        placeCoinArc(items, 63, 6, 9.5f, 1.8f)

        return LevelDefinition(
            world = 7, stage = 1, flatStageIndex = 15,
            name = "WORLD 7-1", persianTitle = "مرحله ۷-۱: دالان‌های تاریک و لانه هیدرا",
            timeLimit = 440,
            mainArea = LevelArea(
                widthTiles = w, theme = LevelTheme.DARK_CAVES, weather = WeatherType.CLEAR,
                grid = grid, enemies = enemies, items = items,
                platforms = mutableListOf(), fireBars = fireBars,
                bouncePads = mutableListOf(BouncePad(36f * TILE_SIZE, 13f * TILE_SIZE - 12f), BouncePad(70f * TILE_SIZE, 13f * TILE_SIZE - 12f)),
                scenery = buildThemeScenery(LevelTheme.DARK_CAVES, w, castleTileX = 182),
                spawnX = 40f, spawnY = 180f,
                flagpoleX = 176f * TILE_SIZE, castleDoorX = 184f * TILE_SIZE,
                bossId = bossId, bossArenaStopX = 164f * TILE_SIZE
            ),
            subArea = buildSecretCellarSubArea(LevelTheme.DARK_CAVES, 81f * TILE_SIZE, 64f, BlockContent.INVISIBILITY_MUSHROOM, hasTrap = true)
        )
    }

    fun buildWorld7_2StormLand(): LevelDefinition {
        val w = 172
        val grid = emptyGrid(w)
        // Exposed thunder ridge dominated by animated ELECTRIC_COIL pylons & conveyor bridges
        fillGround(grid, 0, 24, 13, TileType.HARD_BLOCK)
        fillGround(grid, 30, 52, 11, TileType.HARD_BLOCK)
        fillGround(grid, 58, 78, 13, TileType.HARD_BLOCK)
        fillGround(grid, 84, 106, 11, TileType.HARD_BLOCK)
        fillGround(grid, 110, w - 1, 13, TileType.HARD_BLOCK)

        // Signature electric coil grids
        placeElectricCoils(grid, listOf(16, 20, 36, 42, 48), 10)
        placeElectricCoils(grid, listOf(64, 68, 72), 12)
        placeElectricCoils(grid, listOf(90, 96, 102), 10)
        placeSpikes(grid, 128, 131, 12)

        // Storm ridge elevated balconies
        placeRow(grid, 34, 48, 7, TileType.CASTLE_BRICK)
        placeRow(grid, 88, 102, 7, TileType.CASTLE_BRICK)
        placeRow(grid, 120, 126, 9, TileType.CASTLE_BRICK)
        placeRow(grid, 138, 144, 9, TileType.CASTLE_BRICK)

        grid[11][9] = TileCell(TileType.QUESTION, BlockContent.ELECTRIC_FLOWER, 1)
        grid[41][3] = TileCell(TileType.QUESTION, BlockContent.WEAPON_CRATE, 1)
        grid[74][8] = TileCell(TileType.QUESTION, BlockContent.HEALTH_HEART, 1)
        grid[95][3] = TileCell(TileType.QUESTION, BlockContent.AMMO_CRATE, 1)

        placeCheckpoint(grid, 86, 11)
        placeFlagpole(grid, 158, 13)

        val bossId = nextId()
        val boss = worldBoss(bossId, EnemyType.STORM_TITAN, 132f, 114f, 148f, hp = 28, title = "باس فصل ۷: تایتان رعدوبرق")
        val enemies = mutableListOf(
            combatRobot(21f), hammerBro(38f, 5),
            aegisMage(46f, 5), invisibleStalker(66f),
            combatRobot(75f), buzzy(92f, 10),
            hammerBro(99f, 5), boss
        )
        val conveyorZones = mutableListOf(
            ConveyorZone(30f * TILE_SIZE, 11f * TILE_SIZE, 10f * TILE_SIZE, 54f),
            ConveyorZone(58f * TILE_SIZE, 13f * TILE_SIZE, 14f * TILE_SIZE, -54f),
            ConveyorZone(84f * TILE_SIZE, 11f * TILE_SIZE, 12f * TILE_SIZE, 60f)
        )
        val fallingPlatforms = mutableListOf(
            FallingPlatform(26f * TILE_SIZE, 12f * TILE_SIZE, width = 32f),
            FallingPlatform(54f * TILE_SIZE, 12f * TILE_SIZE, width = 32f),
            FallingPlatform(80f * TILE_SIZE, 12f * TILE_SIZE, width = 32f),
            FallingPlatform(107f * TILE_SIZE, 12f * TILE_SIZE, width = 32f)
        )
        val items = mutableListOf<ItemEntity>()
        placeCoinArc(items, 25, 5, 9.5f, 1.8f)
        placeCoinArc(items, 53, 5, 9f, 1.8f)
        placeCoinArc(items, 79, 5, 9.5f, 1.8f)

        return LevelDefinition(
            world = 7, stage = 2, flatStageIndex = 16,
            name = "WORLD 7-2", persianTitle = "مرحله ۷-۲: قله صاعقه‌ها و برج‌های برق",
            timeLimit = 400,
            mainArea = LevelArea(
                widthTiles = w, theme = LevelTheme.STORM_LAND, weather = WeatherType.THUNDERSTORM,
                grid = grid, enemies = enemies, items = items,
                platforms = mutableListOf(), fireBars = mutableListOf(),
                fallingPlatforms = fallingPlatforms, conveyorZones = conveyorZones,
                bouncePads = mutableListOf(BouncePad(116f * TILE_SIZE, 13f * TILE_SIZE - 12f)),
                scenery = buildThemeScenery(LevelTheme.STORM_LAND, w, castleTileX = 164),
                spawnX = 40f, spawnY = 180f,
                flagpoleX = 158f * TILE_SIZE, castleDoorX = 166f * TILE_SIZE,
                bossId = bossId, bossArenaStopX = 150f * TILE_SIZE
            )
        )
    }

    // =========================================================================
    // WORLD 8 — ABANDONED CITY & SHADOW WORLD (Skyscrapers, Assembly Belts, Void Pools)
    // Shared enemies: COMBAT_ROBOT, CORE_SENTINEL, SHADOW_ASSASSIN, MIRROR_PHANTOM, MIMIC_CLONE
    // =========================================================================

    fun buildWorld8_1AbandonedCity(): LevelDefinition {
        val w = 204
        val grid = emptyGrid(w)
        // Broken skyscraper rooftops with street canyons & subway vaults
        fillGround(grid, 0, 22, 11, TileType.CASTLE_BRICK)
        fillGround(grid, 27, 46, 9, TileType.CASTLE_BRICK)
        fillGround(grid, 51, 70, 12, TileType.CASTLE_BRICK)
        fillGround(grid, 76, 98, 8, TileType.CASTLE_BRICK)
        fillGround(grid, 102, 122, 12, TileType.CASTLE_BRICK)
        fillGround(grid, 127, 138, 10, TileType.CASTLE_BRICK)
        fillGround(grid, 142, w - 1, 13, TileType.CASTLE_BRICK)

        // Rooftop electric antennas & TNT demolition barricades
        placeElectricCoils(grid, listOf(34, 42, 82, 92, 114), 8)
        placeElectricCoils(grid, listOf(60, 66, 110), 11)
        placeRow(grid, 56, 68, 7, TileType.HARD_BLOCK) // Elevated skyway
        placeRow(grid, 152, 160, 9, TileType.HARD_BLOCK)
        placeRow(grid, 168, 176, 9, TileType.HARD_BLOCK)

        // Secret subway entrance pipe
        placePipe(grid, 62, 3, 12, WarpTarget(toSubArea = true, destX = 2.5f * TILE_SIZE, destY = 10f * TILE_SIZE))

        grid[12][7] = TileCell(TileType.QUESTION, BlockContent.POWER_UP, 1)
        grid[38][5] = TileCell(TileType.QUESTION, BlockContent.WEAPON_CRATE, 1)
        grid[87][4] = TileCell(TileType.QUESTION, BlockContent.SHIELD, 1)
        grid[118][8] = TileCell(TileType.QUESTION, BlockContent.HEALTH_HEART, 1)
        grid[156][5] = TileCell(TileType.QUESTION, BlockContent.AMMO_CRATE, 1)

        placeCheckpoint(grid, 104, 12)
        placeFlagpole(grid, 190, 13)

        val bossId = nextId()
        val boss = worldBoss(bossId, EnemyType.CYBER_OVERLORD, 164f, 146f, 180f, hp = 30, title = "باس ۸-۱: فرمانروای سایبری شهر")
        val enemies = mutableListOf(
            combatRobot(18f, 9), coreSentinel(36f, 7),
            shadowAssassin(57f, 10), combatRobot(64f, 5),
            mirrorPhantom(84f, 6), coreSentinel(94f, 6),
            mimicClone(112f, 10), combatRobot(132f, 8),
            boss
        )
        val conveyorZones = mutableListOf(
            ConveyorZone(27f * TILE_SIZE, 9f * TILE_SIZE, 19f * TILE_SIZE, 62f),
            ConveyorZone(56f * TILE_SIZE, 7f * TILE_SIZE, 12f * TILE_SIZE, -58f),
            ConveyorZone(76f * TILE_SIZE, 8f * TILE_SIZE, 22f * TILE_SIZE, 66f),
            ConveyorZone(102f * TILE_SIZE, 12f * TILE_SIZE, 20f * TILE_SIZE, -52f)
        )
        val tnt = mutableListOf(
            TntCrate(nextId(), 32f * TILE_SIZE, 8f * TILE_SIZE),
            TntCrate(nextId(), 59f * TILE_SIZE, 11f * TILE_SIZE),
            TntCrate(nextId(), 90f * TILE_SIZE, 7f * TILE_SIZE),
            TntCrate(nextId(), 134f * TILE_SIZE, 9f * TILE_SIZE)
        )
        val fallingPlatforms = mutableListOf(
            FallingPlatform(24f * TILE_SIZE, 10f * TILE_SIZE, width = 32f),
            FallingPlatform(48f * TILE_SIZE, 10.5f * TILE_SIZE, width = 32f),
            FallingPlatform(72f * TILE_SIZE, 10f * TILE_SIZE, width = 32f),
            FallingPlatform(124f * TILE_SIZE, 11f * TILE_SIZE, width = 32f)
        )
        val items = mutableListOf<ItemEntity>()
        placeCoinArc(items, 22, 5, 7.5f, 1.5f)
        placeCoinArc(items, 72, 5, 7f, 1.8f)

        return LevelDefinition(
            world = 8, stage = 1, flatStageIndex = 17,
            name = "WORLD 8-1", persianTitle = "مرحله ۸-۱: پشت‌بام‌های شهر متروکه",
            timeLimit = 440,
            mainArea = LevelArea(
                widthTiles = w, theme = LevelTheme.ABANDONED_CITY, weather = WeatherType.RAIN,
                grid = grid, enemies = enemies, items = items,
                platforms = mutableListOf(), fireBars = mutableListOf(),
                fallingPlatforms = fallingPlatforms, conveyorZones = conveyorZones, tntCrates = tnt,
                bouncePads = mutableListOf(BouncePad(70f * TILE_SIZE, 12f * TILE_SIZE - 12f), BouncePad(146f * TILE_SIZE, 13f * TILE_SIZE - 12f)),
                scenery = buildThemeScenery(LevelTheme.ABANDONED_CITY, w, castleTileX = 195),
                spawnX = 40f, spawnY = 148f,
                flagpoleX = 190f * TILE_SIZE, castleDoorX = 197f * TILE_SIZE,
                bossId = bossId, bossArenaStopX = 182f * TILE_SIZE
            ),
            subArea = buildSecretCellarSubArea(LevelTheme.ABANDONED_CITY, 63f * TILE_SIZE, 132f, BlockContent.MYTHIC_RELIC, hasTrap = true)
        )
    }

    fun buildWorld8_2ShadowWorld(): LevelDefinition {
        val w = 162
        val grid = emptyGrid(w)
        // Fractured shadow-void islands floating above bubbling poison-shadow pools
        fillGround(grid, 0, 18, 13, TileType.DARK_BRICK)
        placePoisonPool(grid, 19, 30, 13)
        fillGround(grid, 31, 46, 11, TileType.DARK_BRICK)
        placePoisonPool(grid, 47, 59, 13)
        fillGround(grid, 60, 76, 12, TileType.DARK_BRICK)
        placePoisonPool(grid, 77, 88, 13)
        fillGround(grid, 89, w - 1, 13, TileType.DARK_BRICK)

        // Shadow islands & mirrored spike decks
        placeRow(grid, 21, 28, 9, TileType.DARK_BRICK)
        placeRow(grid, 49, 57, 8, TileType.DARK_BRICK)
        placeRow(grid, 79, 86, 9, TileType.DARK_BRICK)
        placeElectricCoils(grid, listOf(38, 68, 96), 10)
        placeSpikes(grid, 42, 44, 10)
        placeSpikes(grid, 72, 74, 11)

        // Shadow King Sanctum
        placeRow(grid, 106, 114, 9, TileType.DARK_BRICK)
        placeRow(grid, 126, 134, 9, TileType.DARK_BRICK)

        grid[11][9] = TileCell(TileType.QUESTION, BlockContent.SHADOW_FLOWER, 1)
        grid[53][4] = TileCell(TileType.QUESTION, BlockContent.WEAPON_CRATE, 1)
        grid[93][9] = TileCell(TileType.QUESTION, BlockContent.HEALTH_HEART, 1)

        placeCheckpoint(grid, 92, 13)
        placeFlagpole(grid, 148, 13)

        val bossId = nextId()
        val boss = worldBoss(bossId, EnemyType.SHADOW_KING, 120f, 102f, 138f, hp = 32, title = "باس فصل ۸: پادشاه سایه‌ها")
        val enemies = mutableListOf(
            shadowAssassin(25f, 7), mirrorPhantom(36f, 9),
            mimicClone(44f, 9), coreSentinel(53f, 6),
            shadowAssassin(65f, 10), mirrorPhantom(74f, 10),
            combatRobot(83f, 7), boss
        )
        val fallingPlatforms = mutableListOf(
            FallingPlatform(20f * TILE_SIZE, 11.5f * TILE_SIZE, width = 32f),
            FallingPlatform(48f * TILE_SIZE, 10.5f * TILE_SIZE, width = 32f),
            FallingPlatform(78f * TILE_SIZE, 11f * TILE_SIZE, width = 32f)
        )
        val items = mutableListOf<ItemEntity>()
        placeCoinArc(items, 22, 5, 7f, 1.5f)
        placeCoinArc(items, 50, 5, 6f, 1.5f)
        placeCoinArc(items, 80, 5, 7f, 1.5f)

        return LevelDefinition(
            world = 8, stage = 2, flatStageIndex = 18,
            name = "WORLD 8-2", persianTitle = "مرحله ۸-۲: قلمرو سایه‌های شکسته",
            timeLimit = 400,
            mainArea = LevelArea(
                widthTiles = w, theme = LevelTheme.SHADOW_WORLD, weather = WeatherType.THUNDERSTORM,
                grid = grid, enemies = enemies, items = items,
                platforms = mutableListOf(), fireBars = mutableListOf(),
                fallingPlatforms = fallingPlatforms,
                bouncePads = mutableListOf(BouncePad(100f * TILE_SIZE, 13f * TILE_SIZE - 12f)),
                scenery = buildThemeScenery(LevelTheme.SHADOW_WORLD, w, castleTileX = 154),
                spawnX = 40f, spawnY = 180f,
                flagpoleX = 148f * TILE_SIZE, castleDoorX = 156f * TILE_SIZE,
                bossId = bossId, bossArenaStopX = 140f * TILE_SIZE
            )
        )
    }

    // =========================================================================
    // WORLD 9 — DARK CASTLE (Gothic Fortress, Fire Bars, Spike Courtyards, Lava Moats)
    // Shared enemies: SHIELD_KNIGHT, ARMORED_KOOPA, SPIKE_TANK, SUMMONER, GIANT_BRUTE
    // =========================================================================

    fun buildWorld9_1DarkCastle(): LevelDefinition {
        val w = 220
        val grid = emptyGrid(w)
        // Massive gothic castle with roofed gallery, lava moats, and spike courtyards
        fillGround(grid, 0, 34, 13, TileType.DARK_BRICK)
        placeLavaPool(grid, 35, 47, 13)
        fillGround(grid, 48, 92, 13, TileType.DARK_BRICK)
        placeLavaPool(grid, 93, 107, 13)
        fillGround(grid, 108, 152, 13, TileType.DARK_BRICK)
        placeLavaPool(grid, 153, 169, 13)
        fillGround(grid, 170, w - 1, 13, TileType.DARK_BRICK)

        // Fortress roof gallery + upper secret battlements
        placeRow(grid, 0, 90, 2, TileType.DARK_BRICK)
        placeRow(grid, 56, 84, 8, TileType.BRIDGE) // Upper gallery bridge
        placeRow(grid, 118, 146, 8, TileType.CASTLE_BRICK) // Dungeon balcony
        placeRow(grid, 36, 46, 11, TileType.BRIDGE)
        placeRow(grid, 94, 106, 10, TileType.BRIDGE)
        placeRow(grid, 154, 168, 11, TileType.BRIDGE)

        // Spike courtyards
        placeSpikes(grid, 22, 26, 12)
        placeSpikes(grid, 66, 70, 12)
        placeSpikes(grid, 130, 134, 12)
        placeSpikes(grid, 176, 180, 12)

        // Secret dungeon treasure pipe
        placePipe(grid, 140, 3, 8, WarpTarget(toSubArea = true, destX = 2.5f * TILE_SIZE, destY = 10f * TILE_SIZE))

        grid[14][9] = TileCell(TileType.QUESTION, BlockContent.POWER_UP, 1)
        grid[68][4] = TileCell(TileType.QUESTION, BlockContent.WEAPON_CRATE, 1)
        grid[126][4] = TileCell(TileType.QUESTION, BlockContent.ARMOR_MUSHROOM, 1)
        grid[148][9] = TileCell(TileType.QUESTION, BlockContent.HEALTH_HEART, 1)

        placeCheckpoint(grid, 112, 13)
        placeStairUp(grid, 186, 5, 13)
        placeFlagpole(grid, 202, 13)

        val enemies = mutableListOf(
            shieldKnight(18f), armoredKoopa(30f),
            spikeTank(52f, 11), summoner(62f, 6),
            giantBrute(78f, 10), armoredKoopa(88f),
            shieldKnight(116f), spikeTank(124f, 6),
            summoner(138f, 11), giantBrute(149f, 10),
            shieldKnight(173f), armoredKoopa(184f)
        )
        val fireBars = mutableListOf(
            FireBar(41f * TILE_SIZE + 8f, 11f * TILE_SIZE + 8f, count = 6, angularSpeed = 2.2f),
            FireBar(74f * TILE_SIZE + 8f, 8f * TILE_SIZE + 8f, count = 5, angularSpeed = -2.3f),
            FireBar(100f * TILE_SIZE + 8f, 10f * TILE_SIZE + 8f, count = 6, angularSpeed = 2.4f),
            FireBar(161f * TILE_SIZE + 8f, 11f * TILE_SIZE + 8f, count = 6, angularSpeed = -2.5f)
        )
        val tnt = mutableListOf(
            TntCrate(nextId(), 60f * TILE_SIZE, 12f * TILE_SIZE),
            TntCrate(nextId(), 136f * TILE_SIZE, 12f * TILE_SIZE)
        )
        val items = mutableListOf<ItemEntity>()
        placeCoinArc(items, 36, 6, 8.5f, 1.8f)
        placeCoinArc(items, 95, 6, 7.5f, 1.8f)
        placeCoinArc(items, 155, 6, 8.5f, 1.8f)

        return LevelDefinition(
            world = 9, stage = 1, flatStageIndex = 19,
            name = "WORLD 9-1", persianTitle = "مرحله ۹-۱: دژ گوتیک و حیاط تیغ‌ها",
            timeLimit = 460,
            mainArea = LevelArea(
                widthTiles = w, theme = LevelTheme.DARK_CASTLE, weather = WeatherType.ASH_EMBERS,
                grid = grid, enemies = enemies, items = items,
                platforms = mutableListOf(), fireBars = fireBars, tntCrates = tnt,
                bouncePads = mutableListOf(BouncePad(54f * TILE_SIZE, 13f * TILE_SIZE - 12f), BouncePad(115f * TILE_SIZE, 13f * TILE_SIZE - 12f)),
                scenery = buildThemeScenery(LevelTheme.DARK_CASTLE, w, castleTileX = 210),
                spawnX = 40f, spawnY = 180f,
                flagpoleX = 202f * TILE_SIZE, castleDoorX = 212f * TILE_SIZE
            ),
            subArea = buildSecretCellarSubArea(LevelTheme.DARK_CASTLE, 141f * TILE_SIZE, 72f, BlockContent.REVIVAL_TOTEM, hasTrap = true)
        )
    }

    fun buildWorld9_2DarkCastleThrone(): LevelDefinition {
        val w = 160
        val grid = emptyGrid(w)
        // Dramatic tight throne approach over twin magma channels + triple fire-bar bridge
        fillGround(grid, 0, 22, 13, TileType.DARK_BRICK)
        placeLavaPool(grid, 23, 44, 13)
        fillGround(grid, 45, 64, 13, TileType.DARK_BRICK)
        placeLavaPool(grid, 65, 86, 13)
        fillGround(grid, 87, w - 1, 13, TileType.DARK_BRICK)

        placeRow(grid, 24, 43, 10, TileType.BRIDGE)
        placeRow(grid, 66, 85, 10, TileType.BRIDGE)
        placeRow(grid, 0, 158, 1, TileType.DARK_BRICK)
        placeSpikes(grid, 52, 56, 12)

        // Throne arena ledges
        placeRow(grid, 106, 114, 9, TileType.BRIDGE)
        placeRow(grid, 124, 132, 9, TileType.BRIDGE)

        grid[12][9] = TileCell(TileType.QUESTION, BlockContent.STAR, 1)
        grid[54][8] = TileCell(TileType.QUESTION, BlockContent.WEAPON_CRATE, 1)
        grid[92][9] = TileCell(TileType.QUESTION, BlockContent.HEALTH_HEART, 1)

        placeCheckpoint(grid, 90, 13)
        placeFlagpole(grid, 146, 13)

        val bossId = nextId()
        val boss = worldBoss(bossId, EnemyType.DRAGON_BOSS, 120f, 102f, 136f, hp = 36, title = "باس فصل ۹: پادشاه اژدها")
        val enemies = mutableListOf(
            spikeTank(18f, 11), shieldKnight(49f),
            giantBrute(60f, 10), summoner(95f),
            boss
        )
        val fireBars = mutableListOf(
            FireBar(28f * TILE_SIZE + 8f, 10f * TILE_SIZE + 8f, count = 6, angularSpeed = 2.6f),
            FireBar(38f * TILE_SIZE + 8f, 10f * TILE_SIZE + 8f, count = 6, angularSpeed = -2.6f),
            FireBar(75f * TILE_SIZE + 8f, 10f * TILE_SIZE + 8f, count = 7, angularSpeed = 2.8f)
        )
        val items = mutableListOf<ItemEntity>()
        placeCoinArc(items, 26, 7, 7.5f, 1.5f)
        placeCoinArc(items, 68, 7, 7.5f, 1.5f)

        return LevelDefinition(
            world = 9, stage = 2, flatStageIndex = 20,
            name = "WORLD 9-2", persianTitle = "مرحله ۹-۲: پل سه‌گانه آتش و تالار اژدها",
            timeLimit = 400,
            mainArea = LevelArea(
                widthTiles = w, theme = LevelTheme.DARK_CASTLE, weather = WeatherType.ASH_EMBERS,
                grid = grid, enemies = enemies, items = items,
                platforms = mutableListOf(), fireBars = fireBars,
                bouncePads = mutableListOf(BouncePad(100f * TILE_SIZE, 13f * TILE_SIZE - 12f)),
                scenery = buildThemeScenery(LevelTheme.DARK_CASTLE, w, castleTileX = 152),
                spawnX = 40f, spawnY = 180f,
                flagpoleX = 146f * TILE_SIZE, castleDoorX = 154f * TILE_SIZE,
                bossId = bossId, bossArenaStopX = 138f * TILE_SIZE
            )
        )
    }

    // =========================================================================
    // WORLD 10 — ANCIENT WORLD & SECRET REALM (Mythic Multi-Hazard Finale)
    // Shared enemies: STONE_GOLEM, CORE_SENTINEL, AEGIS_MAGE, SHADOW_ASSASSIN, MINI_DRAGON, MIRROR_PHANTOM
    // =========================================================================

    fun buildWorld10_1AncientWorld(): LevelDefinition {
        val w = 214
        val grid = emptyGrid(w)
        // Colossal stepped ancient ziggurat, quicksand, electric pylons & spike vaults
        fillGround(grid, 0, 30, 13, TileType.SAND_BLOCK)
        placeQuicksandPool(grid, 31, 44, 13)
        fillGround(grid, 45, 76, 13, TileType.SAND_BLOCK)
        placeQuicksandPool(grid, 77, 92, 13)
        fillGround(grid, 93, 134, 13, TileType.SAND_BLOCK)
        placeQuicksandPool(grid, 135, 146, 13)
        fillGround(grid, 147, w - 1, 13, TileType.SAND_BLOCK)

        // Giant Ziggurat stairways & ancient elevated causeways
        placeStairUp(grid, 18, 6, 13)
        placeStairDown(grid, 24, 6, 13)
        placeStairUp(grid, 52, 7, 13)
        placeStairDown(grid, 59, 7, 13)
        placeRow(grid, 33, 42, 9, TileType.SAND_BLOCK)
        placeRow(grid, 79, 90, 8, TileType.SAND_BLOCK)
        placeSpikes(grid, 68, 72, 12)
        placeSpikes(grid, 118, 122, 12)
        placeElectricCoils(grid, listOf(102, 110, 126), 12)

        // Secret mythic relic pipe
        placePipe(grid, 84, 3, 8, WarpTarget(toSubArea = true, destX = 2.5f * TILE_SIZE, destY = 10f * TILE_SIZE))

        // Colossus sanctuary balconies
        placeRow(grid, 158, 166, 9, TileType.SAND_BLOCK)
        placeRow(grid, 178, 186, 9, TileType.SAND_BLOCK)

        grid[12][9] = TileCell(TileType.QUESTION, BlockContent.MYTHIC_RELIC, 1)
        grid[58][3] = TileCell(TileType.QUESTION, BlockContent.WEAPON_CRATE, 1)
        grid[106][8] = TileCell(TileType.QUESTION, BlockContent.HEALTH_HEART, 1)
        grid[162][5] = TileCell(TileType.QUESTION, BlockContent.AMMO_CRATE, 1)

        placeCheckpoint(grid, 108, 13)
        placeFlagpole(grid, 200, 13)

        val bossId = nextId()
        val boss = worldBoss(bossId, EnemyType.ANCIENT_COLOSSUS, 172f, 152f, 188f, hp = 40, title = "باس ۱۰-۱: غول باستانی زمان")
        val enemies = mutableListOf(
            stoneGolem(22f, 10), coreSentinel(37f, 7),
            aegisMage(58f, 6), shadowAssassin(73f),
            miniDragon(84f, 4.5f), mirrorPhantom(98f),
            stoneGolem(128f, 10), coreSentinel(140f, 10),
            boss
        )
        val conveyorZones = mutableListOf(
            ConveyorZone(33f * TILE_SIZE, 9f * TILE_SIZE, 9f * TILE_SIZE, 60f),
            ConveyorZone(79f * TILE_SIZE, 8f * TILE_SIZE, 11f * TILE_SIZE, -60f)
        )
        val tnt = mutableListOf(
            TntCrate(nextId(), 66f * TILE_SIZE, 12f * TILE_SIZE),
            TntCrate(nextId(), 124f * TILE_SIZE, 12f * TILE_SIZE)
        )
        val items = mutableListOf<ItemEntity>()
        placeCoinArc(items, 32, 6, 6.5f, 1.8f)
        placeCoinArc(items, 78, 7, 5.5f, 1.8f)

        return LevelDefinition(
            world = 10, stage = 1, flatStageIndex = 21,
            name = "WORLD 10-1", persianTitle = "مرحله ۱۰-۱: زیگورات باستان و تالار غول",
            timeLimit = 480,
            mainArea = LevelArea(
                widthTiles = w, theme = LevelTheme.ANCIENT_WORLD, weather = WeatherType.SANDSTORM,
                grid = grid, enemies = enemies, items = items,
                platforms = mutableListOf(), fireBars = mutableListOf(),
                conveyorZones = conveyorZones, tntCrates = tnt,
                bouncePads = mutableListOf(BouncePad(48f * TILE_SIZE, 13f * TILE_SIZE - 12f), BouncePad(152f * TILE_SIZE, 13f * TILE_SIZE - 12f)),
                scenery = buildThemeScenery(LevelTheme.ANCIENT_WORLD, w, castleTileX = 205),
                spawnX = 40f, spawnY = 180f,
                flagpoleX = 200f * TILE_SIZE, castleDoorX = 207f * TILE_SIZE,
                bossId = bossId, bossArenaStopX = 190f * TILE_SIZE
            ),
            subArea = buildSecretCellarSubArea(LevelTheme.ANCIENT_WORLD, 85f * TILE_SIZE, 72f, BlockContent.MYTHIC_RELIC, hasTrap = true)
        )
    }

    fun buildWorld10_2SecretRealm(): LevelDefinition {
        val w = 178
        val grid = emptyGrid(w)
        // Epic 4-Biome Cosmic Gauntlet: Sky Clouds -> Electric Grid -> Lava/Poison Bridge -> Secret Overlord Citadel
        fillGround(grid, 0, 18, 12, TileType.CLOUD_PLATFORM)
        placeRow(grid, 23, 34, 9, TileType.CLOUD_PLATFORM)
        fillGround(grid, 39, 60, 11, TileType.HARD_BLOCK) // Electric Grid
        placeElectricCoils(grid, listOf(44, 50, 56), 10)

        // Dual Lava & Poison Chasm
        placePoisonPool(grid, 61, 72, 13)
        placeRow(grid, 62, 71, 10, TileType.BRIDGE)
        fillGround(grid, 73, 82, 12, TileType.DARK_BRICK)
        placeLavaPool(grid, 83, 96, 13)
        placeRow(grid, 84, 95, 10, TileType.BRIDGE)

        // Final Cosmic Citadel
        fillGround(grid, 97, w - 1, 13, TileType.DARK_BRICK)
        placeSpikes(grid, 104, 106, 12)
        placeRow(grid, 122, 130, 9, TileType.CLOUD_PLATFORM)
        placeRow(grid, 142, 150, 9, TileType.CLOUD_PLATFORM)

        grid[10][8] = TileCell(TileType.QUESTION, BlockContent.MYTHIC_RELIC, 1)
        grid[48][7] = TileCell(TileType.QUESTION, BlockContent.WEAPON_CRATE, 1)
        grid[77][8] = TileCell(TileType.QUESTION, BlockContent.REVIVAL_TOTEM, 1)
        grid[110][9] = TileCell(TileType.QUESTION, BlockContent.HEALTH_HEART, 1)

        placeCheckpoint(grid, 100, 13)
        placeFlagpole(grid, 166, 13)

        val bossId = nextId()
        val boss = worldBoss(bossId, EnemyType.SECRET_OVERLORD, 136f, 116f, 156f, hp = 48, title = "باس نهایی افسانه‌ای: فرمانروای اسرار")
        val enemies = mutableListOf(
            miniDragon(28f, 5.5f), coreSentinel(47f, 9),
            aegisMage(54f, 9), shadowAssassin(76f, 10),
            mirrorPhantom(90f, 8), stoneGolem(109f, 10),
            boss
        )
        val fireBars = mutableListOf(
            FireBar(66f * TILE_SIZE + 8f, 10f * TILE_SIZE + 8f, count = 5, angularSpeed = 2.6f),
            FireBar(89f * TILE_SIZE + 8f, 10f * TILE_SIZE + 8f, count = 6, angularSpeed = -2.8f)
        )
        val fallingPlatforms = mutableListOf(
            FallingPlatform(20f * TILE_SIZE, 11f * TILE_SIZE, width = 32f),
            FallingPlatform(36f * TILE_SIZE, 10f * TILE_SIZE, width = 32f)
        )
        val bouncePads = mutableListOf(
            BouncePad(118f * TILE_SIZE, 13f * TILE_SIZE - 12f),
            BouncePad(154f * TILE_SIZE, 13f * TILE_SIZE - 12f)
        )
        val items = mutableListOf<ItemEntity>()
        placeCoinArc(items, 24, 6, 6.5f, 1.8f)
        placeCoinArc(items, 63, 6, 7.5f, 1.8f)
        placeCoinArc(items, 85, 6, 7.5f, 1.8f)

        return LevelDefinition(
            world = 10, stage = 2, flatStageIndex = 22,
            name = "WORLD 10-2", persianTitle = "مرحله ۱۰-۲: گذرگاه کیهانی و فرمانروای نهایی",
            timeLimit = 480,
            mainArea = LevelArea(
                widthTiles = w, theme = LevelTheme.SECRET_REALM, weather = WeatherType.THUNDERSTORM,
                grid = grid, enemies = enemies, items = items,
                platforms = mutableListOf(
                    MovingPlatform(130f * TILE_SIZE, 6.5f * TILE_SIZE, 40f, 8f, startX = 122f * TILE_SIZE, startY = 6.5f * TILE_SIZE, endX = 148f * TILE_SIZE, endY = 6.5f * TILE_SIZE, speed = 50f)
                ),
                fireBars = fireBars, fallingPlatforms = fallingPlatforms, bouncePads = bouncePads,
                scenery = buildThemeScenery(LevelTheme.SECRET_REALM, w, castleTileX = 171),
                spawnX = 40f, spawnY = 160f,
                flagpoleX = 166f * TILE_SIZE, castleDoorX = 173f * TILE_SIZE,
                bossId = bossId, bossArenaStopX = 158f * TILE_SIZE
            )
        )
    }
}
