package com.example.game.model

data class WeaponSpec(
    val type: WeaponType,
    val baseMagSize: Int,
    val maxReserveAmmo: Int,
    val fireInterval: Float,
    val reloadDuration: Float,
    val baseDamage: Int,
    val projectileSpeed: Float,
    val pellets: Int = 1,
    val spreadRad: Float = 0f,
    val pierceCount: Int = 0,
    val bulletKind: BulletKind,
    val isMelee: Boolean = false,
    val isHitscanLaser: Boolean = false,
    val gravity: Float = 0f,
    val critChance: Float = 0.08f
) {
    fun magCapacityForLevel(level: Int): Int {
        val bonus = ((level.coerceIn(1, MAX_WEAPON_LEVEL) - 1) * (baseMagSize * 0.22f)).toInt()
        return (baseMagSize + bonus).coerceAtLeast(1)
    }

    fun damageFor(level: Int, rarity: WeaponRarity, atkBonusPct: Float): Int {
        val lvScale = 1f + (level.coerceIn(1, MAX_WEAPON_LEVEL) - 1) * 0.20f
        return (baseDamage * lvScale * rarity.damageMult * (1f + atkBonusPct)).toInt().coerceAtLeast(1)
    }
}

object WeaponCatalog {
    private val specs: Map<WeaponType, WeaponSpec> = mapOf(
        WeaponType.AK47 to WeaponSpec(
            type = WeaponType.AK47,
            baseMagSize = AK47_MAG_SIZE,
            maxReserveAmmo = 150,
            fireInterval = 0.13f,
            reloadDuration = 0.72f,
            baseDamage = 1,
            projectileSpeed = 320f,
            bulletKind = BulletKind.NORMAL,
            critChance = 0.10f
        ),
        WeaponType.M4 to WeaponSpec(
            type = WeaponType.M4,
            baseMagSize = 32,
            maxReserveAmmo = 160,
            fireInterval = 0.11f,
            reloadDuration = 0.65f,
            baseDamage = 1,
            projectileSpeed = 355f,
            bulletKind = BulletKind.M4_ROUND,
            critChance = 0.14f
        ),
        WeaponType.M16 to WeaponSpec(
            type = WeaponType.M16,
            baseMagSize = 30,
            maxReserveAmmo = 150,
            fireInterval = 0.18f,
            reloadDuration = 0.68f,
            baseDamage = 1,
            projectileSpeed = 365f,
            pellets = 2,
            spreadRad = 0.03f,
            bulletKind = BulletKind.M16_ROUND,
            critChance = 0.12f
        ),
        WeaponType.MP4 to WeaponSpec(
            type = WeaponType.MP4,
            baseMagSize = 42,
            maxReserveAmmo = 210,
            fireInterval = 0.08f,
            reloadDuration = 0.58f,
            baseDamage = 1,
            projectileSpeed = 335f,
            bulletKind = BulletKind.MP4,
            critChance = 0.09f
        ),
        WeaponType.MP5 to WeaponSpec(
            type = WeaponType.MP5,
            baseMagSize = 35,
            maxReserveAmmo = 180,
            fireInterval = 0.09f,
            reloadDuration = 0.55f,
            baseDamage = 1,
            projectileSpeed = 325f,
            bulletKind = BulletKind.SMG_ROUND,
            critChance = 0.11f
        ),
        WeaponType.UZI to WeaponSpec(
            type = WeaponType.UZI,
            baseMagSize = 45,
            maxReserveAmmo = 225,
            fireInterval = 0.065f,
            reloadDuration = 0.52f,
            baseDamage = 1,
            projectileSpeed = 310f,
            spreadRad = 0.07f,
            bulletKind = BulletKind.SMG_ROUND,
            critChance = 0.08f
        ),
        WeaponType.SHOTGUN to WeaponSpec(
            type = WeaponType.SHOTGUN,
            baseMagSize = 8,
            maxReserveAmmo = 48,
            fireInterval = 0.44f,
            reloadDuration = 0.85f,
            baseDamage = 1,
            projectileSpeed = 300f,
            pellets = 5,
            spreadRad = 0.24f,
            bulletKind = BulletKind.SHOTGUN_PELLET,
            critChance = 0.12f
        ),
        WeaponType.CALIBER to WeaponSpec(
            type = WeaponType.CALIBER,
            baseMagSize = 10,
            maxReserveAmmo = 40,
            fireInterval = 0.36f,
            reloadDuration = 0.88f,
            baseDamage = 3,
            projectileSpeed = 420f,
            pierceCount = 3,
            bulletKind = BulletKind.CALIBER_PIERCING,
            critChance = 0.32f
        ),
        WeaponType.HEAVY_PISTOL to WeaponSpec(
            type = WeaponType.HEAVY_PISTOL,
            baseMagSize = 12,
            maxReserveAmmo = 72,
            fireInterval = 0.22f,
            reloadDuration = 0.48f,
            baseDamage = 2,
            projectileSpeed = 350f,
            bulletKind = BulletKind.HEAVY_PISTOL_SLUG,
            critChance = 0.22f
        ),
        WeaponType.MINIGUN to WeaponSpec(
            type = WeaponType.MINIGUN,
            baseMagSize = 80,
            maxReserveAmmo = 320,
            fireInterval = 0.055f,
            reloadDuration = 1.05f,
            baseDamage = 1,
            projectileSpeed = 345f,
            spreadRad = 0.06f,
            bulletKind = BulletKind.MINIGUN_ROUND,
            critChance = 0.09f
        ),
        WeaponType.GRENADE_LAUNCHER to WeaponSpec(
            type = WeaponType.GRENADE_LAUNCHER,
            baseMagSize = 6,
            maxReserveAmmo = 24,
            fireInterval = 0.52f,
            reloadDuration = 0.92f,
            baseDamage = 4,
            projectileSpeed = 245f,
            bulletKind = BulletKind.GRENADE,
            gravity = 420f,
            critChance = 0.15f
        ),
        WeaponType.RPG to WeaponSpec(
            type = WeaponType.RPG,
            baseMagSize = 4,
            maxReserveAmmo = 20,
            fireInterval = 0.55f,
            reloadDuration = 0.95f,
            baseDamage = 4,
            projectileSpeed = 265f,
            bulletKind = BulletKind.RPG_ROCKET,
            critChance = 0.15f
        ),
        WeaponType.LASER to WeaponSpec(
            type = WeaponType.LASER,
            baseMagSize = 16,
            maxReserveAmmo = 80,
            fireInterval = 0.24f,
            reloadDuration = 0.68f,
            baseDamage = 3,
            projectileSpeed = 520f,
            pierceCount = 99,
            bulletKind = BulletKind.NORMAL,
            isHitscanLaser = true,
            critChance = 0.20f
        ),
        WeaponType.FLAMETHROWER to WeaponSpec(
            type = WeaponType.FLAMETHROWER,
            baseMagSize = 50,
            maxReserveAmmo = 200,
            fireInterval = 0.065f,
            reloadDuration = 0.80f,
            baseDamage = 1,
            projectileSpeed = 195f,
            bulletKind = BulletKind.FLAME_STREAM,
            critChance = 0.07f
        ),
        WeaponType.BOW to WeaponSpec(
            type = WeaponType.BOW,
            baseMagSize = 20,
            maxReserveAmmo = 80,
            fireInterval = 0.28f,
            reloadDuration = 0.45f,
            baseDamage = 2,
            projectileSpeed = 340f,
            pierceCount = 2,
            bulletKind = BulletKind.ARROW,
            gravity = 135f,
            critChance = 0.26f
        ),
        WeaponType.SWORD_BLADE to WeaponSpec(
            type = WeaponType.SWORD_BLADE,
            baseMagSize = 999,
            maxReserveAmmo = 999,
            fireInterval = 0.24f,
            reloadDuration = 0.2f,
            baseDamage = 3,
            projectileSpeed = 240f,
            bulletKind = BulletKind.NORMAL,
            isMelee = true,
            critChance = 0.25f
        ),
        WeaponType.WAR_HAMMER to WeaponSpec(
            type = WeaponType.WAR_HAMMER,
            baseMagSize = 999,
            maxReserveAmmo = 999,
            fireInterval = 0.42f,
            reloadDuration = 0.2f,
            baseDamage = 4,
            projectileSpeed = 210f,
            bulletKind = BulletKind.WAR_HAMMER_SHOCK,
            isMelee = true,
            critChance = 0.24f
        ),
        WeaponType.ELEMENT_STAFF to WeaponSpec(
            type = WeaponType.ELEMENT_STAFF,
            baseMagSize = 24,
            maxReserveAmmo = 120,
            fireInterval = 0.21f,
            reloadDuration = 0.60f,
            baseDamage = 2,
            projectileSpeed = 290f,
            pierceCount = 1,
            bulletKind = BulletKind.ELEMENT_BOLT,
            critChance = 0.22f
        ),
        WeaponType.PLASMA_SHOTGUN to WeaponSpec(
            type = WeaponType.PLASMA_SHOTGUN,
            baseMagSize = 10,
            maxReserveAmmo = 60,
            fireInterval = 0.38f,
            reloadDuration = 0.78f,
            baseDamage = 2,
            projectileSpeed = 330f,
            pellets = 7,
            spreadRad = 0.26f,
            pierceCount = 1,
            bulletKind = BulletKind.PLASMA_PELLET,
            critChance = 0.18f
        ),
        WeaponType.FROST_CANNON to WeaponSpec(
            type = WeaponType.FROST_CANNON,
            baseMagSize = 12,
            maxReserveAmmo = 64,
            fireInterval = 0.34f,
            reloadDuration = 0.74f,
            baseDamage = 3,
            projectileSpeed = 275f,
            pierceCount = 1,
            bulletKind = BulletKind.FROST_BOLT,
            critChance = 0.16f
        ),
        WeaponType.TESLA_COIL to WeaponSpec(
            type = WeaponType.TESLA_COIL,
            baseMagSize = 22,
            maxReserveAmmo = 110,
            fireInterval = 0.20f,
            reloadDuration = 0.64f,
            baseDamage = 3,
            projectileSpeed = 480f,
            pierceCount = 4,
            bulletKind = BulletKind.TESLA_ARC,
            critChance = 0.24f
        ),
        WeaponType.DUAL_KATANA to WeaponSpec(
            type = WeaponType.DUAL_KATANA,
            baseMagSize = 999,
            maxReserveAmmo = 999,
            fireInterval = 0.17f,
            reloadDuration = 0.15f,
            baseDamage = 3,
            projectileSpeed = 295f,
            pierceCount = 3,
            bulletKind = BulletKind.KATANA_SLASH,
            isMelee = true,
            critChance = 0.34f
        ),
        WeaponType.CLUSTER_MORTAR to WeaponSpec(
            type = WeaponType.CLUSTER_MORTAR,
            baseMagSize = 5,
            maxReserveAmmo = 24,
            fireInterval = 0.58f,
            reloadDuration = 0.96f,
            baseDamage = 5,
            projectileSpeed = 235f,
            bulletKind = BulletKind.CLUSTER_SHELL,
            gravity = 410f,
            critChance = 0.18f
        ),
        WeaponType.RAILGUN to WeaponSpec(
            type = WeaponType.RAILGUN,
            baseMagSize = 6,
            maxReserveAmmo = 30,
            fireInterval = 0.44f,
            reloadDuration = 0.88f,
            baseDamage = 6,
            projectileSpeed = 580f,
            pierceCount = 99,
            bulletKind = BulletKind.RAIL_SLUG,
            isHitscanLaser = true,
            critChance = 0.38f
        )
    )

    fun specFor(type: WeaponType): WeaponSpec = specs.getValue(type)

    fun allSpecs(): List<WeaponSpec> = WeaponType.entries.map { specFor(it) }
}
