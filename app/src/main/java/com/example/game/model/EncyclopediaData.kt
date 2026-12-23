package com.example.game.model

data class ItemTutorialInfo(
    val itemType: ItemType,
    val persianName: String,
    val rarity: WeaponRarity,
    val functionDesc: String,
    val durationText: String,
    val controlsText: String,
    val strengthsText: String,
    val accentArgb: Long
)

data class EnemyEncyclopediaInfo(
    val enemyType: EnemyType,
    val persianName: String,
    val category: String,
    val behaviorDesc: String,
    val weaknessText: String,
    val isBoss: Boolean = enemyType.isBoss(),
    val accentArgb: Long = 0xFFEF4444L
)

data class AchievementDef(
    val id: String,
    val title: String,
    val desc: String,
    val rewardTitle: String,
    val rewardTokens: Int
)

object EncyclopediaData {

    val allAchievements: List<AchievementDef> = listOf(
        AchievementDef("first_blood", "اولین شکار", "شکست ۲۵ دشمن در مراحل بازی", "شکارچی تازه‌کار", 25),
        AchievementDef("slayer_100", "جنگجوی قارچ‌خور", "شکست ۱۰۰ دشمن در کل بازی", "مبارز افسانه‌ای", 50),
        AchievementDef("boss_hunter", "شکارچی باس‌ها", "شکست دادن ۵ باس یا مینی‌باس", "فاتح باس‌ها", 75),
        AchievementDef("no_hit_stage", "سایه دست‌نیافتنی", "عبور از یک مرحله بدون دریافت هیچ ضربه‌ای", "استاد جاخالی", 80),
        AchievementDef("combo_master", "استاد کمبو", "رسیدن به کمبوی ۸ یا بالاتر", "توفان ضربه", 45),
        AchievementDef("element_sage", "حکیم عناصر", "فعال‌سازی یک ترکیب جادویی دوعنصری", "جادوگر عناصر", 40),
        AchievementDef("very_hard_clear", "فاتح بسیار سخت", "پایان دادن بازی در درجه بسیار سخت", "جنگجوی پولادین", 120),
        AchievementDef("nightmare_survivor", "بیدار از کابوس", "فتح درجه سختی کابوس", "اسطوره کابوس", 200),
        AchievementDef("secret_finder", "کاشف اسرار", "پیدا کردن آیتم‌های مخفی و صندوق‌های گنج", "کاشف گنج", 60),
        AchievementDef("companion_friend", "یار وفادار", "باز کردن و استفاده از همراهان ویژه", "فرمانده یاران", 40)
    )

    val itemTutorials: Map<ItemType, ItemTutorialInfo> = listOf(
        ItemTutorialInfo(
            itemType = ItemType.SUPER_MUSHROOM,
            persianName = "قارچ قدرت (سلاح)",
            rarity = WeaponRarity.COMMON,
            functionDesc = "قهرمان را بزرگ می‌کند، ۳۰ HP بازیابی می‌کند و منوی انتخاب سلاح را باز می‌کند. ۳ قارچ پیاپی بدون آسیب شمشیر ویژه را آزاد می‌کند.",
            durationText = "دائمی تا زمان دریافت ضربه",
            controlsText = "دکمه شلیک برای تیراندازی، دکمه شمشیر پس از ۳ قارچ",
            strengthsText = "افزایش قد و قدرت شکستن آجر + ارتقای سطح سلاح",
            accentArgb = 0xFFE52521L
        ),
        ItemTutorialInfo(
            itemType = ItemType.ONE_UP_MUSHROOM,
            persianName = "قارچ سبز (1UP)",
            rarity = WeaponRarity.UNCOMMON,
            functionDesc = "یک جان اضافه می‌بخشد و احیای اضطراری را برای نجات خودکار از مرگ فعال می‌کند.",
            durationText = "فوری + یک‌بار احیا در مرحله",
            controlsText = "خودکار هنگام رسیدن HP به صفر فعال می‌شود",
            strengthsText = "بیمه بقا در نبردهای سخت باس‌ها",
            accentArgb = 0xFF4ADE80L
        ),
        ItemTutorialInfo(
            itemType = ItemType.GIANT_MUSHROOM,
            persianName = "قارچ غول‌پیکر",
            rarity = WeaponRarity.EPIC,
            functionDesc = "قهرمان را عظیم‌الجثه و کوبنده می‌کند! با برخورد به دشمنان آن‌ها را له کرده و بلوک‌ها را خرد می‌کند.",
            durationText = "۱۲ ثانیه",
            controlsText = "حرکت و پرش عادی — تمام برخوردها دشمنان را نابود می‌کند",
            strengthsText = "شکستن موانع سخت، آسیب چندبرابری و ضدضربه کامل",
            accentArgb = 0xFFF97316L
        ),
        ItemTutorialInfo(
            itemType = ItemType.SPEED_MUSHROOM,
            persianName = "قارچ سرعت",
            rarity = WeaponRarity.UNCOMMON,
            functionDesc = "سرعت دویدن، چابکی و شتاب پرش قهرمان را به‌شدت افزایش می‌دهد.",
            durationText = "۱۴ ثانیه",
            controlsText = "حرکت چپ/راست و دویدن",
            strengthsText = "عالی برای مراحل زمانی و فرار از تله‌ها و تعقیب‌گر غول‌پیکر",
            accentArgb = 0xFF34D399L
        ),
        ItemTutorialInfo(
            itemType = ItemType.ARMOR_MUSHROOM,
            persianName = "قارچ زره",
            rarity = WeaponRarity.RARE,
            functionDesc = "۲ لایه زره فولادی و ۲۵ واحد HP اضافه می‌کند که هر ضربه دشمن را دفع می‌کند.",
            durationText = "تا زمان شکستن لایه‌های زره (حداکثر ۴ لایه)",
            controlsText = "دفاع خودکار در برابر برخوردها و پرتابه‌ها",
            strengthsText = "محافظت از فرم و زنجیره قارچ شما در برابر ضربه",
            accentArgb = 0xFF94A3B8L
        ),
        ItemTutorialInfo(
            itemType = ItemType.INVISIBILITY_MUSHROOM,
            persianName = "قارچ نامرئی شدن",
            rarity = WeaponRarity.EPIC,
            functionDesc = "قهرمان را شبح‌وار و نامرئی می‌کند؛ دشمنان متوجه شما نمی‌شوند و ضربات اول شما کریتیکال می‌شود!",
            durationText = "۱۰ ثانیه",
            controlsText = "عبور ایمن از میان دشمنان یا غافلگیری با شلیک و شمشیر",
            strengthsText = "حذف هدف‌گیری تک‌تیراندازها و +۳۵٪ شانس کریت",
            accentArgb = 0xFFA78BFAL
        ),
        ItemTutorialInfo(
            itemType = ItemType.MULTI_JUMP_MUSHROOM,
            persianName = "قارچ چندپرش",
            rarity = WeaponRarity.RARE,
            functionDesc = "امکان تا ۴ پرش متوالی در هوا را به قهرمان می‌دهد.",
            durationText = "۱۶ ثانیه",
            controlsText = "فشردن پیاپی دکمه پرش در میانه آسمان",
            strengthsText = "دسترسی آسان به سکوهای مرتفع و گنج‌های مخفی آسمانی",
            accentArgb = 0xFF38BDF8L
        ),
        ItemTutorialInfo(
            itemType = ItemType.MAGNET_MUSHROOM,
            persianName = "قارچ مغناطیسی",
            rarity = WeaponRarity.UNCOMMON,
            functionDesc = "سکه‌ها، بسته‌های مهمات و آیتم‌های اطراف را از فاصله دور به سمت شما می‌کشد.",
            durationText = "۱۸ ثانیه",
            controlsText = "کاملاً خودکار در محدوده وسیع",
            strengthsText = "جمع‌آوری کامل سکه‌ها و جوایز بدون ریسک سقوط",
            accentArgb = 0xFFFACC15L
        ),
        ItemTutorialInfo(
            itemType = ItemType.EXPLOSIVE_MUSHROOM,
            persianName = "قارچ انفجاری",
            rarity = WeaponRarity.RARE,
            functionDesc = "قدرت و شعاع انفجار راکت‌ها، نارنجک‌ها و حملات را افزایش می‌دهد.",
            durationText = "۱۴ ثانیه",
            controlsText = "شلیک با سلاح‌ها یا فرود کوبشی",
            strengthsText = "پاکسازی سریع گروه‌های متراکم دشمنان",
            accentArgb = 0xFFEF4444L
        ),
        ItemTutorialInfo(
            itemType = ItemType.FIRE_FLOWER,
            persianName = "گل آتشین",
            rarity = WeaponRarity.RARE,
            functionDesc = "فرم آتشین می‌دهد و منوی انتخاب جادوهای ویژه را باز می‌کند.",
            durationText = "دائمی تا دریافت ضربه",
            controlsText = "دکمه جادو برای اجرای جادوی انتخابی",
            strengthsText = "ایجاد سوختگی پیوسته روی دشمنان و آسیب بالا به دشمنان یخی و گیاهی",
            accentArgb = 0xFFFB923CL
        ),
        ItemTutorialInfo(
            itemType = ItemType.ICE_FLOWER,
            persianName = "گل یخ",
            rarity = WeaponRarity.RARE,
            functionDesc = "قدرت انجماد به گلوله‌ها و جادوها می‌بخشد و عنصر آب را تقویت می‌کند.",
            durationText = "دائمی در مرحله تا آسیب سنگین",
            controlsText = "شلیک سلاح یا دکمه جادو",
            strengthsText = "یخ زدن دشمنان سنگین و خرد کردن آن‌ها با برخورد یا شوت",
            accentArgb = 0xFF67E8F9L
        ),
        ItemTutorialInfo(
            itemType = ItemType.ELECTRIC_FLOWER,
            persianName = "گل برق",
            rarity = WeaponRarity.EPIC,
            functionDesc = "برخورد گلوله‌ها صاعقه زنجیره‌ای بین دشمنان مجاور ایجاد می‌کند.",
            durationText = "دائمی در مرحله",
            controlsText = "شلیک به یکی از دشمنان در گروه",
            strengthsText = "آسیب همزمان به چند دشمن و تخریب ربات‌های جنگی",
            accentArgb = 0xFFFACC15L
        ),
        ItemTutorialInfo(
            itemType = ItemType.WIND_FLOWER,
            persianName = "گل باد",
            rarity = WeaponRarity.RARE,
            functionDesc = "عنصر باد، فرود آرام و توانایی ایجاد گردباد دفع‌کننده تیرها را فعال می‌کند.",
            durationText = "دائمی در مرحله",
            controlsText = "نگه‌داشتن پرش در هوا + دکمه جادو",
            strengthsText = "خنثی کردن پرتابه‌های باس و افزایش ارتفاع پرش",
            accentArgb = 0xFF34D399L
        ),
        ItemTutorialInfo(
            itemType = ItemType.SHADOW_FLOWER,
            persianName = "گل سایه",
            rarity = WeaponRarity.EPIC,
            functionDesc = "همزاد سایه‌ای احضار می‌کند و حملات را به آسیب نفوذی سایه آغشته می‌سازد.",
            durationText = "۱۲ ثانیه همزاد + قدرت سایه",
            controlsText = "دکمه جادو و دش سایه‌ای",
            strengthsText = "عبور از زره دشمنان و دو برابر شدن حجم آتش",
            accentArgb = 0xFF8B5CF6L
        ),
        ItemTutorialInfo(
            itemType = ItemType.LIGHT_FLOWER,
            persianName = "گل نور",
            rarity = WeaponRarity.LEGENDARY,
            functionDesc = "موج نور مقدس شلیک می‌کند، ۳۵ HP بازیابی می‌نماید و دشمنان دنیای سایه را نابود می‌کند.",
            durationText = "۱۵ ثانیه هاله نور + بهبودی فوری",
            controlsText = "دکمه جادو یا شلیک نورانی",
            strengthsText = "ضد دشمنان نامرئی و باس‌های سایه‌ای + بازیابی انرژی",
            accentArgb = 0xFFFEF08AL
        ),
        ItemTutorialInfo(
            itemType = ItemType.POISON_FLOWER,
            persianName = "گل سم",
            rarity = WeaponRarity.RARE,
            functionDesc = "گلوله‌ها و گوی‌های سمی ایجاد می‌کند که جان دشمنان مقاوم را به‌مرور می‌کاهد.",
            durationText = "دائمی در مرحله",
            controlsText = "شلیک سلاح یا جادو",
            strengthsText = "مؤثر روی دشمنان با HP بالا و باس‌های سنگی",
            accentArgb = 0xFF22C55EL
        ),
        ItemTutorialInfo(
            itemType = ItemType.FLYING_LEAF,
            persianName = "برگ پرواز",
            rarity = WeaponRarity.RARE,
            functionDesc = "انرژی پرواز در هوا و پرش‌های هوایی اضافه با کنترل نرم را فراهم می‌کند.",
            durationText = "شارژ خودکار انرژی روی زمین",
            controlsText = "فشردن و نگه‌داشتن پرش در آسمان",
            strengthsText = "عبور ایمن از دره‌ها و جزایر آسمانی",
            accentArgb = 0xFFFB923CL
        ),
        ItemTutorialInfo(
            itemType = ItemType.STARMAN,
            persianName = "ستاره شکست‌ناپذیری",
            rarity = WeaponRarity.EPIC,
            functionDesc = "قهرمان را در برابر تمام ضربات ضدضربه کرده و با تماس، دشمنان را نابود می‌کند.",
            durationText = "۱۰ ثانیه",
            controlsText = "دویدن و هجوم مستقیم به دشمنان",
            strengthsText = "پاکسازی سریع مسیرهای شلوغ و کسب کمبوی بالا",
            accentArgb = 0xFFFDE047L
        ),
        ItemTutorialInfo(
            itemType = ItemType.HEALTH_HEART,
            persianName = "قلب بازیابی سلامتی",
            rarity = WeaponRarity.COMMON,
            functionDesc = "۴۰ واحد سلامتی (HP) قهرمان را فوراً بازیابی می‌کند.",
            durationText = "فوری (قابل ذخیره در کیف آیتم‌ها)",
            controlsText = "دریافت مستقیم یا استفاده از کیف آیتم‌ها",
            strengthsText = "حفظ بقا در مراحل طولانی و نبرد باس",
            accentArgb = 0xFFEF4444L
        ),
        ItemTutorialInfo(
            itemType = ItemType.SHIELD_ORB,
            persianName = "گوی سپر محافظ",
            rarity = WeaponRarity.UNCOMMON,
            functionDesc = "یک گنبد انرژی محافظ دور قهرمان می‌سازد که اولین ضربه را کاملاً جذب می‌کند.",
            durationText = "تا زمان اصابت ضربه",
            controlsText = "محافظت خودکار یا فعال‌سازی از کیف",
            strengthsText = "جلوگیری از شکستن فرم و حفظ کمبو",
            accentArgb = 0xFF38BDF8L
        ),
        ItemTutorialInfo(
            itemType = ItemType.ENERGY_ELIXIR,
            persianName = "معجون انرژی",
            rarity = WeaponRarity.EPIC,
            functionDesc = "نوارهای خشم، فشار اوج (Overdrive) و آلتیمیت را فوراً به ۱۰۰٪ می‌رساند و ۲۰ HP می‌دهد!",
            durationText = "فوری (قابل استفاده از کیف آیتم‌ها)",
            controlsText = "سپس دکمه آلتیمیت را برای حمله نهایی بزنید",
            strengthsText = "چرخاندن نتیجه مبارزه‌های سخت باس‌ها در چند ثانیه",
            accentArgb = 0xFF22D3EEL
        ),
        ItemTutorialInfo(
            itemType = ItemType.REVIVAL_TOTEM,
            persianName = "آیتم احیای اسطوره‌ای",
            rarity = WeaponRarity.LEGENDARY,
            functionDesc = "در صورت سقوط HP به صفر، شما را با ۷۰٪ HP، سپر انرژی و انفجار اطراف احیا می‌کند.",
            durationText = "ذخیره تا زمان نیاز بحرانی",
            controlsText = "خودکار هنگام مرگ یا قابل حمل در کیف",
            strengthsText = "نجات قطعی در حالت کابوس و افسانه‌ای",
            accentArgb = 0xFFFACC15L
        ),
        ItemTutorialInfo(
            itemType = ItemType.WEAPON_CRATE,
            persianName = "جعبه سلاح تاکتیکی",
            rarity = WeaponRarity.RARE,
            functionDesc = "منوی انتخاب سلاح را باز کرده و سلاح فعلی را ارتقا می‌دهد + ۲۰ HP.",
            durationText = "فوری",
            controlsText = "انتخاب از بین ۲۴ سلاح زرادخانه",
            strengthsText = "تغییر سریع استراتژی در نبرد",
            accentArgb = 0xFFFACC15L
        ),
        ItemTutorialInfo(
            itemType = ItemType.AMMO_CRATE,
            persianName = "بسته مهمات",
            rarity = WeaponRarity.COMMON,
            functionDesc = "خشاب و مهمات ذخیره هر دو اسلات سلاح را کاملاً پر می‌کند.",
            durationText = "فوری",
            controlsText = "پرشدن خودکار تیرها",
            strengthsText = "حیاتی در درجات سختی بسیار سخت، افسانه‌ای و کابوس",
            accentArgb = 0xFF38BDF8L
        ),
        ItemTutorialInfo(
            itemType = ItemType.YOSHI_EGG,
            persianName = "تخم یوشی",
            rarity = WeaponRarity.RARE,
            functionDesc = "یوشی سواری را احضار می‌کند! پرش دوگانه و خوردن دشمنان با زبان برای بازیابی HP.",
            durationText = "تا زمان دریافت ضربه (جایگزین آسیب می‌شود)",
            controlsText = "دکمه شمشیر برای زبان یوشی و پرش دوباره در هوا",
            strengthsText = "تحرک بالا + بازیابی مداوم جان",
            accentArgb = 0xFF4ADE80L
        ),
        ItemTutorialInfo(
            itemType = ItemType.MYTHIC_RELIC,
            persianName = "عتیقه مخفی افسانه‌ای",
            rarity = WeaponRarity.MYTHIC,
            functionDesc = "گنج بسیار نادر مراحل مخفی! +۸۰ توکن ارتقا، +۲۵۰ XP و ۱ معجون انرژی هدیه می‌دهد.",
            durationText = "جایزه دائمی پیشرفت",
            controlsText = "در مسیرهای مخفی و شکست باس‌های ویژه یافت می‌شود",
            strengthsText = "سریع‌ترین راه ارتقای سلاح‌ها به سطح اسطوره‌ای",
            accentArgb = 0xFFF43F5EL
        )
    ).associateBy { it.itemType }

    val enemyEncyclopedia: List<EnemyEncyclopediaInfo> = listOf(
        EnemyEncyclopediaInfo(EnemyType.GOOMBA, "گومبا", "کلاسیک", "نگهبان پیاده کلاسیک که با سرعت ثابت حرکت می‌کند.", "پرش روی سر یا هر سلاح", false, 0xFFC84C0CL),
        EnemyEncyclopediaInfo(EnemyType.GREEN_KOOPA, "لاکی سبز", "کلاسیک", "پس از ضربه به لاک متحرک تبدیل می‌شود.", "پرش و شوت لاک به دیگر دشمنان", false, 0xFF22C55EL),
        EnemyEncyclopediaInfo(EnemyType.ARMORED_KOOPA, "جنگجوی زره‌پوش", "تاکتیکی", "دارای زره سنگین ضدگلوله؛ با ضربه چکش، نارنجک یا عنصر خاک می‌شکند.", "عنصر خاک، چکش جنگی، RPG", false, 0xFF94A3B8L),
        EnemyEncyclopediaInfo(EnemyType.SHIELD_KNIGHT, "شوالیه سپردار", "تاکتیکی پیشرفته", "سپر فولادی جلو تمام گلوله‌های مستقیم را کمانه می‌کند؛ باید از پشت یا با انفجار، چکش و جادو شکست بخورد.", "حمله از پشت، RPG، چکش جنگی، جادو", false, 0xFF38BDF8L),
        EnemyEncyclopediaInfo(EnemyType.SPIKE_TANK, "تانک تیغه‌دار", "زرهی سنگین", "تیغه‌های سقفی مانع پرش روی سر می‌شوند و گلوله‌های سبک روی بدنه بی‌اثرند.", "خمپاره، RPG، ریل‌گان یا جادو", false, 0xFFF97316L),
        EnemyEncyclopediaInfo(EnemyType.MIRROR_PHANTOM, "شبح آینه‌ای", "ضدگلوله", "تا زمانی که هاله آینه‌ای روشن است تیرها را برمی‌گرداند؛ در پنجره باز یا با شمشیر ضربه می‌خورد.", "صبر برای خاموشی هاله آینه، شمشیر یا نور", false, 0xFFC084FCL),
        EnemyEncyclopediaInfo(EnemyType.AEGIS_MAGE, "جادوگر حفاظ‌دار", "جادویی", "با سپر جادویی در برابر گلوله‌های معمولی مقاوم است و باید با جادو یا تسلا سپرش را بشکنید.", "سیم‌پیچ تسلا، لیزر، شمشیر و جادو", false, 0xFF8B5CF6L),
        EnemyEncyclopediaInfo(EnemyType.CORE_SENTINEL, "نگهبان هسته‌دار", "ربات سنگین", "در حالت عادی ضدضربه است و فقط هنگام بازشدن هسته قرمز یا با برق و ریل‌گان آسیب می‌بیند.", "حمله هنگام بازشدن هسته، تسلا یا ریل‌گان", false, 0xFF22D3EEL),
        EnemyEncyclopediaInfo(EnemyType.SNIPER_SHYGUY, "تک‌تیرانداز سایه", "تیرانداز", "از فاصله دور نشانه گرفته و با هشدار خط قرمز شلیک می‌کند.", "داش سریع یا گل نامرئی", false, 0xFFFB7185L),
        EnemyEncyclopediaInfo(EnemyType.FAST_RUNNER, "شکارچی چابک", "تهاجمی", "به محض دیدن قهرمان با سرعت بالا هجوم می‌آورد.", "انجماد یخ یا موج باد", false, 0xFF38BDF8L),
        EnemyEncyclopediaInfo(EnemyType.SHADOW_ASSASSIN, "قاتل سایه‌ای", "تاریکی", "محو می‌شود و پشت سر قهرمان ظاهر شده و حمله غافلگیرانه می‌زند.", "گل نور و تیغه‌های نورانی", false, 0xFFA78BFAL),
        EnemyEncyclopediaInfo(EnemyType.MINI_DRAGON, "اژدهای کوچک", "عنصری", "در ارتفاع پرواز کرده و گلوله آتش به سمت زمین پرتاب می‌کند.", "عنصر آب و تیراندازی هوایی", false, 0xFFEF4444L),
        EnemyEncyclopediaInfo(EnemyType.COMBAT_ROBOT, "ربات جنگی", "مکانیکی", "با زره فلزی، شلیک لیزر و حرکت تاکتیکی روی سکوها می‌جنگد.", "گل برق و لیزر پلاسما", false, 0xFF22D3EEL),
        EnemyEncyclopediaInfo(EnemyType.STONE_GOLEM, "غول سنگی", "سنگین", "جان‌سخت با پرتاب صخره و عقب‌نشینی تاکتیکی هنگام افت HP.", "عنصر آب و بمب‌های انفجاری", false, 0xFFD97706L),
        EnemyEncyclopediaInfo(EnemyType.INVISIBLE_STALKER, "موجود نامرئی", "مخفی", "نیمه‌شفاف حرکت می‌کند و هنگام نزدیک شدن آشکار می‌شود.", "گل نور، شمشیر موجی و رعدوبرق", false, 0xFF6366F1L),
        EnemyEncyclopediaInfo(EnemyType.SUMMONER, "احضارکننده تاریکی", "جادوگر", "همراهان کوچک احضار کرده و عقب‌نشینی می‌کند تا فاصله بگیرد.", "شکار سریع با تک‌تیرانداز", false, 0xFFC084FCL),
        EnemyEncyclopediaInfo(EnemyType.MIMIC_CLONE, "شبیه‌ساز قهرمان", "کپی‌کار", "قدرت و تیرهای هم‌رنگ قهرمان را کپی و شلیک می‌کند!", "تغییر سلاح و جادوی ترکیبی", false, 0xFFF43F5EL),
        EnemyEncyclopediaInfo(EnemyType.MIMIC_CHEST, "صندوق تله (Mimic)", "فریب‌کار", "ظاهر صندوق گنج دارد اما با نزدیک شدن بیدار شده و حمله می‌کند!", "تیراندازی از فاصله امن", false, 0xFFF59E0BL),
        EnemyEncyclopediaInfo(EnemyType.MUSHROOM_BOSS, "غول قارچی", "باس مرحله ۱", "پرتاب سنگ و پرش کوبنده؛ ۳ فاز نبرد.", "پرش روی سر، اسلحه و جادو", true, 0xFFEF4444L),
        EnemyEncyclopediaInfo(EnemyType.TURTLE_BOSS, "لاک‌پشت غول‌پیکر", "باس مرحله ۲", "یورش طوفانی با لاک ضدضربه؛ پس از توقف و گیج‌شدن با اسلحه و جادو ضربه می‌خورد.", "فقط پس از پایان یورش (یا انفجار/جادو)", true, 0xFFFACC15L),
        EnemyEncyclopediaInfo(EnemyType.FLYING_TURTLE_BOSS, "لاک‌پشت پرنده", "باس مرحله ۳", "پرتاب نیزه از آسمان؛ فقط روی زمین آسیب‌پذیر است.", "صبر برای فرود و رگبار سریع", true, 0xFF38BDF8L),
        EnemyEncyclopediaInfo(EnemyType.DRAGON_BOSS, "اژدهای نفس‌آتشین", "باس قلعه ۱", "با هر ۲ ضربه خشمگین‌تر می‌شود؛ در سپر شعله فقط با آب/جادو یا توقف ضربه می‌خورد!", "عنصر آب، جابجایی مداوم و صبر برای پایان شعله", true, 0xFFDC2626L),
        EnemyEncyclopediaInfo(EnemyType.SHADOW_KING, "پادشاه سایه", "باس تاریکی", "۳ فاز: سپر سایه تا نابودی دوقلوها و طوفان گوی تاریکی.", "گل نور، شمشیر و ترکیب عناصر", true, 0xFFA855F7L),
        EnemyEncyclopediaInfo(EnemyType.ANCIENT_COLOSSUS, "غول باستانی", "باس باستان", "سپر سنگی دارد؛ فقط پس از کوبش زمین یا با چکش و لیزر می‌شکند.", "صبر برای توقف کوبش، لیزر پلاسما و ریل‌گان", true, 0xFFF59E0BL),
        EnemyEncyclopediaInfo(EnemyType.SECRET_OVERLORD, "ارباب مخفی افسانه‌ای", "باس مخفی", "قدرتمندترین باس پنهان بازی با فازهای حفاظتی عناصر.", "همکاری با همراه + تغییر عنصر و آلتیمیت", true, 0xFFF43F5EL),
        EnemyEncyclopediaInfo(EnemyType.TOXIC_CHOMPER, "گل سمی گوشتخوار", "اختصاصی جنگل سمی", "با نزدیک شدن ناگهان از زمین بیرون می‌پرد و پرش روی سرش شما را می‌خورد!", "آتش، تفنگ، شمشیر یا یخ (روی سرش نپرید!)", false, 0xFF84CC16L),
        EnemyEncyclopediaInfo(EnemyType.SNOWMAN_ROLLER, "آدم‌برفی غلتان", "اختصاصی فصل برف", "گلوله برف پرتاب می‌کند و در برابر یخ مقاوم است.", "آتش و انفجار (۲ برابر سریع‌تر آب می‌شود)", false, 0xFF7DD3FCL),
        EnemyEncyclopediaInfo(EnemyType.VOLT_SPHERE, "گوله برق", "اختصاصی رعد و سایبری", "در فاز شارژ برقی ضربه را دفع کرده و برق می‌گیرد؛ وقتی خاموش است آسیب‌پذیر می‌شود.", "صبر برای خاموشی جرقه یا عنصر خاک", false, 0xFFFACC15L),
        EnemyEncyclopediaInfo(EnemyType.CANDY_BOMBER, "بمب‌انداز آبنباتی", "اختصاصی سرزمین آبنبات", "با جهش‌های غیرمنتظره بمب شکری می‌اندازد و لایه شکری ضدضربه دارد.", "رگبار سریع، آتش یا انفجار", false, 0xFFF472B6L),
        EnemyEncyclopediaInfo(EnemyType.MAGMA_SLIME, "لجن ماگما", "اختصاصی آتش و مذاب", "در برابر آتش مصون است و پرش روی سرش می‌سوزاند!", "یخ، آب یا تیر از راه دور (روی سرش نپرید!)", false, 0xFFF97316L),
        EnemyEncyclopediaInfo(EnemyType.SAND_SCORPION, "عقرب شن‌زار", "اختصاصی صحرا", "زیر شن پنهان شده و ضدضربه می‌شود، سپس برای نیش‌زدن بیرون می‌آید.", "حمله هنگام بیرون‌آمدن با آب یا باد", false, 0xFFD97706L),
        EnemyEncyclopediaInfo(EnemyType.BONE_NECROMANCER, "اسکلت‌ساز", "اختصاصی قبرستان و سایه", "با سپر استخوانی از خود دفاع کرده و اسکلت کوچک احضار می‌کند.", "آتش، انفجار یا سلاح سنگین", false, 0xFFCBD5E1L),
        EnemyEncyclopediaInfo(EnemyType.CRYSTAL_PRISM, "منشور بلورین", "اختصاصی غار بلورین", "تا وقتی منشور بسته است گلوله‌های عادی را برمی‌گرداند.", "چکش جنگی، ریل‌گان، تسلا یا عنصر خاک", false, 0xFF22D3EEL)
    )

    fun tutorialFor(type: ItemType): ItemTutorialInfo? = itemTutorials[type]
}
