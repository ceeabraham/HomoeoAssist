package com.homeoassist.repertory

object RepertoryQuery {
    private val tokenRegex = Regex("[\\p{L}\\p{M}\\p{N}]+")

    private val stopWords = setOf(
        "a", "an", "and", "are", "about", "at", "case", "cases", "dr", "eahma",
        "find", "for", "from", "i", "in", "is", "me", "my", "of", "on", "or",
        "patient", "remedies", "remedy", "repertory", "search", "show", "similar",
        "suggest", "suggestion", "tell", "the", "to", "want", "what", "with"
    )

    private val tamilSynonyms = mapOf(
        "தலைவலி" to listOf("headache", "head"),
        "காய்ச்சல்" to listOf("fever", "chill"),
        "இருமல்" to listOf("cough"),
        "சளி" to listOf("cold", "coryza"),
        "வலி" to listOf("pain"),
        "அரிப்பு" to listOf("itching", "itch"),
        "வயிற்று" to listOf("stomach", "abdomen"),
        "வயிற்றில்" to listOf("stomach", "abdomen", "pain"),
        "புண்" to listOf("ulcer", "ulceration"),
        "ஊறல்" to listOf("ulcer", "sore"),
        "வயிற்றுப்போக்கு" to listOf("diarrhea", "stool"),
        "மலச்சிக்கல்" to listOf("constipation", "stool"),
        "தூக்கம்" to listOf("sleep", "insomnia"),
        "பயம்" to listOf("fear", "anxiety"),
        "பதற்றம்" to listOf("anxiety", "restlessness"),
        "தோல்" to listOf("skin", "eruption"),
        "மூட்டு" to listOf("joint", "rheumatism"),
        "முதுகு" to listOf("back"),
        "தலைச்சுற்றல்" to listOf("vertigo", "dizziness"),
        "கண்" to listOf("eye", "vision"),
        "காது" to listOf("ear", "hearing"),
        "மூக்கு" to listOf("nose", "coryza"),
        "தொண்டை" to listOf("throat", "tonsil"),
        "மார்பு" to listOf("chest", "respiration"),
        "இதயம்" to listOf("heart", "palpitation"),
        "சிறுநீர்" to listOf("urine", "kidney"),
        "மாதவிடாய்" to listOf("menses", "menstrual")
    )

    private val englishSynonyms = mapOf(
        "migraine" to listOf("migraine", "headache"),
        "cold" to listOf("cold", "coryza"),
        "acidity" to listOf("acidity", "heartburn", "stomach"),
        "insomnia" to listOf("insomnia", "sleeplessness", "sleep"),
        "dizziness" to listOf("dizziness", "vertigo")
    )

    private val englishSymptomTerms = setOf(
        "ache", "acidity", "appetite", "back", "burning", "chest", "chill", "cough", "coughs",
        "digestive", "dizziness", "dizzy", "ear", "fear", "fever", "fevers", "head", "headache", "headaches", "heartburn",
        "heart", "itching", "joint", "migraine", "nausea", "nauseous", "nose", "palpitation", "pain", "pains",
        "rash", "rashes", "sweating", "sweats", "thirst", "throat", "urine", "vertigo", "vomiting", "weakness",
        "sleep", "insomnia", "anxiety", "skin", "stomach", "menses", "ulcer", "ulcers",
        "ulceration", "sore"
    )

    private val nonRepertoryCues = listOf(
        "previous", "similar", "past case", "follow up", "follow-up", "review", "safety",
        "allergy", "inimical", "antidote", "complementary", "duplicate", "clinical note",
        "my notes", "favourite", "favorite", "knowledge", "remedy library", "keynotes",
        "materia medica", "duration of action", "follows well", "remedy reference",
        "remedy details", "tell me about"
    )

    fun isRepertoryRequest(query: String): Boolean {
        val normalized = query.lowercase()
        if (normalized.contains("repertor") || normalized.contains("ரெபர்டரி")) {
            return true
        }
        if (nonRepertoryCues.any { normalized.contains(it) }) {
            return false
        }
        val tokens = tokenize(query).toSet()
        return tokens.any { token -> token in englishSymptomTerms || token in tamilSynonyms }
    }

    fun tokenize(value: String): List<String> = tokenRegex.findAll(value.lowercase())
        .map { it.value }
        .toList()

    fun terms(query: String): List<String> = tokenize(query)
        .filter { it.length >= 2 && it !in stopWords }
        .flatMap { token ->
            tamilSynonyms[token] ?: englishSynonyms[token] ?: listOf(token)
        }
        .filter { term -> term.all { character -> character in 'a'..'z' || character in '0'..'9' } }
        .distinct()
        .take(12)

    fun matchQuery(terms: List<String>): String = terms.joinToString(" OR ") { term ->
        "\"${term.replace("\"", "\"\"")}\""
    }

    fun normalized(value: String): String = tokenize(value).joinToString(" ")
}
