package com.homeoassist.data.repository

import com.homeoassist.data.dao.PatientDao
import com.homeoassist.data.entity.PatientEntity
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PatientRepository @Inject constructor(private val dao: PatientDao) {
    fun observePatients() = dao.observePatients()

    suspend fun getPatient(id: Long) = dao.getPatient(id)

    suspend fun getAllPatients() = dao.getAllPatients()

    suspend fun searchPatients(query: String) = dao.searchPatients(query)

    suspend fun addPatient(
        name: String,
        gender: String,
        dateOfBirth: String?,
        phone: String?,
        address: String?,
        allergies: String?,
        medicalHistory: String?,
        familyHistory: String?,
        pregnancyStatus: String?
    ): Long {
        val patientNumber = String.format(Locale.US, "NH-%04d", dao.count() + 1)
        return dao.insertPatient(
            PatientEntity(
                patientNumber = patientNumber,
                name = name.trim(),
                gender = gender,
                dateOfBirth = dateOfBirth?.trim()?.ifEmpty { null },
                phone = phone?.trim()?.ifEmpty { null },
                address = address?.trim()?.ifEmpty { null },
                allergies = allergies?.trim()?.ifEmpty { null },
                medicalHistory = medicalHistory?.trim()?.ifEmpty { null },
                familyHistory = familyHistory?.trim()?.ifEmpty { null },
                pregnancyStatus = pregnancyStatus?.trim()?.ifEmpty { null }
            )
        )
    }
}
