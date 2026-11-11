package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.StoreTripBudget
import com.example.ui.theme.*

@Composable
fun BudgetTrackerHUD(
    budget: StoreTripBudget?,
    checkedSpent: Double,
    onOpenBudgetDialog: () -> Unit,
    onEndTrip: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (budget == null || !budget.isTripActive) {
        // Subtle compact banner offering to set a trip budget
        Surface(
            color = ListonicSurfaceVariant,
            shape = RoundedCornerShape(12.dp),
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp)
                .clickable { onOpenBudgetDialog() }
                .testTag("budget_banner_inactive")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AccountBalanceWallet,
                        contentDescription = "Budget",
                        tint = BrandMint,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Store Trip Budget Tracker",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = ListonicTextPrimary
                    )
                }
                Text(
                    text = "Set Trip Limit >",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = BrandBlueLight
                )
            }
        }
        return
    }

    val currentSpent = if (budget.currentSpent > 0.0) budget.currentSpent else checkedSpent
    val isOver = currentSpent > budget.targetBudget
    val remaining = budget.targetBudget - currentSpent
    val percent = if (budget.targetBudget > 0.0) (currentSpent / budget.targetBudget).toFloat().coerceIn(0f, 1f) else 0f

    val statusColor by animateColorAsState(
        targetValue = when {
            isOver -> AlertRed
            percent >= 0.85f -> BogoAmber
            else -> BrandMint
        },
        label = "budgetStatusColor"
    )

    Surface(
        color = ListonicSurface,
        shape = RoundedCornerShape(12.dp),
        border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(statusColor.copy(alpha = 0.5f))),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .testTag("budget_hud_active")
    ) {
        Column(
            modifier = Modifier.padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = if (isOver) Icons.Default.Warning else Icons.Default.AccountBalanceWallet,
                        contentDescription = "Budget",
                        tint = statusColor,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "${budget.storeName} Trip Budget",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = ListonicTextPrimary
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = onOpenBudgetDialog,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        modifier = Modifier.height(28.dp)
                    ) {
                        Text("Edit", fontSize = 12.sp, color = BrandBlueLight)
                    }
                    TextButton(
                        onClick = onEndTrip,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        modifier = Modifier.height(28.dp)
                    ) {
                        Text("End Trip", fontSize = 12.sp, color = ListonicTextMuted)
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Running Cart Total vs Target
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("In Cart", fontSize = 11.sp, color = ListonicTextMuted)
                    Text(
                        text = "$${String.format("%.2f", currentSpent)}",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = statusColor
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(if (isOver) "Over Budget" else "Remaining", fontSize = 11.sp, color = ListonicTextMuted)
                    Text(
                        text = if (isOver) "+$${String.format("%.2f", currentSpent - budget.targetBudget)}" else "$${String.format("%.2f", remaining)}",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isOver) AlertRed else BrandMintLight
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Trip Limit", fontSize = 11.sp, color = ListonicTextMuted)
                    Text(
                        text = "$${String.format("%.2f", budget.targetBudget)}",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = ListonicTextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Progress bar
            LinearProgressIndicator(
                progress = { percent },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = statusColor,
                trackColor = ListonicBorder
            )
        }
    }
}
