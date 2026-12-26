package com.homeoassist.di

import android.content.Context
import androidx.room.Room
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
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, AppDatabase.DATABASE_NAME)
            .addMigrations(
                AppDatabase.MIGRATION_1_2,
                AppDatabase.MIGRATION_2_3,
                AppDatabase.MIGRATION_3_4,
                AppDatabase.MIGRATION_4_5,
                AppDatabase.MIGRATION_5_6,
                AppDatabase.MIGRATION_6_7,
                AppDatabase.MIGRATION_7_8
            )
            .fallbackToDestructiveMigration()
            .build()

    @Provides
    fun providePatientDao(database: AppDatabase): PatientDao = database.patientDao()

    @Provides
    fun provideVisitDao(database: AppDatabase): VisitDao = database.visitDao()

    @Provides
    fun providePrescriptionDao(database: AppDatabase): PrescriptionDao = database.prescriptionDao()

    @Provides
    fun provideFollowUpDao(database: AppDatabase): FollowUpDao = database.followUpDao()

    @Provides
    fun provideRemedyDao(database: AppDatabase): RemedyDao = database.remedyDao()

    @Provides
    fun providePaymentDao(database: AppDatabase): PaymentDao = database.paymentDao()

    @Provides
    fun provideInventoryDao(database: AppDatabase): InventoryDao = database.inventoryDao()

    @Provides
    fun provideClinicalNoteDao(database: AppDatabase): ClinicalNoteDao = database.clinicalNoteDao()

    @Provides
    fun provideFavouriteRemedyDao(database: AppDatabase): FavouriteRemedyDao = database.favouriteRemedyDao()
}
