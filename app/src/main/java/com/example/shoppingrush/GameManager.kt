package com.example.shoppingrush

import kotlin.random.Random

class GameManager {
    companion object {
        const val ROWS = 7
        const val COLS = 3
        const val MAX_LIVES = 3
        const val DELAY = 500L
    }

    var playerPosition = 1
        private set
    var lives = MAX_LIVES
        private set
    private val obstacles = Array(ROWS) { IntArray(COLS) }

    fun moveLeft() {
        if (playerPosition > 0) playerPosition--
    }

    fun moveRight() {
        if (playerPosition < COLS - 1) playerPosition++
    }

    fun getObstacle(row: Int, col: Int): Int = obstacles[row][col]

    fun moveObstacles() {
        for (row in ROWS - 1 downTo 1) {
            for (col in 0 until COLS) {
                obstacles[row][col] = obstacles[row - 1][col]
            }
        }
        obstacles[0].fill(0)
        if (Random.nextBoolean()) {
            obstacles[0][Random.nextInt(COLS)] = Random.nextInt(1, 4)
        }
    }

    fun checkCollision(): Boolean {
        if (lives > 0 && obstacles[ROWS - 1][playerPosition] != 0) {
            obstacles[ROWS - 1][playerPosition] = 0
            lives--
            return true
        }
        return false
    }

    fun isGameOver(): Boolean = lives == 0

    fun resetGame() {
        lives = MAX_LIVES
        playerPosition = 1
        for (row in obstacles) row.fill(0)
    }
}
