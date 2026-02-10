package com.example.cryptotrackerpro.data

import com.example.cryptotrackerpro.data.db.CryptoEntity
import com.example.cryptotrackerpro.data.network.CryptoResponse

// Converte un singolo oggetto di rete in un oggetto di database
fun CryptoResponse.toEntity(): CryptoEntity {
    return CryptoEntity(
        symbol = this.symbol,
        name = this.name,
        price = this.price,
        change24h = this.change24h,
        lastUpdated = System.currentTimeMillis()
    )
}

// Converte una lista di oggetti di rete in una lista di oggetti di database
fun List<CryptoResponse>.toEntityList(): List<CryptoEntity> {
    // 'map' applica la funzione 'toEntity()' a ogni elemento della lista
    return this.map { it.toEntity() }
}