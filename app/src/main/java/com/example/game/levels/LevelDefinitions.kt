package com.example.game.levels

import com.example.game.model.*

object LevelDefinitions {

    private var nextEntityId = 1
    private fun nextId(): Int = nextEntityId++

    fun buildLevel(stage: Int): LevelDefinition {
        nextEntityId = 1
        return when (stage) {
            1 -> buildWorld1_1()
            2 -> buildWorld1_2()
            3 -> buildWorld1_3()
            else -> buildWorld1_4()
        }
    }

    private fun emptyGrid(width: Int, height: Int = WORLD_HEIGHT_TILES): Array<Array<TileCell>> {
        return Array(width) { Array(height) { TileCell() } }
    }

    private fun fillGround(
        grid: Array<Array<TileCell>>,
        startX: Int,
        endX: Int,
        topRow: Int = 13
    ) {
        for (x in startX..endX) {
            if (x in grid.indices) {
                for (y in topRow until WORLD_HEIGHT_TILES) {
                    grid[x][y] = TileCell(TileType.GROUND)
                }
            }
        }
    }

    private fun placePipe(
        grid: Array<Array<TileCell>>,
        x: Int,
        height: Int,
        groundTopRow: Int = 13,
        warpTarget: WarpTarget? = null
    ) {
        val topY = groundTopRow - height
        if (x !in grid.indices || x + 1 !in grid.indices) return
        if (topY < 0) return
        grid[x][topY] = TileCell(TileType.PIPE_TL, warpTarget = warpTarget)
        grid[x + 1][topY] = TileCell(TileType.PIPE_TR, warpTarget = warpTarget)
        for (y in (topY + 1) until groundTopRow) {
            grid[x][y] = TileCell(TileType.PIPE_BL)
            grid[x + 1][y] = TileCell(TileType.PIPE_BR)
        }
    }

    private fun placeStairUp(
        grid: Array<Array<TileCell>>,
        startX: Int,
        height: Int,
        groundTopRow: Int = 13
    ) {
        for (i in 0 until height) {
            val x = startX + i
            for (h in 0..i) {
                val y = groundTopRow - 1 - h
                if (x in grid.indices && y in 0 until WORLD_HEIGHT_TILES) {
                    grid[x][y] = TileCell(TileType.HARD_BLOCK)
                }
            }
        }
    }

    private fun placeStairDown(
        grid: Array<Array<TileCell>>,
        startX: Int,
        height: Int,
        groundTopRow: Int = 13
    ) {
        for (i in 0 until height) {
            val x = startX + i
            val colH = height - 1 - i
            for (h in 0..colH) {
                val y = groundTopRow - 1 - h
                if (x in grid.indices && y in 0 until WORLD_HEIGHT_TILES) {
                    grid[x][y] = TileCell(TileType.HARD_BLOCK)
                }
            }
        }
    }

    private fun placeTreePlatform(
        grid: Array<Array<TileCell>>,
        startX: Int,
        width: Int,
        y: Int
    ) {
        for (i in 0 until width) {
            val x = startX + i
            if (x !in grid.indices) continue
            val t = when (i) {
                0 -> TileType.TREE_TOP_LEFT
                width - 1 -> TileType.TREE_TOP_RIGHT
                else -> TileType.TREE_TOP_MID
            }
            grid[x][y] = TileCell(t)
            if (i > 0 && i < width - 1) {
                for (ty in (y + 1) until WORLD_HEIGHT_TILES) {
                    if (i == width / 2 || (width >= 6 && (i == 1 || i == width - 2))) {
                        grid[x][ty] = TileCell(TileType.TREE_TRUNK)
                    }
                }
            }
        }
    }

    private fun placeFlagpole(grid: Array<Array<TileCell>>, x: Int, groundTopRow: Int = 13) {
        grid[x][groundTopRow - 1] = TileCell(TileType.HARD_BLOCK)
        for (y in 3 until groundTopRow - 1) {
            grid[x][y] = TileCell(TileType.FLAGPOLE_POLE)
        }
        grid[x][2] = TileCell(TileType.FLAGPOLE_TOP)
    }

    // =========================================================================
    // WORLD 1-1: Iconic Overworld + Secret Underground Bonus Room
    // =========================================================================
    private fun buildWorld1_1(): LevelDefinition {
        val w = 216
        val grid = emptyGrid(w)

        // Ground with authentic 3 pits
        fillGround(grid, 0, 68)
        fillGround(grid, 71, 85)
        fillGround(grid, 89, 152)
        fillGround(grid, 155, w - 1)

        // Opening blocks
        grid[16][9] = TileCell(TileType.QUESTION, BlockContent.COIN)
        grid[20][9] = TileCell(TileType.BRICK)
        grid[21][9] = TileCell(TileType.QUESTION, BlockContent.POWER_UP)
        grid[22][9] = TileCell(TileType.BRICK)
        grid[23][9] = TileCell(TileType.QUESTION, BlockContent.COIN)
        grid[24][9] = TileCell(TileType.BRICK)
        grid[22][5] = TileCell(TileType.QUESTION, BlockContent.COIN)

        // 4 Pipes (4th pipe warps to secret coin room!)
        placePipe(grid, 28, 2)
        placePipe(grid, 38, 3)
        placePipe(grid, 46, 4)
        placePipe(
            grid,
            57,
            4,
            warpTarget = WarpTarget(toSubArea = true, destX = 32f, destY = 48f)
        )

        // Hidden 1-Up block before first pit
        grid[64][8] = TileCell(TileType.INVISIBLE_1UP, BlockContent.ONE_UP)

        // Mid section after Pit 1
        grid[77][9] = TileCell(TileType.BRICK)
        grid[78][9] = TileCell(TileType.QUESTION, BlockContent.POWER_UP)
        grid[79][9] = TileCell(TileType.BRICK)

        // High brick sky row across Pit 2
        for (x in 80..87) grid[x][5] = TileCell(TileType.BRICK)

        // After Pit 2
        for (x in 91..93) grid[x][5] = TileCell(TileType.BRICK)
        grid[94][5] = TileCell(TileType.QUESTION, BlockContent.POWER_UP)
        grid[94][9] = TileCell(TileType.BRICK, BlockContent.MULTI_COIN, hitsRemaining = 6)

        grid[100][9] = TileCell(TileType.BRICK)
        grid[101][9] = TileCell(TileType.BRICK, BlockContent.STAR) // Starman!

        grid[106][9] = TileCell(TileType.QUESTION, BlockContent.COIN)
        grid[109][9] = TileCell(TileType.QUESTION, BlockContent.COIN)
        grid[109][5] = TileCell(TileType.QUESTION, BlockContent.POWER_UP)
        grid[112][9] = TileCell(TileType.QUESTION, BlockContent.COIN)

        grid[118][9] = TileCell(TileType.BRICK)
        for (x in 121..123) grid[x][5] = TileCell(TileType.BRICK)
        grid[128][5] = TileCell(TileType.BRICK)
        grid[129][5] = TileCell(TileType.QUESTION, BlockContent.COIN)
        grid[130][5] = TileCell(TileType.QUESTION, BlockContent.COIN)
        grid[131][5] = TileCell(TileType.BRICK)
        grid[129][9] = TileCell(TileType.BRICK)
        grid[130][9] = TileCell(TileType.BRICK)

        // Pyramids & Pit 3
        placeStairUp(grid, 134, 4)
        placeStairDown(grid, 140, 4)
        placeStairUp(grid, 148, 4)
        for (y in 9..12) grid[152][y] = TileCell(TileType.HARD_BLOCK)
        placeStairDown(grid, 155, 4)

        // Exit pipe from bonus room + final blocks
        placePipe(grid, 163, 2)
        grid[168][9] = TileCell(TileType.BRICK)
        grid[169][9] = TileCell(TileType.BRICK)
        grid[170][9] = TileCell(TileType.QUESTION, BlockContent.POWER_UP)
        grid[171][9] = TileCell(TileType.BRICK)
        placePipe(grid, 179, 2)

        // Grand Staircase + Flagpole
        placeStairUp(grid, 181, 8)
        for (y in 5..12) grid[189][y] = TileCell(TileType.HARD_BLOCK)
        placeFlagpole(grid, 198)

        val enemies = mutableListOf(
            goomba(22f),
            goomba(40f),
            goomba(51f), goomba(53f),
            goomba(80f, yTile = 4), goomba(82f, yTile = 4),
            goomba(97f), goomba(99f),
            koopa(107f, EnemyType.GREEN_KOOPA),
            goomba(114f), goomba(116f),
            goomba(124f), goomba(126f),
            goomba(174f), goomba(176f),
            // Piranha inside 3rd pipe for classic challenge
            piranha(46.5f, 9f)
        )

        val scenery = buildOverworldScenery(w, castleTileX = 202)

        val mainArea = LevelArea(
            widthTiles = w,
            theme = LevelTheme.OVERWORLD,
            grid = grid,
            enemies = enemies,
            items = mutableListOf(),
            platforms = mutableListOf(),
            fireBars = mutableListOf(),
            scenery = scenery,
            spawnX = 40f,
            spawnY = 192f,
            flagpoleX = 198f * TILE_SIZE,
            castleDoorX = 204f * TILE_SIZE
        )

        // Secret Underground Coin Bonus Room (accessed via 4th pipe at x=57)
        val subGrid = emptyGrid(20)
        fillGround(subGrid, 0, 19)
        for (y in 0..12) subGrid[0][y] = TileCell(TileType.BRICK)
        for (x in 4..12) subGrid[x][2] = TileCell(TileType.BRICK)
        for (x in 4..10) {
            for (y in 10..12) subGrid[x][y] = TileCell(TileType.BRICK)
        }
        // Exit pipe on right side (auto-warps when walking right into side-pipe or standing near x=17)
        for (y in 2..10) subGrid[17][y] = TileCell(TileType.PIPE_BL)
        for (y in 2..10) subGrid[18][y] = TileCell(TileType.PIPE_BR)
        subGrid[16][11] = TileCell(TileType.PIPE_TL, warpTarget = WarpTarget(false, 163.5f * TILE_SIZE, 152f))
        subGrid[16][12] = TileCell(TileType.PIPE_BL, warpTarget = WarpTarget(false, 163.5f * TILE_SIZE, 152f))

        val subCoins = mutableListOf<ItemEntity>()
        for (x in 4..10) {
            subCoins += coin(x.toFloat(), 5f)
            subCoins += coin(x.toFloat(), 7f)
        }
        for (x in 5..9) {
            subCoins += coin(x.toFloat(), 9f)
        }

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
            world = 1,
            stage = 1,
            name = "WORLD 1-1",
            timeLimit = 400,
            mainArea = mainArea,
            subArea = subArea
        )
    }

    // =========================================================================
    // WORLD 1-2: Underground Cavern + Moving Elevators + Exit Flagpole
    // =========================================================================
    private fun buildWorld1_2(): LevelDefinition {
        val w = 212
        val grid = emptyGrid(w)

        // Cavern floor with pits
        fillGround(grid, 0, 79)
        fillGround(grid, 83, 118)
        fillGround(grid, 121, 137)
        fillGround(grid, 160, w - 1)

        // Underground brick ceiling up to x=164
        for (x in 6..164) {
            grid[x][2] = TileCell(TileType.BRICK)
        }
        // Left entry wall
        for (y in 0..12) grid[0][y] = TileCell(TileType.BRICK)

        // Opening 5 ?-blocks
        grid[10][9] = TileCell(TileType.QUESTION, BlockContent.POWER_UP)
        grid[11][9] = TileCell(TileType.QUESTION, BlockContent.COIN)
        grid[12][9] = TileCell(TileType.QUESTION, BlockContent.COIN)
        grid[13][9] = TileCell(TileType.QUESTION, BlockContent.COIN)
        grid[14][9] = TileCell(TileType.QUESTION, BlockContent.COIN)

        // Ascending Hard Block pillars
        for (i in 0..4) {
            val x = 17 + i * 2
            val h = (i % 3) + 1
            for (row in 13 - h until 13) grid[x][row] = TileCell(TileType.HARD_BLOCK)
        }

        // Brick room with coins & Starman
        for (x in 29..32) grid[x][9] = TileCell(TileType.BRICK)
        grid[30][9] = TileCell(TileType.BRICK, BlockContent.MULTI_COIN, hitsRemaining = 6)
        grid[39][9] = TileCell(TileType.BRICK)
        grid[40][9] = TileCell(TileType.BRICK)
        grid[40][5] = TileCell(TileType.BRICK)
        grid[41][5] = TileCell(TileType.BRICK)
        grid[44][9] = TileCell(TileType.BRICK, BlockContent.STAR)

        // Brick tunnel with coin pocket
        for (x in 52..57) {
            grid[x][5] = TileCell(TileType.BRICK)
            grid[x][9] = TileCell(TileType.BRICK)
        }
        grid[58][9] = TileCell(TileType.BRICK, BlockContent.POWER_UP)

        // High brick ledge & 2nd section
        for (x in 67..74) grid[x][9] = TileCell(TileType.BRICK)
        for (x in 72..78) grid[x][5] = TileCell(TileType.BRICK)

        // 3 Pipes with Piranha Plants
        placePipe(grid, 102, 3)
        placePipe(grid, 108, 4)
        placePipe(grid, 114, 2)

        // Brick island between pits
        for (x in 122..132) grid[x][9] = TileCell(TileType.BRICK)
        grid[126][5] = TileCell(TileType.QUESTION, BlockContent.POWER_UP)

        // Exit staircase + surface flagpole finish
        placeStairUp(grid, 166, 6)
        for (y in 7..12) grid[172][y] = TileCell(TileType.HARD_BLOCK)
        placeFlagpole(grid, 194)

        val items = mutableListOf(
            coin(40f, 4f), coin(41f, 4f),
            coin(53f, 8f), coin(54f, 8f), coin(55f, 8f), coin(56f, 8f),
            coin(69f, 8f), coin(70f, 8f), coin(71f, 8f),
            coin(124f, 8f), coin(125f, 8f), coin(127f, 8f), coin(128f, 8f)
        )

        val enemies = mutableListOf(
            goomba(15f), goomba(16.5f),
            koopa(35f, EnemyType.GREEN_KOOPA),
            koopa(48f, EnemyType.RED_KOOPA),
            buzzy(62f), buzzy(65f),
            goomba(73f, yTile = 8), goomba(75f, yTile = 8),
            goomba(94f), goomba(96f),
            piranha(102.5f, 10f),
            piranha(108.5f, 9f),
            piranha(114.5f, 11f),
            buzzy(127f, yTile = 8),
            koopa(163f, EnemyType.GREEN_KOOPA)
        )

        val platforms = mutableListOf(
            MovingPlatform(
                x = 139f * TILE_SIZE, y = 11f * TILE_SIZE, width = 48f,
                startX = 139f * TILE_SIZE, startY = 12f * TILE_SIZE,
                endX = 139f * TILE_SIZE, endY = 5f * TILE_SIZE, speed = 38f
            ),
            MovingPlatform(
                x = 148f * TILE_SIZE, y = 7f * TILE_SIZE, width = 48f,
                startX = 148f * TILE_SIZE, startY = 5f * TILE_SIZE,
                endX = 148f * TILE_SIZE, endY = 12f * TILE_SIZE, speed = 42f
            ),
            MovingPlatform(
                x = 154f * TILE_SIZE, y = 9f * TILE_SIZE, width = 48f,
                startX = 154f * TILE_SIZE, startY = 11f * TILE_SIZE,
                endX = 154f * TILE_SIZE, endY = 6f * TILE_SIZE, speed = 45f
            )
        )

        val scenery = buildOverworldScenery(w, castleTileX = 198).filter { it.tileX >= 166 }

        return LevelDefinition(
            world = 1,
            stage = 2,
            name = "WORLD 1-2",
            timeLimit = 400,
            mainArea = LevelArea(
                widthTiles = w,
                theme = LevelTheme.UNDERGROUND,
                grid = grid,
                enemies = enemies,
                items = items,
                platforms = platforms,
                fireBars = mutableListOf(),
                scenery = scenery,
                spawnX = 36f,
                spawnY = 192f,
                flagpoleX = 194f * TILE_SIZE,
                castleDoorX = 200f * TILE_SIZE
            )
        )
    }

    // =========================================================================
    // WORLD 1-3: Athletic Sky Treetops + Moving Platforms + Paratroopas
    // =========================================================================
    private fun buildWorld1_3(): LevelDefinition {
        val w = 172
        val grid = emptyGrid(w)

        // Starting & Ending Solid Ground
        fillGround(grid, 0, 17)
        fillGround(grid, 134, w - 1)

        // Treetop Islands across the sky (smooth authentic heights)
        placeTreePlatform(grid, 18, 8, 10)
        placeTreePlatform(grid, 29, 6, 8)
        grid[31][4] = TileCell(TileType.QUESTION, BlockContent.POWER_UP)
        placeTreePlatform(grid, 38, 7, 10)
        placeTreePlatform(grid, 48, 5, 8)

        grid[50][4] = TileCell(TileType.QUESTION, BlockContent.POWER_UP)

        placeTreePlatform(grid, 58, 9, 9)
        placeTreePlatform(grid, 72, 6, 10)
        placeTreePlatform(grid, 90, 7, 10)
        placeTreePlatform(grid, 102, 8, 8)
        grid[105][4] = TileCell(TileType.QUESTION, BlockContent.STAR)

        placeTreePlatform(grid, 115, 6, 10)

        // End staircase & flagpole
        placeStairUp(grid, 138, 6)
        for (y in 7..12) grid[144][y] = TileCell(TileType.HARD_BLOCK)
        placeFlagpole(grid, 154)

        val items = mutableListOf(
            coin(20f, 9f), coin(21f, 9f), coin(22f, 9f),
            coin(31f, 7f), coin(32f, 7f),
            coin(61f, 8f), coin(62f, 8f), coin(63f, 8f),
            coin(83f, 8f), coin(84f, 8f),
            coin(104f, 7f), coin(105f, 7f), coin(106f, 7f)
        )

        val enemies = mutableListOf(
            koopa(21f, EnemyType.RED_KOOPA, yTile = 9),
            goomba(31f, yTile = 7),
            koopa(41f, EnemyType.RED_KOOPA, yTile = 10),
            koopa(62f, EnemyType.PARATROOPA, yTile = 7),
            koopa(75f, EnemyType.RED_KOOPA, yTile = 10),
            koopa(93f, EnemyType.RED_KOOPA, yTile = 9),
            koopa(105f, EnemyType.PARATROOPA, yTile = 6),
            goomba(117f, yTile = 10),
            koopa(136f, EnemyType.GREEN_KOOPA)
        )

        val platforms = mutableListOf(
            MovingPlatform(
                x = 80f * TILE_SIZE, y = 10f * TILE_SIZE, width = 48f,
                startX = 79f * TILE_SIZE, startY = 10f * TILE_SIZE,
                endX = 87f * TILE_SIZE, endY = 10f * TILE_SIZE, speed = 42f
            ),
            MovingPlatform(
                x = 123f * TILE_SIZE, y = 10f * TILE_SIZE, width = 48f,
                startX = 122f * TILE_SIZE, startY = 11f * TILE_SIZE,
                endX = 130f * TILE_SIZE, endY = 7f * TILE_SIZE, speed = 45f
            )
        )

        val scenery = buildOverworldScenery(w, castleTileX = 158)

        return LevelDefinition(
            world = 1,
            stage = 3,
            name = "WORLD 1-3",
            timeLimit = 300,
            mainArea = LevelArea(
                widthTiles = w,
                theme = LevelTheme.ATHLETIC,
                grid = grid,
                enemies = enemies,
                items = items,
                platforms = platforms,
                fireBars = mutableListOf(),
                scenery = scenery,
                spawnX = 36f,
                spawnY = 192f,
                flagpoleX = 154f * TILE_SIZE,
                castleDoorX = 160f * TILE_SIZE
            )
        )
    }

    // =========================================================================
    // WORLD 1-4: Bowser's Lava Castle + Fire Bars + Bridge + Axe Boss!
    // =========================================================================
    private fun buildWorld1_4(): LevelDefinition {
        val w = 152
        val grid = emptyGrid(w)

        // Stone floor and ceiling
        for (x in 0 until w) {
            grid[x][0] = TileCell(TileType.CASTLE_BRICK)
            grid[x][1] = TileCell(TileType.CASTLE_BRICK)
        }
        // Left wall
        for (y in 2..12) grid[0][y] = TileCell(TileType.CASTLE_BRICK)

        // Floor segments with lava pits
        fun castleFloor(startX: Int, endX: Int, topRow: Int = 12) {
            for (x in startX..endX) {
                for (y in topRow until WORLD_HEIGHT_TILES) {
                    grid[x][y] = TileCell(TileType.CASTLE_BRICK)
                }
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

        // Hidden Power-up block for Fire Flower / Super Mushroom!
        grid[30][8] = TileCell(TileType.QUESTION, BlockContent.POWER_UP)

        // Fire Bar pedestals
        grid[29][11] = TileCell(TileType.USED_BLOCK)
        grid[52][9] = TileCell(TileType.USED_BLOCK)
        grid[64][9] = TileCell(TileType.USED_BLOCK)
        grid[92][7] = TileCell(TileType.USED_BLOCK)
        grid[104][9] = TileCell(TileType.USED_BLOCK)

        // Middle castle ledges & ceiling dividers
        for (x in 55..61) grid[x][6] = TileCell(TileType.CASTLE_BRICK)
        grid[58][6] = TileCell(TileType.QUESTION, BlockContent.POWER_UP)
        for (x in 85..96) grid[x][10] = TileCell(TileType.CASTLE_BRICK)
        for (x in 98..110) grid[x][6] = TileCell(TileType.CASTLE_BRICK)

        // Bowser's Arena Lava Pit & Bridge
        lavaPit(118, 134)
        for (x in 118..130) {
            grid[x][9] = TileCell(TileType.BRIDGE)
        }
        // Axe at end of bridge!
        grid[131][8] = TileCell(TileType.AXE)
        grid[131][9] = TileCell(TileType.CASTLE_BRICK)

        // Final chamber floor behind Bowser (where Toad awaits!)
        castleFloor(135, w - 1, 12)
        for (y in 2..11) grid[w - 1][y] = TileCell(TileType.CASTLE_BRICK)

        val bowserId = nextId()
        val enemies = mutableListOf(
            podoboo(20.5f),
            podoboo(42f),
            podoboo(79f),
            EnemyEntity(
                id = bowserId,
                type = EnemyType.BOWSER,
                x = 125f * TILE_SIZE,
                y = 9f * TILE_SIZE - 24f,
                vx = -22f,
                vy = 0f,
                width = 22f,
                height = 24f,
                facingRight = false,
                minX = 119f * TILE_SIZE,
                maxX = 129f * TILE_SIZE,
                hp = 5
            )
        )

        val fireBars = mutableListOf(
            FireBar(29.5f * TILE_SIZE, 11.5f * TILE_SIZE, count = 5, angularSpeed = 2.0f, angle = 0f),
            FireBar(52.5f * TILE_SIZE, 9.5f * TILE_SIZE, count = 6, angularSpeed = -2.2f, angle = 1.2f),
            FireBar(64.5f * TILE_SIZE, 9.5f * TILE_SIZE, count = 6, angularSpeed = 2.2f, angle = 3.1f),
            FireBar(92.5f * TILE_SIZE, 7.5f * TILE_SIZE, count = 5, angularSpeed = -2.4f, angle = 0.5f),
            FireBar(104.5f * TILE_SIZE, 9.5f * TILE_SIZE, count = 6, angularSpeed = 2.1f, angle = 2.0f)
        )

        val items = mutableListOf(
            coin(57f, 5f), coin(58f, 5f), coin(59f, 5f),
            coin(88f, 9f), coin(89f, 9f), coin(90f, 9f)
        )

        return LevelDefinition(
            world = 1,
            stage = 4,
            name = "WORLD 1-4",
            timeLimit = 300,
            mainArea = LevelArea(
                widthTiles = w,
                theme = LevelTheme.CASTLE,
                grid = grid,
                enemies = enemies,
                items = items,
                platforms = mutableListOf(),
                fireBars = fireBars,
                scenery = emptyList(),
                spawnX = 32f,
                spawnY = 176f,
                bridgeStartTileX = 118,
                bridgeEndTileX = 130,
                bridgeTileY = 9,
                bowserId = bowserId
            )
        )
    }

    private fun goomba(xTile: Float, yTile: Int = 12): EnemyEntity = EnemyEntity(
        id = nextId(),
        type = EnemyType.GOOMBA,
        x = xTile * TILE_SIZE,
        y = yTile * TILE_SIZE,
        vx = -36f,
        vy = 0f,
        width = 14f,
        height = 15f
    )

    private fun koopa(xTile: Float, type: EnemyType, yTile: Int = 11): EnemyEntity = EnemyEntity(
        id = nextId(),
        type = type,
        x = xTile * TILE_SIZE,
        y = yTile * TILE_SIZE + 4f,
        vx = -38f,
        vy = 0f,
        width = 14f,
        height = 20f
    )

    private fun buzzy(xTile: Float, yTile: Int = 12): EnemyEntity = EnemyEntity(
        id = nextId(),
        type = EnemyType.BUZZY_BEETLE,
        x = xTile * TILE_SIZE,
        y = yTile * TILE_SIZE,
        vx = -36f,
        vy = 0f,
        width = 14f,
        height = 15f
    )

    private fun piranha(xTile: Float, yTile: Float): EnemyEntity = EnemyEntity(
        id = nextId(),
        type = EnemyType.PIRANHA_PLANT,
        x = xTile * TILE_SIZE - 8f,
        y = yTile * TILE_SIZE + 4f,
        vx = 0f,
        vy = 0f,
        width = 14f,
        height = 20f,
        baseY = yTile * TILE_SIZE
    )

    private fun podoboo(xTile: Float): EnemyEntity = EnemyEntity(
        id = nextId(),
        type = EnemyType.PODOBOO,
        x = xTile * TILE_SIZE,
        y = 14f * TILE_SIZE,
        vx = 0f,
        vy = -270f,
        width = 12f,
        height = 14f,
        baseY = 14f * TILE_SIZE
    )

    private fun coin(xTile: Float, yTile: Float): ItemEntity = ItemEntity(
        id = nextId(),
        type = ItemType.STATIC_COIN,
        x = xTile * TILE_SIZE,
        y = yTile * TILE_SIZE
    )

    private fun buildOverworldScenery(widthTiles: Int, castleTileX: Int): List<SceneryObject> {
        val list = mutableListOf<SceneryObject>()
        var x = 0
        while (x < widthTiles - 15) {
            list += SceneryObject(SceneryType.HILL_LARGE, x, 13)
            list += SceneryObject(SceneryType.BUSH_LARGE, x + 11, 13)
            list += SceneryObject(SceneryType.HILL_SMALL, x + 16, 13)
            list += SceneryObject(SceneryType.BUSH_SMALL, x + 23, 13)
            list += SceneryObject(SceneryType.CLOUD_SMALL, x + 8, 3)
            list += SceneryObject(SceneryType.CLOUD_MED, x + 19, 2)
            list += SceneryObject(SceneryType.CLOUD_LARGE, x + 36, 3)
            x += 48
        }
        list += SceneryObject(SceneryType.CASTLE, castleTileX, 13)
        return list
    }
}
