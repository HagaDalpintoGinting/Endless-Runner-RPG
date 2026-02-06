package com.example.endlessrunnerrpg.entities

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import com.example.endlessrunnerrpg.utils.GameObject
import kotlin.math.sin

/**
 * PowerUp Class - Collectible items dengan berbagai effects
 * Types: Coin, Shield, Speed Boost, Magnet, Health
 */
class PowerUp(
    x: Float,
    y: Float,
    width: Float = 40f,
    height: Float = 40f
) : GameObject(x, y, width, height) {

    enum class PowerUpType {
        COIN,         // Currency untuk upgrade
        SHIELD,       // Invincibility
        SPEED_BOOST,  // Temporary speed increase
        MAGNET,       // Auto-collect coins
        HEALTH        // Restore HP
    }

    var powerUpType: PowerUpType = PowerUpType.COIN
    var moveSpeed: Float = -400f
    var coinValue: Int = 1

    // Animation
    private var animationTime: Float = 0f
    private var rotationAngle: Float = 0f

    // Paint objects
    private val coinPaint = Paint().apply {
        color = Color.rgb(241, 196, 15) // Gold
        style = Paint.Style.FILL
        isAntiAlias = true
    }

    private val shieldPaint = Paint().apply {
        color = Color.rgb(52, 152, 219) // Blue
        style = Paint.Style.FILL
        isAntiAlias = true
    }

    private val speedPaint = Paint().apply {
        color = Color.rgb(46, 204, 113) // Green
        style = Paint.Style.FILL
        isAntiAlias = true
    }

    private val magnetPaint = Paint().apply {
        color = Color.rgb(155, 89, 182) // Purple
        style = Paint.Style.FILL
        isAntiAlias = true
    }

    private val healthPaint = Paint().apply {
        color = Color.rgb(231, 76, 60) // Red
        style = Paint.Style.FILL
        isAntiAlias = true
    }

    /**
     * Initialize powerup dengan type
     */
    fun initialize(type: PowerUpType, gameSpeed: Float) {
        powerUpType = type
        moveSpeed = -gameSpeed

        when (type) {
            PowerUpType.COIN -> {
                width = 35f
                height = 35f
                coinValue = 1
            }

            PowerUpType.SHIELD -> {
                width = 45f
                height = 45f
            }

            PowerUpType.SPEED_BOOST -> {
                width = 45f
                height = 45f
            }

            PowerUpType.MAGNET -> {
                width = 45f
                height = 45f
            }

            PowerUpType.HEALTH -> {
                width = 40f
                height = 40f
            }
        }
    }

    /**
     * Check if player should auto-collect (untuk magnet effect)
     */
    fun isInMagnetRange(playerX: Float, playerY: Float, magnetRange: Float): Boolean {
        if (powerUpType != PowerUpType.COIN) return false

        val dx = (x + width / 2) - (playerX + 40) // 40 = half player width
        val dy = (y + height / 2) - (playerY + 60) // 60 = half player height
        val distance = Math.sqrt((dx * dx + dy * dy).toDouble()).toFloat()

        return distance < magnetRange
    }

    /**
     * Move towards player (untuk magnet effect)
     */
    fun moveTowardsPlayer(playerX: Float, playerY: Float, deltaTime: Float) {
        val targetX = playerX + 40
        val targetY = playerY + 60

        val dx = targetX - (x + width / 2)
        val dy = targetY - (y + height / 2)
        val distance = Math.sqrt((dx * dx + dy * dy).toDouble()).toFloat()

        if (distance > 0) {
            val speed = 800f
            velocityX = (dx / distance) * speed
            velocityY = (dy / distance) * speed

            x += velocityX * deltaTime
            y += velocityY * deltaTime
        }
    }

    override fun update(deltaTime: Float) {
        animationTime += deltaTime

        // Rotation animation
        rotationAngle += 180f * deltaTime
        if (rotationAngle >= 360f) rotationAngle -= 360f

        // Default movement (jika tidak di-magnet)
        x += velocityX * deltaTime

        // Floating animation
        val floatOffset = (sin(animationTime * 3.0) * 8).toFloat()
        y += floatOffset * deltaTime

        // Deactivate jika sudah keluar screen
        if (x + width < 0) {
            isActive = false
        }
    }

    override fun draw(canvas: Canvas) {
        canvas.save()

        // Glow effect
        val glowPaint = Paint().apply {
            style = Paint.Style.FILL
            isAntiAlias = true
        }

        when (powerUpType) {
            PowerUpType.COIN -> {
                drawCoin(canvas)
            }

            PowerUpType.SHIELD -> {
                drawShield(canvas)
            }

            PowerUpType.SPEED_BOOST -> {
                drawSpeedBoost(canvas)
            }

            PowerUpType.MAGNET -> {
                drawMagnet(canvas)
            }

            PowerUpType.HEALTH -> {
                drawHealth(canvas)
            }
        }

        canvas.restore()
    }

    private fun drawCoin(canvas: Canvas) {
        val centerX = x + width / 2
        val centerY = y + height / 2

        // Glow
        val glowPaint = Paint().apply {
            color = Color.YELLOW
            alpha = 50
            style = Paint.Style.FILL
        }
        canvas.drawCircle(centerX, centerY, width / 2 + 8, glowPaint)

        // Main coin
        canvas.drawCircle(centerX, centerY, width / 2, coinPaint)

        // Inner circle
        val innerPaint = Paint().apply {
            color = Color.rgb(255, 215, 0)
            style = Paint.Style.FILL
        }
        canvas.drawCircle(centerX, centerY, width / 3, innerPaint)

        // Dollar sign
        val symbolPaint = Paint().apply {
            color = Color.rgb(241, 196, 15)
            textSize = width / 2
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
            isFakeBoldText = true
        }
        canvas.drawText("$", centerX, centerY + width / 6, symbolPaint)
    }

    private fun drawShield(canvas: Canvas) {
        val centerX = x + width / 2
        val centerY = y + height / 2

        // Glow
        val glowPaint = Paint().apply {
            color = Color.CYAN
            alpha = 50
            style = Paint.Style.FILL
        }
        canvas.drawCircle(centerX, centerY, width / 2 + 8, glowPaint)

        // Shield shape
        val path = android.graphics.Path().apply {
            moveTo(centerX, centerY - height / 2)
            lineTo(centerX + width / 3, centerY - height / 4)
            lineTo(centerX + width / 3, centerY + height / 4)
            lineTo(centerX, centerY + height / 2)
            lineTo(centerX - width / 3, centerY + height / 4)
            lineTo(centerX - width / 3, centerY - height / 4)
            close()
        }
        canvas.drawPath(path, shieldPaint)

        // Inner shine
        val shinePaint = Paint().apply {
            color = Color.WHITE
            alpha = 150
            style = Paint.Style.FILL
        }
        canvas.drawCircle(
            centerX - width / 6, centerY - height / 6,
            width / 6, shinePaint
        )
    }

    private fun drawSpeedBoost(canvas: Canvas) {
        val centerX = x + width / 2
        val centerY = y + height / 2

        // Glow
        val glowPaint = Paint().apply {
            color = Color.GREEN
            alpha = 50
            style = Paint.Style.FILL
        }
        canvas.drawCircle(centerX, centerY, width / 2 + 8, glowPaint)

        // Main circle
        canvas.drawCircle(centerX, centerY, width / 2, speedPaint)

        // Lightning bolt
        val boltPaint = Paint().apply {
            color = Color.YELLOW
            style = Paint.Style.FILL
        }

        val boltPath = android.graphics.Path().apply {
            moveTo(centerX + 5, centerY - height / 3)
            lineTo(centerX - 8, centerY)
            lineTo(centerX, centerY + 2)
            lineTo(centerX - 5, centerY + height / 3)
            lineTo(centerX + 8, centerY)
            lineTo(centerX, centerY - 2)
            close()
        }
        canvas.drawPath(boltPath, boltPaint)
    }

    private fun drawMagnet(canvas: Canvas) {
        val centerX = x + width / 2
        val centerY = y + height / 2

        // Glow
        val glowPaint = Paint().apply {
            color = Color.MAGENTA
            alpha = 50
            style = Paint.Style.FILL
        }
        canvas.drawCircle(centerX, centerY, width / 2 + 8, glowPaint)

        // Main circle
        canvas.drawCircle(centerX, centerY, width / 2, magnetPaint)

        // Magnet shape (U shape)
        val magnetShapePaint = Paint().apply {
            color = Color.RED
            style = Paint.Style.STROKE
            strokeWidth = 6f
        }

        val magnetPath = android.graphics.Path().apply {
            moveTo(centerX - width / 4, centerY - height / 5)
            lineTo(centerX - width / 4, centerY + height / 5)
            moveTo(centerX + width / 4, centerY - height / 5)
            lineTo(centerX + width / 4, centerY + height / 5)
            moveTo(centerX - width / 4, centerY + height / 5)
            lineTo(centerX + width / 4, centerY + height / 5)
        }
        canvas.drawPath(magnetPath, magnetShapePaint)
    }

    private fun drawHealth(canvas: Canvas) {
        val centerX = x + width / 2
        val centerY = y + height / 2

        // Glow
        val glowPaint = Paint().apply {
            color = Color.RED
            alpha = 50
            style = Paint.Style.FILL
        }
        canvas.drawCircle(centerX, centerY, width / 2 + 8, glowPaint)

        // Main circle
        val bgPaint = Paint().apply {
            color = Color.WHITE
            style = Paint.Style.FILL
        }
        canvas.drawCircle(centerX, centerY, width / 2, bgPaint)

        // Red cross
        val crossPaint = Paint().apply {
            color = Color.RED
            style = Paint.Style.FILL
        }

        // Vertical bar
        canvas.drawRect(
            centerX - width / 8, centerY - height / 3,
            centerX + width / 8, centerY + height / 3,
            crossPaint
        )

        // Horizontal bar
        canvas.drawRect(
            centerX - width / 3, centerY - height / 8,
            centerX + width / 3, centerY + height / 8,
            crossPaint
        )
    }

    override fun reset(newX: Float, newY: Float) {
        super.reset(newX, newY)
        animationTime = 0f
        rotationAngle = 0f
        velocityX = moveSpeed
        velocityY = 0f
    }
}