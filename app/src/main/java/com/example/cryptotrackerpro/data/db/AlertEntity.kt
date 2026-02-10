package com.example.cryptotrackerpro.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "alerts")
data class AlertEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val symbol: String,      // Es. "BTC"
    val targetPrice: Double, // Es. 80000.0
    val isGreaterThan: Boolean = true // true = avvisa se sale sopra, false = avvisa se scende sotto
)