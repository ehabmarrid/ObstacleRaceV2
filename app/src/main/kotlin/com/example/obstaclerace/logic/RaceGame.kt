package com.example.obstaclerace.logic

import com.example.obstaclerace.model.GameState
import com.example.obstaclerace.model.Obstacle
import com.example.obstaclerace.model.PlayerCar
import com.example.obstaclerace.model.TickResult
import kotlin.random.Random

class RaceGame(startLives: Int = STARTING_LIVES) {
    private val player = PlayerCar(CENTER_LANE)
    private var obstacle = createObstacle()
    private var lives = startLives
    private var score = 0

    fun moveLeft(): GameState {
        player.lane = (player.lane - 1).coerceAtLeast(FIRST_LANE)
        return currentState()
    }

    fun moveRight(): GameState {
        player.lane = (player.lane + 1).coerceAtMost(LAST_LANE)
        return currentState()
    }

    fun currentState(): GameState {
        return GameState(
            lives = lives,
            score = score,
            playerLane = player.lane,
            obstacle = obstacle
        )
    }

    fun tick(): TickResult {
        var crashed = false
        val nextRow = obstacle.row + 1

        if (nextRow == PLAYER_ROW) {
            if (obstacle.lane == player.lane) {
                lives--
                crashed = true
            } else {
                score += SCORE_FOR_DODGE
            }
            obstacle = createObstacle()
        } else {
            obstacle = obstacle.copy(row = nextRow)
            score += SCORE_FOR_TICK
        }

        val state = currentState()
        return TickResult(
            state = state,
            crashed = crashed,
            gameOver = state.lives == 0
        )
    }

    private fun createObstacle(): Obstacle {
        return Obstacle(
            lane = Random.nextInt(LANE_COUNT),
            row = FIRST_ROW
        )
    }

    companion object {
        const val LANE_COUNT = 3
        const val ROW_COUNT = 6
        const val STARTING_LIVES = 3
        const val TICK_DELAY_MS = 650L

        private const val FIRST_LANE = 0
        private const val LAST_LANE = LANE_COUNT - 1
        private const val CENTER_LANE = 1
        private const val FIRST_ROW = 0
        private const val PLAYER_ROW = ROW_COUNT - 1
        private const val SCORE_FOR_TICK = 1
        private const val SCORE_FOR_DODGE = 10
    }
}
