package com.example.cryptotrackerpro.data.network

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitInstance {

    // NOTA: '10.0.2.2' è l'indirizzo local
    private const val BASE_URL = "http://10.0.2.2:5000/"

    // Creiamo l'istanza di Retrofit
    private val retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    // Creiamo l'istanza del servizio API
    val api: ApiService by lazy {
        retrofit.create(ApiService::class.java)
    }
}