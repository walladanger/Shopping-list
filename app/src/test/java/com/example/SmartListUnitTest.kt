package com.example

import com.example.data.export.CsvExportManager
import com.example.data.model.GroceryCategory
import com.example.data.model.MeasurementUnit
import com.example.data.model.ShoppingItem
import com.example.data.model.StorePrice
import com.example.data.model.StoreTripBudget
import com.example.data.scanner.BarcodePantryCatalog
import org.junit.Assert.*
import org.junit.Test

class SmartListUnitTest {

    @Test
    fun testPricePerOunceAndPerPoundCalculation() {
        // 3 lbs of chicken at $8.64 (Walmart)
        // 3 lbs = 48 oz -> $8.64 / 48 = $0.180/oz -> $2.88/lb
        val storePrice = StorePrice(
            normalizedKey = "chicken breast",
            displayName = "Boneless Chicken Breast",
            storeName = "Walmart",
            packagePrice = 8.64,
            packageOz = 48.0
        )

        assertEquals(0.180, storePrice.pricePerOz, 0.001)
        assertEquals(2.88, storePrice.pricePerLb, 0.01)

        // Publix BOGO: Two 1 lb packs (32 oz total) for $5.99
        val publixBogo = StorePrice(
            normalizedKey = "chicken breast",
            displayName = "GreenWise Boneless Chicken Breast",
            storeName = "Publix",
            packagePrice = 5.99,
            packageOz = 32.0,
            isBogo = true
        )

        assertEquals(0.187, publixBogo.pricePerOz, 0.001)
        assertEquals(2.995, publixBogo.pricePerLb, 0.01)

        // Aldi Kirkwood 3 lbs for $7.47
        val aldiPrice = StorePrice(
            normalizedKey = "chicken breast",
            displayName = "Kirkwood Chicken Breast",
            storeName = "Aldi",
            packagePrice = 7.47,
            packageOz = 48.0
        )

        assertEquals(0.1556, aldiPrice.pricePerOz, 0.001)
        assertEquals(2.49, aldiPrice.pricePerLb, 0.01)

        // Aldi has lowest $/oz and $/lb
        assertTrue(aldiPrice.pricePerOz < storePrice.pricePerOz)
        assertTrue(aldiPrice.pricePerOz < publixBogo.pricePerOz)
    }

    @Test
    fun testMeasurementUnitOunceConversions() {
        assertEquals(16.0, MeasurementUnit.LB.defaultWeightInOz, 0.01)
        assertEquals(128.0, MeasurementUnit.GALLON.defaultWeightInOz, 0.01)
        assertEquals(1.0, MeasurementUnit.OZ.defaultWeightInOz, 0.01)
        assertEquals(20.0, MeasurementUnit.LOAF.defaultWeightInOz, 0.01)

        val item = ShoppingItem(
            name = "Whole Milk",
            quantity = 2.0,
            unit = "gallon",
            estimatedPrice = 6.00
        )
        // 2 gallons = 256 oz
        assertEquals(256.0, item.totalWeightInOz, 0.01)
        assertEquals(6.00 / 256.0, item.pricePerOz, 0.001)
    }

    @Test
    fun testCsvExportFormat() {
        val items = listOf(
            ShoppingItem(
                name = "Boneless Chicken Breast",
                category = GroceryCategory.MEAT.name,
                quantity = 2.0,
                unit = "lbs",
                weightInOz = 32.0,
                estimatedPrice = 5.99,
                targetStore = "Publix",
                isChecked = false,
                isFavorite = true,
                notes = "Only buy on BOGO"
            )
        )

        val csv = CsvExportManager.generateCsvContent(items)
        assertTrue(csv.contains("Item Name,Category,Quantity,Unit,Weight (oz),Price ($),Price/Oz ($),Price/Lb ($),Store,Status,Favorite,Notes"))
        assertTrue(csv.contains("Boneless Chicken Breast"))
        assertTrue(csv.contains("MEAT"))
        assertTrue(csv.contains("Publix"))
        assertTrue(csv.contains("Only buy on BOGO"))
    }

    @Test
    fun testPantryBarcodeCatalog() {
        // Campbell's soup
        val campbells = BarcodePantryCatalog.lookup("051000012517")
        assertNotNull(campbells)
        assertEquals("Campbell's Tomato Soup", campbells?.name)
        assertEquals(GroceryCategory.PANTRY, campbells?.category)

        // Milk
        val milk = BarcodePantryCatalog.lookup("011110038493")
        assertNotNull(milk)
        assertEquals(GroceryCategory.DAIRY, milk?.category)

        // Non-existent barcode
        val unknown = BarcodePantryCatalog.lookup("999999999999")
        assertNull(unknown)
    }

    @Test
    fun testBudgetTrackerCalculations() {
        val budget = StoreTripBudget(
            storeName = "Publix",
            targetBudget = 50.0,
            currentSpent = 35.0,
            isTripActive = true
        )

        assertEquals(15.0, budget.remainingBudget, 0.01)
        assertEquals(0.70f, budget.percentUsed, 0.01f)
        assertFalse(budget.isOverBudget)

        // Over budget case
        val overBudget = budget.copy(currentSpent = 62.50)
        assertEquals(-12.50, overBudget.remainingBudget, 0.01)
        assertTrue(overBudget.isOverBudget)
    }
}
