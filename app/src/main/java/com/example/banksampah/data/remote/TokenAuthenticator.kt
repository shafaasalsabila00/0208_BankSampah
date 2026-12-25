package com.example.banksampah.data.remote

import com.example.banksampah.data.local.SessionManager
import com.example.banksampah.data.model.RefreshTokenRequest
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import java.io.IOException
import com.example.banksampah.data.local.SesiEvent

class TokenAuthenticator(
    private val session: SessionManager,
    private val refreshApi: AuthApiService
) : Authenticator {

    @Synchronized
    override fun authenticate(route: Route?, response: Response): Request? {
        val request = response.request()
        val headerLama = request.header("Authorization") ?: return null
        if (response.priorResponse() != null) return null

        val tokenSekarang = session.accessToken ?: return null
        if (headerLama != "Bearer $tokenSekarang") {
            return ulangi(request, tokenSekarang)
        }

        val refreshToken = session.refreshToken ?: return null
        val hasil = try {
            refreshApi.refresh(RefreshTokenRequest(refreshToken)).execute()
        } catch (e: IOException) {
            return null
        }

        val tokenBaru = hasil.body()?.accessToken
        if (hasil.isSuccessful && tokenBaru != null) {
            session.simpanAccessToken(tokenBaru)
            return ulangi(request, tokenBaru)
        }

        if (hasil.code() == 401) {
            session.hapusSesi()
            SesiEvent.berakhir.tryEmit(Unit)
        }
        return null
    }

    private fun ulangi(request: Request, token: String): Request =
        request.newBuilder().header("Authorization", "Bearer $token").build()
}