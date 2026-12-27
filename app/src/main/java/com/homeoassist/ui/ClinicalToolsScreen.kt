package com.homeoassist.ui

import androidx.compose.foundation.layout.Column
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.homeoassist.viewmodel.ClinicViewModel
import kotlinx.coroutines.launch

@Composable
fun ClinicalToolsScreen(viewModel: ClinicViewModel, onBack: () -> Unit) {
    val notes by viewModel.clinicalNotes.collectAsState()
    val favourites by viewModel.favouriteRemedies.collectAsState()
    var noteTitle by remember { mutableStateOf("") }
    var noteContent by remember { mutableStateOf("") }
    var favouriteName by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    AppScaffold(title = "Clinical tools", onBack = onBack) { modifier ->
        Column(
            modifier = modifier
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            SectionTitle("Clinical notes")
            LabeledField("Title", noteTitle, { noteTitle = it }, singleLine = true)
            LabeledField("Note", noteContent, { noteContent = it })
            Button(
                onClick = {
                    if (noteTitle.isBlank() || noteContent.isBlank()) return@Button
                    scope.launch {
                        viewModel.addClinicalNote(noteTitle, noteContent)
                        noteTitle = ""
                        noteContent = ""
                    }
                },
                enabled = noteTitle.isNotBlank() && noteContent.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Save note")
            }
            notes.forEach { note ->
                Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(note.title, style = MaterialTheme.typography.titleMedium)
                        Text(note.content)
                    }
                }
            }

            SectionTitle("Favourite remedies")
            LabeledField("Remedy name", favouriteName, { favouriteName = it }, singleLine = true)
            Button(
                onClick = {
                    if (favouriteName.isBlank()) return@Button
                    scope.launch {
                        viewModel.addFavouriteRemedy(favouriteName)
                        favouriteName = ""
                    }
                },
                enabled = favouriteName.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Add favourite")
            }
            favourites.forEach { favourite ->
                Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(favourite.remedyName, style = MaterialTheme.typography.titleMedium)
                        OutlinedButton(onClick = {
                            scope.launch { viewModel.removeFavouriteRemedy(favourite.remedyName) }
                        }) {
                            Text("Remove")
                        }
                    }
                }
            }
        }
    }
}
