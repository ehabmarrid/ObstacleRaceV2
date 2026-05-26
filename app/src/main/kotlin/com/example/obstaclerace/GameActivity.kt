package com.example.obstaclerace

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import com.example.obstaclerace.logic.RaceGame
import com.example.obstaclerace.model.GameState

class GameActivity : Activity() {
    private val handler = Handler(Looper.getMainLooper())
    private lateinit var game: RaceGame
    private lateinit var scoreText: TextView
    private lateinit var hearts: List<ImageView>
    private lateinit var cells: Array<Array<ImageView>>
    private var isGameRunning = false

    private val gameLoop = object : Runnable {
        override fun run() {
            val result = game.tick()
            render(result.state)

            if (result.crashed) {
                notifyCrash()
            }

            if (result.gameOver) {
                openGameOver(result.state.score)
            } else {
                handler.postDelayed(this, RaceGame.TICK_DELAY_MS)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_game)

        val lives = intent.getIntExtra(EXTRA_START_LIVES, RaceGame.STARTING_LIVES)
        game = RaceGame(lives)

        bindViews()
        bindButtons()
        render(game.currentState())
    }

    override fun onResume() {
        super.onResume()
        startGameLoop()
    }

    override fun onPause() {
        super.onPause()
        stopGameLoop()
    }

    private fun bindViews() {
        scoreText = findViewById(R.id.scoreText)
        hearts = listOf(
            findViewById(R.id.heartOne),
            findViewById(R.id.heartTwo),
            findViewById(R.id.heartThree)
        )
        cells = arrayOf(
            arrayOf(findViewById(R.id.cell_0_0), findViewById(R.id.cell_0_1), findViewById(R.id.cell_0_2)),
            arrayOf(findViewById(R.id.cell_1_0), findViewById(R.id.cell_1_1), findViewById(R.id.cell_1_2)),
            arrayOf(findViewById(R.id.cell_2_0), findViewById(R.id.cell_2_1), findViewById(R.id.cell_2_2)),
            arrayOf(findViewById(R.id.cell_3_0), findViewById(R.id.cell_3_1), findViewById(R.id.cell_3_2)),
            arrayOf(findViewById(R.id.cell_4_0), findViewById(R.id.cell_4_1), findViewById(R.id.cell_4_2)),
            arrayOf(findViewById(R.id.cell_5_0), findViewById(R.id.cell_5_1), findViewById(R.id.cell_5_2))
        )
    }

    private fun bindButtons() {
        findViewById<Button>(R.id.buttonLeft).setOnClickListener {
            render(game.moveLeft())
        }

        findViewById<Button>(R.id.buttonRight).setOnClickListener {
            render(game.moveRight())
        }
    }

    private fun startGameLoop() {
        if (!isGameRunning) {
            isGameRunning = true
            handler.postDelayed(gameLoop, RaceGame.TICK_DELAY_MS)
        }
    }

    private fun stopGameLoop() {
        isGameRunning = false
        handler.removeCallbacks(gameLoop)
    }

    private fun render(state: GameState) {
        scoreText.text = getString(R.string.score_value, state.score)
        renderLives(state.lives)
        clearBoard()

        val obstacle = state.obstacle
        cells[obstacle.row][obstacle.lane].apply {
            setImageResource(R.drawable.ic_obstacle)
            contentDescription = getString(R.string.obstacle_content_description)
        }

        cells[PLAYER_ROW][state.playerLane].apply {
            setImageResource(R.drawable.ic_player_car)
            contentDescription = getString(R.string.car_content_description)
        }
    }

    private fun renderLives(lives: Int) {
        for (index in hearts.indices) {
            val drawable = if (index < lives) R.drawable.ic_heart else R.drawable.ic_heart_empty
            hearts[index].setImageResource(drawable)
        }
    }

    private fun clearBoard() {
        for (row in cells) {
            for (cell in row) {
                cell.setImageDrawable(null)
                cell.contentDescription = null
            }
        }
    }

    private fun notifyCrash() {
        Toast.makeText(this, R.string.crash_message, Toast.LENGTH_SHORT).show()
        val vibrator = getSystemService(Vibrator::class.java)
        vibrator.vibrate(VibrationEffect.createOneShot(CRASH_VIBRATION_MS, VibrationEffect.DEFAULT_AMPLITUDE))
    }

    private fun openGameOver(score: Int) {
        stopGameLoop()
        val intent = Intent(this, GameOverActivity::class.java).apply {
            putExtra(GameOverActivity.EXTRA_FINAL_SCORE, score)
        }
        startActivity(intent)
        finish()
    }

    companion object {
        const val EXTRA_START_LIVES = "extra_start_lives"
        private const val PLAYER_ROW = RaceGame.ROW_COUNT - 1
        private const val CRASH_VIBRATION_MS = 120L
    }
}
