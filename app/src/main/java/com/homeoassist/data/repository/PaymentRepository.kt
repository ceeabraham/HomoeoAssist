package com.homeoassist.data.repository

import com.homeoassist.data.dao.PaymentDao
import com.homeoassist.data.entity.PaymentEntity
import javax.inject.Inject
import javax.inject.Singleton

data class PaymentInput(
    val visitId: Long,
    val consultationCharge: Double = 0.0,
    val medicineCharge: Double = 0.0,
    val discountPercent: Double = 0.0,
    val discountAmount: Double = 0.0,
    val amountPaid: Double = 0.0,
    val paymentMethod: String = "Cash"
)

data class BillingResult(
    val subtotal: Double,
    val balanceDue: Double
)

object BillingCalculator {
    fun calculate(input: PaymentInput): BillingResult {
        val gross = input.consultationCharge.coerceAtLeast(0.0) + input.medicineCharge.coerceAtLeast(0.0)
        val percentDiscount = gross * input.discountPercent.coerceIn(0.0, 100.0) / 100.0
        val totalDiscount = percentDiscount + input.discountAmount.coerceAtLeast(0.0)
        val subtotal = (gross - totalDiscount).coerceAtLeast(0.0)
        val balance = (subtotal - input.amountPaid.coerceAtLeast(0.0)).coerceAtLeast(0.0)
        return BillingResult(subtotal = subtotal, balanceDue = balance)
    }
}

@Singleton
class PaymentRepository @Inject constructor(private val dao: PaymentDao) {
    fun observePayments() = dao.observePayments()

    suspend fun getPaymentForVisit(visitId: Long) = dao.getPaymentForVisit(visitId)

    suspend fun getAllPayments() = dao.getAllPayments()

    suspend fun getOutstandingPayments() = dao.getOutstandingPayments()

    suspend fun savePayment(input: PaymentInput): Long {
        val result = BillingCalculator.calculate(input)
        val existing = dao.getPaymentForVisit(input.visitId)
        return dao.savePayment(
            PaymentEntity(
                id = existing?.id ?: 0,
                visitId = input.visitId,
                consultationCharge = input.consultationCharge.coerceAtLeast(0.0),
                medicineCharge = input.medicineCharge.coerceAtLeast(0.0),
                discountPercent = input.discountPercent.coerceIn(0.0, 100.0),
                discountAmount = input.discountAmount.coerceAtLeast(0.0),
                amountPaid = input.amountPaid.coerceAtLeast(0.0),
                paymentMethod = input.paymentMethod,
                paymentDate = existing?.paymentDate ?: System.currentTimeMillis(),
                balanceDue = result.balanceDue
            )
        )
    }
}
