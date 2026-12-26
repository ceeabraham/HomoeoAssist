package com.homeoassist.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.homeoassist.data.repository.InventoryInput
import com.homeoassist.viewmodel.ClinicViewModel
import kotlinx.coroutines.launch
import java.time.LocalDate

@Composable
fun InventoryScreen(
    viewModel: ClinicViewModel,
    onBack: () -> Unit,
    onAddItem: () -> Unit,
    onEditItem: (Long) -> Unit
) {
    val inventory by viewModel.inventory.collectAsState()
    val endDate = LocalDate.now().plusDays(30).toString()
    val lowStock = inventory.filter { it.quantity <= it.lowStockThreshold }
    val expiring = inventory.filter { it.expiryDate != null && it.expiryDate <= endDate }

    AppScaffold(title = "Inventory", onBack = onBack) { modifier ->
        Column(modifier.padding(16.dp)) {
            Button(onClick = onAddItem, modifier = Modifier.fillMaxWidth()) {
                Text("Add stock")
            }
            if (lowStock.isNotEmpty()) {
                Text("Low stock: ${lowStock.size} items", color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 8.dp))
            }
            if (expiring.isNotEmpty()) {
                Text("Expiring/expired: ${expiring.size} batches", color = MaterialTheme.colorScheme.error)
            }
            LazyColumn(modifier = Modifier.padding(top = 8.dp)) {
                items(inventory, key = { it.id }) { item ->
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).clickable { onEditItem(item.id) }
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(item.remedyName, style = MaterialTheme.typography.titleMedium)
                            Text("Batch: ${item.batchNumber.ifBlank { "—" }} • Qty: ${item.quantity}")
                            if (!item.expiryDate.isNullOrBlank()) Text("Expiry: ${item.expiryDate}")
                            if (!item.supplier.isNullOrBlank()) Text("Supplier: ${item.supplier}")
                        }
                    }
                }
                if (inventory.isEmpty()) {
                    item { Text("No stock entries.", modifier = Modifier.padding(vertical = 16.dp)) }
                }
            }
        }
    }
}

@Composable
fun InventoryFormScreen(
    viewModel: ClinicViewModel,
    inventoryId: Long,
    onBack: () -> Unit,
    onSaved: () -> Unit
) {
    var remedyName by remember { mutableStateOf("") }
    var batchNumber by remember { mutableStateOf("") }
    var expiryDate by remember { mutableStateOf("") }
    var quantity by remember { mutableStateOf("0") }
    var lowStockThreshold by remember { mutableStateOf("5") }
    var supplier by remember { mutableStateOf("") }
    var purchaseDetails by remember { mutableStateOf("") }
    var saving by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(inventoryId) {
        if (inventoryId != 0L) {
            viewModel.getAllInventory().firstOrNull { it.id == inventoryId }?.let { item ->
                remedyName = item.remedyName
                batchNumber = item.batchNumber
                expiryDate = item.expiryDate.orEmpty()
                quantity = item.quantity.toString()
                lowStockThreshold = item.lowStockThreshold.toString()
                supplier = item.supplier.orEmpty()
                purchaseDetails = item.purchaseDetails.orEmpty()
            }
        }
    }

    AppScaffold(title = if (inventoryId == 0L) "Add stock" else "Edit stock", onBack = onBack) { modifier ->
        Column(
            modifier = modifier
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            LabeledField("Remedy", remedyName, { remedyName = it }, singleLine = true)
            LabeledField("Batch number", batchNumber, { batchNumber = it }, singleLine = true)
            LabeledField("Expiry date (yyyy-MM-dd)", expiryDate, { expiryDate = it }, singleLine = true)
            LabeledField("Quantity", quantity, { quantity = it }, singleLine = true, number = true)
            LabeledField("Low stock threshold", lowStockThreshold, { lowStockThreshold = it }, singleLine = true, number = true)
            LabeledField("Supplier", supplier, { supplier = it }, singleLine = true)
            LabeledField("Purchase details", purchaseDetails, { purchaseDetails = it })
            if (error != null) Text(error.orEmpty(), color = MaterialTheme.colorScheme.error)
            Button(
                onClick = {
                    if (remedyName.isBlank() || saving) return@Button
                    saving = true
                    error = null
                    scope.launch {
                        try {
                            viewModel.saveInventory(
                                InventoryInput(
                                    id = inventoryId,
                                    remedyName = remedyName,
                                    batchNumber = batchNumber,
                                    expiryDate = expiryDate,
                                    quantity = quantity.toIntOrNull() ?: 0,
                                    lowStockThreshold = lowStockThreshold.toIntOrNull() ?: 5,
                                    supplier = supplier,
                                    purchaseDetails = purchaseDetails
                                )
                            )
                            onSaved()
                        } catch (exception: Exception) {
                            error = exception.message
                        } finally {
                            saving = false
                        }
                    }
                },
                enabled = remedyName.isNotBlank() && !saving,
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp)
            ) {
                Text(if (saving) "Saving…" else "Save stock")
            }
        }
    }
}
