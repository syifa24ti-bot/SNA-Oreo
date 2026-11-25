package com.example.snaoreo.golaundry

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.RadioButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.snaoreo.R
import com.example.snaoreo.golaundry.data.api.SupabaseApiClient
import com.example.snaoreo.golaundry.data.model.UserModel
import kotlinx.coroutines.launch
import java.util.Calendar

class RegisterActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        val etNama = findViewById<EditText>(R.id.etNama)
        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etTglLahir = findViewById<EditText>(R.id.etTglLahir)
        val rbLaki = findViewById<RadioButton>(R.id.rbLaki)
        val etUsername = findViewById<EditText>(R.id.etUsername)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val etConfirmPassword = findViewById<EditText>(R.id.etConfirmPassword)
        val btnSelanjutnya = findViewById<Button>(R.id.btnSelanjutnya)

        // 1. Setup DatePicker pada Input Tanggal Lahir
        etTglLahir.setOnClickListener {
            val calendar = Calendar.getInstance()
            val year = calendar.get(Calendar.YEAR)
            val month = calendar.get(Calendar.MONTH)
            val day = calendar.get(Calendar.DAY_OF_MONTH)

            val datePickerDialog = DatePickerDialog(this, { _, selectedYear, selectedMonth, selectedDay ->
                val dateString = "$selectedDay/${selectedMonth + 1}/$selectedYear"
                etTglLahir.setText(dateString)
            }, year, month, day)

            datePickerDialog.show()
        }

        // 2. Simpan ke SharedPreferences & Insert ke Supabase (POST /users)
        btnSelanjutnya.setOnClickListener {
            val nama = etNama.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val tglLahir = etTglLahir.text.toString().trim()
            val jenisKelamin = if (rbLaki.isChecked) "Laki-laki" else "Perempuan"
            val username = etUsername.text.toString().trim()
            val password = etPassword.text.toString().trim()
            val confirmPassword = etConfirmPassword.text.toString().trim()

            if (nama.isEmpty() || email.isEmpty() || username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Lengkapi semua data terlebih dahulu!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (password != confirmPassword) {
                Toast.makeText(this, "Konfirmasi password tidak cocok!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Simpan lokal untuk kebutuhan VerificationActivity
            val pref = getSharedPreferences("laundry_pref", MODE_PRIVATE)
            pref.edit().apply {
                putString("REG_NAMA", nama)
                putString("REG_EMAIL", email)
                putString("REG_TGL_LAHIR", tglLahir)
                putString("REG_JK", jenisKelamin)
                putString("REG_USERNAME", username)
                putString("REG_PASSWORD", password)
                putString("REG_CONFIRM_PASS", confirmPassword)
                apply()
            }

            // Kirim data user baru ke Supabase
            btnSelanjutnya.isEnabled = false
            btnSelanjutnya.text = "Mendaftarkan..."

            lifecycleScope.launch {
                try {
                    val newUser = UserModel(
                        nama_lengkap = nama,
                        email = email,
                        username = username,
                        password = password,
                        tanggal_lahir = tglLahir,
                        jenis_kelamin = jenisKelamin
                    )
                    val response = SupabaseApiClient.apiService.registerUser(newUser)

                    if (response.isSuccessful) {
                        Toast.makeText(
                            this@RegisterActivity,
                            "Registrasi berhasil tersimpan ke Supabase!",
                            Toast.LENGTH_SHORT
                        ).show()
                        startActivity(Intent(this@RegisterActivity, VerificationActivity::class.java))
                    } else {
                        Toast.makeText(
                            this@RegisterActivity,
                            "Gagal simpan ke server (${response.code()}): ${response.message()}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(
                        this@RegisterActivity,
                        "Koneksi error: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()
                } finally {
                    btnSelanjutnya.isEnabled = true
                    btnSelanjutnya.text = "Selanjutnya"
                }
            }
        }
    }
}