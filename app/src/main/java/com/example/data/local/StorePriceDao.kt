package com.example.data.local

import androidx.room.*
import com.example.data.model.StorePrice
import kotlinx.coroutines.flow.Flow

@Dao
interface StorePriceDao {
    @Query("SELECT * FROM store_prices WHERE normalizedKey = :normalizedKey ORDER BY (effectivePrice / packageOz) ASC")
    fun getPricesForItem(normalizedKey: String): Flow<List<StorePrice>>

    @Query("SELECT * FROM store_prices WHERE normalizedKey LIKE '%' || :query || '%' OR displayName LIKE '%' || :query || '%' ORDER BY (effectivePrice / packageOz) ASC")
    fun searchPrices(query: String): Flow<List<StorePrice>>

    @Query("SELECT * FROM store_prices ORDER BY normalizedKey ASC")
    fun getAllPrices(): Flow<List<StorePrice>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPrices(prices: List<StorePrice>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPrice(price: StorePrice)

    @Query("SELECT COUNT(*) FROM store_prices")
    suspend fun getCount(): Int

    @Query("DELETE FROM store_prices")
    suspend fun deleteAll()
}
