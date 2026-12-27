package com.homeoassist.data.repository

import com.homeoassist.data.entity.FollowUpEntity
import com.homeoassist.data.entity.PaymentEntity
import com.homeoassist.data.entity.VisitEntity
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

data class TodayStats(
    val patientsSeen: Int,
    val followUps: Int,
    val income: Double
)

object DashboardStatsGenerator {
    fun generate(
        visits: List<VisitEntity>,
        payments: List<PaymentEntity>,
        followUps: List<FollowUpEntity>,
        today: LocalDate = LocalDate.now()
    ): TodayStats {
        val periodVisits = visits.filter { dateOf(it.visitDate) == today }
        val visitIds = periodVisits.map { it.id }.toSet()
        val periodPayments = payments.filter { dateOf(it.paymentDate) == today }
        val periodFollowUps = followUps.filter { it.visitId in visitIds }
        return TodayStats(
            patientsSeen = periodVisits.map { it.patientId }.distinct().size,
            followUps = periodFollowUps.size,
            income = periodPayments.sumOf { it.amountPaid }
        )
    }

    private fun dateOf(timestamp: Long): LocalDate =
        Instant.ofEpochMilli(timestamp).atZone(ZoneId.systemDefault()).toLocalDate()
}
