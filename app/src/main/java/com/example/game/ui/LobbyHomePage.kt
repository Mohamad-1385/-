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
        if (isLandscape) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HeroShowcaseBannerCard(
                    hud = hud,
                    onOpenHeroesTab = onOpenHeroesTab,
                    onOpenCharacterStudio = onOpenCharacterStudio,
                    modifier = Modifier.weight(1.04f)
                )
                Column(
                    modifier = Modifier
                        .weight(0.96f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MissionBriefingCard(
                        hud = hud,
                        onOpenWorldsTab = onOpenWorldsTab,
                        onOpenDifficultySheet = { showDifficultySheet = true },
                        onOpenBagDialog = onOpenBagDialog
                    )
                    HealthRuleSelectorCard(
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
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                HeroShowcaseBannerCard(
                    hud = hud,
                    onOpenHeroesTab = onOpenHeroesTab,
                    onOpenCharacterStudio = onOpenCharacterStudio,
                    modifier = Modifier.fillMaxWidth()
                )
                MissionBriefingCard(
                    hud = hud,
                    onOpenWorldsTab = onOpenWorldsTab,
                    onOpenDifficultySheet = { showDifficultySheet = true },
                    onOpenBagDialog = onOpenBagDialog
                )
                HealthRuleSelectorCard(
                    classicNoHpMode = hud.settings.classicNoHpMode,
                    unexpectedEventsEnabled = hud.settings.unexpectedEventsEnabled,
                    onSelectClassicNoHp = onToggleClassicNoHpMode,
                    onToggleUnexpectedEvents = onToggleUnexpectedEventsMode
                )
                StartMissionCta(hud = hud, onStartGame = onStartGame)
                Spacer(modifier = Modifier.height(6.dp))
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
private fun HeroShowcaseBannerCard(
    hud: HudSnapshot,
    onOpenHeroesTab: () -> Unit,
    onOpenCharacterStudio: () -> Unit,
    modifier: Modifier = Modifier
) {
    val hero = hud.character
    val heroAccent = Color(hero.accentArgb)
    val heroSprites = PixelArtAssets.forCharacter(hero, hud.customConfig)
    val hasComp = hud.selectedCompanion != CompanionType.NONE && hud.progression.isCompanionUnlocked(hud.selectedCompanion)
    val companionSprite = PixelArtAssets.companionSpriteFor(hud.selectedCompanion).right
    val upgradeLv = hud.progression.upgradeLevelFor(hero)

    Column(
        modifier = modifier
            .shadow(12.dp, RoundedCornerShape(22.dp))
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.verticalGradient(listOf(LobbySurfaceCard, LobbyDockSurface))
            )
            .border(1.4.dp, heroAccent.copy(alpha = 0.55f), RoundedCornerShape(22.dp))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(172.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_lobby_backdrop_1797308724938),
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
                                Color(0x38090D16),
                                Color(0x88090D16),
                                LobbySurfaceCard
                            )
                        )
                    )
            )

            // Title & Roster Telemetry Badges
            Row(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(LobbyBgDeep.copy(alpha = 0.90f))
                        .border(1.dp, NesGold.copy(alpha = 0.7f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = stringResource(R.string.title_main),
                        style = MaterialTheme.typography.labelLarge,
                        color = NesGold,
                        fontSize = 10.5.sp
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(LobbyBgDeep.copy(alpha = 0.88f))
                        .border(1.dp, NesCyanDash.copy(alpha = 0.65f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "قهرمان ${hud.progression.unlockedCharacters.size}/${PlayableCharacter.entries.size} • سلاح ${hud.progression.unlockedWeapons.size}/${WeaponType.entries.size}",
                        style = MaterialTheme.typography.labelSmall,
                        color = NesCyanDash,
                        fontSize = 8.5.sp
                    )
                }
            }

            // Hero & Companion Visual Pedestal
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(76.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(listOf(heroAccent.copy(alpha = 0.30f), LobbyBgDeep))
                            )
                            .border(2.5.dp, heroAccent, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            bitmap = heroSprites.bigIdle.right,
                            contentDescription = hero.persianName,
                            filterQuality = FilterQuality.None,
                            modifier = Modifier.size(width = 36.dp, height = 56.dp)
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = hero.persianName,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = NesTextWhite,
                                fontSize = 17.sp
                            )
                            if (upgradeLv > 0) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(heroAccent)
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "★ $upgradeLv",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = LobbyBgDeep,
                                        fontSize = 9.sp
                                    )
                                }
                            }
                        }
                        Text(
                            text = hero.persianTrait,
                            style = MaterialTheme.typography.labelSmall,
                            color = heroAccent,
                            fontSize = 10.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            if (hasComp) {
                                Image(
                                    bitmap = companionSprite,
                                    contentDescription = hud.selectedCompanion.persianName,
                                    filterQuality = FilterQuality.None,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "همراه: ${hud.selectedCompanion.persianName}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NesCyanDash,
                                    fontSize = 9.5.sp
                                )
                            } else {
                                Icon(
                                    Icons.Filled.Lock,
                                    contentDescription = null,
                                    tint = NesTextMuted,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = "همراه: بدون همراه (۱۲ همراه قابل بازشدن)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NesTextMuted,
                                    fontSize = 9.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                LobbyHeroStatPill("سرعت", hero.speedRating, NesCyanDash, Modifier.weight(1f))
                LobbyHeroStatPill("پرش", hero.jumpRating, NesPipeGreen, Modifier.weight(1f))
                LobbyHeroStatPill("قدرت", hero.powerRating, NesGold, Modifier.weight(1f))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(LobbySurfaceHigh)
                        .border(1.dp, heroAccent.copy(alpha = 0.65f), RoundedCornerShape(13.dp))
                        .clickable(onClick = onOpenHeroesTab)
                        .padding(horizontal = 10.dp)
                        .testTag("home_change_hero_btn"),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.SwapHoriz, contentDescription = null, tint = heroAccent, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("قهرمان و همراه (۲۴)", style = MaterialTheme.typography.labelLarge, color = NesTextWhite, fontSize = 10.5.sp, maxLines = 1)
                }

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(LobbySurfaceHigh)
                        .border(1.dp, NesGold.copy(alpha = 0.65f), RoundedCornerShape(13.dp))
                        .clickable(onClick = onOpenCharacterStudio)
                        .padding(horizontal = 10.dp)
                        .testTag("btn_open_custom_creator"),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Palette, contentDescription = null, tint = NesGold, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("استودیو ظاهر", style = MaterialTheme.typography.labelLarge, color = NesGold, fontSize = 10.5.sp, maxLines = 1)
                }
            }
        }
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
        borderColor = if (classicNoHpMode) NesGold.copy(alpha = 0.7f) else NesPipeGreen.copy(alpha = 0.6f),
        paddingVertical = 10.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "قوانین پیش از شروع بازی",
                style = MaterialTheme.typography.labelLarge,
                color = NesTextWhite,
                fontSize = 12.sp
            )
            Text(
                text = if (classicNoHpMode) "اصول قدیمی" else "سیستم مدرن HP",
                style = MaterialTheme.typography.labelSmall,
                color = if (classicNoHpMode) NesGold else NesPipeGreen,
                fontSize = 9.5.sp
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            HealthRuleOptionTile(
                title = "بازی با HP (مدرن)",
                subtitle = "نوار جان، زره و آسیب عددی",
                icon = Icons.Filled.Favorite,
                accent = NesPipeGreen,
                selected = !classicNoHpMode,
                onClick = { onSelectClassicNoHp(false) },
                modifier = Modifier.weight(1f).testTag("health_mode_hp")
            )
            HealthRuleOptionTile(
                title = "اصول قدیمی (بدون HP)",
                subtitle = "کوچک شدن یا باخت با ۱ ضربه",
                icon = Icons.Filled.History,
                accent = NesGold,
                selected = classicNoHpMode,
                onClick = { onSelectClassicNoHp(true) },
                modifier = Modifier.weight(1f).testTag("health_mode_classic")
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        val chaosAccent = if (unexpectedEventsEnabled) NesMarioRed else NesCyanDash
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .clip(RoundedCornerShape(13.dp))
                .background(if (unexpectedEventsEnabled) NesMarioRed.copy(alpha = 0.16f) else LobbyBgDeep)
                .border(
                    width = if (unexpectedEventsEnabled) 1.8.dp else 1.dp,
                    color = if (unexpectedEventsEnabled) NesGold else LobbyBorderCrisp,
                    shape = RoundedCornerShape(13.dp)
                )
                .clickable { onToggleUnexpectedEvents(!unexpectedEventsEnabled) }
                .padding(horizontal = 10.dp)
                .testTag("chaos_events_toggle"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(if (unexpectedEventsEnabled) NesGold else LobbySurfaceHigh),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Bolt,
                        contentDescription = null,
                        tint = if (unexpectedEventsEnabled) LobbyBgDeep else chaosAccent,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "حالت چالشی (اتفاقات غیرمنتظره)",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (unexpectedEventsEnabled) NesGold else NesTextWhite,
                        fontSize = 10.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "فعال در همه مراحل: سنگ آسمانی، طوفان، برعکس و ...",
                        style = MaterialTheme.typography.labelSmall,
                        color = NesTextMuted,
                        fontSize = 8.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (unexpectedEventsEnabled) NesGold else LobbySurfaceHigh)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = if (unexpectedEventsEnabled) "فعال ⚡" else "خاموش",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = if (unexpectedEventsEnabled) LobbyBgDeep else NesTextMuted,
                    fontSize = 9.5.sp
                )
            }
        }
    }
}

@Composable
private fun HealthRuleOptionTile(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .height(64.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) accent.copy(alpha = 0.16f) else LobbyBgDeep)
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) accent else LobbyBorderCrisp,
                shape = RoundedCornerShape(14.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(if (selected) accent else LobbySurfaceHigh),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) LobbyBgDeep else NesTextMuted,
                modifier = Modifier.size(16.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = if (selected) accent else NesTextWhite,
                fontSize = 10.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = NesTextMuted,
                fontSize = 8.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun MissionBriefingCard(
    hud: HudSnapshot,
    onOpenWorldsTab: () -> Unit,
    onOpenDifficultySheet: () -> Unit,
    onOpenBagDialog: () -> Unit
) {
    val stageTag = LevelDefinitions.stageLabel(hud.selectedStartStage)
    val stageTitle = remember(hud.selectedStartStage) {
        LevelDefinitions.buildLevel(hud.selectedStartStage).persianTitle
    }
    val diffAccent = difficultyAccent(hud.difficulty)
    val bagCount = hud.progression.inventory.values.sum()

    SolidConsoleCard(
        modifier = Modifier.fillMaxWidth(),
        borderColor = LobbyBorderCrisp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "تنظیمات عملیات",
                style = MaterialTheme.typography.titleMedium,
                color = NesTextWhite,
                fontSize = 13.sp
            )
            if (hud.activeChallenge != SpecialChallenge.NONE) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xFF312E81))
                        .border(1.dp, NesGold, RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "چالش: ${hud.activeChallenge.persianName}",
                        style = MaterialTheme.typography.labelSmall,
                        color = NesGold,
                        fontSize = 9.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .clip(RoundedCornerShape(13.dp))
                .background(LobbyBgDeep)
                .border(1.dp, NesCyanDash.copy(alpha = 0.55f), RoundedCornerShape(13.dp))
                .clickable(onClick = onOpenWorldsTab)
                .padding(horizontal = 12.dp)
                .testTag("btn_open_modes"),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(NesCyanDash.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Public, contentDescription = null, tint = NesCyanDash, modifier = Modifier.size(19.dp))
                }
                Column {
                    Text(
                        text = "مرحله $stageTag • ${hud.gameMode.persianName}",
                        style = MaterialTheme.typography.labelLarge,
                        color = NesTextWhite,
                        fontSize = 11.5.sp
                    )
                    Text(
                        text = stageTitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = NesTextMuted,
                        fontSize = 9.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Text(
                text = "تغییر ‹",
                style = MaterialTheme.typography.labelLarge,
                color = NesCyanDash,
                fontSize = 11.sp
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier
                    .weight(1.45f)
                    .height(52.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(LobbyBgDeep)
                    .border(1.dp, diffAccent.copy(alpha = 0.7f), RoundedCornerShape(13.dp))
                    .clickable(onClick = onOpenDifficultySheet)
                    .padding(horizontal = 10.dp)
                    .testTag("home_difficulty_picker_btn"),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Filled.Tune, contentDescription = null, tint = diffAccent, modifier = Modifier.size(18.dp))
                    Column {
                        Text(
                            text = "سختی: ${hud.difficulty.persianName}",
                            style = MaterialTheme.typography.labelLarge,
                            color = diffAccent,
                            fontSize = 11.sp
                        )
                        Text(
                            text = if (hud.difficulty.infiniteAmmo) "تیر بی‌نهایت" else "تیر محدود + باس ×۲",
                            style = MaterialTheme.typography.labelSmall,
                            color = NesTextMuted,
                            fontSize = 8.5.sp
                        )
                    }
                }
                Icon(Icons.Filled.Bolt, contentDescription = null, tint = diffAccent, modifier = Modifier.size(15.dp))
            }

            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(LobbyBgDeep)
                    .border(1.dp, NesGold.copy(alpha = 0.55f), RoundedCornerShape(13.dp))
                    .clickable(onClick = onOpenBagDialog)
                    .padding(horizontal = 10.dp)
                    .testTag("btn_open_bag_title"),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.Backpack, contentDescription = null, tint = NesGold, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (bagCount > 0) "کیف ($bagCount)" else "کیف آیتم",
                    style = MaterialTheme.typography.labelLarge,
                    color = NesGold,
                    fontSize = 10.5.sp
                )
            }
        }
    }
}

@Composable
private fun StartMissionCta(
    hud: HudSnapshot,
    onStartGame: () -> Unit
) {
    val stageTag = LevelDefinitions.stageLabel(hud.selectedStartStage)
    val healthLabel = if (hud.settings.classicNoHpMode) "اصول قدیمی" else "با HP"
    val chaosTag = if (hud.settings.unexpectedEventsEnabled || hud.gameMode == com.example.game.model.GameMode.CHALLENGE) " • اتفاقات غیرمنتظره ⚡" else ""
    TactileArcadeButton(
        text = "${stringResource(R.string.title_start_game)} ($stageTag)",
        subtitle = "${hud.character.persianName} • ${hud.difficulty.persianName} • $healthLabel$chaosTag",
        icon = Icons.Filled.PlayArrow,
        topColor = NesPipeGreen,
        bevelColor = LobbyGreenBevel,
        height = 62.dp,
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
            .clip(RoundedCornerShape(11.dp))
            .background(LobbyBgDeep)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = NesTextMuted, fontSize = 9.sp)
            Text("$rating/۵", style = MaterialTheme.typography.labelSmall, color = color, fontSize = 9.sp)
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            for (i in 1..5) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(5.dp)
                        .clip(RoundedCornerShape(3.dp))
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
