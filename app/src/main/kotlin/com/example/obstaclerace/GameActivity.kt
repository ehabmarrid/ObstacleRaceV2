package com.example.obstaclerace

import android.content.Context
import android.content.Intent
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.Button
import android.widget.GridLayout
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.obstaclerace.logic.RaceGame
import com.example.obstaclerace.logic.ScoreManager
import com.example.obstaclerace.logic.SignalManager
import com.example.obstaclerace.model.GameState
import com.example.obstaclerace.model.ScoreRecord

class GameActivity : AppCompatActivity(), SensorEventListener {
    private val handler = Handler(Looper.getMainLooper())
    private lateinit var game: RaceGame
    private lateinit var scoreText: TextView
    private lateinit var distanceText: TextView
    private lateinit var hearts: List<ImageView>
    private lateinit var roadGrid: GridLayout
    private val cells = Array(RaceGame.ROW_COUNT) { Array<ImageView?>(RaceGame.LANE_COUNT) { null } }
    
    private var isGameRunning = false
    private var gameMode = MODE_BUTTON_SLOW
    private var currentTickDelay = RaceGame.SLOW_TICK_DELAY_MS

    private lateinit var sensorManager: SensorManager
    private var accelerometer: Sensor? = null
    
    private var lastMoveTime = 0L

    private val gameLoop = object : Runnable {
        override fun run() {
            val result = game.tick()
            render(result.state)

            if (result.crashed) {
                SignalManager.getInstance(this@GameActivity).toast("Crashed!")
                SignalManager.getInstance(this@GameActivity).vibrate()
                playCrashSound()
            }

            if (result.gameOver) {
                handleGameOver(result.state.score)
            } else {
                handler.postDelayed(this, currentTickDelay)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_game)

        gameMode = intent.getIntExtra(EXTRA_GAME_MODE, MODE_BUTTON_SLOW)
        currentTickDelay = if (gameMode == MODE_BUTTON_FAST) RaceGame.FAST_TICK_DELAY_MS else RaceGame.SLOW_TICK_DELAY_MS

        val lives = intent.getIntExtra(EXTRA_START_LIVES, RaceGame.STARTING_LIVES)
        game = RaceGame(lives)

        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        bindViews()
        setupGrid()
        bindButtons()
        
        if (gameMode == MODE_SENSOR) {
            findViewById<View>(R.id.buttonArea).visibility = View.GONE
        }

        render(game.currentState())
    }

    override fun onResume() {
        super.onResume()
        if (gameMode == MODE_SENSOR) {
            accelerometer?.also { acc ->
                sensorManager.registerListener(this, acc, SensorManager.SENSOR_DELAY_GAME)
            }
        }
        startGameLoop()
    }

    override fun onPause() {
        super.onPause()
        if (gameMode == MODE_SENSOR) {
            sensorManager.unregisterListener(this)
        }
        stopGameLoop()
    }

    private fun bindViews() {
        scoreText = findViewById(R.id.scoreText)
        distanceText = findViewById(R.id.distanceText)
        hearts = listOf(
            findViewById(R.id.heartOne),
            findViewById(R.id.heartTwo),
            findViewById(R.id.heartThree)
        )
        roadGrid = findViewById(R.id.roadGrid)
    }

    private fun setupGrid() {
        roadGrid.rowCount = RaceGame.ROW_COUNT
        roadGrid.columnCount = RaceGame.LANE_COUNT
        
        for (r in 0 until RaceGame.ROW_COUNT) {
            for (c in 0 until RaceGame.LANE_COUNT) {
                val imageView = ImageView(this).apply {
                    layoutParams = GridLayout.LayoutParams(
                        GridLayout.spec(r, 1f),
                        GridLayout.spec(c, 1f)
                    ).apply {
                        width = 0
                        height = 0
                        setMargins(4, 4, 4, 4)
                    }
                    setBackgroundResource(R.drawable.bg_lane_cell)
                    scaleType = ImageView.ScaleType.CENTER_INSIDE
                    setPadding(8, 8, 8, 8)
                }
                cells[r][c] = imageView
                roadGrid.addView(imageView)
            }
        }
    }

    private fun bindButtons() {
        findViewById<Button>(R.id.buttonLeft).setOnClickListener {
            if (gameMode != MODE_SENSOR) render(game.moveLeft())
        }

        findViewById<Button>(R.id.buttonRight).setOnClickListener {
            if (gameMode != MODE_SENSOR) render(game.moveRight())
        }
    }

    private fun startGameLoop() {
        if (!isGameRunning) {
            isGameRunning = true
            handler.postDelayed(gameLoop, currentTickDelay)
        }
    }

    private fun stopGameLoop() {
        isGameRunning = false
        handler.removeCallbacks(gameLoop)
    }

    private fun render(state: GameState) {
        scoreText.text = getString(R.string.score_value, state.score)
        distanceText.text = "Dist: ${state.distance}"
        renderLives(state.lives)
        clearBoard()

        for (obs in state.obstacles) {
            if (obs.row in 0 until RaceGame.ROW_COUNT && obs.lane in 0 until RaceGame.LANE_COUNT) {
                cells[obs.row][obs.lane]?.setImageResource(R.drawable.ic_obstacle)
            }
        }

        for (coin in state.coins) {
            if (coin.row in 0 until RaceGame.ROW_COUNT && coin.lane in 0 until RaceGame.LANE_COUNT) {
                cells[coin.row][coin.lane]?.setImageResource(R.drawable.ic_coin)
            }
        }

        if (state.playerLane in 0 until RaceGame.LANE_COUNT) {
            cells[RaceGame.ROW_COUNT - 1][state.playerLane]?.setImageResource(R.drawable.ic_player_car)
        }
    }

    private fun renderLives(lives: Int) {
        for (index in hearts.indices) {
            val drawable = if (index < lives) R.drawable.ic_heart else R.drawable.ic_heart_empty
            hearts[index].setImageResource(drawable)
        }
    }

    private fun clearBoard() {
        for (r in 0 until RaceGame.ROW_COUNT) {
            for (c in 0 until RaceGame.LANE_COUNT) {
                cells[r][c]?.setImageDrawable(null)
            }
        }
    }

    private fun playCrashSound() {
        val toneGen = ToneGenerator(AudioManager.STREAM_ALARM, 100)
        toneGen.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 200)
    }

    private fun handleGameOver(score: Int) {
        stopGameLoop()
        
        val dummyLat = 32.0 + Math.random()
        val dummyLng = 34.0 + Math.random()
        val record = ScoreRecord(score, dummyLat, dummyLng)
        ScoreManager.getInstance(this).saveScore(record)

        val intent = Intent(this, HighScoresActivity::class.java)
        startActivity(intent)
        finish()
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type == Sensor.TYPE_ACCELEROMETER) {
            val x = event.values[0]
            val y = event.values[1]

            val currentTime = System.currentTimeMillis()
            if (currentTime - lastMoveTime > 250) { 
                if (x > 3.0f) {
                    render(game.moveLeft())
                    lastMoveTime = currentTime
                } else if (x < -3.0f) {
                    render(game.moveRight())
                    lastMoveTime = currentTime
                }
            }

            if (gameMode == MODE_SENSOR) {
                currentTickDelay = when {
                    y < -3.0f -> RaceGame.FAST_TICK_DELAY_MS 
                    y > 3.0f -> RaceGame.SLOW_TICK_DELAY_MS 
                    else -> RaceGame.SLOW_TICK_DELAY_MS
                }
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    companion object {
        const val EXTRA_START_LIVES = "extra_start_lives"
        const val EXTRA_GAME_MODE = "extra_game_mode"
        
        const val MODE_BUTTON_SLOW = 0
        const val MODE_BUTTON_FAST = 1
        const val MODE_SENSOR = 2
    }
}
