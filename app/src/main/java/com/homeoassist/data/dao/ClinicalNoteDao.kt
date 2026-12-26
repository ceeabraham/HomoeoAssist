package com.homeoassist.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.homeoassist.data.entity.ClinicalNoteEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ClinicalNoteDao {
    @Query("SELECT * FROM clinical_notes ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<ClinicalNoteEntity>>

    @Query("SELECT * FROM clinical_notes ORDER BY createdAt DESC")
    suspend fun getAll(): List<ClinicalNoteEntity>

    @Insert
    suspend fun insert(note: ClinicalNoteEntity): Long

    @Insert
    suspend fun insertAll(notes: List<ClinicalNoteEntity>)

    @Query("DELETE FROM clinical_notes")
    suspend fun deleteAll()
}
