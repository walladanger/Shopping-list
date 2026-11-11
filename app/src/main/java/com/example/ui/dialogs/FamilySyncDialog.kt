package com.example.ui.dialogs

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.ui.theme.*
import com.example.ui.viewmodel.ShoppingListUiState
import com.example.ui.viewmodel.ShoppingListViewModel

@Composable
fun FamilySyncDialog(
    viewModel: ShoppingListViewModel,
    uiState: ShoppingListUiState,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var inputCode by remember { mutableStateOf("") }
    var copiedToast by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = ListonicSurface,
            border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(ListonicBorder)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("dialog_family_sync")
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.Devices,
                    contentDescription = null,
                    tint = BrandBlueLight,
                    modifier = Modifier.size(36.dp)
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Family Device Sync",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = ListonicTextPrimary
                )

                Text(
                    text = "Share this 6-character code with family members to keep shopping lists synchronized in real time.",
                    fontSize = 12.sp,
                    color = ListonicTextMuted,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    modifier = Modifier.padding(vertical = 4.dp)
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Active 6-Character Share Code Card
                Surface(
                    color = ListonicSurfaceVariant,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            clipboard.setPrimaryClip(ClipData.newPlainText("Family Code", uiState.syncStatus.listCode))
                            copiedToast = true
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Your Active List Code", fontSize = 11.sp, color = ListonicTextMuted)
                            Text(
                                text = uiState.syncStatus.listCode,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.ExtraBold,
                                fontFamily = FontFamily.Monospace,
                                color = BrandMint
                            )
                        }

                        IconButton(onClick = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            clipboard.setPrimaryClip(ClipData.newPlainText("Family Code", uiState.syncStatus.listCode))
                            copiedToast = true
                        }) {
                            Icon(Icons.Default.ContentCopy, contentDescription = "Copy code", tint = BrandBlueLight)
                        }
                    }
                }

                if (copiedToast) {
                    Text(
                        text = "Code copied to clipboard!",
                        fontSize = 11.sp,
                        color = BrandMint,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Enter code to join list
                OutlinedTextField(
                    value = inputCode,
                    onValueChange = { inputCode = it.take(6).uppercase() },
                    label = { Text("Enter Family Code (6 letters/numbers)") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BrandBlue,
                        unfocusedBorderColor = ListonicBorder,
                        focusedTextColor = ListonicTextPrimary,
                        unfocusedTextColor = ListonicTextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = {
                        if (inputCode.length >= 4) {
                            viewModel.joinSyncCode(inputCode)
                        }
                    },
                    enabled = inputCode.length >= 4,
                    colors = ButtonDefaults.buttonColors(containerColor = BrandBlue),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Sync, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Join Family List")
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedButton(
                    onClick = { viewModel.generateNewSyncCode() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Generate New Code")
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Sync status indicator
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Status: ${uiState.syncStatus.syncMessage}",
                        fontSize = 11.sp,
                        color = ListonicTextSecondary
                    )

                    TextButton(onClick = { viewModel.toggleOfflineMode() }) {
                        Text(
                            text = if (uiState.syncStatus.isOnline) "Work Offline" else "Go Online",
                            fontSize = 11.sp,
                            color = BrandBlueLight
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text("Close", color = ListonicTextSecondary)
                }
            }
        }
    }
}
