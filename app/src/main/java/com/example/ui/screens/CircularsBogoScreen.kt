package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.model.CircularDeal
import com.example.data.model.GroceryCategory
import com.example.ui.theme.*
import com.example.ui.viewmodel.ShoppingListUiState
import com.example.ui.viewmodel.ShoppingListViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CircularsBogoScreen(
    viewModel: ShoppingListViewModel,
    uiState: ShoppingListUiState,
    modifier: Modifier = Modifier
) {
    var selectedStore by remember { mutableStateOf("All Stores") }
    var onlyBogo by remember { mutableStateOf(false) }
    var showAddDealDialog by remember { mutableStateOf(false) }

    val filteredDeals = uiState.circularDeals.filter { deal ->
        val storeMatch = selectedStore == "All Stores" || deal.storeName.equals(selectedStore, ignoreCase = true)
        val bogoMatch = !onlyBogo || deal.isBogo
        storeMatch && bogoMatch
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Weekly Circulars & BOGOs",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = ListonicTextPrimary
                        )
                        Surface(
                            color = BogoAmber,
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = "${uiState.activeBogoCount} BOGOs",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Black,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                },
                actions = {
                    IconButton(
                        onClick = { showAddDealDialog = true },
                        modifier = Modifier.testTag("btn_add_circular_deal")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Add Flyer Deal", tint = BrandBlueLight)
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
            // Store and BOGO Filter Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Only BOGO Toggle Chip
                FilterChip(
                    selected = onlyBogo,
                    onClick = { onlyBogo = !onlyBogo },
                    label = {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Default.LocalOffer, contentDescription = null, modifier = Modifier.size(14.dp))
                            Text("BOGOs Only", fontSize = 12.sp)
                        }
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = BogoAmber,
                        selectedLabelColor = Color.Black,
                        containerColor = ListonicSurfaceVariant,
                        labelColor = ListonicTextSecondary
                    )
                )

                listOf("All Stores", "Publix", "Aldi", "Winn-Dixie", "Walmart").forEach { store ->
                    val isSelected = selectedStore == store
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedStore = store },
                        label = { Text(store, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = BrandBlue,
                            selectedLabelColor = Color.White,
                            containerColor = ListonicSurfaceVariant,
                            labelColor = ListonicTextSecondary
                        )
                    )
                }
            }

            // Circular Schedule Banner
            Surface(
                color = ListonicSurfaceVariant,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "📅 Current Ad Cycle Active",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = BrandMint
                        )
                        Text(
                            text = "Publix & Aldi circular sales updated weekly. BOGO savings automatically calculated.",
                            fontSize = 11.sp,
                            color = ListonicTextMuted
                        )
                    }
                }
            }

            // Deals List
            if (filteredDeals.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No circular deals match your filter.", color = ListonicTextMuted)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredDeals, key = { it.id }) { deal ->
                        Surface(
                            color = ListonicSurface,
                            shape = RoundedCornerShape(12.dp),
                            border = CardDefaults.outlinedCardBorder().copy(
                                brush = androidx.compose.ui.graphics.SolidColor(
                                    if (deal.isFavoriteMatch) BogoAmber else ListonicBorder
                                )
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("deal_card_${deal.id}")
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
                                            color = when (deal.storeName) {
                                                "Publix" -> Color(0xFF0F5132)
                                                "Aldi" -> Color(0xFF0C4A6E)
                                                "Walmart" -> Color(0xFF1E3A8A)
                                                "Winn-Dixie" -> Color(0xFF7F1D1D)
                                                else -> ListonicBorder
                                            },
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Text(
                                                text = deal.storeName,
                                                color = Color.White,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                            )
                                        }

                                        Surface(
                                            color = if (deal.isBogo) BogoAmber else BrandMint,
                                            shape = RoundedCornerShape(4.dp)
                                        ) {
                                            Text(
                                                text = deal.savingsText,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.Black,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }

                                        if (deal.isFavoriteMatch) {
                                            Surface(
                                                color = Color(0xFF452200),
                                                shape = RoundedCornerShape(4.dp)
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                                ) {
                                                    Icon(Icons.Default.Star, contentDescription = null, tint = BogoAmber, modifier = Modifier.size(12.dp))
                                                    Spacer(modifier = Modifier.width(2.dp))
                                                    Text("Favorite", fontSize = 9.sp, color = BogoAmberLight)
                                                }
                                            }
                                        }
                                    }

                                    // Price / Unit
                                    if (deal.pricePerOz > 0.0) {
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text(
                                                text = "$${String.format("%.3f", deal.pricePerOz)}/oz",
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = PerOzCyan
                                            )
                                            Text(
                                                text = "$${String.format("%.2f", deal.pricePerLb)}/lb",
                                                fontSize = 11.sp,
                                                color = ListonicTextSecondary
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    text = deal.title,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ListonicTextPrimary
                                )

                                if (deal.description.isNotBlank()) {
                                    Text(
                                        text = deal.description,
                                        fontSize = 12.sp,
                                        color = ListonicTextMuted,
                                        modifier = Modifier.padding(top = 2.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${deal.validDateRange} • $${String.format("%.2f", deal.dealPrice)}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = ListonicTextSecondary
                                    )

                                    Button(
                                        onClick = { viewModel.addDealToShoppingList(deal) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (deal.isBogo) BogoAmber else BrandBlue,
                                            contentColor = if (deal.isBogo) Color.Black else Color.White
                                        ),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                        modifier = Modifier.height(34.dp)
                                    ) {
                                        Icon(Icons.Default.AddShoppingCart, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Add to List", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Add Custom Deal Dialog
    if (showAddDealDialog) {
        AddCircularDealDialog(
            onDismiss = { showAddDealDialog = false },
            onSave = { newDeal ->
                showAddDealDialog = false
                viewModel.addDealToShoppingList(newDeal)
            }
        )
    }
}

@Composable
fun AddCircularDealDialog(
    onDismiss: () -> Unit,
    onSave: (CircularDeal) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var selectedStore by remember { mutableStateOf("Publix") }
    var dealType by remember { mutableStateOf("BOGO") }
    var priceText by remember { mutableStateOf("") }
    var ozText by remember { mutableStateOf("16") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = ListonicSurface,
            border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(ListonicBorder)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("Add Flyer / BOGO Deal", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = ListonicTextPrimary)
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Deal Title (e.g. Kerrygold Butter BOGO)") },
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
                    listOf("Publix", "Aldi", "Winn-Dixie", "Walmart").forEach { store ->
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
                        label = { Text("Deal Price ($)") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = ozText,
                        onValueChange = { ozText = it },
                        label = { Text("Total Oz") },
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val p = priceText.toDoubleOrNull() ?: 3.99
                            val oz = ozText.toDoubleOrNull() ?: 16.0
                            val deal = CircularDeal(
                                storeName = selectedStore,
                                title = title.trim(),
                                category = GroceryCategory.guessCategory(title).name,
                                dealType = dealType,
                                dealPrice = p,
                                packageOz = oz,
                                isBogo = dealType == "BOGO"
                            )
                            onSave(deal)
                        },
                        enabled = title.isNotBlank()
                    ) {
                        Text("Save Deal")
                    }
                }
            }
        }
    }
}
