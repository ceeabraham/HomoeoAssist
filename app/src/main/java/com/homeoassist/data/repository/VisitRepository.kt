package com.homeoassist.data.repository

import androidx.room.withTransaction
import com.homeoassist.data.dao.FollowUpDao
import com.homeoassist.data.dao.PrescriptionDao
import com.homeoassist.data.dao.VisitDao
import com.homeoassist.data.database.AppDatabase
import com.homeoassist.data.entity.FollowUpEntity
import com.homeoassist.data.entity.PrescriptionEntity
import com.homeoassist.data.entity.VisitEntity
import com.homeoassist.security.LicenseManager
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class VisitRepository @Inject constructor(
    private val database: AppDatabase,
    private val visitDao: VisitDao,
    private val prescriptionDao: PrescriptionDao,
    private val followUpDao: FollowUpDao,
    private val licenseManager: LicenseManager
) {
    fun observeVisits(patientId: Long) = visitDao.observeVisits(patientId)

    suspend fun getVisit(id: Long) = visitDao.getVisit(id)

    suspend fun getVisits(patientId: Long) = visitDao.getVisits(patientId)

    suspend fun getAllVisits() = visitDao.getAllVisits()

    suspend fun getAllPrescriptions() = prescriptionDao.getAllPrescriptions()

    suspend fun getAllFollowUps() = followUpDao.getAllFollowUps()

    suspend fun lastVisit(patientId: Long) = visitDao.lastVisit(patientId)

    suspend fun recentVisits() = visitDao.recentVisits()

    suspend fun searchVisits(query: String) = visitDao.searchVisits(query)

    suspend fun getPrescriptions(visitId: Long) = prescriptionDao.getPrescriptions(visitId)

    suspend fun getFollowUps(visitId: Long) = followUpDao.getFollowUps(visitId)

    suspend fun createVisit(input: VisitInput): Long = database.withTransaction {
        if (!licenseManager.canAddVisit(visitDao.getVisits(input.patientId).size)) {
            throw IllegalStateException("Trial visit limit is 5 per patient. Please activate a license.")
        }
        val visitId = visitDao.insertVisit(
            VisitEntity(
                patientId = input.patientId,
                chiefComplaint = input.chiefComplaint.trim(),
                symptoms = input.symptoms.trim(),
                diagnosis = input.diagnosis.trim().ifEmpty { null },
                miasm = input.miasm.trim().ifEmpty { null },
                totality = input.totality.trim().ifEmpty { null },
                advice = input.advice.trim().ifEmpty { null },
                doctorNotes = input.doctorNotes.trim().ifEmpty { null },
                nextReview = input.nextReview.trim().ifEmpty { null },
                mentalSymptoms = input.mentalSymptoms.trim().ifEmpty { null },
                physicalGenerals = input.physicalGenerals.trim().ifEmpty { null },
                desiresAversions = input.desiresAversions.trim().ifEmpty { null },
                modalities = input.modalities.trim().ifEmpty { null },
                investigations = input.investigations.trim().ifEmpty { null },
                aggravationLogger = input.aggravationLogger.trim().ifEmpty { null },
                ameliorationLogger = input.ameliorationLogger.trim().ifEmpty { null },
                directionOfCure = input.directionOfCure.trim().ifEmpty { null }
            )
        )
        input.prescriptions.forEachIndexed { index, prescription ->
            if (prescription.remedyName.isNotBlank()) {
                prescriptionDao.insertPrescription(
                    PrescriptionEntity(
                        visitId = visitId,
                        remedyName = prescription.remedyName.trim(),
                        potency = prescription.potency.trim().ifEmpty { "30" },
                        drops = prescription.drops,
                        quantityText = prescription.quantityText?.trim()?.ifEmpty { null },
                        temperature = prescription.temperature?.trim()?.ifEmpty { null },
                        administration = prescription.administration,
                        timing = prescription.timing,
                        durationDays = prescription.durationDays.coerceAtLeast(1),
                        remarks = prescription.remarks.trim().ifEmpty { null },
                        repeatFrequency = prescription.repeatFrequency,
                        sortOrder = index
                    )
                )
            }
        }
        input.followUps.forEach { followUp ->
            if (followUp.symptom.isNotBlank()) {
                followUpDao.insertFollowUp(
                    FollowUpEntity(
                        visitId = visitId,
                        symptom = followUp.symptom.trim(),
                        status = followUp.status
                    )
                )
            }
        }
        visitId
    }
}
