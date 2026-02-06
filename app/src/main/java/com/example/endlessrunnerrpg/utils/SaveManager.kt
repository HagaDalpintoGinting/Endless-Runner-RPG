package com.example.endlessrunnerrpg.utils

import android.content.Context
import android.content.SharedPreferences

/**
 * SaveManager - Handle semua data persistence menggunakan SharedPreferences
 * Menyimpan: coins, upgrades, high scores, unlocked characters, dll
 */
class SaveManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    companion object {
        private const val PREFS_NAME = "EndlessRunnerRPG_Save"

        // Keys untuk data
        private const val KEY_COINS = "coins"
        private const val KEY_HIGH_SCORE = "high_score"
        private const val KEY_TOTAL_DISTANCE = "total_distance"

        // Upgrade levels
        private const val KEY_HEALTH_LEVEL = "health_level"
        private const val KEY_ATTACK_LEVEL = "attack_level"
        private const val KEY_DEFENSE_LEVEL = "defense_level"
        private const val KEY_SPEED_LEVEL = "speed_level"
        private const val KEY_JUMP_LEVEL = "jump_level"

        // Characters
        private const val KEY_CURRENT_CHARACTER = "current_character"
        private const val KEY_UNLOCKED_CHARACTERS = "unlocked_characters"

        // Settings
        private const val KEY_SOUND_ENABLED = "sound_enabled"
        private const val KEY_MUSIC_ENABLED = "music_enabled"

        // Statistics
        private const val KEY_TOTAL_GAMES = "total_games"
        private const val KEY_BOSSES_DEFEATED = "bosses_defeated"
    }

    // ===== COINS =====

    fun getCoins(): Int = prefs.getInt(KEY_COINS, 0)

    fun setCoins(amount: Int) {
        prefs.edit().putInt(KEY_COINS, amount).apply()
    }

    fun addCoins(amount: Int): Int {
        val current = getCoins()
        val newAmount = current + amount
        setCoins(newAmount)
        return newAmount
    }

    fun spendCoins(amount: Int): Boolean {
        val current = getCoins()
        return if (current >= amount) {
            setCoins(current - amount)
            true
        } else {
            false
        }
    }

    // ===== SCORES & STATS =====

    fun getHighScore(): Int = prefs.getInt(KEY_HIGH_SCORE, 0)

    fun setHighScore(score: Int) {
        val current = getHighScore()
        if (score > current) {
            prefs.edit().putInt(KEY_HIGH_SCORE, score).apply()
        }
    }

    fun getTotalDistance(): Float = prefs.getFloat(KEY_TOTAL_DISTANCE, 0f)

    fun addDistance(distance: Float) {
        val current = getTotalDistance()
        prefs.edit().putFloat(KEY_TOTAL_DISTANCE, current + distance).apply()
    }

    fun getTotalGames(): Int = prefs.getInt(KEY_TOTAL_GAMES, 0)

    fun incrementGames() {
        val current = getTotalGames()
        prefs.edit().putInt(KEY_TOTAL_GAMES, current + 1).apply()
    }

    fun getBossesDefeated(): Int = prefs.getInt(KEY_BOSSES_DEFEATED, 0)

    fun incrementBossesDefeated() {
        val current = getBossesDefeated()
        prefs.edit().putInt(KEY_BOSSES_DEFEATED, current + 1).apply()
    }

    // ===== UPGRADES =====

    fun getHealthLevel(): Int = prefs.getInt(KEY_HEALTH_LEVEL, 1)
    fun getAttackLevel(): Int = prefs.getInt(KEY_ATTACK_LEVEL, 1)
    fun getDefenseLevel(): Int = prefs.getInt(KEY_DEFENSE_LEVEL, 1)
    fun getSpeedLevel(): Int = prefs.getInt(KEY_SPEED_LEVEL, 1)
    fun getJumpLevel(): Int = prefs.getInt(KEY_JUMP_LEVEL, 1)

    fun setHealthLevel(level: Int) {
        prefs.edit().putInt(KEY_HEALTH_LEVEL, level).apply()
    }

    fun setAttackLevel(level: Int) {
        prefs.edit().putInt(KEY_ATTACK_LEVEL, level).apply()
    }

    fun setDefenseLevel(level: Int) {
        prefs.edit().putInt(KEY_DEFENSE_LEVEL, level).apply()
    }

    fun setSpeedLevel(level: Int) {
        prefs.edit().putInt(KEY_SPEED_LEVEL, level).apply()
    }

    fun setJumpLevel(level: Int) {
        prefs.edit().putInt(KEY_JUMP_LEVEL, level).apply()
    }

    /**
     * Calculate upgrade cost dengan exponential scaling
     */
    fun getUpgradeCost(currentLevel: Int): Int {
        return 100 * currentLevel * currentLevel
    }

    // ===== CHARACTERS =====

    fun getCurrentCharacter(): Int = prefs.getInt(KEY_CURRENT_CHARACTER, 0)

    fun setCurrentCharacter(characterId: Int) {
        prefs.edit().putInt(KEY_CURRENT_CHARACTER, characterId).apply()
    }

    fun getUnlockedCharacters(): Set<Int> {
        val saved = prefs.getStringSet(KEY_UNLOCKED_CHARACTERS, setOf("0"))
        return saved?.map { it.toInt() }?.toSet() ?: setOf(0)
    }

    fun unlockCharacter(characterId: Int) {
        val unlocked = getUnlockedCharacters().toMutableSet()
        unlocked.add(characterId)
        val stringSet = unlocked.map { it.toString() }.toSet()
        prefs.edit().putStringSet(KEY_UNLOCKED_CHARACTERS, stringSet).apply()
    }

    fun isCharacterUnlocked(characterId: Int): Boolean {
        return getUnlockedCharacters().contains(characterId)
    }

    // ===== SETTINGS =====

    fun isSoundEnabled(): Boolean = prefs.getBoolean(KEY_SOUND_ENABLED, true)

    fun setSoundEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_SOUND_ENABLED, enabled).apply()
    }

    fun isMusicEnabled(): Boolean = prefs.getBoolean(KEY_MUSIC_ENABLED, true)

    fun setMusicEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_MUSIC_ENABLED, enabled).apply()
    }

    // ===== UTILITY =====

    /**
     * Reset semua progress (untuk testing atau reset game)
     */
    fun resetAllData() {
        prefs.edit().clear().apply()
    }

    /**
     * Export semua data untuk debugging
     */
    fun exportData(): Map<String, *> {
        return prefs.all
    }
}