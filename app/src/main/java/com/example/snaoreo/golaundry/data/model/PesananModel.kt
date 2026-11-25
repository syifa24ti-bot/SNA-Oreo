package com.example.snaoreo.golaundry.data.model

data class PesananModel(
    val id: Int? = null,
    val kode_pesanan: String,
    val layanan: String,
    val estimasi: String? = null,
    val total_harga: String? = null,
    val status: String = "Sedang Dicuci"
)