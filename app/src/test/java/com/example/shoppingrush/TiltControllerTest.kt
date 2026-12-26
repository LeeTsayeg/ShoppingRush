package com.example.shoppingrush

import org.junit.Assert.*
import org.junit.Test

class TiltControllerTest {
    @Test fun leftAndRightTiltMoveInCorrectDirectionAndHaveCooldown() {
        val controller = TiltController()
        assertEquals(-1, controller.read(5f, 0f, 9f, 0L).movement)
        assertEquals(0, controller.read(5f, 0f, 9f, 100L).movement)
        assertEquals(-1, controller.read(5f, 0f, 9f, 250L).movement)
        controller.reset()
        assertEquals(1, controller.read(-5f, 0f, 9f, 0L).movement)
    }

    @Test fun pitchChangesSpeedRelativeToNeutral() {
        val controller = TiltController()
        assertEquals(GameManager.NORMAL_DELAY, controller.read(0f, 0f, 9.8f, 0L).delay)
        var delay = GameManager.NORMAL_DELAY
        repeat(15) { delay = controller.read(0f, 7f, 6f, 100L + it * 50).delay }
        assertEquals(GameManager.FAST_DELAY, delay)
        repeat(15) { delay = controller.read(0f, -7f, 6f, 1000L + it * 50).delay }
        assertEquals(GameManager.SLOW_DELAY, delay)
    }
}
