package com.techvehicle.app.ui.theme

import android.content.Context
import androidx.compose.runtime.compositionLocalOf
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class SupportedLanguage(
    val code: String,
    val androidLocaleTag: String,
    val englishName: String,
    val nativeName: String,
    val countryBadge: String,
    val regionHint: String,
    val isRtl: Boolean = false
) {
    ENGLISH("en", "en", "English", "English", "EN", "Global • OBD-II Standard"),
    HINDI("hi", "hi", "Hindi", "हिन्दी", "HI", "भारत • देवनागरी"),
    GUJARATI("gu", "gu", "Gujarati", "ગુજરાતી", "GU", "ભારત • ગુજરાતી"),
    MARATHI("mr", "mr", "Marathi", "मराठी", "MR", "भारत • देवनागरी"),
    BENGALI("bn", "bn", "Bengali", "বাংলা", "BN", "বাংলা • বাংলা লিপি"),
    PUNJABI("pa", "pa", "Punjabi", "ਪੰਜਾਬੀ", "PA", "ਗੁਰਮੁਖੀ • ਪੰਜਾਬੀ"),
    TAMIL("ta", "ta", "Tamil", "தமிழ்", "TA", "தமிழ்நாடு • தமிழ்"),
    TELUGU("te", "te", "Telugu", "తెలుగు", "TE", "తెలుగు • ఆంధ్ర / తెలంగాణ"),
    KANNADA("kn", "kn", "Kannada", "ಕನ್ನಡ", "KN", "ಕರ್ನಾಟಕ • ಕನ್ನಡ"),
    MALAYALAM("ml", "ml", "Malayalam", "മലയാളം", "ML", "കേരളം • മലയാളം"),
    URDU("ur", "ur", "Urdu", "اردو", "UR", "RTL • نستعلیق اردو", isRtl = true),
    NEPALI("ne", "ne", "Nepali", "नेपाली", "NE", "नेपाल • देवनागरी"),
    FRENCH("fr", "fr", "French", "Français", "FR", "Europe / Global"),
    GERMAN("de", "de", "German", "Deutsch", "DE", "Europe / OEM"),
    SPANISH("es", "es", "Spanish", "Español", "ES", "Global / LATAM"),
    PORTUGUESE("pt", "pt", "Portuguese", "Português", "PT", "Brasil / Europe"),
    ARABIC("ar", "ar", "Arabic", "العربية", "AR", "RTL • العربية", isRtl = true),
    INDONESIAN("id", "id", "Indonesian", "Bahasa Indonesia", "ID", "Asia-Pacific"),
    CHINESE("zh", "zh", "Chinese", "中文", "ZH", "简体中文 • 亚太"),
    JAPANESE("ja", "ja", "Japanese", "日本語", "JA", "日本 • 日本語");

    companion object {
        val DEFAULT_LANGUAGE = HINDI

        fun fromCode(code: String?): SupportedLanguage {
            val normalized = code?.trim()?.lowercase()
            return entries.firstOrNull {
                it.code == normalized ||
                    (normalized == "in" && it == INDONESIAN)
            } ?: DEFAULT_LANGUAGE
        }
    }
}

class LanguageController(
    val currentLanguage: SupportedLanguage,
    val onLanguageChange: (SupportedLanguage) -> Unit,
    val onToggleEnglishHindi: () -> Unit
)

val LocalLanguageController = compositionLocalOf<LanguageController> {
    LanguageController(
        currentLanguage = SupportedLanguage.DEFAULT_LANGUAGE,
        onLanguageChange = {},
        onToggleEnglishHindi = {}
    )
}

object LanguagePreferences {
    private const val PREFS_NAME = "tva_language_preferences"
    private const val KEY_LANGUAGE_CODE = "selected_language_code"

    @Volatile
    private var isInitialized = false

    private val _selectedLanguage = MutableStateFlow(SupportedLanguage.DEFAULT_LANGUAGE)
    val selectedLanguage: StateFlow<SupportedLanguage> = _selectedLanguage.asStateFlow()

    fun init(context: Context) {
        if (isInitialized) return
        synchronized(this) {
            if (isInitialized) return
            val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val savedCode = prefs.getString(KEY_LANGUAGE_CODE, SupportedLanguage.DEFAULT_LANGUAGE.code)
            _selectedLanguage.value = SupportedLanguage.fromCode(savedCode)
            isInitialized = true
        }
    }

    fun setLanguage(context: Context, language: SupportedLanguage) {
        _selectedLanguage.value = language
        isInitialized = true
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_LANGUAGE_CODE, language.code).apply()
    }

    fun toggleEnglishHindi(context: Context) {
        val next = if (_selectedLanguage.value == SupportedLanguage.HINDI) {
            SupportedLanguage.ENGLISH
        } else {
            SupportedLanguage.HINDI
        }
        setLanguage(context, next)
    }

    internal fun resetForTesting() {
        isInitialized = false
        _selectedLanguage.value = SupportedLanguage.DEFAULT_LANGUAGE
    }
}
