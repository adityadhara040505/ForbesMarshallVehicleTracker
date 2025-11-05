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
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.gms.maps.model.PolylineOptions

class MapActivity : AppCompatActivity(), OnMapReadyCallback {

    private lateinit var googleMap: GoogleMap
    private val LOCATION_REQUEST_CODE = 2001
    private var destLatLng: LatLng? = null
    private var destName: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_map)

        // Get destination from intent
        val destLat = intent?.getDoubleExtra("dest_lat", 0.0) ?: 0.0
        val destLng = intent?.getDoubleExtra("dest_lng", 0.0) ?: 0.0
        destName = intent?.getStringExtra("dest_name") ?: "Destination"

        if (destLat != 0.0 && destLng != 0.0) {
            destLatLng = LatLng(destLat, destLng)
        }

        // Display destination info
        val txt = findViewById<TextView>(R.id.map_destination)
        txt.text = getString(R.string.destination_format, destName)

        // Get map fragment
        val mapFragment = supportFragmentManager.findFragmentById(R.id.map_fragment) as? SupportMapFragment
        if (mapFragment != null) {
            mapFragment.getMapAsync(this)
        } else {
            Toast.makeText(this, "Map fragment not found", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onMapReady(map: GoogleMap) {
        googleMap = map
        googleMap.mapType = GoogleMap.MAP_TYPE_NORMAL

        // Request location permission if needed
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
            != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                LOCATION_REQUEST_CODE
            )
            return
        }

        // Enable my location layer
        googleMap.isMyLocationEnabled = true
        googleMap.uiSettings.isMyLocationButtonEnabled = true

        // Get current location
        val fused = LocationServices.getFusedLocationProviderClient(this)
        fused.lastLocation.addOnSuccessListener { location ->
            if (location != null && destLatLng != null) {
                val currentLatLng = LatLng(location.latitude, location.longitude)

                // Add marker for current location
                googleMap.addMarker(
                    MarkerOptions()
                        .position(currentLatLng)
                        .title("📍 You are here")
                        .snippet("Current Location")
                )

                // Add marker for destination
                googleMap.addMarker(
                    MarkerOptions()
                        .position(destLatLng!!)
                        .title("🎯 $destName")
                        .snippet("Your destination")
                )

                // Draw polyline between current and destination
                val polylineOptions = PolylineOptions()
                    .add(currentLatLng)
                    .add(destLatLng!!)
                    .color(android.graphics.Color.BLUE)
                    .width(5f)
                    .geodesic(true)

                googleMap.addPolyline(polylineOptions)

                // Zoom to show both markers with padding
                val bounds = com.google.android.gms.maps.model.LatLngBounds.builder()
                    .include(currentLatLng)
                    .include(destLatLng!!)
                    .build()

                googleMap.animateCamera(CameraUpdateFactory.newLatLngBounds(bounds, 150))
            } else if (destLatLng != null) {
                // No current location, just center on destination
                googleMap.addMarker(
                    MarkerOptions()
                        .position(destLatLng!!)
                        .title("🎯 $destName")
                )
                googleMap.animateCamera(CameraUpdateFactory.newLatLngZoom(destLatLng!!, 15f))
                Toast.makeText(this, "Could not get current location", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Destination not found", Toast.LENGTH_SHORT).show()
            }
        }.addOnFailureListener { ex ->
            Toast.makeText(this, "Error getting location: ${ex.message}", Toast.LENGTH_SHORT).show()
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
                // Permission granted, refresh the map
                if (::googleMap.isInitialized) {
                    onMapReady(googleMap)
                }
            } else {
                Toast.makeText(this, "Location permission required to show map", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
