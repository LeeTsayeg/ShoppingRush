package com.example.shoppingrush

import android.graphics.Color
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity(), SensorEventListener {
    private lateinit var board: LinearLayout
    private lateinit var leftButton: Button
    private lateinit var rightButton: Button
    private lateinit var tiltHint: TextView
    private lateinit var distanceLabel: TextView
    private lateinit var coinsLabel: TextView
    private lateinit var scoreLabel: TextView
    private lateinit var hearts: Array<ImageView>
    private lateinit var cells: Array<Array<ImageView>>
    private lateinit var signalManager: SignalManager
    private lateinit var locationTracker: ScoreLocationTracker
    private lateinit var sensorManager: SensorManager
    private var accelerometer: Sensor? = null
    private var mode = GameMode.BUTTONS_SLOW
    private var delay = GameManager.SLOW_DELAY
    private val tiltController = TiltController()
    private val gameManager = GameManager()
    private val handler = Handler(Looper.getMainLooper())
    private var resumed = false
    private var gameEnded = false
    private var pendingScore: HighScore? = null
    private var savingDialog: AlertDialog? = null

    private val runnable = object : Runnable {
        override fun run() {
            if (!resumed || gameEnded) return
            gameManager.moveObstacles()
            handleCollision()
            updateUI()
            if (!gameEnded) handler.postDelayed(this, delay)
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

        mode = GameMode.from(intent.getStringExtra(GameMode.EXTRA_MODE))
        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        if (mode == GameMode.SENSOR && accelerometer == null) {
            mode = GameMode.BUTTONS_SLOW
            Toast.makeText(this, R.string.sensor_unavailable, Toast.LENGTH_LONG).show()
        }
        delay = mode.delay
        signalManager = SignalManager(this)
        locationTracker = ScoreLocationTracker(this)
        findViews()
        initBoard()
        initViews()
        updateUI()
    }

    private fun findViews() {
        board = findViewById(R.id.main_LAY_board)
        leftButton = findViewById(R.id.main_BTN_left)
        rightButton = findViewById(R.id.main_BTN_right)
        tiltHint = findViewById(R.id.main_LBL_tilt)
        distanceLabel = findViewById(R.id.main_LBL_distance)
        coinsLabel = findViewById(R.id.main_LBL_coins)
        scoreLabel = findViewById(R.id.main_LBL_score)
        hearts = arrayOf(
            findViewById(R.id.main_LBL_heart1),
            findViewById(R.id.main_LBL_heart2),
            findViewById(R.id.main_LBL_heart3)
        )
    }

    private fun initBoard() {
        cells = Array(GameManager.ROWS) { Array(GameManager.COLS) { ImageView(this) } }
        val padding = (3 * resources.displayMetrics.density).toInt()
        val divider = (1 * resources.displayMetrics.density).toInt().coerceAtLeast(1)
        for (row in 0 until GameManager.ROWS) {
            val rowLayout = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                layoutDirection = View.LAYOUT_DIRECTION_LTR
                layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f)
            }
            for (col in 0 until GameManager.COLS) {
                val cell = cells[row][col]
                cell.layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f).apply {
                    if (col < GameManager.COLS - 1) marginEnd = divider
                }
                cell.scaleType = ImageView.ScaleType.FIT_CENTER
                cell.setPadding(padding, padding, padding, padding)
                cell.setBackgroundColor(Color.parseColor(if (col % 2 == 0) "#EDCBD7" else "#FAE7ED"))
                rowLayout.addView(cell)
            }
            board.addView(rowLayout)
        }
    }

    private fun initViews() {
        findViewById<Button>(R.id.main_BTN_menu).setOnClickListener { finish() }
        val sensors = mode == GameMode.SENSOR
        leftButton.visibility = if (sensors) View.GONE else View.VISIBLE
        rightButton.visibility = if (sensors) View.GONE else View.VISIBLE
        tiltHint.visibility = if (sensors) View.VISIBLE else View.GONE
        leftButton.setOnClickListener { movePlayer(-1) }
        rightButton.setOnClickListener { movePlayer(1) }
    }

    private fun movePlayer(direction: Int) {
        if (!resumed || gameEnded) return
        if (direction < 0) gameManager.moveLeft() else gameManager.moveRight()
        handleCollision()
        updateUI()
    }

    private fun updateUI() {
        for (row in 0 until GameManager.ROWS) {
            for (col in 0 until GameManager.COLS) {
                val cell = gameManager.getCell(row, col)
                val image = when {
                    row == GameManager.ROWS - 1 && col == gameManager.playerPosition -> R.drawable.shopper
                    else -> when (cell) {
                        GameManager.Cell.BAG -> R.drawable.shopping_bag
                        GameManager.Cell.BOX -> R.drawable.shopping_box
                        GameManager.Cell.CART -> R.drawable.shopping_cart
                        GameManager.Cell.COIN -> R.drawable.coin
                        GameManager.Cell.EMPTY -> 0
                    }
                }
                cells[row][col].setImageResource(image)
            }
        }
        hearts.forEachIndexed { index, heart ->
            heart.visibility = if (index < gameManager.lives) View.VISIBLE else View.INVISIBLE
        }
        distanceLabel.text = getString(R.string.distance_format, gameManager.distance)
        coinsLabel.text = getString(R.string.coins_format, gameManager.coins)
        scoreLabel.text = getString(R.string.score_format, gameManager.score)
    }

    private fun handleCollision() {
        when (gameManager.checkCollision()) {
            GameManager.Encounter.CRASH -> {
                val ended = gameManager.isGameOver()
                signalManager.crash(ended)
                if (ended) finishGame()
            }
            GameManager.Encounter.COIN, GameManager.Encounter.NONE -> Unit
        }
    }

    private fun finishGame() {
        if (gameEnded) return
        gameEnded = true
        handler.removeCallbacks(runnable)
        sensorManager.unregisterListener(this)
        // Capture game values now, then save only once the asynchronous location request finishes.
        pendingScore = HighScore(gameManager.score, gameManager.distance, gameManager.coins,
            mode.name, System.currentTimeMillis())
        savingDialog = AlertDialog.Builder(this)
            .setMessage(R.string.saving_score)
            .setCancelable(false)
            .show()
        locationTracker.getLocation { location ->
            savePendingScore(location?.latitude, location?.longitude)
            savingDialog?.dismiss()
            savingDialog = null
            if (!isFinishing && !isDestroyed) showGameOver()
        }
    }

    private fun savePendingScore(latitude: Double? = null, longitude: Double? = null) {
        val score = pendingScore ?: return
        pendingScore = null
        val withLocation = score.copy(latitude = latitude, longitude = longitude)
        ScoreStore(this).add(if (withLocation.hasLocation) withLocation else score)
    }

    private fun showGameOver() {
        AlertDialog.Builder(this)
            .setTitle(R.string.game_over_title)
            .setMessage(getString(R.string.game_over_summary,
                gameManager.score, gameManager.distance, gameManager.coins))
            .setCancelable(false)
            .setPositiveButton(R.string.play_again) { _, _ -> restartGame() }
            .setNegativeButton(R.string.back_to_menu) { _, _ -> finish() }
            .show()
    }

    private fun restartGame() {
        gameManager.resetGame()
        gameEnded = false
        delay = mode.delay
        tiltController.reset()
        updateUI()
        if (resumed) startGameLoop()
    }

    private fun startGameLoop() {
        if (gameEnded) return
        if (mode == GameMode.SENSOR) accelerometer?.let {
            tiltController.reset()
            delay = mode.delay
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME)
        }
        handler.removeCallbacks(runnable)
        handler.postDelayed(runnable, delay)
    }

    override fun onSensorChanged(event: SensorEvent) {
        if (!resumed || gameEnded || mode != GameMode.SENSOR || event.sensor.type != Sensor.TYPE_ACCELEROMETER) return
        val result = tiltController.read(event.values[0], event.values[1], event.values[2], SystemClock.elapsedRealtime())
        delay = result.delay
        if (result.movement != 0) movePlayer(result.movement)
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    override fun onResume() {
        super.onResume()
        resumed = true
        startGameLoop()
    }

    override fun onPause() {
        resumed = false
        handler.removeCallbacks(runnable)
        sensorManager.unregisterListener(this)
        signalManager.cancel()
        super.onPause()
    }

    override fun onDestroy() {
        // If the screen is destroyed during the request, keep the score without a location.
        locationTracker.cancel()
        savePendingScore()
        savingDialog?.dismiss()
        savingDialog = null
        signalManager.release()
        super.onDestroy()
    }
}
