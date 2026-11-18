package com.example.snaoreo.golaundry.model

// Model untuk RecyclerView (Paket & Promo)
data class PromoLaundryModel(
    val title: String,
    val description: String,
    val price: String,
    val badge: String,
    val iconRes: Int = com.example.snaoreo.R.drawable.logo_golaundry
)

// Model untuk CustomAdapter ListView (Status Pesanan)
data class OrderStatusModel(
    val invoiceId: String,
    val serviceName: String,
    val status: String,
    val estimasi: String
)