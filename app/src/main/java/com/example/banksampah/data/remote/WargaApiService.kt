package com.example.banksampah.data.remote

import com.example.banksampah.data.model.MessageResponse
import com.example.banksampah.data.model.WargaListResponse
import com.example.banksampah.data.model.WargaRequest
import retrofit2.Response
import retrofit2.http.*

interface WargaApiService {

    @GET("warga")
    suspend fun getAll(@Query("search") search: String? = null): Response<WargaListResponse>

    @POST("warga")
    suspend fun create(@Body request: WargaRequest): Response<MessageResponse>

    @PUT("warga/{id}")
    suspend fun update(
        @Path("id") id: Int,
        @Body request: WargaRequest
    ): Response<MessageResponse>

    @DELETE("warga/{id}")
    suspend fun delete(@Path("id") id: Int): Response<MessageResponse>
}