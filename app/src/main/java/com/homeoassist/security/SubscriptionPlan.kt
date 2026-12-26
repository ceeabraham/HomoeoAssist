package com.homeoassist.security

import java.util.Calendar
import java.util.TimeZone

enum class SubscriptionPlan(val productId: String, val label: String) {
    WEEKLY("sub_weekly", "Weekly"),
    MONTHLY("sub_monthly", "Monthly"),
    YEARLY("sub_yearly", "Yearly");

    fun expiresFrom(start: Long): Long {
        val calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { timeInMillis = start }
        when (this) {
            WEEKLY -> calendar.add(Calendar.DAY_OF_YEAR, 7)
            MONTHLY -> calendar.add(Calendar.MONTH, 1)
            YEARLY -> calendar.add(Calendar.YEAR, 1)
        }
        return calendar.timeInMillis
    }

    companion object {
        fun fromProductId(productId: String): SubscriptionPlan? =
            values().firstOrNull { it.productId == productId }
    }
}

data class CachedSubscription(
    val productId: String,
    val purchaseToken: String,
    val purchaseTime: Long,
    val expiresAt: Long
)

object SubscriptionLicensePolicy {
    fun isPaid(debugUnlock: Boolean, subscription: CachedSubscription?, now: Long): Boolean =
        debugUnlock || (
            subscription != null &&
                subscription.purchaseToken.isNotBlank() &&
                subscription.expiresAt > now
            )

    fun activatedSubscription(
        plan: SubscriptionPlan,
        purchaseToken: String,
        purchaseTime: Long,
        current: CachedSubscription?,
        restore: Boolean = false,
        now: Long = purchaseTime
    ): CachedSubscription {
        require(purchaseToken.isNotBlank()) { "Purchase token is required" }
        val effectivePurchaseTime = if (restore && (current == null || current.expiresAt <= now)) now else purchaseTime
        if (current?.purchaseToken == purchaseToken && current.purchaseTime >= effectivePurchaseTime) return current
        val start = if (current != null && current.expiresAt > effectivePurchaseTime) current.expiresAt else effectivePurchaseTime
        return CachedSubscription(
            productId = plan.productId,
            purchaseToken = purchaseToken,
            purchaseTime = maxOf(effectivePurchaseTime, current?.purchaseTime ?: 0L),
            expiresAt = plan.expiresFrom(start)
        )
    }
}
