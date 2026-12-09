package com.example.snaoreo.golaundry.scanner

import android.graphics.Bitmap
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.snaoreo.databinding.FragmentLaundryQrGenerateBinding
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter

class LaundryQrGenerateFragment : Fragment() {

    private var _binding: FragmentLaundryQrGenerateBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLaundryQrGenerateBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Default contoh kode nota GoLaundry
        binding.etQrInputLaundry.setText("GL-1042 | Syifa | Cuci Komplit")

        binding.btnGenerateQrLaundry.setOnClickListener {
            val text = binding.etQrInputLaundry.text.toString().trim()
            if (text.isEmpty()) {
                Toast.makeText(requireContext(), "Masukkan ID Nota atau Nama terlebih dahulu", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val bitmap = generateQrBitmap(text, 512)
            binding.ivQrResultLaundry.setImageBitmap(bitmap)
            Toast.makeText(requireContext(), "QR Nota berhasil dibuat!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun generateQrBitmap(text: String, size: Int): Bitmap {
        val bitMatrix = QRCodeWriter().encode(text, BarcodeFormat.QR_CODE, size, size)
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.RGB_565)
        for (x in 0 until size) {
            for (y in 0 until size) {
                bitmap.setPixel(x, y, if (bitMatrix[x, y]) Color.BLACK else Color.WHITE)
            }
        }
        return bitmap
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}