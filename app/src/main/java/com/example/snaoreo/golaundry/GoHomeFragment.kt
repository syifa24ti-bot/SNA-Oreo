package com.example.snaoreo.golaundry

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.snaoreo.R
import com.example.snaoreo.databinding.ActivityGoHomeBinding
import com.example.snaoreo.golaundry.adapter.OrderCustomAdapter
import com.example.snaoreo.golaundry.adapter.PromoRecyclerAdapter
import com.example.snaoreo.golaundry.model.OrderStatusModel
import com.example.snaoreo.golaundry.model.PromoLaundryModel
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

        // 1. Setup GridLayout Menu Click
        binding.menuCuciKomplit.setOnClickListener {
            Toast.makeText(requireContext(), "Layanan Cuci & Lipat dipilih", Toast.LENGTH_SHORT).show()
        }
        binding.menuCuciExpress.setOnClickListener {
            Toast.makeText(requireContext(), "Layanan Dry Cleaning dipilih", Toast.LENGTH_SHORT).show()
        }
        binding.menuSetrika.setOnClickListener {
            Toast.makeText(requireContext(), "Layanan Cuci Sepatu dipilih", Toast.LENGTH_SHORT).show()
        }
        binding.menuDryClean.setOnClickListener {
            Toast.makeText(requireContext(), "Layanan Bedcover dipilih", Toast.LENGTH_SHORT).show()
        }

        // 2. Setup RecyclerView (Paket Hemat & Promo)
        val dataPromo = listOf(
            PromoLaundryModel("Paket Anak Kos 15 Kg", "Cuci lipat wangi tahan lama", "Rp 85.000", "HEMAT", R.drawable.ic_promo_kos),
            PromoLaundryModel("Paket Keluarga 30 Kg", "Cuci komplit + setrika uap", "Rp 165.000", "POPULER", R.drawable.ic_promo_keluarga),
            PromoLaundryModel("Promo Bedcover Duo", "Cuci 2 bedcover gratis 1 selimut", "Rp 45.000", "PROMO", R.drawable.ic_promo_bedcover)
        )
        binding.rvPromoLaundry.layoutManager = LinearLayoutManager(requireContext())
        binding.rvPromoLaundry.adapter = PromoRecyclerAdapter(dataPromo)

        // 3. Setup ListView dengan CustomAdapter (Status Cucian)
        val dataOrder = listOf(
            OrderStatusModel("#GL-1042", "Cuci Komplit (4.2 Kg)", "Sedang Dicuci", "Estimasi: Hari ini, 18:00"),
            OrderStatusModel("#GL-1039", "Dry Cleaning (2 Pcs)", "Siap Diantar", "Kurir menuju lokasi"),
            OrderStatusModel("#GL-1035", "Bedcover King Size", "Selesai", "Diterima kemarin")
        )
        binding.lvOrderLaundry.adapter = OrderCustomAdapter(requireContext(), dataOrder)

        // 4. Event Listener WhatsApp Admin (Fungsi Lama Tetap Jalan)
        binding.btnWhatsappAdmin.setOnClickListener {
            val adminPhoneNumber = "628123456789" // GANTI DENGAN NOMOR WA KAMU
            val defaultMessage = "Halo Admin Go Laundry! 🧺 Saya ingin menanyakan informasi layanan laundry."

            openWhatsAppIntent(adminPhoneNumber, defaultMessage)
        }

        // 5. Event Listener Google Maps Outlet (Fungsi Lama Tetap Jalan)
        binding.btnOpenMaps.setOnClickListener {
            openOutletLocation()
        }
        binding.btnLaundryScanner.setOnClickListener {
            val intent = Intent(requireContext(), com.example.snaoreo.golaundry.scanner.LaundryScannerActivity::class.java)
            startActivity(intent)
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

        // URL Google Maps Web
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