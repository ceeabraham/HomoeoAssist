package com.homeoassist.billing

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import com.homeoassist.security.CachedSubscription
import com.homeoassist.security.LicenseManager
import com.homeoassist.security.SubscriptionPlan
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

private val Context.renewalReminderDataStore by preferencesDataStore(name = "renewal_reminder")

@Singleton
class RenewalReminderManager @Inject constructor(
    @ApplicationContext private val context: Context,
    licenseManager: LicenseManager
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    val enabled: Flow<Boolean> = context.renewalReminderDataStore.data.map { preferences ->
        preferences[ENABLED] ?: false
    }

    init {
        scope.launch {
            try {
                combine(licenseManager.subscription, enabled) { subscription, enabled ->
                    subscription to enabled
                }.collect { (subscription, enabled) ->
                    runCatching {
                        if (enabled && subscription != null && subscription.expiresAt > System.currentTimeMillis()) {
                            schedule(subscription)
                        } else {
                            cancelAll()
                        }
                    }.onFailure { error ->
                        Log.e(TAG, "Could not update renewal reminder", error)
                    }
                }
            } catch (error: Exception) {
                Log.e(TAG, "Could not initialize renewal reminder", error)
            }
        }
    }

    suspend fun setEnabled(value: Boolean) {
        context.renewalReminderDataStore.edit { preferences -> preferences[ENABLED] = value }
    }

    private fun schedule(subscription: CachedSubscription) {
        val now = System.currentTimeMillis()
        val triggerAt = maxOf(now + REMINDER_CHECK_DELAY_MS, subscription.expiresAt - REMINDER_LEAD_TIME_MS)
        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent(subscription.productId))
    }

    private fun cancelAll() {
        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
        SubscriptionPlan.values().forEach { plan ->
            alarmManager.cancel(pendingIntent(plan.productId))
        }
    }

    private fun pendingIntent(productId: String): PendingIntent {
        val intent = Intent(context, RenewalReminderReceiver::class.java)
            .putExtra(RenewalReminderReceiver.EXTRA_PRODUCT_ID, productId)
        return PendingIntent.getBroadcast(
            context,
            productId.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private companion object {
        const val TAG = "RenewalReminderManager"
        val ENABLED = booleanPreferencesKey("enabled")
        const val REMINDER_LEAD_TIME_MS = 3L * 24L * 60L * 60L * 1000L
        const val REMINDER_CHECK_DELAY_MS = 60_000L
    }
}
