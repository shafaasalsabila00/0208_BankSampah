package com.example.banksampah.data.repository

import com.example.banksampah.data.model.MessageResponse
import com.google.gson.Gson
import retrofit2.Response
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException

suspend fun <T> panggilApi(request: suspend () -> Response<T>): Result<T> {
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