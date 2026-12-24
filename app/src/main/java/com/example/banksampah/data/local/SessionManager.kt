package com.example.banksampah.data.local

import android.content.Context
import androidx.core.content.edit
import com.example.banksampah.data.model.LoginResponse

class SessionManager(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences("sesi_banksampah", Context.MODE_PRIVATE)

    val accessToken: String? get() = prefs.getString("access_token", null)
    val refreshToken: String? get() = prefs.getString("refresh_token", null)
    val role: String? get() = prefs.getString("role", null)
    val nama: String? get() = prefs.getString("nama", null)

    fun simpanSesi(data: LoginResponse) {
        prefs.edit {
            putString("access_token", data.accessToken)
            putString("refresh_token", data.refreshToken)
            putString("role", data.user.role)
            putString("nama", data.user.nama)
        }
    }

    fun simpanAccessToken(token: String) {
        prefs.edit { putString("access_token", token) }
    }

    fun hapusSesi() {
        prefs.edit { clear() }
    }
}