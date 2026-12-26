package com.homeoassist.billing

import android.app.Activity
import android.content.Context
import android.util.Log
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import com.homeoassist.security.LicenseManager
import com.homeoassist.security.SubscriptionPlan
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine

data class PlanOffer(
    val plan: SubscriptionPlan,
    val productDetails: ProductDetails,
    val offerToken: String,
    val formattedPrice: String
)

data class BillingState(
    val connected: Boolean = false,
    val offers: List<PlanOffer> = emptyList(),
    val processing: Boolean = false,
    val message: String? = null
)

@Singleton
class BillingManager @Inject constructor(
    @ApplicationContext context: Context,
    private val licenseManager: LicenseManager
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val _state = MutableStateFlow(BillingState())
    val state = _state.asStateFlow()
    private var connecting = false

    private val billingClient by lazy {
        BillingClient.newBuilder(context)
            .setListener { result, purchases -> onPurchasesUpdated(result, purchases) }
            .build()
    }

    fun start() {
        try {
            if (billingClient.isReady) {
                _state.value = _state.value.copy(connected = true)
                loadSafely()
                return
            }
            if (connecting) return
            connecting = true
            billingClient.startConnection(object : BillingClientStateListener {
                override fun onBillingSetupFinished(result: BillingResult) {
                    connecting = false
                    if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                        _state.value = _state.value.copy(connected = true, message = null)
                        loadSafely()
                    } else {
                        _state.value = _state.value.copy(
                            connected = false,
                            message = "Play Billing is unavailable on this device."
                        )
                    }
                }

                override fun onBillingServiceDisconnected() {
                    connecting = false
                    _state.value = _state.value.copy(
                        connected = false,
                        message = "Play Billing disconnected. Reopen Settings to retry."
                    )
                }
            })
        } catch (error: Exception) {
            connecting = false
            _state.value = _state.value.copy(
                connected = false,
                message = "Play Billing could not start. Settings will continue."
            )
            Log.e(TAG, "Could not start Play Billing", error)
        }
    }

    fun purchase(activity: Activity, plan: SubscriptionPlan) {
        val offer = _state.value.offers.firstOrNull { it.plan == plan }
        if (offer == null) {
            showMessage("Subscription plan is not available. Check the Play Console products.")
            return
        }
        if (!billingClient.isReady) {
            showMessage("Play Billing is still connecting. Please try again.")
            start()
            return
        }
        val productParams = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(offer.productDetails)
            .setOfferToken(offer.offerToken)
            .build()
        val params = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productParams))
            .build()
        _state.value = _state.value.copy(processing = true, message = null)
        try {
            val result = billingClient.launchBillingFlow(activity, params)
            if (result.responseCode != BillingClient.BillingResponseCode.OK) {
                _state.value = _state.value.copy(
                    processing = false,
                    message = "Could not start the purchase. Please try again."
                )
            }
        } catch (error: Exception) {
            _state.value = _state.value.copy(
                processing = false,
                message = "Could not start the purchase. Please try again."
            )
            Log.e(TAG, "Could not launch Play Billing flow", error)
        }
    }

    fun restorePurchases() {
        if (!billingClient.isReady) {
            start()
            return
        }
        scope.launch {
            try {
                queryPurchases(showMessage = true)
            } catch (error: Exception) {
                showMessage("Could not restore purchases. Please try again.")
                Log.e(TAG, "Could not restore purchases", error)
            }
        }
    }

    private fun onPurchasesUpdated(result: BillingResult, purchases: List<Purchase>?) {
        _state.value = _state.value.copy(processing = false)
        if (result.responseCode != BillingClient.BillingResponseCode.OK) {
            showMessage("Purchase was not completed.")
            return
        }
        val updatedPurchases = purchases.orEmpty()
        if (updatedPurchases.isEmpty()) {
            showMessage("No purchase update was received.")
            return
        }
        scope.launch {
            try {
                val activated = processPurchases(updatedPurchases, restore = false)
                showMessage(if (activated) "Subscription activated" else "Could not activate the subscription.")
            } catch (_: Exception) {
                showMessage("Could not save the subscription. Please try again.")
            }
        }
    }

    private fun loadSafely() {
        scope.launch {
            try {
                load()
            } catch (error: Exception) {
                _state.value = _state.value.copy(
                    message = "Could not load subscriptions. Please try again."
                )
                Log.e(TAG, "Could not load Play Billing data", error)
            }
        }
    }

    private suspend fun load() {
        queryOffers()
        queryPurchases(showMessage = false)
    }

    private suspend fun queryOffers() {
        val products = SubscriptionPlan.values().map { plan ->
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(plan.productId)
                .setProductType(BillingClient.ProductType.SUBS)
                .build()
        }
        val params = QueryProductDetailsParams.newBuilder().setProductList(products).build()
        val result = awaitProductDetails(params)
        if (result.billingResult.responseCode != BillingClient.BillingResponseCode.OK) {
            showMessage("Could not load subscription plans.")
            return
        }
        val offers = result.products.mapNotNull { details ->
            val plan = SubscriptionPlan.fromProductId(details.productId) ?: return@mapNotNull null
            val offer = details.subscriptionOfferDetails?.firstOrNull() ?: return@mapNotNull null
            PlanOffer(
                plan = plan,
                productDetails = details,
                offerToken = offer.offerToken,
                formattedPrice = offer.pricingPhases.pricingPhaseList.firstOrNull()?.formattedPrice.orEmpty()
            )
        }
        _state.value = _state.value.copy(
            offers = offers,
            message = if (offers.isEmpty()) "Subscription products are not configured in Play Console yet." else null
        )
    }

    private suspend fun queryPurchases(showMessage: Boolean) {
        val result = awaitPurchases()
        if (result.billingResult.responseCode != BillingClient.BillingResponseCode.OK) {
            if (showMessage) showMessage("Could not restore purchases. Check your connection and try again.")
            return
        }
        val activePurchases = result.purchases.filter { it.purchaseState == Purchase.PurchaseState.PURCHASED }
        if (activePurchases.isEmpty()) {
            if (showMessage) showMessage("No active subscription was found.")
            return
        }
        try {
            val activated = processPurchases(activePurchases, restore = true)
            if (showMessage) {
                showMessage(if (activated) "Purchases restored" else "Could not restore the subscription.")
            }
        } catch (_: Exception) {
            if (showMessage) showMessage("Could not save the subscription. Please try again.")
        }
    }

    private suspend fun processPurchases(purchases: List<Purchase>, restore: Boolean): Boolean {
        var activated = false
        purchases.filter { it.purchaseState == Purchase.PurchaseState.PURCHASED }.forEach { purchase ->
            val plan = purchase.products.firstNotNullOfOrNull { SubscriptionPlan.fromProductId(it) }
                ?: return@forEach
            if (!purchase.isAcknowledged) {
                val acknowledgement = acknowledge(purchase)
                if (acknowledgement.responseCode != BillingClient.BillingResponseCode.OK) return@forEach
            }
            licenseManager.recordPurchase(plan, purchase.purchaseToken, purchase.purchaseTime, restore)
            activated = true
        }
        return activated
    }

    private suspend fun acknowledge(purchase: Purchase): BillingResult = suspendCancellableCoroutine { continuation ->
        val params = AcknowledgePurchaseParams.newBuilder()
            .setPurchaseToken(purchase.purchaseToken)
            .build()
        billingClient.acknowledgePurchase(params) { result -> continuation.resume(result) }
    }

    private suspend fun awaitProductDetails(params: QueryProductDetailsParams): ProductDetailsResult =
        suspendCancellableCoroutine { continuation ->
            billingClient.queryProductDetailsAsync(params) { result, products ->
                continuation.resume(ProductDetailsResult(result, products))
            }
        }

    private suspend fun awaitPurchases(): PurchasesResult = suspendCancellableCoroutine { continuation ->
        val params = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.SUBS)
            .build()
        billingClient.queryPurchasesAsync(params) { result, purchases ->
            continuation.resume(PurchasesResult(result, purchases))
        }
    }

    private fun showMessage(message: String) {
        _state.value = _state.value.copy(message = message)
    }

    private companion object {
        const val TAG = "BillingManager"
    }

    private data class ProductDetailsResult(
        val billingResult: BillingResult,
        val products: List<ProductDetails>
    )

    private data class PurchasesResult(
        val billingResult: BillingResult,
        val purchases: List<Purchase>
    )
}
