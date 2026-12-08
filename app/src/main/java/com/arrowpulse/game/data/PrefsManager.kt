package com.arrowpulse.game.data

import android.content.Context
import android.content.SharedPreferences

class PrefsManager(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("arrowpulse_prefs", Context.MODE_PRIVATE)

    var acceptedTerms: Boolean
        get() = prefs.getBoolean("accepted_terms", false)
        set(value) = prefs.edit().putBoolean("accepted_terms", value).apply()

    var currentLevel: Int
        get() = prefs.getInt("current_level", 1).coerceIn(1, 400)
        set(value) = prefs.edit().putInt("current_level", value.coerceIn(1, 400)).apply()

    var maxUnlockedLevel: Int
        get() = prefs.getInt("max_unlocked_level", 1).coerceIn(1, 400)
        set(value) = prefs.edit().putInt("max_unlocked_level", value.coerceIn(1, 400)).apply()

    var hintsRemaining: Int
        get() = prefs.getInt("hints_remaining", 3).coerceAtLeast(0)
        set(value) = prefs.edit().putInt("hints_remaining", value.coerceAtLeast(0)).apply()

    var resetsRemaining: Int
        get() = prefs.getInt("resets_remaining", 3).coerceAtLeast(0)
        set(value) = prefs.edit().putInt("resets_remaining", value.coerceAtLeast(0)).apply()

    var coins: Int
        get() = prefs.getInt("bonus_coins", 50).coerceAtLeast(0)
        set(value) = prefs.edit().putInt("bonus_coins", value.coerceAtLeast(0)).apply()

    var lastCelebratedRankOrdinal: Int
        get() = prefs.getInt("last_rank_ordinal", 0)
        set(value) = prefs.edit().putInt("last_rank_ordinal", value).apply()

    var soundEnabled: Boolean
        get() = prefs.getBoolean("sound_enabled", true)
        set(value) = prefs.edit().putBoolean("sound_enabled", value).apply()

    var vibrationEnabled: Boolean
        get() = prefs.getBoolean("vibration_enabled", true)
        set(value) = prefs.edit().putBoolean("vibration_enabled", value).apply()

    var appLanguageCode: String
        get() = prefs.getString("app_language", "en") ?: "en"
        set(value) = prefs.edit().putString("app_language", value).apply()

    fun getBestTimeForLevel(level: Int): Int = prefs.getInt("time_lv_$level", -1)

    fun saveBestTimeForLevel(level: Int, seconds: Int) {
        val old = getBestTimeForLevel(level)
        if (old == -1 || seconds < old) {
            prefs.edit().putInt("time_lv_$level", seconds).apply()
        }
    }
}