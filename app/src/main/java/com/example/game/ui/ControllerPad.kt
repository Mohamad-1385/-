package com.example.game.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Colorize
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Whatshot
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.model.MAX_WEAPON_LEVEL
import com.example.game.model.MagicType
import com.example.game.model.WeaponType
import com.example.ui.theme.LobbyBgDeep
import com.example.ui.theme.LobbySurfaceHigh
import com.example.ui.theme.NesConsolePanel
import com.example.ui.theme.NesCyanDash
import com.example.ui.theme.NesGold
import com.example.ui.theme.NesMarioRed
import com.example.ui.theme.NesTextMuted
import com.example.ui.theme.NesTextWhite
import com.example.ui.theme.PixelFontFamily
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
            Color(if (translucent) 0xAA172033 else 0xFF1A2337),
            Color(if (translucent) 0x88070B14 else 0xFF080D18)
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
                        val center = Offset(w / 2f, boxSize.height.toFloat().coerceAtLeast(1f) / 2f)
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
        Canvas(modifier = Modifier.matchParentSize()) {
            val outerR = size.minDimension * 0.44f
            val innerR = size.minDimension * 0.30f
            // Outer calibration track
            drawCircle(
                color = if (isActive) NesCyanDash.copy(alpha = 0.24f) else Color.White.copy(alpha = 0.09f),
                radius = outerR,
                style = Stroke(width = 1.4.dp.toPx())
            )
            // Inner deadzone track
            drawCircle(
                color = Color.White.copy(alpha = 0.06f),
                radius = innerR,
                style = Stroke(width = 1.dp.toPx())
            )
            // Crosshair guides
            drawLine(
                color = Color.White.copy(alpha = 0.07f),
                start = Offset(center.x - outerR, center.y),
                end = Offset(center.x + outerR, center.y),
                strokeWidth = 1.dp.toPx()
            )
            drawLine(
                color = Color.White.copy(alpha = 0.07f),
                start = Offset(center.x, center.y - outerR),
                end = Offset(center.x, center.y + outerR),
                strokeWidth = 1.dp.toPx()
            )
            if (isActive) {
                drawCircle(
                    color = NesCyanDash.copy(alpha = 0.24f),
                    radius = size.minDimension * 0.26f,
                    center = Offset(center.x + knobOffset.x, center.y + knobOffset.y)
                )
            }
        }

        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
            contentDescription = stringResource(R.string.cd_dpad_left),
            tint = if (knobOffset.x < -10f) NesCyanDash else Color.White.copy(alpha = 0.38f),
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 8.dp)
                .size(20.dp)
        )
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = stringResource(R.string.cd_dpad_right),
            tint = if (knobOffset.x > 10f) NesCyanDash else Color.White.copy(alpha = 0.38f),
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 8.dp)
                .size(20.dp)
        )
        Icon(
            imageVector = Icons.Filled.KeyboardArrowDown,
            contentDescription = stringResource(R.string.cd_dpad_down),
            tint = if (knobOffset.y > 14f) NesGold else Color.White.copy(alpha = 0.28f),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 7.dp)
                .size(19.dp)
        )

        // Sculpted 3D DualSense Thumbstick Cap
        Box(
            modifier = Modifier
                .offset { IntOffset(knobOffset.x.roundToInt(), knobOffset.y.roundToInt()) }
                .size(padSize * 0.44f)
                .shadow(if (isActive) 14.dp else 7.dp, CircleShape)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        listOf(
                            if (isActive) Color(0xFF38BDF8) else Color(0xFF475569),
                            if (isActive) Color(0xFF0369A1) else Color(0xFF1E293B),
                            Color(0xFF0F172A)
                        )
                    )
                )
                .border(
                    width = 2.dp,
                    brush = Brush.verticalGradient(
                        listOf(
                            if (isActive) Color(0xFFE0F2FE) else Color.White.copy(alpha = 0.48f),
                            Color.Black.copy(alpha = 0.45f)
                        )
                    ),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(padSize * 0.26f)
                    .clip(CircleShape)
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.Black.copy(alpha = 0.28f),
                                Color.White.copy(alpha = if (isActive) 0.22f else 0.10f)
                            )
                        )
                    )
                    .border(1.dp, Color.White.copy(alpha = 0.16f), CircleShape)
            )
        }
    }
}

@Composable
fun ClassicArcadeJoystick(
    onDirectionChanged: (left: Boolean, right: Boolean, down: Boolean, analogX: Float) -> Unit,
    hapticEnabled: Boolean,
    translucent: Boolean = false,
    padSize: Dp = 148.dp,
    modifier: Modifier = Modifier
) {
    val callback by rememberUpdatedState(onDirectionChanged)
    val haptic = LocalHapticFeedback.current
    var boxSize by remember { mutableStateOf(IntSize.Zero) }
    var knobOffset by remember { mutableStateOf(Offset.Zero) }
    var isActive by remember { mutableStateOf(false) }
    val alpha = if (translucent) 0.88f else 1f

    Box(
        modifier = modifier
            .size(padSize)
            .onSizeChanged { boxSize = it }
            .shadow(if (translucent) 3.dp else 6.dp, RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFFE3DFD5).copy(alpha = alpha),
                        Color(0xFFC8C3B8).copy(alpha = alpha)
                    )
                )
            )
            .border(
                width = 2.5.dp,
                color = Color(0xFF4A4A4F).copy(alpha = alpha),
                shape = RoundedCornerShape(16.dp)
            )
            .testTag("modern_joystick")
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent()
                        val w = boxSize.width.toFloat().coerceAtLeast(1f)
                        val center = Offset(w / 2f, boxSize.height.toFloat().coerceAtLeast(1f) / 2f)
                        val maxRadius = w * 0.31f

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
        // Inner dark faceplate mimicking classic NES/Famicom controller recess
        Canvas(modifier = Modifier.matchParentSize()) {
            val inset = 7.dp.toPx()
            drawRoundRect(
                color = Color(0xFF23252A).copy(alpha = alpha),
                topLeft = Offset(inset, inset),
                size = androidx.compose.ui.geometry.Size(size.width - inset * 2f, size.height - inset * 2f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(11.dp.toPx(), 11.dp.toPx())
            )
            // Classic corner screw accents
            val screwR = 2.2.dp.toPx()
            val screwOffset = 14.dp.toPx()
            listOf(
                Offset(screwOffset, screwOffset),
                Offset(size.width - screwOffset, screwOffset),
                Offset(screwOffset, size.height - screwOffset),
                Offset(size.width - screwOffset, size.height - screwOffset)
            ).forEach { pt ->
                drawCircle(color = Color(0xFF555961).copy(alpha = alpha), radius = screwR, center = pt)
            }

            // Classic octagonal-style matte well
            val gateRadius = size.minDimension * 0.34f
            drawCircle(
                color = Color(0xFF141519).copy(alpha = alpha),
                radius = gateRadius
            )
            drawCircle(
                color = Color(0xFF454952).copy(alpha = alpha),
                radius = gateRadius,
                style = Stroke(width = 2.5.dp.toPx())
            )
            // Subtle crosshairs for classic cardinal alignment
            val tickInner = gateRadius * 0.56f
            val tickOuter = gateRadius * 0.88f
            val tickColor = Color(0xFF3E424B).copy(alpha = alpha)
            drawLine(tickColor, Offset(center.x - tickOuter, center.y), Offset(center.x - tickInner, center.y), strokeWidth = 3.dp.toPx(), cap = StrokeCap.Round)
            drawLine(tickColor, Offset(center.x + tickInner, center.y), Offset(center.x + tickOuter, center.y), strokeWidth = 3.dp.toPx(), cap = StrokeCap.Round)
            drawLine(tickColor, Offset(center.x, center.y - tickOuter), Offset(center.x, center.y - tickInner), strokeWidth = 3.dp.toPx(), cap = StrokeCap.Round)
            drawLine(tickColor, Offset(center.x, center.y + tickInner), Offset(center.x, center.y + tickOuter), strokeWidth = 3.dp.toPx(), cap = StrokeCap.Round)

            // Black dust washer at shaft base
            drawCircle(
                color = Color(0xFF0A0B0D),
                radius = size.minDimension * 0.14f
            )
            drawCircle(
                color = Color(0xFF353840),
                radius = size.minDimension * 0.14f,
                style = Stroke(width = 1.5.dp.toPx())
            )
            // Brushed chrome steel shaft connecting base socket to red ball-top
            drawLine(
                color = Color(0xFF6B7280),
                start = center,
                end = Offset(center.x + knobOffset.x, center.y + knobOffset.y),
                strokeWidth = 7.5.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color(0xFFD1D5DB),
                start = center,
                end = Offset(center.x + knobOffset.x, center.y + knobOffset.y),
                strokeWidth = 2.5.dp.toPx(),
                cap = StrokeCap.Round
            )
        }

        // Subtle embossed classic directional indicators
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
            contentDescription = stringResource(R.string.cd_dpad_left),
            tint = if (knobOffset.x < -10f) Color(0xFFE5C158) else Color(0xFF7D828C),
            modifier = Modifier.align(Alignment.CenterStart).padding(start = 9.dp).size(16.dp)
        )
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = stringResource(R.string.cd_dpad_right),
            tint = if (knobOffset.x > 10f) Color(0xFFE5C158) else Color(0xFF7D828C),
            modifier = Modifier.align(Alignment.CenterEnd).padding(end = 9.dp).size(16.dp)
        )
        Icon(
            imageVector = Icons.Filled.KeyboardArrowDown,
            contentDescription = stringResource(R.string.cd_dpad_down),
            tint = if (knobOffset.y > 14f) Color(0xFFE5C158) else Color(0xFF7D828C),
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 8.dp).size(16.dp)
        )

        // Authentic Classic Red Arcade Ball-Top (matte deep crimson)
        Box(
            modifier = Modifier
                .offset { IntOffset(knobOffset.x.roundToInt(), knobOffset.y.roundToInt()) }
                .size(padSize * 0.42f)
                .shadow(if (isActive) 10.dp else 6.dp, CircleShape)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        listOf(
                            if (isActive) Color(0xFFEF4444) else Color(0xFFDC2626),
                            Color(0xFFB31A1A),
                            Color(0xFF6B0F0F)
                        )
                    )
                )
                .border(1.8.dp, Color(0xFF2D0707), CircleShape)
        ) {
            // Classic plastic specular highlight
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 10.dp, top = 8.dp)
                    .size(11.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.42f))
            )
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 14.dp, top = 16.dp)
                    .size(4.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.25f))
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

                        var l = false; var r = false; var d = false
                        for (change in event.changes) {
                            if (change.pressed) {
                                val dx = change.position.x - cx
                                val dy = change.position.y - boxSize.height / 2f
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
        val armThickness = padSize * 0.36f
        val armLength = padSize * 0.88f

        Box(
            Modifier
                .width(armThickness)
                .height(armLength)
                .shadow(6.dp, RoundedCornerShape(14.dp))
                .clip(RoundedCornerShape(14.dp))
                .background(armBrush)
                .border(1.2.dp, Color.White.copy(alpha = 0.20f), RoundedCornerShape(14.dp))
        )
        Box(
            Modifier
                .width(armLength)
                .height(armThickness)
                .shadow(6.dp, RoundedCornerShape(14.dp))
                .clip(RoundedCornerShape(14.dp))
                .background(armBrush)
                .border(1.2.dp, Color.White.copy(alpha = 0.20f), RoundedCornerShape(14.dp))
        )

        Box(
            modifier = Modifier.align(Alignment.CenterStart).padding(start = 6.dp).size(48.dp)
                .clip(CircleShape)
                .background(if (leftPressed) activeColor.copy(alpha = 0.26f) else Color.Transparent)
                .testTag("dpad_left").semantics { contentDescription = leftCd },
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, null, tint = if (leftPressed) activeColor else NesTextWhite, modifier = Modifier.size(30.dp))
        }

        Box(
            modifier = Modifier.align(Alignment.CenterEnd).padding(end = 6.dp).size(48.dp)
                .clip(CircleShape)
                .background(if (rightPressed) activeColor.copy(alpha = 0.26f) else Color.Transparent)
                .testTag("dpad_right").semantics { contentDescription = rightCd },
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = if (rightPressed) activeColor else NesTextWhite, modifier = Modifier.size(30.dp))
        }

        Box(
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 6.dp).size(48.dp)
                .clip(CircleShape)
                .background(if (downPressed) NesGold.copy(alpha = 0.26f) else Color.Transparent)
                .testTag("dpad_down").semantics { contentDescription = downCd },
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Filled.KeyboardArrowDown, null, tint = if (downPressed) NesGold else NesTextWhite, modifier = Modifier.size(30.dp))
        }

        Box(
            Modifier
                .size(22.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(listOf(Color(0xFF090D16), Color(0xFF1E293B)))
                )
                .border(1.2.dp, Color.White.copy(alpha = 0.18f), CircleShape)
        )
    }
}

@Composable
fun QuickWeaponSwapButton(
    weaponType: WeaponType,
    secondaryWeaponType: WeaponType? = null,
    akLevel: Int,
    onSwapWeapon: () -> Unit,
    translucent: Boolean = false,
    modifier: Modifier = Modifier
) {
    val swapCd = stringResource(R.string.cd_btn_swap)
    val accent = Color(weaponType.accentArgb)
    val labelText = if (secondaryWeaponType != null && secondaryWeaponType != weaponType) {
        "${weaponType.shortTag} ⇄ ${secondaryWeaponType.shortTag}"
    } else {
        "${weaponType.shortTag} Lv${akLevel.coerceIn(1, MAX_WEAPON_LEVEL)}"
    }
    TacticalQuickPill(
        label = labelText,
        icon = Icons.Filled.SwapHoriz,
        accent = accent,
        highlighted = false,
        translucent = translucent,
        onClick = onSwapWeapon,
        modifier = modifier
            .testTag("btn_swap")
            .semantics { contentDescription = swapCd }
    )
}

@Composable
fun QuickReloadButton(
    onReload: () -> Unit,
    translucent: Boolean = false,
    modifier: Modifier = Modifier
) {
    val reloadCd = stringResource(R.string.cd_btn_reload)
    TacticalQuickPill(
        label = stringResource(R.string.btn_reload),
        icon = Icons.Filled.Replay,
        accent = NesCyanDash,
        highlighted = false,
        translucent = translucent,
        onClick = onReload,
        modifier = modifier
            .testTag("btn_reload")
            .semantics { contentDescription = reloadCd }
    )
}

@Composable
fun QuickUltimateButton(
    ultimateRatio: Float,
    onTriggerUltimate: () -> Unit,
    translucent: Boolean = false,
    modifier: Modifier = Modifier
) {
    val ready = ultimateRatio >= 1f
    val ultCd = stringResource(R.string.cd_btn_ultimate)
    val accent = if (ready) NesGold else Color(0xFF64748B)
    TacticalQuickPill(
        label = if (ready) stringResource(R.string.btn_ultimate) else "${(ultimateRatio * 100).toInt()}%",
        icon = Icons.Filled.Whatshot,
        accent = accent,
        highlighted = ready,
        enabled = ready,
        translucent = translucent,
        onClick = onTriggerUltimate,
        modifier = modifier
            .testTag("btn_ultimate")
            .semantics { contentDescription = ultCd }
    )
}

@Composable
fun TacticalQuickPill(
    label: String,
    icon: ImageVector,
    accent: Color,
    highlighted: Boolean = false,
    enabled: Boolean = true,
    translucent: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgBrush = if (highlighted) {
        Brush.horizontalGradient(listOf(Color(0xEEB91C1C), Color(0xEE7F1D1D)))
    } else {
        Brush.verticalGradient(
            listOf(
                Color(if (translucent) 0xCC182238 else 0xFF1B2640),
                Color(if (translucent) 0xB8090E1A else 0xFF0D1322)
            )
        )
    }
    Row(
        modifier = modifier
            .height(48.dp)
            .shadow(if (highlighted) 10.dp else 5.dp, RoundedCornerShape(24.dp))
            .clip(RoundedCornerShape(24.dp))
            .background(bgBrush)
            .border(
                width = if (highlighted) 1.8.dp else 1.2.dp,
                color = if (highlighted) NesGold else accent.copy(alpha = 0.65f),
                shape = RoundedCornerShape(24.dp)
            )
            .clickable(enabled = enabled, onClick = onClick)
            .padding(start = 6.dp, end = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(if (highlighted) NesGold.copy(alpha = 0.24f) else accent.copy(alpha = 0.16f))
                .border(1.dp, accent.copy(alpha = 0.55f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(16.dp)
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (highlighted) FontWeight.Bold else FontWeight.SemiBold,
            color = if (enabled) NesTextWhite else NesTextMuted,
            fontSize = 9.5.sp,
            maxLines = 1
        )
    }
}

@Composable
fun ModernActionCluster(
    hasAk47: Boolean,
    weaponType: WeaponType,
    akLevel: Int,
    akAmmo: Int,
    akMaxAmmo: Int,
    infiniteAmmo: Boolean = true,
    akReloadProgress: Float,
    magicType: MagicType,
    magicReadyRatio: Float,
    hasSword: Boolean,
    swordReadyRatio: Float,
    dashReadyRatio: Float,
    hapticEnabled: Boolean,
    onActionChanged: (runFire: Boolean, jump: Boolean, dash: Boolean, magic: Boolean, sword: Boolean) -> Unit,
    translucent: Boolean = false,
    compact: Boolean = false,
    modifier: Modifier = Modifier
) {
    val callback by rememberUpdatedState(onActionChanged)
    val magicEnabled by rememberUpdatedState(magicType != MagicType.NONE)
    val swordEnabled by rememberUpdatedState(hasSword)
    val haptic = LocalHapticFeedback.current
    var firePressed by remember { mutableStateOf(false) }
    var jumpPressed by remember { mutableStateOf(false) }
    var dashPressed by remember { mutableStateOf(false) }
    var magicPressed by remember { mutableStateOf(false) }
    var swordPressed by remember { mutableStateOf(false) }
    var areaSize by remember { mutableStateOf(IntSize.Zero) }

    val fireCd = stringResource(R.string.cd_btn_fire)
    val jumpCd = stringResource(R.string.cd_btn_jump)
    val dashCd = stringResource(R.string.cd_btn_dash)
    val magicCd = stringResource(R.string.cd_btn_magic)
    val swordCd = stringResource(R.string.cd_btn_sword)

    val clusterW = if (compact) 196.dp else 224.dp
    val clusterH = if (compact) 148.dp else 164.dp
    val smallBtnSize = if (compact) 42.dp else 44.dp
    val fireBtnSize = if (compact) 52.dp else 58.dp
    val jumpBtnSize = if (compact) 62.dp else 68.dp

    Box(
        modifier = modifier
            .width(clusterW)
            .height(clusterH)
            .onSizeChanged { areaSize = it }
            .pointerInput(compact) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent()
                        val w = areaSize.width.toFloat().coerceAtLeast(1f)
                        val h = areaSize.height.toFloat().coerceAtLeast(1f)

                        val dashCenter = Offset(w * 0.14f, h * 0.21f)
                        val magicCenter = Offset(w * 0.49f, h * 0.17f)
                        val swordCenter = Offset(w * 0.84f, h * 0.21f)
                        val fireCenter = Offset(w * 0.27f, h * 0.69f)
                        val jumpCenter = Offset(w * 0.77f, h * 0.67f)

                        var d = false
                        var f = false
                        var j = false
                        var mg = false
                        var sw = false

                        for (change in event.changes) {
                            if (change.pressed) {
                                val p = change.position
                                val distDash = (p - dashCenter).getDistance()
                                val distMagic = if (magicEnabled) (p - magicCenter).getDistance() else Float.MAX_VALUE
                                val distSword = if (swordEnabled) (p - swordCenter).getDistance() else Float.MAX_VALUE
                                val distFire = (p - fireCenter).getDistance()
                                val distJump = (p - jumpCenter).getDistance()

                                val minDist = minOf(distDash, distMagic, distSword, distFire, distJump)
                                when (minDist) {
                                    distDash -> if (distDash <= w * 0.21f) d = true
                                    distMagic -> if (distMagic <= w * 0.21f) mg = true
                                    distSword -> if (distSword <= w * 0.21f) sw = true
                                    distFire -> if (distFire <= w * 0.27f) f = true
                                    distJump -> if (distJump <= w * 0.29f) j = true
                                }
                                if (distFire < w * 0.25f && distJump < w * 0.25f) {
                                    f = true; j = true
                                }
                            }
                        }

                        if (f != firePressed || j != jumpPressed || d != dashPressed || mg != magicPressed || sw != swordPressed) {
                            if (((j && !jumpPressed) || (d && !dashPressed) || (mg && !magicPressed) || (sw && !swordPressed)) && hapticEnabled) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                            firePressed = f
                            jumpPressed = j
                            dashPressed = d
                            magicPressed = mg
                            swordPressed = sw
                            callback(f, j, d, mg, sw)
                        }
                    }
                }
            }
    ) {
        // DASH button (Top-Left arc)
        ModernRoundActionButton(
            label = stringResource(R.string.btn_dash),
            showLabel = !compact,
            icon = Icons.Filled.Bolt,
            baseColors = listOf(Color(0xFF38BDF8), Color(0xFF0284C7)),
            pressedColors = listOf(Color(0xFF0EA5E9), Color(0xFF0369A1)),
            haloColor = NesCyanDash,
            isPressed = dashPressed,
            ringProgress = dashReadyRatio,
            size = smallBtnSize,
            translucent = translucent,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 2.dp, top = 6.dp)
                .testTag("btn_dash")
                .semantics { contentDescription = dashCd }
        )

        // MAGIC button (Top-Center arc)
        if (magicType != MagicType.NONE) {
            val magicAccent = Color(magicType.colorArgb)
            ModernRoundActionButton(
                label = magicType.persianName,
                showLabel = !compact,
                icon = Icons.Filled.AutoFixHigh,
                baseColors = listOf(magicAccent, Color(0xFF1E293B)),
                pressedColors = listOf(Color.White, magicAccent),
                haloColor = magicAccent,
                isPressed = magicPressed,
                ringProgress = magicReadyRatio,
                size = smallBtnSize,
                translucent = translucent,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 0.dp)
                    .testTag("btn_magic")
                    .semantics { contentDescription = magicCd }
            )
        }

        // SPECIAL HERO SWORD button (Top-Right arc)
        if (hasSword) {
            ModernRoundActionButton(
                label = stringResource(R.string.btn_sword),
                showLabel = !compact,
                icon = Icons.Filled.Colorize,
                baseColors = listOf(Color(0xFF67E8F9), Color(0xFF0284C7)),
                pressedColors = listOf(Color(0xFFFFFFFF), Color(0xFF0EA5E9)),
                haloColor = Color(0xFF38BDF8),
                isPressed = swordPressed,
                ringProgress = swordReadyRatio,
                size = smallBtnSize,
                translucent = translucent,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(end = 2.dp, top = 6.dp)
                    .testTag("btn_sword")
                    .semantics { contentDescription = swordCd }
            )
        }

        // FIRE / RUN / EQUIPPED WEAPON button (Bottom-Left primary)
        val outOfAmmo = hasAk47 && !infiniteAmmo && akAmmo <= 0
        val wColor = Color(weaponType.accentArgb)
        val fireColors = when {
            outOfAmmo -> listOf(Color(0xFF475569), Color(0xFF1E293B))
            !hasAk47 -> listOf(Color(0xFFF87171), Color(0xFFB91C1C))
            akLevel >= 5 -> listOf(Color(0xFFFACC15), Color(0xFF0EA5E9))
            else -> listOf(wColor, Color(0xFF1E293B))
        }
        val fireHalo = when {
            outOfAmmo -> Color(0xFFEF4444)
            !hasAk47 -> NesMarioRed
            akLevel >= 5 -> NesGold
            else -> wColor
        }
        val weaponShortLabel = if (hasAk47) {
            if (compact) weaponType.shortTag else {
                val lvTag = if (akLevel >= MAX_WEAPON_LEVEL) "LV.5" else "Lv$akLevel"
                "${weaponType.shortTag} $lvTag"
            }
        } else {
            stringResource(R.string.btn_run)
        }
        val ammoBadge = when {
            !hasAk47 -> null
            infiniteAmmo -> "∞"
            else -> "$akAmmo"
        }
        val ammoRing = when {
            !hasAk47 || infiniteAmmo -> 1f
            akReloadProgress > 0f -> akReloadProgress
            else -> (akAmmo.toFloat() / akMaxAmmo.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
        }
        ModernRoundActionButton(
            label = weaponShortLabel,
            showLabel = true,
            badgeText = ammoBadge,
            icon = Icons.Filled.LocalFireDepartment,
            baseColors = fireColors,
            pressedColors = listOf(Color(0xFFD97706), Color(0xFF991B1B)),
            haloColor = fireHalo,
            isPressed = firePressed,
            ringProgress = ammoRing,
            size = fireBtnSize,
            translucent = translucent,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = if (compact) 16.dp else 18.dp, bottom = 4.dp)
                .testTag("btn_b_run_fire")
                .semantics { contentDescription = fireCd }
        )

        // JUMP button (Bottom-Right largest thumb button)
        ModernRoundActionButton(
            label = stringResource(R.string.btn_jump),
            showLabel = true,
            icon = Icons.Filled.ArrowUpward,
            baseColors = listOf(Color(0xFF4ADE80), Color(0xFF059669)),
            pressedColors = listOf(Color(0xFF10B981), Color(0xFF047857)),
            haloColor = Color(0xFF34D399),
            isPressed = jumpPressed,
            ringProgress = 1f,
            size = jumpBtnSize,
            translucent = translucent,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = if (compact) 6.dp else 8.dp, bottom = 4.dp)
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
    showLabel: Boolean = true,
    badgeText: String? = null,
    modifier: Modifier = Modifier
) {
    val offsetY by animateDpAsState(
        targetValue = if (isPressed) 2.5.dp else 0.dp,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "btnOffset"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isPressed) Color.White else haloColor.copy(alpha = 0.90f),
        label = "borderColor"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        val outerSize = (size + 6.dp).coerceAtLeast(48.dp)
        Box(
            modifier = Modifier
                .size(outerSize)
                .offset(y = offsetY)
                .clip(CircleShape)
                .background(
                    if (translucent) {
                        Brush.radialGradient(
                            listOf(
                                if (isPressed) haloColor.copy(alpha = 0.50f) else Color(0xCC0D1628),
                                if (isPressed) haloColor.copy(alpha = 0.28f) else Color(0xAA050811)
                            )
                        )
                    } else {
                        Brush.radialGradient(
                            listOf(
                                if (isPressed) haloColor.copy(alpha = 0.42f) else haloColor.copy(alpha = 0.14f),
                                Color(0xBB050811)
                            )
                        )
                    }
                )
                .border(
                    width = if (translucent) 1.1.dp else 1.dp,
                    color = if (isPressed) Color.White.copy(alpha = 0.7f) else haloColor.copy(alpha = if (translucent) 0.42f else 0.16f),
                    shape = CircleShape
                )
                .padding(3.dp)
                .shadow(if (isPressed || translucent) 0.dp else 8.dp, CircleShape)
                .clip(CircleShape)
                .background(
                    if (translucent) {
                        Brush.verticalGradient(
                            if (isPressed) {
                                listOf(haloColor.copy(alpha = 0.85f), haloColor.copy(alpha = 0.45f))
                            } else {
                                listOf(haloColor.copy(alpha = 0.34f), Color(0x990A1220))
                            }
                        )
                    } else {
                        Brush.verticalGradient(if (isPressed) pressedColors else baseColors)
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.matchParentSize()) {
                drawArc(
                    color = Color.White.copy(alpha = if (isPressed) 0.24f else 0.36f),
                    startAngle = -140f,
                    sweepAngle = 92f,
                    useCenter = false,
                    style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                )
                drawArc(
                    color = borderColor,
                    startAngle = -90f,
                    sweepAngle = 360f * ringProgress.coerceIn(0f, 1f),
                    useCenter = false,
                    style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round)
                )
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (translucent && !isPressed) Color.White.copy(alpha = 0.96f) else NesTextWhite,
                    modifier = Modifier.size(size * (if (badgeText != null) 0.36f else 0.44f))
                )
                if (badgeText != null) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = NesGold,
                        fontSize = 8.sp,
                        maxLines = 1
                    )
                }
            }
        }
        if (showLabel) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = if (translucent) Color.White.copy(alpha = 0.92f) else NesTextMuted,
                fontSize = 8.5.sp,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
fun ClassicArcadeActionCluster(
    hasAk47: Boolean,
    weaponType: WeaponType,
    akLevel: Int,
    akAmmo: Int,
    akMaxAmmo: Int,
    infiniteAmmo: Boolean = true,
    akReloadProgress: Float,
    magicType: MagicType,
    magicReadyRatio: Float,
    hasSword: Boolean,
    swordReadyRatio: Float,
    dashReadyRatio: Float,
    hapticEnabled: Boolean,
    onActionChanged: (runFire: Boolean, jump: Boolean, dash: Boolean, magic: Boolean, sword: Boolean) -> Unit,
    translucent: Boolean = false,
    compact: Boolean = false,
    modifier: Modifier = Modifier
) {
    val callback by rememberUpdatedState(onActionChanged)
    val magicEnabled by rememberUpdatedState(magicType != MagicType.NONE)
    val swordEnabled by rememberUpdatedState(hasSword)
    val haptic = LocalHapticFeedback.current
    var firePressed by remember { mutableStateOf(false) }
    var jumpPressed by remember { mutableStateOf(false) }
    var dashPressed by remember { mutableStateOf(false) }
    var magicPressed by remember { mutableStateOf(false) }
    var swordPressed by remember { mutableStateOf(false) }
    var areaSize by remember { mutableStateOf(IntSize.Zero) }

    val fireCd = stringResource(R.string.cd_btn_fire)
    val jumpCd = stringResource(R.string.cd_btn_jump)
    val dashCd = stringResource(R.string.cd_btn_dash)
    val magicCd = stringResource(R.string.cd_btn_magic)
    val swordCd = stringResource(R.string.cd_btn_sword)

    // Generous vertical space so B sits clearly lower-left and A clearly higher-right
    val clusterW = if (compact) 186.dp else 210.dp
    val clusterH = if (compact) 168.dp else 188.dp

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

                        val dashCenter = Offset(w * 0.16f, h * 0.13f)
                        val magicCenter = Offset(w * 0.48f, h * 0.13f)
                        val swordCenter = Offset(w * 0.80f, h * 0.13f)
                        // Authentic diagonal stagger: B lower-left, A clearly higher-right
                        val fireCenter = Offset(w * 0.25f, h * 0.77f)
                        val jumpCenter = Offset(w * 0.75f, h * 0.50f)

                        var d = false
                        var f = false
                        var j = false
                        var mg = false
                        var sw = false

                        for (change in event.changes) {
                            if (change.pressed) {
                                val p = change.position
                                val distDash = (p - dashCenter).getDistance()
                                val distMagic = if (magicEnabled) (p - magicCenter).getDistance() else Float.MAX_VALUE
                                val distSword = if (swordEnabled) (p - swordCenter).getDistance() else Float.MAX_VALUE
                                val distFire = (p - fireCenter).getDistance()
                                val distJump = (p - jumpCenter).getDistance()

                                val minDist = minOf(distDash, distMagic, distSword, distFire, distJump)
                                when (minDist) {
                                    distDash -> if (distDash <= w * 0.21f) d = true
                                    distMagic -> if (distMagic <= w * 0.21f) mg = true
                                    distSword -> if (distSword <= w * 0.21f) sw = true
                                    distFire -> if (distFire <= w * 0.30f) f = true
                                    distJump -> if (distJump <= w * 0.30f) j = true
                                }
                                // Allow thumb roll / simultaneous B+A press
                                if (distFire < w * 0.28f && distJump < w * 0.28f) {
                                    f = true; j = true
                                }
                            }
                        }

                        if (f != firePressed || j != jumpPressed || d != dashPressed || mg != magicPressed || sw != swordPressed) {
                            if (((j && !jumpPressed) || (d && !dashPressed) || (mg && !magicPressed) || (sw && !swordPressed)) && hapticEnabled) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                            firePressed = f
                            jumpPressed = j
                            dashPressed = d
                            magicPressed = mg
                            swordPressed = sw
                            callback(f, j, d, mg, sw)
                        }
                    }
                }
            }
    ) {
        // Classic tilted recessed bezel behind diagonal B/A buttons
        val alpha = if (translucent) 0.86f else 1f
        Canvas(modifier = Modifier.matchParentSize()) {
            val bPt = Offset(size.width * 0.25f, size.height * 0.75f)
            val aPt = Offset(size.width * 0.75f, size.height * 0.48f)
            // Outer cream/grey vintage bezel connecting B and A diagonally
            drawLine(
                color = Color(0xFF4A4A4F).copy(alpha = alpha),
                start = bPt,
                end = aPt,
                strokeWidth = 86.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color(0xFFE3DFD5).copy(alpha = alpha),
                start = bPt,
                end = aPt,
                strokeWidth = 80.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color(0xFF23252A).copy(alpha = alpha),
                start = bPt,
                end = aPt,
                strokeWidth = 68.dp.toPx(),
                cap = StrokeCap.Round
            )
        }

        // Compact retro utility pills along the top edge
        ClassicRetroTopButton(
            label = stringResource(R.string.btn_dash),
            accent = Color(0xFF94A3B8),
            isPressed = dashPressed,
            readyRatio = dashReadyRatio,
            translucent = translucent,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 6.dp, top = 2.dp)
                .testTag("btn_dash")
                .semantics { contentDescription = dashCd }
        )

        if (magicType != MagicType.NONE) {
            ClassicRetroTopButton(
                label = magicType.persianName,
                accent = Color(magicType.colorArgb),
                isPressed = magicPressed,
                readyRatio = magicReadyRatio,
                translucent = translucent,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 2.dp)
                    .testTag("btn_magic")
                    .semantics { contentDescription = magicCd }
            )
        }

        if (hasSword) {
            ClassicRetroTopButton(
                label = stringResource(R.string.btn_sword),
                accent = Color(0xFFD1D5DB),
                isPressed = swordPressed,
                readyRatio = swordReadyRatio,
                translucent = translucent,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(end = 6.dp, top = 2.dp)
                    .testTag("btn_sword")
                    .semantics { contentDescription = swordCd }
            )
        }

        // Classic B Button (LOWER-LEFT — Fire / Run)
        val outOfAmmo = hasAk47 && !infiniteAmmo && akAmmo <= 0
        val fireLabel = if (hasAk47) {
            val lvTag = if (akLevel >= MAX_WEAPON_LEVEL) "5" else "$akLevel"
            "${weaponType.shortTag} $lvTag"
        } else {
            stringResource(R.string.btn_run)
        }
        val ammoBadge = when {
            !hasAk47 -> null
            infiniteAmmo -> "∞"
            else -> "$akAmmo"
        }
        ClassicNesFaceButton(
            letter = "B",
            label = fireLabel,
            badgeText = ammoBadge,
            buttonColor = if (outOfAmmo) Color(0xFF475569) else Color(0xFFCC2222),
            pressedColor = Color(0xFF881313),
            isPressed = firePressed,
            size = 62.dp,
            translucent = translucent,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 15.dp, bottom = 6.dp)
                .testTag("btn_b_run_fire")
                .semantics { contentDescription = fireCd }
        )

        // Classic A Button (HIGHER-RIGHT — Jump)
        ClassicNesFaceButton(
            letter = "A",
            label = stringResource(R.string.btn_jump),
            badgeText = null,
            buttonColor = Color(0xFFCC2222),
            pressedColor = Color(0xFF881313),
            isPressed = jumpPressed,
            size = 64.dp,
            translucent = translucent,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 14.dp, bottom = 56.dp)
                .testTag("btn_a_jump")
                .semantics { contentDescription = jumpCd }
        )
    }
}

@Composable
private fun ClassicRetroTopButton(
    label: String,
    accent: Color,
    isPressed: Boolean,
    readyRatio: Float,
    translucent: Boolean,
    modifier: Modifier = Modifier
) {
    val offsetY by animateDpAsState(targetValue = if (isPressed) 2.dp else 0.dp, label = "retroTopOffset")
    val alpha = if (translucent) 0.88f else 1f
    val ready = readyRatio >= 0.99f
    Box(
        modifier = modifier
            .offset(y = offsetY)
            .size(width = 58.dp, height = 30.dp)
            .shadow(if (isPressed) 1.dp else 4.dp, RoundedCornerShape(14.dp))
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (isPressed) Color(0xFF1F2126).copy(alpha = alpha)
                else Color(0xFF3E424A).copy(alpha = alpha)
            )
            .border(
                width = 1.5.dp,
                color = if (ready) Color(0xFF9CA3AF) else Color(0xFF4B5563),
                shape = RoundedCornerShape(14.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(if (ready) accent else Color(0xFF525866))
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (ready) Color(0xFFF3F4F6) else Color(0xFF9CA3AF),
                fontSize = 8.sp,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun ClassicNesFaceButton(
    letter: String,
    label: String,
    badgeText: String?,
    buttonColor: Color,
    pressedColor: Color,
    isPressed: Boolean,
    size: Dp,
    translucent: Boolean,
    modifier: Modifier = Modifier
) {
    val offsetY by animateDpAsState(targetValue = if (isPressed) 3.dp else 0.dp, label = "nesBtnOffset")
    val alpha = if (translucent) 0.90f else 1f
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        // Concave classic red circular button (NES / Famicom / Micro-Genius style)
        Box(
            modifier = Modifier
                .size(size)
                .offset(y = offsetY)
                .shadow(if (isPressed) 1.dp else 6.dp, CircleShape)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        if (isPressed) listOf(Color(0xFF6B0F0F).copy(alpha = alpha), pressedColor.copy(alpha = alpha))
                        else listOf(buttonColor.copy(alpha = alpha), pressedColor.copy(alpha = alpha))
                    )
                )
                .border(2.5.dp, Color(0xFF1A1C21), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            // Subtle inner concave dish ring
            Box(
                modifier = Modifier
                    .size(size - 12.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.verticalGradient(
                            if (isPressed) listOf(Color(0xFF450A0A).copy(alpha = 0.5f), Color.Transparent)
                            else listOf(Color.Black.copy(alpha = 0.14f), Color.White.copy(alpha = 0.12f))
                        )
                    )
                    .border(1.dp, Color.White.copy(alpha = 0.16f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = letter,
                        fontFamily = PixelFontFamily,
                        color = Color(0xFFF8F4EC),
                        fontSize = 18.sp
                    )
                    if (badgeText != null) {
                        Text(
                            text = badgeText,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = NesGold,
                            fontSize = 7.5.sp
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(1.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = Color(0xFFF3EFE6),
            fontSize = 9.sp,
            maxLines = 1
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
            .shadow(8.dp, RoundedCornerShape(26.dp))
            .clip(RoundedCornerShape(26.dp))
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF1E293B), Color(0xFF0D1322))
                )
            )
            .border(1.2.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(26.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onToggleMute,
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(if (!isMuted) NesGold.copy(alpha = 0.12f) else Color(0x440F172A))
                .border(1.dp, if (!isMuted) NesGold.copy(alpha = 0.4f) else Color.White.copy(alpha = 0.08f), CircleShape)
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
                    Brush.verticalGradient(listOf(Color(0xFF475569), Color(0xFF1E293B)))
                )
                .border(1.2.dp, Color.White.copy(alpha = 0.25f), CircleShape)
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
                .background(LobbyBgDeep.copy(alpha = 0.65f))
                .border(1.dp, Color.White.copy(alpha = 0.10f), CircleShape)
                .testTag("btn_restart")
        ) {
            Icon(
                imageVector = Icons.Filled.Refresh,
                contentDescription = stringResource(R.string.cd_btn_restart),
                tint = NesTextWhite.copy(alpha = 0.85f)
            )
        }

        IconButton(
            onClick = onOpenSettings,
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(NesCyanDash.copy(alpha = 0.12f))
                .border(1.dp, NesCyanDash.copy(alpha = 0.4f), CircleShape)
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
