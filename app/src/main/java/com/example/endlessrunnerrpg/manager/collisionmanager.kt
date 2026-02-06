package com.example.endlessrunnerrpg.managers

import android.graphics.RectF
import com.example.endlessrunnerrpg.entities.*
import com.example.endlessrunnerrpg.utils.ObjectPool

/**
 * CollisionManager - Handle semua collision detection dalam game
 * Optimized untuk mobile performance
 */
class CollisionManager {

    /**
     * Check collision antara dua RectF
     */
    private fun checkCollision(rect1: RectF, rect2: RectF): Boolean {
        return RectF.intersects(rect1, rect2)
    }

    /**
     * Check player collision dengan obstacles
     * @return true jika collision terjadi
     */
    fun checkPlayerObstacleCollision(
        player: Player,
        obstacles: List<Obstacle>
    ): Obstacle? {
        val playerBounds = player.bounds

        for (obstacle in obstacles) {
            if (!obstacle.isActive) continue

            val obstacleBounds = obstacle.bounds

            // Special handling untuk moving platform
            if (obstacle.obstacleType == Obstacle.ObstacleType.MOVING_PLATFORM) {
                // Check jika player landing di atas platform
                if (player.velocityY > 0 && !player.isGrounded) {
                    val platformTop = obstacle.getTopY()
                    val playerBottom = player.y + player.height

                    // Check jika player mendarat di platform
                    if (playerBottom >= platformTop - 10 &&
                        playerBottom <= platformTop + 10 &&
                        player.x + player.width > obstacle.x &&
                        player.x < obstacle.x + obstacle.width
                    ) {
                        // Land on platform
                        player.y = platformTop - player.height
                        player.velocityY = 0f
                        player.isGrounded = true
                        player.groundY = platformTop
                        continue // Tidak count sebagai damage collision
                    }
                }
            }

            // Check normal collision
            if (checkCollision(playerBounds, obstacleBounds)) {
                // Ignore jika platform dan player di atas
                if (obstacle.obstacleType == Obstacle.ObstacleType.MOVING_PLATFORM &&
                    player.y + player.height <= obstacle.y + 15
                ) {
                    continue
                }

                return obstacle
            }
        }

        return null
    }

    /**
     * Check player collision dengan enemies
     */
    fun checkPlayerEnemyCollision(
        player: Player,
        enemies: List<Enemy>
    ): Enemy? {
        val playerBounds = player.bounds

        for (enemy in enemies) {
            if (!enemy.isActive) continue

            val enemyBounds = enemy.bounds

            if (checkCollision(playerBounds, enemyBounds)) {
                return enemy
            }
        }

        return null
    }

    /**
     * Check player collision dengan boss
     */
    fun checkPlayerBossCollision(player: Player, boss: Boss?): Boolean {
        if (boss == null || !boss.isActive) return false

        val playerBounds = player.bounds
        val bossBounds = boss.bounds

        // Check body collision
        if (checkCollision(playerBounds, bossBounds)) {
            return true
        }

        // Check boss attack hitbox
        val attackHitbox = boss.getAttackHitbox()
        if (attackHitbox != null && checkCollision(playerBounds, attackHitbox)) {
            return true
        }

        return false
    }

    /**
     * Check player collision dengan powerups
     * @return List of collected powerups
     */
    fun checkPlayerPowerUpCollision(
        player: Player,
        powerUps: List<PowerUp>
    ): List<PowerUp> {
        val collected = mutableListOf<PowerUp>()
        val playerBounds = player.bounds

        for (powerUp in powerUps) {
            if (!powerUp.isActive) continue

            val powerUpBounds = powerUp.bounds

            if (checkCollision(playerBounds, powerUpBounds)) {
                collected.add(powerUp)
            }
        }

        return collected
    }

    /**
     * Check attack collision - player attack terhadap enemies
     * Menggunakan attack range di depan player
     */
    fun checkPlayerAttackEnemies(
        player: Player,
        enemies: List<Enemy>,
        attackRange: Float = 100f
    ): List<Enemy> {
        val hitEnemies = mutableListOf<Enemy>()

        // Create attack hitbox di depan player
        val attackBounds = RectF(
            player.x + player.width,
            player.y,
            player.x + player.width + attackRange,
            player.y + player.height
        )

        for (enemy in enemies) {
            if (!enemy.isActive) continue

            val enemyBounds = enemy.bounds

            if (checkCollision(attackBounds, enemyBounds)) {
                hitEnemies.add(enemy)
            }
        }

        return hitEnemies
    }

    /**
     * Check attack collision - player attack terhadap boss
     */
    fun checkPlayerAttackBoss(
        player: Player,
        boss: Boss?,
        attackRange: Float = 150f
    ): Boolean {
        if (boss == null || !boss.isActive) return false

        // Create attack hitbox
        val attackBounds = RectF(
            player.x + player.width,
            player.y,
            player.x + player.width + attackRange,
            player.y + player.height
        )

        val bossBounds = boss.bounds

        return checkCollision(attackBounds, bossBounds)
    }

    /**
     * Handle magnet effect - attract nearby coins
     */
    fun attractCoinsToPlayer(
        player: Player,
        powerUps: List<PowerUp>,
        magnetRange: Float,
        deltaTime: Float
    ) {
        if (!player.hasMagnet) return

        for (powerUp in powerUps) {
            if (!powerUp.isActive) continue
            if (powerUp.powerUpType != PowerUp.PowerUpType.COIN) continue

            if (powerUp.isInMagnetRange(player.x, player.y, magnetRange)) {
                powerUp.moveTowardsPlayer(player.x, player.y, deltaTime)
            }
        }
    }

    /**
     * Get closest enemy to player (untuk AI targeting)
     */
    fun getClosestEnemy(
        player: Player,
        enemies: List<Enemy>
    ): Enemy? {
        var closest: Enemy? = null
        var minDistance = Float.MAX_VALUE

        for (enemy in enemies) {
            if (!enemy.isActive) continue

            val dx = (enemy.x + enemy.width / 2) - (player.x + player.width / 2)
            val dy = (enemy.y + enemy.height / 2) - (player.y + player.height / 2)
            val distance = Math.sqrt((dx * dx + dy * dy).toDouble()).toFloat()

            if (distance < minDistance) {
                minDistance = distance
                closest = enemy
            }
        }

        return closest
    }

    /**
     * Check jika player jatuh dari moving platform
     */
    fun checkFallFromPlatform(
        player: Player,
        obstacles: List<Obstacle>,
        defaultGroundY: Float
    ) {
        if (!player.isGrounded) return

        var onPlatform = false

        for (obstacle in obstacles) {
            if (!obstacle.isActive) continue
            if (obstacle.obstacleType != Obstacle.ObstacleType.MOVING_PLATFORM) continue

            val platformTop = obstacle.getTopY()

            // Check jika player masih di atas platform
            if (player.y + player.height >= platformTop - 5 &&
                player.y + player.height <= platformTop + 5 &&
                player.x + player.width > obstacle.x &&
                player.x < obstacle.x + obstacle.width
            ) {
                onPlatform = true
                player.groundY = platformTop
                break
            }
        }

        // Jika tidak di atas platform manapun, reset ke default ground
        if (!onPlatform && player.groundY != defaultGroundY) {
            player.groundY = defaultGroundY
            player.isGrounded = false
        }
    }
}