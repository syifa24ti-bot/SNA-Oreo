package com.example.snaoreo.golaundry

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.snaoreo.databinding.ActivityGoHomeBinding

class GoHomeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityGoHomeBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityGoHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Setup Toolbar jika diperlukan
        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = "Beranda"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}