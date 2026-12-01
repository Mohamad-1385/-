package com.example.game.sprites

import android.graphics.Bitmap
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.example.game.model.LevelTheme
import com.example.game.model.PlayableCharacter

/**
 * Enhanced 16-bit HD-remastered pixel-art sprites & tiles for all 4 playable characters,
 * detailed AK-47 assault rifle + muzzle flash, and crisp shaded world tiles.
 */
object PixelArtAssets {

    data class SpritePair(
        val right: ImageBitmap,
        val left: ImageBitmap
    )

    data class CharacterSpriteSet(
        val smallIdle: SpritePair,
        val smallWalk1: SpritePair,
        val smallWalk2: SpritePair,
        val smallJump: SpritePair,
        val smallSkid: SpritePair,
        val smallDie: ImageBitmap,
        val bigIdle: SpritePair,
        val bigWalk1: SpritePair,
        val bigWalk2: SpritePair,
        val bigJump: SpritePair,
        val bigDuck: SpritePair,
        val fireIdle: SpritePair,
        val fireWalk1: SpritePair,
        val fireWalk2: SpritePair,
        val fireJump: SpritePair,
        val fireDuck: SpritePair
    )

    private fun buildBitmap(
        rows: List<String>,
        palette: Map<Char, Int>,
        flipX: Boolean = false
    ): ImageBitmap {
        val height = rows.size
        val width = rows.maxOf { it.length }
        val pixels = IntArray(width * height)
        for (y in 0 until height) {
            val row = rows[y]
            for (x in 0 until width) {
                val ch = if (x < row.length) row[x] else '.'
                val color = palette[ch] ?: 0x00000000
                val destX = if (flipX) (width - 1 - x) else x
                pixels[y * width + destX] = color
            }
        }
        val bmp = Bitmap.createBitmap(pixels, width, height, Bitmap.Config.ARGB_8888)
        return bmp.asImageBitmap()
    }

    private fun buildPair(rows: List<String>, palette: Map<Char, Int>): SpritePair {
        return SpritePair(
            right = buildBitmap(rows, palette, flipX = false),
            left = buildBitmap(rows, palette, flipX = true)
        )
    }

    // --- Character Palettes ---
    private val marioPalette = mapOf(
        '.' to 0x00000000, 'R' to 0xFFE52521.toInt(), 'B' to 0xFF7B4A12.toInt(),
        'S' to 0xFFFFC188.toInt(), 'Y' to 0xFFFAC000.toInt(), 'K' to 0xFF0B0E14.toInt(), 'W' to 0xFFFCFCFC.toInt()
    )
    private val marioFirePalette = mapOf(
        '.' to 0x00000000, 'R' to 0xFFFCFCFC.toInt(), 'B' to 0xFFE52521.toInt(),
        'S' to 0xFFFFC188.toInt(), 'Y' to 0xFFFAC000.toInt(), 'K' to 0xFF0B0E14.toInt(), 'W' to 0xFFFCFCFC.toInt()
    )

    private val luigiPalette = mapOf(
        '.' to 0x00000000, 'R' to 0xFF10B981.toInt(), 'B' to 0xFF5C3A16.toInt(),
        'S' to 0xFFFFC188.toInt(), 'Y' to 0xFFFAC000.toInt(), 'K' to 0xFF0B0E14.toInt(), 'W' to 0xFFFCFCFC.toInt()
    )
    private val luigiFirePalette = mapOf(
        '.' to 0x00000000, 'R' to 0xFFFCFCFC.toInt(), 'B' to 0xFF10B981.toInt(),
        'S' to 0xFFFFC188.toInt(), 'Y' to 0xFFFAC000.toInt(), 'K' to 0xFF0B0E14.toInt(), 'W' to 0xFFFCFCFC.toInt()
    )

    private val toadPalette = mapOf(
        '.' to 0x00000000, 'R' to 0xFFFCFCFC.toInt(), 'B' to 0xFF2563EB.toInt(),
        'S' to 0xFFFFC188.toInt(), 'Y' to 0xFFE52521.toInt(), 'K' to 0xFF0B0E14.toInt(), 'W' to 0xFFFCFCFC.toInt()
    )
    private val toadFirePalette = mapOf(
        '.' to 0x00000000, 'R' to 0xFFFAC000.toInt(), 'B' to 0xFFE52521.toInt(),
        'S' to 0xFFFFC188.toInt(), 'Y' to 0xFFFCFCFC.toInt(), 'K' to 0xFF0B0E14.toInt(), 'W' to 0xFFFCFCFC.toInt()
    )

    private val peachPalette = mapOf(
        '.' to 0x00000000, 'R' to 0xFFEC4899.toInt(), 'B' to 0xFFFACC15.toInt(),
        'S' to 0xFFFFC994.toInt(), 'Y' to 0xFFFDE047.toInt(), 'K' to 0xFF0B0E14.toInt(), 'W' to 0xFFFCFCFC.toInt()
    )
    private val peachFirePalette = mapOf(
        '.' to 0x00000000, 'R' to 0xFFFCFCFC.toInt(), 'B' to 0xFFEC4899.toInt(),
        'S' to 0xFFFFC994.toInt(), 'Y' to 0xFFFAC000.toInt(), 'K' to 0xFF0B0E14.toInt(), 'W' to 0xFFFCFCFC.toInt()
    )

    private val starPaletteA = mapOf(
        '.' to 0x00000000, 'R' to 0xFF10B981.toInt(), 'B' to 0xFFFAC000.toInt(),
        'S' to 0xFFFCFCFC.toInt(), 'Y' to 0xFF3B82F6.toInt(), 'K' to 0xFF0B0E14.toInt(), 'W' to 0xFFFCFCFC.toInt()
    )
    private val starPaletteB = mapOf(
        '.' to 0x00000000, 'R' to 0xFF3B82F6.toInt(), 'B' to 0xFFE52521.toInt(),
        'S' to 0xFFFAC000.toInt(), 'Y' to 0xFFFCFCFC.toInt(), 'K' to 0xFF0B0E14.toInt(), 'W' to 0xFFFCFCFC.toInt()
    )

    // --- Small Character Shapes ---
    private val smallIdleRows = listOf(
        "....RRRRR.......",
        "...RRRRRRRRR....",
        "...BBBSSKS......",
        "..BSBSSSKSSS....",
        "..BSBBSSSKSSS...",
        "..BBSSSSKKKK....",
        "....SSSSSSS.....",
        "...BBRBBB.......",
        "..BBBRBBRBBB....",
        ".BBBBRRRRBBBB...",
        ".SSBBRYYRBBSS...",
        ".SSSBRRRRBRSS...",
        ".SSRRRRRRRRSS...",
        "...RRR..RRR.....",
        "..BBB....BBB....",
        ".BBBB....BBBB..."
    )

    private val smallWalk1Rows = listOf(
        "....RRRRR.......",
        "...RRRRRRRRR....",
        "...BBBSSKS......",
        "..BSBSSSKSSS....",
        "..BSBBSSSKSSS...",
        "..BBSSSSKKKK....",
        "....SSSSSSS.....",
        "...BBRBBB.......",
        "..BBBRBBRBB.....",
        "..BBBBRRRRBS....",
        "...BBRYYRRSSS...",
        "...RRRRRRRR.....",
        "..RRRRRRRRR.....",
        "..RRR....RRR....",
        "..BBB.....BBB...",
        "................"
    )

    private val smallWalk2Rows = listOf(
        "....RRRRR.......",
        "...RRRRRRRRR....",
        "...BBBSSKS......",
        "..BSBSSSKSSS....",
        "..BSBBSSSKSSS...",
        "..BBSSSSKKKK....",
        "....SSSSSSS.....",
        "....BBRBB.......",
        "...BBBRBBRB.....",
        "...BBBRRRRSS....",
        "...BBRRYRRSS....",
        "....RRRRRR......",
        "....RRRRRR......",
        "....RRR.RRR.....",
        "...BBB..BBB.....",
        "................"
    )

    private val smallJumpRows = listOf(
        "...........SSS..",
        "....RRRRR..SSS..",
        "...RRRRRRRRRSS..",
        "...BBBSSKS.BB...",
        "..BSBSSSKSSBB...",
        "..BSBBSSSKSSS...",
        "..BBSSSSKKKK....",
        "....SSSSSSS.....",
        "..BBBBRRBBB.....",
        ".BBBBBRRRBBB....",
        ".SS..RRRRR..BBB.",
        ".....RYYRR..BBB.",
        "....RRRRRRR.....",
        "...RRRR..RRR....",
        "..BBB...........",
        "................"
    )

    private val smallSkidRows = listOf(
        "....RRRRR.......",
        "...RRRRRRRRR....",
        "...BBBSSKS......",
        "..BSBSSSKSSS....",
        "..BSBBSSSKSSS...",
        "..BBSSSSKKKK....",
        "....SSSSSSS.....",
        "..BBBBRBBB......",
        ".BBBBBRRBBBB....",
        ".SS.BBRRRRBB....",
        "....BBRYYRR.....",
        "....RRRRRRR.....",
        "...RRRRRRRR.....",
        "...BBB..BBB.....",
        "..BBBB..BBBB....",
        "................"
    )

    private val smallDieRows = listOf(
        ".....RRRRRR.....",
        "....RRRRRRRR....",
        "...SSSKSSKSSS...",
        "...SSSKSSKSSS...",
        "...SSSSSSSSSS...",
        "....SSSSSSSS....",
        "...BBRRRRRRBB...",
        "..BBBRRRRRRBBB..",
        ".SS..RYYRYYR..SS",
        ".SS..RRRRRRR..SS",
        ".....RRRRRRR....",
        "....RRR...RRR...",
        "...BBB.....BBB..",
        "..BBBB.....BBBB.",
        "................",
        "................"
    )

    // Toad unique small cap rows (cute spotted mushroom cap!)
    private val toadSmallIdleRows = listOf(
        "....RRRRRRRR....",
        "..RRYYRRRRYYRR..",
        ".RYYYYRRRRYYYYR.",
        ".RYYRRRRRRRRYYR.",
        ".RRRRRRRRRRRRRR.",
        "..RRRRRRRRRRRR..",
        "....SSKSSKSS....",
        "....SSSSSSSS....",
        "...BBBRRRRBBB...",
        "..BBBBRRRRBBBB..",
        "..SS..BBBB..SS..",
        "......BBBB......",
        ".....BBBBBB.....",
        "....RRR..RRR....",
        "...KKK....KKK...",
        "................"
    )

    // Peach unique small crown + dress rows
    private val peachSmallIdleRows = listOf(
        ".....YY..YY.....",
        ".....YYYYYY.....",
        "....BBBBBBBB....",
        "...BBBSSKSSBB...",
        "...BBSSSSSSBB...",
        "....BSSSSSSB....",
        ".....SSSSSS.....",
        "....RRRRRRRR....",
        "...RRRRYYRRRR...",
        "..SSRRRRRRRRSS..",
        "...RRRRRRRRRR...",
        "..RRRRRRRRRRRR..",
        "..RRRRRRRRRRRR..",
        "...RRRRRRRRRR...",
        "....YY....YY....",
        "................"
    )

    private fun makeBigRows(stride: Int = 0, jump: Boolean = false, duck: Boolean = false): List<String> {
        if (duck) {
            return listOf(
                "................", "................", "................", "................",
                "................", "................", "................", "................",
                "................", "................", "................", "................",
                ".....RRRRRR.....",
                "....RRRRRRRRRR..",
                "....BBBSSKS.....",
                "...BSBSSSKSSS...",
                "...BSBBSSSKSSS..",
                "...BBSSSSKKKK...",
                ".....SSSSSSS....",
                "...BBRRRRRRBB...",
                "..BBBRRRRRRBBB..",
                "..SSRRYYRRYYSS..",
                "...RRRRRRRRRR...",
                "...RRRRRRRRRR...",
                "....RRRR.RRRR...",
                "...BBBB...BBBB..",
                "..BBBBB...BBBBB.",
                "................", "................", "................", "................", "................"
            )
        }
        val base = mutableListOf(
            "................",
            ".....RRRRRR.....",
            "....RRRRRRRRRR..",
            "....BBBSSKS.....",
            "...BSBSSSKSSS...",
            "...BSBBSSSKSSS..",
            "...BBSSSSKKKK...",
            ".....SSSSSSS....",
            "....BBRBBBRB....",
            "...BBBRBBRBBB...",
            "..BBBBRBBRBBBB..",
            "..BBBBRRRRBBBB..",
            "..SSRRRRRRRRSS..",
            "..SSSRRRRRRSSS..",
            "..SSRRRRRRRRSS..",
            "....RRYYRRYYRR..",
            "....RRRRRRRRRR..",
            "....RRRRRRRRRR.."
        )
        if (jump) {
            base[8] = "....BBRBBBRB..SS"
            base[9] = "...BBBRBBRBBB.SS"
            base[10] = "..BBBBRBBRBBBSS."
            base[11] = "..SS..RRRRBBBB.."
            base.add("...RRRR...RRRR..")
            base.add("..RRRR.....RRRR.")
            base.add("..BBB.......BBB.")
            base.add(".BBBB.......BBBB")
        } else when (stride) {
            1 -> {
                base.add("....RRRR..RRRR..")
                base.add("...RRRR....RRRR.")
                base.add("..BBBB......BBBB")
                base.add("..BBBB......BBBB")
            }
            2 -> {
                base.add(".....RRRRRRRR...")
                base.add(".....RRRR.RRR...")
                base.add("....BBBB..BBBB..")
                base.add("....BBBB..BBBB..")
            }
            else -> {
                base.add("....RRRR..RRRR..")
                base.add("....RRR....RRR..")
                base.add("...BBBB....BBBB.")
                base.add("..BBBBB....BBBBB")
            }
        }
        while (base.size < 32) base.add(0, "................")
        return base.take(32)
    }

    private fun buildCharacterSet(
        normalPal: Map<Char, Int>,
        firePal: Map<Char, Int>,
        customSmallIdle: List<String>? = null
    ): CharacterSpriteSet {
        val sIdle = customSmallIdle ?: smallIdleRows
        return CharacterSpriteSet(
            smallIdle = buildPair(sIdle, normalPal),
            smallWalk1 = buildPair(customSmallIdle ?: smallWalk1Rows, normalPal),
            smallWalk2 = buildPair(customSmallIdle ?: smallWalk2Rows, normalPal),
            smallJump = buildPair(customSmallIdle ?: smallJumpRows, normalPal),
            smallSkid = buildPair(customSmallIdle ?: smallSkidRows, normalPal),
            smallDie = buildBitmap(smallDieRows, normalPal),
            bigIdle = buildPair(makeBigRows(0), normalPal),
            bigWalk1 = buildPair(makeBigRows(1), normalPal),
            bigWalk2 = buildPair(makeBigRows(2), normalPal),
            bigJump = buildPair(makeBigRows(jump = true), normalPal),
            bigDuck = buildPair(makeBigRows(duck = true), normalPal),
            fireIdle = buildPair(makeBigRows(0), firePal),
            fireWalk1 = buildPair(makeBigRows(1), firePal),
            fireWalk2 = buildPair(makeBigRows(2), firePal),
            fireJump = buildPair(makeBigRows(jump = true), firePal),
            fireDuck = buildPair(makeBigRows(duck = true), firePal)
        )
    }

    val marioSprites by lazy { buildCharacterSet(marioPalette, marioFirePalette) }
    val luigiSprites by lazy { buildCharacterSet(luigiPalette, luigiFirePalette) }
    val toadSprites by lazy { buildCharacterSet(toadPalette, toadFirePalette, toadSmallIdleRows) }
    val peachSprites by lazy { buildCharacterSet(peachPalette, peachFirePalette, peachSmallIdleRows) }

    fun forCharacter(character: PlayableCharacter): CharacterSpriteSet = when (character) {
        PlayableCharacter.MARIO -> marioSprites
        PlayableCharacter.LUIGI -> luigiSprites
        PlayableCharacter.TOAD -> toadSprites
        PlayableCharacter.PEACH -> peachSprites
    }

    val smallMarioIdle by lazy { marioSprites.smallIdle }
    val smallStarIdle by lazy { buildPair(smallIdleRows, starPaletteA) }
    val smallStarJump by lazy { buildPair(smallJumpRows, starPaletteB) }
    val bigStarIdle by lazy { buildPair(makeBigRows(0), starPaletteA) }
    val bigStarJump by lazy { buildPair(makeBigRows(jump = true), starPaletteB) }

    // --- Detailed AK-47 Assault Rifle Sprites (Lv.1 .. Lv.4) ---
    private val ak47Rows = listOf(
        "..............D.....K.",
        ".....DDDDDDDDDMDDDDDK.",
        "WWWW.KKKKKKKKLLLLDDDDD",
        "WWWLKKKKKKKKKWWWWMM...",
        "WWWW.KKKDDDDD.........",
        ".....KKK.BBB..........",
        ".....KK..BBB..........",
        "..........BBB.........",
        "...........BB........."
    )
    private val ak47DragonRows = listOf(
        "..............D.....K.",
        ".....DDDDDDDDDMDDDDDK.",
        "WWWW.KKKKKKKKLLLLDDDDD",
        "WWWLKKKKKKKKKWWWWMM...",
        "WWWW.KKKDDDDD.........",
        ".....KKKBBBB..........",
        ".....KKBBBBBB.........",
        "........BBBB..........",
        ".........BB..........."
    )
    val ak47Sprite by lazy {
        buildPair(
            ak47Rows,
            mapOf('.' to 0, 'W' to 0xFFA0522D.toInt(), 'L' to 0xFFCD853F.toInt(), 'M' to 0xFF475569.toInt(), 'D' to 0xFF1E293B.toInt(), 'K' to 0xFF090D16.toInt(), 'B' to 0xFF78350F.toInt())
        )
    }
    val ak47GoldSprite by lazy {
        buildPair(
            ak47Rows,
            mapOf('.' to 0, 'W' to 0xFFD97706.toInt(), 'L' to 0xFFFDE047.toInt(), 'M' to 0xFFFBBF24.toInt(), 'D' to 0xFFB45309.toInt(), 'K' to 0xFF1E293B.toInt(), 'B' to 0xFFF59E0B.toInt())
        )
    }
    val ak47PlasmaSprite by lazy {
        buildPair(
            ak47Rows,
            mapOf('.' to 0, 'W' to 0xFF0E7490.toInt(), 'L' to 0xFF67E8F9.toInt(), 'M' to 0xFF22D3EE.toInt(), 'D' to 0xFF1E293B.toInt(), 'K' to 0xFF0F172A.toInt(), 'B' to 0xFF06B6D4.toInt())
        )
    }
    val ak47DragonSprite by lazy {
        buildPair(
            ak47DragonRows,
            mapOf('.' to 0, 'W' to 0xFF991B1B.toInt(), 'L' to 0xFFFACC15.toInt(), 'M' to 0xFFEF4444.toInt(), 'D' to 0xFF450A0A.toInt(), 'K' to 0xFF090D16.toInt(), 'B' to 0xFFEA580C.toInt())
        )
    }

    fun ak47ForLevel(level: Int): SpritePair = when (level) {
        2 -> ak47GoldSprite
        3 -> ak47PlasmaSprite
        4 -> ak47DragonSprite
        else -> ak47Sprite
    }

    // Muzzle Flash Sprite (10x9)
    private val muzzleRows = listOf(
        "...Y......",
        ".YWWY.....",
        "YYWWWY....",
        "WWWWWWYY..",
        "WWWWWWWWYY",
        "WWWWWWYY..",
        "YYWWWY....",
        ".YWWY.....",
        "...Y......"
    )
    val muzzleFlash by lazy {
        buildPair(
            muzzleRows,
            mapOf('.' to 0, 'W' to 0xFFFFFFCC.toInt(), 'Y' to 0xFFFF9800.toInt())
        )
    }

    // --- Goomba 16x16 ---
    private val goombaPaletteOverworld = mapOf(
        '.' to 0x00000000, 'B' to 0xFFC84C0C.toInt(), 'K' to 0xFF000000.toInt(), 'S' to 0xFFFCBC80.toInt()
    )
    private val goombaPaletteUnderground = mapOf(
        '.' to 0x00000000, 'B' to 0xFF008088.toInt(), 'K' to 0xFF000000.toInt(), 'S' to 0xFFFCFCFC.toInt()
    )
    private val goombaWalk1Rows = listOf(
        "......BBBB......",
        ".....BBBBBB.....",
        "....BBBBBBBB....",
        "...BBBBBBBBBB...",
        "..BBKKBBBBKKBB..",
        "..BBKWSBBWSKBB..",
        "..BBKWSBBWSKBB..",
        ".BBBBBBBBBBBBBB.",
        ".BBBBBBBBBBBBBB.",
        "..BBBBBBBBBBBB..",
        ".....SSSSSS.....",
        "....SSSSSSSS....",
        "....SSSSSSSS....",
        "..KKKK....KKKK..",
        ".KKKKKK...KKKK..",
        "................"
    )
    private val goombaWalk2Rows = goombaWalk1Rows.mapIndexed { idx, row ->
        when (idx) {
            13 -> "..KKKK....KKKK.."
            14 -> "..KKKK...KKKKKK."
            else -> row
        }
    }
    private val goombaSquishRows = listOf(
        "................", "................", "................", "................",
        "................", "................", "................", "................",
        "................",
        "...BBBBBBBBBB...",
        "..BBKKBBBBKKBB..",
        ".BBKWSBBBBWSKBB.",
        ".BBBBBBBBBBBBBB.",
        "..KKKKKKKKKKKK..",
        "..KKKKKKKKKKKK..",
        "................"
    )

    val goombaOver1 by lazy { buildBitmap(goombaWalk1Rows, goombaPaletteOverworld) }
    val goombaOver2 by lazy { buildBitmap(goombaWalk2Rows, goombaPaletteOverworld) }
    val goombaOverSquish by lazy { buildBitmap(goombaSquishRows, goombaPaletteOverworld) }
    val goombaUnder1 by lazy { buildBitmap(goombaWalk1Rows, goombaPaletteUnderground) }
    val goombaUnder2 by lazy { buildBitmap(goombaWalk2Rows, goombaPaletteUnderground) }
    val goombaUnderSquish by lazy { buildBitmap(goombaSquishRows, goombaPaletteUnderground) }

    // --- Koopa Troopa 16x24 ---
    private fun koopaPalette(shellColor: Int) = mapOf(
        '.' to 0x00000000, 'G' to shellColor, 'W' to 0xFFFCFCFC.toInt(),
        'Y' to 0xFFFAC000.toInt(), 'K' to 0xFF000000.toInt()
    )
    private fun koopaWalkRows(step: Int, wings: Boolean): List<String> {
        val w = if (wings) "W" else "."
        return listOf(
            "................",
            ".......YYY......",
            "......YYYYY.....",
            "......YYKYY.....",
            ".....YYYYYYY....",
            ".....YYYYKK.....",
            "......YYYY......",
            "....GGGG..YY....",
            "...GGGGGG.YY....",
            "..GGGGGGGGGY....",
            ".$w" + "GGGGGGGGGG....",
            ".$w" + "WGGGGGGGGW....",
            "..WWGGGGGGWW....",
            "..WWGGGGGGWW....",
            "...WWWWWWWW.....",
            "....YYYYYY......",
            if (step == 0) "...YYY..YYY....." else "....YYY.YYY.....",
            if (step == 0) "..YYYY...YYYY..." else "...YYYY.YYYY....",
            "................", "................", "................", "................", "................", "................"
        ).map { it.take(16).padEnd(16, '.') }
    }
    private val koopaShellRows = listOf(
        "................", "................",
        "....GGGGGGGG....", "...GGGGGGGGGG...",
        "..GGWGGGGGGWGG..", "..GGGGGGGGGGGG..",
        ".GGWWGGGGGGWWGG.", ".GGGGGGGGGGGGGG.",
        ".GGWWWWWWWWWWGG.", ".GGGGGGGGGGGGGG.",
        "..WWWWWWWWWWWW..", "..WWWWWWWWWWWW..",
        "...KKKKKKKKKK...", "................", "................", "................"
    )
    val greenKoopa1 by lazy { buildPair(koopaWalkRows(0, false), koopaPalette(0xFF10B981.toInt())) }
    val greenKoopa2 by lazy { buildPair(koopaWalkRows(1, false), koopaPalette(0xFF10B981.toInt())) }
    val greenShell by lazy { buildBitmap(koopaShellRows, koopaPalette(0xFF10B981.toInt())) }
    val redKoopa1 by lazy { buildPair(koopaWalkRows(0, false), koopaPalette(0xFFE53935.toInt())) }
    val redKoopa2 by lazy { buildPair(koopaWalkRows(1, false), koopaPalette(0xFFE53935.toInt())) }
    val redShell by lazy { buildBitmap(koopaShellRows, koopaPalette(0xFFE53935.toInt())) }
    val paraKoopa1 by lazy { buildPair(koopaWalkRows(0, true), koopaPalette(0xFF10B981.toInt())) }
    val paraKoopa2 by lazy { buildPair(koopaWalkRows(1, true), koopaPalette(0xFFE53935.toInt())) }

    // --- Buzzy Beetle ---
    private val buzzyPalette = mapOf('.' to 0, 'B' to 0xFF2563EB.toInt(), 'D' to 0xFF000000.toInt(), 'W' to 0xFFFCFCFC.toInt())
    private val buzzyWalkRows = listOf(
        "....BBBBBBBB....", "...BBBBBBBBBB...", "..BBBWWBBWWBBB..", ".BBBBBBBBBBBBBB.",
        ".BBWWBBBBBBWWBB.", ".BBBBBBBBBBBBBB.", ".BBBBBBBBBBBBBB.", "..DDDDDDDDDDDD..",
        "..WWWWWWWWWWWW..", "...DD.WWWW.DD...", "..DDD..DD..DDD..",
        "................", "................", "................", "................", "................"
    )
    private val buzzyShellRows = listOf(
        "................", "....BBBBBBBB....", "...BBBBBBBBBB...", "..BBBWWBBWWBBB..",
        ".BBBBBBBBBBBBBB.", ".BBBBBBBBBBBBBB.", ".BBBBBBBBBBBBBB.", "..DDDDDDDDDDDD..",
        "..WWWWWWWWWWWW..", "...DDDDDDDDDD...",
        "................", "................", "................", "................", "................", "................"
    )
    val buzzyWalk by lazy { buildPair(buzzyWalkRows, buzzyPalette) }
    val buzzyShell by lazy { buildBitmap(buzzyShellRows, buzzyPalette) }

    // --- Piranha Plant ---
    private val piranhaPalette = mapOf('.' to 0, 'R' to 0xFFE53935.toInt(), 'W' to 0xFFFCFCFC.toInt(), 'G' to 0xFF00A800.toInt(), 'L' to 0xFF80D010.toInt())
    private val piranhaOpenRows = listOf(
        "..WW........WW..", ".WWWW......WWWW.", ".WRRRW....WRRRW.", ".RRRRRW..WRRRRR.",
        ".RRWRRRWWWRRWRR.", ".RRRRRRRRRRRRRR.", "..RRRRRRRRRRRR..", "...WRRRRRRRRW...",
        "....RRRRRRRR....", ".....GGGGGG.....", "....GLLGGLLG....", "...GGLLGGLLGG...",
        "....GGGGGGGG....", "......GGGG......", "......GGGG......", "......GGGG......",
        "......GGGG......", "......GGGG......",
        "................", "................", "................", "................", "................", "................"
    )
    private val piranhaClosedRows = listOf(
        ".....WWWWWW.....", "....WWWRRWWW....", "...WRRRRRRRRW...", "..RRRWRRRRWRRR..",
        "..RRRRRRRRRRRR..", "...RRRRRRRRRR...", "....RRRRRRRR....", ".....GGGGGG.....",
        "....GLLGGLLG....", "...GGLLGGLLGG...", "....GGGGGGGG....", "......GGGG......",
        "......GGGG......", "......GGGG......", "......GGGG......", "......GGGG......",
        "................", "................", "................", "................", "................", "................", "................", "................"
    )
    val piranhaOpen by lazy { buildBitmap(piranhaOpenRows, piranhaPalette) }
    val piranhaClosed by lazy { buildBitmap(piranhaClosedRows, piranhaPalette) }

    // --- Bowser ---
    private val bowserPalette = mapOf(
        '.' to 0, 'G' to 0xFF10B981.toInt(), 'Y' to 0xFFFAC000.toInt(),
        'W' to 0xFFFCFCFC.toInt(), 'R' to 0xFFE53935.toInt(), 'K' to 0xFF000000.toInt()
    )
    private val bowserRows = listOf(
        "....WW..........WW......", "...WWWW...GGGG..WW......", "..GGGGGG.GGGGGG.........",
        ".GGRRRRRGGGGGGGG........", ".GRRWWKGGGGGGGGGG.......", ".GGGGGGGGGGWGGGGGG......",
        ".YYYYYYYYGGGGGGGGGG.....", "..WWWWWWGGGGGGGGGGGG....", "...KKKKGGGGGGGGGGGGGW...",
        "....GGGGGGGGGGGGGGGGWW..", "...GGGGGGGGGGGGGGGGGG...", "..YYYYGGGGGGGGGGGGGGW...",
        "..YYYYYGGGGGGGGGGGGWW...", "..YYYYYYGGGGGGGGGGGG....", "...YYYYYYGGGGGGGGGGG....",
        "....YYYYYGGGGGGGGGG.....", ".....YYYYGGGGGGGGG......", ".....YYYY..YYYYY........",
        "....GGGG....GGGG........", "....GGGG....GGGG........", "...WWWWW....WWWWW.......",
        "........................", "........................", "........................"
    )
    val bowserSprite by lazy { buildPair(bowserRows, bowserPalette) }

    // --- Items & Projectiles ---
    private val superMushroomRows = listOf(
        ".....RRRRRR.....", "...RRRRWWRRRR...", "..RRRWWWWWWRRR..", ".RRRRWWWWWWRRRR.",
        ".RWWWRRRRRRWWWR.", "RWWWWRRRRRRWWWWR", "RWWWWRRRRRRWWWWR", ".RRRWWWWWWWWRRR.",
        ".RRRRRRRRRRRRRR.", "...KKKKKKKKKK...", "...SSSSSSSSSS...", "..SSSKSSSSKSSS..",
        "..SSSKSSSSKSSS..", "...SSSSSSSSSS...", "....SSSSSSSS....", "................"
    )
    val superMushroom by lazy { buildBitmap(superMushroomRows, mapOf('.' to 0, 'R' to 0xFFE52521.toInt(), 'W' to 0xFFFCFCFC.toInt(), 'S' to 0xFFFFD4A3.toInt(), 'K' to 0xFF0B0E14.toInt())) }
    val oneUpMushroom by lazy { buildBitmap(superMushroomRows, mapOf('.' to 0, 'R' to 0xFF10B981.toInt(), 'W' to 0xFFFCFCFC.toInt(), 'S' to 0xFFFFD4A3.toInt(), 'K' to 0xFF0B0E14.toInt())) }

    private val fireFlowerRows = listOf(
        "....RRRRRRRR....", "..RRRYYYYYYRRR..", ".RRYYYYWWYYYYRR.", ".RYYYWWKKWWYYYR.",
        ".RRYYYYWWYYYYRR.", "..RRRYYYYYYRRR..", "....RRRRRRRR....", ".......GG.......",
        "...GG..GG..GG...", "..GGGG.GG.GGGG..", "..GGGGGGGGGGGG..", "...GGGGGGGGGG...",
        ".....GGGGGG.....", ".......GG.......", ".......GG.......", "................"
    )
    val fireFlowerA by lazy { buildBitmap(fireFlowerRows, mapOf('.' to 0, 'R' to 0xFFE53935.toInt(), 'Y' to 0xFFFAC000.toInt(), 'W' to 0xFFFCFCFC.toInt(), 'K' to 0xFF000000.toInt(), 'G' to 0xFF10B981.toInt())) }
    val fireFlowerB by lazy { buildBitmap(fireFlowerRows, mapOf('.' to 0, 'R' to 0xFFFAC000.toInt(), 'Y' to 0xFFFCFCFC.toInt(), 'W' to 0xFFE53935.toInt(), 'K' to 0xFF000000.toInt(), 'G' to 0xFF80D010.toInt())) }

    private val starmanRows = listOf(
        ".......YY.......", "......YYYY......", "......YYYY......", ".....YYYYYY.....",
        ".YYYYYYYYYYYYYY.", "..YYYYKYYKYYYY..", "...YYYKYYKYYY...", "....YYYYYYYY....",
        "....YYYYYYYY....", "...YYYYYYYYYY...", "...YYYY..YYYY...", "..YYYY....YYYY..",
        "..YYY......YYY..", ".YY..........YY.", "................", "................"
    )
    val starmanA by lazy { buildBitmap(starmanRows, mapOf('.' to 0, 'Y' to 0xFFFAC000.toInt(), 'K' to 0xFF000000.toInt())) }
    val starmanB by lazy { buildBitmap(starmanRows, mapOf('.' to 0, 'Y' to 0xFFFCFCFC.toInt(), 'K' to 0xFFE53935.toInt())) }

    private val coinPalette = mapOf('.' to 0, 'Y' to 0xFFFAC000.toInt(), 'W' to 0xFFFEF08A.toInt(), 'K' to 0xFFD97706.toInt())
    val coinA by lazy { buildBitmap(listOf(".....YYYYYY.....", "....YYYYYYYY....", "...YYYWWWWYYY...", "...YYYWKKWYYY...", "...YYYWKKWYYY...", "...YYYWKKWYYY...", "...YYYWKKWYYY...", "...YYYWKKWYYY...", "...YYYWKKWYYY...", "...YYYWWWWYYY...", "....YYYYYYYY....", ".....YYYYYY.....", "................", "................", "................", "................"), coinPalette) }
    val coinB by lazy { buildBitmap(listOf("......YYYY......", "......YYYY......", ".....YYWWYY.....", ".....YYWWYY.....", ".....YYWWYY.....", ".....YYWWYY.....", ".....YYWWYY.....", ".....YYWWYY.....", ".....YYWWYY.....", ".....YYWWYY.....", "......YYYY......", "......YYYY......", "................", "................", "................", "................"), coinPalette) }
    val coinC by lazy { buildBitmap(listOf(".......YY.......", ".......YY.......", ".......WY.......", ".......WY.......", ".......WY.......", ".......WY.......", ".......WY.......", ".......WY.......", ".......WY.......", ".......WY.......", ".......YY.......", ".......YY.......", "................", "................", "................", "................"), coinPalette) }

    private val fireballRows = listOf(
        "................", "......RRRR......", "....RRYYYYRR....", "...RYYWWWWYYR...",
        "...RYWWYYWWYR...", "...RYYWWWWYYR...", "....RRYYYYRR....", "......RRRR......",
        "................", "................", "................", "................", "................", "................", "................", "................"
    )
    val fireballA by lazy { buildBitmap(fireballRows, mapOf('.' to 0, 'R' to 0xFFE53935.toInt(), 'Y' to 0xFFFAC000.toInt(), 'W' to 0xFFFCFCFC.toInt())) }
    val fireballB by lazy { buildBitmap(fireballRows, mapOf('.' to 0, 'R' to 0xFFFAC000.toInt(), 'Y' to 0xFFE53935.toInt(), 'W' to 0xFFFCFCFC.toInt())) }

    // --- Tiles ---
    private fun groundRows() = listOf(
        "LLLLLLLLLLLLLLLK", "LMMMMMMMMMMMMMKK", "LMMMLMMMMMLMMMKK", "LMMMMMMMMMMMMMKK",
        "LMMMMMMMMMMKKMKK", "KKKKKKKKKKKKKMKK", "LMMMKMMMMMMMMMKK", "LMMMKMMMLMMMMMKK",
        "LMMMKMMMMMMMMMKK", "LKKKKKKKKKKKKKKK", "LMMMMMMMKMMMMMKK", "LMLMMMMMKMMMMMKK",
        "LMMMMMMMKMMMLMKK", "LMMMMMMMKMMMMMKK", "KKKKKKKKKKKKKKKK", "KKKKKKKKKKKKKKKK"
    )
    val groundOverworld by lazy { buildBitmap(groundRows(), mapOf('L' to 0xFFFDD09B.toInt(), 'M' to 0xFFD95B16.toInt(), 'K' to 0xFF111827.toInt())) }
    val groundUnderground by lazy { buildBitmap(groundRows(), mapOf('L' to 0xFF60A5FA.toInt(), 'M' to 0xFF1D4ED8.toInt(), 'K' to 0xFF0B0E14.toInt())) }
    val groundCastle by lazy { buildBitmap(groundRows(), mapOf('L' to 0xFFCBD5E1.toInt(), 'M' to 0xFF64748B.toInt(), 'K' to 0xFF0F172A.toInt())) }

    private val brickRows = listOf(
        "LLLLLLLLLLLLLLLL", "MMMMMMMKMMMMMMMK", "MMMMMMMKMMMMMMMK", "KKKKKKKKKKKKKKKK",
        "MMMKMMMMMMMKMMMM", "MMMKMMMMMMMKMMMM", "MMMKMMMMMMMKMMMM", "KKKKKKKKKKKKKKKK",
        "MMMMMMMKMMMMMMMK", "MMMMMMMKMMMMMMMK", "MMMMMMMKMMMMMMMK", "KKKKKKKKKKKKKKKK",
        "MMMKMMMMMMMKMMMM", "MMMKMMMMMMMKMMMM", "MMMKMMMMMMMKMMMM", "KKKKKKKKKKKKKKKK"
    )
    val brickOverworld by lazy { buildBitmap(brickRows, mapOf('L' to 0xFFFED7AA.toInt(), 'M' to 0xFFD95B16.toInt(), 'K' to 0xFF111827.toInt())) }
    val brickUnderground by lazy { buildBitmap(brickRows, mapOf('L' to 0xFF93C5FD.toInt(), 'M' to 0xFF1E40AF.toInt(), 'K' to 0xFF0B0E14.toInt())) }
    val brickCastle by lazy { buildBitmap(brickRows, mapOf('L' to 0xFFE2E8F0.toInt(), 'M' to 0xFF64748B.toInt(), 'K' to 0xFF0F172A.toInt())) }

    private val questionRows = listOf(
        ".KKKKKKKKKKKKKK.", "KYYYYYYYYYYYYYYK", "KYKYYGGGGGGYYKYK", "KYYYGGGGGGGGYYYK",
        "KYYYGGKYYGGKYYYK", "KYYYGGKYYGGKYYYK", "KYYYYYYGGGGKYYYK", "KYYYYYYGGKKYYYYK",
        "KYYYYYYGGKYYYYYK", "KYYYYYYKKYYYYYYK", "KYYYYYYYYYYYYYYK", "KYYYYYYGGYYYYYYK",
        "KYYYYYYGGKYYYYYK", "KYKYYYYKKYYYYKYK", "KYYYYYYYYYYYYYYK", ".KKKKKKKKKKKKKK."
    )
    val questionFrame0 by lazy { buildBitmap(questionRows, mapOf('.' to 0xFF111827.toInt(), 'K' to 0xFF111827.toInt(), 'Y' to 0xFFFBBF24.toInt(), 'G' to 0xFFD95B16.toInt())) }
    val questionFrame1 by lazy { buildBitmap(questionRows, mapOf('.' to 0xFF111827.toInt(), 'K' to 0xFF111827.toInt(), 'Y' to 0xFFF59E0B.toInt(), 'G' to 0xFF9A3412.toInt())) }
    val questionFrame2 by lazy { buildBitmap(questionRows, mapOf('.' to 0xFF111827.toInt(), 'K' to 0xFF111827.toInt(), 'Y' to 0xFFD97706.toInt(), 'G' to 0xFF111827.toInt())) }

    private val usedBlockRows = listOf(
        ".KKKKKKKKKKKKKK.", "KBBBBBBBBBBBBBBK", "KBKBBBBBBBBBBKBK", "KBBBBBBBBBBBBBBK",
        "KBBBBBBBBBBBBBBK", "KBBBBBBBBBBBBBBK", "KBBBBBBBBBBBBBBK", "KBBBBBBBBBBBBBBK",
        "KBBBBBBBBBBBBBBK", "KBBBBBBBBBBBBBBK", "KBBBBBBBBBBBBBBK", "KBBBBBBBBBBBBBBK",
        "KBBBBBBBBBBBBBBK", "KBKBBBBBBBBBBKBK", "KBBBBBBBBBBBBBBK", ".KKKKKKKKKKKKKK."
    )
    val usedBlockOverworld by lazy { buildBitmap(usedBlockRows, mapOf('.' to 0xFF111827.toInt(), 'K' to 0xFF111827.toInt(), 'B' to 0xFF92400E.toInt())) }
    val usedBlockUnderground by lazy { buildBitmap(usedBlockRows, mapOf('.' to 0xFF0B0E14.toInt(), 'K' to 0xFF0B0E14.toInt(), 'B' to 0xFF1E3A8A.toInt())) }

    private val hardBlockRows = listOf(
        "LLLLLLLLLLLLLLLK", "LMMMMMMMMMMMMMKK", "LMLLLLLLLLLLLMKK", "LMLMMMMMMMMMKMKK",
        "LMLMMMMMMMMMKMKK", "LMLMMMMMMMMMKMKK", "LMLMMMMMMMMMKMKK", "LMLMMMMMMMMMKMKK",
        "LMLMMMMMMMMMKMKK", "LMLMMMMMMMMMKMKK", "LMLMMMMMMMMMKMKK", "LMLMMMMMMMMMKMKK",
        "LMLMMMMMMMMMKMKK", "LMKKKKKKKKKKKMKK", "LKKKKKKKKKKKKKKK", "KKKKKKKKKKKKKKKK"
    )
    val hardBlockOverworld by lazy { buildBitmap(hardBlockRows, mapOf('L' to 0xFFFED7AA.toInt(), 'M' to 0xFFD95B16.toInt(), 'K' to 0xFF111827.toInt())) }
    val hardBlockCastle by lazy { buildBitmap(hardBlockRows, mapOf('L' to 0xFFCBD5E1.toInt(), 'M' to 0xFF64748B.toInt(), 'K' to 0xFF0F172A.toInt())) }

    private fun pipePalette(theme: LevelTheme) = if (theme == LevelTheme.UNDERGROUND) {
        mapOf('K' to 0xFF0B0E14.toInt(), 'D' to 0xFF0E7490.toInt(), 'G' to 0xFF06B6D4.toInt(), 'L' to 0xFFA5F3FC.toInt())
    } else {
        mapOf('K' to 0xFF0B0E14.toInt(), 'D' to 0xFF15803D.toInt(), 'G' to 0xFF22C55E.toInt(), 'L' to 0xFF86EFAC.toInt())
    }
    private val pipeTrRows = listOf(
        "KKKKKKKKKKKKKKKK", "GGGGGGGGGGDDDDDK", "GGGGGGGGGDDDDDDK", "GGGGGGGGGDDDDDDK",
        "GGGGGGGGGDDDDDDK", "GGGGGGGGGDDDDDDK", "GGGGGGGGGDDDDDDK", "GGGGGGGGGDDDDDDK",
        "GGGGGGGGGDDDDDDK", "GGGGGGGGGDDDDDDK", "GGGGGGGGGDDDDDDK", "GGGGGGGGGDDDDDDK",
        "GGGGGGGGGDDDDDDK", "KKKKKKKKKKKKKKKK", "GGGGGGGDDDDDDK  ", "GGGGGGGDDDDDDK  "
    )
    private fun buildPipeTl(theme: LevelTheme): ImageBitmap {
        val rows = listOf(
            "KKKKKKKKKKKKKKKK", "KLLLLGGGGGGGGGGG", "KLLGGGGLLLLGGGGG", "KLLGGGGLLLLGGGGG",
            "KLLGGGGLLLLGGGGG", "KLLGGGGLLLLGGGGG", "KLLGGGGLLLLGGGGG", "KLLGGGGLLLLGGGGG",
            "KLLGGGGLLLLGGGGG", "KLLGGGGLLLLGGGGG", "KLLGGGGLLLLGGGGG", "KLLGGGGLLLLGGGGG",
            "KLLGGGGLLLLGGGGG", "KKKKKKKKKKKKKKKK", "  KLLGGGLLGGGGGG", "  KLLGGGLLGGGGGG"
        )
        return buildBitmap(rows, pipePalette(theme) + (' ' to 0))
    }
    private fun buildPipeTr(theme: LevelTheme) = buildBitmap(pipeTrRows, pipePalette(theme) + (' ' to 0))
    private val pipeBlRows = List(16) { "  KLLGGGLLGGGGGG" }
    private val pipeBrRows = List(16) { "GGGGGGGDDDDDDK  " }

    val pipeGreenTl by lazy { buildPipeTl(LevelTheme.OVERWORLD) }
    val pipeGreenTr by lazy { buildPipeTr(LevelTheme.OVERWORLD) }
    val pipeGreenBl by lazy { buildBitmap(pipeBlRows, pipePalette(LevelTheme.OVERWORLD) + (' ' to 0)) }
    val pipeGreenBr by lazy { buildBitmap(pipeBrRows, pipePalette(LevelTheme.OVERWORLD) + (' ' to 0)) }
    val pipeBlueTl by lazy { buildPipeTl(LevelTheme.UNDERGROUND) }
    val pipeBlueTr by lazy { buildPipeTr(LevelTheme.UNDERGROUND) }
    val pipeBlueBl by lazy { buildBitmap(pipeBlRows, pipePalette(LevelTheme.UNDERGROUND) + (' ' to 0)) }
    val pipeBlueBr by lazy { buildBitmap(pipeBrRows, pipePalette(LevelTheme.UNDERGROUND) + (' ' to 0)) }

    private val treeTopPalette = mapOf('.' to 0, 'K' to 0xFF0B0E14.toInt(), 'L' to 0xFF86EFAC.toInt(), 'G' to 0xFF16A34A.toInt(), 'B' to 0xFFD95B16.toInt())
    val treeTopLeft by lazy { buildBitmap(listOf("..KKKKKKKKKKKKKK", ".KLLLLLLLLLLLLLL", "KLLGGGGGGGGGGGGG", "KGGGGGGGGGGGGGGG", "KGGGGGGGGGGGGGGG", "KGGGGGGGGGGGGGGG", "KGGGGGGGGGGGGGGG", ".KKKKKKKKKKKKKKK", "......BBBBBBBBBB", "......BBBBBBBBBB", "......BBBBBBBBBB", "......BBBBBBBBBB", "................", "................", "................", "................"), treeTopPalette) }
    val treeTopMid by lazy { buildBitmap(listOf("KKKKKKKKKKKKKKKK", "LLLLLLLLLLLLLLLL", "GGGGGGGGGGGGGGGG", "GGGGGGGGGGGGGGGG", "GGGGGGGGGGGGGGGG", "GGGGGGGGGGGGGGGG", "GGGGGGGGGGGGGGGG", "KKKKKKKKKKKKKKKK", "BBBBBBBBBBBBBBBB", "BBBBBBBBBBBBBBBB", "BBBBBBBBBBBBBBBB", "BBBBBBBBBBBBBBBB", "................", "................", "................", "................"), treeTopPalette) }
    val treeTopRight by lazy { buildBitmap(listOf("KKKKKKKKKKKKKK..", "LLLLLLLLLLLLLLK.", "GGGGGGGGGGGGGGGK", "GGGGGGGGGGGGGGGK", "GGGGGGGGGGGGGGGK", "GGGGGGGGGGGGGGGK", "GGGGGGGGGGGGGGGK", "KKKKKKKKKKKKKKK.", "BBBBBBBBBB......", "BBBBBBBBBB......", "BBBBBBBBBB......", "BBBBBBBBBB......", "................", "................", "................", "................"), treeTopPalette) }
    val treeTrunk by lazy { buildBitmap(List(16) { "...KBBBBBBBBK..." }, mapOf('.' to 0, 'K' to 0xFF0B0E14.toInt(), 'B' to 0xFFD95B16.toInt())) }

    val bridgeTile by lazy { buildBitmap(listOf("YYYYYYYYYYYYYYYY", "KYYKYYKYYKYYKYYK", "KKKKKKKKKKKKKKKK", "....RRRRRRRR....", "...RRR....RRR...", "................", "................", "................", "................", "................", "................", "................", "................", "................", "................", "................"), mapOf('.' to 0, 'Y' to 0xFFFAC000.toInt(), 'R' to 0xFFD95B16.toInt(), 'K' to 0xFF000000.toInt())) }
    val axeTile by lazy { buildBitmap(listOf("................", "....WWWW........", "...WWWWWW.......", "..WWWWWWWW.YY...", "..WWWWWWWWYYY...", "..WWWWWWWWYY....", "...WWWWWW.YY....", "....WWWW..YY....", "..........YY....", "..........YY....", "..........YY....", "..........YY....", "..........YY....", "..........KK....", "................", "................"), mapOf('.' to 0, 'W' to 0xFFFCFCFC.toInt(), 'Y' to 0xFFFAC000.toInt(), 'K' to 0xFF000000.toInt())) }
    val lavaTopTile by lazy { buildBitmap(listOf("....RRRR....RRRR", "..RRRRRRRRRRRRRR", ".RRRYYYYRRRRYYYY", "RRRRRRRRRRRRRRRR", "RRRRRRRRRRRRRRRR", "RRRRRRRRRRRRRRRR", "RRRRRRRRRRRRRRRR", "RRRRRRRRRRRRRRRR", "RRRRRRRRRRRRRRRR", "RRRRRRRRRRRRRRRR", "RRRRRRRRRRRRRRRR", "RRRRRRRRRRRRRRRR", "RRRRRRRRRRRRRRRR", "RRRRRRRRRRRRRRRR", "RRRRRRRRRRRRRRRR", "RRRRRRRRRRRRRRRR"), mapOf('.' to 0, 'R' to 0xFFE53935.toInt(), 'Y' to 0xFFFF9800.toInt())) }
    val lavaBodyTile by lazy { buildBitmap(List(16) { "RRRRRRRRRRRRRRRR" }, mapOf('R' to 0xFFE53935.toInt())) }
}
