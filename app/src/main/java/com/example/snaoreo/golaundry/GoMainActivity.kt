package com.example.snaoreo.golaundry

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.snaoreo.R
import com.example.snaoreo.databinding.ActivityGoMainBinding

class GoMainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityGoMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityGoMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Set Fragment default (Beranda) saat Activity dibuka
        if (savedInstanceState == null) {
            loadFragment(GoHomeFragment())
        }

        // Listener perpindahan menu Bottom Navigation
        binding.bottomNavView.setOnItemSelectedListener { menuItem ->
            when (menuItem.itemId) {
                R.id.nav_home -> {
                    loadFragment(GoHomeFragment())
                    true
                }
                R.id.nav_web -> {
                    loadFragment(GoWebFragment())
                    true
                }
                R.id.nav_profile -> {
                    loadFragment(GoProfileFragment())
                    true
                }
                else -> false
            }
        }
    }

    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()
    }
}