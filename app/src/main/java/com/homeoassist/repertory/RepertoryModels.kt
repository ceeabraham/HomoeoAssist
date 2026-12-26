package com.homeoassist.repertory

data class RepertorySource(
    val id: String,
    val title: String,
    val author: String?,
    val year: Int?,
    val quality: String?,
    val qualityNote: String?,
    val sourceUrl: String,
    val rubricCount: Int,
    val remedyLinkCount: Int
)

data class RepertoryRemedyLink(
    val name: String,
    val grade: Int?
)

data class RepertoryRubric(
    val id: Long,
    val sourceId: String,
    val sourceTitle: String,
    val section: String,
    val parent: String?,
    val text: String,
    val remedies: List<RepertoryRemedyLink>
)

data class RepertoryCandidate(
    val id: Long,
    val sourceId: String,
    val sourceTitle: String,
    val section: String,
    val parent: String?,
    val text: String,
    val rank: Double
)

data class RepertoryOption(
    val name: String,
    val score: Double,
    val sources: List<String>,
    val examples: List<RepertoryRubric>
)

data class RepertorySearchResult(
    val options: List<RepertoryOption>,
    val rubrics: List<RepertoryRubric>
)
