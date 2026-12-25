package com.example.game.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.model.FpsTarget
import com.example.ui.theme.LobbyBgDeep
import com.example.ui.theme.LobbyBorderCrisp
import com.example.ui.theme.NesCyanDash
import com.example.ui.theme.NesGold
import com.example.ui.theme.NesPipeGreen
import com.example.ui.theme.NesTextMuted
import com.example.ui.theme.NesTextWhite
import com.example.ui.theme.PixelFontFamily

@Composable
fun FpsSelectorSection(
    selectedFps: FpsTarget,
    deviceMaxRefreshHz: Int,
    actualFps: Int,
    onSelectFps: (FpsTarget) -> Unit
) {
    val safeMaxHz = deviceMaxRefreshHz.coerceAtLeast(30)
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(Icons.Filled.Speed, contentDescription = null, tint = NesCyanDash, modifier = Modifier.size(15.dp))
                Text(
                    text = stringResource(R.string.options_fps_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = NesCyanDash,
                    fontSize = 12.sp
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(LobbyBgDeep)
                    .border(0.8.dp, NesPipeGreen.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "زنده: $actualFps • سقف: ${safeMaxHz}Hz",
                    style = MaterialTheme.typography.labelSmall,
                    color = NesPipeGreen,
                    fontSize = 8.5.sp,
                    maxLines = 1
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            FpsTarget.entries.forEach { target ->
                val isSelected = selectedFps == target
                val exceedsHardware = target != FpsTarget.DEVICE_MAX && target.targetFps > safeMaxHz + 2
                val chipAccent = when (target) {
                    FpsTarget.CLASSIC_30 -> NesTextMuted
                    FpsTarget.STANDARD_60 -> NesGold
                    FpsTarget.HIGH_90 -> NesPipeGreen
                    FpsTarget.ULTRA_120 -> NesCyanDash
                    FpsTarget.DEVICE_MAX -> Color(0xFFC084FC)
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            when {
                                isSelected -> chipAccent.copy(alpha = 0.22f)
                                exceedsHardware -> LobbyBgDeep.copy(alpha = 0.55f)
                                else -> LobbyBgDeep
                            }
                        )
                        .border(
                            if (isSelected) 1.6.dp else 1.dp,
                            if (isSelected) chipAccent else LobbyBorderCrisp.copy(alpha = if (exceedsHardware) 0.45f else 1f),
                            RoundedCornerShape(10.dp)
                        )
                        .clickable { onSelectFps(target) }
                        .testTag("opt_fps_${target.name.lowercase()}"),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = target.shortLabel,
                            fontFamily = PixelFontFamily,
                            color = when {
                                isSelected -> chipAccent
                                exceedsHardware -> NesTextMuted
                                else -> NesTextWhite
                            },
                            fontSize = if (target == FpsTarget.DEVICE_MAX) 8.sp else 9.5.sp,
                            maxLines = 1
                        )
                        Text(
                            text = when {
                                target == FpsTarget.DEVICE_MAX -> "${safeMaxHz}Hz"
                                exceedsHardware -> "سقف${safeMaxHz}"
                                else -> "FPS"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isSelected) NesTextWhite else NesTextMuted,
                            fontSize = 7.sp,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
