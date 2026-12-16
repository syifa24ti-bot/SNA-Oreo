package com.example.snaoreo.golaundry

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.example.snaoreo.databinding.ActivityProfileBinding
import java.io.File
import java.io.FileOutputStream

class GoProfileFragment : Fragment() {

    private var _binding: ActivityProfileBinding? = null
    private val binding get() = _binding!!

    // 1. Launcher pilih gambar dari Galeri
    private val pickGalleryLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            try {
                val inputStream = requireContext().contentResolver.openInputStream(it)
                val bitmap = BitmapFactory.decodeStream(inputStream)
                inputStream?.close()
                if (bitmap != null) {
                    binding.ivFotoProfil.setImageBitmap(bitmap)
                    simpanFotoPermanen(bitmap)
                    Toast.makeText(requireContext(), "Foto profil diperbarui!", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Gagal memuat gambar", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // 2. Launcher ambil foto langsung dari Kamera
    private val takeCameraLauncher = registerForActivityResult(
        ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->
        bitmap?.let {
            binding.ivFotoProfil.setImageBitmap(it)
            simpanFotoPermanen(it)
            Toast.makeText(requireContext(), "Foto berhasil diambil!", Toast.LENGTH_SHORT).show()
        }
    }

    // 3. Launcher minta izin Kamera
    private val requestCameraPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            takeCameraLauncher.launch(null)
        } else {
            Toast.makeText(requireContext(), "Izin kamera diperlukan untuk mengambil foto", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = ActivityProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Muat foto profil yang sudah pernah disimpan sebelumnya
        muatFotoTersimpan()

        // Klik Foto Profil -> muncul pilihan Kamera atau Galeri
        binding.btnGantiFotoProfil.setOnClickListener {
            tampilkanDialogPilihFoto()
        }

        // Klik Tombol Logout
        binding.btnLogout.setOnClickListener {
            val sharedPref = requireContext().getSharedPreferences("laundry_pref", Context.MODE_PRIVATE)
            sharedPref.edit().clear().apply()

            val intent = Intent(requireContext(), GoLoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }
    }

    private fun tampilkanDialogPilihFoto() {
        val pilihan = arrayOf("📷 Ambil Foto Sekarang", "🖼️ Pilih dari Galeri")
        AlertDialog.Builder(requireContext())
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
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA)
            == PackageManager.PERMISSION_GRANTED
        ) {
            takeCameraLauncher.launch(null)
        } else {
            requestCameraPermission.launch(Manifest.permission.CAMERA)
        }
    }

    private fun simpanFotoPermanen(bitmap: Bitmap) {
        try {
            val file = File(requireContext().filesDir, "foto_profil_user.png")
            val out = FileOutputStream(file)
            bitmap.compress(Bitmap.CompressFormat.PNG, 90, out)
            out.flush()
            out.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun muatFotoTersimpan() {
        val file = File(requireContext().filesDir, "foto_profil_user.png")
        if (file.exists()) {
            val bitmap = BitmapFactory.decodeFile(file.absolutePath)
            if (bitmap != null) {
                binding.ivFotoProfil.setImageBitmap(bitmap)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}