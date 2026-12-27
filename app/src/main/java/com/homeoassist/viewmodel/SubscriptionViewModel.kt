package com.homeoassist.viewmodel

import android.app.Activity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.homeoassist.billing.BillingManager
import com.homeoassist.billing.BillingState
import com.homeoassist.billing.RenewalReminderManager
import com.homeoassist.security.CachedSubscription
import com.homeoassist.security.LicenseManager
import com.homeoassist.security.LicenseTier
import com.homeoassist.security.SubscriptionPlan
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class SubscriptionViewModel @Inject constructor(
    private val licenseManager: LicenseManager,
    private val billingManager: BillingManager,
    private val renewalReminderManager: RenewalReminderManager
) : ViewModel() {
    val tier = licenseManager.tier.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        LicenseTier.TRIAL
    )
    val subscription = licenseManager.subscription.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        null as CachedSubscription?
    )
    val billingState = billingManager.state.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        BillingState()
    )
    val renewalReminderEnabled = renewalReminderManager.enabled.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        false
    )

    fun startBilling() = billingManager.start()

    fun purchase(activity: Activity, plan: SubscriptionPlan) = billingManager.purchase(activity, plan)

    fun restorePurchases() = billingManager.restorePurchases()

    fun setRenewalReminder(enabled: Boolean) {
        viewModelScope.launch { renewalReminderManager.setEnabled(enabled) }
    }
}
