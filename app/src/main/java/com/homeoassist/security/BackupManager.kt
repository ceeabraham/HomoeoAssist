package com.homeoassist.security

import androidx.room.withTransaction
import com.google.gson.Gson
import com.homeoassist.data.dao.ClinicalNoteDao
import com.homeoassist.data.dao.FavouriteRemedyDao
import com.homeoassist.data.dao.FollowUpDao
import com.homeoassist.data.dao.InventoryDao
import com.homeoassist.data.dao.PatientDao
import com.homeoassist.data.dao.PaymentDao
import com.homeoassist.data.dao.PrescriptionDao
import com.homeoassist.data.dao.RemedyDao
import com.homeoassist.data.dao.VisitDao
import com.homeoassist.data.database.AppDatabase
import com.homeoassist.data.entity.ClinicalNoteEntity
import com.homeoassist.data.entity.FavouriteRemedyEntity
import com.homeoassist.data.entity.FollowUpEntity
import com.homeoassist.data.entity.InventoryEntity
import com.homeoassist.data.entity.PatientEntity
import com.homeoassist.data.entity.PaymentEntity
import com.homeoassist.data.entity.PrescriptionEntity
import com.homeoassist.data.entity.RemedyEntity
import com.homeoassist.data.entity.VisitEntity
import javax.inject.Inject
import javax.inject.Singleton

data class BackupData(
    val patients: List<PatientEntity>? = null,
    val visits: List<VisitEntity>? = null,
    val prescriptions: List<PrescriptionEntity>? = null,
    val followUps: List<FollowUpEntity>? = null,
    val remedies: List<RemedyEntity>? = null,
    val payments: List<PaymentEntity>? = null,
    val inventory: List<InventoryEntity>? = null,
    val clinicalNotes: List<ClinicalNoteEntity>? = null,
    val favouriteRemedies: List<FavouriteRemedyEntity>? = null
)

@Singleton
class BackupManager @Inject constructor(
    private val database: AppDatabase,
    private val patientDao: PatientDao,
    private val visitDao: VisitDao,
    private val prescriptionDao: PrescriptionDao,
    private val followUpDao: FollowUpDao,
    private val remedyDao: RemedyDao,
    private val paymentDao: PaymentDao,
    private val inventoryDao: InventoryDao,
    private val clinicalNoteDao: ClinicalNoteDao,
    private val favouriteRemedyDao: FavouriteRemedyDao,
    private val licenseManager: LicenseManager
) {
    private val gson = Gson()

    suspend fun exportBackupBytes(): ByteArray {
        if (!licenseManager.canUseBackup()) {
            throw IllegalStateException("Encrypted backup requires a paid license")
        }
        val data = BackupData(
            patients = patientDao.getAllPatients(),
            visits = visitDao.getAllVisits(),
            prescriptions = prescriptionDao.getAllPrescriptions(),
            followUps = followUpDao.getAllFollowUps(),
            remedies = remedyDao.getAllRemedies(),
            payments = paymentDao.getAllPayments(),
            inventory = inventoryDao.getAllInventory(),
            clinicalNotes = clinicalNoteDao.getAll(),
            favouriteRemedies = favouriteRemedyDao.getAll()
        )
        return KeystoreCrypto.encrypt(BACKUP_ALIAS, gson.toJson(data).toByteArray())
    }

    suspend fun importBackupBytes(bytes: ByteArray) {
        if (!licenseManager.canUseBackup()) {
            throw IllegalStateException("Encrypted backup requires a paid license")
        }
        val json = String(KeystoreCrypto.decrypt(BACKUP_ALIAS, bytes), Charsets.UTF_8)
        val data = gson.fromJson(json, BackupData::class.java)
        database.withTransaction {
            prescriptionDao.deleteAll()
            followUpDao.deleteAll()
            paymentDao.deleteAll()
            inventoryDao.deleteAll()
            clinicalNoteDao.deleteAll()
            favouriteRemedyDao.deleteAll()
            visitDao.deleteAll()
            patientDao.deleteAll()
            remedyDao.deleteAll()
            patientDao.insertAll(data.patients.orEmpty())
            remedyDao.insertAll(data.remedies.orEmpty())
            visitDao.insertAll(data.visits.orEmpty())
            prescriptionDao.insertAll(data.prescriptions.orEmpty())
            followUpDao.insertAll(data.followUps.orEmpty())
            paymentDao.insertAll(data.payments.orEmpty())
            inventoryDao.insertAll(data.inventory.orEmpty())
            clinicalNoteDao.insertAll(data.clinicalNotes.orEmpty())
            favouriteRemedyDao.insertAll(data.favouriteRemedies.orEmpty())
        }
    }

    private companion object {
        const val BACKUP_ALIAS = "homeoassist_backup"
    }
}
