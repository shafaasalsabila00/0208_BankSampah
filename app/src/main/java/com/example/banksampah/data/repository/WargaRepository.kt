package com.example.banksampah.data.repository

import com.example.banksampah.data.model.MessageResponse
import com.example.banksampah.data.model.Warga
import com.example.banksampah.data.model.WargaRequest
import com.example.banksampah.data.remote.RetrofitClient
import com.example.banksampah.data.remote.WargaApiService

class WargaRepository(
    private val api: WargaApiService = RetrofitClient.wargaApi
) {

    suspend fun getAll(search: String): Result<List<Warga>> =
        panggilApi { api.getAll(search.ifBlank { null }) }.map { it.data }

    suspend fun create(request: WargaRequest): Result<MessageResponse> =
        panggilApi { api.create(request) }

    suspend fun update(id: Int, request: WargaRequest): Result<MessageResponse> =
        panggilApi { api.update(id, request) }

    suspend fun delete(id: Int): Result<MessageResponse> =
        panggilApi { api.delete(id) }
}