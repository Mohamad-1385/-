package com.example.game.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.NesAmber
import com.example.ui.theme.NesButtonGray
import com.example.ui.theme.NesConsoleBezel
import com.example.ui.theme.NesConsolePanel
import com.example.ui.theme.NesCyanDash
import com.example.ui.theme.NesGold
import com.example.ui.theme.NesMarioRed
import com.example.ui.theme.NesPipeGreen
import com.example.ui.theme.NesTextMuted
import com.example.ui.theme.NesTextWhite
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sqrt

@Composable
fun ModernTouchJoystick(
    onDirectionChanged: (left: Boolean, right: Boolean, down: Boolean, analogX: Float) -> Unit,
    hapticEnabled: Boolean,
    translucent: Boolean = false,
    padSize: Dp = 150.dp,
    modifier: Modifier = Modifier
) {
    val callback by rememberUpdatedState(onDirectionChanged)
    val haptic = LocalHapticFeedback.current
    var boxSize by remember { mutableStateOf(IntSize.Zero) }
    var knobOffset by remember { mutableStateOf(Offset.Zero) }
    var isActive by remember { mutableStateOf(false) }

    val baseBrush = Brush.radialGradient(
        colors = listOf(
            Color(if (translucent) 0x991E293B else 0xFF1F2937),
            Color(if (translucent) 0x770B1120 else 0xFF0B1120)
        )
    )

    Box(
        modifier = modifier
            .size(padSize)
            .onSizeChanged { boxSize = it }
            .shadow(if (translucent) 4.dp else 10.dp, CircleShape)
            .clip(CircleShape)
            .background(baseBrush)
            .border(
                width = 2.5.dp,
                brush = Brush.linearGradient(
                    listOf(
                        if (isActive) NesCyanDash else Color.White.copy(alpha = 0.34f),
                        if (isActive) Color(0xFF38BDF8).copy(alpha = 0.45f) else Color.White.copy(alpha = 0.08f)
                    )
                ),
                shape = CircleShape
            )
            .testTag("modern_joystick")
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent()
                        val w = boxSize.width.toFloat().coerceAtLeast(1f)
                        val h = boxSize.height.toFloat().coerceAtLeast(1f)
                        val center = Offset(w / 2f, h / 2f)
                        val maxRadius = w * 0.34f

                        val activePointer = event.changes.firstOrNull { it.pressed }
                        if (activePointer != null) {
                            val delta = activePointer.position - center
                            val dist = sqrt(delta.x * delta.x + delta.y * delta.y).coerceAtLeast(0.001f)
                            val clampedDist = dist.coerceAtMost(maxRadius)
                            val clampedOffset = Offset(delta.x / dist * clampedDist, delta.y / dist * clampedDist)

                            if (!isActive && hapticEnabled) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                            isActive = true
                            knobOffset = clampedOffset

                            val nx = (clampedOffset.x / maxRadius).coerceIn(-1f, 1f)
                            val ny = (clampedOffset.y / maxRadius).coerceIn(-1f, 1f)
                            val l = nx < -0.18f
                            val r = nx > 0.18f
                            val d = ny > 0.48f && abs(nx) < 0.65f
                            callback(l, r, d, nx)
                        } else {
                            if (isActive) {
                                isActive = false
                                knobOffset = Offset.Zero
                                callback(false, false, false, 0f)
                            }
                        }
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        // Precision crosshair & recessed gate ring
        Canvas(modifier = Modifier.matchParentSize()) {
            val r = size.minDimension * 0.36f
            drawCircle(
                color = Color.White.copy(alpha = if (isActive) 0.18f else 0.08f),
                radius = r,
                style = Stroke(width = 1.5.dp.toPx())
            )
            drawLine(
                color = Color.White.copy(alpha = 0.08f),
                start = Offset(center.x - r, center.y),
                end = Offset(center.x + r, center.y),
                strokeWidth = 1.dp.toPx()
            )
            drawLine(
                color = Color.White.copy(alpha = 0.08f),
                start = Offset(center.x, center.y - r),
                end = Offset(center.x, center.y + r),
                strokeWidth = 1.dp.toPx()
            )
            if (isActive) {
                drawCircle(
                    color = NesCyanDash.copy(alpha = 0.22f),
                    radius = size.minDimension * 0.24f,
                    center = Offset(center.x + knobOffset.x, center.y + knobOffset.y)
                )
            }
        }

        // Directional glow cues on ring
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
            contentDescription = stringResource(R.string.cd_dpad_left),
            tint = if (knobOffset.x < -10f) NesCyanDash else Color.White.copy(alpha = 0.35f),
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 10.dp)
                .size(22.dp)
        )
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = stringResource(R.string.cd_dpad_right),
            tint = if (knobOffset.x > 10f) NesCyanDash else Color.White.copy(alpha = 0.35f),
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 10.dp)
                .size(22.dp)
        )
        Icon(
            imageVector = Icons.Filled.KeyboardArrowDown,
            contentDescription = stringResource(R.string.cd_dpad_down),
            tint = if (knobOffset.y > 14f) NesGold else Color.White.copy(alpha = 0.28f),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 8.dp)
                .size(20.dp)
        )

        // Floating Ergonomic Thumb Puck with 3D specular highlight
        Box(
            modifier = Modifier
                .offset { IntOffset(knobOffset.x.roundToInt(), knobOffset.y.roundToInt()) }
                .size(padSize * 0.43f)
                .shadow(if (isActive) 12.dp else 6.dp, CircleShape)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        listOf(
                            if (isActive) Color(0xFF67E8F9) else Color(0xFF64748B),
                            if (isActive) Color(0xFF0284C7) else Color(0xFF1E293B)
                        )
                    )
                )
                .border(
                    width = 2.dp,
                    brush = Brush.verticalGradient(
                        listOf(
                            Color.White.copy(alpha = if (isActive) 0.85f else 0.45f),
                            Color.Black.copy(alpha = 0.35f)
                        )
                    ),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(padSize * 0.20f)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = if (isActive) 0.28f else 0.12f))
            )
        }
    }
}

@Composable
fun NesDPad(
    onDirectionChanged: (left: Boolean, right: Boolean, down: Boolean, analogX: Float) -> Unit,
    hapticEnabled: Boolean,
    translucent: Boolean = false,
    padSize: Dp = 150.dp,
    modifier: Modifier = Modifier
) {
    val callback by rememberUpdatedState(onDirectionChanged)
    val haptic = LocalHapticFeedback.current
    var leftPressed by remember { mutableStateOf(false) }
    var rightPressed by remember { mutableStateOf(false) }
    var downPressed by remember { mutableStateOf(false) }
    var boxSize by remember { mutableStateOf(IntSize.Zero) }

    val baseBrush = Brush.radialGradient(
        colors = listOf(
            if (translucent) Color(0xAA1E293B) else Color(0xFF1E293B),
            if (translucent) Color(0x880B1120) else Color(0xFF0B1120)
        )
    )
    val armBrush = Brush.verticalGradient(
        listOf(
            if (translucent) Color(0xDD334155) else Color(0xFF334155),
            if (translucent) Color(0xDD1E293B) else Color(0xFF1E293B)
        )
    )
    val activeColor = NesCyanDash
    val leftCd = stringResource(R.string.cd_dpad_left)
    val rightCd = stringResource(R.string.cd_dpad_right)
    val downCd = stringResource(R.string.cd_dpad_down)

    Box(
        modifier = modifier
            .size(padSize)
            .onSizeChanged { boxSize = it }
            .shadow(if (translucent) 4.dp else 10.dp, CircleShape)
            .clip(CircleShape)
            .background(baseBrush)
            .border(
                2.dp,
                Brush.linearGradient(
                    listOf(Color.White.copy(alpha = 0.28f), Color.White.copy(alpha = 0.06f))
                ),
                CircleShape
            )
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent()
                        val w = boxSize.width.toFloat().coerceAtLeast(1f)
                        val cx = w / 2f
                        val cy = boxSize.height / 2f

                        var l = false; var r = false; var d = false
                        for (change in event.changes) {
                            if (change.pressed) {
                                val dx = change.position.x - cx
                                val dy = change.position.y - cy
                                val deadZone = w * 0.10f
                                if (dy > w * 0.18f && abs(dx) < w * 0.30f) {
                                    d = true
                                } else {
                                    if (dx < -deadZone) l = true
                                    if (dx > deadZone) r = true
                                    if (dy > w * 0.28f) d = true
                                }
                            }
                        }

                        if (l != leftPressed || r != rightPressed || d != downPressed) {
                            if ((l || r || d) && hapticEnabled) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                            leftPressed = l; rightPressed = r; downPressed = d
                            val ax = when {
                                l && !r -> -1f
                                r && !l -> 1f
                                else -> 0f
                            }
                            callback(l, r, d, ax)
                        }
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        val armThickness = padSize * 0.35f
        val armLength = padSize * 0.88f

        Box(
            Modifier
                .width(armThickness)
                .height(armLength)
                .shadow(4.dp, RoundedCornerShape(12.dp))
                .clip(RoundedCornerShape(12.dp))
                .background(armBrush)
                .border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(12.dp))
        )
        Box(
            Modifier
                .width(armLength)
                .height(armThickness)
                .shadow(4.dp, RoundedCornerShape(12.dp))
                .clip(RoundedCornerShape(12.dp))
                .background(armBrush)
                .border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(12.dp))
        )

        Box(
            modifier = Modifier.align(Alignment.CenterStart).padding(start = 6.dp).size(48.dp)
                .testTag("dpad_left").semantics { contentDescription = leftCd },
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, null, tint = if (leftPressed) activeColor else NesTextWhite, modifier = Modifier.size(30.dp))
        }

        Box(
            modifier = Modifier.align(Alignment.CenterEnd).padding(end = 6.dp).size(48.dp)
                .testTag("dpad_right").semantics { contentDescription = rightCd },
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = if (rightPressed) activeColor else NesTextWhite, modifier = Modifier.size(30.dp))
        }

        Box(
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 6.dp).size(48.dp)
                .testTag("dpad_down").semantics { contentDescription = downCd },
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Filled.KeyboardArrowDown, null, tint = if (downPressed) activeColor else NesTextWhite, modifier = Modifier.size(30.dp))
        }

        Box(
            Modifier
                .size(20.dp)
                .clip(CircleShape)
                .background(Color(0xFF0B1120))
                .border(1.dp, Color.White.copy(alpha = 0.15f), CircleShape)
        )
    }
}

@Composable
fun ModernActionCluster(
    hasAk47: Boolean,
    akLevel: Int,
    akAmmo: Int,
    akMaxAmmo: Int,
    akReloadProgress: Float,
    dashReadyRatio: Float,
    hapticEnabled: Boolean,
    onActionChanged: (runFire: Boolean, jump: Boolean, dash: Boolean) -> Unit,
    translucent: Boolean = false,
    modifier: Modifier = Modifier
) {
    val callback by rememberUpdatedState(onActionChanged)
    val haptic = LocalHapticFeedback.current
    var firePressed by remember { mutableStateOf(false) }
    var jumpPressed by remember { mutableStateOf(false) }
    var dashPressed by remember { mutableStateOf(false) }
    var areaSize by remember { mutableStateOf(IntSize.Zero) }

    val fireCd = stringResource(R.string.cd_btn_fire)
    val jumpCd = stringResource(R.string.cd_btn_jump)
    val dashCd = stringResource(R.string.cd_btn_dash)

    val clusterW = 200.dp
    val clusterH = 152.dp

    Box(
        modifier = modifier
            .width(clusterW)
            .height(clusterH)
            .onSizeChanged { areaSize = it }
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent()
                        val w = areaSize.width.toFloat().coerceAtLeast(1f)
                        val h = areaSize.height.toFloat().coerceAtLeast(1f)

                        val dashCenter = Offset(w * 0.22f, h * 0.28f)
                        val fireCenter = Offset(w * 0.28f, h * 0.74f)
                        val jumpCenter = Offset(w * 0.76f, h * 0.56f)

                        var d = false
                        var f = false
                        var j = false

                        for (change in event.changes) {
                            if (change.pressed) {
                                val p = change.position
                                val distDash = (p - dashCenter).getDistance()
                                val distFire = (p - fireCenter).getDistance()
                                val distJump = (p - jumpCenter).getDistance()

                                when {
                                    distDash <= w * 0.22f && distDash < distFire && distDash < distJump -> d = true
                                    distFire <= w * 0.28f && distFire <= distJump -> f = true
                                    distJump <= w * 0.31f -> j = true
                                }
                                if (distFire < w * 0.30f && distJump < w * 0.30f) {
                                    f = true; j = true
                                }
                            }
                        }

                        if (f != firePressed || j != jumpPressed || d != dashPressed) {
                            if (((j && !jumpPressed) || (d && !dashPressed)) && hapticEnabled) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                            firePressed = f
                            jumpPressed = j
                            dashPressed = d
                            callback(f, j, d)
                        }
                    }
                }
            }
    ) {
        // DASH button (Top-Left of arc)
        ModernRoundActionButton(
            label = stringResource(R.string.btn_dash),
            icon = Icons.Filled.Bolt,
            baseColors = listOf(Color(0xFF38BDF8), Color(0xFF0284C7)),
            pressedColors = listOf(Color(0xFF0EA5E9), Color(0xFF0369A1)),
            haloColor = NesCyanDash,
            isPressed = dashPressed,
            ringProgress = dashReadyRatio,
            size = 54.dp,
            translucent = translucent,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 12.dp, top = 2.dp)
                .testTag("btn_dash")
                .semantics { contentDescription = dashCd }
        )

        // FIRE / RUN / TIERED AK-47 BURST button (Bottom-Left of arc)
        val fireLabel = if (hasAk47) {
            if (akReloadProgress > 0f) "..." else "$akAmmo"
        } else {
            stringResource(R.string.btn_run)
        }
        val fireColors = when {
            !hasAk47 -> listOf(Color(0xFFF87171), Color(0xFFB91C1C))
            akLevel >= 4 -> listOf(Color(0xFFFB7185), Color(0xFFBE123C))
            akLevel == 3 -> listOf(Color(0xFF22D3EE), Color(0xFF0369A1))
            akLevel == 2 -> listOf(Color(0xFFFBBF24), Color(0xFFB45309))
            else -> listOf(Color(0xFFF59E0B), Color(0xFFDC2626))
        }
        val fireHalo = when {
            !hasAk47 -> NesMarioRed
            akLevel >= 4 -> Color(0xFFFB7185)
            akLevel == 3 -> NesCyanDash
            else -> NesGold
        }
        val maxCap = akMaxAmmo.coerceAtLeast(1).toFloat()
        ModernRoundActionButton(
            label = if (hasAk47) (if (akLevel > 1) "${stringResource(R.string.btn_fire)} Lv$akLevel" else stringResource(R.string.btn_fire)) else stringResource(R.string.btn_run),
            badgeText = if (hasAk47) fireLabel else null,
            icon = Icons.Filled.LocalFireDepartment,
            baseColors = fireColors,
            pressedColors = listOf(Color(0xFFD97706), Color(0xFF991B1B)),
            haloColor = fireHalo,
            isPressed = firePressed,
            ringProgress = if (hasAk47) (if (akReloadProgress > 0f) akReloadProgress else akAmmo / maxCap) else 1f,
            size = 66.dp,
            translucent = translucent,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 12.dp, bottom = 4.dp)
                .testTag("btn_b_run_fire")
                .semantics { contentDescription = fireCd }
        )

        // JUMP button (Right main thumb button)
        ModernRoundActionButton(
            label = stringResource(R.string.btn_jump),
            icon = Icons.Filled.ArrowUpward,
            baseColors = listOf(Color(0xFF4ADE80), Color(0xFF059669)),
            pressedColors = listOf(Color(0xFF10B981), Color(0xFF047857)),
            haloColor = Color(0xFF34D399),
            isPressed = jumpPressed,
            ringProgress = 1f,
            size = 76.dp,
            translucent = translucent,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 8.dp, top = 10.dp)
                .testTag("btn_a_jump")
                .semantics { contentDescription = jumpCd }
        )
    }
}

@Composable
private fun ModernRoundActionButton(
    label: String,
    icon: ImageVector,
    baseColors: List<Color>,
    pressedColors: List<Color>,
    haloColor: Color,
    isPressed: Boolean,
    ringProgress: Float,
    size: Dp,
    translucent: Boolean,
    badgeText: String? = null,
    modifier: Modifier = Modifier
) {
    val offsetY by animateDpAsState(targetValue = if (isPressed) 3.dp else 0.dp, label = "btnOffset")
    val borderColor by animateColorAsState(
        targetValue = if (isPressed) Color.White else Color.White.copy(alpha = 0.55f),
        label = "borderColor"
    )
    val alpha = if (translucent) 0.88f else 1f

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .size(size + 6.dp)
                .offset(y = offsetY)
                .clip(CircleShape)
                .background(
                    if (isPressed) haloColor.copy(alpha = 0.34f) else Color.Black.copy(alpha = 0.24f)
                )
                .padding(3.dp)
                .shadow(if (isPressed) 2.dp else 10.dp, CircleShape)
                .clip(CircleShape)
                .background(
                    Brush.verticalGradient(
                        (if (isPressed) pressedColors else baseColors).map { it.copy(alpha = alpha) }
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            // Glossy specular crescent & progress ring
            Canvas(modifier = Modifier.matchParentSize()) {
                // Top specular glass highlight
                drawArc(
                    color = Color.White.copy(alpha = if (isPressed) 0.16f else 0.32f),
                    startAngle = -145f,
                    sweepAngle = 110f,
                    useCenter = false,
                    style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round)
                )
                // Active ammo/cooldown ring
                drawArc(
                    color = borderColor,
                    startAngle = -90f,
                    sweepAngle = 360f * ringProgress.coerceIn(0f, 1f),
                    useCenter = false,
                    style = Stroke(width = 2.8.dp.toPx(), cap = StrokeCap.Round)
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = NesTextWhite,
                    modifier = Modifier.size(size * 0.40f)
                )
                if (badgeText != null) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall,
                        color = NesTextWhite,
                        fontSize = 9.sp
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (translucent) NesTextWhite else NesTextMuted,
            fontSize = 10.sp
        )
    }
}

@Composable
fun ConsoleSystemButtons(
    isPaused: Boolean,
    isMuted: Boolean,
    onTogglePause: () -> Unit,
    onToggleMute: () -> Unit,
    onRestart: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .shadow(6.dp, RoundedCornerShape(26.dp))
            .clip(RoundedCornerShape(26.dp))
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF232B3E), NesConsolePanel)
                )
            )
            .border(1.2.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(26.dp))
            .padding(horizontal = 10.dp, vertical = 3.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onToggleMute,
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(Color(0x440F172A))
                .testTag("btn_sound")
        ) {
            Icon(
                imageVector = if (isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                contentDescription = stringResource(R.string.cd_btn_sound),
                tint = if (isMuted) NesTextMuted else NesGold
            )
        }

        IconButton(
            onClick = onTogglePause,
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(
                    Brush.verticalGradient(listOf(Color(0xFF475569), NesButtonGray))
                )
                .border(1.dp, Color.White.copy(alpha = 0.2f), CircleShape)
                .testTag("btn_pause")
        ) {
            Icon(
                imageVector = if (isPaused) Icons.Filled.PlayArrow else Icons.Filled.Pause,
                contentDescription = stringResource(R.string.cd_btn_pause),
                tint = NesTextWhite
            )
        }

        IconButton(
            onClick = onRestart,
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(Color(0x440F172A))
                .testTag("btn_restart")
        ) {
            Icon(
                imageVector = Icons.Filled.Refresh,
                contentDescription = stringResource(R.string.cd_btn_restart),
                tint = NesTextWhite.copy(alpha = 0.8f)
            )
        }

        IconButton(
            onClick = onOpenSettings,
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(Color(0x440F172A))
                .testTag("btn_settings")
        ) {
            Icon(
                imageVector = Icons.Filled.Settings,
                contentDescription = stringResource(R.string.cd_btn_settings),
                tint = NesCyanDash
            )
        }
    }
}
