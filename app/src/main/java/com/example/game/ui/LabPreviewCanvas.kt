package com.example.game.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.game.model.CustomLabHero
import com.example.game.model.CustomLabWeapon
import com.example.game.model.HatStyle
import com.example.game.model.HybridArchetype
import com.example.game.model.LabAttachment
import com.example.game.model.LabBarrelPart
import com.example.game.model.LabFireStyle
import com.example.game.model.LabMagPart
import com.example.game.model.LabMuzzlePart
import com.example.game.model.LabOpticPart
import com.example.game.model.LabReceiverPart
import com.example.game.model.LabStockPart
import com.example.game.model.LabWeaponShape
import androidx.compose.runtime.remember
import androidx.compose.ui.draw.alpha
import com.example.game.model.WeaponPartsAssembly
import com.example.game.model.WeaponType
import com.example.ui.theme.LobbyBgDeep
import com.example.ui.theme.LobbySurfaceCard

/**
 * Shared tactical vector renderer used by BOTH the Lab preview box and in-game held weapon
 * in GameCanvas. Uses normalized coordinates (0..1) so every silhouette looks like a real
 * detailed firearm/blade/hammer rather than stacked neon bars.
 */
fun DrawScope.drawDetailedLabWeapon(
    weapon: CustomLabWeapon,
    left: Float,
    top: Float,
    width: Float,
    height: Float,
    facingRight: Boolean = true,
    showDetails: Boolean = true,
    muzzleFlash: Boolean = false
) {
    fun px(nx: Float): Float = left + (if (facingRight) nx else 1f - nx) * width
    fun py(ny: Float): Float = top + ny * height
    fun pt(nx: Float, ny: Float): Offset = Offset(px(nx), py(ny))
    fun poly(vararg coords: Float): Path {
        val p = Path()
        if (coords.size >= 2) {
            p.moveTo(px(coords[0]), py(coords[1]))
            var i = 2
            while (i + 1 < coords.size) {
                p.lineTo(px(coords[i]), py(coords[i + 1]))
                i += 2
            }
            p.close()
        }
        return p
    }

    val outline = Color(0xFF090D16)
    val steelDark = Color(0xFF1E293B)
    val steelMid = Color(0xFF334155)
    val steelLight = Color(0xFF64748B)
    val steelHighlight = Color(0xFFCBD5E1)
    val gripDark = Color(0xFF171C24)

    val cPrimary = Color(weapon.primaryColorArgb)
    val cSecondary = Color(weapon.secondaryColorArgb)
    val cGlow = Color(weapon.glowColorArgb)
    val strokeW = (if (showDetails) 2.2f else 0.9f).coerceAtLeast(0.75f)
    val edge = Stroke(width = strokeW, join = StrokeJoin.Round, cap = StrokeCap.Round)

    fun fillAndStroke(path: Path, fill: Color) {
        drawPath(path, fill)
        drawPath(path, outline, style = edge)
    }

    fun drawMuzzleFlame(nx: Float, ny: Float) {
        if (!muzzleFlash) return
        val mx = px(nx)
        val my = py(ny)
        drawCircle(cGlow.copy(alpha = 0.55f), radius = height * 0.28f, center = Offset(mx, my))
        val burst = Path().apply {
            val d = if (facingRight) 1f else -1f
            moveTo(mx, my - height * 0.14f)
            lineTo(mx + d * width * 0.08f, my)
            lineTo(mx, my + height * 0.14f)
            lineTo(mx - d * width * 0.02f, my)
            close()
        }
        drawPath(burst, Color.White)
    }

    val modularParts = weapon.parts
    if (modularParts != null) {
        // 1. STOCK
        when (modularParts.stock) {
            LabStockPart.TACTICAL -> {
                fillAndStroke(poly(0.03f, 0.37f, 0.25f, 0.36f, 0.25f, 0.54f, 0.06f, 0.64f, 0.03f, 0.60f), steelDark)
                fillAndStroke(poly(0.02f, 0.37f, 0.055f, 0.37f, 0.055f, 0.62f, 0.02f, 0.60f), gripDark)
            }
            LabStockPart.FOLDING -> {
                fillAndStroke(poly(0.05f, 0.38f, 0.24f, 0.39f, 0.24f, 0.44f, 0.05f, 0.44f), steelMid)
                fillAndStroke(poly(0.05f, 0.52f, 0.24f, 0.48f, 0.24f, 0.53f, 0.05f, 0.57f), steelDark)
                fillAndStroke(poly(0.03f, 0.36f, 0.07f, 0.36f, 0.07f, 0.59f, 0.03f, 0.59f), gripDark)
            }
            LabStockPart.SNIPER_HEAVY -> {
                fillAndStroke(poly(0.01f, 0.34f, 0.27f, 0.34f, 0.27f, 0.58f, 0.04f, 0.68f, 0.01f, 0.64f), steelMid)
                fillAndStroke(poly(0.09f, 0.30f, 0.21f, 0.30f, 0.21f, 0.36f, 0.09f, 0.36f), cPrimary)
                fillAndStroke(poly(0.005f, 0.34f, 0.04f, 0.34f, 0.04f, 0.66f, 0.005f, 0.64f), gripDark)
            }
            LabStockPart.SKELETON -> {
                drawLine(steelLight, pt(0.04f, 0.39f), pt(0.24f, 0.39f), strokeWidth = strokeW * 1.3f)
                drawLine(steelLight, pt(0.04f, 0.58f), pt(0.24f, 0.50f), strokeWidth = strokeW * 1.3f)
                fillAndStroke(poly(0.03f, 0.36f, 0.065f, 0.36f, 0.065f, 0.61f, 0.03f, 0.61f), gripDark)
            }
            LabStockPart.NONE -> {
                // Compact pistol back-plate
                fillAndStroke(poly(0.19f, 0.34f, 0.24f, 0.34f, 0.24f, 0.55f, 0.19f, 0.55f), steelDark)
            }
        }

        // Pistol grip (except pure blade hilt)
        if (modularParts.receiver != LabReceiverPart.BLADE_HILT) {
            fillAndStroke(poly(0.27f, 0.53f, 0.35f, 0.53f, 0.30f, 0.80f, 0.22f, 0.78f), gripDark)
        }

        // 2. MAGAZINE
        if (modularParts.receiver != LabReceiverPart.BLADE_HILT) {
            when (modularParts.mag) {
                LabMagPart.CURVED_30 -> {
                    fillAndStroke(poly(0.42f, 0.53f, 0.50f, 0.53f, 0.53f, 0.79f, 0.44f, 0.78f), steelMid)
                    if (showDetails) drawLine(cPrimary, pt(0.45f, 0.63f), pt(0.51f, 0.64f), strokeWidth = strokeW)
                }
                LabMagPart.DRUM_HEAVY -> {
                    val cx = px(0.47f)
                    val cy = py(0.68f)
                    val rad = height * 0.19f
                    drawCircle(steelMid, radius = rad, center = Offset(cx, cy))
                    drawCircle(outline, radius = rad, center = Offset(cx, cy), style = edge)
                    drawCircle(cGlow, radius = rad * 0.48f, center = Offset(cx, cy))
                }
                LabMagPart.EXTENDED -> {
                    fillAndStroke(poly(0.42f, 0.53f, 0.50f, 0.53f, 0.56f, 0.92f, 0.46f, 0.90f), steelMid)
                    if (showDetails) drawLine(cSecondary, pt(0.45f, 0.66f), pt(0.53f, 0.78f), strokeWidth = strokeW * 1.1f)
                }
                LabMagPart.ENERGY_CELL -> {
                    fillAndStroke(poly(0.40f, 0.53f, 0.54f, 0.53f, 0.54f, 0.76f, 0.40f, 0.76f), steelDark)
                    drawRoundRect(
                        color = cGlow,
                        topLeft = Offset(minOf(px(0.425f), px(0.515f)), py(0.58f)),
                        size = Size(kotlin.math.abs(px(0.515f) - px(0.425f)), height * 0.13f),
                        cornerRadius = CornerRadius(3f, 3f)
                    )
                }
                LabMagPart.NONE -> {}
            }
        }

        // 3. RECEIVER
        when (modularParts.receiver) {
            LabReceiverPart.ASSAULT -> {
                fillAndStroke(poly(0.23f, 0.43f, 0.60f, 0.43f, 0.60f, 0.56f, 0.23f, 0.56f), steelDark)
                fillAndStroke(poly(0.23f, 0.30f, 0.62f, 0.30f, 0.63f, 0.44f, 0.23f, 0.44f), steelMid)
                fillAndStroke(poly(0.28f, 0.34f, 0.57f, 0.34f, 0.57f, 0.42f, 0.28f, 0.42f), cPrimary.copy(alpha = 0.88f))
            }
            LabReceiverPart.BULLPUP -> {
                fillAndStroke(poly(0.18f, 0.30f, 0.58f, 0.30f, 0.62f, 0.56f, 0.18f, 0.56f), steelMid)
                fillAndStroke(poly(0.22f, 0.36f, 0.54f, 0.36f, 0.54f, 0.46f, 0.22f, 0.46f), cPrimary)
            }
            LabReceiverPart.HEAVY_CANNON -> {
                fillAndStroke(poly(0.20f, 0.25f, 0.67f, 0.25f, 0.70f, 0.35f, 0.70f, 0.57f, 0.66f, 0.61f, 0.20f, 0.61f), steelMid)
                fillAndStroke(poly(0.24f, 0.30f, 0.62f, 0.30f, 0.62f, 0.42f, 0.24f, 0.42f), cPrimary)
                if (showDetails) {
                    drawLine(cGlow, pt(0.30f, 0.50f), pt(0.60f, 0.50f), strokeWidth = strokeW * 1.4f)
                }
            }
            LabReceiverPart.TWIN_CORE -> {
                fillAndStroke(poly(0.21f, 0.26f, 0.62f, 0.26f, 0.62f, 0.58f, 0.21f, 0.58f), steelDark)
                fillAndStroke(poly(0.26f, 0.28f, 0.60f, 0.28f, 0.60f, 0.38f, 0.26f, 0.38f), cPrimary)
                fillAndStroke(poly(0.26f, 0.46f, 0.60f, 0.46f, 0.60f, 0.56f, 0.26f, 0.56f), cSecondary)
                drawLine(cGlow, pt(0.30f, 0.42f), pt(0.60f, 0.42f), strokeWidth = strokeW * 1.4f)
            }
            LabReceiverPart.BLADE_HILT -> {
                fillAndStroke(poly(0.18f, 0.43f, 0.40f, 0.43f, 0.40f, 0.55f, 0.18f, 0.55f), gripDark)
                fillAndStroke(poly(0.39f, 0.26f, 0.46f, 0.26f, 0.46f, 0.72f, 0.39f, 0.72f), steelDark)
                drawLine(cGlow, pt(0.425f, 0.30f), pt(0.425f, 0.68f), strokeWidth = strokeW * 1.2f)
            }
        }

        // 4. BARREL
        val barrelStart = if (modularParts.receiver == LabReceiverPart.BLADE_HILT) 0.45f else 0.60f
        val barrelEnd: Float
        val barrelMidY = if (modularParts.receiver == LabReceiverPart.BLADE_HILT) 0.49f else 0.41f
        when (modularParts.barrel) {
            LabBarrelPart.CARBINE -> {
                barrelEnd = 0.86f
                fillAndStroke(poly(barrelStart, 0.32f, 0.76f, 0.33f, 0.76f, 0.49f, barrelStart, 0.50f), steelDark)
                fillAndStroke(poly(0.75f, 0.37f, barrelEnd, 0.37f, barrelEnd, 0.44f, 0.75f, 0.44f), steelLight)
            }
            LabBarrelPart.LONG_RAIL -> {
                barrelEnd = 0.91f
                fillAndStroke(poly(barrelStart, 0.31f, barrelEnd, 0.34f, barrelEnd, 0.39f, barrelStart, 0.39f), steelMid)
                fillAndStroke(poly(barrelStart, 0.43f, barrelEnd, 0.43f, barrelEnd, 0.48f, barrelStart, 0.50f), steelMid)
                drawLine(cGlow, pt(barrelStart + 0.02f, 0.41f), pt(barrelEnd - 0.01f, 0.41f), strokeWidth = strokeW * 1.25f)
            }
            LabBarrelPart.SHORT_SMG -> {
                barrelEnd = 0.78f
                fillAndStroke(poly(barrelStart, 0.34f, barrelEnd, 0.34f, barrelEnd, 0.47f, barrelStart, 0.47f), steelDark)
                drawLine(cSecondary, pt(barrelStart + 0.03f, 0.405f), pt(barrelEnd - 0.02f, 0.405f), strokeWidth = strokeW)
            }
            LabBarrelPart.HEAVY_PLASMA -> {
                barrelEnd = 0.88f
                fillAndStroke(poly(barrelStart, 0.30f, barrelEnd, 0.32f, barrelEnd, 0.52f, barrelStart, 0.54f), steelDark)
                fillAndStroke(poly(0.66f, 0.35f, 0.82f, 0.35f, 0.82f, 0.48f, 0.66f, 0.48f), cGlow)
            }
            LabBarrelPart.ENERGY_BLADE -> {
                barrelEnd = 0.96f
                fillAndStroke(poly(barrelStart, 0.40f, 0.86f, 0.35f, barrelEnd, 0.45f, 0.87f, 0.56f, barrelStart, 0.55f), steelLight)
                drawPath(
                    poly(barrelStart + 0.01f, 0.50f, 0.87f, 0.50f, barrelEnd, 0.455f, 0.88f, 0.56f, barrelStart + 0.01f, 0.56f),
                    Brush.horizontalGradient(listOf(cPrimary, cGlow), startX = px(barrelStart), endX = px(barrelEnd))
                )
            }
        }

        // 5. OPTIC (on firearms)
        if (modularParts.receiver != LabReceiverPart.BLADE_HILT) {
            when (modularParts.optic) {
                LabOpticPart.IRON -> {
                    fillAndStroke(poly(0.28f, 0.23f, 0.32f, 0.23f, 0.32f, 0.31f, 0.28f, 0.31f), steelDark)
                    fillAndStroke(poly(barrelEnd - 0.06f, 0.26f, barrelEnd - 0.03f, 0.26f, barrelEnd - 0.03f, 0.37f, barrelEnd - 0.06f, 0.37f), steelDark)
                }
                LabOpticPart.RED_DOT -> {
                    fillAndStroke(poly(0.36f, 0.19f, 0.50f, 0.19f, 0.50f, 0.30f, 0.36f, 0.30f), steelDark)
                    drawCircle(cGlow, radius = (height * 0.045f).coerceAtLeast(1.4f), center = pt(0.43f, 0.24f))
                }
                LabOpticPart.ACOG_SCOPE -> {
                    fillAndStroke(poly(0.34f, 0.17f, 0.56f, 0.15f, 0.56f, 0.29f, 0.34f, 0.28f), steelDark)
                    drawLine(cGlow, pt(0.555f, 0.165f), pt(0.555f, 0.275f), strokeWidth = strokeW * 1.1f)
                }
                LabOpticPart.SNIPER_SCOPE -> {
                    fillAndStroke(poly(0.35f, 0.21f, 0.39f, 0.21f, 0.39f, 0.31f, 0.35f, 0.31f), steelDark)
                    fillAndStroke(poly(0.51f, 0.21f, 0.55f, 0.21f, 0.55f, 0.31f, 0.51f, 0.31f), steelDark)
                    fillAndStroke(poly(0.28f, 0.12f, 0.35f, 0.15f, 0.62f, 0.15f, 0.69f, 0.10f, 0.69f, 0.26f, 0.62f, 0.22f, 0.35f, 0.22f, 0.28f, 0.25f), steelDark)
                    drawLine(cGlow, pt(0.685f, 0.115f), pt(0.685f, 0.245f), strokeWidth = strokeW * 1.2f)
                }
            }
        }

        // 6. MUZZLE
        if (modularParts.barrel != LabBarrelPart.ENERGY_BLADE) {
            when (modularParts.muzzle) {
                LabMuzzlePart.STANDARD -> {
                    fillAndStroke(poly(barrelEnd - 0.01f, barrelMidY - 0.05f, (barrelEnd + 0.04f).coerceAtMost(0.98f), barrelMidY - 0.05f, (barrelEnd + 0.04f).coerceAtMost(0.98f), barrelMidY + 0.05f, barrelEnd - 0.01f, barrelMidY + 0.05f), steelDark)
                }
                LabMuzzlePart.SILENCER -> {
                    val mEnd = (barrelEnd + 0.10f).coerceAtMost(0.985f)
                    fillAndStroke(poly(barrelEnd - 0.01f, barrelMidY - 0.06f, mEnd, barrelMidY - 0.06f, mEnd, barrelMidY + 0.06f, barrelEnd - 0.01f, barrelMidY + 0.06f), gripDark)
                    if (showDetails) drawLine(steelHighlight.copy(alpha = 0.5f), pt(barrelEnd + 0.03f, barrelMidY - 0.05f), pt(barrelEnd + 0.03f, barrelMidY + 0.05f), strokeWidth = 1.2f)
                }
                LabMuzzlePart.COMPENSATOR -> {
                    val mEnd = (barrelEnd + 0.07f).coerceAtMost(0.98f)
                    fillAndStroke(poly(barrelEnd - 0.01f, barrelMidY - 0.065f, mEnd, barrelMidY - 0.065f, mEnd, barrelMidY + 0.065f, barrelEnd - 0.01f, barrelMidY + 0.065f), steelMid)
                    if (showDetails) drawLine(cGlow, pt(barrelEnd + 0.025f, barrelMidY - 0.05f), pt(barrelEnd + 0.025f, barrelMidY + 0.05f), strokeWidth = strokeW)
                }
                LabMuzzlePart.LAUNCHER_TIP -> {
                    val mEnd = (barrelEnd + 0.08f).coerceAtMost(0.98f)
                    fillAndStroke(poly(barrelEnd - 0.02f, barrelMidY - 0.11f, mEnd, barrelMidY - 0.11f, mEnd, barrelMidY + 0.11f, barrelEnd - 0.02f, barrelMidY + 0.11f), cSecondary)
                    drawCircle(cGlow, radius = (height * 0.07f).coerceAtLeast(1.6f), center = pt(mEnd - 0.02f, barrelMidY))
                }
                LabMuzzlePart.BAYONET_TIP -> {
                    fillAndStroke(poly(barrelEnd - 0.08f, barrelMidY + 0.06f, (barrelEnd + 0.09f).coerceAtMost(0.99f), barrelMidY + 0.10f, (barrelEnd + 0.12f).coerceAtMost(0.995f), barrelMidY + 0.15f, barrelEnd - 0.08f, barrelMidY + 0.13f), steelHighlight)
                }
            }
        }
        drawMuzzleFlame(0.985f, barrelMidY)
        return
    }

    when (weapon.shape) {
        LabWeaponShape.PULSE_RIFLE -> {
            // Buttstock
            fillAndStroke(
                poly(0.03f, 0.38f, 0.25f, 0.36f, 0.25f, 0.54f, 0.07f, 0.63f, 0.03f, 0.61f),
                steelDark
            )
            // Recoil pad
            fillAndStroke(
                poly(0.02f, 0.38f, 0.055f, 0.38f, 0.055f, 0.62f, 0.02f, 0.61f),
                gripDark
            )
            // Angled pistol grip
            fillAndStroke(
                poly(0.28f, 0.54f, 0.36f, 0.54f, 0.31f, 0.80f, 0.23f, 0.78f),
                gripDark
            )
            // Trigger guard + trigger
            drawPath(
                poly(0.35f, 0.54f, 0.43f, 0.54f, 0.41f, 0.64f, 0.34f, 0.64f),
                steelDark,
                style = Stroke(width = strokeW * 0.85f)
            )
            // Magazine (curved AK/tactical mag, larger if EXTENDED_MAG)
            val magBot = if (LabAttachment.EXTENDED_MAG in weapon.attachments) 0.90f else 0.79f
            val magEndX = if (LabAttachment.EXTENDED_MAG in weapon.attachments) 0.54f else 0.52f
            fillAndStroke(
                poly(0.42f, 0.53f, 0.50f, 0.53f, magEndX, magBot, magEndX - 0.085f, magBot - 0.02f),
                steelMid
            )
            // Accent stripe on magazine
            if (showDetails) {
                drawLine(cPrimary, pt(0.44f, 0.63f), pt(0.50f, 0.64f), strokeWidth = strokeW * 1.1f)
            }
            // Lower receiver
            fillAndStroke(
                poly(0.23f, 0.44f, 0.60f, 0.44f, 0.60f, 0.56f, 0.23f, 0.56f),
                steelDark
            )
            // Upper receiver (sculpted beveled top)
            fillAndStroke(
                poly(0.24f, 0.30f, 0.61f, 0.30f, 0.63f, 0.45f, 0.24f, 0.45f),
                steelMid
            )
            // Colored tactical accent shroud panel
            fillAndStroke(
                poly(0.29f, 0.34f, 0.58f, 0.34f, 0.58f, 0.42f, 0.29f, 0.42f),
                cPrimary.copy(alpha = 0.85f)
            )
            // Ejection port + metallic top sheen
            if (showDetails) {
                drawPath(poly(0.38f, 0.35f, 0.48f, 0.35f, 0.48f, 0.40f, 0.38f, 0.40f), outline)
                drawLine(steelHighlight.copy(alpha = 0.7f), pt(0.25f, 0.32f), pt(0.60f, 0.32f), strokeWidth = strokeW * 0.7f)
            }
            // Vented handguard
            fillAndStroke(
                poly(0.60f, 0.32f, 0.79f, 0.33f, 0.79f, 0.50f, 0.60f, 0.52f),
                steelDark
            )
            if (showDetails) {
                for (vx in listOf(0.64f, 0.69f, 0.74f)) {
                    drawLine(cGlow, pt(vx, 0.39f), pt(vx + 0.02f, 0.39f), strokeWidth = strokeW * 1.15f)
                    drawLine(steelLight, pt(vx, 0.44f), pt(vx + 0.02f, 0.44f), strokeWidth = strokeW * 0.8f)
                }
            }
            // Extended metal barrel
            fillAndStroke(
                poly(0.79f, 0.365f, 0.90f, 0.365f, 0.90f, 0.435f, 0.79f, 0.435f),
                steelLight
            )
            // Gas tube above barrel
            drawLine(steelDark, pt(0.60f, 0.32f), pt(0.84f, 0.32f), strokeWidth = strokeW * 1.1f)
            // Front iron sight post
            fillAndStroke(poly(0.83f, 0.25f, 0.86f, 0.25f, 0.86f, 0.37f, 0.83f, 0.37f), steelDark)
            // Muzzle brake / Silencer
            if (LabAttachment.MUZZLE_BRAKE in weapon.attachments) {
                fillAndStroke(poly(0.88f, 0.34f, 0.985f, 0.34f, 0.985f, 0.46f, 0.88f, 0.46f), steelDark)
                if (showDetails) {
                    for (sx in listOf(0.91f, 0.945f)) {
                        drawLine(steelHighlight.copy(alpha = 0.45f), pt(sx, 0.35f), pt(sx, 0.45f), strokeWidth = 1.2f)
                    }
                }
            } else {
                fillAndStroke(poly(0.89f, 0.345f, 0.945f, 0.345f, 0.945f, 0.455f, 0.89f, 0.455f), steelDark)
                if (showDetails) {
                    drawLine(cGlow, pt(0.915f, 0.36f), pt(0.915f, 0.44f), strokeWidth = strokeW)
                }
            }
            // Underslung Grenade Launcher
            if (LabAttachment.UNDERSLUNG_LAUNCHER in weapon.attachments) {
                fillAndStroke(poly(0.56f, 0.50f, 0.81f, 0.50f, 0.81f, 0.62f, 0.56f, 0.62f), cSecondary.copy(alpha = 0.9f))
                fillAndStroke(poly(0.79f, 0.51f, 0.84f, 0.51f, 0.84f, 0.61f, 0.79f, 0.61f), steelDark)
            }
            // Bayonet blade
            if (LabAttachment.BAYONET in weapon.attachments) {
                fillAndStroke(poly(0.80f, 0.47f, 0.95f, 0.50f, 0.99f, 0.54f, 0.80f, 0.54f), steelHighlight)
                drawLine(cGlow, pt(0.82f, 0.51f), pt(0.95f, 0.525f), strokeWidth = strokeW * 0.65f)
            }
            drawMuzzleFlame(0.99f, 0.40f)
        }

        LabWeaponShape.DUAL_FUSION -> {
            // Tactical over-under twin-barrel super rifle
            // Rear heavy stock
            fillAndStroke(
                poly(0.03f, 0.35f, 0.24f, 0.34f, 0.24f, 0.58f, 0.06f, 0.66f, 0.03f, 0.62f),
                steelDark
            )
            // Pistol grip
            fillAndStroke(
                poly(0.27f, 0.56f, 0.35f, 0.56f, 0.30f, 0.82f, 0.22f, 0.80f),
                gripDark
            )
            // Twin linked magazine
            val magBot = if (LabAttachment.EXTENDED_MAG in weapon.attachments) 0.92f else 0.80f
            fillAndStroke(
                poly(0.41f, 0.56f, 0.51f, 0.56f, 0.54f, magBot, 0.44f, magBot - 0.02f),
                steelMid
            )
            drawLine(cSecondary, pt(0.45f, 0.61f), pt(0.48f, magBot - 0.05f), strokeWidth = strokeW * 1.1f)
            // Central armored receiver housing
            fillAndStroke(
                poly(0.22f, 0.27f, 0.62f, 0.27f, 0.62f, 0.58f, 0.22f, 0.58f),
                steelDark
            )
            // Upper barrel (weapon #1)
            fillAndStroke(
                poly(0.28f, 0.24f, 0.91f, 0.25f, 0.91f, 0.38f, 0.28f, 0.38f),
                cPrimary.copy(alpha = 0.92f)
            )
            // Lower barrel (weapon #2)
            fillAndStroke(
                poly(0.32f, 0.46f, 0.88f, 0.46f, 0.88f, 0.58f, 0.32f, 0.58f),
                cSecondary.copy(alpha = 0.92f)
            )
            // Recessed metallic rails & fusion clamp brackets linking both barrels
            fillAndStroke(poly(0.64f, 0.23f, 0.69f, 0.23f, 0.69f, 0.60f, 0.64f, 0.60f), steelMid)
            fillAndStroke(poly(0.79f, 0.23f, 0.84f, 0.23f, 0.84f, 0.60f, 0.79f, 0.60f), steelMid)
            // Glowing fusion plasma conduit between twin barrels
            drawLine(cGlow, pt(0.36f, 0.42f), pt(0.87f, 0.42f), strokeWidth = strokeW * 1.4f)
            drawLine(Color.White, pt(0.40f, 0.42f), pt(0.82f, 0.42f), strokeWidth = strokeW * 0.55f)
            // Twin muzzle brakes
            fillAndStroke(poly(0.89f, 0.23f, 0.96f, 0.23f, 0.96f, 0.40f, 0.89f, 0.40f), steelDark)
            fillAndStroke(poly(0.87f, 0.44f, 0.94f, 0.44f, 0.94f, 0.60f, 0.87f, 0.60f), steelDark)
            if (showDetails) {
                drawLine(steelHighlight.copy(alpha = 0.75f), pt(0.30f, 0.27f), pt(0.88f, 0.27f), strokeWidth = strokeW * 0.65f)
            }
            if (LabAttachment.BAYONET in weapon.attachments) {
                fillAndStroke(poly(0.78f, 0.58f, 0.95f, 0.62f, 0.99f, 0.68f, 0.78f, 0.65f), steelHighlight)
            }
            drawMuzzleFlame(0.97f, 0.36f)
        }

        LabWeaponShape.PLASMA_CANNON -> {
            // Heavy armored cannon with cooling fins & power drum
            // Rear brace & heavy grip
            fillAndStroke(poly(0.04f, 0.34f, 0.22f, 0.32f, 0.22f, 0.60f, 0.04f, 0.64f), steelDark)
            fillAndStroke(poly(0.24f, 0.58f, 0.33f, 0.58f, 0.28f, 0.84f, 0.20f, 0.82f), gripDark)
            // Underslung cylindrical power drum
            fillAndStroke(poly(0.37f, 0.58f, 0.58f, 0.58f, 0.58f, 0.81f, 0.37f, 0.81f), steelMid)
            if (showDetails) {
                drawLine(cGlow, pt(0.41f, 0.62f), pt(0.41f, 0.78f), strokeWidth = strokeW * 1.1f)
                drawLine(cGlow, pt(0.53f, 0.62f), pt(0.53f, 0.78f), strokeWidth = strokeW * 1.1f)
            }
            // Armored receiver chassis
            fillAndStroke(poly(0.20f, 0.26f, 0.68f, 0.26f, 0.72f, 0.34f, 0.72f, 0.56f, 0.68f, 0.62f, 0.20f, 0.62f), steelMid)
            // Accent armor plating
            fillAndStroke(poly(0.25f, 0.31f, 0.65f, 0.31f, 0.65f, 0.42f, 0.25f, 0.42f), cPrimary.copy(alpha = 0.88f))
            // Recessed plasma accelerator coils
            if (showDetails) {
                for (cxPos in listOf(0.34f, 0.44f, 0.54f)) {
                    fillAndStroke(poly(cxPos, 0.46f, cxPos + 0.06f, 0.46f, cxPos + 0.06f, 0.56f, cxPos, 0.56f), cGlow)
                }
            }
            // Thick tapered barrel shroud
            fillAndStroke(poly(0.70f, 0.30f, 0.89f, 0.33f, 0.89f, 0.55f, 0.70f, 0.58f), steelDark)
            // Heavy muzzle collar
            fillAndStroke(poly(0.87f, 0.29f, 0.96f, 0.31f, 0.96f, 0.57f, 0.87f, 0.59f), cSecondary)
            if (showDetails) {
                drawLine(steelHighlight.copy(alpha = 0.75f), pt(0.24f, 0.28f), pt(0.67f, 0.28f), strokeWidth = strokeW * 0.75f)
            }
            if (LabAttachment.UNDERSLUNG_LAUNCHER in weapon.attachments) {
                fillAndStroke(poly(0.62f, 0.58f, 0.84f, 0.58f, 0.84f, 0.69f, 0.62f, 0.69f), steelDark)
            }
            drawMuzzleFlame(0.98f, 0.44f)
        }

        LabWeaponShape.ORBIT_BLASTER -> {
            // Chunky revolver-style rotary grenade launcher
            // Skeleton stock
            fillAndStroke(poly(0.04f, 0.38f, 0.25f, 0.38f, 0.25f, 0.48f, 0.07f, 0.62f, 0.04f, 0.58f), steelDark)
            // Ergonomic grip
            fillAndStroke(poly(0.26f, 0.54f, 0.34f, 0.54f, 0.29f, 0.82f, 0.21f, 0.79f), gripDark)
            // Big rotating cylinder drum
            fillAndStroke(poly(0.36f, 0.26f, 0.60f, 0.26f, 0.60f, 0.66f, 0.36f, 0.66f), steelMid)
            // Drum flutes / grenade chambers
            if (showDetails) {
                drawLine(cPrimary, pt(0.39f, 0.36f), pt(0.57f, 0.36f), strokeWidth = strokeW * 1.4f)
                drawLine(cGlow, pt(0.39f, 0.46f), pt(0.57f, 0.46f), strokeWidth = strokeW * 1.4f)
                drawLine(cPrimary, pt(0.39f, 0.56f), pt(0.57f, 0.56f), strokeWidth = strokeW * 1.4f)
            }
            // Top frame rail bridge
            fillAndStroke(poly(0.25f, 0.26f, 0.66f, 0.26f, 0.66f, 0.34f, 0.25f, 0.34f), steelDark)
            // Short thick launcher barrel
            fillAndStroke(poly(0.60f, 0.30f, 0.89f, 0.30f, 0.89f, 0.56f, 0.60f, 0.56f), steelDark)
            // Barrel accent collar
            fillAndStroke(poly(0.66f, 0.32f, 0.76f, 0.32f, 0.76f, 0.54f, 0.66f, 0.54f), cSecondary)
            // Flared launcher muzzle ring
            fillAndStroke(poly(0.87f, 0.26f, 0.94f, 0.26f, 0.94f, 0.60f, 0.87f, 0.60f), steelLight)
            // Glowing bore indicator
            drawCircle(cGlow, radius = height * 0.09f, center = pt(0.91f, 0.43f))
            // Front iron sight
            fillAndStroke(poly(0.81f, 0.21f, 0.85f, 0.21f, 0.85f, 0.31f, 0.81f, 0.31f), steelDark)
            drawMuzzleFlame(0.97f, 0.43f)
        }

        LabWeaponShape.RAIL_BLADE -> {
            // Sleek tactical energy sword / rail-katana
            // Pommel
            fillAndStroke(poly(0.03f, 0.46f, 0.09f, 0.43f, 0.09f, 0.57f, 0.03f, 0.54f), steelLight)
            // Wrapped ergonomic hilt
            fillAndStroke(poly(0.08f, 0.44f, 0.26f, 0.44f, 0.26f, 0.56f, 0.08f, 0.56f), gripDark)
            if (showDetails) {
                for (hx in listOf(0.11f, 0.15f, 0.19f, 0.23f)) {
                    drawLine(cSecondary, pt(hx, 0.45f), pt(hx + 0.02f, 0.55f), strokeWidth = strokeW * 0.9f)
                }
            }
            // Angled sculpted crossguard
            fillAndStroke(poly(0.25f, 0.28f, 0.31f, 0.24f, 0.33f, 0.72f, 0.26f, 0.70f), steelDark)
            drawLine(cGlow, pt(0.29f, 0.31f), pt(0.30f, 0.66f), strokeWidth = strokeW)
            // Metallic spine blade (pointed katana/tactical silhouette)
            fillAndStroke(
                poly(0.31f, 0.41f, 0.86f, 0.36f, 0.98f, 0.45f, 0.88f, 0.57f, 0.31f, 0.56f),
                steelLight
            )
            // Glowing sharpened energy edge along the bottom cutting edge
            drawPath(
                poly(0.32f, 0.52f, 0.87f, 0.52f, 0.97f, 0.46f, 0.89f, 0.58f, 0.32f, 0.57f),
                Brush.horizontalGradient(listOf(cPrimary, cGlow), startX = px(0.32f), endX = px(0.97f))
            )
            // Central fuller groove
            drawLine(steelDark, pt(0.34f, 0.46f), pt(0.82f, 0.43f), strokeWidth = strokeW * 0.9f)
            if (showDetails) {
                drawLine(Color.White.copy(alpha = 0.8f), pt(0.35f, 0.42f), pt(0.85f, 0.38f), strokeWidth = strokeW * 0.6f)
            }
            drawMuzzleFlame(0.97f, 0.46f)
        }

        LabWeaponShape.ENERGY_HAMMER -> {
            // Heavy forged war-hammer with beveled steel head & glowing reactor inset
            // Pommel spike
            fillAndStroke(poly(0.03f, 0.50f, 0.11f, 0.42f, 0.11f, 0.58f), steelLight)
            // Wrapped steel handle shaft
            fillAndStroke(poly(0.10f, 0.45f, 0.66f, 0.45f, 0.66f, 0.55f, 0.10f, 0.55f), steelDark)
            if (showDetails) {
                for (gx in listOf(0.16f, 0.22f, 0.28f, 0.34f)) {
                    drawLine(cSecondary, pt(gx, 0.455f), pt(gx + 0.02f, 0.545f), strokeWidth = strokeW * 0.9f)
                }
            }
            // Reinforced neck collar
            fillAndStroke(poly(0.56f, 0.38f, 0.66f, 0.38f, 0.66f, 0.62f, 0.56f, 0.62f), steelMid)
            // Beveled heavy hammer head
            fillAndStroke(
                poly(0.64f, 0.14f, 0.88f, 0.14f, 0.94f, 0.22f, 0.94f, 0.78f, 0.88f, 0.86f, 0.64f, 0.86f, 0.59f, 0.78f, 0.59f, 0.22f),
                steelMid
            )
            // Striking steel faces (top & bottom)
            fillAndStroke(poly(0.62f, 0.12f, 0.91f, 0.12f, 0.91f, 0.22f, 0.62f, 0.22f), cPrimary)
            fillAndStroke(poly(0.62f, 0.78f, 0.91f, 0.78f, 0.91f, 0.88f, 0.62f, 0.88f), cPrimary)
            // Central reactor energy core window
            fillAndStroke(poly(0.69f, 0.30f, 0.84f, 0.30f, 0.84f, 0.70f, 0.69f, 0.70f), steelDark)
            drawRoundRect(
                color = cGlow,
                topLeft = Offset(minOf(px(0.72f), px(0.81f)), py(0.35f)),
                size = Size(kotlin.math.abs(px(0.81f) - px(0.72f)), height * 0.30f),
                cornerRadius = CornerRadius(4f, 4f)
            )
            if (showDetails) {
                drawLine(steelHighlight.copy(alpha = 0.75f), pt(0.63f, 0.15f), pt(0.89f, 0.15f), strokeWidth = strokeW * 0.75f)
            }
        }
    }

    // Shared universal attachments for firearms
    val isFirearm = weapon.shape != LabWeaponShape.RAIL_BLADE && weapon.shape != LabWeaponShape.ENERGY_HAMMER
    if (isFirearm && LabAttachment.SCOPE in weapon.attachments) {
        // Scope mount rings
        fillAndStroke(poly(0.38f, 0.21f, 0.41f, 0.21f, 0.41f, 0.31f, 0.38f, 0.31f), steelDark)
        fillAndStroke(poly(0.54f, 0.21f, 0.57f, 0.21f, 0.57f, 0.31f, 0.54f, 0.31f), steelDark)
        // Scope tube & flared lens hood
        fillAndStroke(
            poly(0.31f, 0.14f, 0.36f, 0.16f, 0.59f, 0.16f, 0.64f, 0.12f, 0.64f, 0.25f, 0.59f, 0.22f, 0.36f, 0.22f, 0.31f, 0.24f),
            steelDark
        )
        drawLine(cGlow, pt(0.635f, 0.135f), pt(0.635f, 0.235f), strokeWidth = strokeW * 1.1f)
    }

    if (isFirearm && LabAttachment.ENERGY_CORE in weapon.attachments && showDetails) {
        val cx = px(0.49f)
        val cy = py(0.38f)
        val r = (height * 0.085f).coerceAtLeast(1.8f)
        drawCircle(cGlow.copy(alpha = 0.45f), radius = r * 1.6f, center = Offset(cx, cy))
        drawCircle(cGlow, radius = r, center = Offset(cx, cy))
        drawCircle(Color.White, radius = r * 0.42f, center = Offset(cx, cy))
    }
}

@Composable
fun LabWeaponPreviewBox(
    weapon: CustomLabWeapon,
    modifier: Modifier = Modifier,
    height: Dp = 148.dp
) {
    val c3 = Color(weapon.glowColorArgb)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.radialGradient(
                    listOf(Color(0xFF162235), LobbyBgDeep)
                )
            )
            .border(1.2.dp, c3.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Subtle tactical blueprint grid
            val step = 28f
            var gx = step
            while (gx < w) {
                drawLine(Color.White.copy(alpha = 0.05f), Offset(gx, 0f), Offset(gx, h), 1f)
                gx += step
            }
            var gy = step
            while (gy < h) {
                drawLine(Color.White.copy(alpha = 0.05f), Offset(0f, gy), Offset(w, gy), 1f)
                gy += step
            }

            // Soft spotlight behind weapon
            drawOval(
                c3.copy(alpha = 0.14f),
                topLeft = Offset(w * 0.12f, h * 0.18f),
                size = Size(w * 0.76f, h * 0.64f)
            )

            // Draw real detailed tactical weapon centered with proper aspect ratio
            val drawW = (w * 0.78f).coerceAtMost(h * 2.45f)
            val drawH = (drawW * 0.44f).coerceAtMost(h * 0.80f)
            val left = (w - drawW) * 0.44f
            val top = (h - drawH) * 0.52f

            drawDetailedLabWeapon(
                weapon = weapon,
                left = left,
                top = top,
                width = drawW,
                height = drawH,
                facingRight = true,
                showDetails = true,
                muzzleFlash = false
            )

            // Subtle trajectory / fire-style preview arc at muzzle
            val mx = left + drawW * 0.96f
            val my = top + drawH * 0.42f
            when (weapon.fireStyle) {
                LabFireStyle.LASER_BEAM -> {
                    drawLine(c3.copy(alpha = 0.45f), Offset(mx, my), Offset(w - 10f, my), strokeWidth = 5f)
                    drawLine(Color.White, Offset(mx, my), Offset(w - 10f, my), strokeWidth = 1.6f)
                }
                LabFireStyle.SPREAD -> {
                    for (dy in listOf(-22f, 0f, 22f)) {
                        drawLine(c3.copy(alpha = 0.65f), Offset(mx, my), Offset(mx + 38f, my + dy), strokeWidth = 2.2f)
                        drawCircle(Color.White, 2.2f, Offset(mx + 42f, my + dy * 1.1f))
                    }
                }
                LabFireStyle.HYBRID_FUSION -> {
                    val arch = weapon.resolvedHybridArchetype
                    val ac = Color(arch.colorArgb)
                    when (arch) {
                        HybridArchetype.NOVA_BEAM -> {
                            drawLine(ac.copy(alpha = 0.55f), Offset(mx, my), Offset(w - 18f, my), strokeWidth = 6f)
                            drawLine(Color.White, Offset(mx, my), Offset(w - 18f, my), strokeWidth = 2f)
                            drawCircle(ac.copy(alpha = 0.5f), 11f, Offset(w - 16f, my))
                            drawCircle(Color.White, 4.5f, Offset(w - 16f, my))
                        }
                        HybridArchetype.HELIX_ORB -> {
                            for (i in 0..4) {
                                val hx = mx + 8f + i * 10f
                                val dy = kotlin.math.sin(i * 1.4).toFloat() * 7f
                                drawCircle(ac, 3f, Offset(hx, my + dy))
                                drawCircle(Color.White, 1.8f, Offset(hx, my - dy))
                            }
                        }
                        HybridArchetype.FROSTFIRE_SURGE -> {
                            drawLine(Color(0xAAFB923C), Offset(mx, my - 4f), Offset(w - 14f, my - 4f), strokeWidth = 3f)
                            drawLine(Color(0xAA38BDF8), Offset(mx, my + 4f), Offset(w - 14f, my + 4f), strokeWidth = 3f)
                            drawCircle(Color.White, 3.2f, Offset(mx + 24f, my))
                        }
                        HybridArchetype.VORTEX_ROUND -> {
                            drawCircle(ac.copy(alpha = 0.4f), 9f, Offset(mx + 24f, my))
                            drawCircle(ac, 6f, Offset(mx + 24f, my), style = Stroke(width = 2.2f))
                            drawCircle(Color.White, 2.5f, Offset(mx + 24f, my))
                        }
                        else -> {
                            drawLine(ac.copy(alpha = 0.8f), Offset(mx, my), Offset(w - 14f, my), strokeWidth = 3.2f)
                            drawCircle(ac, 4.8f, Offset(mx + 26f, my))
                            drawCircle(Color.White, 2.0f, Offset(mx + 26f, my))
                        }
                    }
                }
                LabFireStyle.ARC_LOB -> {
                    val arc = Path().apply {
                        moveTo(mx, my)
                        quadraticTo(mx + 26f, my - 26f, mx + 52f, my + 14f)
                    }
                    drawPath(arc, c3.copy(alpha = 0.7f), style = Stroke(width = 2.5f))
                }
                LabFireStyle.BURST -> {
                    for (i in 0..2) {
                        drawCircle(c3, 3.2f, Offset(mx + 14f + i * 16f, my))
                    }
                }
                else -> {
                    drawLine(c3.copy(alpha = 0.7f), Offset(mx, my), Offset(mx + 36f, my), strokeWidth = 2.8f)
                }
            }
        }
    }
}

@Composable
fun LabHeroPreviewBox(
    hero: CustomLabHero,
    modifier: Modifier = Modifier,
    height: Dp = 160.dp
) {
    val suit = Color(hero.suitColorArgb)
    val hat = Color(hero.hatColorArgb)
    val cape = Color(hero.capeColorArgb)
    val visor = Color(hero.visorColorArgb)
    val aura = Color(hero.auraColorArgb)
    val outline = Color(0xFF090D16)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.radialGradient(listOf(aura.copy(alpha = 0.22f), LobbySurfaceCard, LobbyBgDeep))
            )
            .border(1.2.dp, aura.copy(alpha = 0.60f), RoundedCornerShape(16.dp))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width * 0.5f
            val cy = size.height * 0.55f
            val edge = Stroke(width = 2.2f, join = StrokeJoin.Round, cap = StrokeCap.Round)

            // Pedestal shadow + aura rings
            drawOval(Color.Black.copy(alpha = 0.45f), Offset(cx - 46f, cy + 40f), Size(92f, 16f))
            drawOval(aura.copy(alpha = 0.22f), Offset(cx - 56f, cy + 36f), Size(112f, 22f))
            drawCircle(aura.copy(alpha = 0.14f), radius = 58f, center = Offset(cx, cy - 8f))
            drawCircle(aura.copy(alpha = 0.40f), radius = 52f, center = Offset(cx, cy - 8f), style = Stroke(width = 1.6f))

            // Layered fluttering cape behind body
            if (hero.hasCape) {
                val outerCape = Path().apply {
                    moveTo(cx - 14f, cy - 12f)
                    lineTo(cx - 44f, cy + 36f)
                    lineTo(cx - 24f, cy + 44f)
                    lineTo(cx + 10f, cy + 34f)
                    lineTo(cx + 14f, cy - 12f)
                    close()
                }
                drawPath(outerCape, cape.copy(alpha = 0.80f))
                drawPath(outerCape, outline, style = edge)
                val innerFold = Path().apply {
                    moveTo(cx - 12f, cy - 10f)
                    lineTo(cx - 32f, cy + 32f)
                    lineTo(cx - 10f, cy + 36f)
                    close()
                }
                drawPath(innerFold, cape)
            }

            // Legs + armored boots with soles
            val bootDark = Color(0xFF1E293B)
            drawRoundRect(suit.copy(alpha = 0.82f), Offset(cx - 17f, cy + 16f), Size(13f, 20f), CornerRadius(4f, 4f))
            drawRoundRect(suit.copy(alpha = 0.82f), Offset(cx + 4f, cy + 16f), Size(13f, 20f), CornerRadius(4f, 4f))
            drawRoundRect(outline, Offset(cx - 17f, cy + 16f), Size(13f, 20f), CornerRadius(4f, 4f), style = edge)
            drawRoundRect(outline, Offset(cx + 4f, cy + 16f), Size(13f, 20f), CornerRadius(4f, 4f), style = edge)

            // Boots
            drawRoundRect(bootDark, Offset(cx - 18f, cy + 28f), Size(15f, 15f), CornerRadius(5f, 5f))
            drawRoundRect(bootDark, Offset(cx + 3f, cy + 28f), Size(15f, 15f), CornerRadius(5f, 5f))
            drawRoundRect(aura.copy(alpha = 0.8f), Offset(cx - 18f, cy + 39f), Size(15f, 4f), CornerRadius(2f, 2f))
            drawRoundRect(aura.copy(alpha = 0.8f), Offset(cx + 3f, cy + 39f), Size(15f, 4f), CornerRadius(2f, 2f))
            drawRoundRect(outline, Offset(cx - 18f, cy + 28f), Size(15f, 15f), CornerRadius(5f, 5f), style = edge)
            drawRoundRect(outline, Offset(cx + 3f, cy + 28f), Size(15f, 15f), CornerRadius(5f, 5f), style = edge)

            // Back arm
            drawRoundRect(suit.copy(alpha = 0.78f), Offset(cx + 16f, cy - 10f), Size(12f, 24f), CornerRadius(5f, 5f))
            drawRoundRect(outline, Offset(cx + 16f, cy - 10f), Size(12f, 24f), CornerRadius(5f, 5f), style = edge)
            drawCircle(Color(0xFFE2E8F0), 6f, Offset(cx + 22f, cy + 15f))
            drawCircle(outline, 6f, Offset(cx + 22f, cy + 15f), style = edge)

            // Sculpted Torso armor
            val torso = Path().apply {
                moveTo(cx - 21f, cy - 13f)
                lineTo(cx + 21f, cy - 13f)
                lineTo(cx + 17f, cy + 20f)
                lineTo(cx - 17f, cy + 20f)
                close()
            }
            drawPath(torso, suit)
            drawPath(torso, outline, style = edge)
            // Shoulder pads
            drawCircle(hat, 9f, Offset(cx - 19f, cy - 10f))
            drawCircle(outline, 9f, Offset(cx - 19f, cy - 10f), style = edge)
            drawCircle(hat, 9f, Offset(cx + 19f, cy - 10f))
            drawCircle(outline, 9f, Offset(cx + 19f, cy - 10f), style = edge)
            // Belt & buckle
            drawRect(Color(0xFF0F172A), Offset(cx - 17f, cy + 10f), Size(34f, 6f))
            drawRoundRect(Color(0xFFFACC15), Offset(cx - 5f, cy + 9f), Size(10f, 8f), CornerRadius(2f, 2f))
            // Chest glowing emblem
            val crest = Path().apply {
                moveTo(cx, cy - 9f)
                lineTo(cx + 8f, cy - 1f)
                lineTo(cx, cy + 6f)
                lineTo(cx - 8f, cy - 1f)
                close()
            }
            drawPath(crest, aura)
            drawPath(crest, outline, style = Stroke(width = 1.6f))

            // Front arm + glove
            drawRoundRect(suit, Offset(cx - 28f, cy - 9f), Size(12f, 25f), CornerRadius(5f, 5f))
            drawRoundRect(outline, Offset(cx - 28f, cy - 9f), Size(12f, 25f), CornerRadius(5f, 5f), style = edge)
            drawCircle(Color(0xFFF8FAFC), 6f, Offset(cx - 22f, cy + 16f))
            drawCircle(outline, 6f, Offset(cx - 22f, cy + 16f), style = edge)

            // Head with subtle face shading
            drawCircle(Color(0xFFFCD34D).copy(alpha = 0.25f), radius = 21f, center = Offset(cx, cy - 29f))
            drawCircle(Color(0xFFFEE2B3), radius = 18.5f, center = Offset(cx, cy - 29f))
            drawCircle(outline, radius = 18.5f, center = Offset(cx, cy - 29f), style = edge)
            // Side hair / ear
            drawCircle(Color(0xFF334155), 5f, Offset(cx - 16f, cy - 28f))

            // Hat / Helmet styles with brim & highlight
            when (hero.hatStyle) {
                HatStyle.ROYAL_CROWN -> {
                    val crown = Path().apply {
                        moveTo(cx - 17f, cy - 38f)
                        lineTo(cx - 19f, cy - 58f)
                        lineTo(cx - 8f, cy - 47f)
                        lineTo(cx, cy - 64f)
                        lineTo(cx + 8f, cy - 47f)
                        lineTo(cx + 19f, cy - 58f)
                        lineTo(cx + 17f, cy - 38f)
                        close()
                    }
                    drawPath(crown, hat)
                    drawPath(crown, outline, style = edge)
                    drawCircle(Color(0xFF38BDF8), 3.2f, Offset(cx, cy - 45f))
                }
                HatStyle.WIZARD_HAT -> {
                    drawOval(hat, Offset(cx - 28f, cy - 43f), Size(56f, 11f))
                    drawOval(outline, Offset(cx - 28f, cy - 43f), Size(56f, 11f), style = edge)
                    val cone = Path().apply {
                        moveTo(cx - 19f, cy - 39f)
                        lineTo(cx - 4f, cy - 72f)
                        lineTo(cx + 20f, cy - 39f)
                        close()
                    }
                    drawPath(cone, hat)
                    drawPath(cone, outline, style = edge)
                    drawRect(aura, Offset(cx - 17f, cy - 44f), Size(34f, 4f))
                }
                else -> {
                    // Detailed tactical cyber-helmet / cap
                    drawRoundRect(hat, Offset(cx - 20f, cy - 50f), Size(40f, 20f), CornerRadius(11f, 11f))
                    drawRoundRect(outline, Offset(cx - 20f, cy - 50f), Size(40f, 20f), CornerRadius(11f, 11f), style = edge)
                    drawRoundRect(hat.copy(alpha = 0.9f), Offset(cx - 6f, cy - 38f), Size(30f, 6.5f), CornerRadius(3f, 3f))
                    drawRoundRect(outline, Offset(cx - 6f, cy - 38f), Size(30f, 6.5f), CornerRadius(3f, 3f), style = edge)
                    drawRoundRect(Color.White.copy(alpha = 0.4f), Offset(cx - 12f, cy - 47f), Size(18f, 3.5f), CornerRadius(2f, 2f))
                }
            }

            // Visor or expressive eyes
            if (hero.hasVisor) {
                drawRoundRect(outline, Offset(cx - 4f, cy - 34f), Size(25f, 10.5f), CornerRadius(4f, 4f))
                drawRoundRect(visor, Offset(cx - 2f, cy - 32.5f), Size(21f, 7.5f), CornerRadius(3f, 3f))
                drawLine(Color.White.copy(alpha = 0.85f), Offset(cx + 1f, cy - 30.5f), Offset(cx + 10f, cy - 30.5f), strokeWidth = 2f)
            } else {
                drawOval(Color.White, Offset(cx + 1f, cy - 34f), Size(7f, 8f))
                drawOval(Color.White, Offset(cx + 10f, cy - 34f), Size(7f, 8f))
                drawCircle(Color(0xFF0F172A), 2.5f, Offset(cx + 5f, cy - 30f))
                drawCircle(Color(0xFF0F172A), 2.5f, Offset(cx + 14f, cy - 30f))
            }
            // Confident smirk
            drawLine(Color(0xFF7C2D12), Offset(cx + 4f, cy - 19f), Offset(cx + 11f, cy - 20f), strokeWidth = 1.8f, cap = StrokeCap.Round)
        }
    }
}
