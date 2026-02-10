package com.example.cryptotrackerpro.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

// @Entity dice a Room che questa classe è una tabella
@Entity(tableName = "crypto_table")
data class CryptoEntity(

    @PrimaryKey
    val symbol: String,
    val name: String,
    val price: Double,
    val change24h: Double,
    val lastUpdated: Long = System.currentTimeMillis() // Salviamo quando l'abbiamo aggiornato
)