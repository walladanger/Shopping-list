package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.model.GroceryCategory
import com.example.data.model.StorePrice
import com.example.ui.theme.*
import com.example.ui.viewmodel.ShoppingListUiState
import com.example.ui.viewmodel.ShoppingListViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PriceComparisonScreen(
    viewModel: ShoppingListViewModel,
    uiState: ShoppingListUiState,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf(uiState.priceCompareQuery) }
    var showAddPriceDialog by remember { mutableStateOf(false) }

    val presetItems = listOf(
        "Chicken Breast",
        "Milk",
        "Eggs",
        "Greek Yogurt",
        "Strawberries",
        "Bread",
        "Pasta"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Store Price Comparison ($/oz)",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = ListonicTextPrimary
                    )
                },
                actions = {
                    IconButton(
                        onClick = { showAddPriceDialog = true },
                        modifier = Modifier.testTag("btn_add_store_price")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Add Store Price",
                            tint = BrandBlueLight
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = ListonicBackground)
            )
        },
        containerColor = ListonicBackground,
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(bottom = 60.dp)
        ) {
            // Search Input
            OutlinedTextField(
                value = searchQuery,
                onValueChange = {
                    searchQuery = it
                    viewModel.setPriceCompareQuery(it)
                },
                label = { Text("Compare grocery item (e.g. Chicken breast, milk)") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = ListonicTextSecondary) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = BrandBlue,
                    unfocusedBorderColor = ListonicBorder,
                    focusedTextColor = ListonicTextPrimary,
                    unfocusedTextColor = ListonicTextPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .testTag("input_price_search")
            )

            // Preset Quick-Search Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                presetItems.forEach { item ->
                    val isSelected = searchQuery.equals(item, ignoreCase = true)
                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            searchQuery = item
                            viewModel.setPriceCompareQuery(item)
                        },
                        label = { Text(item, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BrandBlue,
                            selectedLabelColor = Color.White,
                            containerColor = ListonicSurfaceVariant,
                            labelColor = ListonicTextSecondary
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Sorted prices (cheapest $/oz first)
            val sortedPrices = uiState.storePrices.sortedBy { it.pricePerOz }

            if (sortedPrices.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("⚖️", fontSize = 42.sp)
                        Text(
                            text = "No prices found for '$searchQuery'",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = ListonicTextPrimary
                        )
                        Text(
                            text = "Try searching for 'chicken breast', 'milk', 'eggs', or tap '+' to add your store's price.",
                            fontSize = 13.sp,
                            color = ListonicTextMuted,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            } else {
                val bestPrice = sortedPrices.firstOrNull()

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Summary Banner
                    item {
                        Surface(
                            color = Color(0xFF0F392B),
                            shape = RoundedCornerShape(12.dp),
                            border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(BrandMint.copy(alpha = 0.5f))),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.Default.Star, contentDescription = null, tint = BrandMint, modifier = Modifier.size(18.dp))
                                    Text(
                                        text = "Best Price: ${bestPrice?.storeName} ($${String.format("%.3f", bestPrice?.pricePerOz ?: 0.0)}/oz • $${String.format("%.2f", bestPrice?.pricePerLb ?: 0.0)}/lb)",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                                if (bestPrice?.isBogo == true) {
                                    Text(
                                        text = "⚡ Active BOGO Deal makes ${bestPrice.storeName} the lowest unit price!",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = BogoAmberLight,
                                        modifier = Modifier.padding(top = 4.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Store Comparison Cards
                    items(sortedPrices, key = { it.id }) { price ->
                        val isBest = price.id == bestPrice?.id

                        Surface(
                            color = ListonicSurface,
                            shape = RoundedCornerShape(12.dp),
                            border = CardDefaults.outlinedCardBorder().copy(
                                brush = androidx.compose.ui.graphics.SolidColor(if (isBest) BrandMint else ListonicBorder)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("price_card_${price.storeName.lowercase()}")
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Surface(
                                            color = when (price.storeName) {
                                                "Publix" -> Color(0xFF0F5132)
                                                "Aldi" -> Color(0xFF0C4A6E)
                                                "Walmart" -> Color(0xFF1E3A8A)
                                                "Winn-Dixie" -> Color(0xFF7F1D1D)
                                                else -> ListonicBorder
                                            },
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Text(
                                                text = price.storeName,
                                                color = Color.White,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }

                                        if (isBest) {
                                            Surface(
                                                color = BrandMint,
                                                shape = RoundedCornerShape(4.dp)
                                            ) {
                                                Text(
                                                    text = "BEST VALUE",
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.Black,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }

                                        if (price.isBogo) {
                                            Surface(
                                                color = BogoAmber,
                                                shape = RoundedCornerShape(4.dp)
                                            ) {
                                                Text(
                                                    text = "BOGO",
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.Black,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                    }

                                    // Primary $/oz display
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = "$${String.format("%.3f", price.pricePerOz)}/oz",
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isBest) BrandMint else PerOzCyan
                                        )
                                        Text(
                                            text = "$${String.format("%.2f", price.pricePerLb)}/lb",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = ListonicTextSecondary
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = price.displayName,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = ListonicTextPrimary
                                        )
                                        Text(
                                            text = "${price.brandName} • $${String.format("%.2f", price.packagePrice)} for ${String.format("%.0f", price.packageOz)} oz",
                                            fontSize = 12.sp,
                                            color = ListonicTextMuted
                                        )
                                        if (price.bogoDetails != null) {
                                            Text(
                                                text = price.bogoDetails,
                                                fontSize = 11.sp,
                                                color = BogoAmberLight,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }

                                    // Add to Shopping list button
                                    Button(
                                        onClick = {
                                            viewModel.addNewItem(
                                                name = price.displayName,
                                                category = GroceryCategory.guessCategory(price.displayName).name,
                                                quantity = 1.0,
                                                unit = "pkg",
                                                weightInOz = price.packageOz,
                                                price = price.packagePrice,
                                                targetStore = price.storeName,
                                                notes = "Bought from ${price.storeName} at $${String.format("%.3f", price.pricePerOz)}/oz"
                                            )
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (isBest) BrandMint else ListonicSurfaceVariant,
                                            contentColor = if (isBest) Color.Black else Color.White
                                        ),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        modifier = Modifier.height(34.dp)
                                    ) {
                                        Icon(Icons.Default.AddShoppingCart, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Buy at ${price.storeName}", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Add Custom Price Dialog
    if (showAddPriceDialog) {
        AddStorePriceDialog(
            defaultItem = searchQuery,
            onDismiss = { showAddPriceDialog = false },
            onSave = { newPrice ->
                showAddPriceDialog = false
                viewModel.addNewItem(
                    name = newPrice.displayName,
                    category = GroceryCategory.guessCategory(newPrice.displayName).name,
                    quantity = 1.0,
                    unit = "pkg",
                    weightInOz = newPrice.packageOz,
                    price = newPrice.packagePrice,
                    targetStore = newPrice.storeName,
                    notes = "Custom Price: $${String.format("%.3f", newPrice.pricePerOz)}/oz"
                )
            }
        )
    }
}

@Composable
fun AddStorePriceDialog(
    defaultItem: String,
    onDismiss: () -> Unit,
    onSave: (StorePrice) -> Unit
) {
    var name by remember { mutableStateOf(defaultItem) }
    var selectedStore by remember { mutableStateOf("Publix") }
    var priceText by remember { mutableStateOf("") }
    var weightOzText by remember { mutableStateOf("16") }
    var isBogo by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = ListonicSurface,
            border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(ListonicBorder)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("Add Local Store Price", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = ListonicTextPrimary)
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Item Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text("Store", fontSize = 12.sp, color = ListonicTextMuted)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("Publix", "Aldi", "Walmart", "Winn-Dixie").forEach { store ->
                        FilterChip(
                            selected = selectedStore == store,
                            onClick = { selectedStore = store },
                            label = { Text(store) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = priceText,
                        onValueChange = { priceText = it },
                        label = { Text("Price ($)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = weightOzText,
                        onValueChange = { weightOzText = it },
                        label = { Text("Total Oz") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(vertical = 6.dp)
                ) {
                    Checkbox(checked = isBogo, onCheckedChange = { isBogo = it })
                    Text("This is an active BOGO Deal", fontSize = 13.sp, color = ListonicTextPrimary)
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val p = priceText.toDoubleOrNull() ?: 0.0
                            val oz = weightOzText.toDoubleOrNull() ?: 16.0
                            val storePrice = StorePrice(
                                normalizedKey = name.trim().lowercase(),
                                displayName = name.trim(),
                                storeName = selectedStore,
                                packagePrice = p,
                                packageOz = oz,
                                isBogo = isBogo,
                                bogoDetails = if (isBogo) "BOGO Deal" else null
                            )
                            onSave(storePrice)
                        },
                        enabled = name.isNotBlank() && priceText.toDoubleOrNull() != null
                    ) {
                        Text("Save Price")
                    }
                }
            }
        }
    }
}
