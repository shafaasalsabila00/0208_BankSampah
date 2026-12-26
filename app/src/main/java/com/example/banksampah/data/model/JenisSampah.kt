package com.example.banksampah.data.model

import com.google.gson.annotations.SerializedName

data class JenisSampah(
    val id: Int,
    val nama: String,
    @SerializedName("poin_per_kg") val poinPerKg: Int,
    val deskripsi: String?
)

data class JenisSampahListResponse(
    val data: List<JenisSampah>
)

data class JenisSampahRequest(
    val nama: String,
    @SerializedName("poin_per_kg") val poinPerKg: Int,
    val deskripsi: String?
)