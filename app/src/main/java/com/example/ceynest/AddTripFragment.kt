package com.example.ceynest

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.prolificinteractive.materialcalendarview.MaterialCalendarView
import com.prolificinteractive.materialcalendarview.CalendarDay
import java.util.Calendar
import java.util.Date

class AddTripFragment : Fragment() {
    private var selectedStartDate: Date? = null
    private var selectedEndDate: Date? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_add_trip, container, false)

        val btnSaveTrip = view.findViewById<Button>(R.id.btnSaveTrip)
        val calendarView = view.findViewById<MaterialCalendarView>(R.id.calendarView)
        val etTourAbout = view.findViewById<EditText>(R.id.etTourAbout)
        val etLocations = view.findViewById<EditText>(R.id.etLocations)
        val etRemarks = view.findViewById<EditText>(R.id.etRemarks)

        // Handle calendar date selection
        // MaterialCalendarView uses CalendarDay objects
        calendarView?.setOnDateChangedListener { widget, date, selected ->
            if (selected) {
                val calendar = Calendar.getInstance()
                // CalendarDay month is 0-indexed (0-11), Calendar expects 0-indexed too
                calendar.set(Calendar.YEAR, date.year)
                calendar.set(Calendar.MONTH, date.month)
                calendar.set(Calendar.DAY_OF_MONTH, date.day)
                calendar.set(Calendar.HOUR_OF_DAY, 0)
                calendar.set(Calendar.MINUTE, 0)
                calendar.set(Calendar.SECOND, 0)
                calendar.set(Calendar.MILLISECOND, 0)
                val selectedDate = calendar.time
                
                // If no start date selected, set it
                if (selectedStartDate == null) {
                    selectedStartDate = selectedDate
                    selectedEndDate = selectedDate
                } else {
                    // If start date exists, set end date
                    selectedEndDate = selectedDate
                }
            }
        }

        // Save trip to Firestore
        btnSaveTrip?.setOnClickListener {
            val currentUser = FirebaseAuthHelper.getCurrentUser()
            if (currentUser == null) {
                Toast.makeText(requireContext(), "Please sign in to save trips", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val tourAbout = etTourAbout?.text?.toString()?.trim() ?: ""
            val locations = etLocations?.text?.toString()?.trim() ?: ""
            val remarks = etRemarks?.text?.toString()?.trim() ?: ""

            // Validation
            if (tourAbout.isEmpty()) {
                Toast.makeText(requireContext(), "Please enter tour description", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (locations.isEmpty()) {
                Toast.makeText(requireContext(), "Please enter locations", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (selectedStartDate == null) {
                Toast.makeText(requireContext(), "Please select dates", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Create trip object
            val trip = Trip(
                id = "", // New trip, so empty ID
                location = locations,
                startDate = selectedStartDate,
                endDate = selectedEndDate,
                userId = currentUser.uid,
                tourAbout = tourAbout,
                locations = locations,
                remarks = remarks
            )

            // Save to Firestore
            FirestoreHelper.saveTrip(
                trip = trip,
                onSuccess = { tripId ->
                    Toast.makeText(requireContext(), "Trip saved successfully!", Toast.LENGTH_SHORT).show()
                    
                    // Navigate to TripDetailFragment
                    parentFragmentManager.beginTransaction()
                        .replace(R.id.fragmentContainer, TripDetailFragment())
                        .addToBackStack(null)
                        .commit()
                },
                onError = { error ->
                    Toast.makeText(requireContext(), "Failed to save trip: $error", Toast.LENGTH_SHORT).show()
                }
            )
        }

        return view
    }
}
