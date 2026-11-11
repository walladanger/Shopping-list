package com.example.data.repository

import android.content.Context
import com.example.data.local.AppDatabase
import com.example.data.local.PreloadedData
import com.example.data.model.CircularDeal
import com.example.data.model.GroceryCategory
import com.example.data.model.ShoppingItem
import com.example.data.model.StorePrice
import com.example.data.model.StoreTripBudget
import com.example.data.sync.FamilySyncManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ShoppingRepository(
    private val db: AppDatabase,
    val syncManager: FamilySyncManager
) {
    private val itemDao = db.shoppingItemDao()
    private val priceDao = db.storePriceDao()
    private val circularDao = db.circularDealDao()
    private val budgetDao = db.storeTripBudgetDao()

    init {
        // Seed initial data asynchronously on first run
        CoroutineScope(Dispatchers.IO).launch {
            seedInitialDataIfNeeded()
        }
    }

    private suspend fun seedInitialDataIfNeeded() {
        if (priceDao.getCount() == 0) {
            priceDao.insertPrices(PreloadedData.getInitialStorePrices())
        }
        if (circularDao.getCount() == 0) {
            circularDao.insertDeals(PreloadedData.getInitialCircularDeals())
        }
        val currentCode = syncManager.getActiveListCode()
        val existingItems = itemDao.getAllItemsSync(currentCode)
        if (existingItems.isEmpty()) {
            val initial = PreloadedData.getInitialShoppingList().map { it.copy(listCode = currentCode) }
            itemDao.insertItems(initial)
        }
        // Run initial favorite check against circulars
        checkFavoritesAgainstCirculars()
    }

    // Shopping List Queries
    fun getItems(listCode: String, storeFilter: String): Flow<List<ShoppingItem>> {
        return if (storeFilter == "All Stores" || storeFilter.isBlank()) {
            itemDao.getItemsForList(listCode)
        } else {
            itemDao.getItemsForStore(listCode, storeFilter)
        }
    }

    suspend fun addItem(item: ShoppingItem) = withContext(Dispatchers.IO) {
        // Automatically check if this item matches a store price for estimation
        val normalized = item.name.trim().lowercase()
        val autoPrice = if (item.estimatedPrice <= 0.0) {
            estimateItemPrice(normalized, item.targetStore)
        } else {
            item.estimatedPrice
        }
        val newItem = item.copy(
            estimatedPrice = autoPrice,
            listCode = syncManager.getActiveListCode(),
            updatedAt = System.currentTimeMillis()
        )
        itemDao.insertItem(newItem)
        syncManager.markItemChanged()
        checkFavoritesAgainstCirculars()
    }

    suspend fun updateItem(item: ShoppingItem) = withContext(Dispatchers.IO) {
        itemDao.updateItem(item.copy(updatedAt = System.currentTimeMillis()))
        syncManager.markItemChanged()
        checkFavoritesAgainstCirculars()
    }

    suspend fun toggleChecked(id: String, isChecked: Boolean) = withContext(Dispatchers.IO) {
        itemDao.updateCheckedStatus(id, isChecked)
        syncManager.markItemChanged()
    }

    suspend fun toggleFavorite(id: String, isFavorite: Boolean) = withContext(Dispatchers.IO) {
        itemDao.updateFavoriteStatus(id, isFavorite)
        syncManager.markItemChanged()
        checkFavoritesAgainstCirculars()
    }

    suspend fun deleteItem(id: String) = withContext(Dispatchers.IO) {
        itemDao.deleteItemById(id)
        syncManager.markItemChanged()
    }

    suspend fun clearChecked(listCode: String) = withContext(Dispatchers.IO) {
        itemDao.clearCheckedItems(listCode)
        syncManager.markItemChanged()
    }

    suspend fun getAllItemsForExport(listCode: String): List<ShoppingItem> = withContext(Dispatchers.IO) {
        itemDao.getAllItemsSync(listCode)
    }

    // Price Comparison Queries
    fun getPricesForItem(query: String): Flow<List<StorePrice>> {
        val clean = query.trim().lowercase()
        return priceDao.searchPrices(clean)
    }

    fun getAllPrices(): Flow<List<StorePrice>> = priceDao.getAllPrices()

    suspend fun addCustomPrice(price: StorePrice) = withContext(Dispatchers.IO) {
        priceDao.insertPrice(price)
    }

    // Circulars & BOGO Deals Queries
    fun getAllCircularDeals(): Flow<List<CircularDeal>> = circularDao.getAllDeals()

    fun getCircularDealsForStore(storeName: String): Flow<List<CircularDeal>> = circularDao.getDealsForStore(storeName)

    fun getBogoDeals(): Flow<List<CircularDeal>> = circularDao.getBogoDeals()

    fun getFavoriteMatchedDeals(): Flow<List<CircularDeal>> = circularDao.getFavoriteMatchedDeals()

    suspend fun addCircularDeal(deal: CircularDeal) = withContext(Dispatchers.IO) {
        circularDao.insertDeal(deal)
        checkFavoritesAgainstCirculars()
    }

    suspend fun addDealToShoppingList(deal: CircularDeal) = withContext(Dispatchers.IO) {
        val shoppingItem = ShoppingItem(
            name = deal.title,
            category = deal.category,
            quantity = 1.0,
            unit = "pkg",
            weightInOz = deal.packageOz,
            estimatedPrice = deal.dealPrice,
            targetStore = deal.storeName,
            isChecked = false,
            notes = if (deal.isBogo) "Active BOGO Deal (${deal.validDateRange})" else "Circular Special: ${deal.savingsText}",
            listCode = syncManager.getActiveListCode()
        )
        itemDao.insertItem(shoppingItem)
        syncManager.markItemChanged()
    }

    // Auto-match favorites against circulars
    suspend fun checkFavoritesAgainstCirculars(): List<CircularDeal> = withContext(Dispatchers.IO) {
        val favorites = itemDao.getFavoriteItems()
        for (fav in favorites) {
            val key = fav.name.trim().lowercase()
            circularDao.updateFavoriteMatches(key, true)
        }
        val currentDeals = circularDao.getCount()
        emptyList()
    }

    // Budget Tracking Queries
    fun getBudgetForStore(storeName: String): Flow<StoreTripBudget?> = budgetDao.getBudgetForStore(storeName)

    fun getActiveBudget(): Flow<StoreTripBudget?> = budgetDao.getActiveBudget()

    suspend fun saveBudget(budget: StoreTripBudget) = withContext(Dispatchers.IO) {
        budgetDao.saveBudget(budget)
    }

    suspend fun updateTripSpent(budgetId: String, spent: Double) = withContext(Dispatchers.IO) {
        budgetDao.updateSpent(budgetId, spent)
    }

    suspend fun setTripActive(budgetId: String, isActive: Boolean) = withContext(Dispatchers.IO) {
        budgetDao.setTripActive(budgetId, isActive)
    }

    private suspend fun estimateItemPrice(normalizedName: String, store: String): Double {
        // Simple lookup from known store prices
        return when {
            normalizedName.contains("chicken") -> if (store == "Aldi") 4.98 else 5.99
            normalizedName.contains("milk") -> if (store == "Aldi") 2.98 else 3.49
            normalizedName.contains("egg") -> if (store == "Aldi") 2.19 else 2.89
            normalizedName.contains("yogurt") -> 3.69
            normalizedName.contains("bread") -> 1.79
            normalizedName.contains("berry") || normalizedName.contains("strawberr") -> 2.49
            normalizedName.contains("pasta") -> 1.29
            normalizedName.contains("bean") -> 1.48
            else -> 2.99
        }
    }
}
