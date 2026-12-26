package com.example.shoppingrush

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class ScoreStore(context: Context) {
    private val prefs = context.getSharedPreferences("shopping_rush_scores", Context.MODE_PRIVATE)

    fun load(): List<HighScore> {
        val json = runCatching { JSONArray(prefs.getString("scores", "[]") ?: "[]") }
            .getOrElse { JSONArray() }
        val scores = (0 until json.length()).mapNotNull { index ->
            runCatching {
                val item = json.getJSONObject(index)
                HighScore(
                    score = item.getInt("score"),
                    distance = item.getInt("distance"),
                    coins = item.getInt("coins"),
                    mode = item.getString("mode"),
                    timestamp = item.getLong("timestamp"),
                    latitude = if (item.isNull("latitude")) null else item.getDouble("latitude"),
                    longitude = if (item.isNull("longitude")) null else item.getDouble("longitude")
                )
            }.getOrNull()
        }
        return HighScore.topTen(scores)
    }

    fun add(score: HighScore) {
        val json = JSONArray()
        HighScore.topTen(load() + score).forEach { item ->
            json.put(JSONObject().apply {
                put("score", item.score)
                put("distance", item.distance)
                put("coins", item.coins)
                put("mode", item.mode)
                put("timestamp", item.timestamp)
                put("latitude", item.latitude ?: JSONObject.NULL)
                put("longitude", item.longitude ?: JSONObject.NULL)
            })
        }
        prefs.edit().putString("scores", json.toString()).apply()
    }
}
