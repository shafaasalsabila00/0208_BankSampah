package com.example.banksampah.data.model

data class LoginResponse(
    val message: String,
    val accessToken: String,
    val refreshToken: String,
    val user: User
)