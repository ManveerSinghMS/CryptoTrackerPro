package com.example.cryptotrackerpro.repository

import android.util.Log
import com.example.cryptotrackerpro.data.db.AlertDao
import com.example.cryptotrackerpro.data.db.AlertEntity
import com.example.cryptotrackerpro.data.db.CryptoDao
import com.example.cryptotrackerpro.data.network.AuthRequest
import com.example.cryptotrackerpro.data.network.PredictionResponse
import com.example.cryptotrackerpro.data.network.RetrofitInstance
import com.example.cryptotrackerpro.data.toEntityList

class CryptoRepository(
    private val cryptoDao: CryptoDao,
    private val alertDao: AlertDao
) {

    private val api = RetrofitInstance.api

    //  LISTA CRYPTO (Flow dal DB)
    val allCryptos = cryptoDao.getAllCryptos()

    //  AGGIORNA PREZZI (Scarica da internet ->Salva nel DB)
    suspend fun refreshCryptos() {
        try {
            val response = api.getCryptos()
            if (response.isSuccessful) {
                val cryptoListFromApi = response.body()
                if (cryptoListFromApi != null) {
                    val entities = cryptoListFromApi.toEntityList()
                    // Cancella i vecchi dati prima di inserire i nuovi
                    cryptoDao.deleteAll()
                    cryptoDao.insertAll(entities)
                    Log.d("CryptoRepository", "Dati aggiornati dal server")
                }
            } else {
                Log.e("CryptoRepository", "Errore rete: ${response.code()}")
            }
        } catch (e: Exception) {
            Log.e("CryptoRepository", "Fallimento fetch dati: ${e.message}")
        }
    }

    //  STORICO (Per il Grafico)
    suspend fun getHistory(symbol: String): List<List<Double>>? {
        try {
            val response = api.getHistory(symbol)
            if (response.isSuccessful) {
                return response.body()
            } else {
                Log.e("CryptoRepository", "Errore storico: ${response.code()}")
            }
        } catch (e: Exception) {
            Log.e("CryptoRepository", "Fallimento fetch storico: ${e.message}")
        }
        return null
    }

    //  LOGIN
    suspend fun login(user: String, pass: String): String? {
        try {
            val request = AuthRequest(user, pass)
            val response = api.login(request)
            if (response.isSuccessful) {
                return response.body()?.token
            }
        } catch (e: Exception) {
            Log.e("Auth", "Login error: ${e.message}")
        }
        return null
    }

    //  REGISTRAZIONE
    suspend fun register(user: String, pass: String): Boolean {
        try {
            val request = AuthRequest(user, pass)
            val response = api.register(request)
            return response.isSuccessful
        } catch (e: Exception) {
            Log.e("Auth", "Register error: ${e.message}")
        }
        return false
    }

    //  AGGIUNGI ALERT
    suspend fun addAlert(symbol: String, targetPrice: Double, isGreaterThan: Boolean) {
        val alert = AlertEntity(symbol = symbol, targetPrice = targetPrice, isGreaterThan = isGreaterThan)
        alertDao.insertAlert(alert)
        Log.d("Repository", "Alert salvato per $symbol a $$targetPrice")
    }

    // Funzione per chiamare l'AI
    suspend fun getPrediction(symbol: String): PredictionResponse? {
        try {
            val response = api.getPrediction(symbol)
            if (response.isSuccessful) {
                return response.body()
            }
        } catch (e: Exception) {
            Log.e("Repository", "Errore ML: ${e.message}")
        }
        return null
    }
}