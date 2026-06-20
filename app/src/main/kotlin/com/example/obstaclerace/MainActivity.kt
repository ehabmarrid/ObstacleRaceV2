package com.example.obstaclerace

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.example.obstaclerace.logic.RaceGame

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        findViewById<Button>(R.id.btnModeSlow).setOnClickListener {
            startGame(GameActivity.MODE_BUTTON_SLOW)
        }

        findViewById<Button>(R.id.btnModeFast).setOnClickListener {
            startGame(GameActivity.MODE_BUTTON_FAST)
        }

        findViewById<Button>(R.id.btnModeSensor).setOnClickListener {
            startGame(GameActivity.MODE_SENSOR)
        }

        findViewById<Button>(R.id.btnHighScores).setOnClickListener {
            startActivity(Intent(this, HighScoresActivity::class.java))
        }
    }

    private fun startGame(mode: Int) {
        val intent = Intent(this, GameActivity::class.java).apply {
            putExtra(GameActivity.EXTRA_START_LIVES, RaceGame.STARTING_LIVES)
            putExtra(GameActivity.EXTRA_GAME_MODE, mode)
        }
        startActivity(intent)
    }
}
