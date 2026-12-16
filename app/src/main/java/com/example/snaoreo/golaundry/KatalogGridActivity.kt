package com.example.snaoreo.golaundry

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.GridView
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.snaoreo.R

data class LayananGridItem(
    val nama: String,
    val harga: String,
    val estimasi: String,
    val deskripsi: String,
    val keunggulan: String,
    val iconRes: Int
)

class KatalogGridActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_katalog_grid)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        findViewById<View>(R.id.btnBackGrid).setOnClickListener {
            finish()
        }

        val daftarLayanan = listOf(
            LayananGridItem(
                nama = "Cuci Komplit",
                harga = "Rp 7.000 / kg",
                estimasi = "Selesai 2 Hari",
                deskripsi = "Paket perawatan pakaian harian paling lengkap meliputi pencucian higienis, pengeringan mesin otomatis, setrika uap rapi, serta pemberian parfum tahan lama.",
                keunggulan = "✓ 1 Mesin khusus 1 pelanggan (tidak dicampur)\n✓ Setrika uap licin dan bebas kusut\n✓ Gratis plastik kemasan rapi & wangi",
                iconRes = R.drawable.ic_cuci_lipat
            ),
            LayananGridItem(
                nama = "Cuci Kering Lipat",
                harga = "Rp 5.000 / kg",
                estimasi = "Selesai 1 Hari",
                deskripsi = "Layanan praktis untuk pakaian santai, kaos, dan pakaian rumah tangga. Dicuci bersih dengan deterjen lembut, dikeringkan sempurna, dan dilipat rapi siap masuk lemari.",
                keunggulan = "✓ Hemat biaya untuk cucian rutin harian\n✓ Pengeringan 100% bebas bau matahari\n✓ Lipatan seragam & wangi segar",
                iconRes = R.drawable.ic_cuci_lipat
            ),
            LayananGridItem(
                nama = "Express 6 Jam",
                harga = "Rp 12.000 / kg",
                estimasi = "Kilat 6 Jam",
                deskripsi = "Layanan prioritas super cepat bagi Anda yang membutuhkan pakaian bersih, kering, setrika uap, dan wangi di hari yang sama dalam waktu 6 jam.",
                keunggulan = "✓ Antrian prioritas utama\n✓ Selesai dalam 6 jam sejak drop-off\n✓ Cocok untuk keperluan mendadak & perjalanan",
                iconRes = R.drawable.ic_tarif
            ),
            LayananGridItem(
                nama = "Bedcover & Selimut",
                harga = "Rp 25.000 / pcs",
                estimasi = "Selesai 3 Hari",
                deskripsi = "Pencucian khusus kapasitas drum besar untuk bedcover, selimut tebal, dan sprei agar serat kain tetap lembut, mengembang, dan bebas tungau.",
                keunggulan = "✓ Mesin cuci kapasitas besar khusus bedcover\n✓ Antibakteri & anti-tungau\n✓ Dikemas dalam tas pelindung debu",
                iconRes = R.drawable.ic_bedcover
            ),
            LayananGridItem(
                nama = "Cuci Sepatu",
                harga = "Rp 30.000 / psg",
                estimasi = "Selesai 2 Hari",
                deskripsi = "Perawatan deep cleaning menggunakan sikat khusus dan cairan pembersih aman sesuai material sepatu (kanvas, mesh, kulit sintetis, maupun sneakers).",
                keunggulan = "✓ Pembersihan menyeluruh bagian upper, midsole & tali\n✓ Aman tanpa merusak lem & warna sepatu\n✓ Pengeringan suhu ruang + anti-jamur",
                iconRes = R.drawable.ic_cuci_sepatu
            ),
            LayananGridItem(
                nama = "Dry Cleaning Jas",
                harga = "Rp 35.000 / pcs",
                estimasi = "Selesai 3 Hari",
                deskripsi = "Teknik pencucian khusus tanpa merusak struktur kain untuk pakaian formal seperti jas, blazer, kebaya, gaun pesta, dan bahan sensitif lainnya.",
                keunggulan = "✓ Menjaga bentuk bahu & serat kain sensitif\n✓ Finishing uap lembut + hanger eksklusif\n✓ Dilapisi cover plastik jas siap pakai",
                iconRes = R.drawable.ic_dry_cleaning
            )
        )

        val gridView = findViewById<GridView>(R.id.gvLayananLaundry)
        gridView.adapter = LayananGridAdapter(daftarLayanan)

        // Klik salah satu layanan -> Pindah ke Halaman DetailLayananActivity
        gridView.setOnItemClickListener { _, _, position, _ ->
            val item = daftarLayanan[position]
            val intent = Intent(this, DetailLayananActivity::class.java).apply {
                putExtra("NAMA", item.nama)
                putExtra("HARGA", item.harga)
                putExtra("ESTIMASI", item.estimasi)
                putExtra("DESKRIPSI", item.deskripsi)
                putExtra("KEUNGGULAN", item.keunggulan)
                putExtra("ICON", item.iconRes)
            }
            startActivity(intent)
        }
    }

    inner class LayananGridAdapter(private val items: List<LayananGridItem>) : BaseAdapter() {
        override fun getCount(): Int = items.size
        override fun getItem(position: Int): Any = items[position]
        override fun getItemId(position: Int): Long = position.toLong()

        override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
            val view = convertView ?: LayoutInflater.from(this@KatalogGridActivity)
                .inflate(R.layout.item_grid_layanan, parent, false)

            val item = items[position]
            view.findViewById<ImageView>(R.id.ivGridIcon).setImageResource(item.iconRes)
            view.findViewById<TextView>(R.id.tvGridNama).text = item.nama
            view.findViewById<TextView>(R.id.tvGridHarga).text = item.harga
            view.findViewById<TextView>(R.id.tvGridEstimasi).text = item.estimasi

            return view
        }
    }
}