package com.homeoassist.ui

import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.hilt.navigation.compose.hiltViewModel
import com.homeoassist.viewmodel.PinState
import com.homeoassist.viewmodel.SecurityViewModel

@Composable
fun SecurityGate() {
    val viewModel: SecurityViewModel = hiltViewModel()
    val state by viewModel.state.collectAsState()
    val error by viewModel.error.collectAsState()

    when (state) {
        PinState.LOADING -> {
            Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                Text("Loading…")
            }
        }
        PinState.NOT_SET -> SetPinScreen(viewModel = viewModel, error = error)
        PinState.LOCKED -> LockScreen(viewModel = viewModel, error = error)
        PinState.UNLOCKED -> HomoeoAssistApp()
    }
}

@Composable
private fun SetPinScreen(viewModel: SecurityViewModel, error: String?) {
    var pin by remember { mutableStateOf("") }
    var confirmation by remember { mutableStateOf("") }
    val valid = pin.length == 4 && pin.all { it.isDigit() } && pin == confirmation

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Set your 4-digit PIN", style = MaterialTheme.typography.headlineSmall)
        LabeledField("PIN", pin, { pin = it }, singleLine = true, password = true, number = true)
        LabeledField("Confirm PIN", confirmation, { confirmation = it }, singleLine = true, password = true, number = true)
        if (error != null) Text(error.orEmpty(), color = MaterialTheme.colorScheme.error)
        Button(
            onClick = { viewModel.setPin(pin) },
            enabled = valid,
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp)
        ) {
            Text("Save PIN")
        }
    }
}

@Composable
private fun LockScreen(viewModel: SecurityViewModel, error: String?) {
    var pin by remember { mutableStateOf("") }
    val context = LocalContext.current
    val activity = context as? FragmentActivity
    val biometricAvailable = remember {
        activity != null && BiometricManager.from(context).canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG) == BiometricManager.BIOMETRIC_SUCCESS
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("HomoeoAssist is locked", style = MaterialTheme.typography.headlineSmall)
        LabeledField("PIN", pin, { pin = it }, singleLine = true, password = true, number = true)
        if (error != null) Text(error.orEmpty(), color = MaterialTheme.colorScheme.error)
        Button(
            onClick = { viewModel.unlock(pin) },
            enabled = pin.length == 4,
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp)
        ) {
            Text("Unlock")
        }
        if (biometricAvailable && activity != null) {
            OutlinedButton(
                onClick = { authenticate(activity) { viewModel.unlockWithBiometric() } },
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
            ) {
                Text("Unlock with biometric")
            }
        }
    }
}

private fun authenticate(activity: FragmentActivity, onSuccess: () -> Unit) {
    val prompt = BiometricPrompt(
        activity,
        ContextCompat.getMainExecutor(activity),
        object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                onSuccess()
            }
        }
    )
    val info = BiometricPrompt.PromptInfo.Builder()
        .setTitle("Unlock HomoeoAssist")
        .setSubtitle("Use your fingerprint or face")
        .setNegativeButtonText("Cancel")
        .setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_STRONG)
        .build()
    prompt.authenticate(info)
}
