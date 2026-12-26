package com.homeoassist.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.homeoassist.security.BackupManager
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val backupManager: BackupManager
) : ViewModel() {
    private val _message = MutableStateFlow<String?>(null)
    val message = _message.asStateFlow()

    fun exportBackup(uri: Uri) {
        viewModelScope.launch {
            try {
                val bytes = backupManager.exportBackupBytes()
                context.contentResolver.openOutputStream(uri)?.use { it.write(bytes) }
                _message.value = "Encrypted backup exported"
            } catch (exception: Exception) {
                _message.value = exception.message
            }
        }
    }

    fun importBackup(uri: Uri) {
        viewModelScope.launch {
            try {
                val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                    ?: error("Could not read backup file")
                backupManager.importBackupBytes(bytes)
                _message.value = "Backup restored"
            } catch (exception: Exception) {
                _message.value = exception.message
            }
        }
    }
}
