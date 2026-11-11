package com.example.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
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
import com.example.data.model.MeasurementUnit
import com.example.ui.theme.*

@Composable
fun QuickAddDialog(
    initialStore: String = "All Stores",
    onDismiss: () -> Unit,
    onAddItem: (name: String, category: String, qty: Double, unit: String, weightOz: Double, price: Double, store: String, notes: String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var quantity by remember { mutableDoubleStateOf(1.0) }
    var selectedUnit by remember { mutableStateOf(MeasurementUnit.PIECES) }
    var selectedCategory by remember { mutableStateOf(GroceryCategory.OTHER) }
    var selectedStore by remember { mutableStateOf(if (initialStore.isNotBlank()) initialStore else "All Stores") }
    var priceText by remember { mutableStateOf("") }
    var weightOzText by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    // Auto-guess category as user types
    LaunchedEffect(name) {
        if (name.isNotBlank()) {
            val guessed = GroceryCategory.guessCategory(name)
            if (guessed != GroceryCategory.OTHER) {
                selectedCategory = guessed
            }
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = ListonicSurface,
            border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(ListonicBorder)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp)
                .testTag("quick_add_dialog")
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .fillMaxWidth()
            ) {
                Text(
                    text = "Add Shopping Item",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = ListonicTextPrimary
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Name Input
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Item Name (e.g. Chicken breast, Milk)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BrandBlue,
                        unfocusedBorderColor = ListonicBorder,
                        focusedTextColor = ListonicTextPrimary,
                        unfocusedTextColor = ListonicTextPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_item_name")
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Quantity and Unit Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Quantity",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = ListonicTextSecondary
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilledIconButton(
                            onClick = { if (quantity > 1.0) quantity -= 1.0 },
                            colors = IconButtonDefaults.filledIconButtonColors(containerColor = ListonicSurfaceVariant),
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(Icons.Default.Remove, contentDescription = "Decrease", tint = Color.White)
                        }

                        Text(
                            text = if (quantity % 1.0 == 0.0) "${quantity.toInt()}" else "$quantity",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = ListonicTextPrimary,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )

                        FilledIconButton(
                            onClick = { quantity += 1.0 },
                            colors = IconButtonDefaults.filledIconButtonColors(containerColor = ListonicSurfaceVariant),
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Increase", tint = Color.White)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Unit Selector Chips
                Text("Unit of Measure", fontSize = 12.sp, color = ListonicTextMuted)
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val commonUnits = listOf(
                        MeasurementUnit.PIECES,
                        MeasurementUnit.LB,
                        MeasurementUnit.OZ,
                        MeasurementUnit.GALLON,
                        MeasurementUnit.CAN,
                        MeasurementUnit.LOAF,
                        MeasurementUnit.BOX,
                        MeasurementUnit.DOZEN
                    )
                    commonUnits.forEach { unit ->
                        val isSelected = selectedUnit == unit
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                selectedUnit = unit
                                if (weightOzText.isBlank() && unit.defaultWeightInOz > 0) {
                                    weightOzText = (unit.defaultWeightInOz * quantity).toString()
                                }
                            },
                            label = { Text(unit.pluralLabel, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BrandBlue,
                                selectedLabelColor = Color.White,
                                containerColor = ListonicSurfaceVariant,
                                labelColor = ListonicTextSecondary
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Target Store Chips
                Text("Target Store", fontSize = 12.sp, color = ListonicTextMuted)
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("All Stores", "Publix", "Aldi", "Walmart", "Winn-Dixie").forEach { store ->
                        val isSelected = selectedStore == store
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedStore = store },
                            label = { Text(store, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = when (store) {
                                    "Publix" -> Color(0xFF0F5132)
                                    "Aldi" -> Color(0xFF0C4A6E)
                                    "Walmart" -> Color(0xFF1E3A8A)
                                    "Winn-Dixie" -> Color(0xFF7F1D1D)
                                    else -> BrandBlue
                                },
                                selectedLabelColor = Color.White,
                                containerColor = ListonicSurfaceVariant,
                                labelColor = ListonicTextSecondary
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Price and Weight in Oz inputs for $/oz comparison
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = priceText,
                        onValueChange = { priceText = it },
                        label = { Text("Est. Price ($)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )

                    OutlinedTextField(
                        value = weightOzText,
                        onValueChange = { weightOzText = it },
                        label = { Text("Total Oz") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                }

                // Price Per Oz preview calculation
                val p = priceText.toDoubleOrNull() ?: 0.0
                val oz = weightOzText.toDoubleOrNull() ?: (selectedUnit.defaultWeightInOz * quantity)
                if (p > 0.0 && oz > 0.0) {
                    val perOz = p / oz
                    val perLb = perOz * 16.0
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Unit Price: $${String.format("%.3f", perOz)}/oz ($${String.format("%.2f", perLb)}/lb)",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = PerOzCyan
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Dialog Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel", color = ListonicTextSecondary)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (name.isNotBlank()) {
                                val priceVal = priceText.toDoubleOrNull() ?: 0.0
                                val weightVal = weightOzText.toDoubleOrNull() ?: (selectedUnit.defaultWeightInOz * quantity)
                                onAddItem(
                                    name,
                                    selectedCategory.name,
                                    quantity,
                                    selectedUnit.label,
                                    weightVal,
                                    priceVal,
                                    selectedStore,
                                    notes
                                )
                            }
                        },
                        enabled = name.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
                        modifier = Modifier.testTag("btn_confirm_add")
                    ) {
                        Text("Add to List")
                    }
                }
            }
        }
    }
}
