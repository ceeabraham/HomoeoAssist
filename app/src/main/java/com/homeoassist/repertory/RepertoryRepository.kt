package com.homeoassist.repertory

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.io.InputStream
import java.util.zip.GZIPInputStream
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Singleton
class RepertoryRepository @Inject constructor(@ApplicationContext context: Context) {
    private val appContext = context.applicationContext
    private val lock = Any()
    private var database: SQLiteDatabase? = null
    private var cachedSources: List<RepertorySource>? = null

    @Volatile
    private var fts5Available = true

    suspend fun sources(): List<RepertorySource> = withContext(Dispatchers.IO) {
        val db = database()
        cachedSources ?: loadSources(db).also { cachedSources = it }
    }

    suspend fun search(query: String, limit: Int = 8): RepertorySearchResult = withContext(Dispatchers.IO) {
        val parsed = RepertoryQuery.parse(query)
        val terms = parsed.positive
        if (terms.isEmpty()) {
            return@withContext RepertorySearchResult(emptyList(), emptyList())
        }
        val db = database()
        val sourceList = cachedSources ?: loadSources(db).also { cachedSources = it }
        val matchQuery = RepertoryQuery.matchQuery(terms)
        val matches = sourceList.flatMap { source ->
            val broadMatches = loadCandidates(db, matchQuery, source.id, CANDIDATES_PER_SOURCE, terms)
            val specificMatches = terms.take(MAX_SPECIFIC_TERMS).flatMap { term ->
                loadCandidates(
                    db,
                    RepertoryQuery.matchQuery(listOf(term)),
                    source.id,
                    SPECIFIC_CANDIDATES_PER_TERM,
                    listOf(term)
                )
            }
            (broadMatches + specificMatches).distinctBy { it.id }
        }
        val candidates = if (matches.isEmpty()) {
            loadFallbackCandidates(db, sourceList, terms)
        } else {
            matches
        }
        val links = loadLinks(db, candidates.map { it.id })
        RepertoryRanker.rank(candidates, links, terms, limit.coerceAtLeast(1), query, parsed.negated)
    }

    private fun database(): SQLiteDatabase = synchronized(lock) {
        database ?: openDatabase().also { database = it }
    }

    private fun openDatabase(): SQLiteDatabase {
        val directory = appContext.getDir(DATABASE_DIRECTORY, Context.MODE_PRIVATE)
        val databaseFile = File(directory, DATABASE_FILE_NAME)
        val fingerprintFile = File(directory, "${databaseFile.name}.sha256")
        val assetFingerprint = openDatabaseAsset().use { RepertoryFingerprint.of(it) }
        val cachedFingerprint = if (fingerprintFile.exists()) fingerprintFile.readText().trim() else null
        if (!databaseFile.exists() || databaseFile.length() == 0L || cachedFingerprint != assetFingerprint) {
            if (databaseFile.exists() && !databaseFile.delete()) {
                throw IllegalStateException("The outdated offline repertory cache could not be replaced")
            }
            installDatabase(databaseFile)
            fingerprintFile.writeText(assetFingerprint)
        }
        return try {
            SQLiteDatabase.openDatabase(
                databaseFile.absolutePath,
                null,
                SQLiteDatabase.OPEN_READONLY
            )
        } catch (error: Exception) {
            throw IllegalStateException("The offline repertory database could not be opened", error)
        }
    }

    private fun installDatabase(databaseFile: File) {
        val temporaryFile = File(databaseFile.parentFile, "${databaseFile.name}.tmp")
        try {
            openDatabaseAsset().use { input ->
                temporaryFile.outputStream().use { output -> input.copyTo(output) }
            }
            if (temporaryFile.length() == 0L) {
                throw IllegalStateException("The offline repertory asset was empty")
            }
            if (!temporaryFile.renameTo(databaseFile)) {
                throw IllegalStateException("The offline repertory database could not be installed")
            }
        } catch (error: Exception) {
            throw IllegalStateException("The offline repertory database could not be installed", error)
        } finally {
            if (temporaryFile.exists()) {
                temporaryFile.delete()
            }
        }
    }

    private fun openDatabaseAsset(): InputStream {
        var lastError: Exception? = null
        for (assetName in DATABASE_ASSET_CANDIDATES) {
            val stream = try {
                appContext.assets.open(assetName).buffered()
            } catch (error: Exception) {
                lastError = error
                continue
            }
            try {
                stream.mark(2)
                val first = stream.read()
                val second = stream.read()
                stream.reset()
                return if (first == 0x1f && second == 0x8b) {
                    GZIPInputStream(stream)
                } else {
                    stream
                }
            } catch (error: Exception) {
                runCatching { stream.close() }
                throw IllegalStateException("The offline repertory asset $assetName could not be read", error)
            }
        }
        throw IllegalStateException("No compatible offline repertory asset was found", lastError)
    }

    private fun loadSources(db: SQLiteDatabase): List<RepertorySource> {
        val result = mutableListOf<RepertorySource>()
        db.rawQuery(
            "SELECT id, title, author, year, quality, quality_note, source_url, rubric_count, remedy_link_count FROM sources ORDER BY title",
            null
        ).use { cursor ->
            while (cursor.moveToNext()) {
                result.add(
                    RepertorySource(
                        id = cursor.getString(cursor.getColumnIndexOrThrow("id")),
                        title = cursor.getString(cursor.getColumnIndexOrThrow("title")),
                        author = cursor.getStringOrNull("author"),
                        year = cursor.getIntOrNull("year"),
                        quality = cursor.getStringOrNull("quality"),
                        qualityNote = cursor.getStringOrNull("quality_note"),
                        sourceUrl = cursor.getString(cursor.getColumnIndexOrThrow("source_url")),
                        rubricCount = cursor.getInt(cursor.getColumnIndexOrThrow("rubric_count")),
                        remedyLinkCount = cursor.getInt(cursor.getColumnIndexOrThrow("remedy_link_count"))
                    )
                )
            }
        }
        return result
    }

    private fun loadFallbackCandidates(
        db: SQLiteDatabase,
        sources: List<RepertorySource>,
        terms: List<String>
    ): List<RepertoryCandidate> = sources.flatMap { source ->
        terms.take(MAX_SPECIFIC_TERMS).flatMap { term ->
            val candidates = loadCandidates(
                db,
                "$term*",
                source.id,
                SPECIFIC_CANDIDATES_PER_TERM,
                listOf(term)
            )
            val likeCandidates = if (fts5Available) {
                loadLikeCandidates(db, listOf(term), source.id, SPECIFIC_CANDIDATES_PER_TERM)
            } else {
                emptyList()
            }
            candidates + likeCandidates
        }
    }.distinctBy { it.id }

    private fun loadCandidates(
        db: SQLiteDatabase,
        matchQuery: String,
        sourceId: String,
        limit: Int,
        fallbackTerms: List<String>
    ): List<RepertoryCandidate> {
        if (!fts5Available) {
            return loadLikeCandidates(db, fallbackTerms, sourceId, limit)
        }
        return try {
            readCandidates(
                db,
                """
                SELECT r.id, r.source_id, s.title AS source_title, r.section, r.parent, r.text, f.rank
                FROM rubrics_fts f
                JOIN rubrics r ON r.id = f.rowid
                JOIN sources s ON s.id = r.source_id
                WHERE rubrics_fts MATCH ? AND r.source_id = ?
                ORDER BY rank
                LIMIT ?
                """.trimIndent(),
                arrayOf(matchQuery, sourceId, limit.toString())
            )
        } catch (error: Exception) {
            if (!isFts5Unavailable(error)) throw error
            fts5Available = false
            loadLikeCandidates(db, fallbackTerms, sourceId, limit)
        }
    }

    private fun isFts5Unavailable(error: Throwable): Boolean {
        val seen = mutableSetOf<Throwable>()
        var current: Throwable? = error
        while (current != null) {
            if (!seen.add(current)) break
            if (current.message?.contains("no such module: fts5", ignoreCase = true) == true) return true
            current = current.cause
        }
        return false
    }

    private fun loadLikeCandidates(
        db: SQLiteDatabase,
        terms: List<String>,
        sourceId: String,
        limit: Int
    ): List<RepertoryCandidate> {
        val uniqueTerms = terms.filter { it.isNotBlank() }.distinct()
        if (uniqueTerms.isEmpty()) return emptyList()
        val conditions = uniqueTerms.joinToString(" OR ") {
            "(r.text LIKE ? OR r.section LIKE ? OR r.parent LIKE ?)"
        }
        val args = mutableListOf(sourceId)
        uniqueTerms.forEach { term ->
            val pattern = "%$term%"
            args.add(pattern)
            args.add(pattern)
            args.add(pattern)
        }
        args.add(limit.toString())
        return readCandidates(
            db,
            """
            SELECT r.id, r.source_id, s.title AS source_title, r.section, r.parent, r.text, 0.0 AS rank
            FROM rubrics r
            JOIN sources s ON s.id = r.source_id
            WHERE r.source_id = ? AND ($conditions)
            ORDER BY r.id
            LIMIT ?
            """.trimIndent(),
            args.toTypedArray()
        )
    }

    private fun readCandidates(
        db: SQLiteDatabase,
        query: String,
        args: Array<String>
    ): List<RepertoryCandidate> {
        val result = mutableListOf<RepertoryCandidate>()
        db.rawQuery(query, args).use { cursor ->
            while (cursor.moveToNext()) {
                result.add(
                    RepertoryCandidate(
                        id = cursor.getLong(cursor.getColumnIndexOrThrow("id")),
                        sourceId = cursor.getString(cursor.getColumnIndexOrThrow("source_id")),
                        sourceTitle = cursor.getString(cursor.getColumnIndexOrThrow("source_title")),
                        section = cursor.getString(cursor.getColumnIndexOrThrow("section")),
                        parent = cursor.getStringOrNull("parent"),
                        text = cursor.getString(cursor.getColumnIndexOrThrow("text")),
                        rank = cursor.getDouble(cursor.getColumnIndexOrThrow("rank"))
                    )
                )
            }
        }
        return result
    }

    private fun loadLinks(db: SQLiteDatabase, rubricIds: List<Long>): Map<Long, List<RepertoryRemedyLink>> {
        if (rubricIds.isEmpty()) {
            return emptyMap()
        }
        val result = mutableMapOf<Long, MutableList<RepertoryRemedyLink>>()
        val placeholders = rubricIds.joinToString(",") { "?" }
        db.rawQuery(
            """
            SELECT rr.rubric_id, rem.name, rr.grade
            FROM rubric_remedies rr
            JOIN remedies rem ON rem.id = rr.remedy_id
            WHERE rr.rubric_id IN ($placeholders)
            ORDER BY rr.rubric_id, rr.position
            """.trimIndent(),
            rubricIds.map { it.toString() }.toTypedArray()
        ).use { cursor ->
            while (cursor.moveToNext()) {
                val rubricId = cursor.getLong(cursor.getColumnIndexOrThrow("rubric_id"))
                val grade = cursor.getIntOrNull("grade")
                result.getOrPut(rubricId) { mutableListOf() }.add(
                    RepertoryRemedyLink(
                        name = cursor.getString(cursor.getColumnIndexOrThrow("name")),
                        grade = grade
                    )
                )
            }
        }
        return result
    }

    private fun android.database.Cursor.getStringOrNull(column: String): String? {
        val index = getColumnIndexOrThrow(column)
        return if (isNull(index)) null else getString(index)
    }

    private fun android.database.Cursor.getIntOrNull(column: String): Int? {
        val index = getColumnIndexOrThrow(column)
        return if (isNull(index)) null else getInt(index)
    }

    private companion object {
        const val DATABASE_DIRECTORY = "repertory"
        const val DATABASE_FILE_NAME = "repertory_offline_v1.db"
        const val DATABASE_ASSET = "repertory_offline.db.bin"
        val DATABASE_ASSET_CANDIDATES = listOf(
            DATABASE_ASSET,
            "repertory_offline.db.gz",
            "repertory_offline.db"
        )
        const val CANDIDATES_PER_SOURCE = 4
        const val SPECIFIC_CANDIDATES_PER_TERM = 2
        const val MAX_SPECIFIC_TERMS = 8
    }
}
