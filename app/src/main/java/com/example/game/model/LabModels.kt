package com.example.game.model

import kotlin.math.roundToInt

enum class LabFireStyle(val persianName: String, val shortTag: String) {
    HYBRID_FUSION("شلیک ترکیبی هوشمند", "HYBRID"),
    SINGLE("تک‌تیر انرژی", "SINGLE"),
    BURST("رگبار ۳تایی", "BURST"),
    SPREAD("پخش شاتگانی", "SPREAD"),
    LASER_BEAM("پرتو لیزر خطی", "LASER"),
    ARC_LOB("پرتاب قوسی انفجاری", "ARC"),
    SWORD_WAVE("موج شمشیر", "WAVE")
}

/**
 * Unified, brand-new firing archetype synthesized automatically from the combined source weapons.
 * Never dumps multiple old projectiles separately; always fires ONE distinct hybrid signature.
 */
enum class HybridArchetype(
    val persianName: String,
    val description: String,
    val colorArgb: Long
) {
    NOVA_BEAM("پرتو نوا (لیزر انفجاری)", "یک پرتو انرژی پهن با انفجار نقطه‌ای در انتها", 0xFFF43F5EL),
    HELIX_ORB("گوی مارپیچ پلاسما", "یک گوی چرخان با دنباله دوگانه و نفوذ بالا", 0xFF38BDF8L),
    CLUSTER_LANCE("نیزه خوشه‌ای", "یک نیزه سنگین که هنگام برخورد موج انفجار می‌سازد", 0xFFFB923CL),
    VORTEX_ROUND("گلوله گرداب", "موج انرژی چرخان با کمانه هوشمند و مکش ضربه", 0xFFA78BFAL),
    FROSTFIRE_SURGE("موج یخ و آتش", "شلیک دوگانه آتشین-یخی با انجماد و سوختن همزمان", 0xFF22D3EEL),
    RAIL_ARC_BOLT("تیغ صاعقه ریل", "تیر خط‌کش با سرعت فوق‌العاده و زنجیره برق", 0xFFFACC15L),
    RICOCHET_WAVE("موج تیغه کمانه‌زن", "هلال انرژی پرسرعت که از دیوار و زمین کمانه می‌کند", 0xFF4ADE80L),
    METEOR_SHARD("شهاب‌پاره‌ی سنگین", "گلوله قوسی درخشان با قدرت تخریب گسترده", 0xFFEF4444L)
}

enum class LabStockPart(val persianName: String) {
    TACTICAL("تاکتیکی مدرن"),
    FOLDING("تاشو سبک"),
    SNIPER_HEAVY("تک‌تیرانداز سنگین"),
    SKELETON("اسکلتی سریع"),
    NONE("بدون قنداق")
}

enum class LabReceiverPart(val persianName: String) {
    ASSAULT("تهاجمی کلاسیک"),
    BULLPUP("بول‌پاپ فشرده"),
    HEAVY_CANNON("توپ سنگین"),
    TWIN_CORE("دوقلوی هسته‌ای"),
    BLADE_HILT("دسته شمشیر انرژی")
}

enum class LabBarrelPart(val persianName: String) {
    CARBINE("متوسط دقیق"),
    LONG_RAIL("بلند ریل‌گان"),
    SHORT_SMG("کوتاه پرسرعت"),
    HEAVY_PLASMA("پلاسمایی پهن"),
    ENERGY_BLADE("تیغه انرژی بلند")
}

enum class LabMagPart(val persianName: String) {
    CURVED_30("منحنی تاکتیکی"),
    DRUM_HEAVY("خشاب دایره‌ای بزرگ"),
    EXTENDED("بلند دوبرابر"),
    ENERGY_CELL("کپسول انرژی"),
    NONE("بدون خشاب")
}

enum class LabOpticPart(val persianName: String) {
    IRON("مگسک ساده"),
    RED_DOT("رد دات هولوگرام"),
    ACOG_SCOPE("دوربین میان‌برد"),
    SNIPER_SCOPE("دوربین دوربرد")
}

enum class LabMuzzlePart(val persianName: String) {
    STANDARD("استاندارد"),
    SILENCER("صداخفه‌کن"),
    COMPENSATOR("شعله‌پخش‌کن"),
    LAUNCHER_TIP("دهانه انفجاری"),
    BAYONET_TIP("سرنیزه برنده")
}

data class WeaponPartsAssembly(
    val stock: LabStockPart = LabStockPart.TACTICAL,
    val receiver: LabReceiverPart = LabReceiverPart.ASSAULT,
    val barrel: LabBarrelPart = LabBarrelPart.CARBINE,
    val mag: LabMagPart = LabMagPart.CURVED_30,
    val optic: LabOpticPart = LabOpticPart.RED_DOT,
    val muzzle: LabMuzzlePart = LabMuzzlePart.COMPENSATOR
) {
    fun encode(): String = listOf(stock.name, receiver.name, barrel.name, mag.name, optic.name, muzzle.name).joinToString("|")

    companion object {
        fun decode(raw: String?): WeaponPartsAssembly? {
            if (raw.isNullOrBlank()) return null
            val t = raw.split("|")
            if (t.size < 6) return null
            return WeaponPartsAssembly(
                stock = LabStockPart.entries.firstOrNull { it.name == t[0] } ?: LabStockPart.TACTICAL,
                receiver = LabReceiverPart.entries.firstOrNull { it.name == t[1] } ?: LabReceiverPart.ASSAULT,
                barrel = LabBarrelPart.entries.firstOrNull { it.name == t[2] } ?: LabBarrelPart.CARBINE,
                mag = LabMagPart.entries.firstOrNull { it.name == t[3] } ?: LabMagPart.CURVED_30,
                optic = LabOpticPart.entries.firstOrNull { it.name == t[4] } ?: LabOpticPart.RED_DOT,
                muzzle = LabMuzzlePart.entries.firstOrNull { it.name == t[5] } ?: LabMuzzlePart.COMPENSATOR
            )
        }
    }
}

enum class LabHeroTemplate(
    val persianName: String,
    val shortDesc: String,
    val suitColorArgb: Long,
    val hatColorArgb: Long,
    val capeColorArgb: Long,
    val visorColorArgb: Long,
    val auraColorArgb: Long,
    val hatStyle: HatStyle,
    val hasCape: Boolean,
    val hasVisor: Boolean,
    val traits: Set<LabTrait>,
    val hpSlider: Int,
    val speedSlider: Int,
    val jumpSlider: Int
) {
    CYBER_NINJA(
        "نینجا سایبری", "سریع و مرگبار",
        0xFF0F172AL, 0xFF1E293BL, 0xFF22D3EEL, 0xFF00F5D4L, 0xFF06B6D4L,
        HatStyle.CYBER_HELM, true, true,
        setOf(LabTrait.SPEED_SURGE, LabTrait.TRIPLE_JUMP, LabTrait.SHADOW_CLOAK),
        58, 95, 92
    ),
    TACTICAL_COMMANDO(
        "کماندو تاکتیکی", "متوازن و زره‌پوش",
        0xFF334155L, 0xFF1E293BL, 0xFF64748BL, 0xFFFACC15L, 0xFF38BDF8L,
        HatStyle.CYBER_HELM, false, true,
        setOf(LabTrait.EXTRA_HP, LabTrait.AUTO_SHIELD),
        85, 72, 68
    ),
    ARMORED_KNIGHT(
        "شوالیه زرهی", "مقاوم و شمشیرزن",
        0xFF475569L, 0xFFF59E0BL, 0xFFDC2626L, 0xFFE2E8F0L, 0xFFFACC15L,
        HatStyle.ROYAL_CROWN, true, true,
        setOf(LabTrait.EXTRA_HP, LabTrait.AUTO_SHIELD, LabTrait.SWORD_MASTER),
        96, 60, 62
    ),
    COSMIC_MAGE(
        "جادوگر کیهانی", "برق و سحر پیشرفته",
        0xFF312E81L, 0xFF7C3AEDL, 0xFFC084FCL, 0xFFFDE047L, 0xFFA78BFAL,
        HatStyle.WIZARD_HAT, true, false,
        setOf(LabTrait.VOLT_CHAIN, LabTrait.TRIPLE_JUMP, LabTrait.AUTO_SHIELD),
        68, 76, 86
    ),
    FROST_RANGER(
        "رنجر یخی", "سرد و دقیق",
        0xFF0284C7L, 0xFFBAE6FDL, 0xFF0EA5E9L, 0xFFE0F2FEL, 0xFF7DD3FCL,
        HatStyle.CYBER_HELM, true, true,
        setOf(LabTrait.FROST_TOUCH, LabTrait.SPEED_SURGE),
        74, 82, 78
    ),
    INFERNO_TITAN(
        "تایتان آتشین", "مخرب و قدرتمند",
        0xFF7F1D1DL, 0xFFEF4444L, 0xFFFB923CL, 0xFFFDE047L, 0xFFF97316L,
        HatStyle.ROYAL_CROWN, true, true,
        setOf(LabTrait.FLAME_AURA, LabTrait.EXTRA_HP),
        94, 68, 65
    ),
    MECH_BOT(
        "ربات مکانیکی", "سایبورگ زره‌سنگین",
        0xFF0D9488L, 0xFFCBD5E1L, 0xFF1E293BL, 0xFF4ADE80L, 0xFF2DD4BFL,
        HatStyle.CYBER_HELM, false, true,
        setOf(LabTrait.AUTO_SHIELD, LabTrait.VOLT_CHAIN, LabTrait.EXTRA_HP),
        92, 74, 70
    )
}

enum class LabWeaponShape(val persianName: String) {
    PULSE_RIFLE("تفنگ تهاجمی"),
    PLASMA_CANNON("توپ پلاسما"),
    RAIL_BLADE("شمشیر ریل‌گان"),
    ORBIT_BLASTER("نارنجک‌انداز"),
    DUAL_FUSION("تفنگ دوقلو"),
    ENERGY_HAMMER("چکش جنگی")
}

enum class LabAttachment(val persianName: String) {
    SCOPE("دوربین"),
    EXTENDED_MAG("خشاب بزرگ"),
    MUZZLE_BRAKE("صداخفه‌کن"),
    UNDERSLUNG_LAUNCHER("زیرلول انفجاری"),
    ENERGY_CORE("هسته انرژی"),
    BAYONET("سرنیزه")
}

enum class LabTrait(val persianName: String, val shortDesc: String, val colorArgb: Long) {
    EXTRA_HP("جان اضافه", "+60 HP", 0xFF4ADE80L),
    SPEED_SURGE("سرعت توربو", "دویدن سریع‌تر", 0xFF38BDF8L),
    TRIPLE_JUMP("پرش سه‌گانه", "پرش اضافه در هوا", 0xFF34D399L),
    AUTO_SHIELD("سپر خودکار", "سپر انرژی از ابتدا", 0xFF22D3EEL),
    FLAME_AURA("هاله آتشین", "گلوله‌های سوزان", 0xFFFB923CL),
    FROST_TOUCH("لمس یخی", "قدرت انجماد دشمن", 0xFF7DD3FCL),
    VOLT_CHAIN("صاعقه زنجیری", "قدرت الکتریکی", 0xFFFACC15L),
    SHADOW_CLOAK("شنل سایه", "قدرت سایه و نفوذ", 0xFFA78BFAL),
    SWORD_MASTER("استاد شمشیر", "شمشیر انرژی فعال", 0xFF67E8F9L)
}

data class CustomLabWeapon(
    val id: String,
    val name: String,
    val sourceWeapons: List<WeaponType> = emptyList(),
    val fireStyle: LabFireStyle = LabFireStyle.SINGLE,
    val shape: LabWeaponShape = LabWeaponShape.PULSE_RIFLE,
    val element: ElementType? = null,
    val primaryColorArgb: Long = 0xFF22D3EEL,
    val secondaryColorArgb: Long = 0xFF818CF8L,
    val glowColorArgb: Long = 0xFFFACC15L,
    val damageSlider: Int = 60,
    val rangeSlider: Int = 65,
    val speedSlider: Int = 65,
    val fireRateSlider: Int = 60,
    val pierceSizeSlider: Int = 50,
    val explosive: Boolean = false,
    val burn: Boolean = false,
    val freeze: Boolean = false,
    val poison: Boolean = false,
    val chainLightning: Boolean = false,
    val attachments: Set<LabAttachment> = emptySet(),
    val hybridArchetype: HybridArchetype? = null,
    val parts: WeaponPartsAssembly? = null
) {
    val isFused: Boolean get() = sourceWeapons.size >= 2

    val resolvedHybridArchetype: HybridArchetype
        get() = hybridArchetype ?: LabFusionSystem.detectHybridArchetype(
            sources = sourceWeapons,
            burn = burn,
            freeze = freeze,
            poison = poison,
            explosive = explosive,
            chainLightning = chainLightning,
            shape = shape
        )

    val effectiveDamage: Int
        get() = (2 + (damageSlider.coerceIn(0, 100) / 10f) + if (isFused) sourceWeapons.size else 0).roundToInt().coerceAtLeast(1)

    val effectiveFireInterval: Float
        get() = (0.48f - (fireRateSlider.coerceIn(0, 100) / 100f) * 0.40f).coerceIn(0.06f, 0.55f)

    val effectiveProjectileSpeed: Float
        get() = 180f + (speedSlider.coerceIn(0, 100) / 100f) * 280f

    val effectiveLifeSec: Float
        get() = 0.25f + (rangeSlider.coerceIn(0, 100) / 100f) * 1.65f

    val effectivePellets: Int
        get() = when (fireStyle) {
            LabFireStyle.SPREAD -> (3 + pierceSizeSlider / 25).coerceIn(3, 7)
            LabFireStyle.BURST -> 3
            LabFireStyle.SWORD_WAVE -> if (sourceWeapons.size >= 3) 2 else 1
            else -> 1
        }

    val effectiveSpreadRad: Float
        get() = when (fireStyle) {
            LabFireStyle.SPREAD -> 0.24f
            LabFireStyle.BURST -> 0.08f
            else -> 0.02f
        }

    val effectivePierce: Int
        get() = (pierceSizeSlider.coerceIn(0, 100) / 18).coerceIn(0, 8)

    val effectiveBulletRadius: Float
        get() = 2.6f + (pierceSizeSlider.coerceIn(0, 100) / 100f) * 3.8f

    val effectiveExplosiveRadius: Float
        get() = if (explosive) 36f + (pierceSizeSlider.coerceIn(0, 100) / 100f) * 30f else 0f

    val powerRating: Int
        get() {
            val base = (damageSlider + rangeSlider + speedSlider + fireRateSlider + pierceSizeSlider) / 5
            val fx = (if (explosive) 12 else 0) + (if (burn) 6 else 0) + (if (freeze) 6 else 0) +
                (if (poison) 6 else 0) + (if (chainLightning) 10 else 0) +
                (sourceWeapons.size * 5) + (attachments.size * 4) +
                (if (fireStyle == LabFireStyle.HYBRID_FUSION) 10 else 0)
            return (base + fx).coerceIn(10, 180)
        }
}

data class CustomLabPower(
    val id: String,
    val name: String,
    val elements: List<ElementType> = listOf(ElementType.FIRE),
    val magic: MagicType = MagicType.LIGHTNING,
    val activePower: HeroActivePower = HeroActivePower.LIGHTNING_STRIKE,
    val swordEnhanced: Boolean = false,
    val colorArgb: Long = 0xFFC084FCL,
    val powerSlider: Int = 70,
    val radiusSlider: Int = 65,
    val cooldownSlider: Int = 60
) {
    val damageBonusPct: Float get() = 0.08f + (powerSlider.coerceIn(0, 100) / 100f) * 0.42f
    val cooldownReductionPct: Float get() = (cooldownSlider.coerceIn(0, 100) / 100f) * 0.35f
    val primaryElement: ElementType get() = elements.firstOrNull() ?: ElementType.FIRE
    val secondaryElement: ElementType? get() = elements.getOrNull(1)
    val summaryText: String
        get() = buildString {
            append(elements.joinToString(" + ") { it.persianName })
            if (magic != MagicType.NONE) append(" • ${magic.persianName}")
            if (swordEnhanced) append(" • شمشیر ترکیبی")
        }
}

data class CustomLabHero(
    val id: String,
    val name: String,
    val suitColorArgb: Long = 0xFF0EA5E9L,
    val hatColorArgb: Long = 0xFFEF4444L,
    val capeColorArgb: Long = 0xFFFACC15L,
    val visorColorArgb: Long = 0xFF22D3EEL,
    val auraColorArgb: Long = 0xFF2DD4BFL,
    val hatStyle: HatStyle = HatStyle.CYBER_HELM,
    val hasCape: Boolean = true,
    val hasVisor: Boolean = true,
    val traits: Set<LabTrait> = setOf(LabTrait.AUTO_SHIELD, LabTrait.SPEED_SURGE),
    val hpSlider: Int = 65,
    val speedSlider: Int = 60,
    val jumpSlider: Int = 60
) {
    val bonusMaxHp: Int
        get() = ((hpSlider.coerceIn(0, 100) / 100f) * 140f).roundToInt() +
            (if (LabTrait.EXTRA_HP in traits) 60 else 0)

    val speedBoostSeconds: Float
        get() = if (LabTrait.SPEED_SURGE in traits || speedSlider >= 70) 8f else 0f

    val airJumps: Int
        get() = when {
            LabTrait.TRIPLE_JUMP in traits || jumpSlider >= 80 -> 3
            jumpSlider >= 45 -> 2
            else -> 1
        }
}

object LabFusionSystem {
    const val CUSTOM_WEAPON_COST = 80
    const val CUSTOM_POWER_COST = 50
    const val CUSTOM_HERO_COST = 60

    val paletteSwatches: List<Long> = listOf(
        0xFF22D3EEL, 0xFF38BDF8L, 0xFF818CF8L, 0xFFA78BFAL,
        0xFFC084FCL, 0xFFF472B6L, 0xFFFB7185L, 0xFFEF4444L,
        0xFFFB923CL, 0xFFFACC15L, 0xFF4ADE80L, 0xFF2DD4BFL,
        0xFFE2E8F0L, 0xFFD97706L, 0xFF1E293BL, 0xFF0F172AL
    )

    fun fusionCost(weaponCount: Int): Int = when (weaponCount.coerceAtLeast(2)) {
        2 -> 60
        3 -> 120
        4 -> 220
        else -> 340
    }

    fun maxWeaponsForGold(gold: Int): Int = when {
        gold >= 340 -> 5
        gold >= 220 -> 4
        gold >= 120 -> 3
        else -> 2
    }

    fun blendArgb(colors: List<Long>): Long {
        if (colors.isEmpty()) return 0xFF22D3EEL
        var r = 0L
        var g = 0L
        var b = 0L
        colors.forEach { argb ->
            r += (argb shr 16) and 0xFF
            g += (argb shr 8) and 0xFF
            b += argb and 0xFF
        }
        val n = colors.size.toLong()
        return (0xFFL shl 24) or ((r / n) shl 16) or ((g / n) shl 8) or (b / n)
    }

    fun fuseWeapons(
        sources: List<WeaponType>,
        customName: String = "",
        preferredShape: LabWeaponShape? = null,
        preferredFireStyle: LabFireStyle? = null,
        preferredAttachments: Set<LabAttachment>? = null,
        overrideExplosive: Boolean? = null,
        overrideBurn: Boolean? = null,
        overrideFreeze: Boolean? = null,
        overridePoison: Boolean? = null,
        overrideChain: Boolean? = null,
        id: String = "fus_${System.currentTimeMillis()}"
    ): CustomLabWeapon {
        val picked = sources.distinct().take(5).ifEmpty { listOf(WeaponType.AK47, WeaponType.SHOTGUN) }
        val specs = picked.map { WeaponCatalog.specFor(it) }
        val avgDmg = specs.map { it.baseDamage }.average().toFloat()
        val avgSpeed = specs.map { it.projectileSpeed }.average().toFloat()
        val avgInterval = specs.map { it.fireInterval }.average().toFloat()
        val avgPierce = specs.map { it.pierceCount }.average().toFloat()

        val fusionBoost = 1f + (picked.size - 1) * 0.28f
        val damageSlider = ((avgDmg * fusionBoost / 12f) * 100f).roundToInt().coerceIn(35, 100)
        val speedSlider = (((avgSpeed * (1f + picked.size * 0.06f) - 180f) / 280f) * 100f).roundToInt().coerceIn(35, 100)
        val fireRateSlider = (((0.48f - (avgInterval * 0.85f)) / 0.40f) * 100f).roundToInt().coerceIn(30, 100)
        val rangeSlider = (55 + picked.size * 10).coerceIn(45, 100)
        val pierceSizeSlider = ((avgPierce * 16f) + 32f + picked.size * 8f).roundToInt().coerceIn(30, 100)

        val fireStyle = preferredFireStyle ?: LabFireStyle.HYBRID_FUSION

        val autoShape = when {
            picked.any { it == WeaponType.SWORD_BLADE || it == WeaponType.DUAL_KATANA } &&
                picked.none { it == WeaponType.AK47 || it == WeaponType.M4 || it == WeaponType.SHOTGUN } -> LabWeaponShape.RAIL_BLADE
            picked.any { it == WeaponType.WAR_HAMMER } && picked.size == 2 -> LabWeaponShape.ENERGY_HAMMER
            picked.size >= 3 -> LabWeaponShape.DUAL_FUSION
            picked.any { it == WeaponType.LASER || it == WeaponType.RAILGUN || it == WeaponType.PLASMA_SHOTGUN } -> LabWeaponShape.PLASMA_CANNON
            picked.any { it == WeaponType.RPG || it == WeaponType.GRENADE_LAUNCHER || it == WeaponType.CLUSTER_MORTAR } -> LabWeaponShape.ORBIT_BLASTER
            else -> LabWeaponShape.PULSE_RIFLE
        }
        val shape = preferredShape ?: autoShape

        val hasFire = picked.any { it == WeaponType.FLAMETHROWER || it == WeaponType.RPG }
        val hasIce = picked.any { it == WeaponType.FROST_CANNON }
        val hasVolt = picked.any { it == WeaponType.TESLA_COIL || it == WeaponType.LASER || it == WeaponType.RAILGUN }
        val hasExplosive = picked.any { it == WeaponType.RPG || it == WeaponType.GRENADE_LAUNCHER || it == WeaponType.CLUSTER_MORTAR || it == WeaponType.WAR_HAMMER }
        val hasPoison = picked.any { it == WeaponType.ELEMENT_STAFF }

        val finalExplosive = overrideExplosive ?: hasExplosive
        val finalBurn = overrideBurn ?: hasFire
        val finalFreeze = overrideFreeze ?: hasIce
        val finalPoison = overridePoison ?: hasPoison
        val finalChain = overrideChain ?: hasVolt

        val autoAttachments = buildSet {
            if (picked.any { it == WeaponType.CALIBER || it == WeaponType.M16 || it == WeaponType.RAILGUN }) add(LabAttachment.SCOPE)
            if (picked.any { it == WeaponType.MINIGUN || it == WeaponType.AK47 || it == WeaponType.MP4 || it == WeaponType.MP5 }) add(LabAttachment.EXTENDED_MAG)
            if (picked.any { it == WeaponType.HEAVY_PISTOL || it == WeaponType.UZI || it == WeaponType.M4 }) add(LabAttachment.MUZZLE_BRAKE)
            if (finalExplosive && shape != LabWeaponShape.ORBIT_BLASTER && shape != LabWeaponShape.ENERGY_HAMMER) add(LabAttachment.UNDERSLUNG_LAUNCHER)
            if (finalChain || finalBurn || finalFreeze || picked.any { it == WeaponType.LASER || it == WeaponType.ELEMENT_STAFF }) add(LabAttachment.ENERGY_CORE)
            if (picked.any { it == WeaponType.SWORD_BLADE || it == WeaponType.DUAL_KATANA } && shape != LabWeaponShape.RAIL_BLADE) add(LabAttachment.BAYONET)
        }
        val attachments = preferredAttachments ?: autoAttachments

        val element = when {
            finalBurn -> ElementType.FIRE
            finalFreeze -> ElementType.WATER
            finalChain -> ElementType.WIND
            finalExplosive -> ElementType.EARTH
            else -> null
        }

        val colors = picked.map { it.accentArgb }
        val primary = colors.first()
        val secondary = colors.getOrElse(1) { blendArgb(colors) }
        val glow = blendArgb(colors)

        val autoName = customName.trim().ifBlank {
            val archName = detectHybridArchetype(
                sources = picked,
                burn = finalBurn,
                freeze = finalFreeze,
                poison = finalPoison,
                explosive = finalExplosive,
                chainLightning = finalChain,
                shape = shape
            )
            if (picked.size == 2) "${archName.persianName.substringBefore(" (")} ${picked[0].shortTag}"
            else "ابر ${archName.persianName.substringBefore(" (")} ${picked.size}×"
        }

        val resolvedArch = detectHybridArchetype(
            sources = picked,
            burn = finalBurn,
            freeze = finalFreeze,
            poison = finalPoison,
            explosive = finalExplosive,
            chainLightning = finalChain,
            shape = shape
        )

        return CustomLabWeapon(
            id = id,
            name = autoName,
            sourceWeapons = picked,
            fireStyle = fireStyle,
            shape = shape,
            element = element,
            primaryColorArgb = primary,
            secondaryColorArgb = secondary,
            glowColorArgb = glow,
            damageSlider = damageSlider,
            rangeSlider = rangeSlider,
            speedSlider = speedSlider,
            fireRateSlider = fireRateSlider,
            pierceSizeSlider = pierceSizeSlider,
            explosive = finalExplosive,
            burn = finalBurn,
            freeze = finalFreeze,
            poison = finalPoison,
            chainLightning = finalChain,
            attachments = attachments,
            hybridArchetype = resolvedArch
        )
    }

    /**
     * Smart deterministic synthesis that analyzes the combined weapons, elements, and chassis
     * to select ONE cohesive, brand-new HybridArchetype rather than dumping old projectiles.
     */
    fun detectHybridArchetype(
        sources: List<WeaponType>,
        burn: Boolean = false,
        freeze: Boolean = false,
        poison: Boolean = false,
        explosive: Boolean = false,
        chainLightning: Boolean = false,
        shape: LabWeaponShape = LabWeaponShape.PULSE_RIFLE
    ): HybridArchetype {
        val specs = sources.map { WeaponCatalog.specFor(it) }
        val hasLaser = specs.any { it.isHitscanLaser }
        val hasMelee = specs.any { it.isMelee } || shape == LabWeaponShape.RAIL_BLADE || shape == LabWeaponShape.ENERGY_HAMMER
        val hasExplosive = explosive || sources.any { it in setOf(WeaponType.RPG, WeaponType.GRENADE_LAUNCHER, WeaponType.CLUSTER_MORTAR, WeaponType.WAR_HAMMER) }
        val hasSpread = sources.any { it == WeaponType.SHOTGUN || it == WeaponType.PLASMA_SHOTGUN }
        val hasIce = freeze || sources.any { it == WeaponType.FROST_CANNON }
        val hasFire = burn || sources.any { it == WeaponType.FLAMETHROWER }
        val hasVolt = chainLightning || sources.any { it == WeaponType.TESLA_COIL || it == WeaponType.RAILGUN }

        return when {
            hasIce && hasFire -> HybridArchetype.FROSTFIRE_SURGE
            hasLaser && hasExplosive -> HybridArchetype.NOVA_BEAM
            hasLaser && (hasVolt || sources.size >= 3) -> HybridArchetype.RAIL_ARC_BOLT
            hasMelee && hasExplosive -> HybridArchetype.CLUSTER_LANCE
            hasMelee -> HybridArchetype.RICOCHET_WAVE
            hasExplosive && hasSpread -> HybridArchetype.METEOR_SHARD
            hasSpread || poison -> HybridArchetype.VORTEX_ROUND
            hasVolt -> HybridArchetype.RAIL_ARC_BOLT
            else -> HybridArchetype.HELIX_ORB
        }
    }

    /**
     * Automatically derives balanced weapon stats, fire style, effects, and cohesive color harmony
     * from a player's assembled modular weapon parts.
     */
    fun buildWeaponFromParts(
        parts: WeaponPartsAssembly,
        customName: String = "",
        autoTune: Boolean = true,
        manualFireStyle: LabFireStyle = LabFireStyle.SINGLE,
        manualDamage: Int = 70,
        manualRange: Int = 70,
        manualSpeed: Int = 70,
        manualRate: Int = 65,
        manualPierce: Int = 55,
        manualExplosive: Boolean = false,
        manualBurn: Boolean = false,
        manualFreeze: Boolean = false,
        manualPoison: Boolean = false,
        manualChain: Boolean = false,
        primaryColorArgb: Long = 0xFF22D3EEL,
        secondaryColorArgb: Long = 0xFF818CF8L,
        glowColorArgb: Long = 0xFFFACC15L,
        id: String = "asm_${System.currentTimeMillis()}"
    ): CustomLabWeapon {
        var dmg = 45
        var rng = 50
        var spd = 55
        var rate = 55
        var prc = 40
        var exp = false
        var brn = false
        var frz = false
        var psn = false
        var chn = false

        when (parts.stock) {
            LabStockPart.TACTICAL -> { rng += 8; rate += 5 }
            LabStockPart.FOLDING -> { spd += 8; rate += 8 }
            LabStockPart.SNIPER_HEAVY -> { dmg += 14; rng += 18; prc += 12; rate -= 6 }
            LabStockPart.SKELETON -> { rate += 12; spd += 6 }
            LabStockPart.NONE -> { rate += 15; rng -= 10 }
        }
        when (parts.receiver) {
            LabReceiverPart.ASSAULT -> { dmg += 10; rate += 10 }
            LabReceiverPart.BULLPUP -> { rate += 16; spd += 10; rng += 4 }
            LabReceiverPart.HEAVY_CANNON -> { dmg += 26; prc += 16; exp = true; rate -= 8 }
            LabReceiverPart.TWIN_CORE -> { dmg += 20; chn = true; prc += 10 }
            LabReceiverPart.BLADE_HILT -> { dmg += 22; spd += 16; prc += 20 }
        }
        when (parts.barrel) {
            LabBarrelPart.CARBINE -> { rng += 10; spd += 8 }
            LabBarrelPart.LONG_RAIL -> { dmg += 16; rng += 26; spd += 24; prc += 18; chn = true }
            LabBarrelPart.SHORT_SMG -> { rate += 22; rng -= 8 }
            LabBarrelPart.HEAVY_PLASMA -> { dmg += 18; prc += 14; brn = true }
            LabBarrelPart.ENERGY_BLADE -> { dmg += 20; prc += 22; frz = true }
        }
        when (parts.mag) {
            LabMagPart.CURVED_30 -> { rate += 5 }
            LabMagPart.DRUM_HEAVY -> { dmg += 8; rate += 14; exp = true }
            LabMagPart.EXTENDED -> { rate += 12 }
            LabMagPart.ENERGY_CELL -> { spd += 12; chn = true }
            LabMagPart.NONE -> { spd += 8 }
        }
        when (parts.optic) {
            LabOpticPart.IRON -> { rate += 4 }
            LabOpticPart.RED_DOT -> { spd += 8; rate += 4 }
            LabOpticPart.ACOG_SCOPE -> { rng += 14; dmg += 6 }
            LabOpticPart.SNIPER_SCOPE -> { rng += 24; dmg += 12; prc += 10 }
        }
        when (parts.muzzle) {
            LabMuzzlePart.STANDARD -> {}
            LabMuzzlePart.SILENCER -> { spd += 6; rng += 8; psn = true }
            LabMuzzlePart.COMPENSATOR -> { rate += 10; dmg += 6 }
            LabMuzzlePart.LAUNCHER_TIP -> { exp = true; dmg += 14 }
            LabMuzzlePart.BAYONET_TIP -> { dmg += 10; prc += 12 }
        }

        val autoFireStyle = when {
            parts.receiver == LabReceiverPart.BLADE_HILT || parts.barrel == LabBarrelPart.ENERGY_BLADE -> LabFireStyle.SWORD_WAVE
            parts.barrel == LabBarrelPart.LONG_RAIL && parts.optic == LabOpticPart.SNIPER_SCOPE -> LabFireStyle.LASER_BEAM
            parts.muzzle == LabMuzzlePart.LAUNCHER_TIP || parts.receiver == LabReceiverPart.HEAVY_CANNON -> LabFireStyle.ARC_LOB
            parts.receiver == LabReceiverPart.TWIN_CORE -> LabFireStyle.HYBRID_FUSION
            parts.barrel == LabBarrelPart.SHORT_SMG || parts.mag == LabMagPart.DRUM_HEAVY -> LabFireStyle.BURST
            parts.barrel == LabBarrelPart.HEAVY_PLASMA -> LabFireStyle.SPREAD
            else -> LabFireStyle.SINGLE
        }

        val mappedShape = when (parts.receiver) {
            LabReceiverPart.BLADE_HILT -> LabWeaponShape.RAIL_BLADE
            LabReceiverPart.HEAVY_CANNON -> LabWeaponShape.PLASMA_CANNON
            LabReceiverPart.TWIN_CORE -> LabWeaponShape.DUAL_FUSION
            else -> LabWeaponShape.PULSE_RIFLE
        }

        val autoName = customName.trim().ifBlank {
            "${parts.receiver.persianName.substringBefore(" ")}-${parts.barrel.persianName.substringBefore(" ")}"
        }

        val autoAttachments = buildSet {
            if (parts.optic == LabOpticPart.ACOG_SCOPE || parts.optic == LabOpticPart.SNIPER_SCOPE) add(LabAttachment.SCOPE)
            if (parts.mag == LabMagPart.EXTENDED || parts.mag == LabMagPart.DRUM_HEAVY) add(LabAttachment.EXTENDED_MAG)
            if (parts.muzzle == LabMuzzlePart.SILENCER) add(LabAttachment.MUZZLE_BRAKE)
            if (parts.muzzle == LabMuzzlePart.LAUNCHER_TIP) add(LabAttachment.UNDERSLUNG_LAUNCHER)
            if (parts.muzzle == LabMuzzlePart.BAYONET_TIP) add(LabAttachment.BAYONET)
            if (parts.mag == LabMagPart.ENERGY_CELL || parts.receiver == LabReceiverPart.TWIN_CORE) add(LabAttachment.ENERGY_CORE)
        }

        val finalDmg = (if (autoTune) dmg else manualDamage).coerceIn(10, 100)
        val finalRng = (if (autoTune) rng else manualRange).coerceIn(10, 100)
        val finalSpd = (if (autoTune) spd else manualSpeed).coerceIn(10, 100)
        val finalRate = (if (autoTune) rate else manualRate).coerceIn(10, 100)
        val finalPrc = (if (autoTune) prc else manualPierce).coerceIn(10, 100)
        val finalExp = if (autoTune) exp else manualExplosive
        val finalBrn = if (autoTune) brn else manualBurn
        val finalFrz = if (autoTune) frz else manualFreeze
        val finalPsn = if (autoTune) psn else manualPoison
        val finalChn = if (autoTune) chn else manualChain
        val finalFire = if (autoTune) autoFireStyle else manualFireStyle

        val autoPalette = autoStyleWeaponColors(parts, finalExp, finalBrn, finalFrz, finalChn)

        return CustomLabWeapon(
            id = id,
            name = autoName,
            sourceWeapons = emptyList(),
            fireStyle = finalFire,
            shape = mappedShape,
            element = when {
                finalBrn -> ElementType.FIRE
                finalFrz -> ElementType.WATER
                finalChn -> ElementType.WIND
                finalExp -> ElementType.EARTH
                else -> null
            },
            primaryColorArgb = if (autoTune) autoPalette.first else primaryColorArgb,
            secondaryColorArgb = if (autoTune) autoPalette.second else secondaryColorArgb,
            glowColorArgb = if (autoTune) autoPalette.third else glowColorArgb,
            damageSlider = finalDmg,
            rangeSlider = finalRng,
            speedSlider = finalSpd,
            fireRateSlider = finalRate,
            pierceSizeSlider = finalPrc,
            explosive = finalExp,
            burn = finalBrn,
            freeze = finalFrz,
            poison = finalPsn,
            chainLightning = finalChn,
            attachments = autoAttachments,
            hybridArchetype = detectHybridArchetype(
                sources = emptyList(),
                burn = finalBrn,
                freeze = finalFrz,
                poison = finalPsn,
                explosive = finalExp,
                chainLightning = finalChn,
                shape = mappedShape
            ),
            parts = parts
        )
    }

    fun autoStyleWeaponColors(
        parts: WeaponPartsAssembly,
        explosive: Boolean,
        burn: Boolean,
        freeze: Boolean,
        chain: Boolean
    ): Triple<Long, Long, Long> = when {
        burn && freeze -> Triple(0xFF0EA5E9L, 0xFFEF4444L, 0xFFFDE047L)
        burn -> Triple(0xFFDC2626L, 0xFFFB923CL, 0xFFFDE047L)
        freeze -> Triple(0xFF0284C7L, 0xFF38BDF8L, 0xFFE0F2FEL)
        chain -> Triple(0xFF4F46E5L, 0xFF22D3EEL, 0xFFFACC15L)
        explosive -> Triple(0xFFD97706L, 0xFF475569L, 0xFFFB923CL)
        parts.receiver == LabReceiverPart.BLADE_HILT -> Triple(0xFF0D9488L, 0xFF94A3B8L, 0xFF2DD4BFL)
        else -> Triple(0xFF0EA5E9L, 0xFF64748BL, 0xFF22D3EEL)
    }

    fun fusePowers(
        elements: List<ElementType>,
        magic: MagicType,
        activePower: HeroActivePower,
        swordEnhanced: Boolean,
        customName: String = "",
        id: String = "pwr_${System.currentTimeMillis()}"
    ): CustomLabPower {
        val els = elements.distinct().take(3).ifEmpty { listOf(ElementType.FIRE) }
        val color = blendArgb(els.map { it.colorArgb } + listOf(magic.colorArgb))
        val name = customName.trim().ifBlank {
            if (els.size >= 2) "قدرت ${els[0].persianName}×${els[1].persianName}"
            else "قدرت ${els[0].persianName} پیشرفته"
        }
        return CustomLabPower(
            id = id,
            name = name,
            elements = els,
            magic = magic,
            activePower = activePower,
            swordEnhanced = swordEnhanced,
            colorArgb = color,
            powerSlider = (55 + els.size * 14 + if (swordEnhanced) 8 else 0).coerceIn(30, 100),
            radiusSlider = (50 + els.size * 12).coerceIn(30, 100),
            cooldownSlider = (45 + els.size * 10).coerceIn(25, 100)
        )
    }

    private fun esc(s: String): String =
        s.replace("\\", "\\\\").replace("\"", "\\\"").replace("|", "/").replace(";", ",")

    private fun unesc(s: String): String =
        s.replace("\\\"", "\"").replace("\\\\", "\\")

    fun encodeWeapons(list: List<CustomLabWeapon>): String =
        list.joinToString(",") { w ->
            val src = w.sourceWeapons.joinToString(";") { it.name }
            val att = w.attachments.joinToString(";") { it.name }
            val el = w.element?.name ?: ""
            "{" +
                "\"id\":\"${esc(w.id)}\"," +
                "\"name\":\"${esc(w.name)}\"," +
                "\"src\":\"$src\"," +
                "\"att\":\"$att\"," +
                "\"fire\":\"${w.fireStyle.name}\"," +
                "\"shape\":\"${w.shape.name}\"," +
                "\"el\":\"$el\"," +
                "\"c1\":${w.primaryColorArgb}," +
                "\"c2\":${w.secondaryColorArgb}," +
                "\"c3\":${w.glowColorArgb}," +
                "\"dmg\":${w.damageSlider}," +
                "\"rng\":${w.rangeSlider}," +
                "\"spd\":${w.speedSlider}," +
                "\"rte\":${w.fireRateSlider}," +
                "\"prc\":${w.pierceSizeSlider}," +
                "\"exp\":${w.explosive}," +
                "\"brn\":${w.burn}," +
                "\"frz\":${w.freeze}," +
                "\"psn\":${w.poison}," +
                "\"chn\":${w.chainLightning}," +
                "\"hyb\":\"${w.hybridArchetype?.name ?: ""}\"," +
                "\"prt\":\"${w.parts?.encode() ?: ""}\"" +
                "}"
        }

    fun decodeWeapons(arrayBody: String?): List<CustomLabWeapon> {
        if (arrayBody.isNullOrBlank()) return emptyList()
        return Regex("\\{[^}]*\\}").findAll(arrayBody).mapNotNull { m ->
            val obj = m.value
            fun s(k: String, d: String = ""): String =
                Regex("\"$k\"\\s*:\\s*\"((?:\\\\.|[^\"])*)\"").find(obj)?.groupValues?.get(1)?.let(::unesc) ?: d
            fun i(k: String, d: Int): Int =
                Regex("\"$k\"\\s*:\\s*(-?\\d+)").find(obj)?.groupValues?.get(1)?.toIntOrNull() ?: d
            fun l(k: String, d: Long): Long =
                Regex("\"$k\"\\s*:\\s*(-?\\d+)").find(obj)?.groupValues?.get(1)?.toLongOrNull() ?: d
            fun b(k: String, d: Boolean): Boolean =
                Regex("\"$k\"\\s*:\\s*(true|false)").find(obj)?.groupValues?.get(1)?.toBooleanStrictOrNull() ?: d
            val id = s("id")
            if (id.isBlank()) return@mapNotNull null
            val srcs = s("src").split(";").filter { it.isNotBlank() }
                .mapNotNull { name -> WeaponType.entries.firstOrNull { it.name == name } }
            val atts = s("att").split(";").filter { it.isNotBlank() }
                .mapNotNull { name -> LabAttachment.entries.firstOrNull { it.name == name } }
                .toSet()
            val el = s("el").takeIf { it.isNotBlank() }?.let { name -> ElementType.entries.firstOrNull { it.name == name } }
            val hyb = s("hyb").takeIf { it.isNotBlank() }?.let { name -> HybridArchetype.entries.firstOrNull { it.name == name } }
            val parts = WeaponPartsAssembly.decode(s("prt"))
            CustomLabWeapon(
                id = id,
                name = s("name", "ابر سلاح"),
                sourceWeapons = srcs,
                fireStyle = LabFireStyle.entries.firstOrNull { it.name == s("fire") } ?: LabFireStyle.SINGLE,
                shape = LabWeaponShape.entries.firstOrNull { it.name == s("shape") } ?: LabWeaponShape.PULSE_RIFLE,
                element = el,
                primaryColorArgb = l("c1", 0xFF22D3EEL),
                secondaryColorArgb = l("c2", 0xFF818CF8L),
                glowColorArgb = l("c3", 0xFFFACC15L),
                damageSlider = i("dmg", 60).coerceIn(0, 100),
                rangeSlider = i("rng", 65).coerceIn(0, 100),
                speedSlider = i("spd", 65).coerceIn(0, 100),
                fireRateSlider = i("rte", 60).coerceIn(0, 100),
                pierceSizeSlider = i("prc", 50).coerceIn(0, 100),
                explosive = b("exp", false),
                burn = b("brn", false),
                freeze = b("frz", false),
                poison = b("psn", false),
                chainLightning = b("chn", false),
                attachments = atts,
                hybridArchetype = hyb,
                parts = parts
            )
        }.toList()
    }

    fun encodePowers(list: List<CustomLabPower>): String =
        list.joinToString(",") { p ->
            val els = p.elements.joinToString(";") { it.name }
            "{" +
                "\"id\":\"${esc(p.id)}\"," +
                "\"name\":\"${esc(p.name)}\"," +
                "\"els\":\"$els\"," +
                "\"mgc\":\"${p.magic.name}\"," +
                "\"act\":\"${p.activePower.name}\"," +
                "\"swd\":${p.swordEnhanced}," +
                "\"clr\":${p.colorArgb}," +
                "\"pwr\":${p.powerSlider}," +
                "\"rad\":${p.radiusSlider}," +
                "\"cd\":${p.cooldownSlider}" +
                "}"
        }

    fun decodePowers(arrayBody: String?): List<CustomLabPower> {
        if (arrayBody.isNullOrBlank()) return emptyList()
        return Regex("\\{[^}]*\\}").findAll(arrayBody).mapNotNull { m ->
            val obj = m.value
            fun s(k: String, d: String = ""): String =
                Regex("\"$k\"\\s*:\\s*\"((?:\\\\.|[^\"])*)\"").find(obj)?.groupValues?.get(1)?.let(::unesc) ?: d
            fun i(k: String, d: Int): Int =
                Regex("\"$k\"\\s*:\\s*(-?\\d+)").find(obj)?.groupValues?.get(1)?.toIntOrNull() ?: d
            fun l(k: String, d: Long): Long =
                Regex("\"$k\"\\s*:\\s*(-?\\d+)").find(obj)?.groupValues?.get(1)?.toLongOrNull() ?: d
            fun b(k: String, d: Boolean): Boolean =
                Regex("\"$k\"\\s*:\\s*(true|false)").find(obj)?.groupValues?.get(1)?.toBooleanStrictOrNull() ?: d
            val id = s("id")
            if (id.isBlank()) return@mapNotNull null
            val els = s("els").split(";").filter { it.isNotBlank() }
                .mapNotNull { name -> ElementType.entries.firstOrNull { it.name == name } }
                .ifEmpty { listOf(ElementType.FIRE) }
            CustomLabPower(
                id = id,
                name = s("name", "قدرت ترکیبی"),
                elements = els,
                magic = MagicType.entries.firstOrNull { it.name == s("mgc") } ?: MagicType.LIGHTNING,
                activePower = HeroActivePower.entries.firstOrNull { it.name == s("act") } ?: HeroActivePower.LIGHTNING_STRIKE,
                swordEnhanced = b("swd", false),
                colorArgb = l("clr", 0xFFC084FCL),
                powerSlider = i("pwr", 70).coerceIn(0, 100),
                radiusSlider = i("rad", 65).coerceIn(0, 100),
                cooldownSlider = i("cd", 60).coerceIn(0, 100)
            )
        }.toList()
    }

    fun encodeHeroes(list: List<CustomLabHero>): String =
        list.joinToString(",") { h ->
            val tr = h.traits.joinToString(";") { it.name }
            "{" +
                "\"id\":\"${esc(h.id)}\"," +
                "\"name\":\"${esc(h.name)}\"," +
                "\"c1\":${h.suitColorArgb}," +
                "\"c2\":${h.hatColorArgb}," +
                "\"c3\":${h.capeColorArgb}," +
                "\"c4\":${h.visorColorArgb}," +
                "\"c5\":${h.auraColorArgb}," +
                "\"hat\":\"${h.hatStyle.name}\"," +
                "\"cape\":${h.hasCape}," +
                "\"vis\":${h.hasVisor}," +
                "\"tr\":\"$tr\"," +
                "\"hp\":${h.hpSlider}," +
                "\"spd\":${h.speedSlider}," +
                "\"jmp\":${h.jumpSlider}" +
                "}"
        }

    fun decodeHeroes(arrayBody: String?): List<CustomLabHero> {
        if (arrayBody.isNullOrBlank()) return emptyList()
        return Regex("\\{[^}]*\\}").findAll(arrayBody).mapNotNull { m ->
            val obj = m.value
            fun s(k: String, d: String = ""): String =
                Regex("\"$k\"\\s*:\\s*\"((?:\\\\.|[^\"])*)\"").find(obj)?.groupValues?.get(1)?.let(::unesc) ?: d
            fun i(k: String, d: Int): Int =
                Regex("\"$k\"\\s*:\\s*(-?\\d+)").find(obj)?.groupValues?.get(1)?.toIntOrNull() ?: d
            fun l(k: String, d: Long): Long =
                Regex("\"$k\"\\s*:\\s*(-?\\d+)").find(obj)?.groupValues?.get(1)?.toLongOrNull() ?: d
            fun b(k: String, d: Boolean): Boolean =
                Regex("\"$k\"\\s*:\\s*(true|false)").find(obj)?.groupValues?.get(1)?.toBooleanStrictOrNull() ?: d
            val id = s("id")
            if (id.isBlank()) return@mapNotNull null
            val traits = s("tr").split(";").filter { it.isNotBlank() }
                .mapNotNull { name -> LabTrait.entries.firstOrNull { it.name == name } }
                .toSet()
            CustomLabHero(
                id = id,
                name = s("name", "قهرمان آزمایشگاه"),
                suitColorArgb = l("c1", 0xFF0EA5E9L),
                hatColorArgb = l("c2", 0xFFEF4444L),
                capeColorArgb = l("c3", 0xFFFACC15L),
                visorColorArgb = l("c4", 0xFF22D3EEL),
                auraColorArgb = l("c5", 0xFF2DD4BFL),
                hatStyle = HatStyle.entries.firstOrNull { it.name == s("hat") } ?: HatStyle.CYBER_HELM,
                hasCape = b("cape", true),
                hasVisor = b("vis", true),
                traits = traits,
                hpSlider = i("hp", 65).coerceIn(0, 100),
                speedSlider = i("spd", 60).coerceIn(0, 100),
                jumpSlider = i("jmp", 60).coerceIn(0, 100)
            )
        }.toList()
    }
}
