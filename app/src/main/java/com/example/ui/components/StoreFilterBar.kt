package com.example.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

@Composable
fun StoreFilterBar(
    selectedStore: String,
    onStoreSelected: (String) -> Unit,
    publixBogoCount: Int = 0,
    modifier: Modifier = Modifier
) {
    val stores = listOf("All Stores", "Publix", "Aldi", "Walmart", "Winn-Dixie")
    val scrollState = rememberScrollState()

    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(scrollState)
            .padding(horizontal = 16.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        stores.forEach { store ->
            val isSelected = store.equals(selectedStore, ignoreCase = true)
            FilterChip(
                selected = isSelected,
                onClick = { onStoreSelected(store) },
                label = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = store,
                            fontSize = 13.sp,
                            color = if (isSelected) Color.White else ListonicTextSecondary
                        )
                        if (store == "Publix" && publixBogoCount > 0) {
                            Surface(
                                color = BogoAmber,
                                shape = MaterialTheme.shapes.extraSmall,
                                modifier = Modifier.padding(start = 2.dp)
                            ) {
                                Text(
                                    text = "BOGO",
                                    fontSize = 9.sp,
                                    color = Color.Black,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                )
                            }
                        }
                    }
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = BrandBlue,
                    containerColor = ListonicSurfaceVariant,
                    labelColor = ListonicTextSecondary,
                    selectedLabelColor = Color.White
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = isSelected,
                    borderColor = ListonicBorder,
                    selectedBorderColor = BrandBlue
                ),
                modifier = Modifier.testTag("filter_chip_${store.lowercase().replace(" ", "_")}")
            )
        }
    }
}
