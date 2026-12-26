package com.example.shoppingrush

import org.junit.Assert.*
import org.junit.Test

class HighScoreTest {
    @Test fun keepsOnlyTenHighestScores() {
        val scores = (1..20).map { HighScore(it * 10, it, 0, GameMode.BUTTONS_SLOW.name, it.toLong()) }
        val top = HighScore.topTen(scores)
        assertEquals(10, top.size)
        assertEquals((20 downTo 11).map { it * 10 }, top.map { it.score })
    }

    @Test fun tieIsSortedByDistanceThenEarliestTime() {
        val lessDistance = HighScore(100, 50, 1, "SENSOR", 1L)
        val laterTime = HighScore(100, 100, 0, "BUTTONS_FAST", 9L)
        val earlierTime = laterTime.copy(timestamp = 5L)
        assertEquals(listOf(earlierTime, laterTime, lessDistance),
            HighScore.topTen(listOf(lessDistance, laterTime, earlierTime)))
    }

    @Test fun missingOrInvalidCoordinatesAreNotMapped() {
        val score = HighScore(100, 100, 0, "SENSOR", 1L)
        assertFalse(score.hasLocation)
        assertTrue(score.copy(latitude = 32.0, longitude = 34.0).hasLocation)
        assertFalse(score.copy(latitude = 91.0, longitude = 34.0).hasLocation)
        assertFalse(score.copy(latitude = Double.NaN, longitude = 34.0).hasLocation)
    }
}
