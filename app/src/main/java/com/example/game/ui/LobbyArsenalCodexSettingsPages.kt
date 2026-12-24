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
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Backpack
import androidx.compose.material.icons.filled.Landscape
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.model.ControlStyle
import com.example.game.model.ElementComboType
import com.example.game.model.ElementType
import com.example.game.model.EncyclopediaData
import com.example.game.model.GameSettings
import com.example.game.model.HudSnapshot
import com.example.game.model.ItemType
import com.example.game.model.MAX_PLAYER_LEVEL
import com.example.game.model.MAX_WALLET_GOLD
import com.example.game.model.MAX_WEAPON_LEVEL
import com.example.game.model.PlayerProgressionProfile
import com.example.game.model.ProgressionSystem
import com.example.game.model.SkillBranch
import com.example.game.model.SkillNode
import com.example.game.model.WeaponCatalog
import com.example.game.model.WeaponLoadoutCategory
import com.example.game.model.WeaponRarity
import com.example.game.model.WeaponType
import com.example.game.model.loadoutCategory
import com.example.game.sprites.PixelArtAssets
import com.example.ui.theme.LobbyBgDeep
import com.example.ui.theme.LobbyBorderCrisp
import com.example.ui.theme.LobbySurface
import com.example.ui.theme.LobbySurfaceCard
import com.example.ui.theme.LobbySurfaceHigh
import com.example.ui.theme.NesConsoleBezel
import com.example.ui.theme.NesCyanDash
import com.example.ui.theme.NesGold
import com.example.ui.theme.NesMarioRed
import com.example.ui.theme.NesPipeGreen
import com.example.ui.theme.NesTextMuted
import com.example.ui.theme.NesTextWhite

@Composable
fun LobbyArsenalPage(
    hud: HudSnapshot,
    onUnlockWeaponWithGold: (WeaponType) -> Unit,
    onUpgradeWeapon: (WeaponType) -> Unit,
    onUpgradeSkill: (SkillNode) -> Unit,
    onResetProgression: () -> Unit,
    onSelectElement: (ElementType) -> Unit
) {
    var tabIndex by remember { mutableIntStateOf(0) }
    val prog = hud.progression

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        SolidConsoleCard(backgroundColor = LobbySurface, paddingVertical = 7.dp, cornerRadius = 11.dp) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Lv.${prog.level}", style = MaterialTheme.typography.labelLarge, color = NesCyanDash, fontSize = 10.sp)
                Text("طلا ${prog.goldCoins}", style = MaterialTheme.typography.labelLarge, color = NesGold, fontSize = 10.sp)
                Text("مهارت ${prog.skillPoints}", style = MaterialTheme.typography.labelLarge, color = NesPipeGreen, fontSize = 10.sp)
                Text("توکن ${prog.upgradeTokens}", style = MaterialTheme.typography.labelLarge, color = Color(0xFFA78BFA), fontSize = 10.sp)
            }
        }

        SegmentedPillBar(
            labels = listOf("تجهیزات", "مهارت", "عناصر", "کیف"),
            selectedIndex = tabIndex,
            onSelect = { tabIndex = it },
            accent = NesGold,
            tagPrefix = "arsenal_tab"
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            when (tabIndex) {
                0 -> ArsenalWeaponsSubTab(prog, onUnlockWeaponWithGold, onUpgradeWeapon)
                1 -> SkillTreeSubTab(prog, onUpgradeSkill, onResetProgression)
                2 -> ElementsSubTab(hud, onSelectElement)
                else -> LobbyBagSubTab(prog.inventory)
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun ArsenalWeaponsSubTab(
    progression: PlayerProgressionProfile,
    onUnlockWeaponWithGold: (WeaponType) -> Unit,
    onUpgradeWeapon: (WeaponType) -> Unit
) {
    val weaponCategories = remember {
        listOf(
            WeaponLoadoutCategory.RIFLE,
            WeaponLoadoutCategory.SNIPER,
            WeaponLoadoutCategory.SMG,
            WeaponLoadoutCategory.HEAVY,
            WeaponLoadoutCategory.MELEE,
            WeaponLoadoutCategory.TACTICAL
        )
    }
    // null = SFG2-style big visual category hub showing weapon silhouette images!
    var openedCategory by remember { mutableStateOf<WeaponLoadoutCategory?>(null) }
    var selectedWeapon by remember { mutableStateOf(WeaponType.AK47) }

    val activeCat = openedCategory
    if (activeCat == null) {
        // SFG2-style Visual Category Hub
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "دسته سلاح را انتخاب کن",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = NesTextWhite,
                fontSize = 13.5.sp
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(LobbySurfaceHigh)
                    .border(1.dp, NesCyanDash.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(
                    text = "آزاد ${progression.unlockedWeapons.size}/${WeaponType.entries.size}",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = NesCyanDash,
                    fontSize = 9.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(2.dp))

        weaponCategories.chunked(2).forEach { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                pair.forEach { cat ->
                    val catColor = Color(cat.accentArgb)
                    val itemsInCat = WeaponType.entries.filter { it.loadoutCategory == cat }
                    val unlockedInCat = itemsInCat.count { progression.isWeaponUnlocked(it) }
                    val ratio = if (itemsInCat.isNotEmpty()) unlockedInCat.toFloat() / itemsInCat.size else 0f

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .shadow(10.dp, RoundedCornerShape(18.dp), ambientColor = catColor.copy(alpha = 0.35f))
                            .clip(RoundedCornerShape(18.dp))
                            .background(
                                Brush.verticalGradient(
                                    listOf(LobbySurfaceHigh, LobbySurfaceCard, LobbyBgDeep)
                                )
                            )
                            .border(
                                width = 1.3.dp,
                                brush = Brush.verticalGradient(
                                    listOf(catColor.copy(alpha = 0.90f), catColor.copy(alpha = 0.28f))
                                ),
                                shape = RoundedCornerShape(18.dp)
                            )
                            .clickable {
                                openedCategory = cat
                                selectedWeapon = itemsInCat.firstOrNull() ?: WeaponType.AK47
                            }
                            .testTag("arsenal_cat_${cat.name.lowercase()}")
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(88.dp)
                                .padding(horizontal = 6.dp, vertical = 6.dp)
                                .clip(RoundedCornerShape(13.dp))
                                .background(
                                    Brush.radialGradient(
                                        listOf(catColor.copy(alpha = 0.28f), LobbySurface, LobbyBgDeep)
                                    )
                                )
                                .border(1.1.dp, catColor.copy(alpha = 0.65f), RoundedCornerShape(13.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                bitmap = PixelArtAssets.weaponFor(cat.iconWeapon, 3).right,
                                contentDescription = cat.persianLabel,
                                contentScale = ContentScale.Fit,
                                filterQuality = FilterQuality.None,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                            )
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(8.dp)
                                    .clip(RoundedCornerShape(7.dp))
                                    .background(LobbyBgDeep.copy(alpha = 0.85f))
                                    .border(0.8.dp, catColor.copy(alpha = 0.65f), RoundedCornerShape(7.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "$unlockedInCat/${itemsInCat.size}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = catColor,
                                    fontSize = 8.5.sp
                                )
                            }
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = cat.persianLabel,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = NesTextWhite,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = cat.persianSubtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = NesTextMuted,
                                fontSize = 8.2.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(LobbyBgDeep)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(ratio.coerceIn(0.08f, 1f))
                                        .fillMaxHeight()
                                        .clip(RoundedCornerShape(2.dp))
                                        .background(catColor)
                                )
                            }
                        }
                    }
                }
                if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
            }
        }
        return
    }

    val filtered = remember(activeCat) { WeaponType.entries.filter { it.loadoutCategory == activeCat } }
    val activeWeapon = if (selectedWeapon in filtered) selectedWeapon else (filtered.firstOrNull() ?: WeaponType.AK47)
    val activeCatColor = Color(activeCat.accentArgb)

    // Back to Categories Hub + Quick Icon Switcher Row
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .height(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(LobbySurfaceHigh)
                .border(1.dp, NesCyanDash.copy(alpha = 0.65f), RoundedCornerShape(12.dp))
                .clickable { openedCategory = null }
                .padding(horizontal = 10.dp)
                .testTag("arsenal_back_to_categories"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "دسته‌ها", tint = NesCyanDash, modifier = Modifier.size(16.dp))
            Text("دسته‌ها", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = NesCyanDash, fontSize = 10.sp)
        }

        weaponCategories.forEach { cat ->
            val isCur = cat == activeCat
            val cColor = Color(cat.accentArgb)
            Box(
                modifier = Modifier
                    .height(48.dp)
                    .width(56.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isCur) cColor.copy(alpha = 0.24f) else LobbyBgDeep)
                    .border(
                        width = if (isCur) 1.5.dp else 0.8.dp,
                        color = if (isCur) cColor else LobbyBorderCrisp,
                        shape = RoundedCornerShape(12.dp)
                    )
                    .clickable {
                        openedCategory = cat
                        selectedWeapon = WeaponType.entries.firstOrNull { it.loadoutCategory == cat } ?: WeaponType.AK47
                    }
                    .testTag("arsenal_quick_cat_${cat.name.lowercase()}"),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    bitmap = PixelArtAssets.weaponFor(cat.iconWeapon, 2).right,
                    contentDescription = cat.persianLabel,
                    contentScale = ContentScale.Fit,
                    filterQuality = FilterQuality.None,
                    alpha = if (isCur) 1f else 0.68f,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 6.dp, vertical = 6.dp)
                )
            }
        }
    }

    // Sleek Glass-Metal Weapon Inspect Card
    run {
        val unlocked = progression.isWeaponUnlocked(activeWeapon)
        val entry = progression.weaponEntry(activeWeapon)
        val spec = WeaponCatalog.specFor(activeWeapon)
        val rarColor = Color(entry.rarity.colorArgb)
        val cost = ProgressionSystem.weaponUpgradeCost(entry)
        val isMaxed = entry.level >= MAX_WEAPON_LEVEL && entry.rarity == WeaponRarity.MYTHIC
        val canUpgrade = unlocked && !isMaxed && progression.upgradeTokens >= cost
        val canBuyGold = !unlocked && progression.goldCoins >= activeWeapon.unlockGoldCost

        val dmgNow = spec.damageFor(entry.level, entry.rarity, progression.attackBonusPct())
        val magNow = spec.magCapacityForLevel(entry.level)
        val ratePerSec = if (spec.fireInterval > 0f) (1f / spec.fireInterval).coerceAtMost(12f) else 1f
        val nextLevel = (entry.level + 1).coerceAtMost(MAX_WEAPON_LEVEL)
        val dmgNext = if (entry.level < MAX_WEAPON_LEVEL) {
            spec.damageFor(nextLevel, entry.rarity, progression.attackBonusPct())
        } else dmgNow

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(12.dp, RoundedCornerShape(18.dp), ambientColor = rarColor.copy(alpha = 0.3f))
                .clip(RoundedCornerShape(18.dp))
                .background(Brush.verticalGradient(listOf(LobbySurfaceHigh, LobbySurfaceCard)))
                .border(1.3.dp, rarColor.copy(alpha = 0.72f), RoundedCornerShape(18.dp))
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 13.dp, vertical = 11.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = 114.dp, height = 66.dp)
                            .clip(RoundedCornerShape(13.dp))
                            .background(
                                Brush.radialGradient(
                                    listOf(rarColor.copy(alpha = if (unlocked) 0.30f else 0.10f), LobbySurface, LobbyBgDeep)
                                )
                            )
                            .border(1.2.dp, rarColor.copy(alpha = 0.78f), RoundedCornerShape(13.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            bitmap = PixelArtAssets.weaponFor(activeWeapon, entry.level).right,
                            contentDescription = activeWeapon.persianName,
                            contentScale = ContentScale.Fit,
                            filterQuality = FilterQuality.None,
                            alpha = if (unlocked) 1f else 0.42f,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 8.dp, vertical = 8.dp)
                        )
                    }

                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = activeWeapon.persianName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (unlocked) NesTextWhite else NesTextMuted,
                            fontSize = 14.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(rarColor.copy(alpha = 0.20f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "${entry.rarity.persianName} • Lv.${entry.level}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = rarColor,
                                    fontSize = 8.5.sp
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                for (lv in 1..MAX_WEAPON_LEVEL) {
                                    Box(
                                        modifier = Modifier
                                            .size(width = 10.dp, height = 4.dp)
                                            .clip(RoundedCornerShape(2.dp))
                                            .background(if (lv <= entry.level && unlocked) rarColor else LobbyBgDeep)
                                    )
                                }
                            }
                        }
                        Text(
                            text = if (unlocked) activeWeapon.persianDesc else "شرط: ${activeWeapon.unlockTaskDesc}",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (unlocked) NesTextMuted else NesGold,
                            fontSize = 8.8.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ArsenalStatBar(
                        label = "آسیب",
                        valueText = if (unlocked && entry.level < MAX_WEAPON_LEVEL && dmgNext > dmgNow) "$dmgNow→$dmgNext" else "$dmgNow",
                        ratio = (dmgNow / 14f).coerceIn(0.10f, 1f),
                        color = NesMarioRed,
                        modifier = Modifier.weight(1f)
                    )
                    ArsenalStatBar(
                        label = "خشاب",
                        valueText = "$magNow",
                        ratio = (magNow / 90f).coerceIn(0.10f, 1f),
                        color = NesCyanDash,
                        modifier = Modifier.weight(1f)
                    )
                    ArsenalStatBar(
                        label = "سرعت",
                        valueText = String.format("%.1f/s", ratePerSec),
                        ratio = (ratePerSec / 10f).coerceIn(0.10f, 1f),
                        color = NesGold,
                        modifier = Modifier.weight(1f)
                    )
                }

                if (unlocked) {
                    Button(
                        onClick = { onUpgradeWeapon(activeWeapon) },
                        enabled = canUpgrade,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isMaxed) NesGold else NesPipeGreen,
                            contentColor = LobbyBgDeep
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("upgrade_weapon_${activeWeapon.name.lowercase()}")
                    ) {
                        Text(
                            text = when {
                                isMaxed -> "حداکثر سطح و نایابی"
                                entry.level >= MAX_WEAPON_LEVEL -> "ارتقای نایابی ($cost توکن)"
                                else -> "ارتقا به سطح $nextLevel ($cost توکن)"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.5.sp
                        )
                    }
                } else {
                    Button(
                        onClick = { onUnlockWeaponWithGold(activeWeapon) },
                        enabled = canBuyGold,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NesGold,
                            contentColor = LobbyBgDeep
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("unlock_weapon_${activeWeapon.name.lowercase()}")
                    ) {
                        Icon(Icons.Filled.MonetizationOn, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "بازگشایی با ${activeWeapon.unlockGoldCost} طلا",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.5.sp
                        )
                    }
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.5.dp)
                    .background(Brush.horizontalGradient(listOf(rarColor, activeCatColor)))
            )
        }
    }

    // 2-Column Big Weapon Cards inside Selected Category
    Text(
        text = "${activeCat.persianLabel} (${filtered.size})",
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
        color = activeCatColor,
        fontSize = 11.5.sp,
        modifier = Modifier.padding(horizontal = 2.dp)
    )

    filtered.chunked(2).forEach { pair ->
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            pair.forEach { wt ->
                val isSelected = wt == activeWeapon
                val unlocked = progression.isWeaponUnlocked(wt)
                val entry = progression.weaponEntry(wt)
                val rarColor = Color(entry.rarity.colorArgb)

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            if (isSelected) Brush.verticalGradient(listOf(LobbySurfaceHigh, LobbySurfaceCard))
                            else Brush.verticalGradient(listOf(LobbySurfaceCard, LobbyBgDeep))
                        )
                        .border(
                            width = if (isSelected) 1.6.dp else 1.dp,
                            color = if (isSelected) rarColor else LobbyBorderCrisp,
                            shape = RoundedCornerShape(14.dp)
                        )
                        .clickable { selectedWeapon = wt }
                        .testTag("weapon_pick_${wt.name.lowercase()}")
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    Brush.radialGradient(
                                        listOf(rarColor.copy(alpha = if (unlocked) 0.24f else 0.08f), LobbySurface, LobbyBgDeep)
                                    )
                                )
                                .border(0.8.dp, rarColor.copy(alpha = if (unlocked) 0.45f else 0.20f), RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                bitmap = PixelArtAssets.weaponFor(wt, entry.level).right,
                                contentDescription = wt.persianName,
                                contentScale = ContentScale.Fit,
                                filterQuality = FilterQuality.None,
                                alpha = if (unlocked) 1f else 0.40f,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 8.dp, vertical = 6.dp)
                            )
                            if (!unlocked) {
                                Icon(
                                    Icons.Filled.Lock,
                                    contentDescription = "قفل",
                                    tint = NesGold,
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(4.dp)
                                        .size(13.dp)
                                )
                            }
                        }
                        Text(
                            text = wt.persianName,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = if (unlocked) NesTextWhite else NesTextMuted,
                            fontSize = 10.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (unlocked) "Lv.${entry.level} • ${entry.rarity.persianName}" else "${wt.unlockGoldCost} طلا",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (unlocked) rarColor else NesGold,
                            fontSize = 8.2.sp,
                            maxLines = 1
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.dp)
                            .background(if (unlocked) rarColor else rarColor.copy(alpha = 0.32f))
                    )
                }
            }
            if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun ArsenalStatBar(
    label: String,
    valueText: String,
    ratio: Float,
    color: Color,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = NesTextMuted, fontSize = 8.5.sp)
            Text(valueText, style = MaterialTheme.typography.labelSmall, color = color, fontSize = 8.5.sp, maxLines = 1)
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(LobbyBgDeep)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(ratio.coerceIn(0.06f, 1f))
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(color)
            )
        }
    }
}

@Composable
private fun SkillTreeSubTab(
    progression: PlayerProgressionProfile,
    onUpgradeSkill: (SkillNode) -> Unit,
    onResetProgression: () -> Unit
) {
    var selectedBranch by remember { mutableStateOf(SkillBranch.ATTACK) }
    Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        SkillBranch.entries.forEach { branch ->
            val active = selectedBranch == branch
            val bColor = Color(branch.colorArgb)
            Box(
                modifier = Modifier
                    .height(48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (active) LobbySurfaceHigh else LobbySurfaceCard)
                    .border(1.5.dp, if (active) bColor else LobbyBorderCrisp, RoundedCornerShape(10.dp))
                    .clickable { selectedBranch = branch }
                    .padding(horizontal = 12.dp)
                    .testTag("skill_branch_${branch.name.lowercase()}"),
                contentAlignment = Alignment.Center
            ) {
                Text(branch.persianName, style = MaterialTheme.typography.labelLarge, color = if (active) bColor else NesTextWhite, fontSize = 10.5.sp)
            }
        }
    }

    val branchColor = Color(selectedBranch.colorArgb)
    SkillNode.entries.filter { it.branch == selectedBranch }.forEach { node ->
        val rank = progression.skillRanks[node] ?: 0
        val maxed = rank >= node.maxRank
        val canBuy = !maxed && progression.skillPoints >= node.costPerRank
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(LobbySurfaceCard)
                .border(1.5.dp, if (rank > 0) branchColor else LobbyBorderCrisp, RoundedCornerShape(12.dp))
                .padding(10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                Text("${node.persianName} ($rank/${node.maxRank})", style = MaterialTheme.typography.labelLarge, color = if (maxed) NesGold else NesTextWhite, fontSize = 11.sp)
                Text(node.persianDesc, style = MaterialTheme.typography.labelSmall, color = NesTextMuted, fontSize = 9.sp)
            }
            Button(
                onClick = { onUpgradeSkill(node) },
                enabled = canBuy,
                colors = ButtonDefaults.buttonColors(containerColor = if (maxed) NesPipeGreen else branchColor, contentColor = LobbyBgDeep),
                modifier = Modifier.height(48.dp).testTag("skill_${node.name.lowercase()}")
            ) {
                Text(if (maxed) "کامل" else "ارتقا (${node.costPerRank})", style = MaterialTheme.typography.labelSmall, fontSize = 10.sp)
            }
        }
    }

    OutlinedButton(
        onClick = onResetProgression,
        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("skill_reset_button")
    ) {
        Icon(Icons.Filled.Refresh, contentDescription = null, tint = NesMarioRed, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text("بازنشانی پیشرفت و مهارت‌ها", style = MaterialTheme.typography.labelLarge, color = NesMarioRed)
    }
}

@Composable
private fun ElementsSubTab(
    hud: HudSnapshot,
    onSelectElement: (ElementType) -> Unit
) {
    SolidConsoleCard(backgroundColor = LobbySurface) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("اول: ${hud.primaryElement?.persianName ?: "ندارد"} • دوم: ${hud.secondaryElement?.persianName ?: "ندارد"}", style = MaterialTheme.typography.labelLarge, color = NesTextWhite, fontSize = 10.5.sp)
            hud.activeCombo?.let {
                Text("ترکیب: ${it.persianName}", style = MaterialTheme.typography.labelLarge, color = Color(it.colorArgb), fontSize = 10.5.sp)
            }
        }
    }

    ElementType.entries.chunked(2).forEach { pair ->
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            pair.forEach { elem ->
                val accent = Color(elem.colorArgb)
                val selected = hud.primaryElement == elem || hud.secondaryElement == elem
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
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (selected) LobbySurfaceHigh else LobbySurfaceCard)
                        .border(if (selected) 2.dp else 1.2.dp, accent, RoundedCornerShape(14.dp))
                        .clickable { onSelectElement(elem) }
                        .padding(10.dp)
                        .testTag("element_card_${elem.name.lowercase()}")
                ) {
                    Box(
                        modifier = Modifier.size(36.dp).clip(CircleShape).background(LobbyBgDeep).border(1.dp, accent, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(icon, contentDescription = elem.persianName, tint = accent, modifier = Modifier.size(20.dp))
                    }
                    Spacer(modifier = Modifier.height(5.dp))
                    Text(elem.persianName, style = MaterialTheme.typography.labelLarge, color = accent, fontSize = 12.sp)
                    Text(elem.persianDesc, style = MaterialTheme.typography.labelSmall, color = NesTextMuted, fontSize = 8.5.sp, textAlign = TextAlign.Center)
                    Text("آلتیمیت: ${elem.ultimateName}", style = MaterialTheme.typography.labelSmall, color = NesGold, fontSize = 8.5.sp, textAlign = TextAlign.Center)
                }
            }
        }
    }

    Text("۶ ترکیب دوعنصری:", style = MaterialTheme.typography.labelLarge, color = NesCyanDash, fontSize = 11.sp)
    ElementComboType.entries.chunked(2).forEach { pair ->
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            pair.forEach { combo ->
                val isActive = hud.activeCombo == combo
                val cAccent = Color(combo.colorArgb)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isActive) LobbySurfaceHigh else LobbySurfaceCard)
                        .border(1.dp, if (isActive) cAccent else LobbyBorderCrisp, RoundedCornerShape(10.dp))
                        .padding(9.dp)
                ) {
                    Text("${combo.e1.persianName} + ${combo.e2.persianName} = ${combo.persianName}", style = MaterialTheme.typography.labelLarge, color = cAccent, fontSize = 9.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(combo.persianDesc, style = MaterialTheme.typography.labelSmall, color = NesTextMuted, fontSize = 8.sp, maxLines = 2)
                }
            }
        }
    }
}

@Composable
private fun LobbyBagSubTab(inventory: Map<ItemType, Int>) {
    val entries = remember(inventory) { inventory.entries.filter { it.value > 0 } }
    if (entries.isEmpty()) {
        SolidConsoleCard(backgroundColor = LobbySurfaceCard) {
            Column(modifier = Modifier.fillMaxWidth().padding(vertical = 18.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Filled.Backpack, contentDescription = null, tint = NesGold, modifier = Modifier.size(34.dp))
                Text(
                    text = "کیف آیتم‌ها خالی است!\nتوتم احیا، معجون انرژی و قلب‌های ذخیره در حین مراحل اینجا قرار می‌گیرند.",
                    style = MaterialTheme.typography.labelSmall,
                    color = NesTextMuted,
                    textAlign = TextAlign.Center,
                    fontSize = 10.5.sp
                )
            }
        }
    } else {
        entries.forEach { (item, count) ->
            val info = EncyclopediaData.tutorialFor(item)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(LobbySurfaceCard)
                    .border(1.dp, LobbyBorderCrisp, RoundedCornerShape(12.dp))
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Image(bitmap = itemSpriteFor(item), contentDescription = info?.persianName ?: item.name, filterQuality = FilterQuality.None, modifier = Modifier.size(30.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("${info?.persianName ?: item.name} (×$count)", style = MaterialTheme.typography.labelLarge, color = NesGold, fontSize = 11.sp)
                    if (info != null) Text(info.functionDesc, style = MaterialTheme.typography.labelSmall, color = NesTextMuted, fontSize = 9.sp)
                }
            }
        }
    }
}

@Composable
fun LobbyCodexPage(seenTutorials: Set<ItemType>) {
    var tab by remember { mutableIntStateOf(0) }
    var bossFilter by remember { mutableIntStateOf(0) } // 0=all, 1=enemies, 2=bosses
    var selectedItem by remember { mutableStateOf<ItemType?>(null) }
    var selectedEnemyName by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        SegmentedPillBar(
            labels = listOf("آیتم‌ها (${EncyclopediaData.itemTutorials.size})", "دشمنان و باس‌ها (${EncyclopediaData.enemyEncyclopedia.size})"),
            selectedIndex = tab,
            onSelect = { tab = it },
            accent = NesCyanDash,
            tagPrefix = "encyclopedia_tab"
        )

        if (tab == 1) {
            SegmentedPillBar(
                labels = listOf("همه", "دشمنان", "باس‌ها"),
                selectedIndex = bossFilter,
                onSelect = { bossFilter = it },
                accent = NesGold,
                tagPrefix = "codex_enemy_filter"
            )
        }

        // Compact Pinned Inspector Bar (shows full details only for tapped entry!)
        if (tab == 0) {
            val activeInfo = selectedItem?.let { EncyclopediaData.tutorialFor(it) }
                ?: EncyclopediaData.itemTutorials.values.firstOrNull()
            if (activeInfo != null) {
                val rarCol = Color(activeInfo.rarity.colorArgb)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(LobbySurfaceHigh)
                        .border(1.2.dp, rarCol.copy(alpha = 0.75f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    horizontalArrangement = Arrangement.spacedBy(9.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        bitmap = itemSpriteFor(activeInfo.itemType),
                        contentDescription = activeInfo.persianName,
                        filterQuality = FilterQuality.None,
                        modifier = Modifier.size(30.dp)
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(
                            text = "${activeInfo.persianName} • ${activeInfo.rarity.persianName}",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(activeInfo.accentArgb),
                            fontSize = 11.sp,
                            maxLines = 1
                        )
                        Text(
                            text = activeInfo.functionDesc,
                            style = MaterialTheme.typography.labelSmall,
                            color = NesTextWhite,
                            fontSize = 9.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "مدت: ${activeInfo.durationText} • ${activeInfo.strengthsText}",
                            style = MaterialTheme.typography.labelSmall,
                            color = NesTextMuted,
                            fontSize = 8.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        } else {
            val list = EncyclopediaData.enemyEncyclopedia.filter {
                when (bossFilter) {
                    1 -> !it.isBoss
                    2 -> it.isBoss
                    else -> true
                }
            }
            val activeEnemy = list.firstOrNull { it.persianName == selectedEnemyName } ?: list.firstOrNull()
            if (activeEnemy != null) {
                val col = Color(activeEnemy.accentArgb)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(LobbySurfaceHigh)
                        .border(1.2.dp, col.copy(alpha = 0.75f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(activeEnemy.persianName, style = MaterialTheme.typography.labelLarge, color = col, fontSize = 11.sp)
                        Text(
                            if (activeEnemy.isBoss) "باس • ${activeEnemy.category}" else activeEnemy.category,
                            style = MaterialTheme.typography.labelSmall,
                            color = NesGold,
                            fontSize = 8.5.sp
                        )
                    }
                    Text(activeEnemy.behaviorDesc, style = MaterialTheme.typography.labelSmall, color = NesTextWhite, fontSize = 9.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Text("نقطه ضعف: ${activeEnemy.weaknessText}", style = MaterialTheme.typography.labelSmall, color = NesCyanDash, fontSize = 8.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }

        // Ultra-compact Grid (3-column items, 2-column enemies)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (tab == 0) {
                EncyclopediaData.itemTutorials.values.toList().chunked(3).forEach { rowItems ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        rowItems.forEach { info ->
                            val seen = info.itemType in seenTutorials
                            val isSel = selectedItem == info.itemType
                            val rarCol = Color(info.rarity.colorArgb)
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isSel) LobbySurfaceHigh else LobbySurfaceCard)
                                    .border(if (isSel) 1.6.dp else 1.dp, if (isSel) rarCol else rarCol.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                                    .clickable { selectedItem = info.itemType }
                                    .padding(horizontal = 5.dp, vertical = 6.dp),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Image(
                                    bitmap = itemSpriteFor(info.itemType),
                                    contentDescription = info.persianName,
                                    filterQuality = FilterQuality.None,
                                    modifier = Modifier.size(24.dp)
                                )
                                Text(
                                    text = info.persianName,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (seen) Color(info.accentArgb) else NesTextWhite,
                                    fontSize = 8.5.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = if (seen) "✓ دیده‌شده" else info.rarity.persianName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (seen) NesPipeGreen else rarCol,
                                    fontSize = 7.5.sp,
                                    maxLines = 1
                                )
                            }
                        }
                        repeat(3 - rowItems.size) { Spacer(modifier = Modifier.weight(1f)) }
                    }
                }
            } else {
                val filtered = EncyclopediaData.enemyEncyclopedia.filter {
                    when (bossFilter) {
                        1 -> !it.isBoss
                        2 -> it.isBoss
                        else -> true
                    }
                }
                filtered.chunked(2).forEach { pair ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        pair.forEach { e ->
                            val col = Color(e.accentArgb)
                            val isSel = selectedEnemyName == e.persianName
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isSel) LobbySurfaceHigh else LobbySurfaceCard)
                                    .border(if (isSel) 1.6.dp else 1.dp, col.copy(alpha = if (isSel) 0.9f else 0.45f), RoundedCornerShape(10.dp))
                                    .clickable { selectedEnemyName = e.persianName }
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text(e.persianName, style = MaterialTheme.typography.labelLarge, color = col, fontSize = 9.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                                    if (e.isBoss) {
                                        Text("باس", style = MaterialTheme.typography.labelSmall, color = NesGold, fontSize = 7.5.sp)
                                    }
                                }
                                Text(e.weaknessText, style = MaterialTheme.typography.labelSmall, color = NesTextMuted, fontSize = 7.8.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                        if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}

@Composable
fun LobbySettingsPage(
    settings: GameSettings,
    deviceMaxRefreshHz: Int,
    onUpdateSettings: (GameSettings) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SolidConsoleCard {
            UiModeSelectorSection(
                selectedMode = settings.uiExperienceMode,
                onSelectMode = { mode -> onUpdateSettings(settings.copy(uiExperienceMode = mode)) }
            )
            Spacer(modifier = Modifier.height(10.dp))
            FpsSelectorSection(
                selectedFps = settings.fpsTarget,
                deviceMaxRefreshHz = deviceMaxRefreshHz,
                onSelectFps = { fps -> onUpdateSettings(settings.copy(fpsTarget = fps)) }
            )
        }

        SolidConsoleCard {
            Text(stringResource(R.string.options_control_style), style = MaterialTheme.typography.titleMedium, color = NesGold, fontSize = 13.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LobbyControlStyleCard(
                    label = stringResource(R.string.options_classic_arcade),
                    selected = settings.controlStyle == ControlStyle.CLASSIC_ARCADE,
                    onClick = { onUpdateSettings(settings.copy(controlStyle = ControlStyle.CLASSIC_ARCADE)) },
                    modifier = Modifier.weight(1f).testTag("opt_classic_arcade")
                )
                LobbyControlStyleCard(
                    label = stringResource(R.string.options_joystick),
                    selected = settings.controlStyle == ControlStyle.JOYSTICK,
                    onClick = { onUpdateSettings(settings.copy(controlStyle = ControlStyle.JOYSTICK)) },
                    modifier = Modifier.weight(1f).testTag("opt_joystick")
                )
                LobbyControlStyleCard(
                    label = stringResource(R.string.options_dpad),
                    selected = settings.controlStyle == ControlStyle.DPAD,
                    onClick = { onUpdateSettings(settings.copy(controlStyle = ControlStyle.DPAD)) },
                    modifier = Modifier.weight(1f).testTag("opt_dpad")
                )
            }
        }

        SolidConsoleCard(paddingVertical = 8.dp) {
            Text("گیم‌پلی و جلوه‌ها", style = MaterialTheme.typography.titleMedium, color = NesCyanDash, fontSize = 12.sp)
            Spacer(modifier = Modifier.height(6.dp))
            val toggles = listOf(
                Triple(stringResource(R.string.options_classic_no_hp), settings.classicNoHpMode, "opt_classic_no_hp") to { v: Boolean -> onUpdateSettings(settings.copy(classicNoHpMode = v)) },
                Triple(stringResource(R.string.options_unexpected_events), settings.unexpectedEventsEnabled, "opt_unexpected_events") to { v: Boolean -> onUpdateSettings(settings.copy(unexpectedEventsEnabled = v)) },
                Triple(stringResource(R.string.options_double_jump), settings.doubleJumpEnabled, "opt_double_jump") to { v: Boolean -> onUpdateSettings(settings.copy(doubleJumpEnabled = v)) },
                Triple(stringResource(R.string.options_magnet), settings.coinMagnetEnabled, "opt_magnet") to { v: Boolean -> onUpdateSettings(settings.copy(coinMagnetEnabled = v)) },
                Triple(stringResource(R.string.options_shake), settings.screenShakeEnabled, "opt_shake") to { v: Boolean -> onUpdateSettings(settings.copy(screenShakeEnabled = v)) },
                Triple(stringResource(R.string.options_dmg_numbers), settings.damageNumbersEnabled, "opt_dmg_numbers") to { v: Boolean -> onUpdateSettings(settings.copy(damageNumbersEnabled = v)) },
                Triple(stringResource(R.string.options_weather), settings.weatherEnabled, "opt_weather") to { v: Boolean -> onUpdateSettings(settings.copy(weatherEnabled = v)) },
                Triple(stringResource(R.string.options_companion), settings.aiCompanionEnabled, "opt_companion") to { v: Boolean -> onUpdateSettings(settings.copy(aiCompanionEnabled = v)) },
                Triple(stringResource(R.string.options_haptic), settings.hapticEnabled, "opt_haptic") to { v: Boolean -> onUpdateSettings(settings.copy(hapticEnabled = v)) }
            )
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                toggles.chunked(2).forEach { pair ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        pair.forEach { (meta, onToggle) ->
                            val (label, checked, tag) = meta
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (checked) NesPipeGreen.copy(alpha = 0.16f) else LobbyBgDeep)
                                    .border(1.dp, if (checked) NesPipeGreen.copy(alpha = 0.7f) else LobbyBorderCrisp, RoundedCornerShape(10.dp))
                                    .clickable { onToggle(!checked) }
                                    .padding(horizontal = 8.dp)
                                    .testTag(tag),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (checked) NesTextWhite else NesTextMuted,
                                    fontSize = 8.8.sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(if (checked) NesPipeGreen else Color(0xFF475569))
                                )
                            }
                        }
                        if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        SolidConsoleCard {
            Text("صدا و دوبله فارسی", style = MaterialTheme.typography.titleMedium, color = NesPipeGreen, fontSize = 13.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                LobbySwitchRow(stringResource(R.string.options_music), settings.musicEnabled, { onUpdateSettings(settings.copy(musicEnabled = it)) }, "opt_music")
                LobbySwitchRow(stringResource(R.string.options_sfx), settings.sfxEnabled, { onUpdateSettings(settings.copy(sfxEnabled = it)) }, "opt_sfx")
                LobbySwitchRow(stringResource(R.string.options_tts), settings.ttsEnabled, { onUpdateSettings(settings.copy(ttsEnabled = it)) }, "opt_tts")
                LobbyVolumeSlider("بلندی موسیقی (${(settings.musicVolume * 100).toInt()}%)", settings.musicVolume, { onUpdateSettings(settings.copy(musicVolume = it)) }, "slider_music_volume")
                LobbyVolumeSlider("بلندی افکت صوتی (${(settings.sfxVolume * 100).toInt()}%)", settings.sfxVolume, { onUpdateSettings(settings.copy(sfxVolume = it)) }, "slider_sfx_volume")
                LobbyVolumeSlider("بلندی دوبله فارسی (${(settings.voiceVolume * 100).toInt()}%)", settings.voiceVolume, { onUpdateSettings(settings.copy(voiceVolume = it)) }, "slider_voice_volume")
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun LobbyControlStyleCard(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(50.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) LobbySurfaceHigh else LobbyBgDeep)
            .border(if (selected) 2.dp else 1.dp, if (selected) NesCyanDash else LobbyBorderCrisp, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(label, style = MaterialTheme.typography.labelLarge, color = if (selected) NesCyanDash else NesTextWhite, fontSize = 9.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
    }
}

@Composable
private fun LobbySwitchRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(LobbyBgDeep)
            .padding(horizontal = 12.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.labelLarge, color = NesTextWhite, fontSize = 11.5.sp, modifier = Modifier.weight(1f))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = NesTextWhite, checkedTrackColor = NesPipeGreen),
            modifier = Modifier.testTag(testTag)
        )
    }
}

@Composable
private fun LobbyVolumeSlider(
    label: String,
    value: Float,
    onValueChange: (Float) -> Unit,
    testTag: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(LobbyBgDeep)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = NesTextWhite, fontSize = 10.sp)
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = 0f..1f,
            colors = SliderDefaults.colors(thumbColor = NesCyanDash, activeTrackColor = NesPipeGreen, inactiveTrackColor = NesConsoleBezel),
            modifier = Modifier.testTag(testTag)
        )
    }
}
