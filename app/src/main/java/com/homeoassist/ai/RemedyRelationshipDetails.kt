package com.homeoassist.ai

import com.homeoassist.data.entity.RemedyEntity

object RemedyRelationshipDetails {
    fun format(question: String, remedy: RemedyEntity): String {
        val normalized = question.lowercase()
        val lines = mutableListOf<String>()
        if (normalized.contains("antidote")) {
            lines += "Antidotes: ${remedy.antidotes.ifBlank { "Not configured in the offline reference" }}"
        }
        if (normalized.contains("inimical")) {
            lines += "Inimical: ${remedy.inimical.ifBlank { "Not configured in the offline reference" }}"
        }
        if (normalized.contains("complementary")) {
            lines += "Complementary: ${remedy.complementary.ifBlank { "Not configured in the offline reference" }}"
        }
        if (normalized.contains("follows well")) {
            lines += "Follows well: ${remedy.followsWell.ifBlank { "Not configured in the offline reference" }}"
        }
        if (lines.isEmpty()) return ""
        return buildString {
            append("• ${remedy.name}")
            lines.forEach { line -> append("\n  • $line") }
        }.trim()
    }
}
