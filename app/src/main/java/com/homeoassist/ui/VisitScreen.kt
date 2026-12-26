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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.homeoassist.ai.PrescriptionSafetyInput
import com.homeoassist.ai.RemedySafetyInfo
import com.homeoassist.ai.SafetyEngine
import com.homeoassist.data.entity.PatientEntity
import com.homeoassist.data.repository.FollowUpInput
import com.homeoassist.data.repository.PrescriptionInput
import com.homeoassist.data.repository.VisitInput
import com.homeoassist.viewmodel.ClinicViewModel
import kotlinx.coroutines.launch

@Composable
fun VisitScreen(
    viewModel: ClinicViewModel,
    patientId: Long,
    onBack: () -> Unit,
    onSaved: () -> Unit
) {
    var chiefComplaint by remember { mutableStateOf("") }
    var symptoms by remember { mutableStateOf("") }
    var diagnosis by remember { mutableStateOf("") }
    var miasm by remember { mutableStateOf("") }
    var totality by remember { mutableStateOf("") }
    var mentalSymptoms by remember { mutableStateOf("") }
    var physicalGenerals by remember { mutableStateOf("") }
    var desiresAversions by remember { mutableStateOf("") }
    var modalities by remember { mutableStateOf("") }
    var investigations by remember { mutableStateOf("") }
    var aggravationLogger by remember { mutableStateOf("") }
    var ameliorationLogger by remember { mutableStateOf("") }
    var directionOfCure by remember { mutableStateOf("") }
    var advice by remember { mutableStateOf("") }
    var doctorNotes by remember { mutableStateOf("") }
    var nextReview by remember { mutableStateOf("") }
    var prescriptions by remember { mutableStateOf(listOf(PrescriptionInput())) }
    var followUps by remember { mutableStateOf(listOf<FollowUpInput>()) }
    var saving by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val remedies by viewModel.remedies.collectAsState()
    var patient by remember { mutableStateOf<PatientEntity?>(null) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(patientId) {
        patient = viewModel.getPatient(patientId)
    }

    val safetyInputs = prescriptions.map { PrescriptionSafetyInput(it.remedyName, it.potency, it.timing) }
    val remedyInfo = remedies.map { RemedySafetyInfo(it.name, it.inimical) }
    val pregnancy = patient?.pregnancyStatus?.lowercase()?.contains("pregnant") == true
    val safetyAlerts = SafetyEngine.check(safetyInputs, patient?.allergies, remedyInfo, pregnancy)

    AppScaffold(title = "New visit", onBack = onBack) { modifier ->
        Column(
            modifier = modifier
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            LabeledField("Chief complaint", chiefComplaint, { chiefComplaint = it })
            LabeledField("Symptoms", symptoms, { symptoms = it })
            LabeledField("Diagnosis", diagnosis, { diagnosis = it })
            LabeledField("Miasm", miasm, { miasm = it })
            LabeledField("Totality", totality, { totality = it })
            LabeledField("Mental symptoms", mentalSymptoms, { mentalSymptoms = it })
            LabeledField("Physical generals", physicalGenerals, { physicalGenerals = it })
            LabeledField("Desires / aversions", desiresAversions, { desiresAversions = it })
            LabeledField("Modalities", modalities, { modalities = it })
            LabeledField("Investigations", investigations, { investigations = it })
            LabeledField("Aggravation logger", aggravationLogger, { aggravationLogger = it })
            LabeledField("Amelioration logger", ameliorationLogger, { ameliorationLogger = it })
            LabeledField("Direction of cure", directionOfCure, { directionOfCure = it })
            LabeledField("Advice", advice, { advice = it })
            LabeledField("Doctor notes", doctorNotes, { doctorNotes = it })
            LabeledField("Next review", nextReview, { nextReview = it }, singleLine = true)

            SectionTitle("Prescriptions")
            prescriptions.forEachIndexed { index, prescription ->
                Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        LabeledField(
                            label = "Remedy",
                            value = prescription.remedyName,
                            onValueChange = { value ->
                                prescriptions = prescriptions.mapIndexed { i, item ->
                                    if (i == index) item.copy(remedyName = value) else item
                                }
                            },
                            singleLine = true
                        )
                        LabeledField(
                            label = "Potency",
                            value = prescription.potency,
                            onValueChange = { value ->
                                prescriptions = prescriptions.mapIndexed { i, item ->
                                    if (i == index) item.copy(potency = value) else item
                                }
                            },
                            singleLine = true
                        )
                        LabeledField(
                            label = "Timing",
                            value = prescription.timing,
                            onValueChange = { value ->
                                prescriptions = prescriptions.mapIndexed { i, item ->
                                    if (i == index) item.copy(timing = value) else item
                                }
                            },
                            singleLine = true
                        )
                        LabeledField(
                            label = "Duration days",
                            value = prescription.durationDays.toString(),
                            onValueChange = { value ->
                                prescriptions = prescriptions.mapIndexed { i, item ->
                                    if (i == index) item.copy(durationDays = value.toIntOrNull() ?: 1) else item
                                }
                            },
                            singleLine = true
                        )
                        LabeledField(
                            label = "Remarks",
                            value = prescription.remarks,
                            onValueChange = { value ->
                                prescriptions = prescriptions.mapIndexed { i, item ->
                                    if (i == index) item.copy(remarks = value) else item
                                }
                            }
                        )
                        if (prescriptions.size > 1) {
                            OutlinedButton(
                                onClick = { prescriptions = prescriptions.filterIndexed { i, _ -> i != index } },
                                modifier = Modifier.padding(top = 8.dp)
                            ) {
                                Text("Remove remedy")
                            }
                        }
                    }
                }
            }
            OutlinedButton(
                onClick = { prescriptions = prescriptions + PrescriptionInput() },
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
            ) {
                Text("Add remedy")
            }

            SectionTitle("Follow-up")
            followUps.forEachIndexed { index, followUp ->
                Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        LabeledField(
                            label = "Symptom",
                            value = followUp.symptom,
                            onValueChange = { value ->
                                followUps = followUps.mapIndexed { i, item ->
                                    if (i == index) item.copy(symptom = value) else item
                                }
                            },
                            singleLine = true
                        )
                        LabeledField(
                            label = "Status",
                            value = followUp.status,
                            onValueChange = { value ->
                                followUps = followUps.mapIndexed { i, item ->
                                    if (i == index) item.copy(status = value) else item
                                }
                            },
                            singleLine = true
                        )
                        OutlinedButton(
                            onClick = { followUps = followUps.filterIndexed { i, _ -> i != index } }
                        ) {
                            Text("Remove")
                        }
                    }
                }
            }
            OutlinedButton(
                onClick = { followUps = followUps + FollowUpInput() },
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
            ) {
                Text("Add follow-up symptom")
            }

            if (safetyAlerts.isNotEmpty()) {
                SectionTitle("Safety alerts")
                safetyAlerts.forEach { alert ->
                    Text("• $alert", color = MaterialTheme.colorScheme.error)
                }
            }
            if (error != null) {
                Text(error.orEmpty(), color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(vertical = 8.dp))
            }
            Button(
                onClick = {
                    if (chiefComplaint.isBlank() || saving) return@Button
                    saving = true
                    error = null
                    scope.launch {
                        try {
                            viewModel.createVisit(
                                VisitInput(
                                    patientId = patientId,
                                    chiefComplaint = chiefComplaint,
                                    symptoms = symptoms,
                                    diagnosis = diagnosis,
                                    miasm = miasm,
                                    totality = totality,
                                    mentalSymptoms = mentalSymptoms,
                                    physicalGenerals = physicalGenerals,
                                    desiresAversions = desiresAversions,
                                    modalities = modalities,
                                    investigations = investigations,
                                    aggravationLogger = aggravationLogger,
                                    ameliorationLogger = ameliorationLogger,
                                    directionOfCure = directionOfCure,
                                    advice = advice,
                                    doctorNotes = doctorNotes,
                                    nextReview = nextReview,
                                    prescriptions = prescriptions.filter { it.remedyName.isNotBlank() },
                                    followUps = followUps.filter { it.symptom.isNotBlank() }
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
                enabled = chiefComplaint.isNotBlank() && !saving,
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp)
            ) {
                Text(if (saving) "Saving…" else "Save visit")
            }
        }
    }
}
