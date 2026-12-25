package com.example.game.sprites

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.example.game.model.WeaponType
import com.example.game.sprites.PixelArtAssets.SpritePair

/**
 * High-resolution (256x112) cel-shaded retro-arcade weapon sprites styled to match
 * the bold ink-outlined classic aesthetic of the game—razor-sharp in both menus
 * and gameplay without blocky 28x11 upscaling.
 */
object ClassicHdWeaponSprites {
    private const val W = 256
    private const val H = 112
    private const val INK = 0xFF0B1120.toInt()
    private val cache = mutableMapOf<Int, SpritePair>()

    fun forWeapon(type: WeaponType, level: Int = 1): SpritePair {
        val tier = if (type == WeaponType.AK47) level.coerceIn(1, 5) else 1
        val key = type.ordinal * 10 + tier
        return cache.getOrPut(key) { buildPair(type, tier) }
    }

    private fun buildPair(type: WeaponType, tier: Int): SpritePair {
        val rightBmp = Bitmap.createBitmap(W, H, Bitmap.Config.ARGB_8888)
        val c = Canvas(rightBmp)
        drawWeapon(c, type, tier)
        val m = Matrix().apply { preScale(-1f, 1f, W * 0.5f, H * 0.5f) }
        val leftBmp = Bitmap.createBitmap(rightBmp, 0, 0, W, H, m, true)
        return SpritePair(
            right = rightBmp.asImageBitmap(),
            left = leftBmp.asImageBitmap()
        )
    }

    // ---- Drawing primitives (bold retro ink outline + cel shading + highlight) ----

    private fun inkPaint(width: Float = 6.2f) = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = width
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
        color = INK
    }

    private fun fillPaint(color: Int) = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        this.color = color
    }

    private fun gradPaint(x0: Float, y0: Float, x1: Float, y1: Float, top: Int, bottom: Int) =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            shader = LinearGradient(x0, y0, x1, y1, top, bottom, Shader.TileMode.CLAMP)
        }

    private fun Canvas.inkedRoundRect(
        l: Float, t: Float, r: Float, b: Float, rx: Float,
        topColor: Int, botColor: Int, strokeW: Float = 6f, sheen: Boolean = true
    ) {
        val rect = RectF(l, t, r, b)
        drawRoundRect(rect, rx, rx, gradPaint(l, t, l, b, topColor, botColor))
        if (sheen && b - t >= 10f) {
            drawRoundRect(
                RectF(l + 4f, t + 3f, r - 4f, t + (b - t) * 0.28f),
                rx * 0.6f, rx * 0.6f,
                fillPaint(0x48FFFFFF)
            )
        }
        drawRoundRect(rect, rx, rx, inkPaint(strokeW))
    }

    private fun Canvas.inkedPath(
        path: Path, topColor: Int, botColor: Int, yTop: Float, yBot: Float, strokeW: Float = 6f
    ) {
        drawPath(path, gradPaint(0f, yTop, 0f, yBot, topColor, botColor))
        drawPath(path, inkPaint(strokeW))
    }

    private fun Canvas.rivet(x: Float, y: Float, r: Float = 3.2f, color: Int = 0xFFCBD5E1.toInt()) {
        drawCircle(x, y, r, fillPaint(INK))
        drawCircle(x - 0.6f, y - 0.6f, r * 0.55f, fillPaint(color))
    }

    private fun Canvas.woodGrain(l: Float, t: Float, r: Float, b: Float, color: Int = 0x55451A03) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 2.4f
            strokeCap = Paint.Cap.ROUND
            this.color = color
        }
        val midY = (t + b) * 0.5f
        drawLine(l + 6f, midY - 3f, r - 8f, midY - 2f, p)
        drawLine(l + 10f, midY + 4f, r - 12f, midY + 5f, p)
    }

    private fun drawWeapon(c: Canvas, type: WeaponType, tier: Int) {
        when (type) {
            WeaponType.AK47 -> drawAk47(c, tier)
            WeaponType.M4 -> drawM4(c)
            WeaponType.M16 -> drawM16(c)
            WeaponType.MP4 -> drawMp4(c)
            WeaponType.MP5 -> drawMp5(c)
            WeaponType.UZI -> drawUzi(c)
            WeaponType.SHOTGUN -> drawShotgun(c)
            WeaponType.CALIBER -> drawCaliber(c)
            WeaponType.HEAVY_PISTOL -> drawHeavyPistol(c)
            WeaponType.MINIGUN -> drawMinigun(c)
            WeaponType.GRENADE_LAUNCHER -> drawGrenadeLauncher(c)
            WeaponType.RPG -> drawRpg(c)
            WeaponType.LASER -> drawLaser(c)
            WeaponType.FLAMETHROWER -> drawFlamethrower(c)
            WeaponType.BOW -> drawBow(c)
            WeaponType.SWORD_BLADE -> drawSwordBlade(c)
            WeaponType.WAR_HAMMER -> drawWarHammer(c)
            WeaponType.ELEMENT_STAFF -> drawElementStaff(c)
            WeaponType.PLASMA_SHOTGUN -> drawPlasmaShotgun(c)
            WeaponType.FROST_CANNON -> drawFrostCannon(c)
            WeaponType.TESLA_COIL -> drawTeslaCoil(c)
            WeaponType.DUAL_KATANA -> drawDualKatana(c)
            WeaponType.CLUSTER_MORTAR -> drawClusterMortar(c)
            WeaponType.RAILGUN -> drawRailgun(c)
        }
    }

    private data class AkPalette(
        val woodTop: Int, val woodBot: Int,
        val steelTop: Int, val steelBot: Int,
        val magTop: Int, val magBot: Int,
        val trim: Int
    )

    private fun drawAk47(c: Canvas, tier: Int) {
        val pal = when (tier) {
            2 -> AkPalette(0xFFFDE047.toInt(), 0xFFB45309.toInt(), 0xFFFBBF24.toInt(), 0xFF92400E.toInt(), 0xFFFDE047.toInt(), 0xFFB45309.toInt(), 0xFFFFFFFF.toInt())
            3 -> AkPalette(0xFF38BDF8.toInt(), 0xFF0369A1.toInt(), 0xFF67E8F9.toInt(), 0xFF0E7490.toInt(), 0xFF22D3EE.toInt(), 0xFF083344.toInt(), 0xFFE0F2FE.toInt())
            4 -> AkPalette(0xFFFB923C.toInt(), 0xFF7F1D1D.toInt(), 0xFFEF4444.toInt(), 0xFF450A0A.toInt(), 0xFFF97316.toInt(), 0xFF7C2D12.toInt(), 0xFFFDE047.toInt())
            5 -> AkPalette(0xFFE879F9.toInt(), 0xFF4C1D95.toInt(), 0xFFFACC15.toInt(), 0xFF78350F.toInt(), 0xFFC084FC.toInt(), 0xFF3B0764.toInt(), 0xFFFFFFFF.toInt())
            else -> AkPalette(0xFFD97706.toInt(), 0xFF78350F.toInt(), 0xFF64748B.toInt(), 0xFF1E293B.toInt(), 0xFFB45309.toInt(), 0xFF451A03.toInt(), 0xFFCBD5E1.toInt())
        }
        val woodTop = pal.woodTop; val woodBot = pal.woodBot
        val steelTop = pal.steelTop; val steelBot = pal.steelBot
        val magTop = pal.magTop; val magBot = pal.magBot; val trim = pal.trim

        // Wood stock
        val stock = Path().apply {
            moveTo(14f, 44f); lineTo(76f, 40f); lineTo(76f, 62f); lineTo(14f, 74f); close()
        }
        c.inkedPath(stock, woodTop, woodBot, 40f, 74f)
        c.woodGrain(18f, 46f, 72f, 66f)

        // Pistol grip
        val grip = Path().apply {
            moveTo(86f, 58f); lineTo(104f, 58f); lineTo(92f, 94f); lineTo(72f, 90f); close()
        }
        c.inkedPath(grip, woodTop, woodBot, 58f, 94f)

        // Classic curved banana magazine
        val mag = Path().apply {
            moveTo(118f, 58f); lineTo(142f, 58f)
            quadTo(150f, 84f, 158f, 98f)
            lineTo(136f, 102f)
            quadTo(124f, 84f, 118f, 58f)
            close()
        }
        c.inkedPath(mag, magTop, magBot, 58f, 102f)

        // Barrel & gas tube
        c.inkedRoundRect(184f, 38f, 236f, 48f, 3f, steelTop, steelBot, 5.5f)
        c.inkedRoundRect(156f, 29f, 206f, 39f, 4f, steelTop, steelBot, 5f)
        // Front sight post
        val sight = Path().apply {
            moveTo(212f, 38f); lineTo(218f, 21f); lineTo(226f, 21f); lineTo(224f, 38f); close()
        }
        c.inkedPath(sight, steelTop, steelBot, 21f, 38f, 5f)
        // Slant muzzle brake
        val muzzle = Path().apply {
            moveTo(234f, 36f); lineTo(246f, 35f); lineTo(242f, 49f); lineTo(234f, 49f); close()
        }
        c.inkedPath(muzzle, trim, steelBot, 35f, 49f, 5f)

        // Wooden handguard
        c.inkedRoundRect(142f, 39f, 192f, 60f, 6f, woodTop, woodBot)
        c.woodGrain(146f, 42f, 188f, 56f)

        // Main steel receiver
        c.inkedRoundRect(72f, 33f, 148f, 62f, 6f, steelTop, steelBot)
        c.drawLine(98f, 39f, 134f, 39f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = trim; strokeWidth = 3.5f; strokeCap = Paint.Cap.ROUND
        })
        c.rivet(86f, 48f, 3.2f, trim)
        c.rivet(112f, 48f, 3.2f, trim)
    }

    private fun drawM4(c: Canvas) {
        // Collapsible tactical stock
        val stock = Path().apply {
            moveTo(14f, 38f); lineTo(68f, 38f); lineTo(68f, 64f); lineTo(14f, 70f); close()
        }
        c.inkedPath(stock, 0xFF475569.toInt(), 0xFF0F172A.toInt(), 38f, 70f)
        // Buffer tube
        c.inkedRoundRect(58f, 42f, 84f, 56f, 3f, 0xFF64748B.toInt(), 0xFF1E293B.toInt(), 5f)
        // Grip & straight-curve mag
        val grip = Path().apply {
            moveTo(86f, 58f); lineTo(104f, 58f); lineTo(92f, 94f); lineTo(74f, 90f); close()
        }
        c.inkedPath(grip, 0xFF334155.toInt(), 0xFF0F172A.toInt(), 58f, 94f)
        val mag = Path().apply {
            moveTo(120f, 58f); lineTo(140f, 58f); lineTo(148f, 96f); lineTo(128f, 98f); close()
        }
        c.inkedPath(mag, 0xFF60A5FA.toInt(), 0xFF1E3A8A.toInt(), 58f, 98f)
        // Barrel & silencer tip
        c.inkedRoundRect(184f, 39f, 224f, 51f, 3f, 0xFF94A3B8.toInt(), 0xFF1E293B.toInt(), 5f)
        c.inkedRoundRect(220f, 36f, 246f, 54f, 5f, 0xFF475569.toInt(), 0xFF0F172A.toInt(), 5.5f)
        // Handguard rail
        c.inkedRoundRect(142f, 35f, 194f, 59f, 5f, 0xFF475569.toInt(), 0xFF1E293B.toInt())
        // Receiver
        c.inkedRoundRect(74f, 33f, 148f, 62f, 5f, 0xFF64748B.toInt(), 0xFF1E293B.toInt())
        // Blue tactical stripe
        c.drawLine(86f, 50f, 182f, 50f, fillPaint(0xFF60A5FA.toInt()).apply { strokeWidth = 4f })
        // Red-dot optic
        c.inkedRoundRect(102f, 18f, 134f, 35f, 4f, 0xFF334155.toInt(), 0xFF0F172A.toInt(), 5f)
        c.drawCircle(124f, 26f, 4f, fillPaint(0xFFEF4444.toInt()))
        c.drawCircle(122f, 24.5f, 1.5f, fillPaint(0xFFFFFFFF.toInt()))
        c.rivet(88f, 46f); c.rivet(136f, 46f)
    }

    private fun drawM16(c: Canvas) {
        val stock = Path().apply {
            moveTo(10f, 40f); lineTo(78f, 36f); lineTo(78f, 62f); lineTo(10f, 74f); close()
        }
        c.inkedPath(stock, 0xFF334155.toInt(), 0xFF0F172A.toInt(), 36f, 74f)
        val grip = Path().apply {
            moveTo(88f, 58f); lineTo(106f, 58f); lineTo(92f, 94f); lineTo(74f, 90f); close()
        }
        c.inkedPath(grip, 0xFF312E81.toInt(), 0xFF0F172A.toInt(), 58f, 94f)
        val mag = Path().apply {
            moveTo(122f, 58f); lineTo(142f, 58f); lineTo(150f, 92f); lineTo(130f, 94f); close()
        }
        c.inkedPath(mag, 0xFF818CF8.toInt(), 0xFF312E81.toInt(), 58f, 94f)
        // Long barrel
        c.inkedRoundRect(188f, 39f, 244f, 49f, 3f, 0xFF94A3B8.toInt(), 0xFF1E293B.toInt(), 5f)
        // Triangle front sight
        val fs = Path().apply {
            moveTo(206f, 39f); lineTo(214f, 20f); lineTo(222f, 39f); close()
        }
        c.inkedPath(fs, 0xFF64748B.toInt(), 0xFF1E293B.toInt(), 20f, 39f, 5f)
        // Ribbed handguard
        c.inkedRoundRect(142f, 36f, 198f, 58f, 7f, 0xFF475569.toInt(), 0xFF1E293B.toInt())
        // Receiver
        c.inkedRoundRect(74f, 34f, 148f, 62f, 5f, 0xFF64748B.toInt(), 0xFF1E293B.toInt())
        // Iconic carry handle
        val handle = Path().apply {
            moveTo(86f, 34f); lineTo(92f, 18f); lineTo(140f, 18f); lineTo(144f, 34f)
            lineTo(132f, 34f); lineTo(128f, 25f); lineTo(100f, 25f); lineTo(96f, 34f); close()
        }
        c.inkedPath(handle, 0xFF6366F1.toInt(), 0xFF1E1B4B.toInt(), 18f, 34f, 5f)
        c.rivet(88f, 47f); c.rivet(116f, 47f)
    }

    private fun drawMp4(c: Canvas) {
        c.inkedRoundRect(24f, 38f, 78f, 52f, 5f, 0xFF38BDF8.toInt(), 0xFF0369A1.toInt(), 5.5f)
        val grip = Path().apply {
            moveTo(82f, 56f); lineTo(100f, 56f); lineTo(88f, 94f); lineTo(70f, 90f); close()
        }
        c.inkedPath(grip, 0xFF334155.toInt(), 0xFF0F172A.toInt(), 56f, 94f)
        // High-cap angled mag
        val mag = Path().apply {
            moveTo(128f, 56f); lineTo(146f, 56f); lineTo(154f, 98f); lineTo(136f, 100f); close()
        }
        c.inkedPath(mag, 0xFF7DD3FC.toInt(), 0xFF0C4A6E.toInt(), 56f, 100f)
        // Short barrel + compensator
        c.inkedRoundRect(184f, 36f, 224f, 50f, 4f, 0xFF94A3B8.toInt(), 0xFF1E293B.toInt(), 5f)
        c.inkedRoundRect(220f, 34f, 236f, 52f, 4f, 0xFF38BDF8.toInt(), 0xFF0369A1.toInt(), 5f)
        // Body
        c.inkedRoundRect(74f, 30f, 190f, 60f, 8f, 0xFF64748B.toInt(), 0xFF1E293B.toInt())
        c.drawLine(90f, 44f, 174f, 44f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF38BDF8.toInt(); strokeWidth = 5f; strokeCap = Paint.Cap.ROUND })
        c.rivet(92f, 52f); c.rivet(168f, 52f)
    }

    private fun drawMp5(c: Canvas) {
        // Folding wire stock
        val stock = Path().apply {
            moveTo(16f, 36f); lineTo(76f, 36f); lineTo(76f, 58f); lineTo(16f, 66f); close()
        }
        c.inkedPath(stock, 0xFF334155.toInt(), 0xFF0F172A.toInt(), 36f, 66f)
        c.drawRoundRect(RectF(28f, 44f, 64f, 56f), 4f, 4f, fillPaint(0xFF0B1120.toInt()))
        // Grip & iconic curved MP5 mag
        val grip = Path().apply {
            moveTo(86f, 58f); lineTo(104f, 58f); lineTo(92f, 94f); lineTo(74f, 90f); close()
        }
        c.inkedPath(grip, 0xFF1E293B.toInt(), 0xFF020617.toInt(), 58f, 94f)
        val mag = Path().apply {
            moveTo(126f, 58f); lineTo(142f, 58f)
            quadTo(150f, 82f, 158f, 96f); lineTo(142f, 100f)
            quadTo(132f, 82f, 126f, 58f); close()
        }
        c.inkedPath(mag, 0xFF2DD4BF.toInt(), 0xFF115E59.toInt(), 58f, 100f)
        // Silencer
        c.inkedRoundRect(184f, 34f, 236f, 52f, 6f, 0xFF475569.toInt(), 0xFF0F172A.toInt())
        // Rounded receiver
        c.inkedRoundRect(74f, 30f, 188f, 60f, 10f, 0xFF64748B.toInt(), 0xFF1E293B.toInt())
        c.inkedRoundRect(142f, 36f, 188f, 58f, 7f, 0xFF0F766E.toInt(), 0xFF042F2E.toInt(), 5f)
        c.rivet(94f, 46f, 3.4f, 0xFF2DD4BF.toInt())
    }

    private fun drawUzi(c: Canvas) {
        // Vertical grip with extended mag protruding
        c.inkedRoundRect(104f, 56f, 134f, 98f, 5f, 0xFF334155.toInt(), 0xFF0F172A.toInt())
        c.inkedRoundRect(110f, 84f, 128f, 106f, 3f, 0xFF34D399.toInt(), 0xFF065F46.toInt(), 5f)
        // Short muzzle barrel
        c.inkedRoundRect(178f, 35f, 220f, 49f, 3f, 0xFF94A3B8.toInt(), 0xFF1E293B.toInt(), 5f)
        // Iconic boxy UZI receiver
        c.inkedRoundRect(52f, 26f, 184f, 62f, 7f, 0xFF64748B.toInt(), 0xFF1E293B.toInt())
        c.inkedRoundRect(140f, 34f, 180f, 58f, 5f, 0xFF10B981.toInt(), 0xFF064E3B.toInt(), 5f)
        // Top charging knob
        c.inkedRoundRect(98f, 18f, 120f, 28f, 3f, 0xFFCBD5E1.toInt(), 0xFF475569.toInt(), 4.5f)
        c.rivet(70f, 44f, 3.6f, 0xFF34D399.toInt())
    }

    private fun drawShotgun(c: Canvas) {
        // Heavy carved wood stock
        val stock = Path().apply {
            moveTo(14f, 46f); lineTo(92f, 38f); lineTo(92f, 62f); lineTo(18f, 84f); close()
        }
        c.inkedPath(stock, 0xFFEA580C.toInt(), 0xFF7C2D12.toInt(), 38f, 84f)
        c.woodGrain(22f, 50f, 86f, 72f)
        // Long twin steel barrel + tube magazine
        c.inkedRoundRect(138f, 31f, 240f, 46f, 4f, 0xFFCBD5E1.toInt(), 0xFF334155.toInt(), 5.5f)
        c.inkedRoundRect(138f, 46f, 224f, 57f, 4f, 0xFF64748B.toInt(), 0xFF1E293B.toInt(), 5f)
        // Chunky wooden pump grip
        c.inkedRoundRect(156f, 48f, 206f, 68f, 7f, 0xFFF97316.toInt(), 0xFF9A3412.toInt())
        c.woodGrain(162f, 52f, 200f, 64f)
        // Receiver
        c.inkedRoundRect(82f, 31f, 148f, 62f, 6f, 0xFF94A3B8.toInt(), 0xFF334155.toInt())
        // Ejection port + orange shell accent
        c.inkedRoundRect(102f, 38f, 132f, 48f, 3f, 0xFFEF4444.toInt(), 0xFF7F1D1D.toInt(), 4f, sheen = false)
        // Brass bead sight
        c.drawCircle(234f, 28f, 4f, fillPaint(0xFFFACC15.toInt()))
        c.drawCircle(234f, 28f, 4f, inkPaint(3f))
    }

    private fun drawCaliber(c: Canvas) {
        // Heavy sniper stock with cheek rest
        val stock = Path().apply {
            moveTo(8f, 42f); lineTo(76f, 38f); lineTo(76f, 64f); lineTo(8f, 78f); close()
        }
        c.inkedPath(stock, 0xFFD97706.toInt(), 0xFF451A03.toInt(), 38f, 78f)
        c.inkedRoundRect(26f, 34f, 56f, 43f, 4f, 0xFFFACC15.toInt(), 0xFFB45309.toInt(), 4.5f)
        // Grip & heavy mag
        val grip = Path().apply {
            moveTo(82f, 58f); lineTo(98f, 58f); lineTo(86f, 92f); lineTo(70f, 88f); close()
        }
        c.inkedPath(grip, 0xFF334155.toInt(), 0xFF0F172A.toInt(), 58f, 92f)
        c.inkedRoundRect(114f, 58f, 142f, 86f, 4f, 0xFFFACC15.toInt(), 0xFF854D0E.toInt(), 5f)
        // Long fluted barrel + heavy muzzle brake
        c.inkedRoundRect(156f, 38f, 232f, 50f, 3f, 0xFFCBD5E1.toInt(), 0xFF334155.toInt(), 5.5f)
        c.inkedRoundRect(228f, 33f, 248f, 55f, 4f, 0xFFFACC15.toInt(), 0xFFB45309.toInt(), 5.5f)
        // Main receiver
        c.inkedRoundRect(72f, 33f, 162f, 62f, 6f, 0xFF475569.toInt(), 0xFF0F172A.toInt())
        // Huge brass-trimmed sniper scope
        c.inkedRoundRect(92f, 14f, 174f, 30f, 7f, 0xFF334155.toInt(), 0xFF0F172A.toInt(), 5.5f)
        c.inkedRoundRect(166f, 10f, 184f, 34f, 5f, 0xFFFACC15.toInt(), 0xFF92400E.toInt(), 5f)
        c.drawLine(179f, 15f, 179f, 29f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF38BDF8.toInt(); strokeWidth = 4f })
        // Scope rings
        c.drawRect(RectF(108f, 28f, 118f, 36f), fillPaint(INK))
        c.drawRect(RectF(146f, 28f, 156f, 36f), fillPaint(INK))
        // Bipod legs
        val bipod = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = INK; strokeWidth = 7f; strokeCap = Paint.Cap.ROUND }
        c.drawLine(196f, 50f, 184f, 82f, bipod)
        c.drawLine(204f, 50f, 218f, 82f, bipod)
    }

    private fun drawHeavyPistol(c: Canvas) {
        // Chunky angled grip
        val grip = Path().apply {
            moveTo(64f, 50f); lineTo(104f, 50f); lineTo(90f, 100f); lineTo(46f, 94f); close()
        }
        c.inkedPath(grip, 0xFF475569.toInt(), 0xFF0F172A.toInt(), 50f, 100f)
        // Trigger guard
        c.drawRoundRect(RectF(96f, 50f, 134f, 72f), 8f, 8f, inkPaint(6.5f))
        // Lower frame
        c.inkedRoundRect(62f, 40f, 198f, 58f, 5f, 0xFF94A3B8.toInt(), 0xFF334155.toInt())
        // Iconic brushed chrome top slide (Desert Eagle style)
        c.inkedRoundRect(56f, 18f, 206f, 45f, 6f, 0xFFF8FAFC.toInt(), 0xFF64748B.toInt())
        // Slide serrations
        val ser = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = INK; strokeWidth = 3.5f }
        c.drawLine(72f, 24f, 68f, 39f, ser)
        c.drawLine(82f, 24f, 78f, 39f, ser)
        c.drawLine(92f, 24f, 88f, 39f, ser)
        c.drawCircle(194f, 18f, 4f, fillPaint(0xFFEF4444.toInt()))
    }

    private fun drawMinigun(c: Canvas) {
        // Rear handle + top loop handle
        c.inkedRoundRect(16f, 24f, 66f, 42f, 7f, 0xFFA78BFA.toInt(), 0xFF4C1D95.toInt(), 5.5f)
        c.drawRoundRect(RectF(72f, 10f, 132f, 36f), 10f, 10f, inkPaint(8f))
        // Huge ammo drum under body
        c.inkedRoundRect(74f, 60f, 134f, 100f, 16f, 0xFFF59E0B.toInt(), 0xFF78350F.toInt())
        // Golden bullet belt feeding into drum
        c.drawLine(104f, 54f, 104f, 66f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFDE047.toInt(); strokeWidth = 10f })
        // 4 rotary barrels
        for (i in 0..3) {
            val y = 26f + i * 10f
            c.inkedRoundRect(130f, y, 244f, y + 9f, 3f, 0xFFCBD5E1.toInt(), 0xFF334155.toInt(), 4.5f, sheen = i == 0)
        }
        // Barrel clamps
        c.inkedRoundRect(174f, 22f, 190f, 70f, 4f, 0xFFA78BFA.toInt(), 0xFF4C1D95.toInt(), 5f)
        c.inkedRoundRect(220f, 22f, 234f, 70f, 4f, 0xFFA78BFA.toInt(), 0xFF4C1D95.toInt(), 5f)
        // Heavy motor drum body
        c.inkedRoundRect(48f, 24f, 140f, 68f, 12f, 0xFF64748B.toInt(), 0xFF1E293B.toInt())
        c.rivet(66f, 46f, 4f, 0xFFC4B5FD.toInt())
        c.rivet(118f, 46f, 4f, 0xFFC4B5FD.toInt())
    }

    private fun drawGrenadeLauncher(c: Canvas) {
        val stock = Path().apply {
            moveTo(14f, 44f); lineTo(76f, 40f); lineTo(76f, 64f); lineTo(14f, 76f); close()
        }
        c.inkedPath(stock, 0xFF4D7C0F.toInt(), 0xFF1A2E05.toInt(), 40f, 76f)
        val grip = Path().apply {
            moveTo(78f, 62f); lineTo(96f, 62f); lineTo(86f, 96f); lineTo(68f, 92f); close()
        }
        c.inkedPath(grip, 0xFF334155.toInt(), 0xFF0F172A.toInt(), 62f, 96f)
        // Wide stubby barrel
        c.inkedRoundRect(148f, 30f, 236f, 64f, 8f, 0xFF64748B.toInt(), 0xFF1E293B.toInt())
        c.inkedRoundRect(222f, 27f, 242f, 67f, 5f, 0xFF84CC16.toInt(), 0xFF365314.toInt(), 5.5f)
        // Revolving 6-shot cylinder drum
        c.inkedRoundRect(74f, 22f, 158f, 76f, 18f, 0xFFA3E635.toInt(), 0xFF365314.toInt())
        // Drum chambers
        c.drawCircle(102f, 49f, 9f, fillPaint(0xFFFACC15.toInt()))
        c.drawCircle(130f, 49f, 9f, fillPaint(0xFFFACC15.toInt()))
        c.drawCircle(102f, 49f, 9f, inkPaint(4f))
        c.drawCircle(130f, 49f, 9f, inkPaint(4f))
    }

    private fun drawRpg(c: Canvas) {
        // Rear exhaust cone
        val vent = Path().apply {
            moveTo(10f, 28f); lineTo(42f, 42f); lineTo(42f, 62f); lineTo(10f, 76f); close()
        }
        c.inkedPath(vent, 0xFF64748B.toInt(), 0xFF1E293B.toInt(), 28f, 76f)
        // Grip & trigger handle
        c.inkedRoundRect(92f, 60f, 114f, 94f, 5f, 0xFF92400E.toInt(), 0xFF451A03.toInt(), 5f)
        c.inkedRoundRect(156f, 60f, 174f, 88f, 5f, 0xFF334155.toInt(), 0xFF0F172A.toInt(), 5f)
        // Main military green launch tube
        c.inkedRoundRect(36f, 38f, 202f, 66f, 6f, 0xFF4ADE80.toInt(), 0xFF14532D.toInt())
        // Wood heat shield
        c.inkedRoundRect(82f, 35f, 148f, 69f, 7f, 0xFFD97706.toInt(), 0xFF78350F.toInt())
        c.woodGrain(88f, 42f, 142f, 62f)
        // Iconic pointed red/olive RPG warhead sticking out the front
        val warhead = Path().apply {
            moveTo(194f, 38f); lineTo(216f, 20f); lineTo(250f, 52f); lineTo(216f, 84f); lineTo(194f, 66f); close()
        }
        c.inkedPath(warhead, 0xFFEF4444.toInt(), 0xFF7F1D1D.toInt(), 20f, 84f)
        c.drawLine(216f, 26f, 240f, 50f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x88FFFFFF.toInt(); strokeWidth = 4f; strokeCap = Paint.Cap.ROUND })
    }

    private fun drawLaser(c: Canvas) {
        val stock = Path().apply {
            moveTo(14f, 40f); lineTo(76f, 36f); lineTo(76f, 64f); lineTo(14f, 76f); close()
        }
        c.inkedPath(stock, 0xFF0284C7.toInt(), 0xFF082F49.toInt(), 36f, 76f)
        val grip = Path().apply {
            moveTo(82f, 60f); lineTo(100f, 60f); lineTo(90f, 94f); lineTo(72f, 90f); close()
        }
        c.inkedPath(grip, 0xFF0E7490.toInt(), 0xFF083344.toInt(), 60f, 94f)
        // Twin plasma rails
        c.inkedRoundRect(160f, 28f, 242f, 42f, 5f, 0xFF67E8F9.toInt(), 0xFF0284C7.toInt(), 5f)
        c.inkedRoundRect(160f, 50f, 242f, 64f, 5f, 0xFF67E8F9.toInt(), 0xFF0284C7.toInt(), 5f)
        // Glowing plasma beam core between rails
        c.drawRoundRect(RectF(146f, 42f, 236f, 50f), 4f, 4f, fillPaint(0xFF22D3EE.toInt()))
        c.drawRoundRect(RectF(148f, 44f, 232f, 48f), 2f, 2f, fillPaint(0xFFFFFFFF.toInt()))
        // Sleek energy receiver
        c.inkedRoundRect(68f, 26f, 166f, 66f, 10f, 0xFF38BDF8.toInt(), 0xFF0C4A6E.toInt())
        // Glowing energy cell
        c.inkedRoundRect(92f, 34f, 138f, 58f, 7f, 0xFFFFFFFF.toInt(), 0xFF22D3EE.toInt(), 4f, sheen = false)
    }

    private fun drawFlamethrower(c: Canvas) {
        // Rear grip + fuel tank slung underneath
        c.inkedRoundRect(46f, 60f, 66f, 94f, 5f, 0xFF475569.toInt(), 0xFF0F172A.toInt(), 5f)
        c.inkedRoundRect(82f, 54f, 164f, 94f, 18f, 0xFFF97316.toInt(), 0xFF991B1B.toInt())
        c.drawRoundRect(RectF(96f, 66f, 150f, 74f), 4f, 4f, fillPaint(0xFFFDE047.toInt()))
        // Main heavy body
        c.inkedRoundRect(34f, 28f, 182f, 62f, 9f, 0xFFEF4444.toInt(), 0xFF7F1D1D.toInt())
        // Long nozzle + wide burner cone
        c.inkedRoundRect(178f, 34f, 224f, 54f, 4f, 0xFF94A3B8.toInt(), 0xFF334155.toInt(), 5f)
        val nozzle = Path().apply {
            moveTo(218f, 30f); lineTo(240f, 26f); lineTo(240f, 62f); lineTo(218f, 58f); close()
        }
        c.inkedPath(nozzle, 0xFFFACC15.toInt(), 0xFFB45309.toInt(), 26f, 62f, 5.5f)
        // Pilot flame tip
        c.drawCircle(244f, 44f, 8f, fillPaint(0xFFFB923C.toInt()))
        c.drawCircle(244f, 44f, 4f, fillPaint(0xFFFEF08A.toInt()))
        c.rivet(54f, 44f, 4f, 0xFFFDE047.toInt())
    }

    private fun drawBow(c: Canvas) {
        // Bowstring
        val stringP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFE2E8F0.toInt(); strokeWidth = 4f; strokeCap = Paint.Cap.ROUND
        }
        c.drawLine(82f, 14f, 48f, 56f, stringP)
        c.drawLine(48f, 56f, 82f, 98f, stringP)
        // Curved golden-wood limbs
        val limb = Path().apply {
            moveTo(82f, 12f)
            quadTo(148f, 28f, 152f, 56f)
            quadTo(148f, 84f, 82f, 100f)
            lineTo(74f, 92f)
            quadTo(132f, 78f, 134f, 56f)
            quadTo(132f, 34f, 74f, 20f)
            close()
        }
        c.inkedPath(limb, 0xFFFBBF24.toInt(), 0xFF92400E.toInt(), 12f, 100f)
        // Leather grip wrap
        c.inkedRoundRect(130f, 42f, 156f, 70f, 6f, 0xFFB45309.toInt(), 0xFF451A03.toInt(), 5f)
        // Nocked arrow pointing right
        c.inkedRoundRect(46f, 51f, 214f, 61f, 3f, 0xFFFDE68A.toInt(), 0xFFB45309.toInt(), 4.5f, sheen = false)
        // Steel arrowhead
        val tip = Path().apply {
            moveTo(208f, 40f); lineTo(246f, 56f); lineTo(208f, 72f); close()
        }
        c.inkedPath(tip, 0xFFFFFFFF.toInt(), 0xFF64748B.toInt(), 40f, 72f, 5f)
        // Red fletching feathers
        val feather = Path().apply {
            moveTo(30f, 42f); lineTo(62f, 51f); lineTo(62f, 61f); lineTo(30f, 70f); lineTo(42f, 56f); close()
        }
        c.inkedPath(feather, 0xFFEF4444.toInt(), 0xFF991B1B.toInt(), 42f, 70f, 4.5f)
    }

    private fun drawSwordBlade(c: Canvas) {
        // Pommel & leather grip
        c.drawCircle(24f, 56f, 11f, fillPaint(0xFFFACC15.toInt()))
        c.drawCircle(24f, 56f, 11f, inkPaint(5.5f))
        c.inkedRoundRect(30f, 46f, 76f, 66f, 5f, 0xFFB45309.toInt(), 0xFF451A03.toInt())
        // Swept energy blade
        val blade = Path().apply {
            moveTo(86f, 36f); lineTo(212f, 38f); lineTo(248f, 56f)
            lineTo(212f, 74f); lineTo(86f, 76f); close()
        }
        c.inkedPath(blade, 0xFFE0F2FE.toInt(), 0xFF0284C7.toInt(), 36f, 76f)
        // Bright inner fuller glow
        c.drawRoundRect(RectF(96f, 50f, 224f, 62f), 5f, 5f, fillPaint(0xFFFFFFFF.toInt()))
        // Ornate golden crossguard
        c.inkedRoundRect(70f, 22f, 92f, 90f, 8f, 0xFFFDE047.toInt(), 0xFFB45309.toInt())
    }

    private fun drawWarHammer(c: Canvas) {
        // Long steel/wood shaft
        c.inkedRoundRect(16f, 47f, 186f, 65f, 6f, 0xFFD97706.toInt(), 0xFF78350F.toInt())
        c.inkedRoundRect(12f, 43f, 34f, 69f, 5f, 0xFF94A3B8.toInt(), 0xFF334155.toInt(), 5f)
        // Massive heavy forged hammer head
        c.inkedRoundRect(164f, 14f, 238f, 98f, 12f, 0xFFCBD5E1.toInt(), 0xFF334155.toInt(), 6.5f)
        // Golden impact plates
        c.inkedRoundRect(156f, 22f, 174f, 90f, 5f, 0xFFFDE047.toInt(), 0xFFB45309.toInt(), 5f)
        c.inkedRoundRect(228f, 22f, 246f, 90f, 5f, 0xFFFDE047.toInt(), 0xFFB45309.toInt(), 5f)
        c.rivet(201f, 36f, 5f, 0xFFFACC15.toInt())
        c.rivet(201f, 76f, 5f, 0xFFFACC15.toInt())
    }

    private fun drawElementStaff(c: Canvas) {
        // Polished violet staff shaft
        c.inkedRoundRect(16f, 48f, 198f, 64f, 7f, 0xFFD97706.toInt(), 0xFF78350F.toInt())
        // Ornate golden cradle claws
        val cradle = Path().apply {
            moveTo(176f, 48f); quadTo(194f, 16f, 226f, 20f); lineTo(202f, 48f)
            lineTo(226f, 92f); quadTo(194f, 96f, 176f, 64f); close()
        }
        c.inkedPath(cradle, 0xFFFDE047.toInt(), 0xFFB45309.toInt(), 16f, 96f, 5.5f)
        // Glowing elemental crystal orb
        c.drawCircle(216f, 56f, 26f, fillPaint(0x44C084FC))
        c.drawCircle(216f, 56f, 19f, gradPaint(216f, 37f, 216f, 75f, 0xFFF0ABFC.toInt(), 0xFF7E22CE.toInt()))
        c.drawCircle(210f, 49f, 6f, fillPaint(0xFFFFFFFF.toInt()))
        c.drawCircle(216f, 56f, 19f, inkPaint(5.5f))
    }

    private fun drawPlasmaShotgun(c: Canvas) {
        val stock = Path().apply {
            moveTo(14f, 44f); lineTo(82f, 38f); lineTo(82f, 64f); lineTo(14f, 76f); close()
        }
        c.inkedPath(stock, 0xFF1E3A8A.toInt(), 0xFF020617.toInt(), 38f, 76f)
        c.inkedRoundRect(142f, 28f, 240f, 46f, 5f, 0xFF38BDF8.toInt(), 0xFF0C4A6E.toInt())
        c.inkedRoundRect(142f, 46f, 232f, 62f, 5f, 0xFF64748B.toInt(), 0xFF1E293B.toInt())
        // Glowing plasma pump
        c.inkedRoundRect(156f, 50f, 206f, 70f, 7f, 0xFF7DD3FC.toInt(), 0xFF0284C7.toInt())
        // Receiver
        c.inkedRoundRect(74f, 28f, 152f, 64f, 8f, 0xFF475569.toInt(), 0xFF0F172A.toInt())
        c.drawRoundRect(RectF(94f, 38f, 134f, 52f), 5f, 5f, fillPaint(0xFF22D3EE.toInt()))
    }

    private fun drawFrostCannon(c: Canvas) {
        c.inkedRoundRect(30f, 56f, 54f, 92f, 6f, 0xFF0369A1.toInt(), 0xFF082F49.toInt(), 5f)
        // Cryo tank
        c.inkedRoundRect(82f, 54f, 158f, 90f, 16f, 0xFFE0F2FE.toInt(), 0xFF0284C7.toInt())
        // Main heavy cryo barrel
        c.inkedRoundRect(26f, 26f, 212f, 64f, 10f, 0xFF7DD3FC.toInt(), 0xFF0369A1.toInt())
        // Flared ice horn muzzle
        val horn = Path().apply {
            moveTo(206f, 24f); lineTo(242f, 16f); lineTo(242f, 74f); lineTo(206f, 66f); close()
        }
        c.inkedPath(horn, 0xFFE0F2FE.toInt(), 0xFF0284C7.toInt(), 16f, 74f)
        c.drawLine(230f, 28f, 230f, 62f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFFFFFF.toInt(); strokeWidth = 4f })
    }

    private fun drawTeslaCoil(c: Canvas) {
        val grip = Path().apply {
            moveTo(48f, 58f); lineTo(72f, 58f); lineTo(60f, 96f); lineTo(40f, 92f); close()
        }
        c.inkedPath(grip, 0xFF334155.toInt(), 0xFF0F172A.toInt(), 58f, 96f)
        // Body
        c.inkedRoundRect(32f, 36f, 198f, 66f, 8f, 0xFF475569.toInt(), 0xFF0F172A.toInt())
        // Iconic glowing brass/yellow tesla rings
        for (i in 0..3) {
            val rx = 98f + i * 24f
            c.inkedRoundRect(rx, 24f, rx + 14f, 78f, 6f, 0xFFFDE047.toInt(), 0xFFB45309.toInt(), 5f)
        }
        // Electric sphere emitter
        c.drawCircle(222f, 51f, 22f, fillPaint(0x55FACC15))
        c.drawCircle(222f, 51f, 15f, fillPaint(0xFFFEF08A.toInt()))
        c.drawCircle(217f, 46f, 5f, fillPaint(0xFFFFFFFF.toInt()))
        c.drawCircle(222f, 51f, 15f, inkPaint(5f))
    }

    private fun drawDualKatana(c: Canvas) {
        // Second crossed katana underneath (rose gold / sakura steel)
        c.save()
        c.rotate(10f, 128f, 56f)
        c.inkedRoundRect(20f, 54f, 74f, 68f, 4f, 0xFF881337.toInt(), 0xFF4C0519.toInt(), 5f)
        val b2 = Path().apply {
            moveTo(76f, 53f); lineTo(226f, 50f); lineTo(246f, 59f); lineTo(226f, 66f); lineTo(76f, 67f); close()
        }
        c.inkedPath(b2, 0xFFFCE7F3.toInt(), 0xFFDB2777.toInt(), 50f, 67f, 5f)
        c.restore()

        // Primary katana on top (crisp bright steel with pink edge)
        c.save()
        c.rotate(-10f, 128f, 56f)
        c.inkedRoundRect(20f, 42f, 76f, 56f, 4f, 0xFF1E293B.toInt(), 0xFF020617.toInt(), 5f)
        val b1 = Path().apply {
            moveTo(78f, 40f); lineTo(226f, 36f); lineTo(248f, 46f); lineTo(226f, 56f); lineTo(78f, 56f); close()
        }
        c.inkedPath(b1, 0xFFFFFFFF.toInt(), 0xFFF472B6.toInt(), 36f, 56f, 5.5f)
        c.inkedRoundRect(70f, 32f, 84f, 66f, 4f, 0xFFFDE047.toInt(), 0xFFB45309.toInt(), 4.5f)
        c.restore()
    }

    private fun drawClusterMortar(c: Canvas) {
        // Rear support handle
        c.inkedRoundRect(18f, 52f, 60f, 68f, 6f, 0xFF475569.toInt(), 0xFF0F172A.toInt(), 5f)
        c.inkedRoundRect(68f, 64f, 90f, 98f, 5f, 0xFF78350F.toInt(), 0xFF451A03.toInt(), 5f)
        // Wide orange-black artillery tube
        c.inkedRoundRect(46f, 20f, 208f, 74f, 14f, 0xFFFB923C.toInt(), 0xFF7C2D12.toInt(), 6.5f)
        // Hazard stripe band
        c.inkedRoundRect(128f, 20f, 152f, 74f, 3f, 0xFFFACC15.toInt(), 0xFFB45309.toInt(), 5f, sheen = false)
        // Flared muzzle collar
        c.inkedRoundRect(198f, 14f, 226f, 80f, 8f, 0xFF475569.toInt(), 0xFF0F172A.toInt())
        // Peeking heavy cluster bomb inside muzzle
        c.drawCircle(228f, 47f, 17f, fillPaint(0xFFEF4444.toInt()))
        c.drawCircle(228f, 47f, 17f, inkPaint(5f))
        c.drawCircle(222f, 41f, 5f, fillPaint(0xFFFDE047.toInt()))
    }

    private fun drawRailgun(c: Canvas) {
        val stock = Path().apply {
            moveTo(10f, 42f); lineTo(74f, 38f); lineTo(74f, 66f); lineTo(10f, 80f); close()
        }
        c.inkedPath(stock, 0xFF1E293B.toInt(), 0xFF020617.toInt(), 38f, 80f)
        // Twin super-long electromagnetic rails
        c.inkedRoundRect(118f, 24f, 248f, 40f, 4f, 0xFF94A3B8.toInt(), 0xFF0F172A.toInt(), 5.5f)
        c.inkedRoundRect(118f, 54f, 248f, 70f, 4f, 0xFF94A3B8.toInt(), 0xFF0F172A.toInt(), 5.5f)
        // Brilliant cyan electromagnetic plasma channel
        c.drawRoundRect(RectF(108f, 40f, 244f, 54f), 4f, 4f, fillPaint(0xFF22D3EE.toInt()))
        c.drawRoundRect(RectF(112f, 44f, 240f, 50f), 2f, 2f, fillPaint(0xFFFFFFFF.toInt()))
        // Main heavy core chassis
        c.inkedRoundRect(66f, 26f, 146f, 70f, 9f, 0xFF0891B2.toInt(), 0xFF082F49.toInt())
        // High-tech rail scope
        c.inkedRoundRect(82f, 10f, 154f, 26f, 6f, 0xFF334155.toInt(), 0xFF020617.toInt(), 5f)
        c.drawCircle(146f, 18f, 4f, fillPaint(0xFF22D3EE.toInt()))
        // Glowing power coils along rail
        for (i in 0..2) {
            val x = 162f + i * 26f
            c.drawRoundRect(RectF(x, 22f, x + 8f, 72f), 2f, 2f, fillPaint(0xFF67E8F9.toInt()))
        }
    }
}
