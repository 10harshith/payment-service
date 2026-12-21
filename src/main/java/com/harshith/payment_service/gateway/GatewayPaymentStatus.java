package com.harshith.payment_service.gateway;

/**
 * The gateway's answer when we ask about a payment.
 * PENDING is not FAILED: it means "not finished yet, ask again later".
 */
public enum GatewayPaymentStatus {
    SUCCESS,
    FAILED,
    PENDING
}
