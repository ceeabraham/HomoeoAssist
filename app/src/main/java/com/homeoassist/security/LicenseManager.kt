package com.homeoassist.security

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.homeoassist.BuildConfig
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.licenseDataStore by preferencesDataStore(name = "license")

enum class LicenseTier {
    TRIAL,
    PAID
}

@Singleton
class LicenseManager @Inject constructor(@ApplicationContext private val context: Context) {
    val tier: Flow<LicenseTier> = context.licenseDataStore.data.map { preferences ->
        val key = preferences[LICENSE_KEY].orEmpty()
        if (BuildConfig.DEBUG_LICENSE_UNLOCK || LICENSE_PATTERN.matches(key)) LicenseTier.PAID else LicenseTier.TRIAL
    }

    suspend fun saveLicenseKey(key: String) {
        context.licenseDataStore.edit { preferences -> preferences[LICENSE_KEY] = key.trim() }
    }

    suspend fun isPaid(): Boolean = tier.first() == LicenseTier.PAID

    suspend fun canUsePdf(): Boolean = isPaid()

    suspend fun canUseBackup(): Boolean = isPaid()

    suspend fun canUseInventory(): Boolean = isPaid()

    suspend fun canUseFullReports(): Boolean = isPaid()

    suspend fun canUseDrEahmaChat(): Boolean = isPaid()

    suspend fun canAddPatient(existingCount: Int): Boolean = isPaid() || existingCount < 3

    suspend fun canAddVisit(existingCount: Int): Boolean = isPaid() || existingCount < 5

    private companion object {
        val LICENSE_KEY = stringPreferencesKey("license_key")
        val LICENSE_PATTERN = Regex("NHMED-2026-[A-Z0-9]{4}-[A-Z0-9]{4}")
    }
}
