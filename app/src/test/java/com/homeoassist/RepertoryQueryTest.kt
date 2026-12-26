package com.homeoassist

import com.homeoassist.repertory.RepertoryQuery
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RepertoryQueryTest {
    @Test
    fun routesSymptomAndExplicitRepertoryQueries() {
        assertTrue(RepertoryQuery.isRepertoryRequest("one sided migraine, right side"))
        assertTrue(RepertoryQuery.isRepertoryRequest("Which remedies are indicated for cough?"))
        assertTrue(RepertoryQuery.isRepertoryRequest("Show repertory options for headache"))
        assertTrue(RepertoryQuery.isRepertoryRequest("காய்ச்சல்"))
    }

    @Test
    fun preservesOtherAssistantIntents() {
        assertFalse(RepertoryQuery.isRepertoryRequest("Find previous similar cases with cough"))
        assertFalse(RepertoryQuery.isRepertoryRequest("Check allergy warning for Sulphur"))
        assertFalse(RepertoryQuery.isRepertoryRequest("Search remedy library for headache"))
        assertFalse(RepertoryQuery.isRepertoryRequest("Tell me about Sulphur 30"))
        assertFalse(RepertoryQuery.isRepertoryRequest("What can you do"))
    }

    @Test
    fun expandsTamilSymptomsAndBuildsSafeFtsQuery() {
        assertEquals(listOf("headache", "head"), RepertoryQuery.terms("தலைவலி"))
        assertEquals("\"migraine\" OR \"headache\"", RepertoryQuery.matchQuery(listOf("migraine", "headache")))
    }

    @Test
    fun excludesUnmappedNonEnglishTokensFromFts() {
        assertEquals(listOf("pain"), RepertoryQuery.terms("வயிற்றில் வலி"))
        assertTrue(RepertoryQuery.terms("வயிற்றில்").isEmpty())
    }
}
