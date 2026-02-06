package com.example.endlessrunnerrpg.entities

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import com.example.endlessrunnerrpg.utils.GameObject

/**
 * Obstacle Class - Berbagai jenis rintangan
 * Types: Spike, Gap, Moving Platform
 */
class Obstacle(
    x: Float,
    y: Float,
    width: Float = 60f,
    height: Float = 60f
) : GameObject(x, y, width, height) {

    enum class ObstacleType {
        SPIKE,            // Spike di tanah
        GAP,              // Gap yang harus dilompati
        MOVING_PLATFORM,  // Platform yang bergerak naik-turun
        WALL              // Dinding tinggi
    }

    var obstacleType: ObstacleType = ObstacleType.SPIKE
    var damage: Int = 1
    var moveSpeed: Float = -400f

    // Untuk moving platform
    private var platformMovementTime: Float = 0f
    private var platformInitialY: Float = y

    // Animation
    private var animationTime: Float = 0f

    // Paint objects
    private val spikePaint = Paint().apply {
        color = Color.DKGRAY
        style = Paint.Style.FILL
        isAntiAlias = true
    }

    private val gapPaint = Paint().apply {
        color = Color.BLACK
        style = Paint.Style.FILL
    }

    private val platformPaint = Paint().apply {
        color = Color.rgb(127, 140, 141) // Gray
        style = Paint.Style.FILL
        isAntiAlias = true
    }

    private val wallPaint = Paint().apply {
        color = Color.rgb(44, 62, 80) // Dark blue-gray
        style = Paint.Style.FILL
        isAntiAlias = true
    }

    /**
     * Initialize obstacle dengan type
     */
    fun initialize(type: ObstacleType, groundY: Float, gameSpeed: Float) {
        obstacleType = type
        moveSpeed = -gameSpeed

        when (type) {
            ObstacleType.SPIKE -> {
                width = 50f
                height = 50f
                damage = 1
                y = groundY - height
            }

            ObstacleType.GAP -> {
                width = 150f
                height = 500f // Deep gap
                damage = 999 // Instant death jika jatuh
                y = groundY
            }

            ObstacleType.MOVING_PLATFORM -> {
                width = 120f
                height = 30f
                damage = 0 // Platform tidak damage
                y = groundY - 150f
                platformInitialY = y
            }

            ObstacleType.WALL -> {
                width = 40f
                height = 200f
                damage = 1
                y = groundY - height
            }
        }
    }

    /**
     * Check apakah player bisa berdiri di platform ini
     */
    fun canPlayerStandOn(): Boolean {
        return obstacleType == ObstacleType.MOVING_PLATFORM
    }

    /**
     * Get top surface Y untuk platform
     */
    fun getTopY(): Float = y

    override fun update(deltaTime: Float) {
        animationTime += deltaTime

        // Movement
        velocityX = moveSpeed
        x += velocityX * deltaTime

        // Special movement untuk platform
        if (obstacleType == ObstacleType.MOVING_PLATFORM) {
            platformMovementTime += deltaTime
            val moveRange = 80f
            y = platformInitialY + (Math.sin(platformMovementTime * 2.0) * moveRange).toFloat()
        }

        // Deactivate jika sudah keluar screen
        if (x + width < 0) {
            isActive = false
        }
    }

    override fun draw(canvas: Canvas) {
        when (obstacleType) {
            ObstacleType.SPIKE -> drawSpike(canvas)
            ObstacleType.GAP -> drawGap(canvas)
            ObstacleType.MOVING_PLATFORM -> drawPlatform(canvas)
            ObstacleType.WALL -> drawWall(canvas)
        }
    }

    private fun drawSpike(canvas: Canvas) {
        // Draw triangle spikes
        val spikeCount = 3
        val spikeWidth = width / spikeCount

        for (i in 0 until spikeCount) {
            val path = Path().apply {
                val baseX = x + (i * spikeWidth)
                moveTo(baseX, y + height)
                lineTo(baseX + spikeWidth / 2, y)
                lineTo(baseX + spikeWidth, y + height)
                close()
            }
            canvas.drawPath(path, spikePaint)
        }

        // Base
        val basePaint = Paint().apply {
            color = Color.GRAY
            style = Paint.Style.FILL
        }
        canvas.drawRect(
            x, y + height,
            x + width, y + height + 10,
            basePaint
        )
    }

    private fun drawGap(canvas: Canvas) {
        // Draw deep dark gap
        canvas.drawRect(
            x, y,
            x + width, y + height,
            gapPaint
        )

        // Draw edges
        val edgePaint = Paint().apply {
            color = Color.rgb(120, 120, 120)
            style = Paint.Style.FILL
        }

        // Left edge
        canvas.drawRect(
            x - 5, y,
            x, y + 50,
            edgePaint
        )

        // Right edge
        canvas.drawRect(
            x + width, y,
            x + width + 5, y + 50,
            edgePaint
        )

        // Draw warning stripes
        val stripePaint = Paint().apply {
            color = Color.YELLOW
            style = Paint.Style.FILL
        }

        for (i in 0..4) {
            if (i % 2 == 0) {
                canvas.drawRect(
                    x + (i * width / 5), y,
                    x + ((i + 1) * width / 5), y + 10,
                    stripePaint
                )
            }
        }
    }

    private fun drawPlatform(canvas: Canvas) {
        // Main platform
        canvas.drawRoundRect(
            x, y,
            x + width, y + height,
            8f, 8f, platformPaint
        )

        // Top highlight
        val highlightPaint = Paint().apply {
            color = Color.rgb(149, 165, 166)
            style = Paint.Style.FILL
        }
        canvas.drawRect(
            x + 5, y,
            x + width - 5, y + 8,
            highlightPaint
        )

        // Decorative lines
        val linePaint = Paint().apply {
            color = Color.DKGRAY
            strokeWidth = 2f
            style = Paint.Style.STROKE
        }

        for (i in 1..2) {
            val lineY = y + (i * height / 3)
            canvas.drawLine(
                x + 10, lineY,
                x + width - 10, lineY,
                linePaint
            )
        }
    }

    private fun drawWall(canvas: Canvas) {
        // Main wall
        canvas.drawRect(
            x, y,
            x + width, y + height,
            wallPaint
        )

        // Brick pattern
        val brickPaint = Paint().apply {
            color = Color.rgb(52, 73, 94)
            style = Paint.Style.STROKE
            strokeWidth = 2f
        }

        val brickHeight = 30f
        val brickRows = (height / brickHeight).toInt()

        for (row in 0..brickRows) {
            val rowY = y + (row * brickHeight)
            canvas.drawLine(x, rowY, x + width, rowY, brickPaint)

            // Vertical lines (offset untuk setiap row)
            val offset = if (row % 2 == 0) 0f else width / 2
            canvas.drawLine(
                x + offset, rowY,
                x + offset, rowY + brickHeight,
                brickPaint
            )
        }

        // Warning stripe di atas
        val warnPaint = Paint().apply {
            color = Color.YELLOW
            style = Paint.Style.FILL
        }

        for (i in 0..2) {
            if (i % 2 == 0) {
                canvas.drawRect(
                    x + (i * width / 3), y - 15,
                    x + ((i + 1) * width / 3), y - 5,
                    warnPaint
                )
            }
        }
    }

    override fun reset(newX: Float, newY: Float) {
        super.reset(newX, newY)
        platformInitialY = newY
        platformMovementTime = 0f
        animationTime = 0f
    }
}