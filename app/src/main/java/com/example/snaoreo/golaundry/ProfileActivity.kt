package com.example.snaoreo.golaundry

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.snaoreo.R
import com.google.android.material.button.MaterialButton
import java.io.File
import java.io.FileOutputStream

class ProfileActivity : AppCompatActivity() {

    private lateinit var ivFotoProfil: ImageView

    // Launcher pilih gambar dari Galeri
    private val pickGalleryLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            try {
                val inputStream = contentResolver.openInputStream(it)
                val bitmap = BitmapFactory.decodeStream(inputStream)
                inputStream?.close()
                if (bitmap != null) {
                    ivFotoProfil.setImageBitmap(bitmap)
                    simpanFotoPermanen(bitmap)
                    Toast.makeText(this, "Foto profil diperbarui!", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this, "Gagal memuat gambar", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Launcher ambil foto langsung dari Kamera
    private val takeCameraLauncher = registerForActivityResult(
        ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->
        bitmap?.let {
            ivFotoProfil.setImageBitmap(it)
            simpanFotoPermanen(it)
            Toast.makeText(this, "Foto berhasil diambil!", Toast.LENGTH_SHORT).show()
        }
    }

    // Launcher minta izin Kamera
    private val requestCameraPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            takeCameraLauncher.launch(null)
        } else {
            Toast.makeText(this, "Izin kamera diperlukan untuk mengambil foto", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_profile)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        supportActionBar?.title = "Profil Developer"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        ivFotoProfil = findViewById(R.id.ivFotoProfil)
        val btnGantiFoto = findViewById<FrameLayout>(R.id.btnGantiFotoProfil)
        val btnLogout = findViewById<MaterialButton>(R.id.btnLogout)

        // Muat foto profil tersimpan jika sudah pernah diganti sebelumnya
        muatFotoTersimpan()

        // Klik foto profil -> muncul pilihan Kamera atau Galeri
        btnGantiFoto.setOnClickListener {
            tampilkanDialogPilihFoto()
        }

        // Klik tombol Logout
        btnLogout?.setOnClickListener {
            Toast.makeText(this, "Berhasil keluar dari akun", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun tampilkanDialogPilihFoto() {
        val pilihan = arrayOf("📷 Ambil Foto Sekarang", "🖼️ Pilih dari Galeri")
        AlertDialog.Builder(this)
            .setTitle("Ganti Foto Profil")
            .setItems(pilihan) { _, which ->
                when (which) {
                    0 -> cekIzinDanBukaKamera()
                    1 -> pickGalleryLauncher.launch("image/*")
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun cekIzinDanBukaKamera() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
            == PackageManager.PERMISSION_GRANTED
        ) {
            takeCameraLauncher.launch(null)
        } else {
            requestCameraPermission.launch(Manifest.permission.CAMERA)
        }
    }

    private fun simpanFotoPermanen(bitmap: Bitmap) {
        try {
            val file = File(filesDir, "foto_profil_user.png")
            val out = FileOutputStream(file)
            bitmap.compress(Bitmap.CompressFormat.PNG, 90, out)
            out.flush()
            out.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun muatFotoTersimpan() {
        val file = File(filesDir, "foto_profil_user.png")
        if (file.exists()) {
            val bitmap = BitmapFactory.decodeFile(file.absolutePath)
            if (bitmap != null) {
                ivFotoProfil.setImageBitmap(bitmap)
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}