package com.example.endlessrunnerrpg.entities

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import com.example.endlessrunnerrpg.utils.GameObject

/**
 * Player Class - Karakter utama yang bisa di-control
 * Features: Jump, Double Jump, Slide, Stats (HP, Attack, Defense)
 */
class Player(
    x: Float,
    y: Float,
    width: Float = 80f,
    height: Float = 120f
) : GameObject(x, y, width, height) {

    // Stats (akan di-load dari upgrades)
    var maxHealth: Int = 3
    var currentHealth: Int = maxHealth
    var attackPower: Int = 10
    var defensePower: Int = 5

    // Movement properties
    private val gravity: Float = 1200f
    private val jumpStrength: Float = -600f
    var runSpeed: Float = 400f

    // State flags
    var isJumping: Boolean = false
    var isGrounded: Boolean = true
    var canDoubleJump: Boolean = false
    var hasDoubleJumped: Boolean = false
    var isSliding: Boolean = false

    // Power-up states
    var hasShield: Boolean = false
    var shieldTimeRemaining: Float = 0f

    var hasSpeedBoost: Boolean = false
    var speedBoostTimeRemaining: Float = 0f

    var hasMagnet: Boolean = false
    var magnetTimeRemaining: Float = 0f

    // Animation
    private var animationTime: Float = 0f

    // Paint objects untuk rendering
    private val bodyPaint = Paint().apply {
        color = Color.rgb(52, 152, 219) // Blue
        style = Paint.Style.FILL
        isAntiAlias = true
    }

    private val shieldPaint = Paint().apply {
        color = Color.argb(100, 255, 215, 0) // Transparent gold
        style = Paint.Style.STROKE
        strokeWidth = 8f
        isAntiAlias = true
    }

    private val healthPaint = Paint().apply {
        color = Color.RED
        style = Paint.Style.FILL
        textSize = 30f
        isAntiAlias = true
    }

    // Ground level reference
    var groundY: Float = y

    /**
     * Initialize player dengan upgrade levels
     */
    fun initializeWithUpgrades(
        healthLevel: Int,
        attackLevel: Int,
        defenseLevel: Int,
        speedLevel: Int,
        jumpLevel: Int
    ) {
        maxHealth = 3 + healthLevel
        currentHealth = maxHealth
        attackPower = 10 + (attackLevel * 5)
        defensePower = 5 + (defenseLevel * 3)
        runSpeed = 400f + (speedLevel * 50f)
        canDoubleJump = jumpLevel >= 2
    }

    /**
     * Perform jump action
     */
    fun jump() {
        if (isGrounded) {
            velocityY = jumpStrength
            isJumping = true
            isGrounded = false
            hasDoubleJumped = false
        } else if (canDoubleJump && !hasDoubleJumped) {
            velocityY = jumpStrength * 0.8f // Slightly weaker double jump
            hasDoubleJumped = true
        }
    }

    /**
     * Perform slide action
     */
    fun startSlide() {
        if (isGrounded && !isSliding) {
            isSliding = true
            height = 60f // Reduce height saat sliding
        }
    }

    fun stopSlide() {
        if (isSliding) {
            isSliding = false
            height = 120f // Restore normal height
            // Adjust y agar tidak masuk ke tanah
            if (isGrounded) {
                y = groundY - height
            }
        }
    }

    /**
     * Take damage dengan defense calculation
     */
    fun takeDamage(damage: Int) {
        if (hasShield) return // Shield blocks all damage

        val actualDamage = maxOf(1, damage - defensePower)
        currentHealth -= actualDamage

        if (currentHealth < 0) currentHealth = 0
    }

    /**
     * Heal player
     */
    fun heal(amount: Int) {
        currentHealth = minOf(maxHealth, currentHealth + amount)
    }

    /**
     * Check if player is dead
     */
    fun isDead(): Boolean = currentHealth <= 0

    /**
     * Activate shield power-up
     */
    fun activateShield(duration: Float = 5f) {
        hasShield = true
        shieldTimeRemaining = duration
    }

    /**
     * Activate speed boost
     */
    fun activateSpeedBoost(duration: Float = 3f) {
        hasSpeedBoost = true
        speedBoostTimeRemaining = duration
    }

    /**
     * Activate magnet
     */
    fun activateMagnet(duration: Float = 5f) {
        hasMagnet = true
        magnetTimeRemaining = duration
    }

    override fun update(deltaTime: Float) {
        animationTime += deltaTime

        // Update power-up timers
        if (hasShield) {
            shieldTimeRemaining -= deltaTime
            if (shieldTimeRemaining <= 0) {
                hasShield = false
                shieldTimeRemaining = 0f
            }
        }

        if (hasSpeedBoost) {
            speedBoostTimeRemaining -= deltaTime
            if (speedBoostTimeRemaining <= 0) {
                hasSpeedBoost = false
                speedBoostTimeRemaining = 0f
            }
        }

        if (hasMagnet) {
            magnetTimeRemaining -= deltaTime
            if (magnetTimeRemaining <= 0) {
                hasMagnet = false
                magnetTimeRemaining = 0f
            }
        }

        // Apply gravity
        if (!isGrounded) {
            velocityY += gravity * deltaTime
        }

        // Update position
        y += velocityY * deltaTime

        // Ground collision
        val actualGroundY = groundY - height
        if (y >= actualGroundY) {
            y = actualGroundY
            velocityY = 0f
            isGrounded = true
            isJumping = false
            hasDoubleJumped = false
        } else {
            isGrounded = false
        }
    }

    override fun draw(canvas: Canvas) {
        // Draw shield effect jika aktif
        if (hasShield) {
            val pulseSize = 10f * Math.sin(animationTime * 8.0).toFloat()
            canvas.drawCircle(
                x + width / 2,
                y + height / 2,
                width / 2 + 20f + pulseSize,
                shieldPaint
            )
        }

        // Draw player body
        if (hasSpeedBoost) {
            // Glow effect saat speed boost
            val glowPaint = Paint(bodyPaint).apply {
                color = Color.YELLOW
                alpha = 100
            }
            canvas.drawRoundRect(
                x - 5, y - 5,
                x + width + 5, y + height + 5,
                15f, 15f, glowPaint
            )
        }

        canvas.drawRoundRect(
            x, y,
            x + width, y + height,
            10f, 10f, bodyPaint
        )

        // Draw simple face
        val facePaint = Paint().apply {
            color = Color.WHITE
            style = Paint.Style.FILL
        }

        // Eyes
        canvas.drawCircle(x + width * 0.3f, y + height * 0.3f, 8f, facePaint)
        canvas.drawCircle(x + width * 0.7f, y + height * 0.3f, 8f, facePaint)

        // Pupils
        val pupilPaint = Paint().apply {
            color = Color.BLACK
            style = Paint.Style.FILL
        }
        canvas.drawCircle(x + width * 0.3f, y + height * 0.3f, 4f, pupilPaint)
        canvas.drawCircle(x + width * 0.7f, y + height * 0.3f, 4f, pupilPaint)

        // Draw health hearts di atas player
        for (i in 0 until maxHealth) {
            val heartPaint = if (i < currentHealth) {
                Paint().apply { color = Color.RED }
            } else {
                Paint().apply { color = Color.GRAY }
            }

            val heartX = x + (i * 25f)
            val heartY = y - 30f

            // Simple heart shape (just circles for simplicity)
            canvas.drawCircle(heartX + 8f, heartY, 8f, heartPaint)
            canvas.drawCircle(heartX + 16f, heartY, 8f, heartPaint)
            canvas.drawCircle(heartX + 12f, heartY + 12f, 8f, heartPaint)
        }
    }

    /**
     * Reset player untuk new game
     */
    fun resetForNewGame() {
        currentHealth = maxHealth
        velocityY = 0f
        isJumping = false
        isGrounded = true
        hasDoubleJumped = false
        isSliding = false
        hasShield = false
        hasSpeedBoost = false
        hasMagnet = false
        shieldTimeRemaining = 0f
        speedBoostTimeRemaining = 0f
        magnetTimeRemaining = 0f
    }
}