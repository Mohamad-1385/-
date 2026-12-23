package com.example.game.levels

import com.example.game.model.*

internal object LevelBuilderHelpers {
    private var nextEntityId = 1

    fun resetIds() {
        nextEntityId = 1
    }

    fun nextId(): Int = nextEntityId++

    fun emptyGrid(width: Int, height: Int = WORLD_HEIGHT_TILES): Array<Array<TileCell>> =
        Array(width) { Array(height) { TileCell() } }

    fun fillGround(
        grid: Array<Array<TileCell>>,
        startX: Int,
        endX: Int,
        topRow: Int = 13,
        tileType: TileType = TileType.GROUND
    ) {
        for (x in startX..endX) {
            if (x in grid.indices) {
                for (y in topRow until WORLD_HEIGHT_TILES) {
                    grid[x][y] = TileCell(tileType)
                }
            }
        }
    }

    fun fillWaterPool(
        grid: Array<Array<TileCell>>,
        startX: Int,
        endX: Int,
        surfaceRow: Int = 2,
        bottomFloorRow: Int = 13,
        floorType: TileType = TileType.SAND_BLOCK
    ) {
        for (x in startX..endX) {
            if (x !in grid.indices) continue
            grid[x][surfaceRow] = TileCell(TileType.WATER_TOP)
            for (y in (surfaceRow + 1) until bottomFloorRow) {
                grid[x][y] = TileCell(TileType.WATER_BODY)
            }
            for (y in bottomFloorRow until WORLD_HEIGHT_TILES) {
                grid[x][y] = TileCell(floorType)
            }
        }
    }

    fun placePipe(
        grid: Array<Array<TileCell>>,
        x: Int,
        height: Int,
        groundTopRow: Int = 13,
        warpTarget: WarpTarget? = null
    ) {
        val topY = groundTopRow - height
        if (x !in grid.indices || x + 1 !in grid.indices || topY < 0) return
        grid[x][topY] = TileCell(TileType.PIPE_TL, warpTarget = warpTarget)
        grid[x + 1][topY] = TileCell(TileType.PIPE_TR, warpTarget = warpTarget)
        for (y in (topY + 1) until groundTopRow) {
            grid[x][y] = TileCell(TileType.PIPE_BL)
            grid[x + 1][y] = TileCell(TileType.PIPE_BR)
        }
    }

    fun placeCheckpoint(grid: Array<Array<TileCell>>, x: Int, groundTopRow: Int = 13) {
        if (x in grid.indices && groundTopRow - 1 in 0 until WORLD_HEIGHT_TILES) {
            grid[x][groundTopRow - 1] = TileCell(TileType.CHECKPOINT_FLAG)
        }
    }

    fun placeStairUp(grid: Array<Array<TileCell>>, startX: Int, height: Int, groundTopRow: Int = 13) {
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

    fun placeStairDown(grid: Array<Array<TileCell>>, startX: Int, height: Int, groundTopRow: Int = 13) {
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

    fun placeTreePlatform(grid: Array<Array<TileCell>>, startX: Int, width: Int, y: Int) {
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

    fun placeFlagpole(grid: Array<Array<TileCell>>, x: Int, groundTopRow: Int = 13) {
        if (x !in grid.indices) return
        grid[x][groundTopRow - 1] = TileCell(TileType.HARD_BLOCK)
        for (y in 3 until groundTopRow - 1) {
            grid[x][y] = TileCell(TileType.FLAGPOLE_POLE)
        }
        grid[x][2] = TileCell(TileType.FLAGPOLE_TOP)
    }

    fun placeSpikes(grid: Array<Array<TileCell>>, startX: Int, endX: Int, row: Int = 12) {
        if (row !in 0 until WORLD_HEIGHT_TILES) return
        for (x in startX..endX) {
            if (x in grid.indices) grid[x][row] = TileCell(TileType.SPIKE_TRAP)
        }
    }

    fun placeElectricCoils(grid: Array<Array<TileCell>>, xs: List<Int>, row: Int = 12) {
        if (row !in 0 until WORLD_HEIGHT_TILES) return
        xs.forEach { x ->
            if (x in grid.indices) grid[x][row] = TileCell(TileType.ELECTRIC_COIL)
        }
    }

    fun placePoisonPool(grid: Array<Array<TileCell>>, startX: Int, endX: Int, topRow: Int = 13) {
        for (x in startX..endX) {
            if (x !in grid.indices) continue
            grid[x][topRow] = TileCell(TileType.POISON_POOL_TOP)
            for (y in (topRow + 1) until WORLD_HEIGHT_TILES) {
                grid[x][y] = TileCell(TileType.POISON_POOL_BODY)
            }
        }
    }

    fun placeLavaPool(grid: Array<Array<TileCell>>, startX: Int, endX: Int, topRow: Int = 13) {
        for (x in startX..endX) {
            if (x !in grid.indices) continue
            grid[x][topRow] = TileCell(TileType.LAVA_TOP)
            for (y in (topRow + 1) until WORLD_HEIGHT_TILES) {
                grid[x][y] = TileCell(TileType.LAVA_BODY)
            }
        }
    }

    fun placeQuicksandPool(grid: Array<Array<TileCell>>, startX: Int, endX: Int, row: Int = 13) {
        for (x in startX..endX) {
            if (x !in grid.indices) continue
            grid[x][row] = TileCell(TileType.QUICKSAND)
            for (y in (row + 1) until WORLD_HEIGHT_TILES) {
                grid[x][y] = TileCell(TileType.SAND_BLOCK)
            }
        }
    }

    fun placeRow(
        grid: Array<Array<TileCell>>,
        startX: Int,
        endX: Int,
        row: Int,
        tileType: TileType
    ) {
        if (row !in 0 until WORLD_HEIGHT_TILES) return
        for (x in startX..endX) {
            if (x in grid.indices) grid[x][row] = TileCell(tileType)
        }
    }

    fun placeCoinArc(
        items: MutableList<ItemEntity>,
        startX: Int,
        count: Int,
        baseRow: Float,
        archHeight: Float = 2f,
        spacing: Float = 1.6f
    ) {
        if (count <= 0) return
        for (i in 0 until count) {
            val t = if (count == 1) 0.5f else i.toFloat() / (count - 1).toFloat()
            val arc = kotlin.math.sin(t * kotlin.math.PI.toFloat()) * archHeight
            items += coin(startX + i * spacing, baseRow - arc)
        }
    }

    fun placeWall(grid: Array<Array<TileCell>>, x: Int, topRow: Int, bottomRow: Int, tileType: TileType = TileType.HARD_BLOCK) {
        if (x !in grid.indices) return
        for (y in topRow..bottomRow) {
            if (y in 0 until WORLD_HEIGHT_TILES) grid[x][y] = TileCell(tileType)
        }
    }

    fun buildSecretCellarSubArea(
        theme: LevelTheme,
        exitX: Float,
        exitY: Float,
        bonusItem: BlockContent = BlockContent.MYTHIC_RELIC,
        hasTrap: Boolean = false
    ): LevelArea {
        val w = 32
        val g = emptyGrid(w)
        fillGround(g, 0, w - 1, 13, if (theme == LevelTheme.ICE) TileType.ICE_BLOCK else if (theme == LevelTheme.DESERT || theme == LevelTheme.ANCIENT_WORLD) TileType.SAND_BLOCK else TileType.DARK_BRICK)
        for (x in 0 until w) g[x][0] = TileCell(TileType.DARK_BRICK)
        placeWall(g, 0, 0, 12, TileType.DARK_BRICK)
        placeWall(g, w - 1, 0, 12, TileType.DARK_BRICK)
        placeRow(g, 8, 20, 9, if (theme == LevelTheme.SKY_ISLANDS) TileType.CLOUD_PLATFORM else TileType.BRICK)
        g[11][9] = TileCell(TileType.QUESTION, bonusItem, 1)
        g[14][9] = TileCell(TileType.QUESTION, BlockContent.TREASURE_CHEST, 1)
        g[17][9] = TileCell(TileType.QUESTION, BlockContent.WEAPON_CRATE, 1)
        if (hasTrap) placeSpikes(g, 12, 14, 12)
        placePipe(g, 26, 3, 13, WarpTarget(toSubArea = false, destX = exitX, destY = exitY))
        val subItems = mutableListOf<ItemEntity>()
        placeCoinArc(subItems, 7, 8, 7f, 1.5f, 1.8f)
        placeCoinArc(subItems, 9, 6, 11.5f, 0f, 1.6f)
        return LevelArea(
            widthTiles = w,
            theme = theme,
            grid = g,
            enemies = mutableListOf(),
            items = subItems,
            platforms = mutableListOf(),
            fireBars = mutableListOf(),
            bouncePads = mutableListOf(BouncePad(5f * TILE_SIZE, 13f * TILE_SIZE - 12f)),
            scenery = emptyList(),
            spawnX = 2.5f * TILE_SIZE,
            spawnY = 10f * TILE_SIZE
        )
    }

    // --- Standard & New Enemies ---
    fun goomba(xTile: Float, yTile: Int = 12) = EnemyEntity(
        id = nextId(), type = EnemyType.GOOMBA, x = xTile * TILE_SIZE, y = yTile * TILE_SIZE,
        vx = -36f, vy = 0f, width = 14f, height = 15f
    )

    fun koopa(xTile: Float, type: EnemyType, yTile: Int = 11) = EnemyEntity(
        id = nextId(), type = type, x = xTile * TILE_SIZE, y = yTile * TILE_SIZE + 4f,
        vx = -38f, vy = 0f, width = 14f, height = 20f
    )

    fun buzzy(xTile: Float, yTile: Int = 12) = EnemyEntity(
        id = nextId(), type = EnemyType.BUZZY_BEETLE, x = xTile * TILE_SIZE, y = yTile * TILE_SIZE,
        vx = -36f, vy = 0f, width = 14f, height = 15f
    )

    fun bombOmb(xTile: Float, yTile: Int = 12) = EnemyEntity(
        id = nextId(), type = EnemyType.BOMB_OMB, x = xTile * TILE_SIZE, y = yTile * TILE_SIZE,
        vx = -40f, vy = 0f, width = 14f, height = 15f
    )

    fun hammerBro(xTile: Float, yTile: Int = 11) = EnemyEntity(
        id = nextId(), type = EnemyType.HAMMER_BRO, x = xTile * TILE_SIZE, y = yTile * TILE_SIZE + 2f,
        vx = -26f, vy = 0f, width = 15f, height = 22f,
        minX = (xTile - 3f) * TILE_SIZE, maxX = (xTile + 3f) * TILE_SIZE,
        fireTimer = 1.7f, jumpTimer = 2.4f
    )

    fun piranha(xTile: Float, yTile: Float) = EnemyEntity(
        id = nextId(), type = EnemyType.PIRANHA_PLANT, x = xTile * TILE_SIZE - 8f, y = yTile * TILE_SIZE + 4f,
        vx = 0f, vy = 0f, width = 14f, height = 20f, baseY = yTile * TILE_SIZE
    )

    fun podoboo(xTile: Float) = EnemyEntity(
        id = nextId(), type = EnemyType.PODOBOO, x = xTile * TILE_SIZE, y = 14f * TILE_SIZE,
        vx = 0f, vy = -270f, width = 12f, height = 14f, baseY = 14f * TILE_SIZE
    )

    fun armoredKoopa(xTile: Float, yTile: Int = 11) = EnemyEntity(
        id = nextId(), type = EnemyType.ARMORED_KOOPA, x = xTile * TILE_SIZE, y = yTile * TILE_SIZE + 2f,
        vx = -32f, vy = 0f, width = 16f, height = 20f, hp = 4, maxHp = 4, armorHits = 2
    )

    fun fastRunner(xTile: Float, yTile: Int = 12) = EnemyEntity(
        id = nextId(), type = EnemyType.FAST_RUNNER, x = xTile * TILE_SIZE, y = yTile * TILE_SIZE,
        vx = -78f, vy = 0f, width = 14f, height = 16f, hp = 2, maxHp = 2
    )

    fun poisonShroom(xTile: Float, yTile: Int = 12) = EnemyEntity(
        id = nextId(), type = EnemyType.POISON_SHROOM, x = xTile * TILE_SIZE, y = yTile * TILE_SIZE,
        vx = -34f, vy = 0f, width = 15f, height = 16f, hp = 2, maxHp = 2
    )

    fun fireImp(xTile: Float, yTile: Int = 11) = EnemyEntity(
        id = nextId(), type = EnemyType.FIRE_IMP, x = xTile * TILE_SIZE, y = yTile * TILE_SIZE + 2f,
        vx = -42f, vy = 0f, width = 14f, height = 18f, hp = 3, maxHp = 3, fireTimer = 2.0f
    )

    fun iceGolemJr(xTile: Float, yTile: Int = 11) = EnemyEntity(
        id = nextId(), type = EnemyType.ICE_GOLEM_JR, x = xTile * TILE_SIZE, y = yTile * TILE_SIZE,
        vx = -28f, vy = 0f, width = 16f, height = 20f, hp = 4, maxHp = 4
    )

    fun sniperShyGuy(xTile: Float, yTile: Int = 11) = EnemyEntity(
        id = nextId(), type = EnemyType.SNIPER_SHYGUY, x = xTile * TILE_SIZE, y = yTile * TILE_SIZE + 2f,
        vx = -22f, vy = 0f, width = 14f, height = 18f, hp = 2, maxHp = 2, fireTimer = 1.9f
    )

    fun mageAcolyte(xTile: Float, yTile: Int = 11) = EnemyEntity(
        id = nextId(), type = EnemyType.MAGE_ACOLYTE, x = xTile * TILE_SIZE, y = yTile * TILE_SIZE,
        vx = -24f, vy = 0f, width = 15f, height = 20f, hp = 3, maxHp = 3, fireTimer = 2.1f
    )

    fun giantBrute(xTile: Float, yTile: Int = 11) = EnemyEntity(
        id = nextId(), type = EnemyType.GIANT_BRUTE, x = xTile * TILE_SIZE, y = yTile * TILE_SIZE - 8f,
        vx = -30f, vy = 0f, width = 22f, height = 26f, hp = 7, maxHp = 7
    )

    fun shadowAssassin(xTile: Float, yTile: Int = 11) = EnemyEntity(
        id = nextId(), type = EnemyType.SHADOW_ASSASSIN, x = xTile * TILE_SIZE, y = yTile * TILE_SIZE + 2f,
        vx = -56f, vy = 0f, width = 14f, height = 18f, hp = 3, maxHp = 3, cloakAlpha = 0.55f
    )

    fun miniDragon(xTile: Float, yTile: Float = 6.5f) = EnemyEntity(
        id = nextId(), type = EnemyType.MINI_DRAGON, x = xTile * TILE_SIZE, y = yTile * TILE_SIZE,
        vx = -44f, vy = 0f, width = 18f, height = 16f, baseY = yTile * TILE_SIZE,
        hp = 4, maxHp = 4, fireTimer = 2.0f
    )

    fun combatRobot(xTile: Float, yTile: Int = 11) = EnemyEntity(
        id = nextId(), type = EnemyType.COMBAT_ROBOT, x = xTile * TILE_SIZE, y = yTile * TILE_SIZE,
        vx = -34f, vy = 0f, width = 16f, height = 22f, hp = 5, maxHp = 5, armorHits = 2, fireTimer = 1.9f
    )

    fun stoneGolem(xTile: Float, yTile: Int = 10) = EnemyEntity(
        id = nextId(), type = EnemyType.STONE_GOLEM, x = xTile * TILE_SIZE, y = yTile * TILE_SIZE + 2f,
        vx = -22f, vy = 0f, width = 20f, height = 26f, hp = 8, maxHp = 8, armorHits = 3
    )

    fun invisibleStalker(xTile: Float, yTile: Int = 11) = EnemyEntity(
        id = nextId(), type = EnemyType.INVISIBLE_STALKER, x = xTile * TILE_SIZE, y = yTile * TILE_SIZE + 2f,
        vx = -48f, vy = 0f, width = 14f, height = 18f, hp = 3, maxHp = 3, cloakAlpha = 0.18f
    )

    fun summoner(xTile: Float, yTile: Int = 11) = EnemyEntity(
        id = nextId(), type = EnemyType.SUMMONER, x = xTile * TILE_SIZE, y = yTile * TILE_SIZE,
        vx = -20f, vy = 0f, width = 16f, height = 22f, hp = 4, maxHp = 4, summonCooldown = 4.2f
    )

    fun mimicClone(xTile: Float, yTile: Int = 11) = EnemyEntity(
        id = nextId(), type = EnemyType.MIMIC_CLONE, x = xTile * TILE_SIZE, y = yTile * TILE_SIZE + 2f,
        vx = -52f, vy = 0f, width = 14f, height = 20f, hp = 4, maxHp = 4
    )

    fun mimicChest(xTile: Float, yTile: Int = 12) = EnemyEntity(
        id = nextId(), type = EnemyType.MIMIC_CHEST, x = xTile * TILE_SIZE, y = yTile * TILE_SIZE,
        vx = 0f, vy = 0f, width = 16f, height = 16f, hp = 4, maxHp = 4, mimicAwakened = false
    )

    fun shieldKnight(xTile: Float, yTile: Int = 11) = EnemyEntity(
        id = nextId(), type = EnemyType.SHIELD_KNIGHT, x = xTile * TILE_SIZE, y = yTile * TILE_SIZE,
        vx = -42f, vy = 0f, width = 16f, height = 22f, hp = 4, maxHp = 4
    )

    fun spikeTank(xTile: Float, yTile: Int = 11) = EnemyEntity(
        id = nextId(), type = EnemyType.SPIKE_TANK, x = xTile * TILE_SIZE, y = yTile * TILE_SIZE + 2f,
        vx = -34f, vy = 0f, width = 20f, height = 18f, hp = 5, maxHp = 5, armorHits = 2
    )

    fun mirrorPhantom(xTile: Float, yTile: Int = 11) = EnemyEntity(
        id = nextId(), type = EnemyType.MIRROR_PHANTOM, x = xTile * TILE_SIZE, y = yTile * TILE_SIZE,
        vx = -44f, vy = 0f, width = 15f, height = 20f, hp = 4, maxHp = 4, cloakAlpha = 1.0f
    )

    fun aegisMage(xTile: Float, yTile: Int = 11) = EnemyEntity(
        id = nextId(), type = EnemyType.AEGIS_MAGE, x = xTile * TILE_SIZE, y = yTile * TILE_SIZE,
        vx = -26f, vy = 0f, width = 15f, height = 20f, hp = 3, maxHp = 3, armorHits = 2, fireTimer = 2.0f
    )

    fun coreSentinel(xTile: Float, yTile: Int = 10) = EnemyEntity(
        id = nextId(), type = EnemyType.CORE_SENTINEL, x = xTile * TILE_SIZE, y = yTile * TILE_SIZE,
        vx = -30f, vy = 0f, width = 22f, height = 24f, hp = 6, maxHp = 6, bossPhaseTimer = 2.2f, bossCharging = false
    )

    fun cheepCheep(xTile: Float, yTile: Float) = EnemyEntity(
        id = nextId(), type = EnemyType.CHEEP_CHEEP, x = xTile * TILE_SIZE, y = yTile * TILE_SIZE,
        vx = -42f, vy = 0f, width = 15f, height = 14f, baseY = yTile * TILE_SIZE, hp = 2, maxHp = 2
    )

    fun blooper(xTile: Float, yTile: Float) = EnemyEntity(
        id = nextId(), type = EnemyType.BLOOPER, x = xTile * TILE_SIZE, y = yTile * TILE_SIZE,
        vx = -25f, vy = 0f, width = 14f, height = 18f, baseY = yTile * TILE_SIZE, hp = 2, maxHp = 2
    )

    // --- Biome-Exclusive Signature Enemies ---
    fun toxicChomper(xTile: Float, yTile: Int = 12) = EnemyEntity(
        id = nextId(), type = EnemyType.TOXIC_CHOMPER, x = xTile * TILE_SIZE, y = yTile * TILE_SIZE + 4f,
        vx = 0f, vy = 0f, width = 16f, height = 22f, baseY = yTile * TILE_SIZE + 4f,
        hp = 4, maxHp = 4, bossCharging = false, bossPhaseTimer = 0f
    )

    fun snowmanRoller(xTile: Float, yTile: Int = 11) = EnemyEntity(
        id = nextId(), type = EnemyType.SNOWMAN_ROLLER, x = xTile * TILE_SIZE, y = yTile * TILE_SIZE,
        vx = -34f, vy = 0f, width = 17f, height = 22f,
        hp = 5, maxHp = 5, fireTimer = 2.2f
    )

    fun voltSphere(xTile: Float, yTile: Float = 9.5f) = EnemyEntity(
        id = nextId(), type = EnemyType.VOLT_SPHERE, x = xTile * TILE_SIZE, y = yTile * TILE_SIZE,
        vx = -32f, vy = 0f, width = 16f, height = 16f, baseY = yTile * TILE_SIZE,
        hp = 4, maxHp = 4, bossCharging = true, bossPhaseTimer = 2.2f
    )

    fun candyBomber(xTile: Float, yTile: Int = 11) = EnemyEntity(
        id = nextId(), type = EnemyType.CANDY_BOMBER, x = xTile * TILE_SIZE, y = yTile * TILE_SIZE + 2f,
        vx = -40f, vy = 0f, width = 16f, height = 20f,
        hp = 3, maxHp = 3, armorHits = 1, fireTimer = 2.4f, jumpTimer = 1.6f
    )

    fun magmaSlime(xTile: Float, yTile: Int = 12) = EnemyEntity(
        id = nextId(), type = EnemyType.MAGMA_SLIME, x = xTile * TILE_SIZE, y = yTile * TILE_SIZE + 2f,
        vx = -26f, vy = 0f, width = 16f, height = 14f,
        hp = 4, maxHp = 4, jumpTimer = 1.4f
    )

    fun sandScorpion(xTile: Float, yTile: Int = 12) = EnemyEntity(
        id = nextId(), type = EnemyType.SAND_SCORPION, x = xTile * TILE_SIZE, y = yTile * TILE_SIZE + 2f,
        vx = -44f, vy = 0f, width = 18f, height = 14f,
        hp = 4, maxHp = 4, bossCharging = false, bossPhaseTimer = 2.4f
    )

    fun boneNecromancer(xTile: Float, yTile: Int = 11) = EnemyEntity(
        id = nextId(), type = EnemyType.BONE_NECROMANCER, x = xTile * TILE_SIZE, y = yTile * TILE_SIZE,
        vx = -22f, vy = 0f, width = 16f, height = 22f,
        hp = 5, maxHp = 5, armorHits = 2, summonCooldown = 4.6f
    )

    fun crystalPrism(xTile: Float, yTile: Float = 9.5f) = EnemyEntity(
        id = nextId(), type = EnemyType.CRYSTAL_PRISM, x = xTile * TILE_SIZE, y = yTile * TILE_SIZE,
        vx = -26f, vy = 0f, width = 16f, height = 18f, baseY = yTile * TILE_SIZE,
        hp = 4, maxHp = 4, bossCharging = true, bossPhaseTimer = 2.1f
    )

    // --- Mini-Bosses & Bosses ---
    fun goombaKnight(id: Int, xTile: Float, minXTile: Float, maxXTile: Float, hp: Int) = EnemyEntity(
        id = id, type = EnemyType.GOOMBA_KNIGHT, x = xTile * TILE_SIZE, y = 13f * TILE_SIZE - 26f,
        vx = -42f, vy = 0f, width = 24f, height = 26f, facingRight = false,
        minX = minXTile * TILE_SIZE, maxX = maxXTile * TILE_SIZE, hp = hp, maxHp = hp,
        bossTitle = "مینی‌باس: شوالیه گومبا"
    )

    fun megaBeetle(id: Int, xTile: Float, minXTile: Float, maxXTile: Float, hp: Int) = EnemyEntity(
        id = id, type = EnemyType.MEGA_BEETLE, x = xTile * TILE_SIZE, y = 13f * TILE_SIZE - 24f,
        vx = -52f, vy = 0f, width = 26f, height = 24f, facingRight = false,
        minX = minXTile * TILE_SIZE, maxX = maxXTile * TILE_SIZE, hp = hp, maxHp = hp,
        bossTitle = "مینی‌باس: سوسک غول‌پیکر"
    )

    fun skyCaptain(id: Int, xTile: Float, minXTile: Float, maxXTile: Float, hp: Int) = EnemyEntity(
        id = id, type = EnemyType.SKY_CAPTAIN, x = xTile * TILE_SIZE, y = 5.5f * TILE_SIZE,
        vx = -48f, vy = 0f, width = 26f, height = 26f, facingRight = false, baseY = 5.5f * TILE_SIZE,
        minX = minXTile * TILE_SIZE, maxX = maxXTile * TILE_SIZE, hp = hp, maxHp = hp,
        bossGrounded = false, bossAttackTimer = 1.6f, bossTitle = "مینی‌باس: کاپیتان آسمان"
    )

    fun magikoopa(id: Int, xTile: Float, minXTile: Float, maxXTile: Float, hp: Int) = EnemyEntity(
        id = id, type = EnemyType.MAGIKOOPA, x = xTile * TILE_SIZE, y = 12f * TILE_SIZE - 26f,
        vx = -38f, vy = 0f, width = 24f, height = 26f, facingRight = false,
        minX = minXTile * TILE_SIZE, maxX = maxXTile * TILE_SIZE, hp = hp, maxHp = hp,
        bossAttackTimer = 1.8f, bossTitle = "مینی‌باس: جادوگر کوپا"
    )

    fun mushroomBoss(id: Int, xTile: Float, minXTile: Float, maxXTile: Float, hp: Int, title: String) = EnemyEntity(
        id = id, type = EnemyType.MUSHROOM_BOSS, x = xTile * TILE_SIZE, y = 13f * TILE_SIZE - 32f,
        vx = -44f, vy = 0f, width = 30f, height = 32f, facingRight = false,
        minX = minXTile * TILE_SIZE, maxX = maxXTile * TILE_SIZE, hp = hp, maxHp = hp,
        bossGrounded = true, bossAttackTimer = 1.6f, bossTitle = title
    )

    fun turtleBoss(id: Int, xTile: Float, minXTile: Float, maxXTile: Float, hp: Int, title: String) = EnemyEntity(
        id = id, type = EnemyType.TURTLE_BOSS, x = xTile * TILE_SIZE, y = 13f * TILE_SIZE - 30f,
        vx = -55f, vy = 0f, width = 34f, height = 30f, facingRight = false,
        minX = minXTile * TILE_SIZE, maxX = maxXTile * TILE_SIZE, hp = hp, maxHp = hp,
        bossGrounded = true, bossPhaseTimer = 1.0f, bossTitle = title
    )

    fun flyingTurtleBoss(id: Int, xTile: Float, minXTile: Float, maxXTile: Float, hp: Int, title: String) = EnemyEntity(
        id = id, type = EnemyType.FLYING_TURTLE_BOSS, x = xTile * TILE_SIZE, y = 5.5f * TILE_SIZE,
        vx = -52f, vy = 0f, width = 32f, height = 32f, facingRight = false, baseY = 5.5f * TILE_SIZE,
        minX = minXTile * TILE_SIZE, maxX = maxXTile * TILE_SIZE, hp = hp, maxHp = hp,
        bossGrounded = false, bossPhaseTimer = 4.2f, bossAttackTimer = 1.2f, bossTitle = title
    )

    fun dragonBoss(id: Int, xTile: Float, minXTile: Float, maxXTile: Float, hp: Int, title: String) = EnemyEntity(
        id = id, type = EnemyType.DRAGON_BOSS, x = xTile * TILE_SIZE, y = 9f * TILE_SIZE - 40f,
        vx = -32f, vy = 0f, width = 40f, height = 40f, facingRight = false,
        minX = minXTile * TILE_SIZE, maxX = maxXTile * TILE_SIZE, hp = hp, maxHp = hp,
        bossGrounded = true, fireTimer = 1.8f, jumpTimer = 2.0f, bossTitle = title
    )

    fun worldBoss(
        id: Int,
        type: EnemyType,
        xTile: Float,
        minXTile: Float,
        maxXTile: Float,
        hp: Int,
        title: String,
        groundRow: Int = 13
    ): EnemyEntity {
        val isLargeBoss = type == EnemyType.SHADOW_KING ||
            type == EnemyType.FIRE_GIANT ||
            type == EnemyType.CAVE_HYDRA ||
            type == EnemyType.STORM_TITAN ||
            type == EnemyType.CYBER_OVERLORD ||
            type == EnemyType.ANCIENT_COLOSSUS ||
            type == EnemyType.SECRET_OVERLORD
        val w = if (isLargeBoss) 40f else 34f
        val h = if (isLargeBoss) 40f else 34f
        val isAirborne = type == EnemyType.STORM_DRAGON || type == EnemyType.STORM_TITAN
        val yStart = if (isAirborne) 5.5f * TILE_SIZE else groundRow * TILE_SIZE - h
        return EnemyEntity(
            id = id,
            type = type,
            x = xTile * TILE_SIZE,
            y = yStart,
            vx = -42f,
            vy = 0f,
            width = w,
            height = h,
            facingRight = false,
            baseY = yStart,
            minX = minXTile * TILE_SIZE,
            maxX = maxXTile * TILE_SIZE,
            hp = hp,
            maxHp = hp,
            bossGrounded = !isAirborne,
            bossAttackTimer = 1.4f,
            bossPhaseTimer = 2.4f,
            bossTitle = title
        )
    }

    fun coin(xTile: Float, yTile: Float) = ItemEntity(
        id = nextId(), type = ItemType.STATIC_COIN, x = xTile * TILE_SIZE, y = yTile * TILE_SIZE
    )

    fun buildOverworldScenery(widthTiles: Int, castleTileX: Int? = null): List<SceneryObject> {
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
        castleTileX?.let { list += SceneryObject(SceneryType.CASTLE, it, 13) }
        return list
    }

    fun buildThemeScenery(theme: LevelTheme, widthTiles: Int, castleTileX: Int? = null): List<SceneryObject> {
        val list = mutableListOf<SceneryObject>()
        var x = 4
        while (x < widthTiles - 16) {
            when (theme) {
                LevelTheme.FOREST -> {
                    list += SceneryObject(SceneryType.PINE_TREE, x, 13)
                    list += SceneryObject(SceneryType.BUSH_LARGE, x + 8, 13)
                    list += SceneryObject(SceneryType.CLOUD_MED, x + 12, 2)
                }
                LevelTheme.UNDERWATER -> {
                    list += SceneryObject(SceneryType.CORAL, x, 13)
                    list += SceneryObject(SceneryType.CORAL, x + 11, 13)
                }
                LevelTheme.DESERT, LevelTheme.ANCIENT_WORLD -> {
                    list += SceneryObject(SceneryType.PYRAMID, x, 13)
                    list += SceneryObject(SceneryType.PALM_TREE, x + 15, 13)
                    list += SceneryObject(SceneryType.CLOUD_SMALL, x + 10, 2)
                }
                LevelTheme.ICE, LevelTheme.SKY_ISLANDS, LevelTheme.STORM_LAND -> {
                    list += SceneryObject(SceneryType.CLOUD_LARGE, x, 3)
                    list += SceneryObject(SceneryType.CLOUD_MED, x + 14, 5)
                }
                LevelTheme.ABANDONED_CITY, LevelTheme.SHADOW_WORLD, LevelTheme.DARK_CASTLE, LevelTheme.SECRET_REALM -> {
                    list += SceneryObject(SceneryType.HILL_LARGE, x, 13)
                    list += SceneryObject(SceneryType.CLOUD_MED, x + 12, 3)
                }
                else -> {}
            }
            x += 28
        }
        castleTileX?.let { list += SceneryObject(SceneryType.CASTLE, it, 13) }
        return list
    }
}
