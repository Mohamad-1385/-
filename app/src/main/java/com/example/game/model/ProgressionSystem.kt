package com.example.game.model

enum class SkillBranch(val persianName: String, val colorArgb: Long) {
    ATTACK("حمله و سلاح", 0xFFEF4444L),
    DEFENSE("دفاع و جان", 0xFF38BDF8L),
    MOBILITY("تحرک و شنا", 0xFF34D399L),
    ELEMENTS("عناصر و آلتیمیت", 0xFFA78BFAL)
}

enum class SkillNode(
    val branch: SkillBranch,
    val persianName: String,
    val persianDesc: String,
    val maxRank: Int,
    val costPerRank: Int
) {
    SHARP_AMMO(SkillBranch.ATTACK, "گلوله‌های تیز", "+۱۲٪ دمیج تمام سلاح‌ها در هر رتبه", 5, 1),
    FAST_RELOAD(SkillBranch.ATTACK, "خشاب‌گذاری سریع", "-۱۵٪ زمان تعویض خشاب و +۱۵٪ مهمات ذخیره", 3, 1),
    CRIT_MASTERY(SkillBranch.ATTACK, "ضربه مهلک", "+۶٪ شانس ضربه بحرانی (Crit)", 3, 1),
    IRON_BODY(SkillBranch.DEFENSE, "بدن پولادین", "+۲۰ حداکثر HP در هر رتبه", 5, 1),
    EMERGENCY_REVIVE(SkillBranch.DEFENSE, "احیای اضطراری", "بازیابی خودکار ۳۰٪ HP هنگام مرگ (یک‌بار در مرحله)", 1, 2),
    THORN_ARMOR(SkillBranch.DEFENSE, "زره مقاوم", "-۱۰٪ آسیب دریافتی در هر رتبه", 3, 1),
    AIR_AGILITY(SkillBranch.MOBILITY, "چابکی هوایی", "سرعت دش و شنای زیرآب +۱۰٪", 3, 1),
    COIN_GREED(SkillBranch.MOBILITY, "مغناطیس و ثروت", "+۲۵٪ XP و جذب سکه از فاصله بیشتر", 3, 1),
    DOUBLE_AIR(SkillBranch.MOBILITY, "پرواز آزاد", "افزایش ۵۰٪ انرژی برگ پرواز", 2, 1),
    ELEMENTAL_SURGE(SkillBranch.ELEMENTS, "قدرت عنصری", "+۱۸٪ دمیج مهارت‌ها و ۶ ترکیب جادویی", 4, 1),
    FAST_ULTIMATE(SkillBranch.ELEMENTS, "شارژ سریع آلتیمیت", "+۲۵٪ سرعت پرشدن نوار آلتیمیت و خشم", 3, 1),
    DUAL_MASTERY(SkillBranch.ELEMENTS, "استاد ترکیب", "کاهش زمان انتظار مهارت عنصری (-۲۵٪)", 2, 2)
}

data class WeaponUpgradeEntry(
    val level: Int = 1,
    val rarity: WeaponRarity = WeaponRarity.COMMON
)

data class PlayerProgressionProfile(
    val level: Int = 1,
    val xp: Int = 0,
    val skillPoints: Int = 2,
    val upgradeTokens: Int = 50,
    val goldCoins: Int = 120,
    val totalKills: Int = 0,
    val stagesClearedCount: Int = 0,
    val highestWorldCleared: Int = 0,
    val highestStageUnlocked: Int = 1,
    val newGamePlusUnlocked: Boolean = false,
    val newGamePlusCycle: Int = 0,
    val veryHardCleared: Boolean = false,
    val nightmareCleared: Boolean = false,
    val bossesDefeatedCount: Int = 0,
    val secretsFoundCount: Int = 0,
    val selectedCompanion: CompanionType = CompanionType.NONE,
    val unlockedCompanions: Set<CompanionType> = emptySet(),
    val skillRanks: Map<SkillNode, Int> = emptyMap(),
    val weaponUpgrades: Map<WeaponType, WeaponUpgradeEntry> = emptyMap(),
    val unlockedWeapons: Set<WeaponType> = WeaponType.entries.filter { it.isFreeStarter }.toSet(),
    val unlockedCharacters: Set<PlayableCharacter> = PlayableCharacter.entries.filter { it.isFreeStarter }.toSet(),
    val completedChallenges: Set<String> = emptySet(),
    val achievements: Set<String> = emptySet(),
    val inventory: Map<ItemType, Int> = emptyMap(),
    val seenItemTutorials: Set<ItemType> = emptySet(),
    val savedAppearanceProfiles: List<SavedAppearanceProfile> = emptyList(),
    val characterPowers: Map<PlayableCharacter, Pair<HeroActivePower, HeroActivePower>> = emptyMap(),
    val characterUpgrades: Map<PlayableCharacter, Int> = emptyMap(),
    val activeTitle: String = "ماجراجوی قارچ‌خور",
    val unlockedTitles: Set<String> = setOf("ماجراجوی قارچ‌خور"),
    val bestTimeTrialSec: Map<Int, Int> = emptyMap(),
    val bestSurvivalWave: Int = 0,
    val bestBossRushStage: Int = 0,
    val customWeapons: List<CustomLabWeapon> = emptyList(),
    val equippedLabWeaponId: String? = null,
    val customPowers: List<CustomLabPower> = emptyList(),
    val equippedLabPowerId: String? = null,
    val customHeroes: List<CustomLabHero> = emptyList(),
    val equippedLabHeroId: String? = null
) {
    fun xpForNextLevel(): Int = 100 + (level - 1) * 65

    fun isStageUnlocked(flatStage: Int): Boolean = flatStage.coerceIn(1, TOTAL_STORY_STAGES) <= highestStageUnlocked.coerceIn(1, TOTAL_STORY_STAGES)

    fun attackBonusPct(): Float = (skillRanks[SkillNode.SHARP_AMMO] ?: 0) * 0.12f

    fun reloadReductionPct(): Float = (skillRanks[SkillNode.FAST_RELOAD] ?: 0) * 0.15f

    fun critBonus(): Float = (skillRanks[SkillNode.CRIT_MASTERY] ?: 0) * 0.06f

    fun bonusMaxHp(): Int = (skillRanks[SkillNode.IRON_BODY] ?: 0) * 20

    fun hasEmergencyReviveSkill(): Boolean = (skillRanks[SkillNode.EMERGENCY_REVIVE] ?: 0) > 0

    fun damageReductionPct(): Float = (skillRanks[SkillNode.THORN_ARMOR] ?: 0) * 0.10f

    fun agilityBonusPct(): Float = (skillRanks[SkillNode.AIR_AGILITY] ?: 0) * 0.10f

    fun xpBonusMult(): Float = 1f + (skillRanks[SkillNode.COIN_GREED] ?: 0) * 0.25f

    fun elementDamageMult(): Float = 1f + (skillRanks[SkillNode.ELEMENTAL_SURGE] ?: 0) * 0.18f

    fun ultimateGainMult(): Float = 1f + (skillRanks[SkillNode.FAST_ULTIMATE] ?: 0) * 0.25f

    fun cooldownReductionMult(): Float = 1f - (skillRanks[SkillNode.DUAL_MASTERY] ?: 0) * 0.125f

    fun weaponEntry(type: WeaponType): WeaponUpgradeEntry =
        weaponUpgrades[type] ?: WeaponUpgradeEntry(level = 1, rarity = type.baseRarity)

    fun isDifficultyUnlocked(diff: DifficultyLevel): Boolean =
        !diff.requiresVeryHardClear || veryHardCleared

    fun primaryPowerFor(c: PlayableCharacter): HeroActivePower =
        characterPowers[c]?.first ?: c.defaultPrimaryPower

    fun secondaryPowerFor(c: PlayableCharacter): HeroActivePower =
        characterPowers[c]?.second ?: c.defaultSecondaryPower

    fun upgradeLevelFor(c: PlayableCharacter): Int =
        (characterUpgrades[c] ?: 0).coerceIn(0, 5)

    fun bagCount(type: ItemType): Int = inventory[type] ?: 0

    fun isCharacterUnlocked(c: PlayableCharacter): Boolean = c.isFreeStarter || c in unlockedCharacters

    fun isWeaponUnlocked(w: WeaponType): Boolean = w.isFreeStarter || w in unlockedWeapons

    fun isCompanionUnlocked(comp: CompanionType): Boolean = comp.isRealCompanion && comp in unlockedCompanions

    fun equippedLabWeapon(): CustomLabWeapon? =
        equippedLabWeaponId?.let { id -> customWeapons.firstOrNull { it.id == id } }

    fun equippedLabPower(): CustomLabPower? =
        equippedLabPowerId?.let { id -> customPowers.firstOrNull { it.id == id } }

    fun equippedLabHero(): CustomLabHero? =
        equippedLabHeroId?.let { id -> customHeroes.firstOrNull { it.id == id } }
}

object ProgressionSystem {

    fun addXp(profile: PlayerProgressionProfile, rawAmount: Int): Pair<PlayerProgressionProfile, Int> {
        val gained = (rawAmount * profile.xpBonusMult()).toInt().coerceAtLeast(1)
        var lv = profile.level.coerceIn(1, MAX_PLAYER_LEVEL)
        var xp = profile.xp + gained
        var sp = profile.skillPoints
        var levelsGained = 0
        while (lv < MAX_PLAYER_LEVEL) {
            val need = 100 + (lv - 1) * 65
            if (xp >= need) {
                xp -= need
                lv++
                sp++
                levelsGained++
            } else {
                break
            }
        }
        if (lv >= MAX_PLAYER_LEVEL) {
            xp = xp.coerceAtMost(9999)
        }
        return evaluateUnlocks(
            profile.copy(
                level = lv,
                xp = xp,
                skillPoints = sp
            )
        ) to levelsGained
    }

    fun addGold(profile: PlayerProgressionProfile, amount: Int): PlayerProgressionProfile {
        if (amount <= 0) return profile
        val updated = (profile.goldCoins + amount).coerceIn(0, MAX_WALLET_GOLD)
        return if (updated == profile.goldCoins) profile else profile.copy(goldCoins = updated)
    }

    fun evaluateUnlocks(
        profile: PlayerProgressionProfile,
        maxCombo: Int = 0
    ): PlayerProgressionProfile {
        val heroes = profile.unlockedCharacters.toMutableSet()
        PlayableCharacter.entries.filter { it.isFreeStarter }.forEach { heroes += it }
        if (profile.level >= 2) heroes += PlayableCharacter.PEACH
        if (profile.totalKills >= 30) heroes += PlayableCharacter.WARIO
        if (profile.highestWorldCleared >= 1) heroes += PlayableCharacter.YOSHI
        if (profile.secretsFoundCount >= 2) heroes += PlayableCharacter.ROSALINA
        if (maxCombo >= 6) heroes += PlayableCharacter.SHADOW_NINJA
        if (profile.bossesDefeatedCount >= 2) heroes += PlayableCharacter.FIRE_HERO
        if (profile.highestWorldCleared >= 3) heroes += PlayableCharacter.WATER_HERO
        if (profile.highestWorldCleared >= 2) heroes += PlayableCharacter.EARTH_HERO
        if (profile.level >= 5) heroes += PlayableCharacter.WIND_HERO
        if (profile.highestWorldCleared >= 5) heroes += PlayableCharacter.SHADOW_MAGE
        if (profile.totalKills >= 80) heroes += PlayableCharacter.CYBER_KNIGHT
        if (profile.highestWorldCleared >= 7) heroes += PlayableCharacter.ANCIENT_GUARDIAN
        if (profile.bossesDefeatedCount >= 5) heroes += PlayableCharacter.PHOENIX_KNIGHT
        if (profile.highestWorldCleared >= 4) heroes += PlayableCharacter.FROST_QUEEN
        if (profile.totalKills >= 60) heroes += PlayableCharacter.VOLT_STRIKER
        if (maxCombo >= 10) heroes += PlayableCharacter.CHRONO_THIEF
        if (profile.highestWorldCleared >= 6) heroes += PlayableCharacter.VOID_PALADIN
        if (profile.secretsFoundCount >= 4) heroes += PlayableCharacter.SOLAR_MONK
        if (profile.totalKills >= 90) heroes += PlayableCharacter.BOMBER_GOBLIN
        if (profile.highestWorldCleared >= 8) heroes += PlayableCharacter.MECHA_RANGER

        val weapons = profile.unlockedWeapons.toMutableSet()
        WeaponType.entries.filter { it.isFreeStarter }.forEach { weapons += it }
        if (profile.totalKills >= 20) weapons += WeaponType.M4
        if (profile.stagesClearedCount >= 2) weapons += WeaponType.M16
        if (maxCombo >= 5) weapons += WeaponType.MP5
        if (profile.totalKills >= 35) weapons += WeaponType.UZI
        if (profile.level >= 4) weapons += WeaponType.CALIBER
        if (profile.totalKills >= 80) weapons += WeaponType.MINIGUN
        if (profile.highestWorldCleared >= 2) weapons += WeaponType.GRENADE_LAUNCHER
        if (profile.bossesDefeatedCount >= 3) weapons += WeaponType.RPG
        if (profile.highestWorldCleared >= 4) weapons += WeaponType.LASER
        if (profile.bossesDefeatedCount >= 4) weapons += WeaponType.FLAMETHROWER
        if (profile.secretsFoundCount >= 2) weapons += WeaponType.BOW
        if (profile.level >= 5) weapons += WeaponType.SWORD_BLADE
        if (profile.highestWorldCleared >= 3) weapons += WeaponType.WAR_HAMMER
        if (profile.highestWorldCleared >= 5) weapons += WeaponType.ELEMENT_STAFF
        if (profile.highestWorldCleared >= 5) weapons += WeaponType.PLASMA_SHOTGUN
        if (profile.highestWorldCleared >= 3) weapons += WeaponType.FROST_CANNON
        if (profile.bossesDefeatedCount >= 6) weapons += WeaponType.TESLA_COIL
        if (profile.totalKills >= 100) weapons += WeaponType.DUAL_KATANA
        if (profile.highestWorldCleared >= 6) weapons += WeaponType.CLUSTER_MORTAR
        if (profile.highestWorldCleared >= 8) weapons += WeaponType.RAILGUN

        val companions = profile.unlockedCompanions.filter { it.isRealCompanion }.toMutableSet()
        if (profile.highestWorldCleared >= 1) companions += CompanionType.UPGRADED_YOSHI
        if (profile.bossesDefeatedCount >= 2) companions += CompanionType.FIRE_DRAGON
        if (profile.highestWorldCleared >= 3) companions += CompanionType.ICE_BIRD
        if (profile.totalKills >= 40) companions += CompanionType.SUPPORT_BOT
        if (profile.highestWorldCleared >= 2) companions += CompanionType.STONE_GUARDIAN
        if (profile.secretsFoundCount >= 3) companions += CompanionType.WIND_SPIRIT
        if (profile.level >= 5) companions += CompanionType.HEALER_CREATURE
        if (maxCombo >= 8) companions += CompanionType.SHADOW_CREATURE
        if (profile.bossesDefeatedCount >= 5) companions += CompanionType.THUNDER_HAWK
        if (profile.highestWorldCleared >= 4) companions += CompanionType.CRYSTAL_FAIRY
        if (profile.totalKills >= 120) companions += CompanionType.LAVA_GOLEM_PET
        if (profile.highestWorldCleared >= 6) companions += CompanionType.CHRONO_OWL

        return profile.copy(
            unlockedCharacters = heroes,
            unlockedWeapons = weapons,
            unlockedCompanions = companions
        )
    }

    fun cheatUnlockAllStages(profile: PlayerProgressionProfile): PlayerProgressionProfile =
        profile.copy(
            highestStageUnlocked = TOTAL_STORY_STAGES,
            highestWorldCleared = maxOf(profile.highestWorldCleared, TOTAL_WORLDS)
        )

    fun cheatUnlockAndMaxEverything(profile: PlayerProgressionProfile): PlayerProgressionProfile {
        val maxTitles = profile.unlockedTitles.toMutableSet().apply {
            SpecialChallenge.entries.forEach { if (it.rewardTitle.isNotBlank()) add(it.rewardTitle) }
            add("اسطوره مطلق ۱۰۰ دنیا")
            add("قهرمان کد تقلب")
        }
        val maxInventory = profile.inventory.toMutableMap().apply {
            ItemType.entries.forEach { type ->
                if (type != ItemType.STATIC_COIN) {
                    this[type] = maxOf(this[type] ?: 0, 9)
                }
            }
        }
        val maxedAchievements = profile.achievements.toMutableSet().apply {
            add("فاتح ۱۰۰ دنیا")
            add("استاد تمام سلاح‌ها")
            add("رهبر ۲۴ قهرمان")
        }
        return profile.copy(
            level = MAX_PLAYER_LEVEL,
            xp = 0,
            skillPoints = 99,
            upgradeTokens = maxOf(profile.upgradeTokens, 9999),
            goldCoins = MAX_WALLET_GOLD,
            highestWorldCleared = TOTAL_WORLDS,
            highestStageUnlocked = TOTAL_STORY_STAGES,
            newGamePlusUnlocked = true,
            veryHardCleared = true,
            nightmareCleared = true,
            unlockedCharacters = PlayableCharacter.entries.toSet(),
            characterUpgrades = PlayableCharacter.entries.associateWith { 5 },
            unlockedWeapons = WeaponType.entries.toSet(),
            weaponUpgrades = WeaponType.entries.associateWith {
                WeaponUpgradeEntry(level = MAX_WEAPON_LEVEL, rarity = WeaponRarity.MYTHIC)
            },
            unlockedCompanions = CompanionType.entries.filter { it.isRealCompanion }.toSet(),
            skillRanks = SkillNode.entries.associateWith { it.maxRank },
            completedChallenges = SpecialChallenge.entries.filter { it != SpecialChallenge.NONE }.map { it.name }.toSet(),
            achievements = maxedAchievements,
            inventory = maxInventory,
            unlockedTitles = maxTitles,
            activeTitle = "اسطوره مطلق ۱۰۰ دنیا"
        )
    }

    fun unlockCharacterWithGold(profile: PlayerProgressionProfile, char: PlayableCharacter): PlayerProgressionProfile {
        if (profile.isCharacterUnlocked(char) || profile.goldCoins < char.unlockGoldCost) return profile
        return profile.copy(
            goldCoins = (profile.goldCoins - char.unlockGoldCost).coerceAtLeast(0),
            unlockedCharacters = profile.unlockedCharacters + char
        )
    }

    fun unlockWeaponWithGold(profile: PlayerProgressionProfile, weapon: WeaponType): PlayerProgressionProfile {
        if (profile.isWeaponUnlocked(weapon) || profile.goldCoins < weapon.unlockGoldCost) return profile
        return profile.copy(
            goldCoins = (profile.goldCoins - weapon.unlockGoldCost).coerceAtLeast(0),
            unlockedWeapons = profile.unlockedWeapons + weapon
        )
    }

    fun unlockCompanionWithGold(profile: PlayerProgressionProfile, comp: CompanionType): PlayerProgressionProfile {
        if (!comp.isRealCompanion || comp in profile.unlockedCompanions || profile.goldCoins < comp.unlockGoldCost) return profile
        return profile.copy(
            goldCoins = (profile.goldCoins - comp.unlockGoldCost).coerceAtLeast(0),
            unlockedCompanions = profile.unlockedCompanions + comp,
            selectedCompanion = comp
        )
    }

    fun upgradeSkill(profile: PlayerProgressionProfile, node: SkillNode): PlayerProgressionProfile {
        val cur = profile.skillRanks[node] ?: 0
        if (cur >= node.maxRank || profile.skillPoints < node.costPerRank) return profile
        val updatedRanks = profile.skillRanks.toMutableMap()
        updatedRanks[node] = cur + 1
        return profile.copy(
            skillPoints = profile.skillPoints - node.costPerRank,
            skillRanks = updatedRanks
        )
    }

    fun weaponUpgradeCost(entry: WeaponUpgradeEntry): Int = entry.level * 30 + entry.rarity.ordinal * 25

    fun upgradeWeapon(profile: PlayerProgressionProfile, type: WeaponType): PlayerProgressionProfile {
        val cur = profile.weaponEntry(type)
        if (cur.level >= MAX_WEAPON_LEVEL && cur.rarity == WeaponRarity.MYTHIC) return profile
        val cost = weaponUpgradeCost(cur)
        if (profile.upgradeTokens < cost) return profile
        val next = if (cur.level < MAX_WEAPON_LEVEL) {
            cur.copy(level = cur.level + 1)
        } else {
            val nextRarity = WeaponRarity.entries.getOrNull(cur.rarity.ordinal + 1) ?: cur.rarity
            cur.copy(rarity = nextRarity)
        }
        val map = profile.weaponUpgrades.toMutableMap()
        map[type] = next
        return profile.copy(
            upgradeTokens = profile.upgradeTokens - cost,
            weaponUpgrades = map
        )
    }

    fun characterUpgradeCost(currentUpgradeLevel: Int): Int = (currentUpgradeLevel.coerceIn(0, 4) + 1) * 35

    fun upgradeCharacter(profile: PlayerProgressionProfile, character: PlayableCharacter): PlayerProgressionProfile {
        val cur = profile.upgradeLevelFor(character)
        if (cur >= 5) return profile
        val cost = characterUpgradeCost(cur)
        if (profile.upgradeTokens < cost) return profile
        val updated = profile.characterUpgrades.toMutableMap()
        updated[character] = cur + 1
        return profile.copy(
            upgradeTokens = profile.upgradeTokens - cost,
            characterUpgrades = updated
        )
    }

    fun setCharacterPowers(
        profile: PlayerProgressionProfile,
        character: PlayableCharacter,
        primary: HeroActivePower,
        secondary: HeroActivePower
    ): PlayerProgressionProfile {
        val updated = profile.characterPowers.toMutableMap()
        updated[character] = primary to secondary
        return profile.copy(characterPowers = updated)
    }

    fun saveAppearanceProfile(
        profile: PlayerProgressionProfile,
        name: String,
        config: CustomCharacterConfig
    ): PlayerProgressionProfile {
        val cleanName = name.trim().ifEmpty { "پروفایل ${profile.savedAppearanceProfiles.size + 1}" }.take(24)
        val existingIdx = profile.savedAppearanceProfiles.indexOfFirst { it.name == cleanName }
        val updatedList = profile.savedAppearanceProfiles.toMutableList()
        if (existingIdx >= 0) {
            updatedList[existingIdx] = updatedList[existingIdx].copy(config = config)
        } else {
            if (updatedList.size >= 8) updatedList.removeAt(0)
            updatedList += SavedAppearanceProfile(
                id = "prof_${System.currentTimeMillis()}_${updatedList.size}",
                name = cleanName,
                config = config
            )
        }
        return profile.copy(savedAppearanceProfiles = updatedList)
    }

    fun deleteAppearanceProfile(profile: PlayerProgressionProfile, id: String): PlayerProgressionProfile =
        profile.copy(savedAppearanceProfiles = profile.savedAppearanceProfiles.filterNot { it.id == id })

    fun addItemToBag(profile: PlayerProgressionProfile, type: ItemType, amount: Int = 1): PlayerProgressionProfile {
        val updated = profile.inventory.toMutableMap()
        updated[type] = ((updated[type] ?: 0) + amount).coerceAtMost(99)
        return profile.copy(inventory = updated)
    }

    fun consumeItemFromBag(profile: PlayerProgressionProfile, type: ItemType): PlayerProgressionProfile? {
        val cur = profile.inventory[type] ?: 0
        if (cur <= 0) return null
        val updated = profile.inventory.toMutableMap()
        if (cur == 1) updated.remove(type) else updated[type] = cur - 1
        return profile.copy(inventory = updated)
    }

    fun markTutorialSeen(profile: PlayerProgressionProfile, type: ItemType): PlayerProgressionProfile =
        if (type in profile.seenItemTutorials) profile
        else profile.copy(seenItemTutorials = profile.seenItemTutorials + type)

    fun selectCompanion(profile: PlayerProgressionProfile, type: CompanionType): PlayerProgressionProfile =
        when {
            type == CompanionType.NONE -> profile.copy(selectedCompanion = CompanionType.NONE)
            type in profile.unlockedCompanions -> profile.copy(selectedCompanion = type)
            else -> profile
        }

    fun selectTitle(profile: PlayerProgressionProfile, title: String): PlayerProgressionProfile =
        if (title in profile.unlockedTitles) profile.copy(activeTitle = title) else profile

    fun evaluateAchievements(
        profile: PlayerProgressionProfile,
        comboReached: Int = 0,
        usedComboElement: Boolean = false,
        clearedNoDamage: Boolean = false,
        clearedDiff: DifficultyLevel? = null
    ): PlayerProgressionProfile {
        val unlockedProf = evaluateUnlocks(profile, comboReached)
        val earned = unlockedProf.achievements.toMutableSet()
        val titles = unlockedProf.unlockedTitles.toMutableSet()
        var bonusTokens = 0

        fun grant(id: String, condition: Boolean) {
            if (condition && id !in earned) {
                earned += id
                EncyclopediaData.allAchievements.firstOrNull { it.id == id }?.let { def ->
                    bonusTokens += def.rewardTokens
                    if (def.rewardTitle.isNotBlank()) titles += def.rewardTitle
                }
            }
        }

        grant("first_blood", unlockedProf.totalKills >= 25)
        grant("slayer_100", unlockedProf.totalKills >= 100)
        grant("boss_hunter", unlockedProf.bossesDefeatedCount >= 5)
        grant("no_hit_stage", clearedNoDamage)
        grant("combo_master", comboReached >= 8)
        grant("element_sage", usedComboElement)
        grant("very_hard_clear", unlockedProf.veryHardCleared || clearedDiff == DifficultyLevel.VERY_HARD)
        grant("nightmare_survivor", unlockedProf.nightmareCleared || clearedDiff == DifficultyLevel.NIGHTMARE)
        grant("secret_finder", unlockedProf.secretsFoundCount >= 3)
        grant("companion_friend", unlockedProf.unlockedCompanions.isNotEmpty() && unlockedProf.selectedCompanion != CompanionType.NONE)

        return if (bonusTokens == 0 && earned.size == unlockedProf.achievements.size) unlockedProf
        else unlockedProf.copy(
            achievements = earned,
            unlockedTitles = titles,
            upgradeTokens = unlockedProf.upgradeTokens + bonusTokens
        )
    }

    private fun esc(s: String): String =
        s.replace("\\", "\\\\").replace("\"", "\\\"")

    private fun unesc(s: String): String =
        s.replace("\\\"", "\"").replace("\\\\", "\\")

    fun toJson(profile: PlayerProgressionProfile): String {
        val skillsJson = profile.skillRanks.entries.joinToString(",") { (k, v) ->
            "\"${k.name}\":$v"
        }
        val weaponsJson = profile.weaponUpgrades.entries.joinToString(",") { (k, v) ->
            "\"${k.name}\":{\"level\":${v.level},\"rarity\":\"${v.rarity.name}\"}"
        }
        val achJson = profile.achievements.joinToString(",") { "\"${esc(it)}\"" }
        val chalJson = profile.completedChallenges.joinToString(",") { "\"${esc(it)}\"" }
        val ttJson = profile.bestTimeTrialSec.entries.joinToString(",") { (k, v) -> "\"$k\":$v" }
        val compJson = profile.unlockedCompanions.filter { it.isRealCompanion }.joinToString(",") { "\"${it.name}\"" }
        val charsJson = profile.unlockedCharacters.joinToString(",") { "\"${it.name}\"" }
        val unlockedWeaponsJson = profile.unlockedWeapons.joinToString(",") { "\"${it.name}\"" }
        val invJson = profile.inventory.entries.filter { it.value > 0 }.joinToString(",") { (k, v) -> "\"${k.name}\":$v" }
        val tutJson = profile.seenItemTutorials.joinToString(",") { "\"${it.name}\"" }
        val titlesJson = profile.unlockedTitles.joinToString(",") { "\"${esc(it)}\"" }
        val charUpgradesJson = profile.characterUpgrades.entries.joinToString(",") { (k, v) -> "\"${k.name}\":$v" }
        val charPowersJson = profile.characterPowers.entries.joinToString(",") { (k, pair) ->
            "\"${k.name}\":\"${pair.first.name}|${pair.second.name}\""
        }
        val profilesJson = profile.savedAppearanceProfiles.joinToString(",") { p ->
            val c = p.config
            "{" +
                "\"id\":\"${esc(p.id)}\"," +
                "\"name\":\"${esc(p.name)}\"," +
                "\"hairStyle\":\"${c.hairStyle.name}\"," +
                "\"hairColor\":\"${c.hairColor.name}\"," +
                "\"outfitStyle\":\"${c.outfitStyle.name}\"," +
                "\"faceStyle\":\"${c.faceStyle.name}\"," +
                "\"hatStyle\":\"${c.hatStyle.name}\"," +
                "\"shoeStyle\":\"${c.shoeStyle.name}\"," +
                "\"gloveStyle\":\"${c.gloveStyle.name}\"," +
                "\"armorStyle\":\"${c.armorStyle.name}\"," +
                "\"maskStyle\":\"${c.maskStyle.name}\"," +
                "\"capeStyle\":\"${c.capeStyle.name}\"," +
                "\"colorTheme\":\"${c.colorTheme.name}\"" +
                "}"
        }

        return buildString {
            append("{")
            append("\"level\":${profile.level},")
            append("\"xp\":${profile.xp},")
            append("\"skillPoints\":${profile.skillPoints},")
            append("\"upgradeTokens\":${profile.upgradeTokens},")
            append("\"goldCoins\":${profile.goldCoins.coerceIn(0, MAX_WALLET_GOLD)},")
            append("\"totalKills\":${profile.totalKills},")
            append("\"stagesClearedCount\":${profile.stagesClearedCount},")
            append("\"highestWorldCleared\":${profile.highestWorldCleared},")
            append("\"highestStageUnlocked\":${profile.highestStageUnlocked.coerceIn(1, TOTAL_STORY_STAGES)},")
            append("\"newGamePlusUnlocked\":${profile.newGamePlusUnlocked},")
            append("\"newGamePlusCycle\":${profile.newGamePlusCycle},")
            append("\"veryHardCleared\":${profile.veryHardCleared},")
            append("\"nightmareCleared\":${profile.nightmareCleared},")
            append("\"bossesDefeatedCount\":${profile.bossesDefeatedCount},")
            append("\"secretsFoundCount\":${profile.secretsFoundCount},")
            append("\"selectedCompanion\":\"${profile.selectedCompanion.name}\",")
            append("\"unlockedCompanions\":[$compJson],")
            append("\"unlockedCharacters\":[$charsJson],")
            append("\"unlockedWeapons\":[$unlockedWeaponsJson],")
            append("\"activeTitle\":\"${esc(profile.activeTitle)}\",")
            append("\"unlockedTitles\":[$titlesJson],")
            append("\"bestSurvivalWave\":${profile.bestSurvivalWave},")
            append("\"bestBossRushStage\":${profile.bestBossRushStage},")
            append("\"skills\":{$skillsJson},")
            append("\"weapons\":{$weaponsJson},")
            append("\"inventory\":{$invJson},")
            append("\"seenItemTutorials\":[$tutJson],")
            append("\"charUpgrades\":{$charUpgradesJson},")
            append("\"charPowers\":{$charPowersJson},")
            append("\"appearanceProfiles\":[$profilesJson],")
            append("\"achievements\":[$achJson],")
            append("\"challenges\":[$chalJson],")
            append("\"bestTimeTrialSec\":{$ttJson},")
            append("\"customWeapons\":[${LabFusionSystem.encodeWeapons(profile.customWeapons)}],")
            append("\"equippedLabWeaponId\":\"${esc(profile.equippedLabWeaponId.orEmpty())}\",")
            append("\"customPowers\":[${LabFusionSystem.encodePowers(profile.customPowers)}],")
            append("\"equippedLabPowerId\":\"${esc(profile.equippedLabPowerId.orEmpty())}\",")
            append("\"customHeroes\":[${LabFusionSystem.encodeHeroes(profile.customHeroes)}],")
            append("\"equippedLabHeroId\":\"${esc(profile.equippedLabHeroId.orEmpty())}\"")
            append("}")
        }
    }

    fun fromJson(json: String?): PlayerProgressionProfile {
        if (json.isNullOrBlank()) return PlayerProgressionProfile()
        return try {
            fun optInt(key: String, default: Int): Int {
                val m = Regex("\"$key\"\\s*:\\s*(-?\\d+)").find(json)
                return m?.groupValues?.get(1)?.toIntOrNull() ?: default
            }
            fun optBool(key: String, default: Boolean): Boolean {
                val m = Regex("\"$key\"\\s*:\\s*(true|false)").find(json)
                return m?.groupValues?.get(1)?.toBooleanStrictOrNull() ?: default
            }
            fun optStr(key: String, default: String): String {
                val m = Regex("\"$key\"\\s*:\\s*\"((?:\\\\.|[^\"])*)\"").find(json)
                return m?.groupValues?.get(1)?.let(::unesc) ?: default
            }
            fun extractObject(key: String): String? {
                val idx = json.indexOf("\"$key\"")
                if (idx < 0) return null
                val braceStart = json.indexOf('{', idx)
                if (braceStart < 0) return null
                var depth = 0
                for (i in braceStart until json.length) {
                    when (json[i]) {
                        '{' -> depth++
                        '}' -> {
                            depth--
                            if (depth == 0) return json.substring(braceStart, i + 1)
                        }
                    }
                }
                return null
            }
            fun extractBracketBody(key: String): String? {
                val idx = json.indexOf("\"$key\"")
                if (idx < 0) return null
                val arrStart = json.indexOf('[', idx)
                if (arrStart < 0) return null
                var depth = 0
                for (i in arrStart until json.length) {
                    when (json[i]) {
                        '[' -> depth++
                        ']' -> {
                            depth--
                            if (depth == 0) return json.substring(arrStart + 1, i)
                        }
                    }
                }
                return null
            }
            fun extractStringArray(key: String): Set<String> {
                val body = extractBracketBody(key) ?: return emptySet()
                return Regex("\"((?:\\\\.|[^\"])*)\"").findAll(body)
                    .map { unesc(it.groupValues[1]) }
                    .filter { it.isNotEmpty() }
                    .toSet()
            }

            val skills = mutableMapOf<SkillNode, Int>()
            extractObject("skills")?.let { sObj ->
                SkillNode.entries.forEach { node ->
                    val r = Regex("\"${node.name}\"\\s*:\\s*(\\d+)").find(sObj)?.groupValues?.get(1)?.toIntOrNull() ?: 0
                    if (r > 0) skills[node] = r.coerceAtMost(node.maxRank)
                }
            }

            val weapons = mutableMapOf<WeaponType, WeaponUpgradeEntry>()
            extractObject("weapons")?.let { wObj ->
                WeaponType.entries.forEach { wt ->
                    val m = Regex("\"${wt.name}\"\\s*:\\s*\\{[^}]*\"level\"\\s*:\\s*(\\d+)[^}]*\"rarity\"\\s*:\\s*\"([A-Z_]+)\"[^}]*\\}").find(wObj)
                    if (m != null) {
                        val lv = (m.groupValues[1].toIntOrNull() ?: 1).coerceIn(1, MAX_WEAPON_LEVEL)
                        val rar = WeaponRarity.entries.firstOrNull { it.name == m.groupValues[2] } ?: wt.baseRarity
                        weapons[wt] = WeaponUpgradeEntry(lv, rar)
                    }
                }
            }

            val inventory = mutableMapOf<ItemType, Int>()
            extractObject("inventory")?.let { iObj ->
                ItemType.entries.forEach { itType ->
                    val count = Regex("\"${itType.name}\"\\s*:\\s*(\\d+)").find(iObj)?.groupValues?.get(1)?.toIntOrNull() ?: 0
                    if (count > 0) inventory[itType] = count.coerceAtMost(99)
                }
            }

            val seenTutorials = extractStringArray("seenItemTutorials")
                .mapNotNull { name -> ItemType.entries.firstOrNull { it.name == name } }
                .toSet()

            val unlockedCompanions = extractStringArray("unlockedCompanions")
                .mapNotNull { name -> CompanionType.entries.firstOrNull { it.name == name && it.isRealCompanion } }
                .toSet()

            val selectedCompName = optStr("selectedCompanion", CompanionType.NONE.name)
            val parsedComp = CompanionType.entries.firstOrNull { it.name == selectedCompName } ?: CompanionType.NONE
            val selectedCompanion = if (parsedComp != CompanionType.NONE && parsedComp in unlockedCompanions) parsedComp else CompanionType.NONE

            val starterChars = PlayableCharacter.entries.filter { it.isFreeStarter }.toSet()
            val unlockedCharacters = (extractStringArray("unlockedCharacters")
                .mapNotNull { name -> PlayableCharacter.entries.firstOrNull { it.name == name } } + starterChars).toSet()

            val starterWeapons = WeaponType.entries.filter { it.isFreeStarter }.toSet()
            val unlockedWeapons = (extractStringArray("unlockedWeapons")
                .mapNotNull { name -> WeaponType.entries.firstOrNull { it.name == name } } + starterWeapons).toSet()

            val charUpgrades = mutableMapOf<PlayableCharacter, Int>()
            extractObject("charUpgrades")?.let { cuObj ->
                PlayableCharacter.entries.forEach { c ->
                    val lv = Regex("\"${c.name}\"\\s*:\\s*(\\d+)").find(cuObj)?.groupValues?.get(1)?.toIntOrNull() ?: 0
                    if (lv > 0) charUpgrades[c] = lv.coerceIn(0, 5)
                }
            }

            val charPowers = mutableMapOf<PlayableCharacter, Pair<HeroActivePower, HeroActivePower>>()
            extractObject("charPowers")?.let { cpObj ->
                PlayableCharacter.entries.forEach { c ->
                    val m = Regex("\"${c.name}\"\\s*:\\s*\"([A-Z_]+)\\|([A-Z_]+)\"").find(cpObj)
                    if (m != null) {
                        val p1 = HeroActivePower.entries.firstOrNull { it.name == m.groupValues[1] } ?: c.defaultPrimaryPower
                        val p2 = HeroActivePower.entries.firstOrNull { it.name == m.groupValues[2] } ?: c.defaultSecondaryPower
                        charPowers[c] = p1 to p2
                    }
                }
            }

            val appearanceProfiles = mutableListOf<SavedAppearanceProfile>()
            extractBracketBody("appearanceProfiles")?.let { apBody ->
                Regex("\\{[^}]*\\}").findAll(apBody).forEach { m ->
                    val obj = m.value
                    fun pStr(k: String, d: String): String =
                        Regex("\"$k\"\\s*:\\s*\"((?:\\\\.|[^\"])*)\"").find(obj)?.groupValues?.get(1)?.let(::unesc) ?: d
                    val id = pStr("id", "")
                    val name = pStr("name", "")
                    if (id.isNotEmpty() && name.isNotEmpty()) {
                        appearanceProfiles += SavedAppearanceProfile(
                            id = id,
                            name = name,
                            config = CustomCharacterConfig(
                                hairStyle = HairStyle.entries.firstOrNull { it.name == pStr("hairStyle", "") } ?: HairStyle.SPIKY,
                                hairColor = HairColor.entries.firstOrNull { it.name == pStr("hairColor", "") } ?: HairColor.BROWN,
                                outfitStyle = OutfitStyle.entries.firstOrNull { it.name == pStr("outfitStyle", "") } ?: OutfitStyle.NINJA_BLUE,
                                faceStyle = FaceStyle.entries.firstOrNull { it.name == pStr("faceStyle", "") } ?: FaceStyle.COOL_SHADES,
                                hatStyle = HatStyle.entries.firstOrNull { it.name == pStr("hatStyle", "") } ?: HatStyle.DEFAULT_CAP,
                                shoeStyle = ShoeStyle.entries.firstOrNull { it.name == pStr("shoeStyle", "") } ?: ShoeStyle.LEATHER,
                                gloveStyle = GloveStyle.entries.firstOrNull { it.name == pStr("gloveStyle", "") } ?: GloveStyle.WHITE,
                                armorStyle = ArmorStyle.entries.firstOrNull { it.name == pStr("armorStyle", "") } ?: ArmorStyle.NONE,
                                maskStyle = MaskStyle.entries.firstOrNull { it.name == pStr("maskStyle", "") } ?: MaskStyle.NONE,
                                capeStyle = CapeStyle.entries.firstOrNull { it.name == pStr("capeStyle", "") } ?: CapeStyle.NONE,
                                colorTheme = CustomColorTheme.entries.firstOrNull { it.name == pStr("colorTheme", "") } ?: CustomColorTheme.CLASSIC
                            )
                        )
                    }
                }
            }

            val timeTrialMap = mutableMapOf<Int, Int>()
            extractObject("bestTimeTrialSec")?.let { tObj ->
                Regex("\"(\\d+)\"\\s*:\\s*(\\d+)").findAll(tObj).forEach { m ->
                    val st = m.groupValues[1].toIntOrNull()
                    val sec = m.groupValues[2].toIntOrNull()
                    if (st != null && sec != null) timeTrialMap[st] = sec
                }
            }

            val parsedTitles = (extractStringArray("unlockedTitles") + "ماجراجوی قارچ‌خور").toSet()
            val activeTitle = optStr("activeTitle", "ماجراجوی قارچ‌خور").let { if (it in parsedTitles) it else "ماجراجوی قارچ‌خور" }

            PlayerProgressionProfile(
                level = optInt("level", 1).coerceIn(1, MAX_PLAYER_LEVEL),
                xp = optInt("xp", 0).coerceAtLeast(0),
                skillPoints = optInt("skillPoints", 2).coerceAtLeast(0),
                upgradeTokens = optInt("upgradeTokens", 50).coerceAtLeast(0),
                goldCoins = optInt("goldCoins", 120).coerceIn(0, MAX_WALLET_GOLD),
                totalKills = optInt("totalKills", 0).coerceAtLeast(0),
                stagesClearedCount = optInt("stagesClearedCount", 0).coerceAtLeast(0),
                highestWorldCleared = optInt("highestWorldCleared", 0).coerceIn(0, TOTAL_WORLDS),
                highestStageUnlocked = optInt("highestStageUnlocked", 1).coerceIn(1, TOTAL_STORY_STAGES),
                newGamePlusUnlocked = optBool("newGamePlusUnlocked", false),
                newGamePlusCycle = optInt("newGamePlusCycle", 0).coerceAtLeast(0),
                veryHardCleared = optBool("veryHardCleared", false),
                nightmareCleared = optBool("nightmareCleared", false),
                bossesDefeatedCount = optInt("bossesDefeatedCount", 0).coerceAtLeast(0),
                secretsFoundCount = optInt("secretsFoundCount", 0).coerceAtLeast(0),
                selectedCompanion = selectedCompanion,
                unlockedCompanions = unlockedCompanions,
                skillRanks = skills,
                weaponUpgrades = weapons,
                unlockedWeapons = unlockedWeapons,
                unlockedCharacters = unlockedCharacters,
                completedChallenges = extractStringArray("challenges"),
                achievements = extractStringArray("achievements"),
                inventory = inventory,
                seenItemTutorials = seenTutorials,
                savedAppearanceProfiles = appearanceProfiles,
                characterPowers = charPowers,
                characterUpgrades = charUpgrades,
                activeTitle = activeTitle,
                unlockedTitles = parsedTitles,
                bestTimeTrialSec = timeTrialMap,
                bestSurvivalWave = optInt("bestSurvivalWave", 0),
                bestBossRushStage = optInt("bestBossRushStage", 0),
                customWeapons = LabFusionSystem.decodeWeapons(extractBracketBody("customWeapons")),
                equippedLabWeaponId = optStr("equippedLabWeaponId", "").ifBlank { null },
                customPowers = LabFusionSystem.decodePowers(extractBracketBody("customPowers")),
                equippedLabPowerId = optStr("equippedLabPowerId", "").ifBlank { null },
                customHeroes = LabFusionSystem.decodeHeroes(extractBracketBody("customHeroes")),
                equippedLabHeroId = optStr("equippedLabHeroId", "").ifBlank { null }
            )
        } catch (_: Throwable) {
            PlayerProgressionProfile()
        }
    }
}
