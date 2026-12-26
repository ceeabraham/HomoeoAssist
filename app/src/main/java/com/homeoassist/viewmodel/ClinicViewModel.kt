package com.homeoassist.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.homeoassist.data.entity.PatientEntity
import com.homeoassist.data.repository.ClinicalToolsRepository
import com.homeoassist.data.repository.DashboardStatsGenerator
import com.homeoassist.data.repository.FollowUpAnalytics
import com.homeoassist.data.repository.FollowUpAnalyticsData
import com.homeoassist.data.repository.TodayStats
import com.homeoassist.data.repository.InventoryInput
import com.homeoassist.data.repository.InventoryRepository
import com.homeoassist.data.repository.PatientRepository
import com.homeoassist.data.repository.PaymentInput
import com.homeoassist.data.repository.PaymentRepository
import com.homeoassist.data.repository.RemedyRepository
import com.homeoassist.data.repository.ReportData
import com.homeoassist.data.repository.ReportGenerator
import com.homeoassist.data.repository.ReportPeriod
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
    private val paymentRepository: PaymentRepository,
    private val inventoryRepository: InventoryRepository,
    private val clinicalToolsRepository: ClinicalToolsRepository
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

    val inventory = inventoryRepository.observeInventory().stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        emptyList()
    )

    val clinicalNotes = clinicalToolsRepository.observeNotes().stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        emptyList()
    )

    val favouriteRemedies = clinicalToolsRepository.observeFavourites().stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        emptyList()
    )

    suspend fun addPatient(
        name: String,
        gender: String,
        dateOfBirth: String?,
        age: Int?,
        phone: String?,
        address: String?,
        allergies: String?,
        medicalHistory: String?,
        familyHistory: String?,
        pregnancyStatus: String?
    ): Long = patientRepository.addPatient(
        name,
        gender,
        dateOfBirth,
        age,
        phone,
        address,
        allergies,
        medicalHistory,
        familyHistory,
        pregnancyStatus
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

    suspend fun getAllInventory() = inventoryRepository.getAllInventory()

    suspend fun getLowStockItems() = inventoryRepository.getLowStockItems()

    suspend fun getExpiringItems(endDate: String) = inventoryRepository.getExpiringItems(endDate)

    suspend fun saveInventory(input: InventoryInput) = inventoryRepository.saveInventory(input)

    suspend fun getAllVisits() = visitRepository.getAllVisits()

    suspend fun getAllPayments() = paymentRepository.getAllPayments()

    suspend fun getAllPatients() = patientRepository.getAllPatients()

    suspend fun getAllPrescriptions() = visitRepository.getAllPrescriptions()

    suspend fun getAllFollowUps() = visitRepository.getAllFollowUps()

    suspend fun addClinicalNote(title: String, content: String) =
        clinicalToolsRepository.addNote(title, content)

    suspend fun addFavouriteRemedy(remedyName: String) =
        clinicalToolsRepository.addFavourite(remedyName)

    suspend fun removeFavouriteRemedy(remedyName: String) =
        clinicalToolsRepository.removeFavourite(remedyName)

    suspend fun buildTodayStats(): TodayStats = DashboardStatsGenerator.generate(
        visits = getAllVisits(),
        payments = getAllPayments(),
        followUps = getAllFollowUps()
    )

    suspend fun buildFollowUpAnalytics(): FollowUpAnalyticsData = FollowUpAnalytics.generate(
        followUps = getAllFollowUps(),
        visits = getAllVisits()
    )

    suspend fun buildReport(period: ReportPeriod): ReportData = ReportGenerator.generate(
        visits = getAllVisits(),
        payments = getAllPayments(),
        patients = getAllPatients(),
        prescriptions = getAllPrescriptions(),
        followUps = getAllFollowUps(),
        period = period
    )
}
