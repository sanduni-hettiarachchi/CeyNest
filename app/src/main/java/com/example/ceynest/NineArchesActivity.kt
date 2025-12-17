package com.example.ceynest

import android.Manifest
import android.content.pm.PackageManager
import android.location.Location
import android.os.Bundle
import android.view.MenuItem
import android.view.View
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions

class NineArchesActivity : AppCompatActivity(), OnMapReadyCallback {
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private var googleMap: GoogleMap? = null
    private val nineArchesLocation = LatLng(6.8636, 81.0444) // Nine Arches Bridge coordinates (Ella)
    private val REQUEST_LOCATION_PERMISSION = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_ninearches)

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Nine Arches Bridge"

        // Handle back button if exists
        val btnBackHome = findViewById<ImageButton>(R.id.btnBackHome)
        btnBackHome?.setOnClickListener {
            finish()
        }

        // Setup map (only if API key is configured)
        try {
            val mapFragment = supportFragmentManager.findFragmentById(R.id.nineArchesMapFragment) as? SupportMapFragment
            if (mapFragment != null) {
                try {
                    mapFragment.getMapAsync(this)
                } catch (e: Exception) {
                    // If Maps API key is not set, hide the map fragment
                    e.printStackTrace()
                    mapFragment.view?.visibility = View.GONE
                }
            }
        } catch (e: Exception) {
            // If Maps API key is not set, hide the map fragment
            e.printStackTrace()
            val mapFragment = supportFragmentManager.findFragmentById(R.id.nineArchesMapFragment)
            mapFragment?.view?.visibility = View.GONE
        }

        // Request location permission and calculate distance
        requestLocationPermission()
    }

    override fun onMapReady(map: GoogleMap) {
        try {
            googleMap = map
            
            // Add marker for Nine Arches Bridge
            googleMap?.addMarker(MarkerOptions().position(nineArchesLocation).title("Nine Arches Bridge"))
            googleMap?.moveCamera(CameraUpdateFactory.newLatLngZoom(nineArchesLocation, 15f))
            
            // Enable zoom controls
            googleMap?.uiSettings?.isZoomControlsEnabled = true
            googleMap?.uiSettings?.isMyLocationButtonEnabled = true
            
            // Request location permission for map
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {
                try {
                    googleMap?.isMyLocationEnabled = true
                } catch (e: SecurityException) {
                    e.printStackTrace()
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            // Map will still show but may not have all features
        }
    }

    private fun requestLocationPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
            != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                REQUEST_LOCATION_PERMISSION
            )
        } else {
            calculateAndDisplayDistance()
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_LOCATION_PERMISSION) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                calculateAndDisplayDistance()
                googleMap?.let {
                    if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                        == PackageManager.PERMISSION_GRANTED) {
                        try {
                            it.isMyLocationEnabled = true
                        } catch (e: SecurityException) {
                            e.printStackTrace()
                        }
                    }
                }
            } else {
                Toast.makeText(this, "Location permission denied. Distance cannot be calculated.", Toast.LENGTH_SHORT).show()
                findViewById<TextView>(R.id.tvDistance)?.text = "Location unavailable"
            }
        }
    }

    private fun calculateAndDisplayDistance() {
        LocationHelper.getCurrentLocation(this, fusedLocationClient) { location ->
            val distanceTextView = findViewById<TextView>(R.id.tvDistance)
            if (location != null) {
                val distance = LocationHelper.calculateDistance(
                    location.latitude,
                    location.longitude,
                    nineArchesLocation.latitude,
                    nineArchesLocation.longitude
                )
                distanceTextView?.text = LocationHelper.formatDistance(distance) + " away"
                
                // Add current location marker on map
                googleMap?.let {
                    try {
                        val currentLocation = LatLng(location.latitude, location.longitude)
                        it.addMarker(MarkerOptions().position(currentLocation).title("Your Location"))
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            } else {
                distanceTextView?.text = "Location unavailable"
            }
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                finish()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
