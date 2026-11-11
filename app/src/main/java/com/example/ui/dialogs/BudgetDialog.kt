package com.example.ui.dialogs

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.ui.theme.*
import com.example.ui.viewmodel.ShoppingListUiState
import com.example.ui.viewmodel.ShoppingListViewModel

@Composable
fun BudgetDialog(
    viewModel: ShoppingListViewModel,
    uiState: ShoppingListUiState,
    onDismiss: () -> Unit
) {
    var selectedStore by remember { mutableStateOf(if (uiState.activeStoreFilter != "All Stores") uiState.activeStoreFilter else "Publix") }
    var targetBudgetText by remember { mutableStateOf(uiState.activeBudget?.targetBudget?.let { String.format("%.0f", it) } ?: "50") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = ListonicSurface,
            border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(ListonicBorder)),
            modifier = Modifier.fillMaxWidth().testTag("dialog_budget")
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.AccountBalanceWallet, contentDescription = null, tint = BrandMint)
                    Text("Store Visit Budget", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = ListonicTextPrimary)
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Track your real-time spending in the aisle as you check off items into your cart.",
                    fontSize = 12.sp,
                    color = ListonicTextMuted
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text("Select Store", fontSize = 12.sp, color = ListonicTextSecondary)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("Publix", "Aldi", "Walmart", "Winn-Dixie", "All Stores").forEach { store ->
                        FilterChip(
                            selected = selectedStore == store,
                            onClick = { selectedStore = store },
                            label = { Text(store, fontSize = 12.sp) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = targetBudgetText,
                    onValueChange = { targetBudgetText = it },
                    label = { Text("Target Budget ($)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BrandBlue,
                        unfocusedBorderColor = ListonicBorder,
                        focusedTextColor = ListonicTextPrimary,
                        unfocusedTextColor = ListonicTextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel", color = ListonicTextSecondary)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val target = targetBudgetText.toDoubleOrNull() ?: 50.0
                            viewModel.saveTripBudget(selectedStore, target)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = BrandMint, contentColor = Color.Black)
                    ) {
                        Text("Start Trip Budget", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
