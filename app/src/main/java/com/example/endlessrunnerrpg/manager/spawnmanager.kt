package com.example.endlessrunnerrpg.managers

import com.example.endlessrunnerrpg.entities.*
import com.example.endlessrunnerrpg.utils.ObjectPool
import kotlin.random.Random

/**
 * SpawnManager - Handle spawning obstacles, enemies, powerups dengan difficulty scaling
 */
class SpawnManager(
    private val screenWidth: Float,
    private val screenHeight: Float,
    private val groundY: Float
) {

    // Object pools untuk performance
    val obstaclePool = ObjectPool({ Obstacle(0f, 0f) }, 15)
    val enemyPool = ObjectPool({ Enemy(0f, 0f) }, 10)
    val powerUpPool = ObjectPool({ PowerUp(0f, 0f) }, 20)

    // Spawn timers
    private var obstacleSpawnTimer: Float = 0f
    private var enemySpawnTimer: Float = 0f
    private var powerUpSpawnTimer: Float = 0f

    // Spawn intervals (akan decrease dengan difficulty)
    private var obstacleSpawnInterval: Float = 2.5f
    private var enemySpawnInterval: Float = 4f
    private var powerUpSpawnInterval: Float = 3f

    // Difficulty tracking
    private var currentDifficulty: Float = 0f

    /**
     * Update spawn timers dan spawn objects
     */
    fun update(deltaTime: Float, gameSpeed: Float, distance: Float) {
        // Update difficulty berdasarkan distance
        currentDifficulty = distance / 100f

        // Update spawn intervals (faster spawns dengan difficulty)
        obstacleSpawnInterval = maxOf(1.2f, 2.5f - (currentDifficulty * 0.05f))
        enemySpawnInterval = maxOf(2f, 4f - (currentDifficulty * 0.04f))
        powerUpSpawnInterval = maxOf(2f, 3f - (currentDifficulty * 0.02f))

        // Update timers
        obstacleSpawnTimer += deltaTime
        enemySpawnTimer += deltaTime
        powerUpSpawnTimer += deltaTime

        // Spawn objects
        if (obstacleSpawnTimer >= obstacleSpawnInterval) {
            spawnObstacle(gameSpeed)
            obstacleSpawnTimer = 0f
        }

        if (enemySpawnTimer >= enemySpawnInterval) {
            spawnEnemy(gameSpeed)
            enemySpawnTimer = 0f
        }

        if (powerUpSpawnTimer >= powerUpSpawnInterval) {
            spawnPowerUp(gameSpeed)
            powerUpSpawnTimer = 0f
        }
    }

    /**
     * Spawn obstacle
     */
    private fun spawnObstacle(gameSpeed: Float) {
        val obstacle = obstaclePool.obtain()

        // Random obstacle type
        val types = Obstacle.ObstacleType.values()

        // Weight distribution berdasarkan difficulty
        val obstacleType = when {
            currentDifficulty < 10 -> {
                // Early game: mostly spikes
                if (Random.nextFloat() < 0.7f) Obstacle.ObstacleType.SPIKE
                else Obstacle.ObstacleType.MOVING_PLATFORM
            }
            currentDifficulty < 30 -> {
                // Mid game: introduce gaps and walls
                when (Random.nextInt(4)) {
                    0 -> Obstacle.ObstacleType.SPIKE
                    1 -> Obstacle.ObstacleType.GAP
                    2 -> Obstacle.ObstacleType.MOVING_PLATFORM
                    else -> Obstacle.ObstacleType.WALL
                }
            }
            else -> {
                // Late game: all types
                types[Random.nextInt(types.size)]
            }
        }

        val spawnX = screenWidth + 50f
        obstacle.initialize(obstacleType, groundY, gameSpeed)
        obstacle.reset(spawnX, obstacle.y)
    }

    /**
     * Spawn enemy
     */
    private fun spawnEnemy(gameSpeed: Float) {
        val enemy = enemyPool.obtain()

        // Random enemy type dengan difficulty consideration
        val enemyType = if (currentDifficulty < 15 || Random.nextFloat() < 0.6f) {
            Enemy.EnemyType.GROUND
        } else {
            Enemy.EnemyType.FLYING
        }

        val spawnX = screenWidth + 50f
        val spawnY = when (enemyType) {
            Enemy.EnemyType.GROUND -> groundY - 60f
            Enemy.EnemyType.FLYING -> groundY - Random.nextInt(150, 300).toFloat()
        }

        enemy.initialize(enemyType, currentDifficulty)
        enemy.reset(spawnX, spawnY)
    }

    /**
     * Spawn powerup
     */
    private fun spawnPowerUp(gameSpeed: Float) {
        val powerUp = powerUpPool.obtain()

        // Random powerup type dengan weighted probabilities
        val roll = Random.nextFloat()
        val powerUpType = when {
            roll < 0.50f -> PowerUp.PowerUpType.COIN           // 50%
            roll < 0.70f -> PowerUp.PowerUpType.SHIELD         // 20%
            roll < 0.85f -> PowerUp.PowerUpType.SPEED_BOOST    // 15%
            roll < 0.95f -> PowerUp.PowerUpType.MAGNET         // 10%
            else -> PowerUp.PowerUpType.HEALTH                 // 5%
        }

        val spawnX = screenWidth + 50f
        val spawnY = when (powerUpType) {
            PowerUp.PowerUpType.COIN -> {
                // Coins bisa di tanah atau melayang
                if (Random.nextBoolean()) {
                    groundY - 40f
                } else {
                    groundY - Random.nextInt(80, 200).toFloat()
                }
            }
            else -> {
                // Power-ups lain di udara
                groundY - Random.nextInt(100, 250).toFloat()
            }
        }

        powerUp.initialize(powerUpType, gameSpeed)
        powerUp.reset(spawnX, spawnY)
    }

    /**
     * Spawn boss
     */
    fun spawnBoss(gameSpeed: Float): Boss {
        val boss = Boss(
            screenWidth + 100f,
            screenHeight / 2 - 100f
        )
        boss.initialize(currentDifficulty)
        return boss
    }

    /**
     * Spawn coin trail (untuk special events atau setelah boss defeat)
     */
    fun spawnCoinTrail(startX: Float, count: Int, gameSpeed: Float) {
        for (i in 0 until count) {
            val powerUp = powerUpPool.obtain()
            powerUp.initialize(PowerUp.PowerUpType.COIN, gameSpeed)

            val spawnX = startX + (i * 50f)
            val spawnY = groundY - 100f - (Math.sin(i * 0.5) * 50).toFloat()

            powerUp.reset(spawnX, spawnY)
        }
    }

    /**
     * Clear all active objects
     */
    fun clearAll() {
        obstaclePool.clear()
        enemyPool.clear()
        powerUpPool.clear()
    }

    /**
     * Recycle inactive objects
     */
    fun recycleInactive() {
        obstaclePool.recycleInactive()
        enemyPool.recycleInactive()
        powerUpPool.recycleInactive()
    }

    /**
     * Get current difficulty
     */
    fun getDifficulty(): Float = currentDifficulty

    /**
     * Reset spawn manager
     */
    fun reset() {
        clearAll()
        currentDifficulty = 0f
        obstacleSpawnTimer = 1f // Delay awal
        enemySpawnTimer = 2f
        powerUpSpawnTimer = 1.5f
    }
}