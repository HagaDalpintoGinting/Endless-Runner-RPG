package com.example.endlessrunnerrpg.managers

import com.example.endlessrunnerrpg.utils.SaveManager

/**
 * UpgradeManager - Handle semua upgrade system dan calculations
 */
class UpgradeManager(private val saveManager: SaveManager) {

    // Max upgrade levels
    companion object {
        const val MAX_LEVEL = 10
    }

    /**
     * Get current upgrade levels
     */
    fun getHealthLevel(): Int = saveManager.getHealthLevel()
    fun getAttackLevel(): Int = saveManager.getAttackLevel()
    fun getDefenseLevel(): Int = saveManager.getDefenseLevel()
    fun getSpeedLevel(): Int = saveManager.getSpeedLevel()
    fun getJumpLevel(): Int = saveManager.getJumpLevel()

    /**
     * Calculate upgrade cost
     */
    fun getUpgradeCost(currentLevel: Int): Int {
        if (currentLevel >= MAX_LEVEL) return -1
        return saveManager.getUpgradeCost(currentLevel + 1)
    }

    /**
     * Check apakah bisa upgrade
     */
    fun canUpgrade(currentLevel: Int): Boolean {
        if (currentLevel >= MAX_LEVEL) return false
        val cost = getUpgradeCost(currentLevel)
        return saveManager.getCoins() >= cost
    }

    /**
     * Upgrade health
     */
    fun upgradeHealth(): Boolean {
        val currentLevel = getHealthLevel()
        if (!canUpgrade(currentLevel)) return false

        val cost = getUpgradeCost(currentLevel)
        if (saveManager.spendCoins(cost)) {
            saveManager.setHealthLevel(currentLevel + 1)
            return true
        }
        return false
    }

    /**
     * Upgrade attack
     */
    fun upgradeAttack(): Boolean {
        val currentLevel = getAttackLevel()
        if (!canUpgrade(currentLevel)) return false

        val cost = getUpgradeCost(currentLevel)
        if (saveManager.spendCoins(cost)) {
            saveManager.setAttackLevel(currentLevel + 1)
            return true
        }
        return false
    }

    /**
     * Upgrade defense
     */
    fun upgradeDefense(): Boolean {
        val currentLevel = getDefenseLevel()
        if (!canUpgrade(currentLevel)) return false

        val cost = getUpgradeCost(currentLevel)
        if (saveManager.spendCoins(cost)) {
            saveManager.setDefenseLevel(currentLevel + 1)
            return true
        }
        return false
    }

    /**
     * Upgrade speed
     */
    fun upgradeSpeed(): Boolean {
        val currentLevel = getSpeedLevel()
        if (!canUpgrade(currentLevel)) return false

        val cost = getUpgradeCost(currentLevel)
        if (saveManager.spendCoins(cost)) {
            saveManager.setSpeedLevel(currentLevel + 1)
            return true
        }
        return false
    }

    /**
     * Upgrade jump (unlock double jump at level 2)
     */
    fun upgradeJump(): Boolean {
        val currentLevel = getJumpLevel()
        if (!canUpgrade(currentLevel)) return false

        val cost = getUpgradeCost(currentLevel)
        if (saveManager.spendCoins(cost)) {
            saveManager.setJumpLevel(currentLevel + 1)
            return true
        }
        return false
    }

    /**
     * Get stat description
     */
    fun getStatDescription(statName: String, level: Int): String {
        return when (statName) {
            "Health" -> "Max HP: ${3 + level}"
            "Attack" -> "Attack Power: ${10 + (level * 5)}"
            "Defense" -> "Defense: ${5 + (level * 3)}"
            "Speed" -> "Run Speed: +${level * 50}"
            "Jump" -> if (level >= 2) "Double Jump Unlocked" else "Single Jump"
            else -> ""
        }
    }

    /**
     * Get total coins spent on upgrades
     */
    fun getTotalCoinsSpent(): Int {
        var total = 0

        for (i in 1 until getHealthLevel()) {
            total += saveManager.getUpgradeCost(i)
        }
        for (i in 1 until getAttackLevel()) {
            total += saveManager.getUpgradeCost(i)
        }
        for (i in 1 until getDefenseLevel()) {
            total += saveManager.getUpgradeCost(i)
        }
        for (i in 1 until getSpeedLevel()) {
            total += saveManager.getUpgradeCost(i)
        }
        for (i in 1 until getJumpLevel()) {
            total += saveManager.getUpgradeCost(i)
        }

        return total
    }
}