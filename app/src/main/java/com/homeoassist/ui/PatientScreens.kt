package com.homeoassist.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.homeoassist.data.entity.FollowUpEntity
import com.homeoassist.data.entity.PaymentEntity
import com.homeoassist.data.entity.PrescriptionEntity
import com.homeoassist.data.entity.VisitEntity
import com.homeoassist.viewmodel.ClinicViewModel
import com.homeoassist.viewmodel.PdfViewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun PatientsScreen(
    viewModel: ClinicViewModel,
    onBack: () -> Unit,
    onAddPatient: () -> Unit,
    onPatient: (Long) -> Unit
) {
    val patients by viewModel.patients.collectAsState()
    AppScaffold(title = "Patients", onBack = onBack) { modifier ->
        Column(modifier.padding(16.dp)) {
            Button(onClick = onAddPatient, modifier = Modifier.fillMaxWidth()) {
                Text("Add patient")
            }
            LazyColumn(modifier = Modifier.padding(top = 8.dp)) {
                items(patients, key = { it.id }) { patient ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clickable { onPatient(patient.id) }
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(patient.name, style = MaterialTheme.typography.titleMedium)
                            Text("${patient.patientNumber} • ${patient.gender}")
                        }
                    }
                }
                if (patients.isEmpty()) {
                    item { Text("No patients yet.", modifier = Modifier.padding(vertical = 16.dp)) }
                }
            }
        }
    }
}

@Composable
fun AddPatientScreen(
    viewModel: ClinicViewModel,
    onBack: () -> Unit,
    onSaved: (Long) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf("Not specified") }
    var dateOfBirth by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var allergies by remember { mutableStateOf("") }
    var medicalHistory by remember { mutableStateOf("") }
    var familyHistory by remember { mutableStateOf("") }
    var pregnancyStatus by remember { mutableStateOf("") }
    var saving by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    AppScaffold(title = "Add patient", onBack = onBack) { modifier ->
        Column(
            modifier = modifier
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            LabeledField("Name", name, { name = it }, singleLine = true)
            LabeledField("Gender", gender, { gender = it }, singleLine = true)
            LabeledField("Date of birth", dateOfBirth, { dateOfBirth = it }, singleLine = true)
            LabeledField("Phone", phone, { phone = it }, singleLine = true)
            LabeledField("Address", address, { address = it })
            LabeledField("Allergies", allergies, { allergies = it })
            LabeledField("Medical history", medicalHistory, { medicalHistory = it })
            LabeledField("Family history", familyHistory, { familyHistory = it })
            LabeledField("Pregnancy status", pregnancyStatus, { pregnancyStatus = it }, singleLine = true)
            if (error != null) {
                Text(error.orEmpty(), color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(vertical = 8.dp))
            }
            Button(
                onClick = {
                    if (name.isBlank() || saving) return@Button
                    saving = true
                    error = null
                    scope.launch {
                        try {
                            val id = viewModel.addPatient(
                                name = name,
                                gender = gender,
                                dateOfBirth = dateOfBirth,
                                phone = phone,
                                address = address,
                                allergies = allergies,
                                medicalHistory = medicalHistory,
                                familyHistory = familyHistory,
                                pregnancyStatus = pregnancyStatus
                            )
                            onSaved(id)
                        } catch (exception: Exception) {
                            error = exception.message
                        } finally {
                            saving = false
                        }
                    }
                },
                enabled = name.isNotBlank() && !saving,
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp)
            ) {
                Text(if (saving) "Saving…" else "Save patient")
            }
        }
    }
}

private data class VisitDetail(
    val visit: VisitEntity,
    val prescriptions: List<PrescriptionEntity>,
    val followUps: List<FollowUpEntity>,
    val payment: PaymentEntity?
)

@Composable
fun PatientDetailScreen(
    viewModel: ClinicViewModel,
    patientId: Long,
    onBack: () -> Unit,
    onAddVisit: () -> Unit,
    onAddPayment: (Long) -> Unit
) {
    var patient by remember { mutableStateOf<com.homeoassist.data.entity.PatientEntity?>(null) }
    val visitDetails = remember { mutableStateListOf<VisitDetail>() }
    val pdfViewModel: PdfViewModel = hiltViewModel()
    val pdfMessage by pdfViewModel.message.collectAsState()
    var pendingPdfVisitId by remember { mutableStateOf(0L) }
    val pdfLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        if (uri != null && pendingPdfVisitId != 0L) {
            pdfViewModel.exportPrescription(pendingPdfVisitId, uri)
        }
    }

    LaunchedEffect(patientId) {
        patient = viewModel.getPatient(patientId)
        visitDetails.clear()
        viewModel.getVisits(patientId).forEach { visit ->
            visitDetails.add(
                VisitDetail(
                    visit = visit,
                    prescriptions = viewModel.getPrescriptions(visit.id),
                    followUps = viewModel.getFollowUps(visit.id),
                    payment = viewModel.getPaymentForVisit(visit.id)
                )
            )
        }
    }

    AppScaffold(title = patient?.name ?: "Patient", onBack = onBack) { modifier ->
        Column(
            modifier = modifier
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            patient?.let { item ->
                Text(item.patientNumber, style = MaterialTheme.typography.bodyMedium)
                Text("Gender: ${item.gender}")
                if (!item.dateOfBirth.isNullOrBlank()) Text("DOB: ${item.dateOfBirth}")
                if (!item.phone.isNullOrBlank()) Text("Phone: ${item.phone}")
                if (!item.allergies.isNullOrBlank()) {
                    Text("Allergies: ${item.allergies}", color = MaterialTheme.colorScheme.error)
                }
                if (!item.pregnancyStatus.isNullOrBlank()) Text("Pregnancy: ${item.pregnancyStatus}")
            }
            OutlinedButton(onClick = onAddVisit, modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp)) {
                Text("Add visit")
            }
            SectionTitle("Visits")
            if (visitDetails.isEmpty()) {
                Text("No visits recorded.")
            }
            visitDetails.forEach { detail ->
                Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(formatDate(detail.visit.visitDate), style = MaterialTheme.typography.titleMedium)
                        Text("Complaint: ${detail.visit.chiefComplaint}")
                        if (!detail.visit.diagnosis.isNullOrBlank()) Text("Diagnosis: ${detail.visit.diagnosis}")
                        if (detail.prescriptions.isNotEmpty()) {
                            Text("Prescription:", style = MaterialTheme.typography.titleSmall)
                            detail.prescriptions.forEach { prescription ->
                                Text("• ${prescription.remedyName} ${prescription.potency} — ${prescription.timing}, ${prescription.durationDays} days")
                            }
                        }
                        if (detail.followUps.isNotEmpty()) {
                            Text("Follow-up:", style = MaterialTheme.typography.titleSmall)
                            detail.followUps.forEach { followUp ->
                                Text("• ${followUp.symptom}: ${followUp.status}")
                            }
                        }
                        detail.payment?.let { payment ->
                            Text(
                                "Balance due: ${String.format(Locale.US, "₹%.2f", payment.balanceDue)}",
                                color = if (payment.balanceDue > 0.0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                            )
                        }
                        OutlinedButton(
                            onClick = { onAddPayment(detail.visit.id) },
                            modifier = Modifier.padding(top = 8.dp)
                        ) {
                            Text(if (detail.payment == null) "Add payment" else "Edit payment")
                        }
                        OutlinedButton(
                            onClick = {
                                pendingPdfVisitId = detail.visit.id
                                pdfLauncher.launch("prescription-${detail.visit.id}.pdf")
                            },
                            modifier = Modifier.padding(top = 8.dp)
                        ) {
                            Text("Export PDF")
                        }
                        if (pdfMessage != null) {
                            Text(pdfMessage.orEmpty(), modifier = Modifier.padding(top = 8.dp))
                        }
                    }
                }
            }
        }
    }
}

private fun formatDate(timestamp: Long): String =
    SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.US).format(Date(timestamp))
