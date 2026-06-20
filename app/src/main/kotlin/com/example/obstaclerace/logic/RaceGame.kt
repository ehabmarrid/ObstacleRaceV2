package com.example.obstaclerace.logic

import com.example.obstaclerace.model.Coin
import com.example.obstaclerace.model.GameState
import com.example.obstaclerace.model.Obstacle
import com.example.obstaclerace.model.PlayerCar
import com.example.obstaclerace.model.TickResult
import kotlin.random.Random

class RaceGame(startLives: Int = STARTING_LIVES) {
    private val player = PlayerCar(CENTER_LANE)
    private var obstacles = mutableListOf<Obstacle>()
    private var coins = mutableListOf<Coin>()
    private var lives = startLives
    private var score = 0
    private var distance = 0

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
            distance = distance,
            playerLane = player.lane,
            obstacles = obstacles.toList(),
            coins = coins.toList()
        )
    }

    fun tick(): TickResult {
        var crashed = false
        var coinCollected = false

        val newObstacles = mutableListOf<Obstacle>()
        for (obs in obstacles) {
            val nextRow = obs.row + 1
            if (nextRow == PLAYER_ROW) {
                if (obs.lane == player.lane) {
                    lives--
                    crashed = true
                }
            } else if (nextRow < ROW_COUNT) {
                newObstacles.add(Obstacle(obs.lane, nextRow))
            }
        }
        obstacles = newObstacles

        val newCoins = mutableListOf<Coin>()
        for (coin in coins) {
            val nextRow = coin.row + 1
            if (nextRow == PLAYER_ROW) {
                if (coin.lane == player.lane) {
                    score += SCORE_FOR_COIN
                    coinCollected = true
                }
            } else if (nextRow < ROW_COUNT) {
                newCoins.add(Coin(coin.lane, nextRow))
            }
        }
        coins = newCoins

        if (Random.nextFloat() < OBSTACLE_SPAWN_RATE) {
            val lane = Random.nextInt(LANE_COUNT)
            obstacles.add(Obstacle(lane, FIRST_ROW))
        }

        if (Random.nextFloat() < COIN_SPAWN_RATE) {
            val lane = Random.nextInt(LANE_COUNT)
            if (obstacles.none { it.lane == lane && it.row == FIRST_ROW }) {
                coins.add(Coin(lane, FIRST_ROW))
            }
        }

        distance += DISTANCE_PER_TICK

        val state = currentState()
        return TickResult(
            state = state,
            crashed = crashed,
            coinCollected = coinCollected,
            gameOver = state.lives == 0
        )
    }

    companion object {
        const val LANE_COUNT = 5
        const val ROW_COUNT = 8
        const val STARTING_LIVES = 3

        const val SLOW_TICK_DELAY_MS = 650L
        const val FAST_TICK_DELAY_MS = 400L

        private const val FIRST_LANE = 0
        private const val LAST_LANE = LANE_COUNT - 1
        private const val CENTER_LANE = 2
        private const val FIRST_ROW = 0
        private const val PLAYER_ROW = ROW_COUNT - 1
        
        private const val SCORE_FOR_COIN = 10
        private const val DISTANCE_PER_TICK = 1
        
        private const val OBSTACLE_SPAWN_RATE = 0.5f
        private const val COIN_SPAWN_RATE = 0.2f
    }
}
