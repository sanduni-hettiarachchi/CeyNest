package com.example.ceynest

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions

class MapFragment : Fragment(), OnMapReadyCallback {
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private var googleMap: GoogleMap? = null
    private var currentLocation: Location? = null
    private val REQUEST_LOCATION_PERMISSION = 1001

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = try {
            inflater.inflate(R.layout.fragment_map, container, false)
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }
        
        try {
            if (isAdded) {
                fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity())
                
                // Setup map
                try {
                    val mapFragment = childFragmentManager.findFragmentById(R.id.mapFragment) as? SupportMapFragment
                    mapFragment?.getMapAsync(this)
                } catch (e: Exception) {
                    e.printStackTrace()
                    val mapFragment = childFragmentManager.findFragmentById(R.id.mapFragment)
                    mapFragment?.view?.visibility = View.GONE
                }
                
                // Request location permission
                requestLocationPermission()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        
        return view
    }

    override fun onMapReady(map: GoogleMap) {
        try {
            if (!isAdded) return
            googleMap = map
            
            // Enable zoom controls
            googleMap?.uiSettings?.isZoomControlsEnabled = true
            googleMap?.uiSettings?.isMyLocationButtonEnabled = true
            
            // Request location permission for map
            if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {
                try {
                    googleMap?.isMyLocationEnabled = true
                    getCurrentLocationAndShowNearbyPlaces()
                } catch (e: SecurityException) {
                    e.printStackTrace()
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun requestLocationPermission() {
        try {
            if (!isAdded) return
            if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(
                    requireActivity(),
                    arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                    REQUEST_LOCATION_PERMISSION
                )
            } else {
                getCurrentLocationAndShowNearbyPlaces()
            }
        } catch (e: Exception) {
            e.printStackTrace()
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
                getCurrentLocationAndShowNearbyPlaces()
                googleMap?.let {
                    if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION)
                        == PackageManager.PERMISSION_GRANTED) {
                        try {
                            it.isMyLocationEnabled = true
                        } catch (e: SecurityException) {
                            e.printStackTrace()
                        }
                    }
                }
            } else {
                Toast.makeText(requireContext(), "Location permission denied. Cannot show nearby places.", Toast.LENGTH_SHORT).show()
                view?.findViewById<TextView>(R.id.locationName)?.text = "Location unavailable"
            }
        }
    }

    private fun getCurrentLocationAndShowNearbyPlaces() {
        try {
            if (!isAdded) return
            LocationHelper.getCurrentLocation(requireContext(), fusedLocationClient) { location ->
                try {
                    if (!isAdded) return@getCurrentLocation
                    currentLocation = location
                    if (location != null) {
                        val currentLatLng = LatLng(location.latitude, location.longitude)
                        
                        // Update location text
                        view?.findViewById<TextView>(R.id.locationName)?.text = 
                            "Your Location: ${String.format("%.4f", location.latitude)}, ${String.format("%.4f", location.longitude)}"
                        
                        // Move camera to current location
                        googleMap?.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLatLng, 10f))
                        
                        // Add current location marker
                        googleMap?.addMarker(MarkerOptions().position(currentLatLng).title("Your Location"))
                        
                        // Show nearby travel places
                        showNearbyTravelPlaces(location)
                    } else {
                        view?.findViewById<TextView>(R.id.locationName)?.text = "Location unavailable"
                        if (isAdded) {
                            Toast.makeText(requireContext(), "Could not get your location. Please enable location services.", Toast.LENGTH_LONG).show()
                        }
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun showNearbyTravelPlaces(userLocation: Location) {
        try {
            if (!isAdded) return
            val places = TravelPlaces.getAllPlaces()
            
            // Calculate distances and sort
            val placesWithDistance = places.map { place ->
                val distance = LocationHelper.calculateDistance(
                    userLocation.latitude,
                    userLocation.longitude,
                    place.location.latitude,
                    place.location.longitude
                )
                Pair(place, distance)
            }.sortedBy { it.second } // Sort by distance
            
            // Show title
            view?.findViewById<TextView>(R.id.nearbyPlacesTitle)?.visibility = View.VISIBLE
            val container = view?.findViewById<LinearLayout>(R.id.nearbyPlacesContainer)
            container?.visibility = View.VISIBLE
            container?.removeAllViews()
            
            // Add markers to map and create list items
            placesWithDistance.forEach { (place, distance) ->
                try {
                    // Add marker on map
                    googleMap?.addMarker(
                        MarkerOptions()
                            .position(place.location)
                            .title(place.name)
                            .snippet("${LocationHelper.formatDistance(distance)} away")
                    )
                    
                    // Create list item
                    if (isAdded) {
                        val placeView = LayoutInflater.from(requireContext()).inflate(
                            android.R.layout.simple_list_item_2,
                            container,
                            false
                        )
                        
                        val text1 = placeView.findViewById<TextView>(android.R.id.text1)
                        val text2 = placeView.findViewById<TextView>(android.R.id.text2)
                        
                        text1.text = place.name
                        text2.text = "${LocationHelper.formatDistance(distance)} away - ${place.description}"
                        
                        // Make clickable
                        placeView.setOnClickListener {
                            try {
                                if (isAdded) {
                                    startActivity(Intent(requireContext(), place.activityClass))
                                }
                            } catch (e: Exception) {
                                e.printStackTrace()
                            }
                        }
                        
                        container?.addView(placeView)
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
            
            // Zoom to show all markers
            if (placesWithDistance.isNotEmpty()) {
                val bounds = com.google.android.gms.maps.model.LatLngBounds.Builder()
                bounds.include(LatLng(userLocation.latitude, userLocation.longitude))
                placesWithDistance.forEach { (place, _) ->
                    bounds.include(place.location)
                }
                try {
                    googleMap?.animateCamera(CameraUpdateFactory.newLatLngBounds(bounds.build(), 200))
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
