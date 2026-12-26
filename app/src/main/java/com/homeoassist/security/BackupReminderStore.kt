package com.homeoassist.security

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.backupReminderDataStore by preferencesDataStore(name = "backup_reminder")

@Singleton
class BackupReminderStore @Inject constructor(@ApplicationContext private val context: Context) {
    val reminderFlow: Flow<Boolean> = context.backupReminderDataStore.data.map { preferences ->
        val lastBackup = preferences[LAST_BACKUP] ?: 0L
        lastBackup == 0L || System.currentTimeMillis() - lastBackup > WEEK_MILLIS
    }

    suspend fun markBackupDone() {
        context.backupReminderDataStore.edit { preferences ->
            preferences[LAST_BACKUP] = System.currentTimeMillis()
        }
    }

    suspend fun snooze() {
        context.backupReminderDataStore.edit { preferences ->
            preferences[LAST_BACKUP] = System.currentTimeMillis()
        }
    }

    private companion object {
        val LAST_BACKUP = longPreferencesKey("last_backup_at")
        const val WEEK_MILLIS = 7L * 24 * 60 * 60 * 1000
    }
}
