package com.example.data.local

import androidx.room.*
import com.example.data.model.StoreTripBudget
import kotlinx.coroutines.flow.Flow

@Dao
interface StoreTripBudgetDao {
    @Query("SELECT * FROM trip_budgets WHERE storeName = :storeName LIMIT 1")
    fun getBudgetForStore(storeName: String): Flow<StoreTripBudget?>

    @Query("SELECT * FROM trip_budgets WHERE isTripActive = 1 LIMIT 1")
    fun getActiveBudget(): Flow<StoreTripBudget?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveBudget(budget: StoreTripBudget)

    @Query("UPDATE trip_budgets SET currentSpent = :spent WHERE id = :id")
    suspend fun updateSpent(id: String, spent: Double)

    @Query("UPDATE trip_budgets SET isTripActive = :isActive WHERE id = :id")
    suspend fun setTripActive(id: String, isActive: Boolean)
}
