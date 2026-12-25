package com.example.banksampah.data.repository

import com.example.banksampah.data.model.JenisSampah
import com.example.banksampah.data.model.JenisSampahRequest
import com.example.banksampah.data.model.MessageResponse
import com.example.banksampah.data.remote.JenisSampahApiService
import com.example.banksampah.data.remote.RetrofitClient

class JenisSampahRepository(
    private val api: JenisSampahApiService = RetrofitClient.jenisSampahApi
) {

    suspend fun getAll(search: String): Result<List<JenisSampah>> =
        panggilApi { api.getAll(search.ifBlank { null }) }.map { it.data }

    suspend fun create(request: JenisSampahRequest): Result<MessageResponse> =
        panggilApi { api.create(request) }

    suspend fun update(id: Int, request: JenisSampahRequest): Result<MessageResponse> =
        panggilApi { api.update(id, request) }

    suspend fun delete(id: Int): Result<MessageResponse> =
        panggilApi { api.delete(id) }
}