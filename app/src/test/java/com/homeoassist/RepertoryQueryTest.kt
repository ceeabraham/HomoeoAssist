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
        assertTrue(RepertoryQuery.isRepertoryRequest("ulcer"))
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
    fun distinguishesClinicalDescriptionsFromGeneralQueries() {
        assertTrue(RepertoryQuery.isClinicalDescription("lump"))
        assertTrue(RepertoryQuery.isClinicalDescription("Aconite"))
        assertFalse(RepertoryQuery.isClinicalDescription("Find previous similar cases with cough"))
        assertTrue(RepertoryQuery.isGeneralQuery("What can you do"))
        assertFalse(RepertoryQuery.isRepertoryRequest("Aconite"))
    }

    @Test
    fun expandsTamilSymptomsAndBuildsSafeFtsQuery() {
        assertEquals(listOf("headache", "head"), RepertoryQuery.terms("தலைவலி"))
        assertEquals("\"migraine\" OR \"headache\"", RepertoryQuery.matchQuery(listOf("migraine", "headache")))
    }

    @Test
    fun understandsNaturalLanguageSentences() {
        assertTrue(RepertoryQuery.isRepertoryRequest("I have a headache since two days"))
        assertTrue(RepertoryQuery.isRepertoryRequest("I am suffering from a lump"))
        assertTrue(RepertoryQuery.isRepertoryRequest("எனக்கு தலைவலி மற்றும் காய்ச்சல்"))
        assertEquals(
            listOf("headache", "nausea", "dizziness", "vertigo"),
            RepertoryQuery.terms("I have a headache since two days with nausea and dizziness")
        )
        assertEquals(
            listOf("headache", "head", "fever", "chill"),
            RepertoryQuery.terms("எனக்கு தலைவலி மற்றும் காய்ச்சல்")
        )
        assertTrue(RepertoryQuery.isRepertoryRequest("pyrexia"))
        assertEquals(listOf("fever"), RepertoryQuery.terms("pyrexia"))
        assertEquals(listOf("pain"), RepertoryQuery.terms("aching"))
        assertFalse(RepertoryQuery.isRepertoryRequest("How does this work"))
        assertFalse(RepertoryQuery.isRepertoryRequest("I have a question about Sulphur"))
    }

    @Test
    fun mapsTamilSymptomsAndExcludesUnknownTokens() {
        assertEquals(listOf("stomach", "abdomen", "pain"), RepertoryQuery.terms("வயிற்றில் வலி"))
        assertEquals(listOf("stomach", "abdomen", "pain"), RepertoryQuery.terms("வயிற்றில்"))
        assertEquals(listOf("stomach", "abdomen", "pain"), RepertoryQuery.terms("வயிற்றுவலி"))
        assertTrue(RepertoryQuery.isRepertoryRequest("வயிற்றுவலி"))
        assertEquals(listOf("neck", "cervical", "pain"), RepertoryQuery.terms("கழுத்து வலி"))
        assertEquals(listOf("neck", "cervical", "pain"), RepertoryQuery.terms("கழுத்துவலி"))
        assertTrue(RepertoryQuery.isRepertoryRequest("கழுத்து வலி"))
        assertEquals(listOf("ulcer", "ulceration"), RepertoryQuery.terms("புண்"))
        assertTrue(RepertoryQuery.terms("அறியப்படாத").isEmpty())
    }

    @Test
    fun parsesCommonTamilCompoundsAndSentences() {
        assertEquals(listOf("headache", "head", "fever", "chill"), RepertoryQuery.terms("தலைவலிக்காய்ச்சல்"))
        assertEquals(listOf("joint", "rheumatism", "pain"), RepertoryQuery.terms("மூட்டுவலி"))
        assertTrue(RepertoryQuery.isRepertoryRequest("எனக்கு கழுத்து வலி"))
        assertTrue(RepertoryQuery.isRepertoryRequest("neck"))
    }
}
