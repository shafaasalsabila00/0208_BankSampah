package com.example.banksampah.data.model

import com.google.gson.annotations.SerializedName

data class Penukaran(
    val id: Int,
    @SerializedName("user_id") val userId: Int,
    @SerializedName("nama_warga") val namaWarga: String,
    @SerializedName("hadiah_id") val hadiahId: Int,
    @SerializedName("nama_hadiah") val namaHadiah: String,
    @SerializedName("poin_dipakai") val poinDipakai: Int,
    val status: String,
    val tanggal: String
)

data class PenukaranListResponse(
    val data: List<Penukaran>
)

data class PenukaranRequest(
    @SerializedName("hadiah_id") val hadiahId: Int
)

data class PenukaranResult(
    val id: Int,
    @SerializedName("poin_dipakai") val poinDipakai: Int,
    @SerializedName("saldo_poin") val saldoPoin: Int
)

data class PenukaranCreateResponse(
    val message: String,
    val data: PenukaranResult
)

data class StatusPenukaranRequest(
    val status: String
)