package com.harshith.payment_service.order;

/**
 * Lifecycle of an order. Stored by name in orders.status (VARCHAR(20)).
 *
 * CREATED      order saved, customer has not started paying
 * IN_PROGRESS  a payment attempt has been started
 * SUCCESS      payment verified with the gateway (final)
 * FAILED       payment verified as failed (final)
 * EXPIRED      never paid before expires_at (final)
 */
public enum OrderStatus {
    CREATED,
    IN_PROGRESS,
    SUCCESS,
    FAILED,
    EXPIRED
}
