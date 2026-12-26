package com.homeoassist.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
    Inventory,
    InventoryForm,
    Reports,
    FollowUpAnalytics,
    PotencyAdvisor,
    ClinicalTools,
    Settings,
    Remedies,
    DrEahma
}

@Composable
fun HomoeoAssistApp() {
    val clinicViewModel: ClinicViewModel = hiltViewModel()
    val drEahmaViewModel: DrEahmaViewModel = hiltViewModel()
    var screen by remember { mutableStateOf(AppScreen.Dashboard) }
    var selectedPatientId by remember { mutableStateOf(0L) }
    var selectedVisitId by remember { mutableStateOf(0L) }
    var selectedInventoryId by remember { mutableStateOf(0L) }

    when (screen) {
        AppScreen.Dashboard -> DashboardScreen(
            viewModel = clinicViewModel,
            onPatients = { screen = AppScreen.Patients },
            onAddPatient = { screen = AppScreen.AddPatient },
            onRemedies = { screen = AppScreen.Remedies },
            onDrEahma = { screen = AppScreen.DrEahma },
            onPayments = { screen = AppScreen.Payments },
            onInventory = { screen = AppScreen.Inventory },
            onReports = { screen = AppScreen.Reports },
            onFollowUpAnalytics = { screen = AppScreen.FollowUpAnalytics },
            onPotencyAdvisor = { screen = AppScreen.PotencyAdvisor },
            onClinicalTools = { screen = AppScreen.ClinicalTools },
            onSettings = { screen = AppScreen.Settings }
        )
        AppScreen.Patients -> PatientsScreen(
            viewModel = clinicViewModel,
            onBack = { screen = AppScreen.Dashboard },
            onAddPatient = { screen = AppScreen.AddPatient },
            onPatient = { id ->
                selectedPatientId = id
                screen = AppScreen.PatientDetail
            }
        )
        AppScreen.AddPatient -> AddPatientScreen(
            viewModel = clinicViewModel,
            onBack = { screen = AppScreen.Patients },
            onSaved = { id ->
                selectedPatientId = id
                screen = AppScreen.PatientDetail
            }
        )
        AppScreen.PatientDetail -> PatientDetailScreen(
            viewModel = clinicViewModel,
            patientId = selectedPatientId,
            onBack = { screen = AppScreen.Patients },
            onAddVisit = { screen = AppScreen.Visit },
            onAddPayment = { id ->
                selectedVisitId = id
                screen = AppScreen.Payment
            }
        )
        AppScreen.Visit -> VisitScreen(
            viewModel = clinicViewModel,
            patientId = selectedPatientId,
            onBack = { screen = AppScreen.PatientDetail },
            onSaved = { screen = AppScreen.PatientDetail }
        )
        AppScreen.Payment -> PaymentScreen(
            viewModel = clinicViewModel,
            visitId = selectedVisitId,
            onBack = { screen = AppScreen.PatientDetail },
            onSaved = { screen = AppScreen.PatientDetail }
        )
        AppScreen.Payments -> PaymentsScreen(
            viewModel = clinicViewModel,
            onBack = { screen = AppScreen.Dashboard }
        )
        AppScreen.Inventory -> InventoryScreen(
            viewModel = clinicViewModel,
            onBack = { screen = AppScreen.Dashboard },
            onAddItem = {
                selectedInventoryId = 0L
                screen = AppScreen.InventoryForm
            },
            onEditItem = { id ->
                selectedInventoryId = id
                screen = AppScreen.InventoryForm
            }
        )
        AppScreen.InventoryForm -> InventoryFormScreen(
            viewModel = clinicViewModel,
            inventoryId = selectedInventoryId,
            onBack = { screen = AppScreen.Inventory },
            onSaved = { screen = AppScreen.Inventory }
        )
        AppScreen.Reports -> ReportsScreen(
            viewModel = clinicViewModel,
            onBack = { screen = AppScreen.Dashboard }
        )
        AppScreen.FollowUpAnalytics -> FollowUpAnalyticsScreen(
            viewModel = clinicViewModel,
            onBack = { screen = AppScreen.Dashboard }
        )
        AppScreen.PotencyAdvisor -> PotencyAdvisorScreen(
            onBack = { screen = AppScreen.Dashboard }
        )
        AppScreen.ClinicalTools -> ClinicalToolsScreen(
            viewModel = clinicViewModel,
            onBack = { screen = AppScreen.Dashboard }
        )
        AppScreen.Settings -> SettingsScreen(
            onBack = { screen = AppScreen.Dashboard }
        )
        AppScreen.Remedies -> RemediesScreen(
            viewModel = clinicViewModel,
            onBack = { screen = AppScreen.Dashboard }
        )
        AppScreen.DrEahma -> DrEahmaScreen(
            viewModel = drEahmaViewModel,
            onBack = { screen = AppScreen.Dashboard }
        )
    }
}
