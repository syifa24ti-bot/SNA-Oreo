package com.example.snaoreo.golaundry

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.snaoreo.R
import com.example.snaoreo.golaundry.onboarding.OnboardingActivity
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class SplashScreenActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportActionBar?.hide()
        setContentView(R.layout.activity_splash_screen)

        lifecycleScope.launch {
            delay(2000)

            val sharedPref = getSharedPreferences("laundry_pref", MODE_PRIVATE)
            val isLogin = sharedPref.getBoolean("isLogin", false)

            if (isLogin) {
                startActivity(Intent(this@SplashScreenActivity, GoMainActivity::class.java))
            } else {
                // Jika belum login, arahkan ke On-Boarding Screen terlebih dahulu
                startActivity(Intent(this@SplashScreenActivity, OnboardingActivity::class.java))
            }

            finish()
        }
    }
}