package com.example.game.ui

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.game.engine.GameEngine
import com.example.game.model.*
import com.example.game.sprites.PixelArtAssets
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun GameCanvas(
    engine: GameEngine,
    renderTick: Long,
    onViewportWorldWidthChanged: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val pixelTypeface = remember {
        ResourcesCompat.getFont(context, R.font.press_start_2p) ?: Typeface.MONOSPACE
    }
    val popupPaint = remember(pixelTypeface) {
        Paint().apply {
            color = android.graphics.Color.WHITE
            textSize = 8f
            typeface = pixelTypeface
            isAntiAlias = false
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        @Suppress("UNUSED_EXPRESSION")
        renderTick

        val scale = size.height / WORLD_HEIGHT_PX
        val worldViewportW = size.width / scale
        onViewportWorldWidthChanged(worldViewportW)

        val area = engine.activeArea
        val camX = engine.cameraX
        val animT = engine.globalAnimTimer

        // 1. Rich HD Atmospheric Background Gradient
        val skyBrush = when (area.theme) {
            LevelTheme.OVERWORLD -> Brush.verticalGradient(
                listOf(Color(0xFF2563EB), Color(0xFF60A5FA), Color(0xFFBFDBFE))
            )
            LevelTheme.ATHLETIC -> Brush.verticalGradient(
                listOf(Color(0xFF1E3A8A), Color(0xFF3B82F6), Color(0xFFFDE68A))
            )
            LevelTheme.UNDERGROUND -> Brush.verticalGradient(
                listOf(Color(0xFF020617), Color(0xFF0F172A), Color(0xFF1E293B))
            )
            LevelTheme.CASTLE -> Brush.verticalGradient(
                listOf(Color(0xFF09050A), Color(0xFF1F0A0A), Color(0xFF450A0A))
            )
        }
        drawRect(brush = skyBrush, size = size)

        withTransform({
            scale(scaleX = scale, scaleY = scale, pivot = Offset.Zero)
            translate(left = -camX, top = 0f)
        }) {
            // 2. Parallax Distant Mountains / Cavern Pillars
            drawParallaxBackdrop(area.theme, camX, worldViewportW)

            // 3. Foreground Scenery (Clouds, Hills, Bushes, Castle)
            drawScenery(area.scenery, camX, worldViewportW)

            // 4. Piranha Plants behind pipes
            for (e in area.enemies) {
                if (!e.dead && e.type == EnemyType.PIRANHA_PLANT &&
                    e.x + 24f >= camX && e.x - 16f <= camX + worldViewportW
                ) {
                    val bmp = if (((animT * 5f).toInt() % 2) == 0) PixelArtAssets.piranhaOpen else PixelArtAssets.piranhaClosed
                    drawSprite(bmp, e.x, e.y, 16f, 24f)
                }
            }

            // 5. Flagpole & Flag
            area.flagpoleX?.let { fx ->
                drawFlagpole(fx, engine.getFlagY())
            }

            // 6. Toad in Castle 1-4
            if (area.theme == LevelTheme.CASTLE) {
                drawToadCharacter(141f * TILE_SIZE, 12f * TILE_SIZE - 20f)
            }

            // 7. Tile Grid
            val startTileX = ((camX / TILE_SIZE).toInt() - 1).coerceAtLeast(0)
            val endTileX = (((camX + worldViewportW) / TILE_SIZE).toInt() + 1).coerceAtMost(area.widthTiles - 1)
            val qFrame = ((animT * 5f).toInt() % 4).let { if (it == 3) 1 else it }

            for (tx in startTileX..endTileX) {
                for (ty in 0 until WORLD_HEIGHT_TILES) {
                    val cell = area.grid[tx][ty]
                    if (cell.type == TileType.EMPTY || cell.type == TileType.INVISIBLE_1UP) continue
                    val drawX = tx * TILE_SIZE
                    val drawY = ty * TILE_SIZE + cell.bumpOffset
                    drawTile(cell.type, area.theme, drawX, drawY, qFrame)
                }
            }

            // 8. Moving Platforms
            for (p in area.platforms) {
                if (p.x + p.width >= camX && p.x <= camX + worldViewportW) {
                    drawMovingPlatform(p)
                }
            }

            // 9. Items & Static Coins with Subtle Golden Glow
            val coinFrame = ((animT * 7f).toInt() % 4).let {
                when (it) {
                    0 -> PixelArtAssets.coinA
                    1, 3 -> PixelArtAssets.coinB
                    else -> PixelArtAssets.coinC
                }
            }
            for (item in area.items) {
                if (item.collected) continue
                if (item.x + 20f < camX || item.x > camX + worldViewportW + 20f) continue
                if (item.type == ItemType.STATIC_COIN || item.type == ItemType.STARMAN) {
                    drawCircle(
                        color = Color(0x38FACC15),
                        radius = 10f,
                        center = Offset(item.x + 8f, item.y + 8f)
                    )
                }
                val bmp = when (item.type) {
                    ItemType.STATIC_COIN -> coinFrame
                    ItemType.SUPER_MUSHROOM -> PixelArtAssets.superMushroom
                    ItemType.ONE_UP_MUSHROOM -> PixelArtAssets.oneUpMushroom
                    ItemType.FIRE_FLOWER -> if ((animT * 8f).toInt() % 2 == 0) PixelArtAssets.fireFlowerA else PixelArtAssets.fireFlowerB
                    ItemType.STARMAN -> if ((animT * 10f).toInt() % 2 == 0) PixelArtAssets.starmanA else PixelArtAssets.starmanB
                }
                drawSprite(bmp, item.x, item.y, 16f, 16f)
            }

            // 10. Enemies
            for (e in area.enemies) {
                if (e.dead || e.type == EnemyType.PIRANHA_PLANT) continue
                if (e.x + 32f < camX || e.x > camX + worldViewportW + 32f) continue
                drawEnemy(e, area.theme, animT)
            }

            // 11. Fire Bars & Bowser Fire
            for (bar in area.fireBars) {
                if (bar.centerX + 64f < camX || bar.centerX - 64f > camX + worldViewportW) continue
                val fb = if ((animT * 12f).toInt() % 2 == 0) PixelArtAssets.fireballA else PixelArtAssets.fireballB
                for (i in 0 until bar.count) {
                    val dist = i * 8f
                    val fx = bar.centerX + cos(bar.angle) * dist - 4f
                    val fy = bar.centerY + sin(bar.angle) * dist - 4f
                    drawCircle(Color(0x44FB923C), radius = 6f, center = Offset(fx + 4f, fy + 4f))
                    drawSprite(fb, fx, fy, 8f, 8f)
                }
            }

            for (bf in engine.bowserFires) {
                val frame = if ((bf.animTimer * 12f).toInt() % 2 == 0) PixelArtAssets.fireballA else PixelArtAssets.fireballB
                drawCircle(Color(0x44EF4444), radius = 11f, center = Offset(bf.x + 9f, bf.y + 5f))
                drawSprite(frame, bf.x, bf.y, 18f, 10f)
            }

            // 12. Dash Ghost Afterimages
            for (dg in engine.dashGhosts) {
                val alpha = (dg.life / 0.22f).coerceIn(0f, 1f) * 0.45f
                drawRoundRect(
                    color = Color(0xFF06B6D4).copy(alpha = alpha),
                    topLeft = Offset(dg.x, dg.y),
                    size = Size(12f, dg.height),
                    cornerRadius = CornerRadius(4f, 4f)
                )
            }

            // 13. Mario / Selected Character + AK-47 Rifle + Muzzle Flash!
            if (engine.phase != GamePhase.WORLD_INTRO && engine.phase != GamePhase.GAME_OVER) {
                drawPlayerWithWeapon(engine, animT)
            }

            // 14. AK-47 Bullets (tiered high-velocity tracers)
            for (b in engine.bullets) {
                val tracerColor = when (b.weaponLevel) {
                    2 -> Color(0xFFFBBF24) // Gold Tactical
                    3 -> Color(0xFF22D3EE) // Plasma Twin
                    4 -> Color(0xFFFB7185) // Dragon MAX
                    else -> if (b.isFireInfused) Color(0xFFFB7185) else Color(0xFFFDE047)
                }
                val coreColor = when (b.weaponLevel) {
                    3 -> Color(0xFFCFFAFE)
                    4 -> Color(0xFFFFE4E6)
                    else -> Color(0xFFFFFBEB)
                }
                val trailWidth = if (b.weaponLevel >= 3) 4.0f else 3.2f
                drawLine(
                    color = tracerColor.copy(alpha = 0.55f),
                    start = Offset(b.x - (b.vx * 0.025f), b.y + 1.2f),
                    end = Offset(b.x + 6f, b.y + 1.2f),
                    strokeWidth = trailWidth
                )
                drawRoundRect(
                    color = coreColor,
                    topLeft = Offset(b.x, b.y),
                    size = Size(if (b.weaponLevel >= 2) 7f else 6f, 2.5f),
                    cornerRadius = CornerRadius(1.2f, 1.2f)
                )
            }

            // 15. Ejected Brass Shell Casings
            for (sc in engine.shellCasings) {
                withTransform({
                    rotate(sc.angle, pivot = Offset(sc.x + 1.5f, sc.y + 1f))
                }) {
                    drawRect(
                        color = Color(0xFFFBBF24),
                        topLeft = Offset(sc.x, sc.y),
                        size = Size(3f, 1.6f)
                    )
                }
            }

            // 16. Fireballs
            for (fb in engine.fireballs) {
                val bmp = if ((fb.animTimer * 14f).toInt() % 2 == 0) PixelArtAssets.fireballA else PixelArtAssets.fireballB
                val sizeFb = if (fb.explodingTimer > 0f) 14f else 8f
                drawCircle(Color(0x44FB923C), radius = sizeFb * 0.7f, center = Offset(fb.x + sizeFb / 2f, fb.y + sizeFb / 2f))
                drawSprite(bmp, fb.x, fb.y, sizeFb, sizeFb)
            }

            // 17. Impact / Dust / Muzzle Sparks
            for (sp in engine.sparks) {
                val alpha = (sp.life / sp.maxLife).coerceIn(0f, 1f)
                drawCircle(
                    color = Color(sp.colorArgb).copy(alpha = alpha),
                    radius = sp.size,
                    center = Offset(sp.x, sp.y)
                )
            }

            // 18. Brick Particles, Pop Coins & Score Popups
            for (c in engine.popCoins) {
                val cf = when ((c.animTimer * 16f).toInt() % 3) {
                    0 -> PixelArtAssets.coinA
                    1 -> PixelArtAssets.coinB
                    else -> PixelArtAssets.coinC
                }
                drawSprite(cf, c.x, c.y, 16f, 16f)
            }

            for (bp in engine.brickParticles) {
                drawRect(
                    color = if (area.theme == LevelTheme.UNDERGROUND) Color(0xFF60A5FA) else Color(0xFFD95B16),
                    topLeft = Offset(bp.x, bp.y),
                    size = Size(6f, 6f)
                )
            }

            for (sp in engine.scorePopups) {
                popupPaint.color = sp.colorArgb.toInt()
                drawContext.canvas.nativeCanvas.drawText(sp.text, sp.x, sp.y, popupPaint)
            }
        }
    }
}

private fun DrawScope.drawParallaxBackdrop(theme: LevelTheme, camX: Float, viewportW: Float) {
    if (theme == LevelTheme.CASTLE) {
        // Subtle warm lava ambient glow at bottom
        drawRect(
            brush = Brush.verticalGradient(
                listOf(Color.Transparent, Color(0x33EF4444)),
                startY = 150f,
                endY = 240f
            ),
            topLeft = Offset(camX, 150f),
            size = Size(viewportW, 90f)
        )
        return
    }
    if (theme == LevelTheme.UNDERGROUND) {
        // Deep cavern subtle pillar silhouettes
        val spacing = 110f
        val offset = -(camX * 0.35f) % spacing
        var px = camX + offset - spacing
        while (px < camX + viewportW + spacing) {
            drawRect(
                color = Color(0xFF0B1325),
                topLeft = Offset(px, 32f),
                size = Size(24f, 176f)
            )
            px += spacing
        }
        return
    }

    // Distant Parallax Mountains for Overworld & Athletic
    val mountainColor = if (theme == LevelTheme.ATHLETIC) Color(0x331E293B) else Color(0x443B82F6)
    val spacing = 130f
    val parallaxShift = camX * 0.65f
    val startM = ((camX - parallaxShift) / spacing).toInt() - 1
    for (i in startM..(startM + 6)) {
        val mx = parallaxShift + i * spacing
        val path = Path().apply {
            moveTo(mx, 208f)
            lineTo(mx + 48f, 134f)
            lineTo(mx + 96f, 208f)
            close()
        }
        drawPath(path, color = mountainColor)
    }
}

private fun DrawScope.drawPlayerWithWeapon(engine: GameEngine, animT: Float) {
    val m = engine.mario
    if (m.invulnerableTimer > 0f && ((animT * 20f).toInt() % 2 == 0)) return

    val charSet = PixelArtAssets.forCharacter(engine.selectedCharacter)
    if (engine.phase == GamePhase.DYING) {
        drawSprite(charSet.smallDie, m.x - 2f, m.y, 16f, 16f)
        return
    }

    val isStarFlash = m.starTimer > 0f && ((animT * 18f).toInt() % 3 == 0)
    val isFire = m.form == MarioForm.FIRE
    val isBig = m.form != MarioForm.SMALL

    if (!isBig) {
        val pair = when {
            isStarFlash && !m.onGround -> PixelArtAssets.smallStarJump
            isStarFlash -> PixelArtAssets.smallStarIdle
            !m.onGround -> charSet.smallJump
            m.skidding -> charSet.smallSkid
            abs(m.vx) > 6f -> when ((m.animDistance / 9f).toInt() % 3) {
                0 -> charSet.smallWalk1
                1 -> charSet.smallWalk2
                else -> charSet.smallIdle
            }
            else -> charSet.smallIdle
        }
        val bmp = if (m.facingRight) pair.right else pair.left
        drawSprite(bmp, m.x - 2f, m.y - 2f, 16f, 16f)
    } else {
        val pair = when {
            isStarFlash && !m.onGround -> PixelArtAssets.bigStarJump
            isStarFlash -> PixelArtAssets.bigStarIdle
            m.ducking -> if (isFire) charSet.fireDuck else charSet.bigDuck
            !m.onGround -> if (isFire) charSet.fireJump else charSet.bigJump
            abs(m.vx) > 6f -> when ((m.animDistance / 11f).toInt() % 3) {
                0 -> if (isFire) charSet.fireWalk1 else charSet.bigWalk1
                1 -> if (isFire) charSet.fireWalk2 else charSet.bigWalk2
                else -> if (isFire) charSet.fireIdle else charSet.bigIdle
            }
            else -> if (isFire) charSet.fireIdle else charSet.bigIdle
        }
        val bmp = if (m.facingRight) pair.right else pair.left
        val drawY = if (m.ducking) m.y - 18f else m.y - 4f
        drawSprite(bmp, m.x - 2f, drawY, 16f, 32f)
    }

    // Draw Detailed Tiered AK-47 Assault Rifle in Player's Hands + Recoil + Muzzle Flash!
    if (m.hasAk47 && !m.ducking) {
        val recoilShift = if (m.akRecoilTimer > 0f) (if (m.facingRight) -2.2f else 2.2f) else 0f
        val gunW = 20f
        val gunH = 8.5f
        val gunX = if (m.facingRight) m.x + 2f + recoilShift else m.x - 10f + recoilShift
        val gunY = m.y + (if (isBig) 10f else 4f)
        val gunPair = PixelArtAssets.ak47ForLevel(m.akLevel)
        val gunBmp = if (m.facingRight) gunPair.right else gunPair.left
        drawSprite(gunBmp, gunX, gunY, gunW, gunH)

        // Muzzle Flash Cone
        if (m.muzzleFlashTimer > 0f) {
            val flashX = if (m.facingRight) gunX + gunW - 1f else gunX - 9f
            val flashY = gunY - 1f
            val flashBmp = if (m.facingRight) PixelArtAssets.muzzleFlash.right else PixelArtAssets.muzzleFlash.left
            val glowColor = when (m.akLevel) {
                3 -> Color(0x6622D3EE)
                4 -> Color(0x77FB7185)
                else -> Color(0x66FBBF24)
            }
            drawCircle(
                color = glowColor,
                radius = if (m.akLevel >= 3) 10.5f else 9f,
                center = Offset(flashX + 5f, flashY + 4.5f)
            )
            drawSprite(flashBmp, flashX, flashY, 10f, 9f)
        }
    }
}

private fun DrawScope.drawSprite(bitmap: ImageBitmap, x: Float, y: Float, w: Float, h: Float) {
    drawImage(
        image = bitmap,
        srcOffset = IntOffset.Zero,
        srcSize = IntSize(bitmap.width, bitmap.height),
        dstOffset = IntOffset(x.roundToInt(), y.roundToInt()),
        dstSize = IntSize(w.roundToInt(), h.roundToInt()),
        filterQuality = FilterQuality.None
    )
}

private fun DrawScope.drawTile(type: TileType, theme: LevelTheme, x: Float, y: Float, qFrame: Int) {
    when (type) {
        TileType.GROUND -> {
            val bmp = when (theme) {
                LevelTheme.UNDERGROUND -> PixelArtAssets.groundUnderground
                LevelTheme.CASTLE -> PixelArtAssets.groundCastle
                else -> PixelArtAssets.groundOverworld
            }
            drawSprite(bmp, x, y, 16f, 16f)
        }
        TileType.BRICK -> {
            val bmp = when (theme) {
                LevelTheme.UNDERGROUND -> PixelArtAssets.brickUnderground
                LevelTheme.CASTLE -> PixelArtAssets.brickCastle
                else -> PixelArtAssets.brickOverworld
            }
            drawSprite(bmp, x, y, 16f, 16f)
        }
        TileType.CASTLE_BRICK -> drawSprite(PixelArtAssets.brickCastle, x, y, 16f, 16f)
        TileType.QUESTION -> {
            val bmp = when (qFrame) {
                0 -> PixelArtAssets.questionFrame0
                1 -> PixelArtAssets.questionFrame1
                else -> PixelArtAssets.questionFrame2
            }
            drawSprite(bmp, x, y, 16f, 16f)
        }
        TileType.USED_BLOCK -> {
            val bmp = if (theme == LevelTheme.UNDERGROUND) PixelArtAssets.usedBlockUnderground else PixelArtAssets.usedBlockOverworld
            drawSprite(bmp, x, y, 16f, 16f)
        }
        TileType.HARD_BLOCK -> {
            val bmp = if (theme == LevelTheme.CASTLE) PixelArtAssets.hardBlockCastle else PixelArtAssets.hardBlockOverworld
            drawSprite(bmp, x, y, 16f, 16f)
        }
        TileType.PIPE_TL -> drawSprite(if (theme == LevelTheme.UNDERGROUND) PixelArtAssets.pipeBlueTl else PixelArtAssets.pipeGreenTl, x, y, 16f, 16f)
        TileType.PIPE_TR -> drawSprite(if (theme == LevelTheme.UNDERGROUND) PixelArtAssets.pipeBlueTr else PixelArtAssets.pipeGreenTr, x, y, 16f, 16f)
        TileType.PIPE_BL -> drawSprite(if (theme == LevelTheme.UNDERGROUND) PixelArtAssets.pipeBlueBl else PixelArtAssets.pipeGreenBl, x, y, 16f, 16f)
        TileType.PIPE_BR -> drawSprite(if (theme == LevelTheme.UNDERGROUND) PixelArtAssets.pipeBlueBr else PixelArtAssets.pipeGreenBr, x, y, 16f, 16f)
        TileType.TREE_TOP_LEFT -> drawSprite(PixelArtAssets.treeTopLeft, x, y, 16f, 16f)
        TileType.TREE_TOP_MID -> drawSprite(PixelArtAssets.treeTopMid, x, y, 16f, 16f)
        TileType.TREE_TOP_RIGHT -> drawSprite(PixelArtAssets.treeTopRight, x, y, 16f, 16f)
        TileType.TREE_TRUNK -> drawSprite(PixelArtAssets.treeTrunk, x, y, 16f, 16f)
        TileType.BRIDGE -> drawSprite(PixelArtAssets.bridgeTile, x, y, 16f, 16f)
        TileType.AXE -> drawSprite(PixelArtAssets.axeTile, x, y, 16f, 16f)
        TileType.LAVA_TOP -> drawSprite(PixelArtAssets.lavaTopTile, x, y, 16f, 16f)
        TileType.LAVA_BODY -> drawSprite(PixelArtAssets.lavaBodyTile, x, y, 16f, 16f)
        else -> {}
    }
}

private fun DrawScope.drawMovingPlatform(p: MovingPlatform) {
    drawRoundRect(
        color = Color(0xFF0F172A),
        topLeft = Offset(p.x, p.y),
        size = Size(p.width, p.height),
        cornerRadius = CornerRadius(3f, 3f)
    )
    drawRoundRect(
        color = Color(0xFFFBBF24),
        topLeft = Offset(p.x + 1f, p.y + 1f),
        size = Size(p.width - 2f, p.height - 2f),
        cornerRadius = CornerRadius(2f, 2f)
    )
    drawRect(color = Color(0xFFD95B16), topLeft = Offset(p.x + 2f, p.y + 4f), size = Size(p.width - 4f, 2f))
}

private fun DrawScope.drawEnemy(e: EnemyEntity, theme: LevelTheme, animT: Float) {
    val walkStep = ((e.animTimer * 7f).toInt() % 2)
    val flash = e.hitFlashTimer > 0f
    when (e.type) {
        EnemyType.GOOMBA -> {
            val bmp = when {
                e.state == EnemyState.SQUISHED -> if (theme == LevelTheme.UNDERGROUND) PixelArtAssets.goombaUnderSquish else PixelArtAssets.goombaOverSquish
                walkStep == 0 -> if (theme == LevelTheme.UNDERGROUND) PixelArtAssets.goombaUnder1 else PixelArtAssets.goombaOver1
                else -> if (theme == LevelTheme.UNDERGROUND) PixelArtAssets.goombaUnder2 else PixelArtAssets.goombaOver2
            }
            if (e.state == EnemyState.FLIPPED_DYING) {
                withTransform({ scale(1f, -1f, pivot = Offset(e.x + 8f, e.y + 8f)) }) {
                    drawSprite(bmp, e.x - 1f, e.y, 16f, 16f)
                }
            } else {
                drawSprite(bmp, e.x - 1f, e.y, 16f, 16f)
            }
        }
        EnemyType.GREEN_KOOPA, EnemyType.RED_KOOPA, EnemyType.PARATROOPA -> {
            val isShell = e.state == EnemyState.SHELL_IDLE || e.state == EnemyState.SHELL_MOVING
            if (isShell) {
                val shellBmp = if (e.type == EnemyType.RED_KOOPA) PixelArtAssets.redShell else PixelArtAssets.greenShell
                drawSprite(shellBmp, e.x - 1f, e.y - 1f, 16f, 16f)
            } else {
                val pair = when (e.type) {
                    EnemyType.RED_KOOPA -> if (walkStep == 0) PixelArtAssets.redKoopa1 else PixelArtAssets.redKoopa2
                    EnemyType.PARATROOPA -> if (walkStep == 0) PixelArtAssets.paraKoopa1 else PixelArtAssets.paraKoopa2
                    else -> if (walkStep == 0) PixelArtAssets.greenKoopa1 else PixelArtAssets.greenKoopa2
                }
                val bmp = if (e.facingRight) pair.right else pair.left
                if (e.state == EnemyState.FLIPPED_DYING) {
                    withTransform({ scale(1f, -1f, pivot = Offset(e.x + 8f, e.y + 10f)) }) {
                        drawSprite(bmp, e.x - 1f, e.y - 3f, 16f, 24f)
                    }
                } else {
                    drawSprite(bmp, e.x - 1f, e.y - 3f, 16f, 24f)
                }
            }
        }
        EnemyType.BUZZY_BEETLE -> {
            val isShell = e.state == EnemyState.SHELL_IDLE || e.state == EnemyState.SHELL_MOVING
            val bmp = if (isShell) PixelArtAssets.buzzyShell else if (e.facingRight) PixelArtAssets.buzzyWalk.right else PixelArtAssets.buzzyWalk.left
            drawSprite(bmp, e.x - 1f, e.y, 16f, 16f)
        }
        EnemyType.PODOBOO -> {
            val bmp = if ((animT * 10f).toInt() % 2 == 0) PixelArtAssets.fireballA else PixelArtAssets.fireballB
            drawCircle(Color(0x55FB923C), radius = 10f, center = Offset(e.x + 6f, e.y + 7f))
            drawSprite(bmp, e.x - 1f, e.y, 14f, 16f)
        }
        EnemyType.BOWSER -> {
            val bmp = if (e.facingRight) PixelArtAssets.bowserSprite.right else PixelArtAssets.bowserSprite.left
            if (flash) {
                drawCircle(Color(0x66FFFFFF), radius = 16f, center = Offset(e.x + 12f, e.y + 12f))
            }
            if (e.state == EnemyState.FLIPPED_DYING) {
                withTransform({ scale(1f, -1f, pivot = Offset(e.x + 12f, e.y + 12f)) }) {
                    drawSprite(bmp, e.x - 2f, e.y - 2f, 28f, 28f)
                }
            } else {
                drawSprite(bmp, e.x - 2f, e.y - 2f, 28f, 28f)
            }
            // Bowser Boss HP Bar
            if (e.state != EnemyState.FLIPPED_DYING) {
                val ratio = (e.hp / 15f).coerceIn(0f, 1f)
                drawRect(Color(0xAA000000), Offset(e.x - 2f, e.y - 7f), Size(28f, 3.5f))
                drawRect(Color(0xFFEF4444), Offset(e.x - 1.5f, e.y - 6.5f), Size(27f * ratio, 2.5f))
            }
        }
        EnemyType.PIRANHA_PLANT -> {}
    }
}

private fun DrawScope.drawFlagpole(flagpoleX: Float, flagY: Float) {
    val poleCenterX = flagpoleX + 7f
    drawRect(color = Color(0xFF86EFAC), topLeft = Offset(poleCenterX - 1.5f, 36f), size = Size(3f, 12f * TILE_SIZE - 36f))
    drawCircle(color = Color(0xFF10B981), radius = 4.5f, center = Offset(poleCenterX, 34f))
    drawCircle(color = Color(0xFF86EFAC), radius = 2f, center = Offset(poleCenterX - 1f, 33f))
    val path = Path().apply {
        moveTo(poleCenterX - 1.5f, flagY)
        lineTo(poleCenterX - 18f, flagY + 7f)
        lineTo(poleCenterX - 1.5f, flagY + 14f)
        close()
    }
    drawPath(path, color = Color(0xFFFCFCFC))
    drawCircle(color = Color(0xFF10B981), radius = 3f, center = Offset(poleCenterX - 8f, flagY + 7f))
}

private fun DrawScope.drawToadCharacter(x: Float, y: Float) {
    drawOval(color = Color(0xFFFCFCFC), topLeft = Offset(x, y), size = Size(16f, 10f))
    drawCircle(color = Color(0xFFE53935), radius = 2.5f, center = Offset(x + 4f, y + 4f))
    drawCircle(color = Color(0xFFE53935), radius = 2.5f, center = Offset(x + 12f, y + 4f))
    drawRect(color = Color(0xFFFFC188), topLeft = Offset(x + 3f, y + 9f), size = Size(10f, 6f))
    drawRect(color = Color(0xFF000000), topLeft = Offset(x + 5f, y + 11f), size = Size(1.5f, 2.5f))
    drawRect(color = Color(0xFF000000), topLeft = Offset(x + 9.5f, y + 11f), size = Size(1.5f, 2.5f))
    drawRect(color = Color(0xFF2563EB), topLeft = Offset(x + 3f, y + 15f), size = Size(10f, 5f))
}

private fun DrawScope.drawScenery(scenery: List<SceneryObject>, camX: Float, viewportW: Float) {
    for (s in scenery) {
        val x = s.tileX * TILE_SIZE
        val y = s.tileY * TILE_SIZE
        if (x + 96f < camX || x - 32f > camX + viewportW) continue
        when (s.type) {
            SceneryType.CLOUD_SMALL, SceneryType.CLOUD_MED, SceneryType.CLOUD_LARGE -> {
                val puffs = when (s.type) {
                    SceneryType.CLOUD_SMALL -> 1
                    SceneryType.CLOUD_MED -> 2
                    else -> 3
                }
                val w = puffs * 18f + 12f
                drawRoundRect(Color(0xEEFFFFFF), Offset(x, y), Size(w, 16f), CornerRadius(8f, 8f))
                for (i in 0 until puffs) {
                    drawCircle(Color(0xEEFFFFFF), 10f, Offset(x + 14f + i * 16f, y + 2f))
                }
            }
            SceneryType.BUSH_SMALL, SceneryType.BUSH_MED, SceneryType.BUSH_LARGE -> {
                val puffs = when (s.type) {
                    SceneryType.BUSH_SMALL -> 1
                    SceneryType.BUSH_MED -> 2
                    else -> 3
                }
                val w = puffs * 16f + 12f
                drawRoundRect(Color(0xFF4ADE80), Offset(x, y - 12f), Size(w, 12f), CornerRadius(6f, 6f))
                for (i in 0 until puffs) {
                    drawCircle(Color(0xFF22C55E), 8f, Offset(x + 12f + i * 14f, y - 10f))
                }
            }
            SceneryType.HILL_SMALL, SceneryType.HILL_LARGE -> {
                val h = if (s.type == SceneryType.HILL_LARGE) 34f else 20f
                val w = if (s.type == SceneryType.HILL_LARGE) 76f else 46f
                val path = Path().apply {
                    moveTo(x, y)
                    lineTo(x + w * 0.42f, y - h)
                    quadraticTo(x + w * 0.5f, y - h - 5f, x + w * 0.58f, y - h)
                    lineTo(x + w, y)
                    close()
                }
                drawPath(path, color = Color(0xFF16A34A))
                drawCircle(color = Color(0xFF14532D), radius = 2.5f, center = Offset(x + w * 0.45f, y - h * 0.45f))
                drawCircle(color = Color(0xFF14532D), radius = 2.5f, center = Offset(x + w * 0.62f, y - h * 0.30f))
            }
            SceneryType.CASTLE -> {
                val cw = 80f; val ch = 80f; val top = y - ch
                drawRect(color = Color(0xFFD95B16), topLeft = Offset(x, y - 48f), size = Size(cw, 48f))
                drawRect(color = Color(0xFFD95B16), topLeft = Offset(x + 16f, top + 12f), size = Size(48f, 36f))
                for (i in 0..4) drawRect(Color(0xFFD95B16), Offset(x + i * 16f, y - 54f), Size(10f, 6f))
                for (i in 0..2) drawRect(Color(0xFFD95B16), Offset(x + 16f + i * 18f, top + 6f), Size(10f, 6f))
                drawRect(color = Color(0xFF0B0E14), topLeft = Offset(x + 30f, y - 24f), size = Size(20f, 24f))
                drawCircle(color = Color(0xFF0B0E14), radius = 10f, center = Offset(x + 40f, y - 24f))
                drawRect(color = Color(0xFF0B0E14), topLeft = Offset(x + 24f, top + 22f), size = Size(8f, 12f))
                drawRect(color = Color(0xFF0B0E14), topLeft = Offset(x + 48f, top + 22f), size = Size(8f, 12f))
            }
        }
    }
}
