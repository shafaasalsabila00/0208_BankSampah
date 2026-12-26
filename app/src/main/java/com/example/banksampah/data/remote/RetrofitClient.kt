package com.example.banksampah.data.remote

import android.content.Context
import com.example.banksampah.data.local.SessionManager
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    private const val BASE_URL = "http://10.0.2.2:3000/api/"

    private lateinit var session: SessionManager

    fun init(context: Context) {
        session = SessionManager(context)
    }

    // Untuk login, register, refresh, dan logout
    private val publicRetrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val authApi: AuthApiService by lazy {
        publicRetrofit.create(AuthApiService::class.java)
    }

    // Untuk endpoint yang butuh token
    val privateRetrofit: Retrofit by lazy {
        val tambahToken = Interceptor { chain ->
            val token = session.accessToken
            val request = if (token == null) {
                chain.request()
            } else {
                chain.request().newBuilder()
                    .header("Authorization", "Bearer $token")
                    .build()
            }
            chain.proceed(request)
        }

        val client = OkHttpClient.Builder()
            .addInterceptor(tambahToken)
            .authenticator(TokenAuthenticator(session, authApi))
            .build()

        publicRetrofit.newBuilder()
            .client(client)
            .build()
    }

    val profilApi: ProfilApiService by lazy {
        privateRetrofit.create(ProfilApiService::class.java)
    }

    val jenisSampahApi: JenisSampahApiService by lazy {
        privateRetrofit.create(JenisSampahApiService::class.java)
    }

    val hadiahApi: HadiahApiService by lazy {
        privateRetrofit.create(HadiahApiService::class.java)
    }

    val wargaApi: WargaApiService by lazy {
        privateRetrofit.create(WargaApiService::class.java)
    }

    val setoranApi: SetoranApiService by lazy {
        privateRetrofit.create(SetoranApiService::class.java)
    }

    val penukaranApi: PenukaranApiService by lazy {
        privateRetrofit.create(PenukaranApiService::class.java)
    }
}