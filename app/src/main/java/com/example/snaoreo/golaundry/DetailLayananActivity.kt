package com.example.snaoreo.golaundry

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.snaoreo.R
import com.google.android.material.button.MaterialButton
import java.net.URLEncoder

class DetailLayananActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_detail_layanan)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        val nama = intent.getStringExtra("NAMA") ?: "Layanan GoLaundry"
        val harga = intent.getStringExtra("HARGA") ?: "-"
        val estimasi = intent.getStringExtra("ESTIMASI") ?: "-"
        val deskripsi = intent.getStringExtra("DESKRIPSI") ?: "-"
        val keunggulan = intent.getStringExtra("KEUNGGULAN") ?: ""
        val iconRes = intent.getIntExtra("ICON", R.drawable.ic_cuci_lipat)

        findViewById<ImageView>(R.id.ivDetailIcon).setImageResource(iconRes)
        findViewById<TextView>(R.id.tvDetailNama).text = nama
        findViewById<TextView>(R.id.tvDetailHarga).text = harga
        findViewById<TextView>(R.id.tvDetailEstimasi).text = estimasi
        findViewById<TextView>(R.id.tvDetailDeskripsi).text = deskripsi
        if (keunggulan.isNotEmpty()) {
            findViewById<TextView>(R.id.tvDetailKeunggulan).text = keunggulan
        }

        findViewById<View>(R.id.btnBackDetail).setOnClickListener {
            finish()
        }

        findViewById<MaterialButton>(R.id.btnPesanSekarangDetail).setOnClickListener {
            val adminPhone = "6283167341782"
            val pesan = "Halo Admin GoLaundry! 🧺 Saya ingin memesan layanan *$nama* ($harga)."
            val encoded = URLEncoder.encode(pesan, "UTF-8")
            try {
                val waIntent = Intent(Intent.ACTION_VIEW).apply {
                    data = Uri.parse("whatsapp://send?phone=$adminPhone&text=$encoded")
                    setPackage("com.whatsapp")
                }
                startActivity(waIntent)
            } catch (e: Exception) {
                try {
                    startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$adminPhone?text=$encoded")))
                } catch (ex: Exception) {
                    Toast.makeText(this, "Tidak dapat membuka WhatsApp", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}