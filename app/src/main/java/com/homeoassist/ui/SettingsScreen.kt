package com.homeoassist.ui

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.core.content.ContextCompat
import com.homeoassist.BuildConfig
import com.homeoassist.security.SubscriptionPlan
import com.homeoassist.viewmodel.SettingsViewModel
import com.homeoassist.viewmodel.SubscriptionViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SettingsScreen(onBack: () -> Unit) {
    val viewModel: SettingsViewModel = hiltViewModel()
    val subscriptionViewModel: SubscriptionViewModel = hiltViewModel()
    val message by viewModel.message.collectAsState()
    val licenseTier by subscriptionViewModel.tier.collectAsState()
    val subscription by subscriptionViewModel.subscription.collectAsState()
    val billingState by subscriptionViewModel.billingState.collectAsState()
    val renewalReminderEnabled by subscriptionViewModel.renewalReminderEnabled.collectAsState()
    val context = LocalContext.current
    val activity = context as? Activity
    LaunchedEffect(Unit) { subscriptionViewModel.startBilling() }
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) subscriptionViewModel.setRenewalReminder(true)
    }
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
    val excelLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
    ) { uri ->
        if (uri != null) viewModel.exportExcel(uri)
    }

    AppScaffold(title = "Settings", onBack = onBack) { modifier ->
        Column(modifier.padding(16.dp).verticalScroll(rememberScrollState())) {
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
            subscription?.let { cached ->
                Text(
                    text = "Plan: ${SubscriptionPlan.fromProductId(cached.productId)?.label ?: cached.productId}",
                    modifier = Modifier.padding(top = 8.dp)
                )
                Text("Paid until: ${formatDate(cached.expiresAt)}")
                Text(
                    text = "Remember to renew before this date. Auto-renew is managed by Google Play.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
            if (subscription != null) {
                Row(modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                    Text("Renewal reminder", modifier = Modifier.weight(1f))
                    Switch(
                        checked = renewalReminderEnabled,
                        onCheckedChange = { enabled ->
                            if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.POST_NOTIFICATIONS
                                ) != PackageManager.PERMISSION_GRANTED
                            ) {
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                subscriptionViewModel.setRenewalReminder(enabled)
                            }
                        }
                    )
                }
                Text(
                    text = "Reminder is shown 3 days before the paid-until date.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
            if (subscription == null && !BuildConfig.DEBUG_LICENSE_UNLOCK) {
                Text("No active paid subscription. Trial features are available.")
            }
            billingState.message?.let { billingMessage ->
                Text(
                    text = billingMessage,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
            billingState.offers.forEach { offer ->
                Button(
                    onClick = { activity?.let { subscriptionViewModel.purchase(it, offer.plan) } },
                    enabled = activity != null && !billingState.processing,
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                ) {
                    Text("${offer.plan.label} — ${offer.formattedPrice}")
                }
            }
            if (billingState.offers.isEmpty() && billingState.message == null) {
                Text("Loading subscription plans…", modifier = Modifier.padding(top = 8.dp))
            }
            if (billingState.processing) {
                Text("Processing…", modifier = Modifier.padding(top = 8.dp))
            }
            OutlinedButton(
                onClick = { subscriptionViewModel.restorePurchases() },
                enabled = billingState.connected && !billingState.processing,
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
            ) {
                Text("Restore purchases")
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
                onClick = { excelLauncher.launch("homeoassist-export.xlsx") },
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
            ) {
                Text("Export Excel")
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

private fun formatDate(timestamp: Long): String =
    SimpleDateFormat("dd MMM yyyy", Locale.US).format(Date(timestamp))
