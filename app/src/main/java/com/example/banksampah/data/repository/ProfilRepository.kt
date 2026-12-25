package com.example.banksampah.data.repository

import com.example.banksampah.data.model.Profil
import com.example.banksampah.data.remote.ProfilApiService
import com.example.banksampah.data.remote.RetrofitClient
import java.io.IOException

class ProfilRepository(
    private val api: ProfilApiService = RetrofitClient.profilApi
) {

    suspend fun getProfil(): Result<Profil> {
        return try {
            val response = api.getProfil()
            val body = response.body()
            if (response.isSuccessful && body != null) {
                Result.success(body.data)
            } else {
                Result.failure(Exception("Gagal memuat profil (${response.code()})."))
            }
        } catch (e: IOException) {
            Result.failure(Exception("Tidak bisa terhubung ke server."))
        }
    }
}