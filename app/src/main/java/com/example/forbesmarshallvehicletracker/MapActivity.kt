package com.example.forbesmarshallvehicletracker

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import org.osmdroid.api.IMapController
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.ItemizedIconOverlay
import org.osmdroid.views.overlay.OverlayItem
import org.osmdroid.views.overlay.Polyline
import android.graphics.Color

class MapActivity : AppCompatActivity() {

    private lateinit var mapView: MapView
    private lateinit var mapController: IMapController
    private val LOCATION_REQUEST_CODE = 2001
    private var destLatLng: GeoPoint? = null
    private var destName: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize OSMDroid before setContentView
        Configuration.getInstance().load(this, getSharedPreferences("osmdroid", 0))

        setContentView(R.layout.activity_map)

        // Get destination from intent
        val destLat = intent?.getDoubleExtra("dest_lat", 0.0) ?: 0.0
        val destLng = intent?.getDoubleExtra("dest_lng", 0.0) ?: 0.0
        destName = intent?.getStringExtra("dest_name") ?: "Destination"

        if (destLat != 0.0 && destLng != 0.0) {
            destLatLng = GeoPoint(destLat, destLng)
        }

        // Display destination info
        val txt = findViewById<TextView>(R.id.map_destination)
        txt.text = getString(R.string.destination_format, destName)

        // Initialize map
        mapView = findViewById(R.id.map_view)
        mapView.setTileSource(TileSourceFactory.MAPNIK)
        mapView.setMultiTouchControls(true)
        mapController = mapView.controller
        mapController.setZoom(15.0)

        // Request permission and show map
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
            != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                LOCATION_REQUEST_CODE
            )
        } else {
            showMapWithRoute()
        }
    }

    private fun showMapWithRoute() {
        val fused = LocationServices.getFusedLocationProviderClient(this)
        try {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {
                fused.lastLocation.addOnSuccessListener { location ->
                    if (location != null && destLatLng != null) {
                        val currentGeoPoint = GeoPoint(location.latitude, location.longitude)

                        // Create overlay items (markers)
                        val items = arrayListOf<OverlayItem>()
                        items.add(OverlayItem("📍 You", "Current Location", currentGeoPoint))
                        items.add(OverlayItem("🎯 $destName", "Destination", destLatLng!!))

                        // Add markers to map
                        val overlay = ItemizedIconOverlay(items, object : ItemizedIconOverlay.OnItemGestureListener<OverlayItem> {
                            override fun onItemSingleTapUp(index: Int, item: OverlayItem?): Boolean = true
                            override fun onItemLongPress(index: Int, item: OverlayItem?): Boolean = true
                        }, this)
                        mapView.overlays.add(overlay)

                        // Draw route polyline
                        val polyline = Polyline()
                        polyline.addPoint(currentGeoPoint)
                        polyline.addPoint(destLatLng!!)
                        polyline.outlinePaint.color = Color.BLUE
                        polyline.outlinePaint.strokeWidth = 5f
                        mapView.overlays.add(polyline)

                        // Center map between both points
                        val centerLat = (currentGeoPoint.latitude + destLatLng!!.latitude) / 2
                        val centerLng = (currentGeoPoint.longitude + destLatLng!!.longitude) / 2
                        val centerPoint = GeoPoint(centerLat, centerLng)
                        mapController.setCenter(centerPoint)
                        mapController.setZoom(13.0)

                        // Refresh map
                        mapView.invalidate()

                        Toast.makeText(this, "Map loaded successfully!", Toast.LENGTH_SHORT).show()
                    } else if (destLatLng != null) {
                        // No current location, center on destination
                        mapController.setCenter(destLatLng)
                        mapController.setZoom(15.0)

                        val item = OverlayItem("🎯 $destName", "Destination", destLatLng!!)
                        val overlay = ItemizedIconOverlay(arrayListOf(item), object : ItemizedIconOverlay.OnItemGestureListener<OverlayItem> {
                            override fun onItemSingleTapUp(index: Int, item: OverlayItem?): Boolean = true
                            override fun onItemLongPress(index: Int, item: OverlayItem?): Boolean = true
                        }, this)
                        mapView.overlays.add(overlay)
                        mapView.invalidate()

                        Toast.makeText(this, "Could not get current location, showing destination only", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(this, "Destination not found", Toast.LENGTH_SHORT).show()
                    }
                }.addOnFailureListener {
                    Toast.makeText(this, "Error getting location: ${it.message}", Toast.LENGTH_SHORT).show()
                }
            }
        } catch (e: Exception) {
            Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == LOCATION_REQUEST_CODE && grantResults.isNotEmpty()) {
            if (grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                showMapWithRoute()
            } else {
                Toast.makeText(this, "Location permission required", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        mapView.onResume()
    }

    override fun onPause() {
        mapView.onPause()
        super.onPause()
    }
}
