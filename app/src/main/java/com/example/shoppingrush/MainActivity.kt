package com.example.shoppingrush

import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {
    private lateinit var board: LinearLayout
    private lateinit var leftButton: Button
    private lateinit var rightButton: Button
    private lateinit var hearts: Array<ImageView>
    private lateinit var cells: Array<Array<ImageView>>
    private lateinit var signalManager: SignalManager
    private val gameManager = GameManager()
    private val handler = Handler(Looper.getMainLooper())

    private val runnable = object : Runnable {
        override fun run() {
            gameManager.moveObstacles()
            handleCollision()
            updateUI()
            handler.postDelayed(this, GameManager.DELAY)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }
        signalManager = SignalManager(this)
        findViews()
        initBoard()
        initViews()
        updateUI()
    }

    private fun findViews() {
        board = findViewById(R.id.main_LAY_board)
        leftButton = findViewById(R.id.main_BTN_left)
        rightButton = findViewById(R.id.main_BTN_right)
        hearts = arrayOf(
            findViewById(R.id.main_LBL_heart1),
            findViewById(R.id.main_LBL_heart2),
            findViewById(R.id.main_LBL_heart3)
        )
    }

    private fun initBoard() {
        cells = Array(GameManager.ROWS) { Array(GameManager.COLS) { ImageView(this) } }
        val padding = (5 * resources.displayMetrics.density).toInt()
        for (row in 0 until GameManager.ROWS) {
            val rowLayout = LinearLayout(this)
            rowLayout.orientation = LinearLayout.HORIZONTAL
            rowLayout.layoutDirection = View.LAYOUT_DIRECTION_LTR
            rowLayout.layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
            )
            for (col in 0 until GameManager.COLS) {
                val cell = cells[row][col]
                cell.layoutParams = LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.MATCH_PARENT, 1f
                )
                cell.scaleType = ImageView.ScaleType.FIT_CENTER
                cell.setPadding(padding, padding, padding, padding)
                cell.setBackgroundColor(Color.parseColor(if (col == 1) "#FAE7ED" else "#EDCBD7"))
                rowLayout.addView(cell)
            }
            board.addView(rowLayout)
        }
    }

    private fun initViews() {
        leftButton.setOnClickListener {
            gameManager.moveLeft()
            handleCollision()
            updateUI()
        }
        rightButton.setOnClickListener {
            gameManager.moveRight()
            handleCollision()
            updateUI()
        }
    }

    private fun updateUI() {
        for (row in 0 until GameManager.ROWS) {
            for (col in 0 until GameManager.COLS) {
                val image = when {
                    row == GameManager.ROWS - 1 && col == gameManager.playerPosition -> R.drawable.shopper
                    else -> when (gameManager.getObstacle(row, col)) {
                        1 -> R.drawable.shopping_bag
                        2 -> R.drawable.shopping_box
                        3 -> R.drawable.shopping_cart
                        else -> 0
                    }
                }
                cells[row][col].setImageResource(image)
            }
        }
        for (i in hearts.indices) {
            hearts[i].visibility = if (i < gameManager.lives) View.VISIBLE else View.INVISIBLE
        }
    }

    private fun handleCollision() {
        if (gameManager.checkCollision()) {
            val gameOver = gameManager.isGameOver()
            signalManager.crash(gameOver)
            if (gameOver) gameManager.resetGame()
        }
    }

    override fun onResume() {
        super.onResume()
        handler.removeCallbacks(runnable)
        handler.postDelayed(runnable, GameManager.DELAY)
    }

    override fun onPause() {
        super.onPause()
        handler.removeCallbacks(runnable)
        signalManager.cancel()
    }
}
