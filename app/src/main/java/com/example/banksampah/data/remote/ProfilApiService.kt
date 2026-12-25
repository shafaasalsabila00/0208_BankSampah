package com.example.banksampah.data.remote

import com.example.banksampah.data.model.ProfilResponse
import retrofit2.Response
import retrofit2.http.GET

interface ProfilApiService {

    @GET("profil")
    suspend fun getProfil(): Response<ProfilResponse>
}