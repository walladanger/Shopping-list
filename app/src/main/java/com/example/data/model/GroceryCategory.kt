package com.example.data.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.*

enum class GroceryCategory(
    val displayName: String,
    val iconEmoji: String,
    val color: Color
) {
    PRODUCE("Fruit & vegetables", "🥦", CatProduce),
    DAIRY("Dairy & eggs", "🧀", CatDairy),
    MEAT("Meat & seafood", "🥩", CatMeat),
    BAKERY("Bakery & bread", "🍞", CatBakery),
    PANTRY("Spices, sauces & oils", "🥫", CatPantry),
    BEVERAGES("Beverages & drinks", "🧃", CatBeverages),
    FROZEN("Frozen food", "🧊", CatFrozen),
    HOUSEHOLD("Household & personal", "🧼", CatHousehold),
    OTHER("Other", "🏷️", CatOther);

    companion object {
        fun fromString(name: String?): GroceryCategory {
            if (name == null) return OTHER
            return entries.find { it.name.equals(name, ignoreCase = true) || it.displayName.equals(name, ignoreCase = true) } ?: OTHER
        }

        fun guessCategory(itemName: String): GroceryCategory {
            val lower = itemName.lowercase()
            return when {
                lower.contains("apple") || lower.contains("banana") || lower.contains("berry") ||
                lower.contains("broccoli") || lower.contains("carrot") || lower.contains("cucumber") ||
                lower.contains("onion") || lower.contains("tomato") || lower.contains("lettuce") ||
                lower.contains("lemon") || lower.contains("potato") || lower.contains("asparagus") ||
                lower.contains("cabbage") || lower.contains("kohlrabi") || lower.contains("fruit") ||
                lower.contains("vegetable") || lower.contains("spinach") || lower.contains("salad") -> PRODUCE

                lower.contains("milk") || lower.contains("cheese") || lower.contains("yogurt") ||
                lower.contains("butter") || lower.contains("egg") || lower.contains("cream") ||
                lower.contains("half and half") -> DAIRY

                lower.contains("chicken") || lower.contains("beef") || lower.contains("pork") ||
                lower.contains("steak") || lower.contains("fish") || lower.contains("salmon") ||
                lower.contains("turkey") || lower.contains("bacon") || lower.contains("meat") ||
                lower.contains("boneless") || lower.contains("breast") || lower.contains("shrimp") -> MEAT

                lower.contains("bread") || lower.contains("loaf") || lower.contains("bagel") ||
                lower.contains("croissant") || lower.contains("tortilla") || lower.contains("bun") ||
                lower.contains("muffin") -> BAKERY

                lower.contains("rice") || lower.contains("pasta") || lower.contains("oil") ||
                lower.contains("sauce") || lower.contains("spice") || lower.contains("cereal") ||
                lower.contains("bean") || lower.contains("flour") || lower.contains("sugar") ||
                lower.contains("salt") || lower.contains("pepper") || lower.contains("basil") ||
                lower.contains("ketchup") || lower.contains("mustard") || lower.contains("soup") -> PANTRY

                lower.contains("juice") || lower.contains("soda") || lower.contains("water") ||
                lower.contains("coffee") || lower.contains("tea") || lower.contains("drink") ||
                lower.contains("coke") || lower.contains("pepsi") -> BEVERAGES

                lower.contains("frozen") || lower.contains("ice cream") || lower.contains("pizza") ||
                lower.contains("waffle") || lower.contains("nugget") -> FROZEN

                lower.contains("soap") || lower.contains("paper") || lower.contains("towel") ||
                lower.contains("detergent") || lower.contains("cleaner") || lower.contains("shampoo") ||
                lower.contains("trash") -> HOUSEHOLD

                else -> OTHER
            }
        }
    }
}
