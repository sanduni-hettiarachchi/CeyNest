package com.example.ceynest.onboarding.screens

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.fragment.app.Fragment
import com.example.ceynest.CreateAccountActivity
import com.example.ceynest.R

class OnboardingSc3Fragment : Fragment() {
    @SuppressLint("MissingInflatedId")
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_onboarding_sc3, container, false)

        val btnFinish = view.findViewById<Button>(R.id.btnFinish)
        btnFinish.setOnClickListener {
            startActivity(Intent(requireContext(), CreateAccountActivity::class.java))
            requireActivity().finish()
        }

        return view
    }
}
