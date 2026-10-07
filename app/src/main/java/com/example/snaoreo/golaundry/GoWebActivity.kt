package com.example.snaoreo.golaundry

import android.os.Bundle
import android.webkit.WebViewClient
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.snaoreo.databinding.ActivityGoWebBinding

class GoWebActivity : AppCompatActivity() {

    private lateinit var binding: ActivityGoWebBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityGoWebBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = "Info Laundry"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        binding.webView.webViewClient = WebViewClient()
        binding.webView.settings.javaScriptEnabled = true
        // Ganti dengan artikel/situs tentang merawt berbgi jenis bhn kain
        binding.webView.loadUrl("https://www.cleanipedia.com/id/mencuci.html")
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}