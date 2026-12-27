package com.homeoassist.ai

object DrEahmaErrorDiagnostic {
    fun from(error: Throwable, chatText: String): String {
        val details = mutableListOf<String>()
        val seen = mutableSetOf<Throwable>()
        var current: Throwable? = error
        while (current != null) {
            if (!seen.add(current)) break
            val safeMessage = current.message
                ?.replace('\n', ' ')
                ?.replace('\r', ' ')
                ?.trim()
                ?.let { value ->
                    if (chatText.isBlank()) value else value.replace(chatText, "[redacted]", ignoreCase = true)
                }
                ?.take(500)
            details += current.javaClass.name + if (safeMessage.isNullOrBlank()) "" else ": $safeMessage"
            current = current.cause
        }
        return details.joinToString("\nCaused by: ")
    }
}
