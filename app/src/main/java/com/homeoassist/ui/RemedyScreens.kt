package com.homeoassist.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.homeoassist.viewmodel.ClinicViewModel

@Composable
fun RemediesScreen(viewModel: ClinicViewModel, onBack: () -> Unit) {
    val remedies by viewModel.remedies.collectAsState()
    var query by remember { mutableStateOf("") }
    val filtered = remedies.filter { remedy ->
        query.isBlank() || remedy.name.contains(query, ignoreCase = true) ||
            remedy.aliases.contains(query, ignoreCase = true) ||
            remedy.keyNotes.contains(query, ignoreCase = true)
    }

    AppScaffold(title = "Remedy reference", onBack = onBack) { modifier ->
        Column(modifier.padding(16.dp)) {
            Text(
                text = "Traditional reference only; verify relationships with a qualified homeopathic materia medica.",
                style = MaterialTheme.typography.bodySmall
            )
            LabeledField("Search remedies", query, { query = it }, singleLine = true)
            LazyColumn(modifier = Modifier.padding(top = 8.dp)) {
                items(filtered, key = { it.id }) { remedy ->
                    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(remedy.name, style = MaterialTheme.typography.titleMedium)
                            Text(remedy.remedyType, style = MaterialTheme.typography.bodySmall)
                            if (remedy.keyNotes.isNotBlank()) Text(remedy.keyNotes)
                            if (remedy.complementary.isNotBlank()) Text("Complementary: ${remedy.complementary}")
                            if (remedy.antidotes.isNotBlank()) Text("Antidotes: ${remedy.antidotes}")
                            if (remedy.inimical.isNotBlank()) Text("Inimical: ${remedy.inimical}")
                            if (remedy.followsWell.isNotBlank()) Text("Follows well: ${remedy.followsWell}")
                            Text("Duration of action: ${remedy.durationOfAction}")
                            if (remedy.miasm.isNotBlank()) Text("Miasm: ${remedy.miasm}")
                            if (remedy.thermals.isNotBlank()) Text("Thermals: ${remedy.thermals}")
                        }
                    }
                }
                if (filtered.isEmpty()) {
                    item { Text("No matching remedies.", modifier = Modifier.padding(vertical = 16.dp)) }
                }
            }
        }
    }
}
