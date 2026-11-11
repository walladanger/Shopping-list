package com.example.data.local

import androidx.room.*
import com.example.data.model.CircularDeal
import kotlinx.coroutines.flow.Flow

@Dao
interface CircularDealDao {
    @Query("SELECT * FROM circular_deals ORDER BY isFavoriteMatch DESC, storeName ASC, title ASC")
    fun getAllDeals(): Flow<List<CircularDeal>>

    @Query("SELECT * FROM circular_deals WHERE storeName = :storeName ORDER BY isFavoriteMatch DESC, title ASC")
    fun getDealsForStore(storeName: String): Flow<List<CircularDeal>>

    @Query("SELECT * FROM circular_deals WHERE isBogo = 1 ORDER BY storeName ASC, title ASC")
    fun getBogoDeals(): Flow<List<CircularDeal>>

    @Query("SELECT * FROM circular_deals WHERE isFavoriteMatch = 1")
    fun getFavoriteMatchedDeals(): Flow<List<CircularDeal>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDeals(deals: List<CircularDeal>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDeal(deal: CircularDeal)

    @Update
    suspend fun updateDeal(deal: CircularDeal)

    @Query("UPDATE circular_deals SET isFavoriteMatch = :isMatched WHERE LOWER(title) LIKE '%' || :favoriteName || '%'")
    suspend fun updateFavoriteMatches(favoriteName: String, isMatched: Boolean)

    @Query("SELECT COUNT(*) FROM circular_deals")
    suspend fun getCount(): Int

    @Query("DELETE FROM circular_deals")
    suspend fun deleteAll()
}
