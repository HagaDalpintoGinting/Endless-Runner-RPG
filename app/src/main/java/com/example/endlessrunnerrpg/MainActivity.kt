package com.example.endlessrunnerrpg

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.example.endlessrunnerrpg.game.GameView
import com.example.endlessrunnerrpg.ui.ShopActivity

/**
 * MainActivity - Main activity dengan game view
 */
class MainActivity : AppCompatActivity() {

    private lateinit var gameView: GameView
    private lateinit var shopButton: Button
    private lateinit var pauseButton: Button
    private var isGameInitialized = false // ← TAMBAH INI

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        gameView = findViewById(R.id.gameView)
        shopButton = findViewById(R.id.shopButton)
        pauseButton = findViewById(R.id.pauseButton)

        setupGameView()
        setupButtons()

        isGameInitialized = true // ← TAMBAH INI setelah setup selesai
    }

    private fun setupGameView() {
        gameView.onGameOver = { score, coins ->
            // Game over callback
            // Bisa show dialog atau langsung ke menu
        }
    }

    private fun setupButtons() {
        shopButton.setOnClickListener {
            // Pause game dan buka shop
            gameView.pauseGame()
            val intent = Intent(this, ShopActivity::class.java)
            startActivity(intent)
        }

        pauseButton.setOnClickListener {
            gameView.pauseGame()
        }
    }

    override fun onResume() {
        super.onResume()
        // Resume game jika kembali dari shop
        // UBAH INI - hanya resume jika sudah initialized
        if (isGameInitialized) {
            gameView.resumeGame()
        }
    }

    override fun onPause() {
        super.onPause()
        // Pause game saat app di background
        if (isGameInitialized) { // ← TAMBAH CHECK INI JUGA
            gameView.pauseGame()
        }
    }
}