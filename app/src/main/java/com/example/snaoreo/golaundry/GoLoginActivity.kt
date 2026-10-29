package com.example.snaoreo.golaundry

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.snaoreo.databinding.ActivityGoLoginBinding

class GoLoginActivity : AppCompatActivity() {
    private lateinit var binding: ActivityGoLoginBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityGoLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = "Sign In"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        // Inisialisasi SharedPreferences
        val sharedPref = getSharedPreferences("laundry_pref", MODE_PRIVATE)

        // 1. PINDAH KE HALAMAN REGISTRASI
        binding.tvRegister.setOnClickListener {
            val intent = Intent(this, RegisterActivity::class.java)
            startActivity(intent)
        }

        // 2. LOGIKA TOMBOL MASUK (2 RULE LOGIN UTS - BISA UNTUK USERNAME ATAU EMAIL)
        binding.btnMasuk.setOnClickListener {
            val inputUser = binding.etEmail.text.toString().trim()
            val inputPass = binding.etPassword.text.toString().trim()

            // Ambil Username & Email yang tersimpan di SharedPreferences
            val savedUser = sharedPref.getString("REG_USERNAME", "") ?: ""
            val savedEmail = sharedPref.getString("REG_EMAIL", "") ?: ""
            val savedPass = sharedPref.getString("REG_PASSWORD", "") ?: ""

            // Validation Rule
            val isNotEmpty = inputUser.isNotEmpty() && inputPass.isNotEmpty()

            // Rule 1: Input User == Input Pass
            val rule1 = isNotEmpty && (inputUser == inputPass)

            // Rule 2: Input cocok dengan Email ATAU Username yang didaftarkan
            val rule2 = isNotEmpty && (inputUser == savedEmail || inputUser == savedUser) && (inputPass == savedPass)

            if (rule1 || rule2) {
                val editor = sharedPref.edit()
                editor.putBoolean("isLogin", true)
                editor.putString("email", inputUser)
                editor.apply()

                Toast.makeText(this, "Login Berhasil!", Toast.LENGTH_SHORT).show()

                startActivity(Intent(this, GoMainActivity::class.java))
                finish()
            } else {
                Toast.makeText(this, "Username/Email atau Password Salah!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}