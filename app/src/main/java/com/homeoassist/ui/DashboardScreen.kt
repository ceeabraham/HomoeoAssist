package com.homeoassist.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.homeoassist.viewmodel.ClinicViewModel

@Composable
fun DashboardScreen(
    viewModel: ClinicViewModel,
    onPatients: () -> Unit,
    onAddPatient: () -> Unit,
    onRemedies: () -> Unit,
    onDrEahma: () -> Unit,
    onPayments: () -> Unit,
    onInventory: () -> Unit,
    onReports: () -> Unit,
    onFollowUpAnalytics: () -> Unit,
    onPotencyAdvisor: () -> Unit,
    onSettings: () -> Unit
) {
    val patients by viewModel.patients.collectAsState()
    val remedies by viewModel.remedies.collectAsState()
    AppScaffold(title = "HomoeoAssist") { modifier ->
        Column(
            modifier = modifier
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text("Clinic overview", style = MaterialTheme.typography.headlineSmall)
            Row(modifier = Modifier.padding(vertical = 16.dp)) {
                StatCard(modifier = Modifier.weight(1f), label = "Patients", value = patients.size)
                StatCard(modifier = Modifier.weight(1f), label = "Remedies", value = remedies.size)
            }
            SectionTitle("Quick actions")
            Button(onClick = onAddPatient, modifier = Modifier.fillMaxWidth()) {
                Text("New patient")
            }
            OutlinedButton(onClick = onPatients, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                Text("All patients")
            }
            OutlinedButton(onClick = onRemedies, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                Text("Remedy reference")
            }
            Button(onClick = onDrEahma, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                Text("Ask Dr. Eahma")
            }
            OutlinedButton(onClick = onPayments, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                Text("Payments & dues")
            }
            OutlinedButton(onClick = onInventory, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                Text("Inventory")
            }
            OutlinedButton(onClick = onReports, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                Text("Reports")
            }
            OutlinedButton(onClick = onFollowUpAnalytics, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                Text("Follow-up analytics")
            }
            OutlinedButton(onClick = onPotencyAdvisor, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                Text("Potency advisor")
            }
            OutlinedButton(onClick = onSettings, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                Text("Settings & backup")
            }
            Text(
                text = "Offline first. Dr. Eahma supports reference only; the doctor makes the final clinical decision.",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 16.dp)
            )
        }
    }
}

@Composable
private fun StatCard(modifier: Modifier = Modifier, label: String, value: Int) {
    Card(modifier = modifier.padding(4.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(value.toString(), style = MaterialTheme.typography.headlineMedium)
            Text(label, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
