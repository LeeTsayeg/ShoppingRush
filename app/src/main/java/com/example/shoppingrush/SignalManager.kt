package com.example.shoppingrush

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.widget.Toast

class SignalManager(private val context: Context) {
    private var lastToast: Toast? = null

    @Suppress("DEPRECATION")
    fun crash(gameOver: Boolean) {
        lastToast?.cancel()
        val message = if (gameOver) R.string.game_over else R.string.crash
        lastToast = Toast.makeText(context, message, Toast.LENGTH_SHORT)
        lastToast?.show()

        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            context.getSystemService(VibratorManager::class.java)?.defaultVibrator
        } else {
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
        if (vibrator?.hasVibrator() == true) {
            val duration = if (gameOver) 400L else 180L
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(duration, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                vibrator.vibrate(duration)
            }
        }
    }

    fun cancel() {
        lastToast?.cancel()
        lastToast = null
    }
}
