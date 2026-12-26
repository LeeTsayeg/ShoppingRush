package com.example.shoppingrush

import kotlin.math.abs
import kotlin.math.atan2

/**
 * Accelerometer interpretation for a portrait phone.
 * Negative X means the right edge is down. Pitch is relative to the
 * phone orientation at the start of the session.
 */
class TiltController {
    data class Reading(val movement: Int, val delay: Long)

    private var filteredX: Float? = null
    private var filteredPitch: Float? = null
    private var baselinePitch: Float? = null
    private var lastMoveAt: Long? = null

    fun reset() {
        filteredX = null
        filteredPitch = null
        baselinePitch = null
        lastMoveAt = null
    }

    fun read(x: Float, y: Float, z: Float, nowMs: Long): Reading {
        val pitch = Math.toDegrees(atan2(y.toDouble(), z.toDouble())).toFloat()
        val smoothX = filteredX?.let { 0.75f * it + 0.25f * x } ?: x
        val smoothPitch = filteredPitch?.let {
            it + 0.25f * angleDifference(pitch, it)
        } ?: pitch
        filteredX = smoothX
        filteredPitch = smoothPitch
        val neutral = baselinePitch ?: smoothPitch.also { baselinePitch = it }

        var movement = 0
        val previousMove = lastMoveAt
        if (abs(smoothX) >= 2.1f && (previousMove == null || nowMs - previousMove >= 235L)) {
            movement = if (smoothX < 0) 1 else -1
            lastMoveAt = nowMs
        }

        // Bonus: pitch forward/back relative to the starting posture.
        val pitchDelta = angleDifference(smoothPitch, neutral)
        val delay = when {
            pitchDelta > 14f -> GameManager.FAST_DELAY
            pitchDelta < -14f -> GameManager.SLOW_DELAY
            else -> GameManager.NORMAL_DELAY
        }
        return Reading(movement, delay)
    }

    private fun angleDifference(a: Float, b: Float): Float =
        ((a - b + 540f) % 360f) - 180f
}
