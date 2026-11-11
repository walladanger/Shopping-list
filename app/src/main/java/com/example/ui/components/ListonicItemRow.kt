package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.GroceryCategory
import com.example.data.model.ShoppingItem
import com.example.ui.theme.*

@Composable
fun ListonicItemRow(
    item: ShoppingItem,
    onToggleChecked: () -> Unit,
    onToggleFavorite: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val category = GroceryCategory.fromString(item.category)
    val checkColor by animateColorAsState(
        targetValue = if (item.isChecked) BrandMint else BrandBlue,
        label = "checkColor"
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onToggleChecked() }
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .testTag("item_row_${item.id}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Category Icon Badge
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(if (item.isChecked) ListonicSurfaceVariant else category.color.copy(alpha = 0.18f)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = category.iconEmoji,
                fontSize = 18.sp
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        // Name, Quantity, Store, and Price per Oz
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = item.name,
                    color = if (item.isChecked) ListonicTextMuted else ListonicTextPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    textDecoration = if (item.isChecked) TextDecoration.LineThrough else TextDecoration.None,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                // Quantity badge (e.g. "2 lbs", "1 loaf", "6 pieces")
                Surface(
                    color = if (item.isChecked) Color.Transparent else ListonicSurfaceVariant,
                    shape = RoundedCornerShape(6.dp)
                ) {
                    val qtyText = if (item.quantity % 1.0 == 0.0) {
                        "${item.quantity.toInt()} ${item.unit}"
                    } else {
                        "${item.quantity} ${item.unit}"
                    }
                    Text(
                        text = qtyText,
                        color = if (item.isChecked) ListonicTextMuted else ListonicTextSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(3.dp))

            // Subtitle Row: Store badge + Price-per-oz indicator + Notes
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Store Tag
                if (item.targetStore != "All Stores") {
                    Surface(
                        color = when (item.targetStore) {
                            "Publix" -> Color(0xFF0F5132)
                            "Aldi" -> Color(0xFF0C4A6E)
                            "Walmart" -> Color(0xFF1E3A8A)
                            "Winn-Dixie" -> Color(0xFF7F1D1D)
                            else -> ListonicBorder
                        },
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = item.targetStore,
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                        )
                    }
                }

                // Price & Price Per Ounce indicator (strictly per oz as requested)
                if (item.pricePerOz > 0.0) {
                    Text(
                        text = "$${String.format("%.2f", item.estimatedPrice)} ($${String.format("%.3f", item.pricePerOz)}/oz)",
                        color = if (item.isChecked) ListonicTextMuted else PerOzCyan,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                } else if (item.estimatedPrice > 0.0) {
                    Text(
                        text = "$${String.format("%.2f", item.estimatedPrice)}",
                        color = if (item.isChecked) ListonicTextMuted else ListonicTextSecondary,
                        fontSize = 11.sp
                    )
                }

                if (item.notes.isNotBlank()) {
                    Text(
                        text = "• ${item.notes}",
                        color = ListonicTextMuted,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Action Icons: Favorite Star & Delete Button
        IconButton(
            onClick = onToggleFavorite,
            modifier = Modifier.size(36.dp)
        ) {
            Icon(
                imageVector = if (item.isFavorite) Icons.Default.Star else Icons.Outlined.StarBorder,
                contentDescription = "Favorite item",
                tint = if (item.isFavorite) BogoAmber else ListonicTextMuted,
                modifier = Modifier.size(20.dp)
            )
        }

        IconButton(
            onClick = onDelete,
            modifier = Modifier.size(36.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Delete,
                contentDescription = "Delete item",
                tint = ListonicTextMuted.copy(alpha = 0.6f),
                modifier = Modifier.size(18.dp)
            )
        }

        Spacer(modifier = Modifier.width(4.dp))

        // Checkbox Ring (Listonic circular style)
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(if (item.isChecked) checkColor else Color.Transparent)
                .clickable { onToggleChecked() }
                .then(
                    if (!item.isChecked) {
                        Modifier.background(Color.Transparent)
                    } else Modifier
                ),
            contentAlignment = Alignment.Center
        ) {
            if (item.isChecked) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Checked",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            } else {
                Surface(
                    shape = CircleShape,
                    color = Color.Transparent,
                    border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(checkColor)),
                    modifier = Modifier.size(26.dp)
                ) {}
            }
        }
    }
}
