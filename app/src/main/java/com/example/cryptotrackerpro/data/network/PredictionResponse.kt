package com.example.cryptotrackerpro.data.network

data class PredictionResponse(
    val symbol: String,
    val prediction: String, // "UP" o "DOWN"
    val will_go_up: Boolean,
    val confidence: Double  // Es. 75.5
)