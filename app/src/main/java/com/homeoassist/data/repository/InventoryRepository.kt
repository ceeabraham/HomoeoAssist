package com.homeoassist.data.repository

import com.homeoassist.data.dao.InventoryDao
import com.homeoassist.data.entity.InventoryEntity
import com.homeoassist.security.LicenseManager
import javax.inject.Inject
import javax.inject.Singleton

data class InventoryInput(
    val id: Long = 0,
    val remedyName: String = "",
    val batchNumber: String = "",
    val expiryDate: String = "",
    val quantity: Int = 0,
    val lowStockThreshold: Int = 5,
    val supplier: String = "",
    val purchaseDetails: String = ""
)

@Singleton
class InventoryRepository @Inject constructor(
    private val dao: InventoryDao,
    private val licenseManager: LicenseManager
) {
    fun observeInventory() = dao.observeInventory()

    suspend fun getAllInventory() = dao.getAllInventory()

    suspend fun getLowStockItems() = dao.getLowStockItems()

    suspend fun getExpiringItems(endDate: String) = dao.getExpiringItems(endDate)

    suspend fun saveInventory(input: InventoryInput): Long {
        if (!licenseManager.canUseInventory()) {
            throw IllegalStateException("Inventory requires a paid license")
        }
        if (input.id == 0L) {
            return dao.insertInventory(
                InventoryEntity(
                    remedyName = input.remedyName.trim(),
                    batchNumber = input.batchNumber.trim(),
                    expiryDate = input.expiryDate.trim().ifEmpty { null },
                    quantity = input.quantity.coerceAtLeast(0),
                    lowStockThreshold = input.lowStockThreshold.coerceAtLeast(0),
                    supplier = input.supplier.trim().ifEmpty { null },
                    purchaseDetails = input.purchaseDetails.trim().ifEmpty { null }
                )
            )
        }
        val existing = dao.getInventory(input.id) ?: return 0L
        dao.updateInventory(
            existing.copy(
                remedyName = input.remedyName.trim(),
                batchNumber = input.batchNumber.trim(),
                expiryDate = input.expiryDate.trim().ifEmpty { null },
                quantity = input.quantity.coerceAtLeast(0),
                lowStockThreshold = input.lowStockThreshold.coerceAtLeast(0),
                supplier = input.supplier.trim().ifEmpty { null },
                purchaseDetails = input.purchaseDetails.trim().ifEmpty { null }
            )
        )
        return input.id
    }
}
