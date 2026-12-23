package com.example.game.levels

import com.example.game.model.CLASSIC_STAGE_COUNT
import com.example.game.model.LevelTheme
import com.example.game.model.TOTAL_STORY_STAGES
import com.example.game.model.TOTAL_WORLDS

data class WorldMeta(
    val worldNumber: Int,
    val title: String,
    val shortTitle: String,
    val theme: LevelTheme,
    val accentHex: Long,
    val stageIndices: List<Int>
)

object WorldCatalog {

    const val STAGES_PER_WORLD = 4

    private data class BaseWorldSeed(
        val shortTitle: String,
        val theme: LevelTheme,
        val accentHex: Long
    )

    private val coreWorlds26: List<BaseWorldSeed> = listOf(
        BaseWorldSeed("سرزمین کلاسیک", LevelTheme.OVERWORLD, 0xFF4ADE80L),
        BaseWorldSeed("جنگل جادویی", LevelTheme.FOREST, 0xFF22C55EL),
        BaseWorldSeed("اقیانوس و یخچال", LevelTheme.UNDERWATER, 0xFF38BDF8L),
        BaseWorldSeed("سرزمین آتش", LevelTheme.FIRE_LAND, 0xFFFB923CL),
        BaseWorldSeed("صحرای سوزان", LevelTheme.DESERT, 0xFFF59E0BL),
        BaseWorldSeed("جزایر آسمانی", LevelTheme.SKY_ISLANDS, 0xFF7DD3FCL),
        BaseWorldSeed("غار تاریک و طوفان", LevelTheme.DARK_CAVES, 0xFF2DD4BFL),
        BaseWorldSeed("شهر متروکه و سایه", LevelTheme.SHADOW_WORLD, 0xFFC084FCL),
        BaseWorldSeed("قلعه تاریک", LevelTheme.DARK_CASTLE, 0xFFA855F7L),
        BaseWorldSeed("دژ باستانی و مخفی", LevelTheme.SECRET_REALM, 0xFFF43F5EL),
        BaseWorldSeed("خلأ آبنباتی", LevelTheme.CANDY_VOID, 0xFFF472B6L),
        BaseWorldSeed("شهر چرخ‌دنده‌ها", LevelTheme.CLOCKWORK_GEARS, 0xFFD97706L),
        BaseWorldSeed("هاویه کریستالی", LevelTheme.CRYSTAL_ABYSS, 0xFF22D3EEL),
        BaseWorldSeed("گورستان استخوان‌ها", LevelTheme.BONE_GRAVEYARD, 0xFFCBD5E1L),
        BaseWorldSeed("شبکه سایبری نئون", LevelTheme.NEON_CYBERGRID, 0xFF00F5D4L),
        BaseWorldSeed("کهکشان قارچ‌ها", LevelTheme.MUSHROOM_GALAXY, 0xFFE879F9L),
        BaseWorldSeed("هزارتوی آینه‌ای", LevelTheme.MIRROR_LABYRINTH, 0xFF93C5FDL),
        BaseWorldSeed("کارخانه ماگما", LevelTheme.MAGMA_FACTORY, 0xFFEF4444L),
        BaseWorldSeed("اقیانوس تسخیرشده", LevelTheme.HAUNTED_OCEAN, 0xFF34D399L),
        BaseWorldSeed("آسمان اوریگامی", LevelTheme.ORIGAMI_SKY, 0xFFFDE047L),
        BaseWorldSeed("شکاف گرانش", LevelTheme.GRAVITY_RIFT, 0xFF818CF8L),
        BaseWorldSeed("جنگل سمی جهش‌یافته", LevelTheme.TOXIC_JUNGLE, 0xFF84CC16L),
        BaseWorldSeed("ارگ ابسیدین", LevelTheme.OBSIDIAN_CITADEL, 0xFFFB7185L),
        BaseWorldSeed("سراب طلایی", LevelTheme.GOLDEN_MIRAGE, 0xFFFBBF24L),
        BaseWorldSeed("آشوب زمان", LevelTheme.CHRONO_CHAOS, 0xFFC4B5FDL),
        BaseWorldSeed("تختگاه امگا", LevelTheme.OMEGA_THRONE, 0xFFFF4D6DL)
    )

    private val extraBiomeAdjectives = listOf(
        "ممنوعه", "جادویی", "طلایی", "فولادی", "خاکستری",
        "شبرنگ", "فراموش‌شده", "نفرین‌شده", "بی‌پایان", "توفانی",
        "بلورین", "خونین", "آسمانی", "یخ‌زده", "سوزان",
        "معلق", "سایه‌آلود", "افسانه‌ای", "مکانیکی", "کوانتومی"
    )

    private val extraBiomeNouns = listOf(
        "جزیره", "قلعه", "دره", "برج", "هزارتو",
        "شهر", "غار", "سرزمین", "اقیانوس", "کهکشان",
        "معبد", "کارگاه", "پرتگاه", "صحرا", "جنگل",
        "دژ", "مدار", "مقبره", "دروازه", "تختگاه"
    )

    private val themeCycle: List<Pair<LevelTheme, Long>> = listOf(
        LevelTheme.CANDY_VOID to 0xFFF472B6L,
        LevelTheme.CLOCKWORK_GEARS to 0xFFD97706L,
        LevelTheme.CRYSTAL_ABYSS to 0xFF22D3EEL,
        LevelTheme.BONE_GRAVEYARD to 0xFFCBD5E1L,
        LevelTheme.NEON_CYBERGRID to 0xFF00F5D4L,
        LevelTheme.MUSHROOM_GALAXY to 0xFFE879F9L,
        LevelTheme.MIRROR_LABYRINTH to 0xFF93C5FDL,
        LevelTheme.MAGMA_FACTORY to 0xFFEF4444L,
        LevelTheme.HAUNTED_OCEAN to 0xFF34D399L,
        LevelTheme.ORIGAMI_SKY to 0xFFFDE047L,
        LevelTheme.GRAVITY_RIFT to 0xFF818CF8L,
        LevelTheme.TOXIC_JUNGLE to 0xFF84CC16L,
        LevelTheme.OBSIDIAN_CITADEL to 0xFFFB7185L,
        LevelTheme.GOLDEN_MIRAGE to 0xFFFBBF24L,
        LevelTheme.CHRONO_CHAOS to 0xFFC4B5FDL,
        LevelTheme.OMEGA_THRONE to 0xFFFF4D6DL,
        LevelTheme.FOREST to 0xFF22C55EL,
        LevelTheme.ICE to 0xFF7DD3FCL,
        LevelTheme.FIRE_LAND to 0xFFFB923CL,
        LevelTheme.DESERT to 0xFFF59E0BL,
        LevelTheme.DARK_CAVES to 0xFF2DD4BFL,
        LevelTheme.SHADOW_WORLD to 0xFFC084FCL,
        LevelTheme.DARK_CASTLE to 0xFFA855F7L,
        LevelTheme.SECRET_REALM to 0xFFF43F5EL
    )

    val allWorlds: List<WorldMeta> = (1..TOTAL_WORLDS).map { worldNum ->
        val startFlat = (worldNum - 1) * STAGES_PER_WORLD + 1
        val endFlat = worldNum * STAGES_PER_WORLD
        val indices = (startFlat..endFlat).toList()
        if (worldNum <= coreWorlds26.size) {
            val seed = coreWorlds26[worldNum - 1]
            WorldMeta(
                worldNumber = worldNum,
                title = "دنیای ${toPersianDigits(worldNum)} • ${seed.shortTitle}",
                shortTitle = seed.shortTitle,
                theme = seed.theme,
                accentHex = seed.accentHex,
                stageIndices = indices
            )
        } else {
            val offset = worldNum - coreWorlds26.size - 1
            val noun = extraBiomeNouns[offset % extraBiomeNouns.size]
            val adj = extraBiomeAdjectives[(offset * 3 + offset / extraBiomeNouns.size) % extraBiomeAdjectives.size]
            val (theme, accent) = themeCycle[offset % themeCycle.size]
            val name = "$noun $adj"
            WorldMeta(
                worldNumber = worldNum,
                title = "دنیای ${toPersianDigits(worldNum)} • $name",
                shortTitle = name,
                theme = theme,
                accentHex = accent,
                stageIndices = indices
            )
        }
    }

    fun worldFor(worldNumber: Int): WorldMeta {
        val w = worldNumber.coerceIn(1, TOTAL_WORLDS)
        return allWorlds[w - 1]
    }

    fun worldForStage(flatStage: Int): WorldMeta {
        val s = flatStage.coerceIn(1, TOTAL_STORY_STAGES)
        val worldNum = ((s - 1) / STAGES_PER_WORLD) + 1
        return worldFor(worldNum)
    }

    fun stageInWorld(flatStage: Int): Int {
        val s = flatStage.coerceIn(1, TOTAL_STORY_STAGES)
        return ((s - 1) % STAGES_PER_WORLD) + 1
    }

    fun flatStage(worldNumber: Int, stageInWorld: Int): Int {
        if (worldNumber <= 1) return stageInWorld.coerceIn(1, CLASSIC_STAGE_COUNT)
        val w = worldNumber.coerceIn(2, TOTAL_WORLDS)
        val st = stageInWorld.coerceIn(1, STAGES_PER_WORLD)
        return (w - 1) * STAGES_PER_WORLD + st
    }

    fun stageLabel(flatStage: Int): String {
        val s = flatStage.coerceIn(1, TOTAL_STORY_STAGES)
        val w = ((s - 1) / STAGES_PER_WORLD) + 1
        val st = ((s - 1) % STAGES_PER_WORLD) + 1
        return "${toPersianDigits(w)}-${toPersianDigits(st)}"
    }

    fun toPersianDigits(value: Int): String = value.toString().map { ch ->
        when (ch) {
            '0' -> '۰'
            '1' -> '۱'
            '2' -> '۲'
            '3' -> '۳'
            '4' -> '۴'
            '5' -> '۵'
            '6' -> '۶'
            '7' -> '۷'
            '8' -> '۸'
            '9' -> '۹'
            else -> ch
        }
    }.joinToString("")
}
