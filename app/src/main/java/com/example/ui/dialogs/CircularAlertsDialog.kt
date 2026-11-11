package com.example.ui.dialogs

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.ui.theme.*
import com.example.ui.viewmodel.ShoppingListUiState
import com.example.ui.viewmodel.ShoppingListViewModel

@Composable
fun CircularAlertsDialog(
    viewModel: ShoppingListViewModel,
    uiState: ShoppingListUiState,
    onDismiss: () -> Unit
) {
    val favoriteDeals = uiState.favoriteDeals

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = ListonicSurface,
            border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(ListonicBorder)),
            modifier = Modifier.fillMaxWidth().testTag("dialog_circular_alerts")
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.NotificationsActive,
                        contentDescription = null,
                        tint = BogoAmber
                    )
                    Text(
                        text = "Favorite Items on Sale",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = ListonicTextPrimary
                    )
                }

                Text(
                    text = "Weekly circular deals matching items you marked as favorites ⭐",
                    fontSize = 12.sp,
                    color = ListonicTextMuted,
                    modifier = Modifier.padding(vertical = 4.dp)
                )

                Spacer(modifier = Modifier.height(10.dp))

                if (favoriteDeals.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("✨", fontSize = 32.sp)
                            Text(
                                text = "No circular deals match your favorites right now.",
                                fontSize = 13.sp,
                                color = ListonicTextMuted,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 300.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(favoriteDeals, key = { it.id }) { deal ->
                            Surface(
                                color = ListonicSurfaceVariant,
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = deal.storeName,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp,
                                                color = BrandMint
                                            )
                                            Surface(
                                                color = BogoAmber,
                                                shape = RoundedCornerShape(3.dp)
                                            ) {
                                                Text(
                                                    text = deal.savingsText,
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.Black,
                                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                                )
                                            }
                                        }

                                        Text(
                                            text = deal.title,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = ListonicTextPrimary,
                                            modifier = Modifier.padding(top = 2.dp)
                                        )

                                        if (deal.pricePerOz > 0.0) {
                                            Text(
                                                text = "$${String.format("%.2f", deal.dealPrice)} ($${String.format("%.3f", deal.pricePerOz)}/oz)",
                                                fontSize = 11.sp,
                                                color = PerOzCyan
                                            )
                                        }
                                    }

                                    IconButton(
                                        onClick = { viewModel.addDealToShoppingList(deal) }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.AddShoppingCart,
                                            contentDescription = "Add to list",
                                            tint = BrandBlueLight
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) {
                        Text("Close", color = ListonicTextSecondary)
                    }
                }
            }
        }
    }
}
