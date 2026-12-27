package com.homeoassist.repertory

object RepertoryQuery {
    data class ParsedTerms(val positive: List<String>, val negated: List<String>)

    private val tokenRegex = Regex("[\\p{L}\\p{M}\\p{N}]+")
    private val negationWords = setOf("without", "no", "not", "never", "minus", "excluding", "exclude")
    private val clauseBoundaries = setOf("but", "however", "instead", "rather", "plus", "with")
    private val tamilNegationMarkers = listOf("யில்லாமல்", "இல்லாமல்", "இல்லை", "வேண்டாம்")

    private val stopWords = setOf(
        "a", "an", "and", "are", "about", "at", "case", "cases", "dr", "eahma",
        "find", "for", "from", "i", "in", "is", "me", "my", "of", "on", "or",
        "patient", "remedies", "remedy", "repertory", "search", "show", "similar",
        "suggest", "suggestion", "tell", "the", "to", "want", "what", "with",
        "am", "can", "could", "day", "days", "do", "does", "feel", "feeling",
        "give", "having", "have", "help", "how", "need", "please", "since",
        "suffer", "suffering", "symptom", "symptoms", "thank", "you", "your",
        "two", "three", "four", "five", "week", "weeks", "month", "months", "year", "years"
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
        "வயிற்றுவலி" to listOf("stomach", "abdomen", "pain"),
        "புண்" to listOf("ulcer", "ulceration"),
        "ஊறல்" to listOf("ulcer", "sore"),
        "வயிற்றுப்போக்கு" to listOf("diarrhea", "stool"),
        "பேதி" to listOf("diarrhea", "stool"),
        "மலச்சிக்கல்" to listOf("constipation", "stool"),
        "தூக்கம்" to listOf("sleep", "insomnia"),
        "பயம்" to listOf("fear", "anxiety"),
        "பதற்றம்" to listOf("anxiety", "restlessness"),
        "தோல்" to listOf("skin", "eruption"),
        "மூட்டு" to listOf("joint", "rheumatism"),
        "கழுத்து" to listOf("neck", "cervical"),
        "கழுத்துவலி" to listOf("neck", "cervical", "pain"),
        "முதுகு" to listOf("back"),
        "தலைச்சுற்றல்" to listOf("vertigo", "dizziness"),
        "கண்" to listOf("eye", "vision"),
        "காது" to listOf("ear", "hearing"),
        "மூக்கு" to listOf("nose", "coryza"),
        "தொண்டை" to listOf("throat", "tonsil"),
        "தொண்டைவலி" to listOf("throat", "tonsil", "pain"),
        "மார்பு" to listOf("chest", "respiration"),
        "இதயம்" to listOf("heart", "palpitation"),
        "சிறுநீர்" to listOf("urine", "kidney"),
        "மாதவிடாய்" to listOf("menses", "menstrual"),
        "தலை" to listOf("head"),
        "ஜுரம்" to listOf("fever"),
        "வாந்தி" to listOf("vomiting"),
        "குமட்டல்" to listOf("nausea"),
        "அஜீரணம்" to listOf("indigestion", "digestive"),
        "அமிலம்" to listOf("acidity"),
        "நெஞ்செரிச்சல்" to listOf("heartburn", "acidity"),
        "பசி" to listOf("appetite"),
        "பசியின்மை" to listOf("appetite", "anorexia"),
        "தடிப்பு" to listOf("rash", "eruption"),
        "வீக்கம்" to listOf("swelling"),
        "கட்டி" to listOf("lump"),
        "லிப்போமா" to listOf("lipoma"),
        "காயம்" to listOf("wound", "injury"),
        "மயக்கம்" to listOf("fainting", "syncope"),
        "மூட்டுவலி" to listOf("joint", "rheumatism", "pain"),
        "முதுகுவலி" to listOf("back", "pain"),
        "மார்புவலி" to listOf("chest", "respiration", "pain"),
        "காதுவலி" to listOf("ear", "hearing", "pain"),
        "கண்வலி" to listOf("eye", "vision", "pain"),
        "மூக்கடைப்பு" to listOf("nose", "coryza"),
        "நீர்க்கடுப்பு" to listOf("urine", "kidney", "burning"),
        "சிறுநீர்க்கடுப்பு" to listOf("urine", "kidney", "burning", "dysuria"),
        "மாதவிடாய்வலி" to listOf("menses", "menstrual", "pain"),
        "தூக்கமின்மை" to listOf("sleep", "insomnia"),
        "தாகம்" to listOf("thirst"),
        "வியர்வை" to listOf("sweating"),
        "நடுக்கம்" to listOf("trembling"),
        "வலிப்பு" to listOf("convulsion", "seizure"),
        "பலவீனம்" to listOf("weakness"),
        "கோபம்" to listOf("anger", "irritability"),
        "உடல்" to listOf("body"),
        "உடல்வலி" to listOf("body", "pain"),
        "தசை" to listOf("muscle"),
        "தசைவலி" to listOf("muscle", "pain"),
        "எலும்பு" to listOf("bone"),
        "எலும்புவலி" to listOf("bone", "pain"),
        "நரம்பு" to listOf("nerve"),
        "நரம்புவலி" to listOf("nerve", "pain"),
    )

    private val tamilPhraseKeys = tamilSynonyms.keys.sortedByDescending { it.length }

    private val tokenAliases = mapOf(
        "headaches" to "headache",
        "coughs" to "cough",
        "fevers" to "fever",
        "pains" to "pain",
        "ulcers" to "ulcer",
        "rashes" to "rash",
        "nauseous" to "nausea",
        "diarrhoea" to "diarrhea",
        "backache" to "back",
        "pyrexia" to "fever",
        "coughing" to "cough",
        "aching" to "pain",
        "vomit" to "vomiting",
        "emesis" to "vomiting",
        "pruritus" to "itching",
        "anxious" to "anxiety",
        "ulceration" to "ulcer",
        "arthritis" to "joint",
        "gastric" to "stomach"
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

    private val routableEnglishTerms = englishSymptomTerms +
        tamilSynonyms.values.flatten() +
        englishSynonyms.keys

    private val nonRepertoryCues = listOf(
        "previous", "similar", "past case", "follow up", "follow-up", "review", "safety",
        "allergy", "inimical", "antidote", "complementary", "duplicate", "clinical note",
        "my notes", "favourite", "favorite", "knowledge", "remedy library", "keynotes",
        "materia medica", "duration of action", "follows well", "remedy reference",
        "remedy details", "tell me about"
    )

    private val generalQueries = setOf(
        "hello", "hi", "hey", "namaste", "thank you", "thanks", "good morning", "good evening",
        "what can you do", "who are you", "how can i use this app", "how does this work",
        "what features are available", "help please"
    )

    private val generalPhraseCues = listOf(
        "what can you do", "who are you", "how can i use", "how does this work",
        "what features", "help me", "i need help", "i have a question"
    )

    private val clinicalLanguageMarkers = setOf(
        "have", "having", "suffer", "suffering", "since", "feel", "feeling",
        "symptom", "symptoms", "complaint", "complaints", "pain", "ache"
    )

    fun isGeneralQuery(query: String): Boolean {
        val normalized = query.lowercase().trim()
        return normalized in generalQueries || generalPhraseCues.any { normalized.contains(it) }
    }

    fun isClinicalDescription(query: String): Boolean {
        if (isGeneralQuery(query) || nonRepertoryCues.any { query.lowercase().contains(it) }) {
            return false
        }
        if (isRepertoryRequest(query)) {
            return true
        }
        val contentTokens = tokenize(query)
            .filter { it.length >= 2 && it !in stopWords }
            .toSet()
        if (contentTokens.size != 1) {
            return false
        }
        val normalized = query.lowercase().trim()
        val isQuestion = normalized.startsWith("what ") || normalized.startsWith("how ") ||
            normalized.startsWith("why ") || normalized.contains("?")
        return !isQuestion
    }

    fun isRepertoryRequest(query: String): Boolean {
        val normalized = query.lowercase().trim()
        if (normalized.contains("repertor") || normalized.contains("ரெபர்டரி")) {
            return true
        }
        if (isGeneralQuery(query)) {
            return false
        }
        if (nonRepertoryCues.any { normalized.contains(it) }) {
            return false
        }
        val tokens = tokenize(query).toSet()
        if (tokens.any { token -> token in routableEnglishTerms || token in tokenAliases } || hasTamilSymptom(query)) {
            return true
        }
        val hasClinicalLanguage = tokens.any { it in clinicalLanguageMarkers }
        val hasContent = tokens.any { it !in stopWords && it !in clinicalLanguageMarkers }
        return hasClinicalLanguage && hasContent
    }

    private fun hasTamilSymptom(query: String): Boolean = tokenize(query).any { token ->
        token.any { it.code in 0x0B80..0x0BFF } &&
            (tamilSynonyms[token] != null || tamilCompoundTerms(token).isNotEmpty())
    }

    fun tokenize(value: String): List<String> = tokenRegex.findAll(value.lowercase())
        .map { it.value }
        .toList()

    fun parse(query: String): ParsedTerms {
        val positive = mutableListOf<String>()
        val negated = mutableListOf<String>()
        var excluding = false
        tokenize(query).forEach { token ->
            val tamilNegated = tamilNegationParts(token)
            when {
                token in negationWords -> excluding = true
                token in clauseBoundaries -> excluding = false
                tamilNegated != null -> negated += tamilNegated
                token.length < 2 || token in stopWords -> Unit
                else -> {
                    val mapped = termsForToken(tokenAliases[token] ?: token)
                        .filter { term -> term.all { character -> character in 'a'..'z' || character in '0'..'9' } }
                    if (excluding) negated += mapped else positive += mapped
                }
            }
        }
        return ParsedTerms(positive.distinct().take(12), negated.distinct().take(12))
    }

    fun terms(query: String): List<String> = parse(query).positive

    private fun tamilNegationParts(token: String): List<String>? {
        if (token.none { it.code in 0x0B80..0x0BFF }) return null
        val normalized = token.filter { it.code in 0x0B80..0x0BFF }
        val marker = tamilNegationMarkers.firstOrNull { normalized.contains(it) } ?: return null
        val before = normalized.substring(0, normalized.indexOf(marker))
        if (before.isEmpty()) return null
        return tamilCompoundTerms(before).distinct()
    }

    private fun termsForToken(token: String): List<String> {
        tamilSynonyms[token]?.let { return it }
        englishSynonyms[token]?.let { return it }
        val compoundTerms = tamilCompoundTerms(token)
        return if (compoundTerms.isNotEmpty()) compoundTerms else listOf(token)
    }

    private fun tamilCompoundTerms(token: String): List<String> {
        if (token.none { it.code in 0x0B80..0x0BFF }) return emptyList()
        val normalized = token.filter { it.code in 0x0B80..0x0BFF }
        val result = mutableListOf<String>()
        var index = 0
        while (index < normalized.length) {
            val phrase = tamilPhraseKeys.firstOrNull { normalized.startsWith(it, index) }
            if (phrase == null) {
                index += 1
            } else {
                result += tamilSynonyms.getValue(phrase)
                index += phrase.length
            }
        }
        return result.distinct()
    }

    fun matchQuery(terms: List<String>): String = terms.joinToString(" OR ") { term ->
        "\"${term.replace("\"", "\"\"")}\""
    }

    fun normalized(value: String): String = tokenize(value).joinToString(" ")
}
