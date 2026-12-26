package com.homeoassist

import com.homeoassist.data.entity.PatientEntity
import com.homeoassist.data.entity.PrescriptionEntity
import com.homeoassist.data.entity.VisitEntity
import com.homeoassist.pdf.PrescriptionPdfText
import org.junit.Assert.assertTrue
import org.junit.Test

class PrescriptionPdfTextTest {
    @Test
    fun includesPatientPrescriptionAndDoctorDetails() {
        val patient = PatientEntity(
            id = 1,
            patientNumber = "NH-0001",
            name = "Test Patient",
            gender = "Female"
        )
        val visit = VisitEntity(
            id = 1,
            patientId = 1,
            chiefComplaint = "Cough",
            diagnosis = "Acute cough",
            advice = "Warm water",
            nextReview = "2026-02-01"
        )
        val prescriptions = listOf(
            PrescriptionEntity(
                id = 1,
                visitId = 1,
                remedyName = "Sulphur",
                potency = "30",
                quantityText = "4 pills",
                temperature = "Lukewarm water",
                timing = "Morning",
                administration = "Before Food",
                durationDays = 7
            ),
            PrescriptionEntity(
                id = 2,
                visitId = 1,
                remedyName = "Nat Mur",
                potency = "200",
                quantityText = "4 pills",
                temperature = "Suck tablets",
                timing = "Morning",
                administration = "Before Food",
                durationDays = 7
            )
        )

        val lines = PrescriptionPdfText.buildLines(patient, visit, prescriptions)
        val text = lines.joinToString("\n")

        assertTrue(text.contains("National Homoeo Medicals"))
        assertTrue(text.contains("Test Patient"))
        assertTrue(text.contains("Sulphur 30"))
        assertTrue(text.contains("4 pills"))
        assertTrue(text.contains("Lukewarm water"))
        assertTrue(text.contains("Nat Mur 200 | 4 pills | Suck tablets"))
        assertTrue(text.contains(" | "))
        assertTrue(text.contains("Warm water"))
        assertTrue(text.contains("Dr. C. Abraham"))
        assertTrue(text.contains("Signature"))
    }
}
