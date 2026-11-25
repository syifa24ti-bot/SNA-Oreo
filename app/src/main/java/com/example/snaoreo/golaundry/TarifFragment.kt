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
import com.example.snaoreo.databinding.FragmentTarifBinding
import com.example.snaoreo.databinding.ItemCrudTarifBinding
import com.example.snaoreo.golaundry.data.api.SupabaseApiClient
import com.example.snaoreo.golaundry.data.model.TarifModel
import kotlinx.coroutines.launch

class TarifFragment : Fragment() {

    private var _binding: FragmentTarifBinding? = null
    private val binding get() = _binding!!
    private val listTarif = mutableListOf<TarifModel>()
    private lateinit var adapter: TarifCrudAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTarifBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = TarifCrudAdapter(
            items = listTarif,
            onEdit = { item -> showFormDialog(item) },
            onDelete = { item -> confirmDelete(item) }
        )

        binding.rvTarif.layoutManager = LinearLayoutManager(requireContext())
        binding.rvTarif.adapter = adapter

        binding.fabTambahTarif.setOnClickListener {
            showFormDialog(null)
        }

        loadTarif()
    }

    // READ (GET)
    private fun loadTarif() {
        lifecycleScope.launch {
            try {
                val res = SupabaseApiClient.apiService.getAllTarif()
                if (res.isSuccessful) {
                    listTarif.clear()
                    listTarif.addAll(res.body() ?: emptyList())
                    adapter.notifyDataSetChanged()
                }
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Gagal memuat tarif: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // CREATE (POST) & UPDATE (PATCH)
    private fun showFormDialog(existing: TarifModel?) {
        val isEdit = existing != null
        val layout = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 24, 48, 12)
        }

        val etNama = EditText(requireContext()).apply {
            hint = "Nama Layanan (contoh: Cuci & Lipat)"
            setText(existing?.nama_layanan ?: "")
        }
        val etDeskripsi = EditText(requireContext()).apply {
            hint = "Deskripsi singkat layanan"
            setText(existing?.deskripsi ?: "")
        }
        val etHarga = EditText(requireContext()).apply {
            hint = "Harga (contoh: Rp 7.000 / kg)"
            setText(existing?.harga ?: "")
        }

        layout.addView(etNama)
        layout.addView(etDeskripsi)
        layout.addView(etHarga)

        AlertDialog.Builder(requireContext())
            .setTitle(if (isEdit) "Edit Tarif Layanan" else "Tambah Tarif Baru")
            .setView(layout)
            .setPositiveButton("Simpan") { _, _ ->
                val nama = etNama.text.toString().trim()
                val deskripsi = etDeskripsi.text.toString().trim()
                val harga = etHarga.text.toString().trim()

                if (nama.isEmpty() || harga.isEmpty()) {
                    Toast.makeText(requireContext(), "Nama layanan & harga wajib diisi!", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                lifecycleScope.launch {
                    try {
                        if (isEdit && existing?.id != null) {
                            val updates = mapOf(
                                "nama_layanan" to nama,
                                "deskripsi" to deskripsi,
                                "harga" to harga
                            )
                            val res = SupabaseApiClient.apiService.updateTarif("eq.${existing.id}", updates)
                            if (res.isSuccessful) {
                                Toast.makeText(requireContext(), "Tarif diperbarui!", Toast.LENGTH_SHORT).show()
                                loadTarif()
                            }
                        } else {
                            val baru = TarifModel(
                                nama_layanan = nama,
                                deskripsi = deskripsi,
                                harga = harga
                            )
                            val res = SupabaseApiClient.apiService.createTarif(baru)
                            if (res.isSuccessful) {
                                Toast.makeText(requireContext(), "Tarif ditambahkan!", Toast.LENGTH_SHORT).show()
                                loadTarif()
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
    private fun confirmDelete(item: TarifModel) {
        val id = item.id ?: return
        AlertDialog.Builder(requireContext())
            .setTitle("Hapus Tarif")
            .setMessage("Yakin ingin menghapus layanan ${item.nama_layanan}?")
            .setPositiveButton("Hapus") { _, _ ->
                lifecycleScope.launch {
                    try {
                        val res = SupabaseApiClient.apiService.deleteTarif("eq.$id")
                        if (res.isSuccessful) {
                            Toast.makeText(requireContext(), "Tarif dihapus!", Toast.LENGTH_SHORT).show()
                            loadTarif()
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

    inner class TarifCrudAdapter(
        private val items: List<TarifModel>,
        private val onEdit: (TarifModel) -> Unit,
        private val onDelete: (TarifModel) -> Unit
    ) : RecyclerView.Adapter<TarifCrudAdapter.VH>() {

        inner class VH(val b: ItemCrudTarifBinding) : RecyclerView.ViewHolder(b.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            val b = ItemCrudTarifBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return VH(b)
        }

        override fun onBindViewHolder(holder: VH, position: Int) {
            val item = items[position]
            holder.b.tvNamaLayanan.text = item.nama_layanan
            holder.b.tvHargaTarif.text = item.harga
            holder.b.tvDeskripsiTarif.text = item.deskripsi ?: "-"
            holder.b.btnEditTarif.setOnClickListener { onEdit(item) }
            holder.b.btnHapusTarif.setOnClickListener { onDelete(item) }
        }

        override fun getItemCount() = items.size
    }
}