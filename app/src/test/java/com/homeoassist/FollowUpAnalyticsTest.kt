package com.homeoassist

import com.homeoassist.data.entity.FollowUpEntity
import com.homeoassist.data.entity.VisitEntity
import com.homeoassist.data.repository.FollowUpAnalytics
import org.junit.Assert.assertEquals
import org.junit.Test

class FollowUpAnalyticsTest {
    @Test
    fun calculatesImprovementAndTrackers() {
        val followUps = listOf(
            FollowUpEntity(id = 1, visitId = 1, symptom = "Cough", status = "Improved"),
            FollowUpEntity(id = 2, visitId = 1, symptom = "Fever", status = "Vanished"),
            FollowUpEntity(id = 3, visitId = 1, symptom = "Pain", status = "Worse"),
            FollowUpEntity(id = 4, visitId = 1, symptom = "Sleep", status = "Same")
        )
        val visits = listOf(
            VisitEntity(
                id = 1,
                patientId = 1,
                visitDate = 2,
                chiefComplaint = "Cough",
                aggravationLogger = "Heat",
                ameliorationLogger = "Rest",
                directionOfCure = "Upward"
            )
        )

        val analytics = FollowUpAnalytics.generate(followUps, visits)

        assertEquals(4, analytics.total)
        assertEquals(50.0, analytics.improvementPercent, 0.001)
        assertEquals(2, analytics.aggravationCount)
        assertEquals(3, analytics.ameliorationCount)
        assertEquals("Upward", analytics.directionOfCure)
        assertEquals(4, analytics.symptomTrends.size)
    }
}
