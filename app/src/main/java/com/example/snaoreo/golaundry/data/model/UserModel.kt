package com.example.snaoreo.golaundry.data.model

data class UserModel(
    val id: Int? = null,
    val nama_lengkap: String,
    val email: String,
    val username: String,
    val password: String,
    val tanggal_lahir: String? = null,
    val jenis_kelamin: String? = null
)