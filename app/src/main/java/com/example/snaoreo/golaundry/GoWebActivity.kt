package com.example.snaoreo.golaundry

import android.os.Bundle
import android.webkit.WebViewClient
import androidx.appcompat.app.AppCompatActivity
import com.example.snaoreo.databinding.ActivityGoWebBinding

class GoWebActivity : AppCompatActivity() {

    private lateinit var binding: ActivityGoWebBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityGoWebBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Konfigurasi WebView
        binding.webView.webViewClient = WebViewClient()
        binding.webView.settings.javaScriptEnabled = true
        binding.webView.loadUrl("https://www.cleanipedia.com/id/mencuci.html")
    }
}