package com.example.shoppingrush

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.widget.Toast

class SignalManager(private val context: Context) {
    private var lastToast: Toast? = null
    private var crashLoaded = false
    private val soundPool = SoundPool.Builder()
        .setMaxStreams(2)
        .setAudioAttributes(AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build())
        .build()
    private val crashId: Int

    init {
        soundPool.setOnLoadCompleteListener { _, _, status -> crashLoaded = status == 0 }
        crashId = soundPool.load(context, R.raw.crash, 1)
    }

    @Suppress("DEPRECATION")
    fun crash(gameOver: Boolean) {
        if (crashLoaded) soundPool.play(crashId, 0.85f, 0.85f, 1, 0, 1f)
        lastToast?.cancel()
        if (!gameOver) {
            lastToast = Toast.makeText(context, R.string.crash, Toast.LENGTH_SHORT)
            lastToast?.show()
        }

        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            context.getSystemService(VibratorManager::class.java)?.defaultVibrator
        } else {
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
        if (vibrator?.hasVibrator() == true) {
            val duration = if (gameOver) 400L else 180L
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(duration, VibrationEffect.DEFAULT_AMPLITUDE))
            } else vibrator.vibrate(duration)
        }
    }

    fun cancel() {
        lastToast?.cancel()
        lastToast = null
        soundPool.autoPause()
    }

    fun release() {
        cancel()
        soundPool.release()
    }
}
