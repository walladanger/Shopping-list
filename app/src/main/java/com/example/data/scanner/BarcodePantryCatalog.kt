package com.example.data.scanner

import com.example.data.model.GroceryCategory
import com.example.data.model.MeasurementUnit

data class PantryProduct(
    val barcode: String,
    val name: String,
    val category: GroceryCategory,
    val packageOz: Double,
    val unit: MeasurementUnit,
    val quantity: Double = 1.0,
    val estimatedPrice: Double
)

object BarcodePantryCatalog {
    // Curated catalog of widely recognized grocery UPCs found in American home pantries
    val KNOWN_PRODUCTS = mapOf(
        "011110038493" to PantryProduct(
            barcode = "011110038493",
            name = "Kroger Whole Milk",
            category = GroceryCategory.DAIRY,
            packageOz = 128.0,
            unit = MeasurementUnit.GALLON,
            quantity = 1.0,
            estimatedPrice = 3.69
        ),
        "051500255162" to PantryProduct(
            barcode = "051500255162",
            name = "Jif Creamy Peanut Butter",
            category = GroceryCategory.PANTRY,
            packageOz = 16.0,
            unit = MeasurementUnit.OZ,
            quantity = 1.0,
            estimatedPrice = 2.98
        ),
        "076808500277" to PantryProduct(
            barcode = "076808500277",
            name = "Barilla Spaghetti Pasta",
            category = GroceryCategory.PANTRY,
            packageOz = 16.0,
            unit = MeasurementUnit.BOX,
            quantity = 1.0,
            estimatedPrice = 1.84
        ),
        "051000012517" to PantryProduct(
            barcode = "051000012517",
            name = "Campbell's Tomato Soup",
            category = GroceryCategory.PANTRY,
            packageOz = 10.75,
            unit = MeasurementUnit.CAN,
            quantity = 2.0,
            estimatedPrice = 1.32
        ),
        "016000275287" to PantryProduct(
            barcode = "016000275287",
            name = "Cheerios Cereal Original",
            category = GroceryCategory.PANTRY,
            packageOz = 18.0,
            unit = MeasurementUnit.BOX,
            quantity = 1.0,
            estimatedPrice = 4.79
        ),
        "013000006408" to PantryProduct(
            barcode = "013000006408",
            name = "Heinz Tomato Ketchup",
            category = GroceryCategory.PANTRY,
            packageOz = 32.0,
            unit = MeasurementUnit.BOTTLE,
            quantity = 1.0,
            estimatedPrice = 3.98
        ),
        "021130069355" to PantryProduct(
            barcode = "021130069355",
            name = "Grade A Large White Eggs",
            category = GroceryCategory.DAIRY,
            packageOz = 24.0,
            unit = MeasurementUnit.DOZEN,
            quantity = 1.0,
            estimatedPrice = 2.89
        ),
        "041789001420" to PantryProduct(
            barcode = "041789001420",
            name = "Boneless Skinless Chicken Breasts",
            category = GroceryCategory.MEAT,
            packageOz = 32.0,
            unit = MeasurementUnit.LB,
            quantity = 2.0,
            estimatedPrice = 6.49
        ),
        "072250037129" to PantryProduct(
            barcode = "072250037129",
            name = "Nature's Own Honey Wheat Bread",
            category = GroceryCategory.BAKERY,
            packageOz = 20.0,
            unit = MeasurementUnit.LOAF,
            quantity = 1.0,
            estimatedPrice = 3.48
        ),
        "025000057007" to PantryProduct(
            barcode = "025000057007",
            name = "Simply Orange Juice Pulp Free",
            category = GroceryCategory.BEVERAGES,
            packageOz = 52.0,
            unit = MeasurementUnit.BOTTLE,
            quantity = 1.0,
            estimatedPrice = 4.29
        ),
        "041220794503" to PantryProduct(
            barcode = "041220794503",
            name = "Fresh Hass Avocados 4-Pack",
            category = GroceryCategory.PRODUCE,
            packageOz = 16.0,
            unit = MeasurementUnit.PKG,
            quantity = 1.0,
            estimatedPrice = 3.49
        ),
        "071100001007" to PantryProduct(
            barcode = "071100001007",
            name = "Bush's Best Black Beans",
            category = GroceryCategory.PANTRY,
            packageOz = 15.0,
            unit = MeasurementUnit.CAN,
            quantity = 2.0,
            estimatedPrice = 1.48
        ),
        "034100573062" to PantryProduct(
            barcode = "034100573062",
            name = "Chobani Greek Yogurt Plain",
            category = GroceryCategory.DAIRY,
            packageOz = 32.0,
            unit = MeasurementUnit.OZ,
            quantity = 1.0,
            estimatedPrice = 5.79
        ),
        "024100106853" to PantryProduct(
            barcode = "024100106853",
            name = "Cheez-It Baked Snack Crackers",
            category = GroceryCategory.PANTRY,
            packageOz = 12.4,
            unit = MeasurementUnit.BOX,
            quantity = 1.0,
            estimatedPrice = 3.88
        )
    )

    fun lookup(barcode: String): PantryProduct? {
        val trimmed = barcode.trim()
        return KNOWN_PRODUCTS[trimmed] ?: KNOWN_PRODUCTS.values.find { it.barcode.endsWith(trimmed) || trimmed.endsWith(it.barcode) }
    }
}
