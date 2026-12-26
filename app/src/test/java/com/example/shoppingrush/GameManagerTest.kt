package com.example.shoppingrush

import kotlin.random.Random
import org.junit.Assert.*
import org.junit.Test

class GameManagerTest {
    @Test fun fiveLanesAndTenRows() {
        val game = GameManager(Random(1))
        assertEquals(5, GameManager.COLS)
        assertEquals(10, GameManager.ROWS)
        assertEquals(2, game.playerPosition)
        repeat(10) { game.moveLeft() }
        assertEquals(0, game.playerPosition)
        repeat(10) { game.moveRight() }
        assertEquals(4, game.playerPosition)
    }

    @Test fun oneTickShiftsRoadAndIncrementsDistance() {
        val game = GameManager(Random(5))
        game.moveObstacles()
        val old = (0 until GameManager.COLS).map { game.getCell(0, it) }
        game.moveObstacles()
        assertEquals(old, (0 until GameManager.COLS).map { game.getCell(1, it) })
        assertEquals(20, game.distance)
        assertEquals(20, game.score)
    }

    @Test fun everySpawnLeavesASafeLane() {
        val game = GameManager(Random(3))
        repeat(100) {
            game.moveObstacles()
            assertTrue((0 until GameManager.COLS).count { game.getCell(0, it) != GameManager.Cell.EMPTY } <= 1)
        }
    }

    @Test fun collectingCoinAddsPointsButDoesNotLoseLife() {
        val game = GameManager(Random(4))
        val col = advanceUntil(game) { it == GameManager.Cell.COIN }
        moveTo(game, col)
        val before = game.score
        assertEquals(GameManager.Encounter.COIN, game.checkCollision())
        assertEquals(1, game.coins)
        assertEquals(GameManager.MAX_LIVES, game.lives)
        assertEquals(before + GameManager.COIN_POINTS, game.score)
        assertEquals(GameManager.Encounter.NONE, game.checkCollision())
    }

    @Test fun thirdCrashEndsGameAndResetClearsState() {
        val game = GameManager(Random(2))
        repeat(3) {
            val col = advanceUntil(game) { it != GameManager.Cell.EMPTY && it != GameManager.Cell.COIN }
            moveTo(game, col)
            assertEquals(GameManager.Encounter.CRASH, game.checkCollision())
            assertEquals(2 - it, game.lives)
            assertEquals(GameManager.Encounter.NONE, game.checkCollision())
        }
        assertTrue(game.isGameOver())
        val distance = game.distance
        game.moveObstacles()
        assertEquals(distance, game.distance)
        game.resetGame()
        assertFalse(game.isGameOver())
        assertEquals(3, game.lives)
        assertEquals(0, game.coins)
        assertEquals(0, game.distance)
        assertEquals(2, game.playerPosition)
        assertTrue((0 until GameManager.ROWS).all { r ->
            (0 until GameManager.COLS).all { c -> game.getCell(r, c) == GameManager.Cell.EMPTY }
        })
    }

    private fun moveTo(game: GameManager, col: Int) {
        while (game.playerPosition < col) game.moveRight()
        while (game.playerPosition > col) game.moveLeft()
    }

    private fun advanceUntil(game: GameManager, predicate: (GameManager.Cell) -> Boolean): Int {
        repeat(200) {
            game.moveObstacles()
            (0 until GameManager.COLS).firstOrNull {
                predicate(game.getCell(GameManager.ROWS - 1, it))
            }?.let { return it }
        }
        error("Expected object was not generated")
    }
}
