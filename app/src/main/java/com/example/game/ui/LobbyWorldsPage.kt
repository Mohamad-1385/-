package com.example.game.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.levels.LevelDefinitions
import com.example.game.levels.WorldCatalog
import com.example.game.model.DifficultyLevel
import com.example.game.model.GameMode
import com.example.game.model.HudSnapshot
import com.example.game.model.SpecialChallenge
import com.example.game.model.TOTAL_STORY_STAGES
import com.example.ui.theme.LobbyBgDeep
import com.example.ui.theme.LobbyBorderCrisp
import com.example.ui.theme.LobbyGreenBevel
import com.example.ui.theme.LobbySurface
import com.example.ui.theme.LobbySurfaceCard
import com.example.ui.theme.LobbySurfaceHigh
import com.example.ui.theme.NesCyanDash
import com.example.ui.theme.NesGold
import com.example.ui.theme.NesPipeGreen
import com.example.ui.theme.NesTextMuted
import com.example.ui.theme.NesTextWhite

@Composable
fun LobbyWorldsPage(
    hud: HudSnapshot,
    onSelectStage: (Int) -> Unit,
    onSelectGameMode: (GameMode) -> Unit,
    onSelectDifficulty: (DifficultyLevel) -> Unit,
    onSelectChallenge: (SpecialChallenge) -> Unit,
    onToggleClassicNoHpMode: (Boolean) -> Unit,
    onToggleUnexpectedEventsMode: (Boolean) -> Unit,
    onStartMode: (GameMode, Int) -> Unit
) {
    var tabIndex by remember { mutableIntStateOf(0) }
    var worldFilterIdx by remember { mutableIntStateOf(0) }
    val selectedMode = hud.gameMode
    val unlockedUpTo = hud.progression.highestStageUnlocked.coerceIn(1, TOTAL_STORY_STAGES)
    val safeStartStage = hud.selectedStartStage.coerceIn(1, unlockedUpTo)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        SegmentedPillBar(
            labels = listOf("۱۰۰ دنیا (۴۰۰ مرحله)", "۶ حالت بازی", "سختی و چالش"),
            selectedIndex = tabIndex,
            onSelect = { tabIndex = it },
            accent = NesCyanDash,
            tagPrefix = "worlds_tab"
        )

        if (tabIndex == 0) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "پیشرفت: ${WorldCatalog.toPersianDigits(unlockedUpTo)} / ۴۰۰ مرحله باز شده",
                    style = MaterialTheme.typography.labelLarge,
                    color = NesPipeGreen,
                    fontSize = 10.5.sp
                )
                Text(
                    text = "مرحله فعلی: ${LevelDefinitions.stageLabel(safeStartStage)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = NesGold,
                    fontSize = 10.sp
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf("بازشده", "۱-۲۰", "۲۱-۴۰", "۴۱-۶۰", "۶۱-۸۰", "۸۱-۱۰۰").forEachIndexed { idx, label ->
                    val active = worldFilterIdx == idx
                    Box(
                        modifier = Modifier
                            .height(48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (active) NesCyanDash.copy(alpha = 0.22f) else LobbySurfaceCard)
                            .border(
                                width = if (active) 1.5.dp else 1.dp,
                                color = if (active) NesCyanDash else LobbyBorderCrisp,
                                shape = RoundedCornerShape(10.dp)
                            )
                            .clickable { worldFilterIdx = idx }
                            .padding(horizontal = 14.dp)
                            .testTag("world_filter_$idx"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (active) NesCyanDash else NesTextMuted,
                            fontSize = 10.sp,
                            maxLines = 1
                        )
                    }
                }
            }

            WorldsStagesLazyList(
                selectedStartStage = safeStartStage,
                highestStageUnlocked = unlockedUpTo,
                filterIndex = worldFilterIdx,
                onSelectStage = onSelectStage,
                modifier = Modifier.weight(1f)
            )
        } else {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                when (tabIndex) {
                    1 -> GameModesTab(
                        hud = hud,
                        selectedMode = selectedMode,
                        onSelectMode = onSelectGameMode
                    )
                    else -> DifficultyAndChallengeTab(
                        hud = hud,
                        onSelectDifficulty = onSelectDifficulty,
                        onSelectChallenge = onSelectChallenge
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
            }
        }

        // Pre-game rules: Health Rule + Unexpected Events Chaos Mode
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(
                false to "با HP",
                true to "بدون HP (قدیمی)"
            ).forEach { (isClassic, label) ->
                val active = hud.settings.classicNoHpMode == isClassic
                val accent = if (isClassic) NesGold else NesPipeGreen
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (active) accent.copy(alpha = 0.2f) else LobbySurfaceCard)
                        .border(if (active) 1.5.dp else 1.dp, if (active) accent else LobbyBorderCrisp, RoundedCornerShape(12.dp))
                        .clickable { onToggleClassicNoHpMode(isClassic) }
                        .padding(horizontal = 6.dp)
                        .testTag(if (isClassic) "worlds_health_mode_classic" else "worlds_health_mode_hp"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (active) accent else NesTextMuted,
                        fontSize = 9.5.sp,
                        maxLines = 1
                    )
                }
            }
            val chaosOn = hud.settings.unexpectedEventsEnabled
            Box(
                modifier = Modifier
                    .weight(1.1f)
                    .height(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (chaosOn) Color(0x33EF4444) else LobbySurfaceCard)
                    .border(if (chaosOn) 1.5.dp else 1.dp, if (chaosOn) NesGold else LobbyBorderCrisp, RoundedCornerShape(12.dp))
                    .clickable { onToggleUnexpectedEventsMode(!chaosOn) }
                    .padding(horizontal = 6.dp)
                    .testTag("worlds_chaos_events_toggle"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (chaosOn) "اتفاقات ⚡ فعال" else "اتفاقات غیرمنتظره",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (chaosOn) NesGold else NesTextMuted,
                    fontSize = 9.5.sp,
                    maxLines = 1
                )
            }
        }

        val launchStage = if (selectedMode == GameMode.STORY) safeStartStage else hud.selectedStartStage.coerceIn(1, TOTAL_STORY_STAGES)
        val stageTag = LevelDefinitions.stageLabel(launchStage)
        val healthLabel = if (hud.settings.classicNoHpMode) "اصول قدیمی" else "با HP"
        val chaosSuffix = if (hud.settings.unexpectedEventsEnabled || selectedMode == GameMode.CHALLENGE) " • اتفاقات ⚡" else ""
        TactileArcadeButton(
            text = "شروع ${selectedMode.persianName} ($stageTag)",
            subtitle = "سختی: ${hud.difficulty.persianName} • $healthLabel$chaosSuffix",
            icon = if (tabIndex == 1) Icons.Filled.AutoAwesome else Icons.Filled.PlayArrow,
            topColor = NesPipeGreen,
            bevelColor = LobbyGreenBevel,
            height = 56.dp,
            onClick = { onStartMode(selectedMode, launchStage) },
            modifier = Modifier.fillMaxWidth().testTag("modes_launch_button")
        )
    }
}

@Composable
private fun WorldsStagesLazyList(
    selectedStartStage: Int,
    highestStageUnlocked: Int,
    filterIndex: Int,
    onSelectStage: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val visibleWorlds = remember(highestStageUnlocked, filterIndex) {
        WorldCatalog.allWorlds.filter { group ->
            when (filterIndex) {
                0 -> group.stageIndices.any { it <= highestStageUnlocked }
                1 -> group.worldNumber in 1..20
                2 -> group.worldNumber in 21..40
                3 -> group.worldNumber in 41..60
                4 -> group.worldNumber in 61..80
                else -> group.worldNumber in 81..100
            }
        }
    }
    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 6.dp)
    ) {
        items(visibleWorlds, key = { it.worldNumber }) { group ->
            val accent = Color(group.accentHex)
            val worldUnlocked = group.stageIndices.any { it <= highestStageUnlocked }
            SolidConsoleCard(
                borderColor = if (worldUnlocked) accent.copy(alpha = 0.55f) else LobbyBorderCrisp,
                backgroundColor = if (worldUnlocked) LobbySurfaceCard else LobbyBgDeep.copy(alpha = 0.85f),
                paddingVertical = 10.dp
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (!worldUnlocked) {
                            Icon(
                                Icons.Filled.Lock,
                                contentDescription = "قفل",
                                tint = NesTextMuted,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                        Text(
                            text = group.title,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (worldUnlocked) accent else NesTextMuted,
                            fontSize = 11.sp
                        )
                    }
                    Text(
                        text = if (worldUnlocked) "۴ مرحله" else "قفل",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (worldUnlocked) NesTextMuted else NesTextMuted.copy(alpha = 0.7f),
                        fontSize = 9.sp
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    group.stageIndices.forEach { flatIdx ->
                        val label = LevelDefinitions.stageLabel(flatIdx)
                        val unlocked = flatIdx <= highestStageUnlocked
                        val cleared = flatIdx < highestStageUnlocked
                        val selected = selectedStartStage == flatIdx && unlocked
                        val tag = if (flatIdx <= 4) "world_chip_$flatIdx" else "world_stage_chip_$flatIdx"
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    when {
                                        selected -> accent
                                        cleared -> accent.copy(alpha = 0.16f)
                                        unlocked -> LobbyBgDeep
                                        else -> LobbyBgDeep.copy(alpha = 0.55f)
                                    }
                                )
                                .border(
                                    width = if (selected) 2.dp else 1.dp,
                                    color = when {
                                        selected -> NesTextWhite
                                        cleared -> accent.copy(alpha = 0.55f)
                                        unlocked -> LobbyBorderCrisp
                                        else -> LobbyBorderCrisp.copy(alpha = 0.45f)
                                    },
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable(enabled = unlocked) { onSelectStage(flatIdx) }
                                .testTag(tag),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                when {
                                    !unlocked -> Icon(
                                        Icons.Filled.Lock,
                                        contentDescription = "قفل",
                                        tint = NesTextMuted.copy(alpha = 0.7f),
                                        modifier = Modifier.size(12.dp)
                                    )
                                    cleared && !selected -> Icon(
                                        Icons.Filled.CheckCircle,
                                        contentDescription = "تکمیل شده",
                                        tint = accent,
                                        modifier = Modifier.size(11.dp)
                                    )
                                }
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = when {
                                        selected -> LobbyBgDeep
                                        unlocked -> NesTextWhite
                                        else -> NesTextMuted.copy(alpha = 0.65f)
                                    },
                                    fontSize = if (group.worldNumber >= 10) 10.sp else 11.5.sp,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GameModesTab(
    hud: HudSnapshot,
    selectedMode: GameMode,
    onSelectMode: (GameMode) -> Unit
) {
    SolidConsoleCard(backgroundColor = LobbySurface) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("بهترین موج بقا: ${hud.progression.bestSurvivalWave}", style = MaterialTheme.typography.labelSmall, color = NesCyanDash, fontSize = 10.sp)
            Text("باس‌راش: ${hud.progression.bestBossRushStage}/۱۴", style = MaterialTheme.typography.labelSmall, color = NesGold, fontSize = 10.sp)
            Text(
                text = "دور دوم: ${if (hud.progression.newGamePlusUnlocked) "باز" else "قفل"}",
                style = MaterialTheme.typography.labelSmall,
                color = if (hud.progression.newGamePlusUnlocked) NesPipeGreen else NesTextMuted,
                fontSize = 10.sp
            )
        }
    }

    GameMode.entries.forEach { mode ->
        val active = selectedMode == mode
        val unlocked = mode != GameMode.NEW_GAME_PLUS || hud.progression.newGamePlusUnlocked || hud.progression.highestWorldCleared >= 7
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(if (active) LobbySurfaceHigh else LobbySurfaceCard)
                .border(if (active) 2.dp else 1.dp, if (active) NesCyanDash else LobbyBorderCrisp, RoundedCornerShape(14.dp))
                .clickable { onSelectMode(mode) }
                .padding(12.dp)
                .testTag("mode_card_${mode.name.lowercase()}"),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = mode.persianName + if (!unlocked) " (چالش کامل)" else "",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (active) NesCyanDash else NesTextWhite,
                    fontSize = 12.sp
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(mode.persianDesc, style = MaterialTheme.typography.labelSmall, color = NesTextMuted, fontSize = 9.5.sp)
            }
            if (active) {
                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = NesCyanDash, modifier = Modifier.size(20.dp))
            }
        }
    }
}

@Composable
private fun DifficultyAndChallengeTab(
    hud: HudSnapshot,
    onSelectDifficulty: (DifficultyLevel) -> Unit,
    onSelectChallenge: (SpecialChallenge) -> Unit
) {
    Text("۶ سطح سختی بازی:", style = MaterialTheme.typography.labelLarge, color = NesGold, fontSize = 12.sp)
    DifficultyLevel.entries.forEach { diff ->
        val unlocked = hud.progression.isDifficultyUnlocked(diff)
        val active = hud.difficulty == diff
        val accent = difficultyAccent(diff)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(if (active) LobbySurfaceHigh else LobbySurfaceCard)
                .border(if (active) 2.dp else 1.dp, if (active) accent else LobbyBorderCrisp, RoundedCornerShape(12.dp))
                .clickable(enabled = unlocked) { onSelectDifficulty(diff) }
                .padding(horizontal = 12.dp, vertical = 10.dp)
                .testTag("difficulty_${diff.name.lowercase()}"),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (!unlocked) {
                        Icon(Icons.Filled.Lock, contentDescription = "قفل", tint = NesTextMuted, modifier = Modifier.size(14.dp))
                    }
                    Text(
                        text = diff.persianName,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (!unlocked) NesTextMuted else accent,
                        fontSize = 11.5.sp
                    )
                }
                Text(
                    text = if (!unlocked) "برای باز شدن، بازی را روی درجه بسیار سخت تمام کن" else diff.persianDesc,
                    style = MaterialTheme.typography.labelSmall,
                    color = NesTextMuted,
                    fontSize = 9.sp
                )
            }
            if (active) {
                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
            }
        }
    }

    Spacer(modifier = Modifier.height(4.dp))
    Text("چالش اختیاری (جایزه توکن و لقب):", style = MaterialTheme.typography.labelLarge, color = NesCyanDash, fontSize = 12.sp)
    SpecialChallenge.entries.forEach { ch ->
        val active = hud.activeChallenge == ch
        val done = ch.name in hud.progression.completedChallenges
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(if (active) LobbySurfaceHigh else LobbySurfaceCard)
                .border(if (active) 2.dp else 1.dp, if (active) NesGold else LobbyBorderCrisp, RoundedCornerShape(12.dp))
                .clickable { onSelectChallenge(ch) }
                .padding(horizontal = 12.dp, vertical = 10.dp)
                .testTag("challenge_chip_${ch.name.lowercase()}"),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = ch.persianName + if (done) " ✓" else "",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (active) NesGold else NesTextWhite,
                    fontSize = 11.sp
                )
                Text(ch.persianDesc, style = MaterialTheme.typography.labelSmall, color = NesTextMuted, fontSize = 9.sp)
            }
            if (active) {
                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = NesGold, modifier = Modifier.size(20.dp))
            }
        }
    }
}
