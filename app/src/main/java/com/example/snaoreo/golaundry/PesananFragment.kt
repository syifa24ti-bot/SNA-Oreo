package com.example.snaoreo.golaundry

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.snaoreo.databinding.FragmentPesananBinding
import com.example.snaoreo.databinding.ItemCrudPesananBinding
import com.example.snaoreo.golaundry.data.api.SupabaseApiClient
import com.example.snaoreo.golaundry.data.model.PesananModel
import kotlinx.coroutines.launch

class PesananFragment : Fragment() {

    private var _binding: FragmentPesananBinding? = null
    private val binding get() = _binding!!
    private val listPesanan = mutableListOf<PesananModel>()
    private lateinit var adapter: PesananCrudAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPesananBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = PesananCrudAdapter(
            items = listPesanan,
            onEdit = { item -> showFormDialog(item) },
            onDelete = { item -> confirmDelete(item) }
        )

        binding.rvPesanan.layoutManager = LinearLayoutManager(requireContext())
        binding.rvPesanan.adapter = adapter

        binding.fabTambahPesanan.setOnClickListener {
            showFormDialog(null)
        }

        loadPesanan()
    }

    // READ (GET)
    private fun loadPesanan() {
        lifecycleScope.launch {
            try {
                val res = SupabaseApiClient.apiService.getAllPesanan()
                if (res.isSuccessful) {
                    listPesanan.clear()
                    listPesanan.addAll(res.body() ?: emptyList())
                    adapter.notifyDataSetChanged()
                }
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Gagal memuat pesanan: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // CREATE (POST) & UPDATE (PATCH)
    private fun showFormDialog(existing: PesananModel?) {
        val isEdit = existing != null
        val layout = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 24, 48, 12)
        }

        val etKode = EditText(requireContext()).apply {
            hint = "Kode Pesanan (contoh: #GL-901)"
            setText(existing?.kode_pesanan ?: "#GL-${(100..999).random()}")
        }
        val etLayanan = EditText(requireContext()).apply {
            hint = "Jenis Layanan (contoh: Cuci & Lipat 3kg)"
            setText(existing?.layanan ?: "")
        }
        val etEstimasi = EditText(requireContext()).apply {
            hint = "Estimasi (contoh: 2 Hari)"
            setText(existing?.estimasi ?: "2 Hari")
        }
        val etHarga = EditText(requireContext()).apply {
            hint = "Total Harga (contoh: Rp 21.000)"
            setText(existing?.total_harga ?: "")
        }
        val etStatus = EditText(requireContext()).apply {
            hint = "Status (Sedang Dicuci / Siap Diantar / Selesai)"
            setText(existing?.status ?: "Sedang Dicuci")
        }

        layout.addView(etKode)
        layout.addView(etLayanan)
        layout.addView(etEstimasi)
        layout.addView(etHarga)
        layout.addView(etStatus)

        AlertDialog.Builder(requireContext())
            .setTitle(if (isEdit) "Edit Pesanan" else "Tambah Pesanan Baru")
            .setView(layout)
            .setPositiveButton("Simpan") { _, _ ->
                val kode = etKode.text.toString().trim()
                val layanan = etLayanan.text.toString().trim()
                val estimasi = etEstimasi.text.toString().trim()
                val harga = etHarga.text.toString().trim()
                val status = etStatus.text.toString().trim()

                if (kode.isEmpty() || layanan.isEmpty()) {
                    Toast.makeText(requireContext(), "Kode & Layanan wajib diisi!", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                lifecycleScope.launch {
                    try {
                        if (isEdit && existing?.id != null) {
                            val updates = mapOf(
                                "kode_pesanan" to kode,
                                "layanan" to layanan,
                                "estimasi" to estimasi,
                                "total_harga" to harga,
                                "status" to status
                            )
                            val res = SupabaseApiClient.apiService.updatePesanan("eq.${existing.id}", updates)
                            if (res.isSuccessful) {
                                Toast.makeText(requireContext(), "Pesanan diperbarui!", Toast.LENGTH_SHORT).show()
                                loadPesanan()
                            }
                        } else {
                            val baru = PesananModel(
                                kode_pesanan = kode,
                                layanan = layanan,
                                estimasi = estimasi,
                                total_harga = harga,
                                status = status
                            )
                            val res = SupabaseApiClient.apiService.createPesanan(baru)
                            if (res.isSuccessful) {
                                Toast.makeText(requireContext(), "Pesanan ditambahkan!", Toast.LENGTH_SHORT).show()
                                loadPesanan()
                            }
                        }
                    } catch (e: Exception) {
                        Toast.makeText(requireContext(), "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    // DELETE
    private fun confirmDelete(item: PesananModel) {
        val id = item.id ?: return
        AlertDialog.Builder(requireContext())
            .setTitle("Hapus Pesanan")
            .setMessage("Yakin ingin menghapus pesanan ${item.kode_pesanan}?")
            .setPositiveButton("Hapus") { _, _ ->
                lifecycleScope.launch {
                    try {
                        val res = SupabaseApiClient.apiService.deletePesanan("eq.$id")
                        if (res.isSuccessful) {
                            Toast.makeText(requireContext(), "Pesanan dihapus!", Toast.LENGTH_SHORT).show()
                            loadPesanan()
                        }
                    } catch (e: Exception) {
                        Toast.makeText(requireContext(), "Gagal hapus: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    inner class PesananCrudAdapter(
        private val items: List<PesananModel>,
        private val onEdit: (PesananModel) -> Unit,
        private val onDelete: (PesananModel) -> Unit
    ) : RecyclerView.Adapter<PesananCrudAdapter.VH>() {

        inner class VH(val b: ItemCrudPesananBinding) : RecyclerView.ViewHolder(b.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            val b = ItemCrudPesananBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return VH(b)
        }

        override fun onBindViewHolder(holder: VH, position: Int) {
            val item = items[position]
            holder.b.tvKodePesanan.text = item.kode_pesanan
            holder.b.tvStatusPesanan.text = item.status
            holder.b.tvLayananPesanan.text = item.layanan
            holder.b.tvHargaEstimasi.text = "Total: ${item.total_harga ?: "-"} • Estimasi: ${item.estimasi ?: "-"}"
            holder.b.btnEditPesanan.setOnClickListener { onEdit(item) }
            holder.b.btnHapusPesanan.setOnClickListener { onDelete(item) }
        }

        override fun getItemCount() = items.size
    }
}