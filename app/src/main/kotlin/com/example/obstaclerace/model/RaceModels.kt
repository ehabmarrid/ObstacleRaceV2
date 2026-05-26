package com.example.obstaclerace.model

data class PlayerCar(var lane: Int)

data class Obstacle(
    val lane: Int,
    val row: Int
)

data class GameState(
    val lives: Int,
    val score: Int,
    val playerLane: Int,
    val obstacle: Obstacle
)

data class TickResult(
    val state: GameState,
    val crashed: Boolean,
    val gameOver: Boolean
)
