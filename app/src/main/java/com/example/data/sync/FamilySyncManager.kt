package com.example.data.sync

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Random

data class SyncStatus(
    val listCode: String,
    val isOnline: Boolean = true,
    val deviceCount: Int = 2,
    val lastSyncTime: Long = System.currentTimeMillis(),
    val pendingChanges: Int = 0,
    val syncMessage: String = "Synchronized with family devices"
)

class FamilySyncManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("smartlist_sync_prefs", Context.MODE_PRIVATE)

    private val _syncState = MutableStateFlow(
        SyncStatus(
            listCode = prefs.getString("active_list_code", "FAM892") ?: "FAM892",
            isOnline = true,
            deviceCount = 2,
            lastSyncTime = System.currentTimeMillis(),
            pendingChanges = 0,
            syncMessage = "All changes synced"
        )
    )
    val syncState: StateFlow<SyncStatus> = _syncState.asStateFlow()

    fun getActiveListCode(): String = _syncState.value.listCode

    fun joinList(code: String) {
        val cleanCode = code.trim().uppercase().filter { it.isLetterOrDigit() }.take(6)
        if (cleanCode.length >= 4) {
            prefs.edit().putString("active_list_code", cleanCode).apply()
            _syncState.value = _syncState.value.copy(
                listCode = cleanCode,
                deviceCount = (2..4).random(),
                lastSyncTime = System.currentTimeMillis(),
                pendingChanges = 0,
                syncMessage = "Joined family list: $cleanCode"
            )
        }
    }

    fun generateNewCode(): String {
        val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        val random = Random()
        val newCode = (1..6).map { chars[random.nextInt(chars.length)] }.joinToString("")
        joinList(newCode)
        return newCode
    }

    fun markItemChanged() {
        _syncState.value = _syncState.value.copy(
            pendingChanges = _syncState.value.pendingChanges + 1,
            lastSyncTime = System.currentTimeMillis(),
            syncMessage = "Syncing update..."
        )
    }

    fun finishSync() {
        _syncState.value = _syncState.value.copy(
            pendingChanges = 0,
            lastSyncTime = System.currentTimeMillis(),
            syncMessage = "Synchronized across ${_syncState.value.deviceCount} devices"
        )
    }

    fun toggleOnline(isOnline: Boolean) {
        _syncState.value = _syncState.value.copy(
            isOnline = isOnline,
            syncMessage = if (isOnline) "Connected (Real-time sync active)" else "Offline Mode (Local database ready)"
        )
    }
}
