package com.example.shoppingrush

import kotlin.random.Random

class GameManager(private val random: Random = Random.Default) {
    companion object {
        const val ROWS = 10
        const val COLS = 5
        const val MAX_LIVES = 3
        const val SLOW_DELAY = 650L
        const val FAST_DELAY = 300L
        const val NORMAL_DELAY = 500L
        const val METERS_PER_STEP = 10
        const val COIN_POINTS = 50
    }

    enum class Cell { EMPTY, BAG, BOX, CART, COIN }
    enum class Encounter { NONE, CRASH, COIN }

    var playerPosition = COLS / 2
        private set
    var lives = MAX_LIVES
        private set
    var distance = 0
        private set
    var coins = 0
        private set
    val score: Int get() = distance + coins * COIN_POINTS

    private val obstacles = Array(ROWS) { Array(COLS) { Cell.EMPTY } }

    fun moveLeft() {
        if (playerPosition > 0 && !isGameOver()) playerPosition--
    }

    fun moveRight() {
        if (playerPosition < COLS - 1 && !isGameOver()) playerPosition++
    }

    fun getCell(row: Int, col: Int): Cell = obstacles[row][col]

    fun moveObstacles() {
        if (isGameOver()) return
        for (row in ROWS - 1 downTo 1) {
            for (col in 0 until COLS) obstacles[row][col] = obstacles[row - 1][col]
        }
        obstacles[0].fill(Cell.EMPTY)

        // At most one object per row, so there is always a safe path.
        val cell = when (random.nextInt(10)) {
            0, 1 -> Cell.COIN
            2, 3 -> Cell.BAG
            4, 5 -> Cell.BOX
            6, 7 -> Cell.CART
            else -> Cell.EMPTY
        }
        if (cell != Cell.EMPTY) obstacles[0][random.nextInt(COLS)] = cell
        distance += METERS_PER_STEP
    }

    // Called after a road tick AND after the player changes lanes.
    fun checkCollision(): Encounter {
        if (isGameOver()) return Encounter.NONE
        val row = ROWS - 1
        val cell = obstacles[row][playerPosition]
        obstacles[row][playerPosition] = Cell.EMPTY
        return when (cell) {
            Cell.EMPTY -> Encounter.NONE
            Cell.COIN -> {
                coins++
                Encounter.COIN
            }
            else -> {
                lives--
                Encounter.CRASH
            }
        }
    }

    fun isGameOver(): Boolean = lives == 0

    fun resetGame() {
        lives = MAX_LIVES
        playerPosition = COLS / 2
        distance = 0
        coins = 0
        obstacles.forEach { it.fill(Cell.EMPTY) }
    }
}
