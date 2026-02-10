package com.example.cryptotrackerpro.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.cryptotrackerpro.data.db.AppDatabase
import com.example.cryptotrackerpro.repository.CryptoRepository
import kotlinx.coroutines.launch

class CryptoDetailViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: CryptoRepository

    // Dati per il grafico
    private val _chartData = MutableLiveData<List<List<Double>>?>()
    val chartData: MutableLiveData<List<List<Double>>?> = _chartData

    init {
//        Ottieni il Database completo
         val db = AppDatabase.getDatabase(application)

        // Passa ENTRAMBI i DAO al Repository
        repository = CryptoRepository(db.cryptoDao(), db.alertDao())
    }

    // Scarica lo storico per il grafico
    fun fetchHistory(symbol: String) {
        viewModelScope.launch {
            Log.d("DetailViewModel", "Fetching history for $symbol")
            val data = repository.getHistory(symbol)
            if (data != null) {
                _chartData.postValue(data)
            } else {
                Log.e("DetailViewModel", "Dati storici non trovati")
            }
        }
    }

    // Crea un nuovo alert
    fun createAlert(symbol: String, price: Double, isGreaterThan: Boolean) {
        viewModelScope.launch {
            repository.addAlert(symbol, price, isGreaterThan)
        }
    }

    private val _prediction = MutableLiveData<com.example.cryptotrackerpro.data.network.PredictionResponse?>()
    val prediction: LiveData<com.example.cryptotrackerpro.data.network.PredictionResponse?> = _prediction

    // Funzione da chiamare
    fun fetchPrediction(symbol: String) {
        viewModelScope.launch {
            val result = repository.getPrediction(symbol)
            _prediction.postValue(result)
        }
    }
}