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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backpack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.model.CompanionType
import com.example.game.model.CustomCharacterConfig
import com.example.game.model.EncyclopediaData
import com.example.game.model.HeroActivePower
import com.example.game.model.ItemType
import com.example.game.model.PlayableCharacter
import com.example.game.model.PlayerProgressionProfile
import com.example.game.model.ProgressionSystem
import com.example.game.sprites.PixelArtAssets
import com.example.ui.theme.NesBlack
import com.example.ui.theme.NesConsoleBezel
import com.example.ui.theme.NesConsoleDark
import com.example.ui.theme.NesConsolePanel
import com.example.ui.theme.NesCyanDash
import com.example.ui.theme.NesGold
import com.example.ui.theme.NesPipeGreen
import com.example.ui.theme.NesTextMuted
import com.example.ui.theme.NesTextWhite

fun itemSpriteFor(item: ItemType): ImageBitmap = when (item) {
    ItemType.SUPER_MUSHROOM -> PixelArtAssets.superMushroom
    ItemType.ONE_UP_MUSHROOM -> PixelArtAssets.oneUpMushroom
    ItemType.FIRE_FLOWER -> PixelArtAssets.fireFlowerA
    ItemType.STARMAN -> PixelArtAssets.starmanA
    ItemType.SHIELD_ORB -> PixelArtAssets.shieldOrbSprite
    ItemType.STATIC_COIN -> PixelArtAssets.coinA
    ItemType.FLYING_LEAF -> PixelArtAssets.flyingLeafSprite
    ItemType.ICE_FLOWER -> PixelArtAssets.iceFlowerSprite
    ItemType.SPEED_MUSHROOM -> PixelArtAssets.speedMushroomSprite
    ItemType.ARMOR_MUSHROOM -> PixelArtAssets.armorMushroomSprite
    ItemType.EXPLOSIVE_MUSHROOM -> PixelArtAssets.explosiveMushroomSprite
    ItemType.ELECTRIC_FLOWER -> PixelArtAssets.electricFlowerSprite
    ItemType.POISON_FLOWER -> PixelArtAssets.poisonFlowerSprite
    ItemType.WEAPON_CRATE -> PixelArtAssets.weaponCrateSprite
    ItemType.AMMO_CRATE -> PixelArtAssets.ammoCrateSprite
    ItemType.HEALTH_HEART -> PixelArtAssets.healthHeartSprite
    ItemType.YOSHI_EGG -> PixelArtAssets.yoshiEggSprite
    ItemType.ELEMENT_ORB_FIRE -> PixelArtAssets.elementOrbFire
    ItemType.ELEMENT_ORB_WATER -> PixelArtAssets.elementOrbWater
    ItemType.ELEMENT_ORB_EARTH -> PixelArtAssets.elementOrbEarth
    ItemType.ELEMENT_ORB_WIND -> PixelArtAssets.elementOrbWind
    ItemType.GIANT_MUSHROOM -> PixelArtAssets.giantMushroomSprite
    ItemType.INVISIBILITY_MUSHROOM -> PixelArtAssets.invisibilityMushroomSprite
    ItemType.MULTI_JUMP_MUSHROOM -> PixelArtAssets.multiJumpMushroomSprite
    ItemType.MAGNET_MUSHROOM -> PixelArtAssets.magnetMushroomSprite
    ItemType.WIND_FLOWER -> PixelArtAssets.windFlowerSprite
    ItemType.SHADOW_FLOWER -> PixelArtAssets.shadowFlowerSprite
    ItemType.LIGHT_FLOWER -> PixelArtAssets.lightFlowerSprite
    ItemType.ENERGY_ELIXIR -> PixelArtAssets.energyElixirSprite
    ItemType.REVIVAL_TOTEM -> PixelArtAssets.revivalTotemSprite
    ItemType.MYTHIC_RELIC -> PixelArtAssets.mythicRelicSprite
    ItemType.TREASURE_CHEST -> PixelArtAssets.treasureChestSprite
}

@Composable
fun ItemTutorialOverlay(item: ItemType, onDismiss: () -> Unit) {
    val info = EncyclopediaData.tutorialFor(item)
    val accent = Color(info?.accentArgb ?: 0xFFFACC15L)
    val rarityColor = Color(info?.rarity?.colorArgb ?: 0xFF94A3B8L)
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Box(
            modifier = Modifier.fillMaxSize().background(Color(0xE0020617)),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .widthIn(max = 410.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(NesConsolePanel)
                    .border(2.dp, accent, RoundedCornerShape(18.dp))
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "معرفی آیتم جدید!",
                        style = MaterialTheme.typography.labelLarge,
                        color = NesGold,
                        fontSize = 11.sp
                    )
                    if (info != null) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(rarityColor.copy(alpha = 0.2f))
                                .border(1.dp, rarityColor, RoundedCornerShape(6.dp))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(info.rarity.persianName, style = MaterialTheme.typography.labelSmall, color = rarityColor, fontSize = 9.sp)
                        }
                    }
                }
                Image(
                    bitmap = itemSpriteFor(item),
                    contentDescription = info?.persianName ?: item.name,
                    filterQuality = FilterQuality.None,
                    modifier = Modifier.size(48.dp)
                )
                Text(
                    text = info?.persianName ?: item.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = accent,
                    fontSize = 15.sp,
                    textAlign = TextAlign.Center
                )
                if (info != null) {
                    TutorialInfoRow("عملکرد:", info.functionDesc)
                    TutorialInfoRow("مدت اثر:", info.durationText)
                    TutorialInfoRow("نحوه استفاده:", info.controlsText)
                    TutorialInfoRow("نقاط قوت:", info.strengthsText)
                }
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = NesPipeGreen, contentColor = NesTextWhite),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("tutorial_dismiss_button")
                ) {
                    Text("متوجه شدم و ادامه!", style = MaterialTheme.typography.labelLarge, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
private fun TutorialInfoRow(label: String, body: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(NesConsoleDark)
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = NesGold, fontSize = 9.sp)
        Text(body, style = MaterialTheme.typography.labelSmall, color = NesTextWhite, fontSize = 10.sp)
    }
}

@Composable
fun ItemBagDialog(
    inventory: Map<ItemType, Int>,
    onUseItem: (ItemType) -> Unit,
    onClose: () -> Unit
) {
    val entries = remember(inventory) { inventory.entries.filter { it.value > 0 } }
    val totalCount = remember(entries) { entries.sumOf { it.value } }
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xD904070E))
                .clickable(onClick = onClose),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .padding(14.dp)
                    .widthIn(max = 460.dp)
                    .heightIn(max = 540.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(NesConsolePanel)
                    .border(2.dp, NesGold.copy(alpha = 0.85f), RoundedCornerShape(20.dp))
                    .clickable(enabled = false) {}
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(NesGold.copy(alpha = 0.16f))
                                .border(1.dp, NesGold.copy(alpha = 0.6f), RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Backpack,
                                contentDescription = null,
                                tint = NesGold,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "کیف آیتم‌ها و معجون‌ها",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = NesGold,
                                fontSize = 14.sp
                            )
                            Text(
                                text = if (totalCount > 0) "$totalCount آیتم آماده استفاده در نبرد" else "تجهیزات کمکی و احیا",
                                style = MaterialTheme.typography.labelSmall,
                                color = NesTextMuted,
                                fontSize = 9.5.sp
                            )
                        }
                    }
                    if (totalCount > 0) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(NesConsoleDark)
                                .border(1.dp, NesGold.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "×$totalCount",
                                style = MaterialTheme.typography.labelLarge,
                                color = NesGold,
                                fontSize = 10.sp
                            )
                        }
                    }
                }

                if (entries.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(NesConsoleDark)
                            .border(1.dp, NesConsoleBezel, RoundedCornerShape(14.dp))
                            .padding(horizontal = 18.dp, vertical = 26.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Backpack,
                            contentDescription = null,
                            tint = NesTextMuted,
                            modifier = Modifier.size(34.dp)
                        )
                        Text(
                            text = "کیف شما فعلاً خالی است!",
                            style = MaterialTheme.typography.labelLarge,
                            color = NesTextWhite,
                            fontSize = 12.sp
                        )
                        Text(
                            text = "قلب‌های اضافه، معجون انرژی، سپر و توتم احیا در طول مراحل اینجا ذخیره می‌شوند.",
                            style = MaterialTheme.typography.labelSmall,
                            color = NesTextMuted,
                            textAlign = TextAlign.Center,
                            fontSize = 10.sp
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        entries.chunked(2).forEach { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                pair.forEach { (item, count) ->
                                    val info = EncyclopediaData.tutorialFor(item)
                                    val accent = if (info != null) Color(info.accentArgb) else NesGold
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(NesConsoleDark)
                                            .border(1.2.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
                                            .padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(38.dp)
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .background(accent.copy(alpha = 0.14f))
                                                    .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(10.dp)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Image(
                                                    bitmap = itemSpriteFor(item),
                                                    contentDescription = info?.persianName ?: item.name,
                                                    filterQuality = FilterQuality.None,
                                                    modifier = Modifier.size(26.dp)
                                                )
                                            }
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(accent.copy(alpha = 0.2f))
                                                    .padding(horizontal = 7.dp, vertical = 3.dp)
                                            ) {
                                                Text(
                                                    text = "×$count",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = accent,
                                                    fontSize = 10.sp
                                                )
                                            }
                                        }

                                        Text(
                                            text = info?.persianName ?: item.name,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = NesTextWhite,
                                            fontSize = 10.5.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = info?.functionDesc ?: "آیتم مصرفی ویژه",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = NesTextMuted,
                                            fontSize = 8.5.sp,
                                            minLines = 2,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Button(
                                            onClick = { onUseItem(item) },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = NesPipeGreen,
                                                contentColor = NesTextWhite
                                            ),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(48.dp)
                                                .testTag("bag_use_${item.name.lowercase()}")
                                        ) {
                                            Text("استفاده", style = MaterialTheme.typography.labelLarge, fontSize = 10.5.sp)
                                        }
                                    }
                                }
                                if (pair.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }

                Button(
                    onClick = onClose,
                    colors = ButtonDefaults.buttonColors(containerColor = NesCyanDash, contentColor = NesBlack),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("bag_close_button")
                ) {
                    Text("بستن", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun EncyclopediaDialog(
    seenTutorials: Set<ItemType>,
    onClose: () -> Unit
) {
    var tab by remember { mutableStateOf(0) } // 0 = Items, 1 = Enemies & Bosses
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Box(
            modifier = Modifier.fillMaxSize().background(Color(0xD9000000)).clickable(onClick = onClose),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .padding(12.dp)
                    .widthIn(max = 470.dp)
                    .heightIn(max = 540.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(NesConsolePanel)
                    .border(2.dp, NesCyanDash, RoundedCornerShape(16.dp))
                    .clickable(enabled = false) {}
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("دانشنامه کامل آیتم‌ها، دشمنان و باس‌ها", style = MaterialTheme.typography.titleMedium, color = NesGold, fontSize = 14.sp)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("آیتم‌ها (${EncyclopediaData.itemTutorials.size})", "دشمنان و باس‌ها (${EncyclopediaData.enemyEncyclopedia.size})").forEachIndexed { idx, label ->
                        val active = tab == idx
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .background(if (active) NesCyanDash.copy(alpha = 0.24f) else NesConsoleDark)
                                .border(1.5.dp, if (active) NesCyanDash else NesConsoleBezel, RoundedCornerShape(9.dp))
                                .clickable { tab = idx }
                                .testTag("encyclopedia_tab_$idx"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(label, style = MaterialTheme.typography.labelSmall, color = if (active) NesCyanDash else NesTextWhite, fontSize = 10.sp)
                        }
                    }
                }
                Column(
                    modifier = Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (tab == 0) {
                        EncyclopediaData.itemTutorials.values.forEach { info ->
                            val seen = info.itemType in seenTutorials
                            val rarCol = Color(info.rarity.colorArgb)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(NesConsoleDark)
                                    .border(1.dp, rarCol.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                                    .padding(8.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Image(
                                    bitmap = itemSpriteFor(info.itemType),
                                    contentDescription = info.persianName,
                                    filterQuality = FilterQuality.None,
                                    modifier = Modifier.size(28.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Text(info.persianName, style = MaterialTheme.typography.labelLarge, color = Color(info.accentArgb), fontSize = 10.5.sp)
                                        Text(info.rarity.persianName, style = MaterialTheme.typography.labelSmall, color = rarCol, fontSize = 8.5.sp)
                                        if (seen) Text("✓ دیده‌شده", style = MaterialTheme.typography.labelSmall, color = NesPipeGreen, fontSize = 8.sp)
                                    }
                                    Text(info.functionDesc, style = MaterialTheme.typography.labelSmall, color = NesTextWhite, fontSize = 9.sp)
                                    Text("مدت: ${info.durationText} • قوت: ${info.strengthsText}", style = MaterialTheme.typography.labelSmall, color = NesTextMuted, fontSize = 8.sp)
                                }
                            }
                        }
                    } else {
                        EncyclopediaData.enemyEncyclopedia.forEach { e ->
                            val col = Color(e.accentArgb)
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(NesConsoleDark)
                                    .border(1.dp, col.copy(alpha = 0.65f), RoundedCornerShape(10.dp))
                                    .padding(9.dp)
                            ) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(e.persianName, style = MaterialTheme.typography.labelLarge, color = col, fontSize = 11.sp)
                                    Text(if (e.isBoss) "باس • ${e.category}" else e.category, style = MaterialTheme.typography.labelSmall, color = NesGold, fontSize = 8.5.sp)
                                }
                                Text(e.behaviorDesc, style = MaterialTheme.typography.labelSmall, color = NesTextWhite, fontSize = 9.sp)
                                Text("نقطه ضعف: ${e.weaknessText}", style = MaterialTheme.typography.labelSmall, color = NesCyanDash, fontSize = 8.5.sp)
                            }
                        }
                    }
                }
                Button(
                    onClick = onClose,
                    colors = ButtonDefaults.buttonColors(containerColor = NesCyanDash, contentColor = NesBlack),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("encyclopedia_close_button")
                ) {
                    Text("بستن", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
fun HeroHubDialog(
    selectedCharacter: PlayableCharacter,
    customConfig: CustomCharacterConfig,
    progression: PlayerProgressionProfile,
    onUpgradeCharacter: (PlayableCharacter) -> Unit,
    onSetPowers: (PlayableCharacter, HeroActivePower, HeroActivePower) -> Unit,
    onSelectCompanion: (CompanionType) -> Unit,
    onSelectTitle: (String) -> Unit,
    onClose: () -> Unit
) {
    var tab by remember { mutableStateOf(0) } // 0 = Hero & Powers, 1 = Companions, 2 = Achievements & Titles
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Box(
            modifier = Modifier.fillMaxSize().background(Color(0xD9000000)).clickable(onClick = onClose),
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
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("ارتقای قهرمان، همراهان و القاب", style = MaterialTheme.typography.titleMedium, color = NesGold, fontSize = 13.5.sp)
                    Text("توکن: ${progression.upgradeTokens}", style = MaterialTheme.typography.labelLarge, color = NesPipeGreen, fontSize = 11.sp)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("قهرمان و قدرت‌ها", "۸ همراه", "دستاورد و لقب").forEachIndexed { idx, label ->
                        val active = tab == idx
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (active) NesGold.copy(alpha = 0.22f) else NesConsoleDark)
                                .border(1.5.dp, if (active) NesGold else NesConsoleBezel, RoundedCornerShape(8.dp))
                                .clickable { tab = idx }
                                .testTag("herohub_tab_$idx"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(label, style = MaterialTheme.typography.labelSmall, color = if (active) NesGold else NesTextWhite, fontSize = 9.5.sp)
                        }
                    }
                }
                Column(
                    modifier = Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    when (tab) {
                        0 -> HeroUpgradeAndPowersTab(selectedCharacter, customConfig, progression, onUpgradeCharacter, onSetPowers)
                        1 -> CompanionsTab(progression, onSelectCompanion)
                        else -> AchievementsAndTitlesTab(progression, onSelectTitle)
                    }
                }
                Button(
                    onClick = onClose,
                    colors = ButtonDefaults.buttonColors(containerColor = NesCyanDash, contentColor = NesBlack),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("herohub_close_button")
                ) {
                    Text("بستن", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun HeroUpgradeAndPowersTab(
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

    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(NesConsoleDark).border(1.2.dp, accent, RoundedCornerShape(10.dp)).padding(10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
            Image(
                bitmap = PixelArtAssets.forCharacter(character, customConfig).smallIdle.right,
                contentDescription = character.persianName,
                filterQuality = FilterQuality.None,
                modifier = Modifier.size(30.dp)
            )
            Column {
                Text("${character.persianName} • ارتقا $upgradeLv/۵", style = MaterialTheme.typography.labelLarge, color = accent, fontSize = 11.sp)
                Text("+${upgradeLv * 12} HP • +${upgradeLv * 5}% سرعت و قدرت", style = MaterialTheme.typography.labelSmall, color = NesTextMuted, fontSize = 8.5.sp)
            }
        }
        Button(
            onClick = { onUpgradeCharacter(character) },
            enabled = !isMax && progression.upgradeTokens >= cost,
            colors = ButtonDefaults.buttonColors(containerColor = if (isMax) NesGold else NesPipeGreen, contentColor = NesBlack),
            modifier = Modifier.height(48.dp).testTag("hero_upgrade_button")
        ) {
            Text(if (isMax) "نهایی" else "ارتقا ($cost)", style = MaterialTheme.typography.labelSmall, fontSize = 10.sp)
        }
    }

    Text("قدرت اصلی (دکمه جادو):", style = MaterialTheme.typography.labelSmall, color = NesCyanDash, fontSize = 10.sp)
    Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        HeroActivePower.entries.forEach { power ->
            val sel = p1 == power
            val col = Color(power.colorArgb)
            Box(
                modifier = Modifier
                    .height(48.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (sel) col.copy(alpha = 0.25f) else NesConsoleDark)
                    .border(1.5.dp, if (sel) col else NesConsoleBezel, RoundedCornerShape(8.dp))
                    .clickable { onSetPowers(character, power, p2) }
                    .padding(horizontal = 10.dp)
                    .testTag("power1_${power.name.lowercase()}"),
                contentAlignment = Alignment.Center
            ) {
                Text(power.persianName, style = MaterialTheme.typography.labelSmall, color = if (sel) col else NesTextWhite, fontSize = 9.5.sp)
            }
        }
    }

    Text("قدرت فرعی (دکمه قدرت ۲):", style = MaterialTheme.typography.labelSmall, color = NesGold, fontSize = 10.sp)
    Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        HeroActivePower.entries.forEach { power ->
            val sel = p2 == power
            val col = Color(power.colorArgb)
            Box(
                modifier = Modifier
                    .height(48.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (sel) col.copy(alpha = 0.25f) else NesConsoleDark)
                    .border(1.5.dp, if (sel) col else NesConsoleBezel, RoundedCornerShape(8.dp))
                    .clickable { onSetPowers(character, p1, power) }
                    .padding(horizontal = 10.dp)
                    .testTag("power2_${power.name.lowercase()}"),
                contentAlignment = Alignment.Center
            ) {
                Text(power.persianName, style = MaterialTheme.typography.labelSmall, color = if (sel) col else NesTextWhite, fontSize = 9.5.sp)
            }
        }
    }
}

@Composable
private fun CompanionsTab(
    progression: PlayerProgressionProfile,
    onSelectCompanion: (CompanionType) -> Unit
) {
    CompanionType.entries.forEach { comp ->
        val unlocked = comp in progression.unlockedCompanions
        val selected = progression.selectedCompanion == comp
        val col = Color(comp.accentArgb)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(if (selected) col.copy(alpha = 0.18f) else NesConsoleDark)
                .border(if (selected) 2.dp else 1.dp, if (selected) col else NesConsoleBezel, RoundedCornerShape(10.dp))
                .clickable(enabled = unlocked) { onSelectCompanion(comp) }
                .padding(8.dp)
                .testTag("companion_card_${comp.name.lowercase()}"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Image(
                bitmap = PixelArtAssets.companionSpriteFor(comp).right,
                contentDescription = comp.persianName,
                filterQuality = FilterQuality.None,
                modifier = Modifier.size(28.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(comp.persianName, style = MaterialTheme.typography.labelLarge, color = col, fontSize = 10.5.sp)
                Text(comp.persianDesc, style = MaterialTheme.typography.labelSmall, color = NesTextMuted, fontSize = 8.5.sp)
            }
            if (selected) {
                Icon(Icons.Filled.CheckCircle, contentDescription = "فعال", tint = col, modifier = Modifier.size(20.dp))
            } else if (!unlocked) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    Icon(Icons.Filled.Lock, contentDescription = "قفل", tint = NesTextMuted, modifier = Modifier.size(14.dp))
                    Text("سطح ${comp.unlockLevel}", style = MaterialTheme.typography.labelSmall, color = NesTextMuted, fontSize = 9.sp)
                }
            }
        }
    }
}

@Composable
private fun AchievementsAndTitlesTab(
    progression: PlayerProgressionProfile,
    onSelectTitle: (String) -> Unit
) {
    Text("انتخاب لقب فعال قهرمان:", style = MaterialTheme.typography.labelSmall, color = NesCyanDash, fontSize = 10.sp)
    Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        progression.unlockedTitles.forEach { title ->
            val sel = progression.activeTitle == title
            Box(
                modifier = Modifier
                    .height(48.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (sel) NesGold.copy(alpha = 0.25f) else NesConsoleDark)
                    .border(1.5.dp, if (sel) NesGold else NesConsoleBezel, RoundedCornerShape(8.dp))
                    .clickable { onSelectTitle(title) }
                    .padding(horizontal = 10.dp)
                    .testTag("title_chip_${title.hashCode()}"),
                contentAlignment = Alignment.Center
            ) {
                Text(title, style = MaterialTheme.typography.labelSmall, color = if (sel) NesGold else NesTextWhite, fontSize = 9.5.sp)
            }
        }
    }
    Spacer(modifier = Modifier.height(2.dp))
    Text("دستاوردهای بازی (${progression.achievements.size}/${EncyclopediaData.allAchievements.size}):", style = MaterialTheme.typography.labelSmall, color = NesGold, fontSize = 10.sp)
    EncyclopediaData.allAchievements.forEach { ach ->
        val done = ach.id in progression.achievements
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(9.dp))
                .background(NesConsoleDark)
                .border(1.dp, if (done) NesPipeGreen else NesConsoleBezel, RoundedCornerShape(9.dp))
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = if (done) Icons.Filled.MilitaryTech else Icons.Filled.Lock,
                contentDescription = null,
                tint = if (done) NesGold else NesTextMuted,
                modifier = Modifier.size(20.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text("${ach.title} • +${ach.rewardTokens} توکن", style = MaterialTheme.typography.labelLarge, color = if (done) NesPipeGreen else NesTextWhite, fontSize = 10.sp)
                Text("${ach.desc} (لقب: ${ach.rewardTitle})", style = MaterialTheme.typography.labelSmall, color = NesTextMuted, fontSize = 8.5.sp)
            }
        }
    }
}
