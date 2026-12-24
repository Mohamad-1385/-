package com.example.game.sprites

import android.graphics.Bitmap
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.example.game.model.CustomCharacterConfig
import com.example.game.model.FaceStyle
import com.example.game.model.HairStyle
import com.example.game.model.LevelTheme
import com.example.game.model.PlayableCharacter
import com.example.game.model.WeaponType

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

    private val warioPalette = mapOf(
        '.' to 0x00000000, 'R' to 0xFFFACC15.toInt(), 'B' to 0xFF7E22CE.toInt(),
        'S' to 0xFFFFC188.toInt(), 'Y' to 0xFF22C55E.toInt(), 'K' to 0xFF0B0E14.toInt(), 'W' to 0xFFFCFCFC.toInt()
    )
    private val warioFirePalette = mapOf(
        '.' to 0x00000000, 'R' to 0xFFFCFCFC.toInt(), 'B' to 0xFF7E22CE.toInt(),
        'S' to 0xFFFFC188.toInt(), 'Y' to 0xFFFACC15.toInt(), 'K' to 0xFF0B0E14.toInt(), 'W' to 0xFFFCFCFC.toInt()
    )

    private val yoshiPalette = mapOf(
        '.' to 0x00000000, 'R' to 0xFF22C55E.toInt(), 'B' to 0xFFE52521.toInt(),
        'S' to 0xFF86EFAC.toInt(), 'Y' to 0xFFFACC15.toInt(), 'K' to 0xFF0B0E14.toInt(), 'W' to 0xFFFCFCFC.toInt()
    )
    private val yoshiFirePalette = mapOf(
        '.' to 0x00000000, 'R' to 0xFFFCFCFC.toInt(), 'B' to 0xFF16A34A.toInt(),
        'S' to 0xFF86EFAC.toInt(), 'Y' to 0xFFFACC15.toInt(), 'K' to 0xFF0B0E14.toInt(), 'W' to 0xFFFCFCFC.toInt()
    )

    private val rosalinaPalette = mapOf(
        '.' to 0x00000000, 'R' to 0xFF38BDF8.toInt(), 'B' to 0xFFFDE047.toInt(),
        'S' to 0xFFFFC994.toInt(), 'Y' to 0xFFFEF08A.toInt(), 'K' to 0xFF0B0E14.toInt(), 'W' to 0xFFFCFCFC.toInt()
    )
    private val rosalinaFirePalette = mapOf(
        '.' to 0x00000000, 'R' to 0xFFFCFCFC.toInt(), 'B' to 0xFF0EA5E9.toInt(),
        'S' to 0xFFFFC994.toInt(), 'Y' to 0xFFFACC15.toInt(), 'K' to 0xFF0B0E14.toInt(), 'W' to 0xFFFCFCFC.toInt()
    )

    private val shadowNinjaPalette = mapOf(
        '.' to 0x00000000, 'R' to 0xFF1E293B.toInt(), 'B' to 0xFF0F172A.toInt(),
        'S' to 0xFFFFC188.toInt(), 'Y' to 0xFFEF4444.toInt(), 'K' to 0xFF020617.toInt(), 'W' to 0xFF38BDF8.toInt()
    )
    private val shadowNinjaFirePalette = mapOf(
        '.' to 0x00000000, 'R' to 0xFFEF4444.toInt(), 'B' to 0xFF0F172A.toInt(),
        'S' to 0xFFFFC188.toInt(), 'Y' to 0xFFFACC15.toInt(), 'K' to 0xFF020617.toInt(), 'W' to 0xFFFCFCFC.toInt()
    )

    private val fireHeroPalette = mapOf(
        '.' to 0x00000000, 'R' to 0xFFEA580C.toInt(), 'B' to 0xFF991B1B.toInt(),
        'S' to 0xFFFFC188.toInt(), 'Y' to 0xFFFDE047.toInt(), 'K' to 0xFF1F0A0A.toInt(), 'W' to 0xFFFFFBEB.toInt()
    )
    private val fireHeroFirePalette = mapOf(
        '.' to 0x00000000, 'R' to 0xFFFACC15.toInt(), 'B' to 0xFFEA580C.toInt(),
        'S' to 0xFFFFC188.toInt(), 'Y' to 0xFFFFFFFF.toInt(), 'K' to 0xFF1F0A0A.toInt(), 'W' to 0xFFFCFCFC.toInt()
    )
    private val waterHeroPalette = mapOf(
        '.' to 0x00000000, 'R' to 0xFF0EA5E9.toInt(), 'B' to 0xFF1E3A8A.toInt(),
        'S' to 0xFFFFC188.toInt(), 'Y' to 0xFF67E8F9.toInt(), 'K' to 0xFF082F49.toInt(), 'W' to 0xFFECFEFF.toInt()
    )
    private val waterHeroFirePalette = mapOf(
        '.' to 0x00000000, 'R' to 0xFF67E8F9.toInt(), 'B' to 0xFF0284C7.toInt(),
        'S' to 0xFFFFC188.toInt(), 'Y' to 0xFFFFFFFF.toInt(), 'K' to 0xFF082F49.toInt(), 'W' to 0xFFFCFCFC.toInt()
    )
    private val earthHeroPalette = mapOf(
        '.' to 0x00000000, 'R' to 0xFFD97706.toInt(), 'B' to 0xFF57534E.toInt(),
        'S' to 0xFFFFC188.toInt(), 'Y' to 0xFF4ADE80.toInt(), 'K' to 0xFF1C1917.toInt(), 'W' to 0xFFFEF3C7.toInt()
    )
    private val earthHeroFirePalette = mapOf(
        '.' to 0x00000000, 'R' to 0xFF4ADE80.toInt(), 'B' to 0xFFB45309.toInt(),
        'S' to 0xFFFFC188.toInt(), 'Y' to 0xFFFACC15.toInt(), 'K' to 0xFF1C1917.toInt(), 'W' to 0xFFFCFCFC.toInt()
    )
    private val windHeroPalette = mapOf(
        '.' to 0x00000000, 'R' to 0xFF10B981.toInt(), 'B' to 0xFF0F766E.toInt(),
        'S' to 0xFFFFC188.toInt(), 'Y' to 0xFFA7F3D0.toInt(), 'K' to 0xFF042F2E.toInt(), 'W' to 0xFFECFDF5.toInt()
    )
    private val windHeroFirePalette = mapOf(
        '.' to 0x00000000, 'R' to 0xFFA7F3D0.toInt(), 'B' to 0xFF10B981.toInt(),
        'S' to 0xFFFFC188.toInt(), 'Y' to 0xFFFACC15.toInt(), 'K' to 0xFF042F2E.toInt(), 'W' to 0xFFFCFCFC.toInt()
    )

    private val shadowMagePalette = mapOf(
        '.' to 0x00000000, 'R' to 0xFF7C3AED.toInt(), 'B' to 0xFF3B0764.toInt(),
        'S' to 0xFFFFC188.toInt(), 'Y' to 0xFFFACC15.toInt(), 'K' to 0xFF09050A.toInt(), 'W' to 0xFFE9D5FF.toInt()
    )
    private val shadowMageFirePalette = mapOf(
        '.' to 0x00000000, 'R' to 0xFFE9D5FF.toInt(), 'B' to 0xFF7C3AED.toInt(),
        'S' to 0xFFFFC188.toInt(), 'Y' to 0xFFFDE047.toInt(), 'K' to 0xFF09050A.toInt(), 'W' to 0xFFFCFCFC.toInt()
    )
    private val cyberKnightPalette = mapOf(
        '.' to 0x00000000, 'R' to 0xFF0284C7.toInt(), 'B' to 0xFF334155.toInt(),
        'S' to 0xFFE2E8F0.toInt(), 'Y' to 0xFF22D3EE.toInt(), 'K' to 0xFF0F172A.toInt(), 'W' to 0xFF67E8F9.toInt()
    )
    private val cyberKnightFirePalette = mapOf(
        '.' to 0x00000000, 'R' to 0xFF67E8F9.toInt(), 'B' to 0xFF0284C7.toInt(),
        'S' to 0xFFE2E8F0.toInt(), 'Y' to 0xFFFACC15.toInt(), 'K' to 0xFF0F172A.toInt(), 'W' to 0xFFFFFFFF.toInt()
    )
    private val ancientGuardianPalette = mapOf(
        '.' to 0x00000000, 'R' to 0xFFD97706.toInt(), 'B' to 0xFF78350F.toInt(),
        'S' to 0xFFFFD4A3.toInt(), 'Y' to 0xFFFACC15.toInt(), 'K' to 0xFF1C1917.toInt(), 'W' to 0xFFFEF3C7.toInt()
    )
    private val ancientGuardianFirePalette = mapOf(
        '.' to 0x00000000, 'R' to 0xFFFEF08A.toInt(), 'B' to 0xFFD97706.toInt(),
        'S' to 0xFFFFD4A3.toInt(), 'Y' to 0xFFFFFFFF.toInt(), 'K' to 0xFF1C1917.toInt(), 'W' to 0xFFFCFCFC.toInt()
    )

    private val phoenixKnightPalette = mapOf(
        '.' to 0x00000000, 'R' to 0xFFDC2626.toInt(), 'B' to 0xFF9A3412.toInt(),
        'S' to 0xFFFFD4A3.toInt(), 'Y' to 0xFFFACC15.toInt(), 'K' to 0xFF1E1B4B.toInt(), 'W' to 0xFFFEF08A.toInt()
    )
    private val phoenixKnightFirePalette = mapOf(
        '.' to 0x00000000, 'R' to 0xFFFACC15.toInt(), 'B' to 0xFFEA580C.toInt(),
        'S' to 0xFFFFD4A3.toInt(), 'Y' to 0xFFFFFFFF.toInt(), 'K' to 0xFF450A0A.toInt(), 'W' to 0xFFFFFFFF.toInt()
    )
    private val frostQueenPalette = mapOf(
        '.' to 0x00000000, 'R' to 0xFF0284C7.toInt(), 'B' to 0xFF38BDF8.toInt(),
        'S' to 0xFFE0F2FE.toInt(), 'Y' to 0xFFFFFFFF.toInt(), 'K' to 0xFF082F49.toInt(), 'W' to 0xFFBAE6FD.toInt()
    )
    private val frostQueenFirePalette = mapOf(
        '.' to 0x00000000, 'R' to 0xFFBAE6FD.toInt(), 'B' to 0xFF0EA5E9.toInt(),
        'S' to 0xFFFFFFFF.toInt(), 'Y' to 0xFF22D3EE.toInt(), 'K' to 0xFF082F49.toInt(), 'W' to 0xFFFFFFFF.toInt()
    )
    private val voltStrikerPalette = mapOf(
        '.' to 0x00000000, 'R' to 0xFFEAB308.toInt(), 'B' to 0xFF1E293B.toInt(),
        'S' to 0xFFFFD4A3.toInt(), 'Y' to 0xFF38BDF8.toInt(), 'K' to 0xFF0F172A.toInt(), 'W' to 0xFFFEF08A.toInt()
    )
    private val voltStrikerFirePalette = mapOf(
        '.' to 0x00000000, 'R' to 0xFFFEF08A.toInt(), 'B' to 0xFF0EA5E9.toInt(),
        'S' to 0xFFFFD4A3.toInt(), 'Y' to 0xFFFFFFFF.toInt(), 'K' to 0xFF0F172A.toInt(), 'W' to 0xFFFFFFFF.toInt()
    )
    private val chronoThiefPalette = mapOf(
        '.' to 0x00000000, 'R' to 0xFF14B8A6.toInt(), 'B' to 0xFF134E4A.toInt(),
        'S' to 0xFFFFC188.toInt(), 'Y' to 0xFF5EEAD4.toInt(), 'K' to 0xFF042F2E.toInt(), 'W' to 0xFFCCFBF1.toInt()
    )
    private val chronoThiefFirePalette = mapOf(
        '.' to 0x00000000, 'R' to 0xFF5EEAD4.toInt(), 'B' to 0xFF0D9488.toInt(),
        'S' to 0xFFFFC188.toInt(), 'Y' to 0xFFFACC15.toInt(), 'K' to 0xFF042F2E.toInt(), 'W' to 0xFFFFFFFF.toInt()
    )
    private val voidPaladinPalette = mapOf(
        '.' to 0x00000000, 'R' to 0xFF9333EA.toInt(), 'B' to 0xFF1E1B4B.toInt(),
        'S' to 0xFFE2E8F0.toInt(), 'Y' to 0xFFC084FC.toInt(), 'K' to 0xFF020617.toInt(), 'W' to 0xFFE9D5FF.toInt()
    )
    private val voidPaladinFirePalette = mapOf(
        '.' to 0x00000000, 'R' to 0xFFC084FC.toInt(), 'B' to 0xFF581C87.toInt(),
        'S' to 0xFFE2E8F0.toInt(), 'Y' to 0xFFFACC15.toInt(), 'K' to 0xFF020617.toInt(), 'W' to 0xFFFFFFFF.toInt()
    )
    private val solarMonkPalette = mapOf(
        '.' to 0x00000000, 'R' to 0xFFF59E0B.toInt(), 'B' to 0xFF9A3412.toInt(),
        'S' to 0xFFFFC188.toInt(), 'Y' to 0xFFFEF08A.toInt(), 'K' to 0xFF451A03.toInt(), 'W' to 0xFFFFFFFF.toInt()
    )
    private val solarMonkFirePalette = mapOf(
        '.' to 0x00000000, 'R' to 0xFFFEF08A.toInt(), 'B' to 0xFFD97706.toInt(),
        'S' to 0xFFFFC188.toInt(), 'Y' to 0xFFFFFFFF.toInt(), 'K' to 0xFF451A03.toInt(), 'W' to 0xFFFFFFFF.toInt()
    )
    private val bomberGoblinPalette = mapOf(
        '.' to 0x00000000, 'R' to 0xFF65A30D.toInt(), 'B' to 0xFF475569.toInt(),
        'S' to 0xFFBEF264.toInt(), 'Y' to 0xFFF97316.toInt(), 'K' to 0xFF0F172A.toInt(), 'W' to 0xFFFEF08A.toInt()
    )
    private val bomberGoblinFirePalette = mapOf(
        '.' to 0x00000000, 'R' to 0xFFF97316.toInt(), 'B' to 0xFF3F6212.toInt(),
        'S' to 0xFFBEF264.toInt(), 'Y' to 0xFFFACC15.toInt(), 'K' to 0xFF0F172A.toInt(), 'W' to 0xFFFFFFFF.toInt()
    )
    private val mechaRangerPalette = mapOf(
        '.' to 0x00000000, 'R' to 0xFF475569.toInt(), 'B' to 0xFF0F172A.toInt(),
        'S' to 0xFFCBD5E1.toInt(), 'Y' to 0xFF22D3EE.toInt(), 'K' to 0xFF020617.toInt(), 'W' to 0xFF38BDF8.toInt()
    )
    private val mechaRangerFirePalette = mapOf(
        '.' to 0x00000000, 'R' to 0xFF38BDF8.toInt(), 'B' to 0xFF334155.toInt(),
        'S' to 0xFFE2E8F0.toInt(), 'Y' to 0xFFFACC15.toInt(), 'K' to 0xFF020617.toInt(), 'W' to 0xFFFFFFFF.toInt()
    )

    private fun basePaletteFor(character: PlayableCharacter): Pair<Map<Char, Int>, Map<Char, Int>> = when (character) {
        PlayableCharacter.LUIGI -> luigiPalette to luigiFirePalette
        PlayableCharacter.TOAD -> toadPalette to toadFirePalette
        PlayableCharacter.PEACH -> peachPalette to peachFirePalette
        PlayableCharacter.WARIO -> warioPalette to warioFirePalette
        PlayableCharacter.YOSHI -> yoshiPalette to yoshiFirePalette
        PlayableCharacter.ROSALINA -> rosalinaPalette to rosalinaFirePalette
        PlayableCharacter.SHADOW_NINJA -> shadowNinjaPalette to shadowNinjaFirePalette
        PlayableCharacter.SHADOW_MAGE -> shadowMagePalette to shadowMageFirePalette
        PlayableCharacter.CYBER_KNIGHT -> cyberKnightPalette to cyberKnightFirePalette
        PlayableCharacter.ANCIENT_GUARDIAN -> ancientGuardianPalette to ancientGuardianFirePalette
        PlayableCharacter.PHOENIX_KNIGHT -> phoenixKnightPalette to phoenixKnightFirePalette
        PlayableCharacter.FROST_QUEEN -> frostQueenPalette to frostQueenFirePalette
        PlayableCharacter.VOLT_STRIKER -> voltStrikerPalette to voltStrikerFirePalette
        PlayableCharacter.CHRONO_THIEF -> chronoThiefPalette to chronoThiefFirePalette
        PlayableCharacter.VOID_PALADIN -> voidPaladinPalette to voidPaladinFirePalette
        PlayableCharacter.SOLAR_MONK -> solarMonkPalette to solarMonkFirePalette
        PlayableCharacter.BOMBER_GOBLIN -> bomberGoblinPalette to bomberGoblinFirePalette
        PlayableCharacter.MECHA_RANGER -> mechaRangerPalette to mechaRangerFirePalette
        else -> marioPalette to marioFirePalette
    }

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
    val warioSprites by lazy { buildCharacterSet(warioPalette, warioFirePalette) }
    val yoshiSprites by lazy { buildCharacterSet(yoshiPalette, yoshiFirePalette) }
    val rosalinaSprites by lazy { buildCharacterSet(rosalinaPalette, rosalinaFirePalette, peachSmallIdleRows) }
    val shadowNinjaSprites by lazy { buildCharacterSet(shadowNinjaPalette, shadowNinjaFirePalette) }
    val fireHeroSprites by lazy { buildCharacterSet(fireHeroPalette, fireHeroFirePalette) }
    val waterHeroSprites by lazy { buildCharacterSet(waterHeroPalette, waterHeroFirePalette) }
    val earthHeroSprites by lazy { buildCharacterSet(earthHeroPalette, earthHeroFirePalette) }
    val windHeroSprites by lazy { buildCharacterSet(windHeroPalette, windHeroFirePalette) }
    val shadowMageSprites by lazy { buildCharacterSet(shadowMagePalette, shadowMageFirePalette) }
    val cyberKnightSprites by lazy { buildCharacterSet(cyberKnightPalette, cyberKnightFirePalette) }
    val ancientGuardianSprites by lazy { buildCharacterSet(ancientGuardianPalette, ancientGuardianFirePalette) }
    val phoenixKnightSprites by lazy { buildCharacterSet(phoenixKnightPalette, phoenixKnightFirePalette) }
    val frostQueenSprites by lazy { buildCharacterSet(frostQueenPalette, frostQueenFirePalette, peachSmallIdleRows) }
    val voltStrikerSprites by lazy { buildCharacterSet(voltStrikerPalette, voltStrikerFirePalette) }
    val chronoThiefSprites by lazy { buildCharacterSet(chronoThiefPalette, chronoThiefFirePalette) }
    val voidPaladinSprites by lazy { buildCharacterSet(voidPaladinPalette, voidPaladinFirePalette) }
    val solarMonkSprites by lazy { buildCharacterSet(solarMonkPalette, solarMonkFirePalette) }
    val bomberGoblinSprites by lazy { buildCharacterSet(bomberGoblinPalette, bomberGoblinFirePalette, toadSmallIdleRows) }
    val mechaRangerSprites by lazy { buildCharacterSet(mechaRangerPalette, mechaRangerFirePalette) }

    private var cachedCustomConfig: CustomCharacterConfig? = null
    private var cachedCustomSet: CharacterSpriteSet? = null

    private fun applyCustomHeadToRows(
        rows: List<String>,
        config: CustomCharacterConfig,
        isBig: Boolean
    ): List<String> {
        val out = rows.toMutableList()
        val headStart = if (isBig) 1 else 0
        // Customize hair (rows headStart..headStart+1) and side locks
        val h0: String
        val h1: String
        when (config.hairStyle) {
            HairStyle.CAP -> {
                h0 = if (isBig) ".....RRRRRR....." else "....RRRRR......."
                h1 = if (isBig) "....RRRRRRRRRR.." else "...RRRRRRRRR...."
            }
            HairStyle.SPIKY -> {
                h0 = if (isBig) "...H..H..H..H..." else "..H..H..H..H...."
                h1 = if (isBig) "...HHHHHHHHHH..." else "..HHHHHHHHHH...."
            }
            HairStyle.LONG -> {
                h0 = if (isBig) "....HHHHHHHH...." else "...HHHHHHHH....."
                h1 = if (isBig) "...HHHHHHHHHH..." else "..HHHHHHHHHHH..."
            }
            HairStyle.AFRO -> {
                h0 = if (isBig) "...HHHHHHHHHH..." else "..HHHHHHHHHH...."
                h1 = if (isBig) "..HHHHHHHHHHHH.." else ".HHHHHHHHHHHH..."
            }
            HairStyle.MOHAWK -> {
                h0 = if (isBig) "......HHHH......" else ".....HHHH......."
                h1 = if (isBig) ".....HHHHHH....." else "....HHHHHH......"
            }
        }
        if (headStart + 1 < out.size) {
            out[headStart] = h0
            out[headStart + 1] = h1
        }
        // Customize face rows (headStart+2 .. headStart+5)
        val hairEdge = if (config.hairStyle == HairStyle.LONG) "HH" else "H."
        val f0: String
        val f1: String
        val f2: String
        val f3: String
        when (config.faceStyle) {
            FaceStyle.CLASSIC_STACHE -> {
                f0 = "...HHHSSKS......"
                f1 = "..HSHSSSKSSS...."
                f2 = "..HSHHSSSKSSS..."
                f3 = "..HHSSSSKKKK...."
            }
            FaceStyle.COOL_SHADES -> {
                f0 = "...HHHSSKS......"
                f1 = "..HSHSSGGGGGS..."
                f2 = "..HSHHSSGGGGS..."
                f3 = "..HHSSSSSSSS...."
            }
            FaceStyle.FIERCE_HERO -> {
                f0 = "...HHHKKKK......"
                f1 = "..HSHSSSKSSS...."
                f2 = "..HSHHSSSKSSS..."
                f3 = "..HHSSSSSKSS...."
            }
            FaceStyle.HAPPY_SMILE -> {
                f0 = "...HHHSSKS......"
                f1 = "..HSHSSSKSSS...."
                f2 = "..HSHHSSSSSSS..."
                f3 = "..HHSSSSMMMS...."
            }
            FaceStyle.NINJA_MASK -> {
                f0 = "...HHHSSKS......"
                f1 = "..HSHSSSKSSS...."
                f2 = "..HSHHBBBBBB...."
                f3 = "..HHBBBBBBBB...."
            }
        }
        if (headStart + 5 < out.size) {
            val pad = if (isBig) " " else ""
            out[headStart + 2] = (if (isBig) ".$f0".take(16) else f0).replace("H.", hairEdge).take(16).padEnd(16, '.')
            out[headStart + 3] = (if (isBig) ".$f1".take(16) else f1).take(16).padEnd(16, '.')
            out[headStart + 4] = (if (isBig) ".$f2".take(16) else f2).take(16).padEnd(16, '.')
            out[headStart + 5] = (if (isBig) ".$f3".take(16) else f3).take(16).padEnd(16, '.')
            @Suppress("UNUSED_VARIABLE") val unused = pad
        }
        return out
    }

    private fun buildCustomCharacterSet(config: CustomCharacterConfig): CharacterSpriteSet {
        val primaryBody = if (config.armorStyle != com.example.game.model.ArmorStyle.NONE) {
            config.armorStyle.argb
        } else {
            config.outfitStyle.primaryArgb
        }
        val secondaryBody = if (config.shoeStyle != com.example.game.model.ShoeStyle.LEATHER) {
            config.shoeStyle.argb
        } else {
            config.outfitStyle.secondaryArgb
        }
        val gloveOrAccent = config.gloveStyle.argb
        val normalPal = mapOf(
            '.' to 0x00000000,
            'R' to primaryBody,
            'B' to secondaryBody,
            'H' to config.hairColor.argb,
            'S' to 0xFFFFC188.toInt(),
            'Y' to config.colorTheme.accentArgb.toInt(),
            'K' to 0xFF0B0E14.toInt(),
            'W' to gloveOrAccent,
            'G' to 0xFF22D3EE.toInt(),
            'M' to 0xFFE11D48.toInt()
        )
        val firePal = normalPal + mapOf(
            'R' to 0xFFFCFCFC.toInt(),
            'B' to primaryBody
        )

        return CharacterSpriteSet(
            smallIdle = buildPair(applyCustomHeadToRows(smallIdleRows, config, false), normalPal),
            smallWalk1 = buildPair(applyCustomHeadToRows(smallWalk1Rows, config, false), normalPal),
            smallWalk2 = buildPair(applyCustomHeadToRows(smallWalk2Rows, config, false), normalPal),
            smallJump = buildPair(applyCustomHeadToRows(smallJumpRows, config, false), normalPal),
            smallSkid = buildPair(applyCustomHeadToRows(smallSkidRows, config, false), normalPal),
            smallDie = buildBitmap(smallDieRows, normalPal),
            bigIdle = buildPair(applyCustomHeadToRows(makeBigRows(0), config, true), normalPal),
            bigWalk1 = buildPair(applyCustomHeadToRows(makeBigRows(1), config, true), normalPal),
            bigWalk2 = buildPair(applyCustomHeadToRows(makeBigRows(2), config, true), normalPal),
            bigJump = buildPair(applyCustomHeadToRows(makeBigRows(jump = true), config, true), normalPal),
            bigDuck = buildPair(makeBigRows(duck = true), normalPal),
            fireIdle = buildPair(applyCustomHeadToRows(makeBigRows(0), config, true), firePal),
            fireWalk1 = buildPair(applyCustomHeadToRows(makeBigRows(1), config, true), firePal),
            fireWalk2 = buildPair(applyCustomHeadToRows(makeBigRows(2), config, true), firePal),
            fireJump = buildPair(applyCustomHeadToRows(makeBigRows(jump = true), config, true), firePal),
            fireDuck = buildPair(makeBigRows(duck = true), firePal)
        )
    }

    fun forCharacter(
        character: PlayableCharacter,
        customConfig: CustomCharacterConfig = CustomCharacterConfig()
    ): CharacterSpriteSet {
        return when (character) {
            PlayableCharacter.MARIO -> marioSprites
            PlayableCharacter.LUIGI -> luigiSprites
            PlayableCharacter.TOAD -> toadSprites
            PlayableCharacter.PEACH -> peachSprites
            PlayableCharacter.WARIO -> warioSprites
            PlayableCharacter.YOSHI -> yoshiSprites
            PlayableCharacter.ROSALINA -> rosalinaSprites
            PlayableCharacter.SHADOW_NINJA -> shadowNinjaSprites
            PlayableCharacter.FIRE_HERO -> fireHeroSprites
            PlayableCharacter.WATER_HERO -> waterHeroSprites
            PlayableCharacter.EARTH_HERO -> earthHeroSprites
            PlayableCharacter.WIND_HERO -> windHeroSprites
            PlayableCharacter.SHADOW_MAGE -> shadowMageSprites
            PlayableCharacter.CYBER_KNIGHT -> cyberKnightSprites
            PlayableCharacter.ANCIENT_GUARDIAN -> ancientGuardianSprites
            PlayableCharacter.PHOENIX_KNIGHT -> phoenixKnightSprites
            PlayableCharacter.FROST_QUEEN -> frostQueenSprites
            PlayableCharacter.VOLT_STRIKER -> voltStrikerSprites
            PlayableCharacter.CHRONO_THIEF -> chronoThiefSprites
            PlayableCharacter.VOID_PALADIN -> voidPaladinSprites
            PlayableCharacter.SOLAR_MONK -> solarMonkSprites
            PlayableCharacter.BOMBER_GOBLIN -> bomberGoblinSprites
            PlayableCharacter.MECHA_RANGER -> mechaRangerSprites
            PlayableCharacter.CUSTOM -> {
                if (cachedCustomConfig != customConfig || cachedCustomSet == null) {
                    cachedCustomConfig = customConfig
                    cachedCustomSet = buildCustomCharacterSet(customConfig)
                }
                cachedCustomSet!!
            }
        }
    }

    val smallMarioIdle by lazy { marioSprites.smallIdle }
    val smallStarIdle by lazy { buildPair(smallIdleRows, starPaletteA) }
    val smallStarJump by lazy { buildPair(smallJumpRows, starPaletteB) }
    val bigStarIdle by lazy { buildPair(makeBigRows(0), starPaletteA) }
    val bigStarJump by lazy { buildPair(makeBigRows(jump = true), starPaletteB) }

    // --- High-Contrast Crisp Weapon Sprites (28x11 — Distinct SFG2-Style Silhouettes!) ---
    private val ak47Rows = listOf(
        "...................S..D.....",
        "......DDDDDDDDDDD.SMSSDD....",
        "WW...OMMMMMMMMMMMMMMMMDSSSSD",
        "WWWLOMMMMMSSMMMMMMMDDDS.....",
        "WWWWODDDDDDDDDDD............",
        "WWWW..ODDD..BBLB............",
        "WW....ODD...BBLB............",
        "......OD.....BBLB...........",
        ".............BBLB...........",
        "..............BB............",
        "............................"
    )
    private val ak47DragonRows = listOf(
        "...................S..D.....",
        "......DDDDDDDDDDD.SMSSDD....",
        "WW...OMMMMMMMMMMMMMMMMDSSSSD",
        "WWWLOMMMMMSSMMMMMMMDDDS.....",
        "WWWWODDDDDDDDDDD............",
        "WWWW..ODDD.BBBBBB...........",
        "WW....ODD..BBLBBB...........",
        "......OD....BBBB............",
        ".............BB.............",
        "............................",
        "............................"
    )
    private val m4Rows = listOf(
        "........SSSS.SS.............",
        ".......OMMMMOOMM............",
        "OOOO...DDDDDDDDDDDDMM.......",
        "OMMMOOMMMMMSSMMMMMMMMMMMMSSD",
        "OMMMOODDDDDDDDDDDMMMD.......",
        "OOOO...ODD..SSSS............",
        ".......ODD..SMSS............",
        ".......OD...SSSS............",
        "............SSSS............",
        "............................",
        "............................"
    )
    private val m16Rows = listOf(
        ".........SSSSSSSS...........",
        "........O........O..........",
        "WWOO...OMMMMMMMMMMMM..D.....",
        "WWMMOOMMMMMMSSMMMMMMMMMDSSSD",
        "WWOO..ODDDDDDDDDDDDD........",
        "WW.....ODD...SSSS...........",
        ".......ODD...SMSS...........",
        ".......OD....SSSS...........",
        "............................",
        "............................",
        "............................"
    )
    private val mp5Rows = listOf(
        ".........O..SS..............",
        ".......OOMMMMMMMOO..........",
        "OOOOOOOMMMMMSSMMMMMMMMDD....",
        "OMMM..ODDDDDDDDDDDMMMDDSS...",
        "O......ODD...MM..DD.........",
        ".......OD...MMM.............",
        "............MMM.............",
        ".............MM.............",
        ".............MM.............",
        "............................",
        "............................"
    )
    private val uziRows = listOf(
        ".......O.......O............",
        ".....OOMMMMMMMMMMM..........",
        "....OMMMMMMMSSMMMMMMMDDD....",
        "....ODDDDDDDDDDDDDDD........",
        "........ODD..MM.............",
        "........ODD..MM.............",
        "........ODD..MM.............",
        "........OD...MM.............",
        ".............MM.............",
        "............................",
        "............................"
    )
    private val sniperRows = listOf(
        ".........OSSSSSSSO..........",
        "........OSCCCCCCCMSO........",
        ".........OSSSSSSSO..........",
        "WW.....OMMMMMSSMMMMMMMMMMMMM",
        "WWWWOOMMMMMMDDDDDDDDDD....SD",
        "WWWW..ODDDDDDDD.............",
        "......ODD...M..M............",
        "......OD....M..M............",
        "...........MM..MM...........",
        "............................",
        "............................"
    )
    private val railgunRows = listOf(
        "........CCCCCCCCCC..........",
        "......OOMMMMMMMMMMOOOOOO....",
        "OOOOOOMMCCCCCCCCCCMMMMMMMMMS",
        "OMMMOOMMMMMMMMMMMMCCCCCCCCCS",
        "OOOOOOMMCCCCCCCCCCMMMMMMMMMS",
        "......OODDD..DD.............",
        ".......ODD...DD.............",
        ".......OD...................",
        "............................",
        "............................",
        "............................"
    )
    private val shotgunRows = listOf(
        "............................",
        "......OMMMMMMMMMMMMMMMMMMSSD",
        "WW...OMMMMMSSMMMMMDDDDDDSS..",
        "WWWWOODDDDDDDDDDDLLLLLL.....",
        "WWWW...ODD..DDDDDD..........",
        "WW.....ODD..................",
        ".......OD...................",
        "............................",
        "............................",
        "............................",
        "............................"
    )
    private val heavyPistolRows = listOf(
        "............................",
        "......OSSSSSSSSSSSSSSSD.....",
        "......OMMMMMMMMMMMMMMMMSS...",
        "......ODDDDDDDDDDDD.........",
        "......ODD..O................",
        "......ODD...................",
        "......ODD...................",
        "......OD....................",
        "............................",
        "............................",
        "............................"
    )
    private val rpgRows = listOf(
        "......................RRRRR.",
        "DDDD..OGGGGGGGGGGGGGGRRRRRRW",
        "DDDDDGGGGGGSSGGGGGGGGRRRRRRW",
        "DDDD..OGGGGGGGGGGGGGGRRRRRR.",
        ".......ODD..WW..WW..........",
        ".......ODD..WW..WW..........",
        ".......OD...................",
        "............................",
        "............................",
        "............................",
        "............................"
    )
    private val grenadeLauncherRows = listOf(
        "............................",
        "......O...GGGGG.............",
        "WW...OMMGGRRRRRGGMMMMMMSSD..",
        "WWWWOOMMGGRRRRRGGMMMMMMSSD..",
        "WWWW..O...GGGGG.............",
        "......ODD...DD..............",
        "......OD....................",
        "............................",
        "............................",
        "............................",
        "............................"
    )
    private val minigunRows = listOf(
        "......OOMM...SSSSSSSSSSSSSD.",
        "....OOMMMM..ODDDDDDDDDDDDDS.",
        "...OMMMMMM..OSSSSSSSSSSSSSD.",
        "....OODDDD..ODDDDDDDDDDDDDS.",
        "......OD...GGOSSSSSSSSSSSSSD",
        "...........GGG..............",
        "...........GGG..............",
        "...........GGG..............",
        "............................",
        "............................",
        "............................"
    )
    private val laserRows = listOf(
        "........CCCCCCCCCC..........",
        ".....OOMMMMMMMMMMMCCCCCCCC..",
        "...OOMMCCCCWWCCCCCMMMMMMMMM.",
        "...OOMMMMMMMMMMMMMCCCCCCCCS.",
        ".....OODDD...CCCC...........",
        "......ODD...................",
        "......OD....................",
        "............................",
        "............................",
        "............................",
        "............................"
    )
    private val flamethrowerRows = listOf(
        ".......RRRRRR...............",
        ".....ORRRRRRRRO..MMMMMMMMOO.",
        "...OOMMMMMMMMMMMMDSSSSSSOOO.",
        "...OODDDDDYYYYDD.MMMMMMMMOO.",
        "......ODD.YYYY..............",
        "......OD....................",
        "............................",
        "............................",
        "............................",
        "............................",
        "............................"
    )
    private val bowRows = listOf(
        "............WW..............",
        "...........WW.S.............",
        "..........WW..S.............",
        ".........WW...S.............",
        "........WW....SGGGGGGGGGGS..",
        ".......WW.....SGGGGGGGGGGSSS",
        "........WW....S.............",
        ".........WW...S.............",
        "..........WW..S.............",
        "...........WW.S.............",
        "............WW.............."
    )
    private val warHammerRows = listOf(
        "...............OOOOOOO......",
        "..............OMMMMMMMO.....",
        "..............OMSSSSSMO.....",
        "..OOOOOOOOOOOOOMMMMMMMO.....",
        "..OWWWWWWWWWWWMGGGGGGMO.....",
        "..OOOOOOOOOOOOOMMMMMMMO.....",
        "..............OMSSSSSMO.....",
        "..............OMMMMMMMO.....",
        "...............OOOOOOO......",
        "............................",
        "............................"
    )
    private val elementStaffRows = listOf(
        "....................CCC.....",
        "...................CWWWC....",
        "..................CWSSSCW...",
        "..OOOOOOOOOOOOOOOOCWWWWWC...",
        "..OLLLLLLLLLLLLLLOCWWWC.....",
        "..OOOOOOOOOOOOOOO..CCC......",
        "....................Y.......",
        "............................",
        "............................",
        "............................",
        "............................"
    )
    private val dualKatanaRows = listOf(
        "......................WWSSS.",
        "....................WWSSSS..",
        "..................WWSSSS....",
        "....OO..WW..WWWWWWSSSS......",
        "..OOMMGGOOSSSSSSSSSS........",
        "....OO..CC..CCCCCC..........",
        "....................CCSSSS..",
        "......................CCSSS.",
        "............................",
        "............................",
        "............................"
    )
    private val teslaCoilRows = listOf(
        "....................CCC.....",
        "......O..OO..OO..OOCWWWC....",
        "...OOMM..CC..CC..CCCSSSC....",
        "...OOMMMMSSMMSSMMSSCWWWC....",
        ".....OODDCC..CC..CC.CCC.....",
        "......ODD...................",
        "......OD....................",
        "............................",
        "............................",
        "............................",
        "............................"
    )
    private val swordFlatRows = listOf(
        "............................",
        "............................",
        "........YY.............SSS..",
        "........YY.SSSSSSSSSSSSWWSS.",
        "..WWWWGGYYSSWWWWWWWWWWWWWSS.",
        "..WWWWGGYY.SSSSSSSSSSSSWWSS.",
        "........YY.............SSS..",
        "............................",
        "............................",
        "............................",
        "............................"
    )

    val ak47Sprite by lazy {
        buildPair(
            ak47Rows,
            mapOf('.' to 0, 'O' to 0xFF1A2233.toInt(), 'W' to 0xFFB45309.toInt(), 'L' to 0xFFF59E0B.toInt(), 'M' to 0xFF64748B.toInt(), 'D' to 0xFF334155.toInt(), 'S' to 0xFFCBD5E1.toInt(), 'B' to 0xFF92400E.toInt())
        )
    }
    val ak47GoldSprite by lazy {
        buildPair(
            ak47Rows,
            mapOf('.' to 0, 'O' to 0xFF451A03.toInt(), 'W' to 0xFFD97706.toInt(), 'L' to 0xFFFEF08A.toInt(), 'M' to 0xFFFBBF24.toInt(), 'D' to 0xFFB45309.toInt(), 'S' to 0xFFFFFFFF.toInt(), 'B' to 0xFFF59E0B.toInt())
        )
    }
    val ak47PlasmaSprite by lazy {
        buildPair(
            ak47Rows,
            mapOf('.' to 0, 'O' to 0xFF082F49.toInt(), 'W' to 0xFF0284C7.toInt(), 'L' to 0xFF7DD3FC.toInt(), 'M' to 0xFF22D3EE.toInt(), 'D' to 0xFF0E7490.toInt(), 'S' to 0xFFE0F2FE.toInt(), 'B' to 0xFF06B6D4.toInt())
        )
    }
    val ak47DragonSprite by lazy {
        buildPair(
            ak47DragonRows,
            mapOf('.' to 0, 'O' to 0xFF450A0A.toInt(), 'W' to 0xFFDC2626.toInt(), 'L' to 0xFFFACC15.toInt(), 'M' to 0xFFEF4444.toInt(), 'D' to 0xFF7F1D1D.toInt(), 'S' to 0xFFFDE68A.toInt(), 'B' to 0xFFEA580C.toInt())
        )
    }
    val ak47MythicSprite by lazy {
        buildPair(
            ak47DragonRows,
            mapOf('.' to 0, 'O' to 0xFF3B1A00.toInt(), 'W' to 0xFFF59E0B.toInt(), 'L' to 0xFFFFFFFF.toInt(), 'M' to 0xFF38BDF8.toInt(), 'D' to 0xFFB45309.toInt(), 'S' to 0xFFFFFFFF.toInt(), 'B' to 0xFFFACC15.toInt())
        )
    }

    fun ak47ForLevel(level: Int): SpritePair = when (level) {
        2 -> ak47GoldSprite
        3 -> ak47PlasmaSprite
        4 -> ak47DragonSprite
        5 -> ak47MythicSprite
        else -> ak47Sprite
    }

    val mp4Sprite by lazy {
        buildPair(
            mp5Rows,
            mapOf('.' to 0, 'O' to 0xFF1E293B.toInt(), 'D' to 0xFF475569.toInt(), 'M' to 0xFF64748B.toInt(), 'S' to 0xFF38BDF8.toInt())
        )
    }
    val rpgSprite by lazy {
        buildPair(
            rpgRows,
            mapOf('.' to 0, 'O' to 0xFF14532D.toInt(), 'G' to 0xFF22C55E.toInt(), 'D' to 0xFF64748B.toInt(), 'W' to 0xFF92400E.toInt(), 'S' to 0xFFBBF7D0.toInt(), 'R' to 0xFFEF4444.toInt())
        )
    }
    val caliberSprite by lazy {
        buildPair(
            sniperRows,
            mapOf('.' to 0, 'O' to 0xFF0F172A.toInt(), 'W' to 0xFF475569.toInt(), 'D' to 0xFF334155.toInt(), 'M' to 0xFF94A3B8.toInt(), 'S' to 0xFFE2E8F0.toInt(), 'C' to 0xFF38BDF8.toInt())
        )
    }
    val shotgunSprite by lazy {
        buildPair(
            shotgunRows,
            mapOf('.' to 0, 'O' to 0xFF1A2233.toInt(), 'W' to 0xFFB45309.toInt(), 'D' to 0xFF475569.toInt(), 'M' to 0xFF94A3B8.toInt(), 'S' to 0xFFE2E8F0.toInt(), 'L' to 0xFFF59E0B.toInt())
        )
    }
    val laserSprite by lazy {
        buildPair(
            laserRows,
            mapOf('.' to 0, 'O' to 0xFF0F172A.toInt(), 'D' to 0xFF334155.toInt(), 'M' to 0xFF64748B.toInt(), 'W' to 0xFFFFFFFF.toInt(), 'C' to 0xFF22D3EE.toInt(), 'S' to 0xFFE0F2FE.toInt())
        )
    }
    val minigunSprite by lazy {
        buildPair(
            minigunRows,
            mapOf('.' to 0, 'O' to 0xFF1E293B.toInt(), 'D' to 0xFF475569.toInt(), 'M' to 0xFF64748B.toInt(), 'S' to 0xFFCBD5E1.toInt(), 'G' to 0xFFFACC15.toInt())
        )
    }
    val flamethrowerSprite by lazy {
        buildPair(
            flamethrowerRows,
            mapOf('.' to 0, 'O' to 0xFF431407.toInt(), 'R' to 0xFFEF4444.toInt(), 'Y' to 0xFFFACC15.toInt(), 'D' to 0xFF475569.toInt(), 'M' to 0xFF94A3B8.toInt(), 'S' to 0xFFE2E8F0.toInt())
        )
    }
    val m4Sprite by lazy {
        buildPair(
            m4Rows,
            mapOf('.' to 0, 'O' to 0xFF1E293B.toInt(), 'D' to 0xFF334155.toInt(), 'M' to 0xFF64748B.toInt(), 'S' to 0xFF93C5FD.toInt())
        )
    }
    val m16Sprite by lazy {
        buildPair(
            m16Rows,
            mapOf('.' to 0, 'O' to 0xFF1E1B4B.toInt(), 'W' to 0xFF475569.toInt(), 'D' to 0xFF334155.toInt(), 'M' to 0xFF818CF8.toInt(), 'S' to 0xFFE0E7FF.toInt())
        )
    }
    val mp5Sprite by lazy {
        buildPair(
            mp5Rows,
            mapOf('.' to 0, 'O' to 0xFF134E4A.toInt(), 'D' to 0xFF334155.toInt(), 'M' to 0xFF64748B.toInt(), 'S' to 0xFF2DD4BF.toInt())
        )
    }
    val uziSprite by lazy {
        buildPair(
            uziRows,
            mapOf('.' to 0, 'O' to 0xFF064E3B.toInt(), 'D' to 0xFF334155.toInt(), 'M' to 0xFF64748B.toInt(), 'S' to 0xFF34D399.toInt())
        )
    }
    val heavyPistolSprite by lazy {
        buildPair(
            heavyPistolRows,
            mapOf('.' to 0, 'O' to 0xFF1E293B.toInt(), 'D' to 0xFF475569.toInt(), 'M' to 0xFF94A3B8.toInt(), 'S' to 0xFFF1F5F9.toInt())
        )
    }
    val grenadeLauncherSprite by lazy {
        buildPair(
            grenadeLauncherRows,
            mapOf('.' to 0, 'O' to 0xFF1A2E05.toInt(), 'W' to 0xFF92400E.toInt(), 'G' to 0xFF65A30D.toInt(), 'D' to 0xFF475569.toInt(), 'M' to 0xFF94A3B8.toInt(), 'R' to 0xFFFACC15.toInt(), 'S' to 0xFFE2E8F0.toInt())
        )
    }
    val bowSprite by lazy {
        buildPair(
            bowRows,
            mapOf('.' to 0, 'W' to 0xFFB45309.toInt(), 'S' to 0xFFF1F5F9.toInt(), 'G' to 0xFFFACC15.toInt())
        )
    }
    val warHammerWeaponSprite by lazy {
        buildPair(
            warHammerRows,
            mapOf('.' to 0, 'O' to 0xFF451A03.toInt(), 'W' to 0xFF92400E.toInt(), 'M' to 0xFF94A3B8.toInt(), 'S' to 0xFFF1F5F9.toInt(), 'G' to 0xFFF59E0B.toInt())
        )
    }
    val elementStaffSprite by lazy {
        buildPair(
            elementStaffRows,
            mapOf('.' to 0, 'O' to 0xFF3B0764.toInt(), 'L' to 0xFF9333EA.toInt(), 'C' to 0xFFC084FC.toInt(), 'W' to 0xFFF3E8FF.toInt(), 'S' to 0xFFFFFFFF.toInt(), 'Y' to 0xFFFACC15.toInt())
        )
    }
    val plasmaShotgunSprite by lazy {
        buildPair(
            shotgunRows,
            mapOf('.' to 0, 'O' to 0xFF082F49.toInt(), 'W' to 0xFF0369A1.toInt(), 'D' to 0xFF334155.toInt(), 'M' to 0xFF38BDF8.toInt(), 'S' to 0xFFE0F2FE.toInt(), 'L' to 0xFF22D3EE.toInt())
        )
    }
    val frostCannonSprite by lazy {
        buildPair(
            rpgRows,
            mapOf('.' to 0, 'O' to 0xFF082F49.toInt(), 'G' to 0xFF0EA5E9.toInt(), 'D' to 0xFF334155.toInt(), 'W' to 0xFF38BDF8.toInt(), 'S' to 0xFFE0F2FE.toInt(), 'R' to 0xFF7DD3FC.toInt())
        )
    }
    val teslaCoilSprite by lazy {
        buildPair(
            teslaCoilRows,
            mapOf('.' to 0, 'O' to 0xFF1E1B4B.toInt(), 'D' to 0xFF475569.toInt(), 'M' to 0xFF94A3B8.toInt(), 'S' to 0xFFFFFFFF.toInt(), 'C' to 0xFFFACC15.toInt(), 'W' to 0xFFFEF08A.toInt())
        )
    }
    val dualKatanaSprite by lazy {
        buildPair(
            dualKatanaRows,
            mapOf('.' to 0, 'O' to 0xFF1E1B4B.toInt(), 'M' to 0xFF64748B.toInt(), 'G' to 0xFFFACC15.toInt(), 'W' to 0xFFCBD5E1.toInt(), 'S' to 0xFFFFFFFF.toInt(), 'C' to 0xFFEC4899.toInt())
        )
    }
    val clusterMortarSprite by lazy {
        buildPair(
            grenadeLauncherRows,
            mapOf('.' to 0, 'O' to 0xFF431407.toInt(), 'W' to 0xFF7C2D12.toInt(), 'G' to 0xFFEA580C.toInt(), 'D' to 0xFF475569.toInt(), 'M' to 0xFF94A3B8.toInt(), 'R' to 0xFFFB923C.toInt(), 'S' to 0xFFFED7AA.toInt())
        )
    }
    val railgunSprite by lazy {
        buildPair(
            railgunRows,
            mapOf('.' to 0, 'O' to 0xFF082F49.toInt(), 'D' to 0xFF334155.toInt(), 'M' to 0xFF94A3B8.toInt(), 'C' to 0xFF22D3EE.toInt(), 'S' to 0xFFFFFFFF.toInt())
        )
    }
    val swordFlatSprite by lazy {
        buildPair(
            swordFlatRows,
            mapOf('.' to 0, 'W' to 0xFF92400E.toInt(), 'G' to 0xFFD97706.toInt(), 'Y' to 0xFFFACC15.toInt(), 'S' to 0xFF38BDF8.toInt())
        )
    }

    fun weaponFor(type: WeaponType, level: Int): SpritePair = when (type) {
        WeaponType.AK47 -> ak47ForLevel(level)
        WeaponType.M4 -> m4Sprite
        WeaponType.M16 -> m16Sprite
        WeaponType.MP4 -> mp4Sprite
        WeaponType.MP5 -> mp5Sprite
        WeaponType.UZI -> uziSprite
        WeaponType.SHOTGUN -> shotgunSprite
        WeaponType.CALIBER -> caliberSprite
        WeaponType.HEAVY_PISTOL -> heavyPistolSprite
        WeaponType.MINIGUN -> minigunSprite
        WeaponType.GRENADE_LAUNCHER -> grenadeLauncherSprite
        WeaponType.RPG -> rpgSprite
        WeaponType.LASER -> laserSprite
        WeaponType.FLAMETHROWER -> flamethrowerSprite
        WeaponType.BOW -> bowSprite
        WeaponType.SWORD_BLADE -> swordFlatSprite
        WeaponType.WAR_HAMMER -> warHammerWeaponSprite
        WeaponType.ELEMENT_STAFF -> elementStaffSprite
        WeaponType.PLASMA_SHOTGUN -> plasmaShotgunSprite
        WeaponType.FROST_CANNON -> frostCannonSprite
        WeaponType.TESLA_COIL -> teslaCoilSprite
        WeaponType.DUAL_KATANA -> dualKatanaSprite
        WeaponType.CLUSTER_MORTAR -> clusterMortarSprite
        WeaponType.RAILGUN -> railgunSprite
    }

    // --- Special 3-Mushroom Hero Sword (16x16) ---
    private val swordRows = listOf(
        ".............CCC",
        "............CWCC",
        "...........CWCC.",
        "..........CWCC..",
        ".........CWCC...",
        "........CWCC....",
        ".......CWCC.....",
        "..YY..CWCC......",
        "...YYCWCC.......",
        "....YYYY........",
        "...GYYYY........",
        "..GG..YY........",
        ".GG....Y........",
        "KK..............",
        "................",
        "................"
    )
    val swordSprite by lazy {
        buildPair(
            swordRows,
            mapOf('.' to 0, 'C' to 0xFF38BDF8.toInt(), 'W' to 0xFFECFEFF.toInt(), 'Y' to 0xFFFACC15.toInt(), 'G' to 0xFFD97706.toInt(), 'K' to 0xFF78350F.toInt())
        )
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

    // --- 4 Unique Story Boss Sprites ---
    // 1. Giant Mushroom Boss (24x24)
    private val mushroomBossRows = listOf(
        ".......RRRRRRRRRR.......",
        ".....RRRRWWWWWWRRRR.....",
        "...RRRRWWWWWWWWWWWRRR...",
        "..RRRWWWRRRRRRRRWWWRRR..",
        ".RRWWWRRRRRRRRRRRRWWWRR.",
        ".RRRRRRRRWWRRRRWWRRRRRR.",
        "RRRRRRRRWWWRRRRWWWRRRRRR",
        "RRRRRRRRRRRRRRRRRRRRRRRR",
        "RRRRWWWRRRRRRRRRRWWWRRRR",
        ".RRWWWWWRRRRRRRRWWWWWRR.",
        "..RRRRRRRRRRRRRRRRRRRR..",
        "...KKKKKKKKKKKKKKKKKK...",
        "....SSSSSSKKKKSSSSSS....",
        "...SSSSKKKSSSSKKKSSSS...",
        "...SSSSKYYSSSSYYKSSSS...",
        "...SSSSSSSSSSSSSSSSSS...",
        "...SSSSSKKKKKKKKSSSSS...",
        "...SSSSKWWWWWWWWKSSSS...",
        "....SSSSKKKKKKKKSSSS....",
        ".....SSSSSSSSSSSSSS.....",
        "....KKKKKK....KKKKKK....",
        "...KKKKKKK....KKKKKKK...",
        "...BBBBBBB....BBBBBBB...",
        "........................"
    )
    val mushroomBossSprite by lazy {
        buildPair(
            mushroomBossRows,
            mapOf('.' to 0, 'R' to 0xFFDC2626.toInt(), 'W' to 0xFFFCFCFC.toInt(), 'S' to 0xFFFDBA74.toInt(), 'K' to 0xFF0F172A.toInt(), 'Y' to 0xFFFACC15.toInt(), 'B' to 0xFF78350F.toInt())
        )
    }

    // 2. Giant Charging Turtle Boss (24x24)
    private val turtleBossRows = listOf(
        ".......WW......WW.......",
        "......WWWW....WWWW......",
        "....GGGGGGGGGGGGGGGG....",
        "...GGGGGGGGGGGGGGGGGG...",
        "..GGWWWWGGGGGGGGWWWWGG..",
        ".GGGWWWWGGGGGGGGWWWWGGG.",
        ".GGGGGGGGGGYYYYGGGGGGGG.",
        "GGGGGGGGGGYYKKYYGGGGGGGG",
        "GGGGGGGGGGYYYYYYGGGGGGGG",
        ".GGGGGGGGGGWWWWGGGGGGGG.",
        ".WWWWGGGGGGGGGGGGGGGGWW.",
        "..WWWWGGGGGGGGGGGGGGWW..",
        "...GGGGGGGGGGGGGGGGGG...",
        "....YYYYGGGGGGGGYYYY....",
        "....YYYYGGGGGGGGYYYY....",
        ".....YYYYYYYYYYYYYY.....",
        ".....YYYY..YYYY..YY.....",
        "....GGGG....GGGG........",
        "....GGGG....GGGG........",
        "...KKKKK....KKKKK.......",
        "........................",
        "........................",
        "........................",
        "........................"
    )
    val turtleBossSprite by lazy {
        buildPair(
            turtleBossRows,
            mapOf('.' to 0, 'G' to 0xFF15803D.toInt(), 'Y' to 0xFFFACC15.toInt(), 'W' to 0xFFFCFCFC.toInt(), 'K' to 0xFF0F172A.toInt())
        )
    }

    // 3. Flying Spear-Throwing Turtle Boss (24x24)
    private val flyingTurtleBossRows = listOf(
        ".WW.................WW..",
        ".WWWW.............WWWW..",
        "..WWWWW..RRRRR..WWWWW...",
        "...WWWWWWRRRRRWWWWWW....",
        "....WWWWGGGGGGGWWWW.....",
        ".....GGGGYYYYYGGGG......",
        "....GGGGYYKKKYYGGGG.....",
        "...RRRRGGGGGGGGGRRRR....",
        "..RRRRRGGGGGGGGGRRRRR...",
        "..RRRRWWGGGGGGGWWRRRR...",
        "...RRRRRRRRRRRRRRRRR....",
        "....RRRRRRRRRRRRRRR.....",
        ".....YYYYYYYYYYYYY......",
        "......YYYYYYYYYYY.......",
        "....MMMMMYYYYMMMMMMM....",
        "...MMMMMMMMMMMMMMMMMM...",
        ".....YYYY....YYYY.......",
        "....RRRR......RRRR......",
        "...KKKK........KKKK.....",
        "........................",
        "........................",
        "........................",
        "........................",
        "........................"
    )
    val flyingTurtleBossSprite by lazy {
        buildPair(
            flyingTurtleBossRows,
            mapOf('.' to 0, 'R' to 0xFFDC2626.toInt(), 'G' to 0xFF10B981.toInt(), 'W' to 0xFFFCFCFC.toInt(), 'Y' to 0xFFFACC15.toInt(), 'K' to 0xFF0F172A.toInt(), 'M' to 0xFF38BDF8.toInt())
        )
    }

    // 4. Final Fire Dragon Boss (28x28)
    private val dragonBossRows = listOf(
        "..YY....................YY..",
        ".YYYY....WW......WW....YYYY.",
        "..RRRR..WWWW....WWWW..RRRR..",
        "...RRRRRRRR......RRRRRRRR...",
        "....RRRRRRRRRRRRRRRRRRRR....",
        ".....RRRRRRYYYYYYRRRRRR.....",
        "....RRRRRRYYKKKKYYRRRRRR....",
        "...RRRRRRRYYWWWWYYRRRRRRR...",
        "..RRRRRRRRRRRRRRRRRRRRRRRR..",
        ".RRRRRRRRRKKKKKKKKRRRRRRRRR.",
        ".RRRRRRRRRWWKKKKWWRRRRRRRRR.",
        "..RRRRRRRRRRRRRRRRRRRRRRRR..",
        "...RRRRRRYYYYYYYYYYRRRRRR...",
        "....RRRRYYYYYYYYYYYYRRRR....",
        ".....RRRYYYYYYYYYYYYRRR.....",
        "....RRRRYYYYYYYYYYYYRRRR....",
        "...RRRRRYYYYYYYYYYYYRRRRR...",
        "..RRRR...YYYYYYYYYY...RRRR..",
        ".RRR.....YYYYYYYYYY.....RRR.",
        ".........RRRR..RRRR.........",
        "........RRRR....RRRR........",
        ".......RRRRR....RRRRR.......",
        "......WWWWWW....WWWWWW......",
        "............................"
    )
    val dragonBossSprite by lazy {
        buildPair(
            dragonBossRows,
            mapOf('.' to 0, 'R' to 0xFFB91C1C.toInt(), 'Y' to 0xFFF59E0B.toInt(), 'W' to 0xFFFEF08A.toInt(), 'K' to 0xFF0F172A.toInt())
        )
    }
    val dragonRageBossSprite by lazy {
        buildPair(
            dragonBossRows,
            mapOf('.' to 0, 'R' to 0xFFEF4444.toInt(), 'Y' to 0xFFFDE047.toInt(), 'W' to 0xFFFFFFFF.toInt(), 'K' to 0xFF7F1D1D.toInt())
        )
    }

    // Boss Projectiles: Rock (10x10) & Spear (14x6)
    val bossRockSprite by lazy {
        buildBitmap(
            listOf(
                "...KKKK...",
                ".KKGGGGKK.",
                "KGGLLLLGGK",
                "KGLGGGGGGK",
                "KGGGGDDGGK",
                "KGGGDDDDGK",
                ".KKDDDDKK.",
                "...KKKK..."
            ),
            mapOf('.' to 0, 'K' to 0xFF0F172A.toInt(), 'G' to 0xFF64748B.toInt(), 'L' to 0xFF94A3B8.toInt(), 'D' to 0xFF334155.toInt())
        )
    }
    val bossSpearSprite by lazy {
        buildPair(
            listOf(
                "..........CC..",
                "KKKKKKKKKKCCCC",
                "YYYYYYYYYYCCCC",
                "..........CC.."
            ),
            mapOf('.' to 0, 'K' to 0xFF78350F.toInt(), 'Y' to 0xFFFACC15.toInt(), 'C' to 0xFFE2E8F0.toInt())
        )
    }

    // --- Bomb-omb (16x16) & Lit Blinking Variant ---
    private val bombOmbRows = listOf(
        "......YYYY......",
        ".......YY.......",
        "....KKKKKKKK....",
        "...KKKKKKKKKK...",
        "..KKKKWWKKWWKK..",
        "..KKKKWWKKWWKK..",
        ".KKKKKKKKKKKKKK.",
        ".KKKKKKKKKKKKKK.",
        ".KKKKKKKKKKKKKK.",
        "..KKKKKKKKKKKK..",
        "...KKKKKKKKKK...",
        "....KKKKKKKK....",
        "...YYY....YYY...",
        "..YYYY....YYYY..",
        "................",
        "................"
    )
    val bombOmbSprite by lazy {
        buildPair(
            bombOmbRows,
            mapOf('.' to 0, 'K' to 0xFF1E293B.toInt(), 'W' to 0xFFFCFCFC.toInt(), 'Y' to 0xFFFACC15.toInt())
        )
    }
    val bombOmbLitSprite by lazy {
        buildPair(
            bombOmbRows,
            mapOf('.' to 0, 'K' to 0xFFEF4444.toInt(), 'W' to 0xFFFEF08A.toInt(), 'Y' to 0xFFFFFFFF.toInt())
        )
    }

    // --- Hammer Bro (16x24) & Thrown Hammer (8x8) ---
    private val hammerBroRows = listOf(
        ".....GGGGGG.....",
        "....GGGGGGGG....",
        "...GGWWWWWWGG...",
        "...GGWWKKWWGG...",
        "....SSSSSSSS....",
        "....GGGGGGGG....",
        "..WWWWGGGGWWWW..",
        "..GGGGGGGGGGGG..",
        "..GGGGGGGGGGGG..",
        "...WWWWWWWWWW...",
        "....GGGGGGGG....",
        "....GGGGGGGG....",
        "....YYY..YYY....",
        "...GGGG..GGGG...",
        "..KKKK....KKKK..",
        "................",
        "................",
        "................",
        "................",
        "................",
        "................",
        "................",
        "................",
        "................"
    )
    val hammerBroSprite by lazy {
        buildPair(
            hammerBroRows,
            mapOf('.' to 0, 'G' to 0xFF15803D.toInt(), 'W' to 0xFFFCFCFC.toInt(), 'K' to 0xFF0F172A.toInt(), 'S' to 0xFFFDBA74.toInt(), 'Y' to 0xFFFACC15.toInt())
        )
    }
    val hammerProjectileSprite by lazy {
        buildBitmap(
            listOf(
                "..KKKKKK",
                ".KCCCCCC",
                ".KCCCCCC",
                "..KKKKKK",
                "....BB..",
                "....BB..",
                "....BB..",
                "....BB.."
            ),
            mapOf('.' to 0, 'K' to 0xFF0F172A.toInt(), 'C' to 0xFFCBD5E1.toInt(), 'B' to 0xFF92400E.toInt())
        )
    }

    // --- 4 Mid-Stage Mini-Boss Sprites ---
    val goombaKnightSprite by lazy {
        buildPair(
            mushroomBossRows,
            mapOf('.' to 0, 'R' to 0xFF64748B.toInt(), 'W' to 0xFFE2E8F0.toInt(), 'S' to 0xFFC84C0C.toInt(), 'K' to 0xFF0F172A.toInt(), 'Y' to 0xFFFACC15.toInt(), 'B' to 0xFF334155.toInt())
        )
    }
    val megaBeetleSprite by lazy {
        buildPair(
            turtleBossRows,
            mapOf('.' to 0, 'G' to 0xFF1D4ED8.toInt(), 'Y' to 0xFF38BDF8.toInt(), 'W' to 0xFFFCFCFC.toInt(), 'K' to 0xFF0F172A.toInt())
        )
    }
    val skyCaptainSprite by lazy {
        buildPair(
            flyingTurtleBossRows,
            mapOf('.' to 0, 'R' to 0xFF7E22CE.toInt(), 'G' to 0xFFFACC15.toInt(), 'W' to 0xFFFCFCFC.toInt(), 'Y' to 0xFF38BDF8.toInt(), 'K' to 0xFF0F172A.toInt(), 'M' to 0xFFA855F7.toInt())
        )
    }
    val magikoopaSprite by lazy {
        buildPair(
            turtleBossRows,
            mapOf('.' to 0, 'G' to 0xFF2563EB.toInt(), 'Y' to 0xFF38BDF8.toInt(), 'W' to 0xFFFEF08A.toInt(), 'K' to 0xFF0F172A.toInt())
        )
    }

    // --- TNT Crate (16x16), Spring Pad (16x12), Energy Shield Orb (16x16) ---
    val tntCrateSprite by lazy {
        buildBitmap(
            listOf(
                "KKKKKKKKKKKKKKKK",
                "KRRRRRRRRRRRRRRK",
                "KRWWWWWWWWWWWWK.",
                "KRWRRRRRRRRRRRRK",
                "KRWRWWWWWWWWWRRK",
                "KRWRWRRRRRRRWRRK",
                "KRWRWRWTNTWRWRRK",
                "KRWRWRWTNTWRWRRK",
                "KRWRWRWTNTWRWRRK",
                "KRWRWRRRRRRRWRRK",
                "KRWRWWWWWWWWWRRK",
                "KRWRRRRRRRRRRRRK",
                "KRWWWWWWWWWWWWK.",
                "KRRRRRRRRRRRRRRK",
                "KKKKKKKKKKKKKKKK",
                "................"
            ),
            mapOf('.' to 0, 'K' to 0xFF0F172A.toInt(), 'R' to 0xFFDC2626.toInt(), 'W' to 0xFFFACC15.toInt(), 'T' to 0xFFFFFFFF.toInt(), 'N' to 0xFFFFFFFF.toInt())
        )
    }
    val springPadSprite by lazy {
        buildBitmap(
            listOf(
                "RRRRRRRRRRRRRRRR",
                "YYYYYYYYYYYYYYYY",
                "KKKKKKKKKKKKKKKK",
                "..DDDDDDDDDDDD..",
                "....GGGGGGGG....",
                "..DDDDDDDDDDDD..",
                "....GGGGGGGG....",
                "..DDDDDDDDDDDD..",
                "KKKKKKKKKKKKKKKK",
                "DDDDDDDDDDDDDDDD",
                "................",
                "................"
            ),
            mapOf('.' to 0, 'R' to 0xFFEF4444.toInt(), 'Y' to 0xFFFACC15.toInt(), 'K' to 0xFF0F172A.toInt(), 'D' to 0xFF475569.toInt(), 'G' to 0xFF94A3B8.toInt())
        )
    }
    val shieldOrbSprite by lazy {
        buildBitmap(
            listOf(
                ".....CCCCCC.....",
                "...CCWWWWWWCC...",
                "..CWWCCCCCCWWC..",
                ".CWCCWWWWWWCCWC.",
                ".CWCCWCCCCWCCWC.",
                "CWCCWCWWWWCWCCWC",
                "CWCCWCWWWWCWCCWC",
                "CWCCWCCCCCCWCCWC",
                ".CWCCWWWWWWCCWC.",
                ".CWCCCCCCCCCCWC.",
                "..CWWCCCCCCWWC..",
                "...CCWWWWWWCC...",
                ".....CCCCCC.....",
                "................",
                "................",
                "................"
            ),
            mapOf('.' to 0, 'C' to 0xFF0EA5E9.toInt(), 'W' to 0xFFBAE6FD.toInt())
        )
    }

    // --- New World Tiles (Forest, Underwater, Ice, Fire, Desert, Sky, Dark Castle, Checkpoint) ---
    val groundForest by lazy { buildBitmap(groundRows(), mapOf('L' to 0xFF4ADE80.toInt(), 'M' to 0xFF15803D.toInt(), 'K' to 0xFF052E16.toInt())) }
    val groundDesert by lazy { buildBitmap(groundRows(), mapOf('L' to 0xFFFDE68A.toInt(), 'M' to 0xFFD97706.toInt(), 'K' to 0xFF451A03.toInt())) }
    val groundFire by lazy { buildBitmap(groundRows(), mapOf('L' to 0xFFFB923C.toInt(), 'M' to 0xFF7F1D1D.toInt(), 'K' to 0xFF1F0A0A.toInt())) }
    val iceBlockTile by lazy { buildBitmap(hardBlockRows, mapOf('L' to 0xFFE0F2FE.toInt(), 'M' to 0xFF38BDF8.toInt(), 'K' to 0xFF0284C7.toInt())) }
    val sandBlockTile by lazy { buildBitmap(brickRows, mapOf('L' to 0xFFFEF3C7.toInt(), 'M' to 0xFFF59E0B.toInt(), 'K' to 0xFF78350F.toInt())) }
    val quicksandTile by lazy { buildBitmap(lavaTopTileRows(), mapOf('.' to 0, 'R' to 0xFFB45309.toInt(), 'Y' to 0xFFFDE047.toInt())) }
    private fun lavaTopTileRows() = listOf(
        "....RRRR....RRRR", "..RRRRRRRRRRRRRR", ".RRRYYYYRRRRYYYY", "RRRRRRRRRRRRRRRR",
        "RRRRRRRRRRRRRRRR", "RRRRRRRRRRRRRRRR", "RRRRRRRRRRRRRRRR", "RRRRRRRRRRRRRRRR",
        "RRRRRRRRRRRRRRRR", "RRRRRRRRRRRRRRRR", "RRRRRRRRRRRRRRRR", "RRRRRRRRRRRRRRRR",
        "RRRRRRRRRRRRRRRR", "RRRRRRRRRRRRRRRR", "RRRRRRRRRRRRRRRR", "RRRRRRRRRRRRRRRR"
    )
    val waterTopTile by lazy { buildBitmap(lavaTopTileRows(), mapOf('.' to 0, 'R' to 0x660EA5E9, 'Y' to 0x99BAE6FD.toInt())) }
    val waterBodyTile by lazy { buildBitmap(List(16) { "RRRRRRRRRRRRRRRR" }, mapOf('R' to 0x550284C7)) }
    val cloudPlatformTile by lazy {
        buildBitmap(
            listOf(
                "..WWWWWWWWWWWW..",
                ".WWWWWWWWWWWWWW.",
                "WWWWLLLLLLLLWWWW",
                "LLLLLLLLLLLLLLLL",
                "................", "................", "................", "................",
                "................", "................", "................", "................",
                "................", "................", "................", "................"
            ),
            mapOf('.' to 0, 'W' to 0xFFFFFFFF.toInt(), 'L' to 0xFFE2E8F0.toInt())
        )
    }
    val darkBrickTile by lazy { buildBitmap(brickRows, mapOf('L' to 0xFFA855F7.toInt(), 'M' to 0xFF3B0764.toInt(), 'K' to 0xFF09050A.toInt())) }
    val checkpointFlagOff by lazy {
        buildBitmap(
            listOf(
                "......KK........",
                "......KRRRRRR...",
                "......KRRRRR....",
                "......KRRRR.....",
                "......KK........",
                "......KK........",
                "......KK........",
                "......KK........",
                "......KK........",
                "......KK........",
                "......KK........",
                "......KK........",
                "......KK........",
                "......KK........",
                "....KKKKKK......",
                "................"
            ),
            mapOf('.' to 0, 'K' to 0xFF94A3B8.toInt(), 'R' to 0xFFEF4444.toInt())
        )
    }
    val checkpointFlagOn by lazy {
        buildBitmap(
            listOf(
                "......YY........",
                "......KGGGGGG...",
                "......KGGGGG....",
                "......KGGGG.....",
                "......KK........",
                "......KK........",
                "......KK........",
                "......KK........",
                "......KK........",
                "......KK........",
                "......KK........",
                "......KK........",
                "......KK........",
                "......KK........",
                "....KKKKKK......",
                "................"
            ),
            mapOf('.' to 0, 'K' to 0xFFE2E8F0.toInt(), 'G' to 0xFF22C55E.toInt(), 'Y' to 0xFFFACC15.toInt())
        )
    }

    // --- New Power-Ups & Pickups ---
    val flyingLeafSprite by lazy { buildBitmap(superMushroomRows, mapOf('.' to 0, 'R' to 0xFFFB923C.toInt(), 'W' to 0xFFFEF08A.toInt(), 'S' to 0xFFD97706.toInt(), 'K' to 0xFF78350F.toInt())) }
    val iceFlowerSprite by lazy { buildBitmap(fireFlowerRows, mapOf('.' to 0, 'R' to 0xFF38BDF8.toInt(), 'Y' to 0xFFBAE6FD.toInt(), 'W' to 0xFFFFFFFF.toInt(), 'K' to 0xFF0F172A.toInt(), 'G' to 0xFF0284C7.toInt())) }
    val speedMushroomSprite by lazy { buildBitmap(superMushroomRows, mapOf('.' to 0, 'R' to 0xFF34D399.toInt(), 'W' to 0xFFECFDF5.toInt(), 'S' to 0xFFFFD4A3.toInt(), 'K' to 0xFF064E3B.toInt())) }
    val armorMushroomSprite by lazy { buildBitmap(superMushroomRows, mapOf('.' to 0, 'R' to 0xFF64748B.toInt(), 'W' to 0xFFE2E8F0.toInt(), 'S' to 0xFFCBD5E1.toInt(), 'K' to 0xFF0F172A.toInt())) }
    val explosiveMushroomSprite by lazy { buildBitmap(superMushroomRows, mapOf('.' to 0, 'R' to 0xFFEF4444.toInt(), 'W' to 0xFFFACC15.toInt(), 'S' to 0xFFFB923C.toInt(), 'K' to 0xFF1F0A0A.toInt())) }
    val electricFlowerSprite by lazy { buildBitmap(fireFlowerRows, mapOf('.' to 0, 'R' to 0xFFFACC15.toInt(), 'Y' to 0xFFFEF08A.toInt(), 'W' to 0xFFFFFFFF.toInt(), 'K' to 0xFF0F172A.toInt(), 'G' to 0xFF0EA5E9.toInt())) }
    val poisonFlowerSprite by lazy { buildBitmap(fireFlowerRows, mapOf('.' to 0, 'R' to 0xFF9333EA.toInt(), 'Y' to 0xFF4ADE80.toInt(), 'W' to 0xFFD8B4FE.toInt(), 'K' to 0xFF0F172A.toInt(), 'G' to 0xFF16A34A.toInt())) }
    val weaponCrateSprite by lazy { buildBitmap(usedBlockRows, mapOf('.' to 0, 'K' to 0xFF0F172A.toInt(), 'B' to 0xFFF59E0B.toInt())) }
    val ammoCrateSprite by lazy { buildBitmap(usedBlockRows, mapOf('.' to 0, 'K' to 0xFF0F172A.toInt(), 'B' to 0xFF0284C7.toInt())) }
    val healthHeartSprite by lazy {
        buildBitmap(
            listOf(
                "................", "..RRRR....RRRR..", ".RRRRRR..RRRRRR.", "RRRRWRRRRRRRRRRR",
                "RRRRWRRRRRRRRRRR", "RRRRRRRRRRRRRRRR", ".RRRRRRRRRRRRRR.", "..RRRRRRRRRRRR..",
                "...RRRRRRRRRR...", "....RRRRRRRR....", ".....RRRRRR.....", "......RRRR......",
                ".......RR.......", "................", "................", "................"
            ),
            mapOf('.' to 0, 'R' to 0xFFEF4444.toInt(), 'W' to 0xFFFFFFFF.toInt())
        )
    }
    val yoshiEggSprite by lazy {
        buildBitmap(
            listOf(
                ".....WWWWWW.....", "...WWGGWWGGWW...", "..WWGGGWWGGGWW..", "..WWWWWWWWWWWW..",
                ".WWGGWWWWWWGGWW.", ".WWGGGWWWWGGGWW.", ".WWWWWWWWWWWWWW.", ".WWGGGGWWGGGGWW.",
                "..WWWWWWWWWWWW..", "...WWWWWWWWWW...", ".....WWWWWW.....", "................",
                "................", "................", "................", "................"
            ),
            mapOf('.' to 0, 'W' to 0xFFFFFFFF.toInt(), 'G' to 0xFF22C55E.toInt())
        )
    }
    fun elementOrbSprite(color: Int): ImageBitmap = buildBitmap(
        listOf(
            ".....CCCCCC.....", "...CCWWWWWWCC...", "..CWWWWWWWWWWC..", ".CWWWWCCCCWWWWC.",
            "CWWWCCCCCCCCWWWC", "CWWWCCCCCCCCWWWC", ".CWWWWCCCCWWWWC.", "..CWWWWWWWWWWC..",
            "...CCWWWWWWCC...", ".....CCCCCC.....", "................", "................",
            "................", "................", "................", "................"
        ),
        mapOf('.' to 0, 'C' to color, 'W' to 0xFFFFFFFF.toInt())
    )
    val elementOrbFire by lazy { elementOrbSprite(0xFFFB923C.toInt()) }
    val elementOrbWater by lazy { elementOrbSprite(0xFF38BDF8.toInt()) }
    val elementOrbEarth by lazy { elementOrbSprite(0xFFD97706.toInt()) }
    val elementOrbWind by lazy { elementOrbSprite(0xFF34D399.toInt()) }

    // --- Expansion Items (Giant, Invisibility, MultiJump, Magnet, Wind/Shadow/Light Flowers, Elixir, Totem, Relic, Chest) ---
    val giantMushroomSprite by lazy { buildBitmap(superMushroomRows, mapOf('.' to 0, 'R' to 0xFFD97706.toInt(), 'W' to 0xFFFACC15.toInt(), 'S' to 0xFFFFD4A3.toInt(), 'K' to 0xFF78350F.toInt())) }
    val invisibilityMushroomSprite by lazy { buildBitmap(superMushroomRows, mapOf('.' to 0, 'R' to 0x8894A3B8.toInt(), 'W' to 0xCCE2E8F0.toInt(), 'S' to 0xAAE2E8F0.toInt(), 'K' to 0xFF334155.toInt())) }
    val multiJumpMushroomSprite by lazy { buildBitmap(superMushroomRows, mapOf('.' to 0, 'R' to 0xFF06B6D4.toInt(), 'W' to 0xFFECFEFF.toInt(), 'S' to 0xFFFFD4A3.toInt(), 'K' to 0xFF0E7490.toInt())) }
    val magnetMushroomSprite by lazy { buildBitmap(superMushroomRows, mapOf('.' to 0, 'R' to 0xFFEF4444.toInt(), 'W' to 0xFF38BDF8.toInt(), 'S' to 0xFFCBD5E1.toInt(), 'K' to 0xFF0F172A.toInt())) }
    val windFlowerSprite by lazy { buildBitmap(fireFlowerRows, mapOf('.' to 0, 'R' to 0xFF34D399.toInt(), 'Y' to 0xFFA7F3D0.toInt(), 'W' to 0xFFFFFFFF.toInt(), 'K' to 0xFF042F2E.toInt(), 'G' to 0xFF10B981.toInt())) }
    val shadowFlowerSprite by lazy { buildBitmap(fireFlowerRows, mapOf('.' to 0, 'R' to 0xFF6B21A8.toInt(), 'Y' to 0xFFA855F7.toInt(), 'W' to 0xFFE9D5FF.toInt(), 'K' to 0xFF020617.toInt(), 'G' to 0xFF4C1D95.toInt())) }
    val lightFlowerSprite by lazy { buildBitmap(fireFlowerRows, mapOf('.' to 0, 'R' to 0xFFFACC15.toInt(), 'Y' to 0xFFFEF08A.toInt(), 'W' to 0xFFFFFFFF.toInt(), 'K' to 0xFF78350F.toInt(), 'G' to 0xFF22C55E.toInt())) }
    val energyElixirSprite by lazy {
        buildBitmap(
            listOf(
                ".....CCCCCC.....", ".....CWWWWC.....", "......CCCC......", ".....CWWWWC.....",
                "....CCWWWWCC...", "..CCWWWWWWWWCC..", ".CCBBBBBBBBBBCC.", ".CBBBBWWWWBBBBC.",
                ".CBBBBBBBBBBBBC.", ".CBBBBBBBBBBBBC.", "..CCBBBBBBBBCC..", "...CCCCCCCCCC...",
                "................", "................", "................", "................"
            ).map { it.take(16).padEnd(16, '.') },
            mapOf('.' to 0, 'C' to 0xFF22D3EE.toInt(), 'W' to 0xFFECFEFF.toInt(), 'B' to 0xFF0EA5E9.toInt())
        )
    }
    val revivalTotemSprite by lazy {
        buildBitmap(
            listOf(
                "......YYYY......", "....YYYYYYYY....", "...YYKKYYKKYY...", "..YYYYYYYYYYYY..",
                ".YYYYYYYYYYYYYY.", ".YY..YYYYYY..YY.", ".....YYYYYY.....", "....YYWWWWYY....",
                "....YYYYYYYY....", ".....YYYYYY.....", ".....YYYYYY.....", "....YYYYYYYY....",
                "...YYYYYYYYYY...", "................", "................", "................"
            ),
            mapOf('.' to 0, 'Y' to 0xFFFACC15.toInt(), 'K' to 0xFF1E293B.toInt(), 'W' to 0xFF4ADE80.toInt())
        )
    }
    val mythicRelicSprite by lazy { elementOrbSprite(0xFFF43F5E.toInt()) }
    val treasureChestSprite by lazy {
        buildBitmap(
            listOf(
                "................", "..KKKKKKKKKKKK..", ".KBBBBBBBBBBBBK.", ".KBYYYYYYYYYYBK.",
                ".KBBBBBBBBBBBBK.", ".KKKKKKYYKKKKKK.", ".KBBBBYYYYBBBBK.", ".KBBBBYYYYBBBBK.",
                ".KBBBBBBBBBBBBK.", ".KYYYYYYYYYYYYK.", ".KBBBBBBBBBBBBK.", "..KKKKKKKKKKKK..",
                "................", "................", "................", "................"
            ),
            mapOf('.' to 0, 'K' to 0xFF0F172A.toInt(), 'B' to 0xFF92400E.toInt(), 'Y' to 0xFFFACC15.toInt())
        )
    }

    // --- Rideable Yoshi Mount & 8 Companions ---
    val yoshiMountSprite by lazy {
        buildPair(
            listOf(
                "........GGGGGG..",
                ".......GGGGGGWG.",
                "......GGGGGGWWKK",
                "......GGGGGGGGGG",
                ".RRRR.GGGGGGGG..",
                "..RRRRGGGGGG....",
                "...GGGGGGGG.....",
                "..GGGGGGGGGG....",
                "..WWWWGGGGGG....",
                "...GG....GG.....",
                "..RRR....RRR....",
                "................"
            ),
            mapOf('.' to 0, 'G' to 0xFF22C55E.toInt(), 'W' to 0xFFFFFFFF.toInt(), 'K' to 0xFF0F172A.toInt(), 'R' to 0xFFEF4444.toInt())
        )
    }
    val companionSprite by lazy {
        buildPair(
            smallIdleRows,
            mapOf('.' to 0, 'R' to 0xFF0EA5E9.toInt(), 'B' to 0xFF10B981.toInt(), 'S' to 0xFFFFC188.toInt(), 'Y' to 0xFFFACC15.toInt(), 'K' to 0xFF0B0E14.toInt(), 'W' to 0xFFFCFCFC.toInt())
        )
    }
    private val companionFireDragonSprite by lazy { buildPair(smallIdleRows, mapOf('.' to 0, 'R' to 0xFFEF4444.toInt(), 'B' to 0xFFF59E0B.toInt(), 'S' to 0xFFFDE047.toInt(), 'Y' to 0xFFFFFFFF.toInt(), 'K' to 0xFF450A0A.toInt(), 'W' to 0xFFFCFCFC.toInt())) }
    private val companionIceBirdSprite by lazy { buildPair(smallIdleRows, mapOf('.' to 0, 'R' to 0xFF38BDF8.toInt(), 'B' to 0xFF0284C7.toInt(), 'S' to 0xFFE0F2FE.toInt(), 'Y' to 0xFFFFFFFF.toInt(), 'K' to 0xFF082F49.toInt(), 'W' to 0xFFFCFCFC.toInt())) }
    private val companionStoneSprite by lazy { buildPair(smallIdleRows, mapOf('.' to 0, 'R' to 0xFFD97706.toInt(), 'B' to 0xFF57534E.toInt(), 'S' to 0xFFFEF3C7.toInt(), 'Y' to 0xFFFACC15.toInt(), 'K' to 0xFF1C1917.toInt(), 'W' to 0xFFFCFCFC.toInt())) }
    private val companionWindSprite by lazy { buildPair(smallIdleRows, mapOf('.' to 0, 'R' to 0xFF34D399.toInt(), 'B' to 0xFF10B981.toInt(), 'S' to 0xFFECFDF5.toInt(), 'Y' to 0xFFA7F3D0.toInt(), 'K' to 0xFF042F2E.toInt(), 'W' to 0xFFFFFFFF.toInt())) }
    private val companionHealerSprite by lazy { buildPair(smallIdleRows, mapOf('.' to 0, 'R' to 0xFFF472B6.toInt(), 'B' to 0xFFEC4899.toInt(), 'S' to 0xFFFFF1F2.toInt(), 'Y' to 0xFFFDE047.toInt(), 'K' to 0xFF500724.toInt(), 'W' to 0xFFFFFFFF.toInt())) }
    private val companionShadowSprite by lazy { buildPair(smallIdleRows, mapOf('.' to 0, 'R' to 0xFF7C3AED.toInt(), 'B' to 0xFF1E1B4B.toInt(), 'S' to 0xFFC4B5FD.toInt(), 'Y' to 0xFFA855F7.toInt(), 'K' to 0xFF020617.toInt(), 'W' to 0xFFE9D5FF.toInt())) }
    private val companionThunderHawkSprite by lazy { buildPair(smallIdleRows, mapOf('.' to 0, 'R' to 0xFFFACC15.toInt(), 'B' to 0xFF0EA5E9.toInt(), 'S' to 0xFFFEF08A.toInt(), 'Y' to 0xFFFFFFFF.toInt(), 'K' to 0xFF0F172A.toInt(), 'W' to 0xFFFFFFFF.toInt())) }
    private val companionCrystalFairySprite by lazy { buildPair(smallIdleRows, mapOf('.' to 0, 'R' to 0xFF38BDF8.toInt(), 'B' to 0xFFC084FC.toInt(), 'S' to 0xFFE0F2FE.toInt(), 'Y' to 0xFFFFFFFF.toInt(), 'K' to 0xFF082F49.toInt(), 'W' to 0xFFBAE6FD.toInt())) }
    private val companionLavaGolemSprite by lazy { buildPair(smallIdleRows, mapOf('.' to 0, 'R' to 0xFFEA580C.toInt(), 'B' to 0xFF7C2D12.toInt(), 'S' to 0xFFFACC15.toInt(), 'Y' to 0xFFEF4444.toInt(), 'K' to 0xFF1F0A0A.toInt(), 'W' to 0xFFFEF08A.toInt())) }
    private val companionChronoOwlSprite by lazy { buildPair(smallIdleRows, mapOf('.' to 0, 'R' to 0xFF14B8A6.toInt(), 'B' to 0xFF0F766E.toInt(), 'S' to 0xFFCCFBF1.toInt(), 'Y' to 0xFFFACC15.toInt(), 'K' to 0xFF042F2E.toInt(), 'W' to 0xFFFFFFFF.toInt())) }

    fun companionSpriteFor(type: com.example.game.model.CompanionType): SpritePair = when (type) {
        com.example.game.model.CompanionType.NONE -> companionSprite
        com.example.game.model.CompanionType.UPGRADED_YOSHI -> yoshiMountSprite
        com.example.game.model.CompanionType.FIRE_DRAGON -> companionFireDragonSprite
        com.example.game.model.CompanionType.ICE_BIRD -> companionIceBirdSprite
        com.example.game.model.CompanionType.SUPPORT_BOT -> companionSprite
        com.example.game.model.CompanionType.STONE_GUARDIAN -> companionStoneSprite
        com.example.game.model.CompanionType.WIND_SPIRIT -> companionWindSprite
        com.example.game.model.CompanionType.HEALER_CREATURE -> companionHealerSprite
        com.example.game.model.CompanionType.SHADOW_CREATURE -> companionShadowSprite
        com.example.game.model.CompanionType.THUNDER_HAWK -> companionThunderHawkSprite
        com.example.game.model.CompanionType.CRYSTAL_FAIRY -> companionCrystalFairySprite
        com.example.game.model.CompanionType.LAVA_GOLEM_PET -> companionLavaGolemSprite
        com.example.game.model.CompanionType.CHRONO_OWL -> companionChronoOwlSprite
    }

    // --- Enemies (Aquatic, Elemental, Tactical, Expansion) ---
    val cheepCheepSprite by lazy {
        buildPair(
            listOf(
                ".....RRRRRR.....", "...RRRRRRRRRR...", "..RRRRRWWWRRRR..", "WWWRRRRWKWRRRRR.",
                "WWWRRRRRRRRRRRR.", "..RRRRRYYYYYRRR.", "...RRRRRRRRRR...", ".....RRRRRR....."
            ),
            mapOf('.' to 0, 'R' to 0xFFEF4444.toInt(), 'W' to 0xFFFFFFFF.toInt(), 'K' to 0xFF0F172A.toInt(), 'Y' to 0xFFFACC15.toInt())
        )
    }
    val blooperSprite by lazy {
        buildBitmap(
            listOf(
                ".....WWWWWW.....", "...WWWWWWWWWW...", "..WWWWWWWWWWWW..", "..WWKKWWWWKKWW..",
                "..WWKKWWWWKKWW..", "...WWWWWWWWWW...", "..WW.WW..WW.WW..", ".WW..WW..WW..WW."
            ),
            mapOf('.' to 0, 'W' to 0xFFF8FAFC.toInt(), 'K' to 0xFF0F172A.toInt())
        )
    }
    val armoredKoopaSprite by lazy { buildPair(koopaWalkRows(0, false), koopaPalette(0xFF64748B.toInt())) }
    val fastRunnerSprite by lazy { buildBitmap(goombaWalk1Rows, mapOf('.' to 0, 'B' to 0xFFEA580C.toInt(), 'K' to 0xFF000000.toInt(), 'S' to 0xFFFDE047.toInt())) }
    val poisonShroomSprite by lazy { buildBitmap(goombaWalk1Rows, mapOf('.' to 0, 'B' to 0xFF9333EA.toInt(), 'K' to 0xFF0F172A.toInt(), 'S' to 0xFF4ADE80.toInt())) }
    val fireImpSprite by lazy { buildPair(hammerBroRows, mapOf('.' to 0, 'G' to 0xFFEF4444.toInt(), 'W' to 0xFFFDE047.toInt(), 'K' to 0xFF0F172A.toInt(), 'S' to 0xFFFB923C.toInt(), 'Y' to 0xFFFACC15.toInt())) }
    val iceGolemJrSprite by lazy { buildPair(koopaWalkRows(0, false), koopaPalette(0xFF38BDF8.toInt())) }
    val sniperShyguySprite by lazy { buildPair(hammerBroRows, mapOf('.' to 0, 'G' to 0xFFDC2626.toInt(), 'W' to 0xFFFFFFFF.toInt(), 'K' to 0xFF0F172A.toInt(), 'S' to 0xFF94A3B8.toInt(), 'Y' to 0xFFFACC15.toInt())) }
    val mageAcolyteSprite by lazy { buildPair(hammerBroRows, mapOf('.' to 0, 'G' to 0xFF7E22CE.toInt(), 'W' to 0xFFC084FC.toInt(), 'K' to 0xFF0F172A.toInt(), 'S' to 0xFFFDE047.toInt(), 'Y' to 0xFF38BDF8.toInt())) }
    val giantBruteSprite by lazy { buildPair(mushroomBossRows, mapOf('.' to 0, 'R' to 0xFF7C2D12.toInt(), 'W' to 0xFFFACC15.toInt(), 'S' to 0xFFD97706.toInt(), 'K' to 0xFF0F172A.toInt(), 'Y' to 0xFFEF4444.toInt(), 'B' to 0xFF451A03.toInt())) }
    val shadowAssassinSprite by lazy { buildPair(hammerBroRows, mapOf('.' to 0, 'G' to 0xFF1E1B4B.toInt(), 'W' to 0xFFA855F7.toInt(), 'K' to 0xFF020617.toInt(), 'S' to 0xFF475569.toInt(), 'Y' to 0xFFEF4444.toInt())) }
    val miniDragonSprite by lazy { buildPair(flyingTurtleBossRows, mapOf('.' to 0, 'R' to 0xFFEF4444.toInt(), 'G' to 0xFFFB923C.toInt(), 'W' to 0xFFFEF08A.toInt(), 'Y' to 0xFFFACC15.toInt(), 'K' to 0xFF450A0A.toInt(), 'M' to 0xFFDC2626.toInt())) }
    val combatRobotSprite by lazy { buildPair(hammerBroRows, mapOf('.' to 0, 'G' to 0xFF475569.toInt(), 'W' to 0xFF22D3EE.toInt(), 'K' to 0xFF0F172A.toInt(), 'S' to 0xFF94A3B8.toInt(), 'Y' to 0xFF38BDF8.toInt())) }
    val stoneGolemSprite by lazy { buildPair(turtleBossRows, mapOf('.' to 0, 'G' to 0xFF78716C.toInt(), 'Y' to 0xFFF59E0B.toInt(), 'W' to 0xFFD6D3D1.toInt(), 'K' to 0xFF1C1917.toInt())) }
    val invisibleStalkerSprite by lazy { buildPair(hammerBroRows, mapOf('.' to 0, 'G' to 0x5594A3B8.toInt(), 'W' to 0xAA38BDF8.toInt(), 'K' to 0x880F172A.toInt(), 'S' to 0x66CBD5E1.toInt(), 'Y' to 0xAA22D3EE.toInt())) }
    val summonerSprite by lazy { buildPair(hammerBroRows, mapOf('.' to 0, 'G' to 0xFF581C87.toInt(), 'W' to 0xFFFDE047.toInt(), 'K' to 0xFF09050A.toInt(), 'S' to 0xFFC084FC.toInt(), 'Y' to 0xFFA855F7.toInt())) }
    val mimicCloneSprite by lazy { buildPair(hammerBroRows, mapOf('.' to 0, 'G' to 0xFF0F172A.toInt(), 'W' to 0xFFF43F5E.toInt(), 'K' to 0xFF020617.toInt(), 'S' to 0xFF94A3B8.toInt(), 'Y' to 0xFFFACC15.toInt())) }

    // --- World 2..10 & Secret Bosses ---
    val forestGuardianSprite by lazy { buildPair(mushroomBossRows, mapOf('.' to 0, 'R' to 0xFF15803D.toInt(), 'W' to 0xFF86EFAC.toInt(), 'S' to 0xFF92400E.toInt(), 'K' to 0xFF052E16.toInt(), 'Y' to 0xFFFACC15.toInt(), 'B' to 0xFF451A03.toInt())) }
    val iceMonsterSprite by lazy { buildPair(mushroomBossRows, mapOf('.' to 0, 'R' to 0xFF0284C7.toInt(), 'W' to 0xFFE0F2FE.toInt(), 'S' to 0xFF38BDF8.toInt(), 'K' to 0xFF082F49.toInt(), 'Y' to 0xFFFFFFFF.toInt(), 'B' to 0xFF0369A1.toInt())) }
    val fireGiantSprite by lazy { buildPair(bowserRows, mapOf('.' to 0, 'G' to 0xFFDC2626.toInt(), 'Y' to 0xFFFACC15.toInt(), 'W' to 0xFFFFFFFF.toInt(), 'R' to 0xFFFB923C.toInt(), 'K' to 0xFF450A0A.toInt())) }
    val stoneGuardianSprite by lazy { buildPair(turtleBossRows, mapOf('.' to 0, 'G' to 0xFFD97706.toInt(), 'Y' to 0xFFFDE047.toInt(), 'W' to 0xFFFEF3C7.toInt(), 'K' to 0xFF451A03.toInt())) }
    val stormDragonSprite by lazy { buildPair(flyingTurtleBossRows, mapOf('.' to 0, 'R' to 0xFF0EA5E9.toInt(), 'G' to 0xFF34D399.toInt(), 'W' to 0xFFFFFFFF.toInt(), 'Y' to 0xFFFACC15.toInt(), 'K' to 0xFF0F172A.toInt(), 'M' to 0xFF67E8F9.toInt())) }
    val caveHydraSprite by lazy { buildPair(dragonBossRows, mapOf('.' to 0, 'R' to 0xFF0F766E.toInt(), 'Y' to 0xFF4ADE80.toInt(), 'W' to 0xFFFEF08A.toInt(), 'K' to 0xFF042F2E.toInt())) }
    val stormTitanSprite by lazy { buildPair(flyingTurtleBossRows, mapOf('.' to 0, 'R' to 0xFF2563EB.toInt(), 'G' to 0xFFFACC15.toInt(), 'W' to 0xFFFFFFFF.toInt(), 'Y' to 0xFF38BDF8.toInt(), 'K' to 0xFF0F172A.toInt(), 'M' to 0xFF93C5FD.toInt())) }
    val cyberOverlordSprite by lazy { buildPair(bowserRows, mapOf('.' to 0, 'G' to 0xFF334155.toInt(), 'Y' to 0xFF22D3EE.toInt(), 'W' to 0xFFECFEFF.toInt(), 'R' to 0xFF0EA5E9.toInt(), 'K' to 0xFF020617.toInt())) }
    val shadowKingSprite by lazy { buildPair(dragonBossRows, mapOf('.' to 0, 'R' to 0xFF581C87.toInt(), 'Y' to 0xFFA855F7.toInt(), 'W' to 0xFFFACC15.toInt(), 'K' to 0xFF020617.toInt())) }
    val ancientColossusSprite by lazy { buildPair(turtleBossRows, mapOf('.' to 0, 'G' to 0xFFB45309.toInt(), 'Y' to 0xFFFDE047.toInt(), 'W' to 0xFFFEF3C7.toInt(), 'K' to 0xFF292524.toInt())) }
    val secretOverlordSprite by lazy { buildPair(dragonBossRows, mapOf('.' to 0, 'R' to 0xFFF43F5E.toInt(), 'Y' to 0xFFFACC15.toInt(), 'W' to 0xFFFFFFFF.toInt(), 'K' to 0xFF1E1B4B.toInt())) }

    // --- 5 Tactical Enemies (Require Specific Counterplay) ---
    val shieldKnightSprite by lazy { buildPair(hammerBroRows, mapOf('.' to 0, 'G' to 0xFF475569.toInt(), 'W' to 0xFF38BDF8.toInt(), 'K' to 0xFF0F172A.toInt(), 'S' to 0xFFCBD5E1.toInt(), 'Y' to 0xFFE2E8F0.toInt())) }
    val spikeTankSprite by lazy { buildPair(turtleBossRows, mapOf('.' to 0, 'G' to 0xFF991B1B.toInt(), 'Y' to 0xFFE2E8F0.toInt(), 'W' to 0xFFFACC15.toInt(), 'K' to 0xFF0F172A.toInt())) }
    val mirrorPhantomSprite by lazy { buildPair(hammerBroRows, mapOf('.' to 0, 'G' to 0xFF94A3B8.toInt(), 'W' to 0xFFE0F2FE.toInt(), 'K' to 0xFF1E1B4B.toInt(), 'S' to 0xFFC084FC.toInt(), 'Y' to 0xFFFFFFFF.toInt())) }
    val aegisMageSprite by lazy { buildPair(hammerBroRows, mapOf('.' to 0, 'G' to 0xFF4C1D95.toInt(), 'W' to 0xFF22D3EE.toInt(), 'K' to 0xFF09050A.toInt(), 'S' to 0xFFE9D5FF.toInt(), 'Y' to 0xFFFACC15.toInt())) }
    val coreSentinelSprite by lazy { buildPair(mushroomBossRows, mapOf('.' to 0, 'R' to 0xFF334155.toInt(), 'W' to 0xFFEF4444.toInt(), 'S' to 0xFF64748B.toInt(), 'K' to 0xFF020617.toInt(), 'Y' to 0xFF22D3EE.toInt(), 'B' to 0xFF1E293B.toInt())) }
}
