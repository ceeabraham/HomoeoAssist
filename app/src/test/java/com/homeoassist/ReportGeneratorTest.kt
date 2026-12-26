package com.homeoassist

import com.homeoassist.data.entity.FollowUpEntity
import com.homeoassist.data.entity.PatientEntity
import com.homeoassist.data.entity.PaymentEntity
import com.homeoassist.data.entity.PrescriptionEntity
import com.homeoassist.data.entity.VisitEntity
import com.homeoassist.data.repository.ReportGenerator
import com.homeoassist.data.repository.ReportPeriod
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

class ReportGeneratorTest {
    private val today = LocalDate.of(2026, 1, 15)

    @Test
    fun dailyReportUsesTodayData() {
        val visits = listOf(
            VisitEntity(id = 1, patientId = 1, visitDate = timestamp(today), chiefComplaint = "Cough"),
            VisitEntity(id = 2, patientId = 2, visitDate = timestamp(today.minusDays(1)), chiefComplaint = "Fever")
        )
        val payments = listOf(
            PaymentEntity(id = 1, visitId = 1, amountPaid = 500.0, balanceDue = 100.0, paymentDate = timestamp(today)),
            PaymentEntity(id = 2, visitId = 2, amountPaid = 200.0, balanceDue = 50.0, paymentDate = timestamp(today.minusDays(1)))
        )
        val patients = listOf(
            PatientEntity(id = 1, patientNumber = "NH-1", name = "A", gender = "F", createdAt = timestamp(today)),
            PatientEntity(id = 2, patientNumber = "NH-2", name = "B", gender = "M", createdAt = timestamp(today.minusDays(1)))
        )
        val prescriptions = listOf(
            PrescriptionEntity(id = 1, visitId = 1, remedyName = "Sulphur", potency = "30"),
            PrescriptionEntity(id = 2, visitId = 1, remedyName = "Sulphur", potency = "200")
        )
        val followUps = listOf(FollowUpEntity(id = 1, visitId = 1, symptom = "Cough", status = "Improved"))

        val report = ReportGenerator.generate(
            visits = visits,
            payments = payments,
            patients = patients,
            prescriptions = prescriptions,
            followUps = followUps,
            period = ReportPeriod.DAILY,
            today = today
        )

        assertEquals(1, report.patientsSeen)
        assertEquals(1, report.visitsCount)
        assertEquals(500.0, report.income, 0.001)
        assertEquals(1, report.newPatients)
        assertEquals(1, report.followUpsCount)
        assertEquals(150.0, report.outstanding, 0.001)
        assertEquals("Sulphur", report.mostUsedRemedies.single().name)
        assertEquals(2, report.mostUsedRemedies.single().count)
    }

    @Test
    fun weeklyReportCoversMondayToSunday() {
        val report = ReportGenerator.generate(
            visits = emptyList(),
            payments = emptyList(),
            patients = emptyList(),
            prescriptions = emptyList(),
            followUps = emptyList(),
            period = ReportPeriod.WEEKLY,
            today = today
        )
        assertEquals(LocalDate.of(2026, 1, 12), report.startDate)
        assertEquals(LocalDate.of(2026, 1, 18), report.endDate)
    }

    private fun timestamp(date: LocalDate): Long =
        date.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
}
