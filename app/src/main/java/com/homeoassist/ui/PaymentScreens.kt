package com.homeoassist.ui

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
import com.homeoassist.data.repository.BillingCalculator
import com.homeoassist.data.repository.PaymentInput
import com.homeoassist.viewmodel.ClinicViewModel
import kotlinx.coroutines.launch
import java.util.Locale

@Composable
fun PaymentScreen(
    viewModel: ClinicViewModel,
    visitId: Long,
    onBack: () -> Unit,
    onSaved: () -> Unit
) {
    var consultationCharge by remember { mutableStateOf("0") }
    var medicineCharge by remember { mutableStateOf("0") }
    var discountPercent by remember { mutableStateOf("0") }
    var discountAmount by remember { mutableStateOf("0") }
    var amountPaid by remember { mutableStateOf("0") }
    var paymentMethod by remember { mutableStateOf("Cash") }
    var saving by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(visitId) {
        viewModel.getPaymentForVisit(visitId)?.let { payment ->
            consultationCharge = payment.consultationCharge.toString()
            medicineCharge = payment.medicineCharge.toString()
            discountPercent = payment.discountPercent.toString()
            discountAmount = payment.discountAmount.toString()
            amountPaid = payment.amountPaid.toString()
            paymentMethod = payment.paymentMethod
        }
    }

    val input = PaymentInput(
        visitId = visitId,
        consultationCharge = consultationCharge.toDoubleOrNull() ?: 0.0,
        medicineCharge = medicineCharge.toDoubleOrNull() ?: 0.0,
        discountPercent = discountPercent.toDoubleOrNull() ?: 0.0,
        discountAmount = discountAmount.toDoubleOrNull() ?: 0.0,
        amountPaid = amountPaid.toDoubleOrNull() ?: 0.0,
        paymentMethod = paymentMethod
    )
    val result = BillingCalculator.calculate(input)

    AppScaffold(title = "Payment", onBack = onBack) { modifier ->
        Column(
            modifier = modifier
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            LabeledField("Consultation charge", consultationCharge, { consultationCharge = it }, singleLine = true)
            LabeledField("Medicine charge", medicineCharge, { medicineCharge = it }, singleLine = true)
            LabeledField("Discount %", discountPercent, { discountPercent = it }, singleLine = true)
            LabeledField("Flat discount", discountAmount, { discountAmount = it }, singleLine = true)
            LabeledField("Amount paid", amountPaid, { amountPaid = it }, singleLine = true)
            LabeledField("Payment method", paymentMethod, { paymentMethod = it }, singleLine = true)
            Card(modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Total: ${money(result.subtotal)}", style = MaterialTheme.typography.titleMedium)
                    Text("Balance due: ${money(result.balanceDue)}", style = MaterialTheme.typography.titleMedium)
                }
            }
            if (error != null) {
                Text(error.orEmpty(), color = MaterialTheme.colorScheme.error)
            }
            Button(
                onClick = {
                    if (saving) return@Button
                    saving = true
                    error = null
                    scope.launch {
                        try {
                            viewModel.savePayment(input)
                            onSaved()
                        } catch (exception: Exception) {
                            error = exception.message
                        } finally {
                            saving = false
                        }
                    }
                },
                enabled = !saving,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (saving) "Saving…" else "Save payment")
            }
        }
    }
}

@Composable
fun PaymentsScreen(viewModel: ClinicViewModel, onBack: () -> Unit) {
    val payments by viewModel.payments.collectAsState()
    val outstanding = payments.filter { it.balanceDue > 0.0 }
    val totalDue = outstanding.sumOf { it.balanceDue }

    AppScaffold(title = "Payments & dues", onBack = onBack) { modifier ->
        Column(modifier.padding(16.dp)) {
            Text("Outstanding: ${money(totalDue)}", style = MaterialTheme.typography.titleMedium)
            LazyColumn(modifier = Modifier.padding(top = 8.dp)) {
                items(outstanding, key = { it.id }) { payment ->
                    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Visit #${payment.visitId}", style = MaterialTheme.typography.titleMedium)
                            Text("Balance due: ${money(payment.balanceDue)}")
                            Text("Method: ${payment.paymentMethod}")
                        }
                    }
                }
                if (outstanding.isEmpty()) {
                    item { Text("No outstanding dues.", modifier = Modifier.padding(vertical = 16.dp)) }
                }
            }
        }
    }
}

private fun money(value: Double): String = String.format(Locale.US, "₹%.2f", value)
