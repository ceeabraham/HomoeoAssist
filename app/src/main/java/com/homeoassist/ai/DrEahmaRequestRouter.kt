package com.homeoassist.ai

object DrEahmaRequestRouter {
    private val safetyCues = listOf(
        "safety", "allergy", "inimical", "antidote", "complementary", "duplicate",
        "interaction", "blend", "mix", "combine", "combination", "together", "follows well",
        "கலக்க", "சேர்க்க", "இணைக்க"
    )

    fun isSafetyCheckRequest(text: String): Boolean {
        val normalized = text.lowercase()
        val combinationQuestion = normalized.contains("can i take") ||
            normalized.contains("can we take") || normalized.contains("could i take")
        val hasCombinationGrammar = combinationQuestion &&
            (normalized.contains(" and ") || normalized.contains(" with "))
        return safetyCues.any { normalized.contains(it) } || hasCombinationGrammar
    }
}
