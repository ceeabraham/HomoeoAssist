package com.homeoassist.data.repository

import com.homeoassist.data.entity.PatientEntity
import com.homeoassist.data.entity.PaymentEntity
import com.homeoassist.data.entity.VisitEntity

object CsvExporter {
    fun export(
        patients: List<PatientEntity>,
        visits: List<VisitEntity>,
        payments: List<PaymentEntity>
    ): String = buildString {
        append("Patients\n")
        append("id,patientNumber,name,gender,phone,allergies,emergencyContact,occupation,maritalStatus,bloodGroup,habits,householdName,photoUri\n")
        patients.forEach { patient ->
            append(
                listOf(
                    patient.id.toString(),
                    patient.patientNumber,
                    patient.name,
                    patient.gender,
                    patient.phone.orEmpty(),
                    patient.allergies.orEmpty(),
                    patient.emergencyContact.orEmpty(),
                    patient.occupation.orEmpty(),
                    patient.maritalStatus.orEmpty(),
                    patient.bloodGroup.orEmpty(),
                    patient.habits.orEmpty(),
                    patient.householdName.orEmpty(),
                    patient.photoUri.orEmpty()
                ).joinToString(",") { escape(it) }
            )
            append("\n")
        }
        append("\nVisits\n")
        append("id,patientId,visitDate,chiefComplaint,diagnosis,nextReview\n")
        visits.forEach { visit ->
            append(
                listOf(
                    visit.id.toString(),
                    visit.patientId.toString(),
                    visit.visitDate.toString(),
                    visit.chiefComplaint,
                    visit.diagnosis.orEmpty(),
                    visit.nextReview.orEmpty()
                ).joinToString(",") { escape(it) }
            )
            append("\n")
        }
        append("\nPayments\n")
        append("id,visitId,amountPaid,balanceDue,paymentMethod,paymentDate\n")
        payments.forEach { payment ->
            append(
                listOf(
                    payment.id.toString(),
                    payment.visitId.toString(),
                    payment.amountPaid.toString(),
                    payment.balanceDue.toString(),
                    payment.paymentMethod,
                    payment.paymentDate.toString()
                ).joinToString(",") { escape(it) }
            )
            append("\n")
        }
    }

    private fun escape(value: String): String = "\"${value.replace("\"", "\"\"")}\""
}
