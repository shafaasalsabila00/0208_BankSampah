package com.example.banksampah.data.remote

import com.example.banksampah.data.model.MessageResponse
import com.example.banksampah.data.model.PenukaranCreateResponse
import com.example.banksampah.data.model.PenukaranListResponse
import com.example.banksampah.data.model.PenukaranRequest
import com.example.banksampah.data.model.StatusPenukaranRequest
import retrofit2.Response
import retrofit2.http.*

interface PenukaranApiService {

    @GET("penukaran")
    suspend fun getAll(@Query("search") search: String? = null): Response<PenukaranListResponse>

    @POST("penukaran")
    suspend fun create(@Body request: PenukaranRequest): Response<PenukaranCreateResponse>

    @PUT("penukaran/{id}/status")
    suspend fun updateStatus(
        @Path("id") id: Int,
        @Body request: StatusPenukaranRequest
    ): Response<MessageResponse>

    @DELETE("penukaran/{id}")
    suspend fun delete(@Path("id") id: Int): Response<MessageResponse>
}