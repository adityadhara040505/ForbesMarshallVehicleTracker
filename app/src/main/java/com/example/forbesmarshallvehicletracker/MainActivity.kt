package com.example.forbesmarshallvehicletracker

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Button
import android.widget.Spinner
import android.widget.ArrayAdapter
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.gms.maps.model.LatLng

class MainActivity : AppCompatActivity() {

    private val LOCATION_REQUEST_CODE = 1001
    private var selectedDestination: Destination? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // UI references
        val btnStartStop = findViewById<Button>(R.id.btn_start_stop)
        val btnOpenMap = findViewById<Button>(R.id.btn_open_map)
        val spinnerDestination = findViewById<Spinner>(R.id.spinner_destination)

        // Setup destination dropdown
        val destinations = DestinationsData.puneDestinations
        val destinationNames = destinations.map { it.name }
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, destinationNames)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerDestination.adapter = adapter

        spinnerDestination.setOnItemSelectedListener(object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: android.view.View?, position: Int, id: Long) {
                selectedDestination = destinations[position]
                Toast.makeText(this@MainActivity, "Selected: ${selectedDestination?.name}", Toast.LENGTH_SHORT).show()
            }

            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {
                selectedDestination = null
            }
        })

        // Start/Stop toggle behavior
        var tracking = false
        btnStartStop.setOnClickListener {
            if (!tracking) {
                // Request location permission if not granted
                if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                    ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.ACCESS_FINE_LOCATION), LOCATION_REQUEST_CODE)
                    Toast.makeText(this, "Please allow location access", Toast.LENGTH_LONG).show()
                } else {
                    tracking = true
                    btnStartStop.text = "Stop Tracking 🛑"
                    Toast.makeText(this, "Tracking started", Toast.LENGTH_SHORT).show()
                }
            } else {
                tracking = false
                btnStartStop.text = "Start Tracking 🚗"
                Toast.makeText(this, "Tracking stopped", Toast.LENGTH_SHORT).show()
            }
        }

        // Open map activity
        btnOpenMap.setOnClickListener {
            if (selectedDestination == null) {
                Toast.makeText(this, "Please select a destination", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val intent = Intent(this, com.example.forbesmarshallvehicletracker.MapActivity::class.java)
            intent.putExtra("dest_lat", selectedDestination!!.latLng.latitude)
            intent.putExtra("dest_lng", selectedDestination!!.latLng.longitude)
            intent.putExtra("dest_name", selectedDestination!!.name)
            startActivity(intent)
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == LOCATION_REQUEST_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Location permission granted. Tap Start to begin tracking.", Toast.LENGTH_LONG).show()
            } else {
                Toast.makeText(this, "Location permission denied. App needs location to track.", Toast.LENGTH_LONG).show()
            }
        }
    }
}