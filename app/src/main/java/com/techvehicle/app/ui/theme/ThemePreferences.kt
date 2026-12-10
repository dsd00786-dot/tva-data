package com.techvehicle.app.ui.theme

import android.content.Context
import androidx.compose.runtime.compositionLocalOf
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class AppThemeMode(val title: String) {
    SYSTEM("System Default"),
    LIGHT("Light Mode"),
    DARK("Dark Mode")
}

class ThemeController(
    val currentThemeMode: AppThemeMode,
    val isDynamicColor: Boolean,
    val isDarkThemeActive: Boolean,
    val onThemeModeChange: (AppThemeMode) -> Unit,
    val onDynamicColorChange: (Boolean) -> Unit,
    val onToggleTheme: () -> Unit
)

val LocalThemeController = compositionLocalOf<ThemeController> {
    ThemeController(
        currentThemeMode = AppThemeMode.DARK,
        isDynamicColor = false,
        isDarkThemeActive = true,
        onThemeModeChange = {},
        onDynamicColorChange = {},
        onToggleTheme = {}
    )
}

object ThemePreferences {
    private const val PREFS_NAME = "tva_theme_preferences"
    private const val KEY_THEME_MODE = "theme_mode"
    private const val KEY_DYNAMIC_COLOR = "dynamic_color"

    @Volatile
    private var isInitialized = false

    private val _themeMode = MutableStateFlow(AppThemeMode.SYSTEM)
    val themeMode: StateFlow<AppThemeMode> = _themeMode.asStateFlow()

    private val _dynamicColor = MutableStateFlow(false)
    val dynamicColor: StateFlow<Boolean> = _dynamicColor.asStateFlow()

    fun init(context: Context) {
        if (isInitialized) return
        synchronized(this) {
            if (isInitialized) return
            val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val modeStr = prefs.getString(KEY_THEME_MODE, AppThemeMode.SYSTEM.name) ?: AppThemeMode.SYSTEM.name
            _themeMode.value = try {
                AppThemeMode.valueOf(modeStr)
            } catch (_: Exception) {
                AppThemeMode.SYSTEM
            }
            _dynamicColor.value = prefs.getBoolean(KEY_DYNAMIC_COLOR, false)
            isInitialized = true
        }
    }

    fun setThemeMode(context: Context, mode: AppThemeMode) {
        _themeMode.value = mode
        isInitialized = true
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_THEME_MODE, mode.name).apply()
    }

    fun setDynamicColor(context: Context, enabled: Boolean) {
        _dynamicColor.value = enabled
        isInitialized = true
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putBoolean(KEY_DYNAMIC_COLOR, enabled).apply()
    }

    fun toggleTheme(context: Context, isCurrentlyDark: Boolean) {
        val newMode = if (isCurrentlyDark) AppThemeMode.LIGHT else AppThemeMode.DARK
        setThemeMode(context, newMode)
    }

    internal fun resetForTesting() {
        isInitialized = false
        _themeMode.value = AppThemeMode.SYSTEM
        _dynamicColor.value = false
    }
}
