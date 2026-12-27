package com.homeoassist.data.repository

import com.homeoassist.data.dao.RemedyDao
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RemedyRepository @Inject constructor(private val dao: RemedyDao) {
    fun observeRemedies() = dao.observeRemedies()

    suspend fun getAllRemedies() = dao.getAllRemedies()

    suspend fun searchRemedies(query: String) = dao.searchRemedies(query)

    suspend fun getRemedy(id: Long) = dao.getRemedy(id)
}
