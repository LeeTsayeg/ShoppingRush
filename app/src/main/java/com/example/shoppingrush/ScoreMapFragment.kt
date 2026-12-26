package com.example.shoppingrush

import android.annotation.SuppressLint
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.TextView
import androidx.fragment.app.Fragment
import java.util.Locale

/**
 * An actual interactive OpenStreetMap embed. No API key required.
 * Only the user's selected saved location is sent to the map provider.
 */
class ScoreMapFragment : Fragment(R.layout.fragment_score_map) {
    private var map: WebView? = null
    private var status: TextView? = null
    private var latitude: Double? = null
    private var longitude: Double? = null
    private var selectionMade = false

    @SuppressLint("SetJavaScriptEnabled")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        status = view.findViewById(R.id.map_status)
        map = view.findViewById<WebView>(R.id.map_webview).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.allowFileAccess = false
            settings.allowContentAccess = false
            settings.setGeolocationEnabled(false)
            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                    val uri = request.url
                    return uri.scheme != "https" ||
                        (uri.host != "www.openstreetmap.org" && uri.host != "openstreetmap.org")
                }

                override fun onReceivedError(view: WebView, request: WebResourceRequest, error: WebResourceError) {
                    if (request.isForMainFrame && request.url.scheme == "https") showMapError()
                }

                override fun onReceivedHttpError(view: WebView, request: WebResourceRequest, errorResponse: WebResourceResponse) {
                    if (request.isForMainFrame && request.url.scheme == "https") showMapError()
                }
            }
        }
        if (savedInstanceState != null) {
            selectionMade = savedInstanceState.getBoolean("selected")
            if (savedInstanceState.containsKey("lat")) {
                latitude = savedInstanceState.getDouble("lat")
                longitude = savedInstanceState.getDouble("lon")
            }
        }
        render()
    }

    fun showScore(score: HighScore?) {
        selectionMade = score != null
        latitude = if (score?.hasLocation == true) score.latitude else null
        longitude = if (score?.hasLocation == true) score.longitude else null
        render()
    }

    private fun render() {
        val webView = map ?: return
        val lat = latitude
        val lon = longitude
        if (lat == null || lon == null) {
            webView.stopLoading()
            webView.loadUrl("about:blank")
            webView.visibility = View.GONE
            status?.text = getString(if (selectionMade) R.string.map_no_location else R.string.map_select)
            return
        }

        // OSM uses Web Mercator; bound the viewport to its supported extent.
        val centerLat = lat.coerceIn(-85.0, 85.0)
        val south = (centerLat - 0.015).coerceAtLeast(-85.05)
        val north = (centerLat + 0.015).coerceAtMost(85.05)
        val west = (lon - 0.02).coerceAtLeast(-180.0)
        val east = (lon + 0.02).coerceAtMost(180.0)
        val url = Uri.parse("https://www.openstreetmap.org/export/embed.html").buildUpon()
            .appendQueryParameter("bbox", "$west,$south,$east,$north")
            .appendQueryParameter("layer", "mapnik")
            .appendQueryParameter("marker", "$centerLat,$lon")
            .build()
        status?.text = getString(R.string.map_coordinates, coordinates(lat, lon))
        webView.visibility = View.VISIBLE
        webView.loadUrl(url.toString())
    }

    private fun showMapError() {
        val lat = latitude ?: return
        val lon = longitude ?: return
        status?.text = getString(R.string.map_error, coordinates(lat, lon))
    }

    private fun coordinates(lat: Double, lon: Double) = String.format(Locale.US, "%.5f, %.5f", lat, lon)

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putBoolean("selected", selectionMade)
        latitude?.let { outState.putDouble("lat", it) }
        longitude?.let { outState.putDouble("lon", it) }
        super.onSaveInstanceState(outState)
    }

    override fun onDestroyView() {
        map?.let {
            it.stopLoading()
            (it.parent as? ViewGroup)?.removeView(it)
            it.destroy()
        }
        map = null
        status = null
        super.onDestroyView()
    }
}
