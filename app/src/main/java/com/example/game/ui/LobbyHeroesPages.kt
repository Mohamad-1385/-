package com.example.game.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.model.ArmorStyle
import com.example.game.model.CapeStyle
import com.example.game.model.CompanionType
import com.example.game.model.CustomCharacterConfig
import com.example.game.model.CustomColorTheme
import com.example.game.model.EncyclopediaData
import com.example.game.model.FaceStyle
import com.example.game.model.GloveStyle
import com.example.game.model.HairColor
import com.example.game.model.HairStyle
import com.example.game.model.HatStyle
import com.example.game.model.HeroActivePower
import com.example.game.model.HudSnapshot
import com.example.game.model.MAX_WALLET_GOLD
import com.example.game.model.MaskStyle
import com.example.game.model.OutfitStyle
import com.example.game.model.PlayableCharacter
import com.example.game.model.PlayerProgressionProfile
import com.example.game.model.ProgressionSystem
import com.example.game.model.SavedAppearanceProfile
import com.example.game.model.ShoeStyle
import com.example.game.sprites.PixelArtAssets
import com.example.ui.theme.LobbyBgDeep
import com.example.ui.theme.LobbyBorderCrisp
import com.example.ui.theme.LobbyGreenBevel
import com.example.ui.theme.LobbySurface
import com.example.ui.theme.LobbySurfaceCard
import com.example.ui.theme.LobbySurfaceHigh
import com.example.ui.theme.NesCyanDash
import com.example.ui.theme.NesGold
import com.example.ui.theme.NesMarioRed
import com.example.ui.theme.NesPipeGreen
import com.example.ui.theme.NesTextMuted
import com.example.ui.theme.NesTextWhite

@Composable
fun LobbyHeroesPage(
    hud: HudSnapshot,
    isLandscape: Boolean,
    onSelectCharacter: (PlayableCharacter) -> Unit,
    onUnlockCharacterWithGold: (PlayableCharacter) -> Unit,
    onOpenCharacterStudio: () -> Unit,
    onUpgradeCharacter: (PlayableCharacter) -> Unit,
    onSetPowers: (PlayableCharacter, HeroActivePower, HeroActivePower) -> Unit,
    onSelectCompanion: (CompanionType) -> Unit,
    onUnlockCompanionWithGold: (CompanionType) -> Unit,
    onSelectTitle: (String) -> Unit
) {
    var tabIndex by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        SegmentedPillBar(
            labels = listOf("۲۴ قهرمان", "قدرت و ارتقا", "۱۲ همراه", "لقب و افتخار"),
            selectedIndex = tabIndex,
            onSelect = { tabIndex = it },
            accent = NesGold,
            tagPrefix = "herohub_tab"
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            when (tabIndex) {
                0 -> HeroesRosterSubTab(
                    hud = hud,
                    isLandscape = isLandscape,
                    onSelectCharacter = onSelectCharacter,
                    onUnlockCharacterWithGold = onUnlockCharacterWithGold,
                    onOpenCharacterStudio = onOpenCharacterStudio
                )
                1 -> HeroPowersSubTab(
                    character = hud.character,
                    customConfig = hud.customConfig,
                    progression = hud.progression,
                    onUpgradeCharacter = onUpgradeCharacter,
                    onSetPowers = onSetPowers
                )
                2 -> CompanionsSubTab(
                    progression = hud.progression,
                    onSelectCompanion = onSelectCompanion,
                    onUnlockCompanionWithGold = onUnlockCompanionWithGold
                )
                else -> TitlesAndAchievementsSubTab(
                    progression = hud.progression,
                    onSelectTitle = onSelectTitle
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun HeroesRosterSubTab(
    hud: HudSnapshot,
    isLandscape: Boolean,
    onSelectCharacter: (PlayableCharacter) -> Unit,
    onUnlockCharacterWithGold: (PlayableCharacter) -> Unit,
    onOpenCharacterStudio: () -> Unit
) {
    val selChar = hud.character
    val selAccent = Color(selChar.accentArgb)
    val selSprites = PixelArtAssets.forCharacter(selChar, hud.customConfig)
    val upgradeLv = hud.progression.upgradeLevelFor(selChar)

    SolidConsoleCard(
        modifier = Modifier.fillMaxWidth(),
        borderColor = selAccent.copy(alpha = 0.8f),
        backgroundColor = LobbySurfaceCard
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(62.dp)
                        .clip(CircleShape)
                        .background(LobbyBgDeep)
                        .border(2.dp, selAccent, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        bitmap = selSprites.bigIdle.right,
                        contentDescription = selChar.persianName,
                        filterQuality = FilterQuality.None,
                        modifier = Modifier.size(width = 30.dp, height = 46.dp)
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "${selChar.persianName} • ارتقا $upgradeLv/۵",
                        style = MaterialTheme.typography.titleMedium,
                        color = selAccent,
                        fontSize = 14.sp
                    )
                    Text(
                        text = selChar.persianTrait,
                        style = MaterialTheme.typography.labelSmall,
                        color = NesTextWhite,
                        fontSize = 10.sp
                    )
                    Text(
                        text = "آزادشده: ${hud.progression.unlockedCharacters.size}/${PlayableCharacter.entries.size} • طلا: ${hud.progression.goldCoins}/$MAX_WALLET_GOLD",
                        style = MaterialTheme.typography.labelSmall,
                        color = NesGold,
                        fontSize = 9.sp
                    )
                }
            }
            Button(
                onClick = onOpenCharacterStudio,
                colors = ButtonDefaults.buttonColors(containerColor = NesGold, contentColor = LobbyBgDeep),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("heroes_open_studio_btn")
            ) {
                Icon(Icons.Filled.Palette, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(5.dp))
                Text("استودیو ظاهر", style = MaterialTheme.typography.labelLarge, fontSize = 10.5.sp)
            }
        }
    }

    val cols = if (isLandscape) 3 else 2
    PlayableCharacter.entries.chunked(cols).forEach { rowItems ->
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            rowItems.forEach { character ->
                val unlocked = hud.progression.isCharacterUnlocked(character)
                val selected = hud.character == character
                val accent = Color(character.accentArgb)
                val sprite = PixelArtAssets.forCharacter(character, hud.customConfig).smallIdle.right
                val lv = hud.progression.upgradeLevelFor(character)
                val canBuyGold = !unlocked && hud.progression.goldCoins >= character.unlockGoldCost

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            when {
                                selected -> LobbySurfaceHigh
                                unlocked -> LobbySurfaceCard
                                else -> LobbyBgDeep
                            }
                        )
                        .border(
                            width = if (selected) 2.dp else 1.dp,
                            color = when {
                                selected -> accent
                                unlocked -> LobbyBorderCrisp
                                else -> Color(0xFF1E293B)
                            },
                            shape = RoundedCornerShape(14.dp)
                        )
                        .clickable(enabled = unlocked) { onSelectCharacter(character) }
                        .padding(10.dp)
                        .testTag("char_card_${character.name.lowercase()}"),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(LobbyBgDeep)
                                .border(1.dp, accent.copy(alpha = if (unlocked) 0.55f else 0.25f), RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                bitmap = sprite,
                                contentDescription = character.persianName,
                                filterQuality = FilterQuality.None,
                                alpha = if (unlocked) 1f else 0.45f,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = character.persianName,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) accent else if (unlocked) NesTextWhite else NesTextMuted,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (unlocked) {
                                    if (lv > 0) "★$lv • ${character.persianTrait}" else character.persianTrait
                                } else {
                                    character.unlockTaskDesc
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (unlocked) NesTextMuted else Color(0xFFFDE68A),
                                fontSize = 8.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (selected) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
                        } else if (!unlocked) {
                            Icon(Icons.Filled.Lock, contentDescription = "قفل", tint = NesGold, modifier = Modifier.size(14.dp))
                        }
                    }

                    if (!unlocked) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(36.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .background(if (canBuyGold) NesGold else LobbySurfaceHigh)
                                .clickable(enabled = canBuyGold) { onUnlockCharacterWithGold(character) }
                                .padding(horizontal = 8.dp)
                                .testTag("unlock_char_${character.name.lowercase()}"),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Filled.MonetizationOn,
                                contentDescription = null,
                                tint = if (canBuyGold) LobbyBgDeep else NesTextMuted,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "باز کردن • ${character.unlockGoldCost} طلا",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (canBuyGold) LobbyBgDeep else NesTextMuted,
                                fontSize = 8.5.sp
                            )
                        }
                    }
                }
            }
            repeat(cols - rowItems.size) {
                Spacer(modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun HeroPowersSubTab(
    character: PlayableCharacter,
    customConfig: CustomCharacterConfig,
    progression: PlayerProgressionProfile,
    onUpgradeCharacter: (PlayableCharacter) -> Unit,
    onSetPowers: (PlayableCharacter, HeroActivePower, HeroActivePower) -> Unit
) {
    val upgradeLv = progression.upgradeLevelFor(character)
    val cost = ProgressionSystem.characterUpgradeCost(upgradeLv)
    val isMax = upgradeLv >= 5
    val p1 = progression.primaryPowerFor(character)
    val p2 = progression.secondaryPowerFor(character)
    val accent = Color(character.accentArgb)

    SolidConsoleCard(borderColor = accent) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Image(
                    bitmap = PixelArtAssets.forCharacter(character, customConfig).smallIdle.right,
                    contentDescription = character.persianName,
                    filterQuality = FilterQuality.None,
                    modifier = Modifier.size(34.dp)
                )
                Column {
                    Text("${character.persianName} • سطح $upgradeLv/۵", style = MaterialTheme.typography.titleMedium, color = accent, fontSize = 13.sp)
                    Text("+${upgradeLv * 12} HP • +${upgradeLv * 5}% سرعت و قدرت", style = MaterialTheme.typography.labelSmall, color = NesTextMuted, fontSize = 9.5.sp)
                }
            }
            Button(
                onClick = { onUpgradeCharacter(character) },
                enabled = !isMax && progression.upgradeTokens >= cost,
                colors = ButtonDefaults.buttonColors(containerColor = if (isMax) NesGold else NesPipeGreen, contentColor = LobbyBgDeep),
                modifier = Modifier.height(48.dp).testTag("hero_upgrade_button")
            ) {
                Text(if (isMax) "نهایی" else "ارتقا ($cost)", style = MaterialTheme.typography.labelLarge, fontSize = 10.5.sp)
            }
        }
    }

    Text("قدرت اصلی (${HeroActivePower.entries.size} قدرت • اجرا با دکمه جادو):", style = MaterialTheme.typography.labelLarge, color = NesCyanDash, fontSize = 11.5.sp)
    PowerSelectionGrid(
        selected = p1,
        onSelect = { onSetPowers(character, it, p2) },
        tagPrefix = "power1"
    )

    Text("قدرت فرعی (اجرا با دکمه قدرت ۲):", style = MaterialTheme.typography.labelLarge, color = NesGold, fontSize = 11.5.sp)
    PowerSelectionGrid(
        selected = p2,
        onSelect = { onSetPowers(character, p1, it) },
        tagPrefix = "power2"
    )
}

@Composable
private fun PowerSelectionGrid(
    selected: HeroActivePower,
    onSelect: (HeroActivePower) -> Unit,
    tagPrefix: String
) {
    HeroActivePower.entries.chunked(2).forEach { pair ->
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            pair.forEach { power ->
                val isSel = selected == power
                val col = Color(power.colorArgb)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSel) LobbySurfaceHigh else LobbySurfaceCard)
                        .border(if (isSel) 2.dp else 1.dp, if (isSel) col else LobbyBorderCrisp, RoundedCornerShape(12.dp))
                        .clickable { onSelect(power) }
                        .padding(10.dp)
                        .testTag("${tagPrefix}_${power.name.lowercase()}")
                ) {
                    Text(power.persianName, style = MaterialTheme.typography.labelLarge, color = col, fontSize = 11.sp)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(power.persianDesc, style = MaterialTheme.typography.labelSmall, color = NesTextMuted, fontSize = 8.5.sp, maxLines = 2)
                }
            }
            if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun CompanionsSubTab(
    progression: PlayerProgressionProfile,
    onSelectCompanion: (CompanionType) -> Unit,
    onUnlockCompanionWithGold: (CompanionType) -> Unit
) {
    SolidConsoleCard(
        borderColor = NesCyanDash.copy(alpha = 0.65f),
        backgroundColor = LobbySurface,
        paddingVertical = 10.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "۱۲ همراه جنگی (۰ همراه رایگان)",
                    style = MaterialTheme.typography.labelLarge,
                    color = NesCyanDash,
                    fontSize = 11.5.sp
                )
                Text(
                    text = "همه همراهان قفل هستند • با مأموریت یا پرداخت طلا آزادشان کن!",
                    style = MaterialTheme.typography.labelSmall,
                    color = NesTextMuted,
                    fontSize = 9.sp
                )
            }
            Text(
                text = "${progression.unlockedCompanions.size}/${CompanionType.realCompanions.size}",
                style = MaterialTheme.typography.labelLarge,
                color = NesGold,
                fontSize = 12.sp
            )
        }
    }

    // NONE (no companion) option
    val noneSelected = progression.selectedCompanion == CompanionType.NONE
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (noneSelected) LobbySurfaceHigh else LobbySurfaceCard)
            .border(if (noneSelected) 2.dp else 1.dp, if (noneSelected) NesCyanDash else LobbyBorderCrisp, RoundedCornerShape(12.dp))
            .clickable { onSelectCompanion(CompanionType.NONE) }
            .padding(10.dp)
            .testTag("companion_card_none"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(CompanionType.NONE.persianName, style = MaterialTheme.typography.labelLarge, color = NesTextWhite, fontSize = 11.5.sp)
            Text(CompanionType.NONE.persianDesc, style = MaterialTheme.typography.labelSmall, color = NesTextMuted, fontSize = 9.sp)
        }
        if (noneSelected) {
            Icon(Icons.Filled.CheckCircle, contentDescription = "فعال", tint = NesCyanDash, modifier = Modifier.size(20.dp))
        }
    }

    CompanionType.realCompanions.forEach { comp ->
        val unlocked = progression.isCompanionUnlocked(comp)
        val selected = progression.selectedCompanion == comp
        val col = Color(comp.accentArgb)
        val canBuyGold = !unlocked && progression.goldCoins >= comp.unlockGoldCost

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(if (selected) LobbySurfaceHigh else if (unlocked) LobbySurfaceCard else LobbyBgDeep)
                .border(
                    width = if (selected) 2.dp else 1.dp,
                    color = if (selected) col else LobbyBorderCrisp,
                    shape = RoundedCornerShape(14.dp)
                )
                .clickable(enabled = unlocked) { onSelectCompanion(comp) }
                .padding(10.dp)
                .testTag("companion_card_${comp.name.lowercase()}"),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(LobbySurface),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        bitmap = PixelArtAssets.companionSpriteFor(comp).right,
                        contentDescription = comp.persianName,
                        filterQuality = FilterQuality.None,
                        alpha = if (unlocked) 1f else 0.45f,
                        modifier = Modifier.size(30.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(comp.persianName, style = MaterialTheme.typography.labelLarge, color = if (unlocked) col else NesTextMuted, fontSize = 11.5.sp)
                    Text(comp.persianDesc, style = MaterialTheme.typography.labelSmall, color = NesTextMuted, fontSize = 9.sp)
                    if (!unlocked) {
                        Text("شرط باز شدن: ${comp.unlockTaskDesc}", style = MaterialTheme.typography.labelSmall, color = Color(0xFFFDE68A), fontSize = 8.5.sp)
                    }
                }
                if (selected) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = "فعال", tint = col, modifier = Modifier.size(22.dp))
                } else if (!unlocked) {
                    Icon(Icons.Filled.Lock, contentDescription = "قفل", tint = NesGold, modifier = Modifier.size(18.dp))
                }
            }

            if (!unlocked) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (canBuyGold) NesGold else LobbySurfaceHigh)
                        .clickable(enabled = canBuyGold) { onUnlockCompanionWithGold(comp) }
                        .padding(horizontal = 10.dp)
                        .testTag("unlock_comp_${comp.name.lowercase()}"),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Filled.MonetizationOn,
                        contentDescription = null,
                        tint = if (canBuyGold) LobbyBgDeep else NesTextMuted,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (canBuyGold) "آزادسازی فوری با ${comp.unlockGoldCost} طلا" else "نیازمند ${comp.unlockGoldCost} طلا (طلای فعلی: ${progression.goldCoins})",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (canBuyGold) LobbyBgDeep else NesTextMuted,
                        fontSize = 10.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun TitlesAndAchievementsSubTab(
    progression: PlayerProgressionProfile,
    onSelectTitle: (String) -> Unit
) {
    Text("القاب آزادشده قهرمان:", style = MaterialTheme.typography.labelLarge, color = NesCyanDash, fontSize = 11.5.sp)
    progression.unlockedTitles.chunked(2).forEach { pair ->
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            pair.forEach { title ->
                val sel = progression.activeTitle == title
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (sel) LobbySurfaceHigh else LobbySurfaceCard)
                        .border(if (sel) 2.dp else 1.dp, if (sel) NesGold else LobbyBorderCrisp, RoundedCornerShape(10.dp))
                        .clickable { onSelectTitle(title) }
                        .padding(horizontal = 10.dp)
                        .testTag("title_chip_${title.hashCode()}"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(title, style = MaterialTheme.typography.labelLarge, color = if (sel) NesGold else NesTextWhite, fontSize = 10.sp, maxLines = 1)
                }
            }
            if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
        }
    }
    Spacer(modifier = Modifier.height(4.dp))
    Text("دستاوردهای بازی (${progression.achievements.size}/${EncyclopediaData.allAchievements.size}):", style = MaterialTheme.typography.labelLarge, color = NesGold, fontSize = 11.5.sp)
    EncyclopediaData.allAchievements.forEach { ach ->
        val done = ach.id in progression.achievements
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(if (done) LobbySurfaceHigh else LobbySurfaceCard)
                .border(1.dp, if (done) NesPipeGreen else LobbyBorderCrisp, RoundedCornerShape(12.dp))
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = if (done) Icons.Filled.MilitaryTech else Icons.Filled.Lock,
                contentDescription = null,
                tint = if (done) NesGold else NesTextMuted,
                modifier = Modifier.size(22.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text("${ach.title} • +${ach.rewardTokens} توکن", style = MaterialTheme.typography.labelLarge, color = if (done) NesPipeGreen else NesTextWhite, fontSize = 11.sp)
                Text("${ach.desc} (لقب: ${ach.rewardTitle})", style = MaterialTheme.typography.labelSmall, color = NesTextMuted, fontSize = 9.sp)
            }
        }
    }
}

@Composable
fun LobbyCharacterStudioPage(
    initialConfig: CustomCharacterConfig,
    savedProfiles: List<SavedAppearanceProfile>,
    onSave: (CustomCharacterConfig) -> Unit,
    onSaveProfile: (String, CustomCharacterConfig) -> Unit,
    onDeleteProfile: (String) -> Unit
) {
    var draft by remember(initialConfig) { mutableStateOf(initialConfig) }
    var studioTab by remember { mutableIntStateOf(0) }
    var profileName by remember { mutableStateOf("") }
    val previewSet = remember(draft) { PixelArtAssets.forCharacter(PlayableCharacter.CUSTOM, draft) }
    val themeAccent = Color(draft.colorTheme.accentArgb)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        SolidConsoleCard(
            borderColor = themeAccent,
            backgroundColor = LobbySurfaceCard
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(LobbyBgDeep)
                            .border(1.5.dp, themeAccent, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            bitmap = previewSet.smallIdle.right,
                            contentDescription = null,
                            filterQuality = FilterQuality.None,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(width = 48.dp, height = 66.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(LobbyBgDeep)
                            .border(1.5.dp, themeAccent, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            bitmap = previewSet.bigIdle.right,
                            contentDescription = null,
                            filterQuality = FilterQuality.None,
                            modifier = Modifier.size(width = 30.dp, height = 52.dp)
                        )
                    }
                    Column {
                        Text("پیش‌نمایش زنده قهرمان", style = MaterialTheme.typography.titleMedium, color = NesGold, fontSize = 13.sp)
                        Text(draft.colorTheme.persianName, style = MaterialTheme.typography.labelSmall, color = themeAccent, fontSize = 10.sp)
                    }
                }
                TactileArcadeButton(
                    text = "تایید",
                    icon = Icons.Filled.Star,
                    topColor = NesPipeGreen,
                    bevelColor = LobbyGreenBevel,
                    height = 48.dp,
                    onClick = { onSave(draft) },
                    modifier = Modifier.width(108.dp).testTag("custom_save_button")
                )
            }
        }

        SegmentedPillBar(
            labels = listOf("مو و صورت", "کلاه و نقاب", "لباس و زره", "شنل و رنگ", "پروفایل"),
            selectedIndex = studioTab,
            onSelect = { studioTab = it },
            accent = themeAccent,
            tagPrefix = "studio_tab"
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            when (studioTab) {
                0 -> {
                    StudioOptionGroup(stringResource(R.string.custom_hair_style)) {
                        HairStyle.entries.forEach { hs ->
                            StudioOptionTile(hs.persianName, draft.hairStyle == hs, NesCyanDash, { draft = draft.copy(hairStyle = hs) }, "hair_${hs.name.lowercase()}")
                        }
                    }
                    StudioOptionGroup(stringResource(R.string.custom_hair_color)) {
                        HairColor.entries.forEach { hc ->
                            StudioOptionTile(hc.persianName, draft.hairColor == hc, Color(hc.argb), { draft = draft.copy(hairColor = hc) }, "hair_color_${hc.name.lowercase()}")
                        }
                    }
                    StudioOptionGroup(stringResource(R.string.custom_face_style)) {
                        FaceStyle.entries.forEach { fs ->
                            StudioOptionTile(fs.persianName, draft.faceStyle == fs, NesGold, { draft = draft.copy(faceStyle = fs) }, "face_${fs.name.lowercase()}")
                        }
                    }
                }
                1 -> {
                    StudioOptionGroup("کلاه و تاج") {
                        HatStyle.entries.forEach { hat ->
                            StudioOptionTile(hat.persianName, draft.hatStyle == hat, NesGold, { draft = draft.copy(hatStyle = hat) }, "hat_${hat.name.lowercase()}")
                        }
                    }
                    StudioOptionGroup("ماسک و نقاب") {
                        MaskStyle.entries.forEach { mask ->
                            StudioOptionTile(mask.persianName, draft.maskStyle == mask, NesCyanDash, { draft = draft.copy(maskStyle = mask) }, "mask_${mask.name.lowercase()}")
                        }
                    }
                }
                2 -> {
                    StudioOptionGroup(stringResource(R.string.custom_outfit_style)) {
                        OutfitStyle.entries.forEach { os ->
                            StudioOptionTile(os.persianName, draft.outfitStyle == os, Color(os.primaryArgb), { draft = draft.copy(outfitStyle = os) }, "outfit_${os.name.lowercase()}")
                        }
                    }
                    StudioOptionGroup("زره و حفاظ بدنه") {
                        ArmorStyle.entries.forEach { arm ->
                            StudioOptionTile(arm.persianName, draft.armorStyle == arm, if (arm == ArmorStyle.NONE) NesTextMuted else Color(arm.argb), { draft = draft.copy(armorStyle = arm) }, "armor_${arm.name.lowercase()}")
                        }
                    }
                }
                3 -> {
                    StudioOptionGroup("شنل قهرمان") {
                        CapeStyle.entries.forEach { cape ->
                            StudioOptionTile(cape.persianName, draft.capeStyle == cape, if (cape == CapeStyle.NONE) NesTextMuted else Color(cape.argb), { draft = draft.copy(capeStyle = cape) }, "cape_${cape.name.lowercase()}")
                        }
                    }
                    StudioOptionGroup("کفش و چکمه") {
                        ShoeStyle.entries.forEach { shoe ->
                            StudioOptionTile(shoe.persianName, draft.shoeStyle == shoe, Color(shoe.argb), { draft = draft.copy(shoeStyle = shoe) }, "shoe_${shoe.name.lowercase()}")
                        }
                    }
                    StudioOptionGroup("دستکش") {
                        GloveStyle.entries.forEach { glove ->
                            StudioOptionTile(glove.persianName, draft.gloveStyle == glove, Color(glove.argb), { draft = draft.copy(gloveStyle = glove) }, "glove_${glove.name.lowercase()}")
                        }
                    }
                    StudioOptionGroup("تم رنگی کل کاراکتر") {
                        CustomColorTheme.entries.forEach { ct ->
                            StudioOptionTile(ct.persianName, draft.colorTheme == ct, Color(ct.accentArgb), { draft = draft.copy(colorTheme = ct) }, "colortheme_${ct.name.lowercase()}")
                        }
                    }
                }
                else -> {
                    SolidConsoleCard {
                        Text("ذخیره استایل فعلی (${savedProfiles.size}/۸)", style = MaterialTheme.typography.titleMedium, color = NesGold, fontSize = 13.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = profileName,
                                onValueChange = { profileName = it.take(20) },
                                singleLine = true,
                                placeholder = { Text("نام استایل جدید...", fontSize = 11.sp, color = NesTextMuted) },
                                modifier = Modifier.weight(1f).testTag("profile_name_input")
                            )
                            Button(
                                onClick = {
                                    onSaveProfile(profileName.ifBlank { "استایل ${savedProfiles.size + 1}" }, draft)
                                    profileName = ""
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = NesCyanDash, contentColor = LobbyBgDeep),
                                modifier = Modifier.height(52.dp).testTag("profile_save_button")
                            ) {
                                Text("ذخیره", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                    if (savedProfiles.isEmpty()) {
                        SolidConsoleCard {
                            Text("هنوز استایلی ذخیره نکرده‌اید.", style = MaterialTheme.typography.labelSmall, color = NesTextMuted, fontSize = 11.sp)
                        }
                    } else {
                        savedProfiles.forEach { prof ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(LobbySurfaceCard)
                                    .border(1.dp, NesGold.copy(alpha = 0.65f), RoundedCornerShape(12.dp))
                                    .clickable { draft = prof.config }
                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                                    .testTag("profile_apply_${prof.id}"),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(prof.name, style = MaterialTheme.typography.labelLarge, color = NesGold, fontSize = 12.sp)
                                Box(
                                    modifier = Modifier
                                        .height(40.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(LobbyBgDeep)
                                        .clickable { onDeleteProfile(prof.id) }
                                        .padding(horizontal = 12.dp)
                                        .testTag("profile_delete_${prof.id}"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("حذف", style = MaterialTheme.typography.labelSmall, color = NesMarioRed, fontSize = 10.sp)
                                }
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun StudioOptionGroup(
    title: String,
    content: @Composable () -> Unit
) {
    SolidConsoleCard(backgroundColor = LobbySurface) {
        Text(title, style = MaterialTheme.typography.labelLarge, color = NesGold, fontSize = 11.5.sp)
        Spacer(modifier = Modifier.height(8.dp))
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            content()
        }
    }
}

@Composable
private fun StudioOptionTile(
    label: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
    tag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) LobbySurfaceHigh else LobbySurfaceCard)
            .border(if (selected) 2.dp else 1.dp, if (selected) accent else LobbyBorderCrisp, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp)
            .testTag(tag),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(accent)
            )
            Text(label, style = MaterialTheme.typography.labelLarge, color = if (selected) NesTextWhite else NesTextMuted, fontSize = 11.sp)
        }
        if (selected) {
            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
        }
    }
}
