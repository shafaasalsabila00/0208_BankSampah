package com.example.banksampah.data.repository

import com.example.banksampah.data.model.LoginRequest
import com.example.banksampah.data.model.LoginResponse
import com.example.banksampah.data.model.MessageResponse
import com.example.banksampah.data.model.RegisterRequest
import com.example.banksampah.data.remote.AuthApiService
import com.example.banksampah.data.remote.RetrofitClient
import com.google.gson.Gson
import retrofit2.Response
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException
import com.example.banksampah.data.model.RefreshTokenRequest

class AuthRepository(
    private val api: AuthApiService = RetrofitClient.authApi
) {

    suspend fun login(email: String, password: String): Result<LoginResponse> =
        kirim { api.login(LoginRequest(email, password)) }

    suspend fun register(nama: String, email: String, password: String): Result<MessageResponse> =
        kirim { api.register(RegisterRequest(nama, email, password)) }

    suspend fun logout(refreshToken: String): Result<MessageResponse> =
        kirim { api.logout(RefreshTokenRequest(refreshToken)) }

    private suspend fun <T> kirim(request: suspend () -> Response<T>): Result<T> {
        return try {
            val response = request()
            val body = response.body()
            if (response.isSuccessful && body != null) {
                Result.success(body)
            } else {
                val error = Gson().fromJson(response.errorBody()?.string(), MessageResponse::class.java)
                Result.failure(Exception(error?.message ?: "Permintaan gagal."))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: IOException) {
            Result.failure(Exception("Tidak bisa terhubung ke server."))
        } catch (e: Exception) {
            Result.failure(Exception("Terjadi kesalahan. Coba lagi."))
        }
    }
}