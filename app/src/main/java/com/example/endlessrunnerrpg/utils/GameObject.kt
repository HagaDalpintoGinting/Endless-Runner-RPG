package com.example.endlessrunnerrpg.utils

import android.graphics.Canvas
import android.graphics.RectF

/**
 * Base class untuk semua object dalam game
 * Menyediakan properti dan method dasar yang dibutuhkan semua entity
 */
abstract class GameObject(
    var x: Float,
    var y: Float,
    var width: Float,
    var height: Float
) {
    // Velocity untuk movement
    var velocityX: Float = 0f
    var velocityY: Float = 0f

    // Flag untuk object pooling
    var isActive: Boolean = true

    // Bounds untuk collision detection - backing field untuk reuse
    private val _bounds = RectF()

    /**
     * Collision bounds untuk object
     * Auto-update setiap kali diakses
     */
    val bounds: RectF
        get() {
            _bounds.set(x, y, x + width, y + height)
            return _bounds
        }

    /**
     * Update state object setiap frame
     * @param deltaTime: waktu sejak frame terakhir (untuk smooth movement)
     */
    abstract fun update(deltaTime: Float)

    /**
     * Render object ke screen
     * @param canvas: canvas untuk drawing
     */
    abstract fun draw(canvas: Canvas)

    /**
     * Check apakah object masih di screen
     * @param screenWidth: lebar screen
     * @return true jika masih visible
     */
    fun isOnScreen(screenWidth: Float): Boolean {
        return x + width > 0 && x < screenWidth
    }

    /**
     * Reset object untuk reuse (object pooling)
     */
    open fun reset(newX: Float, newY: Float) {
        x = newX
        y = newY
        velocityX = 0f
        velocityY = 0f
        isActive = true
    }
}