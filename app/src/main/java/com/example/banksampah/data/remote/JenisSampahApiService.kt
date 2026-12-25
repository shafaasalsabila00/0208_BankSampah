package com.example.banksampah.data.remote

import com.example.banksampah.data.model.JenisSampahListResponse
import com.example.banksampah.data.model.JenisSampahRequest
import com.example.banksampah.data.model.MessageResponse
import retrofit2.Response
import retrofit2.http.*

interface JenisSampahApiService {

    @GET("jenis-sampah")
    suspend fun getAll(@Query("search") search: String? = null): Response<JenisSampahListResponse>

    @POST("jenis-sampah")
    suspend fun create(@Body request: JenisSampahRequest): Response<MessageResponse>

    @PUT("jenis-sampah/{id}")
    suspend fun update(
        @Path("id") id: Int,
        @Body request: JenisSampahRequest
    ): Response<MessageResponse>

    @DELETE("jenis-sampah/{id}")
    suspend fun delete(@Path("id") id: Int): Response<MessageResponse>
}