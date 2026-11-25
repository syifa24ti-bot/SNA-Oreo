package com.example.snaoreo.golaundry

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.snaoreo.R
import com.example.snaoreo.databinding.DialogFormPesananBinding
import com.example.snaoreo.databinding.FragmentPesananBinding
import com.example.snaoreo.databinding.ItemCrudPesananBinding
import com.example.snaoreo.golaundry.data.api.SupabaseApiClient
import com.example.snaoreo.golaundry.data.model.PesananModel
import com.google.android.material.bottomsheet.BottomSheetDialog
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
        binding.pbLoadingPesanan.visibility = View.VISIBLE
        binding.layoutEmptyStatePesanan.visibility = View.GONE

        lifecycleScope.launch {
            try {
                val res = SupabaseApiClient.apiService.getAllPesanan()
                binding.pbLoadingPesanan.visibility = View.GONE
                if (res.isSuccessful) {
                    listPesanan.clear()
                    listPesanan.addAll(res.body() ?: emptyList())
                    adapter.notifyDataSetChanged()

                    if (listPesanan.isEmpty()) {
                        binding.layoutEmptyStatePesanan.visibility = View.VISIBLE
                    } else {
                        binding.layoutEmptyStatePesanan.visibility = View.GONE
                    }
                } else {
                    binding.layoutEmptyStatePesanan.visibility = View.VISIBLE
                }
            } catch (e: Exception) {
                binding.pbLoadingPesanan.visibility = View.GONE
                binding.layoutEmptyStatePesanan.visibility = View.VISIBLE
                Toast.makeText(requireContext(), "Gagal memuat pesanan: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // CREATE (POST) & UPDATE (PATCH) dengan BottomSheetDialog
    private fun showFormDialog(existing: PesananModel?) {
        val isEdit = existing != null
        val dialog = BottomSheetDialog(requireContext())
        val dialogBinding = DialogFormPesananBinding.inflate(layoutInflater)
        dialog.setContentView(dialogBinding.root)

        dialogBinding.tvTitleDialogPesanan.text = if (isEdit) "Edit Pesanan Laundry ✏️" else "Tambah Pesanan Baru 🧺"

        dialogBinding.etKodePesanan.setText(existing?.kode_pesanan ?: "#GL-${(100..999).random()}")
        dialogBinding.etLayananPesanan.setText(existing?.layanan ?: "")
        dialogBinding.etEstimasiPesanan.setText(existing?.estimasi ?: "2 Hari")
        dialogBinding.etHargaPesanan.setText(existing?.total_harga ?: "")

        // Setup Dropdown Options untuk Status Pesanan
        val statusOptions = arrayOf("Sedang Dicuci", "Siap Diantar", "Selesai")
        val statusAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, statusOptions)
        dialogBinding.actvStatusPesanan.setAdapter(statusAdapter)
        dialogBinding.actvStatusPesanan.setText(existing?.status ?: "Sedang Dicuci", false)

        dialogBinding.btnBatalPesanan.setOnClickListener {
            dialog.dismiss()
        }

        dialogBinding.btnSimpanPesanan.setOnClickListener {
            val kode = dialogBinding.etKodePesanan.text.toString().trim()
            val layanan = dialogBinding.etLayananPesanan.text.toString().trim()
            val estimasi = dialogBinding.etEstimasiPesanan.text.toString().trim()
            val harga = dialogBinding.etHargaPesanan.text.toString().trim()
            val status = dialogBinding.actvStatusPesanan.text.toString().trim()

            if (kode.isEmpty() || layanan.isEmpty()) {
                Toast.makeText(requireContext(), "Kode & Layanan wajib diisi!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            dialog.dismiss()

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
                            Toast.makeText(requireContext(), "Pesanan berhasil diperbarui!", Toast.LENGTH_SHORT).show()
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
                            Toast.makeText(requireContext(), "Pesanan berhasil ditambahkan!", Toast.LENGTH_SHORT).show()
                            loadPesanan()
                        }
                    }
                } catch (e: Exception) {
                    Toast.makeText(requireContext(), "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }

        dialog.show()
    }

    // DELETE
    private fun confirmDelete(item: PesananModel) {
        val id = item.id ?: return
        android.app.AlertDialog.Builder(requireContext())
            .setTitle("Hapus Pesanan")
            .setMessage("Yakin ingin menghapus pesanan ${item.kode_pesanan}?")
            .setPositiveButton("Hapus") { _, _ ->
                lifecycleScope.launch {
                    try {
                        val res = SupabaseApiClient.apiService.deletePesanan("eq.$id")
                        if (res.isSuccessful) {
                            Toast.makeText(requireContext(), "Pesanan berhasil dihapus!", Toast.LENGTH_SHORT).show()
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

            // Dynamic Status Badge Colors
            when {
                item.status.contains("Selesai", ignoreCase = true) -> {
                    holder.b.tvStatusPesanan.background = ContextCompat.getDrawable(requireContext(), R.drawable.bg_badge_green)
                    holder.b.tvStatusPesanan.setTextColor(ContextCompat.getColor(requireContext(), R.color.green_dark))
                }
                item.status.contains("Siap Diantar", ignoreCase = true) || item.status.contains("Delivery", ignoreCase = true) -> {
                    holder.b.tvStatusPesanan.background = ContextCompat.getDrawable(requireContext(), R.drawable.bg_badge_blue)
                    holder.b.tvStatusPesanan.setTextColor(ContextCompat.getColor(requireContext(), R.color.laundry_dark))
                }
                else -> {
                    holder.b.tvStatusPesanan.background = ContextCompat.getDrawable(requireContext(), R.drawable.bg_badge_amber)
                    holder.b.tvStatusPesanan.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_dark))
                }
            }

            holder.b.btnEditPesanan.setOnClickListener { onEdit(item) }
            holder.b.btnHapusPesanan.setOnClickListener { onDelete(item) }
        }

        override fun getItemCount() = items.size
    }
}
