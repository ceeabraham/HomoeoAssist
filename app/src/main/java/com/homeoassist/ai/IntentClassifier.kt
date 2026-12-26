package com.homeoassist.ai

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import org.tensorflow.lite.Interpreter
import java.nio.ByteBuffer
import java.nio.ByteOrder
import javax.inject.Inject
import javax.inject.Singleton

enum class DrEahmaIntent {
    REMEDY_REFERENCE,
    FOLLOW_UP,
    SAFETY_CHECK,
    SIMILAR_CASES,
    CLINICAL_NOTES,
    FAVOURITES,
    KNOWLEDGE_SEARCH,
    GENERAL
}

@Singleton
class IntentClassifier @Inject constructor(@ApplicationContext context: Context) {
    private val interpreter: Interpreter by lazy { createInterpreter(context) }

    fun classify(text: String): DrEahmaIntent {
        val input = arrayOf(TextHasher.vector(text))
        val output = arrayOf(FloatArray(DrEahmaIntent.values().size))
        interpreter.run(input, output)
        val probabilities = output[0]
        val index = probabilities.indices.maxByOrNull { probabilities[it] }
            ?: DrEahmaIntent.GENERAL.ordinal
        return DrEahmaIntent.values()[index]
    }

    private fun createInterpreter(context: Context): Interpreter {
        val bytes = context.assets.open(MODEL_ASSET).readBytes()
        val buffer = ByteBuffer.allocateDirect(bytes.size).order(ByteOrder.nativeOrder())
        buffer.put(bytes)
        buffer.flip()
        return Interpreter(buffer)
    }

    private companion object {
        const val MODEL_ASSET = "dr_eahma_intent.tflite"
    }
}
