package com.example.cryptotrackerpro.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow


@Dao
interface CryptoDao {

    // @Query per leggere tutti i dati.
    // Flow<> significa che la lista si aggiornerà automaticamente quando i dati cambiano.
    @Query("SELECT * FROM crypto_table ORDER BY name ASC")
    fun getAllCryptos(): Flow<List<CryptoEntity>>

    // @Insert per inserire una lista di crypto.
    // OnConflictStrategy.REPLACE: Se inserisco un "BTC" che esiste già, lo sostituisce.
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(cryptos: List<CryptoEntity>)

    // @Query per cancellare tutto (ci servirà per pulire)
    @Query("DELETE FROM crypto_table")
    suspend fun deleteAll()

    @Query("SELECT * FROM crypto_table")
    suspend fun getAllCryptosListSync(): List<CryptoEntity>
}