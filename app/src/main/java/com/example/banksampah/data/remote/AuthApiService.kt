package com.example.banksampah.data.remote

import com.example.banksampah.data.model.RefreshTokenRequest
import com.example.banksampah.data.model.LoginRequest
import com.example.banksampah.data.model.LoginResponse
import com.example.banksampah.data.model.MessageResponse
import com.example.banksampah.data.model.RegisterRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST
import com.example.banksampah.data.model.RefreshResponse
import retrofit2.Call

interface AuthApiService {

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<MessageResponse>

    @POST("auth/logout")
    suspend fun logout(@Body request: RefreshTokenRequest): Response<MessageResponse>

    @POST("auth/refresh")
    fun refresh(@Body request: RefreshTokenRequest): Call<RefreshResponse>
}