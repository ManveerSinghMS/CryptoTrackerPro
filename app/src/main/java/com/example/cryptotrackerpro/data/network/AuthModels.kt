package com.example.cryptotrackerpro.data.network

// inviamo al server per Login e Registrazione
data class AuthRequest(
    val username: String,
    val password: String
)

//  riceviamo dal server il Token
data class LoginResponse(
    val token: String
)

// riceviamo quando ci registriamo messaggio di successo
data class RegisterResponse(
    val message: String
)