package com.example.personaldiaryapp.utils

import android.content.Context
import android.content.SharedPreferences

class PreferencesManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    
    companion object {
        private const val PREFS_NAME = "diary_preferences"
        private const val KEY_THEME = "theme_mode"
        private const val KEY_FONT_SIZE = "font_size"
        
        const val THEME_LIGHT = "light"
        const val THEME_DARK = "dark"
        const val FONT_SIZE_SMALL = 14f
        const val FONT_SIZE_MEDIUM = 16f
        const val FONT_SIZE_LARGE = 18f
    }
    
    var themeMode: String
        get() = prefs.getString(KEY_THEME, THEME_LIGHT) ?: THEME_LIGHT
        set(value) = prefs.edit().putString(KEY_THEME, value).apply()
    
    var fontSize: Float
        get() = prefs.getFloat(KEY_FONT_SIZE, FONT_SIZE_MEDIUM)
        set(value) = prefs.edit().putFloat(KEY_FONT_SIZE, value).apply()
}