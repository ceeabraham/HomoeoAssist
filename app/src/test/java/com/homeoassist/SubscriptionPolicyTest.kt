package com.homeoassist

import com.homeoassist.security.CachedSubscription
import com.homeoassist.security.SubscriptionLicensePolicy
import com.homeoassist.security.SubscriptionPlan
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SubscriptionPolicyTest {
    private val start = Instant.parse("2026-01-15T00:00:00Z").toEpochMilli()

    @Test
    fun weeklySubscriptionExpiresAfterSevenDays() {
        val expected = Instant.parse("2026-01-22T00:00:00Z").toEpochMilli()
        assertEquals(expected, SubscriptionPlan.WEEKLY.expiresFrom(start))
    }

    @Test
    fun monthlyAndYearlySubscriptionsUseCalendarPeriods() {
        assertEquals(
            Instant.parse("2026-02-15T00:00:00Z").toEpochMilli(),
            SubscriptionPlan.MONTHLY.expiresFrom(start)
        )
        assertEquals(
            Instant.parse("2027-01-15T00:00:00Z").toEpochMilli(),
            SubscriptionPlan.YEARLY.expiresFrom(start)
        )
    }

    @Test
    fun paidAccessRequiresAnUnexpiredPurchaseOrDebugUnlock() {
        val subscription = CachedSubscription("sub_monthly", "token", start, start + 1_000)
        assertTrue(SubscriptionLicensePolicy.isPaid(false, subscription, start + 999))
        assertFalse(SubscriptionLicensePolicy.isPaid(false, subscription, start + 1_000))
        assertTrue(SubscriptionLicensePolicy.isPaid(true, null, start + 1_000))
    }

    @Test
    fun renewalExtendsFromCurrentExpiryAndRestoreDoesNotExtendAgain() {
        val current = CachedSubscription(
            productId = "sub_monthly",
            purchaseToken = "old-token",
            purchaseTime = start,
            expiresAt = SubscriptionPlan.MONTHLY.expiresFrom(start)
        )
        val renewed = SubscriptionLicensePolicy.activatedSubscription(
            plan = SubscriptionPlan.YEARLY,
            purchaseToken = "new-token",
            purchaseTime = start + 1_000,
            current = current
        )
        assertEquals(SubscriptionPlan.YEARLY.expiresFrom(current.expiresAt), renewed.expiresAt)
        assertEquals(
            current,
            SubscriptionLicensePolicy.activatedSubscription(
                plan = SubscriptionPlan.MONTHLY,
                purchaseToken = "old-token",
                purchaseTime = start,
                current = current
            )
        )
    }

    @Test
    fun restoreWithoutCachedRecordUsesCurrentTime() {
        val now = Instant.parse("2026-03-01T00:00:00Z").toEpochMilli()
        val restored = SubscriptionLicensePolicy.activatedSubscription(
            plan = SubscriptionPlan.MONTHLY,
            purchaseToken = "active-token",
            purchaseTime = start,
            current = null,
            restore = true,
            now = now
        )

        assertEquals(SubscriptionPlan.MONTHLY.expiresFrom(now), restored.expiresAt)
    }

    @Test
    fun sameTokenRenewalWithNewPurchaseTimeExtendsExpiry() {
        val current = CachedSubscription(
            productId = "sub_monthly",
            purchaseToken = "same-token",
            purchaseTime = start,
            expiresAt = SubscriptionPlan.MONTHLY.expiresFrom(start)
        )
        val renewed = SubscriptionLicensePolicy.activatedSubscription(
            plan = SubscriptionPlan.MONTHLY,
            purchaseToken = "same-token",
            purchaseTime = current.expiresAt,
            current = current
        )

        assertEquals(SubscriptionPlan.MONTHLY.expiresFrom(current.expiresAt), renewed.expiresAt)
        assertEquals(current.expiresAt, renewed.purchaseTime)
    }
}
