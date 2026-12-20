package com.dev.bankdemo.network

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

data class NetworkConfig(
    val baseUrl: String,
    val timeoutSeconds: Long = 30L,
    val tokenProvider: () -> String?
)

object NetworkClient {
    fun createRetrofit(config: NetworkConfig): Retrofit {
        val okHttp = OkHttpClient.Builder()
            .connectTimeout(config.timeoutSeconds, TimeUnit.SECONDS)
            .readTimeout(config.timeoutSeconds, TimeUnit.SECONDS)
            .addInterceptor { chain ->
                val req = chain.request().newBuilder()
                config.tokenProvider()?.let { token ->
                    req.addHeader("Authorization", "Bearer $token")
                }
                chain.proceed(req.build())
            }
            .build()

        return Retrofit.Builder()
            .baseUrl(config.baseUrl)
            .client(okHttp)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }
}