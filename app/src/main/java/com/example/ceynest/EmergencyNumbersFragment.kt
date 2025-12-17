package com.example.ceynest

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.ImageButton
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity

class EmergencyNumbersActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_emergency_numbers)

        val backButton = findViewById<ImageButton>(R.id.btnBackSafety)
        backButton?.setOnClickListener {
            finish() // ✅ return to EmergencyFragment
        }

        // Make emergency numbers clickable to dial
        val policeLayout = findViewById<LinearLayout>(R.id.layout_police)
        policeLayout?.setOnClickListener {
            dialEmergencyNumber("119")
        }

        val ambulanceLayout = findViewById<LinearLayout>(R.id.layout_ambulance)
        ambulanceLayout?.setOnClickListener {
            dialEmergencyNumber("1190")
        }
    }

    private fun dialEmergencyNumber(number: String) {
        try {
            val intent = Intent(Intent.ACTION_DIAL).apply {
                data = Uri.parse("tel:$number")
            }
            if (intent.resolveActivity(packageManager) != null) {
                startActivity(intent)
            }
        } catch (e: Exception) {
            // Handle case where dialer app is not available
            e.printStackTrace()
        }
    }
}
