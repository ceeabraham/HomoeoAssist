package com.homeoassist.ai

import kotlin.math.sqrt

object TextHasher {
    const val DIMENSIONS = 2048

    fun tokenize(text: String): List<String> =
        Regex("[\\p{L}\\p{N}]+")
            .findAll(text.lowercase())
            .map { it.value }
            .toList()

    fun vector(text: String): FloatArray {
        val features = FloatArray(DIMENSIONS)
        tokenize(text).forEach { token ->
            val hash = fnv1a(token)
            val index = (hash ushr 1) % DIMENSIONS
            val sign = if ((hash and 1) == 0) 1f else -1f
            features[index] += sign
        }
        val sum = features.fold(0.0) { acc, value -> acc + value.toDouble() * value.toDouble() }
        val norm = sqrt(sum).toFloat()
        if (norm > 0f) {
            for (index in features.indices) {
                features[index] /= norm
            }
        }
        return features
    }

    private fun fnv1a(token: String): Int {
        var hash = 0x811c9dc5.toInt()
        for (char in token) {
            hash = hash xor char.code
            hash *= 0x01000193
        }
        return hash
    }
}
