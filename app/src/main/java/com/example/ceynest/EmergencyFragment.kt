package com.example.ceynest

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment

class EmergencyFragment : Fragment() {
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_emergency, container, false)

        // Tabs
        val checklistTab = view.findViewById<View>(R.id.tab_emergency_checklist)
        val guideTab = view.findViewById<View>(R.id.tab_firstaid_guide)
        val numbersTab = view.findViewById<View>(R.id.tab_emergency_numbers)

        // Open respective Activities
        checklistTab?.setOnClickListener {
            try {
            startActivity(Intent(requireContext(), EmergencyChecklistActivity::class.java))
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        guideTab?.setOnClickListener {
            try {
            startActivity(Intent(requireContext(), FirstAidGuideActivity::class.java))
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        numbersTab?.setOnClickListener {
            try {
            startActivity(Intent(requireContext(), EmergencyNumbersActivity::class.java))
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        return view
    }
}
