package com.example.shoppingrush

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import androidx.core.content.ContextCompat
import com.google.android.gms.common.ConnectionResult
import com.google.android.gms.common.GoogleApiAvailability
import com.google.android.gms.location.CurrentLocationRequest
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource

/** One location sample at game over, not continuous tracking. */
class ScoreLocationTracker(context: Context) {
    private val appContext = context.applicationContext
    private var cancellation: CancellationTokenSource? = null

    @SuppressLint("MissingPermission")
    fun getLocation(onResult: (Location?) -> Unit) {
        cancel()
        val fine = granted(Manifest.permission.ACCESS_FINE_LOCATION)
        val coarse = granted(Manifest.permission.ACCESS_COARSE_LOCATION)
        if ((!fine && !coarse) ||
            GoogleApiAvailability.getInstance().isGooglePlayServicesAvailable(appContext) != ConnectionResult.SUCCESS) {
            onResult(null)
            return
        }

        val source = CancellationTokenSource()
        cancellation = source
        val request = CurrentLocationRequest.Builder()
            .setPriority(if (fine) Priority.PRIORITY_HIGH_ACCURACY else Priority.PRIORITY_BALANCED_POWER_ACCURACY)
            .setMaxUpdateAgeMillis(0L)
            .setDurationMillis(15_000L)
            .build()

        try {
            LocationServices.getFusedLocationProviderClient(appContext)
                .getCurrentLocation(request, source.token)
                .addOnCompleteListener { task ->
                    if (cancellation === source) {
                        cancellation = null
                        onResult(if (task.isSuccessful) task.result else null)
                    }
                }
        } catch (_: RuntimeException) {
            cancellation = null
            onResult(null)
        }
    }

    private fun granted(permission: String) =
        ContextCompat.checkSelfPermission(appContext, permission) == PackageManager.PERMISSION_GRANTED

    fun cancel() {
        val source = cancellation
        cancellation = null
        source?.cancel()
    }
}
