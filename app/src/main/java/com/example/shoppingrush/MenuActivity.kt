package com.example.shoppingrush

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MenuActivity : AppCompatActivity() {
    private var pendingMode: GameMode? = null
    private val locationPermission = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        pendingMode?.let(::launchGame)
        pendingMode = null
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_menu)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.menu_root)) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }
        pendingMode = savedInstanceState?.getString("pendingMode")?.let { GameMode.from(it) }
        findViewById<Button>(R.id.menu_slow).setOnClickListener { startGame(GameMode.BUTTONS_SLOW) }
        findViewById<Button>(R.id.menu_fast).setOnClickListener { startGame(GameMode.BUTTONS_FAST) }
        findViewById<Button>(R.id.menu_sensor).setOnClickListener { startGame(GameMode.SENSOR) }
        findViewById<Button>(R.id.menu_scores).setOnClickListener {
            startActivity(Intent(this, HighScoresActivity::class.java))
        }
    }

    private fun startGame(mode: GameMode) {
        val prefs = getSharedPreferences("shopping_rush_settings", MODE_PRIVATE)
        val allowed = listOf(Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION)
            .any { ContextCompat.checkSelfPermission(this, it) == PackageManager.PERMISSION_GRANTED }
        if (!allowed && !prefs.getBoolean("locationAsked", false)) {
            pendingMode = mode
            prefs.edit().putBoolean("locationAsked", true).apply()
            locationPermission.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
        } else launchGame(mode)
    }

    private fun launchGame(mode: GameMode) {
        startActivity(Intent(this, MainActivity::class.java).putExtra(GameMode.EXTRA_MODE, mode.name))
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putString("pendingMode", pendingMode?.name)
        super.onSaveInstanceState(outState)
    }
}
