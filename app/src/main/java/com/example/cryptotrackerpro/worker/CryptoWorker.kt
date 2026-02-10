package com.example.cryptotrackerpro.worker

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.cryptotrackerpro.R
import com.example.cryptotrackerpro.data.db.AppDatabase
import com.example.cryptotrackerpro.repository.CryptoRepository

class CryptoWorker(
    context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        Log.d("CryptoWorker", "Inizio lavoro in background...")

        val database = AppDatabase.getDatabase(applicationContext)
        val alertDao = database.alertDao()


        val repository = CryptoRepository(database.cryptoDao(), alertDao)

        try {
            // 2. Scarica i nuovi prezzi da Internet
            repository.refreshCryptos()

            // 3. Controlla gli Alert
            val alerts = alertDao.getAllAlerts()
            val cryptos = database.cryptoDao().getAllCryptosListSync()

            for (alert in alerts) {
                val crypto = cryptos.find { it.symbol == alert.symbol }
                if (crypto != null) {


                    val conditionMet = if (alert.isGreaterThan) {
                        // Caso "Sale Sopra": Prezzo attuale > Target
                        crypto.price > alert.targetPrice
                    } else {
                        // Caso "Scende Sotto": Prezzo attuale < Target
                        crypto.price < alert.targetPrice
                    }

                    if (conditionMet) {

                        val tipo = if(alert.isGreaterThan) "SALITO sopra" else "SCESO sotto"

                        sendNotification(alert.symbol, crypto.price, tipo)

                        alertDao.deleteAlert(alert)
                    }
                }
            }

            return Result.success()
        } catch (e: Exception) {
            Log.e("CryptoWorker", "Errore: ${e.message}")
            return Result.retry()
        }
    }

    private fun sendNotification(symbol: String, price: Double, tipo: String) {
        val channelId = "crypto_alerts"
        val context = applicationContext

        // Crea il canale
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(channelId, "Avvisi Prezzi", NotificationManager.IMPORTANCE_HIGH)
            val manager = context.getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }

        // Controlla permesso
        if (ActivityCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            return
        }

        // Crea la notifica
        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Alert $symbol! 🔔")
            .setContentText("Il prezzo è $tipo i $${price}") // Messaggio dinamico
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()

        NotificationManagerCompat.from(context).notify(symbol.hashCode(), notification)
    }
}