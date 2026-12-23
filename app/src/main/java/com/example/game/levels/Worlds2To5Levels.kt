package com.example.game.levels

import com.example.game.levels.LevelBuilderHelpers.aegisMage
import com.example.game.levels.LevelBuilderHelpers.armoredKoopa
import com.example.game.levels.LevelBuilderHelpers.blooper
import com.example.game.levels.LevelBuilderHelpers.bombOmb
import com.example.game.levels.LevelBuilderHelpers.buildSecretCellarSubArea
import com.example.game.levels.LevelBuilderHelpers.buildThemeScenery
import com.example.game.levels.LevelBuilderHelpers.cheepCheep
import com.example.game.levels.LevelBuilderHelpers.coin
import com.example.game.levels.LevelBuilderHelpers.emptyGrid
import com.example.game.levels.LevelBuilderHelpers.fastRunner
import com.example.game.levels.LevelBuilderHelpers.fillGround
import com.example.game.levels.LevelBuilderHelpers.fillWaterPool
import com.example.game.levels.LevelBuilderHelpers.fireImp
import com.example.game.levels.LevelBuilderHelpers.iceGolemJr
import com.example.game.levels.LevelBuilderHelpers.koopa
import com.example.game.levels.LevelBuilderHelpers.mimicChest
import com.example.game.levels.LevelBuilderHelpers.mimicClone
import com.example.game.levels.LevelBuilderHelpers.miniDragon
import com.example.game.levels.LevelBuilderHelpers.nextId
import com.example.game.levels.LevelBuilderHelpers.piranha
import com.example.game.levels.LevelBuilderHelpers.placeCheckpoint
import com.example.game.levels.LevelBuilderHelpers.placeCoinArc
import com.example.game.levels.LevelBuilderHelpers.placeFlagpole
import com.example.game.levels.LevelBuilderHelpers.placeLavaPool
import com.example.game.levels.LevelBuilderHelpers.placePipe
import com.example.game.levels.LevelBuilderHelpers.placePoisonPool
import com.example.game.levels.LevelBuilderHelpers.placeQuicksandPool
import com.example.game.levels.LevelBuilderHelpers.placeRow
import com.example.game.levels.LevelBuilderHelpers.placeSpikes
import com.example.game.levels.LevelBuilderHelpers.placeStairDown
import com.example.game.levels.LevelBuilderHelpers.placeStairUp
import com.example.game.levels.LevelBuilderHelpers.placeTreePlatform
import com.example.game.levels.LevelBuilderHelpers.podoboo
import com.example.game.levels.LevelBuilderHelpers.poisonShroom
import com.example.game.levels.LevelBuilderHelpers.shieldKnight
import com.example.game.levels.LevelBuilderHelpers.sniperShyGuy
import com.example.game.levels.LevelBuilderHelpers.spikeTank
import com.example.game.levels.LevelBuilderHelpers.stoneGolem
import com.example.game.levels.LevelBuilderHelpers.summoner
import com.example.game.levels.LevelBuilderHelpers.worldBoss
import com.example.game.model.*

/**
 * Handcrafted stages for Worlds 2 to 5 (flat indices 5..12).
 * Each world shares a distinct enemy roster & trap family while X-1 and X-2 have completely unique maps.
 */
internal object Worlds2To5Levels {

    // =========================================================================
    // WORLD 2 — FOREST (Poison Swamp, Giant Canopies, Spore Spikes)
    // Shared enemies: POISON_SHROOM, PIRANHA_PLANT, PARATROOPA, SUMMONER, MIMIC_CHEST
    // =========================================================================

    fun buildWorld2_1(): LevelDefinition {
        val w = 206
        val grid = emptyGrid(w)
        // Continuous lush forest base broken by wide poison bogs
        fillGround(grid, 0, 32, 13, TileType.GROUND)
        placePoisonPool(grid, 33, 41, 13)
        fillGround(grid, 42, 74, 13, TileType.GROUND)
        placePoisonPool(grid, 75, 86, 13)
        fillGround(grid, 87, 128, 13, TileType.GROUND)
        placePoisonPool(grid, 129, 139, 13)
        fillGround(grid, 140, 166, 13, TileType.GROUND)
        placePoisonPool(grid, 167, 173, 13)
        fillGround(grid, 174, w - 1, 13, TileType.GROUND)

        // Towering multi-tier canopy route (high vs low branching path)
        placeTreePlatform(grid, 14, 7, 9)
        placeTreePlatform(grid, 25, 6, 7)
        placeTreePlatform(grid, 34, 7, 10)
        placeTreePlatform(grid, 48, 8, 8)
        placeTreePlatform(grid, 60, 7, 6)
        placeTreePlatform(grid, 74, 6, 9)
        placeTreePlatform(grid, 82, 5, 7)
        placeTreePlatform(grid, 112, 8, 8)
        placeTreePlatform(grid, 126, 9, 9)
        placeTreePlatform(grid, 144, 7, 7)

        // Thorny spore spike patches on forest floor
        placeSpikes(grid, 55, 57, 12)
        placeSpikes(grid, 94, 96, 12)
        placeSpikes(grid, 152, 154, 12)

        // Pipes & secret cellar warp
        placePipe(grid, 20, 2, 13)
        placePipe(grid, 66, 3, 13, WarpTarget(toSubArea = true, destX = 2.5f * TILE_SIZE, destY = 10f * TILE_SIZE))
        placePipe(grid, 120, 3, 13)
        placePipe(grid, 158, 2, 13)

        // Rewards & secret blocks
        grid[10][9] = TileCell(TileType.QUESTION, BlockContent.POWER_UP, 1)
        grid[16][5] = TileCell(TileType.QUESTION, BlockContent.MULTI_JUMP_MUSHROOM, 1)
        grid[51][4] = TileCell(TileType.QUESTION, BlockContent.POISON_FLOWER, 1)
        grid[63][2] = TileCell(TileType.QUESTION, BlockContent.YOSHI_EGG, 1)
        grid[115][4] = TileCell(TileType.QUESTION, BlockContent.WEAPON_CRATE, 1)
        grid[147][3] = TileCell(TileType.QUESTION, BlockContent.GIANT_MUSHROOM, 1)
        grid[99][8] = TileCell(TileType.INVISIBLE_1UP, BlockContent.ONE_UP, 1)

        placeCheckpoint(grid, 102, 13)
        placeStairUp(grid, 176, 5, 13)
        placeFlagpole(grid, 189, 13)

        val enemies = mutableListOf(
            poisonShroom(18f), piranha(21f, 11f),
            poisonShroom(29f), poisonShroom(37f, 9),
            koopa(45f, EnemyType.PARATROOPA, 7),
            summoner(53f), poisonShroom(62f),
            mimicChest(71f), piranha(67f, 10f),
            koopa(78f, EnemyType.PARATROOPA, 6),
            poisonShroom(91f), summoner(109f),
            poisonShroom(116f, 7), piranha(121f, 10f),
            koopa(131f, EnemyType.PARATROOPA, 6),
            poisonShroom(146f, 6), mimicChest(150f),
            piranha(159f, 11f), summoner(163f)
        )

        val items = mutableListOf<ItemEntity>()
        placeCoinArc(items, 15, 5, 6.5f, 1.5f)
        placeCoinArc(items, 34, 6, 8f, 2.0f)
        placeCoinArc(items, 75, 6, 7f, 1.8f)
        placeCoinArc(items, 128, 6, 6.5f, 2.0f)

        val bouncePads = mutableListOf(
            BouncePad(12f * TILE_SIZE, 13f * TILE_SIZE - 12f),
            BouncePad(46f * TILE_SIZE, 13f * TILE_SIZE - 12f),
            BouncePad(110f * TILE_SIZE, 13f * TILE_SIZE - 12f),
            BouncePad(142f * TILE_SIZE, 13f * TILE_SIZE - 12f)
        )
        val fallingPlatforms = mutableListOf(
            FallingPlatform(33f * TILE_SIZE, 12f * TILE_SIZE, width = 32f),
            FallingPlatform(77f * TILE_SIZE, 11.5f * TILE_SIZE, width = 32f),
            FallingPlatform(133f * TILE_SIZE, 11.5f * TILE_SIZE, width = 32f),
            FallingPlatform(169f * TILE_SIZE, 12f * TILE_SIZE, width = 32f)
        )
        val platforms = mutableListOf(
            MovingPlatform(81f * TILE_SIZE, 10f * TILE_SIZE, 38f, 8f, startX = 76f * TILE_SIZE, startY = 10f * TILE_SIZE, endX = 85f * TILE_SIZE, endY = 10f * TILE_SIZE, speed = 38f)
        )

        return LevelDefinition(
            world = 2, stage = 1, flatStageIndex = 5,
            name = "WORLD 2-1", persianTitle = "مرحله ۲-۱: مرداب سمی و تاج درختان",
            timeLimit = 420,
            mainArea = LevelArea(
                widthTiles = w, theme = LevelTheme.FOREST, weather = WeatherType.RAIN,
                grid = grid, enemies = enemies, items = items,
                platforms = platforms, fireBars = mutableListOf(),
                bouncePads = bouncePads, fallingPlatforms = fallingPlatforms,
                scenery = buildThemeScenery(LevelTheme.FOREST, w, castleTileX = 195),
                spawnX = 40f, spawnY = 180f,
                flagpoleX = 189f * TILE_SIZE, castleDoorX = 197f * TILE_SIZE
            ),
            subArea = buildSecretCellarSubArea(LevelTheme.FOREST, 67f * TILE_SIZE, 148f, BlockContent.POISON_FLOWER, hasTrap = true)
        )
    }

    fun buildWorld2_2(): LevelDefinition {
        val w = 152
        val grid = emptyGrid(w)
        // Compact stepped grove with frequent narrow poison ditches & bark bridges
        fillGround(grid, 0, 18, 13, TileType.GROUND)
        placePoisonPool(grid, 19, 23, 13)
        fillGround(grid, 24, 34, 12, TileType.GROUND)
        placePoisonPool(grid, 35, 40, 13)
        fillGround(grid, 41, 52, 11, TileType.GROUND)
        placePoisonPool(grid, 53, 58, 13)
        fillGround(grid, 59, 76, 13, TileType.GROUND)
        placePoisonPool(grid, 77, 81, 13)
        fillGround(grid, 82, w - 1, 13, TileType.GROUND)

        // Elevated ambush canopies & spore spike rows
        placeTreePlatform(grid, 25, 6, 8)
        placeTreePlatform(grid, 43, 7, 7)
        placeTreePlatform(grid, 64, 6, 9)
        placeSpikes(grid, 29, 31, 11)
        placeSpikes(grid, 69, 72, 12)
        placePipe(grid, 14, 2, 13)
        placePipe(grid, 60, 3, 13)

        // Arena framing walls for Forest Guardian
        placeRow(grid, 88, 88, 3, TileType.TREE_TRUNK)
        for (y in 3..9) grid[88][y] = TileCell(TileType.TREE_TRUNK)
        for (y in 4..10) grid[132][y] = TileCell(TileType.TREE_TRUNK)
        placeTreePlatform(grid, 98, 6, 9)
        placeTreePlatform(grid, 116, 6, 9)

        grid[11][9] = TileCell(TileType.QUESTION, BlockContent.POWER_UP, 1)
        grid[46][3] = TileCell(TileType.QUESTION, BlockContent.WEAPON_CRATE, 1)
        grid[74][9] = TileCell(TileType.QUESTION, BlockContent.HEALTH_HEART, 1)
        grid[101][5] = TileCell(TileType.QUESTION, BlockContent.AMMO_CRATE, 1)

        placeCheckpoint(grid, 84, 13)
        placeFlagpole(grid, 140, 13)

        val bossId = nextId()
        val boss = worldBoss(bossId, EnemyType.FOREST_GUARDIAN, 112f, 92f, 128f, hp = 16, title = "باس فصل ۲: نگهبان باستانی جنگل")
        val enemies = mutableListOf(
            piranha(15f, 11f),
            poisonShroom(27f, 11), koopa(31f, EnemyType.PARATROOPA, 6),
            summoner(46f, 10), poisonShroom(49f, 10),
            mimicChest(52f, 10), piranha(61f, 10f),
            poisonShroom(67f), koopa(79f, EnemyType.PARATROOPA, 8),
            boss
        )

        val items = mutableListOf<ItemEntity>()
        placeCoinArc(items, 19, 5, 10f, 1.8f)
        placeCoinArc(items, 53, 5, 9.5f, 1.8f)
        placeCoinArc(items, 99, 4, 7.5f, 0.5f)

        val fallingPlatforms = mutableListOf(
            FallingPlatform(20f * TILE_SIZE, 11.5f * TILE_SIZE, width = 32f),
            FallingPlatform(36f * TILE_SIZE, 11f * TILE_SIZE, width = 32f),
            FallingPlatform(54f * TILE_SIZE, 11.5f * TILE_SIZE, width = 32f)
        )
        val bouncePads = mutableListOf(
            BouncePad(24f * TILE_SIZE, 12f * TILE_SIZE - 12f),
            BouncePad(95f * TILE_SIZE, 13f * TILE_SIZE - 12f),
            BouncePad(125f * TILE_SIZE, 13f * TILE_SIZE - 12f)
        )

        return LevelDefinition(
            world = 2, stage = 2, flatStageIndex = 6,
            name = "WORLD 2-2", persianTitle = "مرحله ۲-۲: کمینگاه ریشه‌های سمی",
            timeLimit = 360,
            mainArea = LevelArea(
                widthTiles = w, theme = LevelTheme.FOREST, weather = WeatherType.RAIN,
                grid = grid, enemies = enemies, items = items,
                platforms = mutableListOf(), fireBars = mutableListOf(),
                bouncePads = bouncePads, fallingPlatforms = fallingPlatforms,
                scenery = buildThemeScenery(LevelTheme.FOREST, w, castleTileX = 144),
                spawnX = 40f, spawnY = 180f,
                flagpoleX = 140f * TILE_SIZE, castleDoorX = 146f * TILE_SIZE,
                bossId = bossId, bossArenaStopX = 130f * TILE_SIZE
            )
        )
    }

    // =========================================================================
    // WORLD 3 — OCEAN & GLACIER (Coral Reef Tunnels & Slippery Ice Chasms)
    // Shared enemies: CHEEP_CHEEP, BLOOPER, ICE_GOLEM_JR, FAST_RUNNER, AEGIS_MAGE
    // =========================================================================

    fun buildWorld3_1Underwater(): LevelDefinition {
        val w = 196
        val grid = emptyGrid(w)
        fillWaterPool(grid, 0, w - 1, surfaceRow = 2, bottomFloorRow = 13, floorType = TileType.SAND_BLOCK)

        // Sunken coral trench pillars & brick swim-through gates
        placeWall(grid, 26, 8, 12, TileType.HARD_BLOCK)
        placeWall(grid, 27, 9, 12, TileType.HARD_BLOCK)
        placeRow(grid, 38, 52, 6, TileType.BRICK)
        placeRow(grid, 40, 48, 10, TileType.SAND_BLOCK)
        placeWall(grid, 64, 3, 7, TileType.HARD_BLOCK)
        placeWall(grid, 65, 3, 7, TileType.HARD_BLOCK)
        // Underwater trench dip (spike coral floor!)
        placeSpikes(grid, 72, 77, 12)
        placeRow(grid, 88, 104, 5, TileType.HARD_BLOCK)
        placeRow(grid, 92, 100, 9, TileType.BRICK)
        placeSpikes(grid, 114, 119, 12)
        placeWall(grid, 130, 8, 12, TileType.HARD_BLOCK)
        placeRow(grid, 138, 152, 7, TileType.SAND_BLOCK)
        placeWall(grid, 162, 3, 8, TileType.HARD_BLOCK)
        placeSpikes(grid, 140, 145, 6)

        // Air bubble pipes & underwater treasure alcoves
        placePipe(grid, 55, 3, 13)
        placePipe(grid, 124, 2, 13)
        grid[18][8] = TileCell(TileType.QUESTION, BlockContent.POWER_UP, 1)
        grid[44][5] = TileCell(TileType.QUESTION, BlockContent.ICE_FLOWER, 1)
        grid[44][9] = TileCell(TileType.QUESTION, BlockContent.HEALTH_HEART, 1)
        grid[96][8] = TileCell(TileType.QUESTION, BlockContent.WEAPON_CRATE, 1)
        grid[145][4] = TileCell(TileType.QUESTION, BlockContent.SHIELD, 1)

        placeCheckpoint(grid, 108, 13)
        placeFlagpole(grid, 180, 13)

        val enemies = mutableListOf(
            cheepCheep(22f, 6f), cheepCheep(32f, 9f), blooper(37f, 5f),
            cheepCheep(46f, 8f), blooper(52f, 4f), iceGolemJr(59f, 11),
            cheepCheep(70f, 5f), cheepCheep(76f, 8f), blooper(82f, 6f),
            aegisMage(96f, 4), cheepCheep(102f, 10f), blooper(116f, 6f),
            cheepCheep(122f, 9f), iceGolemJr(134f, 11),
            blooper(142f, 4f), cheepCheep(150f, 10f),
            cheepCheep(166f, 6f), aegisMage(172f, 11)
        )

        val items = mutableListOf<ItemEntity>()
        placeCoinArc(items, 12, 6, 9f, 2f)
        placeCoinArc(items, 69, 6, 8f, 2.2f)
        placeCoinArc(items, 112, 6, 7f, 2f)
        placeCoinArc(items, 154, 5, 10f, 1.5f)

        return LevelDefinition(
            world = 3, stage = 1, flatStageIndex = 7,
            name = "WORLD 3-1", persianTitle = "مرحله ۳-۱: ژرفای صخره‌های مرجانی",
            timeLimit = 420,
            mainArea = LevelArea(
                widthTiles = w, theme = LevelTheme.UNDERWATER, weather = WeatherType.CLEAR,
                isUnderwaterStage = true,
                grid = grid, enemies = enemies, items = items,
                platforms = mutableListOf(
                    MovingPlatform(71f * TILE_SIZE, 9f * TILE_SIZE, 38f, 8f, startX = 68f * TILE_SIZE, startY = 9f * TILE_SIZE, endX = 82f * TILE_SIZE, endY = 9f * TILE_SIZE, speed = 32f)
                ),
                fireBars = mutableListOf(),
                scenery = buildThemeScenery(LevelTheme.UNDERWATER, w, castleTileX = 186),
                spawnX = 40f, spawnY = 140f,
                flagpoleX = 180f * TILE_SIZE, castleDoorX = 188f * TILE_SIZE
            )
        )
    }

    fun buildWorld3_2Ice(): LevelDefinition {
        val w = 168
        val grid = emptyGrid(w)
        // Dramatic glacier steps, ice chasm jumps, and crumbling ice bridges (zero poison/lava!)
        fillGround(grid, 0, 22, 13, TileType.ICE_BLOCK)
        fillGround(grid, 27, 39, 11, TileType.ICE_BLOCK)
        fillGround(grid, 45, 56, 9, TileType.ICE_BLOCK)
        fillGround(grid, 62, 74, 11, TileType.ICE_BLOCK)
        fillGround(grid, 80, 96, 13, TileType.ICE_BLOCK)
        fillGround(grid, 102, w - 1, 13, TileType.ICE_BLOCK)

        // Icicle spike traps on slippery ledges
        placeSpikes(grid, 33, 35, 10)
        placeSpikes(grid, 50, 52, 8)
        placeSpikes(grid, 68, 70, 10)
        placeSpikes(grid, 88, 90, 12)

        // High ice balconies inside boss chamber
        placeRow(grid, 112, 118, 9, TileType.ICE_BLOCK)
        placeRow(grid, 132, 138, 9, TileType.ICE_BLOCK)
        for (y in 4..10) grid[106][y] = TileCell(TileType.ICE_BLOCK)
        for (y in 4..10) grid[146][y] = TileCell(TileType.ICE_BLOCK)

        grid[12][9] = TileCell(TileType.QUESTION, BlockContent.POWER_UP, 1)
        grid[30][7] = TileCell(TileType.QUESTION, BlockContent.ICE_FLOWER, 1)
        grid[48][5] = TileCell(TileType.QUESTION, BlockContent.WEAPON_CRATE, 1)
        grid[70][7] = TileCell(TileType.QUESTION, BlockContent.SPEED_MUSHROOM, 1)
        grid[93][9] = TileCell(TileType.QUESTION, BlockContent.HEALTH_HEART, 1)
        grid[115][5] = TileCell(TileType.QUESTION, BlockContent.AMMO_CRATE, 1)

        placeCheckpoint(grid, 82, 13)
        placeFlagpole(grid, 154, 13)

        val bossId = nextId()
        val boss = worldBoss(bossId, EnemyType.ICE_MONSTER, 126f, 109f, 143f, hp = 18, title = "باس فصل ۳: هیولای یخچال‌ها")
        val enemies = mutableListOf(
            iceGolemJr(19f, 11), fastRunner(31f, 10),
            aegisMage(49f, 7), iceGolemJr(65f, 9),
            fastRunner(73f, 10), blooper(60f, 6f),
            aegisMage(86f, 11), iceGolemJr(94f, 11),
            boss
        )

        val items = mutableListOf<ItemEntity>()
        placeCoinArc(items, 22, 5, 10f, 1.8f)
        placeCoinArc(items, 40, 5, 8f, 2f)
        placeCoinArc(items, 57, 5, 7.5f, 1.8f)
        placeCoinArc(items, 97, 5, 10f, 1.8f)

        val fallingPlatforms = mutableListOf(
            FallingPlatform(23f * TILE_SIZE, 12f * TILE_SIZE, width = 32f),
            FallingPlatform(41f * TILE_SIZE, 10f * TILE_SIZE, width = 32f),
            FallingPlatform(58f * TILE_SIZE, 10f * TILE_SIZE, width = 32f),
            FallingPlatform(76f * TILE_SIZE, 12f * TILE_SIZE, width = 32f),
            FallingPlatform(98f * TILE_SIZE, 12.5f * TILE_SIZE, width = 32f)
        )
        val platforms = mutableListOf(
            MovingPlatform(120f * TILE_SIZE, 7.5f * TILE_SIZE, 38f, 8f, startX = 114f * TILE_SIZE, startY = 7.5f * TILE_SIZE, endX = 136f * TILE_SIZE, endY = 7.5f * TILE_SIZE, speed = 42f)
        )
        val bouncePads = mutableListOf(
            BouncePad(109f * TILE_SIZE, 13f * TILE_SIZE - 12f),
            BouncePad(141f * TILE_SIZE, 13f * TILE_SIZE - 12f)
        )

        return LevelDefinition(
            world = 3, stage = 2, flatStageIndex = 8,
            name = "WORLD 3-2", persianTitle = "مرحله ۳-۲: پرتگاه‌های لغزنده یخی",
            timeLimit = 380,
            mainArea = LevelArea(
                widthTiles = w, theme = LevelTheme.ICE, weather = WeatherType.SNOW,
                grid = grid, enemies = enemies, items = items,
                platforms = platforms, fireBars = mutableListOf(),
                bouncePads = bouncePads, fallingPlatforms = fallingPlatforms,
                scenery = buildThemeScenery(LevelTheme.ICE, w, castleTileX = 160),
                spawnX = 40f, spawnY = 180f,
                flagpoleX = 154f * TILE_SIZE, castleDoorX = 162f * TILE_SIZE,
                bossId = bossId, bossArenaStopX = 144f * TILE_SIZE
            )
        )
    }

    // =========================================================================
    // WORLD 4 — VOLCANO / FIRE LAND (Magma Channels, Fire Bars, TNT Chain Decks)
    // Shared enemies: FIRE_IMP, PODOBOO, MINI_DRAGON, BOMB_OMB, SPIKE_TANK
    // =========================================================================

    fun buildWorld4_1Fire(): LevelDefinition {
        val w = 212
        val grid = emptyGrid(w)
        // Twin volcanic magma canyons with elevated bridge viaducts
        fillGround(grid, 0, 26, 13, TileType.GROUND)
        placeLavaPool(grid, 27, 41, 13)
        fillGround(grid, 42, 66, 12, TileType.GROUND)
        placeLavaPool(grid, 67, 83, 13)
        fillGround(grid, 84, 118, 13, TileType.GROUND)
        placeLavaPool(grid, 119, 136, 13)
        fillGround(grid, 137, 162, 11, TileType.GROUND)
        placeLavaPool(grid, 163, 174, 13)
        fillGround(grid, 175, w - 1, 13, TileType.GROUND)

        // Bridges over magma + upper castle viaduct
        placeRow(grid, 28, 39, 10, TileType.BRIDGE)
        placeRow(grid, 69, 80, 9, TileType.BRIDGE)
        placeRow(grid, 121, 133, 10, TileType.BRIDGE)
        placeRow(grid, 164, 172, 11, TileType.BRIDGE)
        // High fortress shortcut
        placeRow(grid, 46, 62, 7, TileType.CASTLE_BRICK)
        placeRow(grid, 92, 108, 7, TileType.CASTLE_BRICK)
        placeRow(grid, 142, 158, 6, TileType.CASTLE_BRICK)

        // Secret magma vault pipe
        placePipe(grid, 58, 3, 12, WarpTarget(toSubArea = true, destX = 2.5f * TILE_SIZE, destY = 10f * TILE_SIZE))
        placePipe(grid, 154, 2, 11)

        grid[14][9] = TileCell(TileType.QUESTION, BlockContent.POWER_UP, 1)
        grid[52][3] = TileCell(TileType.QUESTION, BlockContent.EXPLOSIVE_MUSHROOM, 1)
        grid[75][5] = TileCell(TileType.QUESTION, BlockContent.WEAPON_CRATE, 1)
        grid[99][3] = TileCell(TileType.QUESTION, BlockContent.STAR, 1)
        grid[148][2] = TileCell(TileType.QUESTION, BlockContent.AMMO_CRATE, 1)

        placeCheckpoint(grid, 108, 13)
        placeStairUp(grid, 178, 5, 13)
        placeFlagpole(grid, 195, 13)

        val enemies = mutableListOf(
            fireImp(19f), podoboo(30f), podoboo(36f),
            spikeTank(49f, 10), bombOmb(56f, 11), miniDragon(55f, 4.5f),
            podoboo(71f), podoboo(78f),
            fireImp(90f), spikeTank(96f, 11), miniDragon(100f, 4.5f),
            bombOmb(114f), podoboo(123f), podoboo(131f),
            fireImp(144f, 9), spikeTank(150f, 9), miniDragon(156f, 4.5f),
            podoboo(167f), fireImp(177f)
        )

        val fireBars = mutableListOf(
            FireBar(34f * TILE_SIZE + 8f, 10f * TILE_SIZE + 8f, count = 5, angularSpeed = 1.9f),
            FireBar(74f * TILE_SIZE + 8f, 9f * TILE_SIZE + 8f, count = 6, angularSpeed = -2.1f),
            FireBar(127f * TILE_SIZE + 8f, 10f * TILE_SIZE + 8f, count = 5, angularSpeed = 2.2f),
            FireBar(168f * TILE_SIZE + 8f, 11f * TILE_SIZE + 8f, count = 5, angularSpeed = -2.0f)
        )

        val tnt = mutableListOf(
            TntCrate(nextId(), 51f * TILE_SIZE, 11f * TILE_SIZE),
            TntCrate(nextId(), 53f * TILE_SIZE, 11f * TILE_SIZE),
            TntCrate(nextId(), 101f * TILE_SIZE, 12f * TILE_SIZE),
            TntCrate(nextId(), 146f * TILE_SIZE, 10f * TILE_SIZE)
        )

        val platforms = mutableListOf(
            MovingPlatform(42f * TILE_SIZE, 9f * TILE_SIZE, 38f, 8f, startX = 41f * TILE_SIZE, startY = 9f * TILE_SIZE, endX = 46f * TILE_SIZE, endY = 7f * TILE_SIZE, speed = 30f),
            MovingPlatform(135f * TILE_SIZE, 8f * TILE_SIZE, 38f, 8f, startX = 132f * TILE_SIZE, startY = 8f * TILE_SIZE, endX = 140f * TILE_SIZE, endY = 8f * TILE_SIZE, speed = 36f)
        )

        val items = mutableListOf<ItemEntity>()
        placeCoinArc(items, 29, 6, 8f, 2f)
        placeCoinArc(items, 70, 6, 6.5f, 2f)
        placeCoinArc(items, 122, 6, 7.5f, 2f)

        return LevelDefinition(
            world = 4, stage = 1, flatStageIndex = 9,
            name = "WORLD 4-1", persianTitle = "مرحله ۴-۱: دره گدازه و پل‌های انفجاری",
            timeLimit = 430,
            mainArea = LevelArea(
                widthTiles = w, theme = LevelTheme.FIRE_LAND, weather = WeatherType.ASH_EMBERS,
                grid = grid, enemies = enemies, items = items,
                platforms = platforms, fireBars = fireBars,
                bouncePads = mutableListOf(BouncePad(43f * TILE_SIZE, 12f * TILE_SIZE - 12f)),
                tntCrates = tnt,
                scenery = buildThemeScenery(LevelTheme.FIRE_LAND, w, castleTileX = 202),
                spawnX = 40f, spawnY = 180f,
                flagpoleX = 195f * TILE_SIZE, castleDoorX = 204f * TILE_SIZE
            ),
            subArea = buildSecretCellarSubArea(LevelTheme.FIRE_LAND, 59f * TILE_SIZE, 132f, BlockContent.EXPLOSIVE_MUSHROOM, hasTrap = true)
        )
    }

    fun buildWorld4_2FireBoss(): LevelDefinition {
        val w = 148
        val grid = emptyGrid(w)
        // Tight descending furnace gauntlet straight into Fire Giant's lava hearth
        fillGround(grid, 0, 18, 9, TileType.CASTLE_BRICK)
        placeLavaPool(grid, 19, 25, 13)
        fillGround(grid, 26, 40, 10, TileType.CASTLE_BRICK)
        placeLavaPool(grid, 41, 49, 13)
        fillGround(grid, 50, 66, 11, TileType.CASTLE_BRICK)
        placeLavaPool(grid, 67, 75, 13)
        fillGround(grid, 76, w - 1, 13, TileType.CASTLE_BRICK)

        // Low iron ceiling creating intense claustrophobic furnace corridor
        placeRow(grid, 12, 74, 2, TileType.CASTLE_BRICK)
        placeRow(grid, 20, 24, 9, TileType.BRIDGE)
        placeRow(grid, 42, 48, 10, TileType.BRIDGE)
        placeRow(grid, 68, 74, 11, TileType.BRIDGE)

        // Boss chamber walls & floating ember ledges
        for (y in 2..9) grid[86][y] = TileCell(TileType.CASTLE_BRICK)
        for (y in 2..9) grid[128][y] = TileCell(TileType.CASTLE_BRICK)
        placeRow(grid, 94, 100, 9, TileType.BRIDGE)
        placeRow(grid, 114, 120, 9, TileType.BRIDGE)

        grid[10][5] = TileCell(TileType.QUESTION, BlockContent.POWER_UP, 1)
        grid[33][6] = TileCell(TileType.QUESTION, BlockContent.WEAPON_CRATE, 1)
        grid[58][7] = TileCell(TileType.QUESTION, BlockContent.HEALTH_HEART, 1)
        grid[82][9] = TileCell(TileType.QUESTION, BlockContent.AMMO_CRATE, 1)

        placeCheckpoint(grid, 79, 13)
        placeFlagpole(grid, 136, 13)

        val bossId = nextId()
        val boss = worldBoss(bossId, EnemyType.FIRE_GIANT, 108f, 90f, 124f, hp = 20, title = "باس فصل ۴: غول کوره آتشفشان")
        val enemies = mutableListOf(
            podoboo(22f), fireImp(31f, 8), spikeTank(36f, 8),
            podoboo(45f), miniDragon(54f, 5.5f), bombOmb(61f, 10),
            podoboo(71f), fireImp(83f),
            boss
        )

        val fireBars = mutableListOf(
            FireBar(22f * TILE_SIZE + 8f, 9f * TILE_SIZE + 8f, count = 5, angularSpeed = 2.4f),
            FireBar(45f * TILE_SIZE + 8f, 10f * TILE_SIZE + 8f, count = 5, angularSpeed = -2.4f),
            FireBar(71f * TILE_SIZE + 8f, 11f * TILE_SIZE + 8f, count = 6, angularSpeed = 2.6f)
        )
        val tnt = mutableListOf(
            TntCrate(nextId(), 30f * TILE_SIZE, 9f * TILE_SIZE),
            TntCrate(nextId(), 57f * TILE_SIZE, 10f * TILE_SIZE),
            TntCrate(nextId(), 107f * TILE_SIZE, 12f * TILE_SIZE)
        )
        val items = mutableListOf<ItemEntity>()
        placeCoinArc(items, 20, 4, 7f, 1.2f)
        placeCoinArc(items, 42, 5, 8f, 1.4f)

        return LevelDefinition(
            world = 4, stage = 2, flatStageIndex = 10,
            name = "WORLD 4-2", persianTitle = "مرحله ۴-۲: کوره آتشین و تالار غول",
            timeLimit = 360,
            mainArea = LevelArea(
                widthTiles = w, theme = LevelTheme.FIRE_LAND, weather = WeatherType.ASH_EMBERS,
                grid = grid, enemies = enemies, items = items,
                platforms = mutableListOf(), fireBars = fireBars,
                bouncePads = mutableListOf(BouncePad(90f * TILE_SIZE, 13f * TILE_SIZE - 12f)),
                tntCrates = tnt,
                scenery = buildThemeScenery(LevelTheme.FIRE_LAND, w, castleTileX = 140),
                spawnX = 40f, spawnY = 112f,
                flagpoleX = 136f * TILE_SIZE, castleDoorX = 142f * TILE_SIZE,
                bossId = bossId, bossArenaStopX = 126f * TILE_SIZE
            )
        )
    }

    // =========================================================================
    // WORLD 5 — DESERT & RUINS (Pyramids, Quicksand, Bone Spikes, Sand Conveyors)
    // Shared enemies: SNIPER_SHYGUY, STONE_GOLEM, SHIELD_KNIGHT, ARMORED_KOOPA, MIMIC_CLONE
    // =========================================================================

    fun buildWorld5_1Desert(): LevelDefinition {
        val w = 198
        val grid = emptyGrid(w)
        fillGround(grid, 0, 28, 13, TileType.SAND_BLOCK)
        placeQuicksandPool(grid, 29, 39, 13)
        fillGround(grid, 40, 68, 13, TileType.SAND_BLOCK)
        placeQuicksandPool(grid, 69, 82, 13)
        fillGround(grid, 83, 122, 13, TileType.SAND_BLOCK)
        placeQuicksandPool(grid, 123, 136, 13)
        fillGround(grid, 137, 160, 13, TileType.SAND_BLOCK)
        placeQuicksandPool(grid, 161, 169, 13)
        fillGround(grid, 170, w - 1, 13, TileType.SAND_BLOCK)

        // Iconic stepped pyramid climbs & sniper watchtowers
        placeStairUp(grid, 16, 4, 13)
        placeStairDown(grid, 20, 4, 13)
        placeStairUp(grid, 44, 5, 13)
        placeStairDown(grid, 49, 5, 13)
        placeRow(grid, 60, 64, 8, TileType.SAND_BLOCK) // Sniper perch
        placeRow(grid, 102, 114, 9, TileType.SAND_BLOCK) // Tomb terrace
        placeStairUp(grid, 140, 6, 13)
        placeStairDown(grid, 146, 6, 13)

        // Pyramid spikes flanking steps
        placeSpikes(grid, 55, 58, 12)
        placeSpikes(grid, 87, 90, 12)
        placeSpikes(grid, 153, 156, 12)

        // Secret Pharaoh tomb pipe
        placePipe(grid, 107, 3, 9, WarpTarget(toSubArea = true, destX = 2.5f * TILE_SIZE, destY = 10f * TILE_SIZE))

        grid[12][9] = TileCell(TileType.QUESTION, BlockContent.POWER_UP, 1)
        grid[48][4] = TileCell(TileType.QUESTION, BlockContent.WIND_FLOWER, 1)
        grid[62][4] = TileCell(TileType.QUESTION, BlockContent.WEAPON_CRATE, 1)
        grid[111][5] = TileCell(TileType.QUESTION, BlockContent.REVIVAL_TOTEM, 1)
        grid[145][3] = TileCell(TileType.QUESTION, BlockContent.ARMOR_MUSHROOM, 1)

        placeCheckpoint(grid, 98, 13)
        placeFlagpole(grid, 182, 13)

        val enemies = mutableListOf(
            armoredKoopa(25f), sniperShyGuy(48f, 7),
            shieldKnight(54f), sniperShyGuy(62f, 6),
            stoneGolem(85f, 10), mimicClone(94f),
            sniperShyGuy(104f, 7), armoredKoopa(115f),
            shieldKnight(138f), stoneGolem(149f, 10),
            mimicClone(157f), sniperShyGuy(172f)
        )

        val platforms = mutableListOf(
            MovingPlatform(31f * TILE_SIZE, 10f * TILE_SIZE, 40f, 8f, startX = 29f * TILE_SIZE, startY = 10f * TILE_SIZE, endX = 39f * TILE_SIZE, endY = 10f * TILE_SIZE, speed = 38f),
            MovingPlatform(71f * TILE_SIZE, 9.5f * TILE_SIZE, 40f, 8f, startX = 69f * TILE_SIZE, startY = 9.5f * TILE_SIZE, endX = 82f * TILE_SIZE, endY = 9.5f * TILE_SIZE, speed = 42f),
            MovingPlatform(125f * TILE_SIZE, 10f * TILE_SIZE, 40f, 8f, startX = 123f * TILE_SIZE, startY = 10f * TILE_SIZE, endX = 135f * TILE_SIZE, endY = 10f * TILE_SIZE, speed = 40f)
        )
        val conveyorZones = mutableListOf(
            ConveyorZone(102f * TILE_SIZE, 9f * TILE_SIZE, 12f * TILE_SIZE, -42f),
            ConveyorZone(161f * TILE_SIZE, 11f * TILE_SIZE, 8f * TILE_SIZE, 48f)
        )
        val fallingPlatforms = mutableListOf(
            FallingPlatform(34f * TILE_SIZE, 8f * TILE_SIZE, width = 32f),
            FallingPlatform(75f * TILE_SIZE, 7.5f * TILE_SIZE, width = 32f),
            FallingPlatform(129f * TILE_SIZE, 8f * TILE_SIZE, width = 32f)
        )
        val items = mutableListOf<ItemEntity>()
        placeCoinArc(items, 29, 6, 8f, 1.8f)
        placeCoinArc(items, 71, 7, 7.5f, 2f)
        placeCoinArc(items, 124, 6, 8f, 1.8f)

        return LevelDefinition(
            world = 5, stage = 1, flatStageIndex = 11,
            name = "WORLD 5-1", persianTitle = "مرحله ۵-۱: اهرام شن‌روان و دیدبانان صحرا",
            timeLimit = 430,
            mainArea = LevelArea(
                widthTiles = w, theme = LevelTheme.DESERT, weather = WeatherType.SANDSTORM,
                grid = grid, enemies = enemies, items = items,
                platforms = platforms, fireBars = mutableListOf(),
                fallingPlatforms = fallingPlatforms, conveyorZones = conveyorZones,
                bouncePads = mutableListOf(BouncePad(43f * TILE_SIZE, 13f * TILE_SIZE - 12f)),
                scenery = buildThemeScenery(LevelTheme.DESERT, w, castleTileX = 190),
                spawnX = 40f, spawnY = 180f,
                flagpoleX = 182f * TILE_SIZE, castleDoorX = 192f * TILE_SIZE
            ),
            subArea = buildSecretCellarSubArea(LevelTheme.DESERT, 108f * TILE_SIZE, 88f, BlockContent.MYTHIC_RELIC, hasTrap = true)
        )
    }

    fun buildWorld5_2DesertBoss(): LevelDefinition {
        val w = 144
        val grid = emptyGrid(w)
        // Ultra-fast opposing sand-conveyor canyon rush into Stone Guardian tomb
        fillGround(grid, 0, 20, 13, TileType.SAND_BLOCK)
        placeQuicksandPool(grid, 21, 33, 13)
        fillGround(grid, 34, 52, 13, TileType.SAND_BLOCK)
        placeQuicksandPool(grid, 53, 67, 13)
        fillGround(grid, 68, w - 1, 13, TileType.SAND_BLOCK)

        // Raised conveyor decks & crumbling stone slabs
        placeRow(grid, 22, 32, 10, TileType.SAND_BLOCK)
        placeRow(grid, 38, 48, 9, TileType.SAND_BLOCK)
        placeRow(grid, 54, 65, 10, TileType.SAND_BLOCK)
        placeSpikes(grid, 42, 44, 12)
        placeSpikes(grid, 72, 74, 12)

        // Pyramid boss chamber
        for (y in 4..10) grid[82][y] = TileCell(TileType.SAND_BLOCK)
        for (y in 4..10) grid[122][y] = TileCell(TileType.SAND_BLOCK)
        placeRow(grid, 92, 98, 9, TileType.SAND_BLOCK)
        placeRow(grid, 108, 114, 9, TileType.SAND_BLOCK)

        grid[11][9] = TileCell(TileType.QUESTION, BlockContent.POWER_UP, 1)
        grid[43][5] = TileCell(TileType.QUESTION, BlockContent.WEAPON_CRATE, 1)
        grid[78][9] = TileCell(TileType.QUESTION, BlockContent.HEALTH_HEART, 1)
        grid[103][5] = TileCell(TileType.QUESTION, BlockContent.AMMO_CRATE, 1)

        placeCheckpoint(grid, 76, 13)
        placeFlagpole(grid, 132, 13)

        val bossId = nextId()
        val boss = worldBoss(bossId, EnemyType.STONE_GUARDIAN, 104f, 86f, 118f, hp = 22, title = "باس فصل ۵: نگهبان سنگی فرعون")
        val enemies = mutableListOf(
            shieldKnight(16f), sniperShyGuy(27f, 8),
            stoneGolem(37f, 10), mimicClone(46f, 7),
            sniperShyGuy(59f, 8), armoredKoopa(64f, 8),
            shieldKnight(70f), boss
        )

        val conveyorZones = mutableListOf(
            ConveyorZone(22f * TILE_SIZE, 10f * TILE_SIZE, 10f * TILE_SIZE, 52f),
            ConveyorZone(38f * TILE_SIZE, 9f * TILE_SIZE, 10f * TILE_SIZE, -52f),
            ConveyorZone(54f * TILE_SIZE, 10f * TILE_SIZE, 11f * TILE_SIZE, 58f)
        )
        val fallingPlatforms = mutableListOf(
            FallingPlatform(34f * TILE_SIZE, 11f * TILE_SIZE, width = 32f),
            FallingPlatform(51f * TILE_SIZE, 11f * TILE_SIZE, width = 32f),
            FallingPlatform(67f * TILE_SIZE, 11f * TILE_SIZE, width = 32f)
        )
        val items = mutableListOf<ItemEntity>()
        placeCoinArc(items, 23, 6, 8f, 1.5f)
        placeCoinArc(items, 55, 6, 8f, 1.5f)

        return LevelDefinition(
            world = 5, stage = 2, flatStageIndex = 12,
            name = "WORLD 5-2", persianTitle = "مرحله ۵-۲: تنگه نوارهای شنی و آرامگاه",
            timeLimit = 360,
            mainArea = LevelArea(
                widthTiles = w, theme = LevelTheme.DESERT, weather = WeatherType.SANDSTORM,
                grid = grid, enemies = enemies, items = items,
                platforms = mutableListOf(), fireBars = mutableListOf(),
                fallingPlatforms = fallingPlatforms, conveyorZones = conveyorZones,
                bouncePads = mutableListOf(BouncePad(88f * TILE_SIZE, 13f * TILE_SIZE - 12f)),
                scenery = buildThemeScenery(LevelTheme.DESERT, w, castleTileX = 136),
                spawnX = 40f, spawnY = 180f,
                flagpoleX = 132f * TILE_SIZE, castleDoorX = 138f * TILE_SIZE,
                bossId = bossId, bossArenaStopX = 120f * TILE_SIZE
            )
        )
    }

    private fun placeWall(grid: Array<Array<TileCell>>, x: Int, topRow: Int, bottomRow: Int, tileType: TileType) =
        LevelBuilderHelpers.placeWall(grid, x, topRow, bottomRow, tileType)
}
