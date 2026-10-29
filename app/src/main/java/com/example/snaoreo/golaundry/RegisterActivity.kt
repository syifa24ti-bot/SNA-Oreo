package com.example.snaoreo.golaundry

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.RadioButton
import androidx.appcompat.app.AppCompatActivity
import com.example.snaoreo.R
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

        // 2. Simpan ke SharedPreferences & Pindah ke VerificationActivity
        btnSelanjutnya.setOnClickListener {
            val nama = etNama.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val tglLahir = etTglLahir.text.toString().trim()
            val jenisKelamin = if (rbLaki.isChecked) "Laki-laki" else "Perempuan"
            val username = etUsername.text.toString().trim()
            val password = etPassword.text.toString().trim()
            val confirmPassword = etConfirmPassword.text.toString().trim()

            val pref = getSharedPreferences("laundry_pref", MODE_PRIVATE)
            val editor = pref.edit()
            editor.putString("REG_NAMA", nama)
            editor.putString("REG_EMAIL", email)
            editor.putString("REG_TGL_LAHIR", tglLahir)
            editor.putString("REG_JK", jenisKelamin)
            editor.putString("REG_USERNAME", username)
            editor.putString("REG_PASSWORD", password)
            editor.putString("REG_CONFIRM_PASS", confirmPassword)
            editor.apply()

            startActivity(Intent(this, VerificationActivity::class.java))
        }
    }
}