package com.homeoassist.data.repository

import com.homeoassist.data.entity.FollowUpEntity
import com.homeoassist.data.entity.VisitEntity

data class SymptomTrend(
    val symptom: String,
    val statuses: List<String>
)

data class FollowUpAnalyticsData(
    val total: Int,
    val improved: Int,
    val vanished: Int,
    val worse: Int,
    val same: Int,
    val improvementPercent: Double,
    val aggravationCount: Int,
    val ameliorationCount: Int,
    val directionOfCure: String?,
    val symptomTrends: List<SymptomTrend>
)

object FollowUpAnalytics {
    fun generate(followUps: List<FollowUpEntity>, visits: List<VisitEntity>): FollowUpAnalyticsData {
        val entries = followUps.map { it.symptom.trim() to it.status.trim().lowercase() }
        val improved = entries.count { it.second == "improved" }
        val vanished = entries.count { it.second == "vanished" }
        val worse = entries.count { it.second == "worse" }
        val same = entries.count { it.second == "same" }
        val total = entries.size
        val improvementPercent = if (total == 0) 0.0 else (improved + vanished) * 100.0 / total
        val aggravationCount = visits.count { !it.aggravationLogger.isNullOrBlank() } + worse
        val ameliorationCount = visits.count { !it.ameliorationLogger.isNullOrBlank() } + improved + vanished
        val directionOfCure = visits.sortedByDescending { it.visitDate }
            .firstOrNull { !it.directionOfCure.isNullOrBlank() }?.directionOfCure
        val symptomTrends = entries.groupBy { it.first }.map { (symptom, values) ->
            SymptomTrend(symptom = symptom, statuses = values.map { it.second })
        }
        return FollowUpAnalyticsData(
            total = total,
            improved = improved,
            vanished = vanished,
            worse = worse,
            same = same,
            improvementPercent = improvementPercent,
            aggravationCount = aggravationCount,
            ameliorationCount = ameliorationCount,
            directionOfCure = directionOfCure,
            symptomTrends = symptomTrends
        )
    }
}
