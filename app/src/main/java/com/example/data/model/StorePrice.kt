package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "store_prices")
data class StorePrice(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val normalizedKey: String, // e.g. "chicken breast", "milk", "eggs", "cheerios"
    val displayName: String,
    val storeName: String, // "Publix", "Aldi", "Walmart", "Winn-Dixie"
    val brandName: String = "",
    val packagePrice: Double,
    val packageOz: Double, // total ounces in package
    val isBogo: Boolean = false,
    val bogoDetails: String? = null,
    val effectivePrice: Double = packagePrice, // adjusted for BOGO
    val unitLabel: String = "oz",
    val inStock: Boolean = true,
    val lastUpdated: Long = System.currentTimeMillis()
) {
    // Strictly calculate price per ounce ($/oz)
    val pricePerOz: Double
        get() = if (packageOz > 0.0) effectivePrice / packageOz else 0.0

    // Strictly calculate price per pound ($/lb)
    val pricePerLb: Double
        get() = pricePerOz * 16.0
}
