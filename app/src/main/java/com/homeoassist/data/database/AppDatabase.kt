package com.homeoassist.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.homeoassist.data.dao.ClinicalNoteDao
import com.homeoassist.data.dao.FavouriteRemedyDao
import com.homeoassist.data.dao.FollowUpDao
import com.homeoassist.data.dao.PatientDao
import com.homeoassist.data.dao.PaymentDao
import com.homeoassist.data.dao.PrescriptionDao
import com.homeoassist.data.dao.RemedyDao
import com.homeoassist.data.dao.VisitDao
import com.homeoassist.data.entity.ClinicalNoteEntity
import com.homeoassist.data.entity.FavouriteRemedyEntity
import com.homeoassist.data.entity.FollowUpEntity
import com.homeoassist.data.entity.PatientEntity
import com.homeoassist.data.entity.PaymentEntity
import com.homeoassist.data.entity.PrescriptionEntity
import com.homeoassist.data.entity.RemedyEntity
import com.homeoassist.data.entity.VisitEntity

@Database(
    entities = [
        PatientEntity::class,
        VisitEntity::class,
        PrescriptionEntity::class,
        FollowUpEntity::class,
        RemedyEntity::class,
        PaymentEntity::class,
        ClinicalNoteEntity::class,
        FavouriteRemedyEntity::class
    ],
    version = 10,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun patientDao(): PatientDao
    abstract fun visitDao(): VisitDao
    abstract fun prescriptionDao(): PrescriptionDao
    abstract fun followUpDao(): FollowUpDao
    abstract fun remedyDao(): RemedyDao
    abstract fun paymentDao(): PaymentDao
    abstract fun clinicalNoteDao(): ClinicalNoteDao
    abstract fun favouriteRemedyDao(): FavouriteRemedyDao

    companion object {
        const val DATABASE_NAME = "homeoassist.db"

        val MIGRATION_9_10 = object : Migration(9, 10) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `patients` ADD COLUMN `emergencyContact` TEXT")
                db.execSQL("ALTER TABLE `patients` ADD COLUMN `occupation` TEXT")
                db.execSQL("ALTER TABLE `patients` ADD COLUMN `maritalStatus` TEXT")
                db.execSQL("ALTER TABLE `patients` ADD COLUMN `bloodGroup` TEXT")
                db.execSQL("ALTER TABLE `patients` ADD COLUMN `habits` TEXT")
                db.execSQL("ALTER TABLE `patients` ADD COLUMN `householdName` TEXT")
                db.execSQL("ALTER TABLE `patients` ADD COLUMN `photoUri` TEXT")
            }
        }

        val MIGRATION_8_9 = object : Migration(8, 9) {
            override fun migrate(db: SupportSQLiteDatabase) = Unit
        }

        val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `prescriptions` ADD COLUMN `quantityText` TEXT")
            }
        }

        val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `prescriptions` ADD COLUMN `drops` INTEGER")
                db.execSQL("ALTER TABLE `prescriptions` ADD COLUMN `temperature` TEXT")
            }
        }

        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `patients` ADD COLUMN `age` INTEGER")
            }
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `clinical_notes` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `title` TEXT NOT NULL, `content` TEXT NOT NULL, `createdAt` INTEGER NOT NULL)"
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `favourite_remedies` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `remedyName` TEXT NOT NULL)"
                )
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS `index_favourite_remedies_remedyName` ON `favourite_remedies` (`remedyName`)"
                )
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `visits` ADD COLUMN `mentalSymptoms` TEXT")
                db.execSQL("ALTER TABLE `visits` ADD COLUMN `physicalGenerals` TEXT")
                db.execSQL("ALTER TABLE `visits` ADD COLUMN `desiresAversions` TEXT")
                db.execSQL("ALTER TABLE `visits` ADD COLUMN `modalities` TEXT")
                db.execSQL("ALTER TABLE `visits` ADD COLUMN `investigations` TEXT")
                db.execSQL("ALTER TABLE `visits` ADD COLUMN `aggravationLogger` TEXT")
                db.execSQL("ALTER TABLE `visits` ADD COLUMN `ameliorationLogger` TEXT")
                db.execSQL("ALTER TABLE `visits` ADD COLUMN `directionOfCure` TEXT")
                db.execSQL("ALTER TABLE `patients` ADD COLUMN `pregnancyStatus` TEXT")
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) = Unit
        }

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `payments` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `visitId` INTEGER NOT NULL, `consultationCharge` REAL NOT NULL, `medicineCharge` REAL NOT NULL, `discountPercent` REAL NOT NULL, `discountAmount` REAL NOT NULL, `amountPaid` REAL NOT NULL, `paymentMethod` TEXT NOT NULL, `paymentDate` INTEGER NOT NULL, `balanceDue` REAL NOT NULL, FOREIGN KEY(`visitId`) REFERENCES `visits`(`id`) ON DELETE CASCADE)"
                )
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS `index_payments_visitId` ON `payments` (`visitId`)"
                )
            }
        }
    }
}
