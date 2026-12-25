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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.game.engine.GameEngine
import com.example.game.model.*
import com.example.game.sprites.ClassicHdWeaponSprites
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

        val minVisibleWorldW = 280f
        val heightScale = size.height / WORLD_HEIGHT_PX
        val widthScale = size.width / minVisibleWorldW
        val scale = minOf(heightScale, widthScale)
        val worldViewportW = size.width / scale
        val visibleWorldH = size.height / scale
        val worldTopOffset = if (visibleWorldH > WORLD_HEIGHT_PX + 1f) {
            (visibleWorldH - WORLD_HEIGHT_PX) * 0.42f
        } else 0f
        onViewportWorldWidthChanged(worldViewportW)

        val area = engine.activeArea
        val camX = engine.cameraX
        val animT = engine.globalAnimTimer

        // 1. Rich HD Atmospheric Background Gradient (All 33 Biomes)
        val skyBrush = when (area.theme) {
            LevelTheme.OVERWORLD -> Brush.verticalGradient(listOf(Color(0xFF2563EB), Color(0xFF60A5FA), Color(0xFFBFDBFE)))
            LevelTheme.ATHLETIC -> Brush.verticalGradient(listOf(Color(0xFF1E3A8A), Color(0xFF3B82F6), Color(0xFFFDE68A)))
            LevelTheme.UNDERGROUND -> Brush.verticalGradient(listOf(Color(0xFF020617), Color(0xFF0F172A), Color(0xFF1E293B)))
            LevelTheme.CASTLE -> Brush.verticalGradient(listOf(Color(0xFF09050A), Color(0xFF1F0A0A), Color(0xFF450A0A)))
            LevelTheme.FOREST -> Brush.verticalGradient(listOf(Color(0xFF064E3B), Color(0xFF047857), Color(0xFF6EE7B7)))
            LevelTheme.UNDERWATER -> Brush.verticalGradient(listOf(Color(0xFF0C4A6E), Color(0xFF0284C7), Color(0xFF38BDF8)))
            LevelTheme.ICE -> Brush.verticalGradient(listOf(Color(0xFF0369A1), Color(0xFF7DD3FC), Color(0xFFE0F2FE)))
            LevelTheme.FIRE_LAND -> Brush.verticalGradient(listOf(Color(0xFF450A0A), Color(0xFF991B1B), Color(0xFFEA580C)))
            LevelTheme.DESERT -> Brush.verticalGradient(listOf(Color(0xFF78350F), Color(0xFFD97706), Color(0xFFFDE68A)))
            LevelTheme.SKY_ISLANDS -> Brush.verticalGradient(listOf(Color(0xFF1D4ED8), Color(0xFF60A5FA), Color(0xFFF8FAFC)))
            LevelTheme.DARK_CAVES -> Brush.verticalGradient(listOf(Color(0xFF020617), Color(0xFF0F172A), Color(0xFF115E59)))
            LevelTheme.STORM_LAND -> Brush.verticalGradient(listOf(Color(0xFF0F172A), Color(0xFF1E3A8A), Color(0xFF38BDF8)))
            LevelTheme.ABANDONED_CITY -> Brush.verticalGradient(listOf(Color(0xFF1E293B), Color(0xFF334155), Color(0xFF64748B)))
            LevelTheme.SHADOW_WORLD -> Brush.verticalGradient(listOf(Color(0xFF020617), Color(0xFF1E1B4B), Color(0xFF4C1D95)))
            LevelTheme.DARK_CASTLE -> Brush.verticalGradient(listOf(Color(0xFF020617), Color(0xFF3B0764), Color(0xFF581C87)))
            LevelTheme.ANCIENT_WORLD -> Brush.verticalGradient(listOf(Color(0xFF451A03), Color(0xFF92400E), Color(0xFFF59E0B)))
            LevelTheme.SECRET_REALM -> Brush.verticalGradient(listOf(Color(0xFF09050A), Color(0xFF4C0519), Color(0xFF9D174D)))
            LevelTheme.CANDY_VOID -> Brush.verticalGradient(listOf(Color(0xFF500724), Color(0xFFBE185D), Color(0xFFFBCFE8)))
            LevelTheme.CLOCKWORK_GEARS -> Brush.verticalGradient(listOf(Color(0xFF27170A), Color(0xFF78350F), Color(0xFFD97706)))
            LevelTheme.CRYSTAL_ABYSS -> Brush.verticalGradient(listOf(Color(0xFF042F2E), Color(0xFF0E7490), Color(0xFF67E8F9)))
            LevelTheme.BONE_GRAVEYARD -> Brush.verticalGradient(listOf(Color(0xFF090D16), Color(0xFF1E293B), Color(0xFF64748B)))
            LevelTheme.NEON_CYBERGRID -> Brush.verticalGradient(listOf(Color(0xFF030712), Color(0xFF0F172A), Color(0xFF0D9488)))
            LevelTheme.MUSHROOM_GALAXY -> Brush.verticalGradient(listOf(Color(0xFF1E1B4B), Color(0xFF6B21A8), Color(0xFFF0ABFC)))
            LevelTheme.MIRROR_LABYRINTH -> Brush.verticalGradient(listOf(Color(0xFF0F172A), Color(0xFF1D4ED8), Color(0xFFDBEAFE)))
            LevelTheme.MAGMA_FACTORY -> Brush.verticalGradient(listOf(Color(0xFF1C0A0A), Color(0xFF7F1D1D), Color(0xFFF97316)))
            LevelTheme.HAUNTED_OCEAN -> Brush.verticalGradient(listOf(Color(0xFF022C22), Color(0xFF065F46), Color(0xFF34D399)))
            LevelTheme.ORIGAMI_SKY -> Brush.verticalGradient(listOf(Color(0xFF0369A1), Color(0xFF38BDF8), Color(0xFFFEF08A)))
            LevelTheme.GRAVITY_RIFT -> Brush.verticalGradient(listOf(Color(0xFF030712), Color(0xFF312E81), Color(0xFF818CF8)))
            LevelTheme.TOXIC_JUNGLE -> Brush.verticalGradient(listOf(Color(0xFF052E16), Color(0xFF365314), Color(0xFF84CC16)))
            LevelTheme.OBSIDIAN_CITADEL -> Brush.verticalGradient(listOf(Color(0xFF09050A), Color(0xFF3B0764), Color(0xFFBE123C)))
            LevelTheme.GOLDEN_MIRAGE -> Brush.verticalGradient(listOf(Color(0xFF451A03), Color(0xFFB45309), Color(0xFFFDE047)))
            LevelTheme.CHRONO_CHAOS -> Brush.verticalGradient(listOf(Color(0xFF0F172A), Color(0xFF5B21B6), Color(0xFF06B6D4)))
            LevelTheme.OMEGA_THRONE -> Brush.verticalGradient(listOf(Color(0xFF030005), Color(0xFF4C0519), Color(0xFFDC2626)))
        }
        drawRect(brush = skyBrush, size = size)

        // Seamless lower bedrock backdrop in tall portrait fullscreen so controls sit on a cohesive ground deck
        if (worldTopOffset > 0f) {
            val floorStartPx = (worldTopOffset + WORLD_HEIGHT_PX - 2f) * scale
            val groundBaseTop = when (area.theme) {
                LevelTheme.UNDERGROUND, LevelTheme.DARK_CAVES, LevelTheme.BONE_GRAVEYARD,
                LevelTheme.GRAVITY_RIFT, LevelTheme.NEON_CYBERGRID -> Color(0xFF0B1120)
                LevelTheme.CASTLE, LevelTheme.FIRE_LAND, LevelTheme.MAGMA_FACTORY,
                LevelTheme.OBSIDIAN_CITADEL, LevelTheme.OMEGA_THRONE -> Color(0xFF1E0B0B)
                LevelTheme.ICE, LevelTheme.CRYSTAL_ABYSS -> Color(0xFF0C243A)
                LevelTheme.DESERT, LevelTheme.GOLDEN_MIRAGE, LevelTheme.ANCIENT_WORLD -> Color(0xFF2D1908)
                LevelTheme.FOREST, LevelTheme.TOXIC_JUNGLE, LevelTheme.HAUNTED_OCEAN -> Color(0xFF082117)
                else -> Color(0xFF141B29)
            }
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(groundBaseTop.copy(alpha = 0.92f), Color(0xFF050811)),
                    startY = floorStartPx,
                    endY = size.height
                ),
                topLeft = Offset(0f, floorStartPx),
                size = Size(size.width, (size.height - floorStartPx).coerceAtLeast(0f))
            )
            // Subtle crisp ground divider highlight separating gameplay floor from translucent control zone
            drawLine(
                color = Color(0x5594A3B8),
                start = Offset(0f, floorStartPx),
                end = Offset(size.width, floorStartPx),
                strokeWidth = 2f
            )
        }

        if (engine.slowMoTimer > 0f) {
            drawRect(color = Color(0x2838BDF8), size = size)
        }

        withTransform({
            scale(scaleX = scale, scaleY = scale, pivot = Offset.Zero)
            translate(left = -camX + engine.screenShakeX, top = worldTopOffset + engine.screenShakeY)
        }) {
            // 2. Parallax Distant Mountains / Cavern Pillars
            drawParallaxBackdrop(area.theme, engine.world, camX, worldViewportW)

            // 2b. Ambient Weather Particles
            for (wp in engine.weatherParticles) {
                if (area.weather == WeatherType.RAIN || area.weather == WeatherType.THUNDERSTORM) {
                    drawLine(
                        color = Color(wp.colorArgb),
                        start = Offset(camX + wp.x, wp.y),
                        end = Offset(camX + wp.x - 2f, wp.y + 7f),
                        strokeWidth = 1.2f
                    )
                } else {
                    drawCircle(
                        color = Color(wp.colorArgb),
                        radius = wp.size,
                        center = Offset(camX + wp.x, wp.y)
                    )
                }
            }

            // 3. Foreground Scenery (Clouds, Hills, Bushes, Castle)
            drawScenery(area.scenery, area.theme, engine.world, camX, worldViewportW)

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
                    drawTile(cell.type, area.theme, drawX, drawY, qFrame, animT, cell.checkpointActivated, engine.world)
                }
            }

            // 7a. Ground Hazard Zones (Fire trail, Lava pool, Ice bridge, Thorn vines)
            for (hz in engine.groundHazards) {
                val hx = hz.x - hz.width * 0.5f
                when (hz.kind) {
                    HazardKind.FIRE_TRAIL, HazardKind.LAVA_POOL -> {
                        drawRoundRect(
                            color = Color(0xBBFB923C),
                            topLeft = Offset(hx, hz.y - 5f),
                            size = Size(hz.width, 6f),
                            cornerRadius = CornerRadius(3f, 3f)
                        )
                        drawRoundRect(
                            color = Color(0xFFFEF08A),
                            topLeft = Offset(hx + 3f, hz.y - 3f),
                            size = Size((hz.width - 6f).coerceAtLeast(4f), 2.5f),
                            cornerRadius = CornerRadius(2f, 2f)
                        )
                    }
                    HazardKind.ICE_BRIDGE -> {
                        drawRoundRect(
                            color = Color(0xCC67E8F9),
                            topLeft = Offset(hx, hz.y - 4f),
                            size = Size(hz.width, 4f),
                            cornerRadius = CornerRadius(2f, 2f)
                        )
                    }
                    HazardKind.THORN_VINES -> {
                        drawRoundRect(
                            color = Color(0xCC16A34A),
                            topLeft = Offset(hx, hz.y - 6f),
                            size = Size(hz.width, 6f),
                            cornerRadius = CornerRadius(2f, 2f)
                        )
                        drawLine(Color(0xFF86EFAC), Offset(hx, hz.y - 5f), Offset(hx + hz.width, hz.y - 2f), 1.4f)
                    }
                }
            }

            // 7b. Conveyor Belts, Bounce Spring Pads, Falling Platforms, TNT Crates
            for (cz in area.conveyorZones) {
                if (cz.x + cz.width < camX || cz.x > camX + worldViewportW) continue
                drawRoundRect(
                    color = Color(0xFF1E293B),
                    topLeft = Offset(cz.x, cz.y),
                    size = Size(cz.width, 6f),
                    cornerRadius = CornerRadius(2f, 2f)
                )
                val shift = ((animT * cz.speed) % 10f).let { if (it < 0f) it + 10f else it }
                var ax = cz.x + shift
                while (ax < cz.x + cz.width - 4f) {
                    drawRect(
                        color = if (cz.speed >= 0f) Color(0xFF38BDF8) else Color(0xFFF97316),
                        topLeft = Offset(ax, cz.y + 1.5f),
                        size = Size(4f, 3f)
                    )
                    ax += 10f
                }
            }

            for (bp in area.bouncePads) {
                if (bp.x + bp.width < camX || bp.x > camX + worldViewportW) continue
                val h = if (bp.compressTimer > 0f) 7f else 12f
                val y = if (bp.compressTimer > 0f) bp.y + 5f else bp.y
                drawSprite(PixelArtAssets.springPadSprite, bp.x, y, bp.width, h)
            }

            for (fp in area.fallingPlatforms) {
                if (fp.gone || fp.x + fp.width < camX || fp.x > camX + worldViewportW) continue
                val shake = if (fp.triggered && !fp.falling) sin(animT * 55f) * 1.4f else 0f
                drawRoundRect(
                    color = if (fp.triggered) Color(0xFFEF4444) else Color(0xFF94A3B8),
                    topLeft = Offset(fp.x + shake, fp.y),
                    size = Size(fp.width, fp.height),
                    cornerRadius = CornerRadius(2f, 2f)
                )
                drawRect(
                    color = Color(0xFF334155),
                    topLeft = Offset(fp.x + 2f + shake, fp.y + 2f),
                    size = Size(fp.width - 4f, 2.5f)
                )
            }

            for (tc in area.tntCrates) {
                if (tc.exploded || tc.x + 16f < camX || tc.x > camX + worldViewportW) continue
                if (tc.triggered && ((animT * 24f).toInt() % 2 == 0)) {
                    drawCircle(Color(0x88EF4444), radius = 12f, center = Offset(tc.x + 8f, tc.y + 8f))
                }
                drawSprite(PixelArtAssets.tntCrateSprite, tc.x, tc.y, 16f, 16f)
            }

            // 8. Moving Platforms
            for (p in area.platforms) {
                if (p.x + p.width >= camX && p.x <= camX + worldViewportW) {
                    drawMovingPlatform(p)
                }
            }

            // 9. Items & Block Coins with Glow / Parachute Supply Drop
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
                if (item.parachute) {
                    drawArc(
                        color = Color(0xFFF8FAFC),
                        startAngle = 180f,
                        sweepAngle = 180f,
                        useCenter = true,
                        topLeft = Offset(item.x - 1f, item.y - 14f),
                        size = Size(18f, 12f)
                    )
                    drawLine(Color(0xFFCBD5E1), Offset(item.x + 1f, item.y - 8f), Offset(item.x + 6f, item.y), 1f)
                    drawLine(Color(0xFFCBD5E1), Offset(item.x + 15f, item.y - 8f), Offset(item.x + 10f, item.y), 1f)
                }
                if (item.type == ItemType.STATIC_COIN || item.type == ItemType.STARMAN || item.type == ItemType.SHIELD_ORB || item.rarity != WeaponRarity.COMMON) {
                    val glow = when {
                        item.type == ItemType.SHIELD_ORB -> Color(0x4438BDF8)
                        item.rarity == WeaponRarity.MYTHIC -> Color(0x66F43F5E)
                        item.rarity == WeaponRarity.LEGENDARY -> Color(0x55FACC15)
                        item.rarity == WeaponRarity.EPIC -> Color(0x55A78BFA)
                        else -> Color(0x38FACC15)
                    }
                    drawCircle(color = glow, radius = 10.5f, center = Offset(item.x + 8f, item.y + 8f))
                }
                val bmp = when (item.type) {
                    ItemType.STATIC_COIN -> coinFrame
                    ItemType.SUPER_MUSHROOM -> PixelArtAssets.superMushroom
                    ItemType.ONE_UP_MUSHROOM -> PixelArtAssets.oneUpMushroom
                    ItemType.FIRE_FLOWER -> if ((animT * 8f).toInt() % 2 == 0) PixelArtAssets.fireFlowerA else PixelArtAssets.fireFlowerB
                    ItemType.STARMAN -> if ((animT * 10f).toInt() % 2 == 0) PixelArtAssets.starmanA else PixelArtAssets.starmanB
                    ItemType.SHIELD_ORB -> PixelArtAssets.shieldOrbSprite
                    ItemType.FLYING_LEAF -> PixelArtAssets.flyingLeafSprite
                    ItemType.ICE_FLOWER -> PixelArtAssets.iceFlowerSprite
                    ItemType.SPEED_MUSHROOM -> PixelArtAssets.speedMushroomSprite
                    ItemType.ARMOR_MUSHROOM -> PixelArtAssets.armorMushroomSprite
                    ItemType.EXPLOSIVE_MUSHROOM -> PixelArtAssets.explosiveMushroomSprite
                    ItemType.ELECTRIC_FLOWER -> PixelArtAssets.electricFlowerSprite
                    ItemType.POISON_FLOWER -> PixelArtAssets.poisonFlowerSprite
                    ItemType.WEAPON_CRATE -> PixelArtAssets.weaponCrateSprite
                    ItemType.AMMO_CRATE -> PixelArtAssets.ammoCrateSprite
                    ItemType.HEALTH_HEART -> PixelArtAssets.healthHeartSprite
                    ItemType.YOSHI_EGG -> PixelArtAssets.yoshiEggSprite
                    ItemType.ELEMENT_ORB_FIRE -> PixelArtAssets.elementOrbFire
                    ItemType.ELEMENT_ORB_WATER -> PixelArtAssets.elementOrbWater
                    ItemType.ELEMENT_ORB_EARTH -> PixelArtAssets.elementOrbEarth
                    ItemType.ELEMENT_ORB_WIND -> PixelArtAssets.elementOrbWind
                    ItemType.GIANT_MUSHROOM -> PixelArtAssets.giantMushroomSprite
                    ItemType.INVISIBILITY_MUSHROOM -> PixelArtAssets.invisibilityMushroomSprite
                    ItemType.MULTI_JUMP_MUSHROOM -> PixelArtAssets.multiJumpMushroomSprite
                    ItemType.MAGNET_MUSHROOM -> PixelArtAssets.magnetMushroomSprite
                    ItemType.WIND_FLOWER -> PixelArtAssets.windFlowerSprite
                    ItemType.SHADOW_FLOWER -> PixelArtAssets.shadowFlowerSprite
                    ItemType.LIGHT_FLOWER -> PixelArtAssets.lightFlowerSprite
                    ItemType.ENERGY_ELIXIR -> PixelArtAssets.energyElixirSprite
                    ItemType.REVIVAL_TOTEM -> PixelArtAssets.revivalTotemSprite
                    ItemType.MYTHIC_RELIC -> PixelArtAssets.mythicRelicSprite
                    ItemType.TREASURE_CHEST -> PixelArtAssets.treasureChestSprite
                }
                drawSprite(bmp, item.x, item.y, 16f, 16f)
            }

            // 10. Enemies, Mini-Bosses & Bosses
            val activeBoss = engine.getActiveBoss()
            val arenaBounds = engine.getBossArenaBounds()
            if (arenaBounds != null) {
                val (lockLeft, lockRight) = arenaBounds
                val pulse = 0.6f + 0.35f * sin(animT * 7f).toFloat()
                listOf(lockLeft, lockRight).forEach { bx ->
                    if (bx + 16f >= camX && bx - 16f <= camX + worldViewportW) {
                        drawLine(
                            color = Color(0xFFEF4444).copy(alpha = 0.30f * pulse),
                            start = Offset(bx, 18f),
                            end = Offset(bx, 13f * TILE_SIZE),
                            strokeWidth = 9f
                        )
                        drawLine(
                            color = Color(0xFFFCA5A5).copy(alpha = 0.85f * pulse),
                            start = Offset(bx, 18f),
                            end = Offset(bx, 13f * TILE_SIZE),
                            strokeWidth = 2.6f
                        )
                    }
                }
            } else {
                area.bossArenaStopX?.let { stopX ->
                    if (activeBoss != null && stopX + 12f >= camX && stopX - 12f <= camX + worldViewportW) {
                        drawLine(
                            color = Color(0xCCEF4444),
                            start = Offset(stopX, 32f),
                            end = Offset(stopX, 13f * TILE_SIZE),
                            strokeWidth = 3f
                        )
                    }
                }
            }
            for (e in area.enemies) {
                if (e.dead || e.type == EnemyType.PIRANHA_PLANT) continue
                if (e.x + 44f < camX || e.x > camX + worldViewportW + 44f) continue
                drawEnemy(e, area.theme, animT, popupPaint)
            }

            // 11. World-Unique Rotating Hazards (Fire Bar, Poison Whip, Ice Wheel, Tesla Rotor, Desert Pinwheel, Shadow Scythe, Gear Blade, Abyss Ring)
            for (bar in area.fireBars) {
                if (bar.centerX + 80f < camX || bar.centerX - 80f > camX + worldViewportW) continue
                val kind = bar.kind
                val primary = Color(kind.primaryColorArgb)
                val secondary = Color(kind.secondaryColorArgb)
                val arms = bar.arms.coerceIn(1, 4)

                // Central rotating pivot hub
                drawCircle(Color(0xFF0B1220), radius = 5.5f, center = Offset(bar.centerX, bar.centerY))
                drawCircle(primary, radius = 3.6f, center = Offset(bar.centerX, bar.centerY))

                for (armIdx in 0 until arms) {
                    val armAngle = bar.angle + (armIdx * (Math.PI * 2.0) / arms).toFloat()
                    val cosA = cos(armAngle)
                    val sinA = sin(armAngle)
                    val tipDist = (bar.count - 1).coerceAtLeast(1) * bar.radiusStep
                    val tipX = bar.centerX + cosA * tipDist
                    val tipY = bar.centerY + sinA * tipDist

                    when (kind) {
                        RotatingHazardKind.FIRE_BAR -> {
                            val fb = if ((animT * 12f).toInt() % 2 == 0) PixelArtAssets.fireballA else PixelArtAssets.fireballB
                            for (i in 0 until bar.count) {
                                val dist = i * bar.radiusStep
                                val fx = bar.centerX + cosA * dist - 4f
                                val fy = bar.centerY + sinA * dist - 4f
                                drawCircle(Color(0x44FB923C), radius = 6f, center = Offset(fx + 4f, fy + 4f))
                                drawSprite(fb, fx, fy, 8f, 8f)
                            }
                        }
                        RotatingHazardKind.POISON_WHIP -> {
                            // Glowing toxic vine stem + thorny spore bulbs
                            drawLine(Color(0xFF365314), Offset(bar.centerX, bar.centerY), Offset(tipX, tipY), strokeWidth = 3.5f)
                            for (i in 1 until bar.count) {
                                val dist = i * bar.radiusStep
                                val fx = bar.centerX + cosA * dist
                                val fy = bar.centerY + sinA * dist
                                drawCircle(primary.copy(alpha = 0.35f), radius = 6f, center = Offset(fx, fy))
                                drawCircle(if (i % 2 == 0) primary else secondary, radius = if (i == bar.count - 1) 4.8f else 3.2f, center = Offset(fx, fy))
                            }
                        }
                        RotatingHazardKind.ICE_SHARD_WHEEL -> {
                            // Sharp crystalline icicle lance
                            drawLine(secondary, Offset(bar.centerX, bar.centerY), Offset(tipX, tipY), strokeWidth = 3.2f)
                            for (i in 1 until bar.count) {
                                val dist = i * bar.radiusStep
                                val fx = bar.centerX + cosA * dist
                                val fy = bar.centerY + sinA * dist
                                val diamond = Path().apply {
                                    moveTo(fx + cosA * 4.5f, fy + sinA * 4.5f)
                                    lineTo(fx - sinA * 3.8f, fy + cosA * 3.8f)
                                    lineTo(fx - cosA * 3.5f, fy - sinA * 3.5f)
                                    lineTo(fx + sinA * 3.8f, fy - cosA * 3.8f)
                                    close()
                                }
                                drawPath(diamond, if (i == bar.count - 1) secondary else primary)
                            }
                        }
                        RotatingHazardKind.ELECTRIC_ROTOR -> {
                            // Crackling jagged Tesla plasma arc
                            var prevX = bar.centerX
                            var prevY = bar.centerY
                            for (i in 1 until bar.count) {
                                val dist = i * bar.radiusStep
                                val jitter = if ((animT * 24f + i + armIdx).toInt() % 2 == 0) 2.5f else -2.5f
                                val fx = bar.centerX + cosA * dist - sinA * jitter
                                val fy = bar.centerY + sinA * dist + cosA * jitter
                                drawLine(secondary.copy(alpha = 0.55f), Offset(prevX, prevY), Offset(fx, fy), strokeWidth = 5f)
                                drawLine(primary, Offset(prevX, prevY), Offset(fx, fy), strokeWidth = 2f)
                                prevX = fx
                                prevY = fy
                            }
                            drawCircle(primary, radius = 4.6f, center = Offset(tipX, tipY))
                            drawCircle(Color.White, radius = 2.2f, center = Offset(tipX, tipY))
                        }
                        RotatingHazardKind.SAND_WHIRLWIND -> {
                            // Golden scimitar whirlwind blade
                            drawLine(Color(0xFF92400E), Offset(bar.centerX, bar.centerY), Offset(tipX, tipY), strokeWidth = 2.8f)
                            for (i in 1 until bar.count) {
                                val dist = i * bar.radiusStep
                                val fx = bar.centerX + cosA * dist
                                val fy = bar.centerY + sinA * dist
                                drawCircle(secondary.copy(alpha = 0.30f), radius = 6.2f, center = Offset(fx, fy))
                                drawCircle(if (i == bar.count - 1) secondary else primary, radius = if (i == bar.count - 1) 4.4f else 2.8f, center = Offset(fx, fy))
                            }
                        }
                        RotatingHazardKind.SHADOW_SCYTHE -> {
                            // Dark violet-crimson scythe beam with glowing crescent tip
                            drawLine(Color(0xFF3B0764), Offset(bar.centerX, bar.centerY), Offset(tipX, tipY), strokeWidth = 3.5f)
                            drawLine(primary, Offset(bar.centerX, bar.centerY), Offset(tipX, tipY), strokeWidth = 1.6f)
                            drawCircle(secondary.copy(alpha = 0.45f), radius = 7.5f, center = Offset(tipX, tipY))
                            drawCircle(secondary, radius = 4.6f, center = Offset(tipX, tipY))
                            drawCircle(Color(0xFF090512), radius = 2.2f, center = Offset(tipX - cosA * 1.5f, tipY - sinA * 1.5f))
                        }
                        RotatingHazardKind.GEAR_BLADE -> {
                            // Steel rod + spinning brass saw-gear teeth
                            drawLine(secondary, Offset(bar.centerX, bar.centerY), Offset(tipX, tipY), strokeWidth = 3.6f)
                            for (i in 1 until bar.count) {
                                val dist = i * bar.radiusStep
                                val fx = bar.centerX + cosA * dist
                                val fy = bar.centerY + sinA * dist
                                drawCircle(Color(0xFF1E293B), radius = 4.2f, center = Offset(fx, fy))
                                drawCircle(if (i == bar.count - 1) Color(0xFFEF4444) else primary, radius = 2.6f, center = Offset(fx, fy))
                            }
                        }
                        RotatingHazardKind.ABYSS_JELLY_RING -> {
                            // Glowing undulating sea-urchin electric tentacle
                            drawLine(primary.copy(alpha = 0.55f), Offset(bar.centerX, bar.centerY), Offset(tipX, tipY), strokeWidth = 3.2f)
                            for (i in 1 until bar.count) {
                                val pulse = 1f + sin(animT * 6f + i).toFloat() * 0.14f
                                val dist = i * bar.radiusStep * pulse
                                val fx = bar.centerX + cosA * dist
                                val fy = bar.centerY + sinA * dist
                                drawCircle(secondary.copy(alpha = 0.40f), radius = 5.4f, center = Offset(fx, fy))
                                drawCircle(primary, radius = 3.0f, center = Offset(fx, fy))
                            }
                        }
                    }
                }
            }

            for (bf in engine.bowserFires) {
                val frame = if ((bf.animTimer * 12f).toInt() % 2 == 0) PixelArtAssets.fireballA else PixelArtAssets.fireballB
                drawCircle(Color(0x44EF4444), radius = 11f, center = Offset(bf.x + 9f, bf.y + 5f))
                drawSprite(frame, bf.x, bf.y, 18f, 10f)
            }

            for (bp in engine.bossProjectiles) {
                when (bp.kind) {
                    BossProjectileKind.ROCK -> {
                        drawCircle(Color(0x3394A3B8), radius = 7f, center = Offset(bp.x + 5f, bp.y + 5f))
                        drawSprite(PixelArtAssets.bossRockSprite, bp.x, bp.y, 11f, 11f)
                    }
                    BossProjectileKind.SPEAR -> {
                        val spearBmp = if (bp.vx >= 0f) PixelArtAssets.bossSpearSprite.right else PixelArtAssets.bossSpearSprite.left
                        drawSprite(spearBmp, bp.x, bp.y, 14f, 6f)
                    }
                    BossProjectileKind.DRAGON_FIRE -> {
                        val frame = if ((bp.animTimer * 14f).toInt() % 2 == 0) PixelArtAssets.fireballA else PixelArtAssets.fireballB
                        drawCircle(Color(0x66EF4444), radius = 10f, center = Offset(bp.x + 7f, bp.y + 5f))
                        drawSprite(frame, bp.x, bp.y, 15f, 10f)
                    }
                    BossProjectileKind.HAMMER -> {
                        withTransform({
                            rotate(bp.animTimer * 540f, pivot = Offset(bp.x + 4f, bp.y + 4f))
                        }) {
                            drawSprite(PixelArtAssets.hammerProjectileSprite, bp.x, bp.y, 8f, 8f)
                        }
                    }
                    BossProjectileKind.BOMB_DROP -> {
                        val lit = (bp.animTimer * 16f).toInt() % 2 == 0
                        drawCircle(if (lit) Color(0xFFEF4444) else Color(0xFF1E293B), radius = 4.5f, center = Offset(bp.x + 4f, bp.y + 4f))
                        drawCircle(Color(0xFFFACC15), radius = 1.6f, center = Offset(bp.x + 4f, bp.y))
                    }
                    BossProjectileKind.DARK_ORB -> {
                        drawCircle(Color(0x66A855F7), radius = 9f, center = Offset(bp.x + 5f, bp.y + 5f))
                        drawCircle(Color(0xFFC084FC), radius = 5f, center = Offset(bp.x + 5f, bp.y + 5f))
                        drawCircle(Color.White, radius = 2.2f, center = Offset(bp.x + 5f, bp.y + 5f))
                    }
                    BossProjectileKind.ICE_SHARD -> {
                        drawCircle(Color(0x6638BDF8), radius = 8f, center = Offset(bp.x + 5f, bp.y + 5f))
                        drawCircle(Color(0xFFE0F2FE), radius = 4f, center = Offset(bp.x + 5f, bp.y + 5f))
                    }
                    BossProjectileKind.SAND_WAVE -> {
                        drawCircle(Color(0x66FBBF24), radius = 9f, center = Offset(bp.x + 6f, bp.y + 6f))
                        drawCircle(Color(0xFFFDE68A), radius = 4.5f, center = Offset(bp.x + 6f, bp.y + 6f))
                    }
                    BossProjectileKind.LEAF_RAZOR -> {
                        drawCircle(Color(0x6622C55E), radius = 8f, center = Offset(bp.x + 5f, bp.y + 5f))
                        drawCircle(Color(0xFF86EFAC), radius = 4f, center = Offset(bp.x + 5f, bp.y + 5f))
                    }
                }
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

            // 12b. Co-op AI Companion / Player 2 Helper
            if (engine.companion.active && engine.companion.type != CompanionType.NONE && engine.phase != GamePhase.WORLD_INTRO && engine.phase != GamePhase.GAME_OVER) {
                val c = engine.companion
                val cPair = PixelArtAssets.companionSpriteFor(c.type)
                val cBmp = if (c.facingRight) cPair.right else cPair.left
                drawCircle(Color(c.type.accentArgb).copy(alpha = 0.28f), radius = 11f, center = Offset(c.x + 6f, c.y + 7f))
                drawSprite(cBmp, c.x - 2f, c.y - 2f, 15f, 15f)
            }

            // 13. Player + Weapon + Sword + Clone + Orbit Blades + Energy Shield + Yoshi
            if (engine.phase != GamePhase.WORLD_INTRO && engine.phase != GamePhase.GAME_OVER) {
                drawPlayerWithWeapon(engine, animT)
            }

            // 14. Bullets / Rockets / Shotgun / Laser / Minigun / Flamethrower
            for (b in engine.bullets) {
                val hybId = b.hybridVisualId
                val cArgb = b.customColorArgb
                if (hybId != null && cArgb != null) {
                    val c = Color(cArgb)
                    val r = (b.customRadius ?: 5f).coerceAtLeast(4f)
                    val cx = b.x + 1.5f
                    val cy = b.y + 1.5f
                    val dir = if (b.vx >= 0f) 1f else -1f
                    val pulse = kotlin.math.sin((animT * 18f + b.id).toDouble()).toFloat()
                    when (hybId) {
                        "HELIX_ORB" -> {
                            for (k in 0..3) {
                                val tx = cx - dir * (k * 6.5f)
                                val ty = cy + kotlin.math.sin((animT * 20f + k * 1.4f + b.id).toDouble()).toFloat() * 4.5f
                                drawCircle(c.copy(alpha = 0.7f - k * 0.15f), radius = (r * (0.9f - k * 0.15f)).coerceAtLeast(1.5f), center = Offset(tx, ty))
                                val ty2 = cy - kotlin.math.sin((animT * 20f + k * 1.4f + b.id).toDouble()).toFloat() * 4.5f
                                drawCircle(Color.White.copy(alpha = 0.65f - k * 0.14f), radius = (r * 0.5f).coerceAtLeast(1.2f), center = Offset(tx, ty2))
                            }
                            drawCircle(c.copy(alpha = 0.42f), radius = r * 1.9f, center = Offset(cx, cy))
                            drawCircle(c, radius = r, center = Offset(cx, cy))
                            drawCircle(Color.White, radius = r * 0.5f, center = Offset(cx, cy))
                        }
                        "VORTEX_ROUND" -> {
                            drawCircle(c.copy(alpha = 0.35f), radius = r * 2.1f, center = Offset(cx, cy))
                            drawCircle(c, radius = r * 1.35f, center = Offset(cx, cy), style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.0f))
                            drawCircle(Color.White.copy(alpha = 0.9f), radius = r * 0.75f, center = Offset(cx + pulse * 1.4f, cy))
                        }
                        "CLUSTER_LANCE" -> {
                            val p = Path().apply {
                                moveTo(cx + dir * (r * 2.4f), cy)
                                lineTo(cx, cy - r * 1.0f)
                                lineTo(cx - dir * (r * 1.8f), cy)
                                lineTo(cx, cy + r * 1.0f)
                                close()
                            }
                            drawLine(c.copy(alpha = 0.55f), Offset(cx - dir * 18f, cy), Offset(cx, cy), strokeWidth = r * 0.9f)
                            drawPath(p, c)
                            drawPath(p, Color.White, style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.2f))
                        }
                        "FROSTFIRE_SURGE" -> {
                            drawLine(Color(0xAAFB923C), Offset(cx - dir * 16f, cy - 3f), Offset(cx, cy - 2f), strokeWidth = r * 0.85f)
                            drawLine(Color(0xAA38BDF8), Offset(cx - dir * 16f, cy + 3f), Offset(cx, cy + 2f), strokeWidth = r * 0.85f)
                            drawCircle(Color(0xFFFB923C), radius = r * 1.1f, center = Offset(cx, cy - 2f))
                            drawCircle(Color(0xFF38BDF8), radius = r * 1.1f, center = Offset(cx, cy + 2f))
                            drawCircle(Color.White, radius = r * 0.55f, center = Offset(cx, cy))
                        }
                        "RAIL_ARC_BOLT" -> {
                            drawLine(Color(0xCCFACC15), Offset(cx - dir * 24f, cy + pulse * 2.2f), Offset(cx + dir * 10f, cy), strokeWidth = r * 1.0f)
                            drawLine(Color.White, Offset(cx - dir * 16f, cy), Offset(cx + dir * 10f, cy), strokeWidth = 2.0f)
                            drawCircle(Color(0xFF22D3EE), radius = r * 1.2f, center = Offset(cx + dir * 4f, cy))
                        }
                        "RICOCHET_WAVE" -> {
                            val arc = Path().apply {
                                moveTo(cx - dir * r, cy - r * 1.9f)
                                quadraticTo(cx + dir * r * 1.9f, cy, cx - dir * r, cy + r * 1.9f)
                            }
                            drawPath(arc, c.copy(alpha = 0.7f), style = androidx.compose.ui.graphics.drawscope.Stroke(width = r * 1.2f))
                            drawPath(arc, Color.White, style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.6f))
                        }
                        else -> {
                            // METEOR_SHARD & fallback
                            drawCircle(Color(0x66F97316), radius = r * 2.3f, center = Offset(cx, cy))
                            drawCircle(c, radius = r * 1.25f, center = Offset(cx, cy))
                            drawCircle(Color(0xFFFEF08A), radius = r * 0.65f, center = Offset(cx, cy))
                        }
                    }
                    continue
                }
                if (cArgb != null) {
                    val c = Color(cArgb)
                    val r = b.customRadius ?: 3.4f
                    drawLine(
                        color = c.copy(alpha = 0.65f),
                        start = Offset(b.x - (b.vx * 0.028f), b.y + 1.5f),
                        end = Offset(b.x + r, b.y + 1.5f),
                        strokeWidth = r * 1.15f
                    )
                    drawCircle(c.copy(alpha = 0.45f), radius = r * 1.9f, center = Offset(b.x + 1.5f, b.y + 1.5f))
                    drawCircle(c, radius = r, center = Offset(b.x + 1.5f, b.y + 1.5f))
                    drawCircle(Color.White, radius = r * 0.48f, center = Offset(b.x + 1.5f, b.y + 1.5f))
                    continue
                }
                when (b.kind) {
                    BulletKind.RPG_ROCKET -> {
                        val dir = if (b.vx >= 0f) 1f else -1f
                        drawCircle(Color(0x66FB923C), radius = 8f, center = Offset(b.x + 3f, b.y + 2f))
                        drawRoundRect(
                            color = Color(0xFFEF4444),
                            topLeft = Offset(b.x - 2f, b.y - 1f),
                            size = Size(10f, 4.5f),
                            cornerRadius = CornerRadius(2f, 2f)
                        )
                        drawCircle(
                            color = Color(0xFFFDE047),
                            radius = 2.6f,
                            center = Offset(b.x + (if (dir > 0f) -2f else 9f), b.y + 1.2f)
                        )
                    }
                    BulletKind.CALIBER_PIERCING -> {
                        drawLine(
                            color = Color(0xAAFEF08A),
                            start = Offset(b.x - (b.vx * 0.035f), b.y + 1.5f),
                            end = Offset(b.x + 10f, b.y + 1.5f),
                            strokeWidth = 4.5f
                        )
                        drawRoundRect(
                            color = Color(0xFFFFFFFF),
                            topLeft = Offset(b.x, b.y),
                            size = Size(10f, 3f),
                            cornerRadius = CornerRadius(1.5f, 1.5f)
                        )
                    }
                    BulletKind.MP4 -> {
                        drawLine(
                            color = Color(0x9938BDF8),
                            start = Offset(b.x - (b.vx * 0.020f), b.y + 1f),
                            end = Offset(b.x + 5f, b.y + 1f),
                            strokeWidth = 2.8f
                        )
                        drawRoundRect(
                            color = Color(0xFFE0F2FE),
                            topLeft = Offset(b.x, b.y),
                            size = Size(5.5f, 2.2f),
                            cornerRadius = CornerRadius(1f, 1f)
                        )
                    }
                    BulletKind.SHOTGUN_PELLET -> {
                        drawCircle(Color(0x77F97316), radius = 3.2f, center = Offset(b.x + 1.5f, b.y + 1.5f))
                        drawCircle(Color(0xFFFEF08A), radius = 1.6f, center = Offset(b.x + 1.5f, b.y + 1.5f))
                    }
                    BulletKind.MINIGUN_ROUND -> {
                        drawLine(
                            color = Color(0xAAA78BFAL),
                            start = Offset(b.x - (b.vx * 0.018f), b.y + 1f),
                            end = Offset(b.x + 6f, b.y + 1f),
                            strokeWidth = 3.0f
                        )
                        drawRoundRect(
                            color = Color(0xFFFDE047),
                            topLeft = Offset(b.x, b.y),
                            size = Size(6f, 2.2f),
                            cornerRadius = CornerRadius(1f, 1f)
                        )
                    }
                    BulletKind.FLAME_STREAM -> {
                        val pulse = 4.5f + ((1f - b.life.coerceIn(0f, 0.45f) / 0.45f) * 3.5f)
                        drawCircle(Color(0x77EF4444), radius = pulse, center = Offset(b.x + 2f, b.y + 2f))
                        drawCircle(Color(0xAAFB923C), radius = pulse * 0.65f, center = Offset(b.x + 2f, b.y + 2f))
                        drawCircle(Color(0xFFFEF08A), radius = pulse * 0.3f, center = Offset(b.x + 2f, b.y + 2f))
                    }
                    BulletKind.GRENADE -> {
                        drawCircle(Color(0xFF84CC16), radius = 3.8f, center = Offset(b.x + 2f, b.y + 2f))
                        drawCircle(Color(0xFFFACC15), radius = 1.6f, center = Offset(b.x + 2f, b.y + 1f))
                    }
                    BulletKind.ARROW -> {
                        drawLine(Color(0xFFF59E0B), Offset(b.x - 4f, b.y + 1f), Offset(b.x + 6f, b.y + 1f), 2.2f)
                        drawCircle(Color.White, radius = 1.6f, center = Offset(b.x + 6f, b.y + 1f))
                    }
                    BulletKind.ELEMENT_BOLT -> {
                        val ec = Color(b.element?.colorArgb ?: 0xFFC084FCL)
                        drawCircle(ec.copy(alpha = 0.55f), radius = 6.5f, center = Offset(b.x + 3f, b.y + 2f))
                        drawCircle(Color.White, radius = 2.6f, center = Offset(b.x + 3f, b.y + 2f))
                    }
                    BulletKind.SHELL_PROJECTILE -> {
                        drawSprite(PixelArtAssets.greenShell, b.x - 3f, b.y - 4f, 12f, 12f)
                    }
                    BulletKind.WAR_HAMMER_SHOCK -> {
                        drawCircle(Color(0x88D97706), radius = 6f, center = Offset(b.x + 3f, b.y + 2f))
                        drawCircle(Color(0xFFFACC15), radius = 3f, center = Offset(b.x + 3f, b.y + 2f))
                    }
                    BulletKind.PLASMA_PELLET -> {
                        drawCircle(Color(0x880284C7), radius = 4.2f, center = Offset(b.x + 2f, b.y + 2f))
                        drawCircle(Color(0xFF7DD3FC), radius = 2.0f, center = Offset(b.x + 2f, b.y + 2f))
                    }
                    BulletKind.FROST_BOLT -> {
                        drawCircle(Color(0x7738BDF8), radius = 6.5f, center = Offset(b.x + 3f, b.y + 2f))
                        drawCircle(Color(0xFFE0F2FE), radius = 3.0f, center = Offset(b.x + 3f, b.y + 2f))
                    }
                    BulletKind.TESLA_ARC -> {
                        drawLine(Color(0xFFFACC15), Offset(b.x - 4f, b.y), Offset(b.x + 6f, b.y + 3f), 3.2f)
                        drawCircle(Color.White, radius = 2.4f, center = Offset(b.x + 4f, b.y + 2f))
                    }
                    BulletKind.KATANA_SLASH -> {
                        drawArc(
                            color = Color(0xFFEC4899),
                            startAngle = if (b.vx >= 0f) -65f else 115f,
                            sweepAngle = 130f,
                            useCenter = false,
                            topLeft = Offset(b.x - 4f, b.y - 4f),
                            size = Size(14f, 14f),
                            style = Stroke(width = 3.2f, cap = StrokeCap.Round)
                        )
                    }
                    BulletKind.CLUSTER_SHELL -> {
                        drawCircle(Color(0xFFEA580C), radius = 4.6f, center = Offset(b.x + 2f, b.y + 2f))
                        drawCircle(Color(0xFFFACC15), radius = 2.2f, center = Offset(b.x + 2f, b.y + 2f))
                    }
                    BulletKind.RAIL_SLUG -> {
                        drawLine(
                            color = Color(0xCC22D3EE),
                            start = Offset(b.x - (b.vx * 0.045f), b.y + 1.5f),
                            end = Offset(b.x + 12f, b.y + 1.5f),
                            strokeWidth = 5.5f
                        )
                        drawRoundRect(
                            color = Color.White,
                            topLeft = Offset(b.x, b.y),
                            size = Size(12f, 3.2f),
                            cornerRadius = CornerRadius(1.5f, 1.5f)
                        )
                    }
                    BulletKind.M4_ROUND, BulletKind.M16_ROUND, BulletKind.SMG_ROUND, BulletKind.HEAVY_PISTOL_SLUG, BulletKind.NORMAL -> {
                        val tracerColor = when {
                            b.kind == BulletKind.M4_ROUND -> Color(0xFF60A5FA)
                            b.kind == BulletKind.M16_ROUND -> Color(0xFF818CF8)
                            b.kind == BulletKind.SMG_ROUND -> Color(0xFF2DD4BF)
                            b.kind == BulletKind.HEAVY_PISTOL_SLUG -> Color(0xFFE2E8F0)
                            b.weaponLevel == 2 -> Color(0xFFFBBF24)
                            b.weaponLevel == 3 -> Color(0xFF22D3EE)
                            b.weaponLevel == 4 -> Color(0xFFFB7185)
                            b.weaponLevel == 5 -> Color(0xFFFACC15)
                            b.isFireInfused -> Color(0xFFFB7185)
                            else -> Color(0xFFFDE047)
                        }
                        val trailWidth = if (b.weaponLevel >= 3 || b.kind == BulletKind.HEAVY_PISTOL_SLUG) 4.0f else 3.2f
                        drawLine(
                            color = tracerColor.copy(alpha = 0.55f),
                            start = Offset(b.x - (b.vx * 0.025f), b.y + 1.2f),
                            end = Offset(b.x + 6f, b.y + 1.2f),
                            strokeWidth = trailWidth
                        )
                        drawRoundRect(
                            color = Color(0xFFFFFBEB),
                            topLeft = Offset(b.x, b.y),
                            size = Size(if (b.weaponLevel >= 2) 7f else 6f, 2.5f),
                            cornerRadius = CornerRadius(1.2f, 1.2f)
                        )
                    }
                }
            }

            // 14a. Plasma Laser Beams & Chain Lightning Arcs & Gravity Vortices
            for (lb in engine.laserBeams) {
                val alpha = (lb.life / lb.maxLife).coerceIn(0f, 1f)
                drawLine(
                    color = Color(lb.colorArgb).copy(alpha = alpha * 0.55f),
                    start = Offset(lb.x1, lb.y1),
                    end = Offset(lb.x2, lb.y2),
                    strokeWidth = 7f,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = Color.White.copy(alpha = alpha),
                    start = Offset(lb.x1, lb.y1),
                    end = Offset(lb.x2, lb.y2),
                    strokeWidth = 2.6f,
                    cap = StrokeCap.Round
                )
            }

            for (la in engine.lightningArcs) {
                val alpha = (la.life / la.maxLife).coerceIn(0f, 1f)
                if (la.points.size >= 2) {
                    val path = Path().apply {
                        moveTo(la.points.first().first, la.points.first().second)
                        for (i in 1 until la.points.size) {
                            val px = la.points[i].first
                            val py = la.points[i].second
                            val midX = (la.points[i - 1].first + px) * 0.5f
                            val midY = (la.points[i - 1].second + py) * 0.5f + (if (i % 2 == 0) 6f else -6f)
                            lineTo(midX, midY)
                            lineTo(px, py)
                        }
                    }
                    drawPath(
                        path = path,
                        color = Color(0xFFFACC15).copy(alpha = alpha * 0.7f),
                        style = Stroke(width = 4.5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                    drawPath(
                        path = path,
                        color = Color.White.copy(alpha = alpha),
                        style = Stroke(width = 1.8f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                }
            }

            for (gv in engine.gravityVortices) {
                val spinAngle = animT * 360f
                drawCircle(Color(0x33818CF8), radius = gv.pullRadius * 0.32f, center = Offset(gv.x, gv.y))
                drawCircle(
                    color = Color(0xAA818CF8),
                    radius = 12f + sin(animT * 15f) * 2f,
                    center = Offset(gv.x, gv.y),
                    style = Stroke(width = 2.4f)
                )
                drawArc(
                    color = Color(0xFFC7D2FE),
                    startAngle = spinAngle,
                    sweepAngle = 150f,
                    useCenter = false,
                    topLeft = Offset(gv.x - 16f, gv.y - 16f),
                    size = Size(32f, 32f),
                    style = Stroke(width = 2f, cap = StrokeCap.Round)
                )
                drawCircle(Color(0xFF1E1B4B), radius = 6f, center = Offset(gv.x, gv.y))
            }

            // 14b. Elemental Magic Spells
            for (mp in engine.magicProjectiles) {
                when (mp.type) {
                    MagicType.LIGHTNING -> {
                        val zig = if ((mp.animTimer * 30f).toInt() % 2 == 0) 3f else -3f
                        drawCircle(Color(0x55FACC15), radius = 10f, center = Offset(mp.x + 6f, mp.y + 4f))
                        val boltPath = Path().apply {
                            moveTo(mp.x - 4f, mp.y + 2f)
                            lineTo(mp.x + 3f, mp.y - 3f + zig)
                            lineTo(mp.x + 7f, mp.y + 6f - zig)
                            lineTo(mp.x + 15f, mp.y + 2f)
                        }
                        drawPath(
                            path = boltPath,
                            color = Color(0xFFFEF08A),
                            style = Stroke(width = 2.6f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                        )
                        drawCircle(Color(0xFFFFFFFF), radius = 2.6f, center = Offset(mp.x + 12f, mp.y + 2f))
                    }
                    MagicType.ICE -> {
                        drawCircle(Color(0x5538BDF8), radius = 9f, center = Offset(mp.x + 5f, mp.y + 5f))
                        val crystal = Path().apply {
                            moveTo(mp.x + 5f, mp.y - 1f)
                            lineTo(mp.x + 11f, mp.y + 5f)
                            lineTo(mp.x + 5f, mp.y + 11f)
                            lineTo(mp.x - 1f, mp.y + 5f)
                            close()
                        }
                        drawPath(crystal, color = Color(0xFF7DD3FC))
                        drawCircle(Color(0xFFFFFFFF), radius = 2.2f, center = Offset(mp.x + 5f, mp.y + 5f))
                    }
                    MagicType.FIRE -> {
                        drawCircle(Color(0x66FB923C), radius = 11f, center = Offset(mp.x + 6f, mp.y + 6f))
                        drawCircle(Color(0xFFEF4444), radius = 6f, center = Offset(mp.x + 6f, mp.y + 6f))
                        drawCircle(Color(0xFFFEF08A), radius = 3.2f, center = Offset(mp.x + 6f, mp.y + 6f))
                    }
                    MagicType.WIND -> {
                        val spin = sin(mp.animTimer * 24f) * 3f
                        drawCircle(Color(0x4434D399), radius = 13f, center = Offset(mp.x + 9f, mp.y + 12f))
                        drawOval(
                            color = Color(0xFF6EE7B7),
                            topLeft = Offset(mp.x + 2f + spin, mp.y + 2f),
                            size = Size(14f, 6f)
                        )
                        drawOval(
                            color = Color(0xFFA7F3D0),
                            topLeft = Offset(mp.x + 4f - spin, mp.y + 10f),
                            size = Size(10f, 5f)
                        )
                        drawOval(
                            color = Color(0xFF34D399),
                            topLeft = Offset(mp.x + 6f + spin * 0.5f, mp.y + 17f),
                            size = Size(7f, 4f)
                        )
                    }
                    MagicType.METEOR_SHOWER -> {
                        drawCircle(Color(0x77EA580C), radius = 12f, center = Offset(mp.x + 6f, mp.y + 6f))
                        drawCircle(Color(0xFFEF4444), radius = 7f, center = Offset(mp.x + 6f, mp.y + 6f))
                        drawCircle(Color(0xFFFEF08A), radius = 3.5f, center = Offset(mp.x + 6f, mp.y + 6f))
                    }
                    MagicType.CHRONO_FREEZE -> {
                        drawCircle(Color(0x6614B8A6), radius = 11f, center = Offset(mp.x + 6f, mp.y + 6f), style = Stroke(width = 2.2f))
                        drawCircle(Color(0xFFCCFBF1), radius = 4f, center = Offset(mp.x + 6f, mp.y + 6f))
                    }
                    MagicType.CHAIN_JUDGMENT -> {
                        drawCircle(Color(0x77FACC15), radius = 10f, center = Offset(mp.x + 6f, mp.y + 6f))
                        drawCircle(Color.White, radius = 3.4f, center = Offset(mp.x + 6f, mp.y + 6f))
                    }
                    MagicType.CRYSTAL_AEGIS,
                    MagicType.EARTHQUAKE,
                    MagicType.SHADOW_CLONE,
                    MagicType.GRAVITY_VORTEX,
                    MagicType.ORBIT_BLADES,
                    MagicType.NONE -> {}
                }
            }

            // 14c. Explosions & Fireworks
            for (ex in engine.explosions) {
                val p = (1f - ex.life / ex.maxLife).coerceIn(0f, 1f)
                val r = ex.maxRadius * (0.35f + p * 0.75f)
                val alpha = (1f - p).coerceIn(0f, 1f)
                val baseColor = Color(ex.colorArgb)
                drawCircle(baseColor.copy(alpha = alpha * 0.48f), radius = r, center = Offset(ex.x, ex.y))
                drawCircle(Color(0xFFFB923C).copy(alpha = alpha * 0.68f), radius = r * 0.65f, center = Offset(ex.x, ex.y))
                drawCircle(Color(0xFFFEF08A).copy(alpha = alpha * 0.88f), radius = r * 0.34f, center = Offset(ex.x, ex.y))
            }

            // 14d. Hero Sword Crescent Slash Arcs & Energy Sword Waves
            for (sw in engine.swordSlashes) {
                val alpha = (sw.life / sw.maxLife).coerceIn(0f, 1f)
                val arcX = if (sw.facingRight) sw.x + 6f else sw.x + 4f
                drawArc(
                    color = Color(0xFF38BDF8).copy(alpha = alpha * 0.85f),
                    startAngle = if (sw.facingRight) -65f else 115f,
                    sweepAngle = 130f,
                    useCenter = false,
                    topLeft = Offset(arcX, sw.y),
                    size = Size(28f, 28f),
                    style = Stroke(width = 5.5f)
                )
                drawArc(
                    color = Color.White.copy(alpha = alpha),
                    startAngle = if (sw.facingRight) -55f else 125f,
                    sweepAngle = 110f,
                    useCenter = false,
                    topLeft = Offset(arcX + 2f, sw.y + 2f),
                    size = Size(24f, 24f),
                    style = Stroke(width = 2.2f)
                )
            }

            for (wave in engine.swordWaves) {
                val alpha = (wave.life / 0.65f).coerceIn(0.25f, 1f)
                drawArc(
                    color = Color(0xFF38BDF8).copy(alpha = alpha),
                    startAngle = if (wave.facingRight) -65f else 115f,
                    sweepAngle = 130f,
                    useCenter = false,
                    topLeft = Offset(wave.x - 4f, wave.y),
                    size = Size(16f, 20f),
                    style = Stroke(width = 4.2f, cap = StrokeCap.Round)
                )
                drawArc(
                    color = Color.White.copy(alpha = alpha),
                    startAngle = if (wave.facingRight) -50f else 130f,
                    sweepAngle = 100f,
                    useCenter = false,
                    topLeft = Offset(wave.x - 2f, wave.y + 2f),
                    size = Size(12f, 16f),
                    style = Stroke(width = 1.8f, cap = StrokeCap.Round)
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

            // 18. Brick Particles, Pop Coins & Score/Damage Popups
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

            if (engine.settings.damageNumbersEnabled) {
                for (sp in engine.scorePopups) {
                    popupPaint.color = sp.colorArgb.toInt()
                    drawContext.canvas.nativeCanvas.drawText(sp.text, sp.x, sp.y, popupPaint)
                }
            }

            // 19. Dynamic Events Visuals (Flash Flood Rising Water + Storm Telegraph Marker)
            if (engine.flashFloodY < WORLD_HEIGHT_PX - 2f) {
                drawRect(
                    color = Color(0x660284C7),
                    topLeft = Offset(camX, engine.flashFloodY),
                    size = Size(worldViewportW, WORLD_HEIGHT_PX - engine.flashFloodY)
                )
                drawLine(
                    color = Color(0xCCBAE6FD),
                    start = Offset(camX, engine.flashFloodY),
                    end = Offset(camX + worldViewportW, engine.flashFloodY),
                    strokeWidth = 2f
                )
            }
            engine.activeEvent?.let { ev ->
                if (!ev.triggered && (ev.type == DynamicEventType.LIGHTNING_STORM || ev.type == DynamicEventType.FALLING_BOULDERS)) {
                    val pulse = 0.45f + sin(animT * 24f) * 0.35f
                    drawLine(
                        color = Color(ev.type.accentArgb).copy(alpha = pulse.coerceIn(0.2f, 0.9f)),
                        start = Offset(ev.targetX, 0f),
                        end = Offset(ev.targetX, 13f * TILE_SIZE),
                        strokeWidth = 3f
                    )
                }
            }
        }
    }
}

private data class WorldVisualPalette(
    val castleBody: Color,
    val castleTrim: Color,
    val castleDoor: Color,
    val foliagePrimary: Color,
    val foliageSecondary: Color,
    val hillPrimary: Color,
    val hillSpot: Color,
    val coralPrimary: Color,
    val coralSecondary: Color,
    val pyramidColor: Color,
    val pineColor: Color,
    val hardBlockTint: Color?,
    val pipeTint: Color?,
    val waterTint: Color?,
    val lavaTint: Color?
)

private fun worldVisualPalette(theme: LevelTheme, worldNumber: Int): WorldVisualPalette {
    val hueShift = ((worldNumber * 17) % 5) - 2
    fun shiftColor(base: Color, amount: Float): Color {
        val d = hueShift * amount
        return Color(
            red = (base.red + d).coerceIn(0f, 1f),
            green = (base.green - d * 0.6f).coerceIn(0f, 1f),
            blue = (base.blue + d * 0.8f).coerceIn(0f, 1f),
            alpha = base.alpha
        )
    }
    if (worldNumber == 1) {
        return WorldVisualPalette(
            castleBody = Color(0xFFD95B16), castleTrim = Color(0xFFB45309), castleDoor = Color(0xFF0B0E14),
            foliagePrimary = Color(0xFF4ADE80), foliageSecondary = Color(0xFF22C55E),
            hillPrimary = Color(0xFF16A34A), hillSpot = Color(0xFF14532D),
            coralPrimary = Color(0xFF06B6D4), coralSecondary = Color(0xFF22D3EE),
            pyramidColor = Color(0xFFD97706), pineColor = Color(0xFF065F46),
            hardBlockTint = null, pipeTint = null, waterTint = null, lavaTint = null
        )
    }
    return when (theme) {
        LevelTheme.TOXIC_JUNGLE, LevelTheme.FOREST -> WorldVisualPalette(
            castleBody = shiftColor(Color(0xFF14532D), 0.03f), castleTrim = Color(0xFF3F6212), castleDoor = Color(0xFF84CC16),
            foliagePrimary = Color(0xFF4D7C0F), foliageSecondary = Color(0xFF84CC16),
            hillPrimary = Color(0xFF15803D), hillSpot = Color(0xFF052E16),
            coralPrimary = Color(0xFF65A30D), coralSecondary = Color(0xFF4ADE80),
            pyramidColor = Color(0xFF365314), pineColor = Color(0xFF14532D),
            hardBlockTint = Color(0x3084CC16), pipeTint = Color(0x3065A30D), waterTint = Color(0x4084CC16), lavaTint = null
        )
        LevelTheme.ICE, LevelTheme.CRYSTAL_ABYSS -> WorldVisualPalette(
            castleBody = shiftColor(Color(0xFF0E7490), 0.03f), castleTrim = Color(0xFF67E8F9), castleDoor = Color(0xFF082F49),
            foliagePrimary = Color(0xFFBAE6FD), foliageSecondary = Color(0xFF38BDF8),
            hillPrimary = Color(0xFF0284C7), hillSpot = Color(0xFFE0F2FE),
            coralPrimary = Color(0xFF22D3EE), coralSecondary = Color(0xFFA5F3FC),
            pyramidColor = Color(0xFF0369A1), pineColor = Color(0xFF0E7490),
            hardBlockTint = Color(0x3838BDF8), pipeTint = Color(0x3438BDF8), waterTint = Color(0x3022D3EE), lavaTint = null
        )
        LevelTheme.MIRROR_LABYRINTH -> WorldVisualPalette(
            castleBody = shiftColor(Color(0xFF1E3A8A), 0.03f), castleTrim = Color(0xFF93C5FD), castleDoor = Color(0xFF0F172A),
            foliagePrimary = Color(0xFF60A5FA), foliageSecondary = Color(0xFFDBEAFE),
            hillPrimary = Color(0xFF1D4ED8), hillSpot = Color(0xFF1E3A8A),
            coralPrimary = Color(0xFF60A5FA), coralSecondary = Color(0xFF93C5FD),
            pyramidColor = Color(0xFF2563EB), pineColor = Color(0xFF1E40AF),
            hardBlockTint = Color(0x3660A5FA), pipeTint = Color(0x3693C5FD), waterTint = Color(0x3060A5FA), lavaTint = null
        )
        LevelTheme.FIRE_LAND, LevelTheme.MAGMA_FACTORY, LevelTheme.OBSIDIAN_CITADEL -> WorldVisualPalette(
            castleBody = shiftColor(Color(0xFF3F0F12), 0.03f), castleTrim = Color(0xFF991B1B), castleDoor = Color(0xFFFB923C),
            foliagePrimary = Color(0xFF7F1D1D), foliageSecondary = Color(0xFFEA580C),
            hillPrimary = Color(0xFF450A0A), hillSpot = Color(0xFFF97316),
            coralPrimary = Color(0xFFEA580C), coralSecondary = Color(0xFFFACC15),
            pyramidColor = Color(0xFF450A0A), pineColor = Color(0xFF7F1D1D),
            hardBlockTint = Color(0x38B91C1C), pipeTint = Color(0x38EA580C), waterTint = null, lavaTint = Color(0x2EF97316)
        )
        LevelTheme.DESERT, LevelTheme.ANCIENT_WORLD, LevelTheme.GOLDEN_MIRAGE -> WorldVisualPalette(
            castleBody = shiftColor(Color(0xFFB45309), 0.03f), castleTrim = Color(0xFFFDE047), castleDoor = Color(0xFF451A03),
            foliagePrimary = Color(0xFFD97706), foliageSecondary = Color(0xFFFBBF24),
            hillPrimary = Color(0xFF92400E), hillSpot = Color(0xFFF59E0B),
            coralPrimary = Color(0xFFD97706), coralSecondary = Color(0xFFFDE68A),
            pyramidColor = Color(0xFFD97706), pineColor = Color(0xFF78350F),
            hardBlockTint = Color(0x32F59E0B), pipeTint = Color(0x32D97706), waterTint = Color(0x28FBBF24), lavaTint = null
        )
        LevelTheme.BONE_GRAVEYARD, LevelTheme.SHADOW_WORLD, LevelTheme.DARK_CASTLE -> WorldVisualPalette(
            castleBody = shiftColor(Color(0xFF334155), 0.03f), castleTrim = Color(0xFFCBD5E1), castleDoor = Color(0xFF4C1D95),
            foliagePrimary = Color(0xFF475569), foliageSecondary = Color(0xFF94A3B8),
            hillPrimary = Color(0xFF1E293B), hillSpot = Color(0xFF64748B),
            coralPrimary = Color(0xFF94A3B8), coralSecondary = Color(0xFFC084FC),
            pyramidColor = Color(0xFF334155), pineColor = Color(0xFF1E293B),
            hardBlockTint = Color(0x3094A3B8), pipeTint = Color(0x36475569), waterTint = Color(0x386366F1), lavaTint = Color(0x327E22CE)
        )
        LevelTheme.NEON_CYBERGRID, LevelTheme.CHRONO_CHAOS, LevelTheme.GRAVITY_RIFT, LevelTheme.STORM_LAND -> WorldVisualPalette(
            castleBody = shiftColor(Color(0xFF0F172A), 0.03f), castleTrim = Color(0xFF00F5D4), castleDoor = Color(0xFF06B6D4),
            foliagePrimary = Color(0xFF0D9488), foliageSecondary = Color(0xFF22D3EE),
            hillPrimary = Color(0xFF1E293B), hillSpot = Color(0xFF00F5D4),
            coralPrimary = Color(0xFF06B6D4), coralSecondary = Color(0xFF818CF8),
            pyramidColor = Color(0xFF1E1B4B), pineColor = Color(0xFF0F766E),
            hardBlockTint = Color(0x3400F5D4), pipeTint = Color(0x3806B6D4), waterTint = Color(0x3200F5D4), lavaTint = Color(0x30818CF8)
        )
        LevelTheme.CLOCKWORK_GEARS -> WorldVisualPalette(
            castleBody = shiftColor(Color(0xFF78350F), 0.03f), castleTrim = Color(0xFFF59E0B), castleDoor = Color(0xFF1C1917),
            foliagePrimary = Color(0xFFB45309), foliageSecondary = Color(0xFFD97706),
            hillPrimary = Color(0xFF57534E), hillSpot = Color(0xFFF59E0B),
            coralPrimary = Color(0xFFD97706), coralSecondary = Color(0xFFFDE047),
            pyramidColor = Color(0xFF78350F), pineColor = Color(0xFF44403C),
            hardBlockTint = Color(0x32D97706), pipeTint = Color(0x38B45309), waterTint = null, lavaTint = Color(0x28F59E0B)
        )
        LevelTheme.HAUNTED_OCEAN, LevelTheme.UNDERWATER -> WorldVisualPalette(
            castleBody = shiftColor(Color(0xFF064E3B), 0.03f), castleTrim = Color(0xFF34D399), castleDoor = Color(0xFF022C22),
            foliagePrimary = Color(0xFF047857), foliageSecondary = Color(0xFF34D399),
            hillPrimary = Color(0xFF065F46), hillSpot = Color(0xFF6EE7B7),
            coralPrimary = Color(0xFF0D9488), coralSecondary = Color(0xFF2DD4BF),
            pyramidColor = Color(0xFF065F46), pineColor = Color(0xFF064E3B),
            hardBlockTint = Color(0x3010B981), pipeTint = Color(0x340D9488), waterTint = Color(0x300D9488), lavaTint = null
        )
        LevelTheme.CANDY_VOID -> WorldVisualPalette(
            castleBody = shiftColor(Color(0xFF831843), 0.03f), castleTrim = Color(0xFFFDE047), castleDoor = Color(0xFF2DD4BF),
            foliagePrimary = Color(0xFFF9A8D4), foliageSecondary = Color(0xFF5EEAD4),
            hillPrimary = Color(0xFF9D174D), hillSpot = Color(0xFFFDE047),
            coralPrimary = Color(0xFF5EEAD4), coralSecondary = Color(0xFFFDE047),
            pyramidColor = Color(0xFFBE185D), pineColor = Color(0xFF0D9488),
            hardBlockTint = Color(0x30F472B6), pipeTint = Color(0x305EEAD4), waterTint = Color(0x282DD4BF), lavaTint = null
        )
        LevelTheme.ORIGAMI_SKY -> WorldVisualPalette(
            castleBody = shiftColor(Color(0xFF0369A1), 0.03f), castleTrim = Color(0xFFFDE047), castleDoor = Color(0xFFF8FAFC),
            foliagePrimary = Color(0xFF38BDF8), foliageSecondary = Color(0xFFFEF08A),
            hillPrimary = Color(0xFF0284C7), hillSpot = Color(0xFFF8FAFC),
            coralPrimary = Color(0xFF38BDF8), coralSecondary = Color(0xFFFDE047),
            pyramidColor = Color(0xFFFDE047), pineColor = Color(0xFF0369A1),
            hardBlockTint = Color(0x28FEF08A), pipeTint = Color(0x2838BDF8), waterTint = null, lavaTint = null
        )
        LevelTheme.MUSHROOM_GALAXY -> WorldVisualPalette(
            castleBody = shiftColor(Color(0xFF581C87), 0.03f), castleTrim = Color(0xFFC084FC), castleDoor = Color(0xFF38BDF8),
            foliagePrimary = Color(0xFFA855F7), foliageSecondary = Color(0xFF38BDF8),
            hillPrimary = Color(0xFF6B21A8), hillSpot = Color(0xFF22D3EE),
            coralPrimary = Color(0xFFA855F7), coralSecondary = Color(0xFF22D3EE),
            pyramidColor = Color(0xFF7E22CE), pineColor = Color(0xFF4C1D95),
            hardBlockTint = Color(0x32A855F7), pipeTint = Color(0x327E22CE), waterTint = Color(0x32A855F7), lavaTint = null
        )
        LevelTheme.OMEGA_THRONE, LevelTheme.SECRET_REALM -> WorldVisualPalette(
            castleBody = shiftColor(Color(0xFF1F0A14), 0.03f), castleTrim = Color(0xFFDC2626), castleDoor = Color(0xFFFACC15),
            foliagePrimary = Color(0xFF881337), foliageSecondary = Color(0xFFEF4444),
            hillPrimary = Color(0xFF4C0519), hillSpot = Color(0xFFFACC15),
            coralPrimary = Color(0xFFDC2626), coralSecondary = Color(0xFFFACC15),
            pyramidColor = Color(0xFF4C0519), pineColor = Color(0xFF881337),
            hardBlockTint = Color(0x38DC2626), pipeTint = Color(0x38BE123C), waterTint = null, lavaTint = Color(0x36EF4444)
        )
        else -> WorldVisualPalette(
            castleBody = shiftColor(Color(0xFF334155), 0.05f), castleTrim = shiftColor(Color(0xFF64748B), 0.04f), castleDoor = Color(0xFF0B0E14),
            foliagePrimary = shiftColor(Color(0xFF22C55E), 0.04f), foliageSecondary = shiftColor(Color(0xFF4ADE80), 0.04f),
            hillPrimary = shiftColor(Color(0xFF16A34A), 0.05f), hillSpot = Color(0xFF14532D),
            coralPrimary = shiftColor(Color(0xFF06B6D4), 0.04f), coralSecondary = shiftColor(Color(0xFF38BDF8), 0.04f),
            pyramidColor = shiftColor(Color(0xFFD97706), 0.05f), pineColor = shiftColor(Color(0xFF065F46), 0.04f),
            hardBlockTint = null, pipeTint = null, waterTint = null, lavaTint = null
        )
    }
}

private fun DrawScope.drawParallaxBackdrop(theme: LevelTheme, worldNumber: Int, camX: Float, viewportW: Float) {
    if (theme == LevelTheme.CASTLE || theme == LevelTheme.DARK_CASTLE || theme == LevelTheme.FIRE_LAND) {
        val glow = if (theme == LevelTheme.DARK_CASTLE) Color(0x33A855F7) else Color(0x33EF4444)
        drawRect(
            brush = Brush.verticalGradient(listOf(Color.Transparent, glow), startY = 150f, endY = 240f),
            topLeft = Offset(camX, 150f),
            size = Size(viewportW, 90f)
        )
        return
    }
    if (theme == LevelTheme.UNDERGROUND) {
        val spacing = 110f
        val offset = -(camX * 0.35f) % spacing
        var px = camX + offset - spacing
        while (px < camX + viewportW + spacing) {
            drawRect(color = Color(0xFF0B1325), topLeft = Offset(px, 32f), size = Size(24f, 176f))
            px += spacing
        }
        return
    }
    if (theme == LevelTheme.UNDERWATER) {
        val spacing = 95f
        val parallaxShift = camX * 0.55f
        val startM = ((camX - parallaxShift) / spacing).toInt() - 1
        for (i in startM..(startM + 7)) {
            val bx = parallaxShift + i * spacing
            drawCircle(Color(0x22BAE6FD), radius = 12f, center = Offset(bx + 20f, 80f))
            drawCircle(Color(0x22BAE6FD), radius = 7f, center = Offset(bx + 36f, 52f))
        }
        return
    }

    val mountainColor = when (theme) {
        LevelTheme.FOREST, LevelTheme.TOXIC_JUNGLE -> Color(0x44065F46)
        LevelTheme.ICE, LevelTheme.CRYSTAL_ABYSS, LevelTheme.MIRROR_LABYRINTH -> Color(0x55BAE6FD)
        LevelTheme.DESERT, LevelTheme.ANCIENT_WORLD, LevelTheme.GOLDEN_MIRAGE -> Color(0x44D97706)
        LevelTheme.SKY_ISLANDS, LevelTheme.STORM_LAND, LevelTheme.ORIGAMI_SKY -> Color(0x55FFFFFF)
        LevelTheme.DARK_CAVES, LevelTheme.HAUNTED_OCEAN -> Color(0x440F766E)
        LevelTheme.ABANDONED_CITY, LevelTheme.BONE_GRAVEYARD -> Color(0x44475569)
        LevelTheme.SHADOW_WORLD, LevelTheme.GRAVITY_RIFT, LevelTheme.CHRONO_CHAOS -> Color(0x446366F1)
        LevelTheme.SECRET_REALM, LevelTheme.OMEGA_THRONE, LevelTheme.OBSIDIAN_CITADEL -> Color(0x44DC2626)
        LevelTheme.CANDY_VOID -> Color(0x44F472B6)
        LevelTheme.MUSHROOM_GALAXY -> Color(0x44A855F7)
        LevelTheme.CLOCKWORK_GEARS, LevelTheme.MAGMA_FACTORY -> Color(0x44EA580C)
        LevelTheme.NEON_CYBERGRID -> Color(0x4400F5D4)
        LevelTheme.ATHLETIC -> Color(0x331E293B)
        else -> Color(0x443B82F6)
    }
    val peakMod = (worldNumber % 3) * 10f
    val spacing = 122f + (worldNumber % 4) * 12f
    val parallaxShift = camX * 0.65f
    val startM = ((camX - parallaxShift) / spacing).toInt() - 1
    for (i in startM..(startM + 6)) {
        val mx = parallaxShift + i * spacing
        val path = Path().apply {
            moveTo(mx, 208f)
            lineTo(mx + 48f, 134f - peakMod)
            lineTo(mx + 96f, 208f)
            close()
        }
        drawPath(path, color = mountainColor)
    }
}

private fun DrawScope.drawPlayerWithWeapon(engine: GameEngine, animT: Float) {
    val m = engine.mario
    if (m.invulnerableTimer > 0f && ((animT * 20f).toInt() % 2 == 0)) return

    val charSet = PixelArtAssets.forCharacter(engine.selectedCharacter, engine.customConfig)
    if (engine.phase == GamePhase.DYING) {
        drawSprite(charSet.smallDie, m.x - 2f, m.y, 16f, 16f)
        return
    }

    val isStarFlash = m.starTimer > 0f && ((animT * 18f).toInt() % 3 == 0)
    val isFire = m.form == MarioForm.FIRE
    val isBig = m.form != MarioForm.SMALL

    // Overdrive Surge Golden Aura
    if (m.overdriveTimer > 0f) {
        val auraR = (if (isBig) 18f else 13f) + sin(animT * 18f) * 2f
        drawCircle(
            color = Color(0x44FACC15),
            radius = auraR,
            center = Offset(m.x + m.width * 0.5f, m.y + m.height * 0.5f)
        )
    }

    // Shadow Clone Silhouette
    if (m.shadowCloneTimer > 0f) {
        val cloneX = m.x + (if (m.facingRight) -15f else 15f)
        val cloneAlpha = 0.45f + sin(animT * 12f) * 0.1f
        drawRoundRect(
            color = Color(0xFFA78BFA).copy(alpha = cloneAlpha),
            topLeft = Offset(cloneX, m.y),
            size = Size(m.width, m.height),
            cornerRadius = CornerRadius(4f, 4f)
        )
        drawCircle(
            color = Color(0xFFC4B5FD).copy(alpha = 0.8f),
            radius = 2f,
            center = Offset(cloneX + m.width * 0.5f, m.y + 4f)
        )
    }

    // Giant / Invisibility / Magnet visual auras
    val isGiant = m.giantTimer > 0f
    val isInvisible = m.invisibilityTimer > 0f
    if (m.magnetTimer > 0f) {
        drawCircle(
            color = Color(0x3338BDF8),
            radius = 22f + sin(animT * 10f) * 3f,
            center = Offset(m.x + m.width * 0.5f, m.y + m.height * 0.5f),
            style = Stroke(width = 1.4f)
        )
    }
    if (isInvisible) {
        drawCircle(
            color = Color(0x33E2E8F0),
            radius = 16f,
            center = Offset(m.x + m.width * 0.5f, m.y + m.height * 0.5f),
            style = Stroke(width = 1.2f)
        )
    }

    // Cape overlay (drawn behind player)
    if (engine.selectedCharacter == PlayableCharacter.CUSTOM && engine.customConfig.capeStyle != CapeStyle.NONE) {
        val capeColor = Color(engine.customConfig.capeStyle.argb).copy(alpha = if (isInvisible) 0.45f else 0.9f)
        val capeX = if (m.facingRight) m.x - 5f else m.x + m.width - 1f
        val flap = sin(animT * 14f) * 2.5f
        val capePath = Path().apply {
            moveTo(m.x + m.width * 0.5f, m.y + 6f)
            lineTo(capeX + flap, m.y + m.height - 2f)
            lineTo(capeX + 6f, m.y + m.height)
            close()
        }
        drawPath(capePath, color = capeColor)
    }

    val drawW = if (isGiant) 24f else 16f
    val drawHSmall = if (isGiant) 32f else 16f
    val drawHBig = if (isGiant) 44f else 32f
    val skipSpriteFlash = isInvisible && ((animT * 14f).toInt() % 3 == 0)
    if (!skipSpriteFlash) {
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
            drawSprite(bmp, m.x - 2f, m.y - (if (isGiant) 0f else 2f), drawW, drawHSmall)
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
            drawSprite(bmp, m.x - 2f, drawY, drawW, drawHBig)
        }
    }

    // Hat / Mask accents for Custom Hero
    if (engine.selectedCharacter == PlayableCharacter.CUSTOM) {
        val cfg = engine.customConfig
        if (cfg.hatStyle == HatStyle.ROYAL_CROWN) {
            drawRect(Color(0xFFFACC15), Offset(m.x + 2f, m.y - 4f), Size(8f, 3.5f))
        } else if (cfg.hatStyle == HatStyle.WIZARD_HAT) {
            val hat = Path().apply {
                moveTo(m.x + 1f, m.y)
                lineTo(m.x + 6f, m.y - 8f)
                lineTo(m.x + 11f, m.y)
                close()
            }
            drawPath(hat, Color(0xFF7C3AED))
        } else if (cfg.hatStyle == HatStyle.CYBER_HELM) {
            drawRect(Color(0xFF22D3EE), Offset(m.x + (if (m.facingRight) 6f else 1f), m.y + 2f), Size(5f, 2f))
        }
        if (cfg.maskStyle == MaskStyle.CYBER_VISOR) {
            drawRect(Color(0xFFEF4444), Offset(m.x + (if (m.facingRight) 6f else 1f), m.y + 3f), Size(5f, 1.8f))
        }
    }

    // Lab Custom Hero Visuals (Aura / Cape / Visor / Hat tint)
    val labHero = engine.progression.equippedLabHero()
    if (labHero != null) {
        val hcx = m.x + m.width * 0.5f
        val hcy = m.y + m.height * 0.5f
        drawCircle(Color(labHero.auraColorArgb).copy(alpha = 0.22f), radius = 15f + sin(animT * 6f) * 1.5f, center = Offset(hcx, hcy))
        if (labHero.hasCape && !m.ducking) {
            val capeBackX = if (m.facingRight) m.x - 6f else m.x + m.width
            val flutter = sin(animT * 10f) * 2f
            val capePath = Path().apply {
                moveTo(if (m.facingRight) m.x + 1f else m.x + m.width - 1f, m.y + 5f)
                lineTo(capeBackX, m.y + m.height - 2f + flutter)
                lineTo(capeBackX + (if (m.facingRight) -3f else 3f), m.y + m.height - 5f - flutter)
                close()
            }
            drawPath(capePath, Color(labHero.capeColorArgb).copy(alpha = 0.92f))
        }
        drawRoundRect(
            color = Color(labHero.hatColorArgb),
            topLeft = Offset(m.x + 1f, m.y - 2f),
            size = Size(m.width - 2f, 4f),
            cornerRadius = CornerRadius(1.5f, 1.5f)
        )
        if (labHero.hasVisor) {
            drawRect(Color(labHero.visorColorArgb), Offset(m.x + (if (m.facingRight) 6f else 1f), m.y + 3f), Size(5f, 2f))
        }
    }

    // Rideable Yoshi Mount Saddle & Tongue
    if (m.ridingYoshi) {
        val yoshiPair = PixelArtAssets.yoshiMountSprite
        val yBmp = if (m.facingRight) yoshiPair.right else yoshiPair.left
        drawSprite(yBmp, m.x - 4f, m.y + m.height - 14f, 20f, 15f)
        if (m.yoshiTongueTimer > 0f) {
            val startX = if (m.facingRight) m.x + m.width + 2f else m.x - 2f
            val endX = if (m.facingRight) startX + 34f else startX - 34f
            drawLine(Color(0xFFEF4444), Offset(startX, m.y + m.height - 8f), Offset(endX, m.y + m.height - 8f), 2.8f)
            drawCircle(Color(0xFFFB7185), 3f, Offset(endX, m.y + m.height - 8f))
        }
    }

    // Carried Koopa Shell
    if (m.carryingShellType != null) {
        val shX = if (m.facingRight) m.x + m.width - 2f else m.x - 10f
        drawSprite(PixelArtAssets.greenShell, shX, m.y + 4f, 12f, 12f)
    }

    // Energy Shield Dome
    if (m.hasEnergyShield) {
        val cx = m.x + m.width * 0.5f
        val cy = m.y + m.height * 0.5f
        val r = (if (isBig) 18f else 13f)
        drawCircle(color = Color(0x2238BDF8), radius = r, center = Offset(cx, cy))
        drawCircle(color = Color(0xBB38BDF8), radius = r, center = Offset(cx, cy), style = Stroke(width = 1.6f))
    }

    // Orbiting Blades
    if (m.orbitBladesTimer > 0f) {
        val cx = m.x + m.width * 0.5f
        val cy = m.y + m.height * 0.5f
        val radius = 26f
        for (i in 0 until 3) {
            val ang = m.orbitAngle + i * 2.094f
            val bx = cx + cos(ang) * radius
            val by = cy + sin(ang) * radius
            val bladePath = Path().apply {
                moveTo(bx, by - 5f)
                lineTo(bx + 4.5f, by)
                lineTo(bx, by + 5f)
                lineTo(bx - 4.5f, by)
                close()
            }
            drawPath(bladePath, color = Color(0xFF2DD4BF))
            drawCircle(Color.White, radius = 1.5f, center = Offset(bx, by))
        }
    }

    // Special 3-Mushroom Hero Sword
    if (m.hasSword && !m.ducking) {
        val swordBmp = if (m.facingRight) PixelArtAssets.swordSprite.right else PixelArtAssets.swordSprite.left
        if (m.swordSlashTimer > 0f) {
            val sx = if (m.facingRight) m.x + m.width + 2f else m.x - 18f
            val sy = m.y + (if (isBig) 4f else -2f)
            drawSprite(swordBmp, sx, sy, 16f, 16f)
        } else {
            val sx = if (m.facingRight) m.x - 8f else m.x + m.width - 6f
            val sy = m.y + (if (isBig) 4f else -1f)
            drawSprite(swordBmp, sx, sy, 14f, 14f)
        }
    }

    // Draw Equipped Weapon + Recoil + Muzzle Flash
    if (m.hasAk47 && !m.ducking) {
        val recoilShift = if (m.akRecoilTimer > 0f) (if (m.facingRight) -2.2f else 2.2f) else 0f
        val labWeapon = engine.progression.equippedLabWeapon()
        if (labWeapon != null) {
            val gunW = when (labWeapon.shape) {
                LabWeaponShape.RAIL_BLADE -> 26f
                LabWeaponShape.ENERGY_HAMMER -> 24f
                LabWeaponShape.DUAL_FUSION -> 27f
                LabWeaponShape.PLASMA_CANNON -> 26f
                else -> 25f
            }
            val gunH = when (labWeapon.shape) {
                LabWeaponShape.ENERGY_HAMMER -> 14f
                LabWeaponShape.ORBIT_BLASTER -> 13f
                else -> 11.5f
            }
            val gunX = if (m.facingRight) m.x + 1f + recoilShift else m.x - (gunW - 11f) + recoilShift
            val gunY = m.y + (if (isBig) 8.5f else 2.5f)
            drawDetailedLabWeapon(
                weapon = labWeapon,
                left = gunX,
                top = gunY,
                width = gunW,
                height = gunH,
                facingRight = m.facingRight,
                showDetails = false,
                muzzleFlash = m.muzzleFlashTimer > 0f
            )
        } else {
            val pair = ClassicHdWeaponSprites.forWeapon(m.weaponType, m.akLevel.coerceAtLeast(1))
            val bmp = if (m.facingRight) pair.right else pair.left
            val gunW = when (m.weaponType) {
                WeaponType.CALIBER, WeaponType.RPG, WeaponType.MINIGUN, WeaponType.RAILGUN, WeaponType.LASER -> 26f
                WeaponType.HEAVY_PISTOL, WeaponType.UZI -> 20f
                else -> 24f
            }
            val gunH = 11.5f
            val gunX = if (m.facingRight) m.x + 1.5f + recoilShift else m.x - (gunW - 11.5f) + recoilShift
            val gunY = m.y + (if (isBig) 9f else 3f)
            drawImage(
                image = bmp,
                srcOffset = IntOffset.Zero,
                srcSize = IntSize(bmp.width, bmp.height),
                dstOffset = IntOffset(gunX.roundToInt(), gunY.roundToInt()),
                dstSize = IntSize(gunW.roundToInt(), gunH.roundToInt()),
                filterQuality = FilterQuality.High
            )
            if (m.muzzleFlashTimer > 0f) {
                val fx = if (m.facingRight) gunX + gunW + 1f else gunX - 1f
                val fy = gunY + 4.8f
                drawCircle(Color(0xFFFACC15), radius = 4.2f, center = Offset(fx, fy))
                drawCircle(Color.White, radius = 2.0f, center = Offset(fx, fy))
            }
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

private fun DrawScope.drawTile(
    type: TileType,
    theme: LevelTheme,
    x: Float,
    y: Float,
    qFrame: Int,
    animT: Float,
    checkpointActivated: Boolean = false,
    worldNumber: Int = 1
) {
    val palette = worldVisualPalette(theme, worldNumber)
    val biomeTint = when (theme) {
        LevelTheme.CANDY_VOID -> Color(0x30F472B6)
        LevelTheme.CLOCKWORK_GEARS -> Color(0x32D97706)
        LevelTheme.CRYSTAL_ABYSS -> Color(0x3222D3EE)
        LevelTheme.BONE_GRAVEYARD -> Color(0x28CBD5E1)
        LevelTheme.NEON_CYBERGRID -> Color(0x3800F5D4)
        LevelTheme.MUSHROOM_GALAXY -> Color(0x36A855F7)
        LevelTheme.MIRROR_LABYRINTH -> Color(0x3093C5FD)
        LevelTheme.MAGMA_FACTORY -> Color(0x36EF4444)
        LevelTheme.HAUNTED_OCEAN -> Color(0x3234D399)
        LevelTheme.ORIGAMI_SKY -> Color(0x2AFDE047)
        LevelTheme.GRAVITY_RIFT -> Color(0x38818CF8)
        LevelTheme.TOXIC_JUNGLE -> Color(0x3884CC16)
        LevelTheme.OBSIDIAN_CITADEL -> Color(0x36991B1B)
        LevelTheme.GOLDEN_MIRAGE -> Color(0x32FBBF24)
        LevelTheme.CHRONO_CHAOS -> Color(0x36A78BFA)
        LevelTheme.OMEGA_THRONE -> Color(0x3ADC2626)
        else -> null
    }
    when (type) {
        TileType.GROUND -> {
            val bmp = when (theme) {
                LevelTheme.UNDERGROUND, LevelTheme.UNDERWATER, LevelTheme.HAUNTED_OCEAN -> PixelArtAssets.groundUnderground
                LevelTheme.CASTLE, LevelTheme.DARK_CASTLE, LevelTheme.DARK_CAVES, LevelTheme.SHADOW_WORLD,
                LevelTheme.SECRET_REALM, LevelTheme.BONE_GRAVEYARD, LevelTheme.NEON_CYBERGRID,
                LevelTheme.GRAVITY_RIFT, LevelTheme.OBSIDIAN_CITADEL, LevelTheme.OMEGA_THRONE -> PixelArtAssets.groundCastle
                LevelTheme.FOREST, LevelTheme.TOXIC_JUNGLE -> PixelArtAssets.groundForest
                LevelTheme.DESERT, LevelTheme.ANCIENT_WORLD, LevelTheme.GOLDEN_MIRAGE -> PixelArtAssets.groundDesert
                LevelTheme.FIRE_LAND, LevelTheme.MAGMA_FACTORY, LevelTheme.CLOCKWORK_GEARS -> PixelArtAssets.groundFire
                LevelTheme.ICE, LevelTheme.CRYSTAL_ABYSS, LevelTheme.MIRROR_LABYRINTH -> PixelArtAssets.iceBlockTile
                else -> PixelArtAssets.groundOverworld
            }
            drawSprite(bmp, x, y, 16f, 16f)
            if (biomeTint != null) drawRect(biomeTint, topLeft = Offset(x, y), size = Size(16f, 16f))
        }
        TileType.BRICK -> {
            val bmp = when (theme) {
                LevelTheme.UNDERGROUND, LevelTheme.UNDERWATER, LevelTheme.HAUNTED_OCEAN -> PixelArtAssets.brickUnderground
                LevelTheme.CASTLE, LevelTheme.ABANDONED_CITY, LevelTheme.STORM_LAND, LevelTheme.CLOCKWORK_GEARS -> PixelArtAssets.brickCastle
                LevelTheme.DARK_CASTLE, LevelTheme.DARK_CAVES, LevelTheme.SHADOW_WORLD, LevelTheme.SECRET_REALM,
                LevelTheme.NEON_CYBERGRID, LevelTheme.BONE_GRAVEYARD, LevelTheme.OBSIDIAN_CITADEL,
                LevelTheme.CHRONO_CHAOS, LevelTheme.OMEGA_THRONE -> PixelArtAssets.darkBrickTile
                LevelTheme.DESERT, LevelTheme.ANCIENT_WORLD, LevelTheme.GOLDEN_MIRAGE -> PixelArtAssets.sandBlockTile
                else -> PixelArtAssets.brickOverworld
            }
            drawSprite(bmp, x, y, 16f, 16f)
            if (biomeTint != null) drawRect(biomeTint, topLeft = Offset(x, y), size = Size(16f, 16f))
        }
        TileType.CASTLE_BRICK -> {
            drawSprite(PixelArtAssets.brickCastle, x, y, 16f, 16f)
            if (biomeTint != null) drawRect(biomeTint, topLeft = Offset(x, y), size = Size(16f, 16f))
        }
        TileType.QUESTION -> {
            val bmp = when (qFrame) {
                0 -> PixelArtAssets.questionFrame0
                1 -> PixelArtAssets.questionFrame1
                else -> PixelArtAssets.questionFrame2
            }
            drawSprite(bmp, x, y, 16f, 16f)
        }
        TileType.USED_BLOCK -> {
            val bmp = if (theme == LevelTheme.UNDERGROUND || theme == LevelTheme.UNDERWATER) PixelArtAssets.usedBlockUnderground else PixelArtAssets.usedBlockOverworld
            drawSprite(bmp, x, y, 16f, 16f)
        }
        TileType.HARD_BLOCK -> {
            val bmp = when (theme) {
                LevelTheme.CASTLE, LevelTheme.DARK_CASTLE, LevelTheme.ABANDONED_CITY, LevelTheme.STORM_LAND,
                LevelTheme.BONE_GRAVEYARD, LevelTheme.OBSIDIAN_CITADEL, LevelTheme.OMEGA_THRONE -> PixelArtAssets.hardBlockCastle
                LevelTheme.ICE, LevelTheme.CRYSTAL_ABYSS, LevelTheme.MIRROR_LABYRINTH -> PixelArtAssets.iceBlockTile
                else -> PixelArtAssets.hardBlockOverworld
            }
            drawSprite(bmp, x, y, 16f, 16f)
            palette.hardBlockTint?.let { drawRect(it, topLeft = Offset(x, y), size = Size(16f, 16f)) }
        }
        TileType.PIPE_TL -> {
            drawSprite(if (theme == LevelTheme.UNDERGROUND || theme == LevelTheme.UNDERWATER || theme == LevelTheme.HAUNTED_OCEAN) PixelArtAssets.pipeBlueTl else PixelArtAssets.pipeGreenTl, x, y, 16f, 16f)
            palette.pipeTint?.let { drawRect(it, topLeft = Offset(x, y), size = Size(16f, 16f)) }
        }
        TileType.PIPE_TR -> {
            drawSprite(if (theme == LevelTheme.UNDERGROUND || theme == LevelTheme.UNDERWATER || theme == LevelTheme.HAUNTED_OCEAN) PixelArtAssets.pipeBlueTr else PixelArtAssets.pipeGreenTr, x, y, 16f, 16f)
            palette.pipeTint?.let { drawRect(it, topLeft = Offset(x, y), size = Size(16f, 16f)) }
        }
        TileType.PIPE_BL -> {
            drawSprite(if (theme == LevelTheme.UNDERGROUND || theme == LevelTheme.UNDERWATER || theme == LevelTheme.HAUNTED_OCEAN) PixelArtAssets.pipeBlueBl else PixelArtAssets.pipeGreenBl, x, y, 16f, 16f)
            palette.pipeTint?.let { drawRect(it, topLeft = Offset(x, y), size = Size(16f, 16f)) }
        }
        TileType.PIPE_BR -> {
            drawSprite(if (theme == LevelTheme.UNDERGROUND || theme == LevelTheme.UNDERWATER || theme == LevelTheme.HAUNTED_OCEAN) PixelArtAssets.pipeBlueBr else PixelArtAssets.pipeGreenBr, x, y, 16f, 16f)
            palette.pipeTint?.let { drawRect(it, topLeft = Offset(x, y), size = Size(16f, 16f)) }
        }
        TileType.TREE_TOP_LEFT -> drawSprite(PixelArtAssets.treeTopLeft, x, y, 16f, 16f)
        TileType.TREE_TOP_MID -> drawSprite(PixelArtAssets.treeTopMid, x, y, 16f, 16f)
        TileType.TREE_TOP_RIGHT -> drawSprite(PixelArtAssets.treeTopRight, x, y, 16f, 16f)
        TileType.TREE_TRUNK -> drawSprite(PixelArtAssets.treeTrunk, x, y, 16f, 16f)
        TileType.BRIDGE -> drawSprite(PixelArtAssets.bridgeTile, x, y, 16f, 16f)
        TileType.AXE -> drawSprite(PixelArtAssets.axeTile, x, y, 16f, 16f)
        TileType.LAVA_TOP -> {
            drawSprite(PixelArtAssets.lavaTopTile, x, y, 16f, 16f)
            palette.lavaTint?.let { drawRect(it, topLeft = Offset(x, y), size = Size(16f, 16f)) }
        }
        TileType.LAVA_BODY -> {
            drawSprite(PixelArtAssets.lavaBodyTile, x, y, 16f, 16f)
            palette.lavaTint?.let { drawRect(it, topLeft = Offset(x, y), size = Size(16f, 16f)) }
        }
        TileType.WATER_TOP -> {
            drawSprite(PixelArtAssets.waterTopTile, x, y, 16f, 16f)
            palette.waterTint?.let { drawRect(it, topLeft = Offset(x, y), size = Size(16f, 16f)) }
        }
        TileType.WATER_BODY -> {
            drawSprite(PixelArtAssets.waterBodyTile, x, y, 16f, 16f)
            palette.waterTint?.let { drawRect(it, topLeft = Offset(x, y), size = Size(16f, 16f)) }
        }
        TileType.ICE_BLOCK -> drawSprite(PixelArtAssets.iceBlockTile, x, y, 16f, 16f)
        TileType.SAND_BLOCK -> drawSprite(PixelArtAssets.sandBlockTile, x, y, 16f, 16f)
        TileType.QUICKSAND -> drawSprite(PixelArtAssets.quicksandTile, x, y, 16f, 16f)
        TileType.CLOUD_PLATFORM -> drawSprite(PixelArtAssets.cloudPlatformTile, x, y, 16f, 16f)
        TileType.DARK_BRICK -> drawSprite(PixelArtAssets.darkBrickTile, x, y, 16f, 16f)
        TileType.CHECKPOINT_FLAG -> drawSprite(
            if (checkpointActivated) PixelArtAssets.checkpointFlagOn else PixelArtAssets.checkpointFlagOff,
            x, y, 16f, 16f
        )
        TileType.SPIKE_TRAP -> {
            val baseColor = when (theme) {
                LevelTheme.ICE -> Color(0xFF38BDF8)
                LevelTheme.DESERT, LevelTheme.ANCIENT_WORLD -> Color(0xFFB45309)
                LevelTheme.FOREST -> Color(0xFF15803D)
                else -> Color(0xFF64748B)
            }
            val tipColor = when (theme) {
                LevelTheme.ICE -> Color(0xFFE0F2FE)
                LevelTheme.FOREST -> Color(0xFF86EFAC)
                LevelTheme.DESERT, LevelTheme.ANCIENT_WORLD -> Color(0xFFFDE68A)
                else -> Color(0xFFEF4444)
            }
            drawRect(color = Color(0xFF1E293B), topLeft = Offset(x, y + 13f), size = Size(16f, 3f))
            for (s in 0..2) {
                val sx = x + s * 5.3f
                val path = Path().apply {
                    moveTo(sx + 0.5f, y + 13f)
                    lineTo(sx + 2.65f, y + 2f)
                    lineTo(sx + 4.8f, y + 13f)
                    close()
                }
                drawPath(path, color = baseColor)
                val tipPath = Path().apply {
                    moveTo(sx + 1.8f, y + 7f)
                    lineTo(sx + 2.65f, y + 2f)
                    lineTo(sx + 3.5f, y + 7f)
                    close()
                }
                drawPath(tipPath, color = tipColor)
            }
        }
        TileType.ELECTRIC_COIL -> {
            val pulse = qFrame % 3
            drawRect(color = Color(0xFF1E293B), topLeft = Offset(x + 2f, y + 12f), size = Size(12f, 4f))
            drawRect(color = Color(0xFF475569), topLeft = Offset(x + 5f, y + 5f), size = Size(6f, 8f))
            drawRect(color = Color(0xFF38BDF8), topLeft = Offset(x + 4f, y + 7f), size = Size(8f, 1.5f))
            drawRect(color = Color(0xFF38BDF8), topLeft = Offset(x + 4f, y + 10f), size = Size(8f, 1.5f))
            val orbColor = if (pulse == 0) Color(0xFFFACC15) else Color(0xFF38BDF8)
            drawCircle(color = orbColor.copy(alpha = 0.45f), radius = if (pulse == 1) 6.5f else 5f, center = Offset(x + 8f, y + 4f))
            drawCircle(color = Color(0xFFFFFFFF), radius = 2.6f, center = Offset(x + 8f, y + 4f))
            val arcOffset = if (pulse == 0) 2f else if (pulse == 1) -2f else 0f
            drawLine(
                color = Color(0xFFFDE047),
                start = Offset(x + 1f, y + 4f + arcOffset),
                end = Offset(x + 8f, y + 4f),
                strokeWidth = 1.4f
            )
            drawLine(
                color = Color(0xFF7DD3FC),
                start = Offset(x + 8f, y + 4f),
                end = Offset(x + 15f, y + 4f - arcOffset),
                strokeWidth = 1.4f
            )
        }
        TileType.POISON_POOL_TOP -> {
            drawRect(color = Color(0xFF4C1D95), topLeft = Offset(x, y + 4f), size = Size(16f, 12f))
            drawRect(color = Color(0xFF22C55E), topLeft = Offset(x, y + 3f), size = Size(16f, 4f))
            val bShift = (qFrame % 3) * 2f
            drawCircle(color = Color(0xFF86EFAC), radius = 2f, center = Offset(x + 4f + bShift, y + 5f))
            drawCircle(color = Color(0xFFBEF264), radius = 1.6f, center = Offset(x + 12f - bShift * 0.5f, y + 2.5f))
        }
        TileType.POISON_POOL_BODY -> {
            drawRect(color = Color(0xFF3B0764), topLeft = Offset(x, y), size = Size(16f, 16f))
            drawCircle(color = Color(0xFF22C55E).copy(alpha = 0.55f), radius = 2.2f, center = Offset(x + 5f, y + 6f + (qFrame % 3)))
            drawCircle(color = Color(0xFFA855F7).copy(alpha = 0.55f), radius = 2f, center = Offset(x + 11f, y + 11f - (qFrame % 3)))
        }
        TileType.SAW_BLADE -> {
            val cx = x + 8f
            val cy = y + 8f
            val rot = animT * 8.5f
            // Rotating jagged teeth
            for (i in 0 until 8) {
                val ang = rot + i * (kotlin.math.PI.toFloat() / 4f)
                val tipX = cx + kotlin.math.cos(ang) * 7.8f
                val tipY = cy + kotlin.math.sin(ang) * 7.8f
                val leftX = cx + kotlin.math.cos(ang - 0.25f) * 4.5f
                val leftY = cy + kotlin.math.sin(ang - 0.25f) * 4.5f
                val rightX = cx + kotlin.math.cos(ang + 0.25f) * 4.5f
                val rightY = cy + kotlin.math.sin(ang + 0.25f) * 4.5f
                val tooth = Path().apply {
                    moveTo(leftX, leftY)
                    lineTo(tipX, tipY)
                    lineTo(rightX, rightY)
                    close()
                }
                drawPath(tooth, color = Color(0xFFE2E8F0))
            }
            drawCircle(color = Color(0xFF475569), radius = 5.4f, center = Offset(cx, cy))
            drawCircle(color = Color(0xFF94A3B8), radius = 3.8f, center = Offset(cx, cy))
            drawCircle(color = Color(0xFFEF4444), radius = 2.0f, center = Offset(cx, cy))
        }
        TileType.LASER_GATE -> {
            val cycle = animT % 2.2f
            // Emitter caps on left/right edges
            drawRect(color = Color(0xFF334155), topLeft = Offset(x + 5.5f, y), size = Size(5f, 1.5f))
            drawRect(color = Color(0xFF334155), topLeft = Offset(x + 5.5f, y + 14.5f), size = Size(5f, 1.5f))
            when {
                cycle < 1.35f -> { // Active deadly laser beam
                    drawRect(color = Color(0x66EF4444), topLeft = Offset(x + 3.5f, y), size = Size(9f, 16f))
                    drawRect(color = Color(0xFFEF4444), topLeft = Offset(x + 5.8f, y), size = Size(4.4f, 16f))
                    drawRect(color = Color(0xFFFFFFFF), topLeft = Offset(x + 7.2f, y), size = Size(1.6f, 16f))
                }
                cycle < 1.85f -> { // Warning telegraph before firing
                    val blink = ((animT * 14f).toInt() % 2) == 0
                    if (blink) {
                        drawLine(
                            color = Color(0xFFFACC15).copy(alpha = 0.7f),
                            start = Offset(x + 8f, y),
                            end = Offset(x + 8f, y + 16f),
                            strokeWidth = 1.6f
                        )
                    }
                }
                else -> {} // Off — safe window!
            }
        }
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

private fun DrawScope.drawBossOverheadHp(e: EnemyEntity, popupPaint: Paint) {
    if (e.state != EnemyState.FLIPPED_DYING && e.maxHp > 0) {
        val barW = e.width + 8f
        val barX = e.x - 4f
        val barY = e.y - 8f
        val ratio = (e.hp.toFloat() / e.maxHp.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
        drawRect(Color(0xCC090D16), Offset(barX, barY), Size(barW, 4.5f))
        drawRect(
            color = if (e.bossRageLevel > 0 || e.phase2Entered) Color(0xFFFB7185) else Color(0xFFEF4444),
            topLeft = Offset(barX + 0.5f, barY + 0.5f),
            size = Size((barW - 1f) * ratio, 3.5f)
        )
        popupPaint.color = android.graphics.Color.YELLOW
        drawContext.canvas.nativeCanvas.drawText("${e.hp}", e.x + e.width * 0.35f, e.y - 10f, popupPaint)
    }
}

private fun DrawScope.drawEnemySpriteWithFlip(e: EnemyEntity, bmp: ImageBitmap, drawX: Float, drawY: Float, drawW: Float, drawH: Float) {
    if (e.state == EnemyState.FLIPPED_DYING) {
        withTransform({ scale(1f, -1f, pivot = Offset(e.x + e.width * 0.5f, e.y + e.height * 0.5f)) }) {
            drawSprite(bmp, drawX, drawY, drawW, drawH)
        }
    } else {
        drawSprite(bmp, drawX, drawY, drawW, drawH)
    }
}

private fun DrawScope.drawEnemy(e: EnemyEntity, theme: LevelTheme, animT: Float, popupPaint: Paint) {
    val walkStep = ((e.animTimer * 7f).toInt() % 2)
    val flash = e.hitFlashTimer > 0f
    when (e.type) {
        EnemyType.GOOMBA -> {
            val bmp = when {
                e.state == EnemyState.SQUISHED -> if (theme == LevelTheme.UNDERGROUND) PixelArtAssets.goombaUnderSquish else PixelArtAssets.goombaOverSquish
                walkStep == 0 -> if (theme == LevelTheme.UNDERGROUND) PixelArtAssets.goombaUnder1 else PixelArtAssets.goombaOver1
                else -> if (theme == LevelTheme.UNDERGROUND) PixelArtAssets.goombaUnder2 else PixelArtAssets.goombaOver2
            }
            drawEnemySpriteWithFlip(e, bmp, e.x - 1f, e.y, 16f, 16f)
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
                drawEnemySpriteWithFlip(e, bmp, e.x - 1f, e.y - 3f, 16f, 24f)
            }
        }
        EnemyType.BUZZY_BEETLE -> {
            val isShell = e.state == EnemyState.SHELL_IDLE || e.state == EnemyState.SHELL_MOVING
            val bmp = if (isShell) PixelArtAssets.buzzyShell else if (e.facingRight) PixelArtAssets.buzzyWalk.right else PixelArtAssets.buzzyWalk.left
            drawEnemySpriteWithFlip(e, bmp, e.x - 1f, e.y, 16f, 16f)
        }
        EnemyType.PODOBOO -> {
            val bmp = if ((animT * 10f).toInt() % 2 == 0) PixelArtAssets.fireballA else PixelArtAssets.fireballB
            drawCircle(Color(0x55FB923C), radius = 10f, center = Offset(e.x + 6f, e.y + 7f))
            drawSprite(bmp, e.x - 1f, e.y, 14f, 16f)
        }
        EnemyType.BOMB_OMB -> {
            val pair = if (e.fuseTriggered && ((animT * 20f).toInt() % 2 == 0)) PixelArtAssets.bombOmbLitSprite else PixelArtAssets.bombOmbSprite
            val bmp = if (e.facingRight) pair.right else pair.left
            drawEnemySpriteWithFlip(e, bmp, e.x - 1f, e.y, 16f, 16f)
        }
        EnemyType.HAMMER_BRO -> {
            val bmp = if (e.facingRight) PixelArtAssets.hammerBroSprite.right else PixelArtAssets.hammerBroSprite.left
            drawEnemySpriteWithFlip(e, bmp, e.x - 1f, e.y - 3f, 16f, 24f)
        }
        EnemyType.GOOMBA_KNIGHT -> {
            val bmp = if (e.facingRight) PixelArtAssets.goombaKnightSprite.right else PixelArtAssets.goombaKnightSprite.left
            if (flash) drawCircle(Color(0x77FFFFFF), radius = 16f, center = Offset(e.x + e.width * 0.5f, e.y + e.height * 0.5f))
            drawEnemySpriteWithFlip(e, bmp, e.x, e.y, e.width, e.height)
            drawBossOverheadHp(e, popupPaint)
        }
        EnemyType.MEGA_BEETLE -> {
            val bmp = if (e.facingRight) PixelArtAssets.megaBeetleSprite.right else PixelArtAssets.megaBeetleSprite.left
            if (e.bossCharging && e.state != EnemyState.FLIPPED_DYING) {
                drawCircle(Color(0x5538BDF8), radius = 16f, center = Offset(e.x + e.width * 0.5f, e.y + e.height * 0.5f))
            }
            if (flash) drawCircle(Color(0x77FFFFFF), radius = 16f, center = Offset(e.x + e.width * 0.5f, e.y + e.height * 0.5f))
            drawEnemySpriteWithFlip(e, bmp, e.x, e.y, e.width, e.height)
            drawBossOverheadHp(e, popupPaint)
        }
        EnemyType.SKY_CAPTAIN -> {
            val bmp = if (e.facingRight) PixelArtAssets.skyCaptainSprite.right else PixelArtAssets.skyCaptainSprite.left
            if (!e.bossGrounded && e.state != EnemyState.FLIPPED_DYING) {
                drawCircle(Color(0x66A855F7), radius = 16f, center = Offset(e.x + e.width * 0.5f, e.y + e.height * 0.5f), style = Stroke(width = 1.6f))
            }
            if (flash) drawCircle(Color(0x77FFFFFF), radius = 16f, center = Offset(e.x + e.width * 0.5f, e.y + e.height * 0.5f))
            drawEnemySpriteWithFlip(e, bmp, e.x, e.y, e.width, e.height)
            drawBossOverheadHp(e, popupPaint)
        }
        EnemyType.MAGIKOOPA -> {
            val bmp = if (e.facingRight) PixelArtAssets.magikoopaSprite.right else PixelArtAssets.magikoopaSprite.left
            if (e.state != EnemyState.FLIPPED_DYING) {
                drawCircle(Color(0x44A855F7), radius = 16f, center = Offset(e.x + e.width * 0.5f, e.y + e.height * 0.5f))
            }
            if (flash) drawCircle(Color(0x77FFFFFF), radius = 16f, center = Offset(e.x + e.width * 0.5f, e.y + e.height * 0.5f))
            drawEnemySpriteWithFlip(e, bmp, e.x, e.y, e.width, e.height)
            drawBossOverheadHp(e, popupPaint)
        }
        EnemyType.BOWSER -> {
            val bmp = if (e.facingRight) PixelArtAssets.bowserSprite.right else PixelArtAssets.bowserSprite.left
            if (flash) drawCircle(Color(0x66FFFFFF), radius = 16f, center = Offset(e.x + 12f, e.y + 12f))
            drawEnemySpriteWithFlip(e, bmp, e.x - 2f, e.y - 2f, 28f, 28f)
            drawBossOverheadHp(e, popupPaint)
        }
        EnemyType.MUSHROOM_BOSS -> {
            val bmp = if (e.facingRight) PixelArtAssets.mushroomBossSprite.right else PixelArtAssets.mushroomBossSprite.left
            if (flash) drawCircle(Color(0x77FFFFFF), radius = 17f, center = Offset(e.x + e.width * 0.5f, e.y + e.height * 0.5f))
            drawEnemySpriteWithFlip(e, bmp, e.x, e.y, e.width, e.height)
            drawBossOverheadHp(e, popupPaint)
        }
        EnemyType.TURTLE_BOSS -> {
            val bmp = if (e.facingRight) PixelArtAssets.turtleBossSprite.right else PixelArtAssets.turtleBossSprite.left
            if (e.bossCharging && e.state != EnemyState.FLIPPED_DYING) {
                drawCircle(Color(0x55FACC15), radius = 16f, center = Offset(e.x + e.width * 0.5f, e.y + e.height * 0.5f))
            }
            if (flash) drawCircle(Color(0x77FFFFFF), radius = 17f, center = Offset(e.x + e.width * 0.5f, e.y + e.height * 0.5f))
            drawEnemySpriteWithFlip(e, bmp, e.x, e.y, e.width, e.height)
            drawBossOverheadHp(e, popupPaint)
        }
        EnemyType.FLYING_TURTLE_BOSS -> {
            val bmp = if (e.facingRight) PixelArtAssets.flyingTurtleBossSprite.right else PixelArtAssets.flyingTurtleBossSprite.left
            if (!e.bossGrounded && e.state != EnemyState.FLIPPED_DYING) {
                drawCircle(
                    color = Color(0x8838BDF8),
                    radius = 17f,
                    center = Offset(e.x + e.width * 0.5f, e.y + e.height * 0.5f),
                    style = Stroke(width = 2f)
                )
            }
            if (flash) drawCircle(Color(0x77FFFFFF), radius = 17f, center = Offset(e.x + e.width * 0.5f, e.y + e.height * 0.5f))
            drawEnemySpriteWithFlip(e, bmp, e.x, e.y, e.width, e.height)
            drawBossOverheadHp(e, popupPaint)
        }
        EnemyType.DRAGON_BOSS -> {
            val spritePair = if (e.bossRageLevel > 0) PixelArtAssets.dragonRageBossSprite else PixelArtAssets.dragonBossSprite
            val bmp = if (e.facingRight) spritePair.right else spritePair.left
            if (e.bossRageLevel > 0 && e.state != EnemyState.FLIPPED_DYING) {
                val pulse = 17f + (e.bossRageLevel * 2f) + sin(animT * 14f) * 2f
                drawCircle(
                    color = Color(0x66EF4444),
                    radius = pulse,
                    center = Offset(e.x + e.width * 0.5f, e.y + e.height * 0.5f)
                )
            }
            if (flash) drawCircle(Color(0x77FFFFFF), radius = 19f, center = Offset(e.x + e.width * 0.5f, e.y + e.height * 0.5f))
            drawEnemySpriteWithFlip(e, bmp, e.x, e.y, e.width, e.height)
            drawBossOverheadHp(e, popupPaint)
        }
        EnemyType.CHEEP_CHEEP -> {
            val bmp = if (e.facingRight) PixelArtAssets.cheepCheepSprite.right else PixelArtAssets.cheepCheepSprite.left
            drawEnemySpriteWithFlip(e, bmp, e.x, e.y, 16f, 12f)
        }
        EnemyType.BLOOPER -> drawEnemySpriteWithFlip(e, PixelArtAssets.blooperSprite, e.x, e.y, 16f, 16f)
        EnemyType.ARMORED_KOOPA -> {
            val isShell = e.state == EnemyState.SHELL_IDLE || e.state == EnemyState.SHELL_MOVING
            if (isShell) drawSprite(PixelArtAssets.buzzyShell, e.x - 1f, e.y - 1f, 16f, 16f)
            else {
                val bmp = if (e.facingRight) PixelArtAssets.armoredKoopaSprite.right else PixelArtAssets.armoredKoopaSprite.left
                drawEnemySpriteWithFlip(e, bmp, e.x - 1f, e.y - 3f, 16f, 24f)
            }
        }
        EnemyType.FAST_RUNNER -> drawEnemySpriteWithFlip(e, PixelArtAssets.fastRunnerSprite, e.x - 1f, e.y, 16f, 16f)
        EnemyType.POISON_SHROOM -> drawEnemySpriteWithFlip(e, PixelArtAssets.poisonShroomSprite, e.x - 1f, e.y, 16f, 16f)
        EnemyType.FIRE_IMP -> {
            val bmp = if (e.facingRight) PixelArtAssets.fireImpSprite.right else PixelArtAssets.fireImpSprite.left
            drawEnemySpriteWithFlip(e, bmp, e.x - 1f, e.y - 3f, 16f, 22f)
        }
        EnemyType.ICE_GOLEM_JR -> {
            val bmp = if (e.facingRight) PixelArtAssets.iceGolemJrSprite.right else PixelArtAssets.iceGolemJrSprite.left
            drawEnemySpriteWithFlip(e, bmp, e.x - 1f, e.y - 3f, 18f, 22f)
        }
        EnemyType.SNIPER_SHYGUY -> {
            val bmp = if (e.facingRight) PixelArtAssets.sniperShyguySprite.right else PixelArtAssets.sniperShyguySprite.left
            drawEnemySpriteWithFlip(e, bmp, e.x - 1f, e.y - 3f, 16f, 22f)
        }
        EnemyType.MAGE_ACOLYTE -> {
            val bmp = if (e.facingRight) PixelArtAssets.mageAcolyteSprite.right else PixelArtAssets.mageAcolyteSprite.left
            drawEnemySpriteWithFlip(e, bmp, e.x - 1f, e.y - 3f, 16f, 22f)
        }
        EnemyType.GIANT_BRUTE -> {
            val bmp = if (e.facingRight) PixelArtAssets.giantBruteSprite.right else PixelArtAssets.giantBruteSprite.left
            drawEnemySpriteWithFlip(e, bmp, e.x, e.y, 24f, 24f)
        }
        EnemyType.FOREST_GUARDIAN -> {
            val bmp = if (e.facingRight) PixelArtAssets.forestGuardianSprite.right else PixelArtAssets.forestGuardianSprite.left
            if (flash) drawCircle(Color(0x77FFFFFF), radius = 18f, center = Offset(e.x + e.width * 0.5f, e.y + e.height * 0.5f))
            drawEnemySpriteWithFlip(e, bmp, e.x, e.y, e.width, e.height)
            drawBossOverheadHp(e, popupPaint)
        }
        EnemyType.ICE_MONSTER -> {
            val bmp = if (e.facingRight) PixelArtAssets.iceMonsterSprite.right else PixelArtAssets.iceMonsterSprite.left
            if (flash) drawCircle(Color(0x77FFFFFF), radius = 18f, center = Offset(e.x + e.width * 0.5f, e.y + e.height * 0.5f))
            drawEnemySpriteWithFlip(e, bmp, e.x, e.y, e.width, e.height)
            drawBossOverheadHp(e, popupPaint)
        }
        EnemyType.FIRE_GIANT -> {
            val bmp = if (e.facingRight) PixelArtAssets.fireGiantSprite.right else PixelArtAssets.fireGiantSprite.left
            if (flash) drawCircle(Color(0x77FFFFFF), radius = 19f, center = Offset(e.x + e.width * 0.5f, e.y + e.height * 0.5f))
            drawEnemySpriteWithFlip(e, bmp, e.x, e.y, e.width, e.height)
            drawBossOverheadHp(e, popupPaint)
        }
        EnemyType.STONE_GUARDIAN -> {
            val bmp = if (e.facingRight) PixelArtAssets.stoneGuardianSprite.right else PixelArtAssets.stoneGuardianSprite.left
            if (flash) drawCircle(Color(0x77FFFFFF), radius = 18f, center = Offset(e.x + e.width * 0.5f, e.y + e.height * 0.5f))
            drawEnemySpriteWithFlip(e, bmp, e.x, e.y, e.width, e.height)
            drawBossOverheadHp(e, popupPaint)
        }
        EnemyType.STORM_DRAGON -> {
            val bmp = if (e.facingRight) PixelArtAssets.stormDragonSprite.right else PixelArtAssets.stormDragonSprite.left
            if (!e.bossGrounded && e.state != EnemyState.FLIPPED_DYING) {
                drawCircle(Color(0x8834D399), radius = 18f, center = Offset(e.x + e.width * 0.5f, e.y + e.height * 0.5f), style = Stroke(width = 2f))
            }
            if (flash) drawCircle(Color(0x77FFFFFF), radius = 18f, center = Offset(e.x + e.width * 0.5f, e.y + e.height * 0.5f))
            drawEnemySpriteWithFlip(e, bmp, e.x, e.y, e.width, e.height)
            drawBossOverheadHp(e, popupPaint)
        }
        EnemyType.SHADOW_ASSASSIN -> {
            if (e.cloakAlpha > 0.35f || ((animT * 10f).toInt() % 3 == 0)) {
                val bmp = if (e.facingRight) PixelArtAssets.shadowAssassinSprite.right else PixelArtAssets.shadowAssassinSprite.left
                drawEnemySpriteWithFlip(e, bmp, e.x - 1f, e.y - 2f, 16f, 20f)
            }
        }
        EnemyType.MINI_DRAGON -> {
            val bmp = if (e.facingRight) PixelArtAssets.miniDragonSprite.right else PixelArtAssets.miniDragonSprite.left
            drawEnemySpriteWithFlip(e, bmp, e.x, e.y, 18f, 16f)
        }
        EnemyType.COMBAT_ROBOT -> {
            val bmp = if (e.facingRight) PixelArtAssets.combatRobotSprite.right else PixelArtAssets.combatRobotSprite.left
            drawEnemySpriteWithFlip(e, bmp, e.x - 1f, e.y - 2f, 18f, 24f)
        }
        EnemyType.STONE_GOLEM -> {
            val bmp = if (e.facingRight) PixelArtAssets.stoneGolemSprite.right else PixelArtAssets.stoneGolemSprite.left
            drawEnemySpriteWithFlip(e, bmp, e.x, e.y, 20f, 26f)
        }
        EnemyType.INVISIBLE_STALKER -> {
            if (e.cloakAlpha > 0.35f || ((animT * 12f).toInt() % 4 == 0)) {
                val bmp = if (e.facingRight) PixelArtAssets.invisibleStalkerSprite.right else PixelArtAssets.invisibleStalkerSprite.left
                drawEnemySpriteWithFlip(e, bmp, e.x - 1f, e.y - 2f, 16f, 20f)
            }
        }
        EnemyType.SUMMONER -> {
            val bmp = if (e.facingRight) PixelArtAssets.summonerSprite.right else PixelArtAssets.summonerSprite.left
            drawCircle(Color(0x33A855F7), radius = 12f, center = Offset(e.x + e.width * 0.5f, e.y + e.height * 0.5f))
            drawEnemySpriteWithFlip(e, bmp, e.x - 1f, e.y - 2f, 18f, 24f)
        }
        EnemyType.MIMIC_CLONE -> {
            val bmp = if (e.facingRight) PixelArtAssets.mimicCloneSprite.right else PixelArtAssets.mimicCloneSprite.left
            drawEnemySpriteWithFlip(e, bmp, e.x - 1f, e.y - 2f, 16f, 22f)
        }
        EnemyType.MIMIC_CHEST -> {
            drawSprite(PixelArtAssets.treasureChestSprite, e.x, e.y, 16f, 16f)
            if (e.mimicAwakened) {
                drawCircle(Color(0x55EF4444), radius = 11f, center = Offset(e.x + 8f, e.y + 8f))
            }
        }
        EnemyType.CAVE_HYDRA -> {
            val bmp = if (e.facingRight) PixelArtAssets.caveHydraSprite.right else PixelArtAssets.caveHydraSprite.left
            if (flash) drawCircle(Color(0x77FFFFFF), radius = 20f, center = Offset(e.x + e.width * 0.5f, e.y + e.height * 0.5f))
            drawEnemySpriteWithFlip(e, bmp, e.x, e.y, e.width, e.height)
            drawBossOverheadHp(e, popupPaint)
        }
        EnemyType.STORM_TITAN -> {
            val bmp = if (e.facingRight) PixelArtAssets.stormTitanSprite.right else PixelArtAssets.stormTitanSprite.left
            if (!e.bossGrounded && e.state != EnemyState.FLIPPED_DYING) {
                drawCircle(Color(0x8838BDF8), radius = 20f, center = Offset(e.x + e.width * 0.5f, e.y + e.height * 0.5f), style = Stroke(width = 2f))
            }
            if (flash) drawCircle(Color(0x77FFFFFF), radius = 20f, center = Offset(e.x + e.width * 0.5f, e.y + e.height * 0.5f))
            drawEnemySpriteWithFlip(e, bmp, e.x, e.y, e.width, e.height)
            drawBossOverheadHp(e, popupPaint)
        }
        EnemyType.CYBER_OVERLORD -> {
            val bmp = if (e.facingRight) PixelArtAssets.cyberOverlordSprite.right else PixelArtAssets.cyberOverlordSprite.left
            drawCircle(Color(0x4422D3EE), radius = 20f, center = Offset(e.x + e.width * 0.5f, e.y + e.height * 0.5f))
            if (e.armorHits > 0 && e.state != EnemyState.FLIPPED_DYING) {
                drawCircle(Color(0xCC22D3EE), radius = 21f, center = Offset(e.x + e.width * 0.5f, e.y + e.height * 0.5f), style = Stroke(width = 2.5f))
            }
            if (flash) drawCircle(Color(0x77FFFFFF), radius = 20f, center = Offset(e.x + e.width * 0.5f, e.y + e.height * 0.5f))
            drawEnemySpriteWithFlip(e, bmp, e.x, e.y, e.width, e.height)
            drawBossOverheadHp(e, popupPaint)
        }
        EnemyType.SHADOW_KING -> {
            val bmp = if (e.facingRight) PixelArtAssets.shadowKingSprite.right else PixelArtAssets.shadowKingSprite.left
            drawCircle(Color(0x55A855F7), radius = 20f, center = Offset(e.x + e.width * 0.5f, e.y + e.height * 0.5f))
            if (e.armorHits > 0 && e.state != EnemyState.FLIPPED_DYING) {
                drawCircle(Color(0xCCC084FC), radius = 22f, center = Offset(e.x + e.width * 0.5f, e.y + e.height * 0.5f), style = Stroke(width = 2.4f))
            }
            if (flash) drawCircle(Color(0x77FFFFFF), radius = 20f, center = Offset(e.x + e.width * 0.5f, e.y + e.height * 0.5f))
            drawEnemySpriteWithFlip(e, bmp, e.x, e.y, e.width, e.height)
            drawBossOverheadHp(e, popupPaint)
        }
        EnemyType.ANCIENT_COLOSSUS -> {
            val bmp = if (e.facingRight) PixelArtAssets.ancientColossusSprite.right else PixelArtAssets.ancientColossusSprite.left
            if (e.bossCharging && e.state != EnemyState.FLIPPED_DYING) {
                drawCircle(Color(0xCCFACC15), radius = 21f, center = Offset(e.x + e.width * 0.5f, e.y + e.height * 0.5f), style = Stroke(width = 2.5f))
            }
            if (flash) drawCircle(Color(0x77FFFFFF), radius = 20f, center = Offset(e.x + e.width * 0.5f, e.y + e.height * 0.5f))
            drawEnemySpriteWithFlip(e, bmp, e.x, e.y, e.width, e.height)
            drawBossOverheadHp(e, popupPaint)
        }
        EnemyType.SECRET_OVERLORD -> {
            val bmp = if (e.facingRight) PixelArtAssets.secretOverlordSprite.right else PixelArtAssets.secretOverlordSprite.left
            drawCircle(Color(0x55F43F5E), radius = 22f, center = Offset(e.x + e.width * 0.5f, e.y + e.height * 0.5f))
            if (flash) drawCircle(Color(0x77FFFFFF), radius = 22f, center = Offset(e.x + e.width * 0.5f, e.y + e.height * 0.5f))
            drawEnemySpriteWithFlip(e, bmp, e.x, e.y, e.width, e.height)
            drawBossOverheadHp(e, popupPaint)
        }
        EnemyType.SHIELD_KNIGHT -> {
            val bmp = if (e.facingRight) PixelArtAssets.shieldKnightSprite.right else PixelArtAssets.shieldKnightSprite.left
            drawEnemySpriteWithFlip(e, bmp, e.x - 1f, e.y - 2f, 18f, 24f)
            if (e.state != EnemyState.FLIPPED_DYING) {
                val shieldX = if (e.facingRight) e.x + e.width - 1f else e.x - 3f
                drawRoundRect(
                    color = Color(0xFF38BDF8),
                    topLeft = Offset(shieldX, e.y + 2f),
                    size = Size(4f, 16f),
                    cornerRadius = CornerRadius(1.5f, 1.5f)
                )
            }
        }
        EnemyType.SPIKE_TANK -> {
            val bmp = if (e.facingRight) PixelArtAssets.spikeTankSprite.right else PixelArtAssets.spikeTankSprite.left
            drawEnemySpriteWithFlip(e, bmp, e.x, e.y, 20f, 18f)
            if (e.state != EnemyState.FLIPPED_DYING) {
                for (i in 0..2) {
                    val sx = e.x + 3f + i * 6f
                    drawCircle(Color(0xFFE2E8F0), radius = 2.4f, center = Offset(sx, e.y - 1f))
                }
            }
        }
        EnemyType.MIRROR_PHANTOM -> {
            val bmp = if (e.facingRight) PixelArtAssets.mirrorPhantomSprite.right else PixelArtAssets.mirrorPhantomSprite.left
            val mirrorUp = e.cloakAlpha >= 0.9f && e.state != EnemyState.FLIPPED_DYING
            if (mirrorUp) {
                drawCircle(
                    color = Color(0xAA38BDF8),
                    radius = 14f + sin(animT * 12f) * 1.5f,
                    center = Offset(e.x + e.width * 0.5f, e.y + e.height * 0.5f),
                    style = Stroke(width = 2.2f)
                )
            }
            drawEnemySpriteWithFlip(e, bmp, e.x - 1f, e.y - 2f, 16f, 22f)
        }
        EnemyType.AEGIS_MAGE -> {
            val bmp = if (e.facingRight) PixelArtAssets.aegisMageSprite.right else PixelArtAssets.aegisMageSprite.left
            drawEnemySpriteWithFlip(e, bmp, e.x - 1f, e.y - 2f, 16f, 22f)
            if (e.armorHits > 0 && e.state != EnemyState.FLIPPED_DYING) {
                drawCircle(
                    color = Color(0xBB22D3EE),
                    radius = 15f,
                    center = Offset(e.x + e.width * 0.5f, e.y + e.height * 0.5f),
                    style = Stroke(width = 2.4f)
                )
            }
        }
        EnemyType.CORE_SENTINEL -> {
            val bmp = if (e.facingRight) PixelArtAssets.coreSentinelSprite.right else PixelArtAssets.coreSentinelSprite.left
            drawEnemySpriteWithFlip(e, bmp, e.x, e.y, e.width, e.height)
            if (e.state != EnemyState.FLIPPED_DYING) {
                val coreColor = if (e.bossCharging) Color(0xFFEF4444) else Color(0xFF334155)
                drawCircle(
                    color = coreColor,
                    radius = if (e.bossCharging) 5.5f + sin(animT * 16f) * 1.2f else 4.5f,
                    center = Offset(e.x + e.width * 0.5f, e.y + e.height * 0.55f)
                )
                if (!e.bossCharging) {
                    drawCircle(
                        color = Color(0xAA94A3B8),
                        radius = 14f,
                        center = Offset(e.x + e.width * 0.5f, e.y + e.height * 0.5f),
                        style = Stroke(width = 2f)
                    )
                }
            }
        }
        EnemyType.TOXIC_CHOMPER -> {
            val cx = e.x + e.width * 0.5f
            val jawOpen = if (e.bossCharging) 4.5f + kotlin.math.abs(sin(animT * 14f)) * 2.5f else 1.5f
            // Stem & thorns
            drawRect(Color(0xFF14532D), topLeft = Offset(cx - 2f, e.y + 10f), size = Size(4f, 12f))
            drawCircle(Color(0xFF84CC16), radius = 2.2f, center = Offset(cx - 3.5f, e.y + 15f))
            drawCircle(Color(0xFF84CC16), radius = 2.2f, center = Offset(cx + 3.5f, e.y + 18f))
            // Venomous bulb head
            drawOval(Color(if (e.bossCharging) 0xFF65A30D else 0xFF4D7C0F), Offset(e.x, e.y), Size(16f, 13f))
            drawCircle(Color(0xFFC084FC), radius = 1.6f, center = Offset(e.x + 4f, e.y + 3.5f))
            drawCircle(Color(0xFFC084FC), radius = 1.8f, center = Offset(e.x + 12f, e.y + 4f))
            // Open gaping fangs
            drawOval(Color(0xFF3B0764), Offset(e.x + 2.5f, e.y + 4f), Size(11f, jawOpen))
            drawCircle(Color(0xFFFFFFFF), radius = 1.2f, center = Offset(e.x + 5f, e.y + 4.8f))
            drawCircle(Color(0xFFFFFFFF), radius = 1.2f, center = Offset(e.x + 8f, e.y + 4.8f))
            drawCircle(Color(0xFFFFFFFF), radius = 1.2f, center = Offset(e.x + 11f, e.y + 4.8f))
            if (flash) drawCircle(Color(0x66FFFFFF), radius = 10f, center = Offset(cx, e.y + 8f))
        }
        EnemyType.SNOWMAN_ROLLER -> {
            val cx = e.x + e.width * 0.5f
            val bob = sin(animT * 9f) * 1.2f
            // Ice aura
            drawCircle(Color(0x337DD3FC), radius = 12f, center = Offset(cx, e.y + 11f))
            // Snow body
            drawCircle(Color(0xFFE0F2FE), radius = 7.8f, center = Offset(cx, e.y + 15f))
            drawCircle(Color(0xFFFFFFFF), radius = 5.6f, center = Offset(cx, e.y + 6f + bob))
            // Red scarf & carrot nose
            drawRect(Color(0xFFDC2626), Offset(cx - 5f, e.y + 9.5f + bob), Size(10f, 2.4f))
            val noseX = if (e.facingRight) cx + 4.5f else cx - 4.5f
            drawLine(Color(0xFFF97316), Offset(cx, e.y + 6.5f + bob), Offset(noseX, e.y + 7f + bob), 2.2f)
            // Eyes & coal buttons
            drawCircle(Color(0xFF0F172A), radius = 1.1f, center = Offset(cx - 2f, e.y + 4.8f + bob))
            drawCircle(Color(0xFF0F172A), radius = 1.1f, center = Offset(cx + 2f, e.y + 4.8f + bob))
            drawCircle(Color(0xFF0F172A), radius = 1.1f, center = Offset(cx, e.y + 14f))
            drawCircle(Color(0xFF0F172A), radius = 1.1f, center = Offset(cx, e.y + 17.5f))
            if (flash) drawCircle(Color(0x66FFFFFF), radius = 11f, center = Offset(cx, e.y + 11f))
        }
        EnemyType.VOLT_SPHERE -> {
            val cx = e.x + e.width * 0.5f
            val cy = e.y + e.height * 0.5f
            if (e.bossCharging && e.state != EnemyState.FLIPPED_DYING) {
                drawCircle(Color(0x55FACC15), radius = 12f + sin(animT * 22f) * 2f, center = Offset(cx, cy))
                drawCircle(Color(0xFFFDE047), radius = 10.5f, center = Offset(cx, cy), style = Stroke(width = 1.8f))
                // Mini lightning arcs
                drawLine(Color(0xFFFFFFFF), Offset(cx - 10f, cy - 4f), Offset(cx - 5f, cy + 2f), 1.4f)
                drawLine(Color(0xFFFFFFFF), Offset(cx + 5f, cy - 2f), Offset(cx + 10f, cy + 4f), 1.4f)
            }
            val core = if (e.bossCharging) Color(0xFFFACC15) else Color(0xFF38BDF8)
            drawCircle(core, radius = 7.2f, center = Offset(cx, cy))
            drawCircle(Color(0xFFFFFFFF), radius = 3.2f, center = Offset(cx - 1.5f, cy - 1.5f))
            if (flash) drawCircle(Color(0x77FFFFFF), radius = 9f, center = Offset(cx, cy))
        }
        EnemyType.CANDY_BOMBER -> {
            val cx = e.x + e.width * 0.5f
            val cy = e.y + e.height * 0.5f + 1f
            // Sugar shield aura
            if (e.armorHits > 0 && e.state != EnemyState.FLIPPED_DYING) {
                drawCircle(Color(0x88F9A8D4), radius = 11.5f, center = Offset(cx, cy), style = Stroke(width = 2.0f))
            }
            drawCircle(Color(0xFFEC4899), radius = 7.5f, center = Offset(cx, cy))
            drawRect(Color(0xFF5EEAD4), Offset(cx - 7.5f, cy - 2f), Size(15f, 3.6f))
            // Fuse spark on top
            drawLine(Color(0xFFFDE047), Offset(cx, cy - 7f), Offset(cx + 2f, cy - 11f), 1.6f)
            drawCircle(Color(0xFFFEF08A), radius = 2.2f + sin(animT * 24f) * 0.7f, center = Offset(cx + 2f, cy - 11f))
            drawCircle(Color(0xFF0F172A), radius = 1.2f, center = Offset(cx - 2.5f, cy + 2f))
            drawCircle(Color(0xFF0F172A), radius = 1.2f, center = Offset(cx + 2.5f, cy + 2f))
        }
        EnemyType.MAGMA_SLIME -> {
            val cx = e.x + e.width * 0.5f
            val pulse = sin(animT * 10f) * 1.2f
            drawCircle(Color(0x44F97316), radius = 10.5f, center = Offset(cx, e.y + 8f))
            drawOval(Color(0xFFDC2626), Offset(e.x, e.y + 2f - pulse * 0.5f), Size(16f, 12f + pulse * 0.5f))
            drawOval(Color(0xFFFB923C), Offset(e.x + 2.5f, e.y + 4f), Size(11f, 8f))
            drawCircle(Color(0xFFFEF08A), radius = 2.5f, center = Offset(cx, e.y + 7f))
            drawCircle(Color(0xFF1F2937), radius = 1.2f, center = Offset(cx - 3f, e.y + 7f))
            drawCircle(Color(0xFF1F2937), radius = 1.2f, center = Offset(cx + 3f, e.y + 7f))
        }
        EnemyType.SAND_SCORPION -> {
            val cx = e.x + e.width * 0.5f
            if (e.bossCharging && e.state != EnemyState.FLIPPED_DYING) {
                // Burrowed dust mound
                drawOval(Color(0xFFD97706), Offset(e.x, e.y + 8f), Size(18f, 6f))
                drawCircle(Color(0xFFFDE68A), radius = 1.8f, center = Offset(cx + sin(animT * 16f) * 4f, e.y + 7f))
            } else {
                drawOval(Color(0xFFB45309), Offset(e.x + 1f, e.y + 5f), Size(15f, 8f))
                // Curved stinger tail
                val tailDir = if (e.facingRight) -1f else 1f
                drawLine(Color(0xFFD97706), Offset(cx + tailDir * 6f, e.y + 6f), Offset(cx + tailDir * 9f, e.y - 2f), 2.6f)
                drawCircle(Color(0xFFEF4444), radius = 2f, center = Offset(cx + tailDir * 8.5f, e.y - 2.5f))
                // Pincer front
                val frontX = if (e.facingRight) e.x + 16f else e.x + 1f
                drawCircle(Color(0xFFFBBF24), radius = 2.4f, center = Offset(frontX, e.y + 8f))
                drawCircle(Color(0xFF0F172A), radius = 1.1f, center = Offset(cx, e.y + 8f))
            }
        }
        EnemyType.BONE_NECROMANCER -> {
            val cx = e.x + e.width * 0.5f
            // Dark cloak & skull hood
            drawRoundRect(Color(0xFF312E81), Offset(e.x + 2f, e.y + 6f), Size(12f, 16f), CornerRadius(3f, 3f))
            drawCircle(Color(0xFFE2E8F0), radius = 5.2f, center = Offset(cx, e.y + 5.5f))
            drawCircle(Color(0xFF22D3EE), radius = 1.3f, center = Offset(cx - 2f, e.y + 5.5f))
            drawCircle(Color(0xFF22D3EE), radius = 1.3f, center = Offset(cx + 2f, e.y + 5.5f))
            // Staff
            val sx = if (e.facingRight) e.x + 15f else e.x + 1f
            drawLine(Color(0xFFCBD5E1), Offset(sx, e.y + 3f), Offset(sx, e.y + 21f), 1.8f)
            drawCircle(Color(0xFFA855F7), radius = 2.2f, center = Offset(sx, e.y + 2.5f))
            // Orbiting bone shield pips
            if (e.armorHits > 0 && e.state != EnemyState.FLIPPED_DYING) {
                for (i in 0 until e.armorHits.coerceAtMost(3)) {
                    val ang = animT * 4f + i * 2.1f
                    drawCircle(
                        Color(0xFFF8FAFC),
                        radius = 2.2f,
                        center = Offset(cx + kotlin.math.cos(ang) * 11f, e.y + 11f + sin(ang) * 5f)
                    )
                }
            }
        }
        EnemyType.CRYSTAL_PRISM -> {
            val cx = e.x + e.width * 0.5f
            val cy = e.y + e.height * 0.5f
            val diamond = Path().apply {
                moveTo(cx, e.y)
                lineTo(e.x + 16f, cy)
                lineTo(cx, e.y + 18f)
                lineTo(e.x, cy)
                close()
            }
            val fill = if (e.bossCharging) Color(0xFF06B6D4) else Color(0xFFF43F5E)
            drawPath(diamond, color = fill)
            drawPath(diamond, color = Color(0xFFE0F2FE), style = Stroke(width = 1.6f))
            if (e.bossCharging && e.state != EnemyState.FLIPPED_DYING) {
                drawCircle(Color(0x8867E8F9), radius = 12f, center = Offset(cx, cy), style = Stroke(width = 1.8f))
            }
            drawCircle(Color(0xFFFFFFFF), radius = 2.5f, center = Offset(cx, cy))
        }
        EnemyType.PIRANHA_PLANT -> {}
    }

    // Attack Telegraph Indicator ("!")
    if (e.telegraphTimer > 0f && e.telegraphLabel.isNotEmpty() && !e.dead && e.state != EnemyState.FLIPPED_DYING) {
        val tx = e.x + e.width * 0.5f
        val ty = e.y - 16f
        drawCircle(Color(0xFFEF4444), radius = 5.5f, center = Offset(tx, ty))
        popupPaint.color = android.graphics.Color.WHITE
        drawContext.canvas.nativeCanvas.drawText(e.telegraphLabel, tx - 2.2f, ty + 3f, popupPaint)
    }

    // Burn DoT Flame Effect
    if (e.burnTimer > 0f && !e.dead && e.state != EnemyState.FLIPPED_DYING) {
        val fy = e.y + 3f + sin(animT * 24f) * 2f
        drawCircle(Color(0x99FB923C), radius = 5f, center = Offset(e.x + e.width * 0.5f, fy))
        drawCircle(Color(0xFFFEF08A), radius = 2.4f, center = Offset(e.x + e.width * 0.5f, fy))
    }

    // Poison DoT Bubbles
    if (e.poisonTimer > 0f && !e.dead && e.state != EnemyState.FLIPPED_DYING) {
        val py = e.y + 4f - sin(animT * 18f) * 2f
        drawCircle(Color(0x9922C55E), radius = 4.2f, center = Offset(e.x + e.width * 0.5f, py))
    }

    // Rooted Vine Lock
    if (e.state == EnemyState.ROOTED) {
        drawRoundRect(
            color = Color(0x8822C55E),
            topLeft = Offset(e.x - 1f, e.y + e.height - 8f),
            size = Size(e.width + 2f, 8f),
            cornerRadius = CornerRadius(2f, 2f)
        )
    }

    // Frozen Ice Block Overlay
    if (e.state == EnemyState.FROZEN) {
        drawRoundRect(
            color = Color(0x8838BDF8),
            topLeft = Offset(e.x - 2f, e.y - 2f),
            size = Size(e.width + 4f, e.height + 4f),
            cornerRadius = CornerRadius(3f, 3f)
        )
        drawLine(
            color = Color(0xCCFFFFFF),
            start = Offset(e.x, e.y + 1f),
            end = Offset(e.x + 4f, e.y + 5f),
            strokeWidth = 1.5f
        )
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

private fun DrawScope.drawScenery(
    scenery: List<SceneryObject>,
    theme: LevelTheme,
    worldNumber: Int,
    camX: Float,
    viewportW: Float
) {
    val palette = worldVisualPalette(theme, worldNumber)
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
                drawRoundRect(palette.foliagePrimary, Offset(x, y - 12f), Size(w, 12f), CornerRadius(6f, 6f))
                for (i in 0 until puffs) {
                    drawCircle(palette.foliageSecondary, 8f, Offset(x + 12f + i * 14f, y - 10f))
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
                drawPath(path, color = palette.hillPrimary)
                drawCircle(color = palette.hillSpot, radius = 2.5f, center = Offset(x + w * 0.45f, y - h * 0.45f))
                drawCircle(color = palette.hillSpot, radius = 2.5f, center = Offset(x + w * 0.62f, y - h * 0.30f))
            }
            SceneryType.CASTLE -> {
                val cw = 80f; val ch = 80f; val top = y - ch
                drawRect(color = palette.castleBody, topLeft = Offset(x, y - 48f), size = Size(cw, 48f))
                drawRect(color = palette.castleBody, topLeft = Offset(x + 16f, top + 12f), size = Size(48f, 36f))
                for (i in 0..4) drawRect(palette.castleTrim, Offset(x + i * 16f, y - 54f), Size(10f, 6f))
                for (i in 0..2) drawRect(palette.castleTrim, Offset(x + 16f + i * 18f, top + 6f), Size(10f, 6f))
                drawRect(color = palette.castleDoor, topLeft = Offset(x + 30f, y - 24f), size = Size(20f, 24f))
                drawCircle(color = palette.castleDoor, radius = 10f, center = Offset(x + 40f, y - 24f))
                drawRect(color = palette.castleDoor, topLeft = Offset(x + 24f, top + 22f), size = Size(8f, 12f))
                drawRect(color = palette.castleDoor, topLeft = Offset(x + 48f, top + 22f), size = Size(8f, 12f))
            }
            SceneryType.PALM_TREE -> {
                drawRect(color = Color(0xFF92400E), topLeft = Offset(x + 4f, y - 34f), size = Size(6f, 34f))
                drawOval(color = palette.foliagePrimary, topLeft = Offset(x - 10f, y - 42f), size = Size(34f, 10f))
            }
            SceneryType.PYRAMID -> {
                val p = Path().apply {
                    moveTo(x, y)
                    lineTo(x + 36f, y - 46f)
                    lineTo(x + 72f, y)
                    close()
                }
                drawPath(p, color = palette.pyramidColor)
            }
            SceneryType.PINE_TREE -> {
                drawRect(color = Color(0xFF78350F), topLeft = Offset(x + 5f, y - 16f), size = Size(6f, 16f))
                val p = Path().apply {
                    moveTo(x - 6f, y - 14f)
                    lineTo(x + 8f, y - 44f)
                    lineTo(x + 22f, y - 14f)
                    close()
                }
                drawPath(p, color = palette.pineColor)
            }
            SceneryType.CORAL -> {
                drawRoundRect(palette.coralPrimary, Offset(x, y - 18f), Size(6f, 18f), CornerRadius(3f, 3f))
                drawRoundRect(palette.coralSecondary, Offset(x + 8f, y - 24f), Size(6f, 24f), CornerRadius(3f, 3f))
            }
        }
    }
}
