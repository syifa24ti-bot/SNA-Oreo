package com.example.snaoreo.golaundry

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.snaoreo.databinding.ActivityGoHomeBinding
import java.net.URLEncoder

class GoHomeFragment : Fragment() {

    private var _binding: ActivityGoHomeBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = ActivityGoHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 1. Event Listener WhatsApp Admin
        binding.btnWhatsappAdmin.setOnClickListener {
            val adminPhoneNumber = "628123456789" // GANTI DENGAN NOMOR WA KAMU
            val defaultMessage = "Halo Admin Go Laundry! 🧺 Saya ingin menanyakan informasi layanan laundry."

            openWhatsAppIntent(adminPhoneNumber, defaultMessage)
        }

        // 2. Event Listener Google Maps Outlet
        binding.btnOpenMaps.setOnClickListener {
            openOutletLocation()
        }
    }

    private fun openWhatsAppIntent(phoneNumber: String, message: String) {
        try {
            val url = "https://api.whatsapp.com/send?phone=$phoneNumber&text=${URLEncoder.encode(message, "UTF-8")}"
            val intent = Intent(Intent.ACTION_VIEW).apply {
                data = Uri.parse(url)
            }
            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(requireContext(), "Aplikasi WhatsApp tidak terinstall di HP ini", Toast.LENGTH_SHORT).show()
        }
    }

    private fun openOutletLocation() {
        // Koordinat area Jl. Rowosari, Rumbai, Pekanbaru
        val latitude = "0.5843"
        val longitude = "101.4367"
        val label = "Go Laundry Rumbai Pekanbaru"

        // URL Google Maps Web (langsung terbuka lancar tanpa Minta Update App)
        val webMapsIntent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("https://www.google.com/maps/search/?api=1&query=$latitude,$longitude")
        )
        startActivity(webMapsIntent)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}