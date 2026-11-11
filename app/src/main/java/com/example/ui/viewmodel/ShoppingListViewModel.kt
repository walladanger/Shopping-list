package com.example.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.export.CsvExportManager
import com.example.data.local.AppDatabase
import com.example.data.model.CircularDeal
import com.example.data.model.GroceryCategory
import com.example.data.model.MeasurementUnit
import com.example.data.model.ShoppingItem
import com.example.data.model.StorePrice
import com.example.data.model.StoreTripBudget
import com.example.data.repository.ShoppingRepository
import com.example.data.scanner.BarcodePantryCatalog
import com.example.data.sync.FamilySyncManager
import com.example.data.sync.SyncStatus
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class AppTab(val title: String, val iconLabel: String) {
    LIST("List", "Cart"),
    COMPARE("Compare", "Prices"),
    CIRCULARS("Circulars & BOGO", "Deals"),
    SCANNER("Pantry Scan", "Barcode"),
    BUDGET("Trip Budget", "Budget")
}

data class ShoppingListUiState(
    val currentTab: AppTab = AppTab.LIST,
    val activeStoreFilter: String = "All Stores", // "All Stores", "Publix", "Aldi", "Walmart", "Winn-Dixie"
    val items: List<ShoppingItem> = emptyList(),
    val storePrices: List<StorePrice> = emptyList(),
    val circularDeals: List<CircularDeal> = emptyList(),
    val favoriteDeals: List<CircularDeal> = emptyList(),
    val activeBudget: StoreTripBudget? = null,
    val syncStatus: SyncStatus = SyncStatus("FAM892"),
    val searchQuery: String = "",
    val priceCompareQuery: String = "chicken breast",
    val showAddDialog: Boolean = false,
    val showSyncDialog: Boolean = false,
    val showBudgetDialog: Boolean = false,
    val showAlertsDialog: Boolean = false,
    val showCsvPreviewDialog: Boolean = false,
    val csvPreviewText: String = "",
    val bannerMessage: String? = null
) {
    val uncheckedItems: List<ShoppingItem>
        get() = items.filter { !it.isChecked }

    val checkedItems: List<ShoppingItem>
        get() = items.filter { it.isChecked }

    val totalEstimatedCost: Double
        get() = items.sumOf { it.estimatedPrice }

    val checkedCost: Double
        get() = checkedItems.sumOf { it.estimatedPrice }

    val groupedUncheckedItems: Map<GroceryCategory, List<ShoppingItem>>
        get() = uncheckedItems.groupBy { GroceryCategory.fromString(it.category) }
            .toSortedMap(compareBy { it.ordinal })

    val activeBogoCount: Int
        get() = circularDeals.count { it.isBogo }

    val favoriteSaleMatchCount: Int
        get() = circularDeals.count { it.isFavoriteMatch }
}

@OptIn(ExperimentalCoroutinesApi::class)
class ShoppingListViewModel(
    private val repository: ShoppingRepository
) : ViewModel() {

    private val _currentTab = MutableStateFlow(AppTab.LIST)
    private val _activeStoreFilter = MutableStateFlow("All Stores")
    private val _searchQuery = MutableStateFlow("")
    private val _priceCompareQuery = MutableStateFlow("chicken breast")

    private val _showAddDialog = MutableStateFlow(false)
    private val _showSyncDialog = MutableStateFlow(false)
    private val _showBudgetDialog = MutableStateFlow(false)
    private val _showAlertsDialog = MutableStateFlow(false)
    private val _showCsvPreviewDialog = MutableStateFlow(false)
    private val _csvPreviewText = MutableStateFlow("")
    private val _bannerMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<ShoppingListUiState> = combine(
        _currentTab,
        _activeStoreFilter,
        _priceCompareQuery,
        repository.syncManager.syncState,
        _showAddDialog,
        _showSyncDialog,
        _showBudgetDialog,
        _showAlertsDialog,
        _showCsvPreviewDialog,
        _csvPreviewText,
        _bannerMessage
    ) { params: Array<Any?> ->
        val tab = params[0] as AppTab
        val storeFilter = params[1] as String
        val priceQuery = params[2] as String
        val sync = params[3] as SyncStatus
        val showAdd = params[4] as Boolean
        val showSync = params[5] as Boolean
        val showBudget = params[6] as Boolean
        val showAlerts = params[7] as Boolean
        val showCsv = params[8] as Boolean
        val csvText = params[9] as String
        val banner = params[10] as String?

        ShoppingListUiState(
            currentTab = tab,
            activeStoreFilter = storeFilter,
            priceCompareQuery = priceQuery,
            syncStatus = sync,
            showAddDialog = showAdd,
            showSyncDialog = showSync,
            showBudgetDialog = showBudget,
            showAlertsDialog = showAlerts,
            showCsvPreviewDialog = showCsv,
            csvPreviewText = csvText,
            bannerMessage = banner
        )
    }.flatMapLatest { baseState ->
        combine(
            repository.getItems(baseState.syncStatus.listCode, baseState.activeStoreFilter),
            repository.getPricesForItem(baseState.priceCompareQuery),
            repository.getAllCircularDeals(),
            repository.getFavoriteMatchedDeals(),
            repository.getActiveBudget()
        ) { items, prices, circulars, favoriteDeals, budget ->
            baseState.copy(
                items = items,
                storePrices = prices,
                circularDeals = circulars,
                favoriteDeals = favoriteDeals,
                activeBudget = budget
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ShoppingListUiState()
    )

    fun selectTab(tab: AppTab) {
        _currentTab.value = tab
    }

    fun setStoreFilter(store: String) {
        _activeStoreFilter.value = store
    }

    fun setPriceCompareQuery(query: String) {
        _priceCompareQuery.value = query
    }

    fun toggleItemChecked(item: ShoppingItem) {
        viewModelScope.launch {
            repository.toggleChecked(item.id, !item.isChecked)
            // Update active budget spent if trip is active
            val budget = uiState.value.activeBudget
            if (budget != null && budget.isTripActive) {
                val newSpent = if (!item.isChecked) {
                    budget.currentSpent + item.estimatedPrice
                } else {
                    (budget.currentSpent - item.estimatedPrice).coerceAtLeast(0.0)
                }
                repository.updateTripSpent(budget.id, newSpent)
            }
        }
    }

    fun toggleItemFavorite(item: ShoppingItem) {
        viewModelScope.launch {
            repository.toggleFavorite(item.id, !item.isFavorite)
        }
    }

    fun deleteItem(item: ShoppingItem) {
        viewModelScope.launch {
            repository.deleteItem(item.id)
        }
    }

    fun clearCheckedItems() {
        viewModelScope.launch {
            repository.clearChecked(repository.syncManager.getActiveListCode())
        }
    }

    fun addNewItem(
        name: String,
        category: String,
        quantity: Double,
        unit: String,
        weightInOz: Double,
        price: Double,
        targetStore: String,
        notes: String
    ) {
        if (name.isBlank()) return
        viewModelScope.launch {
            val resolvedCategory = if (category.isBlank() || category == GroceryCategory.OTHER.name) {
                GroceryCategory.guessCategory(name).name
            } else {
                category
            }
            val mUnit = MeasurementUnit.fromString(unit)
            val resolvedWeightOz = if (weightInOz > 0.0) weightInOz else mUnit.defaultWeightInOz

            val newItem = ShoppingItem(
                name = name.trim(),
                category = resolvedCategory,
                quantity = if (quantity <= 0.0) 1.0 else quantity,
                unit = mUnit.label,
                weightInOz = resolvedWeightOz,
                estimatedPrice = price,
                targetStore = targetStore,
                notes = notes.trim(),
                listCode = repository.syncManager.getActiveListCode()
            )
            repository.addItem(newItem)
            _showAddDialog.value = false
            showBanner("Added '${newItem.name}' to shopping list")
        }
    }

    fun addFromBarcode(barcode: String): Boolean {
        val product = BarcodePantryCatalog.lookup(barcode)
        return if (product != null) {
            addNewItem(
                name = product.name,
                category = product.category.name,
                quantity = product.quantity,
                unit = product.unit.label,
                weightInOz = product.packageOz,
                price = product.estimatedPrice,
                targetStore = "All Stores",
                notes = "Scanned from pantry (UPC: ${product.barcode})"
            )
            showBanner("Pantry Item Scanned: ${product.name}")
            true
        } else {
            // Add custom unknown item with barcode
            addNewItem(
                name = "Item $barcode",
                category = GroceryCategory.PANTRY.name,
                quantity = 1.0,
                unit = "pcs",
                weightInOz = 16.0,
                price = 2.99,
                targetStore = "All Stores",
                notes = "Custom Scanned Pantry Item (UPC: $barcode)"
            )
            showBanner("Pantry barcode recorded: $barcode")
            false
        }
    }

    fun addDealToShoppingList(deal: CircularDeal) {
        viewModelScope.launch {
            repository.addDealToShoppingList(deal)
            showBanner("Added deal '${deal.title}' to shopping list")
        }
    }

    // Budget Actions
    fun saveTripBudget(storeName: String, targetBudget: Double) {
        viewModelScope.launch {
            val budget = StoreTripBudget(
                storeName = storeName,
                targetBudget = targetBudget,
                currentSpent = uiState.value.checkedCost,
                isTripActive = true
            )
            repository.saveBudget(budget)
            _showBudgetDialog.value = false
            showBanner("Store visit budget set: $${String.format("%.2f", targetBudget)}")
        }
    }

    fun endTrip() {
        val budget = uiState.value.activeBudget
        if (budget != null) {
            viewModelScope.launch {
                repository.setTripActive(budget.id, false)
                showBanner("Store visit completed. Spent: $${String.format("%.2f", budget.currentSpent)}")
            }
        }
    }

    // Family Sync Actions
    fun joinSyncCode(code: String) {
        repository.syncManager.joinList(code)
        _showSyncDialog.value = false
        showBanner("Connected to Family List Code: ${code.uppercase()}")
    }

    fun generateNewSyncCode(): String {
        val code = repository.syncManager.generateNewCode()
        showBanner("Generated new 6-character Family Code: $code")
        return code
    }

    fun toggleOfflineMode() {
        val current = repository.syncManager.syncState.value.isOnline
        repository.syncManager.toggleOnline(!current)
    }

    // CSV Export Actions
    fun exportCsv(context: Context) {
        viewModelScope.launch {
            val items = repository.getAllItemsForExport(repository.syncManager.getActiveListCode())
            CsvExportManager.shareCsv(context, items, repository.syncManager.getActiveListCode())
        }
    }

    fun previewCsv() {
        viewModelScope.launch {
            val items = repository.getAllItemsForExport(repository.syncManager.getActiveListCode())
            _csvPreviewText.value = CsvExportManager.generateCsvContent(items)
            _showCsvPreviewDialog.value = true
        }
    }

    // Dialog state toggles
    fun setShowAddDialog(show: Boolean) { _showAddDialog.value = show }
    fun setShowSyncDialog(show: Boolean) { _showSyncDialog.value = show }
    fun setShowBudgetDialog(show: Boolean) { _showBudgetDialog.value = show }
    fun setShowAlertsDialog(show: Boolean) { _showAlertsDialog.value = show }
    fun setShowCsvPreviewDialog(show: Boolean) { _showCsvPreviewDialog.value = show }

    fun showBanner(message: String) {
        _bannerMessage.value = message
    }

    fun clearBanner() {
        _bannerMessage.value = null
    }

    class Factory(private val context: Context) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            val db = AppDatabase.getDatabase(context)
            val sync = FamilySyncManager(context)
            val repo = ShoppingRepository(db, sync)
            return ShoppingListViewModel(repo) as T
        }
    }
}
