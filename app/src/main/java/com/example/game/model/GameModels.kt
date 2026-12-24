package com.example.game.model

const val TILE_SIZE = 16f
const val WORLD_HEIGHT_TILES = 15
const val WORLD_HEIGHT_PX = WORLD_HEIGHT_TILES * TILE_SIZE // 240f
const val AK47_MAG_SIZE = 30
const val CLASSIC_STAGE_COUNT = 4
const val TOTAL_WORLDS = 100
const val TOTAL_STORY_STAGES = 400 // 100 worlds x 4 stages each (World 1 classic 1-1..1-4 untouched)
const val MAX_WEAPON_LEVEL = 5
const val MAX_PLAYER_LEVEL = 50
const val MAX_WALLET_GOLD = 5000

enum class GamePhase {
    TITLE,
    WORLD_INTRO,
    PLAYING,
    PAUSED,
    WEAPON_SELECT,
    MAGIC_SELECT,
    ELEMENT_SELECT,
    ITEM_TUTORIAL,
    PIPE_TRANSITION,
    DYING,
    FLAGPOLE_SLIDE,
    CASTLE_WALK,
    BOWSER_DEFEAT,
    STAGE_CLEAR_GRADE,
    GAME_OVER,
    VICTORY
}

enum class GameMode(
    val persianName: String,
    val persianDesc: String
) {
    STORY("حالت داستانی", "۴۰۰ مرحله در ۱۰۰ دنیای متنوع و اختصاصی (هر دنیا ۴ مرحله)"),
    BOSS_RUSH("نبرد باس‌ها (Boss Rush)", "مبارزه پیاپی با تمام باس‌های قدرتمند بازی"),
    SURVIVAL("حالت بقا (Survival)", "موج‌های بی‌پایان دشمنان در میدان نبرد"),
    TIME_TRIAL("رکورد زمانی (Time Trial)", "عبور از مراحل با سرعت بالا برای مدال طلا"),
    CHALLENGE("حالت چالشی (اتفاقات غیرمنتظره)", "حالت قدیمی پرهیجان با رویدادهای ناگهانی در همه مراحل + XP دوبرابر"),
    NEW_GAME_PLUS("دور دوم (+New Game)", "دشمنان و باس‌های تقویت‌شده با جوایز اسطوره‌ای")
}

enum class SpecialChallenge(
    val persianName: String,
    val persianDesc: String,
    val rewardTokens: Int,
    val rewardTitle: String
) {
    NONE("بدون چالش خاص", "بازی عادی یا حالت انتخابی", 0, ""),
    NO_DAMAGE("عبور بدون آسیب", "اتمام مرحله بدون دریافت حتی یک ضربه", 60, "سایه دست‌نیافتنی"),
    BOSS_NO_MUSHROOM("شکست باس بدون قارچ", "پیروزی در مرحله بدون خوردن هیچ قارچی", 70, "جنگجوی ناب"),
    SINGLE_WEAPON("فقط یک سلاح", "اتمام مرحله فقط با اولین سلاح بدون تعویض", 55, "تک‌سلاح حرفه‌ای"),
    TIMED_RUN("رکورد سرعت ۹۰ ثانیه", "عبور از مرحله در کمتر از ۹۰ ثانیه", 65, "بادپا"),
    ALL_SECRETS("جمع‌آوری تمام اسرار", "یافتن تمام سکه‌ها و آیتم‌های ویژه مسیر", 75, "کاشف اسرار"),
    NO_CHECKPOINT("بدون چک‌پوینت", "عبور از مرحله بدون فعال‌سازی چک‌پوینت", 65, "بی‌باک")
}

enum class DifficultyLevel(
    val persianName: String,
    val persianDesc: String,
    val infiniteAmmo: Boolean,
    val enemySpeedMult: Float,
    val bossHpMult: Float,
    val timeMult: Float,
    val xpMult: Float,
    val damageTakenMult: Float = 1.0f,
    val requiresVeryHardClear: Boolean = false
) {
    EASY("آسان", "جان اضافه و آسیب کمتر • تیر نامحدود", true, 0.82f, 0.75f, 1.25f, 0.80f, 0.70f),
    NORMAL("معمولی", "تیر خشاب نامحدود • تعادل کلاسیک", true, 1.00f, 1.00f, 1.00f, 1.00f, 1.00f),
    HARD("سخت", "دشمنان سریع‌تر • باس‌های جان‌سخت • XP +۳۵٪", true, 1.25f, 1.50f, 0.90f, 1.35f, 1.15f),
    VERY_HARD("بسیار سخت", "تیر محدود • دشمنان تاکتیکی • XP +۷۵٪", false, 1.40f, 1.75f, 0.82f, 1.75f, 1.25f),
    LEGENDARY("افسانه‌ای", "مهمات محدود • باس‌های خشمگین • XP +۱۲۵٪", false, 1.52f, 1.90f, 0.78f, 2.25f, 1.38f),
    NIGHTMARE("کابوس", "مهمات محدود • باس سگ‌جون ۲× • قفل تا پایان بسیار سخت", false, 1.65f, 2.00f, 0.72f, 2.75f, 1.55f, requiresVeryHardClear = true)
}

enum class LevelTheme(val persianWorldName: String) {
    OVERWORLD("دنیای ۱: دشت کلاسیک"),
    UNDERGROUND("دنیای ۱: غار زیرزمینی"),
    ATHLETIC("دنیای ۱: آسمان‌راه‌های کلاسیک"),
    CASTLE("دنیای ۱: قلعه اژدها"),
    FOREST("دنیای ۲: جنگل قارچ‌ها"),
    UNDERWATER("دنیای ۳: اعماق اقیانوس"),
    ICE("دنیای ۳: پادشاهی یخ"),
    FIRE_LAND("دنیای ۴: سرزمین آتش"),
    DESERT("دنیای ۵: صحرای مرموز"),
    SKY_ISLANDS("دنیای ۶: جزایر آسمانی"),
    DARK_CAVES("دنیای ۷: غارهای تاریک"),
    STORM_LAND("دنیای ۷: سرزمین طوفان"),
    ABANDONED_CITY("دنیای ۸: شهر متروکه"),
    SHADOW_WORLD("دنیای ۸: دنیای سایه"),
    DARK_CASTLE("دنیای ۹: قلعه تاریکی"),
    ANCIENT_WORLD("دنیای ۱۰: دنیای باستانی"),
    SECRET_REALM("دنیای ۱۰: دنیای مخفی افسانه‌ای"),
    CANDY_VOID("دنیای ۱۱: سرزمین آب‌نبات سمی"),
    CLOCKWORK_GEARS("دنیای ۱۲: برج چرخ‌دنده‌های زمان"),
    CRYSTAL_ABYSS("دنیای ۱۳: مغاک کریستال‌های معلق"),
    BONE_GRAVEYARD("دنیای ۱۴: گورستان استخوانی"),
    NEON_CYBERGRID("دنیای ۱۵: شبکه سایبری نئون"),
    MUSHROOM_GALAXY("دنیای ۱۶: کهکشان قارچ‌های فضایی"),
    MIRROR_LABYRINTH("دنیای ۱۷: هزارتوی آینه‌های شکسته"),
    MAGMA_FACTORY("دنیای ۱۸: کارخانه گدازه و تیغه"),
    HAUNTED_OCEAN("دنیای ۱۹: اقیانوس ارواح"),
    ORIGAMI_SKY("دنیای ۲۰: آسمان کاغذی طوفانی"),
    GRAVITY_RIFT("دنیای ۲۱: شکاف جاذبه فضا"),
    TOXIC_JUNGLE("دنیای ۲۲: جنگل اسیدی جهش‌یافته"),
    OBSIDIAN_CITADEL("دنیای ۲۳: ارگ آبسیدین سیاه"),
    GOLDEN_MIRAGE("دنیای ۲۴: سراب طلایی و تله‌ها"),
    CHRONO_CHAOS("دنیای ۲۵: آشوب زمان و مکان"),
    OMEGA_THRONE("دنیای ۲۶: تاج‌وتخت اُمگا (فینال ۱۰۰)")
}

enum class MarioForm {
    SMALL,
    SUPER,
    FIRE
}

enum class WeaponRarity(
    val persianName: String,
    val colorArgb: Long,
    val damageMult: Float
) {
    COMMON("معمولی", 0xFF94A3B8L, 1.00f),
    UNCOMMON("غیرمعمول", 0xFF4ADE80L, 1.12f),
    RARE("کمیاب", 0xFF38BDF8L, 1.25f),
    EPIC("حماسی", 0xFFA78BFAL, 1.45f),
    LEGENDARY("افسانه‌ای", 0xFFFACC15L, 1.70f),
    MYTHIC("اسطوره‌ای", 0xFFF43F5EL, 2.00f)
}

typealias ItemRarity = WeaponRarity

enum class WeaponType(
    val persianName: String,
    val persianDesc: String,
    val shortTag: String,
    val nightmareBaseAmmo: Int,
    val accentArgb: Long,
    val baseRarity: WeaponRarity = WeaponRarity.COMMON,
    val isFreeStarter: Boolean = false,
    val unlockTaskDesc: String = "باز از ابتدا",
    val unlockGoldCost: Int = 0
) {
    AK47("AK-47 کلاش", "رگبار کلاسیک متعادل و پوکه‌پران", "AK-47", 36, 0xFFFB7185L, WeaponRarity.COMMON, true),
    M4("M4 کاربین", "دقت بالا و نرخ آتش پایدار برای نبرد متوسط", "M4", 42, 0xFF60A5FAL, WeaponRarity.RARE, false, "کسب ۲۰ حذف دشمن", 180),
    M16("M16 تاکتیکی", "شلیک رگباری دوتایی با برد بلند", "M16", 45, 0xFF818CF8L, WeaponRarity.RARE, false, "پاکسازی مرحله ۱-۲", 240),
    MP4("MP4 رگبار سریع", "شلیک فوق‌سریع و پرحجم", "MP4", 55, 0xFF38BDF8L, WeaponRarity.COMMON, true),
    MP5("MP5 کماندویی", "تیربار دستی چابک و سبک حین دویدن", "MP5", 60, 0xFF2DD4BFL, WeaponRarity.COMMON, false, "رسیدن به کمبوی ۵", 160),
    UZI("یوزی (UZI)", "پاشش سریع گلوله در نبرد نزدیک", "UZI", 64, 0xFF34D399L, WeaponRarity.COMMON, false, "کسب ۳۵ حذف دشمن", 150),
    SHOTGUN("شاتگان ۵-لول", "۵ ساچمه هم‌زمان + عقب‌زدن شدید", "SHOTGUN", 18, 0xFFF97316L, WeaponRarity.RARE, true),
    CALIBER("تک‌تیرانداز کالیبر", "گلوله سنگین نفوذگر + شانس کریت", "CALIBER", 16, 0xFFFACC15L, WeaponRarity.EPIC, false, "رسیدن به سطح ۴ قهرمان", 350),
    HEAVY_PISTOL("کلت سنگین", "تک‌تیر پرقدرت با دقت عالی و تعویض سریع", "PISTOL", 28, 0xFFE2E8F0L, WeaponRarity.COMMON, true),
    MINIGUN("مینی‌گان سنگین", "تیربار چرخشی فوق‌سریع با رگبار بی‌وقفه", "MINIGUN", 90, 0xFFA78BFAL, WeaponRarity.EPIC, false, "کسب ۸۰ حذف دشمن", 420),
    GRENADE_LAUNCHER("نارنجک‌انداز", "شلیک نارنجک قوسی با انفجار منطقه‌ای", "GRENADE", 14, 0xFF84CC16L, WeaponRarity.RARE, false, "پاکسازی دنیای ۲", 320),
    RPG("آر‌پی‌جی (RPG)", "راکت انفجاری با موج تخریب", "RPG", 10, 0xFF4ADE80L, WeaponRarity.EPIC, false, "شکست ۳ باس", 450),
    LASER("لیزر پلاسما", "پرتو انرژی خطی با عبور از تمام دشمنان", "LASER", 24, 0xFF22D3EEL, WeaponRarity.LEGENDARY, false, "پاکسازی دنیای ۴", 600),
    FLAMETHROWER("شعله‌افکن اژدها", "موج آتش مداوم + سوختن تدریجی دشمنان", "FLAME", 60, 0xFFEF4444L, WeaponRarity.EPIC, false, "شکست ۴ باس", 480),
    BOW("کمان جنگی", "تیر بی‌صدا و نفوذگر با پرواز قوسی تیز", "BOW", 30, 0xFFF59E0BL, WeaponRarity.RARE, false, "کشف ۲ گنج مخفی", 260),
    SWORD_BLADE("شمشیر انرژی", "ضربه نزدیک قدرتمند + ارسال موج انرژی", "SWORD", 999, 0xFF67E8F9L, WeaponRarity.EPIC, false, "رسیدن به سطح ۵ قهرمان", 520),
    WAR_HAMMER("چکش جنگی", "ضربه سنگین کوبنده با شکستن زره و لرزه زمین", "HAMMER", 999, 0xFFD97706L, WeaponRarity.EPIC, false, "پاکسازی دنیای ۳", 500),
    ELEMENT_STAFF("عصای عنصری", "شلیک گوی جادویی هماهنگ با عنصر فعال", "STAFF", 40, 0xFFC084FCL, WeaponRarity.LEGENDARY, false, "پاکسازی دنیای ۵", 650),
    PLASMA_SHOTGUN("شاتگان پلاسما", "۷ ساچمه پلاسمایی پرقدرت با عبور از زره", "PLASMA", 20, 0xFF38BDF8L, WeaponRarity.EPIC, false, "پاکسازی دنیای ۵", 720),
    FROST_CANNON("توپ یخ‌ساز", "شلیک گوی یخ انفجاری و انجماد دشمنان گروهی", "FROST", 18, 0xFF7DD3FCL, WeaponRarity.RARE, false, "پاکسازی دنیای ۳", 540),
    TESLA_COIL("سیم‌پیچ تسلا", "صاعقه زنجیره‌ای بین ۵ دشمن و ابطال سپر جادویی", "TESLA", 32, 0xFFFACC15L, WeaponRarity.LEGENDARY, false, "شکست ۶ باس", 820),
    DUAL_KATANA("کاتانای دوقلو", "ضربه برق‌آسا + موج دوقلوی برنده برای بازتاب", "KATANA", 999, 0xFFF472B6L, WeaponRarity.LEGENDARY, false, "کسب ۱۰۰ حذف دشمن", 780),
    CLUSTER_MORTAR("خمپاره خوشه‌ای", "شلیک بمب سنگین با انفجار خوشه‌ای زره‌شکن", "MORTAR", 12, 0xFFFB923CL, WeaponRarity.EPIC, false, "پاکسازی دنیای ۶", 760),
    RAILGUN("ریل‌گان الکترومغناطیس", "پرتو ابرصوت فوق‌سنگین ضد تانک و هسته مرکزی", "RAIL", 14, 0xFF22D3EEL, WeaponRarity.MYTHIC, false, "پاکسازی دنیای ۸", 980)
}

enum class WeaponLoadoutCategory(
    val persianLabel: String,
    val persianSubtitle: String,
    val accentArgb: Long,
    val iconWeapon: WeaponType
) {
    ALL("همه", "کل سلاح‌ها", 0xFFFFBF2EL, WeaponType.AK47),
    LAB("آزمایشگاه", "ساخته‌های شما", 0xFF2DD4BFL, WeaponType.RAILGUN),
    RIFLE("کلاش و رایفل", "AK-47 • M4 • M16", 0xFF38BDF8L, WeaponType.AK47),
    SMG("مسلسل دستی", "MP4 • MP5 • UZI", 0xFF10E57AL, WeaponType.MP5),
    HEAVY("شاتگان و سنگین", "شاتگان • مینی‌گان • RPG", 0xFFFF7A2FL, WeaponType.SHOTGUN),
    SNIPER("اسنایپر و دوربرد", "کالیبر • لیزر • ریل‌گان", 0xFFFFC933L, WeaponType.CALIBER),
    MELEE("نبرد نزدیک", "شمشیر • چکش • کاتانا", 0xFFF472B6L, WeaponType.DUAL_KATANA),
    TACTICAL("تاکتیکی و عنصری", "آتش • یخ • تسلا • عصا", 0xFFA78BFAL, WeaponType.TESLA_COIL)
}

val WeaponType.loadoutCategory: WeaponLoadoutCategory
    get() = when (this) {
        WeaponType.AK47, WeaponType.M4, WeaponType.M16 -> WeaponLoadoutCategory.RIFLE
        WeaponType.MP4, WeaponType.MP5, WeaponType.UZI -> WeaponLoadoutCategory.SMG
        WeaponType.HEAVY_PISTOL, WeaponType.SHOTGUN, WeaponType.PLASMA_SHOTGUN,
        WeaponType.MINIGUN, WeaponType.GRENADE_LAUNCHER, WeaponType.RPG,
        WeaponType.CLUSTER_MORTAR -> WeaponLoadoutCategory.HEAVY
        WeaponType.CALIBER, WeaponType.BOW, WeaponType.LASER, WeaponType.RAILGUN -> WeaponLoadoutCategory.SNIPER
        WeaponType.SWORD_BLADE, WeaponType.WAR_HAMMER, WeaponType.DUAL_KATANA -> WeaponLoadoutCategory.MELEE
        WeaponType.FLAMETHROWER, WeaponType.FROST_CANNON,
        WeaponType.TESLA_COIL, WeaponType.ELEMENT_STAFF -> WeaponLoadoutCategory.TACTICAL
    }

enum class ElementType(
    val persianName: String,
    val persianDesc: String,
    val colorArgb: Long,
    val ultimateName: String
) {
    FIRE("آتش", "گوی آتش، سوختن دشمنان و مسیر شعله‌ور", 0xFFFB923CL, "بارش شهاب آتشین"),
    WATER("آب", "موج آب، سپر حبابی، انجماد و شنای سریع", 0xFF38BDF8L, "سونامی یخ‌ساز"),
    EARTH("خاک", "پرتاب صخره، زره سنگی و ایجاد سکوی دفاعی", 0xFFD97706L, "زمین‌لرزه عظیم"),
    WIND("باد", "پرش بلند، دش باد، گردباد و فرود آرام", 0xFF34D399L, "گردباد طوفانی")
}

enum class ElementComboType(
    val e1: ElementType,
    val e2: ElementType,
    val persianName: String,
    val persianDesc: String,
    val colorArgb: Long
) {
    STEAM_EXPLOSION(
        ElementType.FIRE, ElementType.WATER,
        "انفجار بخار", "بخار داغ انفجاری با آسیب گسترده و گیج‌کردن دشمنان", 0xFFE2E8F0L
    ),
    MOLTEN_LAVA(
        ElementType.FIRE, ElementType.EARTH,
        "گدازه و حمله مذاب", "موج مذاب زره‌شکن + حوضچه آتشین روی زمین", 0xFFEA580CL
    ),
    FIRESTORM(
        ElementType.FIRE, ElementType.WIND,
        "طوفان آتش", "گردباد شعله‌ور پیش‌رونده که دشمنان را می‌سوزاند", 0xFFEF4444L
    ),
    BLIZZARD_STORM(
        ElementType.WATER, ElementType.WIND,
        "کولاک و طوفان یخی", "تگرگ و باد سرد برای منجمد کردن کل صحنه", 0xFF67E8F9L
    ),
    TANGLING_VINES(
        ElementType.WATER, ElementType.EARTH,
        "ریشه‌های گیرانداز", "رویش گیاهان مهاجم برای قفل دشمن و بازیابی HP", 0xFF22C55EL
    ),
    SANDSTORM(
        ElementType.EARTH, ElementType.WIND,
        "طوفان شن", "گردباد شنی برای پس‌زدن دشمنان و کاهش دقت تیرشان", 0xFFFBBF24L
    );

    companion object {
        fun resolve(a: ElementType?, b: ElementType?): ElementComboType? {
            if (a == null || b == null || a == b) return null
            return entries.firstOrNull { (it.e1 == a && it.e2 == b) || (it.e1 == b && it.e2 == a) }
        }
    }
}

enum class MagicType(
    val persianName: String,
    val persianDesc: String,
    val colorArgb: Long
) {
    NONE("بدون جادو", "", 0xFFFFFFFFL),
    LIGHTNING("رعد و برق", "صاعقه پرسرعت و زنجیره‌ای روی دشمنان", 0xFFFACC15L),
    ICE("یخ", "انجماد کامل دشمنان + قابلیت لگد زدن", 0xFF38BDF8L),
    FIRE("آتش", "گوی‌های آتشین سه‌گانه با سوختن تدریجی", 0xFFFB923CL),
    WIND("باد", "گردباد عظیم با دفع تیرها و پرتاب دشمنان", 0xFF34D399L),
    EARTHQUAKE("زمین‌لرزه", "کوبش لرزه‌ای زمین و پرتاب دشمنان اطراف", 0xFFD97706L),
    SHADOW_CLONE("سایه دوقلو", "احضار همزاد شبحی که هم‌زمان شلیک می‌کند", 0xFFA78BFAL),
    GRAVITY_VORTEX("سیاه‌چاله جاذبه", "مکش دشمنان نزدیک به مرکز و انفجار جاذبه", 0xFF818CF8L),
    ORBIT_BLADES("تیغه‌های نورانی", "۳ تیغه چرخان برای دفع تیرها و بریدن دشمنان", 0xFF2DD4BFL),
    METEOR_SHOWER("بارش شهاب", "سقوط ۵ شهاب آتشین انفجاری روی دشمنان پیش‌رو", 0xFFEF4444L),
    CHRONO_FREEZE("توقف زمان", "کندکردن و انجماد کل دشمنان صحنه برای ۶ ثانیه", 0xFF67E8F9L),
    CHAIN_JUDGMENT("صاعقه داوری", "تخلیه الکتریکی پیوسته روی تمام دشمنان نزدیک", 0xFFFDE047L),
    CRYSTAL_AEGIS("گنبد بلورین", "سپر محافظ + انفجار کریستالی پیرامون قهرمان", 0xFFC084FCL)
}

enum class HairStyle(val persianName: String) {
    CAP("کلاه کلاسیک"),
    SPIKY("مدل تیغ‌تیغی"),
    LONG("موی بلند"),
    AFRO("موی حجیم"),
    MOHAWK("مدل پانک")
}

enum class HairColor(val persianName: String, val argb: Int) {
    BROWN("قهوه‌ای", 0xFF6B3F1FL.toInt()),
    BLACK("مشکی", 0xFF1F2937L.toInt()),
    GOLD("طلایی", 0xFFFACC15L.toInt()),
    CRIMSON("قرمز آتشین", 0xFFEF4444L.toInt()),
    NEON_BLUE("آبی نئون", 0xFF38BDF8L.toInt()),
    SILVER("نقره‌ای", 0xFFE2E8F0L.toInt())
}

enum class OutfitStyle(val persianName: String, val primaryArgb: Int, val secondaryArgb: Int) {
    CLASSIC_RED("لباس کلاسیک", 0xFFE52521L.toInt(), 0xFF1E3A8AL.toInt()),
    NINJA_BLUE("زره‌پوش آبی", 0xFF0284C7L.toInt(), 0xFF0F172AL.toInt()),
    ROYAL_GOLD("لباس سلطنتی", 0xFFF59E0BL.toInt(), 0xFF78350FL.toInt()),
    SHADOW_VIOLET("لباس سایه", 0xFF7C3AEDL.toInt(), 0xFF1E1B4BL.toInt()),
    EMERALD_HUNTER("لباس جنگلی", 0xFF16A34AL.toInt(), 0xFF14532DL.toInt()),
    CRIMSON_KNIGHT("شوالیه سرخ", 0xFFDC2626L.toInt(), 0xFF334155L.toInt())
}

enum class FaceStyle(val persianName: String) {
    CLASSIC_STACHE("سبیل کلاسیک"),
    COOL_SHADES("عینک آفتابی"),
    FIERCE_HERO("چهره قهرمان"),
    HAPPY_SMILE("لبخند شاد"),
    NINJA_MASK("صورت‌بند نینجا")
}

enum class HatStyle(val persianName: String) {
    DEFAULT_CAP("کلاه عادی"),
    KNIGHT_HELM("کلاهخود شوالیه"),
    ROYAL_CROWN("تاج طلایی"),
    WIZARD_HAT("کلاه جادوگر"),
    NINJA_BAND("هدبند نینجا"),
    CYBER_HELM("کلاه سایبری"),
    NONE("بدون کلاه")
}

enum class ShoeStyle(val persianName: String, val argb: Int) {
    LEATHER("چکمه چرمی", 0xFF78350F.toInt()),
    SPEED_BOOTS("کفش سرعت فیروزه‌ای", 0xFF06B6D4.toInt()),
    IRON_GREAVES("کفش زره‌ای", 0xFF64748B.toInt()),
    NINJA_TABI("کفش نینجا", 0xFF1E293B.toInt()),
    GOLD_BOOTS("چکمه طلایی", 0xFFF59E0B.toInt())
}

enum class GloveStyle(val persianName: String, val argb: Int) {
    WHITE("دستکش کلاسیک", 0xFFFCFCFC.toInt()),
    COMBAT("دستکش رزمی", 0xFF334155.toInt()),
    FIRE("دستکش آتشین", 0xFFEA580C.toInt()),
    SHADOW("دستکش سایه", 0xFF7C3AED.toInt()),
    GOLD("دستکش طلایی", 0xFFFACC15.toInt())
}

enum class ArmorStyle(val persianName: String, val argb: Int) {
    NONE("بدون زره", 0x00000000),
    LIGHT_VEST("جلیقه چابک", 0xFF38BDF8.toInt()),
    KNIGHT_PLATE("زره شوالیه", 0xFF94A3B8.toInt()),
    DRAGON_SCALE("زره اژدها", 0xFFDC2626.toInt()),
    CYBER_EXO("زره سایبری", 0xFF22D3EE.toInt())
}

enum class MaskStyle(val persianName: String) {
    NONE("بدون ماسک"),
    NINJA_CLOTH("ماسک نینجا"),
    PHANTOM("نقاب سایه"),
    CYBER_VISOR("ویزور لیزری"),
    ROYAL_MASK("نقاب طلایی")
}

enum class CapeStyle(val persianName: String, val argb: Int) {
    NONE("بدون شنل", 0x00000000),
    HERO_RED("شنل قهرمان", 0xFFDC2626.toInt()),
    SHADOW_VIOLET("شنل سایه", 0xFF7C3AED.toInt()),
    FLAME_GOLD("شنل شعله‌ور", 0xFFF59E0B.toInt()),
    ICE_AZURE("شنل یخی", 0xFF0284C7.toInt())
}

enum class CustomColorTheme(val persianName: String, val accentArgb: Long) {
    CLASSIC("تم کلاسیک", 0xFFE52521L),
    FIRE("تم آتشین", 0xFFFB923CL),
    ICE("تم یخی", 0xFF38BDF8L),
    SHADOW("تم سایه‌ای", 0xFFA78BFAL),
    FOREST("تم جنگلی", 0xFF22C55EL),
    ROYAL("تم سلطنتی", 0xFFFACC15L)
}

data class CustomCharacterConfig(
    val hairStyle: HairStyle = HairStyle.SPIKY,
    val hairColor: HairColor = HairColor.BROWN,
    val outfitStyle: OutfitStyle = OutfitStyle.NINJA_BLUE,
    val faceStyle: FaceStyle = FaceStyle.COOL_SHADES,
    val hatStyle: HatStyle = HatStyle.DEFAULT_CAP,
    val shoeStyle: ShoeStyle = ShoeStyle.LEATHER,
    val gloveStyle: GloveStyle = GloveStyle.WHITE,
    val armorStyle: ArmorStyle = ArmorStyle.NONE,
    val maskStyle: MaskStyle = MaskStyle.NONE,
    val capeStyle: CapeStyle = CapeStyle.NONE,
    val colorTheme: CustomColorTheme = CustomColorTheme.CLASSIC
)

data class SavedAppearanceProfile(
    val id: String,
    val name: String,
    val config: CustomCharacterConfig
)

enum class HeroActivePower(
    val persianName: String,
    val persianDesc: String,
    val colorArgb: Long
) {
    FIRE_BURST("انفجار آتشین", "گوی‌های آتش و سوزاندن دشمنان", 0xFFFB923CL),
    ICE_NOVA("موج انجماد", "منجمد کردن دشمنان و سپر حبابی", 0xFF38BDF8L),
    LIGHTNING_STRIKE("صاعقه زنجیره‌ای", "رعد و برق پرسرعت بین دشمنان", 0xFFFACC15L),
    WIND_CYCLONE("گردباد طوفان", "پرش بلند و دفع تیرهای دشمن", 0xFF34D399L),
    SHADOW_STEP("گام سایه", "احضار همزاد و حمله نفوذی", 0xFFA78BFAL),
    LIGHT_HEAL("پرتو شفا", "بازیابی HP و شکستن تاریکی", 0xFFFEF08AL),
    EARTH_QUAKE("کوبش زمین", "لرزش زمین + لایه زره دفاعی", 0xFFD97706L),
    POISON_MIST("ابر سمی", "مسمومیت پیوسته روی دشمنان مقاوم", 0xFF22C55EL),
    CHRONO_BUBBLE("حباب زمان", "انجماد زمانی دشمنان اطراف و سپر محافظ", 0xFF67E8F9L),
    MAGMA_ERUPTION("فوران گدازه", "آتش‌فشان شهاب و انفجار زره‌شکن", 0xFFEF4444L),
    SOLAR_FLARE("شعله خورشید", "پرتو نور کورکننده + بازیابی انرژی", 0xFFFDE047L),
    GRAVITY_CRUSH("فشار گرانش", "کشش دشمنان به سیاه‌چاله و کوبش", 0xFF818CF8L)
}

enum class CompanionType(
    val persianName: String,
    val persianDesc: String,
    val accentArgb: Long,
    val unlockLevel: Int = 99,
    val unlockTaskDesc: String = "",
    val unlockGoldCost: Int = 500,
    val isRealCompanion: Boolean = true
) {
    NONE("بدون همراه", "هنوز همراهی انتخاب نشده — با انجام ماموریت آزاد کنید", 0xFF94A3B8L, 1, "پیش‌فرض", 0, false),
    UPGRADED_YOSHI("یوشی ارتقایافته", "شکار دشمنان، حمله زبان و تقویت پرش", 0xFF4ADE80L, 2, "پاکسازی دنیای ۱ (مرحله ۱-۴)", 420),
    FIRE_DRAGON("اژدهای آتشین", "شلیک گوی آتش و سوزاندن باس‌ها", 0xFFEF4444L, 3, "شکست ۲ باس", 520),
    ICE_BIRD("پرنده یخی", "پرتاب کریستال یخی و کندکردن دشمنان", 0xFF38BDF8L, 4, "پاکسازی دنیای ۳", 480),
    SUPPORT_BOT("ربات پشتیبان", "شلیک لیزر خودکار + شارژ سپر انرژی", 0xFF22D3EEL, 3, "کسب ۴۰ حذف دشمن", 450),
    STONE_GUARDIAN("نگهبان سنگی", "ضربه سنگی نزدیک و کاهش آسیب دریافتی", 0xFFD97706L, 4, "پاکسازی دنیای ۲", 540),
    WIND_SPIRIT("روح باد", "جذب سکه‌ها و نمایش آیتم‌های مخفی", 0xFF34D399L, 5, "کشف ۳ گنج مخفی", 500),
    HEALER_CREATURE("موجود درمانگر", "بازیابی تدریجی HP قهرمان در طول نبرد", 0xFFF472B6L, 5, "رسیدن به سطح ۵ قهرمان", 620),
    SHADOW_CREATURE("موجود سایه‌ای", "حملات سریع سایه‌ای به دشمنان زره‌دار", 0xFFA78BFAL, 6, "رسیدن به کمبوی ۸", 650),
    THUNDER_HAWK("شاهین صاعقه", "حمله برق‌آسا و ابطال سپر جادوگران", 0xFFFACC15L, 6, "شکست ۵ باس", 720),
    CRYSTAL_FAIRY("پری کریستال", "کاهش زمان انتظار جادو و سپر محافظ", 0xFF22D3EEL, 7, "پاکسازی دنیای ۴", 760),
    LAVA_GOLEM_PET("گولم گدازه", "پرتاب سنگ مذاب زره‌شکن علیه تانک‌ها", 0xFFFB923CL, 8, "کسب ۱۲۰ حذف دشمن", 800),
    CHRONO_OWL("جغد زمان", "کندکردن دشمنان و افزایش XP دریافتی", 0xFFA78BFAL, 9, "پاکسازی دنیای ۶", 880);

    companion object {
        val realCompanions: List<CompanionType> get() = entries.filter { it.isRealCompanion }
    }
}

enum class PlayableCharacter(
    val persianName: String,
    val persianTrait: String,
    val speedMultiplier: Float,
    val jumpMultiplier: Float,
    val speedRating: Int,
    val jumpRating: Int,
    val powerRating: Int,
    val bonusMaxHp: Int = 0,
    val canGlide: Boolean = false,
    val innateDoubleJump: Boolean = false,
    val innateShield: Boolean = false,
    val innateSword: Boolean = false,
    val innateElement: ElementType? = null,
    val defaultPrimaryPower: HeroActivePower = HeroActivePower.FIRE_BURST,
    val defaultSecondaryPower: HeroActivePower = HeroActivePower.LIGHTNING_STRIKE,
    val unlockLevelReq: Int = 1,
    val accentArgb: Long = 0xFFE52521L,
    val isFreeStarter: Boolean = false,
    val unlockTaskDesc: String = "باز از ابتدا",
    val unlockGoldCost: Int = 0
) {
    MARIO("ماریو", "متعادل و کلاسیک • +۱۰٪ امتیاز", 1.00f, 1.00f, 3, 3, 3, defaultPrimaryPower = HeroActivePower.FIRE_BURST, defaultSecondaryPower = HeroActivePower.EARTH_QUAKE, accentArgb = 0xFFE52521L, isFreeStarter = true),
    LUIGI("لوئیجی", "پرش بلندتر و کنترل نرم در هوا", 0.98f, 1.06f, 3, 5, 3, defaultPrimaryPower = HeroActivePower.WIND_CYCLONE, defaultSecondaryPower = HeroActivePower.LIGHTNING_STRIKE, accentArgb = 0xFF10B981L, isFreeStarter = true),
    TOAD("تود", "بیشترین سرعت حرکت و تیر چابک‌تر", 1.10f, 0.97f, 5, 3, 4, defaultPrimaryPower = HeroActivePower.LIGHTNING_STRIKE, defaultSecondaryPower = HeroActivePower.WIND_CYCLONE, accentArgb = 0xFF38BDF8L, isFreeStarter = true),
    PEACH("پرنسس پیچ", "شناوری آرام در هوا + جادوی سریع‌تر", 0.96f, 1.00f, 3, 4, 4, canGlide = true, defaultPrimaryPower = HeroActivePower.LIGHT_HEAL, defaultSecondaryPower = HeroActivePower.ICE_NOVA, unlockLevelReq = 2, accentArgb = 0xFFEC4899L, unlockTaskDesc = "رسیدن به سطح ۲ قهرمان", unlockGoldCost = 200),
    WARIO("واریو", "سپر ضربه آغازین + ۲۰٪ قدرت انفجار", 0.95f, 0.96f, 3, 2, 5, bonusMaxHp = 30, innateShield = true, defaultPrimaryPower = HeroActivePower.EARTH_QUAKE, defaultSecondaryPower = HeroActivePower.FIRE_BURST, unlockLevelReq = 2, accentArgb = 0xFFFACC15L, unlockTaskDesc = "کسب ۳۰ حذف دشمن", unlockGoldCost = 260),
    YOSHI("یوشی", "پرش دوگانه ذاتی + پرش بلند روی دشمن", 1.03f, 1.02f, 4, 5, 4, innateDoubleJump = true, defaultPrimaryPower = HeroActivePower.POISON_MIST, defaultSecondaryPower = HeroActivePower.WIND_CYCLONE, unlockLevelReq = 3, accentArgb = 0xFF4ADE80L, unlockTaskDesc = "پاکسازی دنیای ۱", unlockGoldCost = 320),
    ROSALINA("روزالینا", "شناوری کیهانی + جذب خودکار سکه‌ها", 1.00f, 1.04f, 4, 4, 5, canGlide = true, defaultPrimaryPower = HeroActivePower.ICE_NOVA, defaultSecondaryPower = HeroActivePower.LIGHT_HEAL, unlockLevelReq = 4, accentArgb = 0xFF22D3EEL, unlockTaskDesc = "کشف ۲ گنج مخفی", unlockGoldCost = 380),
    SHADOW_NINJA("نینجای سایه", "دش فوق‌سریع + شمشیر ویژه از ابتدا", 1.08f, 1.02f, 5, 4, 5, innateSword = true, defaultPrimaryPower = HeroActivePower.SHADOW_STEP, defaultSecondaryPower = HeroActivePower.LIGHTNING_STRIKE, unlockLevelReq = 4, accentArgb = 0xFFA78BFAL, unlockTaskDesc = "رسیدن به کمبوی ۶", unlockGoldCost = 450),
    FIRE_HERO("قهرمان آتش", "عنصر ذاتی آتش + مقاومت شعله و دمیج بیشتر", 1.02f, 1.00f, 4, 3, 5, bonusMaxHp = 15, innateElement = ElementType.FIRE, defaultPrimaryPower = HeroActivePower.FIRE_BURST, defaultSecondaryPower = HeroActivePower.MAGMA_ERUPTION, unlockLevelReq = 3, accentArgb = 0xFFFB923CL, unlockTaskDesc = "شکست ۲ باس", unlockGoldCost = 420),
    WATER_HERO("قهرمان آب", "عنصر ذاتی آب + شنای سریع و انجماد", 1.01f, 1.01f, 4, 4, 4, bonusMaxHp = 20, innateElement = ElementType.WATER, defaultPrimaryPower = HeroActivePower.ICE_NOVA, defaultSecondaryPower = HeroActivePower.CHRONO_BUBBLE, unlockLevelReq = 4, accentArgb = 0xFF0EA5E9L, unlockTaskDesc = "پاکسازی دنیای ۳", unlockGoldCost = 460),
    EARTH_HERO("قهرمان خاک", "عنصر ذاتی خاک + زره بالا و +۴۰ HP", 0.95f, 0.98f, 3, 3, 5, bonusMaxHp = 40, innateShield = true, innateElement = ElementType.EARTH, defaultPrimaryPower = HeroActivePower.EARTH_QUAKE, defaultSecondaryPower = HeroActivePower.POISON_MIST, unlockLevelReq = 3, accentArgb = 0xFFD97706L, unlockTaskDesc = "پاکسازی دنیای ۲", unlockGoldCost = 440),
    WIND_HERO("قهرمان باد", "عنصر ذاتی باد + پرواز و پرش دوگانه", 1.07f, 1.05f, 5, 5, 4, canGlide = true, innateDoubleJump = true, innateElement = ElementType.WIND, defaultPrimaryPower = HeroActivePower.WIND_CYCLONE, defaultSecondaryPower = HeroActivePower.LIGHTNING_STRIKE, unlockLevelReq = 5, accentArgb = 0xFF34D399L, unlockTaskDesc = "رسیدن به سطح ۵ قهرمان", unlockGoldCost = 520),
    SHADOW_MAGE("جادوگر سایه", "نفوذ جادویی بالا + همزاد سایه‌ای قدرتمند", 1.02f, 1.02f, 4, 4, 5, bonusMaxHp = 20, defaultPrimaryPower = HeroActivePower.SHADOW_STEP, defaultSecondaryPower = HeroActivePower.GRAVITY_CRUSH, unlockLevelReq = 6, accentArgb = 0xFF8B5CF6L, unlockTaskDesc = "پاکسازی دنیای ۵", unlockGoldCost = 580),
    CYBER_KNIGHT("شوالیه سایبری", "زره مکانیکی + شروع با سپر انرژی و صاعقه", 1.00f, 0.99f, 4, 3, 5, bonusMaxHp = 35, innateShield = true, defaultPrimaryPower = HeroActivePower.LIGHTNING_STRIKE, defaultSecondaryPower = HeroActivePower.CHRONO_BUBBLE, unlockLevelReq = 6, accentArgb = 0xFF22D3EEL, unlockTaskDesc = "کسب ۸۰ حذف دشمن", unlockGoldCost = 620),
    ANCIENT_GUARDIAN("نگهبان باستان", "مقاومت بسیار بالا + +۵۰ HP و پرش کوبنده", 0.96f, 1.00f, 3, 3, 5, bonusMaxHp = 50, innateShield = true, innateElement = ElementType.EARTH, defaultPrimaryPower = HeroActivePower.EARTH_QUAKE, defaultSecondaryPower = HeroActivePower.LIGHT_HEAL, unlockLevelReq = 8, accentArgb = 0xFFF59E0BL, unlockTaskDesc = "پاکسازی دنیای ۷", unlockGoldCost = 760),
    PHOENIX_KNIGHT("شوالیه ققنوس", "پرش دوگانه + عنصر آتش و احیای آتشین", 1.04f, 1.03f, 4, 4, 5, bonusMaxHp = 25, innateDoubleJump = true, innateElement = ElementType.FIRE, defaultPrimaryPower = HeroActivePower.MAGMA_ERUPTION, defaultSecondaryPower = HeroActivePower.SOLAR_FLARE, unlockLevelReq = 5, accentArgb = 0xFFEF4444L, unlockTaskDesc = "شکست ۵ باس", unlockGoldCost = 680),
    FROST_QUEEN("ملکه یخ", "شناوری یخی + انجماد سریع دشمنان", 0.99f, 1.02f, 3, 4, 5, bonusMaxHp = 25, canGlide = true, innateElement = ElementType.WATER, defaultPrimaryPower = HeroActivePower.ICE_NOVA, defaultSecondaryPower = HeroActivePower.CHRONO_BUBBLE, unlockLevelReq = 6, accentArgb = 0xFF7DD3FCL, unlockTaskDesc = "پاکسازی دنیای ۴", unlockGoldCost = 640),
    VOLT_STRIKER("تندر صاعقه", "بیشترین سرعت دویدن + صاعقه زنجیره‌ای", 1.13f, 1.03f, 5, 4, 5, defaultPrimaryPower = HeroActivePower.LIGHTNING_STRIKE, defaultSecondaryPower = HeroActivePower.WIND_CYCLONE, unlockLevelReq = 5, accentArgb = 0xFFFACC15L, unlockTaskDesc = "کسب ۶۰ حذف دشمن", unlockGoldCost = 590),
    CHRONO_THIEF("دزد زمان", "دش سریع + پرش دوگانه و کنترل زمان", 1.09f, 1.04f, 5, 5, 4, innateDoubleJump = true, defaultPrimaryPower = HeroActivePower.CHRONO_BUBBLE, defaultSecondaryPower = HeroActivePower.SHADOW_STEP, unlockLevelReq = 7, accentArgb = 0xFF67E8F9L, unlockTaskDesc = "رسیدن به کمبوی ۱۰", unlockGoldCost = 700),
    VOID_PALADIN("پالادین خلا", "شمشیر و سپر ذاتی + +۳۵ HP و جاذبه", 0.99f, 1.00f, 4, 3, 5, bonusMaxHp = 35, innateShield = true, innateSword = true, defaultPrimaryPower = HeroActivePower.GRAVITY_CRUSH, defaultSecondaryPower = HeroActivePower.SHADOW_STEP, unlockLevelReq = 8, accentArgb = 0xFFC084FCL, unlockTaskDesc = "پاکسازی دنیای ۶", unlockGoldCost = 820),
    SOLAR_MONK("راهب خورشید", "پرش بلند + پرتو شفا و شعله خورشیدی", 1.04f, 1.06f, 4, 5, 4, bonusMaxHp = 30, canGlide = true, defaultPrimaryPower = HeroActivePower.SOLAR_FLARE, defaultSecondaryPower = HeroActivePower.LIGHT_HEAL, unlockLevelReq = 7, accentArgb = 0xFFFDE047L, unlockTaskDesc = "کشف ۴ گنج مخفی", unlockGoldCost = 720),
    BOMBER_GOBLIN("گابلین بمب‌انداز", "زره انفجاری + سپر و دمیج بالای بمب", 0.97f, 0.98f, 3, 3, 5, bonusMaxHp = 25, innateShield = true, defaultPrimaryPower = HeroActivePower.MAGMA_ERUPTION, defaultSecondaryPower = HeroActivePower.FIRE_BURST, unlockLevelReq = 5, accentArgb = 0xFF84CC16L, unlockTaskDesc = "کسب ۹۰ حذف دشمن", unlockGoldCost = 560),
    MECHA_RANGER("تکاور مکانیکی", "زره پیشرفته + +۴۵ HP و قدرت تیر بالا", 1.02f, 1.00f, 4, 3, 5, bonusMaxHp = 45, innateShield = true, defaultPrimaryPower = HeroActivePower.LIGHTNING_STRIKE, defaultSecondaryPower = HeroActivePower.GRAVITY_CRUSH, unlockLevelReq = 9, accentArgb = 0xFF06B6D4L, unlockTaskDesc = "پاکسازی دنیای ۸", unlockGoldCost = 900),
    CUSTOM("قهرمان من", "شخصی‌سازی کامل +۵٪ برتری همه‌جانبه", 1.02f, 1.02f, 4, 4, 4, bonusMaxHp = 15, defaultPrimaryPower = HeroActivePower.FIRE_BURST, defaultSecondaryPower = HeroActivePower.SHADOW_STEP, accentArgb = 0xFFF59E0BL, isFreeStarter = true)
}

enum class ControlStyle {
    CLASSIC_ARCADE,
    JOYSTICK,
    DPAD
}

enum class UiExperienceMode(
    val persianName: String,
    val persianSubtitle: String
) {
    CLASSIC_DECK("کلاسیک دوبخشی", "نمایش کنسولی فعلی با صفحه بالا و کنترلر پایین"),
    MODERN_FULLSCREEN("مدرن تمام‌صفحه", "تمام‌صفحه، حرفه‌ای و بهینه برای گوشی با دکمه‌های شیشه‌ای")
}

enum class FpsTarget(
    val shortLabel: String,
    val persianSubtitle: String,
    val targetFps: Int
) {
    CLASSIC_30("30", "کلاسیک کم‌مصرف", 30),
    STANDARD_60("60", "کلاسیک اصلی", 60),
    HIGH_90("90", "روان", 90),
    ULTRA_120("120", "بسیار روان", 120),
    DEVICE_MAX("MAX", "حداکثر گوشی", 0)
}

data class GameSettings(
    val controlStyle: ControlStyle = ControlStyle.CLASSIC_ARCADE,
    val uiExperienceMode: UiExperienceMode = UiExperienceMode.CLASSIC_DECK,
    val fpsTarget: FpsTarget = FpsTarget.STANDARD_60,
    val doubleJumpEnabled: Boolean = true,
    val coinMagnetEnabled: Boolean = false,
    val screenShakeEnabled: Boolean = true,
    val damageNumbersEnabled: Boolean = true,
    val weatherEnabled: Boolean = true,
    val musicEnabled: Boolean = true,
    val sfxEnabled: Boolean = true,
    val ttsEnabled: Boolean = true,
    val musicVolume: Float = 0.85f,
    val sfxVolume: Float = 0.90f,
    val voiceVolume: Float = 1.00f,
    val aiCompanionEnabled: Boolean = true,
    val hapticEnabled: Boolean = true,
    val classicNoHpMode: Boolean = false,
    val unexpectedEventsEnabled: Boolean = false
)

enum class TileType {
    EMPTY,
    GROUND,
    BRICK,
    QUESTION,
    USED_BLOCK,
    HARD_BLOCK,
    CASTLE_BRICK,
    PIPE_TL,
    PIPE_TR,
    PIPE_BL,
    PIPE_BR,
    INVISIBLE_1UP,
    BRIDGE,
    AXE,
    LAVA_TOP,
    LAVA_BODY,
    TREE_TOP_LEFT,
    TREE_TOP_MID,
    TREE_TOP_RIGHT,
    TREE_TRUNK,
    FLAGPOLE_TOP,
    FLAGPOLE_POLE,
    WATER_TOP,
    WATER_BODY,
    ICE_BLOCK,
    SAND_BLOCK,
    QUICKSAND,
    CLOUD_PLATFORM,
    DARK_BRICK,
    CHECKPOINT_FLAG,
    SPIKE_TRAP,
    ELECTRIC_COIL,
    POISON_POOL_TOP,
    POISON_POOL_BODY,
    SAW_BLADE,
    LASER_GATE
}

enum class BlockContent {
    NONE,
    COIN,
    MULTI_COIN,
    POWER_UP,
    STAR,
    ONE_UP,
    SHIELD,
    FLYING_LEAF,
    ICE_FLOWER,
    SPEED_MUSHROOM,
    ARMOR_MUSHROOM,
    EXPLOSIVE_MUSHROOM,
    ELECTRIC_FLOWER,
    POISON_FLOWER,
    WEAPON_CRATE,
    AMMO_CRATE,
    HEALTH_HEART,
    YOSHI_EGG,
    ELEMENT_ORB,
    GIANT_MUSHROOM,
    INVISIBILITY_MUSHROOM,
    MULTI_JUMP_MUSHROOM,
    MAGNET_MUSHROOM,
    WIND_FLOWER,
    SHADOW_FLOWER,
    LIGHT_FLOWER,
    ENERGY_ELIXIR,
    REVIVAL_TOTEM,
    MYTHIC_RELIC,
    TREASURE_CHEST
}

data class TileCell(
    var type: TileType = TileType.EMPTY,
    var content: BlockContent = BlockContent.NONE,
    var hitsRemaining: Int = 0,
    var bumpOffset: Float = 0f,
    var bumpVelocity: Float = 0f,
    var warpTarget: WarpTarget? = null,
    var checkpointActivated: Boolean = false
)

data class WarpTarget(
    val toSubArea: Boolean,
    val destX: Float,
    val destY: Float
)

enum class WeatherType {
    CLEAR,
    RAIN,
    SNOW,
    SANDSTORM,
    ASH_EMBERS,
    THUNDERSTORM
}

enum class TacticalAIState {
    PATROL,
    CHASE,
    AMBUSH,
    RETREAT,
    FLANK,
    TAKE_COVER
}

enum class DynamicEventType(
    val persianTitle: String,
    val warningText: String,
    val accentArgb: Long
) {
    ENEMY_HORDE("هجوم گروهی دشمنان", "هشدار! موج دشمنان در حال نزدیک شدن است!", 0xFFEF4444L),
    FALLING_BOULDERS("ریزش سنگ و تخریب", "مراقب بالا باش! سنگ‌ها در حال سقوط هستند!", 0xFFD97706L),
    LIGHTNING_STORM("طوفان صاعقه", "هشدار رعدوبرق! از نقاط علامت‌دار دور شو!", 0xFFFACC15L),
    FLASH_FLOOD("موج سیل ناگهانی", "سطح آب بالا آمد! سریع به سکوهای بلند برو!", 0xFF38BDF8L),
    PIPE_AMBUSH("کمین از لوله‌ها", "دشمنان از دل زمین بیرون پریدند!", 0xFF22C55EL),
    GIANT_PURSUER("تعقیب غول عظیم", "فرار کن! غول کوبنده دنبالت افتاده!", 0xFFF43F5EL),
    TIMED_ESCAPE("فرار زمانی!", "فقط ۲۵ ثانیه تا بسته شدن دروازه فرصت داری!", 0xFFFB923CL),
    SURPRISE_MINIBOSS("ظهور ناگهانی دشمن ویژه", "یک دشمن افسانه‌ای راه را بست!", 0xFFA855F7L),
    GRAVITY_SHIFT("تغییر قوانین جاذبه", "جاذبه مرحله برای چند ثانیه سبک شد!", 0xFF22D3EEL)
}

data class ActiveDynamicEvent(
    val type: DynamicEventType,
    val telegraphRemaining: Float,
    var activeRemaining: Float,
    var triggered: Boolean = false,
    val targetX: Float = 0f
)

enum class EnemyType(
    val weakness: ElementType? = null,
    val resistance: ElementType? = null
) {
    GOOMBA,
    GREEN_KOOPA,
    RED_KOOPA,
    PARATROOPA(weakness = ElementType.WIND),
    BUZZY_BEETLE(resistance = ElementType.FIRE),
    PIRANHA_PLANT(weakness = ElementType.FIRE),
    PODOBOO(weakness = ElementType.WATER, resistance = ElementType.FIRE),
    BOMB_OMB(weakness = ElementType.WATER),
    HAMMER_BRO,
    // Tactical, Elemental & Expansion Enemies
    ARMORED_KOOPA(weakness = ElementType.EARTH),
    FAST_RUNNER(weakness = ElementType.WATER),
    POISON_SHROOM(weakness = ElementType.FIRE),
    FIRE_IMP(weakness = ElementType.WATER, resistance = ElementType.FIRE),
    ICE_GOLEM_JR(weakness = ElementType.FIRE, resistance = ElementType.WATER),
    SNIPER_SHYGUY,
    MAGE_ACOLYTE(weakness = ElementType.WIND),
    GIANT_BRUTE(weakness = ElementType.WATER),
    SHADOW_ASSASSIN(weakness = ElementType.FIRE),
    MINI_DRAGON(weakness = ElementType.WATER, resistance = ElementType.FIRE),
    COMBAT_ROBOT(weakness = ElementType.WATER),
    STONE_GOLEM(weakness = ElementType.WATER, resistance = ElementType.EARTH),
    INVISIBLE_STALKER(weakness = ElementType.WIND),
    SUMMONER(weakness = ElementType.FIRE),
    MIMIC_CLONE,
    MIMIC_CHEST(weakness = ElementType.FIRE),
    SHIELD_KNIGHT(weakness = ElementType.EARTH),
    SPIKE_TANK(weakness = ElementType.FIRE),
    MIRROR_PHANTOM(weakness = ElementType.WIND),
    AEGIS_MAGE(weakness = ElementType.WIND),
    CORE_SENTINEL(weakness = ElementType.WATER),
    CHEEP_CHEEP(weakness = ElementType.FIRE),
    BLOOPER(weakness = ElementType.WIND),
    // Biome-Exclusive Tactical Enemies
    TOXIC_CHOMPER(weakness = ElementType.FIRE, resistance = ElementType.WATER),
    SNOWMAN_ROLLER(weakness = ElementType.FIRE, resistance = ElementType.WATER),
    VOLT_SPHERE(weakness = ElementType.EARTH),
    CANDY_BOMBER(weakness = ElementType.FIRE),
    MAGMA_SLIME(weakness = ElementType.WATER, resistance = ElementType.FIRE),
    SAND_SCORPION(weakness = ElementType.WATER),
    BONE_NECROMANCER(weakness = ElementType.FIRE),
    CRYSTAL_PRISM(weakness = ElementType.EARTH),
    // Mini-Bosses
    GOOMBA_KNIGHT,
    MEGA_BEETLE,
    SKY_CAPTAIN(weakness = ElementType.WIND),
    MAGIKOOPA,
    // Stage, World & Secret Bosses
    BOWSER(weakness = ElementType.WATER),
    MUSHROOM_BOSS(weakness = ElementType.FIRE),
    TURTLE_BOSS(weakness = ElementType.EARTH),
    FLYING_TURTLE_BOSS(weakness = ElementType.WIND),
    DRAGON_BOSS(weakness = ElementType.WATER, resistance = ElementType.FIRE),
    FOREST_GUARDIAN(weakness = ElementType.FIRE),
    ICE_MONSTER(weakness = ElementType.FIRE, resistance = ElementType.WATER),
    FIRE_GIANT(weakness = ElementType.WATER, resistance = ElementType.FIRE),
    STONE_GUARDIAN(weakness = ElementType.WATER, resistance = ElementType.EARTH),
    STORM_DRAGON(weakness = ElementType.EARTH, resistance = ElementType.WIND),
    CAVE_HYDRA(weakness = ElementType.FIRE),
    STORM_TITAN(weakness = ElementType.EARTH, resistance = ElementType.WIND),
    CYBER_OVERLORD(weakness = ElementType.WATER),
    SHADOW_KING(weakness = ElementType.FIRE),
    ANCIENT_COLOSSUS(weakness = ElementType.WATER, resistance = ElementType.EARTH),
    SECRET_OVERLORD(weakness = ElementType.WIND)
}

fun EnemyType.isMiniBoss(): Boolean = when (this) {
    EnemyType.GOOMBA_KNIGHT,
    EnemyType.MEGA_BEETLE,
    EnemyType.SKY_CAPTAIN,
    EnemyType.MAGIKOOPA -> true
    else -> false
}

fun EnemyType.isFinalBoss(): Boolean = when (this) {
    EnemyType.BOWSER,
    EnemyType.MUSHROOM_BOSS,
    EnemyType.TURTLE_BOSS,
    EnemyType.FLYING_TURTLE_BOSS,
    EnemyType.DRAGON_BOSS,
    EnemyType.FOREST_GUARDIAN,
    EnemyType.ICE_MONSTER,
    EnemyType.FIRE_GIANT,
    EnemyType.STONE_GUARDIAN,
    EnemyType.STORM_DRAGON,
    EnemyType.CAVE_HYDRA,
    EnemyType.STORM_TITAN,
    EnemyType.CYBER_OVERLORD,
    EnemyType.SHADOW_KING,
    EnemyType.ANCIENT_COLOSSUS,
    EnemyType.SECRET_OVERLORD -> true
    else -> false
}

fun EnemyType.isBoss(): Boolean = isMiniBoss() || isFinalBoss()

fun EnemyType.isAquatic(): Boolean = this == EnemyType.CHEEP_CHEEP || this == EnemyType.BLOOPER

enum class EnemyState {
    WALKING,
    SQUISHED,
    SHELL_IDLE,
    SHELL_MOVING,
    FROZEN,
    ROOTED,
    FLIPPED_DYING
}

data class EnemyEntity(
    val id: Int,
    val type: EnemyType,
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var width: Float = 14f,
    var height: Float = 16f,
    var facingRight: Boolean = false,
    var state: EnemyState = EnemyState.WALKING,
    var active: Boolean = false,
    var dead: Boolean = false,
    var stateTimer: Float = 0f,
    var animTimer: Float = 0f,
    var shellCombo: Int = 0,
    val baseY: Float = y,
    val minX: Float = 0f,
    val maxX: Float = 0f,
    var hp: Int = 5,
    var maxHp: Int = 5,
    var bulletHits: Int = 0,
    var hitFlashTimer: Float = 0f,
    var frozenTimer: Float = 0f,
    var burnTimer: Float = 0f,
    var burnTickTimer: Float = 0f,
    var poisonTimer: Float = 0f,
    var poisonTickTimer: Float = 0f,
    var rootTimer: Float = 0f,
    var armorHits: Int = 0,
    var fireTimer: Float = 2.2f,
    var jumpTimer: Float = 1.6f,
    var fuseTriggered: Boolean = false,
    var fuseTimer: Float = 1.4f,
    var bossPhaseTimer: Float = 0f,
    var bossAttackTimer: Float = 1.4f,
    var bossGrounded: Boolean = true,
    var bossCharging: Boolean = false,
    var bossHurtCooldown: Float = 0f,
    var bossRageLevel: Int = 0,
    var bossDamageTaken: Int = 0,
    var phase2Entered: Boolean = false,
    var phase3Entered: Boolean = false,
    var telegraphTimer: Float = 0f,
    var telegraphLabel: String = "",
    val bossTitle: String = "",
    var aiState: TacticalAIState = TacticalAIState.PATROL,
    var summonCooldown: Float = 4.5f,
    var cloakAlpha: Float = 1f,
    var mimicAwakened: Boolean = false,
    var spawnShieldTimer: Float = 0f
)

enum class ItemType {
    SUPER_MUSHROOM,
    ONE_UP_MUSHROOM,
    FIRE_FLOWER,
    STARMAN,
    SHIELD_ORB,
    STATIC_COIN,
    FLYING_LEAF,
    ICE_FLOWER,
    SPEED_MUSHROOM,
    ARMOR_MUSHROOM,
    EXPLOSIVE_MUSHROOM,
    ELECTRIC_FLOWER,
    POISON_FLOWER,
    WEAPON_CRATE,
    AMMO_CRATE,
    HEALTH_HEART,
    YOSHI_EGG,
    ELEMENT_ORB_FIRE,
    ELEMENT_ORB_WATER,
    ELEMENT_ORB_EARTH,
    ELEMENT_ORB_WIND,
    GIANT_MUSHROOM,
    INVISIBILITY_MUSHROOM,
    MULTI_JUMP_MUSHROOM,
    MAGNET_MUSHROOM,
    WIND_FLOWER,
    SHADOW_FLOWER,
    LIGHT_FLOWER,
    ENERGY_ELIXIR,
    REVIVAL_TOTEM,
    MYTHIC_RELIC,
    TREASURE_CHEST
}

data class ItemEntity(
    val id: Int,
    val type: ItemType,
    var x: Float,
    var y: Float,
    var vx: Float = 0f,
    var vy: Float = 0f,
    var emergeRemaining: Float = 0f,
    var collected: Boolean = false,
    var parachute: Boolean = false,
    var rarity: WeaponRarity = WeaponRarity.COMMON,
    var isSecret: Boolean = false,
    val droppedWeapon: WeaponType? = null
)

data class BouncePad(
    val x: Float,
    val y: Float,
    val width: Float = 16f,
    var compressTimer: Float = 0f
)

data class FallingPlatform(
    var x: Float,
    var y: Float,
    val width: Float = 32f,
    val height: Float = 8f,
    var triggered: Boolean = false,
    var shakeTimer: Float = 0.55f,
    var falling: Boolean = false,
    var vy: Float = 0f,
    var gone: Boolean = false
)

data class ConveyorZone(
    val x: Float,
    val y: Float,
    val width: Float,
    val speed: Float
)

data class TntCrate(
    val id: Int,
    val x: Float,
    val y: Float,
    var triggered: Boolean = false,
    var fuseTimer: Float = 0.65f,
    var exploded: Boolean = false
)

data class FireballEntity(
    val id: Int,
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var alive: Boolean = true,
    var explodingTimer: Float = 0f,
    var animTimer: Float = 0f,
    val isIceBall: Boolean = false,
    val isPoisonOrb: Boolean = false
)

enum class BulletKind {
    NORMAL,
    M4_ROUND,
    M16_ROUND,
    MP4,
    SMG_ROUND,
    RPG_ROCKET,
    CALIBER_PIERCING,
    HEAVY_PISTOL_SLUG,
    SHOTGUN_PELLET,
    MINIGUN_ROUND,
    GRENADE,
    FLAME_STREAM,
    ARROW,
    WAR_HAMMER_SHOCK,
    ELEMENT_BOLT,
    SHELL_PROJECTILE,
    PLASMA_PELLET,
    FROST_BOLT,
    TESLA_ARC,
    KATANA_SLASH,
    CLUSTER_SHELL,
    RAIL_SLUG
}

data class BulletEntity(
    val id: Int,
    var x: Float,
    var y: Float,
    val prevX: Float = x,
    val prevY: Float = y,
    var vx: Float,
    var vy: Float,
    var gravity: Float = 0f,
    var life: Float = 0.85f,
    val isFireInfused: Boolean = false,
    val weaponLevel: Int = 1,
    val damage: Int = 1,
    val kind: BulletKind = BulletKind.NORMAL,
    val element: ElementType? = null,
    var pierceRemaining: Int = 0,
    var bouncesRemaining: Int = 0,
    var isCrit: Boolean = false,
    var burnDuration: Float = 0f,
    var poisonDuration: Float = 0f,
    var freezeDuration: Float = 0f,
    val hitEnemyIds: MutableSet<Int> = mutableSetOf(),
    val customColorArgb: Long? = null,
    val customRadius: Float? = null,
    val explosiveRadius: Float = 0f,
    val chainLightning: Boolean = false,
    val hybridVisualId: String? = null
)

data class MagicProjectileEntity(
    val id: Int,
    val type: MagicType,
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var life: Float = 1.2f,
    var animTimer: Float = 0f,
    val elementOverride: ElementType? = null,
    val comboOverride: ElementComboType? = null,
    val hitEnemyIds: MutableSet<Int> = mutableSetOf()
)

data class GravityVortexEntity(
    val id: Int,
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var life: Float = 2.1f,
    val pullRadius: Float = 86f,
    val elementCombo: ElementComboType? = null
)

data class GroundHazardZone(
    val id: Int,
    val x: Float,
    val y: Float,
    val width: Float = 36f,
    val kind: HazardKind = HazardKind.FIRE_TRAIL,
    var life: Float = 3.2f
)

enum class HazardKind {
    FIRE_TRAIL,
    LAVA_POOL,
    ICE_BRIDGE,
    THORN_VINES
}

data class LaserBeamEffect(
    val x1: Float,
    val y1: Float,
    val x2: Float,
    val y2: Float,
    val colorArgb: Long = 0xFF22D3EEL,
    var life: Float = 0.14f,
    val maxLife: Float = 0.14f
)

data class LightningArcEffect(
    val points: List<Pair<Float, Float>>,
    var life: Float = 0.18f,
    val maxLife: Float = 0.18f
)

data class SwordWaveProjectile(
    val id: Int,
    var x: Float,
    var y: Float,
    var vx: Float,
    val facingRight: Boolean,
    var life: Float = 0.65f,
    val colorArgb: Long = 0xFF38BDF8L,
    val damage: Int = 3,
    val hitEnemyIds: MutableSet<Int> = mutableSetOf()
)

enum class BossProjectileKind {
    ROCK,
    SPEAR,
    DRAGON_FIRE,
    HAMMER,
    BOMB_DROP,
    DARK_ORB,
    ICE_SHARD,
    SAND_WAVE,
    LEAF_RAZOR
}

data class BossProjectileEntity(
    val id: Int,
    val kind: BossProjectileKind,
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var gravity: Float = 0f,
    var animTimer: Float = 0f,
    var damageWidth: Float = 12f,
    var damageHeight: Float = 12f
)

data class ExplosionEffect(
    val x: Float,
    val y: Float,
    val maxRadius: Float = 36f,
    var life: Float = 0.34f,
    val maxLife: Float = 0.34f,
    val colorArgb: Long = 0xFFFB923CL
)

data class SwordSlashEffect(
    var x: Float,
    var y: Float,
    val facingRight: Boolean,
    var life: Float = 0.22f,
    val maxLife: Float = 0.22f,
    val colorArgb: Long = 0xFF67E8F9L
)

data class ShellCasingParticle(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var angle: Float = 0f,
    var life: Float = 0.9f
)

data class SparkParticle(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var colorArgb: Long,
    var size: Float = 2.5f,
    var life: Float = 0.25f,
    val maxLife: Float = 0.25f
)

data class WeatherParticle(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var size: Float,
    var colorArgb: Long
)

data class DashGhost(
    val x: Float,
    val y: Float,
    val height: Float,
    val facingRight: Boolean,
    var life: Float = 0.22f
)

data class BowserFireEntity(
    val id: Int,
    var x: Float,
    var y: Float,
    val targetY: Float,
    var vx: Float = -110f,
    var animTimer: Float = 0f,
    var alive: Boolean = true
)

data class MovingPlatform(
    var x: Float,
    var y: Float,
    val width: Float,
    val height: Float = 8f,
    val startX: Float,
    val startY: Float,
    val endX: Float,
    val endY: Float,
    val speed: Float,
    var t: Float = 0f,
    var dir: Float = 1f,
    var dx: Float = 0f,
    var dy: Float = 0f
)

enum class RotatingHazardKind(
    val persianName: String,
    val primaryColorArgb: Long,
    val secondaryColorArgb: Long
) {
    FIRE_BAR("آتش چرخان", 0xFFFB923CL, 0xFFEF4444L),
    POISON_WHIP("شلاق خاردار سمی", 0xFF84CC16L, 0xFF22C55EL),
    ICE_SHARD_WHEEL("چرخ یخی تیغه‌دار", 0xFF38BDF8L, 0xFFE0F2FEL),
    ELECTRIC_ROTOR("روتور شوک الکتریکی", 0xFFFACC15L, 0xFF22D3EEL),
    SAND_WHIRLWIND("تیغ‌باد صحرایی", 0xFFF59E0BL, 0xFFFDE68AL),
    SHADOW_SCYTHE("داس چرخان سایه", 0xFFA855F7L, 0xFFF43F5EL),
    GEAR_BLADE("چرخ‌دنده تیغه‌دار", 0xFFD97706L, 0xFF94A3B8L),
    ABYSS_JELLY_RING("حلقه شقایق برقی", 0xFF2DD4BFL, 0xFF38BDF8L);

    companion object {
        fun forTheme(theme: LevelTheme): RotatingHazardKind = when (theme) {
            LevelTheme.CASTLE, LevelTheme.FIRE_LAND, LevelTheme.MAGMA_FACTORY, LevelTheme.OBSIDIAN_CITADEL -> FIRE_BAR
            LevelTheme.FOREST, LevelTheme.TOXIC_JUNGLE, LevelTheme.MUSHROOM_GALAXY, LevelTheme.CANDY_VOID -> POISON_WHIP
            LevelTheme.ICE, LevelTheme.CRYSTAL_ABYSS, LevelTheme.MIRROR_LABYRINTH -> ICE_SHARD_WHEEL
            LevelTheme.SKY_ISLANDS, LevelTheme.STORM_LAND, LevelTheme.NEON_CYBERGRID, LevelTheme.GRAVITY_RIFT -> ELECTRIC_ROTOR
            LevelTheme.DESERT, LevelTheme.ANCIENT_WORLD, LevelTheme.GOLDEN_MIRAGE -> SAND_WHIRLWIND
            LevelTheme.DARK_CAVES, LevelTheme.SHADOW_WORLD, LevelTheme.DARK_CASTLE,
            LevelTheme.BONE_GRAVEYARD, LevelTheme.HAUNTED_OCEAN, LevelTheme.OMEGA_THRONE -> SHADOW_SCYTHE
            LevelTheme.UNDERWATER -> ABYSS_JELLY_RING
            LevelTheme.OVERWORLD, LevelTheme.UNDERGROUND, LevelTheme.ATHLETIC,
            LevelTheme.ABANDONED_CITY, LevelTheme.SECRET_REALM,
            LevelTheme.CLOCKWORK_GEARS, LevelTheme.ORIGAMI_SKY, LevelTheme.CHRONO_CHAOS -> GEAR_BLADE
        }
    }
}

data class FireBar(
    val centerX: Float,
    val centerY: Float,
    val count: Int = 6,
    val angularSpeed: Float = 2.1f,
    var angle: Float = 0f,
    val kind: RotatingHazardKind = RotatingHazardKind.FIRE_BAR,
    val arms: Int = 1,
    val radiusStep: Float = 8f,
    var reverseTimer: Float = 0f,
    var dirSign: Float = 1f
)

data class BrickParticle(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var rotation: Float = 0f,
    var life: Float = 1.2f
)

data class PopCoin(
    var x: Float,
    var y: Float,
    var vy: Float = -255f,
    var life: Float = 0.55f,
    var animTimer: Float = 0f
)

data class ScorePopup(
    val text: String,
    var x: Float,
    var y: Float,
    var colorArgb: Long = 0xFFFFFFFFL,
    var life: Float = 0.85f
)

data class StageGradeStats(
    val world: Int = 1,
    val stage: Int = 1,
    val stageScore: Int = 0,
    val timeBonus: Int = 0,
    val xpEarned: Int = 0,
    val maxCombo: Int = 0,
    val enemiesDefeated: Int = 0,
    val tookDamage: Boolean = false,
    val grade: String = "A"
)

data class DialogueBanner(
    val speaker: String,
    val text: String,
    val accentArgb: Long = 0xFFFACC15L,
    var timer: Float = 3.2f
)

data class CompanionState(
    var active: Boolean = false,
    var isHumanP2: Boolean = false,
    var type: CompanionType = CompanionType.SUPPORT_BOT,
    var x: Float = 24f,
    var y: Float = 192f,
    var vx: Float = 0f,
    var vy: Float = 0f,
    var facingRight: Boolean = true,
    var fireCooldown: Float = 0.5f,
    var supportCooldown: Float = 6.0f,
    var reviveTimer: Float = 0f,
    var animTimer: Float = 0f
)

enum class SceneryType {
    CLOUD_SMALL,
    CLOUD_MED,
    CLOUD_LARGE,
    BUSH_SMALL,
    BUSH_MED,
    BUSH_LARGE,
    HILL_SMALL,
    HILL_LARGE,
    CASTLE,
    PALM_TREE,
    PYRAMID,
    PINE_TREE,
    CORAL
}

data class SceneryObject(
    val type: SceneryType,
    val tileX: Int,
    val tileY: Int
)

data class WeaponSlotState(
    val type: WeaponType,
    var magAmmo: Int,
    var reserveAmmo: Int,
    var level: Int = 1,
    var rarity: WeaponRarity = type.baseRarity,
    var reloadTimer: Float = 0f
)

data class MarioState(
    var x: Float = 40f,
    var y: Float = 192f,
    var vx: Float = 0f,
    var vy: Float = 0f,
    var hp: Int = 100,
    var maxHp: Int = 100,
    var form: MarioForm = MarioForm.SMALL,
    var facingRight: Boolean = true,
    var onGround: Boolean = false,
    var inWater: Boolean = false,
    var oxygen: Float = 100f,
    var ducking: Boolean = false,
    var skidding: Boolean = false,
    var invulnerableTimer: Float = 0f,
    var starTimer: Float = 0f,
    var growTimer: Float = 0f,
    var fireThrowTimer: Float = 0f,
    var animDistance: Float = 0f,
    var stompCombo: Int = 0,
    var coyoteTimer: Float = 0f,
    var jumpBufferTimer: Float = 0f,
    var wallSliding: Boolean = false,
    var wallSlideDir: Int = 0,
    var wallJumpLockTimer: Float = 0f,
    var groundPounding: Boolean = false,
    var doubleJumpUsed: Boolean = false,
    var dashTimer: Float = 0f,
    var dashCooldown: Float = 0f,
    var dashDir: Float = 1f,
    // Power-up forms
    var hasFlyingLeaf: Boolean = false,
    var flightEnergy: Float = 100f,
    var hasIcePower: Boolean = false,
    var hasElectricPower: Boolean = false,
    var hasPoisonPower: Boolean = false,
    var speedBoostTimer: Float = 0f,
    var armorStacks: Int = 0,
    var explosiveBoostTimer: Float = 0f,
    var emergencyReviveAvailable: Boolean = false,
    var ridingYoshi: Boolean = false,
    var yoshiTongueTimer: Float = 0f,
    var carryingShellType: EnemyType? = null,
    // 2-slot active weapon inventory + legacy synced fields
    var slot1: WeaponSlotState? = null,
    var slot2: WeaponSlotState? = null,
    var activeSlotIndex: Int = 0,
    var hasAk47: Boolean = false,
    var weaponType: WeaponType = WeaponType.AK47,
    val unlockedWeapons: MutableSet<WeaponType> = mutableSetOf(),
    var akLevel: Int = 0,
    var akAmmo: Int = AK47_MAG_SIZE,
    var reserveAmmo: Int = 90,
    var akReloadTimer: Float = 0f,
    var akFireCooldown: Float = 0f,
    var akRecoilTimer: Float = 0f,
    var muzzleFlashTimer: Float = 0f,
    // Meters: Overdrive/Energy, Rage, Ultimate, Combo
    var overdriveMeter: Float = 0f,
    var overdriveTimer: Float = 0f,
    var rageMeter: Float = 0f,
    var rageTimer: Float = 0f,
    var ultimateMeter: Float = 0f,
    var comboCount: Int = 0,
    var comboTimer: Float = 0f,
    var maxCombo: Int = 0,
    var hasEnergyShield: Boolean = false,
    // 8 Magic + 4 Core Elements & 6 Dual-Element Combos
    var magicType: MagicType = MagicType.NONE,
    var magicCooldown: Float = 0f,
    var primaryElement: ElementType? = null,
    var secondaryElement: ElementType? = null,
    var activeCombo: ElementComboType? = null,
    var elementCooldown: Float = 0f,
    var shadowCloneTimer: Float = 0f,
    var orbitBladesTimer: Float = 0f,
    var orbitAngle: Float = 0f,
    var mushroomStreak: Int = 0,
    var hasSword: Boolean = false,
    var swordSlashTimer: Float = 0f,
    var swordCooldown: Float = 0f,
    // Advanced expansion states & temporary power-up timers
    var giantTimer: Float = 0f,
    var invisibilityTimer: Float = 0f,
    var multiJumpTimer: Float = 0f,
    var airJumpsRemaining: Int = 0,
    var magnetTimer: Float = 0f,
    var hasWindPower: Boolean = false,
    var hasShadowPower: Boolean = false,
    var hasLightPower: Boolean = false,
    var activePrimaryPower: HeroActivePower = HeroActivePower.FIRE_BURST,
    var activeSecondaryPower: HeroActivePower = HeroActivePower.LIGHTNING_STRIKE,
    var secondaryPowerCooldown: Float = 0f
) {
    val width: Float get() = if (giantTimer > 0f) 20f else 12f
    val height: Float get() = if (giantTimer > 0f) 38f else if (form == MarioForm.SMALL || ducking) 14f else 28f
    val akMagCapacity: Int
        get() = WeaponCatalog.specFor(weaponType).magCapacityForLevel(akLevel.coerceAtLeast(1))
}

data class LevelArea(
    val widthTiles: Int,
    val heightTiles: Int = WORLD_HEIGHT_TILES,
    val theme: LevelTheme,
    val weather: WeatherType = WeatherType.CLEAR,
    val grid: Array<Array<TileCell>>,
    val enemies: MutableList<EnemyEntity>,
    val items: MutableList<ItemEntity>,
    val platforms: MutableList<MovingPlatform>,
    val fireBars: MutableList<FireBar>,
    val bouncePads: MutableList<BouncePad> = mutableListOf(),
    val fallingPlatforms: MutableList<FallingPlatform> = mutableListOf(),
    val conveyorZones: MutableList<ConveyorZone> = mutableListOf(),
    val tntCrates: MutableList<TntCrate> = mutableListOf(),
    val scenery: List<SceneryObject>,
    val spawnX: Float,
    val spawnY: Float,
    val flagpoleX: Float? = null,
    val castleDoorX: Float? = null,
    val bridgeStartTileX: Int? = null,
    val bridgeEndTileX: Int? = null,
    val bridgeTileY: Int? = null,
    val bowserId: Int? = null,
    val bossId: Int? = null,
    val bossArenaStopX: Float? = null,
    val isUnderwaterStage: Boolean = theme == LevelTheme.UNDERWATER
)

data class LevelDefinition(
    val world: Int,
    val stage: Int,
    val flatStageIndex: Int = 1,
    val name: String,
    val persianTitle: String,
    val timeLimit: Int,
    val mainArea: LevelArea,
    val subArea: LevelArea? = null,
    val stageChallengeText: String = ""
)

data class InputState(
    val left: Boolean = false,
    val right: Boolean = false,
    val down: Boolean = false,
    val analogX: Float = 0f,
    val jumpHeld: Boolean = false,
    val runFireHeld: Boolean = false,
    val dashHeld: Boolean = false,
    val magicHeld: Boolean = false,
    val swordHeld: Boolean = false,
    val ultimateHeld: Boolean = false,
    val reloadHeld: Boolean = false
)

data class SideQuestState(
    val id: String,
    val title: String,
    val progress: Int,
    val target: Int,
    val rewardXp: Int,
    val completed: Boolean = false
)

data class HudSnapshot(
    val phase: GamePhase = GamePhase.TITLE,
    val gameMode: GameMode = GameMode.STORY,
    val activeChallenge: SpecialChallenge = SpecialChallenge.NONE,
    val difficulty: DifficultyLevel = DifficultyLevel.NORMAL,
    val score: Int = 0,
    val topScore: Int = 0,
    val coins: Int = 0,
    val lives: Int = 3,
    val hp: Int = 100,
    val maxHp: Int = 100,
    val armorStacks: Int = 0,
    val emergencyReviveAvailable: Boolean = false,
    val inWater: Boolean = false,
    val oxygen: Float = 100f,
    val ridingYoshi: Boolean = false,
    val hasFlyingLeaf: Boolean = false,
    val flightEnergy: Float = 100f,
    val carryingShell: Boolean = false,
    val giantActive: Boolean = false,
    val invisibleActive: Boolean = false,
    val multiJumpActive: Boolean = false,
    val magnetActive: Boolean = false,
    val world: Int = 1,
    val stage: Int = 1,
    val selectedStartStage: Int = 1,
    val levelName: String = "",
    val character: PlayableCharacter = PlayableCharacter.MARIO,
    val customConfig: CustomCharacterConfig = CustomCharacterConfig(),
    val form: MarioForm = MarioForm.SMALL,
    val hasAk47: Boolean = false,
    val weaponType: WeaponType = WeaponType.AK47,
    val secondaryWeaponType: WeaponType? = null,
    val activeSlotIndex: Int = 0,
    val unlockedWeaponCount: Int = 0,
    val akLevel: Int = 0,
    val weaponRarity: WeaponRarity = WeaponRarity.COMMON,
    val akAmmo: Int = AK47_MAG_SIZE,
    val akMaxAmmo: Int = AK47_MAG_SIZE,
    val reserveAmmo: Int = 90,
    val infiniteAmmo: Boolean = true,
    val akReloadProgress: Float = 0f,
    val overdriveRatio: Float = 0f,
    val isOverdriveActive: Boolean = false,
    val rageRatio: Float = 0f,
    val isRageActive: Boolean = false,
    val ultimateRatio: Float = 0f,
    val comboCount: Int = 0,
    val hasEnergyShield: Boolean = false,
    val magicType: MagicType = MagicType.NONE,
    val magicReadyRatio: Float = 1f,
    val primaryElement: ElementType? = null,
    val secondaryElement: ElementType? = null,
    val activeCombo: ElementComboType? = null,
    val activePrimaryPower: HeroActivePower = HeroActivePower.FIRE_BURST,
    val activeSecondaryPower: HeroActivePower = HeroActivePower.LIGHTNING_STRIKE,
    val mushroomStreak: Int = 0,
    val hasSword: Boolean = false,
    val swordReadyRatio: Float = 1f,
    val dashReadyRatio: Float = 1f,
    val checkpointReached: Boolean = false,
    val companionActive: Boolean = false,
    val selectedCompanion: CompanionType = CompanionType.SUPPORT_BOT,
    val survivalWave: Int = 1,
    val activeBossName: String? = null,
    val activeBossHp: Int = 0,
    val activeBossMaxHp: Int = 0,
    val activeBossRage: Int = 0,
    val activeBossHint: String = "",
    val activeBossVulnerable: Boolean = true,
    val activeBossPhase2: Boolean = false,
    val activeBossPhase3: Boolean = false,
    val activeBossWeakness: ElementType? = null,
    val dialogueSpeaker: String? = null,
    val dialogueText: String? = null,
    val activeEventTitle: String? = null,
    val activeEventWarning: String? = null,
    val activeEventRemaining: Int = 0,
    val pendingTutorialItem: ItemType? = null,
    val activeQuestTitle: String? = null,
    val activeQuestProgress: String? = null,
    val stageGradeStats: StageGradeStats? = null,
    val progression: PlayerProgressionProfile = PlayerProgressionProfile(),
    val settings: GameSettings = GameSettings(),
    val timeRemaining: Int = 400,
    val isTimeUp: Boolean = false,
    val castleMessage: String = "",
    val renderTick: Long = 0L
)
