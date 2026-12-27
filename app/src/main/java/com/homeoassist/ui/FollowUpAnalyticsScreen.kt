package com.homeoassist.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.homeoassist.data.repository.FollowUpAnalyticsData
import com.homeoassist.viewmodel.ClinicViewModel
import java.util.Locale

@Composable
fun FollowUpAnalyticsScreen(viewModel: ClinicViewModel, onBack: () -> Unit) {
    var analytics by remember { mutableStateOf<FollowUpAnalyticsData?>(null) }

    LaunchedEffect(Unit) {
        analytics = viewModel.buildFollowUpAnalytics()
    }

    AppScaffold(title = "Follow-up analytics", onBack = onBack) { modifier ->
        Column(
            modifier = modifier
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            analytics?.let { data ->
                Text("Total symptoms: ${data.total}", style = MaterialTheme.typography.titleMedium)
                Text("Improved: ${data.improved} • Vanished: ${data.vanished}")
                Text("Same: ${data.same} • Worse: ${data.worse}")
                Text(
                    "Improvement: ${String.format(Locale.US, "%.1f%%", data.improvementPercent)}",
                    style = MaterialTheme.typography.titleMedium
                )
                Text("Aggravation entries: ${data.aggravationCount}")
                Text("Amelioration entries: ${data.ameliorationCount}")
                if (!data.directionOfCure.isNullOrBlank()) Text("Direction of cure: ${data.directionOfCure}")
                SectionTitle("Symptom trends")
                if (data.symptomTrends.isEmpty()) {
                    Text("No follow-up data yet.")
                }
                data.symptomTrends.forEach { trend ->
                    Text("• ${trend.symptom}: ${trend.statuses.joinToString(" → ")}", modifier = Modifier.fillMaxWidth())
                }
            }
        }
    }
}
