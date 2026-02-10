package com.example.cryptotrackerpro.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.cryptotrackerpro.data.db.AppDatabase
import com.example.cryptotrackerpro.data.db.CryptoEntity
import com.example.cryptotrackerpro.repository.CryptoRepository
import kotlinx.coroutines.launch

class CryptoViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: CryptoRepository
    val allCryptos: LiveData<List<CryptoEntity>>

    init {
        // 1. Ottieni il Database completo
        val db = AppDatabase.getDatabase(application)

        // 2. Passa ENTRAMBI i DAO al Repository
        repository = CryptoRepository(db.cryptoDao(), db.alertDao())

        allCryptos = repository.allCryptos.asLiveData()

        // Scarica i dati dal server appena l'app si avvia
        refreshDataFromServer()
    }
    fun forceRefresh() {
        refreshDataFromServer()
    }

    private fun refreshDataFromServer() {
        viewModelScope.launch {
            repository.refreshCryptos()
        }
    }
}