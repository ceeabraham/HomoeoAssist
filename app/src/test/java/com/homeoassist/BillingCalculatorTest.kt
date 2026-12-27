package com.homeoassist

import com.homeoassist.data.repository.BillingCalculator
import com.homeoassist.data.repository.PaymentInput
import org.junit.Assert.assertEquals
import org.junit.Test

class BillingCalculatorTest {
    @Test
    fun calculatesPercentageAndFlatDiscount() {
        val result = BillingCalculator.calculate(
            PaymentInput(
                visitId = 1,
                consultationCharge = 500.0,
                medicineCharge = 200.0,
                discountPercent = 10.0,
                discountAmount = 50.0,
                amountPaid = 300.0
            )
        )
        assertEquals(580.0, result.subtotal, 0.001)
        assertEquals(280.0, result.balanceDue, 0.001)
    }

    @Test
    fun overpaymentHasZeroBalance() {
        val result = BillingCalculator.calculate(
            PaymentInput(
                visitId = 1,
                consultationCharge = 100.0,
                amountPaid = 150.0
            )
        )
        assertEquals(100.0, result.subtotal, 0.001)
        assertEquals(0.0, result.balanceDue, 0.001)
    }

    @Test
    fun negativeValuesAreCoerced() {
        val result = BillingCalculator.calculate(
            PaymentInput(
                visitId = 1,
                consultationCharge = -100.0,
                medicineCharge = -50.0,
                discountPercent = 150.0,
                discountAmount = -20.0,
                amountPaid = -10.0
            )
        )
        assertEquals(0.0, result.subtotal, 0.001)
        assertEquals(0.0, result.balanceDue, 0.001)
    }
}
