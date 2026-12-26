package com.homeoassist.security

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.gson.Gson
import com.homeoassist.BuildConfig
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.Base64
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map

private val Context.licenseDataStore by preferencesDataStore(name = "license")

enum class LicenseTier {
    TRIAL,
    PAID
}

@Singleton
class LicenseManager @Inject constructor(@ApplicationContext private val context: Context) {
    private val gson = Gson()
    private val clock: Flow<Unit> = flow {
        while (true) {
            emit(Unit)
            delay(CLOCK_INTERVAL_MS)
        }
    }

    val subscription: Flow<CachedSubscription?> = context.licenseDataStore.data.map { preferences ->
        decodeSubscription(preferences[SUBSCRIPTION])
    }

    val tier: Flow<LicenseTier> = combine(context.licenseDataStore.data, clock) { preferences, _ ->
        val cached = decodeSubscription(preferences[SUBSCRIPTION])
        if (SubscriptionLicensePolicy.isPaid(BuildConfig.DEBUG_LICENSE_UNLOCK, cached, System.currentTimeMillis())) {
            LicenseTier.PAID
        } else {
            LicenseTier.TRIAL
        }
    }

    suspend fun recordPurchase(
        plan: SubscriptionPlan,
        purchaseToken: String,
        purchaseTime: Long,
        restore: Boolean = false
    ) {
        val current = decodeSubscription(context.licenseDataStore.data.first()[SUBSCRIPTION])
        val updated = SubscriptionLicensePolicy.activatedSubscription(
            plan = plan,
            purchaseToken = purchaseToken,
            purchaseTime = purchaseTime,
            current = current,
            restore = restore,
            now = System.currentTimeMillis()
        )
        context.licenseDataStore.edit { preferences ->
            preferences[SUBSCRIPTION] = encodeSubscription(updated)
        }
    }

    suspend fun isPaid(): Boolean = tier.first() == LicenseTier.PAID

    suspend fun canUsePdf(): Boolean = isPaid()

    suspend fun canUseBackup(): Boolean = isPaid()

    suspend fun canUseFullReports(): Boolean = isPaid()

    suspend fun canUseDrEahmaChat(): Boolean = isPaid()

    suspend fun canAddPatient(existingCount: Int): Boolean = isPaid() || existingCount < 3

    suspend fun canAddVisit(existingCount: Int): Boolean = isPaid() || existingCount < 5

    private fun encodeSubscription(subscription: CachedSubscription): String {
        val json = gson.toJson(subscription).toByteArray(Charsets.UTF_8)
        return Base64.getEncoder().encodeToString(KeystoreCrypto.encrypt(SUBSCRIPTION_ALIAS, json))
    }

    private fun decodeSubscription(value: String?): CachedSubscription? {
        if (value.isNullOrBlank()) return null
        return try {
            val decrypted = KeystoreCrypto.decrypt(SUBSCRIPTION_ALIAS, Base64.getDecoder().decode(value))
            gson.fromJson(String(decrypted, Charsets.UTF_8), CachedSubscription::class.java)
        } catch (_: Exception) {
            null
        }
    }

    private companion object {
        const val SUBSCRIPTION_ALIAS = "homeoassist_subscription"
        const val CLOCK_INTERVAL_MS = 60_000L
        val SUBSCRIPTION = stringPreferencesKey("subscription")
    }
}
