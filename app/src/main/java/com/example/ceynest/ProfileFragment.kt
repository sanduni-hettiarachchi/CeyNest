package com.example.ceynest

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.fragment.app.Fragment
import androidx.fragment.app.commit

class ProfileFragment : Fragment() {
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_profile, container, false)

        val btnAddTrip = view.findViewById<Button>(R.id.btnAddTrip)
        btnAddTrip?.setOnClickListener {
            parentFragmentManager.commit {
                replace(R.id.fragmentContainer, AddTripFragment())
                addToBackStack(null)
            }
        }

        return view
    }
}
