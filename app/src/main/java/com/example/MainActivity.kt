package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.CompareArrows
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.dialogs.BudgetDialog
import com.example.ui.dialogs.CircularAlertsDialog
import com.example.ui.dialogs.CsvExportDialog
import com.example.ui.dialogs.FamilySyncDialog
import com.example.ui.screens.BarcodeScannerScreen
import com.example.ui.screens.CircularsBogoScreen
import com.example.ui.screens.PriceComparisonScreen
import com.example.ui.screens.ShoppingListScreen
import com.example.ui.theme.*
import com.example.ui.viewmodel.AppTab
import com.example.ui.viewmodel.ShoppingListViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SmartListTheme {
                MainApp()
            }
        }
    }
}

@Composable
fun MainApp() {
    val context = LocalContext.current
    val viewModel: ShoppingListViewModel = viewModel(
        factory = ShoppingListViewModel.Factory(context)
    )
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Handle back button to return to LIST tab if inside another screen
    BackHandler(enabled = uiState.currentTab != AppTab.LIST) {
        viewModel.selectTab(AppTab.LIST)
    }

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = ListonicSurface,
                contentColor = ListonicTextPrimary,
                windowInsets = WindowInsets.navigationBars,
                tonalElevation = 8.dp,
                modifier = Modifier.testTag("bottom_nav_bar")
            ) {
                // 1. List Tab
                NavigationBarItem(
                    selected = uiState.currentTab == AppTab.LIST,
                    onClick = { viewModel.selectTab(AppTab.LIST) },
                    icon = {
                        BadgedBox(
                            badge = {
                                if (uiState.uncheckedItems.isNotEmpty()) {
                                    Badge(
                                        containerColor = BrandBlue,
                                        contentColor = Color.White
                                    ) {
                                        Text("${uiState.uncheckedItems.size}")
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = if (uiState.currentTab == AppTab.LIST) Icons.Default.ShoppingCart else Icons.Outlined.ShoppingCart,
                                contentDescription = "List"
                            )
                        }
                    },
                    label = { Text("List", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = BrandBlue,
                        selectedTextColor = BrandBlue,
                        unselectedIconColor = ListonicTextSecondary,
                        unselectedTextColor = ListonicTextSecondary,
                        indicatorColor = ListonicSurfaceVariant
                    ),
                    modifier = Modifier.testTag("nav_tab_list")
                )

                // 2. Price Compare ($/oz)
                NavigationBarItem(
                    selected = uiState.currentTab == AppTab.COMPARE,
                    onClick = { viewModel.selectTab(AppTab.COMPARE) },
                    icon = {
                        Icon(
                            imageVector = if (uiState.currentTab == AppTab.COMPARE) Icons.Default.CompareArrows else Icons.Outlined.CompareArrows,
                            contentDescription = "Compare"
                        )
                    },
                    label = { Text("Compare", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = PerOzCyan,
                        selectedTextColor = PerOzCyan,
                        unselectedIconColor = ListonicTextSecondary,
                        unselectedTextColor = ListonicTextSecondary,
                        indicatorColor = ListonicSurfaceVariant
                    ),
                    modifier = Modifier.testTag("nav_tab_compare")
                )

                // 3. Circulars & BOGO Deals
                NavigationBarItem(
                    selected = uiState.currentTab == AppTab.CIRCULARS,
                    onClick = { viewModel.selectTab(AppTab.CIRCULARS) },
                    icon = {
                        BadgedBox(
                            badge = {
                                if (uiState.activeBogoCount > 0) {
                                    Badge(containerColor = BogoAmber, contentColor = Color.Black) {
                                        Text("${uiState.activeBogoCount}")
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = if (uiState.currentTab == AppTab.CIRCULARS) Icons.Default.LocalOffer else Icons.Outlined.LocalOffer,
                                contentDescription = "Deals"
                            )
                        }
                    },
                    label = { Text("BOGOs", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = BogoAmber,
                        selectedTextColor = BogoAmber,
                        unselectedIconColor = ListonicTextSecondary,
                        unselectedTextColor = ListonicTextSecondary,
                        indicatorColor = ListonicSurfaceVariant
                    ),
                    modifier = Modifier.testTag("nav_tab_circulars")
                )

                // 4. Barcode Pantry Scanner
                NavigationBarItem(
                    selected = uiState.currentTab == AppTab.SCANNER,
                    onClick = { viewModel.selectTab(AppTab.SCANNER) },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.QrCodeScanner,
                            contentDescription = "Scan"
                        )
                    },
                    label = { Text("Pantry Scan", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = BrandMint,
                        selectedTextColor = BrandMint,
                        unselectedIconColor = ListonicTextSecondary,
                        unselectedTextColor = ListonicTextSecondary,
                        indicatorColor = ListonicSurfaceVariant
                    ),
                    modifier = Modifier.testTag("nav_tab_scanner")
                )

                // 5. In-Store Budget HUD
                NavigationBarItem(
                    selected = uiState.currentTab == AppTab.BUDGET,
                    onClick = { viewModel.setShowBudgetDialog(true) },
                    icon = {
                        Icon(
                            imageVector = if (uiState.activeBudget?.isTripActive == true) Icons.Default.AccountBalanceWallet else Icons.Outlined.AccountBalanceWallet,
                            contentDescription = "Budget"
                        )
                    },
                    label = { Text("Budget", fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = BrandMint,
                        selectedTextColor = BrandMint,
                        unselectedIconColor = ListonicTextSecondary,
                        unselectedTextColor = ListonicTextSecondary,
                        indicatorColor = ListonicSurfaceVariant
                    ),
                    modifier = Modifier.testTag("nav_tab_budget")
                )
            }
        },
        containerColor = ListonicBackground,
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (uiState.currentTab) {
                AppTab.LIST -> {
                    ShoppingListScreen(
                        viewModel = viewModel,
                        uiState = uiState,
                        onOpenScanner = { viewModel.selectTab(AppTab.SCANNER) }
                    )
                }
                AppTab.COMPARE -> {
                    PriceComparisonScreen(
                        viewModel = viewModel,
                        uiState = uiState
                    )
                }
                AppTab.CIRCULARS -> {
                    CircularsBogoScreen(
                        viewModel = viewModel,
                        uiState = uiState
                    )
                }
                AppTab.SCANNER -> {
                    BarcodeScannerScreen(
                        viewModel = viewModel
                    )
                }
                AppTab.BUDGET -> {
                    ShoppingListScreen(
                        viewModel = viewModel,
                        uiState = uiState,
                        onOpenScanner = { viewModel.selectTab(AppTab.SCANNER) }
                    )
                }
            }
        }
    }

    // Modal Dialogs
    if (uiState.showSyncDialog) {
        FamilySyncDialog(
            viewModel = viewModel,
            uiState = uiState,
            onDismiss = { viewModel.setShowSyncDialog(false) }
        )
    }

    if (uiState.showCsvPreviewDialog) {
        CsvExportDialog(
            viewModel = viewModel,
            uiState = uiState,
            onDismiss = { viewModel.setShowCsvPreviewDialog(false) }
        )
    }

    if (uiState.showBudgetDialog) {
        BudgetDialog(
            viewModel = viewModel,
            uiState = uiState,
            onDismiss = { viewModel.setShowBudgetDialog(false) }
        )
    }

    if (uiState.showAlertsDialog) {
        CircularAlertsDialog(
            viewModel = viewModel,
            uiState = uiState,
            onDismiss = { viewModel.setShowAlertsDialog(false) }
        )
    }
}
