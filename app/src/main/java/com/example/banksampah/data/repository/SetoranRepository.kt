package com.example.banksampah.data.repository

import com.example.banksampah.data.model.MessageResponse
import com.example.banksampah.data.model.Setoran
import com.example.banksampah.data.model.SetoranRequest
import com.example.banksampah.data.remote.RetrofitClient
import com.example.banksampah.data.remote.SetoranApiService

class SetoranRepository(
    private val api: SetoranApiService = RetrofitClient.setoranApi
) {

    suspend fun getAll(search: String, tanggal: String): Result<List<Setoran>> =
        panggilApi {
            api.getAll(
                search = search.ifBlank { null },
                tanggal = tanggal.ifBlank { null }
            )
        }.map { it.data }

    suspend fun create(request: SetoranRequest): Result<MessageResponse> =
        panggilApi { api.create(request) }

    suspend fun update(id: Int, request: SetoranRequest): Result<MessageResponse> =
        panggilApi { api.update(id, request) }

    suspend fun delete(id: Int): Result<MessageResponse> =
        panggilApi { api.delete(id) }
}