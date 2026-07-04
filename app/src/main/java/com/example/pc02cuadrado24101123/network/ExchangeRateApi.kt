package com.example.pc02cuadrado24101123.network

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path

data class ExchangeRateResponse(
    val base: String,
    val rates: Map<String, Double>
)

interface ExchangeRateApi {
    @GET("v4/latest/{base}")
    suspend fun getLatestRates(@Path("base") base: String): ExchangeRateResponse

    companion object {
        private const val BASE_URL = "https://api.exchangerate-api.com/"

        fun create(): ExchangeRateApi {
            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(ExchangeRateApi::class.java)
        }
    }
}
