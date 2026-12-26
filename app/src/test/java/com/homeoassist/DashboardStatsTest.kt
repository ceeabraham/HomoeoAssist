package com.homeoassist

import com.homeoassist.data.entity.FollowUpEntity
import com.homeoassist.data.entity.PaymentEntity
import com.homeoassist.data.entity.VisitEntity
import com.homeoassist.data.repository.DashboardStatsGenerator
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

class DashboardStatsTest {
    @Test
    fun todayStatsUseTodayData() {
        val today = LocalDate.of(2026, 1, 15)
        val visits = listOf(
            VisitEntity(id = 1, patientId = 1, visitDate = timestamp(today), chiefComplaint = "Cough"),
            VisitEntity(id = 2, patientId = 2, visitDate = timestamp(today.minusDays(1)), chiefComplaint = "Fever")
        )
        val payments = listOf(
            PaymentEntity(id = 1, visitId = 1, amountPaid = 500.0, paymentDate = timestamp(today)),
            PaymentEntity(id = 2, visitId = 2, amountPaid = 200.0, paymentDate = timestamp(today.minusDays(1)))
        )
        val followUps = listOf(
            FollowUpEntity(id = 1, visitId = 1, symptom = "Cough", status = "Improved"),
            FollowUpEntity(id = 2, visitId = 2, symptom = "Fever", status = "Same")
        )

        val stats = DashboardStatsGenerator.generate(visits, payments, followUps, today)

        assertEquals(1, stats.patientsSeen)
        assertEquals(1, stats.followUps)
        assertEquals(500.0, stats.income, 0.001)
    }

    private fun timestamp(date: LocalDate): Long =
        date.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
}
