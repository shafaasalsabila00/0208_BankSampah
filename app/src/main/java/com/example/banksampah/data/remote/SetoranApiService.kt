package com.example.banksampah.data.remote

import com.example.banksampah.data.model.MessageResponse
import com.example.banksampah.data.model.SetoranListResponse
import com.example.banksampah.data.model.SetoranRequest
import retrofit2.Response
import retrofit2.http.*

interface SetoranApiService {

    @GET("setoran")
    suspend fun getAll(
        @Query("search") search: String? = null,
        @Query("tanggal") tanggal: String? = null
    ): Response<SetoranListResponse>

    @POST("setoran")
    suspend fun create(@Body request: SetoranRequest): Response<MessageResponse>

    @PUT("setoran/{id}")
    suspend fun update(
        @Path("id") id: Int,
        @Body request: SetoranRequest
    ): Response<MessageResponse>

    @DELETE("setoran/{id}")
    suspend fun delete(@Path("id") id: Int): Response<MessageResponse>
}