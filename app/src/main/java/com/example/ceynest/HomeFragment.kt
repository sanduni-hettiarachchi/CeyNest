package com.example.ceynest

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment

class HomeFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_home, container, false)

        // ✅ Card views
        val sigiriyaCard = view.findViewById<View>(R.id.sigiriya_card)
        val galleCard = view.findViewById<View>(R.id.gallefort_card)
        val nineArchesCard = view.findViewById<View>(R.id.ninearches_card)

        // ✅ TextViews (card titles)
        val sigiriyaText = sigiriyaCard?.findViewById<TextView>(R.id.card_title_sigiriya)
        val galleText = galleCard?.findViewById<TextView>(R.id.card_title_galle)
        val nineArchesText = nineArchesCard?.findViewById<TextView>(R.id.card_title_ninearches)

        // ✅ Set titles (same as in XML, but now dynamic)
        sigiriyaText?.text = "Sigiriya Rock"
        galleText?.text = "Galle Fort"
        nineArchesText?.text = "Nine Arches Bridge"

        // ✅ Add click listeners
        sigiriyaCard?.setOnClickListener {
            try {
            startActivity(Intent(requireContext(), SigiriyaActivity::class.java))
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        galleCard?.setOnClickListener {
            try {
            startActivity(Intent(requireContext(), GalleFortActivity::class.java))
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        nineArchesCard?.setOnClickListener {
            try {
            startActivity(Intent(requireContext(), NineArchesActivity::class.java))
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        return view
    }
}
