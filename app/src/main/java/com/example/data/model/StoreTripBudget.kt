package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "trip_budgets")
data class StoreTripBudget(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val storeName: String = "All Stores",
    val targetBudget: Double = 50.0,
    val currentSpent: Double = 0.0,
    val isTripActive: Boolean = false,
    val tripDate: Long = System.currentTimeMillis()
) {
    val remainingBudget: Double
        get() = targetBudget - currentSpent

    val percentUsed: Float
        get() = if (targetBudget > 0.0) ((currentSpent / targetBudget).toFloat()).coerceIn(0f, 2f) else 0f

    val isOverBudget: Boolean
        get() = currentSpent > targetBudget
}
