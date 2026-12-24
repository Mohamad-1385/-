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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backpack
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.levels.LevelDefinitions
import com.example.game.model.CompanionType
import com.example.game.model.DifficultyLevel
import com.example.game.model.HudSnapshot
import com.example.game.model.PlayableCharacter
import com.example.game.model.SpecialChallenge
import com.example.game.model.WeaponType
import com.example.game.sprites.PixelArtAssets
import com.example.ui.theme.LobbyBgDeep
import com.example.ui.theme.LobbyBorderCrisp
import com.example.ui.theme.LobbyDockSurface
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
fun LobbyHomePage(
    hud: HudSnapshot,
    isLandscape: Boolean,
    onStartGame: () -> Unit,
    onSelectDifficulty: (DifficultyLevel) -> Unit,
    onToggleClassicNoHpMode: (Boolean) -> Unit,
    onToggleUnexpectedEventsMode: (Boolean) -> Unit,
    onOpenHeroesTab: () -> Unit,
    onOpenCharacterStudio: () -> Unit,
    onOpenWorldsTab: () -> Unit,
    onOpenBagDialog: () -> Unit
) {
    var showDifficultySheet by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        // Dark sleek midnight fantasy kingdom backdrop
        Image(
            painter = painterResource(id = R.drawable.dark_kingdom_lobby_bg_1798086371799),
            contentDescription = stringResource(R.string.title_main),
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xB8070B12),
                            Color(0x66070B12),
                            Color(0x88070B12),
                            Color(0xE0070B12),
                            Color(0xF8070B12)
                        )
                    )
                )
        )

        if (isLandscape) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HeroSpotlightStage(
                    hud = hud,
                    onOpenHeroesTab = onOpenHeroesTab,
                    onOpenCharacterStudio = onOpenCharacterStudio,
                    compact = true,
                    modifier = Modifier.weight(1f)
                )
                Column(
                    modifier = Modifier
                        .weight(0.95f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CompactMissionStrip(
                        hud = hud,
                        onOpenWorldsTab = onOpenWorldsTab,
                        onOpenDifficultySheet = { showDifficultySheet = true },
                        onOpenBagDialog = onOpenBagDialog
                    )
                    CompactRulesPillRow(
                        classicNoHpMode = hud.settings.classicNoHpMode,
                        unexpectedEventsEnabled = hud.settings.unexpectedEventsEnabled,
                        onSelectClassicNoHp = onToggleClassicNoHpMode,
                        onToggleUnexpectedEvents = onToggleUnexpectedEventsMode
                    )
                    StartMissionCta(hud = hud, onStartGame = onStartGame)
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Crisp arcade title pill legible against bright sunlit sky
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(LobbyDockSurface.copy(alpha = 0.72f))
                            .border(1.dp, NesGold.copy(alpha = 0.65f), RoundedCornerShape(10.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.title_main),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = NesGold,
                            fontSize = 14.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(LobbyDockSurface.copy(alpha = 0.76f))
                            .border(1.dp, NesCyanDash.copy(alpha = 0.60f), RoundedCornerShape(10.dp))
                            .padding(horizontal = 9.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "${hud.progression.unlockedCharacters.size}/${PlayableCharacter.entries.size} قهرمان • ${hud.progression.unlockedWeapons.size}/${WeaponType.entries.size} سلاح",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = NesCyanDash,
                            fontSize = 8.5.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.weight(1f, fill = true))
                Spacer(modifier = Modifier.height(10.dp))

                HeroSpotlightStage(
                    hud = hud,
                    onOpenHeroesTab = onOpenHeroesTab,
                    onOpenCharacterStudio = onOpenCharacterStudio,
                    compact = false,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(14.dp))
                Spacer(modifier = Modifier.weight(1f, fill = true))

                // Bottom Tactical Launch Dock
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 520.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CompactMissionStrip(
                        hud = hud,
                        onOpenWorldsTab = onOpenWorldsTab,
                        onOpenDifficultySheet = { showDifficultySheet = true },
                        onOpenBagDialog = onOpenBagDialog
                    )
                    CompactRulesPillRow(
                        classicNoHpMode = hud.settings.classicNoHpMode,
                        unexpectedEventsEnabled = hud.settings.unexpectedEventsEnabled,
                        onSelectClassicNoHp = onToggleClassicNoHpMode,
                        onToggleUnexpectedEvents = onToggleUnexpectedEventsMode
                    )
                    StartMissionCta(hud = hud, onStartGame = onStartGame)
                }

                Spacer(modifier = Modifier.height(4.dp))
            }
        }

        if (showDifficultySheet) {
            DifficultyPickerOverlay(
                hud = hud,
                onSelectDifficulty = {
                    onSelectDifficulty(it)
                    showDifficultySheet = false
                },
                onClose = { showDifficultySheet = false }
            )
        }
    }
}

@Composable
private fun HeroSpotlightStage(
    hud: HudSnapshot,
    onOpenHeroesTab: () -> Unit,
    onOpenCharacterStudio: () -> Unit,
    compact: Boolean,
    modifier: Modifier = Modifier
) {
    val hero = hud.character
    val heroAccent = Color(hero.accentArgb)
    val heroSprites = PixelArtAssets.forCharacter(hero, hud.customConfig)
    val hasComp = hud.selectedCompanion != CompanionType.NONE && hud.progression.isCompanionUnlocked(hud.selectedCompanion)
    val companionSprite = PixelArtAssets.companionSpriteFor(hud.selectedCompanion).right
    val upgradeLv = hud.progression.upgradeLevelFor(hero)

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(if (compact) 8.dp else 10.dp)
    ) {
        // Warm Royal Spotlight Pedestal floating cleanly over the sunlit kingdom terrace
        Box(
            modifier = Modifier.size(if (compact) 128.dp else 164.dp),
            contentAlignment = Alignment.Center
        ) {
            // Soft golden sunlight aura
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                NesGold.copy(alpha = 0.42f),
                                heroAccent.copy(alpha = 0.22f),
                                Color.Transparent
                            )
                        )
                    )
            )
            // Dark sleek spotlight medallion behind hero
            Box(
                modifier = Modifier
                    .size(if (compact) 104.dp else 130.dp)
                    .shadow(14.dp, CircleShape, ambientColor = heroAccent.copy(alpha = 0.45f))
                    .clip(CircleShape)
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0x99121C2E), Color(0xE6070B12))
                        )
                    )
                    .border(
                        width = 1.8.dp,
                        brush = Brush.verticalGradient(
                            listOf(heroAccent, NesCyanDash.copy(alpha = 0.7f), heroAccent.copy(alpha = 0.35f))
                        ),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    bitmap = heroSprites.bigIdle.right,
                    contentDescription = hero.persianName,
                    filterQuality = FilterQuality.None,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(
                        width = if (compact) 54.dp else 68.dp,
                        height = if (compact) 78.dp else 96.dp
                    )
                )
            }
            if (hasComp) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(6.dp)
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(LobbySurfaceCard)
                        .border(1.8.dp, NesGold, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        bitmap = companionSprite,
                        contentDescription = hud.selectedCompanion.persianName,
                        filterQuality = FilterQuality.None,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        // Hero Name + Trait
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = hero.persianName,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = NesTextWhite,
                    fontSize = if (compact) 17.sp else 20.sp
                )
                if (upgradeLv > 0) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(5.dp))
                            .background(heroAccent)
                            .padding(horizontal = 6.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = "★$upgradeLv",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = LobbyBgDeep,
                            fontSize = 9.sp
                        )
                    }
                }
            }
            Text(
                text = if (hasComp) "${hero.persianTrait} • ${hud.selectedCompanion.persianName}" else hero.persianTrait,
                style = MaterialTheme.typography.labelSmall,
                color = heroAccent.copy(alpha = 0.92f),
                fontSize = 10.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        // Minimal 3-stat pips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 320.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            LobbyHeroStatPill("سرعت", hero.speedRating, NesCyanDash, Modifier.weight(1f))
            LobbyHeroStatPill("پرش", hero.jumpRating, NesPipeGreen, Modifier.weight(1f))
            LobbyHeroStatPill("قدرت", hero.powerRating, NesGold, Modifier.weight(1f))
        }

        // Subtle Quick Switch Buttons
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 340.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(LobbySurfaceCard.copy(alpha = 0.85f))
                    .border(0.8.dp, LobbyBorderCrisp, RoundedCornerShape(10.dp))
                    .clickable(onClick = onOpenHeroesTab)
                    .padding(horizontal = 10.dp)
                    .testTag("home_change_hero_btn"),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.SwapHoriz, contentDescription = null, tint = heroAccent, modifier = Modifier.size(17.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("تغییر قهرمان", style = MaterialTheme.typography.labelLarge, color = NesTextWhite, fontSize = 10.5.sp, maxLines = 1)
            }

            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(LobbySurfaceCard.copy(alpha = 0.85f))
                    .border(0.8.dp, LobbyBorderCrisp, RoundedCornerShape(10.dp))
                    .clickable(onClick = onOpenCharacterStudio)
                    .padding(horizontal = 10.dp)
                    .testTag("btn_open_custom_creator"),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.Palette, contentDescription = null, tint = NesGold, modifier = Modifier.size(17.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("استودیو ظاهر", style = MaterialTheme.typography.labelLarge, color = NesGold, fontSize = 10.5.sp, maxLines = 1)
            }
        }
    }
}

@Composable
private fun CompactMissionStrip(
    hud: HudSnapshot,
    onOpenWorldsTab: () -> Unit,
    onOpenDifficultySheet: () -> Unit,
    onOpenBagDialog: () -> Unit
) {
    val stageTag = LevelDefinitions.stageLabel(hud.selectedStartStage)
    val diffAccent = difficultyAccent(hud.difficulty)
    val bagCount = hud.progression.inventory.values.sum()

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        // Stage Picker Chip
        Row(
            modifier = Modifier
                .weight(1.3f)
                .height(48.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(LobbySurfaceCard.copy(alpha = 0.90f))
                .border(0.8.dp, NesCyanDash.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                .clickable(onClick = onOpenWorldsTab)
                .padding(horizontal = 10.dp)
                .testTag("btn_open_modes"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(Icons.Filled.Public, contentDescription = null, tint = NesCyanDash, modifier = Modifier.size(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "مرحله $stageTag",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = NesTextWhite,
                    fontSize = 10.5.sp,
                    maxLines = 1
                )
                Text(
                    text = hud.gameMode.persianName,
                    style = MaterialTheme.typography.labelSmall,
                    color = NesTextMuted,
                    fontSize = 8.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Difficulty Picker Chip
        Row(
            modifier = Modifier
                .weight(1.1f)
                .height(48.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(LobbySurfaceCard.copy(alpha = 0.90f))
                .border(0.8.dp, diffAccent.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                .clickable(onClick = onOpenDifficultySheet)
                .padding(horizontal = 9.dp)
                .testTag("home_difficulty_picker_btn"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(Icons.Filled.Tune, contentDescription = null, tint = diffAccent, modifier = Modifier.size(16.dp))
            Text(
                text = hud.difficulty.persianName,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = diffAccent,
                fontSize = 10.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        // Bag Chip
        Row(
            modifier = Modifier
                .weight(0.75f)
                .height(48.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(LobbySurfaceCard.copy(alpha = 0.90f))
                .border(0.8.dp, NesGold.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                .clickable(onClick = onOpenBagDialog)
                .padding(horizontal = 8.dp)
                .testTag("btn_open_bag_title"),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Filled.Backpack, contentDescription = null, tint = NesGold, modifier = Modifier.size(16.dp))
            if (bagCount > 0) {
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "$bagCount",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = NesGold,
                    fontSize = 10.sp
                )
            }
        }
    }
}

@Composable
private fun CompactRulesPillRow(
    classicNoHpMode: Boolean,
    unexpectedEventsEnabled: Boolean,
    onSelectClassicNoHp: (Boolean) -> Unit,
    onToggleUnexpectedEvents: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        RuleChip(
            label = "مدرن (HP)",
            icon = Icons.Filled.Favorite,
            accent = NesPipeGreen,
            selected = !classicNoHpMode,
            onClick = { onSelectClassicNoHp(false) },
            modifier = Modifier.weight(1f).testTag("health_mode_hp")
        )
        RuleChip(
            label = "کلاسیک",
            icon = Icons.Filled.History,
            accent = NesGold,
            selected = classicNoHpMode,
            onClick = { onSelectClassicNoHp(true) },
            modifier = Modifier.weight(0.95f).testTag("health_mode_classic")
        )
        RuleChip(
            label = if (unexpectedEventsEnabled) "اتفاقات ⚡" else "اتفاقات",
            icon = Icons.Filled.Bolt,
            accent = NesMarioRed,
            selected = unexpectedEventsEnabled,
            onClick = { onToggleUnexpectedEvents(!unexpectedEventsEnabled) },
            modifier = Modifier.weight(1f).testTag("chaos_events_toggle")
        )
    }
}

@Composable
private fun RuleChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) accent.copy(alpha = 0.16f) else LobbyDockSurface.copy(alpha = 0.85f))
            .border(
                width = if (selected) 1.2.dp else 0.8.dp,
                color = if (selected) accent.copy(alpha = 0.85f) else LobbyBorderCrisp,
                shape = RoundedCornerShape(10.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (selected) accent else NesTextMuted,
            modifier = Modifier.size(15.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) accent else NesTextMuted,
            fontSize = 9.5.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun HealthRuleSelectorCard(
    classicNoHpMode: Boolean,
    unexpectedEventsEnabled: Boolean,
    onSelectClassicNoHp: (Boolean) -> Unit,
    onToggleUnexpectedEvents: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    SolidConsoleCard(
        modifier = modifier.fillMaxWidth(),
        borderColor = LobbyBorderCrisp,
        paddingVertical = 9.dp
    ) {
        Text(
            text = "قوانین بازی",
            style = MaterialTheme.typography.labelLarge,
            color = NesTextWhite,
            fontSize = 11.5.sp
        )
        Spacer(modifier = Modifier.height(7.dp))
        CompactRulesPillRow(
            classicNoHpMode = classicNoHpMode,
            unexpectedEventsEnabled = unexpectedEventsEnabled,
            onSelectClassicNoHp = onSelectClassicNoHp,
            onToggleUnexpectedEvents = onToggleUnexpectedEvents
        )
    }
}

@Composable
private fun StartMissionCta(
    hud: HudSnapshot,
    onStartGame: () -> Unit
) {
    val stageTag = LevelDefinitions.stageLabel(hud.selectedStartStage)
    val healthLabel = if (hud.settings.classicNoHpMode) "کلاسیک" else "HP"
    val chaosTag = if (hud.settings.unexpectedEventsEnabled || hud.gameMode == com.example.game.model.GameMode.CHALLENGE) " • ⚡" else ""
    TactileArcadeButton(
        text = "${stringResource(R.string.title_start_game)}  •  $stageTag",
        subtitle = "${hud.character.persianName} • ${hud.difficulty.persianName} • $healthLabel$chaosTag",
        icon = Icons.Filled.PlayArrow,
        topColor = NesPipeGreen,
        bevelColor = LobbyGreenBevel,
        height = 56.dp,
        onClick = onStartGame,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("start_game_button")
    )
}

@Composable
private fun LobbyHeroStatPill(label: String, rating: Int, color: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(LobbyDockSurface.copy(alpha = 0.78f))
            .border(0.7.dp, LobbyBorderCrisp.copy(alpha = 0.65f), RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 5.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = NesTextMuted, fontSize = 8.5.sp)
            Text("$rating", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = color, fontSize = 8.5.sp)
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            for (i in 1..5) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(3.5.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(if (i <= rating) color else LobbySurfaceHigh)
                )
            }
        }
    }
}

@Composable
private fun DifficultyPickerOverlay(
    hud: HudSnapshot,
    onSelectDifficulty: (DifficultyLevel) -> Unit,
    onClose: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xCC04070E))
            .clickable(onClick = onClose),
        contentAlignment = Alignment.Center
    ) {
        SolidConsoleCard(
            modifier = Modifier
                .padding(16.dp)
                .widthIn(max = 420.dp)
                .clickable(enabled = false) {}
                .verticalScroll(rememberScrollState()),
            borderColor = NesGold,
            backgroundColor = LobbySurface
        ) {
            Text(
                text = stringResource(R.string.title_select_difficulty),
                style = MaterialTheme.typography.titleMedium,
                color = NesGold,
                fontSize = 15.sp
            )
            Spacer(modifier = Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                DifficultyLevel.entries.forEach { diff ->
                    val unlocked = hud.progression.isDifficultyUnlocked(diff)
                    val active = hud.difficulty == diff
                    val accent = difficultyAccent(diff)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (active) LobbySurfaceHigh else LobbyBgDeep)
                            .border(
                                width = if (active) 2.dp else 1.dp,
                                color = if (active) accent else LobbyBorderCrisp,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable(enabled = unlocked) { onSelectDifficulty(diff) }
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                            .testTag("difficulty_${diff.name.lowercase()}"),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (!unlocked) {
                                    Icon(Icons.Filled.Lock, contentDescription = "قفل", tint = NesTextMuted, modifier = Modifier.size(14.dp))
                                }
                                Text(
                                    text = diff.persianName,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (!unlocked) NesTextMuted else accent,
                                    fontSize = 12.sp
                                )
                            }
                            Text(
                                text = if (!unlocked) "برای باز شدن، سطح بسیار سخت را کامل کن" else diff.persianDesc,
                                style = MaterialTheme.typography.labelSmall,
                                color = NesTextMuted,
                                fontSize = 9.5.sp
                            )
                        }
                        if (active) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = onClose,
                colors = ButtonDefaults.buttonColors(containerColor = NesCyanDash, contentColor = LobbyBgDeep),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Text("بستن", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

fun difficultyAccent(diff: DifficultyLevel): Color = when (diff) {
    DifficultyLevel.EASY -> Color(0xFF4ADE80)
    DifficultyLevel.NORMAL -> NesPipeGreen
    DifficultyLevel.HARD -> NesGold
    DifficultyLevel.VERY_HARD -> Color(0xFFFB923C)
    DifficultyLevel.LEGENDARY -> Color(0xFFA855F7)
    DifficultyLevel.NIGHTMARE -> NesMarioRed
}
