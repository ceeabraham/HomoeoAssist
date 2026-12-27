package com.homeoassist.data.repository

import com.homeoassist.data.entity.RemedyEntity

object RemedySeed {
    val items = listOf(
        r(
            "Sulphur", aliases = "S, Sulp", keyNotes = "Itching, burning and heat; traditional keynotes include restlessness and worse from heat.",
            complementary = "Calc Carbonicum", antidotes = "Camphor, Coffee", inimical = "Camphor",
            followsWell = "Calc Carbonicum, Lycopodium", duration = "Long", miasm = "Psoric, Sycotic, Syphilitic", thermals = "Hot"
        ),
        r(
            "Nat Mur", aliases = "Natr M", keyNotes = "Tearful and reserved; traditional keynotes include grief and salt craving.",
            complementary = "Calc Carbonicum, Sulphur", antidotes = "Arsenicum Album, Camphor", inimical = "Camphor",
            followsWell = "Sulphur, Lycopodium", duration = "Long", miasm = "Psoric, Sycotic", thermals = "Cold"
        ),
        r(
            "Pulsatilla", aliases = "Puls", keyNotes = "Changeable symptoms; traditional keynotes include weepiness and desire for consolation.",
            complementary = "Nat Mur, Calc Carbonicum", antidotes = "Camphor, Coffee", inimical = "Camphor",
            followsWell = "Nat Mur", duration = "Short", miasm = "Sycotic", thermals = "Chilly"
        ),
        r(
            "Lycopodium", aliases = "Lyc, Lyco", keyNotes = "Right-sided complaints; traditional keynotes include digestion and worse in the afternoon.",
            complementary = "Sulphur, Calc Carbonicum", antidotes = "Arsenicum Album, Camphor", inimical = "Camphor",
            followsWell = "Sulphur", duration = "Long", miasm = "Psoric, Sycotic, Syphilitic", thermals = "Hot"
        ),
        r(
            "Calc Fluor", aliases = "Calc F", remedyType = "Biochemic", keyNotes = "Traditional keynotes include loss of elasticity and joint or dental complaints.",
            complementary = "Calc Carbonicum, Silicea", antidotes = "Camphor", followsWell = "Calc Carbonicum",
            duration = "Long", miasm = "Psoric, Sycotic", thermals = "Cold"
        ),
        r(
            "Calc Carbonicum", aliases = "Calc C", keyNotes = "Traditional keynotes include sensitivity to cold and susceptibility to colds.",
            complementary = "Sulphur, Calc Fluor", antidotes = "Arsenicum Album, Camphor", inimical = "Camphor",
            followsWell = "Sulphur", duration = "Long", miasm = "Psoric, Sycotic, Tubercular", thermals = "Chilly"
        ),
        r(
            "Nux Vomica", aliases = "Nux v", keyNotes = "Traditional keynotes include irritability and digestive complaints after rich food or stimulants.",
            complementary = "Sulphur", antidotes = "Camphor, Coffee", inimical = "Camphor",
            followsWell = "Sulphur", duration = "Short", miasm = "Psoric, Sycotic", thermals = "Chilly"
        ),
        r(
            "Belladonna", aliases = "Bell", keyNotes = "Traditional keynotes include sudden high fever and throbbing pain.",
            complementary = "Aconitum, Ferrum Phosphoricum", antidotes = "Camphor, Coffee", inimical = "Camphor",
            followsWell = "Aconitum", duration = "Short", miasm = "Psoric", thermals = "Hot"
        ),
        r(
            "Bryonia", aliases = "Bry", keyNotes = "Traditional keynotes include worse from motion and desire for rest.",
            complementary = "Rhus Tox, Belladonna", antidotes = "Camphor, Coffee", inimical = "Camphor",
            followsWell = "Rhus Tox", duration = "Medium", miasm = "Psoric, Sycotic", thermals = "Hot"
        ),
        r(
            "Rhus Tox", aliases = "Rhus t, Rhus", keyNotes = "Traditional keynotes include better from gentle motion and worse from rest.",
            complementary = "Bryonia, Belladonna", antidotes = "Camphor, Coffee", inimical = "Camphor",
            followsWell = "Bryonia", duration = "Medium", miasm = "Psoric, Sycotic", thermals = "Chilly"
        ),
        r(
            "Arnica", aliases = "Arn", keyNotes = "Traditional keynotes include bruising and soreness as after a fall.",
            complementary = "Ledum, Hypericum", antidotes = "Camphor, Coffee", inimical = "Camphor",
            followsWell = "Ledum", duration = "Short", miasm = "Psoric", thermals = "Cold"
        ),
        r(
            "Calendula", aliases = "Cal", remedyType = "External Application", keyNotes = "External application reference; verify concentration and use with a qualified practitioner.",
            complementary = "Hypericum, Arnica", followsWell = "Arnica", duration = "Short", miasm = "Psoric", thermals = "Cold"
        ),
        r(
            "Kali Sulph", aliases = "Kali S", remedyType = "Biochemic", keyNotes = "Biochemic reference; verify potency and use with a qualified practitioner.",
            complementary = "Nat Phos, Calc Fluor", followsWell = "Nat Phos", duration = "Medium", miasm = "Psoric, Sycotic", thermals = "Hot"
        ),
        r(
            "Nat Phos", aliases = "Nat P", remedyType = "Biochemic", keyNotes = "Biochemic reference; verify potency and use with a qualified practitioner.",
            complementary = "Kali Sulph, Calc Fluor", followsWell = "Kali Sulph", duration = "Medium", miasm = "Psoric, Sycotic", thermals = "Cold"
        ),
        r(
            "Medorrhinum", aliases = "Med", remedyType = "Nosode", keyNotes = "Nosode reference; use only under qualified homeopathic supervision.",
            complementary = "Sulphur, Thuja", antidotes = "Camphor", inimical = "Camphor",
            followsWell = "Sulphur", duration = "Long", miasm = "Syphilitic, Tubercular", thermals = "Hot"
        ),
        r(
            "Aconitum", aliases = "Acon, Aconite, Aconitum napellus", keyNotes = "Traditional keynotes include sudden fear and acute fever after exposure to cold dry wind.",
            complementary = "Belladonna", antidotes = "Camphor, Coffee", followsWell = "Belladonna", duration = "Short", miasm = "Psoric", thermals = "Hot"
        ),
        r(
            "Ferrum Phosphoricum", aliases = "Ferr P", keyNotes = "Traditional keynotes include mild fever and early inflammatory complaints.",
            complementary = "Belladonna, Kali Sulph", followsWell = "Belladonna", duration = "Medium", miasm = "Psoric", thermals = "Hot"
        ),
        r(
            "Silicea", aliases = "Sil", keyNotes = "Traditional keynotes include sensitivity to cold and complaints of the skin, nails and bones.",
            complementary = "Calc Carbonicum, Calc Fluor", antidotes = "Camphor", followsWell = "Calc Carbonicum", duration = "Long", miasm = "Psoric, Sycotic, Tubercular", thermals = "Chilly"
        ),
        r(
            "Thuja", aliases = "Thu", keyNotes = "Traditional keynotes include warts and complaints related to vaccination or suppressive treatments.",
            complementary = "Medorrhinum, Sulphur", antidotes = "Camphor", followsWell = "Medorrhinum", duration = "Long", miasm = "Sycotic", thermals = "Hot"
        ),
        r(
            "Ledum", aliases = "Led", keyNotes = "Traditional keynotes include puncture wounds and complaints better from cold applications.",
            complementary = "Arnica, Hypericum", antidotes = "Camphor", followsWell = "Arnica", duration = "Short", miasm = "Psoric, Syphilitic", thermals = "Cold"
        ),
        r(
            "Hypericum", aliases = "Hyper", keyNotes = "Traditional keynotes include nerve injury and sharp shooting pains.",
            complementary = "Arnica, Ledum", antidotes = "Camphor", followsWell = "Arnica", duration = "Short", miasm = "Psoric", thermals = "Hot"
        ),
        r(
            "Arsenicum Album", aliases = "Ars", keyNotes = "Traditional keynotes include restlessness, burning and worse after midnight.",
            complementary = "Nat Mur, Sulphur", antidotes = "Camphor, Coffee", followsWell = "Nat Mur", duration = "Medium", miasm = "Psoric, Sycotic", thermals = "Chilly"
        ),
        r(
            "Chamomilla", aliases = "Cham", keyNotes = "Traditional keynotes include irritability and complaints of teething children.",
            complementary = "Pulsatilla, Coffea", antidotes = "Camphor, Coffee", followsWell = "Pulsatilla", duration = "Short", miasm = "Psoric", thermals = "Hot"
        ),
        r(
            "Ignatia", aliases = "Ign", keyNotes = "Traditional keynotes include grief and complaints after emotional shock.",
            complementary = "Nat Mur, Pulsatilla", antidotes = "Camphor, Coffee", followsWell = "Nat Mur", duration = "Medium", miasm = "Psoric", thermals = "Chilly"
        ),
        r(
            "Phosphorus", aliases = "Phos", keyNotes = "Traditional keynotes include bleeding tendency and complaints better from cold drinks.",
            complementary = "Calc Carbonicum, Sulphur", antidotes = "Camphor, Coffee", followsWell = "Calc Carbonicum", duration = "Medium", miasm = "Psoric, Tubercular", thermals = "Hot"
        ),
        r(
            "Equisetum Q", remedyType = "Mother Tincture", keyNotes = "Mother tincture reference; verify dose, drops and temperature with a qualified practitioner.",
            complementary = "Berberis Q", followsWell = "Berberis Q", duration = "Short", miasm = "Psoric", thermals = "Hot"
        ),
        r(
            "Berberis Q", remedyType = "Mother Tincture", keyNotes = "Mother tincture reference; verify dose, drops and temperature with a qualified practitioner.",
            complementary = "Equisetum Q", followsWell = "Equisetum Q", duration = "Short", miasm = "Psoric, Sycotic", thermals = "Hot"
        ),
        r(
            "Phytolacca Q", remedyType = "Mother Tincture", keyNotes = "Mother tincture reference; verify dose, drops and temperature with a qualified practitioner.",
            complementary = "Berberis Q", followsWell = "Berberis Q", duration = "Short", miasm = "Sycotic", thermals = "Hot"
        )
    )

    private val nonWordRegex = Regex("[^\\p{L}\\p{M}\\p{N}]+")
    private val whitespaceRegex = Regex("\\s+")
    private val tamilRemedyAliases = mapOf(
        "belladonna" to listOf("பெல்", "பெண்", "பெல்லடோனா", "பெல்லடொன்னா"),
        "rhus tox" to listOf("ரஸ்", "ரஷ்", "ரஸ் டாக்", "ரஷ் டாக்"),
        "sulphur" to listOf("சல்பர்", "சல்ப்", "ஸல்பர்"),
        "bryonia" to listOf("பிரையோனியா", "பிரயோனியா")
    )
    private val remedyContextCues = listOf(
        "antidote", "inimical", "complementary", "follows well", "blend", "mix", "combine",
        "interaction", "remedy", "medicine", "மருந்து", "கலக்க", "சேர்க்க", "இணைக்க"
    )

    fun find(question: String, remedies: List<RemedyEntity>): RemedyEntity? =
        findAll(question, remedies).firstOrNull()

    fun findAll(question: String, remedies: List<RemedyEntity>): List<RemedyEntity> {
        val exact = remedies.filter { contains(question, it) }
        val abbreviated = remedies.filter { remedy ->
            remedy !in exact && hasUniquePrefix(question, remedy, remedies)
        }
        return (exact + abbreviated).distinctBy { it.name.lowercase() }
    }

    fun contains(question: String, remedy: RemedyEntity): Boolean {
        val normalizedQuestion = " ${normalize(question)} "
        val exactMatch = (listOf(remedy.name) + remedy.aliases.split(','))
            .map { normalize(it) }
            .filter { it.isNotBlank() }
            .any { name -> normalizedQuestion.contains(" $name ") }
        if (exactMatch) return true
        if (remedyContextCues.none { normalizedQuestion.contains(it) }) return false
        return tamilRemedyAliases[remedy.name.lowercase()].orEmpty().any { alias ->
            normalizedQuestion.contains(" ${normalize(alias)} ")
        }
    }

    private fun hasUniquePrefix(question: String, remedy: RemedyEntity, remedies: List<RemedyEntity>): Boolean {
        val tokens = normalize(question).split(' ').filter { it.length >= 3 }
        val candidates = remedies.distinctBy { it.name.lowercase() }
        return tokens.any { token ->
            val matches = candidates.filter { matchesPrefix(it, token) }
            matches.size == 1 && matches.first().name.equals(remedy.name, ignoreCase = true)
        }
    }

    private fun matchesPrefix(remedy: RemedyEntity, token: String): Boolean =
        (listOf(remedy.name) + remedy.aliases.split(','))
            .map { normalize(it) }
            .flatMap { it.split(' ') }
            .any { it.startsWith(token) }

    fun withRelationshipReferences(primary: List<RemedyEntity>): List<RemedyEntity> {
        val referenced = items.flatMap { remedy ->
            listOf(remedy.inimical, remedy.antidotes, remedy.complementary, remedy.followsWell)
                .flatMap { it.split(',', ';') }
                .map { it.trim() }
                .filter { it.isNotBlank() }
                .map { RemedyEntity(name = it) }
        }
        val merged = linkedMapOf<String, RemedyEntity>()
        (primary + items + referenced).forEach { remedy ->
            val key = remedy.name.lowercase()
            val existing = merged[key]
            merged[key] = if (existing == null) remedy else existing.copy(
                aliases = existing.aliases.ifBlank { remedy.aliases },
                complementary = existing.complementary.ifBlank { remedy.complementary },
                antidotes = existing.antidotes.ifBlank { remedy.antidotes },
                inimical = existing.inimical.ifBlank { remedy.inimical },
                followsWell = existing.followsWell.ifBlank { remedy.followsWell }
            )
        }
        return merged.values.toList()
    }

    fun findWithFallback(question: String, primary: List<RemedyEntity>): RemedyEntity? =
        find(question, primary) ?: find(question, items)

    private fun normalize(value: String): String =
        value.lowercase().replace(nonWordRegex, " ").trim().replace(whitespaceRegex, " ")

    private fun r(
        name: String,
        aliases: String = "",
        remedyType: String = "Single Remedy",
        keyNotes: String = "",
        complementary: String = "",
        antidotes: String = "",
        inimical: String = "",
        followsWell: String = "",
        duration: String = "Medium",
        miasm: String = "",
        thermals: String = ""
    ) = RemedyEntity(
        name = name,
        aliases = aliases,
        remedyType = remedyType,
        keyNotes = keyNotes,
        complementary = complementary,
        antidotes = antidotes,
        inimical = inimical,
        followsWell = followsWell,
        durationOfAction = duration,
        miasm = miasm,
        thermals = thermals
    )
}
