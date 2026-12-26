package com.example.shoppingrush

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.os.SystemClock
import androidx.core.content.ContextCompat

/** Collects recent foreground-only location fixes while a game is visible. */
class ScoreLocationTracker(private val context: Context) : LocationListener {
    private val manager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    private var latest: Location? = null

    @SuppressLint("MissingPermission")
    fun start() {
        stop()
        latest = null
        val fine = granted(Manifest.permission.ACCESS_FINE_LOCATION)
        val coarse = granted(Manifest.permission.ACCESS_COARSE_LOCATION)
        if (!fine && !coarse) return
        val providers = mutableListOf(LocationManager.NETWORK_PROVIDER)
        if (fine) providers.add(LocationManager.GPS_PROVIDER)
        providers.forEach { provider ->
            runCatching {
                if (manager.isProviderEnabled(provider)) {
                    manager.getLastKnownLocation(provider)?.let(::onLocationChanged)
                    manager.requestLocationUpdates(provider, 2_000L, 0f, this)
                }
            }
        }
    }

    private fun granted(permission: String) =
        ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED

    override fun onLocationChanged(location: Location) {
        if (latest == null || location.elapsedRealtimeNanos >= latest!!.elapsedRealtimeNanos) {
            latest = Location(location)
        }
    }

    @Deprecated("Required for compatibility with older Android versions")
    override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) = Unit
    override fun onProviderEnabled(provider: String) = Unit
    override fun onProviderDisabled(provider: String) = Unit

    fun recentLocation(): Location? = latest?.takeIf {
        val age = SystemClock.elapsedRealtimeNanos() - it.elapsedRealtimeNanos
        age in 0L..120_000_000_000L
    }

    fun stop() {
        runCatching { manager.removeUpdates(this) }
    }
}
