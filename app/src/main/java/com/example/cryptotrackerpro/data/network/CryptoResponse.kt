package com.example.cryptotrackerpro.data.network

// I nomi ora corrispondono ESATTAMENTE al JSON del server Flask
data class CryptoResponse(
    val symbol: String,
    val name: String,
    val price: Double,
    val change24h: Double
)