package com.homeoassist.ui

import android.app.DatePickerDialog
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.homeoassist.data.entity.FollowUpEntity
import com.homeoassist.data.entity.PaymentEntity
import com.homeoassist.data.entity.PrescriptionEntity
import com.homeoassist.data.entity.VisitEntity
import com.homeoassist.data.repository.PatientFormRules
import com.homeoassist.pdf.PrescriptionPdfText
import com.homeoassist.viewmodel.ClinicViewModel
import com.homeoassist.viewmodel.PdfViewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.Period
import java.util.Calendar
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
    var age by remember { mutableStateOf("") }
    var dateOfBirth by remember { mutableStateOf("") }
    var countryCode by remember { mutableStateOf("+91 India") }
    var phoneNumber by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var allergies by remember { mutableStateOf("") }
    var medicalHistory by remember { mutableStateOf("") }
    var familyHistory by remember { mutableStateOf("") }
    var pregnancyStatus by remember { mutableStateOf("") }
    var emergencyContact by remember { mutableStateOf("") }
    var occupation by remember { mutableStateOf("") }
    var maritalStatus by remember { mutableStateOf("Not specified") }
    var bloodGroup by remember { mutableStateOf("Not specified") }
    var habits by remember { mutableStateOf("") }
    var householdName by remember { mutableStateOf("") }
    var photoUri by remember { mutableStateOf("") }
    var saving by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val countryOptions = listOf(
        "+91 India",
        "+01 USA",
        "+44 UK",
        "+61 Australia",
        "+971 UAE",
        "+65 Singapore",
        "+81 Japan",
        "+49 Germany",
        "+33 France"
    )
    val dialCode = if (countryCode == "+01 USA") "+1" else countryCode.substringBefore(' ')
    val isValid = name.isNotBlank() &&
        phoneNumber.length == 10 && phoneNumber.all { it.isDigit() } &&
        (age.isBlank() || age.all { it.isDigit() }) &&
        (age.isNotBlank() || dateOfBirth.isNotBlank())

    val photoLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            photoUri = uri.toString()
        }
    }

    AppScaffold(title = "Add patient", onBack = onBack) { modifier ->
        Column(
            modifier = modifier
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            LabeledField("Name *", name, { name = it }, singleLine = true)
            DropdownField(
                label = "Gender",
                value = gender,
                options = PatientFormRules.genderOptions,
                onValueChange = { selected ->
                    gender = selected
                    if (!PatientFormRules.isPregnancyEnabled(selected)) pregnancyStatus = ""
                }
            )
            LabeledField(
                label = "Age (or auto from DOB)",
                value = age,
                onValueChange = { value ->
                    age = value
                    if (value.isNotBlank()) dateOfBirth = ""
                },
                singleLine = true,
                number = true
            )
            OutlinedButton(
                onClick = {
                    val calendar = Calendar.getInstance()
                    DatePickerDialog(
                        context,
                        { _, year, month, day ->
                            val selectedDate = String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, day)
                            dateOfBirth = selectedDate
                            calculateAge(selectedDate)?.let { age = it.toString() }
                        },
                        calendar.get(Calendar.YEAR),
                        calendar.get(Calendar.MONTH),
                        calendar.get(Calendar.DAY_OF_MONTH)
                    ).show()
                },
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
            ) {
                Text(if (dateOfBirth.isBlank()) "Pick date of birth" else "DOB: $dateOfBirth")
            }
            Row(modifier = Modifier.fillMaxWidth()) {
                DropdownField(
                    label = "Country code",
                    value = countryCode,
                    options = countryOptions,
                    onValueChange = { countryCode = it },
                    modifier = Modifier.weight(1f)
                )
                LabeledField(
                    label = "Mobile * (10 digits)",
                    value = phoneNumber,
                    onValueChange = { value ->
                        if (value.length <= 10 && value.all { it.isDigit() }) phoneNumber = value
                    },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    number = true
                )
            }
            if (!isValid) {
                Text(
                    "Required: Name, 10-digit mobile, and age or DOB.",
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }
            LabeledField("Address", address, { address = it })
            LabeledField("Allergies", allergies, { allergies = it })
            LabeledField("Medical history", medicalHistory, { medicalHistory = it })
            LabeledField("Family history", familyHistory, { familyHistory = it })
            LabeledField(
                label = "Pregnancy status",
                value = pregnancyStatus,
                onValueChange = { pregnancyStatus = it },
                singleLine = true,
                enabled = PatientFormRules.isPregnancyEnabled(gender)
            )
            if (!PatientFormRules.isPregnancyEnabled(gender)) {
                Text(
                    text = "Pregnancy status is disabled for Male.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
            LabeledField("Emergency contact", emergencyContact, { emergencyContact = it }, singleLine = true)
            LabeledField("Occupation", occupation, { occupation = it }, singleLine = true)
            DropdownField(
                label = "Marital status",
                value = maritalStatus,
                options = listOf("Not specified", "Single", "Married", "Divorced", "Widowed", "Other"),
                onValueChange = { maritalStatus = it }
            )
            DropdownField(
                label = "Blood group",
                value = bloodGroup,
                options = listOf("Not specified", "A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-", "Unknown"),
                onValueChange = { bloodGroup = it }
            )
            LabeledField("Habits", habits, { habits = it })
            LabeledField("Household / family group", householdName, { householdName = it }, singleLine = true)
            OutlinedButton(
                onClick = { photoLauncher.launch(arrayOf("image/*")) },
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
            ) {
                Text(if (photoUri.isBlank()) "Choose patient photo" else "Photo selected")
            }
            if (error != null) {
                Text(error.orEmpty(), color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(vertical = 8.dp))
            }
            Button(
                onClick = {
                    if (!isValid || saving) return@Button
                    saving = true
                    error = null
                    scope.launch {
                        try {
                            val id = viewModel.addPatient(
                                name = name,
                                gender = gender,
                                dateOfBirth = dateOfBirth,
                                age = age.toIntOrNull(),
                                phone = "$dialCode $phoneNumber",
                                address = address,
                                allergies = allergies,
                                medicalHistory = medicalHistory,
                                familyHistory = familyHistory,
                                pregnancyStatus = PatientFormRules.pregnancyStatusForSave(gender, pregnancyStatus),
                                emergencyContact = emergencyContact,
                                occupation = occupation,
                                maritalStatus = maritalStatus,
                                bloodGroup = bloodGroup,
                                habits = habits,
                                householdName = householdName,
                                photoUri = photoUri
                            )
                            onSaved(id)
                        } catch (exception: Exception) {
                            error = exception.message
                        } finally {
                            saving = false
                        }
                    }
                },
                enabled = isValid && !saving,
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
    val context = LocalContext.current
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
                if (item.age != null) Text("Age: ${item.age}")
                if (!item.phone.isNullOrBlank()) Text("Phone: ${item.phone}")
                if (!item.allergies.isNullOrBlank()) {
                    Text("Allergies: ${item.allergies}", color = MaterialTheme.colorScheme.error)
                }
                if (!item.pregnancyStatus.isNullOrBlank()) Text("Pregnancy: ${item.pregnancyStatus}")
                if (!item.emergencyContact.isNullOrBlank()) Text("Emergency contact: ${item.emergencyContact}")
                if (!item.occupation.isNullOrBlank()) Text("Occupation: ${item.occupation}")
                if (!item.maritalStatus.isNullOrBlank() && item.maritalStatus != "Not specified") {
                    Text("Marital status: ${item.maritalStatus}")
                }
                if (!item.bloodGroup.isNullOrBlank() && item.bloodGroup != "Not specified") {
                    Text("Blood group: ${item.bloodGroup}")
                }
                if (!item.habits.isNullOrBlank()) Text("Habits: ${item.habits}")
                if (!item.householdName.isNullOrBlank()) Text("Household: ${item.householdName}")
                if (!item.photoUri.isNullOrBlank()) Text("Photo attached")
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
                                val parts = mutableListOf("${prescription.remedyName} ${prescription.potency}")
                                if (!prescription.quantityText.isNullOrBlank()) parts += prescription.quantityText
                                if (!prescription.temperature.isNullOrBlank()) parts += prescription.temperature
                                parts += prescription.timing
                                parts += prescription.administration
                                Text("• ${parts.joinToString(" | ")}")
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
                        OutlinedButton(
                            onClick = {
                                val currentPatient = patient ?: return@OutlinedButton
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_SUBJECT, "Prescription - ${currentPatient.name}")
                                    putExtra(
                                        Intent.EXTRA_TEXT,
                                        PrescriptionPdfText.buildLines(
                                            currentPatient,
                                            detail.visit,
                                            detail.prescriptions
                                        ).joinToString("\n")
                                    )
                                }
                                context.startActivity(Intent.createChooser(shareIntent, "Share prescription"))
                            },
                            modifier = Modifier.padding(top = 8.dp)
                        ) {
                            Text("Share / WhatsApp")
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

private fun calculateAge(dateOfBirth: String): Int? = runCatching {
    val birthDate = LocalDate.parse(dateOfBirth)
    Period.between(birthDate, LocalDate.now()).years.takeIf { it >= 0 }
}.getOrNull()

private fun formatDate(timestamp: Long): String =
    SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.US).format(Date(timestamp))
