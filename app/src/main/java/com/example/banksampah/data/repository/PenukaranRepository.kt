package com.example.banksampah.data.repository

import com.example.banksampah.data.model.MessageResponse
import com.example.banksampah.data.model.Penukaran
import com.example.banksampah.data.model.PenukaranCreateResponse
import com.example.banksampah.data.model.PenukaranRequest
import com.example.banksampah.data.model.StatusPenukaranRequest
import com.example.banksampah.data.remote.PenukaranApiService
import com.example.banksampah.data.remote.RetrofitClient

class PenukaranRepository(
    private val api: PenukaranApiService = RetrofitClient.penukaranApi
) {

    suspend fun getAll(search: String): Result<List<Penukaran>> =
        panggilApi { api.getAll(search.ifBlank { null }) }.map { it.data }

    suspend fun create(hadiahId: Int): Result<PenukaranCreateResponse> =
        panggilApi { api.create(PenukaranRequest(hadiahId)) }

    suspend fun updateStatus(id: Int, status: String): Result<MessageResponse> =
        panggilApi { api.updateStatus(id, StatusPenukaranRequest(status)) }

    suspend fun delete(id: Int): Result<MessageResponse> =
        panggilApi { api.delete(id) }
}