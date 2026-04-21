package com.example.vehiculositla.data.api

import com.example.vehiculositla.VehiculosApp
import com.example.vehiculositla.data.models.ApiResponse
import com.example.vehiculositla.data.models.AuthResponse
import com.google.gson.Gson
import kotlinx.coroutines.runBlocking
import okhttp3.*
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val authInterceptor = Interceptor { chain ->
        val request = chain.request()
        val builder = request.newBuilder()
        
        // Si no tiene Authorization header y estamos logueados, lo agregamos
        if (request.header("Authorization") == null) {
            val token = VehiculosApp.session.getToken()
            if (token != null) {
                builder.header("Authorization", "Bearer $token")
            }
        }

        val response = chain.proceed(builder.build())
        
        // El Authenticator se encargará del 401, pero si falla el refresh, 
        // o si es una petición que no debe reintentarse, podemos manejarlo aquí
        if (response.code == 401) {
            // Podríamos querer notificar aquí si el Authenticator falló
        }
        
        response
    }

    private val tokenAuthenticator = Authenticator { _, response ->
        if (response.code == 401) {
            // Evitar recursión si la petición que falló ya era un refresh
            if (response.request.url.encodedPath.contains("auth/refresh")) {
                SessionExpiredHandler.notifyExpired()
                return@Authenticator null
            }

            val refreshToken = VehiculosApp.session.getRefreshToken()
            if (refreshToken != null) {
                synchronized(this) {
                    val newToken = runBlocking {
                        refreshAccessToken(refreshToken)
                    }

                    if (newToken != null) {
                        return@Authenticator response.request.newBuilder()
                            .header("Authorization", "Bearer $newToken")
                            .build()
                    }
                }
            }
            
            // Si llegamos aquí, el refresh falló o no había token
            SessionExpiredHandler.notifyExpired()
        }
        null
    }

    private suspend fun refreshAccessToken(refreshToken: String): String? {
        return try {
            val datax = Gson().toJson(mapOf("refreshToken" to refreshToken))
            val response = api.refreshToken(datax)
            if (response.isSuccessful && response.body()?.success == true) {
                val authData = response.body()?.data
                if (authData?.token != null && authData.refreshToken != null) {
                    VehiculosApp.session.updateToken(authData.token, authData.refreshToken)
                    authData.token
                } else null
            } else null
        } catch (e: Exception) {
            null
        }
    }

    private val client = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .addInterceptor(authInterceptor)
        .authenticator(tokenAuthenticator)
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    val api: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(ApiConstants.BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
