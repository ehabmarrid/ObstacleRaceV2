package com.example.obstaclerace.model

data class PlayerCar(var lane: Int)

data class Obstacle(
    val lane: Int,
    val row: Int
)

data class Coin(
    val lane: Int,
    val row: Int
)

data class GameState(
    val lives: Int,
    val score: Int,
    val distance: Int,
    val playerLane: Int,
    val obstacles: List<Obstacle>,
    val coins: List<Coin>
)

data class TickResult(
    val state: GameState,
    val crashed: Boolean,
    val coinCollected: Boolean,
    val gameOver: Boolean
)

data class ScoreRecord(
    val score: Int,
    val lat: Double,
    val lng: Double,
    val timestamp: Long = System.currentTimeMillis()
)
