package com.example.cryptotrackerpro.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface AlertDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlert(alert: AlertEntity)

    @Query("SELECT * FROM alerts")
    suspend fun getAllAlerts(): List<AlertEntity>

    @Delete
    suspend fun deleteAlert(alert: AlertEntity)

    // Controlla se abbiamo già un alert per questa moneta (opzionale, per evitare duplicati)
    @Query("SELECT * FROM alerts WHERE symbol = :symbol LIMIT 1")
    suspend fun getAlertBySymbol(symbol: String): AlertEntity?
}