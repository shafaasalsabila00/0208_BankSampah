package com.example.banksampah.data.repository

import com.example.banksampah.data.model.Hadiah
import com.example.banksampah.data.model.HadiahRequest
import com.example.banksampah.data.model.MessageResponse
import com.example.banksampah.data.remote.HadiahApiService
import com.example.banksampah.data.remote.RetrofitClient

class HadiahRepository(
    private val api: HadiahApiService = RetrofitClient.hadiahApi
) {

    suspend fun getAll(search: String): Result<List<Hadiah>> =
        panggilApi { api.getAll(search.ifBlank { null }) }.map { it.data }

    suspend fun create(request: HadiahRequest): Result<MessageResponse> =
        panggilApi { api.create(request) }

    suspend fun update(id: Int, request: HadiahRequest): Result<MessageResponse> =
        panggilApi { api.update(id, request) }

    suspend fun delete(id: Int): Result<MessageResponse> =
        panggilApi { api.delete(id) }
}