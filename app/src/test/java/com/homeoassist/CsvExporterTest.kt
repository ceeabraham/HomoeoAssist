package com.homeoassist

import com.homeoassist.data.entity.PatientEntity
import com.homeoassist.data.entity.PaymentEntity
import com.homeoassist.data.entity.VisitEntity
import com.homeoassist.data.repository.CsvExporter
import org.junit.Assert.assertTrue
import org.junit.Test

class CsvExporterTest {
    @Test
    fun exportsPatientsVisitsAndPayments() {
        val patients = listOf(
            PatientEntity(id = 1, patientNumber = "NH-1", name = "Test, Patient", gender = "Female")
        )
        val visits = listOf(
            VisitEntity(id = 1, patientId = 1, chiefComplaint = "Cough", diagnosis = "Acute")
        )
        val payments = listOf(
            PaymentEntity(id = 1, visitId = 1, amountPaid = 500.0, balanceDue = 100.0)
        )

        val csv = CsvExporter.export(patients, visits, payments)

        assertTrue(csv.contains("Patients"))
        assertTrue(csv.contains("Visits"))
        assertTrue(csv.contains("Payments"))
        assertTrue(csv.contains("Test, Patient"))
        assertTrue(csv.contains("500.0"))
    }
}
