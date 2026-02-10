package com.example.cryptotrackerpro.utils

import android.content.Context
import android.content.SharedPreferences

class TokenManager(context: Context) {
    // "prefs_token" è il nome arbitrario che ho scelto per il file XML interno.
    // Context.MODE_PRIVATE è fondamentale per la sicurezza: impedisce ad altre app di leggere questo token.
    private var prefs: SharedPreferences = context.getSharedPreferences("prefs_token", Context.MODE_PRIVATE)

    fun saveToken(token: String) {
        val editor = prefs.edit()
        editor.putString("USER_TOKEN", token)
        editor.apply()
    }

    fun getToken(): String? {
        return prefs.getString("USER_TOKEN", null)
    }

    fun clearToken() {
        val editor = prefs.edit()
        editor.remove("USER_TOKEN")
        editor.apply()
    }
}