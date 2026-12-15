package com.example.game

enum class DifficultyTier(val arabicLabel: String) {
    BEGINNER("مبتدئ"),
    INTERMEDIATE("متوسط"),
    ADVANCED("متقدم"),
    EXPERT("خبير"),
    LEGENDARY("أسطوري"),
}

enum class DeskItemType(val arabicName: String) {
    PAPER_PLANE("طائرة ورقية"),
    INK_BOTTLE("محبرة مفتوحة"),
    COMIC_BOOK("مجلة مصورة مخبأة"),
    SLINGSHOT("مقلاع مطاطي"),
    CHALK_PIECE("طبشورة مكسورة"),
    WHISTLE("صافرة صغيرة"),
    SNACK_WRAPPER("غلاف حلوى"),
    BROKEN_RULER("مسطرة مكسورة"),
    NEAT_BOOK("دفتر مرتب"),
    PAINT_BRUSH("فرشاة ألوان"),
    NOTE_PASSING("ورقة مطوية"),
    HEADPHONES("سماعة مخفية"),
}

enum class StudentMood(val arabicLabel: String) {
    FOCUSED("منتبه للدرس"),
    FIDGETING("يتحرك بتوتر"),
    WHISPERING("يهمس خفية"),
    SMIRKING("يبتسم بمكر"),
    NERVOUS("يتعرق ويرتبك"),
    SLEEPY("نعسان قليلاً"),
    RAISING_HAND("يرفع يده"),
    DOODLING("يشخبط في الدفتر"),
}

enum class AccessoryType {
    NONE,
    GLASSES,
    CAP_BACKWARDS,
    HEADBAND,
    BOWTIE,
    BANDAGE,
}

data class StudentProfile(
    val id: String,
    val name: String,
    val row: Int,
    val col: Int,
    val shirtColorHex: Long,
    val hairStyle: Int,
    val accessory: AccessoryType = AccessoryType.NONE,
    val mood: StudentMood,
    val deskItem: DeskItemType,
    val deskEvidence: String,
    val alibi: String,
    val witnessHint: String? = null,
    val isCulprit: Boolean = false,
    val guiltExplanation: String = "",
)

data class ClassroomLevel(
    val levelNumber: Int,
    val title: String,
    val difficultyTier: DifficultyTier,
    val incidentDescription: String,
    val clues: List<String>,
    val rows: Int,
    val cols: Int,
    val timeLimitSeconds: Int,
    val maxMistakes: Int,
    val students: List<StudentProfile>,
)
