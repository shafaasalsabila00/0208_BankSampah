package com.example.banksampah.data.model

import com.google.gson.annotations.SerializedName

data class ProfilResponse(
    val data: Profil
)

data class Profil(
    val id: Int,
    val nama: String,
    val email: String,
    val role: String,
    @SerializedName("no_telepon") val noTelepon: String?,
    val alamat: String?,
    @SerializedName("saldo_poin") val saldoPoin: Int
)