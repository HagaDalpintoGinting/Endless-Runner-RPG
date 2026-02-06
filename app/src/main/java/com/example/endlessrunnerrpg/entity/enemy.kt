package com.example.endlessrunnerrpg.entities

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import com.example.endlessrunnerrpg.utils.GameObject
import kotlin.random.Random

/**
 * Enemy Class - Musuh yang bergerak dan bisa diserang
 * Types: Ground enemy, Flying enemy
 */
class Enemy(
    x: Float,
    y: Float,
    width: Float = 60f,
    height: Float = 60f
) : GameObject(x, y, width, height) {

    enum class EnemyType {
        GROUND,  // Berjalan di tanah
        FLYING   // Terbang di udara
    }

    var enemyType: EnemyType = EnemyType.GROUND
    var health: Int = 20
    var maxHealth: Int = 20
    var damage: Int = 1
    var moveSpeed: Float = -300f // Bergerak ke kiri

    // Animation
    private var animationTime: Float = 0f
    private var bobOffset: Float = 0f

    // Paint objects
    private val bodyPaint = Paint().apply {
        color = Color.rgb(231, 76, 60) // Red
        style = Paint.Style.FILL
        isAntiAlias = true
    }

    private val healthBarBgPaint = Paint().apply {
        color = Color.DKGRAY
        style = Paint.Style.FILL
    }

    private val healthBarPaint = Paint().apply {
        color = Color.GREEN
        style = Paint.Style.FILL
    }

    /**
     * Initialize enemy dengan type dan difficulty
     */
    fun initialize(type: EnemyType, difficulty: Float) {
        enemyType = type

        // Scale health dan damage berdasarkan difficulty
        maxHealth = (20 + (difficulty * 5)).toInt()
        health = maxHealth
        damage = 1 + (difficulty / 100).toInt()

        // Flying enemies lebih cepat
        moveSpeed = if (type == EnemyType.FLYING) {
            -400f - (difficulty * 2)
        } else {
            -300f - (difficulty * 1.5f)
        }

        // Set color based on type
        bodyPaint.color = when (type) {
            EnemyType.GROUND -> Color.rgb(231, 76, 60)  // Red
            EnemyType.FLYING -> Color.rgb(155, 89, 182) // Purple
        }
    }

    /**
     * Take damage dari player
     */
    fun takeDamage(damage: Int): Boolean {
        health -= damage
        if (health <= 0) {
            health = 0
            isActive = false
            return true // Enemy defeated
        }
        return false
    }

    override fun update(deltaTime: Float) {
        animationTime += deltaTime

        // Movement
        velocityX = moveSpeed
        x += velocityX * deltaTime

        // Animation effects
        when (enemyType) {
            EnemyType.FLYING -> {
                // Bob up and down
                bobOffset = (Math.sin(animationTime * 4.0) * 15).toFloat()
            }
            EnemyType.GROUND -> {
                // Slight bounce when moving
                bobOffset = (Math.abs(Math.sin(animationTime * 8.0)) * 3).toFloat()
            }
        }

        // Deactivate jika sudah keluar screen
        if (x + width < 0) {
            isActive = false
        }
    }

    override fun draw(canvas: Canvas) {
        val drawY = y + bobOffset

        // Draw enemy body
        when (enemyType) {
            EnemyType.GROUND -> {
                // Draw as rounded rectangle with spikes
                canvas.drawRoundRect(
                    x, drawY,
                    x + width, drawY + height,
                    8f, 8f, bodyPaint
                )

                // Draw spikes
                val spikePaint = Paint().apply {
                    color = Color.BLACK
                    style = Paint.Style.FILL
                }

                for (i in 0..2) {
                    val spikeX = x + (i * width / 3) + (width / 6)
                    canvas.drawCircle(spikeX, drawY, 6f, spikePaint)
                }
            }

            EnemyType.FLYING -> {
                // Draw as circle with wings
                canvas.drawCircle(
                    x + width / 2, drawY + height / 2,
                    width / 2, bodyPaint
                )

                // Draw wings
                val wingPaint = Paint().apply {
                    color = Color.argb(150, 155, 89, 182)
                    style = Paint.Style.FILL
                }

                val wingFlap = (Math.sin(animationTime * 12.0) * 10).toFloat()

                // Left wing
                canvas.drawOval(
                    x - 15, drawY + height / 2 - 15 + wingFlap,
                    x + 15, drawY + height / 2 + 15 + wingFlap,
                    wingPaint
                )

                // Right wing
                canvas.drawOval(
                    x + width - 15, drawY + height / 2 - 15 - wingFlap,
                    x + width + 15, drawY + height / 2 + 15 - wingFlap,
                    wingPaint
                )
            }
        }

        // Draw angry eyes
        val eyePaint = Paint().apply {
            color = Color.WHITE
            style = Paint.Style.FILL
        }

        canvas.drawCircle(x + width * 0.35f, drawY + height * 0.35f, 6f, eyePaint)
        canvas.drawCircle(x + width * 0.65f, drawY + height * 0.35f, 6f, eyePaint)

        val pupilPaint = Paint().apply {
            color = Color.RED
            style = Paint.Style.FILL
        }

        canvas.drawCircle(x + width * 0.35f, drawY + height * 0.35f, 3f, pupilPaint)
        canvas.drawCircle(x + width * 0.65f, drawY + height * 0.35f, 3f, pupilPaint)

        // Draw health bar jika damaged
        if (health < maxHealth) {
            val barWidth = width
            val barHeight = 6f
            val barY = drawY - 15

            // Background
            canvas.drawRect(
                x, barY,
                x + barWidth, barY + barHeight,
                healthBarBgPaint
            )

            // Health
            val healthPercent = health.toFloat() / maxHealth
            canvas.drawRect(
                x, barY,
                x + (barWidth * healthPercent), barY + barHeight,
                healthBarPaint
            )
        }
    }

    override fun reset(newX: Float, newY: Float) {
        super.reset(newX, newY)
        health = maxHealth
        animationTime = Random.nextFloat() * 6.28f // Random start animation
    }
}