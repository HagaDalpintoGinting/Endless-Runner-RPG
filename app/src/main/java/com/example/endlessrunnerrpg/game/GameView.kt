package com.example.endlessrunnerrpg.game

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import kotlinx.coroutines.*

/**
 * GameView - Custom View untuk game rendering dan input handling
 * Menggunakan View dengan manual invalidate untuk game loop
 */
class GameView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    // Game engine
    private lateinit var gameEngine: GameEngine

    // Game loop
    private var gameLoopJob: Job? = null
    private val gameScope = CoroutineScope(Dispatchers.Main + SupervisorJob())

    // Timing
    private var lastFrameTime: Long = 0
    private val targetFPS = 60
    private val frameDuration = 1000L / targetFPS

    // Background
    private val skyPaint = Paint().apply {
        color = Color.rgb(135, 206, 235) // Sky blue
        style = Paint.Style.FILL
    }

    private val groundPaint = Paint().apply {
        color = Color.rgb(34, 139, 34) // Forest green
        style = Paint.Style.FILL
    }

    private val groundAccentPaint = Paint().apply {
        color = Color.rgb(46, 125, 50) // Darker green
        style = Paint.Style.FILL
    }

    // UI Paint
    private val uiTextPaint = Paint().apply {
        color = Color.WHITE
        textSize = 50f
        isAntiAlias = true
        isFakeBoldText = true
        setShadowLayer(5f, 2f, 2f, Color.BLACK)
    }

    private val uiBackgroundPaint = Paint().apply {
        color = Color.argb(150, 0, 0, 0)
        style = Paint.Style.FILL
    }

    // Touch handling
    private var touchStartY: Float = 0f
    private val swipeThreshold = 100f

    // Callbacks
    var onGameOver: ((Int, Int) -> Unit)? = null
    var onBossSpawned: (() -> Unit)? = null
    var onPauseRequested: (() -> Unit)? = null

    init {
        isFocusable = true
        isFocusableInTouchMode = true
    }

    /**
     * Initialize game engine
     */
    fun initializeGame() {
        gameEngine = GameEngine(context, width.toFloat(), height.toFloat())
        lastFrameTime = System.currentTimeMillis()
    }

    /**
     * Start game loop
     */
    fun startGameLoop() {
        stopGameLoop() // Stop jika sudah jalan

        gameLoopJob = gameScope.launch {
            while (isActive) {
                val currentTime = System.currentTimeMillis()
                val deltaTime = (currentTime - lastFrameTime) / 1000f
                lastFrameTime = currentTime

                // Update game
                gameEngine.update(deltaTime)

                // Invalidate untuk trigger onDraw
                invalidate()

                // Maintain target FPS
                val frameTime = System.currentTimeMillis() - currentTime
                val sleepTime = frameDuration - frameTime
                if (sleepTime > 0) {
                    delay(sleepTime)
                }
            }
        }
    }

    /**
     * Stop game loop
     */
    fun stopGameLoop() {
        gameLoopJob?.cancel()
        gameLoopJob = null
    }

    /**
     * Start new game
     */
    fun startNewGame() {
        gameEngine.startNewGame()
        startGameLoop()
    }

    /**
     * Pause game
     */
    fun pauseGame() {
        if (::gameEngine.isInitialized) {
            gameEngine.pauseGame()
        }
    }

    /**
     * Resume game
     */
    fun resumeGame() {
        if (::gameEngine.isInitialized) {
            gameEngine.resumeGame()
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        if (!::gameEngine.isInitialized) {
            initializeGame()
            return
        }

        // Draw background
        drawBackground(canvas)

        // Draw game objects berdasarkan state
        when (gameEngine.stateManager.getCurrentState()) {
            GameState.MENU -> drawMenu(canvas)
            GameState.RUNNING, GameState.BOSS_FIGHT -> drawGame(canvas)
            GameState.PAUSED -> drawPaused(canvas)
            GameState.GAME_OVER -> drawGameOver(canvas)
            else -> {}
        }
    }

    private fun drawBackground(canvas: Canvas) {
        // Sky
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), skyPaint)

        // Ground
        val groundY = height - 200f
        canvas.drawRect(0f, groundY, width.toFloat(), height.toFloat(), groundPaint)

        // Ground accent (grass pattern)
        for (i in 0..20) {
            val grassX = (i * 100f - (gameEngine.distance * 2) % 100) % width
            canvas.drawRect(
                grassX, groundY,
                grassX + 50f, groundY + 10f,
                groundAccentPaint
            )
        }
    }

    private fun drawMenu(canvas: Canvas) {
        // Title
        val titlePaint = Paint().apply {
            color = Color.WHITE
            textSize = 80f
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
            isFakeBoldText = true
            setShadowLayer(10f, 3f, 3f, Color.BLACK)
        }

        canvas.drawText(
            "ENDLESS RUNNER RPG",
            width / 2f, height / 3f,
            titlePaint
        )

        // Tap to start
        val instructionPaint = Paint().apply {
            color = Color.YELLOW
            textSize = 50f
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
        }

        canvas.drawText(
            "TAP TO START",
            width / 2f, height / 2f,
            instructionPaint
        )

        // High score
        val scorePaint = Paint().apply {
            color = Color.WHITE
            textSize = 40f
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
        }

        canvas.drawText(
            "High Score: ${gameEngine.saveManager.getHighScore()}",
            width / 2f, height * 2 / 3f,
            scorePaint
        )
    }

    private fun drawGame(canvas: Canvas) {
        // Draw obstacles
        for (obstacle in gameEngine.getActiveObstacles()) {
            obstacle.draw(canvas)
        }

        // Draw enemies
        for (enemy in gameEngine.getActiveEnemies()) {
            enemy.draw(canvas)
        }

        // Draw powerups
        for (powerUp in gameEngine.getActivePowerUps()) {
            powerUp.draw(canvas)
        }

        // Draw boss
        gameEngine.currentBoss?.draw(canvas)

        // Draw player
        gameEngine.player.draw(canvas)

        // Draw HUD
        drawHUD(canvas)
    }

    private fun drawHUD(canvas: Canvas) {
        // Score
        canvas.drawText(
            "Score: ${gameEngine.score}",
            100f, 80f,
            uiTextPaint
        )

        // Distance
        canvas.drawText(
            "Distance: ${gameEngine.distance.toInt()}m",
            100f, 140f,
            uiTextPaint
        )

        // Coins
        canvas.drawText(
            "Coins: ${gameEngine.coins}",
            100f, 200f,
            uiTextPaint
        )

        // Power-up timers
        var timerY = height - 100f

        if (gameEngine.player.hasShield) {
            canvas.drawText(
                "Shield: ${gameEngine.player.shieldTimeRemaining.toInt()}s",
                100f, timerY,
                uiTextPaint
            )
            timerY -= 60f
        }

        if (gameEngine.player.hasSpeedBoost) {
            canvas.drawText(
                "Speed: ${gameEngine.player.speedBoostTimeRemaining.toInt()}s",
                100f, timerY,
                uiTextPaint
            )
            timerY -= 60f
        }

        if (gameEngine.player.hasMagnet) {
            canvas.drawText(
                "Magnet: ${gameEngine.player.magnetTimeRemaining.toInt()}s",
                100f, timerY,
                uiTextPaint
            )
        }

        // Boss warning
        if (gameEngine.stateManager.isBossFight()) {
            val warningPaint = Paint().apply {
                color = Color.RED
                textSize = 60f
                textAlign = Paint.Align.CENTER
                isAntiAlias = true
                isFakeBoldText = true
            }

            canvas.drawText(
                "BOSS FIGHT!",
                width / 2f, 100f,
                warningPaint
            )
        }
    }

    private fun drawPaused(canvas: Canvas) {
        // Draw game state dimmed
        drawGame(canvas)

        // Overlay
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), uiBackgroundPaint)

        // Paused text
        val pausePaint = Paint().apply {
            color = Color.WHITE
            textSize = 80f
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
            isFakeBoldText = true
        }

        canvas.drawText(
            "PAUSED",
            width / 2f, height / 2f,
            pausePaint
        )
    }

    private fun drawGameOver(canvas: Canvas) {
        // Dark overlay
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), uiBackgroundPaint)

        // Game Over
        val gameOverPaint = Paint().apply {
            color = Color.RED
            textSize = 100f
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
            isFakeBoldText = true
        }

        canvas.drawText(
            "GAME OVER",
            width / 2f, height / 3f,
            gameOverPaint
        )

        // Stats
        val statsPaint = Paint().apply {
            color = Color.WHITE
            textSize = 50f
            textAlign = Paint.Align.CENTER
            isAntiAlias = true
        }

        canvas.drawText(
            "Score: ${gameEngine.score}",
            width / 2f, height / 2f,
            statsPaint
        )

        canvas.drawText(
            "Distance: ${gameEngine.distance.toInt()}m",
            width / 2f, height / 2f + 70f,
            statsPaint
        )

        canvas.drawText(
            "Coins Earned: ${gameEngine.getCoinsThisRun()}",
            width / 2f, height / 2f + 140f,
            statsPaint
        )

        // Restart instruction
        canvas.drawText(
            "TAP TO RESTART",
            width / 2f, height * 3 / 4f,
            statsPaint
        )
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                touchStartY = event.y
                handleTouchDown()
                return true
            }

            MotionEvent.ACTION_MOVE -> {
                val deltaY = event.y - touchStartY
                if (deltaY > swipeThreshold) {
                    gameEngine.playerSlide()
                }
                return true
            }

            MotionEvent.ACTION_UP -> {
                gameEngine.playerStopSlide()
                return true
            }
        }
        return super.onTouchEvent(event)
    }

    private fun handleTouchDown() {
        when (gameEngine.stateManager.getCurrentState()) {
            GameState.MENU -> {
                startNewGame()
            }

            GameState.RUNNING, GameState.BOSS_FIGHT -> {
                gameEngine.playerJump()
                // Juga attack jika dekat enemy/boss
                gameEngine.playerAttack()
            }

            GameState.PAUSED -> {
                resumeGame()
            }

            GameState.GAME_OVER -> {
                onGameOver?.invoke(gameEngine.score, gameEngine.getCoinsThisRun())
                gameEngine.returnToMenu()
            }

            else -> {}
        }
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        stopGameLoop()
        gameScope.cancel()
    }
}