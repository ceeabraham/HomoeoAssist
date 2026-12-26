package com.homeoassist.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.homeoassist.data.repository.CsvExporter
import com.homeoassist.data.repository.ExcelExporter
import com.homeoassist.data.repository.PatientRepository
import com.homeoassist.data.repository.PaymentRepository
import com.homeoassist.data.repository.VisitRepository
import com.homeoassist.security.BackupManager
import com.homeoassist.security.BackupReminderStore
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val backupManager: BackupManager,
    private val patientRepository: PatientRepository,
    private val visitRepository: VisitRepository,
    private val paymentRepository: PaymentRepository,
    private val backupReminderStore: BackupReminderStore
) : ViewModel() {
    private val _message = MutableStateFlow<String?>(null)
    val message = _message.asStateFlow()

    fun exportBackup(uri: Uri) {
        viewModelScope.launch {
            try {
                val bytes = backupManager.exportBackupBytes()
                context.contentResolver.openOutputStream(uri)?.use { it.write(bytes) }
                backupReminderStore.markBackupDone()
                _message.value = "Encrypted backup exported"
            } catch (exception: Exception) {
                _message.value = exception.message
            }
        }
    }

    fun exportCsv(uri: Uri) {
        viewModelScope.launch {
            try {
                val csv = CsvExporter.export(
                    patients = patientRepository.getAllPatients(),
                    visits = visitRepository.getAllVisits(),
                    payments = paymentRepository.getAllPayments()
                )
                context.contentResolver.openOutputStream(uri)?.use { it.write(csv.toByteArray()) }
                _message.value = "CSV exported"
            } catch (exception: Exception) {
                _message.value = exception.message
            }
        }
    }

    fun exportExcel(uri: Uri) {
        viewModelScope.launch {
            try {
                val bytes = ExcelExporter.export(
                    patients = patientRepository.getAllPatients(),
                    visits = visitRepository.getAllVisits(),
                    payments = paymentRepository.getAllPayments()
                )
                context.contentResolver.openOutputStream(uri)?.use { it.write(bytes) }
                _message.value = "Excel workbook exported"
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
