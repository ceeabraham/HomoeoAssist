package com.homeoassist.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.homeoassist.data.repository.ReportData
import com.homeoassist.security.LicenseTier
import com.homeoassist.data.repository.ReportPeriod
import com.homeoassist.viewmodel.ClinicViewModel
import com.homeoassist.viewmodel.LicenseViewModel
import java.util.Locale

@Composable
fun ReportsScreen(viewModel: ClinicViewModel, onBack: () -> Unit) {
    val licenseViewModel: LicenseViewModel = hiltViewModel()
    val licenseTier by licenseViewModel.tier.collectAsState()
    var period by remember { mutableStateOf(ReportPeriod.DAILY) }
    var report by remember { mutableStateOf<ReportData?>(null) }

    LaunchedEffect(period, licenseTier) {
        report = if (licenseTier == LicenseTier.PAID) viewModel.buildReport(period) else null
    }

    AppScaffold(title = "Reports", onBack = onBack) { modifier ->
        Column(
            modifier = modifier
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Row {
                ReportPeriod.values().forEach { item ->
                    FilterChip(
                        selected = period == item,
                        onClick = { period = item },
                        label = { Text(item.name.lowercase().replaceFirstChar { it.uppercase() }) },
                        modifier = Modifier.padding(end = 4.dp)
                    )
                }
            }
            if (licenseTier == LicenseTier.TRIAL) {
                Text("Full reports require a paid license.")
            } else {
                report?.let { data ->
                Text("Period: ${data.startDate} to ${data.endDate}", modifier = Modifier.padding(vertical = 8.dp))
                ReportMetric("Patients seen", data.patientsSeen.toString())
                ReportMetric("Visits", data.visitsCount.toString())
                ReportMetric("Income", reportMoney(data.income))
                ReportMetric("New patients", data.newPatients.toString())
                ReportMetric("Follow-ups", data.followUpsCount.toString())
                ReportMetric("Outstanding", reportMoney(data.outstanding))
                SectionTitle("Most used remedies")
                if (data.mostUsedRemedies.isEmpty()) {
                    Text("No prescriptions in this period.")
                }
                data.mostUsedRemedies.forEach { remedy ->
                    Text("• ${remedy.name}: ${remedy.count}")
                }
                }
            }
        }
    }
}

@Composable
private fun ReportMetric(label: String, value: String) {
    Text(
        text = "$label: $value",
        style = MaterialTheme.typography.bodyLarge,
        modifier = Modifier.padding(vertical = 4.dp).fillMaxWidth()
    )
}

private fun reportMoney(value: Double): String = String.format(Locale.US, "₹%.2f", value)
