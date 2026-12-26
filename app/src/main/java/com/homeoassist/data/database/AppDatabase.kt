package com.homeoassist.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.homeoassist.data.dao.FollowUpDao
import com.homeoassist.data.dao.PatientDao
import com.homeoassist.data.dao.PrescriptionDao
import com.homeoassist.data.dao.RemedyDao
import com.homeoassist.data.dao.VisitDao
import com.homeoassist.data.entity.FollowUpEntity
import com.homeoassist.data.entity.PatientEntity
import com.homeoassist.data.entity.PrescriptionEntity
import com.homeoassist.data.entity.RemedyEntity
import com.homeoassist.data.entity.VisitEntity

@Database(
    entities = [
        PatientEntity::class,
        VisitEntity::class,
        PrescriptionEntity::class,
        FollowUpEntity::class,
        RemedyEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun patientDao(): PatientDao
    abstract fun visitDao(): VisitDao
    abstract fun prescriptionDao(): PrescriptionDao
    abstract fun followUpDao(): FollowUpDao
    abstract fun remedyDao(): RemedyDao

    companion object {
        const val DATABASE_NAME = "homeoassist.db"
    }
}
