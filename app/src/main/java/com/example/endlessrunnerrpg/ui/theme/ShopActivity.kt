package com.example.endlessrunnerrpg.ui

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.endlessrunnerrpg.R
import com.example.endlessrunnerrpg.managers.UpgradeManager
import com.example.endlessrunnerrpg.utils.SaveManager

/**
 * ShopActivity - Upgrade shop untuk meningkatkan stats
 */
class ShopActivity : AppCompatActivity() {

    private lateinit var saveManager: SaveManager
    private lateinit var upgradeManager: UpgradeManager

    // UI elements
    private lateinit var coinsText: TextView

    private lateinit var healthLevelText: TextView
    private lateinit var attackLevelText: TextView
    private lateinit var defenseLevelText: TextView
    private lateinit var speedLevelText: TextView
    private lateinit var jumpLevelText: TextView

    private lateinit var healthCostText: TextView
    private lateinit var attackCostText: TextView
    private lateinit var defenseCostText: TextView
    private lateinit var speedCostText: TextView
    private lateinit var jumpCostText: TextView

    private lateinit var healthUpgradeBtn: Button
    private lateinit var attackUpgradeBtn: Button
    private lateinit var defenseUpgradeBtn: Button
    private lateinit var speedUpgradeBtn: Button
    private lateinit var jumpUpgradeBtn: Button

    private lateinit var backBtn: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_shop)

        saveManager = SaveManager(this)
        upgradeManager = UpgradeManager(saveManager)

        initializeViews()
        updateUI()
        setupListeners()
    }

    private fun initializeViews() {
        coinsText = findViewById(R.id.coinsText)

        healthLevelText = findViewById(R.id.healthLevel)
        attackLevelText = findViewById(R.id.attackLevel)
        defenseLevelText = findViewById(R.id.defenseLevel)
        speedLevelText = findViewById(R.id.speedLevel)
        jumpLevelText = findViewById(R.id.jumpLevel)

        healthCostText = findViewById(R.id.healthCost)
        attackCostText = findViewById(R.id.attackCost)
        defenseCostText = findViewById(R.id.defenseCost)
        speedCostText = findViewById(R.id.speedCost)
        jumpCostText = findViewById(R.id.jumpCost)

        healthUpgradeBtn = findViewById(R.id.healthUpgradeBtn)
        attackUpgradeBtn = findViewById(R.id.attackUpgradeBtn)
        defenseUpgradeBtn = findViewById(R.id.defenseUpgradeBtn)
        speedUpgradeBtn = findViewById(R.id.speedUpgradeBtn)
        jumpUpgradeBtn = findViewById(R.id.jumpUpgradeBtn)

        backBtn = findViewById(R.id.backBtn)
    }

    private fun setupListeners() {
        healthUpgradeBtn.setOnClickListener {
            if (upgradeManager.upgradeHealth()) {
                Toast.makeText(this, "Health upgraded!", Toast.LENGTH_SHORT).show()
                updateUI()
            } else {
                Toast.makeText(this, "Not enough coins or max level!", Toast.LENGTH_SHORT).show()
            }
        }

        attackUpgradeBtn.setOnClickListener {
            if (upgradeManager.upgradeAttack()) {
                Toast.makeText(this, "Attack upgraded!", Toast.LENGTH_SHORT).show()
                updateUI()
            } else {
                Toast.makeText(this, "Not enough coins or max level!", Toast.LENGTH_SHORT).show()
            }
        }

        defenseUpgradeBtn.setOnClickListener {
            if (upgradeManager.upgradeDefense()) {
                Toast.makeText(this, "Defense upgraded!", Toast.LENGTH_SHORT).show()
                updateUI()
            } else {
                Toast.makeText(this, "Not enough coins or max level!", Toast.LENGTH_SHORT).show()
            }
        }

        speedUpgradeBtn.setOnClickListener {
            if (upgradeManager.upgradeSpeed()) {
                Toast.makeText(this, "Speed upgraded!", Toast.LENGTH_SHORT).show()
                updateUI()
            } else {
                Toast.makeText(this, "Not enough coins or max level!", Toast.LENGTH_SHORT).show()
            }
        }

        jumpUpgradeBtn.setOnClickListener {
            if (upgradeManager.upgradeJump()) {
                Toast.makeText(this, "Jump upgraded!", Toast.LENGTH_SHORT).show()
                updateUI()
            } else {
                Toast.makeText(this, "Not enough coins or max level!", Toast.LENGTH_SHORT).show()
            }
        }

        backBtn.setOnClickListener {
            finish()
        }
    }

    private fun updateUI() {
        // Update coins
        coinsText.text = "Coins: ${saveManager.getCoins()}"

        // Update levels
        val healthLevel = upgradeManager.getHealthLevel()
        val attackLevel = upgradeManager.getAttackLevel()
        val defenseLevel = upgradeManager.getDefenseLevel()
        val speedLevel = upgradeManager.getSpeedLevel()
        val jumpLevel = upgradeManager.getJumpLevel()

        healthLevelText.text = "Level $healthLevel - ${upgradeManager.getStatDescription("Health", healthLevel)}"
        attackLevelText.text = "Level $attackLevel - ${upgradeManager.getStatDescription("Attack", attackLevel)}"
        defenseLevelText.text = "Level $defenseLevel - ${upgradeManager.getStatDescription("Defense", defenseLevel)}"
        speedLevelText.text = "Level $speedLevel - ${upgradeManager.getStatDescription("Speed", speedLevel)}"
        jumpLevelText.text = "Level $jumpLevel - ${upgradeManager.getStatDescription("Jump", jumpLevel)}"

        // Update costs dan button states
        updateUpgradeButton(healthUpgradeBtn, healthCostText, healthLevel)
        updateUpgradeButton(attackUpgradeBtn, attackCostText, attackLevel)
        updateUpgradeButton(defenseUpgradeBtn, defenseCostText, defenseLevel)
        updateUpgradeButton(speedUpgradeBtn, speedCostText, speedLevel)
        updateUpgradeButton(jumpUpgradeBtn, jumpCostText, jumpLevel)
    }

    private fun updateUpgradeButton(button: Button, costText: TextView, currentLevel: Int) {
        val cost = upgradeManager.getUpgradeCost(currentLevel)

        if (cost == -1) {
            // Max level
            button.isEnabled = false
            costText.text = "MAX LEVEL"
        } else {
            val canAfford = saveManager.getCoins() >= cost
            button.isEnabled = canAfford
            costText.text = "Cost: $cost coins"
        }
    }
}