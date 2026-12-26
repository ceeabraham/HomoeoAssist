package com.homeoassist.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.homeoassist.data.entity.InventoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface InventoryDao {
    @Query("SELECT * FROM inventory ORDER BY remedyName")
    fun observeInventory(): Flow<List<InventoryEntity>>

    @Query("SELECT * FROM inventory")
    suspend fun getAllInventory(): List<InventoryEntity>

    @Query("SELECT * FROM inventory WHERE id = :id")
    suspend fun getInventory(id: Long): InventoryEntity?

    @Query("SELECT * FROM inventory WHERE quantity <= lowStockThreshold")
    suspend fun getLowStockItems(): List<InventoryEntity>

    @Query("SELECT * FROM inventory WHERE expiryDate IS NOT NULL AND expiryDate <= :endDate ORDER BY expiryDate")
    suspend fun getExpiringItems(endDate: String): List<InventoryEntity>

    @Insert
    suspend fun insertInventory(item: InventoryEntity): Long

    @Update
    suspend fun updateInventory(item: InventoryEntity)

    @Insert
    suspend fun insertAll(items: List<InventoryEntity>)

    @Query("DELETE FROM inventory")
    suspend fun deleteAll()
}
