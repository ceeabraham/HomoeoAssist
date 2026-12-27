package com.homeoassist.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.homeoassist.data.repository.PotencyAdvisor
import com.homeoassist.data.repository.PotencyInput

@Composable
fun PotencyAdvisorScreen(onBack: () -> Unit) {
    var age by remember { mutableStateOf("") }
    var sensitivity by remember { mutableStateOf("Normal") }
    var acuteChronic by remember { mutableStateOf("Chronic") }
    var pastResponse by remember { mutableStateOf("Unknown") }
    var pathologyDepth by remember { mutableStateOf("Superficial") }
    var suggestions by remember { mutableStateOf<List<String>>(emptyList()) }

    AppScaffold(title = "Potency advisor", onBack = onBack) { modifier ->
        Column(
            modifier = modifier
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            LabeledField("Age", age, { age = it }, singleLine = true, number = true)
            LabeledField("Sensitivity", sensitivity, { sensitivity = it }, singleLine = true)
            LabeledField("Acute / Chronic", acuteChronic, { acuteChronic = it }, singleLine = true)
            LabeledField("Past response", pastResponse, { pastResponse = it }, singleLine = true)
            LabeledField("Pathology depth", pathologyDepth, { pathologyDepth = it }, singleLine = true)
            Button(
                onClick = {
                    suggestions = PotencyAdvisor.suggest(
                        PotencyInput(
                            age = age.toIntOrNull(),
                            sensitivity = sensitivity,
                            acuteChronic = acuteChronic,
                            pastResponse = pastResponse,
                            pathologyDepth = pathologyDepth
                        )
                    )
                },
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp)
            ) {
                Text("Suggest potency")
            }
            if (suggestions.isNotEmpty()) {
                Text(
                    "Final prescribing decision remains with the doctor.",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(top = 16.dp)
                )
                suggestions.forEach { suggestion ->
                    Text("• $suggestion", modifier = Modifier.padding(top = 8.dp))
                }
            }
        }
    }
}
