package com.homeoassist.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.homeoassist.data.entity.PatientEntity
import com.homeoassist.data.repository.PatientRepository
import com.homeoassist.data.repository.PaymentInput
import com.homeoassist.data.repository.PaymentRepository
import com.homeoassist.data.repository.RemedyRepository
import com.homeoassist.data.repository.VisitInput
import com.homeoassist.data.repository.VisitRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class ClinicViewModel @Inject constructor(
    private val patientRepository: PatientRepository,
    private val visitRepository: VisitRepository,
    private val remedyRepository: RemedyRepository,
    private val paymentRepository: PaymentRepository
) : ViewModel() {
    val patients = patientRepository.observePatients().stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        emptyList()
    )

    val remedies = remedyRepository.observeRemedies().stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        emptyList()
    )

    val payments = paymentRepository.observePayments().stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        emptyList()
    )

    suspend fun addPatient(
        name: String,
        gender: String,
        dateOfBirth: String?,
        phone: String?,
        address: String?,
        allergies: String?,
        medicalHistory: String?,
        familyHistory: String?
    ): Long = patientRepository.addPatient(
        name,
        gender,
        dateOfBirth,
        phone,
        address,
        allergies,
        medicalHistory,
        familyHistory
    )

    suspend fun getPatient(id: Long): PatientEntity? = patientRepository.getPatient(id)

    suspend fun getVisits(patientId: Long) = visitRepository.getVisits(patientId)

    suspend fun createVisit(input: VisitInput): Long = visitRepository.createVisit(input)

    suspend fun getPrescriptions(visitId: Long) = visitRepository.getPrescriptions(visitId)

    suspend fun getFollowUps(visitId: Long) = visitRepository.getFollowUps(visitId)

    suspend fun searchVisits(query: String) = visitRepository.searchVisits(query)

    suspend fun getAllRemedies() = remedyRepository.getAllRemedies()

    suspend fun searchRemedies(query: String) = remedyRepository.searchRemedies(query)

    suspend fun getPaymentForVisit(visitId: Long) = paymentRepository.getPaymentForVisit(visitId)

    suspend fun getOutstandingPayments() = paymentRepository.getOutstandingPayments()

    suspend fun savePayment(input: PaymentInput) = paymentRepository.savePayment(input)
}
