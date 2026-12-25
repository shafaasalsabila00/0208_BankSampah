package com.example.banksampah.data.model

import com.google.gson.annotations.SerializedName

data class Hadiah(
    val id: Int,
    val nama: String,
    @SerializedName("poin_dibutuhkan") val poinDibutuhkan: Int,
    val stok: Int
)

data class HadiahListResponse(
    val data: List<Hadiah>
)

data class HadiahRequest(
    val nama: String,
    @SerializedName("poin_dibutuhkan") val poinDibutuhkan: Int,
    val stok: Int
)