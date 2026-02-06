package com.example.endlessrunnerrpg.game

/**
 * GameState - State machine untuk game flow
 * States: MENU, RUNNING, BOSS_FIGHT, PAUSED, GAME_OVER, SHOP
 */
enum class GameState {
    MENU,        // Menu awal
    RUNNING,     // Normal endless runner
    BOSS_FIGHT,  // Fighting boss
    PAUSED,      // Game di-pause
    GAME_OVER,   // Player dead
    SHOP         // Upgrade shop (handled in separate activity)
}

/**
 * GameStateManager - Manage transitions between states
 */
class GameStateManager {

    private var currentState: GameState = GameState.MENU
    private var previousState: GameState? = null

    // State change listeners
    private val listeners = mutableListOf<(GameState, GameState?) -> Unit>()

    /**
     * Get current state
     */
    fun getCurrentState(): GameState = currentState

    /**
     * Get previous state
     */
    fun getPreviousState(): GameState? = previousState

    /**
     * Change state
     */
    fun setState(newState: GameState) {
        if (newState == currentState) return

        previousState = currentState
        currentState = newState

        // Notify listeners
        listeners.forEach { it(currentState, previousState) }
    }

    /**
     * Add state change listener
     */
    fun addStateChangeListener(listener: (GameState, GameState?) -> Unit) {
        listeners.add(listener)
    }

    /**
     * Check apakah state tertentu
     */
    fun isMenu(): Boolean = currentState == GameState.MENU
    fun isRunning(): Boolean = currentState == GameState.RUNNING
    fun isBossFight(): Boolean = currentState == GameState.BOSS_FIGHT
    fun isPaused(): Boolean = currentState == GameState.PAUSED
    fun isGameOver(): Boolean = currentState == GameState.GAME_OVER

    /**
     * Check apakah game sedang active (not paused, not menu, not game over)
     */
    fun isGameActive(): Boolean {
        return currentState == GameState.RUNNING || currentState == GameState.BOSS_FIGHT
    }

    /**
     * Toggle pause
     */
    fun togglePause() {
        when (currentState) {
            GameState.RUNNING, GameState.BOSS_FIGHT -> {
                setState(GameState.PAUSED)
            }
            GameState.PAUSED -> {
                previousState?.let { setState(it) }
            }
            else -> {
                // Cannot pause dari state lain
            }
        }
    }

    /**
     * Reset ke menu
     */
    fun resetToMenu() {
        setState(GameState.MENU)
    }
}