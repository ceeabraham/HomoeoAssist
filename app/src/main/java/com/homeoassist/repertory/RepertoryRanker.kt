package com.homeoassist.repertory

import kotlin.math.ln

object RepertoryRanker {
    fun rank(
        candidates: List<RepertoryCandidate>,
        links: Map<Long, List<RepertoryRemedyLink>>,
        terms: List<String>,
        limit: Int,
        query: String = terms.joinToString(" "),
        excludedTerms: List<String> = emptyList()
    ): RepertorySearchResult {
        if (candidates.isEmpty() || terms.isEmpty() || limit <= 0) {
            return RepertorySearchResult(emptyList(), emptyList())
        }
        val normalizedQuery = RepertoryQuery.normalized(query)
        val normalizedExcludedTerms = excludedTerms.map { it.lowercase() }.filter { it.isNotBlank() }
        val eligibleCandidates = candidates.filter { candidate ->
            normalizedExcludedTerms.none { term ->
                candidate.text.contains(term, ignoreCase = true) ||
                    candidate.section.contains(term, ignoreCase = true) ||
                    candidate.parent.orEmpty().contains(term, ignoreCase = true)
            }
        }
        val scored = eligibleCandidates.map { candidate ->
            val candidateTokens = RepertoryQuery.tokenize(
                listOf(candidate.text, candidate.section, candidate.parent.orEmpty()).joinToString(" ")
            ).toSet()
            val matchedTerms = terms.count { term ->
                candidateTokens.contains(term) || candidate.text.contains(term, ignoreCase = true)
            }
            val exactPhrase = normalizedQuery.isNotEmpty() &&
                RepertoryQuery.normalized(candidate.text).contains(normalizedQuery)
            ScoredCandidate(candidate, matchedTerms, exactPhrase)
        }.filter { it.matchedTerms > 0 }
            .sortedWith(
                compareByDescending<ScoredCandidate> { it.matchedTerms }
                    .thenBy { if (it.exactPhrase) 0 else 1 }
                    .thenBy { it.candidate.rank }
            )
        if (scored.isEmpty()) {
            return RepertorySearchResult(emptyList(), emptyList())
        }
        val selected = scored.take(maxOf(limit * 4, 20))
        val rubrics = selected.associate { scoredCandidate ->
            val candidate = scoredCandidate.candidate
            candidate.id to RepertoryRubric(
                id = candidate.id,
                sourceId = candidate.sourceId,
                sourceTitle = candidate.sourceTitle,
                section = candidate.section,
                parent = candidate.parent,
                text = candidate.text,
                remedies = links[candidate.id].orEmpty()
            )
        }
        val scores = mutableMapOf<String, Double>()
        val sources = mutableMapOf<String, MutableSet<String>>()
        val examples = mutableMapOf<String, MutableList<RepertoryRubric>>()
        for (scoredCandidate in selected) {
            val candidate = scoredCandidate.candidate
            val rubric = rubrics.getValue(candidate.id)
            val coverage = scoredCandidate.matchedTerms.toDouble() / terms.size
            val baseWeight = 0.5 + coverage * 2.0 + if (scoredCandidate.exactPhrase) 1.0 else 0.0
            for (link in links[candidate.id].orEmpty()) {
                val gradeWeight = when (link.grade) {
                    3 -> 1.5
                    2 -> 1.25
                    else -> 1.0
                }
                scores[link.name] = (scores[link.name] ?: 0.0) + baseWeight * gradeWeight
                sources.getOrPut(link.name) { mutableSetOf() }.add(sourceLabel(candidate.sourceId))
                val optionExamples = examples.getOrPut(link.name) { mutableListOf() }
                if (optionExamples.size < 2 && optionExamples.none { it.id == rubric.id }) {
                    optionExamples.add(rubric)
                }
            }
        }
        val options = scores.map { (name, score) ->
            val sourceNames = sources[name].orEmpty().sorted()
            val diversityBonus = ln(sourceNames.size + 1.0)
            RepertoryOption(
                name = name,
                score = score + diversityBonus,
                sources = sourceNames,
                examples = examples[name].orEmpty()
            )
        }.sortedWith(
            compareByDescending<RepertoryOption> { it.score }
                .thenByDescending { it.sources.size }
                .thenBy { it.name }
        ).take(limit)
        return RepertorySearchResult(
            options = options,
            rubrics = selected.take(5).map { rubrics.getValue(it.candidate.id) }
        )
    }

    private fun sourceLabel(sourceId: String): String =
        sourceId.substringBefore('-').replaceFirstChar { it.uppercase() }

    private data class ScoredCandidate(
        val candidate: RepertoryCandidate,
        val matchedTerms: Int,
        val exactPhrase: Boolean
    )
}
