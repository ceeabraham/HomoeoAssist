package com.homeoassist

import com.homeoassist.ai.DrEahmaErrorDiagnostic
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DrEahmaErrorDiagnosticTest {
    @Test
    fun includesCauseAndRedactsChatText() {
        val chatText = "abdominal pain"
        val cause = IllegalArgumentException("SQL failed for abdominal pain\nsecond line")
        val error = IllegalStateException("Could not open repertory for $chatText", cause)

        val diagnostic = DrEahmaErrorDiagnostic.from(error, chatText)

        assertTrue(diagnostic.contains(IllegalStateException::class.java.name))
        assertTrue(diagnostic.contains("Caused by: ${IllegalArgumentException::class.java.name}"))
        assertTrue(diagnostic.contains("[redacted]"))
        assertFalse(diagnostic.contains(chatText))
        assertFalse(diagnostic.contains("\nsecond line"))
    }

    @Test
    fun handlesErrorsWithoutMessages() {
        val diagnostic = DrEahmaErrorDiagnostic.from(IllegalStateException(), "pain")

        assertTrue(diagnostic.contains(IllegalStateException::class.java.name))
    }
}
