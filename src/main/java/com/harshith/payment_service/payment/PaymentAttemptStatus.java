package com.harshith.payment_service.payment;

/**
 * Lifecycle of one payment attempt. Stored by name in payment_attempt.status (VARCHAR(20)).
 *
 * INITIATED  row created, payment started with the gateway
 * SUCCESS    gateway confirmed the payment (final)
 * FAILED     gateway confirmed the payment failed (final)
 */
public enum PaymentAttemptStatus {
    INITIATED,
    SUCCESS,
    FAILED
}
