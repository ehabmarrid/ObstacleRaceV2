package com.example.obstaclerace

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import com.example.obstaclerace.logic.RaceGame

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        findViewById<Button>(R.id.startButton).setOnClickListener {
            val intent = Intent(this, GameActivity::class.java).apply {
                putExtra(GameActivity.EXTRA_START_LIVES, RaceGame.STARTING_LIVES)
            }
            startActivity(intent)
        }
    }
}
