package com.example.shoppingrush

enum class GameMode(val delay: Long) {
    BUTTONS_SLOW(GameManager.SLOW_DELAY),
    BUTTONS_FAST(GameManager.FAST_DELAY),
    SENSOR(GameManager.NORMAL_DELAY);

    companion object {
        const val EXTRA_MODE = "game_mode"
        fun from(value: String?): GameMode = entries.firstOrNull { it.name == value } ?: BUTTONS_SLOW
    }
}
