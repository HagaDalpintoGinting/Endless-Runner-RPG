package com.example.endlessrunnerrpg.game

import android.content.Context
import com.example.endlessrunnerrpg.entities.*
import com.example.endlessrunnerrpg.managers.*
import com.example.endlessrunnerrpg.utils.SaveManager

/**
 * GameEngine - Core game logic dan state management
 * Bertanggung jawab untuk:
 * - Game loop coordination
 * - Score tracking
 * - Boss spawning
 * - Game progression
 */
class GameEngine(
    context: Context,
    private val screenWidth: Float,
    private val screenHeight: Float
) {

    // Managers
    val saveManager = SaveManager(context)
    val upgradeManager = UpgradeManager(saveManager)
    private val groundY = screenHeight - 200f
    val spawnManager = SpawnManager(screenWidth, screenHeight, groundY)
    val collisionManager = CollisionManager()

    // State management
    val stateManager = GameStateManager()

    // Player
    val player = Player(150f, groundY - 120f)

    // Boss (nullable, spawned ketika needed)
    var currentBoss: Boss? = null

    // Game metrics
    var distance: Float = 0f
    var score: Int = 0
    var coins: Int = 0
    private var coinsThisRun: Int = 0

    // Game speed (increases over time)
    var gameSpeed: Float = 400f
    private val maxGameSpeed: Float = 800f
    private val speedIncreaseRate: Float = 10f // Per 100m

    // Boss spawning
    private val bossSpawnDistance: Float = 500f
    private var nextBossDistance: Float = bossSpawnDistance
    private var bossDefeated: Boolean = false

    // Attack cooldown
    private var attackCooldown: Float = 0f
    private val attackInterval: Float = 0.5f

    init {
        // Initialize player dengan upgrades
        player.initializeWithUpgrades(
            upgradeManager.getHealthLevel(),
            upgradeManager.getAttackLevel(),
            upgradeManager.getDefenseLevel(),
            upgradeManager.getSpeedLevel(),
            upgradeManager.getJumpLevel()
        )

        player.groundY = groundY

        // Load coins dari save
        coins = saveManager.getCoins()

        // Setup state listeners
        stateManager.addStateChangeListener { newState, oldState ->
            onStateChanged(newState, oldState)
        }
    }

    /**
     * Update game logic
     */
    fun update(deltaTime: Float) {
        when (stateManager.getCurrentState()) {
            GameState.MENU -> updateMenu(deltaTime)
            GameState.RUNNING -> updateRunning(deltaTime)
            GameState.BOSS_FIGHT -> updateBossFight(deltaTime)
            GameState.PAUSED -> updatePaused(deltaTime)
            GameState.GAME_OVER -> updateGameOver(deltaTime)
            else -> {}
        }
    }

    private fun updateMenu(deltaTime: Float) {
        // Menu logic - minimal updates
    }

    private fun updateRunning(deltaTime: Float) {
        // Update player
        player.update(deltaTime)

        // Update distance dan score
        val distanceDelta = gameSpeed * deltaTime / 100f
        distance += distanceDelta
        score = distance.toInt()

        // Increase game speed gradually
        gameSpeed = minOf(maxGameSpeed, gameSpeed + (speedIncreaseRate * deltaTime / 100f))

        // Update spawn manager
        spawnManager.update(deltaTime, gameSpeed, distance)

        // Update game objects
        updateGameObjects(deltaTime)

        // Check collisions
        checkCollisions()

        // Check boss spawn
        if (distance >= nextBossDistance) {
            spawnBoss()
        }

        // Update attack cooldown
        if (attackCooldown > 0) {
            attackCooldown -= deltaTime
        }

        // Check game over
        if (player.isDead()) {
            gameOver()
        }
    }

    private fun updateBossFight(deltaTime: Float) {
        // Update player
        player.update(deltaTime)

        // Update boss
        currentBoss?.update(deltaTime)

        // Still spawn some obstacles/powerups but slower
        if (Math.random() < 0.3) {
            spawnManager.update(deltaTime * 0.3f, gameSpeed * 0.5f, distance)
        }

        // Update existing objects
        updateGameObjects(deltaTime)

        // Check collisions
        checkCollisions()

        // Check boss collision
        if (collisionManager.checkPlayerBossCollision(player, currentBoss)) {
            if (!player.hasShield) {
                player.takeDamage(currentBoss?.damage ?: 2)
            }
        }

        // Update attack cooldown
        if (attackCooldown > 0) {
            attackCooldown -= deltaTime
        }

        // Check if boss defeated
        if (currentBoss?.isActive == false) {
            onBossDefeated()
        }

        // Check game over
        if (player.isDead()) {
            gameOver()
        }
    }

    private fun updatePaused(deltaTime: Float) {
        // Paused - no updates
    }

    private fun updateGameOver(deltaTime: Float) {
        // Game over - no gameplay updates
    }

    /**
     * Update all game objects
     */
    private fun updateGameObjects(deltaTime: Float) {
        // Update obstacles
        for (obstacle in spawnManager.obstaclePool.getActiveObjects()) {
            obstacle.update(deltaTime)
        }

        // Update enemies
        for (enemy in spawnManager.enemyPool.getActiveObjects()) {
            enemy.update(deltaTime)
        }

        // Update powerups
        for (powerUp in spawnManager.powerUpPool.getActiveObjects()) {
            // Check magnet effect
            if (player.hasMagnet && powerUp.powerUpType == PowerUp.PowerUpType.COIN) {
                if (powerUp.isInMagnetRange(player.x, player.y, 200f)) {
                    powerUp.moveTowardsPlayer(player.x, player.y, deltaTime)
                } else {
                    powerUp.velocityX = -gameSpeed
                    powerUp.update(deltaTime)
                }
            } else {
                powerUp.velocityX = -gameSpeed
                powerUp.update(deltaTime)
            }
        }

        // Recycle inactive objects
        spawnManager.recycleInactive()

        // Check fall from platform
        collisionManager.checkFallFromPlatform(
            player,
            spawnManager.obstaclePool.getActiveObjects(),
            groundY
        )
    }

    /**
     * Check all collisions
     */
    private fun checkCollisions() {
        // Check obstacle collisions
        val hitObstacle = collisionManager.checkPlayerObstacleCollision(
            player,
            spawnManager.obstaclePool.getActiveObjects()
        )

        if (hitObstacle != null && !player.hasShield) {
            player.takeDamage(hitObstacle.damage)
            hitObstacle.isActive = false
        }

        // Check enemy collisions
        val hitEnemy = collisionManager.checkPlayerEnemyCollision(
            player,
            spawnManager.enemyPool.getActiveObjects()
        )

        if (hitEnemy != null && !player.hasShield) {
            player.takeDamage(hitEnemy.damage)
            hitEnemy.isActive = false
        }

        // Check powerup collisions
        val collectedPowerUps = collisionManager.checkPlayerPowerUpCollision(
            player,
            spawnManager.powerUpPool.getActiveObjects()
        )

        for (powerUp in collectedPowerUps) {
            collectPowerUp(powerUp)
            powerUp.isActive = false
        }
    }

    /**
     * Handle powerup collection
     */
    private fun collectPowerUp(powerUp: PowerUp) {
        when (powerUp.powerUpType) {
            PowerUp.PowerUpType.COIN -> {
                coinsThisRun++
                coins++
                score += 10
            }
            PowerUp.PowerUpType.SHIELD -> {
                player.activateShield()
            }
            PowerUp.PowerUpType.SPEED_BOOST -> {
                player.activateSpeedBoost()
            }
            PowerUp.PowerUpType.MAGNET -> {
                player.activateMagnet()
            }
            PowerUp.PowerUpType.HEALTH -> {
                player.heal(1)
            }
        }
    }

    /**
     * Player jump
     */
    fun playerJump() {
        if (stateManager.isGameActive()) {
            player.jump()
        }
    }

    /**
     * Player slide
     */
    fun playerSlide() {
        if (stateManager.isGameActive()) {
            player.startSlide()
        }
    }

    /**
     * Player stop slide
     */
    fun playerStopSlide() {
        player.stopSlide()
    }

    /**
     * Player attack
     */
    fun playerAttack() {
        if (!stateManager.isGameActive()) return
        if (attackCooldown > 0) return

        attackCooldown = attackInterval

        if (stateManager.isBossFight()) {
            // Attack boss
            if (collisionManager.checkPlayerAttackBoss(player, currentBoss)) {
                val defeated = currentBoss?.takeDamage(player.attackPower) ?: false
                if (defeated) {
                    onBossDefeated()
                }
            }
        } else {
            // Attack enemies
            val hitEnemies = collisionManager.checkPlayerAttackEnemies(
                player,
                spawnManager.enemyPool.getActiveObjects()
            )

            for (enemy in hitEnemies) {
                val defeated = enemy.takeDamage(player.attackPower)
                if (defeated) {
                    score += 50
                    // Chance to drop coin
                    if (Math.random() < 0.3) {
                        val powerUp = spawnManager.powerUpPool.obtain()
                        powerUp.initialize(PowerUp.PowerUpType.COIN, gameSpeed)
                        powerUp.reset(enemy.x, enemy.y)
                    }
                }
            }
        }
    }

    /**
     * Spawn boss
     */
    private fun spawnBoss() {
        currentBoss = spawnManager.spawnBoss(gameSpeed)
        stateManager.setState(GameState.BOSS_FIGHT)
        nextBossDistance += bossSpawnDistance
    }

    /**
     * Handle boss defeat
     */
    private fun onBossDefeated() {
        saveManager.incrementBossesDefeated()

        // Reward coins
        val bossReward = 50
        coinsThisRun += bossReward
        coins += bossReward
        score += 500

        // Spawn coin trail
        currentBoss?.let {
            spawnManager.spawnCoinTrail(it.x, 10, gameSpeed)
        }

        currentBoss = null
        stateManager.setState(GameState.RUNNING)
    }

    /**
     * Start new game
     */
    fun startNewGame() {
        // Reset game state
        distance = 0f
        score = 0
        coinsThisRun = 0
        gameSpeed = 400f
        nextBossDistance = bossSpawnDistance
        attackCooldown = 0f

        // Reset player
        player.resetForNewGame()
        player.x = 150f
        player.y = groundY - player.height

        // Clear all objects
        spawnManager.reset()
        currentBoss = null

        // Start game
        stateManager.setState(GameState.RUNNING)
        saveManager.incrementGames()
    }

    /**
     * Game over
     */
    private fun gameOver() {
        stateManager.setState(GameState.GAME_OVER)

        // Save progress
        saveManager.setHighScore(score)
        saveManager.addDistance(distance)
        saveManager.setCoins(coins)
    }

    /**
     * Resume game
     */
    fun resumeGame() {
        if (stateManager.isPaused()) {
            stateManager.togglePause()
        }
    }

    /**
     * Pause game
     */
    fun pauseGame() {
        if (stateManager.isGameActive()) {
            stateManager.togglePause()
        }
    }

    /**
     * Return to menu
     */
    fun returnToMenu() {
        stateManager.resetToMenu()

        // Clear objects
        spawnManager.clearAll()
        currentBoss = null
    }

    /**
     * State change handler
     */
    private fun onStateChanged(newState: GameState, oldState: GameState?) {
        when (newState) {
            GameState.GAME_OVER -> {
                // Game over logic sudah di handle di gameOver()
            }
            GameState.BOSS_FIGHT -> {
                // Boss fight started
            }
            GameState.RUNNING -> {
                // Resumed atau started
            }
            else -> {}
        }
    }

    /**
     * Get all active obstacles
     */
    fun getActiveObstacles() = spawnManager.obstaclePool.getActiveObjects()

    /**
     * Get all active enemies
     */
    fun getActiveEnemies() = spawnManager.enemyPool.getActiveObjects()

    /**
     * Get all active powerups
     */
    fun getActivePowerUps() = spawnManager.powerUpPool.getActiveObjects()

    /**
     * Get coins earned this run
     */
    fun getCoinsThisRun() = coinsThisRun
}