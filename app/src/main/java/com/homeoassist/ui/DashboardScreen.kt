package com.homeoassist.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.homeoassist.R
import com.homeoassist.data.repository.TodayStats
import com.homeoassist.viewmodel.BackupReminderViewModel
import com.homeoassist.viewmodel.ClinicViewModel
import java.util.Locale

@Composable
fun DashboardScreen(
    viewModel: ClinicViewModel,
    onPatients: () -> Unit,
    onAddPatient: () -> Unit,
    onRemedies: () -> Unit,
    onDrEahma: () -> Unit,
    onPayments: () -> Unit,
    onReports: () -> Unit,
    onFollowUpAnalytics: () -> Unit,
    onPotencyAdvisor: () -> Unit,
    onClinicalTools: () -> Unit,
    onSettings: () -> Unit
) {
    val patients by viewModel.patients.collectAsState()
    val remedies by viewModel.remedies.collectAsState()
    val backupReminderViewModel: BackupReminderViewModel = hiltViewModel()
    val showBackupReminder by backupReminderViewModel.showReminder.collectAsState()
    var todayStats by remember { mutableStateOf<TodayStats?>(null) }

    LaunchedEffect(Unit) {
        todayStats = viewModel.buildTodayStats()
    }

    AppScaffold(title = "Cherry") { modifier ->
        Column(
            modifier = modifier
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Card(modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(R.drawable.cherry_logo),
                        contentDescription = "Cherry logo",
                        modifier = Modifier.size(72.dp)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text("Cherry", style = MaterialTheme.typography.headlineMedium)
                        Text(
                            text = "Offline clinic companion",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
            Text("Clinic overview", style = MaterialTheme.typography.headlineSmall)
            todayStats?.let { stats ->
                Row(modifier = Modifier.padding(vertical = 8.dp)) {
                    StatCard(modifier = Modifier.weight(1f), label = "Patients today", value = stats.patientsSeen.toString())
                    StatCard(modifier = Modifier.weight(1f), label = "Follow-ups today", value = stats.followUps.toString())
                    StatCard(
                        modifier = Modifier.weight(1f),
                        label = "Income today",
                        value = String.format(Locale.US, "₹%.0f", stats.income)
                    )
                }
            }
            Row(modifier = Modifier.padding(vertical = 16.dp)) {
                StatCard(modifier = Modifier.weight(1f), label = "Patients", value = patients.size.toString())
                StatCard(modifier = Modifier.weight(1f), label = "Remedies", value = remedies.size.toString())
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
            OutlinedButton(onClick = onReports, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                Text("Reports")
            }
            OutlinedButton(onClick = onFollowUpAnalytics, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                Text("Follow-up analytics")
            }
            OutlinedButton(onClick = onPotencyAdvisor, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                Text("Potency advisor")
            }
            OutlinedButton(onClick = onClinicalTools, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                Text("Clinical tools")
            }
            if (showBackupReminder) {
                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    OutlinedButton(onClick = onSettings, modifier = Modifier.weight(1f)) {
                        Text("Backup due")
                    }
                    TextButton(onClick = { backupReminderViewModel.snooze() }) {
                        Text("Later")
                    }
                }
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
private fun StatCard(modifier: Modifier = Modifier, label: String, value: String) {
    Card(modifier = modifier.padding(4.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(value, style = MaterialTheme.typography.headlineMedium)
            Text(label, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
