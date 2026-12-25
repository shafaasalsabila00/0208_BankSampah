package com.example.banksampah.data.remote

import com.example.banksampah.data.model.HadiahListResponse
import com.example.banksampah.data.model.HadiahRequest
import com.example.banksampah.data.model.MessageResponse
import retrofit2.Response
import retrofit2.http.*

interface HadiahApiService {

    @GET("hadiah")
    suspend fun getAll(@Query("search") search: String? = null): Response<HadiahListResponse>

    @POST("hadiah")
    suspend fun create(@Body request: HadiahRequest): Response<MessageResponse>

    @PUT("hadiah/{id}")
    suspend fun update(
        @Path("id") id: Int,
        @Body request: HadiahRequest
    ): Response<MessageResponse>

    @DELETE("hadiah/{id}")
    suspend fun delete(@Path("id") id: Int): Response<MessageResponse>
}