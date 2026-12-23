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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Science
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.model.CustomLabHero
import com.example.game.model.CustomLabPower
import com.example.game.model.CustomLabWeapon
import com.example.game.model.ElementType
import com.example.game.model.HatStyle
import com.example.game.model.HeroActivePower
import com.example.game.model.HudSnapshot
import com.example.game.model.LabAttachment
import com.example.game.model.LabBarrelPart
import com.example.game.model.LabFireStyle
import com.example.game.model.LabFusionSystem
import com.example.game.model.LabHeroTemplate
import com.example.game.model.LabMagPart
import com.example.game.model.LabMuzzlePart
import com.example.game.model.LabOpticPart
import com.example.game.model.LabReceiverPart
import com.example.game.model.LabStockPart
import com.example.game.model.LabTrait
import com.example.game.model.LabWeaponShape
import com.example.game.model.MagicType
import com.example.game.model.WeaponPartsAssembly
import com.example.game.model.WeaponType
import com.example.ui.theme.LobbyBorderCrisp
import com.example.ui.theme.LobbySurfaceCard
import com.example.ui.theme.NesCyanDash
import com.example.ui.theme.NesGold
import com.example.ui.theme.NesPipeGreen
import com.example.ui.theme.NesTextMuted
import com.example.ui.theme.NesTextWhite
import kotlin.math.roundToInt

private enum class LabSection(val label: String) {
    FUSION_WEAPONS("ترکیب سلاح"),
    PARTS_ASSEMBLER("مونتاژ قطعات"),
    FUSION_POWERS("ترکیب قدرت"),
    CUSTOM_WEAPON("سلاح ۰ تا ۱۰۰"),
    CUSTOM_HERO("قهرمان دلخواه")
}

@Composable
fun LobbyLabPage(
    hud: HudSnapshot,
    onSaveLabWeapon: (CustomLabWeapon, Int) -> Boolean,
    onEquipLabWeapon: (String?) -> Unit,
    onDeleteLabWeapon: (String) -> Unit,
    onSaveLabPower: (CustomLabPower, Int) -> Boolean,
    onEquipLabPower: (String?) -> Unit,
    onDeleteLabPower: (String) -> Unit,
    onSaveLabHero: (CustomLabHero, Int) -> Boolean,
    onEquipLabHero: (String?) -> Unit,
    onDeleteLabHero: (String) -> Unit
) {
    var section by remember { mutableStateOf(LabSection.FUSION_WEAPONS) }
    var statusMsg by remember { mutableStateOf<String?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        // Section selector bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            LabSection.entries.forEach { sec ->
                val selected = section == sec
                FilterChip(
                    selected = selected,
                    onClick = {
                        section = sec
                        statusMsg = null
                    },
                    label = {
                        Text(
                            text = sec.label,
                            fontSize = 12.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color(0xFF0D9488),
                        selectedLabelColor = Color.White,
                        containerColor = LobbySurfaceCard,
                        labelColor = NesTextMuted
                    ),
                    modifier = Modifier.testTag("lab_tab_${sec.name.lowercase()}")
                )
            }
        }

        if (statusMsg != null) {
            Text(
                text = statusMsg.orEmpty(),
                color = NesGold,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )
        }

        when (section) {
            LabSection.FUSION_WEAPONS -> WeaponFusionSection(
                hud = hud,
                onFuse = { weapon, cost ->
                    val ok = onSaveLabWeapon(weapon, cost)
                    statusMsg = if (ok) "ابر سلاح «${weapon.name}» ساخته و مجهز شد!" else "سکه کافی نیست! ($cost سکه نیاز است)"
                },
                onEquip = onEquipLabWeapon,
                onDelete = onDeleteLabWeapon
            )
            LabSection.PARTS_ASSEMBLER -> PartsAssemblerSection(
                onCreate = { weapon, cost ->
                    val ok = onSaveLabWeapon(weapon, cost)
                    statusMsg = if (ok) "سلاح مونتاژی «${weapon.name}» ساخته و مجهز شد!" else "سکه کافی نیست! ($cost سکه نیاز است)"
                }
            )
            LabSection.FUSION_POWERS -> PowerFusionSection(
                hud = hud,
                onFuse = { power, cost ->
                    val ok = onSaveLabPower(power, cost)
                    statusMsg = if (ok) "قدرت ترکیبی «${power.name}» فعال شد!" else "سکه کافی نیست! ($cost سکه نیاز است)"
                },
                onEquip = onEquipLabPower,
                onDelete = onDeleteLabPower
            )
            LabSection.CUSTOM_WEAPON -> CustomWeaponCreatorSection(
                hud = hud,
                onCreate = { weapon, cost ->
                    val ok = onSaveLabWeapon(weapon, cost)
                    statusMsg = if (ok) "سلاح اختصاصی «${weapon.name}» ساخته و مجهز شد!" else "سکه کافی نیست! ($cost سکه نیاز است)"
                }
            )
            LabSection.CUSTOM_HERO -> CustomHeroCreatorSection(
                hud = hud,
                onCreate = { hero, cost ->
                    val ok = onSaveLabHero(hero, cost)
                    statusMsg = if (ok) "قهرمان «${hero.name}» ساخته و فعال شد!" else "سکه کافی نیست! ($cost سکه نیاز است)"
                },
                onEquip = onEquipLabHero,
                onDelete = onDeleteLabHero
            )
        }
    }
}

@Composable
private fun WeaponFusionSection(
    hud: HudSnapshot,
    onFuse: (CustomLabWeapon, Int) -> Unit,
    onEquip: (String?) -> Unit,
    onDelete: (String) -> Unit
) {
    val gold = hud.progression.goldCoins
    val maxAllowed = LabFusionSystem.maxWeaponsForGold(gold)
    val selected = remember { mutableStateListOf(WeaponType.AK47, WeaponType.SHOTGUN) }
    var customName by remember { mutableStateOf("") }
    var chosenShape by remember { mutableStateOf<LabWeaponShape?>(null) }
    var chosenFireStyle by remember { mutableStateOf<LabFireStyle>(LabFireStyle.HYBRID_FUSION) }
    var autoAttachments by remember { mutableStateOf(true) }
    val manualAttachments = remember { mutableStateListOf(LabAttachment.SCOPE, LabAttachment.EXTENDED_MAG) }
    var overrideExp by remember { mutableStateOf<Boolean?>(null) }
    var overrideBurn by remember { mutableStateOf<Boolean?>(null) }
    var overrideFreeze by remember { mutableStateOf<Boolean?>(null) }
    var overridePoison by remember { mutableStateOf<Boolean?>(null) }
    var overrideChain by remember { mutableStateOf<Boolean?>(null) }

    val preview = remember(
        selected.toList(), customName, chosenShape, chosenFireStyle,
        autoAttachments, manualAttachments.toList(),
        overrideExp, overrideBurn, overrideFreeze, overridePoison, overrideChain
    ) {
        LabFusionSystem.fuseWeapons(
            sources = selected.toList(),
            customName = customName,
            preferredShape = chosenShape,
            preferredFireStyle = chosenFireStyle,
            preferredAttachments = if (autoAttachments) null else manualAttachments.toSet(),
            overrideExplosive = overrideExp,
            overrideBurn = overrideBurn,
            overrideFreeze = overrideFreeze,
            overridePoison = overridePoison,
            overrideChain = overrideChain,
            id = "preview"
        )
    }
    val cost = LabFusionSystem.fusionCost(selected.size.coerceAtLeast(2))

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SolidConsoleCard(borderColor = Color(0xFF2DD4BF)) {
                Text(
                    text = "ترکیب ابر سلاح (سقف انتخاب بر اساس سکه شما: $maxAllowed سلاح)",
                    color = NesTextWhite,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                LabWeaponPreviewBox(weapon = preview)
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("قدرت کلی: ${preview.powerRating}", color = NesGold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text("دمیج: ${preview.effectiveDamage} • سبک: ${preview.fireStyle.persianName}", color = NesCyanDash, fontSize = 11.sp)
                }
                if (preview.fireStyle == LabFireStyle.HYBRID_FUSION) {
                    val arch = preview.resolvedHybridArchetype
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(arch.colorArgb).copy(alpha = 0.14f))
                            .border(1.dp, Color(arch.colorArgb).copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Column {
                            Text(
                                text = "شلیک ترکیبی کشف‌شده: ${arch.persianName}",
                                color = Color(arch.colorArgb),
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = arch.description,
                                color = NesTextWhite.copy(alpha = 0.85f),
                                fontSize = 10.sp
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = customName,
                    onValueChange = { if (it.length <= 24) customName = it },
                    label = { Text("نام ابر سلاح (دلخواه)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("lab_fusion_name_input")
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "انتخاب سلاح‌ها (${selected.size}/$maxAllowed):",
                    color = NesTextMuted,
                    fontSize = 11.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                WeaponType.entries.chunked(3).forEach { rowWeapons ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        rowWeapons.forEach { wt ->
                            val isPicked = wt in selected
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isPicked) Color(wt.accentArgb).copy(alpha = 0.28f) else LobbySurfaceCard)
                                    .border(
                                        width = if (isPicked) 1.6.dp else 1.dp,
                                        color = if (isPicked) Color(wt.accentArgb) else LobbyBorderCrisp,
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .clickable {
                                        if (isPicked) {
                                            if (selected.size > 2) selected.remove(wt)
                                        } else if (selected.size < maxAllowed) {
                                            selected.add(wt)
                                        }
                                    }
                                    .padding(horizontal = 4.dp)
                            ) {
                                Text(
                                    text = wt.shortTag,
                                    color = if (isPicked) Color.White else NesTextMuted,
                                    fontSize = 10.sp,
                                    fontWeight = if (isPicked) FontWeight.Bold else FontWeight.Normal,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        repeat(3 - rowWeapons.size) { Spacer(modifier = Modifier.weight(1f)) }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text("شکل بدنه سلاح:", color = NesTextMuted, fontSize = 11.sp)
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = chosenShape == null,
                        onClick = { chosenShape = null },
                        label = { Text("خودکار (ترکیبی)", fontSize = 11.sp) },
                        modifier = Modifier.testTag("lab_fusion_shape_auto")
                    )
                    LabWeaponShape.entries.forEach { sh ->
                        FilterChip(
                            selected = chosenShape == sh,
                            onClick = { chosenShape = sh },
                            label = { Text(sh.persianName, fontSize = 11.sp) }
                        )
                    }
                }
                Text("سبک شلیک:", color = NesTextMuted, fontSize = 11.sp)
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    LabFireStyle.entries.forEach { fs ->
                        FilterChip(
                            selected = chosenFireStyle == fs,
                            onClick = { chosenFireStyle = fs },
                            label = { Text(fs.persianName, fontSize = 11.sp) },
                            modifier = Modifier.testTag("lab_fusion_fire_${fs.name.lowercase()}")
                        )
                    }
                }
                Text("ضمائم و قطعات سلاح:", color = NesTextMuted, fontSize = 11.sp)
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = autoAttachments,
                        onClick = { autoAttachments = true },
                        label = { Text("خودکار", fontSize = 11.sp) }
                    )
                    LabAttachment.entries.forEach { att ->
                        val active = att in (if (autoAttachments) preview.attachments else manualAttachments)
                        FilterChip(
                            selected = active,
                            onClick = {
                                if (autoAttachments) {
                                    manualAttachments.clear()
                                    manualAttachments.addAll(preview.attachments)
                                    autoAttachments = false
                                }
                                if (att in manualAttachments) manualAttachments.remove(att) else manualAttachments.add(att)
                            },
                            label = { Text(att.persianName, fontSize = 11.sp) }
                        )
                    }
                }
                Text("افکت‌های شلیک:", color = NesTextMuted, fontSize = 11.sp)
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = preview.explosive,
                        onClick = { overrideExp = !preview.explosive },
                        label = { Text("انفجاری", fontSize = 11.sp) }
                    )
                    FilterChip(
                        selected = preview.burn,
                        onClick = { overrideBurn = !preview.burn },
                        label = { Text("سوختن", fontSize = 11.sp) }
                    )
                    FilterChip(
                        selected = preview.freeze,
                        onClick = { overrideFreeze = !preview.freeze },
                        label = { Text("انجماد", fontSize = 11.sp) }
                    )
                    FilterChip(
                        selected = preview.poison,
                        onClick = { overridePoison = !preview.poison },
                        label = { Text("سم", fontSize = 11.sp) }
                    )
                    FilterChip(
                        selected = preview.chainLightning,
                        onClick = { overrideChain = !preview.chainLightning },
                        label = { Text("صاعقه زنجیری", fontSize = 11.sp) }
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                TactileArcadeButton(
                    text = "ترکیب و ساخت ابر سلاح ($cost سکه)",
                    icon = Icons.Filled.Science,
                    topColor = Color(0xFF0D9488),
                    bevelColor = Color(0xFF115E59),
                    onClick = {
                        val crafted = LabFusionSystem.fuseWeapons(
                            sources = selected.toList(),
                            customName = customName,
                            preferredShape = chosenShape,
                            preferredFireStyle = chosenFireStyle,
                            preferredAttachments = if (autoAttachments) null else manualAttachments.toSet(),
                            overrideExplosive = overrideExp,
                            overrideBurn = overrideBurn,
                            overrideFreeze = overrideFreeze,
                            overridePoison = overridePoison,
                            overrideChain = overrideChain
                        )
                        onFuse(crafted, cost)
                    },
                    modifier = Modifier.fillMaxWidth().testTag("lab_fuse_weapon_btn")
                )
            }
        }

        if (hud.progression.customWeapons.isNotEmpty()) {
            item {
                Text("سلاح‌های ساخته شده در آزمایشگاه:", color = NesGold, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
            items(hud.progression.customWeapons.reversed(), key = { it.id }) { cw ->
                val equipped = hud.progression.equippedLabWeaponId == cw.id
                SolidConsoleCard(borderColor = if (equipped) NesPipeGreen else Color(cw.primaryColorArgb).copy(alpha = 0.6f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(cw.name, color = NesTextWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text(
                                "قدرت ${cw.powerRating} • دمیج ${cw.effectiveDamage} • ${cw.fireStyle.persianName}",
                                color = NesTextMuted,
                                fontSize = 11.sp
                            )
                        }
                        IconButton(onClick = { onEquip(if (equipped) null else cw.id) }) {
                            Icon(
                                Icons.Filled.CheckCircle,
                                contentDescription = if (equipped) "برداشتن سلاح" else "تجهیز سلاح",
                                tint = if (equipped) NesPipeGreen else NesTextMuted
                            )
                        }
                        IconButton(onClick = { onDelete(cw.id) }) {
                            Icon(Icons.Filled.Delete, contentDescription = "حذف سلاح", tint = Color(0xFFFB7185))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PowerFusionSection(
    hud: HudSnapshot,
    onFuse: (CustomLabPower, Int) -> Unit,
    onEquip: (String?) -> Unit,
    onDelete: (String) -> Unit
) {
    val pickedElements = remember { mutableStateListOf(ElementType.FIRE, ElementType.WIND) }
    var magic by remember { mutableStateOf(MagicType.LIGHTNING) }
    var activePower by remember { mutableStateOf(HeroActivePower.LIGHTNING_STRIKE) }
    var swordEnhanced by remember { mutableStateOf(true) }
    var name by remember { mutableStateOf("") }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SolidConsoleCard(borderColor = Color(0xFFC084FC)) {
                Text("ترکیب عناصر، جادو و شمشیر", color = NesTextWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = name,
                    onValueChange = { if (it.length <= 24) name = it },
                    label = { Text("نام قدرت ترکیبی") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text("عناصر (۱ تا ۳ عنصر):", color = NesTextMuted, fontSize = 11.sp)
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ElementType.entries.forEach { el ->
                        val active = el in pickedElements
                        FilterChip(
                            selected = active,
                            onClick = {
                                if (active && pickedElements.size > 1) pickedElements.remove(el)
                                else if (!active && pickedElements.size < 3) pickedElements.add(el)
                            },
                            label = { Text(el.persianName, fontSize = 11.sp) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text("جادو:", color = NesTextMuted, fontSize = 11.sp)
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    MagicType.entries.filter { it != MagicType.NONE }.forEach { mg ->
                        FilterChip(
                            selected = magic == mg,
                            onClick = { magic = mg },
                            label = { Text(mg.persianName, fontSize = 11.sp) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text("مهارت فعال قهرمان:", color = NesTextMuted, fontSize = 11.sp)
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    HeroActivePower.entries.forEach { hp ->
                        FilterChip(
                            selected = activePower == hp,
                            onClick = { activePower = hp },
                            label = { Text(hp.persianName, fontSize = 11.sp) }
                        )
                    }
                }
                FilterChip(
                    selected = swordEnhanced,
                    onClick = { swordEnhanced = !swordEnhanced },
                    label = { Text(if (swordEnhanced) "✓ تقویت شمشیر انرژی فعال" else "تقویت شمشیر انرژی") }
                )
                Spacer(modifier = Modifier.height(8.dp))
                TactileArcadeButton(
                    text = "ساخت و فعال‌سازی قدرت (${LabFusionSystem.CUSTOM_POWER_COST} سکه)",
                    icon = Icons.Filled.AutoAwesome,
                    topColor = Color(0xFF9333EA),
                    bevelColor = Color(0xFF581C87),
                    onClick = {
                        val crafted = LabFusionSystem.fusePowers(pickedElements.toList(), magic, activePower, swordEnhanced, name)
                        onFuse(crafted, LabFusionSystem.CUSTOM_POWER_COST)
                    },
                    modifier = Modifier.fillMaxWidth().testTag("lab_fuse_power_btn")
                )
            }
        }

        items(hud.progression.customPowers.reversed(), key = { it.id }) { cp ->
            val equipped = hud.progression.equippedLabPowerId == cp.id
            SolidConsoleCard(borderColor = if (equipped) NesPipeGreen else Color(cp.colorArgb)) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(cp.name, color = NesTextWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text(cp.summaryText, color = NesTextMuted, fontSize = 11.sp)
                    }
                    IconButton(onClick = { onEquip(if (equipped) null else cp.id) }) {
                        Icon(
                            Icons.Filled.CheckCircle,
                            contentDescription = "تجهیز قدرت",
                            tint = if (equipped) NesPipeGreen else NesTextMuted
                        )
                    }
                    IconButton(onClick = { onDelete(cp.id) }) {
                        Icon(Icons.Filled.Delete, contentDescription = "حذف قدرت", tint = Color(0xFFFB7185))
                    }
                }
            }
        }
    }
}

@Composable
private fun CustomWeaponCreatorSection(
    hud: HudSnapshot,
    onCreate: (CustomLabWeapon, Int) -> Unit
) {
    var name by remember { mutableStateOf("سلاح پلاسما X") }
    var fireStyle by remember { mutableStateOf(LabFireStyle.SPREAD) }
    var shape by remember { mutableStateOf(LabWeaponShape.PLASMA_CANNON) }
    var element by remember { mutableStateOf<ElementType?>(ElementType.FIRE) }
    var c1 by remember { mutableStateOf(0xFF22D3EEL) }
    var c2 by remember { mutableStateOf(0xFF818CF8L) }
    var c3 by remember { mutableStateOf(0xFFFACC15L) }
    var dmg by remember { mutableIntStateOf(75) }
    var range by remember { mutableIntStateOf(70) }
    var speed by remember { mutableIntStateOf(75) }
    var rate by remember { mutableIntStateOf(65) }
    var pierce by remember { mutableIntStateOf(60) }
    var explosive by remember { mutableStateOf(false) }
    var burn by remember { mutableStateOf(true) }
    var freeze by remember { mutableStateOf(false) }
    var poison by remember { mutableStateOf(false) }
    var chain by remember { mutableStateOf(true) }
    val customAttachments = remember { mutableStateListOf(LabAttachment.SCOPE, LabAttachment.ENERGY_CORE) }

    val preview = CustomLabWeapon(
        id = "custom_preview", name = name, fireStyle = fireStyle, shape = shape,
        element = element, primaryColorArgb = c1, secondaryColorArgb = c2, glowColorArgb = c3,
        damageSlider = dmg, rangeSlider = range, speedSlider = speed, fireRateSlider = rate,
        pierceSizeSlider = pierce, explosive = explosive, burn = burn, freeze = freeze,
        poison = poison, chainLightning = chain, attachments = customAttachments.toSet()
    )

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            SolidConsoleCard(borderColor = Color(c3)) {
                Text("سازنده سلاح اختصاصی (تنظیم ۰ تا ۱۰۰)", color = NesTextWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Spacer(modifier = Modifier.height(6.dp))
                LabWeaponPreviewBox(weapon = preview)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    "دمیج: ${preview.effectiveDamage} | برد: ${(preview.effectiveLifeSec * 100).roundToInt()}% | سرعت: ${preview.effectiveProjectileSpeed.roundToInt()} | قدرت: ${preview.powerRating}",
                    color = NesGold, fontSize = 11.sp, fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = name,
                    onValueChange = { if (it.length <= 24) name = it },
                    label = { Text("نام سلاح اختصاصی") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text("ظاهر سلاح:", color = NesTextMuted, fontSize = 11.sp)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    LabWeaponShape.entries.forEach { sh ->
                        FilterChip(selected = shape == sh, onClick = { shape = sh }, label = { Text(sh.persianName, fontSize = 11.sp) })
                    }
                }
                Text("سبک شلیک:", color = NesTextMuted, fontSize = 11.sp)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    LabFireStyle.entries.filter { it != LabFireStyle.HYBRID_FUSION }.forEach { fs ->
                        FilterChip(selected = fireStyle == fs, onClick = { fireStyle = fs }, label = { Text(fs.persianName, fontSize = 11.sp) })
                    }
                }
                Text("ضمائم و قطعات سلاح:", color = NesTextMuted, fontSize = 11.sp)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    LabAttachment.entries.forEach { att ->
                        val active = att in customAttachments
                        FilterChip(
                            selected = active,
                            onClick = { if (active) customAttachments.remove(att) else customAttachments.add(att) },
                            label = { Text(att.persianName, fontSize = 11.sp) }
                        )
                    }
                }
                ColorSwatchRow("رنگ بدنه", c1) { c1 = it }
                ColorSwatchRow("رنگ لوله/قطعه", c2) { c2 = it }
                ColorSwatchRow("رنگ انرژی و شلیک", c3) { c3 = it }

                LabStatSlider("قدرت ضربه (دمیج)", dmg) { dmg = it }
                LabStatSlider("برد و فاصله شلیک", range) { range = it }
                LabStatSlider("سرعت حرکت گلوله", speed) { speed = it }
                LabStatSlider("سرعت شلیک (نرخ آتش)", rate) { rate = it }
                LabStatSlider("نفوذ و اندازه تیر", pierce) { pierce = it }

                Text("عنصر و افکت‌ها:", color = NesTextMuted, fontSize = 11.sp)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(selected = explosive, onClick = { explosive = !explosive }, label = { Text("انفجاری", fontSize = 11.sp) })
                    FilterChip(selected = burn, onClick = { burn = !burn }, label = { Text("سوختن", fontSize = 11.sp) })
                    FilterChip(selected = freeze, onClick = { freeze = !freeze }, label = { Text("انجماد", fontSize = 11.sp) })
                    FilterChip(selected = poison, onClick = { poison = !poison }, label = { Text("سم", fontSize = 11.sp) })
                    FilterChip(selected = chain, onClick = { chain = !chain }, label = { Text("صاعقه زنجیری", fontSize = 11.sp) })
                }
                Spacer(modifier = Modifier.height(8.dp))
                TactileArcadeButton(
                    text = "ساخت و تجهیز سلاح (${LabFusionSystem.CUSTOM_WEAPON_COST} سکه)",
                    icon = Icons.Filled.Science,
                    topColor = NesCyanDash,
                    bevelColor = Color(0xFF0369A1),
                    onClick = {
                        onCreate(preview.copy(id = "cw_${System.currentTimeMillis()}"), LabFusionSystem.CUSTOM_WEAPON_COST)
                    },
                    modifier = Modifier.fillMaxWidth().testTag("lab_create_custom_weapon_btn")
                )
            }
        }
    }
}

@Composable
private fun CustomHeroCreatorSection(
    hud: HudSnapshot,
    onCreate: (CustomLabHero, Int) -> Unit,
    onEquip: (String?) -> Unit,
    onDelete: (String) -> Unit
) {
    var name by remember { mutableStateOf("قهرمان سایبری") }
    var suit by remember { mutableStateOf(0xFF0EA5E9L) }
    var hat by remember { mutableStateOf(0xFFEF4444L) }
    var cape by remember { mutableStateOf(0xFFFACC15L) }
    var visor by remember { mutableStateOf(0xFF22D3EEL) }
    var aura by remember { mutableStateOf(0xFF2DD4BFL) }
    var hatStyle by remember { mutableStateOf(HatStyle.CYBER_HELM) }
    var hasCape by remember { mutableStateOf(true) }
    var hasVisor by remember { mutableStateOf(true) }
    val traits = remember { mutableStateListOf(LabTrait.AUTO_SHIELD, LabTrait.SPEED_SURGE) }
    var hp by remember { mutableIntStateOf(70) }
    var speed by remember { mutableIntStateOf(70) }
    var jump by remember { mutableIntStateOf(70) }

    val preview = CustomLabHero(
        id = "hero_preview", name = name, suitColorArgb = suit, hatColorArgb = hat,
        capeColorArgb = cape, visorColorArgb = visor, auraColorArgb = aura,
        hatStyle = hatStyle, hasCape = hasCape, hasVisor = hasVisor,
        traits = traits.toSet(), hpSlider = hp, speedSlider = speed, jumpSlider = jump
    )

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            SolidConsoleCard(borderColor = Color(aura)) {
                Text("سازنده شخصیت دلخواه (ظاهر + قدرت ۰ تا ۱۰۰)", color = NesTextWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Spacer(modifier = Modifier.height(6.dp))
                LabHeroPreviewBox(hero = preview)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    "جان اضافه: +${preview.bonusMaxHp} | پرش هوایی: ${preview.airJumps} | ویژگی‌ها: ${traits.size}",
                    color = NesGold, fontSize = 11.sp, fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text("قالب‌های آماده و حرفه‌ای قهرمان:", color = NesCyanDash, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    LabHeroTemplate.entries.forEach { tpl ->
                        FilterChip(
                            selected = name == tpl.persianName,
                            onClick = {
                                name = tpl.persianName
                                suit = tpl.suitColorArgb
                                hat = tpl.hatColorArgb
                                cape = tpl.capeColorArgb
                                visor = tpl.visorColorArgb
                                aura = tpl.auraColorArgb
                                hatStyle = tpl.hatStyle
                                hasCape = tpl.hasCape
                                hasVisor = tpl.hasVisor
                                traits.clear()
                                traits.addAll(tpl.traits)
                                hp = tpl.hpSlider
                                speed = tpl.speedSlider
                                jump = tpl.jumpSlider
                            },
                            label = { Text(tpl.persianName, fontSize = 11.sp) },
                            modifier = Modifier.testTag("lab_hero_tpl_${tpl.name.lowercase()}")
                        )
                    }
                }
                OutlinedTextField(
                    value = name,
                    onValueChange = { if (it.length <= 24) name = it },
                    label = { Text("نام شخصیت") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                ColorSwatchRow("رنگ لباس", suit) { suit = it }
                ColorSwatchRow("رنگ کلاه/کلاه‌خود", hat) { hat = it }
                ColorSwatchRow("رنگ شنل", cape) { cape = it }
                ColorSwatchRow("رنگ ویزور", visor) { visor = it }
                ColorSwatchRow("رنگ هاله", aura) { aura = it }

                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(selected = hasCape, onClick = { hasCape = !hasCape }, label = { Text("شنل") })
                    FilterChip(selected = hasVisor, onClick = { hasVisor = !hasVisor }, label = { Text("ویزور") })
                    FilterChip(selected = hatStyle == HatStyle.ROYAL_CROWN, onClick = { hatStyle = HatStyle.ROYAL_CROWN }, label = { Text("تاج") })
                    FilterChip(selected = hatStyle == HatStyle.WIZARD_HAT, onClick = { hatStyle = HatStyle.WIZARD_HAT }, label = { Text("کلاه جادو") })
                    FilterChip(selected = hatStyle == HatStyle.CYBER_HELM, onClick = { hatStyle = HatStyle.CYBER_HELM }, label = { Text("کلاه‌خود") })
                }

                LabStatSlider("مقاومت و جان (HP)", hp) { hp = it }
                LabStatSlider("سرعت حرکت", speed) { speed = it }
                LabStatSlider("قدرت پرش", jump) { jump = it }

                Text("قدرت‌های ذاتی شخصیت:", color = NesTextMuted, fontSize = 11.sp)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    LabTrait.entries.forEach { tr ->
                        val active = tr in traits
                        FilterChip(
                            selected = active,
                            onClick = { if (active) traits.remove(tr) else if (traits.size < 4) traits.add(tr) },
                            label = { Text(tr.persianName, fontSize = 11.sp) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                TactileArcadeButton(
                    text = "ساخت و فعال‌سازی قهرمان (${LabFusionSystem.CUSTOM_HERO_COST} سکه)",
                    icon = Icons.Filled.AutoAwesome,
                    topColor = NesPipeGreen,
                    bevelColor = Color(0xFF15803D),
                    onClick = {
                        onCreate(preview.copy(id = "ch_${System.currentTimeMillis()}"), LabFusionSystem.CUSTOM_HERO_COST)
                    },
                    modifier = Modifier.fillMaxWidth().testTag("lab_create_hero_btn")
                )
            }
        }

        items(hud.progression.customHeroes.reversed(), key = { it.id }) { ch ->
            val equipped = hud.progression.equippedLabHeroId == ch.id
            SolidConsoleCard(borderColor = if (equipped) NesPipeGreen else Color(ch.auraColorArgb)) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(ch.name, color = NesTextWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text("جان +${ch.bonusMaxHp} • پرش ${ch.airJumps}× • ${ch.traits.size} ویژگی", color = NesTextMuted, fontSize = 11.sp)
                    }
                    IconButton(onClick = { onEquip(if (equipped) null else ch.id) }) {
                        Icon(
                            Icons.Filled.CheckCircle,
                            contentDescription = "انتخاب قهرمان",
                            tint = if (equipped) NesPipeGreen else NesTextMuted
                        )
                    }
                    IconButton(onClick = { onDelete(ch.id) }) {
                        Icon(Icons.Filled.Delete, contentDescription = "حذف قهرمان", tint = Color(0xFFFB7185))
                    }
                }
            }
        }
    }
}

@Composable
private fun PartsAssemblerSection(
    onCreate: (CustomLabWeapon, Int) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var stock by remember { mutableStateOf(LabStockPart.TACTICAL) }
    var receiver by remember { mutableStateOf(LabReceiverPart.ASSAULT) }
    var barrel by remember { mutableStateOf(LabBarrelPart.LONG_RAIL) }
    var mag by remember { mutableStateOf(LabMagPart.CURVED_30) }
    var optic by remember { mutableStateOf(LabOpticPart.SNIPER_SCOPE) }
    var muzzle by remember { mutableStateOf(LabMuzzlePart.COMPENSATOR) }

    var autoTune by remember { mutableStateOf(true) }
    var manualFireStyle by remember { mutableStateOf(LabFireStyle.SINGLE) }
    var manualDmg by remember { mutableIntStateOf(72) }
    var manualRng by remember { mutableIntStateOf(72) }
    var manualSpd by remember { mutableIntStateOf(72) }
    var manualRate by remember { mutableIntStateOf(65) }
    var manualPierce by remember { mutableIntStateOf(55) }
    var manualExp by remember { mutableStateOf(false) }
    var manualBurn by remember { mutableStateOf(false) }
    var manualFreeze by remember { mutableStateOf(false) }
    var manualPoison by remember { mutableStateOf(false) }
    var manualChain by remember { mutableStateOf(true) }

    val parts = remember(stock, receiver, barrel, mag, optic, muzzle) {
        WeaponPartsAssembly(stock, receiver, barrel, mag, optic, muzzle)
    }
    val preview = remember(
        parts, name, autoTune, manualFireStyle, manualDmg, manualRng,
        manualSpd, manualRate, manualPierce, manualExp, manualBurn, manualFreeze, manualPoison, manualChain
    ) {
        LabFusionSystem.buildWeaponFromParts(
            parts = parts,
            customName = name,
            autoTune = autoTune,
            manualFireStyle = manualFireStyle,
            manualDamage = manualDmg,
            manualRange = manualRng,
            manualSpeed = manualSpd,
            manualRate = manualRate,
            manualPierce = manualPierce,
            manualExplosive = manualExp,
            manualBurn = manualBurn,
            manualFreeze = manualFreeze,
            manualPoison = manualPoison,
            manualChain = manualChain,
            id = "asm_preview"
        )
    }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            SolidConsoleCard(borderColor = Color(preview.glowColorArgb)) {
                Text("سرهم‌کردن قطعات سلاح (قنداق، بدنه، لوله، خشاب، دوربین، دهانه)", color = NesTextWhite, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                Spacer(modifier = Modifier.height(6.dp))
                LabWeaponPreviewBox(weapon = preview)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    "دمیج: ${preview.effectiveDamage} | قدرت: ${preview.powerRating} | شلیک: ${preview.fireStyle.persianName}",
                    color = NesGold, fontSize = 11.sp, fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = autoTune,
                        onClick = { autoTune = true },
                        label = { Text("تنظیم خودکار از روی قطعات", fontSize = 11.sp) },
                        modifier = Modifier.testTag("lab_parts_auto_toggle")
                    )
                    FilterChip(
                        selected = !autoTune,
                        onClick = { autoTune = false },
                        label = { Text("تنظیم دستی ۰ تا ۱۰۰", fontSize = 11.sp) },
                        modifier = Modifier.testTag("lab_parts_manual_toggle")
                    )
                }
                OutlinedTextField(
                    value = name,
                    onValueChange = { if (it.length <= 24) name = it },
                    label = { Text("نام سلاح (دلخواه)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("lab_parts_name_input")
                )
                Spacer(modifier = Modifier.height(6.dp))

                Text("قنداق:", color = NesTextMuted, fontSize = 11.sp)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    LabStockPart.entries.forEach { p ->
                        FilterChip(selected = stock == p, onClick = { stock = p }, label = { Text(p.persianName, fontSize = 11.sp) })
                    }
                }
                Text("بدنه / گیرنده:", color = NesTextMuted, fontSize = 11.sp)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    LabReceiverPart.entries.forEach { p ->
                        FilterChip(selected = receiver == p, onClick = { receiver = p }, label = { Text(p.persianName, fontSize = 11.sp) })
                    }
                }
                Text("لوله:", color = NesTextMuted, fontSize = 11.sp)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    LabBarrelPart.entries.forEach { p ->
                        FilterChip(selected = barrel == p, onClick = { barrel = p }, label = { Text(p.persianName, fontSize = 11.sp) })
                    }
                }
                Text("خشاب:", color = NesTextMuted, fontSize = 11.sp)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    LabMagPart.entries.forEach { p ->
                        FilterChip(selected = mag == p, onClick = { mag = p }, label = { Text(p.persianName, fontSize = 11.sp) })
                    }
                }
                Text("دوربین / نشانه:", color = NesTextMuted, fontSize = 11.sp)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    LabOpticPart.entries.forEach { p ->
                        FilterChip(selected = optic == p, onClick = { optic = p }, label = { Text(p.persianName, fontSize = 11.sp) })
                    }
                }
                Text("دهانه / سرلوله:", color = NesTextMuted, fontSize = 11.sp)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    LabMuzzlePart.entries.forEach { p ->
                        FilterChip(selected = muzzle == p, onClick = { muzzle = p }, label = { Text(p.persianName, fontSize = 11.sp) })
                    }
                }

                if (!autoTune) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("سبک شلیک دستی:", color = NesTextMuted, fontSize = 11.sp)
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        LabFireStyle.entries.forEach { fs ->
                            FilterChip(selected = manualFireStyle == fs, onClick = { manualFireStyle = fs }, label = { Text(fs.persianName, fontSize = 11.sp) })
                        }
                    }
                    LabStatSlider("دمیج", manualDmg) { manualDmg = it }
                    LabStatSlider("برد", manualRng) { manualRng = it }
                    LabStatSlider("سرعت گلوله", manualSpd) { manualSpd = it }
                    LabStatSlider("سرعت شلیک", manualRate) { manualRate = it }
                    LabStatSlider("نفوذ و اندازه", manualPierce) { manualPierce = it }
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(selected = manualExp, onClick = { manualExp = !manualExp }, label = { Text("انفجاری", fontSize = 11.sp) })
                        FilterChip(selected = manualBurn, onClick = { manualBurn = !manualBurn }, label = { Text("سوختن", fontSize = 11.sp) })
                        FilterChip(selected = manualFreeze, onClick = { manualFreeze = !manualFreeze }, label = { Text("انجماد", fontSize = 11.sp) })
                        FilterChip(selected = manualPoison, onClick = { manualPoison = !manualPoison }, label = { Text("سم", fontSize = 11.sp) })
                        FilterChip(selected = manualChain, onClick = { manualChain = !manualChain }, label = { Text("صاعقه", fontSize = 11.sp) })
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                TactileArcadeButton(
                    text = "مونتاژ و تجهیز سلاح (${LabFusionSystem.CUSTOM_WEAPON_COST} سکه)",
                    icon = Icons.Filled.Science,
                    topColor = Color(0xFF0D9488),
                    bevelColor = Color(0xFF115E59),
                    onClick = {
                        onCreate(preview.copy(id = "asm_${System.currentTimeMillis()}"), LabFusionSystem.CUSTOM_WEAPON_COST)
                    },
                    modifier = Modifier.fillMaxWidth().testTag("lab_parts_create_btn")
                )
            }
        }
    }
}

@Composable
private fun ColorSwatchRow(label: String, selected: Long, onPick: (Long) -> Unit) {
    Column(modifier = Modifier.padding(vertical = 3.dp)) {
        Text(label, color = NesTextMuted, fontSize = 11.sp)
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()).padding(top = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            LabFusionSystem.paletteSwatches.forEach { argb ->
                val active = argb == selected
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(if (active) 32.dp else 28.dp)
                        .clip(CircleShape)
                        .background(Color(argb))
                        .border(if (active) 2.5.dp else 1.dp, if (active) Color.White else LobbyBorderCrisp, CircleShape)
                        .clickable { onPick(argb) }
                )
            }
        }
    }
}

@Composable
private fun LabStatSlider(label: String, value: Int, onChange: (Int) -> Unit) {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, color = NesTextWhite, fontSize = 11.sp)
            Text("$value / 100", color = NesGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
        Slider(
            value = value.toFloat(),
            onValueChange = { onChange(it.roundToInt().coerceIn(0, 100)) },
            valueRange = 0f..100f,
            colors = SliderDefaults.colors(thumbColor = NesCyanDash, activeTrackColor = Color(0xFF2DD4BF))
        )
    }
}
