package com.homeoassist.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.homeoassist.security.LicenseManager
import com.homeoassist.security.LicenseTier
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LicenseViewModel @Inject constructor(private val licenseManager: LicenseManager) : ViewModel() {
    val tier = licenseManager.tier.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        LicenseTier.TRIAL
    )

    fun saveLicenseKey(key: String) {
        viewModelScope.launch { licenseManager.saveLicenseKey(key) }
    }
}
