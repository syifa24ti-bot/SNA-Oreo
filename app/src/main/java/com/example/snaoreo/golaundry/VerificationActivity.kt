package com.example.snaoreo.golaundry

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.snaoreo.R

class VerificationActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_verification)

        val tvNama = findViewById<TextView>(R.id.tvNama)
        val tvEmail = findViewById<TextView>(R.id.tvEmail)
        val tvTglLahir = findViewById<TextView>(R.id.tvTglLahir)
        val tvJk = findViewById<TextView>(R.id.tvJk)
        val tvUsername = findViewById<TextView>(R.id.tvUsername)
        val btnSubmit = findViewById<Button>(R.id.btnSubmit)
        val btnKembali = findViewById<Button>(R.id.btnKembali)

        val pref = getSharedPreferences("laundry_pref", MODE_PRIVATE)

        // 1. Tampilkan data tersimpan
        tvNama.text = "Nama: " + pref.getString("REG_NAMA", "")
        tvEmail.text = "Email: " + pref.getString("REG_EMAIL", "")
        tvTglLahir.text = "Tanggal Lahir: " + pref.getString("REG_TGL_LAHIR", "")
        tvJk.text = "Jenis Kelamin: " + pref.getString("REG_JK", "")
        tvUsername.text = "Username: " + pref.getString("REG_USERNAME", "")

        // 2. Tombol Kembali jika mau edit
        btnKembali.setOnClickListener {
            finish()
        }

        // 3. Tombol Submit (Validasi Inputan)
        btnSubmit.setOnClickListener {
            val nama = pref.getString("REG_NAMA", "") ?: ""
            val email = pref.getString("REG_EMAIL", "") ?: ""
            val tglLahir = pref.getString("REG_TGL_LAHIR", "") ?: ""
            val username = pref.getString("REG_USERNAME", "") ?: ""
            val pass = pref.getString("REG_PASSWORD", "") ?: ""
            val confirmPass = pref.getString("REG_CONFIRM_PASS", "") ?: ""

            // Cek tidak boleh ada yang kosong & Password == Confirm Password
            if (nama.isEmpty() || email.isEmpty() || tglLahir.isEmpty() || username.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "Semua inputan tidak boleh kosong!", Toast.LENGTH_SHORT).show()
            } else if (pass != confirmPass) {
                Toast.makeText(this, "Password dan Confirm Password tidak sama!", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Registrasi Berhasil!", Toast.LENGTH_LONG).show()

                // Pindah ke GoLoginActivity
                val intent = Intent(this, GoLoginActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
                startActivity(intent)
                finish()
            }
        }
    }
}