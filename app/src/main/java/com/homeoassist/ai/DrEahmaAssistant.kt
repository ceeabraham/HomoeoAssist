package com.homeoassist.ai

import android.util.Log
import com.homeoassist.data.dao.FollowUpDao
import com.homeoassist.data.dao.PatientDao
import com.homeoassist.data.dao.PrescriptionDao
import com.homeoassist.data.dao.RemedyDao
import com.homeoassist.data.dao.VisitDao
import com.homeoassist.data.entity.RemedyEntity
import com.homeoassist.data.repository.ClinicalToolsRepository
import com.homeoassist.data.repository.RemedySeed
import com.homeoassist.data.entity.VisitEntity
import com.homeoassist.repertory.RepertoryQuery
import com.homeoassist.repertory.RepertoryRepository
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CancellationException

@Singleton
class DrEahmaAssistant @Inject constructor(
    private val classifier: IntentClassifier,
    private val remedyDao: RemedyDao,
    private val patientDao: PatientDao,
    private val visitDao: VisitDao,
    private val prescriptionDao: PrescriptionDao,
    private val followUpDao: FollowUpDao,
    private val clinicalToolsRepository: ClinicalToolsRepository,
    private val repertoryRepository: RepertoryRepository
) {
    suspend fun answer(question: String): String {
        val text = question.trim()
        if (DrEahmaRequestRouter.isSafetyCheckRequest(text)) {
            return safetyCheck(text)
        }
        if (RepertoryQuery.isRepertoryRequest(text)) {
            return repertoryResponse(text)
        }
        val intent = try {
            classifier.classify(text)
        } catch (error: Exception) {
            Log.e(TAG, "Intent classification failed; using offline fallback", error)
            return offlineFallback(text)
        }
        return when (intent) {
            DrEahmaIntent.REMEDY_REFERENCE -> remedyReference(text)
            DrEahmaIntent.FOLLOW_UP -> followUpSuggestion()
            DrEahmaIntent.SAFETY_CHECK -> safetyCheck(text)
            DrEahmaIntent.SIMILAR_CASES -> similarCases(text)
            DrEahmaIntent.CLINICAL_NOTES -> clinicalNotesResponse()
            DrEahmaIntent.FAVOURITES -> favouritesResponse()
            DrEahmaIntent.KNOWLEDGE_SEARCH -> knowledgeSearch(text)
            DrEahmaIntent.GENERAL -> generalOrClinicalResponse(text)
        }
    }

    private suspend fun remedyReference(question: String): String {
        val remedies = try {
            remedyDao.getAllRemedies()
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            Log.w(TAG, "Remedy database unavailable; using bundled reference", error)
            emptyList()
        }
        val remedy = RemedySeed.findWithFallback(question, remedies)
            ?: return withDisclaimer("I could not find that remedy in the offline library. Please enter the remedy name exactly as listed.")
        return withDisclaimer(
            buildString {
                append("${remedy.name} — ${remedy.remedyType}\n")
                if (remedy.aliases.isNotBlank()) append("Aliases: ${remedy.aliases}\n")
                if (remedy.keyNotes.isNotBlank()) append("Keynotes: ${remedy.keyNotes}\n")
                if (remedy.complementary.isNotBlank()) append("Complementary: ${remedy.complementary}\n")
                if (remedy.antidotes.isNotBlank()) append("Antidotes: ${remedy.antidotes}\n")
                if (remedy.inimical.isNotBlank()) append("Inimical: ${remedy.inimical}\n")
                if (remedy.followsWell.isNotBlank()) append("Follows well: ${remedy.followsWell}\n")
                append("Duration of action: ${remedy.durationOfAction}\n")
                if (remedy.miasm.isNotBlank()) append("Miasm: ${remedy.miasm}\n")
                if (remedy.thermals.isNotBlank()) append("Thermals: ${remedy.thermals}")
            }
        )
    }

    private suspend fun followUpSuggestion(): String {
        val visit = visitDao.recentVisits().firstOrNull()
            ?: return withDisclaimer("There is no previous visit to review yet.")
        val prescriptions = prescriptionDao.getPrescriptions(visit.id)
        val followUps = followUpDao.getFollowUps(visit.id)
        return withDisclaimer(
            buildString {
                append("Latest visit: ${formatDate(visit.visitDate)}\n")
                append("Chief complaint: ${visit.chiefComplaint}\n")
                if (prescriptions.isNotEmpty()) {
                    append("Prescription: ")
                    append(prescriptions.joinToString { "${it.remedyName} ${it.potency}" })
                    append("\n")
                }
                if (followUps.isNotEmpty()) {
                    append("Status: ")
                    append(followUps.joinToString { "${it.symptom} — ${it.status}" })
                    append("\n")
                }
                append("Suggested review: ask about improvement, aggravation, sleep, appetite and any new symptoms.")
            }
        )
    }

    private suspend fun safetyCheck(question: String): String {
        val storedRemedies = try {
            remedyDao.getAllRemedies()
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            Log.w(TAG, "Remedy database unavailable; using bundled safety reference", error)
            emptyList()
        }
        val remedies = RemedySeed.withRelationshipReferences(storedRemedies)
        val recentVisit = visitDao.recentVisits().firstOrNull()
        val patient = recentVisit?.let { patientDao.getPatient(it.patientId) }
        val savedPrescriptions = recentVisit?.let { prescriptionDao.getPrescriptions(it.id) }.orEmpty()
        val mentioned = remedies.filter { remedy -> containsRemedy(question, remedy) }
        val items = if (mentioned.isNotEmpty()) {
            mentioned.map { PrescriptionSafetyInput(it.name, "") }
        } else {
            savedPrescriptions.map { PrescriptionSafetyInput(it.remedyName, it.potency, it.timing) }
        }
        if (items.isEmpty()) {
            return withDisclaimer("Enter a remedy or open a visit with prescriptions so I can check duplicates, allergies and configured incompatibilities.")
        }
        val remedyInfo = remedies.map {
            RemedySafetyInfo(it.name, it.inimical, it.antidotes, it.complementary, it.followsWell, it.aliases)
        }
        val alerts = SafetyEngine.check(items, patient?.allergies, remedyInfo)
        val relationships = SafetyEngine.relationshipReferences(items, remedyInfo)
        val summary = if (alerts.isEmpty()) {
            "No duplicate, allergy or configured incompatibility alert was found."
        } else {
            alerts.joinToString(separator = "\n") { "• $it" }
        }
        val relationshipText = if (relationships.isEmpty()) {
            ""
        } else {
            relationships.joinToString(separator = "\n", prefix = "\nConfigured relationships:\n") { "• $it" }
        }
        return withDisclaimer(
            summary + relationshipText +
                "\nConfigured antidote and inimical checks were completed. Verify pregnancy, sensitivity and the full case before prescribing."
        )
    }

    private suspend fun similarCases(question: String): String {
        val keywords = extractKeywords(question)
        if (keywords.isEmpty()) {
            return withDisclaimer("Tell me the symptom or complaint to search previous cases.")
        }
        val matchingVisits = mutableListOf<VisitEntity>()
        for (keyword in keywords) {
            matchingVisits.addAll(visitDao.searchVisits(keyword))
        }
        val visits = matchingVisits.distinctBy { it.id }.take(3)
        if (visits.isEmpty()) {
            return withDisclaimer("No matching previous cases were found on this device.")
        }
        val lines = mutableListOf("Matching previous cases:")
        for (visit in visits) {
            val patient = patientDao.getPatient(visit.patientId)
            val line = StringBuilder()
            line.append("• ${patient?.name ?: "Patient #${visit.patientId}"}: ${visit.chiefComplaint}")
            if (!visit.diagnosis.isNullOrBlank()) line.append("; diagnosis: ${visit.diagnosis}")
            line.append(" (${formatDate(visit.visitDate)})")
            lines.add(line.toString())
        }
        return withDisclaimer(lines.joinToString(separator = "\n"))
    }

    private suspend fun clinicalNotesResponse(): String {
        val notes = clinicalToolsRepository.getAllNotes().take(5)
        if (notes.isEmpty()) return withDisclaimer("No clinical notes saved yet.")
        return withDisclaimer(
            notes.joinToString(separator = "\n") { note -> "• ${note.title}: ${note.content}" }
        )
    }

    private suspend fun favouritesResponse(): String {
        val favourites = clinicalToolsRepository.getAllFavourites()
        if (favourites.isEmpty()) return withDisclaimer("No favourite remedies saved yet.")
        val remedies = remedyDao.getAllRemedies()
        val lines = favourites.map { favourite ->
            val remedy = remedies.firstOrNull { it.name.equals(favourite.remedyName, ignoreCase = true) }
            if (remedy == null) "• ${favourite.remedyName}" else "• ${remedy.name}: ${remedy.keyNotes}"
        }
        return withDisclaimer(lines.joinToString(separator = "\n"))
    }

    private suspend fun knowledgeSearch(question: String): String {
        val keywords = extractKeywords(question)
        if (keywords.isEmpty()) return withDisclaimer("Tell me what you want to search in your notes or remedy library.")
        val notes = clinicalToolsRepository.getAllNotes()
        val remedies = remedyDao.getAllRemedies()
        val noteMatches = notes.filter { note ->
            keywords.any { keyword ->
                note.title.contains(keyword, ignoreCase = true) || note.content.contains(keyword, ignoreCase = true)
            }
        }.take(3)
        val remedyMatches = remedies.filter { remedy ->
            keywords.any { keyword ->
                remedy.name.contains(keyword, ignoreCase = true) || remedy.keyNotes.contains(keyword, ignoreCase = true)
            }
        }.take(3)
        if (noteMatches.isEmpty() && remedyMatches.isEmpty()) {
            return withDisclaimer("No matching notes or remedies found on this device.")
        }
        return withDisclaimer(
            buildString {
                if (noteMatches.isNotEmpty()) {
                    append("Notes:\n")
                    noteMatches.forEach { note -> append("• ${note.title}: ${note.content}\n") }
                }
                if (remedyMatches.isNotEmpty()) {
                    append("Remedies:\n")
                    remedyMatches.forEach { remedy -> append("• ${remedy.name}: ${remedy.keyNotes}\n") }
                }
            }.trim()
        )
    }

    private suspend fun repertoryResponse(question: String): String {
        val result = try {
            repertoryRepository.search(question, limit = 6)
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            Log.e(TAG, "Offline repertory request failed", error)
            throw DrEahmaRequestException(
                "The offline repertory request could not be completed on this device. Your clinical records were not changed. Please try again.",
                error
            )
        }
        if (result.options.isEmpty()) {
            return withDisclaimer("I could not find a matching repertory reference. Describe the symptoms in your own words, such as headache with nausea, cough since two days, or வயிற்று வலி.")
        }
        return withDisclaimer(
            buildString {
                append("Offline repertory reference options:\n")
                result.options.forEachIndexed { index, option ->
                    append("${index + 1}. ${option.name}")
                    if (option.sources.isNotEmpty()) {
                        append(" — ${option.sources.take(2).joinToString(", ")}")
                        if (option.sources.size > 2) append(" +${option.sources.size - 2} more")
                    }
                    append("\n")
                    option.examples.firstOrNull()?.let { rubric ->
                        append("   Match: ${rubric.text} (${rubric.section})\n")
                    }
                }
                if (result.rubrics.isNotEmpty()) {
                    append("\nMatched rubrics for verification:\n")
                    result.rubrics.take(3).forEach { rubric ->
                        append("• ${rubric.text} — ${rubric.sourceTitle}: ${rubric.section}\n")
                    }
                }
                append("Historical repertory/OCR references only; verify the original text and the complete case before prescribing.")
            }.trim()
        )
    }

    private suspend fun offlineFallback(text: String): String = generalOrClinicalResponse(text)

    private suspend fun generalOrClinicalResponse(text: String): String {
        if (RepertoryQuery.isGeneralQuery(text)) {
            return generalResponse()
        }
        val remedy = findRemedy(text, RemedySeed.items)
        if (remedy != null && RepertoryQuery.isClinicalDescription(text)) {
            return remedyReference(text)
        }
        if (RepertoryQuery.isClinicalDescription(text)) {
            return repertoryResponse(text)
        }
        return generalResponse()
    }

    private fun generalResponse() = withDisclaimer(
        "I can search the offline remedy library and multi-repertory symptom index, review the latest follow-up, check prescription safety alerts, find similar previous cases, search clinical notes and favourite remedies."
    )

    private companion object {
        const val TAG = "DrEahmaAssistant"
    }

    private fun findRemedy(question: String, remedies: List<RemedyEntity>): RemedyEntity? =
        RemedySeed.find(question, remedies)

    private fun containsRemedy(question: String, remedy: RemedyEntity): Boolean =
        RemedySeed.contains(question, remedy)

    private fun extractKeywords(question: String): List<String> {
        val stopWords = setOf(
            "the", "with", "for", "show", "find", "search", "previous", "similar", "cases", "case",
            "patient", "what", "tell", "me", "about", "and", "or", "in", "of", "to", "a", "an", "dr", "eahma"
        )
        return TextHasher.tokenize(question)
            .filter { it.length >= 3 && it !in stopWords }
            .distinct()
            .take(4)
    }

    private fun formatDate(timestamp: Long): String =
        SimpleDateFormat("dd MMM yyyy", Locale.US).format(Date(timestamp))

    private fun withDisclaimer(text: String) =
        "$text\n\nDr. Eahma supports reference only; the doctor makes the final clinical decision. Verify remedy relationships with a qualified homeopathic materia medica."
}
