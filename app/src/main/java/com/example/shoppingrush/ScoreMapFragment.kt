package com.example.shoppingrush

import android.content.pm.PackageManager
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.core.view.doOnLayout
import androidx.fragment.app.Fragment
import com.google.android.gms.common.ConnectionResult
import com.google.android.gms.common.GoogleApiAvailability
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.android.gms.maps.model.Marker
import com.google.android.gms.maps.model.MarkerOptions
import java.util.Locale

/** The map shows every stored location; tapping a score moves the camera to its marker. */
class ScoreMapFragment : Fragment(R.layout.fragment_score_map) {
    private var googleMap: GoogleMap? = null
    private var status: TextView? = null
    private var scores: List<HighScore> = emptyList()
    private val markers = mutableMapOf<Int, Marker>()
    private var selectedIndex = -1
    private var lastValidIndex = -1
    private var mapUnavailable = false

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        status = view.findViewById(R.id.map_status)
        scores = ScoreStore(requireContext()).load()
        selectedIndex = savedInstanceState?.getInt("selectedIndex", -1) ?: selectedIndex
        lastValidIndex = savedInstanceState?.getInt("lastValidIndex", -1) ?: lastValidIndex
        val container = view.findViewById<View>(R.id.map_container)

        // Without a key or Play services, keep the score list usable.
        val appInfo = requireContext().packageManager.getApplicationInfo(
            requireContext().packageName, PackageManager.GET_META_DATA
        )
        val key = appInfo.metaData?.getString("com.google.android.geo.API_KEY")
        val error = when {
            key.isNullOrBlank() || key == "DEFAULT_API_KEY" -> R.string.map_key_missing
            GoogleApiAvailability.getInstance().isGooglePlayServicesAvailable(requireContext()) !=
                ConnectionResult.SUCCESS -> R.string.map_services_missing
            else -> null
        }
        mapUnavailable = error != null
        if (error != null) {
            container.visibility = View.GONE
            status?.setText(error)
            return
        }

        updateStatus()
        val mapFragment = childFragmentManager.findFragmentById(R.id.map_container) as? SupportMapFragment
            ?: SupportMapFragment.newInstance().also {
                childFragmentManager.beginTransaction().replace(R.id.map_container, it).commitNow()
            }
        mapFragment.getMapAsync { map ->
            // Ignore callbacks for an old, destroyed fragment view.
            if (this.view !== view) return@getMapAsync
            googleMap = map
            map.clear()
            markers.clear()
            scores.forEachIndexed { index, score ->
                position(score)?.let { point ->
                    map.addMarker(MarkerOptions().position(point)
                        .title(getString(R.string.marker_title, index + 1, score.score)))
                        ?.let { markers[index] = it }
                }
            }

            // A score may already have been tapped before Google Maps finished loading.
            if (lastValidIndex in markers) {
                focusScore(lastValidIndex, animate = false)
            } else {
                container.doOnLayout {
                    if (this.view === view && lastValidIndex !in markers) showAllScores(map, it)
                }
            }
        }
    }

    fun showScore(index: Int) {
        selectedIndex = index
        if (position(scores.getOrNull(index)) != null) {
            lastValidIndex = index
            focusScore(index, animate = true)
        }
        // A score without location does not move the map or erase the existing markers.
        updateStatus()
    }

    private fun position(score: HighScore?): LatLng? =
        if (score?.hasLocation == true) LatLng(score.latitude!!, score.longitude!!) else null

    private fun focusScore(index: Int, animate: Boolean) {
        val map = googleMap ?: return
        val marker = markers[index] ?: return
        val update = CameraUpdateFactory.newLatLngZoom(marker.position, 15f)
        if (animate) map.animateCamera(update) else map.moveCamera(update)
        marker.showInfoWindow()
    }

    private fun showAllScores(map: GoogleMap, container: View) {
        val positions = markers.values.map { it.position }.distinct()
        if (positions.isEmpty()) return
        if (positions.size == 1) {
            map.moveCamera(CameraUpdateFactory.newLatLngZoom(positions.first(), 15f))
            return
        }
        val bounds = LatLngBounds.builder().apply { positions.forEach { include(it) } }.build()
        val padding = (24 * resources.displayMetrics.density).toInt()
            .coerceAtMost((minOf(container.width, container.height) / 4).coerceAtLeast(0))
        if (container.width > 0 && container.height > 0) {
            map.moveCamera(CameraUpdateFactory.newLatLngBounds(
                bounds, container.width, container.height, padding
            ))
        }
    }

    private fun updateStatus() {
        if (mapUnavailable) return
        val score = scores.getOrNull(selectedIndex)
        val point = position(score)
        status?.text = when {
            point != null -> getString(R.string.map_coordinates,
                String.format(Locale.US, "%.5f, %.5f", point.latitude, point.longitude))
            score != null -> getString(R.string.map_no_location)
            scores.none { it.hasLocation } -> getString(R.string.map_no_scores)
            else -> getString(R.string.map_select)
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putInt("selectedIndex", selectedIndex)
        outState.putInt("lastValidIndex", lastValidIndex)
        super.onSaveInstanceState(outState)
    }

    override fun onDestroyView() {
        googleMap = null
        markers.clear()
        status = null
        super.onDestroyView()
    }
}
