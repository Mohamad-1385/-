package com.example.game.levels

import com.example.game.levels.LevelBuilderHelpers.aegisMage
import com.example.game.levels.LevelBuilderHelpers.armoredKoopa
import com.example.game.levels.LevelBuilderHelpers.blooper
import com.example.game.levels.LevelBuilderHelpers.bombOmb
import com.example.game.levels.LevelBuilderHelpers.boneNecromancer
import com.example.game.levels.LevelBuilderHelpers.buildSecretCellarSubArea
import com.example.game.levels.LevelBuilderHelpers.candyBomber
import com.example.game.levels.LevelBuilderHelpers.cheepCheep
import com.example.game.levels.LevelBuilderHelpers.coin
import com.example.game.levels.LevelBuilderHelpers.combatRobot
import com.example.game.levels.LevelBuilderHelpers.coreSentinel
import com.example.game.levels.LevelBuilderHelpers.crystalPrism
import com.example.game.levels.LevelBuilderHelpers.emptyGrid
import com.example.game.levels.LevelBuilderHelpers.fastRunner
import com.example.game.levels.LevelBuilderHelpers.fillGround
import com.example.game.levels.LevelBuilderHelpers.fillWaterPool
import com.example.game.levels.LevelBuilderHelpers.fireImp
import com.example.game.levels.LevelBuilderHelpers.giantBrute
import com.example.game.levels.LevelBuilderHelpers.goomba
import com.example.game.levels.LevelBuilderHelpers.hammerBro
import com.example.game.levels.LevelBuilderHelpers.iceGolemJr
import com.example.game.levels.LevelBuilderHelpers.invisibleStalker
import com.example.game.levels.LevelBuilderHelpers.koopa
import com.example.game.levels.LevelBuilderHelpers.mageAcolyte
import com.example.game.levels.LevelBuilderHelpers.magmaSlime
import com.example.game.levels.LevelBuilderHelpers.mimicChest
import com.example.game.levels.LevelBuilderHelpers.mimicClone
import com.example.game.levels.LevelBuilderHelpers.miniDragon
import com.example.game.levels.LevelBuilderHelpers.mirrorPhantom
import com.example.game.levels.LevelBuilderHelpers.nextId
import com.example.game.levels.LevelBuilderHelpers.piranha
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
import com.example.game.levels.LevelBuilderHelpers.podoboo
import com.example.game.levels.LevelBuilderHelpers.poisonShroom
import com.example.game.levels.LevelBuilderHelpers.sandScorpion
import com.example.game.levels.LevelBuilderHelpers.shadowAssassin
import com.example.game.levels.LevelBuilderHelpers.shieldKnight
import com.example.game.levels.LevelBuilderHelpers.sniperShyGuy
import com.example.game.levels.LevelBuilderHelpers.snowmanRoller
import com.example.game.levels.LevelBuilderHelpers.spikeTank
import com.example.game.levels.LevelBuilderHelpers.stoneGolem
import com.example.game.levels.LevelBuilderHelpers.summoner
import com.example.game.levels.LevelBuilderHelpers.toxicChomper
import com.example.game.levels.LevelBuilderHelpers.voltSphere
import com.example.game.levels.LevelBuilderHelpers.worldBoss
import com.example.game.model.*
import java.util.Random

internal object World11To26Generator {

    private enum class HazardFocus {
        SAW_BLADE,
        LASER_GATE,
        ELECTRIC_COIL,
        POISON_POOL,
        LAVA_POOL,
        QUICKSAND,
        SPIKE_TRAP,
        FIRE_BAR
    }

    private enum class EnemyKind {
        GOOMBA, RED_KOOPA, PARATROOPA, BOMB_OMB, HAMMER_BRO,
        ARMORED_KOOPA, FAST_RUNNER, POISON_SHROOM, FIRE_IMP, ICE_GOLEM_JR,
        SNIPER_SHYGUY, MAGE_ACOLYTE, GIANT_BRUTE, SHADOW_ASSASSIN,
        MINI_DRAGON, COMBAT_ROBOT, STONE_GOLEM, INVISIBLE_STALKER,
        SUMMONER, MIMIC_CLONE, SHIELD_KNIGHT, SPIKE_TANK,
        MIRROR_PHANTOM, AEGIS_MAGE, CORE_SENTINEL,
        TOXIC_CHOMPER, SNOWMAN_ROLLER, VOLT_SPHERE, CANDY_BOMBER,
        MAGMA_SLIME, SAND_SCORPION, BONE_NECROMANCER, CRYSTAL_PRISM
    }

    private data class WorldBlueprint(
        val theme: LevelTheme,
        val groundTile: TileType,
        val wallTile: TileType,
        val weather: WeatherType,
        val hazards: List<HazardFocus>,
        val enemies: List<EnemyKind>,
        val miniBoss: EnemyType,
        val finalBoss: EnemyType,
        val miniBossTitle: String,
        val finalBossTitle: String,
        val stageFlavorNames: List<String>,
        val isUnderwater: Boolean = false
    )

    private val blueprints: Map<Int, WorldBlueprint> = mapOf(
        11 to WorldBlueprint(
            LevelTheme.CANDY_VOID, TileType.BRICK, TileType.HARD_BLOCK, WeatherType.SNOW,
            listOf(HazardFocus.SAW_BLADE, HazardFocus.SPIKE_TRAP, HazardFocus.FIRE_BAR),
            listOf(EnemyKind.CANDY_BOMBER, EnemyKind.FAST_RUNNER, EnemyKind.BOMB_OMB, EnemyKind.MIMIC_CLONE, EnemyKind.POISON_SHROOM),
            EnemyType.MEGA_BEETLE, EnemyType.MUSHROOM_BOSS,
            "ملکه آبنبات‌های تیز", "غول ژله‌ای خلأ",
            listOf("گذرگاه کارامل", "برج مارشمالو", "کارگاه پشمک", "پل شکر سوخته", "تاج آبنباتی")
        ),
        12 to WorldBlueprint(
            LevelTheme.CLOCKWORK_GEARS, TileType.CASTLE_BRICK, TileType.HARD_BLOCK, WeatherType.ASH_EMBERS,
            listOf(HazardFocus.SAW_BLADE, HazardFocus.FIRE_BAR, HazardFocus.ELECTRIC_COIL),
            listOf(EnemyKind.VOLT_SPHERE, EnemyKind.COMBAT_ROBOT, EnemyKind.SPIKE_TANK, EnemyKind.ARMORED_KOOPA, EnemyKind.CORE_SENTINEL),
            EnemyType.GOOMBA_KNIGHT, EnemyType.STONE_GUARDIAN,
            "ساعت‌ساز فولادی", "تایتان چرخ‌دنده‌ها",
            listOf("اتاق پاندول", "تسمه‌نقاله برنجی", "دژ فنرهای کوکی", "موتورخانه بخار", "برج ساعت ابدی")
        ),
        13 to WorldBlueprint(
            LevelTheme.CRYSTAL_ABYSS, TileType.ICE_BLOCK, TileType.DARK_BRICK, WeatherType.SNOW,
            listOf(HazardFocus.LASER_GATE, HazardFocus.SPIKE_TRAP, HazardFocus.ELECTRIC_COIL),
            listOf(EnemyKind.CRYSTAL_PRISM, EnemyKind.SNOWMAN_ROLLER, EnemyKind.ICE_GOLEM_JR, EnemyKind.AEGIS_MAGE, EnemyKind.MIRROR_PHANTOM),
            EnemyType.MAGIKOOPA, EnemyType.ICE_MONSTER,
            "جادوگر بلورین", "افسانه الماس سیاه",
            listOf("دالان منشور", "پرتگاه لیزری", "غار بازتاب", "پل یاقوت کبود", "قلب بلورین")
        ),
        14 to WorldBlueprint(
            LevelTheme.BONE_GRAVEYARD, TileType.DARK_BRICK, TileType.CASTLE_BRICK, WeatherType.ASH_EMBERS,
            listOf(HazardFocus.POISON_POOL, HazardFocus.SPIKE_TRAP, HazardFocus.SAW_BLADE),
            listOf(EnemyKind.BONE_NECROMANCER, EnemyKind.SHADOW_ASSASSIN, EnemyKind.SUMMONER, EnemyKind.INVISIBLE_STALKER, EnemyKind.SHIELD_KNIGHT),
            EnemyType.CAVE_HYDRA, EnemyType.SHADOW_KING,
            "نگهبان مقبره", "پادشاه اسکلت‌ها",
            listOf("سردابه خاکستر", "دره استخوانی", "پل ارواح", "آرامگاه مومیایی", "تخت مرگ خاموش")
        ),
        15 to WorldBlueprint(
            LevelTheme.NEON_CYBERGRID, TileType.DARK_BRICK, TileType.HARD_BLOCK, WeatherType.THUNDERSTORM,
            listOf(HazardFocus.LASER_GATE, HazardFocus.ELECTRIC_COIL, HazardFocus.SAW_BLADE),
            listOf(EnemyKind.VOLT_SPHERE, EnemyKind.COMBAT_ROBOT, EnemyKind.CORE_SENTINEL, EnemyKind.SNIPER_SHYGUY, EnemyKind.MIRROR_PHANTOM),
            EnemyType.SKY_CAPTAIN, EnemyType.CYBER_OVERLORD,
            "مأمور فایروال", "فرمانروای نئون",
            listOf("بزرگراه پالس", "برج کدهای شکسته", "دروازه لیزر آبی", "هسته دیتا", "دژ هوش سایبری")
        ),
        16 to WorldBlueprint(
            LevelTheme.MUSHROOM_GALAXY, TileType.CLOUD_PLATFORM, TileType.BRICK, WeatherType.SANDSTORM,
            listOf(HazardFocus.SAW_BLADE, HazardFocus.POISON_POOL, HazardFocus.LASER_GATE),
            listOf(EnemyKind.TOXIC_CHOMPER, EnemyKind.POISON_SHROOM, EnemyKind.MINI_DRAGON, EnemyKind.MAGE_ACOLYTE, EnemyKind.FAST_RUNNER),
            EnemyType.FOREST_GUARDIAN, EnemyType.STORM_DRAGON,
            "ارباب هاگ‌های فضایی", "اژدهای سحابی قارچ",
            listOf("کمربند هاگ", "قمر اسپور", "مدار شبرنگ", "رینگ قارچ غول‌پیکر", "هسته کهکشان")
        ),
        17 to WorldBlueprint(
            LevelTheme.MIRROR_LABYRINTH, TileType.ICE_BLOCK, TileType.HARD_BLOCK, WeatherType.SNOW,
            listOf(HazardFocus.LASER_GATE, HazardFocus.SAW_BLADE, HazardFocus.SPIKE_TRAP),
            listOf(EnemyKind.CRYSTAL_PRISM, EnemyKind.MIRROR_PHANTOM, EnemyKind.SNOWMAN_ROLLER, EnemyKind.AEGIS_MAGE, EnemyKind.INVISIBLE_STALKER),
            EnemyType.TURTLE_BOSS, EnemyType.SHADOW_KING,
            "دوقلوی آینه‌ای", "حاکم بازتاب‌ها",
            listOf("راهروی توهم", "تالار دوچهره", "هزارتوی شیشه‌ای", "منشور معکوس", "آینه شکسته نهایی")
        ),
        18 to WorldBlueprint(
            LevelTheme.MAGMA_FACTORY, TileType.CASTLE_BRICK, TileType.DARK_BRICK, WeatherType.ASH_EMBERS,
            listOf(HazardFocus.LAVA_POOL, HazardFocus.FIRE_BAR, HazardFocus.SAW_BLADE),
            listOf(EnemyKind.MAGMA_SLIME, EnemyKind.FIRE_IMP, EnemyKind.GIANT_BRUTE, EnemyKind.SPIKE_TANK, EnemyKind.COMBAT_ROBOT),
            EnemyType.FIRE_GIANT, EnemyType.DRAGON_BOSS,
            "ناظر کوره", "اژدهای مذاب صنعتی",
            listOf("کوره شماره یک", "لوله‌های گدازه", "پرس فولاد داغ", "پل آتشفشان", "قلب کارخانه ماگما")
        ),
        19 to WorldBlueprint(
            LevelTheme.HAUNTED_OCEAN, TileType.SAND_BLOCK, TileType.DARK_BRICK, WeatherType.RAIN,
            listOf(HazardFocus.POISON_POOL, HazardFocus.ELECTRIC_COIL, HazardFocus.SAW_BLADE),
            listOf(EnemyKind.BONE_NECROMANCER, EnemyKind.INVISIBLE_STALKER, EnemyKind.SHADOW_ASSASSIN, EnemyKind.AEGIS_MAGE, EnemyKind.POISON_SHROOM),
            EnemyType.FLYING_TURTLE_BOSS, EnemyType.CAVE_HYDRA,
            "کاپیتان کشتی غرق‌شده", "هیدرای دودمان دریا",
            listOf("اسکله نفرین‌شده", "گودال فانوس‌ها", "لاشه‌ی ناوگان", "غار مرجان شبح", "تختگاه اعماق"),
            isUnderwater = true
        ),
        20 to WorldBlueprint(
            LevelTheme.ORIGAMI_SKY, TileType.CLOUD_PLATFORM, TileType.BRICK, WeatherType.RAIN,
            listOf(HazardFocus.SAW_BLADE, HazardFocus.LASER_GATE, HazardFocus.FIRE_BAR),
            listOf(EnemyKind.CANDY_BOMBER, EnemyKind.FAST_RUNNER, EnemyKind.PARATROOPA, EnemyKind.SNIPER_SHYGUY, EnemyKind.MINI_DRAGON),
            EnemyType.SKY_CAPTAIN, EnemyType.STORM_TITAN,
            "فرمانده درنای کاغذی", "تایتان بادهای تاشده",
            listOf("دشت کاغذی", "برج بادبادک", "پل مثلث‌ها", "قصر اریگامی", "اوج بادگیر")
        ),
        21 to WorldBlueprint(
            LevelTheme.GRAVITY_RIFT, TileType.DARK_BRICK, TileType.ICE_BLOCK, WeatherType.THUNDERSTORM,
            listOf(HazardFocus.LASER_GATE, HazardFocus.ELECTRIC_COIL, HazardFocus.FIRE_BAR),
            listOf(EnemyKind.VOLT_SPHERE, EnemyKind.CORE_SENTINEL, EnemyKind.MIRROR_PHANTOM, EnemyKind.MAGE_ACOLYTE, EnemyKind.CRYSTAL_PRISM),
            EnemyType.STONE_GUARDIAN, EnemyType.CYBER_OVERLORD,
            "نگهبان تکینگی", "ارباب سیاه‌چاله",
            listOf("مرز بی‌وزنی", "سکوهای معلق", "تونل گرانش", "رینگ شتاب", "مرکز شکاف")
        ),
        22 to WorldBlueprint(
            LevelTheme.TOXIC_JUNGLE, TileType.GROUND, TileType.BRICK, WeatherType.RAIN,
            listOf(HazardFocus.POISON_POOL, HazardFocus.SPIKE_TRAP, HazardFocus.SAW_BLADE),
            listOf(EnemyKind.TOXIC_CHOMPER, EnemyKind.POISON_SHROOM, EnemyKind.SUMMONER, EnemyKind.GIANT_BRUTE, EnemyKind.FAST_RUNNER),
            EnemyType.FOREST_GUARDIAN, EnemyType.CAVE_HYDRA,
            "نگهبان مرداب سمی", "هیدرای باتلاق سیاه",
            listOf("ریشه‌های اسیدی", "باتلاق بخار", "تونل گیاهان گوشتخوار", "دژ جلبک‌ها", "چشمه زهر ابدی")
        ),
        23 to WorldBlueprint(
            LevelTheme.OBSIDIAN_CITADEL, TileType.DARK_BRICK, TileType.CASTLE_BRICK, WeatherType.ASH_EMBERS,
            listOf(HazardFocus.LAVA_POOL, HazardFocus.LASER_GATE, HazardFocus.FIRE_BAR),
            listOf(EnemyKind.MAGMA_SLIME, EnemyKind.SHIELD_KNIGHT, EnemyKind.FIRE_IMP, EnemyKind.STONE_GOLEM, EnemyKind.BONE_NECROMANCER),
            EnemyType.FIRE_GIANT, EnemyType.ANCIENT_COLOSSUS,
            "سردار شمشیر سیاه", "غول ابسیدین",
            listOf("دروازه شیشه سیاه", "حیاط شمشیرها", "دیواره‌های گدازه", "تالار نگهبانان", "ارگ نهایی سنگ")
        ),
        24 to WorldBlueprint(
            LevelTheme.GOLDEN_MIRAGE, TileType.SAND_BLOCK, TileType.HARD_BLOCK, WeatherType.SANDSTORM,
            listOf(HazardFocus.QUICKSAND, HazardFocus.SAW_BLADE, HazardFocus.LASER_GATE),
            listOf(EnemyKind.SAND_SCORPION, EnemyKind.SNIPER_SHYGUY, EnemyKind.MIMIC_CLONE, EnemyKind.STONE_GOLEM, EnemyKind.CORE_SENTINEL),
            EnemyType.STONE_GUARDIAN, EnemyType.ANCIENT_COLOSSUS,
            "پاسبان گنج فراموش‌شده", "فرعون سراب طلایی",
            listOf("تپه‌های زرین", "واحه فریبنده", "هرم آفتاب", "دالان ماسه روان", "معبد خورشید ابدی")
        ),
        25 to WorldBlueprint(
            LevelTheme.CHRONO_CHAOS, TileType.CASTLE_BRICK, TileType.ICE_BLOCK, WeatherType.THUNDERSTORM,
            listOf(HazardFocus.LASER_GATE, HazardFocus.SAW_BLADE, HazardFocus.ELECTRIC_COIL, HazardFocus.FIRE_BAR),
            listOf(EnemyKind.VOLT_SPHERE, EnemyKind.CRYSTAL_PRISM, EnemyKind.CORE_SENTINEL, EnemyKind.MIRROR_PHANTOM, EnemyKind.SUMMONER),
            EnemyType.STORM_TITAN, EnemyType.CYBER_OVERLORD,
            "ساعت‌شکن زمان", "ارباب آشوب زمان",
            listOf("ثانیه شکسته", "مارپیچ گذشته", "پرتگاه آینده", "تلاقی زمان‌ها")
        ),
        26 to WorldBlueprint(
            LevelTheme.OMEGA_THRONE, TileType.DARK_BRICK, TileType.CASTLE_BRICK, WeatherType.ASH_EMBERS,
            listOf(HazardFocus.LAVA_POOL, HazardFocus.LASER_GATE, HazardFocus.SAW_BLADE, HazardFocus.FIRE_BAR),
            listOf(EnemyKind.MAGMA_SLIME, EnemyKind.BONE_NECROMANCER, EnemyKind.TOXIC_CHOMPER, EnemyKind.CRYSTAL_PRISM, EnemyKind.VOLT_SPHERE, EnemyKind.SNOWMAN_ROLLER),
            EnemyType.SHADOW_KING, EnemyType.SECRET_OVERLORD,
            "سردار امگا", "امپراتور نهایی امگا",
            listOf("ورودی تختگاه", "گذرگاه آزمایش نهایی", "سالن سایه‌ها و آتش", "نبرد نهایی امگا")
        )
    )

    private val blockRewards = listOf(
        BlockContent.POWER_UP,
        BlockContent.ONE_UP,
        BlockContent.GIANT_MUSHROOM,
        BlockContent.SPEED_MUSHROOM,
        BlockContent.ARMOR_MUSHROOM,
        BlockContent.INVISIBILITY_MUSHROOM,
        BlockContent.MULTI_JUMP_MUSHROOM,
        BlockContent.MAGNET_MUSHROOM,
        BlockContent.STAR,
        BlockContent.ICE_FLOWER,
        BlockContent.ELECTRIC_FLOWER,
        BlockContent.WIND_FLOWER,
        BlockContent.SHADOW_FLOWER,
        BlockContent.LIGHT_FLOWER,
        BlockContent.POISON_FLOWER,
        BlockContent.HEALTH_HEART,
        BlockContent.SHIELD,
        BlockContent.ENERGY_ELIXIR,
        BlockContent.WEAPON_CRATE,
        BlockContent.AMMO_CRATE,
        BlockContent.TREASURE_CHEST,
        BlockContent.MYTHIC_RELIC,
        BlockContent.ELEMENT_ORB,
        BlockContent.FLYING_LEAF,
        BlockContent.COIN,
        BlockContent.MULTI_COIN
    )

    private fun blueprintForWorld(wNum: Int, meta: WorldMeta): WorldBlueprint {
        blueprints[wNum]?.let { return it }
        val isUnder = meta.theme == LevelTheme.UNDERWATER || meta.theme == LevelTheme.HAUNTED_OCEAN
        val groundTile = when (meta.theme) {
            LevelTheme.ICE, LevelTheme.CRYSTAL_ABYSS, LevelTheme.MIRROR_LABYRINTH -> TileType.ICE_BLOCK
            LevelTheme.DESERT, LevelTheme.GOLDEN_MIRAGE, LevelTheme.ANCIENT_WORLD -> TileType.SAND_BLOCK
            LevelTheme.FOREST, LevelTheme.TOXIC_JUNGLE -> TileType.GROUND
            LevelTheme.SKY_ISLANDS, LevelTheme.ORIGAMI_SKY, LevelTheme.MUSHROOM_GALAXY -> TileType.CLOUD_PLATFORM
            LevelTheme.FIRE_LAND, LevelTheme.MAGMA_FACTORY, LevelTheme.CLOCKWORK_GEARS -> TileType.CASTLE_BRICK
            else -> TileType.DARK_BRICK
        }
        val wallTile = if (wNum % 2 == 0) TileType.HARD_BLOCK else TileType.CASTLE_BRICK
        val weather = when (meta.theme) {
            LevelTheme.ICE, LevelTheme.CRYSTAL_ABYSS, LevelTheme.MIRROR_LABYRINTH, LevelTheme.CANDY_VOID -> WeatherType.SNOW
            LevelTheme.DESERT, LevelTheme.GOLDEN_MIRAGE, LevelTheme.MUSHROOM_GALAXY -> WeatherType.SANDSTORM
            LevelTheme.FIRE_LAND, LevelTheme.MAGMA_FACTORY, LevelTheme.OBSIDIAN_CITADEL, LevelTheme.OMEGA_THRONE, LevelTheme.BONE_GRAVEYARD -> WeatherType.ASH_EMBERS
            LevelTheme.STORM_LAND, LevelTheme.NEON_CYBERGRID, LevelTheme.GRAVITY_RIFT, LevelTheme.CHRONO_CHAOS -> WeatherType.THUNDERSTORM
            else -> WeatherType.RAIN
        }
        val allHazards = HazardFocus.entries
        val h1 = allHazards[wNum % allHazards.size]
        val h2 = allHazards[(wNum * 3 + 1) % allHazards.size]
        val h3 = allHazards[(wNum * 5 + 2) % allHazards.size]
        val signatureEnemy = signatureEnemyForTheme(meta.theme)
        val allKinds = EnemyKind.entries
        val ePool = (listOf(signatureEnemy) + (0 until 4).map { idx -> allKinds[(wNum * 3 + idx * 5) % allKinds.size] }).distinct()
        val miniBossPool = listOf(
            EnemyType.GOOMBA_KNIGHT, EnemyType.MEGA_BEETLE, EnemyType.SKY_CAPTAIN,
            EnemyType.MAGIKOOPA, EnemyType.MUSHROOM_BOSS, EnemyType.TURTLE_BOSS,
            EnemyType.FLYING_TURTLE_BOSS, EnemyType.FOREST_GUARDIAN, EnemyType.STONE_GUARDIAN
        )
        val finalBossPool = listOf(
            EnemyType.ICE_MONSTER, EnemyType.FIRE_GIANT, EnemyType.STORM_DRAGON,
            EnemyType.CAVE_HYDRA, EnemyType.STORM_TITAN, EnemyType.CYBER_OVERLORD,
            EnemyType.SHADOW_KING, EnemyType.ANCIENT_COLOSSUS, EnemyType.SECRET_OVERLORD,
            EnemyType.DRAGON_BOSS
        )
        val wLabel = WorldCatalog.toPersianDigits(wNum)
        return WorldBlueprint(
            theme = meta.theme,
            groundTile = groundTile,
            wallTile = wallTile,
            weather = weather,
            hazards = listOf(h1, h2, h3).distinct(),
            enemies = ePool,
            miniBoss = miniBossPool[wNum % miniBossPool.size],
            finalBoss = finalBossPool[(wNum * 3) % finalBossPool.size],
            miniBossTitle = "نگهبان میانی ${meta.shortTitle}",
            finalBossTitle = "فرمانروای دنیای $wLabel (${meta.shortTitle})",
            stageFlavorNames = listOf(
                "ورودی ${meta.shortTitle}",
                "گذرگاه تله‌های ${meta.shortTitle}",
                "آزمون میان‌راهی ${meta.shortTitle}",
                "تختگاه نهایی ${meta.shortTitle}"
            ),
            isUnderwater = isUnder
        )
    }

    fun buildStage(flatIndex: Int): LevelDefinition {
        val s = flatIndex.coerceIn(5, TOTAL_STORY_STAGES)
        val meta = WorldCatalog.worldForStage(s)
        val wNum = meta.worldNumber
        val stInWorld = WorldCatalog.stageInWorld(s)
        val isWorldFinale = stInWorld == meta.stageIndices.size
        val isMidBossStage = !isWorldFinale && stInWorld == 3
        val hasBossArena = isWorldFinale || isMidBossStage

        val bp = blueprintForWorld(wNum, meta)
        val rng = Random(s * 7919L + wNum * 131L + 37L)

        val segCount = 4 + (rng.nextInt(2)) + (if (isWorldFinale) 1 else 0)
        val estimatedWidth = 22 + segCount * 24 + (if (hasBossArena) 46 else 22) + (s % 13)
        val w = estimatedWidth.coerceIn(148, 240)

        val grid = emptyGrid(w)
        val enemies = mutableListOf<EnemyEntity>()
        val items = mutableListOf<ItemEntity>()
        val platforms = mutableListOf<MovingPlatform>()
        val fireBars = mutableListOf<FireBar>()
        val bouncePads = mutableListOf<BouncePad>()
        val tntCrates = mutableListOf<TntCrate>()

        val gTile = bp.groundTile
        val wTile = bp.wallTile

        // Safe opening platform with unique chest cluster
        val startEnd = 16 + rng.nextInt(4)
        if (bp.isUnderwater) {
            fillWaterPool(grid, 0, w - 1, surfaceRow = 2, bottomFloorRow = 13, floorType = gTile)
        } else {
            fillGround(grid, 0, startEnd, 13, gTile)
        }

        // Opening unique block cluster (1 lone, 2 side-by-side, or 3 staggered)
        placeChestCluster(grid, enemies, items, 6 + rng.nextInt(4), 9, rng, s, allowMimic = false)

        // Architecture segment pool (shuffled per stage so no two stages share a layout!)
        val segmentTypes = (0..7).toMutableList()
        segmentTypes.shuffle(rng)

        var cursor = startEnd + 1
        var checkpointPlaced = false
        val maxBodyX = if (hasBossArena) w - 50 else w - 26
        var subAreaPipeX: Int? = null
        val wantSecretPipe = rng.nextInt(10) < 6

        var segIdx = 0
        while (cursor < maxBodyX - 18) {
            val segKind = segmentTypes[segIdx % segmentTypes.size]
            val segLen = (18 + rng.nextInt(8)).coerceAtMost(maxBodyX - cursor)
            val segEnd = cursor + segLen - 1
            val hazard = bp.hazards[rng.nextInt(bp.hazards.size)]

            if (!bp.isUnderwater) {
                fillGround(grid, cursor, segEnd, 13, gTile)
            }

            when (segKind) {
                0 -> buildFortressHallway(grid, enemies, items, fireBars, cursor, segEnd, bp, rng, s)
                1 -> buildDualLevelBridge(grid, enemies, items, platforms, cursor, segEnd, bp, rng, s)
                2 -> buildSteppedPyramid(grid, enemies, items, bouncePads, cursor, segEnd, bp, rng, s)
                3 -> buildHazardPitCrossing(grid, enemies, items, platforms, fireBars, cursor, segEnd, bp, hazard, rng, s)
                4 -> buildSawAndLaserGauntlet(grid, enemies, items, fireBars, cursor, segEnd, bp, rng, s)
                5 -> buildBounceTower(grid, enemies, items, bouncePads, cursor, segEnd, bp, rng, s)
                6 -> buildMimicAmbushChamber(grid, enemies, items, tntCrates, cursor, segEnd, bp, rng, s)
                else -> buildZigZagCliffs(grid, enemies, items, platforms, cursor, segEnd, bp, rng, s)
            }

            // Place a varied ?/chest cluster inside this segment at a varied height
            val clusterX = cursor + 4 + rng.nextInt((segLen - 9).coerceAtLeast(1))
            val clusterRow = if (rng.nextBoolean()) 8 else 9
            if (grid[clusterX][clusterRow].type == TileType.EMPTY) {
                placeChestCluster(grid, enemies, items, clusterX, clusterRow, rng, s, allowMimic = true)
            }

            // Optional secret warp pipe to cellar sub-area
            if (wantSecretPipe && subAreaPipeX == null && segIdx == 1 && segEnd - cursor >= 10) {
                val px = cursor + segLen / 2
                if (!bp.isUnderwater) {
                    placePipe(grid, px, 2, 13, WarpTarget(toSubArea = true, destX = 2.5f * TILE_SIZE, destY = 10f * TILE_SIZE))
                    // Clear space right above pipe
                    grid[px][10] = TileCell(TileType.EMPTY)
                    grid[px + 1][10] = TileCell(TileType.EMPTY)
                    subAreaPipeX = px
                }
            }

            // Add checkpoint roughly halfway through
            if (!checkpointPlaced && cursor > maxBodyX * 0.48f) {
                placeCheckpoint(grid, segEnd - 1, 13)
                checkpointPlaced = true
            }

            cursor = segEnd + 1
            segIdx++
        }

        // Fill remaining floor up to arena / flagpole
        if (!bp.isUnderwater && cursor < w) {
            fillGround(grid, cursor, w - 1, 13, gTile)
        }
        if (!checkpointPlaced && maxBodyX > 30) {
            placeCheckpoint(grid, (maxBodyX - 4).coerceIn(22, w - 25), 13)
        }

        // Build Finale Boss Arena OR Victory Staircase + Flagpole
        var bossId: Int? = null
        var bossStopX: Float? = null
        var flagpoleX: Float? = null
        var castleDoorX: Float? = null

        if (hasBossArena) {
            val arenaStart = (w - 44).coerceAtLeast(cursor + 2)
            if (!bp.isUnderwater) {
                fillGround(grid, arenaStart, w - 1, 13, bp.wallTile)
            }
            // Arena fortress framing (inspired by classic 1-4!)
            placeWall(grid, w - 1, 0, 12, bp.wallTile)
            placeWall(grid, w - 2, 0, 12, bp.wallTile)
            // Ceiling with dramatic arches
            for (ax in arenaStart until (w - 2)) {
                if ((ax - arenaStart) % 4 != 2) {
                    grid[ax][1] = TileCell(bp.wallTile)
                }
                grid[ax][0] = TileCell(bp.wallTile)
            }
            // Arena ledges & supply blocks
            val leftLedge = arenaStart + 7
            val rightLedge = arenaStart + 25
            placeRow(grid, leftLedge, leftLedge + 4, 9, bp.wallTile)
            placeRow(grid, rightLedge, rightLedge + 4, 9, bp.wallTile)
            grid[leftLedge + 2][6] = TileCell(TileType.QUESTION, BlockContent.HEALTH_HEART, 1)
            grid[arenaStart + 18][8] = TileCell(TileType.QUESTION, BlockContent.AMMO_CRATE, 1)
            grid[rightLedge + 2][6] = TileCell(TileType.QUESTION, BlockContent.SHIELD, 1)
            bouncePads += BouncePad((arenaStart + 5) * TILE_SIZE, 13f * TILE_SIZE - 12f)
            bouncePads += BouncePad((arenaStart + 31) * TILE_SIZE, 13f * TILE_SIZE - 12f)

            // Signature arena traps (like 1-4 firebars / saw blades!)
            if (isWorldFinale) {
                fireBars += FireBar(
                    centerX = (arenaStart + 18) * TILE_SIZE + 8f,
                    centerY = 5.5f * TILE_SIZE,
                    count = 5,
                    angularSpeed = if (s >= 90) 1.55f else 1.25f
                )
            }
            if (wNum >= 15 && isWorldFinale) {
                grid[arenaStart + 14][12] = TileCell(TileType.SAW_BLADE)
                grid[arenaStart + 24][12] = TileCell(TileType.SAW_BLADE)
            }

            // Spawn Boss with scaling HP up to Stage 100!
            val bId = nextId()
            bossId = bId
            val bossType = if (isWorldFinale) bp.finalBoss else bp.miniBoss
            val hpScale = (if (isWorldFinale) 24 + (wNum / 2) * 3 else 14 + (wNum / 2) * 2) + (if (s == TOTAL_STORY_STAGES) 20 else 0)
            val bossTitle = if (isWorldFinale) {
                "باس دنیای ${WorldCatalog.toPersianDigits(wNum)}: ${bp.finalBossTitle}"
            } else {
                "مینی‌باس ${WorldCatalog.stageLabel(s)}: ${bp.miniBossTitle}"
            }
            enemies += worldBoss(
                id = bId,
                type = bossType,
                xTile = (arenaStart + 26).toFloat(),
                minXTile = (arenaStart + 3).toFloat(),
                maxXTile = (w - 6).toFloat(),
                hp = hpScale.coerceAtMost(140),
                title = bossTitle
            )
            // Flagpole right behind the boss chamber (unlocked once boss dies)
            val fpTile = w - 6
            placeFlagpole(grid, fpTile, 13)
            flagpoleX = fpTile * TILE_SIZE + 8f
            castleDoorX = (w - 3) * TILE_SIZE
            bossStopX = (arenaStart + 2) * TILE_SIZE
        } else {
            val stairX = w - 18
            placeStairUp(grid, stairX, 5, 13)
            val fpTile = w - 10
            placeFlagpole(grid, fpTile, 13)
            flagpoleX = fpTile * TILE_SIZE + 8f
            castleDoorX = (w - 5) * TILE_SIZE
            // One extra guard near finale staircase
            enemies += createEnemy(bp.enemies[rng.nextInt(bp.enemies.size)], (stairX - 3).toFloat(), 12, bp.isUnderwater)
        }

        // Sub-area cellar if warp pipe was placed
        val subArea = subAreaPipeX?.let { px ->
            val bonus = when (rng.nextInt(4)) {
                0 -> BlockContent.MYTHIC_RELIC
                1 -> BlockContent.ELEMENT_ORB
                2 -> BlockContent.REVIVAL_TOTEM
                else -> BlockContent.WEAPON_CRATE
            }
            buildSecretCellarSubArea(
                theme = bp.theme,
                exitX = (px + 2) * TILE_SIZE,
                exitY = 10f * TILE_SIZE,
                bonusItem = bonus,
                hasTrap = rng.nextBoolean()
            )
        }

        val flavor = bp.stageFlavorNames.getOrElse(stInWorld - 1) { "منطقه ویژه ${WorldCatalog.stageLabel(s)}" }
        val scenery = buildBizarreScenery(bp.theme, w, if (!hasBossArena) w - 6 else null)

        // Ensure spawn area has zero overlapping solid walls or lethal tiles
        for (sx in 1..4) {
            for (sy in 9..12) {
                grid[sx][sy] = TileCell(TileType.EMPTY)
            }
        }

        // Add subtle signature trap right inside the stage if RNG missed it so every generated stage feels distinct
        if (!bp.isUnderwater) {
            val sigX = (startEnd + 8).coerceIn(22, w - 30)
            if (grid[sigX][12].type == TileType.EMPTY) {
                val primaryHazard = bp.hazards.first()
                when (primaryHazard) {
                    HazardFocus.SAW_BLADE -> grid[sigX][12] = TileCell(TileType.SAW_BLADE)
                    HazardFocus.LASER_GATE -> {
                        grid[sigX][9] = TileCell(TileType.LASER_GATE)
                        grid[sigX][10] = TileCell(TileType.LASER_GATE)
                        grid[sigX][11] = TileCell(TileType.LASER_GATE)
                    }
                    HazardFocus.ELECTRIC_COIL -> grid[sigX][12] = TileCell(TileType.ELECTRIC_COIL)
                    else -> grid[sigX][12] = TileCell(TileType.SPIKE_TRAP)
                }
            }
        }

        // Guarantee at least one biome-exclusive signature enemy early in the stage so every chapter feels unmistakable
        if (!bp.isUnderwater) {
            val sigEnemyX = (startEnd + 5).coerceIn(19, w - 34)
            enemies += createEnemy(signatureEnemyForTheme(bp.theme), sigEnemyX.toFloat(), 11, false)
        }

        val challengeText = buildStageChallengeText(bp.theme, wNum, stInWorld, isWorldFinale)

        return LevelDefinition(
            world = wNum,
            stage = stInWorld,
            flatStageIndex = s,
            name = "WORLD $wNum-$stInWorld",
            persianTitle = "${WorldCatalog.stageLabel(s)} • $flavor",
            timeLimit = if (hasBossArena) 420 else 360,
            mainArea = LevelArea(
                widthTiles = w,
                theme = bp.theme,
                weather = bp.weather,
                grid = grid,
                enemies = enemies,
                items = items,
                platforms = platforms,
                fireBars = fireBars,
                bouncePads = bouncePads,
                tntCrates = tntCrates,
                scenery = scenery,
                spawnX = 2.5f * TILE_SIZE,
                spawnY = if (bp.isUnderwater) 8f * TILE_SIZE else 11f * TILE_SIZE,
                flagpoleX = flagpoleX,
                castleDoorX = castleDoorX,
                bossId = bossId,
                bossArenaStopX = bossStopX,
                isUnderwaterStage = bp.isUnderwater
            ),
            subArea = subArea,
            stageChallengeText = challengeText
        )
    }

    private fun signatureEnemyForTheme(theme: LevelTheme): EnemyKind = when (theme) {
        LevelTheme.TOXIC_JUNGLE, LevelTheme.FOREST, LevelTheme.MUSHROOM_GALAXY -> EnemyKind.TOXIC_CHOMPER
        LevelTheme.ICE, LevelTheme.CRYSTAL_ABYSS -> EnemyKind.SNOWMAN_ROLLER
        LevelTheme.STORM_LAND, LevelTheme.NEON_CYBERGRID, LevelTheme.CLOCKWORK_GEARS, LevelTheme.GRAVITY_RIFT, LevelTheme.CHRONO_CHAOS -> EnemyKind.VOLT_SPHERE
        LevelTheme.CANDY_VOID, LevelTheme.ORIGAMI_SKY -> EnemyKind.CANDY_BOMBER
        LevelTheme.FIRE_LAND, LevelTheme.MAGMA_FACTORY, LevelTheme.OBSIDIAN_CITADEL, LevelTheme.OMEGA_THRONE -> EnemyKind.MAGMA_SLIME
        LevelTheme.DESERT, LevelTheme.GOLDEN_MIRAGE, LevelTheme.ANCIENT_WORLD -> EnemyKind.SAND_SCORPION
        LevelTheme.BONE_GRAVEYARD, LevelTheme.SHADOW_WORLD, LevelTheme.HAUNTED_OCEAN, LevelTheme.DARK_CASTLE -> EnemyKind.BONE_NECROMANCER
        LevelTheme.MIRROR_LABYRINTH -> EnemyKind.CRYSTAL_PRISM
        else -> EnemyKind.TOXIC_CHOMPER
    }

    private fun buildStageChallengeText(theme: LevelTheme, wNum: Int, stInWorld: Int, isWorldFinale: Boolean): String {
        val core = when (theme) {
            LevelTheme.TOXIC_JUNGLE, LevelTheme.FOREST, LevelTheme.MUSHROOM_GALAXY ->
                "چالش: گل‌های سمی گوشتخوار! روی سرشان نپرید؛ با آتش، تیر یا شمشیر نابودشان کنید."
            LevelTheme.ICE ->
                "چالش: آدم‌برفی‌های غلتان! در برابر یخ مقاومند؛ با آتش ۲ برابر سریع‌تر ذوب می‌شوند."
            LevelTheme.CRYSTAL_ABYSS, LevelTheme.MIRROR_LABYRINTH ->
                "چالش: منشورهای بلورین! تیر عادی برمی‌گردد؛ با چکش، ریل‌گان یا تسلا بشکنید."
            LevelTheme.STORM_LAND, LevelTheme.NEON_CYBERGRID, LevelTheme.CLOCKWORK_GEARS, LevelTheme.GRAVITY_RIFT, LevelTheme.CHRONO_CHAOS ->
                "چالش: گوله‌های برق! هنگام جرقه‌زدن ضدضربه‌اند؛ منتظر خاموشی یا عنصر خاک باشید."
            LevelTheme.CANDY_VOID, LevelTheme.ORIGAMI_SKY ->
                "چالش: بمب‌اندازهای آبنباتی! سپر شکری را با رگبار، آتش یا انفجار بشکنید."
            LevelTheme.FIRE_LAND, LevelTheme.MAGMA_FACTORY, LevelTheme.OBSIDIAN_CITADEL ->
                "چالش: لجن‌های ماگما! ضدآتش و سوزاننده‌اند؛ با یخ، آب یا تیر از راه دور بزنید."
            LevelTheme.DESERT, LevelTheme.GOLDEN_MIRAGE, LevelTheme.ANCIENT_WORLD ->
                "چالش: عقرب‌های شن‌زار! زیر شن پنهان می‌شوند؛ هنگام بیرون‌آمدن با آب یا باد بزنید."
            LevelTheme.BONE_GRAVEYARD, LevelTheme.SHADOW_WORLD, LevelTheme.DARK_CASTLE ->
                "چالش: اسکلت‌سازان! سپر استخوانی دارند و نیرو احضار می‌کنند؛ با آتش و انفجار بزنید."
            LevelTheme.HAUNTED_OCEAN, LevelTheme.UNDERWATER ->
                "چالش: اعماق شبح‌زده! مراقب اسکلت‌سازان و تله‌های برقی زیر آب باشید."
            LevelTheme.OMEGA_THRONE ->
                "چالش نهایی: تمام دشمنان اختصاصی فصل‌ها همزمان در نبرد امگا حاضرند!"
            else ->
                "چالش دنیای ${WorldCatalog.toPersianDigits(wNum)}-${WorldCatalog.toPersianDigits(stInWorld)}: از نقطه ضعف دشمنان این فصل استفاده کنید!"
        }
        return if (isWorldFinale) "$core • نبرد باس پایانی فصل!" else core
    }

    private fun placeChestCluster(
        grid: Array<Array<TileCell>>,
        enemies: MutableList<EnemyEntity>,
        items: MutableList<ItemEntity>,
        startX: Int,
        row: Int,
        rng: Random,
        flatStage: Int,
        allowMimic: Boolean
    ) {
        val pattern = rng.nextInt(5)
        fun reward(): BlockContent {
            val idx = rng.nextInt(blockRewards.size)
            return blockRewards[idx]
        }
        when (pattern) {
            0 -> { // 1 lone chest/block
                if (startX in grid.indices) {
                    grid[startX][row] = TileCell(TileType.QUESTION, reward(), 1)
                }
            }
            1 -> { // 2 side-by-side chests
                for (dx in 0..1) {
                    val x = startX + dx
                    if (x in grid.indices) grid[x][row] = TileCell(TileType.QUESTION, reward(), 1)
                }
            }
            2 -> { // 3 in a row (with a coin arc above)
                for (dx in 0..2) {
                    val x = startX + dx
                    if (x in grid.indices) grid[x][row] = TileCell(TileType.QUESTION, reward(), 1)
                }
                placeCoinArc(items, startX, 3, (row - 1.4f), 0.9f, 1f)
            }
            3 -> { // Triangle / pyramid of 3 blocks
                if (startX + 2 in grid.indices && row - 2 >= 2) {
                    grid[startX][row] = TileCell(TileType.QUESTION, reward(), 1)
                    grid[startX + 2][row] = TileCell(TileType.QUESTION, reward(), 1)
                    grid[startX + 1][row - 2] = TileCell(TileType.QUESTION, BlockContent.TREASURE_CHEST, 1)
                }
            }
            else -> { // Hidden 1UP + optional mimic chest guard below
                if (startX + 1 in grid.indices) {
                    grid[startX][row] = TileCell(TileType.QUESTION, reward(), 1)
                    if (row - 2 >= 2) grid[startX + 1][row - 2] = TileCell(TileType.INVISIBLE_1UP, BlockContent.ONE_UP, 1)
                    if (allowMimic && flatStage >= 25 && rng.nextInt(3) == 0) {
                        enemies += mimicChest((startX + 2).toFloat(), 12)
                    }
                }
            }
        }
    }

    private fun buildFortressHallway(
        grid: Array<Array<TileCell>>,
        enemies: MutableList<EnemyEntity>,
        items: MutableList<ItemEntity>,
        fireBars: MutableList<FireBar>,
        startX: Int,
        endX: Int,
        bp: WorldBlueprint,
        rng: Random,
        s: Int
    ) {
        // Low ceiling corridor with rotating firebars & wall pillars (inspired by 1-4)
        for (x in startX..endX) {
            grid[x][3] = TileCell(bp.wallTile)
            if (x == startX || x == endX) {
                grid[x][4] = TileCell(bp.wallTile)
                grid[x][5] = TileCell(bp.wallTile)
            }
        }
        val mid = (startX + endX) / 2
        if (!bp.isUnderwater) {
            grid[mid][12] = TileCell(bp.wallTile)
            fireBars += FireBar(centerX = mid * TILE_SIZE + 8f, centerY = 12f * TILE_SIZE + 8f, count = 4, angularSpeed = 1.2f + (s % 4) * 0.1f)
            placeSpikes(grid, startX + 3, startX + 4, 12)
        }
        placeCoinArc(items, startX + 4, 5, 7.5f, 1.2f, 1.8f)
        enemies += createEnemy(bp.enemies[rng.nextInt(bp.enemies.size)], (startX + 5).toFloat(), 11, bp.isUnderwater)
        enemies += createEnemy(bp.enemies[rng.nextInt(bp.enemies.size)], (endX - 4).toFloat(), 11, bp.isUnderwater)
    }

    private fun buildDualLevelBridge(
        grid: Array<Array<TileCell>>,
        enemies: MutableList<EnemyEntity>,
        items: MutableList<ItemEntity>,
        platforms: MutableList<MovingPlatform>,
        startX: Int,
        endX: Int,
        bp: WorldBlueprint,
        rng: Random,
        s: Int
    ) {
        // Upper bridge + lower path with choice & bonus coins
        placeRow(grid, startX + 2, endX - 2, 7, if (bp.isUnderwater) bp.wallTile else TileType.BRIDGE)
        placeCoinArc(items, startX + 3, 6, 5.5f, 1.1f, 2f)
        enemies += createEnemy(bp.enemies[rng.nextInt(bp.enemies.size)], (startX + 5).toFloat(), 6, bp.isUnderwater)
        enemies += createEnemy(bp.enemies[rng.nextInt(bp.enemies.size)], (endX - 5).toFloat(), 11, bp.isUnderwater)
        if (!bp.isUnderwater && endX - startX >= 10) {
            grid[(startX + endX) / 2][12] = TileCell(TileType.SAW_BLADE)
            platforms += MovingPlatform(
                x = (startX + 1) * TILE_SIZE,
                y = 10f * TILE_SIZE,
                width = 40f,
                startX = (startX + 1) * TILE_SIZE,
                startY = 10f * TILE_SIZE,
                endX = (startX + 1) * TILE_SIZE,
                endY = 6.8f * TILE_SIZE,
                speed = 38f + (s % 10)
            )
        }
    }

    private fun buildSteppedPyramid(
        grid: Array<Array<TileCell>>,
        enemies: MutableList<EnemyEntity>,
        items: MutableList<ItemEntity>,
        bouncePads: MutableList<BouncePad>,
        startX: Int,
        endX: Int,
        bp: WorldBlueprint,
        rng: Random,
        @Suppress("UNUSED_PARAMETER") s: Int
    ) {
        val h = 3 + rng.nextInt(2)
        placeStairUp(grid, startX + 2, h, 13)
        placeStairDown(grid, startX + 2 + h + 2, h, 13)
        val topX = startX + 2 + h
        grid[topX][13 - h - 1] = TileCell(TileType.QUESTION, BlockContent.TREASURE_CHEST, 1)
        bouncePads += BouncePad((startX + 1) * TILE_SIZE, 13f * TILE_SIZE - 12f)
        enemies += createEnemy(bp.enemies[rng.nextInt(bp.enemies.size)], (topX + 1).toFloat(), 13 - h - 1, bp.isUnderwater)
        items += coin((topX + 0.5f), (13 - h - 3).toFloat())
        if (endX - (startX + 2 + h * 2 + 2) >= 4 && !bp.isUnderwater) {
            placeElectricCoils(grid, listOf(endX - 2), 12)
        }
    }

    private fun buildHazardPitCrossing(
        grid: Array<Array<TileCell>>,
        enemies: MutableList<EnemyEntity>,
        items: MutableList<ItemEntity>,
        platforms: MutableList<MovingPlatform>,
        fireBars: MutableList<FireBar>,
        startX: Int,
        endX: Int,
        bp: WorldBlueprint,
        hazard: HazardFocus,
        rng: Random,
        s: Int
    ) {
        val pitStart = startX + 3
        val pitEnd = (endX - 3).coerceAtLeast(pitStart + 4)
        if (!bp.isUnderwater) {
            // Carve liquid/hazard pit
            when (hazard) {
                HazardFocus.LAVA_POOL -> {
                    placeLavaPool(grid, pitStart, pitEnd, 13)
                    enemies += podoboo((pitStart + pitEnd) * 0.5f)
                }
                HazardFocus.POISON_POOL -> placePoisonPool(grid, pitStart, pitEnd, 13)
                HazardFocus.QUICKSAND -> placeQuicksandPool(grid, pitStart, pitEnd, 13)
                else -> {
                    placeLavaPool(grid, pitStart, pitEnd, 13)
                    enemies += podoboo((pitStart + pitEnd) * 0.5f)
                }
            }
            // Guarantee jumpable bridge via moving ferry + stepping stone
            val mid = (pitStart + pitEnd) / 2
            grid[mid][10] = TileCell(bp.wallTile)
            grid[mid + 1][10] = TileCell(bp.wallTile)
            platforms += MovingPlatform(
                x = pitStart * TILE_SIZE,
                y = 9.8f * TILE_SIZE,
                width = 44f,
                startX = pitStart * TILE_SIZE,
                startY = 9.8f * TILE_SIZE,
                endX = (pitEnd - 2).coerceAtLeast(pitStart + 1) * TILE_SIZE,
                endY = 9.8f * TILE_SIZE,
                speed = 42f + (s % 9)
            )
            if (hazard == HazardFocus.FIRE_BAR) {
                fireBars += FireBar(mid * TILE_SIZE + 8f, 10f * TILE_SIZE + 8f, count = 4, angularSpeed = 1.25f)
            }
        } else {
            placeRow(grid, pitStart, pitEnd, 11, bp.wallTile)
            enemies += cheepCheep((pitStart + 2).toFloat(), 6.5f)
            enemies += blooper((pitEnd - 2).toFloat(), 8f)
        }
        placeCoinArc(items, pitStart, 6, 7f, 1.8f, 1.6f)
        enemies += createEnemy(bp.enemies[rng.nextInt(bp.enemies.size)], (endX - 1).toFloat(), 11, bp.isUnderwater)
    }

    private fun buildSawAndLaserGauntlet(
        grid: Array<Array<TileCell>>,
        enemies: MutableList<EnemyEntity>,
        items: MutableList<ItemEntity>,
        fireBars: MutableList<FireBar>,
        startX: Int,
        endX: Int,
        bp: WorldBlueprint,
        rng: Random,
        s: Int
    ) {
        // Signature new animated traps: SAW_BLADE & LASER_GATE!
        val mid = (startX + endX) / 2
        if (!bp.isUnderwater) {
            grid[startX + 4][12] = TileCell(TileType.SAW_BLADE)
            if (endX - 4 > startX + 8) {
                grid[endX - 4][12] = TileCell(TileType.SAW_BLADE)
            }
            // Overhead laser gate column that cycles ON / telegraph / OFF
            grid[mid][5] = TileCell(bp.wallTile)
            grid[mid][6] = TileCell(TileType.LASER_GATE)
            grid[mid][7] = TileCell(TileType.LASER_GATE)
            grid[mid][8] = TileCell(TileType.LASER_GATE)
            grid[mid][9] = TileCell(TileType.LASER_GATE)
            grid[mid][10] = TileCell(bp.wallTile)
            // Safe stepping stones above and below
            placeRow(grid, startX + 3, startX + 6, 9, bp.wallTile)
            placeRow(grid, endX - 6, endX - 3, 9, bp.wallTile)
        } else {
            grid[mid][8] = TileCell(TileType.ELECTRIC_COIL)
            grid[mid + 3][11] = TileCell(TileType.ELECTRIC_COIL)
        }
        if (s >= 45 && rng.nextBoolean()) {
            fireBars += FireBar(mid * TILE_SIZE + 8f, 4.5f * TILE_SIZE, count = 3, angularSpeed = 1.4f)
        }
        placeCoinArc(items, startX + 3, 5, 7.2f, 1.3f, 2.2f)
        enemies += createEnemy(bp.enemies[rng.nextInt(bp.enemies.size)], (endX - 2).toFloat(), 11, bp.isUnderwater)
    }

    private fun buildBounceTower(
        grid: Array<Array<TileCell>>,
        enemies: MutableList<EnemyEntity>,
        items: MutableList<ItemEntity>,
        bouncePads: MutableList<BouncePad>,
        startX: Int,
        endX: Int,
        bp: WorldBlueprint,
        rng: Random,
        @Suppress("UNUSED_PARAMETER") s: Int
    ) {
        val mid = (startX + endX) / 2
        bouncePads += BouncePad((startX + 3) * TILE_SIZE, 13f * TILE_SIZE - 12f)
        placeRow(grid, mid - 3, mid + 3, 5, bp.wallTile)
        placeRow(grid, mid - 2, mid + 2, 9, bp.wallTile)
        grid[mid][3] = TileCell(TileType.QUESTION, BlockContent.MYTHIC_RELIC, 1)
        placeCoinArc(items, mid - 3, 7, 3.8f, 0.8f, 1.1f)
        if (!bp.isUnderwater) {
            placeSpikes(grid, mid - 1, mid + 1, 12)
        }
        enemies += createEnemy(bp.enemies[rng.nextInt(bp.enemies.size)], (mid + 1).toFloat(), 8, bp.isUnderwater)
        enemies += createEnemy(bp.enemies[rng.nextInt(bp.enemies.size)], (endX - 3).toFloat(), 11, bp.isUnderwater)
    }

    private fun buildMimicAmbushChamber(
        grid: Array<Array<TileCell>>,
        enemies: MutableList<EnemyEntity>,
        items: MutableList<ItemEntity>,
        tntCrates: MutableList<TntCrate>,
        startX: Int,
        endX: Int,
        bp: WorldBlueprint,
        rng: Random,
        @Suppress("UNUSED_PARAMETER") s: Int
    ) {
        placeRow(grid, startX + 2, endX - 2, 5, bp.wallTile)
        val mid = (startX + endX) / 2
        enemies += mimicChest((mid - 2).toFloat(), 12)
        tntCrates += TntCrate(id = nextId(), x = mid * TILE_SIZE, y = 13f * TILE_SIZE - 16f)
        grid[mid + 2][9] = TileCell(TileType.QUESTION, BlockContent.WEAPON_CRATE, 1)
        grid[mid + 3][9] = TileCell(TileType.QUESTION, BlockContent.HEALTH_HEART, 1)
        placeCoinArc(items, startX + 3, 4, 8.5f, 1f, 1.8f)
        enemies += createEnemy(bp.enemies[rng.nextInt(bp.enemies.size)], (endX - 3).toFloat(), 11, bp.isUnderwater)
    }

    private fun buildZigZagCliffs(
        grid: Array<Array<TileCell>>,
        enemies: MutableList<EnemyEntity>,
        items: MutableList<ItemEntity>,
        platforms: MutableList<MovingPlatform>,
        startX: Int,
        endX: Int,
        bp: WorldBlueprint,
        rng: Random,
        @Suppress("UNUSED_PARAMETER") s: Int
    ) {
        val step = ((endX - startX) / 3).coerceAtLeast(4)
        placeRow(grid, startX + 1, startX + step, 10, bp.wallTile)
        placeRow(grid, startX + step + 1, startX + step * 2, 7, bp.wallTile)
        placeRow(grid, startX + step * 2 + 1, endX - 1, 10, bp.wallTile)
        if (!bp.isUnderwater) {
            placeElectricCoils(grid, listOf(startX + step + 2, endX - 2), 12)
        }
        platforms += MovingPlatform(
            x = (startX + step) * TILE_SIZE,
            y = 11.5f * TILE_SIZE,
            width = 36f,
            startX = (startX + step) * TILE_SIZE,
            startY = 11.5f * TILE_SIZE,
            endX = (startX + step * 2) * TILE_SIZE,
            endY = 11.5f * TILE_SIZE,
            speed = 40f
        )
        placeCoinArc(items, startX + step + 1, 5, 5.5f, 1.0f, 1.5f)
        enemies += createEnemy(bp.enemies[rng.nextInt(bp.enemies.size)], (startX + step + 2).toFloat(), 6, bp.isUnderwater)
        enemies += createEnemy(bp.enemies[rng.nextInt(bp.enemies.size)], (endX - 3).toFloat(), 9, bp.isUnderwater)
    }

    private fun createEnemy(kind: EnemyKind, xTile: Float, yTile: Int, underwater: Boolean): EnemyEntity {
        if (underwater && (kind == EnemyKind.GOOMBA || kind == EnemyKind.FAST_RUNNER)) {
            return cheepCheep(xTile, yTile.toFloat().coerceIn(5f, 10f))
        }
        return when (kind) {
            EnemyKind.GOOMBA -> goomba(xTile, yTile)
            EnemyKind.RED_KOOPA -> koopa(xTile, EnemyType.RED_KOOPA, (yTile - 1).coerceAtLeast(3))
            EnemyKind.PARATROOPA -> koopa(xTile, EnemyType.PARATROOPA, (yTile - 2).coerceAtLeast(3))
            EnemyKind.BOMB_OMB -> bombOmb(xTile, yTile)
            EnemyKind.HAMMER_BRO -> hammerBro(xTile, (yTile - 1).coerceAtLeast(3))
            EnemyKind.ARMORED_KOOPA -> armoredKoopa(xTile, (yTile - 1).coerceAtLeast(3))
            EnemyKind.FAST_RUNNER -> fastRunner(xTile, yTile)
            EnemyKind.POISON_SHROOM -> poisonShroom(xTile, yTile)
            EnemyKind.FIRE_IMP -> fireImp(xTile, (yTile - 1).coerceAtLeast(3))
            EnemyKind.ICE_GOLEM_JR -> iceGolemJr(xTile, (yTile - 1).coerceAtLeast(3))
            EnemyKind.SNIPER_SHYGUY -> sniperShyGuy(xTile, (yTile - 1).coerceAtLeast(3))
            EnemyKind.MAGE_ACOLYTE -> mageAcolyte(xTile, (yTile - 1).coerceAtLeast(3))
            EnemyKind.GIANT_BRUTE -> giantBrute(xTile, (yTile - 1).coerceAtLeast(3))
            EnemyKind.SHADOW_ASSASSIN -> shadowAssassin(xTile, (yTile - 1).coerceAtLeast(3))
            EnemyKind.MINI_DRAGON -> miniDragon(xTile, (yTile - 4).coerceAtLeast(4).toFloat())
            EnemyKind.COMBAT_ROBOT -> combatRobot(xTile, (yTile - 1).coerceAtLeast(3))
            EnemyKind.STONE_GOLEM -> stoneGolem(xTile, (yTile - 2).coerceAtLeast(3))
            EnemyKind.INVISIBLE_STALKER -> invisibleStalker(xTile, (yTile - 1).coerceAtLeast(3))
            EnemyKind.SUMMONER -> summoner(xTile, (yTile - 1).coerceAtLeast(3))
            EnemyKind.MIMIC_CLONE -> mimicClone(xTile, (yTile - 1).coerceAtLeast(3))
            EnemyKind.SHIELD_KNIGHT -> shieldKnight(xTile, (yTile - 1).coerceAtLeast(3))
            EnemyKind.SPIKE_TANK -> spikeTank(xTile, (yTile - 1).coerceAtLeast(3))
            EnemyKind.MIRROR_PHANTOM -> mirrorPhantom(xTile, (yTile - 1).coerceAtLeast(3))
            EnemyKind.AEGIS_MAGE -> aegisMage(xTile, (yTile - 1).coerceAtLeast(3))
            EnemyKind.CORE_SENTINEL -> coreSentinel(xTile, (yTile - 2).coerceAtLeast(3))
            EnemyKind.TOXIC_CHOMPER -> toxicChomper(xTile, yTile)
            EnemyKind.SNOWMAN_ROLLER -> snowmanRoller(xTile, (yTile - 1).coerceAtLeast(3))
            EnemyKind.VOLT_SPHERE -> voltSphere(xTile, (yTile - 2).coerceAtLeast(4).toFloat())
            EnemyKind.CANDY_BOMBER -> candyBomber(xTile, (yTile - 1).coerceAtLeast(3))
            EnemyKind.MAGMA_SLIME -> magmaSlime(xTile, yTile)
            EnemyKind.SAND_SCORPION -> sandScorpion(xTile, yTile)
            EnemyKind.BONE_NECROMANCER -> boneNecromancer(xTile, (yTile - 1).coerceAtLeast(3))
            EnemyKind.CRYSTAL_PRISM -> crystalPrism(xTile, (yTile - 2).coerceAtLeast(4).toFloat())
        }
    }

    private fun buildBizarreScenery(theme: LevelTheme, widthTiles: Int, castleTileX: Int?): List<SceneryObject> {
        val list = mutableListOf<SceneryObject>()
        var x = 4
        while (x < widthTiles - 18) {
            when (theme) {
                LevelTheme.UNDERWATER, LevelTheme.HAUNTED_OCEAN -> {
                    list += SceneryObject(SceneryType.CORAL, x, 13)
                    list += SceneryObject(SceneryType.CORAL, x + 12, 13)
                }
                LevelTheme.DESERT, LevelTheme.ANCIENT_WORLD, LevelTheme.GOLDEN_MIRAGE -> {
                    list += SceneryObject(SceneryType.PYRAMID, x, 13)
                    list += SceneryObject(SceneryType.PALM_TREE, x + 14, 13)
                    list += SceneryObject(SceneryType.CLOUD_SMALL, x + 9, 2)
                }
                LevelTheme.BONE_GRAVEYARD, LevelTheme.OBSIDIAN_CITADEL, LevelTheme.FIRE_LAND, LevelTheme.MAGMA_FACTORY -> {
                    list += SceneryObject(SceneryType.PYRAMID, x, 13)
                    list += SceneryObject(SceneryType.CLOUD_SMALL, x + 11, 2)
                }
                LevelTheme.TOXIC_JUNGLE, LevelTheme.FOREST -> {
                    list += SceneryObject(SceneryType.PINE_TREE, x, 13)
                    list += SceneryObject(SceneryType.BUSH_LARGE, x + 9, 13)
                }
                LevelTheme.ICE, LevelTheme.CRYSTAL_ABYSS, LevelTheme.MIRROR_LABYRINTH -> {
                    list += SceneryObject(SceneryType.PINE_TREE, x, 13)
                    list += SceneryObject(SceneryType.CLOUD_LARGE, x + 8, 3)
                }
                LevelTheme.ORIGAMI_SKY, LevelTheme.MUSHROOM_GALAXY, LevelTheme.CANDY_VOID, LevelTheme.SKY_ISLANDS -> {
                    list += SceneryObject(SceneryType.CLOUD_LARGE, x, 3)
                    list += SceneryObject(SceneryType.CLOUD_MED, x + 13, 5)
                }
                else -> {
                    list += SceneryObject(SceneryType.HILL_LARGE, x, 13)
                    list += SceneryObject(SceneryType.CLOUD_MED, x + 12, 3)
                }
            }
            x += 26
        }
        castleTileX?.let { list += SceneryObject(SceneryType.CASTLE, it, 13) }
        return list
    }
}
