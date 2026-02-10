package com.example.cryptotrackerpro.data.network

import retrofit2.Response
import retrofit2.http.Body // Imp
import retrofit2.http.GET
import retrofit2.http.POST // Imp
import retrofit2.http.Path

interface ApiService {

    @POST("register")
    suspend fun register(@Body request: AuthRequest): Response<RegisterResponse>

    @POST("login")
    suspend fun login(@Body request: AuthRequest): Response<LoginResponse>

    @GET("prices")
    suspend fun getCryptos(): Response<List<CryptoResponse>>

    @GET("history/{symbol}")
    suspend fun getHistory(@Path("symbol") symbol: String): Response<List<List<Double>>>

    @GET("predict/{symbol}")
    suspend fun getPrediction(@Path("symbol") symbol: String): Response<PredictionResponse>
}