package com.homeoassist.data.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "inventory",
    indices = [Index("remedyName"), Index("expiryDate")]
)
data class InventoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val remedyName: String,
    val batchNumber: String = "",
    val expiryDate: String? = null,
    val quantity: Int = 0,
    val lowStockThreshold: Int = 5,
    val supplier: String? = null,
    val purchaseDetails: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)
