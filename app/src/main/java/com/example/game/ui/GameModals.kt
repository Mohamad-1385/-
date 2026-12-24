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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Cyclone
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.PauseCircle
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.model.ArmorStyle
import com.example.game.model.CapeStyle
import com.example.game.model.CustomCharacterConfig
import com.example.game.model.CustomColorTheme
import com.example.game.model.CustomLabWeapon
import com.example.game.model.FaceStyle
import com.example.game.model.GloveStyle
import com.example.game.model.HairColor
import com.example.game.model.HairStyle
import com.example.game.model.HatStyle
import com.example.game.model.MAX_WALLET_GOLD
import com.example.game.model.MAX_WEAPON_LEVEL
import com.example.game.model.MagicType
import com.example.game.model.MaskStyle
import com.example.game.model.OutfitStyle
import com.example.game.model.PlayableCharacter
import com.example.game.model.SavedAppearanceProfile
import com.example.game.model.ShoeStyle
import com.example.game.model.StageGradeStats
import com.example.game.model.WeaponCatalog
import com.example.game.model.WeaponLoadoutCategory
import com.example.game.model.WeaponRarity
import com.example.game.model.WeaponType
import com.example.game.model.loadoutCategory
import com.example.game.sprites.PixelArtAssets
import com.example.ui.theme.LobbyBgDeep
import com.example.ui.theme.LobbyBorderCrisp
import com.example.ui.theme.LobbyDockSurface
import com.example.ui.theme.LobbySurface
import com.example.ui.theme.LobbySurfaceCard
import com.example.ui.theme.LobbySurfaceHigh
import com.example.ui.theme.NesConsoleBezel
import com.example.ui.theme.NesConsoleDark
import com.example.ui.theme.NesConsolePanel
import com.example.ui.theme.NesCyanDash
import com.example.ui.theme.NesGold
import com.example.ui.theme.NesMarioRed
import com.example.ui.theme.NesPipeGreen
import com.example.ui.theme.NesTextMuted
import com.example.ui.theme.NesTextWhite
import com.example.ui.theme.PixelFontFamily

@Composable
fun WeaponSelectOverlay(
    currentLevel: Int,
    mushroomStreak: Int,
    hasSword: Boolean,
    infiniteAmmo: Boolean = true,
    unlockedWeapons: Set<WeaponType> = WeaponType.entries.toSet(),
    goldCoins: Int = 0,
    customWeapons: List<CustomLabWeapon> = emptyList(),
    equippedLabWeaponId: String? = null,
    onSelectLabWeapon: (String) -> Unit = {},
    onUnlockWeaponWithGold: (WeaponType) -> Unit = {},
    onSelectWeapon: (WeaponType) -> Unit
) {
    val displayLevel = currentLevel.coerceIn(1, MAX_WEAPON_LEVEL)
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
    // null = SFG2-style big visual category grid (picture of AK-47, picture of Sniper, picture of MP5, etc.)
    var openedCategory by remember { mutableStateOf<WeaponLoadoutCategory?>(null) }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xE0040812)),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .padding(horizontal = 12.dp, vertical = 10.dp)
                    .widthIn(max = 520.dp)
                    .heightIn(max = 490.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.verticalGradient(listOf(Color(0xFF162544), Color(0xFF0B1326)))
                    )
                    .border(
                        width = 1.4.dp,
                        brush = Brush.verticalGradient(
                            listOf(NesCyanDash.copy(alpha = 0.85f), LobbyBorderCrisp, NesGold.copy(alpha = 0.5f))
                        ),
                        shape = RoundedCornerShape(22.dp)
                    )
                    .padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Header with optional Back-to-Categories button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val activeCat = openedCategory
                    if (activeCat != null) {
                        Row(
                            modifier = Modifier
                                .height(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(LobbySurfaceHigh)
                                .border(1.dp, Color(activeCat.accentArgb).copy(alpha = 0.7f), RoundedCornerShape(12.dp))
                                .clickable { openedCategory = null }
                                .padding(horizontal = 10.dp)
                                .testTag("weapon_modal_back_categories"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "بازگشت", tint = Color(activeCat.accentArgb), modifier = Modifier.size(16.dp))
                            Text(
                                text = activeCat.persianLabel,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = NesTextWhite,
                                fontSize = 11.5.sp
                            )
                        }
                    } else {
                        Text(
                            text = stringResource(R.string.weapon_menu_title),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = NesGold,
                            fontSize = 14.sp
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(9.dp))
                                .background(LobbyBgDeep)
                                .border(1.dp, NesGold.copy(alpha = 0.55f), RoundedCornerShape(9.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Filled.MonetizationOn, contentDescription = null, tint = NesGold, modifier = Modifier.size(12.dp))
                            Text(
                                text = "$goldCoins",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = NesGold,
                                fontSize = 9.5.sp
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(9.dp))
                                .background(LobbyBgDeep)
                                .border(1.dp, NesCyanDash.copy(alpha = 0.65f), RoundedCornerShape(9.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "Lv.$displayLevel",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = NesCyanDash,
                                fontSize = 9.5.sp
                            )
                        }
                    }
                }

                // Custom Lab Weapons Quick Strip (Always 1-tap away at the top!)
                if (openedCategory == null && customWeapons.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        customWeapons.reversed().forEach { cw ->
                            val isActive = equippedLabWeaponId == cw.id
                            val accent = Color(cw.glowColorArgb)
                            Column(
                                modifier = Modifier
                                    .widthIn(min = 136.dp, max = 168.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isActive) Color(0xFF0E2A30) else LobbyBgDeep)
                                    .border(
                                        width = if (isActive) 1.6.dp else 1.dp,
                                        color = if (isActive) Color(0xFF2DD4BF) else accent.copy(alpha = 0.65f),
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .clickable { onSelectLabWeapon(cw.id) }
                                    .testTag("weapon_modal_lab_${cw.id}")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .padding(horizontal = 7.dp, vertical = 5.dp)
                                ) {
                                    Box(modifier = Modifier.width(44.dp)) {
                                        LabWeaponPreviewBox(weapon = cw, height = 30.dp)
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = cw.name,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isActive) Color(0xFF5EEAD4) else NesTextWhite,
                                            fontSize = 9.5.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = if (isActive) "فعال • ${cw.effectiveDamage}" else "آزمایشگاه • ${cw.effectiveDamage}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = accent,
                                            fontSize = 8.sp,
                                            maxLines = 1
                                        )
                                    }
                                }
                                Box(modifier = Modifier.fillMaxWidth().height(2.5.dp).background(accent))
                            }
                        }
                    }
                }

                val currentCat = openedCategory
                if (currentCat == null) {
                    // SFG2-Style Big Visual Weapon Category Cards (Real weapon silhouettes!)
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        weaponCategories.chunked(2).forEach { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                pair.forEach { cat ->
                                    val catColor = Color(cat.accentArgb)
                                    val itemsInCat = WeaponType.entries.filter { it.loadoutCategory == cat }
                                    val unlockedCount = itemsInCat.count { it.isFreeStarter || it in unlockedWeapons }

                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(
                                                Brush.verticalGradient(listOf(LobbySurfaceHigh, LobbySurfaceCard, LobbyBgDeep))
                                            )
                                            .border(
                                                width = 1.3.dp,
                                                brush = Brush.verticalGradient(
                                                    listOf(catColor.copy(alpha = 0.9f), catColor.copy(alpha = 0.3f))
                                                ),
                                                shape = RoundedCornerShape(16.dp)
                                            )
                                            .clickable { openedCategory = cat }
                                            .testTag("weapon_modal_cat_${cat.name.lowercase()}")
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(72.dp)
                                                .padding(horizontal = 6.dp, vertical = 5.dp)
                                                .clip(RoundedCornerShape(11.dp))
                                                .background(
                                                    Brush.radialGradient(listOf(catColor.copy(alpha = 0.28f), LobbySurface, LobbyBgDeep))
                                                )
                                                .border(1.dp, catColor.copy(alpha = 0.62f), RoundedCornerShape(11.dp)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Image(
                                                bitmap = PixelArtAssets.weaponFor(cat.iconWeapon, displayLevel).right,
                                                contentDescription = cat.persianLabel,
                                                contentScale = ContentScale.Fit,
                                                filterQuality = FilterQuality.None,
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .padding(horizontal = 8.dp, vertical = 6.dp)
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .align(Alignment.TopStart)
                                                    .padding(6.dp)
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(LobbyBgDeep.copy(alpha = 0.85f))
                                                    .padding(horizontal = 5.dp, vertical = 1.dp)
                                            ) {
                                                Text(
                                                    text = "$unlockedCount/${itemsInCat.size}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = catColor,
                                                    fontSize = 8.sp
                                                )
                                            }
                                        }
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 8.dp, vertical = 6.dp)
                                        ) {
                                            Text(
                                                text = cat.persianLabel,
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = NesTextWhite,
                                                fontSize = 11.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = cat.persianSubtitle,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = NesTextMuted,
                                                fontSize = 7.6.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(3.dp)
                                                .background(catColor)
                                        )
                                    }
                                }
                                if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                } else {
                    // SFG2 Drill-Down: Large Clear Weapon Cards for the Chosen Category
                    val categoryWeapons = remember(currentCat) {
                        WeaponType.entries.filter { it.loadoutCategory == currentCat }
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        categoryWeapons.chunked(2).forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowItems.forEach { weapon ->
                                    val unlocked = weapon.isFreeStarter || weapon in unlockedWeapons
                                    val rarityColor = Color(weapon.baseRarity.colorArgb)
                                    val spec = WeaponCatalog.specFor(weapon)
                                    val dmg = spec.damageFor(displayLevel, weapon.baseRarity, 0f)
                                    val canBuyGold = !unlocked && goldCoins >= weapon.unlockGoldCost

                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(
                                                if (unlocked) Brush.verticalGradient(listOf(LobbySurfaceHigh, LobbySurfaceCard))
                                                else Brush.verticalGradient(listOf(LobbySurface, LobbyBgDeep))
                                            )
                                            .border(
                                                width = 1.2.dp,
                                                color = if (unlocked) rarityColor.copy(alpha = 0.72f) else LobbyBorderCrisp,
                                                shape = RoundedCornerShape(14.dp)
                                            )
                                            .clickable(enabled = unlocked || canBuyGold) {
                                                if (unlocked) onSelectWeapon(weapon) else onUnlockWeaponWithGold(weapon)
                                            }
                                            .testTag("weapon_card_${weapon.name.lowercase()}")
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
                                                            listOf(rarityColor.copy(alpha = if (unlocked) 0.24f else 0.08f), LobbySurface, LobbyBgDeep)
                                                        )
                                                    )
                                                    .border(0.8.dp, rarityColor.copy(alpha = if (unlocked) 0.48f else 0.22f), RoundedCornerShape(10.dp)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Image(
                                                    bitmap = PixelArtAssets.weaponFor(weapon, displayLevel).right,
                                                    contentDescription = weapon.persianName,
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
                                                text = weapon.persianName,
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = if (unlocked) NesTextWhite else NesTextMuted,
                                                fontSize = 10.5.sp,
                                                textAlign = TextAlign.Center,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(7.dp))
                                                    .background(
                                                        when {
                                                            unlocked -> rarityColor.copy(alpha = 0.20f)
                                                            canBuyGold -> NesGold
                                                            else -> LobbySurfaceHigh
                                                        }
                                                    )
                                                    .padding(vertical = 3.dp, horizontal = 6.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = if (unlocked) {
                                                        if (infiniteAmmo) "دمیج $dmg • تجهیز" else "دمیج $dmg • تیر ${weapon.nightmareBaseAmmo}"
                                                    } else {
                                                        "خرید ${weapon.unlockGoldCost} طلا"
                                                    },
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = when {
                                                        unlocked -> rarityColor
                                                        canBuyGold -> LobbyBgDeep
                                                        else -> NesTextMuted
                                                    },
                                                    fontSize = 8.5.sp,
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(3.dp)
                                                .background(if (unlocked) rarityColor else rarityColor.copy(alpha = 0.35f))
                                        )
                                    }
                                }
                                if (rowItems.size == 1) Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }

                // Compact Bottom Status Strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (hasSword) Color(0x280EA5E9) else Color(0x550F172A))
                        .border(1.dp, if (hasSword) NesCyanDash.copy(alpha = 0.65f) else LobbyBorderCrisp, RoundedCornerShape(10.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (hasSword) "شمشیر ویژه فعال است" else "قارچ بدون ضربه: $mushroomStreak/۳",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (hasSword) NesCyanDash else NesGold,
                        fontSize = 9.sp
                    )
                    Text(
                        text = if (infiniteAmmo) "مهمات بی‌نهایت" else "تیر محدود",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (infiniteAmmo) NesPipeGreen else Color(0xFFFCA5A5),
                        fontSize = 9.sp
                    )
                }
            }
        }
    }
}

@Composable
fun MagicSelectOverlay(
    onSelectMagic: (MagicType) -> Unit
) {
    val availableMagics = remember { MagicType.entries.filter { it != MagicType.NONE } }
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xE0020617)),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .padding(10.dp)
                    .widthIn(max = 480.dp)
                    .heightIn(max = 560.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.verticalGradient(listOf(LobbySurfaceCard, LobbyDockSurface))
                    )
                    .border(1.8.dp, Color(0xFFFB923C), RoundedCornerShape(22.dp))
                    .padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = stringResource(R.string.magic_menu_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFFB923C),
                    fontSize = 14.5.sp
                )
                Text(
                    text = stringResource(R.string.magic_menu_subtitle),
                    style = MaterialTheme.typography.labelSmall,
                    color = NesTextMuted,
                    textAlign = TextAlign.Center,
                    fontSize = 10.sp
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val magicPairs = availableMagics.chunked(2)
                    magicPairs.forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            pair.forEach { magic ->
                                val accent = Color(magic.colorArgb)
                                val icon = when (magic) {
                                    MagicType.LIGHTNING -> Icons.Filled.Bolt
                                    MagicType.ICE -> Icons.Filled.AcUnit
                                    MagicType.FIRE -> Icons.Filled.LocalFireDepartment
                                    MagicType.WIND -> Icons.Filled.Air
                                    MagicType.EARTHQUAKE -> Icons.Filled.Vibration
                                    MagicType.SHADOW_CLONE -> Icons.Filled.Groups
                                    MagicType.GRAVITY_VORTEX -> Icons.Filled.Cyclone
                                    MagicType.ORBIT_BLADES -> Icons.Filled.AutoAwesome
                                    MagicType.METEOR_SHOWER -> Icons.Filled.Whatshot
                                    MagicType.CHRONO_FREEZE -> Icons.Filled.PauseCircle
                                    MagicType.CHAIN_JUDGMENT -> Icons.Filled.ElectricBolt
                                    MagicType.CRYSTAL_AEGIS -> Icons.Filled.Shield
                                    MagicType.NONE -> Icons.Filled.AutoAwesome
                                }
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(LobbyBgDeep)
                                        .border(1.5.dp, accent.copy(alpha = 0.85f), RoundedCornerShape(14.dp))
                                        .clickable { onSelectMagic(magic) }
                                        .padding(horizontal = 8.dp, vertical = 10.dp)
                                        .testTag("magic_card_${magic.name.lowercase()}")
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(
                                                Brush.radialGradient(
                                                    listOf(accent.copy(alpha = 0.35f), accent.copy(alpha = 0.1f))
                                                )
                                            )
                                            .border(1.2.dp, accent, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = magic.persianName,
                                            tint = accent,
                                            modifier = Modifier.size(21.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = magic.persianName,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = accent,
                                        fontSize = 11.sp,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = magic.persianDesc,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = NesTextMuted,
                                        fontSize = 8.5.sp,
                                        textAlign = TextAlign.Center,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StageClearGradeOverlay(
    stats: StageGradeStats,
    isFinalStage: Boolean,
    onContinue: () -> Unit
) {
    val gradeAccent = when (stats.grade) {
        "S" -> NesGold
        "A" -> NesCyanDash
        else -> NesPipeGreen
    }
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(listOf(Color(0xE6090D16), Color(0xE61E1B4B), Color(0xE6090D16)))
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .widthIn(max = 400.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(NesConsolePanel)
                    .border(2.dp, gradeAccent, RoundedCornerShape(18.dp))
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "مرحله ${stats.world}-${stats.stage} فتح شد!",
                    style = MaterialTheme.typography.titleMedium,
                    color = NesTextWhite,
                    fontSize = 15.sp
                )

                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(gradeAccent.copy(alpha = 0.2f))
                        .border(3.dp, gradeAccent, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stats.grade,
                        fontFamily = PixelFontFamily,
                        color = gradeAccent,
                        fontSize = 28.sp,
                        modifier = Modifier.testTag("stage_clear_grade_letter")
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(NesConsoleDark)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    GradeStatRow("امتیاز مرحله", "${stats.stageScore}", NesGold)
                    GradeStatRow("پاداش زمان باقی‌مانده", "+${stats.timeBonus}", NesCyanDash)
                    GradeStatRow("تجربه دریافتی (XP)", "+${stats.xpEarned} XP", Color(0xFFA78BFA))
                    GradeStatRow("بیشترین کمبو", "×${stats.maxCombo}", Color(0xFFFB923C))
                    GradeStatRow("دشمنان شکست‌خورده", "${stats.enemiesDefeated}", NesPipeGreen)
                    GradeStatRow(
                        "سلامت قهرمان",
                        if (!stats.tookDamage) "بدون ضربه! (عالی)" else "ضربه خورده",
                        if (!stats.tookDamage) NesGold else NesMarioRed
                    )
                }

                Button(
                    onClick = onContinue,
                    colors = ButtonDefaults.buttonColors(containerColor = NesPipeGreen, contentColor = NesTextWhite),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("stage_clear_continue_button")
                ) {
                    Text(
                        text = if (isFinalStage) "مشاهده نتیجه نهایی" else stringResource(R.string.stage_clear_continue),
                        style = MaterialTheme.typography.titleMedium,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun GradeStatRow(label: String, value: String, valueColor: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = NesTextMuted,
            fontSize = 10.sp
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge,
            color = valueColor,
            fontSize = 11.sp
        )
    }
}

@Composable
fun CustomCharacterDialog(
    initialConfig: CustomCharacterConfig,
    savedProfiles: List<SavedAppearanceProfile> = emptyList(),
    onSave: (CustomCharacterConfig) -> Unit,
    onSaveProfile: (String, CustomCharacterConfig) -> Unit = { _, _ -> },
    onDeleteProfile: (String) -> Unit = {},
    onClose: () -> Unit
) {
    var draft by remember(initialConfig) { mutableStateOf(initialConfig) }
    var profileName by remember { mutableStateOf("") }
    val previewSet = remember(draft) {
        PixelArtAssets.forCharacter(PlayableCharacter.CUSTOM, draft)
    }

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
                    .widthIn(max = 450.dp)
                    .heightIn(max = 540.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(NesConsolePanel)
                    .border(2.dp, NesGold, RoundedCornerShape(16.dp))
                    .clickable(enabled = false) {}
                    .padding(14.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(R.string.custom_char_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = NesGold,
                        fontSize = 14.sp
                    )
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(NesConsoleDark)
                            .border(1.dp, NesCyanDash, RoundedCornerShape(10.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Image(
                            bitmap = previewSet.smallIdle.right,
                            contentDescription = null,
                            filterQuality = FilterQuality.None,
                            modifier = Modifier.size(26.dp)
                        )
                        Image(
                            bitmap = previewSet.bigIdle.right,
                            contentDescription = null,
                            filterQuality = FilterQuality.None,
                            modifier = Modifier.size(width = 24.dp, height = 44.dp)
                        )
                    }
                }

                CreatorSectionLabel("پروفایل‌های ظاهری ذخیره‌شده (${savedProfiles.size}/۸)")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    androidx.compose.material3.OutlinedTextField(
                        value = profileName,
                        onValueChange = { profileName = it.take(20) },
                        singleLine = true,
                        placeholder = { Text("نام استایل جدید...", fontSize = 10.sp, color = NesTextMuted) },
                        modifier = Modifier.weight(1f).testTag("profile_name_input")
                    )
                    Button(
                        onClick = {
                            onSaveProfile(profileName.ifBlank { "استایل ${savedProfiles.size + 1}" }, draft)
                            profileName = ""
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NesCyanDash, contentColor = Color.Black),
                        modifier = Modifier.height(48.dp).testTag("profile_save_button")
                    ) {
                        Text("ذخیره", style = MaterialTheme.typography.labelSmall, fontSize = 10.sp)
                    }
                }
                if (savedProfiles.isNotEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        savedProfiles.forEach { prof ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(NesConsoleDark)
                                    .border(1.dp, NesGold.copy(alpha = 0.7f), RoundedCornerShape(8.dp))
                                    .clickable { draft = prof.config }
                                    .padding(horizontal = 8.dp)
                                    .testTag("profile_apply_${prof.id}")
                            ) {
                                Text(prof.name, style = MaterialTheme.typography.labelSmall, color = NesGold, fontSize = 9.5.sp)
                                Text(
                                    text = "✕",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NesMarioRed,
                                    fontSize = 11.sp,
                                    modifier = Modifier
                                        .clickable { onDeleteProfile(prof.id) }
                                        .padding(horizontal = 4.dp, vertical = 2.dp)
                                        .testTag("profile_delete_${prof.id}")
                                )
                            }
                        }
                    }
                }

                CreatorSectionLabel(stringResource(R.string.custom_hair_style))
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    HairStyle.entries.forEach { hs ->
                        CreatorChip(
                            label = hs.persianName,
                            selected = draft.hairStyle == hs,
                            accent = NesCyanDash,
                            onClick = { draft = draft.copy(hairStyle = hs) },
                            tag = "hair_${hs.name.lowercase()}"
                        )
                    }
                }

                CreatorSectionLabel(stringResource(R.string.custom_hair_color))
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    HairColor.entries.forEach { hc ->
                        CreatorChip(
                            label = hc.persianName,
                            selected = draft.hairColor == hc,
                            accent = Color(hc.argb),
                            onClick = { draft = draft.copy(hairColor = hc) },
                            tag = "hair_color_${hc.name.lowercase()}"
                        )
                    }
                }

                CreatorSectionLabel(stringResource(R.string.custom_outfit_style))
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    OutfitStyle.entries.forEach { os ->
                        CreatorChip(
                            label = os.persianName,
                            selected = draft.outfitStyle == os,
                            accent = Color(os.primaryArgb),
                            onClick = { draft = draft.copy(outfitStyle = os) },
                            tag = "outfit_${os.name.lowercase()}"
                        )
                    }
                }

                CreatorSectionLabel(stringResource(R.string.custom_face_style))
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FaceStyle.entries.forEach { fs ->
                        CreatorChip(
                            label = fs.persianName,
                            selected = draft.faceStyle == fs,
                            accent = NesGold,
                            onClick = { draft = draft.copy(faceStyle = fs) },
                            tag = "face_${fs.name.lowercase()}"
                        )
                    }
                }

                CreatorSectionLabel("کلاه و تاج")
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    HatStyle.entries.forEach { hat ->
                        CreatorChip(
                            label = hat.persianName,
                            selected = draft.hatStyle == hat,
                            accent = NesGold,
                            onClick = { draft = draft.copy(hatStyle = hat) },
                            tag = "hat_${hat.name.lowercase()}"
                        )
                    }
                }

                CreatorSectionLabel("زره و حفاظ بدنه")
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ArmorStyle.entries.forEach { arm ->
                        CreatorChip(
                            label = arm.persianName,
                            selected = draft.armorStyle == arm,
                            accent = if (arm == ArmorStyle.NONE) NesTextMuted else Color(arm.argb),
                            onClick = { draft = draft.copy(armorStyle = arm) },
                            tag = "armor_${arm.name.lowercase()}"
                        )
                    }
                }

                CreatorSectionLabel("شنل قهرمان")
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CapeStyle.entries.forEach { cape ->
                        CreatorChip(
                            label = cape.persianName,
                            selected = draft.capeStyle == cape,
                            accent = if (cape == CapeStyle.NONE) NesTextMuted else Color(cape.argb),
                            onClick = { draft = draft.copy(capeStyle = cape) },
                            tag = "cape_${cape.name.lowercase()}"
                        )
                    }
                }

                CreatorSectionLabel("ماسک و نقاب")
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    MaskStyle.entries.forEach { mask ->
                        CreatorChip(
                            label = mask.persianName,
                            selected = draft.maskStyle == mask,
                            accent = NesCyanDash,
                            onClick = { draft = draft.copy(maskStyle = mask) },
                            tag = "mask_${mask.name.lowercase()}"
                        )
                    }
                }

                CreatorSectionLabel("کفش و چکمه")
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ShoeStyle.entries.forEach { shoe ->
                        CreatorChip(
                            label = shoe.persianName,
                            selected = draft.shoeStyle == shoe,
                            accent = Color(shoe.argb),
                            onClick = { draft = draft.copy(shoeStyle = shoe) },
                            tag = "shoe_${shoe.name.lowercase()}"
                        )
                    }
                }

                CreatorSectionLabel("دستکش")
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    GloveStyle.entries.forEach { glove ->
                        CreatorChip(
                            label = glove.persianName,
                            selected = draft.gloveStyle == glove,
                            accent = Color(glove.argb),
                            onClick = { draft = draft.copy(gloveStyle = glove) },
                            tag = "glove_${glove.name.lowercase()}"
                        )
                    }
                }

                CreatorSectionLabel("تم رنگی کل کاراکتر")
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CustomColorTheme.entries.forEach { ct ->
                        CreatorChip(
                            label = ct.persianName,
                            selected = draft.colorTheme == ct,
                            accent = Color(ct.accentArgb),
                            onClick = { draft = draft.copy(colorTheme = ct) },
                            tag = "colortheme_${ct.name.lowercase()}"
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { onSave(draft) },
                        colors = ButtonDefaults.buttonColors(containerColor = NesPipeGreen, contentColor = NesTextWhite),
                        modifier = Modifier.weight(1f).height(48.dp).testTag("custom_save_button")
                    ) {
                        Text(stringResource(R.string.custom_save_btn), style = MaterialTheme.typography.labelLarge, fontSize = 11.sp)
                    }
                    OutlinedButton(
                        onClick = onClose,
                        modifier = Modifier.height(48.dp).testTag("custom_cancel_button")
                    ) {
                        Text(stringResource(R.string.options_close), style = MaterialTheme.typography.labelLarge, color = NesTextMuted)
                    }
                }
            }
        }
    }
}

@Composable
private fun CreatorSectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = NesTextMuted,
        fontSize = 10.sp
    )
}

@Composable
private fun CreatorChip(
    label: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
    tag: String
) {
    Box(
        modifier = Modifier
            .height(42.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(if (selected) accent.copy(alpha = 0.25f) else NesConsoleDark)
            .border(1.5.dp, if (selected) accent else NesConsoleBezel, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp)
            .testTag(tag),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) NesTextWhite else NesTextMuted,
            fontSize = 10.sp
        )
    }
}
