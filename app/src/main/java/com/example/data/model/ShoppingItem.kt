package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "shopping_items")
data class ShoppingItem(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val name: String = "",
    val category: String = GroceryCategory.OTHER.name,
    val quantity: Double = 1.0,
    val unit: String = MeasurementUnit.PIECES.label,
    val weightInOz: Double = 0.0,
    val estimatedPrice: Double = 0.0,
    val targetStore: String = "All Stores", // "All Stores", "Publix", "Aldi", "Walmart", "Winn-Dixie"
    val isChecked: Boolean = false,
    val isFavorite: Boolean = false,
    val barcode: String? = null,
    val notes: String = "",
    val listCode: String = "DEFAULT",
    val updatedAt: Long = System.currentTimeMillis()
) {
    val totalWeightInOz: Double
        get() {
            if (weightInOz > 0.0) return weightInOz * quantity
            val mUnit = MeasurementUnit.fromString(unit)
            return if (mUnit.defaultWeightInOz > 0.0) {
                mUnit.defaultWeightInOz * quantity
            } else {
                0.0
            }
        }

    val pricePerOz: Double
        get() {
            val oz = totalWeightInOz
            return if (oz > 0.0 && estimatedPrice > 0.0) {
                estimatedPrice / oz
            } else {
                0.0
            }
        }

    val pricePerLb: Double
        get() = pricePerOz * 16.0
}
