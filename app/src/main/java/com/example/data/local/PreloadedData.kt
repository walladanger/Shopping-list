package com.example.data.local

import com.example.data.model.CircularDeal
import com.example.data.model.GroceryCategory
import com.example.data.model.StorePrice
import java.util.UUID

object PreloadedData {

    fun getInitialStorePrices(): List<StorePrice> {
        val prices = mutableListOf<StorePrice>()

        // 1. Chicken Breast (User explicitly asked: "If im buying chicken I want to know im buying it at the best per pound prices... All prices must be priced per Oz")
        prices.add(StorePrice(
            id = UUID.randomUUID().toString(),
            normalizedKey = "chicken breast",
            displayName = "Boneless Skinless Chicken Breast",
            storeName = "Aldi",
            brandName = "Kirkwood",
            packagePrice = 7.47,
            packageOz = 48.0, // 3 lbs = 48 oz
            isBogo = false,
            bogoDetails = null
        )) // $2.49/lb -> $0.156/oz

        prices.add(StorePrice(
            id = UUID.randomUUID().toString(),
            normalizedKey = "chicken breast",
            displayName = "Boneless Skinless Chicken Breast",
            storeName = "Walmart",
            brandName = "Great Value",
            packagePrice = 8.64,
            packageOz = 48.0, // 3 lbs = 48 oz
            isBogo = false,
            bogoDetails = null
        )) // $2.88/lb -> $0.180/oz

        prices.add(StorePrice(
            id = UUID.randomUUID().toString(),
            normalizedKey = "chicken breast",
            displayName = "GreenWise Boneless Chicken Breast",
            storeName = "Publix",
            brandName = "GreenWise",
            packagePrice = 5.99,
            packageOz = 32.0, // 2 lbs total in BOGO (two 1 lb packs for $5.99)
            isBogo = true,
            bogoDetails = "BOGO Sale: 2 for $5.99 ($2.99/lb)"
        )) // BOGO: $0.187/oz

        prices.add(StorePrice(
            id = UUID.randomUUID().toString(),
            normalizedKey = "chicken breast",
            displayName = "Fresh Boneless Chicken Breast",
            storeName = "Winn-Dixie",
            brandName = "SE Grocers",
            packagePrice = 6.98,
            packageOz = 32.0, // 2 lbs
            isBogo = false,
            bogoDetails = null
        )) // $3.49/lb -> $0.218/oz

        // 2. Whole Milk (Gallon = 128 oz)
        prices.add(StorePrice(
            id = UUID.randomUUID().toString(),
            normalizedKey = "milk",
            displayName = "Whole Vitamin D Milk",
            storeName = "Aldi",
            brandName = "Friendly Farms",
            packagePrice = 2.98,
            packageOz = 128.0
        )) // $0.023/oz
        prices.add(StorePrice(
            id = UUID.randomUUID().toString(),
            normalizedKey = "milk",
            displayName = "Whole Vitamin D Milk",
            storeName = "Walmart",
            brandName = "Great Value",
            packagePrice = 3.12,
            packageOz = 128.0
        )) // $0.024/oz
        prices.add(StorePrice(
            id = UUID.randomUUID().toString(),
            normalizedKey = "milk",
            displayName = "Whole Milk Gallon",
            storeName = "Winn-Dixie",
            brandName = "SE Grocers",
            packagePrice = 3.59,
            packageOz = 128.0
        )) // $0.028/oz
        prices.add(StorePrice(
            id = UUID.randomUUID().toString(),
            normalizedKey = "milk",
            displayName = "Publix Whole Milk",
            storeName = "Publix",
            brandName = "Publix",
            packagePrice = 3.89,
            packageOz = 128.0
        )) // $0.030/oz

        // 3. Large Eggs (Dozen = 24 oz)
        prices.add(StorePrice(
            id = UUID.randomUUID().toString(),
            normalizedKey = "eggs",
            displayName = "Grade A Large White Eggs 12ct",
            storeName = "Aldi",
            brandName = "Goldhen",
            packagePrice = 2.19,
            packageOz = 24.0
        )) // $0.091/oz
        prices.add(StorePrice(
            id = UUID.randomUUID().toString(),
            normalizedKey = "eggs",
            displayName = "Grade A Large White Eggs 12ct",
            storeName = "Walmart",
            brandName = "Great Value",
            packagePrice = 2.48,
            packageOz = 24.0
        )) // $0.103/oz
        prices.add(StorePrice(
            id = UUID.randomUUID().toString(),
            normalizedKey = "eggs",
            displayName = "Large Eggs 12ct",
            storeName = "Publix",
            brandName = "Publix",
            packagePrice = 2.99,
            packageOz = 24.0
        ))
        prices.add(StorePrice(
            id = UUID.randomUUID().toString(),
            normalizedKey = "eggs",
            displayName = "SE Grocers Large White Eggs",
            storeName = "Winn-Dixie",
            brandName = "SE Grocers",
            packagePrice = 4.29,
            packageOz = 48.0, // BOGO: two dozen = 48 oz for $4.29
            isBogo = true,
            bogoDetails = "BOGO Sale: 2 Dozen for $4.29"
        )) // $0.089/oz (Best BOGO!)

        // 4. Greek Yogurt (32 oz tub)
        prices.add(StorePrice(
            id = UUID.randomUUID().toString(),
            normalizedKey = "greek yogurt",
            displayName = "Plain Greek Yogurt 32 oz",
            storeName = "Aldi",
            brandName = "Friendly Farms",
            packagePrice = 3.69,
            packageOz = 32.0
        )) // $0.115/oz
        prices.add(StorePrice(
            id = UUID.randomUUID().toString(),
            normalizedKey = "greek yogurt",
            displayName = "Chobani Greek Yogurt 32 oz",
            storeName = "Publix",
            brandName = "Chobani",
            packagePrice = 5.99,
            packageOz = 64.0, // BOGO: two 32 oz tubs for $5.99 = 64 oz!
            isBogo = true,
            bogoDetails = "BOGO: Buy 1 Get 1 Free (Save $5.99)"
        )) // $0.093/oz (Publix BOGO beats Aldi!)
        prices.add(StorePrice(
            id = UUID.randomUUID().toString(),
            normalizedKey = "greek yogurt",
            displayName = "Greek Plain Yogurt 32 oz",
            storeName = "Walmart",
            brandName = "Great Value",
            packagePrice = 3.84,
            packageOz = 32.0
        )) // $0.120/oz
        prices.add(StorePrice(
            id = UUID.randomUUID().toString(),
            normalizedKey = "greek yogurt",
            displayName = "Chobani Greek Yogurt 32 oz",
            storeName = "Winn-Dixie",
            brandName = "Chobani",
            packagePrice = 5.89,
            packageOz = 32.0
        ))

        // 5. Honey Wheat Bread (20 oz loaf)
        prices.add(StorePrice(
            id = UUID.randomUUID().toString(),
            normalizedKey = "bread",
            displayName = "L'Oven Fresh Honey Wheat 20 oz",
            storeName = "Aldi",
            brandName = "L'Oven Fresh",
            packagePrice = 1.69,
            packageOz = 20.0
        ))
        prices.add(StorePrice(
            id = UUID.randomUUID().toString(),
            normalizedKey = "bread",
            displayName = "Nature's Own Honey Wheat 20 oz",
            storeName = "Publix",
            brandName = "Nature's Own",
            packagePrice = 3.99,
            packageOz = 40.0, // BOGO: 2 loaves = 40 oz
            isBogo = true,
            bogoDetails = "BOGO: 2 loaves for $3.99"
        ))
        prices.add(StorePrice(
            id = UUID.randomUUID().toString(),
            normalizedKey = "bread",
            displayName = "Great Value Wheat Bread 20 oz",
            storeName = "Walmart",
            brandName = "Great Value",
            packagePrice = 1.78,
            packageOz = 20.0
        ))

        // 6. Strawberries (16 oz container)
        prices.add(StorePrice(
            id = UUID.randomUUID().toString(),
            normalizedKey = "strawberries",
            displayName = "Fresh Strawberries 1 lb",
            storeName = "Aldi",
            brandName = "Aldi Produce",
            packagePrice = 2.49,
            packageOz = 16.0
        ))
        prices.add(StorePrice(
            id = UUID.randomUUID().toString(),
            normalizedKey = "strawberries",
            displayName = "Fresh Florida Strawberries 1 lb",
            storeName = "Publix",
            brandName = "Driscoll's",
            packagePrice = 4.49,
            packageOz = 32.0, // BOGO: two 1 lb packs = 32 oz
            isBogo = true,
            bogoDetails = "Publix BOGO: Buy 1 Get 1 Free"
        ))
        prices.add(StorePrice(
            id = UUID.randomUUID().toString(),
            normalizedKey = "strawberries",
            displayName = "Fresh Strawberries 1 lb",
            storeName = "Walmart",
            brandName = "MarketSide",
            packagePrice = 2.88,
            packageOz = 16.0
        ))

        // 7. Pasta (16 oz box)
        prices.add(StorePrice(
            id = UUID.randomUUID().toString(),
            normalizedKey = "pasta",
            displayName = "Reggano Spaghetti 16 oz",
            storeName = "Aldi",
            brandName = "Reggano",
            packagePrice = 0.98,
            packageOz = 16.0
        ))
        prices.add(StorePrice(
            id = UUID.randomUUID().toString(),
            normalizedKey = "pasta",
            displayName = "Barilla Spaghetti Pasta 16 oz",
            storeName = "Publix",
            brandName = "Barilla",
            packagePrice = 1.99,
            packageOz = 32.0, // BOGO: 2 for $1.99 = $0.062/oz
            isBogo = true,
            bogoDetails = "BOGO: 2 for $1.99"
        ))
        prices.add(StorePrice(
            id = UUID.randomUUID().toString(),
            normalizedKey = "pasta",
            displayName = "Great Value Spaghetti 16 oz",
            storeName = "Walmart",
            brandName = "Great Value",
            packagePrice = 1.12,
            packageOz = 16.0
        ))

        return prices
    }

    fun getInitialCircularDeals(): List<CircularDeal> {
        val deals = mutableListOf<CircularDeal>()

        // Publix Active Circular Deals (Specialized BOGO highlights)
        deals.add(CircularDeal(
            id = UUID.randomUUID().toString(),
            storeName = "Publix",
            title = "Perdue Harvestland Boneless Chicken Breast",
            description = "All natural, USDA Grade A. Buy 1 Get 1 Free of equal or lesser price.",
            category = GroceryCategory.MEAT.name,
            dealType = "BOGO",
            dealPrice = 5.99,
            originalPrice = 11.98,
            packageOz = 32.0,
            validDateRange = "This Week through Wed",
            isBogo = true,
            isFavoriteMatch = true
        ))

        deals.add(CircularDeal(
            id = UUID.randomUUID().toString(),
            storeName = "Publix",
            title = "Chobani Greek Yogurt (32 oz Tub)",
            description = "Assorted varieties. Save $5.99 on 2.",
            category = GroceryCategory.DAIRY.name,
            dealType = "BOGO",
            dealPrice = 5.99,
            originalPrice = 11.98,
            packageOz = 64.0,
            validDateRange = "This Week through Wed",
            isBogo = true,
            isFavoriteMatch = true
        ))

        deals.add(CircularDeal(
            id = UUID.randomUUID().toString(),
            storeName = "Publix",
            title = "Fresh Strawberries (1 lb Container)",
            description = "Sweet, fresh picked. BOGO save $4.49.",
            category = GroceryCategory.PRODUCE.name,
            dealType = "BOGO",
            dealPrice = 4.49,
            originalPrice = 8.98,
            packageOz = 32.0,
            validDateRange = "This Week through Wed",
            isBogo = true,
            isFavoriteMatch = true
        ))

        deals.add(CircularDeal(
            id = UUID.randomUUID().toString(),
            storeName = "Publix",
            title = "Barilla Pasta Boxes (16 oz)",
            description = "Selected varieties. Buy 1 get 1 free.",
            category = GroceryCategory.PANTRY.name,
            dealType = "BOGO",
            dealPrice = 1.99,
            originalPrice = 3.98,
            packageOz = 32.0,
            validDateRange = "This Week through Wed",
            isBogo = true
        ))

        deals.add(CircularDeal(
            id = UUID.randomUUID().toString(),
            storeName = "Publix",
            title = "Breyers Ice Cream (48 oz Tub)",
            description = "Save up to $6.89 on 2.",
            category = GroceryCategory.FROZEN.name,
            dealType = "BOGO",
            dealPrice = 6.89,
            originalPrice = 13.78,
            packageOz = 96.0,
            validDateRange = "This Week through Wed",
            isBogo = true
        ))

        // Aldi Weekly Circular Specials
        deals.add(CircularDeal(
            id = UUID.randomUUID().toString(),
            storeName = "Aldi",
            title = "Kirkwood Fresh Chicken Breasts ($2.49/lb)",
            description = "Family pack 3 lbs. Unbeatable staple pricing.",
            category = GroceryCategory.MEAT.name,
            dealType = "WEEKLY_SPECIAL",
            dealPrice = 7.47,
            originalPrice = 8.99,
            packageOz = 48.0,
            validDateRange = "Aldi Finds Week",
            isBogo = false,
            isFavoriteMatch = true
        ))

        deals.add(CircularDeal(
            id = UUID.randomUUID().toString(),
            storeName = "Aldi",
            title = "Fresh Hass Avocados (3-Pack)",
            description = "Produce special: $1.89 per pack ($0.63 each).",
            category = GroceryCategory.PRODUCE.name,
            dealType = "WEEKLY_SPECIAL",
            dealPrice = 1.89,
            originalPrice = 2.69,
            packageOz = 15.0,
            validDateRange = "Aldi Finds Week",
            isBogo = false
        ))

        deals.add(CircularDeal(
            id = UUID.randomUUID().toString(),
            storeName = "Aldi",
            title = "Friendly Farms Whole Milk Gallon",
            description = "Local dairy pricing special.",
            category = GroceryCategory.DAIRY.name,
            dealType = "WEEKLY_SPECIAL",
            dealPrice = 2.98,
            originalPrice = 3.49,
            packageOz = 128.0,
            validDateRange = "Active All Week",
            isBogo = false
        ))

        // Winn-Dixie Circular BOGO Specials
        deals.add(CircularDeal(
            id = UUID.randomUUID().toString(),
            storeName = "Winn-Dixie",
            title = "SE Grocers Large White Eggs (1 Dozen)",
            description = "BOGO Weekend Deal: 2 dozen for $4.29.",
            category = GroceryCategory.DAIRY.name,
            dealType = "BOGO",
            dealPrice = 4.29,
            originalPrice = 8.58,
            packageOz = 48.0,
            validDateRange = "Valid Thu - Sun",
            isBogo = true,
            isFavoriteMatch = true
        ))

        deals.add(CircularDeal(
            id = UUID.randomUUID().toString(),
            storeName = "Winn-Dixie",
            title = "USDA Choice Boneless Chuck Roast",
            description = "BOGO Special: Buy 1 get 1 free equal or lesser weight.",
            category = GroceryCategory.MEAT.name,
            dealType = "BOGO",
            dealPrice = 8.99,
            originalPrice = 17.98,
            packageOz = 32.0,
            validDateRange = "Active This Week",
            isBogo = true
        ))

        // Walmart Rollback Deals
        deals.add(CircularDeal(
            id = UUID.randomUUID().toString(),
            storeName = "Walmart",
            title = "Great Value Chicken Breasts 3 lb Rollback",
            description = "Everyday low price rollback to $2.88/lb.",
            category = GroceryCategory.MEAT.name,
            dealType = "ROLLBACK",
            dealPrice = 8.64,
            originalPrice = 9.98,
            packageOz = 48.0,
            validDateRange = "Rollback Price",
            isBogo = false
        ))

        return deals
    }

    fun getInitialShoppingList(): List<com.example.data.model.ShoppingItem> {
        return listOf(
            com.example.data.model.ShoppingItem(
                name = "Boneless Chicken Breast",
                category = GroceryCategory.MEAT.name,
                quantity = 2.0,
                unit = "lbs",
                weightInOz = 32.0,
                estimatedPrice = 5.99,
                targetStore = "Publix",
                isFavorite = true,
                isChecked = false,
                notes = "Check BOGO sale at Publix vs Aldi $/lb"
            ),
            com.example.data.model.ShoppingItem(
                name = "Whole Milk",
                category = GroceryCategory.DAIRY.name,
                quantity = 1.0,
                unit = "gallon",
                weightInOz = 128.0,
                estimatedPrice = 2.98,
                targetStore = "Aldi",
                isChecked = false,
                notes = "Cheapest at Aldi"
            ),
            com.example.data.model.ShoppingItem(
                name = "Fresh Strawberries",
                category = GroceryCategory.PRODUCE.name,
                quantity = 1.0,
                unit = "pkg",
                weightInOz = 16.0,
                estimatedPrice = 2.49,
                targetStore = "All Stores",
                isFavorite = true,
                isChecked = false
            ),
            com.example.data.model.ShoppingItem(
                name = "Greek Yogurt",
                category = GroceryCategory.DAIRY.name,
                quantity = 1.0,
                unit = "oz",
                weightInOz = 32.0,
                estimatedPrice = 5.99,
                targetStore = "Publix",
                isFavorite = true,
                isChecked = false,
                notes = "Only buy when on BOGO"
            ),
            com.example.data.model.ShoppingItem(
                name = "Eggs",
                category = GroceryCategory.DAIRY.name,
                quantity = 1.0,
                unit = "dozen",
                weightInOz = 24.0,
                estimatedPrice = 2.19,
                targetStore = "Aldi",
                isChecked = false
            ),
            com.example.data.model.ShoppingItem(
                name = "Nature's Own Bread",
                category = GroceryCategory.BAKERY.name,
                quantity = 1.0,
                unit = "loaf",
                weightInOz = 20.0,
                estimatedPrice = 1.99,
                targetStore = "Publix",
                isChecked = false
            ),
            com.example.data.model.ShoppingItem(
                name = "Barilla Pasta",
                category = GroceryCategory.PANTRY.name,
                quantity = 2.0,
                unit = "box",
                weightInOz = 32.0,
                estimatedPrice = 1.99,
                targetStore = "Publix",
                isChecked = true
            ),
            com.example.data.model.ShoppingItem(
                name = "Canned Black Beans",
                category = GroceryCategory.PANTRY.name,
                quantity = 2.0,
                unit = "cans",
                weightInOz = 30.0,
                estimatedPrice = 2.96,
                targetStore = "Walmart",
                isChecked = true
            )
        )
    }
}
