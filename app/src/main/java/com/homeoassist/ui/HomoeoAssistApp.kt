package com.homeoassist.ui

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import com.homeoassist.viewmodel.ClinicViewModel
import com.homeoassist.viewmodel.DrEahmaViewModel

private enum class AppScreen {
    Dashboard,
    Patients,
    AddPatient,
    PatientDetail,
    Visit,
    Payment,
    Payments,
    Reports,
    FollowUpAnalytics,
    PotencyAdvisor,
    ClinicalTools,
    Settings,
    Remedies,
    DrEahma
}

private data class AppDestination(
    val screen: AppScreen,
    val patientId: Long = 0L,
    val visitId: Long = 0L
)

@Composable
fun HomoeoAssistApp() {
    val clinicViewModel: ClinicViewModel = hiltViewModel()
    val drEahmaViewModel: DrEahmaViewModel = hiltViewModel()
    val activity = LocalContext.current as? Activity
    var navigation by remember {
        mutableStateOf(NavigationBackStack(AppDestination(AppScreen.Dashboard)))
    }
    var showExitConfirmation by remember { mutableStateOf(false) }
    val current = navigation.current
    val open: (AppDestination) -> Unit = { navigation = navigation.push(it) }
    val back: () -> Unit = { navigation = navigation.pop() }

    BackHandler(enabled = !showExitConfirmation) {
        if (navigation.canGoBack) {
            back()
        } else {
            showExitConfirmation = true
        }
    }

    if (showExitConfirmation) {
        AlertDialog(
            onDismissRequest = { showExitConfirmation = false },
            title = { Text("Exit Cherry?") },
            text = { Text("Do you want to exit the app?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showExitConfirmation = false
                        activity?.finish()
                    }
                ) {
                    Text("Exit")
                }
            },
            dismissButton = {
                TextButton(onClick = { showExitConfirmation = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    when (current.screen) {
        AppScreen.Dashboard -> DashboardScreen(
            viewModel = clinicViewModel,
            onPatients = { open(AppDestination(AppScreen.Patients)) },
            onAddPatient = { open(AppDestination(AppScreen.AddPatient)) },
            onRemedies = { open(AppDestination(AppScreen.Remedies)) },
            onDrEahma = { open(AppDestination(AppScreen.DrEahma)) },
            onPayments = { open(AppDestination(AppScreen.Payments)) },
            onReports = { open(AppDestination(AppScreen.Reports)) },
            onFollowUpAnalytics = { open(AppDestination(AppScreen.FollowUpAnalytics)) },
            onPotencyAdvisor = { open(AppDestination(AppScreen.PotencyAdvisor)) },
            onClinicalTools = { open(AppDestination(AppScreen.ClinicalTools)) },
            onSettings = { open(AppDestination(AppScreen.Settings)) }
        )
        AppScreen.Patients -> PatientsScreen(
            viewModel = clinicViewModel,
            onBack = back,
            onAddPatient = { open(AppDestination(AppScreen.AddPatient)) },
            onPatient = { id ->
                open(AppDestination(AppScreen.PatientDetail, patientId = id))
            }
        )
        AppScreen.AddPatient -> AddPatientScreen(
            viewModel = clinicViewModel,
            onBack = back,
            onSaved = { id ->
                navigation = navigation.replaceCurrent(
                    AppDestination(AppScreen.PatientDetail, patientId = id)
                )
            }
        )
        AppScreen.PatientDetail -> PatientDetailScreen(
            viewModel = clinicViewModel,
            patientId = current.patientId,
            onBack = back,
            onAddVisit = {
                open(AppDestination(AppScreen.Visit, patientId = current.patientId))
            },
            onAddPayment = { id ->
                open(AppDestination(AppScreen.Payment, visitId = id))
            }
        )
        AppScreen.Visit -> VisitScreen(
            viewModel = clinicViewModel,
            patientId = current.patientId,
            onBack = back,
            onSaved = back
        )
        AppScreen.Payment -> PaymentScreen(
            viewModel = clinicViewModel,
            visitId = current.visitId,
            onBack = back,
            onSaved = back
        )
        AppScreen.Payments -> PaymentsScreen(
            viewModel = clinicViewModel,
            onBack = back
        )
        AppScreen.Reports -> ReportsScreen(
            viewModel = clinicViewModel,
            onBack = back
        )
        AppScreen.FollowUpAnalytics -> FollowUpAnalyticsScreen(
            viewModel = clinicViewModel,
            onBack = back
        )
        AppScreen.PotencyAdvisor -> PotencyAdvisorScreen(
            onBack = back
        )
        AppScreen.ClinicalTools -> ClinicalToolsScreen(
            viewModel = clinicViewModel,
            onBack = back
        )
        AppScreen.Settings -> SettingsScreen(
            onBack = back
        )
        AppScreen.Remedies -> RemediesScreen(
            viewModel = clinicViewModel,
            onBack = back
        )
        AppScreen.DrEahma -> DrEahmaScreen(
            viewModel = drEahmaViewModel,
            onBack = back
        )
    }
}
