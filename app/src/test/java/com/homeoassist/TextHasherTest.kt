package com.homeoassist

import com.homeoassist.ai.TextHasher
import org.junit.Assert.assertEquals
import org.junit.Test
import kotlin.math.sqrt

class TextHasherTest {
    @Test
    fun vectorMatchesKnownHashing() {
        val vector = TextHasher.vector("Tell me about Sulphur 30")
        assertEquals(TextHasher.DIMENSIONS, vector.size)
        val expected = mapOf(
            187 to 0.447214f,
            287 to 0.447214f,
            977 to 0.447214f,
            1363 to -0.447214f,
            1396 to 0.447214f
        )
        expected.forEach { (index, value) ->
            assertEquals(value, vector[index], 0.0001f)
        }
        assertEquals(5, vector.count { it != 0f })
        val norm = sqrt(vector.fold(0.0) { acc, value -> acc + value.toDouble() * value.toDouble() })
        assertEquals(1.0, norm, 0.0001)
    }

    @Test
    fun tokenizeUsesLettersAndNumbers() {
        assertEquals(
            listOf("tell", "me", "about", "sulphur", "30"),
            TextHasher.tokenize("Tell me about Sulphur 30")
        )
    }
}
