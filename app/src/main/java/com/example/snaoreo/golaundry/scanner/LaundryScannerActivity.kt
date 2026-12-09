package com.example.snaoreo.golaundry.scanner

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.snaoreo.databinding.ActivityLaundryScannerBinding
import com.google.android.material.tabs.TabLayoutMediator

class LaundryScannerActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLaundryScannerBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLaundryScannerBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBackScanner.setOnClickListener {
            finish()
        }

        val adapter = LaundryScannerAdapter(this)
        binding.viewPagerScanner.adapter = adapter

        TabLayoutMediator(binding.tabLayoutScanner, binding.viewPagerScanner) { tab, position ->
            tab.text = when (position) {
                0 -> "Foto Cucian"
                1 -> "QR Nota"
                else -> "Scan QR"
            }
        }.attach()
    }
}