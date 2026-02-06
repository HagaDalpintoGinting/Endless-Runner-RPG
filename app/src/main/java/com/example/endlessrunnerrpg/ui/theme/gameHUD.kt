package com.example.endlessrunnerrpg.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import com.example.endlessrunnerrpg.game.GameEngine

/**
 * GameHUD - Heads-Up Display overlay
 * (Ini sudah diintegrasikan di GameView, file ini optional/reference)
 */
class GameHUD(context: Context) {

    private val textPaint = Paint().apply {
        color = Color.WHITE
        textSize = 45f
        isAntiAlias = true
        isFakeBoldText = true
        setShadowLayer(5f, 2f, 2f, Color.BLACK)
    }

    fun draw(canvas: Canvas, gameEngine: GameEngine, screenWidth: Int, screenHeight: Int) {
        // Score
        canvas.drawText(
            "Score: ${gameEngine.score}",
            50f, 80f,
            textPaint
        )

        // Distance
        canvas.drawText(
            "${gameEngine.distance.toInt()}m",
            50f, 140f,
            textPaint
        )

        // Coins di kanan atas
        val coinText = "Coins: ${gameEngine.coins}"
        canvas.drawText(
            coinText,
            screenWidth - 250f, 80f,
            textPaint
        )
    }
}