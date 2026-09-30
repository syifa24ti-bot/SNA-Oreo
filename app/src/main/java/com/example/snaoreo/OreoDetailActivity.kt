package com.example.snaoreo

import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.WindowManager
import androidx.appcompat.app.AppCompatActivity
import com.example.snaoreo.databinding.ActivityOreoDetailBinding

class OreoDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOreoDetailBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Sembunyikan ActionBar bawaan
        supportActionBar?.hide()

        // Bikin background tembus sampai ke Status Bar paling atas (Edge-to-Edge)
        window.apply {
            clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS)
            addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)
            decorView.systemUiVisibility =
                View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
            statusBarColor = Color.TRANSPARENT
        }

        binding = ActivityOreoDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)
    }
}