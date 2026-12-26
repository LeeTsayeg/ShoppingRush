package com.example.shoppingrush

import android.os.Bundle
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class HighScoresActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_high_scores)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.scores_root)) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }
        findViewById<Button>(R.id.scores_back).setOnClickListener { finish() }

        // Separate fragments communicate through FragmentResult, not direct view access.
        supportFragmentManager.setFragmentResultListener(ScoreListFragment.RESULT_KEY, this) { _, result ->
            val index = result.getInt(ScoreListFragment.KEY_INDEX, -1)
            val score = ScoreStore(this).load().getOrNull(index)
            (supportFragmentManager.findFragmentById(R.id.scores_map_fragment) as? ScoreMapFragment)
                ?.showScore(score)
        }
    }
}
