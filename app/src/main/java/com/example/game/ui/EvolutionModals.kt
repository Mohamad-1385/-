package com.example.game.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Landscape
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.model.ElementComboType
import com.example.game.model.ElementType
import com.example.game.model.GameMode
import com.example.game.model.HudSnapshot
import com.example.game.model.MAX_PLAYER_LEVEL
import com.example.game.model.MAX_WEAPON_LEVEL
import com.example.game.model.PlayerProgressionProfile
import com.example.game.model.ProgressionSystem
import com.example.game.model.SkillBranch
import com.example.game.model.SkillNode
import com.example.game.model.SpecialChallenge
import com.example.game.model.TOTAL_STORY_STAGES
import com.example.game.model.WeaponCatalog
import com.example.game.model.WeaponRarity
import com.example.game.model.WeaponType
import com.example.game.sprites.ClassicHdWeaponSprites
import com.example.game.sprites.PixelArtAssets
import com.example.ui.theme.LobbyBgDeep
import com.example.ui.theme.LobbyBorderCrisp
import com.example.ui.theme.LobbyDockSurface
import com.example.ui.theme.LobbySurfaceCard
import com.example.ui.theme.NesBlack
import com.example.ui.theme.NesConsoleBezel
import com.example.ui.theme.NesConsoleDark
import com.example.ui.theme.NesConsolePanel
import com.example.ui.theme.NesCyanDash
import com.example.ui.theme.NesGold
import com.example.ui.theme.NesMarioRed
import com.example.ui.theme.NesPipeGreen
import com.example.ui.theme.NesTextMuted
import com.example.ui.theme.NesTextWhite

@Composable
fun ElementSelectOverlay(
    primary: ElementType?,
    secondary: ElementType?,
    activeCombo: ElementComboType?,
    onSelectElement: (ElementType) -> Unit,
    onClose: (() -> Unit)? = null
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xE0020617))
                .let { if (onClose != null) it.clickable(onClick = onClose) else it },
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .padding(12.dp)
                    .widthIn(max = 460.dp)
                    .heightIn(max = 530.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(Brush.verticalGradient(listOf(LobbySurfaceCard, LobbyDockSurface)))
                    .border(1.8.dp, NesCyanDash.copy(alpha = 0.85f), RoundedCornerShape(22.dp))
                    .clickable(enabled = false) {}
                    .padding(14.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "قدرت ۴ عنصر و ۶ ترکیب جادویی",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = NesGold,
                    fontSize = 14.5.sp
                )
                Text(
                    text = "عنصر اول و دوم را انتخاب کن تا ترکیب جادویی اختصاصی بسازی!",
                    style = MaterialTheme.typography.labelSmall,
                    color = NesTextMuted,
                    fontSize = 10.sp,
                    textAlign = TextAlign.Center
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(LobbyBgDeep)
                        .border(1.dp, LobbyBorderCrisp, RoundedCornerShape(12.dp))
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "اول: ${primary?.persianName ?: "ندارد"} • دوم: ${secondary?.persianName ?: "ندارد"}",
                        style = MaterialTheme.typography.labelSmall,
                        color = NesTextWhite,
                        fontSize = 10.sp
                    )
                    if (activeCombo != null) {
                        Text(
                            text = "ترکیب: ${activeCombo.persianName}",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(activeCombo.colorArgb),
                            fontSize = 10.sp
                        )
                    }
                }

                ElementType.entries.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        pair.forEach { elem ->
                            val accent = Color(elem.colorArgb)
                            val selected = primary == elem || secondary == elem
                            val icon = when (elem) {
                                ElementType.FIRE -> Icons.Filled.LocalFireDepartment
                                ElementType.WATER -> Icons.Filled.WaterDrop
                                ElementType.EARTH -> Icons.Filled.Landscape
                                ElementType.WIND -> Icons.Filled.Air
                            }
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (selected) accent.copy(alpha = 0.22f) else NesConsoleDark)
                                    .border(if (selected) 2.dp else 1.5.dp, accent, RoundedCornerShape(12.dp))
                                    .clickable { onSelectElement(elem) }
                                    .padding(10.dp)
                                    .testTag("element_card_${elem.name.lowercase()}")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(accent.copy(alpha = 0.22f))
                                        .border(1.dp, accent, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(icon, contentDescription = elem.persianName, tint = accent, modifier = Modifier.size(20.dp))
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = elem.persianName,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = accent,
                                    fontSize = 12.sp
                                )
                                Text(
                                    text = elem.persianDesc,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NesTextMuted,
                                    fontSize = 8.5.sp,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = "آلتیمیت: ${elem.ultimateName}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NesGold,
                                    fontSize = 8.sp,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }

                // Dual combos preview table
                Text(
                    text = "۶ ترکیب دوعنصری فعال‌شونده:",
                    style = MaterialTheme.typography.labelSmall,
                    color = NesCyanDash,
                    fontSize = 10.sp
                )
                ElementComboType.entries.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        pair.forEach { combo ->
                            val isActive = activeCombo == combo
                            val cAccent = Color(combo.colorArgb)
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isActive) cAccent.copy(alpha = 0.20f) else NesConsoleDark)
                                    .border(1.dp, if (isActive) cAccent else Color(0x33FFFFFF), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 7.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = "${combo.e1.persianName} + ${combo.e2.persianName} = ${combo.persianName}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = cAccent,
                                    fontSize = 8.5.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = combo.persianDesc,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NesTextMuted,
                                    fontSize = 7.5.sp,
                                    maxLines = 2
                                )
                            }
                        }
                    }
                }

                if (onClose != null) {
                    Button(
                        onClick = onClose,
                        colors = ButtonDefaults.buttonColors(containerColor = NesCyanDash, contentColor = NesBlack),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("element_close_button")
                    ) {
                        Text("بستن و بازگشت", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

@Composable
fun SkillTreeDialog(
    progression: PlayerProgressionProfile,
    onUpgradeSkill: (SkillNode) -> Unit,
    onResetProgression: () -> Unit,
    onClose: () -> Unit
) {
    var selectedBranch by remember { mutableStateOf(SkillBranch.ATTACK) }
    val needXp = progression.xpForNextLevel().coerceAtLeast(1)
    val xpRatio = (progression.xp.toFloat() / needXp.toFloat()).coerceIn(0f, 1f)

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xD9000000))
                .clickable(onClick = onClose),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .padding(12.dp)
                    .widthIn(max = 460.dp)
                    .heightIn(max = 540.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(NesConsolePanel)
                    .border(2.dp, NesGold, RoundedCornerShape(16.dp))
                    .clickable(enabled = false) {}
                    .padding(14.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "درخت مهارت و پیشرفت قهرمان",
                        style = MaterialTheme.typography.titleMedium,
                        color = NesGold,
                        fontSize = 14.sp
                    )
                    Text(
                        text = "سطح ${progression.level} / $MAX_PLAYER_LEVEL",
                        style = MaterialTheme.typography.labelLarge,
                        color = NesCyanDash,
                        fontSize = 11.sp
                    )
                }

                // XP & Skill Points Bar
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(NesConsoleDark)
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "امتیاز مهارت: ${progression.skillPoints}",
                            style = MaterialTheme.typography.labelLarge,
                            color = NesPipeGreen,
                            fontSize = 11.sp,
                            modifier = Modifier.testTag("skill_points_label")
                        )
                        Text(
                            text = "XP: ${progression.xp} / $needXp  •  توکن: ${progression.upgradeTokens}",
                            style = MaterialTheme.typography.labelSmall,
                            color = NesTextMuted,
                            fontSize = 9.sp
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color(0xFF1E293B))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(xpRatio)
                                .height(7.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(NesCyanDash)
                        )
                    }
                }

                // Branch tabs
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SkillBranch.entries.forEach { branch ->
                        val active = selectedBranch == branch
                        val bColor = Color(branch.colorArgb)
                        Box(
                            modifier = Modifier
                                .height(42.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .background(if (active) bColor.copy(alpha = 0.24f) else NesConsoleDark)
                                .border(1.5.dp, if (active) bColor else NesConsoleBezel, RoundedCornerShape(9.dp))
                                .clickable { selectedBranch = branch }
                                .padding(horizontal = 10.dp)
                                .testTag("skill_branch_${branch.name.lowercase()}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = branch.persianName,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (active) bColor else NesTextWhite,
                                fontSize = 10.sp
                            )
                        }
                    }
                }

                // Skill Nodes in selected branch
                val branchNodes = SkillNode.entries.filter { it.branch == selectedBranch }
                val branchColor = Color(selectedBranch.colorArgb)
                branchNodes.forEach { node ->
                    val rank = progression.skillRanks[node] ?: 0
                    val maxed = rank >= node.maxRank
                    val canBuy = !maxed && progression.skillPoints >= node.costPerRank
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(NesConsoleDark)
                            .border(1.5.dp, if (rank > 0) branchColor else NesConsoleBezel, RoundedCornerShape(12.dp))
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                            Text(
                                text = "${node.persianName}  ($rank/${node.maxRank})",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (maxed) NesGold else NesTextWhite,
                                fontSize = 11.sp
                            )
                            Text(
                                text = node.persianDesc,
                                style = MaterialTheme.typography.labelSmall,
                                color = NesTextMuted,
                                fontSize = 9.sp
                            )
                        }
                        Button(
                            onClick = { onUpgradeSkill(node) },
                            enabled = canBuy,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (maxed) NesPipeGreen else branchColor,
                                contentColor = NesBlack
                            ),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("skill_${node.name.lowercase()}")
                        ) {
                            Text(
                                text = if (maxed) "کامل" else "ارتقا (${node.costPerRank})",
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 10.sp
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onResetProgression,
                        modifier = Modifier.height(48.dp).testTag("skill_reset_button")
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = null, tint = NesMarioRed, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("ریست", style = MaterialTheme.typography.labelSmall, color = NesMarioRed)
                    }
                    Button(
                        onClick = onClose,
                        colors = ButtonDefaults.buttonColors(containerColor = NesCyanDash, contentColor = NesBlack),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("skill_close_button")
                    ) {
                        Text("بستن", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

@Composable
fun ArsenalUpgradeDialog(
    progression: PlayerProgressionProfile,
    onUpgradeWeapon: (WeaponType) -> Unit,
    onClose: () -> Unit
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xD9000000))
                .clickable(onClick = onClose),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .padding(12.dp)
                    .widthIn(max = 470.dp)
                    .heightIn(max = 540.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(NesConsolePanel)
                    .border(2.dp, NesGold, RoundedCornerShape(16.dp))
                    .clickable(enabled = false) {}
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "زرادخانه ۱۸ سلاح و ارتقا تا اسطوره‌ای",
                        style = MaterialTheme.typography.titleMedium,
                        color = NesGold,
                        fontSize = 13.5.sp
                    )
                    Text(
                        text = "توکن ارتقا: ${progression.upgradeTokens}",
                        style = MaterialTheme.typography.labelLarge,
                        color = NesPipeGreen,
                        fontSize = 11.sp,
                        modifier = Modifier.testTag("arsenal_tokens_label")
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    WeaponType.entries.forEach { wt ->
                        val entry = progression.weaponEntry(wt)
                        val spec = WeaponCatalog.specFor(wt)
                        val rarColor = Color(entry.rarity.colorArgb)
                        val cost = ProgressionSystem.weaponUpgradeCost(entry)
                        val isMaxed = entry.level >= MAX_WEAPON_LEVEL && entry.rarity == WeaponRarity.MYTHIC
                        val canUpgrade = !isMaxed && progression.upgradeTokens >= cost
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(NesConsoleDark)
                                .border(1.2.dp, rarColor.copy(alpha = 0.7f), RoundedCornerShape(10.dp))
                                .padding(8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(width = 66.dp, height = 36.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFF142544))
                                    .border(0.9.dp, rarColor.copy(alpha = 0.55f), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 4.dp, vertical = 3.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    bitmap = ClassicHdWeaponSprites.forWeapon(wt, entry.level).right,
                                    contentDescription = wt.persianName,
                                    filterQuality = FilterQuality.High,
                                    modifier = Modifier.fillMaxSize().padding(2.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f).padding(horizontal = 8.dp)) {
                                Text(
                                    text = "${wt.persianName} • ${entry.rarity.persianName} Lv.${entry.level}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = rarColor,
                                    fontSize = 10.sp
                                )
                                Text(
                                    text = "دمیج: ${spec.damageFor(entry.level, entry.rarity, progression.attackBonusPct())} • خشاب: ${spec.magCapacityForLevel(entry.level)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NesTextMuted,
                                    fontSize = 8.5.sp
                                )
                            }
                            Button(
                                onClick = { onUpgradeWeapon(wt) },
                                enabled = canUpgrade,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isMaxed) NesGold else NesPipeGreen,
                                    contentColor = NesBlack
                                ),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("upgrade_weapon_${wt.name.lowercase()}")
                            ) {
                                Text(
                                    text = if (isMaxed) "نهایی" else if (entry.level >= MAX_WEAPON_LEVEL) "ارتقای نادر ($cost)" else "ارتقا ($cost)",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 9.sp
                                )
                            }
                        }
                    }
                }

                Button(
                    onClick = onClose,
                    colors = ButtonDefaults.buttonColors(containerColor = NesCyanDash, contentColor = NesBlack),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("arsenal_close_button")
                ) {
                    Text("بستن", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
fun ModesAndWorldsDialog(
    hud: HudSnapshot,
    onSelectStage: (Int) -> Unit,
    onSelectChallenge: (SpecialChallenge) -> Unit,
    onStartMode: (GameMode, Int) -> Unit,
    onClose: () -> Unit
) {
    var selectedMode by remember { mutableStateOf(hud.gameMode) }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xD9000000))
                .clickable(onClick = onClose),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .padding(12.dp)
                    .widthIn(max = 470.dp)
                    .heightIn(max = 540.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(NesConsolePanel)
                    .border(2.dp, NesGold, RoundedCornerShape(16.dp))
                    .clickable(enabled = false) {}
                    .padding(14.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "۶ حالت بازی و ۱۰ دنیا (۲۲ مرحله)",
                    style = MaterialTheme.typography.titleMedium,
                    color = NesGold,
                    fontSize = 14.sp
                )

                // Records banner
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(NesConsoleDark)
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "بهترین موج بقا: ${hud.progression.bestSurvivalWave}",
                        style = MaterialTheme.typography.labelSmall,
                        color = NesCyanDash,
                        fontSize = 9.sp
                    )
                    Text(
                        text = "بهترین باس‌راش: ${hud.progression.bestBossRushStage}",
                        style = MaterialTheme.typography.labelSmall,
                        color = NesGold,
                        fontSize = 9.sp
                    )
                    Text(
                        text = "دور دوم: ${if (hud.progression.newGamePlusUnlocked) "باز" else "قفل"}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (hud.progression.newGamePlusUnlocked) NesPipeGreen else NesTextMuted,
                        fontSize = 9.sp
                    )
                }

                // 6 Modes grid
                GameMode.entries.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        pair.forEach { mode ->
                            val active = selectedMode == mode
                            val unlocked = mode != GameMode.NEW_GAME_PLUS || hud.progression.newGamePlusUnlocked || hud.progression.highestWorldCleared >= 7
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (active) NesCyanDash.copy(alpha = 0.22f) else NesConsoleDark)
                                    .border(if (active) 2.dp else 1.dp, if (active) NesCyanDash else NesConsoleBezel, RoundedCornerShape(10.dp))
                                    .clickable { selectedMode = mode }
                                    .padding(8.dp)
                                    .testTag("mode_card_${mode.name.lowercase()}")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    if (active) {
                                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = NesCyanDash, modifier = Modifier.size(14.dp))
                                    }
                                    Text(
                                        text = mode.persianName + if (!unlocked) " (چالش کامل)" else "",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (active) NesCyanDash else NesTextWhite,
                                        fontSize = 10.sp
                                    )
                                }
                                Text(
                                    text = mode.persianDesc,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NesTextMuted,
                                    fontSize = 8.sp,
                                    maxLines = 2
                                )
                            }
                        }
                    }
                }

                // Special Challenge selector
                Text(
                    text = "چالش اختیاری (جایزه توکن و لقب اختصاصی):",
                    style = MaterialTheme.typography.labelSmall,
                    color = NesCyanDash,
                    fontSize = 10.sp
                )
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SpecialChallenge.entries.forEach { ch ->
                        val active = hud.activeChallenge == ch
                        val done = ch.name in hud.progression.completedChallenges
                        Column(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (active) Color(0x33FACC15) else NesConsoleDark)
                                .border(1.5.dp, if (active) NesGold else NesConsoleBezel, RoundedCornerShape(8.dp))
                                .clickable { onSelectChallenge(ch) }
                                .padding(horizontal = 9.dp, vertical = 6.dp)
                                .testTag("challenge_chip_${ch.name.lowercase()}")
                        ) {
                            Text(
                                text = ch.persianName + if (done) " ✓" else "",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (active) NesGold else NesTextWhite,
                                fontSize = 9.5.sp
                            )
                            Text(
                                text = ch.persianDesc,
                                style = MaterialTheme.typography.labelSmall,
                                color = NesTextMuted,
                                fontSize = 8.sp
                            )
                        }
                    }
                }

                // 22 Story stages grid (Worlds 1..10)
                Text(
                    text = "انتخاب مرحله شروع (۱-۱ تا ۱۰-۲):",
                    style = MaterialTheme.typography.labelSmall,
                    color = NesGold,
                    fontSize = 10.sp
                )
                val stageLabels = listOf(
                    1 to "۱-۱", 2 to "۱-۲", 3 to "۱-۳", 4 to "۱-۴",
                    5 to "۲-۱", 6 to "۲-۲", 7 to "۳-۱", 8 to "۳-۲",
                    9 to "۴-۱", 10 to "۴-۲", 11 to "۵-۱", 12 to "۵-۲",
                    13 to "۶-۱", 14 to "۶-۲", 15 to "۷-۱", 16 to "۷-۲",
                    17 to "۸-۱", 18 to "۸-۲", 19 to "۹-۱", 20 to "۹-۲",
                    21 to "۱۰-۱", 22 to "۱۰-۲"
                )
                stageLabels.chunked(4).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        rowItems.forEach { (flatIdx, label) ->
                            val selected = hud.selectedStartStage == flatIdx
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (selected) NesGold else NesConsoleDark)
                                    .border(1.5.dp, if (selected) NesTextWhite else NesConsoleBezel, RoundedCornerShape(8.dp))
                                    .clickable { onSelectStage(flatIdx) }
                                    .testTag("world_stage_chip_$flatIdx"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) NesBlack else NesTextWhite,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            onClose()
                            val safeStage = hud.selectedStartStage
                                .coerceIn(1, if (selectedMode == GameMode.STORY) hud.progression.highestStageUnlocked else TOTAL_STORY_STAGES)
                            onStartMode(selectedMode, safeStage)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NesPipeGreen, contentColor = NesTextWhite),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("modes_launch_button")
                    ) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("شروع ${selectedMode.persianName}", style = MaterialTheme.typography.labelLarge, fontSize = 11.sp)
                    }
                    OutlinedButton(
                        onClick = onClose,
                        modifier = Modifier.height(48.dp).testTag("modes_close_button")
                    ) {
                        Text("بستن", style = MaterialTheme.typography.labelLarge, color = NesTextMuted)
                    }
                }
            }
        }
    }
}
