package com.example.game.levels

import com.example.game.levels.LevelBuilderHelpers.buildThemeScenery
import com.example.game.levels.LevelBuilderHelpers.emptyGrid
import com.example.game.levels.LevelBuilderHelpers.fillGround
import com.example.game.levels.LevelBuilderHelpers.goomba
import com.example.game.levels.LevelBuilderHelpers.koopa
import com.example.game.levels.LevelBuilderHelpers.nextId
import com.example.game.levels.LevelBuilderHelpers.worldBoss
import com.example.game.model.*

internal object EvolutionLevels {

    fun buildStage(flatIndex: Int): LevelDefinition {
        val safe = flatIndex.coerceIn(5, TOTAL_STORY_STAGES)
        val wNum = WorldCatalog.worldForStage(safe).worldNumber
        val stInWorld = WorldCatalog.stageInWorld(safe)
        if (wNum in 2..10 && stInWorld <= 2) {
            val built = when (wNum to stInWorld) {
                2 to 1 -> Worlds2To5Levels.buildWorld2_1()
                2 to 2 -> Worlds2To5Levels.buildWorld2_2()
                3 to 1 -> Worlds2To5Levels.buildWorld3_1Underwater()
                3 to 2 -> Worlds2To5Levels.buildWorld3_2Ice()
                4 to 1 -> Worlds2To5Levels.buildWorld4_1Fire()
                4 to 2 -> Worlds2To5Levels.buildWorld4_2FireBoss()
                5 to 1 -> Worlds2To5Levels.buildWorld5_1Desert()
                5 to 2 -> Worlds2To5Levels.buildWorld5_2DesertBoss()
                6 to 1 -> Worlds6To10Levels.buildWorld6_1Sky()
                6 to 2 -> Worlds6To10Levels.buildWorld6_2SkyBoss()
                7 to 1 -> Worlds6To10Levels.buildWorld7_1DarkCaves()
                7 to 2 -> Worlds6To10Levels.buildWorld7_2StormLand()
                8 to 1 -> Worlds6To10Levels.buildWorld8_1AbandonedCity()
                8 to 2 -> Worlds6To10Levels.buildWorld8_2ShadowWorld()
                9 to 1 -> Worlds6To10Levels.buildWorld9_1DarkCastle()
                9 to 2 -> Worlds6To10Levels.buildWorld9_2DarkCastleThrone()
                10 to 1 -> Worlds6To10Levels.buildWorld10_1AncientWorld()
                10 to 2 -> Worlds6To10Levels.buildWorld10_2SecretRealm()
                else -> World11To26Generator.buildStage(safe)
            }.copy(world = wNum, stage = stInWorld, flatStageIndex = safe)
            return injectBiomeSignatureEnemy(built, wNum, stInWorld)
        }
        return World11To26Generator.buildStage(safe)
    }

    private fun injectBiomeSignatureEnemy(level: LevelDefinition, wNum: Int, stInWorld: Int): LevelDefinition {
        val (sigType, challengeNote) = when (wNum) {
            2 -> EnemyType.TOXIC_CHOMPER to "گل سمی جنگل از زمین می‌جوشد؛ نزدیکش نشو و با آتش یا از بالا ضربه بزن!"
            3 -> if (stInWorld == 1) {
                EnemyType.VOLT_SPHERE to "گوی‌های برق در آب دریا شارژ می‌شوند؛ هنگام برق‌گرفتگی فاصله بگیر!"
            } else {
                EnemyType.SNOWMAN_ROLLER to "آدم‌برفی‌های غلتان یخ‌زده هستند؛ با گلوله آتشین یا پرش از بالا نابودشان کن!"
            }
            4 -> EnemyType.MAGMA_SLIME to "اسلایم گدازه روی زمین آتش می‌ریزد؛ یخ یا شلیک سرد نقطه ضعفش است!"
            5 -> EnemyType.SAND_SCORPION to "عقرب صحرا زره سنگین دارد؛ از پشت یا با اسلحه سنگین ضربه بزن!"
            6 -> EnemyType.CANDY_BOMBER to "بمب‌افکن آسمان شکلات انفجاری پرتاب می‌کند؛ از بالا هدفش بگیر!"
            7 -> EnemyType.VOLT_SPHERE to "گوی‌های رعد و برق هر چند ثانیه شارژ می‌شوند؛ با دقت شلیک کن!"
            8 -> EnemyType.BONE_NECROMANCER to "جادوگر استخوانی دشمنان را احضار می‌کند؛ اول خودش را شکست بده!"
            9 -> EnemyType.MAGMA_SLIME to "موجودات گدازه‌ای قلعه تاریک در برابر آتش مقاوم‌اند!"
            else -> EnemyType.CRYSTAL_PRISM to "منشور کریستال گلوله معمولی را بازتاب می‌دهد؛ با شمشیر یا انرژی بشکنش!"
        }
        val enemies = level.mainArea.enemies
        if (enemies.none { it.type == sigType }) {
            val wTiles = level.mainArea.widthTiles
            val spawnTileA = (wTiles * 0.34f).coerceIn(14f, (wTiles - 16).toFloat())
            val spawnTileB = (wTiles * 0.62f).coerceIn(20f, (wTiles - 12).toFloat())
            val spawnEnemy: (Float) -> EnemyEntity = { tileX ->
                when (sigType) {
                    EnemyType.TOXIC_CHOMPER -> LevelBuilderHelpers.toxicChomper(tileX)
                    EnemyType.SNOWMAN_ROLLER -> LevelBuilderHelpers.snowmanRoller(tileX)
                    EnemyType.VOLT_SPHERE -> LevelBuilderHelpers.voltSphere(tileX, 8f)
                    EnemyType.CANDY_BOMBER -> LevelBuilderHelpers.candyBomber(tileX, 6)
                    EnemyType.MAGMA_SLIME -> LevelBuilderHelpers.magmaSlime(tileX)
                    EnemyType.SAND_SCORPION -> LevelBuilderHelpers.sandScorpion(tileX)
                    EnemyType.BONE_NECROMANCER -> LevelBuilderHelpers.boneNecromancer(tileX)
                    EnemyType.CRYSTAL_PRISM -> LevelBuilderHelpers.crystalPrism(tileX, 8f)
                    else -> LevelBuilderHelpers.goomba(tileX)
                }
            }
            enemies.add(spawnEnemy(spawnTileA))
            if (wTiles >= 65) enemies.add(spawnEnemy(spawnTileB))
        }
        return if (level.stageChallengeText.isBlank()) {
            level.copy(stageChallengeText = challengeNote)
        } else level
    }

    fun buildBossRushStage(bossStep: Int): LevelDefinition {
        val bosses = listOf(
            Triple(EnemyType.MUSHROOM_BOSS, 12, "راند ۱: قارچ غول‌پیکر"),
            Triple(EnemyType.TURTLE_BOSS, 12, "راند ۲: لاکپشت یورش‌بر"),
            Triple(EnemyType.FLYING_TURTLE_BOSS, 12, "راند ۳: لاکپشت پرنده"),
            Triple(EnemyType.FOREST_GUARDIAN, 14, "راند ۴: نگهبان جنگل"),
            Triple(EnemyType.ICE_MONSTER, 16, "راند ۵: هیولای یخی"),
            Triple(EnemyType.FIRE_GIANT, 18, "راند ۶: غول آتش"),
            Triple(EnemyType.STONE_GUARDIAN, 20, "راند ۷: نگهبان سنگی"),
            Triple(EnemyType.STORM_DRAGON, 22, "راند ۸: اژدهای طوفان"),
            Triple(EnemyType.CAVE_HYDRA, 24, "راند ۹: هیدرای غار تاریک"),
            Triple(EnemyType.STORM_TITAN, 26, "راند ۱۰: تایتان طوفان"),
            Triple(EnemyType.CYBER_OVERLORD, 28, "راند ۱۱: فرمانروای سایبری"),
            Triple(EnemyType.SHADOW_KING, 30, "راند ۱۲: پادشاه سایه‌ها"),
            Triple(EnemyType.ANCIENT_COLOSSUS, 34, "راند ۱۳: غول سنگی باستان"),
            Triple(EnemyType.SECRET_OVERLORD, 40, "راند نهایی: فرمانروای افسانه‌ها")
        )
        val (bType, bHp, bTitle) = bosses[bossStep.coerceIn(0, bosses.lastIndex)]
        val w = 44
        val grid = emptyGrid(w)
        fillGround(grid, 0, w - 1, tileType = TileType.DARK_BRICK)
        for (y in 0..12) {
            grid[0][y] = TileCell(TileType.HARD_BLOCK)
            grid[w - 1][y] = TileCell(TileType.HARD_BLOCK)
        }
        grid[10][8] = TileCell(TileType.QUESTION, BlockContent.POWER_UP)
        grid[20][8] = TileCell(TileType.QUESTION, BlockContent.HEALTH_HEART)
        grid[30][8] = TileCell(TileType.QUESTION, BlockContent.AMMO_CRATE)
        val bossId = nextId()
        val boss = worldBoss(bossId, bType, xTile = 21f, minXTile = 4f, maxXTile = 39f, hp = bHp, title = bTitle)
        return LevelDefinition(
            world = 10, stage = bossStep + 1, flatStageIndex = bossStep + 1,
            name = "BOSS RUSH", persianTitle = "نبرد باس‌ها: $bTitle", timeLimit = 240,
            mainArea = LevelArea(
                widthTiles = w, theme = LevelTheme.DARK_CASTLE, weather = WeatherType.ASH_EMBERS,
                grid = grid, enemies = mutableListOf(boss), items = mutableListOf(),
                platforms = mutableListOf(), fireBars = mutableListOf(),
                bouncePads = mutableListOf(BouncePad(14f * TILE_SIZE, 13f * TILE_SIZE - 12f)),
                scenery = emptyList(), spawnX = 52f, spawnY = 180f,
                bossId = bossId, bossArenaStopX = 41f * TILE_SIZE
            )
        )
    }

    fun buildSurvivalArena(): LevelDefinition {
        val w = 48
        val grid = emptyGrid(w)
        fillGround(grid, 0, w - 1, tileType = TileType.GROUND)
        for (y in 0..12) {
            grid[0][y] = TileCell(TileType.HARD_BLOCK)
            grid[w - 1][y] = TileCell(TileType.HARD_BLOCK)
        }
        grid[12][9] = TileCell(TileType.QUESTION, BlockContent.WEAPON_CRATE)
        grid[24][8] = TileCell(TileType.QUESTION, BlockContent.HEALTH_HEART)
        grid[36][9] = TileCell(TileType.QUESTION, BlockContent.ELEMENT_ORB)
        return LevelDefinition(
            world = 2, stage = 1, flatStageIndex = 1,
            name = "SURVIVAL", persianTitle = "حالت بقا: موج‌های بی‌پایان", timeLimit = 999,
            mainArea = LevelArea(
                widthTiles = w, theme = LevelTheme.OVERWORLD, weather = WeatherType.THUNDERSTORM,
                grid = grid, enemies = mutableListOf(goomba(26f), koopa(34f, EnemyType.RED_KOOPA)),
                items = mutableListOf(), platforms = mutableListOf(), fireBars = mutableListOf(),
                bouncePads = mutableListOf(BouncePad(24f * TILE_SIZE, 13f * TILE_SIZE - 12f)),
                scenery = buildThemeScenery(LevelTheme.FOREST, w), spawnX = 140f, spawnY = 180f
            )
        )
    }
}
