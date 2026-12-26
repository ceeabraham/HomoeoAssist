package com.homeoassist.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.homeoassist.data.repository.PatientRepository
import com.homeoassist.data.repository.VisitRepository
import com.homeoassist.pdf.PrescriptionPdfGenerator
import com.homeoassist.security.LicenseManager
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PdfViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val visitRepository: VisitRepository,
    private val patientRepository: PatientRepository,
    private val licenseManager: LicenseManager
) : ViewModel() {
    private val _message = MutableStateFlow<String?>(null)
    val message = _message.asStateFlow()

    fun exportPrescription(visitId: Long, uri: Uri) {
        viewModelScope.launch {
            try {
                if (!licenseManager.canUsePdf()) {
                    _message.value = "PDF export requires a paid license"
                    return@launch
                }
                val visit = visitRepository.getVisit(visitId) ?: error("Visit not found")
                val patient = patientRepository.getPatient(visit.patientId) ?: error("Patient not found")
                val prescriptions = visitRepository.getPrescriptions(visitId)
                context.contentResolver.openOutputStream(uri)?.use { output ->
                    PrescriptionPdfGenerator.generate(patient, visit, prescriptions, output)
                }
                _message.value = "Prescription PDF exported"
            } catch (exception: Exception) {
                _message.value = exception.message
            }
        }
    }
}
