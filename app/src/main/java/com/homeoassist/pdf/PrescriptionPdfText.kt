package com.homeoassist.pdf

import com.homeoassist.data.entity.PatientEntity
import com.homeoassist.data.entity.PrescriptionEntity
import com.homeoassist.data.entity.VisitEntity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object PrescriptionPdfText {
    fun buildLines(
        patient: PatientEntity,
        visit: VisitEntity,
        prescriptions: List<PrescriptionEntity>
    ): List<String> = buildList {
        add("National Homoeo Medicals")
        add("Chintadripet, Chennai")
        add("Dr. C. Abraham, Homeopathic Practitioner")
        add("")
        add("Patient: ${patient.name} (${patient.patientNumber})")
        add("Gender: ${patient.gender}")
        if (!patient.dateOfBirth.isNullOrBlank()) add("DOB: ${patient.dateOfBirth}")
        if (patient.age != null) add("Age: ${patient.age}")
        add("Visit date: ${formatDate(visit.visitDate)}")
        if (!visit.chiefComplaint.isBlank()) add("Chief complaint: ${visit.chiefComplaint}")
        if (!visit.diagnosis.isNullOrBlank()) add("Diagnosis: ${visit.diagnosis}")
        add("")
        add("Prescription:")
        prescriptions.forEachIndexed { index, prescription ->
            add(
                "${index + 1}. ${prescription.remedyName} ${prescription.potency} — " +
                    "${prescription.timing}, ${prescription.administration}, ${prescription.durationDays} days"
            )
            if (prescription.drops != null) add("   Drops: ${prescription.drops}")
            if (!prescription.temperature.isNullOrBlank()) add("   Temperature: ${prescription.temperature}")
            if (!prescription.remarks.isNullOrBlank()) add("   Remarks: ${prescription.remarks}")
        }
        if (prescriptions.isEmpty()) add("No remedies recorded.")
        add("")
        if (!visit.advice.isNullOrBlank()) add("Advice: ${visit.advice}")
        if (!visit.nextReview.isNullOrBlank()) add("Next review: ${visit.nextReview}")
        add("")
        add("Doctor: Dr. C. Abraham, MCA")
        add("Signature: ____________________")
    }

    private fun formatDate(timestamp: Long): String =
        SimpleDateFormat("dd MMM yyyy", Locale.US).format(Date(timestamp))
}
