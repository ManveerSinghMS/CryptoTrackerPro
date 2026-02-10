package com.example.cryptotrackerpro.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.cryptotrackerpro.data.db.AppDatabase
import com.example.cryptotrackerpro.repository.CryptoRepository
import com.example.cryptotrackerpro.utils.TokenManager
import kotlinx.coroutines.launch

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: CryptoRepository
    private val tokenManager: TokenManager

    // LiveData per comunicare il risultato al Fragment
    private val _loginResult = MutableLiveData<Boolean?>()
    val loginResult: LiveData<Boolean?> = _loginResult

    private val _registerResult = MutableLiveData<Boolean?>()
    val registerResult: LiveData<Boolean?> = _registerResult

    init {
        //  Ottieni il Database completo
        val db = AppDatabase.getDatabase(application)

        // Passa ENTRAMBI i DAO al Repository (CryptoDao e AlertDao)
        repository = CryptoRepository(db.cryptoDao(), db.alertDao())

        tokenManager = TokenManager(application)
    }

    fun login(user: String, pass: String) {
        viewModelScope.launch {
            val token = repository.login(user, pass)
            if (token != null) {
                // Login riuscito! Salviamo il token
                tokenManager.saveToken(token)
                _loginResult.postValue(true)
            } else {
                // Login fallito
                _loginResult.postValue(false)
            }
        }
    }

    fun register(user: String, pass: String) {
        viewModelScope.launch {
            val success = repository.register(user, pass)
            _registerResult.postValue(success)
        }
    }
}