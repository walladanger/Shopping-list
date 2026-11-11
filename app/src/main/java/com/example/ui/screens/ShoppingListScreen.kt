package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.GroceryCategory
import com.example.ui.components.BudgetTrackerHUD
import com.example.ui.components.ListonicItemRow
import com.example.ui.components.QuickAddDialog
import com.example.ui.components.StoreFilterBar
import com.example.ui.theme.*
import com.example.ui.viewmodel.ShoppingListUiState
import com.example.ui.viewmodel.ShoppingListViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShoppingListScreen(
    viewModel: ShoppingListViewModel,
    uiState: ShoppingListUiState,
    onOpenScanner: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showCheckedSection by remember { mutableStateOf(true) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = if (uiState.activeStoreFilter == "All Stores") "SmartList" else uiState.activeStoreFilter,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = ListonicTextPrimary
                        )

                        // 6-Character Family Sync Badge (tap to open sync dialog)
                        Surface(
                            color = ListonicSurfaceVariant,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .clickable { viewModel.setShowSyncDialog(true) }
                                .testTag("btn_sync_badge")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(if (uiState.syncStatus.isOnline) BrandMint else BogoAmber)
                                )
                                Text(
                                    text = uiState.syncStatus.listCode,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ListonicTextSecondary
                                )
                            }
                        }
                    }
                },
                actions = {
                    // Favorite Circular Alerts Bell with Badge
                    IconButton(
                        onClick = { viewModel.setShowAlertsDialog(true) },
                        modifier = Modifier.testTag("btn_circular_alerts")
                    ) {
                        BadgedBox(
                            badge = {
                                if (uiState.favoriteSaleMatchCount > 0) {
                                    Badge(containerColor = BogoAmber, contentColor = Color.Black) {
                                        Text("${uiState.favoriteSaleMatchCount}")
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Notifications,
                                contentDescription = "Circular Alerts",
                                tint = if (uiState.favoriteSaleMatchCount > 0) BogoAmber else ListonicTextSecondary
                            )
                        }
                    }

                    // CSV Export Action
                    IconButton(
                        onClick = { viewModel.previewCsv() },
                        modifier = Modifier.testTag("btn_export_csv")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Export CSV",
                            tint = ListonicTextSecondary
                        )
                    }

                    // Barcode Scanner Action
                    IconButton(
                        onClick = onOpenScanner,
                        modifier = Modifier.testTag("btn_barcode_scanner")
                    ) {
                        Icon(
                            imageVector = Icons.Default.QrCodeScanner,
                            contentDescription = "Pantry Scanner",
                            tint = BrandBlueLight
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = ListonicBackground,
                    titleContentColor = ListonicTextPrimary
                )
            )
        },
        floatingActionButton = {
            // Listonic Styled Floating + Add Button
            ExtendedFloatingActionButton(
                onClick = { viewModel.setShowAddDialog(true) },
                icon = { Icon(Icons.Default.Add, contentDescription = "Add") },
                text = { Text("Add Item", fontWeight = FontWeight.Bold) },
                containerColor = BrandBlue,
                contentColor = Color.White,
                shape = CircleShape,
                modifier = Modifier
                    .padding(bottom = 60.dp)
                    .testTag("fab_add_item")
            )
        },
        containerColor = ListonicBackground,
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Horizontal Store Filter Bar (Walmart, Publix, Winn-Dixie, Aldi)
            StoreFilterBar(
                selectedStore = uiState.activeStoreFilter,
                onStoreSelected = { viewModel.setStoreFilter(it) },
                publixBogoCount = uiState.activeBogoCount
            )

            // Budget Tracker HUD (in-store budget bar)
            BudgetTrackerHUD(
                budget = uiState.activeBudget,
                checkedSpent = uiState.checkedCost,
                onOpenBudgetDialog = { viewModel.setShowBudgetDialog(true) },
                onEndTrip = { viewModel.endTrip() }
            )

            // In-App Notification Banner
            AnimatedVisibility(visible = uiState.bannerMessage != null) {
                uiState.bannerMessage?.let { msg ->
                    Surface(
                        color = Color(0xFF1E3A8A),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp)
                            .clickable { viewModel.clearBanner() }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = BrandMint, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = msg, fontSize = 12.sp, color = Color.White, modifier = Modifier.weight(1f))
                            Icon(Icons.Default.Close, contentDescription = "Close", tint = ListonicTextSecondary, modifier = Modifier.size(14.dp))
                        }
                    }
                }
            }

            // Main Listonic Grocery List
            if (uiState.items.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "🛒",
                            fontSize = 48.sp
                        )
                        Text(
                            text = "Your shopping list is empty",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = ListonicTextPrimary
                        )
                        Text(
                            text = "Tap '+ Add Item' or scan barcodes from your pantry to begin.",
                            fontSize = 13.sp,
                            color = ListonicTextMuted,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                        Button(
                            onClick = { viewModel.setShowAddDialog(true) },
                            colors = ButtonDefaults.buttonColors(containerColor = BrandBlue)
                        ) {
                            Text("Add First Item")
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = 72.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    // Grouped Unchecked Items by Category (Produce, Dairy, Meat, Pantry, etc.)
                    uiState.groupedUncheckedItems.forEach { (category, itemsInCategory) ->
                        item(key = "header_${category.name}") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = category.displayName,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = ListonicTextPrimary
                                    )
                                    Text(
                                        text = category.iconEmoji,
                                        fontSize = 14.sp
                                    )
                                }
                                Text(
                                    text = "${itemsInCategory.size}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = ListonicTextMuted
                                )
                            }
                        }

                        items(itemsInCategory, key = { it.id }) { item ->
                            ListonicItemRow(
                                item = item,
                                onToggleChecked = { viewModel.toggleItemChecked(item) },
                                onToggleFavorite = { viewModel.toggleItemFavorite(item) },
                                onDelete = { viewModel.deleteItem(item) }
                            )
                        }
                    }

                    // Checked Items Section (Collapsible "(X) Show checked items" matching Listonic)
                    if (uiState.checkedItems.isNotEmpty()) {
                        item(key = "checked_header") {
                            Spacer(modifier = Modifier.height(16.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { showCheckedSection = !showCheckedSection }
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = if (showCheckedSection) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                        contentDescription = "Toggle checked items",
                                        tint = ListonicTextSecondary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = "(${uiState.checkedItems.size}) Checked items",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = ListonicTextSecondary
                                    )
                                }

                                TextButton(
                                    onClick = { viewModel.clearCheckedItems() },
                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                                    modifier = Modifier.height(28.dp)
                                ) {
                                    Text("Clear All", fontSize = 12.sp, color = AlertRed)
                                }
                            }
                        }

                        if (showCheckedSection) {
                            items(uiState.checkedItems, key = { it.id }) { item ->
                                ListonicItemRow(
                                    item = item,
                                    onToggleChecked = { viewModel.toggleItemChecked(item) },
                                    onToggleFavorite = { viewModel.toggleItemFavorite(item) },
                                    onDelete = { viewModel.deleteItem(item) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Quick Add Dialog
    if (uiState.showAddDialog) {
        QuickAddDialog(
            initialStore = uiState.activeStoreFilter,
            onDismiss = { viewModel.setShowAddDialog(false) },
            onAddItem = { name, cat, qty, unit, weightOz, price, store, notes ->
                viewModel.addNewItem(name, cat, qty, unit, weightOz, price, store, notes)
            }
        )
    }
}
