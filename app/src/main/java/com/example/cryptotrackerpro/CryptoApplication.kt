package com.example.cryptotrackerpro

import android.app.Application
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.cryptotrackerpro.worker.CryptoWorker
import java.util.concurrent.TimeUnit

class CryptoApplication : Application() {
    override fun onCreate() {
        super.onCreate()

        // Configura il Worker per girare ogni 15 minuti
        val workRequest = PeriodicWorkRequestBuilder<CryptoWorker>(15, TimeUnit.MINUTES)
            .build()

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "UpdateCryptoPrices",
            ExistingPeriodicWorkPolicy.KEEP,
            workRequest
        )
    }
}