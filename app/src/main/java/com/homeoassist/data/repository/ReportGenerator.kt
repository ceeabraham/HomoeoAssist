package com.homeoassist.data.repository

import com.homeoassist.data.entity.FollowUpEntity
import com.homeoassist.data.entity.PatientEntity
import com.homeoassist.data.entity.PaymentEntity
import com.homeoassist.data.entity.PrescriptionEntity
import com.homeoassist.data.entity.VisitEntity
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.TemporalAdjusters

enum class ReportPeriod {
    DAILY,
    WEEKLY,
    MONTHLY,
    YEARLY
}

data class ReportRemedy(
    val name: String,
    val count: Int
)

data class ReportData(
    val period: ReportPeriod,
    val startDate: LocalDate,
    val endDate: LocalDate,
    val patientsSeen: Int,
    val visitsCount: Int,
    val income: Double,
    val newPatients: Int,
    val followUpsCount: Int,
    val outstanding: Double,
    val mostUsedRemedies: List<ReportRemedy>
)

object ReportGenerator {
    fun generate(
        visits: List<VisitEntity>,
        payments: List<PaymentEntity>,
        patients: List<PatientEntity>,
        prescriptions: List<PrescriptionEntity>,
        followUps: List<FollowUpEntity>,
        period: ReportPeriod,
        today: LocalDate = LocalDate.now()
    ): ReportData {
        val (startDate, endDate) = periodRange(period, today)
        val periodVisits = visits.filter { inPeriod(it.visitDate, startDate, endDate) }
        val visitIds = periodVisits.map { it.id }.toSet()
        val periodPayments = payments.filter { inPeriod(it.paymentDate, startDate, endDate) }
        val mostUsedRemedies = prescriptions
            .filter { it.visitId in visitIds }
            .groupingBy { it.remedyName }
            .eachCount()
            .entries
            .map { ReportRemedy(it.key, it.value) }
            .sortedByDescending { it.count }
            .take(5)

        return ReportData(
            period = period,
            startDate = startDate,
            endDate = endDate,
            patientsSeen = periodVisits.map { it.patientId }.distinct().size,
            visitsCount = periodVisits.size,
            income = periodPayments.sumOf { it.amountPaid },
            newPatients = patients.count { inPeriod(it.createdAt, startDate, endDate) },
            followUpsCount = followUps.count { it.visitId in visitIds },
            outstanding = payments.sumOf { it.balanceDue },
            mostUsedRemedies = mostUsedRemedies
        )
    }

    private fun periodRange(period: ReportPeriod, today: LocalDate): Pair<LocalDate, LocalDate> = when (period) {
        ReportPeriod.DAILY -> today to today
        ReportPeriod.WEEKLY -> today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)) to
            today.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY))
        ReportPeriod.MONTHLY -> today.withDayOfMonth(1) to today.with(TemporalAdjusters.lastDayOfMonth())
        ReportPeriod.YEARLY -> today.withDayOfYear(1) to today.withDayOfYear(today.lengthOfYear())
    }

    private fun inPeriod(timestamp: Long, startDate: LocalDate, endDate: LocalDate): Boolean {
        val date = Instant.ofEpochMilli(timestamp).atZone(ZoneId.systemDefault()).toLocalDate()
        return !date.isBefore(startDate) && !date.isAfter(endDate)
    }
}
