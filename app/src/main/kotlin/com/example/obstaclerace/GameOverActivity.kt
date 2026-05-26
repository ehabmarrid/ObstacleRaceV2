package com.example.obstaclerace

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import com.example.obstaclerace.logic.RaceGame

class GameOverActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_game_over)

        val finalScore = intent.getIntExtra(EXTRA_FINAL_SCORE, 0)
        findViewById<TextView>(R.id.finalScoreText).text = getString(R.string.final_score, finalScore)

        findViewById<Button>(R.id.playAgainButton).setOnClickListener {
            val intent = Intent(this, GameActivity::class.java).apply {
                putExtra(GameActivity.EXTRA_START_LIVES, RaceGame.STARTING_LIVES)
            }
            startActivity(intent)
            finish()
        }

        findViewById<Button>(R.id.menuButton).setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
            finish()
        }
    }

    companion object {
        const val EXTRA_FINAL_SCORE = "extra_final_score"
    }
}
