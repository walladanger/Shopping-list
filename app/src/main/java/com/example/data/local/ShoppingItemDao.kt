package com.example.data.local

import androidx.room.*
import com.example.data.model.ShoppingItem
import kotlinx.coroutines.flow.Flow

@Dao
interface ShoppingItemDao {
    @Query("SELECT * FROM shopping_items WHERE listCode = :listCode ORDER BY isChecked ASC, updatedAt DESC")
    fun getItemsForList(listCode: String): Flow<List<ShoppingItem>>

    @Query("SELECT * FROM shopping_items WHERE listCode = :listCode AND (targetStore = :storeName OR targetStore = 'All Stores') ORDER BY isChecked ASC, updatedAt DESC")
    fun getItemsForStore(listCode: String, storeName: String): Flow<List<ShoppingItem>>

    @Query("SELECT * FROM shopping_items WHERE id = :id LIMIT 1")
    suspend fun getItemById(id: String): ShoppingItem?

    @Query("SELECT * FROM shopping_items WHERE isFavorite = 1")
    suspend fun getFavoriteItems(): List<ShoppingItem>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItem(item: ShoppingItem)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItems(items: List<ShoppingItem>)

    @Update
    suspend fun updateItem(item: ShoppingItem)

    @Delete
    suspend fun deleteItem(item: ShoppingItem)

    @Query("DELETE FROM shopping_items WHERE id = :id")
    suspend fun deleteItemById(id: String)

    @Query("DELETE FROM shopping_items WHERE isChecked = 1 AND listCode = :listCode")
    suspend fun clearCheckedItems(listCode: String)

    @Query("UPDATE shopping_items SET isChecked = :isChecked, updatedAt = :timestamp WHERE id = :id")
    suspend fun updateCheckedStatus(id: String, isChecked: Boolean, timestamp: Long = System.currentTimeMillis())

    @Query("UPDATE shopping_items SET isFavorite = :isFavorite, updatedAt = :timestamp WHERE id = :id")
    suspend fun updateFavoriteStatus(id: String, isFavorite: Boolean, timestamp: Long = System.currentTimeMillis())

    @Query("SELECT * FROM shopping_items WHERE listCode = :listCode")
    suspend fun getAllItemsSync(listCode: String): List<ShoppingItem>
}
