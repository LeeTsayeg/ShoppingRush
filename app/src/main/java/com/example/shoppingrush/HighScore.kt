package com.example.shoppingrush

data class HighScore(
    val score: Int,
    val distance: Int,
    val coins: Int,
    val mode: String,
    val timestamp: Long,
    val latitude: Double? = null,
    val longitude: Double? = null
) {
    val hasLocation: Boolean
        get() = latitude != null && longitude != null &&
            latitude.isFinite() && longitude.isFinite() &&
            latitude in -90.0..90.0 && longitude in -180.0..180.0

    companion object {
        fun topTen(scores: List<HighScore>): List<HighScore> =
            scores.sortedWith(compareByDescending<HighScore> { it.score }
                .thenByDescending { it.distance }
                .thenBy { it.timestamp }).take(10)
    }
}
