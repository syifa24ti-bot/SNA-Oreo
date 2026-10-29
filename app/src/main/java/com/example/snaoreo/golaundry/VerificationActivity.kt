package com.example.snaoreo.golaundry

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.snaoreo.R

class VerificationActivity : AppCompatActivity() {

    private val CHANNEL_ID = "laundry_status_channel"
    private val NOTIFICATION_PERMISSION_CODE = 101

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_verification)

        // 1. Inisialisasi Notification Channel (Wajib Android 8.0+)
        createNotificationChannel()

        val tvNama = findViewById<TextView>(R.id.tvNama)
        val tvEmail = findViewById<TextView>(R.id.tvEmail)
        val tvTglLahir = findViewById<TextView>(R.id.tvTglLahir)
        val tvJk = findViewById<TextView>(R.id.tvJk)
        val tvUsername = findViewById<TextView>(R.id.tvUsername)
        val btnSubmit = findViewById<Button>(R.id.btnSubmit)
        val btnKembali = findViewById<Button>(R.id.btnKembali)

        val pref = getSharedPreferences("laundry_pref", MODE_PRIVATE)

        // 2. Tampilkan data tersimpan dari SharedPreferences
        tvNama.text = "Nama: " + pref.getString("REG_NAMA", "")
        tvEmail.text = "Email: " + pref.getString("REG_EMAIL", "")
        tvTglLahir.text = "Tanggal Lahir: " + pref.getString("REG_TGL_LAHIR", "")
        tvJk.text = "Jenis Kelamin: " + pref.getString("REG_JK", "")
        tvUsername.text = "Username: " + pref.getString("REG_USERNAME", "")

        // 3. Tombol Kembali
        btnKembali.setOnClickListener {
            finish()
        }

        // 4. Tombol Submit (Validasi Inputan & Trigger Notifikasi)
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
                Toast.makeText(this, "Registrasi Berhasil!", Toast.LENGTH_SHORT).show()

                // Cek izin dan langsung tampilkan notifikasi
                checkPermissionAndShowNotification()

                // Pindah ke GoLoginActivity
                val intent = Intent(this, GoLoginActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
                startActivity(intent)
                finish()
            }
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "Status Laundry"
            val descriptionText = "Notifikasi pembaruan status pesanan laundry"
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel(CHANNEL_ID, name, importance).apply {
                description = descriptionText
            }
            val notificationManager: NotificationManager =
                getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun checkPermissionAndShowNotification() {
        // Cek izin notifikasi untuk Android 13 (API 33) ke atas
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                    NOTIFICATION_PERMISSION_CODE
                )
                return
            }
        }

        // Tampilkan notifikasi
        showLaundryNotification()
    }

    private fun showLaundryNotification() {
        val builder = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_info) // Ikon notifikasi bawaan drawable kamu
            .setContentTitle("Go Laundry - Pendaftaran Berhasil! 🧺")
            .setContentText("Akunmu telah diverifikasi. Selamat datang di Go Laundry!")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)

        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(1001, builder.build())
    }
}