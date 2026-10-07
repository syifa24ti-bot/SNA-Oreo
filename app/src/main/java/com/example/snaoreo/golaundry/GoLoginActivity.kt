package com.example.snaoreo.golaundry

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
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

        // MASUKKAN DI DALAM onCreate KESINIKAN:
        binding.btnMasuk.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString()

            val isEmailValid = email.isNotEmpty() && Patterns.EMAIL_ADDRESS.matcher(email).matches()
            val isPasswordValid = password.isNotEmpty()

            if (!isEmailValid) {
                binding.tilEmail.error = if (email.isEmpty()) "Email wajib diisi" else "Format email tidak valid (contoh: user@gmail.com)"
            } else {
                binding.tilEmail.error = null
            }

            if (!isPasswordValid) {
                binding.tilPassword.error = "Password wajib diisi"
            } else {
                binding.tilPassword.error = null
            }

            if (isEmailValid && isPasswordValid) {
                startActivity(Intent(this, GoHomeActivity::class.java))
            }
        }
    } // <-- Kurung tutup onCreate HARUS di sini!

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}