package com.example.ceynest

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.ceynest.databinding.ActivityOnboardingBinding
import com.example.ceynest.onboarding.screens.OnboardingSc1Fragment
import com.example.ceynest.onboarding.screens.OnboardingSc2Fragment
import com.example.ceynest.onboarding.screens.OnboardingSc3Fragment

class OnboardingActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOnboardingBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOnboardingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val fragments = listOf(
            OnboardingSc1Fragment(),
            OnboardingSc2Fragment(),
            OnboardingSc3Fragment()
        )

        val adapter = OnboardingPagerAdapter(this, fragments)
        binding.viewPager.adapter = adapter
    }
}
