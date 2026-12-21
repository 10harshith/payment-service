package com.harshith.payment_service.order;

/**
 * Lifecycle of an order. Stored by name in orders.status (VARCHAR(20)).
 *
 * CREATED      order saved, customer has not started paying
 * IN_PROGRESS  at least one payment attempt has been started
 * SUCCESS      a payment was verified with the gateway (final)
 * EXPIRED      never paid before expires_at (final)
 *
 * There is no FAILED: a failed payment attempt does not fail the order,
 * because the customer can retry on the same order. Failure belongs to
 * PaymentAttempt, not to the order.
 */
public enum OrderStatus {
    CREATED,
    IN_PROGRESS,
    SUCCESS,
    EXPIRED
}
