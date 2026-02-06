package com.example.endlessrunnerrpg.entities

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import com.example.endlessrunnerrpg.utils.GameObject
import kotlin.math.sin
import kotlin.random.Random

/**
 * Boss Class - Boss fight yang muncul setiap 500m
 * Features: Large health pool, attack patterns, unique visuals
 */
class Boss(
    x: Float,
    y: Float,
    width: Float = 150f,
    height: Float = 200f
) : GameObject(x, y, width, height) {

    var health: Int = 100
    var maxHealth: Int = 100
    var damage: Int = 2

    // Boss behavior
    private var attackCooldown: Float = 0f
    private val attackInterval: Float = 2f
    private var isAttacking: Boolean = false
    private var attackAnimationTime: Float = 0f

    // Movement pattern
    private var movementTime: Float = 0f
    private val initialX: Float = x
    private val initialY: Float = y

    // Animation
    private var animationTime: Float = 0f

    // Paint objects
    private val bodyPaint = Paint().apply {
        color = Color.rgb(192, 57, 43) // Dark red
        style = Paint.Style.FILL
        isAntiAlias = true
    }

    private val accentPaint = Paint().apply {
        color = Color.rgb(142, 68, 173) // Purple accent
        style = Paint.Style.FILL
        isAntiAlias = true
    }

    private val healthBarBgPaint = Paint().apply {
        color = Color.DKGRAY
        style = Paint.Style.FILL
    }

    private val healthBarPaint = Paint().apply {
        color = Color.rgb(231, 76, 60) // Red
        style = Paint.Style.FILL
    }

    private val textPaint = Paint().apply {
        color = Color.WHITE
        textSize = 40f
        textAlign = Paint.Align.CENTER
        isAntiAlias = true
    }

    /**
     * Initialize boss berdasarkan difficulty
     */
    fun initialize(difficulty: Float) {
        maxHealth = (100 + (difficulty * 10)).toInt()
        health = maxHealth
        damage = 2 + (difficulty / 50).toInt()

        attackCooldown = 0f
        isAttacking = false
        movementTime = 0f
    }

    /**
     * Take damage dari player
     */
    fun takeDamage(damage: Int): Boolean {
        health -= damage
        if (health <= 0) {
            health = 0
            isActive = false
            return true // Boss defeated
        }
        return false
    }

    /**
     * Check apakah boss sedang menyerang
     */
    fun isCurrentlyAttacking(): Boolean = isAttacking

    /**
     * Get attack hitbox saat menyerang
     */
    fun getAttackHitbox(): android.graphics.RectF? {
        return if (isAttacking && attackAnimationTime > 0.3f && attackAnimationTime < 0.6f) {
            // Attack hitbox di depan boss
            android.graphics.RectF(
                x - 100, y + height / 3,
                x, y + height * 2 / 3
            )
        } else {
            null
        }
    }

    override fun update(deltaTime: Float) {
        animationTime += deltaTime
        movementTime += deltaTime

        // Boss movement pattern (sinusoidal)
        val moveRange = 100f
        val moveSpeed = 1.5f

        y = initialY + (sin(movementTime * moveSpeed) * moveRange).toFloat()

        // Boss slowly advances
        x -= 30f * deltaTime

        // Attack logic
        attackCooldown -= deltaTime

        if (attackCooldown <= 0 && !isAttacking) {
            // Start attack
            isAttacking = true
            attackAnimationTime = 0f
            attackCooldown = attackInterval
        }

        if (isAttacking) {
            attackAnimationTime += deltaTime

            if (attackAnimationTime >= 1f) {
                // End attack
                isAttacking = false
                attackAnimationTime = 0f
            }
        }
    }

    override fun draw(canvas: Canvas) {
        // Breathing animation
        val breathScale = 1f + (sin(animationTime * 2.0) * 0.05).toFloat()
        val scaledWidth = width * breathScale
        val scaledHeight = height * breathScale
        val offsetX = (width - scaledWidth) / 2
        val offsetY = (height - scaledHeight) / 2

        // Attack animation - boss lunges forward
        val attackOffset = if (isAttacking) {
            val attackProgress = attackAnimationTime / 1f
            val lunge = sin(attackProgress * Math.PI).toFloat() * 50f
            -lunge
        } else {
            0f
        }

        val drawX = x + offsetX + attackOffset
        val drawY = y + offsetY

        // Draw boss body (large intimidating shape)
        canvas.drawRoundRect(
            drawX, drawY,
            drawX + scaledWidth, drawY + scaledHeight,
            20f, 20f, bodyPaint
        )

        // Draw horns
        val hornPaint = Paint().apply {
            color = Color.BLACK
            style = Paint.Style.FILL
        }

        // Left horn
        val leftHornPath = android.graphics.Path().apply {
            moveTo(drawX + scaledWidth * 0.2f, drawY)
            lineTo(drawX + scaledWidth * 0.15f, drawY - 40f)
            lineTo(drawX + scaledWidth * 0.25f, drawY)
            close()
        }
        canvas.drawPath(leftHornPath, hornPaint)

        // Right horn
        val rightHornPath = android.graphics.Path().apply {
            moveTo(drawX + scaledWidth * 0.75f, drawY)
            lineTo(drawX + scaledWidth * 0.85f, drawY - 40f)
            lineTo(drawX + scaledWidth * 0.80f, drawY)
            close()
        }
        canvas.drawPath(rightHornPath, hornPaint)

        // Draw eyes (glowing)
        val eyeGlowPaint = Paint().apply {
            color = Color.YELLOW
            style = Paint.Style.FILL
            setShadowLayer(15f, 0f, 0f, Color.YELLOW)
        }

        canvas.drawCircle(
            drawX + scaledWidth * 0.3f,
            drawY + scaledHeight * 0.25f,
            15f, eyeGlowPaint
        )
        canvas.drawCircle(
            drawX + scaledWidth * 0.7f,
            drawY + scaledHeight * 0.25f,
            15f, eyeGlowPaint
        )

        // Draw mouth (angry)
        val mouthPaint = Paint().apply {
            color = Color.BLACK
            style = Paint.Style.STROKE
            strokeWidth = 5f
        }

        val mouthPath = android.graphics.Path().apply {
            moveTo(drawX + scaledWidth * 0.3f, drawY + scaledHeight * 0.6f)
            lineTo(drawX + scaledWidth * 0.4f, drawY + scaledHeight * 0.65f)
            lineTo(drawX + scaledWidth * 0.5f, drawY + scaledHeight * 0.63f)
            lineTo(drawX + scaledWidth * 0.6f, drawY + scaledHeight * 0.65f)
            lineTo(drawX + scaledWidth * 0.7f, drawY + scaledHeight * 0.6f)
        }
        canvas.drawPath(mouthPath, mouthPaint)

        // Draw attack indicator
        if (isAttacking) {
            val attackAlpha = (sin(attackAnimationTime * Math.PI) * 255).toInt()
            val attackPaint = Paint().apply {
                color = Color.RED
                alpha = attackAlpha
                style = Paint.Style.FILL
            }

            // Draw attack slash effect
            canvas.drawRect(
                drawX - 120, drawY + scaledHeight / 3,
                drawX - 80, drawY + scaledHeight * 2 / 3,
                attackPaint
            )
        }

        // Draw health bar (prominent untuk boss)
        val barWidth = 300f
        val barHeight = 25f
        val barX = x + (width / 2) - (barWidth / 2)
        val barY = y - 60

        // Background
        canvas.drawRoundRect(
            barX, barY,
            barX + barWidth, barY + barHeight,
            12f, 12f, healthBarBgPaint
        )

        // Health
        val healthPercent = health.toFloat() / maxHealth
        healthBarPaint.color = when {
            healthPercent > 0.6f -> Color.rgb(231, 76, 60)  // Red
            healthPercent > 0.3f -> Color.rgb(230, 126, 34) // Orange
            else -> Color.rgb(241, 196, 15)                 // Yellow
        }

        canvas.drawRoundRect(
            barX, barY,
            barX + (barWidth * healthPercent), barY + barHeight,
            12f, 12f, healthBarPaint
        )

        // Draw boss title
        canvas.drawText(
            "BOSS",
            x + width / 2, barY - 15,
            textPaint
        )

        // Draw health text
        val healthTextPaint = Paint().apply {
            color = Color.WHITE
            textSize = 18f
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
        }
        canvas.drawText(
            "$health / $maxHealth",
            barX + barWidth / 2, barY + barHeight - 5,
            healthTextPaint
        )
    }

    override fun reset(newX: Float, newY: Float) {
        super.reset(newX, newY)
        health = maxHealth
        attackCooldown = 1f
        isAttacking = false
        movementTime = 0f
        animationTime = Random.nextFloat() * 6.28f
    }
}