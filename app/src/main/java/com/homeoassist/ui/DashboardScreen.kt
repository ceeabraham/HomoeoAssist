package com.homeoassist.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.DateRange
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.Payment
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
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

    val actions = listOf(
        DashboardAction("New patient", "Register a patient", Icons.Rounded.Add, onAddPatient),
        DashboardAction("All patients", "View patient records", Icons.Rounded.People, onPatients),
        DashboardAction("Ask Dr. Eahma", "Offline clinical reference", Icons.Rounded.Search, onDrEahma),
        DashboardAction("Remedies", "Remedy reference", Icons.Rounded.MedicalServices, onRemedies),
        DashboardAction("Payments", "Payments and dues", Icons.Rounded.Payment, onPayments),
        DashboardAction("Reports", "Clinic reports", Icons.Rounded.Assessment, onReports),
        DashboardAction("Follow-ups", "Improvement analytics", Icons.Rounded.DateRange, onFollowUpAnalytics),
        DashboardAction("Potency advisor", "Prescribing reference", Icons.Rounded.Star, onPotencyAdvisor),
        DashboardAction("Clinical tools", "Notes and favourites", Icons.Rounded.Build, onClinicalTools),
        DashboardAction("Settings", "Backup and preferences", Icons.Rounded.Settings, onSettings)
    )

    AppScaffold(title = "Cherry") { modifier ->
        Column(
            modifier = modifier
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(R.drawable.cherry_logo),
                    contentDescription = "Cherry logo",
                    modifier = Modifier.size(52.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Welcome back,",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Dr. C. Abraham",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                IconButton(onClick = onSettings) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = "Settings & backup",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Text(
                text = "Your clinic at a glance",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 20.dp, bottom = 4.dp)
            )
            Text(
                text = "Patients, prescriptions and follow-ups in one place.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            SectionTitle("Clinic overview")
            todayStats?.let { stats ->
                Row(modifier = Modifier.fillMaxWidth()) {
                    StatCard(
                        modifier = Modifier.weight(1f),
                        label = "Patients today",
                        value = stats.patientsSeen.toString()
                    )
                    StatCard(
                        modifier = Modifier.weight(1f),
                        label = "Follow-ups today",
                        value = stats.followUps.toString()
                    )
                    StatCard(
                        modifier = Modifier.weight(1f),
                        label = "Income today",
                        value = String.format(Locale.US, "₹%.0f", stats.income)
                    )
                }
            }
            Row(modifier = Modifier.fillMaxWidth()) {
                StatCard(modifier = Modifier.weight(1f), label = "Patients", value = patients.size.toString())
                StatCard(modifier = Modifier.weight(1f), label = "Remedies", value = remedies.size.toString())
            }

            SectionTitle("Quick actions")
            DashboardActionGrid(actions)

            if (showBackupReminder) {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Backup due", fontWeight = FontWeight.SemiBold)
                            Text(
                                text = "Keep your clinic data safe with a backup.",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        TextButton(onClick = { backupReminderViewModel.snooze() }) {
                            Text("Later")
                        }
                        TextButton(onClick = onSettings) {
                            Text("Open")
                        }
                    }
                }
            }
            Text(
                text = "Offline first. Dr. Eahma supports reference only; the doctor makes the final clinical decision.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 16.dp)
            )
        }
    }
}

private data class DashboardAction(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val onClick: () -> Unit
)

@Composable
private fun DashboardActionGrid(actions: List<DashboardAction>) {
    actions.chunked(2).forEach { rowActions ->
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            rowActions.forEach { action ->
                DashboardActionCard(action = action, modifier = Modifier.weight(1f))
            }
            if (rowActions.size == 1) {
                Spacer(modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun DashboardActionCard(
    action: DashboardAction,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.clickable(onClick = action.onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = action.icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = action.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = action.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun StatCard(modifier: Modifier = Modifier, label: String, value: String) {
    Card(
        modifier = modifier.padding(4.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
