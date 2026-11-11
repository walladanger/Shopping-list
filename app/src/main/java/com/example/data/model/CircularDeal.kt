package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "circular_deals")
data class CircularDeal(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val storeName: String, // "Publix", "Aldi", "Walmart", "Winn-Dixie"
    val title: String,
    val description: String = "",
    val category: String = GroceryCategory.OTHER.name,
    val dealType: String = "BOGO", // "BOGO", "HALF_OFF", "WEEKLY_SPECIAL", "ROLLBACK"
    val dealPrice: Double = 0.0,
    val originalPrice: Double = 0.0,
    val packageOz: Double = 16.0,
    val validDateRange: String = "Active This Week",
    val startDate: Long = System.currentTimeMillis() - 86400000L * 2,
    val endDate: Long = System.currentTimeMillis() + 86400000L * 5,
    val isBogo: Boolean = true,
    val isFavoriteMatch: Boolean = false,
    val autoAddedToList: Boolean = false
) {
    val pricePerOz: Double
        get() = if (packageOz > 0.0 && dealPrice > 0.0) dealPrice / packageOz else 0.0

    val pricePerLb: Double
        get() = pricePerOz * 16.0

    val savingsText: String
        get() = when (dealType) {
            "BOGO" -> "Buy 1 Get 1 FREE"
            "HALF_OFF" -> "50% OFF"
            "ROLLBACK" -> "Save $${String.format("%.2f", originalPrice - dealPrice)}"
            else -> "Weekly Special"
        }
}
