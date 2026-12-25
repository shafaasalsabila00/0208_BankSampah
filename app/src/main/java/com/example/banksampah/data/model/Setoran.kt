package com.example.banksampah.data.model

import com.google.gson.annotations.SerializedName

data class Setoran(
    val id: Int,
    @SerializedName("user_id") val userId: Int,
    @SerializedName("nama_warga") val namaWarga: String,
    @SerializedName("jenis_sampah_id") val jenisSampahId: Int,
    @SerializedName("nama_jenis_sampah") val namaJenisSampah: String,
    @SerializedName("berat_kg") val beratKg: String,
    @SerializedName("poin_didapat") val poinDidapat: Int,
    @SerializedName("foto_bukti") val fotoBukti: String?,
    val tanggal: String
)

data class SetoranListResponse(
    val data: List<Setoran>
)

data class SetoranRequest(
    @SerializedName("user_id") val userId: Int,
    @SerializedName("jenis_sampah_id") val jenisSampahId: Int,
    @SerializedName("berat_kg") val beratKg: Double,
    val tanggal: String,
    @SerializedName("foto_bukti") val fotoBukti: String?
)