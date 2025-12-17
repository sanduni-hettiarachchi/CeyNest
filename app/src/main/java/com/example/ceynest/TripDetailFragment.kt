package com.example.ceynest

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import androidx.fragment.app.Fragment
import com.example.ceynest.ceynest.TripTabFragment

class TripDetailFragment : Fragment() {

    @SuppressLint("MissingInflatedId")
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_trip_detail, container, false)

        // ✅ Navigate to TripTabFragment when image clicked
        val imgTrip = view.findViewById<ImageView>(R.id.imgTrip)
        imgTrip?.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, TripTabFragment())
                .addToBackStack(null)
                .commit()
        }

        val btnBack = view.findViewById<ImageButton>(R.id.btnBackTripDetail)
        btnBack?.setOnClickListener {
            parentFragmentManager.popBackStack()
        }


        return view
    }
}
