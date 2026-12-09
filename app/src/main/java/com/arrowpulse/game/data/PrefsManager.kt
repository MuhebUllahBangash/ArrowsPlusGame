package com.arrowpulse.game.data

import android.content.Context
import android.content.SharedPreferences

data class SavedLevelProgress(
    val level: Int,
    val remainingIds: Set<Int>,
    val mistakes: Int,
    val moves: Int,
    val elapsedSec: Int
)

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

    var lastBonusMilestone: Int
        get() = prefs.getInt("last_bonus_milestone", 0)
        set(value) = prefs.edit().putInt("last_bonus_milestone", value).apply()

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

    fun saveInProgressLevel(level: Int, remainingIds: List<Int>, mistakes: Int, moves: Int, elapsedSec: Int) {
        if (remainingIds.isEmpty()) {
            clearSavedLevelProgress(level)
            return
        }
        prefs.edit()
            .putString("wip_ids_lv_$level", remainingIds.joinToString(","))
            .putInt("wip_mistakes_lv_$level", mistakes)
            .putInt("wip_moves_lv_$level", moves)
            .putInt("wip_elapsed_lv_$level", elapsedSec)
            .apply()
    }

    fun getSavedLevelProgress(level: Int): SavedLevelProgress? {
        val rawIds = prefs.getString("wip_ids_lv_$level", null) ?: return null
        val ids = rawIds.split(",").mapNotNull { it.toIntOrNull() }.toSet()
        if (ids.isEmpty()) return null
        return SavedLevelProgress(
            level = level,
            remainingIds = ids,
            mistakes = prefs.getInt("wip_mistakes_lv_$level", 0).coerceIn(0, 3),
            moves = prefs.getInt("wip_moves_lv_$level", 0).coerceAtLeast(0),
            elapsedSec = prefs.getInt("wip_elapsed_lv_$level", 0).coerceAtLeast(0)
        )
    }

    fun clearSavedLevelProgress(level: Int) {
        prefs.edit()
            .remove("wip_ids_lv_$level")
            .remove("wip_mistakes_lv_$level")
            .remove("wip_moves_lv_$level")
            .remove("wip_elapsed_lv_$level")
            .apply()
    }
}