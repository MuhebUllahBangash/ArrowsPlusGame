package com.arrowpulse.game.model

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.arrowpulse.game.R

const val TOTAL_GAME_LEVELS = 400
const val MAX_MISTAKES = 4
const val HINT_COIN_COST = 40
const val RESET_COIN_COST = 30
const val SUPPORT_EMAIL = "muheb.playstore@gmail.com"
const val PRIVACY_POLICY_URL = "https://docs.google.com/document/d/1yF2h4lNr5znDtUlAaQM7aor3BIYsKQ_rtrZVbSsVQ8U/edit?tab=t.0#heading=h.5vprx913f6ht"
const val TERMS_CONDITIONS_URL = "https://docs.google.com/document/d/1dkqXdQl4oxKv2j-rJrzKab8Dxkp_Cu8j0e6jkVNEPqg/edit?tab=t.0#heading=h.19w4cmj69b9d"

enum class Direction(val dx: Int, val dy: Int) {
    UP(0, -1),
    DOWN(0, 1),
    LEFT(-1, 0),
    RIGHT(1, 0);

    fun opposite(): Direction = when (this) {
        UP -> DOWN
        DOWN -> UP
        LEFT -> RIGHT
        RIGHT -> LEFT
    }
}

data class GridPoint(val x: Int, val y: Int)

data class ArrowEntity(
    val id: Int,
    val points: List<GridPoint>,
    val direction: Direction,
    val colorIndex: Int
) {
    val head: GridPoint get() = points.last()
}

data class LevelData(
    val levelNumber: Int,
    val cols: Int,
    val rows: Int,
    val shapeName: String,
    val shapeCells: Set<GridPoint>,
    val arrows: List<ArrowEntity>
)

enum class RankTier(
    val title: String,
    val shortTitle: String,
    val minLevel: Int,
    val maxLevel: Int,
    val accentColor: Color,
    @DrawableRes val badgeRes: Int,
    @DrawableRes val bgRes: Int,
    val promotionMessage: String
) {
    BRONZE("Bronze Explorer", "Bronze", 1, 25, Color(0xFFCD7F32), R.drawable.rank_bronze, R.drawable.bg_bronze, "Master the basics in the Bronze stage!"),
    SILVER("Silver Tactician", "Silver", 26, 60, Color(0xFF64748B), R.drawable.rank_silver, R.drawable.bg_silver, "Bronze cleared! Welcome to the Silver Tactician tier."),
    GOLD("Gold Strategist", "Gold", 61, 100, Color(0xFFEAB308), R.drawable.rank_gold, R.drawable.bg_gold, "Brilliant focus! Welcome to the Gold Strategist tier."),
    PLATINUM("Platinum Master", "Platinum", 101, 180, Color(0xFF06B6D4), R.drawable.rank_platinum, R.drawable.bg_platinum, "100 stages conquered! Precision gets serious now."),
    DIAMOND("Diamond Grandmaster", "Diamond", 181, 270, Color(0xFF2563EB), R.drawable.rank_diamond, R.drawable.bg_diamond, "Elite mind! Welcome to the Diamond Grandmaster tier."),
    LEGEND("Apex Legend", "Legend", 271, 400, Color(0xFF7C3AED), R.drawable.rank_legend, R.drawable.bg_legend, "Final 400-stage chapter unlocked! Conquer all levels!");

    companion object {
        fun forLevel(level: Int): RankTier =
            entries.firstOrNull { level in it.minLevel..it.maxLevel } ?: LEGEND

        fun nextTier(current: RankTier): RankTier? {
            val idx = entries.indexOf(current)
            return if (idx in 0 until entries.lastIndex) entries[idx + 1] else null
        }
    }
}

data class LevelClearSummary(
    val levelNumber: Int,
    val timeTakenSec: Int,
    val movesCount: Int,
    val mistakesCount: Int,
    val bonusCoinsEarned: Int = 0,
    val bonusHintsEarned: Int = 0,
    val bonusResetsEarned: Int = 0,
    val promotedToRank: RankTier? = null,
    val completedFinal400: Boolean = false
)

enum class AppTab {
    MAP, RANKS, SETTINGS
}

enum class AppLanguage(val code: String, val displayName: String, val tag: String) {
    EN("en", "English", "EN"),
    UR("ur", "اردو (Urdu)", "UR"),
    AR("ar", "العربية (Arabic)", "AR"),
    ES("es", "Español (Spanish)", "ES"),
    FR("fr", "Français (French)", "FR"),
    HI("hi", "हिन्दी (Hindi)", "HI"),
    TR("tr", "Türkçe (Turkish)", "TR");

    companion object {
        fun fromCode(code: String): AppLanguage =
            entries.firstOrNull { it.code == code } ?: EN
    }
}

data class UiStrings(
    val tabMap: String,
    val tabRanks: String,
    val tabSettings: String,
    val playLevel: String,
    val ranksTitle: String,
    val settingsTitle: String,
    val soundLabel: String,
    val vibrationLabel: String,
    val languageLabel: String,
    val rateUsLabel: String,
    val privacyLabel: String,
    val termsLabel: String,
    val shareLabel: String,
    val feedbackLabel: String
)

fun stringsFor(lang: AppLanguage): UiStrings = when (lang) {
    AppLanguage.EN -> UiStrings("Road Map", "Ranks", "Settings", "Play Level", "Ranks", "Settings", "Sound Effects", "Vibration Feedback", "Languages", "Rate Us", "Privacy Policy", "Terms & Conditions", "Share Our App", "Feedback")
    AppLanguage.UR -> UiStrings("روڈ میپ", "رینکس", "سیٹنگز", "لیول کھیلیں", "رینکس", "سیٹنگز", "ساؤنڈ ایفیکٹس", "وائبریشن", "زبانیں", "ہمیں ریٹ کریں", "پرائیویسی پالیسی", "شرائط و ضوابط", "ایپ شیئر کریں", "فیڈبیک")
    AppLanguage.AR -> UiStrings("خريطة", "الرتب", "الإعدادات", "العب المستوى", "الرتب", "الإعدادات", "المؤثرات الصوتية", "الاهتزاز", "اللغات", "قيّمنا", "سياسة الخصوصية", "الشروط والأحكام", "مشاركة التطبيق", "ملاحظاتك")
    AppLanguage.ES -> UiStrings("Mapa", "Rangos", "Ajustes", "Jugar Nivel", "Rangos", "Ajustes", "Efectos de Sonido", "Vibración", "Idiomas", "Califícanos", "Política de Privacidad", "Términos y Condiciones", "Compartir App", "Comentarios")
    AppLanguage.FR -> UiStrings("Carte", "Rangs", "Paramètres", "Jouer Niveau", "Rangs", "Paramètres", "Effets Sonores", "Vibration", "Langues", "Notez-nous", "Confidentialité", "Conditions", "Partager l'App", "Avis")
    AppLanguage.HI -> UiStrings("रोड मैप", "रैंक्स", "सेटिंग्स", "लेवल खेलें", "रैंक्स", "सेटिंग्स", "साउंड इफेक्ट्स", "वाइब्रेशन", "भाषाएं", "रेटिंग दें", "प्राइवेसी पॉलिसी", "नियम और शर्तें", "ऐप शेयर करें", "फीडबैक")
    AppLanguage.TR -> UiStrings("Harita", "Rütbeler", "Ayarlar", "Seviye Oyna", "Rütbeler", "Ayarlar", "Ses Efektleri", "Titreşim", "Diller", "Bizi Oyla", "Gizlilik Politikası", "Kullanım Koşulları", "Uygulamayı Paylaş", "Geri Bildirim")
}