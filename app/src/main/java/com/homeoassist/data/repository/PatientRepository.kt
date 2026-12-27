package com.homeoassist.data.repository

import com.homeoassist.data.dao.PatientDao
import com.homeoassist.data.entity.PatientEntity
import com.homeoassist.security.LicenseManager
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PatientRepository @Inject constructor(
    private val dao: PatientDao,
    private val licenseManager: LicenseManager
) {
    fun observePatients() = dao.observePatients()

    suspend fun getPatient(id: Long) = dao.getPatient(id)

    suspend fun getAllPatients() = dao.getAllPatients()

    suspend fun searchPatients(query: String) = dao.searchPatients(query)

    suspend fun deletePatient(id: Long) = dao.deletePatient(id)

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
        pregnancyStatus: String?,
        emergencyContact: String? = null,
        occupation: String? = null,
        maritalStatus: String? = null,
        bloodGroup: String? = null,
        habits: String? = null,
        householdName: String? = null,
        photoUri: String? = null
    ): Long {
        if (!licenseManager.canAddPatient(dao.count())) {
            throw IllegalStateException("Trial patient limit is 3. Please activate a license.")
        }
        val patientNumber = String.format(Locale.US, "NH-%04d", dao.count() + 1)
        return dao.insertPatient(
            PatientEntity(
                patientNumber = patientNumber,
                name = name.trim(),
                gender = gender,
                dateOfBirth = dateOfBirth?.trim()?.ifEmpty { null },
                age = age,
                phone = phone?.trim()?.ifEmpty { null },
                address = address?.trim()?.ifEmpty { null },
                allergies = allergies?.trim()?.ifEmpty { null },
                medicalHistory = medicalHistory?.trim()?.ifEmpty { null },
                familyHistory = familyHistory?.trim()?.ifEmpty { null },
                pregnancyStatus = PatientFormRules.pregnancyStatusForSave(gender, pregnancyStatus),
                emergencyContact = emergencyContact?.trim()?.ifEmpty { null },
                occupation = occupation?.trim()?.ifEmpty { null },
                maritalStatus = maritalStatus?.trim()?.ifEmpty { null },
                bloodGroup = bloodGroup?.trim()?.ifEmpty { null },
                habits = habits?.trim()?.ifEmpty { null },
                householdName = householdName?.trim()?.ifEmpty { null },
                photoUri = photoUri?.trim()?.ifEmpty { null }
            )
        )
    }
}
