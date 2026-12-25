package com.example.banksampah.data.model

import com.google.gson.annotations.SerializedName

data class Warga(
    val id: Int,
    val nama: String,
    val email: String,
    @SerializedName("no_telepon") val noTelepon: String?,
    val alamat: String?,
    @SerializedName("saldo_poin") val saldoPoin: Int
)

data class WargaListResponse(
    val data: List<Warga>
)

data class WargaRequest(
    val nama: String,
    val email: String,
    @SerializedName("no_telepon") val noTelepon: String?,
    val alamat: String?
)