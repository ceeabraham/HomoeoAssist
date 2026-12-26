package com.homeoassist.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.homeoassist.BuildConfig
import com.homeoassist.security.LicenseTier
import com.homeoassist.viewmodel.LicenseViewModel
import com.homeoassist.viewmodel.SettingsViewModel

@Composable
fun SettingsScreen(onBack: () -> Unit) {
    val viewModel: SettingsViewModel = hiltViewModel()
    val licenseViewModel: LicenseViewModel = hiltViewModel()
    val message by viewModel.message.collectAsState()
    val licenseTier by licenseViewModel.tier.collectAsState()
    var licenseKey by remember { mutableStateOf("") }
    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/octet-stream")
    ) { uri ->
        if (uri != null) viewModel.exportBackup(uri)
    }
    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) viewModel.importBackup(uri)
    }
    val csvLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) viewModel.exportCsv(uri)
    }

    AppScaffold(title = "Settings", onBack = onBack) { modifier ->
        Column(modifier.padding(16.dp)) {
            SectionTitle("License")
            Text("Current tier: $licenseTier")
            if (BuildConfig.DEBUG_LICENSE_UNLOCK) {
                Text(
                    text = "Debug test unlock: paid features are temporarily enabled in this debug build.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            LabeledField("License key", licenseKey, { licenseKey = it }, singleLine = true)
            Button(
                onClick = { licenseViewModel.saveLicenseKey(licenseKey) },
                enabled = licenseKey.isNotBlank(),
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
            ) {
                Text("Save license key")
            }
            SectionTitle("Security & backup")
            Button(
                onClick = {
                    exportLauncher.launch("homeoassist-backup-${System.currentTimeMillis()}.backup")
                },
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp)
            ) {
                Text("Export encrypted backup")
            }
            OutlinedButton(
                onClick = { csvLauncher.launch("homeoassist-export.csv") },
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
            ) {
                Text("Export CSV")
            }
            OutlinedButton(
                onClick = {
                    importLauncher.launch(arrayOf("application/octet-stream", "application/json"))
                },
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
            ) {
                Text("Restore backup")
            }
            if (message != null) {
                Text(message.orEmpty(), modifier = Modifier.padding(top = 16.dp))
            }
        }
    }
}
