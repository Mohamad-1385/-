package com.example.game.levels

import com.example.game.levels.LevelBuilderHelpers.bombOmb
import com.example.game.levels.LevelBuilderHelpers.buildOverworldScenery
import com.example.game.levels.LevelBuilderHelpers.buzzy
import com.example.game.levels.LevelBuilderHelpers.coin
import com.example.game.levels.LevelBuilderHelpers.dragonBoss
import com.example.game.levels.LevelBuilderHelpers.emptyGrid
import com.example.game.levels.LevelBuilderHelpers.fillGround
import com.example.game.levels.LevelBuilderHelpers.flyingTurtleBoss
import com.example.game.levels.LevelBuilderHelpers.goomba
import com.example.game.levels.LevelBuilderHelpers.goombaKnight
import com.example.game.levels.LevelBuilderHelpers.hammerBro
import com.example.game.levels.LevelBuilderHelpers.koopa
import com.example.game.levels.LevelBuilderHelpers.magikoopa
import com.example.game.levels.LevelBuilderHelpers.megaBeetle
import com.example.game.levels.LevelBuilderHelpers.mushroomBoss
import com.example.game.levels.LevelBuilderHelpers.nextId
import com.example.game.levels.LevelBuilderHelpers.piranha
import com.example.game.levels.LevelBuilderHelpers.placeCheckpoint
import com.example.game.levels.LevelBuilderHelpers.placeFlagpole
import com.example.game.levels.LevelBuilderHelpers.placePipe
import com.example.game.levels.LevelBuilderHelpers.placeStairDown
import com.example.game.levels.LevelBuilderHelpers.placeStairUp
import com.example.game.levels.LevelBuilderHelpers.placeTreePlatform
import com.example.game.levels.LevelBuilderHelpers.podoboo
import com.example.game.levels.LevelBuilderHelpers.skyCaptain
import com.example.game.levels.LevelBuilderHelpers.turtleBoss
import com.example.game.model.*

internal object ClassicLevels {

    fun buildWorld1Stage(stage: Int): LevelDefinition = when (stage.coerceIn(1, CLASSIC_STAGE_COUNT)) {
        1 -> buildWorld1_1()
        2 -> buildWorld1_2()
        3 -> buildWorld1_3()
        else -> buildWorld1_4()
    }

    private fun buildWorld1_1(): LevelDefinition {
        val w = 244
        val grid = emptyGrid(w)

        fillGround(grid, 0, 68)
        fillGround(grid, 71, 85)
        fillGround(grid, 89, 152)
        fillGround(grid, 155, w - 1)

        grid[16][9] = TileCell(TileType.QUESTION, BlockContent.COIN)
        grid[20][9] = TileCell(TileType.BRICK)
        grid[21][9] = TileCell(TileType.QUESTION, BlockContent.POWER_UP)
        grid[22][9] = TileCell(TileType.BRICK)
        grid[23][9] = TileCell(TileType.QUESTION, BlockContent.COIN)
        grid[24][9] = TileCell(TileType.BRICK)
        grid[22][5] = TileCell(TileType.QUESTION, BlockContent.COIN)

        placePipe(grid, 28, 2)
        placePipe(grid, 38, 3)
        placePipe(grid, 46, 4)
        placePipe(grid, 57, 4, warpTarget = WarpTarget(toSubArea = true, destX = 32f, destY = 48f))

        grid[64][8] = TileCell(TileType.INVISIBLE_1UP, BlockContent.ONE_UP)

        grid[77][9] = TileCell(TileType.BRICK)
        grid[78][9] = TileCell(TileType.QUESTION, BlockContent.POWER_UP)
        grid[79][9] = TileCell(TileType.BRICK)
        for (x in 80..87) grid[x][5] = TileCell(TileType.BRICK)

        for (x in 91..93) grid[x][5] = TileCell(TileType.BRICK)
        grid[94][5] = TileCell(TileType.QUESTION, BlockContent.POWER_UP)
        grid[94][9] = TileCell(TileType.BRICK, BlockContent.MULTI_COIN, hitsRemaining = 6)

        grid[100][9] = TileCell(TileType.BRICK)
        grid[101][9] = TileCell(TileType.BRICK, BlockContent.STAR)

        grid[106][9] = TileCell(TileType.QUESTION, BlockContent.COIN)
        grid[109][9] = TileCell(TileType.QUESTION, BlockContent.COIN)
        grid[109][5] = TileCell(TileType.QUESTION, BlockContent.POWER_UP)
        grid[112][9] = TileCell(TileType.QUESTION, BlockContent.COIN)

        // Mid-stage Checkpoint + Yoshi Egg + Weapon Crate
        placeCheckpoint(grid, 117)
        grid[118][9] = TileCell(TileType.QUESTION, BlockContent.SHIELD)
        grid[120][9] = TileCell(TileType.QUESTION, BlockContent.YOSHI_EGG)
        for (x in 121..123) grid[x][5] = TileCell(TileType.BRICK)
        grid[128][5] = TileCell(TileType.BRICK)
        grid[129][5] = TileCell(TileType.QUESTION, BlockContent.COIN)
        grid[130][5] = TileCell(TileType.QUESTION, BlockContent.COIN)
        grid[131][5] = TileCell(TileType.BRICK)
        grid[129][9] = TileCell(TileType.BRICK)
        grid[130][9] = TileCell(TileType.BRICK)

        placeStairUp(grid, 134, 4)
        placeStairDown(grid, 140, 4)
        placeStairUp(grid, 148, 4)
        for (y in 9..12) grid[152][y] = TileCell(TileType.HARD_BLOCK)
        placeStairDown(grid, 155, 4)

        placePipe(grid, 163, 2)
        grid[168][9] = TileCell(TileType.BRICK)
        grid[169][9] = TileCell(TileType.BRICK)
        grid[170][9] = TileCell(TileType.QUESTION, BlockContent.POWER_UP)
        grid[171][9] = TileCell(TileType.BRICK)
        placePipe(grid, 179, 2)

        grid[188][9] = TileCell(TileType.QUESTION, BlockContent.POWER_UP)
        grid[195][8] = TileCell(TileType.BRICK)
        grid[196][8] = TileCell(TileType.QUESTION, BlockContent.HEALTH_HEART)
        grid[197][8] = TileCell(TileType.BRICK)
        grid[186][12] = TileCell(TileType.HARD_BLOCK)
        grid[218][11] = TileCell(TileType.HARD_BLOCK)
        grid[218][12] = TileCell(TileType.HARD_BLOCK)

        placeFlagpole(grid, 226)

        val miniBossId = nextId()
        val bossId = nextId()
        val enemies = mutableListOf(
            goomba(22f), goomba(40f), piranha(46.5f, 9f),
            goomba(51f), bombOmb(54f),
            goomba(80f, yTile = 4), goomba(82f, yTile = 4),
            goomba(97f), hammerBro(103f), koopa(107f, EnemyType.GREEN_KOOPA),
            goombaKnight(miniBossId, xTile = 115f, minXTile = 104f, maxXTile = 126f, hp = 5),
            goomba(125f), bombOmb(143f), goomba(174f), koopa(177f, EnemyType.RED_KOOPA),
            mushroomBoss(bossId, xTile = 207f, minXTile = 187.5f, maxXTile = 216f, hp = 10, title = "باس ۱: قارچ غول‌پیکر سنگ‌انداز")
        )

        val bouncePads = mutableListOf(
            BouncePad(x = 68f * TILE_SIZE, y = 13f * TILE_SIZE - 12f),
            BouncePad(x = 160f * TILE_SIZE, y = 13f * TILE_SIZE - 12f)
        )
        val fallingPlatforms = mutableListOf(
            FallingPlatform(x = 86f * TILE_SIZE, y = 9.5f * TILE_SIZE, width = 32f),
            FallingPlatform(x = 152.5f * TILE_SIZE, y = 9.5f * TILE_SIZE, width = 32f)
        )
        val tntCrates = mutableListOf(
            TntCrate(nextId(), x = 52f * TILE_SIZE, y = 12f * TILE_SIZE),
            TntCrate(nextId(), x = 113f * TILE_SIZE, y = 12f * TILE_SIZE),
            TntCrate(nextId(), x = 199f * TILE_SIZE, y = 12f * TILE_SIZE)
        )

        val mainArea = LevelArea(
            widthTiles = w,
            theme = LevelTheme.OVERWORLD,
            weather = WeatherType.CLEAR,
            grid = grid,
            enemies = enemies,
            items = mutableListOf(),
            platforms = mutableListOf(),
            fireBars = mutableListOf(),
            bouncePads = bouncePads,
            fallingPlatforms = fallingPlatforms,
            tntCrates = tntCrates,
            scenery = buildOverworldScenery(w, castleTileX = 230),
            spawnX = 40f,
            spawnY = 192f,
            flagpoleX = 226f * TILE_SIZE,
            castleDoorX = 232f * TILE_SIZE,
            bossId = bossId,
            bossArenaStopX = 218f * TILE_SIZE
        )

        val subGrid = emptyGrid(20)
        fillGround(subGrid, 0, 19)
        for (y in 0..12) subGrid[0][y] = TileCell(TileType.BRICK)
        for (x in 4..12) subGrid[x][2] = TileCell(TileType.BRICK)
        for (x in 4..10) for (y in 10..12) subGrid[x][y] = TileCell(TileType.BRICK)
        for (y in 2..10) subGrid[17][y] = TileCell(TileType.PIPE_BL)
        for (y in 2..10) subGrid[18][y] = TileCell(TileType.PIPE_BR)
        subGrid[16][11] = TileCell(TileType.PIPE_TL, warpTarget = WarpTarget(false, 163.5f * TILE_SIZE, 152f))
        subGrid[16][12] = TileCell(TileType.PIPE_BL, warpTarget = WarpTarget(false, 163.5f * TILE_SIZE, 152f))

        val subCoins = mutableListOf<ItemEntity>()
        for (x in 4..10) {
            subCoins += coin(x.toFloat(), 5f)
            subCoins += coin(x.toFloat(), 7f)
        }
        for (x in 5..9) subCoins += coin(x.toFloat(), 9f)

        val subArea = LevelArea(
            widthTiles = 20,
            theme = LevelTheme.UNDERGROUND,
            grid = subGrid,
            enemies = mutableListOf(),
            items = subCoins,
            platforms = mutableListOf(),
            fireBars = mutableListOf(),
            scenery = emptyList(),
            spawnX = 32f,
            spawnY = 48f
        )

        return LevelDefinition(
            world = 1, stage = 1, flatStageIndex = 1,
            name = "WORLD 1-1", persianTitle = "مرحله ۱-۱: دشت کلاسیک قارچ‌ها",
            timeLimit = 400, mainArea = mainArea, subArea = subArea
        )
    }

    private fun buildWorld1_2(): LevelDefinition {
        val w = 232
        val grid = emptyGrid(w)

        fillGround(grid, 0, 79)
        fillGround(grid, 83, 118)
        fillGround(grid, 121, 137)
        fillGround(grid, 160, w - 1)

        for (x in 6..164) grid[x][2] = TileCell(TileType.BRICK)
        for (y in 0..12) grid[0][y] = TileCell(TileType.BRICK)

        grid[10][9] = TileCell(TileType.QUESTION, BlockContent.POWER_UP)
        grid[11][9] = TileCell(TileType.QUESTION, BlockContent.COIN)
        grid[12][9] = TileCell(TileType.QUESTION, BlockContent.COIN)
        grid[13][9] = TileCell(TileType.QUESTION, BlockContent.SHIELD)
        grid[14][9] = TileCell(TileType.QUESTION, BlockContent.COIN)

        for (i in 0..4) {
            val x = 17 + i * 2
            val h = (i % 3) + 1
            for (row in 13 - h until 13) grid[x][row] = TileCell(TileType.HARD_BLOCK)
        }
        for (x in 29..32) grid[x][9] = TileCell(TileType.BRICK)
        grid[30][9] = TileCell(TileType.BRICK, BlockContent.MULTI_COIN, hitsRemaining = 6)
        grid[39][9] = TileCell(TileType.BRICK)
        grid[40][9] = TileCell(TileType.BRICK)
        grid[40][5] = TileCell(TileType.BRICK)
        grid[41][5] = TileCell(TileType.BRICK)
        grid[44][9] = TileCell(TileType.BRICK, BlockContent.STAR)

        for (x in 52..57) {
            grid[x][5] = TileCell(TileType.BRICK)
            grid[x][9] = TileCell(TileType.BRICK)
        }
        grid[58][9] = TileCell(TileType.BRICK, BlockContent.POWER_UP)

        for (x in 67..74) grid[x][9] = TileCell(TileType.BRICK)
        for (x in 72..78) grid[x][5] = TileCell(TileType.BRICK)
        grid[76][5] = TileCell(TileType.QUESTION, BlockContent.WEAPON_CRATE)

        placeCheckpoint(grid, 98)
        placePipe(grid, 102, 3)
        placePipe(grid, 108, 4)
        placePipe(grid, 114, 2)

        for (x in 122..132) grid[x][9] = TileCell(TileType.BRICK)
        grid[126][5] = TileCell(TileType.QUESTION, BlockContent.POWER_UP)

        placeStairUp(grid, 166, 6)
        grid[169][9] = TileCell(TileType.QUESTION, BlockContent.POWER_UP)
        for (y in 7..12) grid[172][y] = TileCell(TileType.HARD_BLOCK)

        grid[176][11] = TileCell(TileType.HARD_BLOCK)
        grid[176][12] = TileCell(TileType.HARD_BLOCK)
        grid[180][8] = TileCell(TileType.QUESTION, BlockContent.POWER_UP)
        grid[189][8] = TileCell(TileType.QUESTION, BlockContent.SHIELD)
        grid[204][11] = TileCell(TileType.HARD_BLOCK)
        grid[204][12] = TileCell(TileType.HARD_BLOCK)

        placeFlagpole(grid, 214)

        val miniBossId = nextId()
        val bossId = nextId()
        val enemies = mutableListOf(
            goomba(15f), goomba(16.5f),
            koopa(35f, EnemyType.GREEN_KOOPA), koopa(48f, EnemyType.RED_KOOPA),
            buzzy(62f), buzzy(65f), bombOmb(70f), goomba(73f, yTile = 8),
            megaBeetle(miniBossId, xTile = 92f, minXTile = 84f, maxXTile = 100f, hp = 6),
            piranha(102.5f, 10f), piranha(108.5f, 9f), piranha(114.5f, 11f),
            hammerBro(125f, yTile = 8), buzzy(129f, yTile = 8), koopa(163f, EnemyType.GREEN_KOOPA),
            turtleBoss(bossId, xTile = 194f, minXTile = 177.5f, maxXTile = 202f, hp = 10, title = "باس ۲: لاکپشت غول‌پیکر یورش‌بر")
        )

        val platforms = mutableListOf(
            MovingPlatform(139f * TILE_SIZE, 11f * TILE_SIZE, 48f, startX = 139f * TILE_SIZE, startY = 12f * TILE_SIZE, endX = 139f * TILE_SIZE, endY = 5f * TILE_SIZE, speed = 38f),
            MovingPlatform(148f * TILE_SIZE, 7f * TILE_SIZE, 48f, startX = 148f * TILE_SIZE, startY = 5f * TILE_SIZE, endX = 148f * TILE_SIZE, endY = 12f * TILE_SIZE, speed = 42f),
            MovingPlatform(154f * TILE_SIZE, 9f * TILE_SIZE, 48f, startX = 154f * TILE_SIZE, startY = 11f * TILE_SIZE, endX = 154f * TILE_SIZE, endY = 6f * TILE_SIZE, speed = 45f)
        )
        val conveyorZones = mutableListOf(
            ConveyorZone(53f * TILE_SIZE, 13f * TILE_SIZE, 6f * TILE_SIZE, 38f),
            ConveyorZone(123f * TILE_SIZE, 13f * TILE_SIZE, 6f * TILE_SIZE, -36f)
        )
        val bouncePads = mutableListOf(BouncePad(78f * TILE_SIZE, 13f * TILE_SIZE - 12f))
        val tntCrates = mutableListOf(
            TntCrate(nextId(), 64f * TILE_SIZE, 12f * TILE_SIZE),
            TntCrate(nextId(), 186f * TILE_SIZE, 12f * TILE_SIZE)
        )
        val scenery = buildOverworldScenery(w, castleTileX = 218).filter { it.tileX >= 166 }

        return LevelDefinition(
            world = 1, stage = 2, flatStageIndex = 2,
            name = "WORLD 1-2", persianTitle = "مرحله ۱-۲: غارهای زیرزمینی",
            timeLimit = 420,
            mainArea = LevelArea(
                widthTiles = w, theme = LevelTheme.UNDERGROUND, grid = grid, enemies = enemies,
                items = mutableListOf(), platforms = platforms, fireBars = mutableListOf(),
                bouncePads = bouncePads, conveyorZones = conveyorZones, tntCrates = tntCrates,
                scenery = scenery, spawnX = 36f, spawnY = 192f,
                flagpoleX = 214f * TILE_SIZE, castleDoorX = 220f * TILE_SIZE,
                bossId = bossId, bossArenaStopX = 204f * TILE_SIZE
            )
        )
    }

    private fun buildWorld1_3(): LevelDefinition {
        val w = 198
        val grid = emptyGrid(w)

        fillGround(grid, 0, 17)
        fillGround(grid, 134, w - 1)

        placeTreePlatform(grid, 18, 8, 10)
        placeTreePlatform(grid, 29, 6, 8)
        grid[31][4] = TileCell(TileType.QUESTION, BlockContent.FLYING_LEAF)
        placeTreePlatform(grid, 38, 7, 10)
        placeTreePlatform(grid, 48, 5, 8)
        grid[50][4] = TileCell(TileType.QUESTION, BlockContent.SHIELD)

        placeTreePlatform(grid, 58, 9, 9)
        placeTreePlatform(grid, 72, 6, 10)
        grid[74][6] = TileCell(TileType.QUESTION, BlockContent.POWER_UP)
        placeTreePlatform(grid, 90, 7, 10)
        placeCheckpoint(grid, 92, groundTopRow = 10)
        placeTreePlatform(grid, 102, 8, 8)
        grid[105][4] = TileCell(TileType.QUESTION, BlockContent.STAR)

        placeTreePlatform(grid, 115, 6, 10)
        grid[117][6] = TileCell(TileType.QUESTION, BlockContent.POWER_UP)

        grid[138][11] = TileCell(TileType.HARD_BLOCK)
        grid[138][12] = TileCell(TileType.HARD_BLOCK)
        grid[143][8] = TileCell(TileType.QUESTION, BlockContent.POWER_UP)
        grid[154][8] = TileCell(TileType.QUESTION, BlockContent.SHIELD)
        grid[170][11] = TileCell(TileType.HARD_BLOCK)
        grid[170][12] = TileCell(TileType.HARD_BLOCK)

        placeFlagpole(grid, 179)

        val miniBossId = nextId()
        val bossId = nextId()
        val enemies = mutableListOf(
            koopa(21f, EnemyType.RED_KOOPA, yTile = 9),
            goomba(31f, yTile = 7),
            koopa(41f, EnemyType.RED_KOOPA, yTile = 10),
            koopa(62f, EnemyType.PARATROOPA, yTile = 7),
            hammerBro(75f, yTile = 9),
            skyCaptain(miniBossId, xTile = 94f, minXTile = 88f, maxXTile = 108f, hp = 6),
            koopa(105f, EnemyType.PARATROOPA, yTile = 6),
            bombOmb(117f, yTile = 9),
            koopa(136f, EnemyType.GREEN_KOOPA),
            flyingTurtleBoss(bossId, xTile = 158f, minXTile = 140f, maxXTile = 168f, hp = 10, title = "باس ۳: لاکپشت پرنده نیزه‌انداز")
        )

        val platforms = mutableListOf(
            MovingPlatform(80f * TILE_SIZE, 10f * TILE_SIZE, 48f, startX = 79f * TILE_SIZE, startY = 10f * TILE_SIZE, endX = 87f * TILE_SIZE, endY = 10f * TILE_SIZE, speed = 42f),
            MovingPlatform(123f * TILE_SIZE, 10f * TILE_SIZE, 48f, startX = 122f * TILE_SIZE, startY = 11f * TILE_SIZE, endX = 130f * TILE_SIZE, endY = 7f * TILE_SIZE, speed = 45f)
        )
        val bouncePads = mutableListOf(
            BouncePad(24f * TILE_SIZE, 10f * TILE_SIZE - 12f),
            BouncePad(95f * TILE_SIZE, 10f * TILE_SIZE - 12f)
        )
        val fallingPlatforms = mutableListOf(
            FallingPlatform(54f * TILE_SIZE, 9.5f * TILE_SIZE, 32f),
            FallingPlatform(111f * TILE_SIZE, 9.5f * TILE_SIZE, 32f)
        )

        return LevelDefinition(
            world = 1, stage = 3, flatStageIndex = 3,
            name = "WORLD 1-3", persianTitle = "مرحله ۱-۳: آسمان درختی",
            timeLimit = 360,
            mainArea = LevelArea(
                widthTiles = w, theme = LevelTheme.ATHLETIC, weather = WeatherType.RAIN,
                grid = grid, enemies = enemies, items = mutableListOf(), platforms = platforms,
                fireBars = mutableListOf(), bouncePads = bouncePads, fallingPlatforms = fallingPlatforms,
                scenery = buildOverworldScenery(w, castleTileX = 183),
                spawnX = 36f, spawnY = 192f,
                flagpoleX = 179f * TILE_SIZE, castleDoorX = 185f * TILE_SIZE,
                bossId = bossId, bossArenaStopX = 170f * TILE_SIZE
            )
        )
    }

    private fun buildWorld1_4(): LevelDefinition {
        val w = 162
        val grid = emptyGrid(w)

        for (x in 0 until w) {
            grid[x][0] = TileCell(TileType.CASTLE_BRICK)
            grid[x][1] = TileCell(TileType.CASTLE_BRICK)
        }
        for (y in 2..12) grid[0][y] = TileCell(TileType.CASTLE_BRICK)

        fun castleFloor(startX: Int, endX: Int, topRow: Int = 12) {
            for (x in startX..endX) {
                for (y in topRow until WORLD_HEIGHT_TILES) grid[x][y] = TileCell(TileType.CASTLE_BRICK)
            }
        }
        fun lavaPit(startX: Int, endX: Int) {
            for (x in startX..endX) {
                grid[x][13] = TileCell(TileType.LAVA_TOP)
                grid[x][14] = TileCell(TileType.LAVA_BODY)
            }
        }

        castleFloor(0, 18, 12)
        lavaPit(19, 22)
        castleFloor(23, 39, 12)
        lavaPit(40, 44)
        castleFloor(45, 76, 12)
        lavaPit(77, 81)
        castleFloor(82, 117, 11)

        grid[30][8] = TileCell(TileType.QUESTION, BlockContent.POWER_UP)
        grid[29][11] = TileCell(TileType.USED_BLOCK)
        grid[52][9] = TileCell(TileType.USED_BLOCK)
        grid[64][9] = TileCell(TileType.USED_BLOCK)
        grid[92][7] = TileCell(TileType.USED_BLOCK)
        grid[104][9] = TileCell(TileType.USED_BLOCK)

        grid[49][8] = TileCell(TileType.QUESTION, BlockContent.SHIELD)
        placeCheckpoint(grid, 84, groundTopRow = 11)
        for (x in 55..61) grid[x][6] = TileCell(TileType.CASTLE_BRICK)
        grid[58][6] = TileCell(TileType.QUESTION, BlockContent.POWER_UP)
        for (x in 85..96) grid[x][10] = TileCell(TileType.CASTLE_BRICK)
        grid[88][6] = TileCell(TileType.QUESTION, BlockContent.POWER_UP)
        for (x in 98..110) grid[x][6] = TileCell(TileType.CASTLE_BRICK)
        grid[114][7] = TileCell(TileType.QUESTION, BlockContent.AMMO_CRATE)

        lavaPit(118, 142)
        for (x in 118..137) grid[x][9] = TileCell(TileType.BRIDGE)
        grid[138][8] = TileCell(TileType.AXE)
        grid[138][9] = TileCell(TileType.CASTLE_BRICK)
        castleFloor(143, w - 1, 12)
        for (y in 2..11) grid[w - 1][y] = TileCell(TileType.CASTLE_BRICK)

        val miniBossId = nextId()
        val dragonId = nextId()
        val enemies = mutableListOf(
            podoboo(20.5f), bombOmb(33f, yTile = 11), podoboo(42f),
            hammerBro(57f, yTile = 5),
            magikoopa(miniBossId, xTile = 70f, minXTile = 58f, maxXTile = 75f, hp = 7),
            podoboo(79f), buzzy(90f, yTile = 9),
            dragonBoss(dragonId, xTile = 130f, minXTile = 120f, maxXTile = 135f, hp = 12, title = "باس قلعه: اژدهای آتشین خشمگین")
        )

        val fireBars = mutableListOf(
            FireBar(29.5f * TILE_SIZE, 11.5f * TILE_SIZE, count = 5, angularSpeed = 2.0f, angle = 0f),
            FireBar(52.5f * TILE_SIZE, 9.5f * TILE_SIZE, count = 6, angularSpeed = -2.2f, angle = 1.2f),
            FireBar(64.5f * TILE_SIZE, 9.5f * TILE_SIZE, count = 6, angularSpeed = 2.2f, angle = 3.1f),
            FireBar(92.5f * TILE_SIZE, 7.5f * TILE_SIZE, count = 5, angularSpeed = -2.4f, angle = 0.5f),
            FireBar(104.5f * TILE_SIZE, 9.5f * TILE_SIZE, count = 6, angularSpeed = 2.1f, angle = 2.0f)
        )
        val fallingPlatforms = mutableListOf(
            FallingPlatform(19.5f * TILE_SIZE, 11.2f * TILE_SIZE, 32f),
            FallingPlatform(78f * TILE_SIZE, 11f * TILE_SIZE, 32f)
        )
        val conveyorZones = mutableListOf(ConveyorZone(84f * TILE_SIZE, 11f * TILE_SIZE, 10f * TILE_SIZE, 42f))
        val tntCrates = mutableListOf(
            TntCrate(nextId(), 61f * TILE_SIZE, 11f * TILE_SIZE),
            TntCrate(nextId(), 115f * TILE_SIZE, 10f * TILE_SIZE)
        )

        return LevelDefinition(
            world = 1, stage = 4, flatStageIndex = 4,
            name = "WORLD 1-4", persianTitle = "مرحله ۱-۴: قلعه اژدهای آتشین",
            timeLimit = 320,
            mainArea = LevelArea(
                widthTiles = w, theme = LevelTheme.CASTLE, weather = WeatherType.ASH_EMBERS,
                grid = grid, enemies = enemies, items = mutableListOf(),
                platforms = mutableListOf(), fireBars = fireBars,
                fallingPlatforms = fallingPlatforms, conveyorZones = conveyorZones, tntCrates = tntCrates,
                scenery = emptyList(), spawnX = 32f, spawnY = 176f,
                bridgeStartTileX = 118, bridgeEndTileX = 137, bridgeTileY = 9,
                bowserId = dragonId, bossId = dragonId, bossArenaStopX = 138f * TILE_SIZE
            )
        )
    }
}
