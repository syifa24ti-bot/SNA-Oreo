package com.example.snaoreo.golaundry

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.snaoreo.databinding.ActivityGoLoginBinding
import com.example.snaoreo.golaundry.data.api.SupabaseApiClient
import kotlinx.coroutines.launch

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

        val sharedPref = getSharedPreferences("laundry_pref", MODE_PRIVATE)

        // 1. Pindah ke Halaman Registrasi
        binding.tvRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        // 2. Logika Tombol Masuk (Cek ke Supabase Users + Fallback Lokal)
        binding.btnMasuk.setOnClickListener {
            val inputUser = binding.etEmail.text.toString().trim()
            val inputPass = binding.etPassword.text.toString().trim()

            if (inputUser.isEmpty() || inputPass.isEmpty()) {
                Toast.makeText(this, "Email/Username dan Password wajib diisi!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            binding.btnMasuk.isEnabled = false
            binding.btnMasuk.text = "Memeriksa Akun..."

            lifecycleScope.launch {
                try {
                    val response = SupabaseApiClient.apiService.getUsers()
                    binding.btnMasuk.isEnabled = true
                    binding.btnMasuk.text = "Masuk Sekarang"

                    if (response.isSuccessful) {
                        val userList = response.body() ?: emptyList()

                        // Cocokkan email ATAU username (tidak peduli huruf besar/kecil) + password persis
                        val matchedUser = userList.find { user ->
                            (user.email.equals(inputUser, ignoreCase = true) ||
                                    user.username.equals(inputUser, ignoreCase = true)) &&
                                    user.password == inputPass
                        }

                        if (matchedUser != null) {
                            sharedPref.edit()
                                .putBoolean("isLogin", true)
                                .putString("email", matchedUser.email)
                                .putString("REG_USERNAME", matchedUser.username)
                                .apply()

                            Toast.makeText(this@GoLoginActivity, "Selamat datang, ${matchedUser.username}!", Toast.LENGTH_SHORT).show()
                            startActivity(Intent(this@GoLoginActivity, GoMainActivity::class.java))
                            finish()
                            return@launch
                        }
                    }

                    // Fallback aturan lokal jika akun tidak ditemukan di response API
                    cekLoginLokal(sharedPref, inputUser, inputPass)

                } catch (e: Exception) {
                    binding.btnMasuk.isEnabled = true
                    binding.btnMasuk.text = "Masuk Sekarang"
                    cekLoginLokal(sharedPref, inputUser, inputPass)
                }
            }
        }
    }

    private fun cekLoginLokal(
        sharedPref: android.content.SharedPreferences,
        inputUser: String,
        inputPass: String
    ) {
        val savedUser = sharedPref.getString("REG_USERNAME", "") ?: ""
        val savedEmail = sharedPref.getString("REG_EMAIL", "") ?: ""
        val savedPass = sharedPref.getString("REG_PASSWORD", "") ?: ""

        val rule1 = (inputUser == inputPass)
        val rule2 = (inputUser == savedEmail || inputUser == savedUser) && (inputPass == savedPass)

        if (rule1 || rule2) {
            sharedPref.edit()
                .putBoolean("isLogin", true)
                .putString("email", inputUser)
                .apply()

            Toast.makeText(this, "Login Berhasil!", Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, GoMainActivity::class.java))
            finish()
        } else {
            Toast.makeText(this, "Username/Email atau Password Salah!", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}