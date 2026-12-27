package com.homeoassist.data.repository

import com.homeoassist.data.dao.ClinicalNoteDao
import com.homeoassist.data.dao.FavouriteRemedyDao
import com.homeoassist.data.entity.ClinicalNoteEntity
import com.homeoassist.data.entity.FavouriteRemedyEntity
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ClinicalToolsRepository @Inject constructor(
    private val noteDao: ClinicalNoteDao,
    private val favouriteDao: FavouriteRemedyDao
) {
    fun observeNotes() = noteDao.observeAll()

    fun observeFavourites() = favouriteDao.observeAll()

    suspend fun getAllNotes() = noteDao.getAll()

    suspend fun getAllFavourites() = favouriteDao.getAll()

    suspend fun addNote(title: String, content: String): Long = noteDao.insert(
        ClinicalNoteEntity(title = title.trim(), content = content.trim())
    )

    suspend fun addFavourite(remedyName: String): Long = favouriteDao.insert(
        FavouriteRemedyEntity(remedyName = remedyName.trim())
    )

    suspend fun removeFavourite(remedyName: String) = favouriteDao.deleteByName(remedyName)
}
