package com.example.ceynest

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.fragment.app.Fragment
import com.example.ceynest.ceynest.TripTabFragment

class TripDetailsActivityFragment : Fragment() {
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_trip_detail, container, false)

        val imgTrip = view.findViewById<ImageView>(R.id.imgTrip)
        imgTrip?.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, TripTabFragment()) // ✅ navigate to tabs page
                .addToBackStack(null)
                .commit()
        }

        return view
    }
}
