package com.example.ceynest

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity

class LaunchingActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
        setContentView(R.layout.activity_launching_screen) // splash layout

        Handler(Looper.getMainLooper()).postDelayed({
                try {
            startActivity(Intent(this, OnboardingActivity::class.java))
            finish()
                } catch (e: Exception) {
                    e.printStackTrace()
                    // If OnboardingActivity fails, try HomeActivity
                    try {
                        startActivity(Intent(this, HomeActivity::class.java))
                        finish()
                    } catch (e2: Exception) {
                        e2.printStackTrace()
                    }
                }
        }, 2000) // 2 sec splash
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
